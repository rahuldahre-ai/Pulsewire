package com.example.data

import android.content.Context
import coil.imageLoader
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.PulseWireApplication
import com.example.network.HackerNewsSearchApi
import com.example.network.HnHitDto
import com.example.network.RssFeedParser
import com.example.network.RssFeedSpec
import com.example.network.SnapiArticleDto
import com.example.network.SpaceflightNewsApi
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.File
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

data class LiveFetchBatch(
  val articles: List<NewsArticle>,
  val isFromLiveNetwork: Boolean,
  val isFinal: Boolean,
  val lastUpdatedMillis: Long,
)

class LiveNewsRepository(private val context: Context) {

  private val moshi: Moshi = Moshi.Builder()
    .addLast(KotlinJsonAdapterFactory())
    .build()

  private val articleListType = Types.newParameterizedType(List::class.java, NewsArticle::class.java)
  private val articleListAdapter = moshi.adapter<List<NewsArticle>>(articleListType)

  private val okHttpClient: OkHttpClient =
    (context.applicationContext as? PulseWireApplication)?.sharedOkHttpClient
      ?: OkHttpClient.Builder()
        .connectTimeout(4, TimeUnit.SECONDS)
        .readTimeout(5, TimeUnit.SECONDS)
        .addInterceptor { chain ->
          val req = chain.request().newBuilder()
            .header("User-Agent", "PulseWire/1.0 (Android News Reader)")
            .build()
          chain.proceed(req)
        }
        .build()

  private val snapiService: SpaceflightNewsApi = Retrofit.Builder()
    .baseUrl("https://api.spaceflightnewsapi.net/")
    .client(okHttpClient)
    .addConverterFactory(MoshiConverterFactory.create(moshi))
    .build()
    .create(SpaceflightNewsApi::class.java)

  private val hnService: HackerNewsSearchApi = Retrofit.Builder()
    .baseUrl("https://hn.algolia.com/")
    .client(okHttpClient)
    .addConverterFactory(MoshiConverterFactory.create(moshi))
    .build()
    .create(HackerNewsSearchApi::class.java)

  private val feedCacheFile: File
    get() = File(context.filesDir, "pulsewire_article_cache.json")

  private val savedPoolCacheFile: File
    get() = File(context.filesDir, "pulsewire_saved_pool.json")

  private val rssFeeds = listOf(
    RssFeedSpec("https://feeds.bbci.co.uk/news/world/rss.xml", "BBC World", NewsTopic.WORLD),
    RssFeedSpec("https://feeds.npr.org/1004/rss.xml", "NPR World", NewsTopic.WORLD),
    RssFeedSpec("https://feeds.bbci.co.uk/news/business/rss.xml", "BBC Markets", NewsTopic.MARKETS),
    RssFeedSpec("https://feeds.npr.org/1006/rss.xml", "NPR Business", NewsTopic.MARKETS),
    RssFeedSpec("https://feeds.bbci.co.uk/news/technology/rss.xml", "BBC Tech", NewsTopic.TECH_AI),
    RssFeedSpec("https://feeds.npr.org/1019/rss.xml", "NPR Tech", NewsTopic.TECH_AI),
    RssFeedSpec("https://feeds.bbci.co.uk/news/science_and_environment/rss.xml", "BBC Climate", NewsTopic.CLIMATE),
    RssFeedSpec("https://feeds.npr.org/1025/rss.xml", "NPR Climate", NewsTopic.CLIMATE),
    RssFeedSpec("https://feeds.npr.org/1008/rss.xml", "NPR Culture", NewsTopic.CULTURE),
    RssFeedSpec("https://feeds.bbci.co.uk/news/entertainment_and_arts/rss.xml", "BBC Culture", NewsTopic.CULTURE),
  )

  suspend fun loadCachedArticles(): List<NewsArticle> = withContext(Dispatchers.IO) {
    readArticleList(feedCacheFile).filter { it.isLive }
  }

  suspend fun loadSavedPool(): List<NewsArticle> = withContext(Dispatchers.IO) {
    readArticleList(savedPoolCacheFile).filter { it.isLive }
  }

  suspend fun persistSavedPool(savedArticles: List<NewsArticle>) = withContext(Dispatchers.IO) {
    runCatching {
      val liveSaved = savedArticles.filter { it.isLive }.distinctBy { it.id }
      savedPoolCacheFile.writeText(articleListAdapter.toJson(liveSaved))
    }
  }

  suspend fun saveFeedCache(articles: List<NewsArticle>) = withContext(Dispatchers.IO) {
    runCatching {
      val liveOnly = articles.filter { it.isLive }.take(45)
      feedCacheFile.writeText(articleListAdapter.toJson(liveOnly))
    }
  }

  private fun readArticleList(file: File): List<NewsArticle> {
    return runCatching {
      if (!file.exists()) return emptyList()
      articleListAdapter.fromJson(file.readText()).orEmpty()
    }.getOrDefault(emptyList())
  }

  fun streamLiveNews(): Flow<LiveFetchBatch> = channelFlow {
    val mutex = Mutex()
    val accumulated = mutableListOf<NewsArticle>()
    val completionSignal = Channel<Unit>(Channel.UNLIMITED)
    val totalSources = 1 + rssFeeds.size

    fun buildMergedList(rawLive: List<NewsArticle>): List<NewsArticle> {
      val deduped = rawLive
        .filter { it.isLive }
        .distinctBy { it.sourceUrl ?: it.fullTitle.lowercase() }
        .sortedByDescending { it.publishedEpochMillis }
      return interleaveByTopic(deduped).distinctBy { it.id }
    }

    val snapiJob = launch {
      val items = runCatching {
        snapiService.getArticles(limit = 8).results.mapIndexed { idx, dto ->
          dto.toNewsArticle(idx)
        }
      }.getOrDefault(emptyList())
      if (items.isNotEmpty()) {
        mutex.withLock { accumulated.addAll(items) }
      }
      completionSignal.send(Unit)
    }

    val rssJobs = rssFeeds.map { spec ->
      launch {
        val items = runCatching {
          val xml = fetchText(spec.url)
          RssFeedParser.parse(
            xmlContent = xml,
            sourceName = spec.sourceName,
            topic = spec.topic,
            maxItems = 5,
          )
        }.getOrDefault(emptyList())
        if (items.isNotEmpty()) {
          mutex.withLock { accumulated.addAll(items) }
        }
        completionSignal.send(Unit)
      }
    }

    var emittedEarly = false
    for (completedCount in 1..totalSources) {
      completionSignal.receive()
      val snapshot = mutex.withLock { accumulated.toList() }
      val isLast = completedCount == totalSources

      // Emit immediately on first live articles, again halfway through, and on final completion
      val shouldEmitEarly = !emittedEarly && snapshot.isNotEmpty()
      val shouldEmitMid = emittedEarly && !isLast && completedCount % 4 == 0 && snapshot.isNotEmpty()

      if (shouldEmitEarly || shouldEmitMid) {
        emittedEarly = true
        send(
          LiveFetchBatch(
            articles = buildMergedList(snapshot),
            isFromLiveNetwork = true,
            isFinal = false,
            lastUpdatedMillis = System.currentTimeMillis(),
          )
        )
      }

      if (isLast) {
        if (snapshot.isNotEmpty()) {
          val finalArticles = buildMergedList(snapshot)
          saveFeedCache(finalArticles)
          send(
            LiveFetchBatch(
              articles = finalArticles,
              isFromLiveNetwork = true,
              isFinal = true,
              lastUpdatedMillis = System.currentTimeMillis(),
            )
          )
        } else {
          val cached = loadCachedArticles()
          send(
            LiveFetchBatch(
              articles = cached,
              isFromLiveNetwork = false,
              isFinal = true,
              lastUpdatedMillis = 0L,
            )
          )
        }
      }
    }

    snapiJob.join()
    rssJobs.forEach { it.join() }
  }.flowOn(Dispatchers.IO)

  suspend fun searchLiveNews(query: String): List<NewsArticle> = withContext(Dispatchers.IO) {
    val cleanQuery = query.trim()
    if (cleanQuery.length < 2) return@withContext emptyList()

    coroutineScope {
      val snapiDeferred = async {
        runCatching {
          snapiService.getArticles(limit = 8, titleContains = cleanQuery)
            .results
            .mapIndexed { idx, dto -> dto.toNewsArticle(idx) }
        }.getOrDefault(emptyList())
      }

      val hnDeferred = async {
        runCatching {
          hnService.searchStories(query = cleanQuery, hitsPerPage = 8)
            .hits
            .mapIndexedNotNull { idx, hit -> hit.toNewsArticle(idx) }
        }.getOrDefault(emptyList())
      }

      (snapiDeferred.await() + hnDeferred.await())
        .distinctBy { it.sourceUrl ?: it.id }
    }
  }

  suspend fun prefetchImagesForOffline(articles: List<NewsArticle>) = withContext(Dispatchers.IO) {
    val loader = context.imageLoader
    articles
      .map { it.imageUrl }
      .distinct()
      .map { url ->
        async {
          runCatching {
            val request = ImageRequest.Builder(context)
              .data(url)
              .diskCachePolicy(CachePolicy.ENABLED)
              .memoryCachePolicy(CachePolicy.ENABLED)
              .build()
            loader.execute(request)
          }
        }
      }
      .awaitAll()
  }

  private fun fetchText(url: String): String {
    val request = Request.Builder().url(url).get().build()
    okHttpClient.newCall(request).execute().use { response ->
      if (!response.isSuccessful) return ""
      return response.body?.string().orEmpty()
    }
  }

  private fun interleaveByTopic(articles: List<NewsArticle>): List<NewsArticle> {
    val byTopic = articles.groupBy { it.topic }
    val order = listOf(
      NewsTopic.WORLD,
      NewsTopic.TECH_AI,
      NewsTopic.MARKETS,
      NewsTopic.CLIMATE,
      NewsTopic.CULTURE,
    )
    val result = mutableListOf<NewsArticle>()
    val iterators = order.associateWith { (byTopic[it] ?: emptyList()).iterator() }
    var added = true
    while (added) {
      added = false
      for (topic in order) {
        val it = iterators[topic] ?: continue
        if (it.hasNext()) {
          result += it.next()
          added = true
        }
      }
    }
    return result
  }

  private fun SnapiArticleDto.toNewsArticle(index: Int): NewsArticle {
    val authorName = authors.firstOrNull()?.name?.takeIf { it.isNotBlank() } ?: newsSite
    val epoch = RssFeedParser.parseDateMillis(publishedAt)
    val inferredTopic = if (
      title.contains("climate", ignoreCase = true) ||
      title.contains("earth", ignoreCase = true) ||
      title.contains("solar", ignoreCase = true)
    ) {
      NewsTopic.CLIMATE
    } else {
      NewsTopic.TECH_AI
    }
    return RssFeedParser.buildArticleFromFeed(
      title = title,
      summary = summary,
      link = url,
      author = authorName,
      sourceName = newsSite,
      topic = inferredTopic,
      imageUrl = imageUrl?.replace("http://", "https://"),
      publishedEpochMillis = epoch,
      index = index,
    )
  }

  private fun HnHitDto.toNewsArticle(index: Int): NewsArticle? {
    val storyTitle = title?.takeIf { it.isNotBlank() } ?: return null
    val storyUrl = url?.takeIf { it.isNotBlank() }
      ?: "https://news.ycombinator.com/item?id=$objectID"
    val epoch = (createdAtEpoch ?: 0L) * 1000L
    val pts = points ?: 0
    val comments = numComments ?: 0
    val summary =
      "Trending on Hacker News ($pts points, $comments comments). Submitted by ${author ?: "community"}."
    return RssFeedParser.buildArticleFromFeed(
      title = storyTitle,
      summary = summary,
      link = storyUrl,
      author = author ?: "HN Contributor",
      sourceName = "Hacker News",
      topic = NewsTopic.TECH_AI,
      imageUrl = null,
      publishedEpochMillis = if (epoch > 0L) epoch else RssFeedParser.parseDateMillis(createdAt),
      index = index,
    )
  }
}

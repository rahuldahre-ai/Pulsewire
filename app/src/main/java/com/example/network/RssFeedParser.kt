package com.example.network

import android.util.Xml
import com.example.data.NewsArticle
import com.example.data.NewsTopic
import com.example.data.PulseWireImages
import java.io.StringReader
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import org.xmlpull.v1.XmlPullParser

data class RssFeedSpec(
  val url: String,
  val sourceName: String,
  val topic: NewsTopic,
)

object RssFeedParser {

  private val rfc1123Formats = listOf(
    "EEE, dd MMM yyyy HH:mm:ss Z",
    "EEE, dd MMM yyyy HH:mm:ss zzz",
    "dd MMM yyyy HH:mm:ss Z",
  )

  private val isoFormats = listOf(
    "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
    "yyyy-MM-dd'T'HH:mm:ss'Z'",
    "yyyy-MM-dd'T'HH:mm:ssXXX",
    "yyyy-MM-dd'T'HH:mm:ssZ",
  )

  fun parse(
    xmlContent: String,
    sourceName: String,
    topic: NewsTopic,
    maxItems: Int = 6,
  ): List<NewsArticle> {
    if (xmlContent.isBlank()) return emptyList()
    val results = mutableListOf<NewsArticle>()
    runCatching {
      val parser = Xml.newPullParser()
      parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
      parser.setInput(StringReader(xmlContent))

      var eventType = parser.eventType
      var insideItem = false
      var title = ""
      var description = ""
      var link = ""
      var pubDate = ""
      var author = ""
      var imageUrl = ""

      while (eventType != XmlPullParser.END_DOCUMENT && results.size < maxItems) {
        val tagName = parser.name?.lowercase(Locale.US) ?: ""
        when (eventType) {
          XmlPullParser.START_TAG -> {
            if (tagName == "item" || tagName == "entry") {
              insideItem = true
              title = ""
              description = ""
              link = ""
              pubDate = ""
              author = ""
              imageUrl = ""
            } else if (insideItem) {
              when (tagName) {
                "title" -> title = parser.nextTextSafe()
                "description", "summary", "content:encoded", "content" -> {
                  val raw = parser.nextTextSafe()
                  if (description.isBlank()) description = raw
                  if (imageUrl.isBlank()) {
                    extractImgFromHtml(raw)?.let { imageUrl = it }
                  }
                }
                "link" -> {
                  val href = parser.getAttributeValue(null, "href")
                  val text = parser.nextTextSafe()
                  if (link.isBlank()) {
                    link = href?.takeIf { it.isNotBlank() } ?: text
                  }
                }
                "pubdate", "published", "updated", "dc:date" -> {
                  if (pubDate.isBlank()) pubDate = parser.nextTextSafe()
                }
                "dc:creator", "author" -> {
                  val text = parser.nextTextSafe()
                  if (author.isBlank() && text.isNotBlank()) author = text
                }
                "media:thumbnail", "media:content", "enclosure" -> {
                  val mediaUrl = parser.getAttributeValue(null, "url")
                  val mediaType = parser.getAttributeValue(null, "type") ?: ""
                  if (imageUrl.isBlank() && !mediaUrl.isNullOrBlank() &&
                    (tagName != "enclosure" || mediaType.startsWith("image") || mediaUrl.contains(".jpg", true) || mediaUrl.contains(".png", true) || mediaUrl.contains(".webp", true))
                  ) {
                    imageUrl = mediaUrl
                  }
                }
              }
            }
          }
          XmlPullParser.END_TAG -> {
            if ((tagName == "item" || tagName == "entry") && insideItem) {
              insideItem = false
              val cleanTitle = cleanHtml(title)
              val cleanSummary = cleanHtml(description)
              if (cleanTitle.isNotBlank() && link.isNotBlank()) {
                val epoch = parseDateMillis(pubDate)
                results += buildArticleFromFeed(
                  title = cleanTitle,
                  summary = cleanSummary,
                  link = link.trim(),
                  author = cleanHtml(author).ifBlank { sourceName },
                  sourceName = sourceName,
                  topic = topic,
                  imageUrl = imageUrl.takeIf { it.startsWith("https://") || it.startsWith("http://") }
                    ?.replace("http://", "https://"),
                  publishedEpochMillis = epoch,
                  index = results.size,
                )
              }
            }
          }
        }
        eventType = parser.next()
      }
    }
    return results
  }

  fun buildArticleFromFeed(
    title: String,
    summary: String,
    link: String,
    author: String,
    sourceName: String,
    topic: NewsTopic,
    imageUrl: String?,
    publishedEpochMillis: Long,
    index: Int,
  ): NewsArticle {
    val cleanTitle = title.trim()
    val effectiveSummary = summary.trim().ifBlank {
      "Breaking dispatch from $sourceName covering the latest developments in ${topic.label}."
    }
    val id = "live_${sha1Short(link.ifBlank { cleanTitle })}"
    val authorClean = author.trim().ifBlank { sourceName }
    val initials = authorClean
      .split(" ", "-")
      .filter { it.isNotBlank() }
      .take(2)
      .joinToString("") { it.first().uppercaseChar().toString() }
      .ifBlank { "PW" }

    val resolvedImage = imageUrl?.takeIf { it.isNotBlank() } ?: fallbackImageForTopic(topic)
    val relativeTime = formatRelativeTime(publishedEpochMillis)
    val readMinutes = ((effectiveSummary.split(" ").size / 35) + 2).coerceIn(2, 6)
    val durationSec = (readMinutes * 55).coerceIn(110, 320)

    val paragraphs = buildList {
      add(effectiveSummary)
      add(
        "Reported by $sourceName ($authorClean). Tap Open Original Story below to read the complete publisher coverage and embedded reporting."
      )
    }

    val takeaways = listOf(
      effectiveSummary.split(". ").firstOrNull()?.trim()?.trimEnd('.')?.plus(".") ?: effectiveSummary,
      "Topic: ${topic.label} • Published $relativeTime by $sourceName.",
      "Available offline once bookmarked in Saved Stories.",
    )

    return NewsArticle(
      id = id,
      feedHeadlineLines = makeFeedHeadlineLines(cleanTitle),
      shortTitle = cleanTitle,
      fullTitle = cleanTitle,
      badgeLabel = "Live • ${topic.label}",
      topic = topic,
      summary = effectiveSummary,
      authorName = authorClean,
      authorInitials = initials,
      authorRole = sourceName,
      publishedAgo = relativeTime,
      readMinutes = readMinutes,
      savedAtLabel = "Saved today",
      imageUrl = resolvedImage,
      imageCaption = "$sourceName dispatch • $relativeTime",
      aspectHintTall = index % 2 == 0,
      takeaways = takeaways,
      paragraphs = paragraphs,
      quoteText = "“$cleanTitle”",
      quoteAttribution = "$sourceName • Live Wire",
      relatedIds = emptyList(),
      audioDurationSeconds = durationSec,
      audioEpisodeLabel = "Live Wire",
      audioScript = "$cleanTitle. From $sourceName. $effectiveSummary",
      isDeepDive = readMinutes >= 4,
      sizeMb = 3,
      sourceName = sourceName,
      sourceUrl = link,
      publishedEpochMillis = publishedEpochMillis,
      isLive = true,
    )
  }

  fun parseDateMillis(raw: String?): Long {
    if (raw.isNullOrBlank()) return System.currentTimeMillis()
    val trimmed = raw.trim()
    for (pattern in rfc1123Formats) {
      runCatching {
        val sdf = SimpleDateFormat(pattern, Locale.US)
        return sdf.parse(trimmed)?.time ?: continue
      }
    }
    for (pattern in isoFormats) {
      runCatching {
        val sdf = SimpleDateFormat(pattern, Locale.US).apply {
          timeZone = TimeZone.getTimeZone("UTC")
        }
        return sdf.parse(trimmed)?.time ?: continue
      }
    }
    return System.currentTimeMillis()
  }

  fun formatRelativeTime(epochMillis: Long): String {
    if (epochMillis <= 0L) return "Live"
    val diffMs = (System.currentTimeMillis() - epochMillis).coerceAtLeast(0L)
    val mins = diffMs / 60_000L
    val hours = mins / 60L
    val days = hours / 24L
    return when {
      mins < 2L -> "Just now"
      mins < 60L -> "${mins}m ago"
      hours < 24L -> "${hours}h ago"
      days < 7L -> "${days}d ago"
      else -> "Recent"
    }
  }

  fun fallbackImageForTopic(topic: NewsTopic): String = when (topic) {
    NewsTopic.WORLD -> PulseWireImages.NEWS_MASONRY_WORLD
    NewsTopic.MARKETS -> PulseWireImages.NEWS_MASONRY_MARKETS
    NewsTopic.CLIMATE -> PulseWireImages.NEWS_MASONRY_CLIMATE
    NewsTopic.CULTURE -> PulseWireImages.NEWS_BRIEFING_HERO
    NewsTopic.TECH_AI, NewsTopic.ALL -> PulseWireImages.NEWS_FEED_HERO
  }

  fun makeFeedHeadlineLines(title: String): List<String> {
    val words = title
      .replace(":", "")
      .replace("—", " ")
      .replace("-", " ")
      .split(Regex("\\s+"))
      .filter { it.isNotBlank() }
    if (words.isEmpty()) return listOf("BREAKING", "DISPATCH")
    val selected = words.take(4).map { it.uppercase(Locale.US) }
    return when {
      selected.size <= 2 -> selected
      selected.size == 3 -> listOf("${selected[0]} ${selected[1]}", selected[2])
      else -> listOf("${selected[0]} ${selected[1]}", "${selected[2]} ${selected[3]}")
    }
  }

  private fun XmlPullParser.nextTextSafe(): String {
    return runCatching { nextText() ?: "" }.getOrDefault("")
  }

  private fun extractImgFromHtml(html: String): String? {
    val regex = Regex("""<img[^>]+src=["']([^"']+)["']""", RegexOption.IGNORE_CASE)
    return regex.find(html)?.groupValues?.getOrNull(1)
  }

  private fun cleanHtml(raw: String): String {
    return raw
      .replace(Regex("<[^>]*>"), " ")
      .replace("&amp;", "&")
      .replace("&quot;", "\"")
      .replace("&#39;", "'")
      .replace("&apos;", "'")
      .replace("&lt;", "<")
      .replace("&gt;", ">")
      .replace("&nbsp;", " ")
      .replace("&#8217;", "’")
      .replace("&#8216;", "‘")
      .replace("&#8220;", "“")
      .replace("&#8221;", "”")
      .replace("&#8212;", "—")
      .replace(Regex("\\s+"), " ")
      .trim()
  }

  private fun sha1Short(input: String): String {
    val bytes = MessageDigest.getInstance("SHA-1").digest(input.toByteArray())
    return bytes.take(6).joinToString("") { "%02x".format(it) }
  }
}

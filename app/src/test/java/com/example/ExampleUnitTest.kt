package com.example

import com.example.data.NewsTopic
import com.example.data.PulseWireCatalog
import com.example.network.RssFeedParser
import com.example.ui.components.formatDuration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun catalogHasCompleteArticlesAndAudioScripts() {
    assertTrue(PulseWireCatalog.articles.size >= 6)
    PulseWireCatalog.articles.forEach { article ->
      assertTrue(article.fullTitle.isNotBlank())
      assertTrue(article.paragraphs.isNotEmpty())
      assertTrue(article.takeaways.isNotEmpty())
      assertTrue(article.audioScript.isNotBlank())
      assertTrue(article.imageUrl.startsWith("https://"))
    }
  }

  @Test
  fun topicAndDurationHelpersWork() {
    assertEquals("Tech & AI", NewsTopic.TECH_AI.label)
    assertEquals("05:00", formatDuration(300))
    assertEquals("01:18", formatDuration(78))
    assertEquals("silicon-shift", PulseWireCatalog.findById("unknown").id)
  }

  @Test
  fun liveHeadlineAndArticleBuilderWork() {
    val lines = RssFeedParser.makeFeedHeadlineLines("Global Markets Rally After Chip Surge")
    assertEquals(listOf("GLOBAL MARKETS", "RALLY AFTER"), lines)

    val built = RssFeedParser.buildArticleFromFeed(
      title = "Quantum Photonic Relay Deployed",
      summary = "Engineers deployed an optical satellite link over the Atlantic.",
      link = "https://example.org/quantum-relay",
      author = "Elena Vance",
      sourceName = "BBC Tech",
      topic = NewsTopic.TECH_AI,
      imageUrl = null,
      publishedEpochMillis = System.currentTimeMillis() - 600_000L,
      index = 0,
    )
    assertTrue(built.isLive)
    assertEquals("BBC Tech", built.sourceName)
    assertEquals("https://example.org/quantum-relay", built.sourceUrl)
    assertTrue(built.imageUrl.startsWith("https://"))
  }

  @Test
  fun savedFilterCoversAllTopicsAndRetainsSavedPoolArticles() {
    val liveSaved = RssFeedParser.buildArticleFromFeed(
      title = "Ocean Carbon Capture Ship Sets Sail",
      summary = "A zero-emission research vessel started ocean trials.",
      link = "https://example.org/ocean-carbon",
      author = "S. Patel",
      sourceName = "BBC Science",
      topic = NewsTopic.CLIMATE,
      imageUrl = null,
      publishedEpochMillis = System.currentTimeMillis(),
      index = 1,
    )
    val state = com.example.ui.PulseWireUiState(
      articles = PulseWireCatalog.articles,
      savedArticlesPool = listOf(liveSaved),
      savedIds = setOf(liveSaved.id),
      selectedSavedFilter = com.example.data.SavedFilter.CLIMATE,
    )
    assertEquals(listOf(liveSaved.id), state.filteredSavedArticles.map { it.id })
    assertTrue(com.example.data.SavedFilter.entries.any { it == com.example.data.SavedFilter.WORLD })
    assertTrue(com.example.data.SavedFilter.entries.any { it == com.example.data.SavedFilter.CULTURE })
  }

  @Test
  fun feedCategoryFilteringAndLiveOnlyEnforcement() {
    val worldLive = RssFeedParser.buildArticleFromFeed(
      title = "Diplomatic Summit Opens in Geneva",
      summary = "Envoys gathered to review maritime shipping corridors.",
      link = "https://example.org/geneva",
      author = "Reuters Wire",
      sourceName = "BBC World",
      topic = NewsTopic.WORLD,
      imageUrl = null,
      publishedEpochMillis = System.currentTimeMillis(),
      index = 0,
    )
    val cultureLive = RssFeedParser.buildArticleFromFeed(
      title = "Architectural Biennale Opens Timber Pavilion",
      summary = "Designers unveiled modular acoustic spaces for civic plazas.",
      link = "https://example.org/biennale",
      author = "Arts Desk",
      sourceName = "BBC Culture",
      topic = NewsTopic.CULTURE,
      imageUrl = null,
      publishedEpochMillis = System.currentTimeMillis(),
      index = 1,
    )
    val staticArticle = PulseWireCatalog.articles.first()

    val allState = com.example.ui.PulseWireUiState(
      articles = listOf(worldLive, cultureLive),
      savedArticlesPool = listOf(staticArticle, cultureLive),
      savedIds = setOf(staticArticle.id, cultureLive.id),
      selectedFeedTopic = NewsTopic.ALL,
    )
    assertEquals(listOf(worldLive.id, cultureLive.id), allState.filteredFeedArticles.map { it.id })
    assertEquals(listOf(cultureLive.id), allState.savedArticles.map { it.id })

    val cultureState = allState.copy(selectedFeedTopic = NewsTopic.CULTURE)
    assertEquals(listOf(cultureLive.id), cultureState.filteredFeedArticles.map { it.id })

    val marketsState = allState.copy(selectedFeedTopic = NewsTopic.MARKETS)
    assertTrue(marketsState.filteredFeedArticles.isEmpty())
  }
}

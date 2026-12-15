package com.example.data

object PulseWireImages {
  const val NEWS_FEED_HERO =
    "https://lh3.googleusercontent.com/aida/ALJJyrCLEwn3wmSWPVBODNlMecTApJgumX_pFg48C_PjLFyGrcbCz75kGc8RGhywVpVVECTmIIlK81vgqLdmYEWJb9prrphSV390MDd3ljr0EKbHT85OWmAtet64pXHSX3ox3UkTNwhY095Omm8knNjkr3ZNLXe4Q62f1FNIEUkxFe--mq88h7soVPIR2-vWdULCw8NEp_NPxWwFJC7XIOfnFSuO19QJK1bj7yCqKS_J-iSAOfdqUXVYCsRZlQ"
  const val NEWS_MASONRY_WORLD =
    "https://lh3.googleusercontent.com/aida/ALJJyrAZcCew5UUp2_npJXciH8CO35WoUfVUOhpTAHKc3kV4k5KMagouLhSNIgrKjMYv-iAmVzjYFEOCwI_f18zaLmwKzOkks4u9ulnlXxOIB7-tKMxDGEAJrxTWV3qaRGM8J66Czh0yoKd7fmD76kRHFi-4CHEzo4BjsP10Xcp0pHc32gDJreGzL-4Yoi0w6T43W_5m0OvDCxhylHnZj3qbis42diex13kqb6xh5ZowdOefMEUXn3o2cU4QyBwcpg"
  const val NEWS_MASONRY_MARKETS =
    "https://lh3.googleusercontent.com/aida/ALJJyrCHiZvgKyUD3CFS-eG3INB_tVVy_6hu3wkCxLbDd_-ZqW_ZCK8_eZB09KVyz35EJUumAIDrJxgRj8m1ISYEiq16LZykLPyw6Iq-KO6TEsu8Ib6auWz7GO5ihnkQt9wjnGL8aVTMvb8WPzDNnS4T0wK-ZcEO90YQlmiBbDmKtO7lKwVcc12I9H9kAmvAsu27sdNK-ne68iKi8e2ZAzj9q4ux4VFXoaII78vxfVhBRBcXqS6BxgoDSqVPy7F6rjlT"
  const val NEWS_MASONRY_TECH =
    "https://lh3.googleusercontent.com/aida/ALJJyrDzeUrUQWnA_akia9BhZOw4nt4bjv7KNW9iw0VDc1cGFzEpkwkrFJ4k-phzZRouLb3ujr8oUTwrCN5iqDoxB6Wt-_Fv_uM-g5tabqsrQ9M4y8sptdOAaF3Hg_P3g5qhNJ7l4ON3n4OUDh3uv1I_eX5wLNweMSKoj3aJC9RG1sUfXN8S3S1SYT6XXiaqD5mdigJpkpg-Kdnczkvs0mKw5f9r1D9VTvW856A5ybl6ce9KcTo_CT4btBegBcFEfw"
  const val NEWS_MASONRY_CLIMATE =
    "https://lh3.googleusercontent.com/aida/ALJJyrAn62nLzsEvRSxzD5rAHQugqnO8Ibz4JMy0jXN29zwV00vErNuieJfmAYP_nQsey9120OLEuLymdBO8oDhMT4Rq64PGFkz5C9BCi111Wss0dDarBoB7P_fWzX4kSEshZ7phC-6iLjFF1qP6vQHDhbPsFcgner0UobMg1M1X3vdv52fyDJXXVafbxOPrdDkCyA0q-wbI3lMrmGIYbCk_lKDT6HaG9IoxkDFT85RTTBfFdIrPWeYx4I9IRJ55W8o-qg"
  const val NEWS_BRIEFING_HERO =
    "https://lh3.googleusercontent.com/aida/ALJJyrCD9PRd1o0uMRc3ERZ9kRC75nXZv2ljMC1qxCd2tcrrz6Z8590HIYv5BpCTMVIc7XScwegLU8DB4glrf6kQmv_sshrx_Me4YD4TG_rc6pr5JfSkLq8CcbIRVmF-76qjtIKys4p7j8CqVtCwFSOsd_ptJl3-ubIswynzi4ZyvsU6CHb8ePfoZwilkfMT3jQvuF8piVfFELf9B59aeAeqwFwW0IHHwrSIJeRCRZVtpNa84vLtSgf6bHuS4KM26TI"
  const val PROFILE_AVATAR =
    "https://lh3.googleusercontent.com/aida/ALJJyrAVOyRDcbxkXkfBOqbz4B-rJrtz7Sfb_o2oBFU_ClRxh2jT6SguWysasodSkV2bngz24JS4Z4V_mBDRTF-PPHJrPiZAGAeJO3eB9Xan90fRg8vdQRwt8IxR9eMJK7qu10rxTn0r3B3n-NeC1RwCmfugkc_2MZJWTwR1OYeyEy7g6r0hvXSvFsgHy0Dl3Ds5L2VeDd6HmtJf1Il2YdsGp7n7cwshrzVVULTSN7ywS-E2bC61KAVjjFToiQ"
}

object PulseWireCatalog {

  val articles: List<NewsArticle> = listOf(
    NewsArticle(
      id = "silicon-shift",
      feedHeadlineLines = listOf("SILICON", "SHIFT"),
      shortTitle = "Silicon Shift: Photonic Chips",
      fullTitle = "Silicon Shift: Photonic Chips Shatter Neural Compute Benchmarks",
      badgeLabel = "Breaking • Tech",
      topic = NewsTopic.TECH_AI,
      summary = "Next-gen photonic chips shatter neural compute benchmarks as global labs race to deploy zero-latency AI infrastructure.",
      authorName = "Elena Vance",
      authorInitials = "EV",
      authorRole = "Senior Tech Correspondent",
      publishedAgo = "14m ago",
      readMinutes = 4,
      savedAtLabel = "Saved today",
      imageUrl = PulseWireImages.NEWS_FEED_HERO,
      imageCaption = "Optical interconnect racks inside the Zurich photonic compute facility during overnight benchmark trials.",
      aspectHintTall = true,
      takeaways = listOf(
        "Optical matrix multiplication cuts inference power draw by 68% compared to flagship silicon GPUs.",
        "Three hyperscale cloud providers have reserved initial wafer runs for Q3 regional cluster rollouts.",
        "Standardized optical packaging allows drop-in integration with existing liquid-cooled server racks.",
      ),
      paragraphs = listOf(
        "Inside a dimly lit testbed outside Zurich, engineers spent the past six months routing laser pulses through hair-thin silicon nitride waveguides. Overnight, their latest benchmark results sent ripples through the semiconductor sector: a commercial photonic co-processor sustained sub-millisecond transformer inference at less than a third of the thermal envelope of conventional copper-wired accelerators.",
        "For decades, moving electrons across dense silicon traces has been the silent bottleneck of high-performance computing. As model parameter counts climbed into the trillions, data centers began spending more energy shuffling weights between memory banks than performing actual arithmetic.",
        "Supply-chain analysts note that packaging yields—long the Achilles' heel of integrated photonics—crossed 91% in pilot fabrication this quarter. With cloud operators racing to meet regional energy caps, optical interconnects are shifting from lab curiosity to core infrastructure.",
      ),
      quoteText = "“Light doesn’t heat up a copper trace. Once you compute in the optical domain, latency stops scaling with rack distance.”",
      quoteAttribution = "Dr. Henrik Lindqvist, Chief Photonics Architect",
      relatedIds = listOf("chipmaker-surge", "orbital-transit"),
      audioDurationSeconds = 222,
      audioEpisodeLabel = "Dispatch 01",
      audioScript = "Silicon Shift. Next-generation photonic chips have shattered neural compute benchmarks in Zurich. Optical matrix multiplication cuts inference power draw by sixty-eight percent compared to flagship GPUs, while pilot wafer yields crossed ninety-one percent this quarter.",
      isDeepDive = true,
      sizeMb = 6,
    ),
    NewsArticle(
      id = "gridlock-at-dawn",
      feedHeadlineLines = listOf("GRIDLOCK", "AT DAWN"),
      shortTitle = "Gridlock at Dawn",
      fullTitle = "Gridlock at Dawn: Emergency Transit Talks Convene Across Three Capitals",
      badgeLabel = "World • Dispatch",
      topic = NewsTopic.WORLD,
      summary = "Overnight freight rail negotiations stall before sunrise as European and Pacific port authorities activate contingency corridors.",
      authorName = "Soren Lind",
      authorInitials = "SL",
      authorRole = "Global Corridors Desk",
      publishedAgo = "12m ago",
      readMinutes = 5,
      savedAtLabel = "Saved 2d ago",
      imageUrl = PulseWireImages.NEWS_MASONRY_WORLD,
      imageCaption = "Automated gantry sensors monitor early-morning commuter and freight junctions amid heavy rainfall.",
      aspectHintTall = true,
      takeaways = listOf(
        "Automated rail dispatchers rerouted 42% of overnight container volume to coastal intermodal hubs.",
        "Municipal transit ministries agreed on temporary toll waivers through Friday evening.",
        "Cold-chain pharmaceutical shipments retain priority lane clearance across border checkpoints.",
      ),
      paragraphs = listOf(
        "Before rush hour broke over rain-slicked avenues, emergency coordinators opened a joint telemetry room linking three metropolitan transit authorities. Sensor feeds showed container backlogs rippling outward from central rail yards after overnight signaling talks ended without a binding schedule.",
        "Rather than waiting for manual detours, city mobility networks shifted traffic-light timing and dynamic freight lanes in real time. Commuter ferries and electric rapid-bus corridors absorbed early morning overflow with minimal delays.",
        "Diplomats reconvening at noon say both labor syndicates and automated logistics operators have tabled a draft framework centered on predictive shift scheduling and grid resilience guarantees.",
      ),
      quoteText = "“When freight corridors stall, urban mobility has thirty minutes to adapt before commuter arteries lock up.”",
      quoteAttribution = "Claire Moreau, Metropolitan Transit Director",
      relatedIds = listOf("metro-energy", "morning-brief"),
      audioDurationSeconds = 245,
      audioEpisodeLabel = "World Brief",
      audioScript = "Gridlock at Dawn. Emergency transit talks have convened across three capitals after overnight freight negotiations stalled. Automated dispatchers rerouted forty-two percent of container traffic while commuter corridors stayed open.",
      isDeepDive = false,
      sizeMb = 4,
    ),
    NewsArticle(
      id = "chipmaker-surge",
      feedHeadlineLines = listOf("CHIPMAKER", "SURGE"),
      shortTitle = "Chipmaker Surge",
      fullTitle = "Chipmaker Surge Lifts Asia Tech Indexes to Fresh Multi-Year Highs",
      badgeLabel = "Markets • Rally",
      topic = NewsTopic.MARKETS,
      summary = "Foundry order books fill through late 2027 as sovereign AI labs and edge-device makers lock in 2-nanometer wafer allocations.",
      authorName = "Marcus Chen",
      authorInitials = "MC",
      authorRole = "Markets & Semiconductors",
      publishedAgo = "28m ago",
      readMinutes = 3,
      savedAtLabel = "Saved yesterday",
      imageUrl = PulseWireImages.NEWS_MASONRY_MARKETS,
      imageCaption = "Institutional trading desks track semiconductor futures following Tokyo and Taipei market opens.",
      aspectHintTall = false,
      takeaways = listOf(
        "Leading Asian semiconductor indices climbed 4.6% in the first hour of morning trading.",
        "High-bandwidth memory suppliers raised full-year capital expenditure guidance by $9 billion.",
        "Equipment makers reported record backlog for EUV lithography and wafer-bonding tools.",
      ),
      paragraphs = listOf(
        "Trading floors in Tokyo, Seoul, and Taipei lit up in green within minutes of the opening bell as institutional funds rotated aggressively back into advanced foundry and packaging equities. Volume in semiconductor exchange-traded funds ran nearly triple the thirty-day average.",
        "The catalyst came from overnight supply-chain disclosures showing 2-nanometer wafer capacity essentially sold out for the next six quarters. Beyond hyperscale cloud buyers, robotics and automotive compute consortia stepped forward with multi-year prepayments.",
        "Fixed-income strategists cautioned that higher capital intensity could pressure short-term free cash flow, yet equity analysts overwhelmingly upgraded gross-margin forecasts on tighter packaging pricing power.",
      ),
      quoteText = "“Packaging and memory bandwidth—not raw transistor count—now dictate who captures margin across the AI hardware cycle.”",
      quoteAttribution = "Marcus Chen, PulseWire Markets Editor",
      relatedIds = listOf("silicon-shift", "morning-brief"),
      audioDurationSeconds = 175,
      audioEpisodeLabel = "Markets Pulse",
      audioScript = "Chipmaker Surge. Asian semiconductor stocks jumped four point six percent at the open after foundries disclosed two-nanometer capacity is booked for six quarters. Memory suppliers raised capital spending guidance by nine billion dollars.",
      isDeepDive = false,
      sizeMb = 3,
    ),
    NewsArticle(
      id = "orbital-transit",
      feedHeadlineLines = listOf("ORBITAL", "TRANSIT"),
      shortTitle = "Orbital Transit",
      fullTitle = "Orbital Transit: Reusable Heavy Booster Clears Night-Window Telemetry Check",
      badgeLabel = "Tech • Aerospace",
      topic = NewsTopic.TECH_AI,
      summary = "A rapid-turnaround launch vehicle completes cryogenic dress rehearsal, opening a 14-day cadence for low-earth optical relay satellites.",
      authorName = "Elena Vance",
      authorInitials = "EV",
      authorRole = "Senior Tech Correspondent",
      publishedAgo = "1h ago",
      readMinutes = 4,
      savedAtLabel = "Saved 2d ago",
      imageUrl = PulseWireImages.NEWS_MASONRY_TECH,
      imageCaption = "Pad floodlights illuminate cryogenic venting plumes hours ahead of the orbital relay window.",
      aspectHintTall = true,
      takeaways = listOf(
        "Methane-oxygen booster turnaround dropped to 46 hours between static fire and pad integration.",
        "Next-gen laser crosslink satellites promise 40% lower transoceanic routing latency.",
        "Autonomous flight termination software passed final certification under coastal weather rules.",
      ),
      paragraphs = listOf(
        "Against a slate-black coastal sky, vapor plumes drifted across the launch apron as flight controllers wrapped up a flawless cryogenic propellant load. Telemetry confirmed every turbopump valve and thermal tile held pressure within narrow flight margins.",
        "The mission carries thirty-six optical mesh satellites designed to bounce encrypted laser packets directly between orbital planes—bypassing congested undersea fiber landing stations during peak market hours.",
        "Aerospace economists note that cutting pad refurbishment below forty-eight hours turns orbital launch from bespoke expedition into scheduled logistics.",
      ),
      quoteText = "“When booster turnaround resembles commercial aviation, orbital bandwidth becomes a utility rather than a luxury.”",
      quoteAttribution = "Nadia Okafor, Orbital Systems Lead",
      relatedIds = listOf("silicon-shift", "metro-energy"),
      audioDurationSeconds = 205,
      audioEpisodeLabel = "Tech Dispatch",
      audioScript = "Orbital Transit. A reusable heavy booster cleared its overnight cryogenic rehearsal with a forty-six hour turnaround. Thirty-six laser relay satellites are slated to cut transoceanic routing latency by forty percent.",
      isDeepDive = true,
      sizeMb = 5,
    ),
    NewsArticle(
      id = "metro-energy",
      feedHeadlineLines = listOf("METRO", "ENERGY"),
      shortTitle = "Metro Energy",
      fullTitle = "Metro Energy Grid Hits Milestone With 72-Hour Continuous Clean Baseload",
      badgeLabel = "Climate • Grid",
      topic = NewsTopic.CLIMATE,
      summary = "Offshore wind arrays paired with iron-air utility storage sustain 14 million residents across three consecutive days without fossil peaking.",
      authorName = "Priya Nair",
      authorInitials = "PN",
      authorRole = "Climate & Infrastructure",
      publishedAgo = "2h ago",
      readMinutes = 6,
      savedAtLabel = "Saved 3d ago",
      imageUrl = PulseWireImages.NEWS_MASONRY_CLIMATE,
      imageCaption = "North Sea offshore turbine arrays feed high-voltage DC interconnectors into coastal substations.",
      aspectHintTall = false,
      takeaways = listOf(
        "Multi-day iron-air battery banks bridged calm wind intervals without gas peaker activation.",
        "Wholesale spot electricity prices stabilized 29% below the five-year seasonal average.",
        "AI load-forecasting shaved evening peak demand by coordinating EV smart-charging.",
      ),
      paragraphs = listOf(
        "Grid operators in the northern coastal corridor marked a quiet inflection point at midnight: seventy-two unbroken hours where every industrial smelter, transit line, and residential block ran exclusively on offshore wind, tidal turbines, and grid-scale storage.",
        "Until recently, multi-day lulls in North Sea wind forced utilities to keep gas turbines idling on standby. This week, newly commissioned iron-air battery clusters discharged steadily for nineteen hours straight at a fraction of lithium-ion capital costs.",
        "Energy planners from four neighboring states arrived Friday to audit the substation telemetry, signaling faster permitting for long-duration storage across industrial ports.",
      ),
      quoteText = "“Solving the three-day wind lull changes the economics of an entire coastline.”",
      quoteAttribution = "Priya Nair, Climate Infrastructure Desk",
      relatedIds = listOf("gridlock-at-dawn", "morning-brief"),
      audioDurationSeconds = 250,
      audioEpisodeLabel = "Climate Watch",
      audioScript = "Metro Energy. Coastal utilities have sustained seventy-two consecutive hours of clean baseload for fourteen million residents. Long-duration iron-air batteries bridged wind lulls and lowered wholesale power prices by twenty-nine percent.",
      isDeepDive = true,
      sizeMb = 5,
    ),
    NewsArticle(
      id = "morning-brief",
      feedHeadlineLines = listOf("THE 5-MIN", "BRIEF"),
      shortTitle = "The 5-Minute Morning Brief",
      fullTitle = "The 5-Minute Morning Brief: Photonic Chips, Asian Rallies & Clean Baseload",
      badgeLabel = "Daily Digest",
      topic = NewsTopic.TECH_AI,
      summary = "Everything moving technology, global markets, and infrastructure before your first espresso—curated and narrated in five minutes.",
      authorName = "Elena Vance",
      authorInitials = "EV",
      authorRole = "Host & Executive Editor",
      publishedAgo = "Today • 7:00 AM",
      readMinutes = 5,
      savedAtLabel = "Saved 4d ago",
      imageUrl = PulseWireImages.NEWS_BRIEFING_HERO,
      imageCaption = "PulseWire's central broadcast desk compiles overnight wire dispatches from Zurich, Tokyo, and San Francisco.",
      aspectHintTall = false,
      takeaways = listOf(
        "Photonic inference processors clear 91% pilot yield, unlocking 68% energy savings.",
        "Asian chipmakers rally 4.6% on booked-out 2-nanometer foundry allocations.",
        "Northern coastal grid completes 72-hour clean baseload run with iron-air storage.",
      ),
      paragraphs = listOf(
        "Good morning, and welcome to Episode 42 of PulseWire's Five-Minute Morning Brief. Overnight, three structural shifts converged across compute hardware, capital markets, and electric infrastructure.",
        "First, in Zurich, optical computing moved decisively out of research labs as commercial photonic accelerators beat copper-wired GPUs on both latency and watts per token. Hours later, Tokyo and Taipei chipmakers surged after confirming advanced wafer lines are spoken for through late next year.",
        "Finally, while transit negotiators worked through dawn storms in Europe, northern coastal grids proved multi-day clean baseload is no longer theoretical—sustaining fourteen million people for three straight days on wind and iron-air storage.",
      ),
      quoteText = "“Efficiency—whether in light-based silicon or multi-day grid storage—is the defining story of this quarter.”",
      quoteAttribution = "Elena Vance, PulseWire Morning Brief",
      relatedIds = listOf("silicon-shift", "chipmaker-surge"),
      audioDurationSeconds = 300,
      audioEpisodeLabel = "Episode 42",
      audioScript = "Welcome to Episode 42 of The Five-Minute Morning Brief on PulseWire, narrated by Elena Vance. Overnight, photonic compute chips shattered neural benchmarks in Zurich with sixty-eight percent lower power draw. Meanwhile, Asian chipmakers rallied four point six percent on full two-nanometer order books, and northern coastal utilities completed seventy-two continuous hours of clean energy baseload.",
      isDeepDive = false,
      sizeMb = 7,
    ),
    NewsArticle(
      id = "kinetic-soundscapes",
      feedHeadlineLines = listOf("KINETIC", "SOUND"),
      shortTitle = "Acoustic Architecture",
      fullTitle = "Acoustic Architecture: Why Spatial Audio Halls Are Replacing Glass Auditoriums",
      badgeLabel = "Culture • Design",
      topic = NewsTopic.CULTURE,
      summary = "Concert engineers and urban planners blend timber resonators with adaptive micro-arrays to restore warmth to public spaces.",
      authorName = "Julian Park",
      authorInitials = "JP",
      authorRole = "Culture & Design Critic",
      publishedAgo = "3h ago",
      readMinutes = 5,
      savedAtLabel = "Saved 5d ago",
      imageUrl = PulseWireImages.NEWS_BRIEFING_HERO,
      imageCaption = "Precision timber baffles tuned for sub-millisecond acoustic reflections inside modern listening rooms.",
      aspectHintTall = true,
      takeaways = listOf(
        "Curved laminated-ash wall baffles eliminate harsh high-frequency slap echo without heavy drapes.",
        "Subtle directional speaker arrays tailor speech clarity to each seating tier.",
        "Cultural districts report 34% higher attendance at intimate live-scored journalism events.",
      ),
      paragraphs = listOf(
        "For twenty years, flagship civic halls favored gleaming floor-to-ceiling glass—stunning in architectural renderings, punishing for human ears. A new wave of acoustic designers is quietly dismantling that orthodoxy with sculpted timber and hidden wave-field synthesis.",
        "By modeling sound reflections alongside structural loads from day one, architects are creating gathering spaces where an unamplified string quartet or a quiet interview carries effortlessly to the back balcony.",
        "From independent listening bars in Kyoto to modular civic theaters in Copenhagen, physical acoustics are emerging as an antidote to screen fatigue.",
      ),
      quoteText = "“When a room feels calm to the ear, people stay twice as long and actually listen to one another.”",
      quoteAttribution = "Julian Park, PulseWire Culture Desk",
      relatedIds = listOf("morning-brief", "silicon-shift"),
      audioDurationSeconds = 210,
      audioEpisodeLabel = "Culture Essay",
      audioScript = "Acoustic Architecture. Spatial audio halls built from sculpted timber are replacing resonant glass auditoriums across major cities, improving speech clarity and reviving live-scored cultural events.",
      isDeepDive = true,
      sizeMb = 4,
    ),
  )

  val defaultSavedIds = setOf(
    "silicon-shift",
    "chipmaker-surge",
    "gridlock-at-dawn",
    "metro-energy",
    "morning-brief",
  )

  val defaultOfflineIds = setOf(
    "silicon-shift",
    "chipmaker-surge",
    "metro-energy",
  )

  val allAvailableBeats = listOf(
    "Tech & AI",
    "Markets",
    "World",
    "Climate",
    "Culture",
    "Aerospace",
  )

  val defaultFollowedBeats = setOf(
    "Tech & AI",
    "Markets",
    "World",
    "Climate",
  )

  private var dynamicArticles: Map<String, NewsArticle> = emptyMap()

  fun updateDynamicArticles(items: List<NewsArticle>) {
    dynamicArticles = items.associateBy { it.id }
  }

  fun findDynamicById(id: String): NewsArticle? = dynamicArticles[id]

  fun findById(id: String): NewsArticle =
    dynamicArticles[id] ?: articles.firstOrNull { it.id == id } ?: articles.first()

  fun upNextFor(currentId: String): List<NewsArticle> {
    val pool = if (dynamicArticles.isNotEmpty()) dynamicArticles.values.toList() else articles
    return pool.filter { it.id != currentId && it.id != "kinetic-soundscapes" }.take(3)
  }
}

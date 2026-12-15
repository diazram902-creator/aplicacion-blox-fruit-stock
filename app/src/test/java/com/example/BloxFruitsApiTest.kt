package com.example

import com.example.data.model.BloxFruit
import com.example.data.model.FruitRarity
import com.example.data.model.StockSnapshot
import com.example.data.remote.normalizeFruitKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BloxFruitsApiTest {

    @Test
    fun normalizeFruitKey_stripsSpacesAndSuffix() {
        assertEquals("kitsune", normalizeFruitKey("Kitsune Fruit"))
        assertEquals("dough", normalizeFruitKey(" Dough "))
        assertEquals("dragon", normalizeFruitKey("Dragon-Fruit"))
    }

    @Test
    fun fruitRarity_mapsCaseInsensitiveStrings() {
        assertEquals(FruitRarity.MYTHICAL, FruitRarity.fromRaw("Mythical"))
        assertEquals(FruitRarity.LEGENDARY, FruitRarity.fromRaw("legendary"))
        assertEquals(FruitRarity.RARE, FruitRarity.fromRaw("Rare"))
        assertEquals(FruitRarity.UNCOMMON, FruitRarity.fromRaw("Uncommon"))
        assertEquals(FruitRarity.COMMON, FruitRarity.fromRaw("Common"))
    }

    @Test
    fun stockSnapshot_filtersNormalAndMirageCorrectly() {
        val light = BloxFruit(
            id = "light",
            name = "Light",
            rarity = FruitRarity.RARE,
            beliPrice = 650000L,
            robuxPrice = 1100L,
            imageUrl = null,
            fruitType = "Elemental",
            inNormalStock = true,
            inMirageStock = false
        )
        val kitsune = BloxFruit(
            id = "kitsune",
            name = "Kitsune",
            rarity = FruitRarity.MYTHICAL,
            beliPrice = 8000000L,
            robuxPrice = 4000L,
            imageUrl = null,
            fruitType = "Beast",
            inNormalStock = false,
            inMirageStock = true
        )
        val snapshot = StockSnapshot(allFruits = listOf(light, kitsune))

        assertEquals(1, snapshot.normalFruits.size)
        assertEquals("Light", snapshot.normalFruits.first().name)
        assertEquals(1, snapshot.mirageFruits.size)
        assertEquals("Kitsune", snapshot.mirageFruits.first().name)
        assertTrue(light.isAvailableAnywhere)
    }

    @Test
    fun parseStockFromHtmlOrText_extractsNormalAndMirageWithoutFalsePositives() {
        val sampleHtml = """
            <html>
              <body>
                <header>Toggle Dark mode • Light theme • Control panel</header>
                <section>
                  <h2>Normal Stock</h2>
                  <div><span>Rocket</span><span>$5,000</span></div>
                  <div><span>Light</span><span>$650,000</span></div>
                </section>
                <section>
                  <h2>Mirage Stock</h2>
                  <div><span>Buddha</span><span>$1,200,000</span></div>
                  <div><span>Kitsune</span><span>$8,000,000</span></div>
                </section>
                <section>
                  <h2>Previous Stock</h2>
                  <div><span>Dough</span><span>$2,800,000</span></div>
                </section>
              </body>
            </html>
        """.trimIndent()

        val client = com.example.data.remote.BloxFruitsApiClient()
        val parsed = client.parseStockFromHtmlOrText(sampleHtml)

        assertEquals(listOf("Rocket", "Light"), parsed.normalFruits.map { it.name })
        assertEquals(5000L, parsed.normalFruits[0].beliPrice)
        assertEquals(650000L, parsed.normalFruits[1].beliPrice)
        assertEquals(listOf("Buddha", "Kitsune"), parsed.mirageFruits.map { it.name })
        assertEquals(8000000L, parsed.mirageFruits[1].beliPrice)
    }

    @Test
    fun extractWikiFruitMatchAndScore_prefersFruitIconsOverMoves() {
        val client = com.example.data.remote.BloxFruitsApiClient()

        val kitsune = client.extractWikiFruitMatchAndScore("File:Kitsune_Fruit.png")
        assertEquals("kitsune" to 100, kitsune)

        val dragonEast = client.extractWikiFruitMatchAndScore("File:Dragon_(East)_Fruit.png")
        assertEquals("dragon" to 100, dragonEast)

        val moveScreenshot = client.extractWikiFruitMatchAndScore("File:Kitsune_Awakened_Showcase.png")
        assertEquals(null, moveScreenshot)

        val fallbackUrl = client.buildWikiSpecialFilePathUrl("T-Rex")
        assertEquals("https://blox-fruits.fandom.com/wiki/Special:FilePath/T-Rex_Fruit.png", fallbackUrl)
    }

    @Test
    fun parseNumericAny_handlesDecimalsSuffixesAndCurrencies() {
        val client = com.example.data.remote.BloxFruitsApiClient()
        assertEquals(1200000L, client.parseNumericAny("1,200,000.00"))
        assertEquals(5000L, client.parseNumericAny("$5,000.50"))
        assertEquals(8000000L, client.parseNumericAny("8M"))
        assertEquals(650000L, client.parseNumericAny("650k"))
        assertEquals(2500L, client.parseNumericAny("R$ 2,500"))
    }

    @Test
    fun cleanFandomCdnUrl_normalizesProtocolRelativeAndHttpUrls() {
        val client = com.example.data.remote.BloxFruitsApiClient()
        assertEquals(
            "https://static.wikia.nocookie.net/blox-fruits/images/a/ab/Kitsune_Fruit.png/revision/latest?cb=123",
            client.cleanFandomCdnUrl("//static.wikia.nocookie.net/blox-fruits/images/a/ab/Kitsune_Fruit.png/revision/latest?cb=123")
        )
        assertEquals(
            "https://static.wikia.nocookie.net/blox-fruits/images/a/ab/Light_Fruit.png",
            client.cleanFandomCdnUrl("http://static.wikia.nocookie.net/blox-fruits/images/a/ab/Light_Fruit.png")
        )
    }

    @Test
    fun canonicalFruitNames_containsCoreCatalogFruits() {
        val names = com.example.data.remote.BloxFruitsApiClient.canonicalFruitNames()
        assertTrue(names.size >= 35)
        assertTrue("Kitsune" in names)
        assertTrue("Buddha" in names)
        assertTrue("Light" in names)
    }
}

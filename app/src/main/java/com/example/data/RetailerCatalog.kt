package com.example.data

import android.net.Uri

object RetailerCatalog {

    val platforms: List<RetailerPlatform> = listOf(
        RetailerPlatform(
            id = "amazon",
            name = "Amazon",
            domain = "amazon.com",
            accentHex = 0xFFFF9900,
            commissionRatePct = 3.0,
            shippingNote = "Free Prime 1–2 day",
            buildSearchUrl = { query, tag ->
                val encoded = Uri.encode(query)
                val suffix = if (tag.isNotBlank()) "&tag=${Uri.encode(tag)}" else ""
                "https://www.amazon.com/s?k=$encoded$suffix"
            }
        ),
        RetailerPlatform(
            id = "bestbuy",
            name = "Best Buy",
            domain = "bestbuy.com",
            accentHex = 0xFF0046BE,
            commissionRatePct = 1.5,
            shippingNote = "Free pickup in 1 hr",
            buildSearchUrl = { query, tag ->
                val encoded = Uri.encode(query)
                val suffix = if (tag.isNotBlank()) "&ref=${Uri.encode(tag)}" else ""
                "https://www.bestbuy.com/site/searchpage.jsp?st=$encoded$suffix"
            }
        ),
        RetailerPlatform(
            id = "walmart",
            name = "Walmart",
            domain = "walmart.com",
            accentHex = 0xFF0071CE,
            commissionRatePct = 4.0,
            shippingNote = "Free $35+ delivery",
            buildSearchUrl = { query, tag ->
                val encoded = Uri.encode(query)
                val suffix = if (tag.isNotBlank()) "&athcpid=${Uri.encode(tag)}" else ""
                "https://www.walmart.com/search?q=$encoded$suffix"
            }
        ),
        RetailerPlatform(
            id = "target",
            name = "Target",
            domain = "target.com",
            accentHex = 0xFFCC0000,
            commissionRatePct = 3.5,
            shippingNote = "Free 2-day $35+",
            buildSearchUrl = { query, _ ->
                "https://www.target.com/s?searchTerm=${Uri.encode(query)}"
            }
        ),
        RetailerPlatform(
            id = "ebay",
            name = "eBay",
            domain = "ebay.com",
            accentHex = 0xFFE53238,
            commissionRatePct = 2.5,
            shippingNote = "New & refurbished",
            buildSearchUrl = { query, tag ->
                val encoded = Uri.encode(query)
                val suffix = if (tag.isNotBlank()) "&campid=${Uri.encode(tag)}" else ""
                "https://www.ebay.com/sch/i.html?_nkw=$encoded$suffix"
            }
        ),
        RetailerPlatform(
            id = "newegg",
            name = "Newegg",
            domain = "newegg.com",
            accentHex = 0xFFF26C21,
            commissionRatePct = 2.0,
            shippingNote = "Tech bundles",
            buildSearchUrl = { query, _ ->
                "https://www.newegg.com/p/pl?d=${Uri.encode(query)}"
            }
        ),
        RetailerPlatform(
            id = "gshopping",
            name = "Google Shopping",
            domain = "shopping.google.com",
            accentHex = 0xFF059669,
            commissionRatePct = 0.0,
            shippingNote = "Cross-web index",
            buildSearchUrl = { query, _ ->
                "https://www.google.com/search?tbm=shop&q=${Uri.encode(query)}"
            }
        )
    )

    val categories: List<String> = listOf("All", "Audio", "Laptops", "Phones", "Gaming", "Home", "Wearables")

    val trendingQueries: List<String> = listOf(
        "Sony WH-1000XM5",
        "AirPods Pro 2",
        "iPad Air M2",
        "Dyson V15",
        "PS5 Slim",
        "Garmin Fenix 8"
    )

    fun tagForPlatform(platformId: String, profile: UserProfile?): String = when (platformId) {
        "amazon" -> profile?.amazonTag ?: "pricescout-20"
        "bestbuy" -> profile?.bestBuyTag ?: ""
        "walmart" -> profile?.walmartTag ?: ""
        "ebay" -> profile?.ebayTag ?: ""
        else -> ""
    }

    fun buildPlatformUrl(platformId: String, query: String, profile: UserProfile?): String {
        val platform = platforms.firstOrNull { it.id == platformId }
            ?: return "https://www.google.com/search?tbm=shop&q=${Uri.encode(query)}"
        return platform.buildSearchUrl(query, tagForPlatform(platformId, profile))
    }

    fun commissionRateForStore(storeName: String): Double {
        return platforms.firstOrNull { it.name.equals(storeName, ignoreCase = true) }?.commissionRatePct ?: 2.5
    }

    // Reference showcase catalog illustrating multi-platform price comparison & history charts.
    // Every outbound button opens the live retailer search page for real-time verification.
    val referenceProducts: List<CatalogProduct> = listOf(
        CatalogProduct(
            id = "sony_wh1000xm5",
            title = "Sony WH-1000XM5 Wireless",
            brand = "Sony",
            category = "Audio",
            subtitle = "Active noise canceling · 30 hr battery · Multipoint BT",
            msrpCents = 39999,
            rating = 4.8,
            reviewCount = 14820,
            offers = listOf(
                CatalogOffer("walmart", "Walmart", 29400, 0, couponCode = "SAVE10", deliveryEta = "2-day", commissionRatePct = 4.0),
                CatalogOffer("amazon", "Amazon", 29800, 0, deliveryEta = "Tomorrow", commissionRatePct = 3.0),
                CatalogOffer("ebay", "eBay", 28999, 999, inStock = true, deliveryEta = "4–6 days", commissionRatePct = 2.5),
                CatalogOffer("bestbuy", "Best Buy", 32999, 0, deliveryEta = "1 hr pickup", commissionRatePct = 1.5),
                CatalogOffer("target", "Target", 34999, 0, deliveryEta = "2-day", commissionRatePct = 3.5)
            ),
            history90d = listOf(
                PricePoint(0, 39999), PricePoint(15, 37800), PricePoint(30, 34800),
                PricePoint(45, 35900), PricePoint(60, 32900), PricePoint(75, 30500),
                PricePoint(90, 29400)
            )
        ),
        CatalogProduct(
            id = "airpods_pro_2_usbc",
            title = "Apple AirPods Pro (2nd Gen)",
            brand = "Apple",
            category = "Audio",
            subtitle = "USB-C MagSafe case · H2 chip · Adaptive audio",
            msrpCents = 24900,
            rating = 4.9,
            reviewCount = 38410,
            offers = listOf(
                CatalogOffer("amazon", "Amazon", 18999, 0, deliveryEta = "Tomorrow", commissionRatePct = 3.0),
                CatalogOffer("target", "Target", 19999, 0, couponCode = "CIRCLE5", deliveryEta = "2-day", commissionRatePct = 3.5),
                CatalogOffer("walmart", "Walmart", 19900, 0, deliveryEta = "2-day", commissionRatePct = 4.0),
                CatalogOffer("bestbuy", "Best Buy", 20999, 0, deliveryEta = "1 hr pickup", commissionRatePct = 1.5)
            ),
            history90d = listOf(
                PricePoint(0, 24900), PricePoint(15, 22900), PricePoint(30, 19999),
                PricePoint(45, 21900), PricePoint(60, 19900), PricePoint(75, 19499),
                PricePoint(90, 18999)
            )
        ),
        CatalogProduct(
            id = "macbook_air_m3_13",
            title = "MacBook Air 13\" M3 (16GB)",
            brand = "Apple",
            category = "Laptops",
            subtitle = "256GB SSD · Liquid Retina · 18 hr battery",
            msrpCents = 109900,
            rating = 4.9,
            reviewCount = 6210,
            sponsored = true,
            offers = listOf(
                CatalogOffer("bestbuy", "Best Buy", 89900, 0, deliveryEta = "1 hr pickup", sponsored = true, commissionRatePct = 1.5),
                CatalogOffer("amazon", "Amazon", 92900, 0, deliveryEta = "Tomorrow", commissionRatePct = 3.0),
                CatalogOffer("walmart", "Walmart", 94900, 0, deliveryEta = "3-day", commissionRatePct = 4.0),
                CatalogOffer("target", "Target", 99900, 0, deliveryEta = "2-day", commissionRatePct = 3.5)
            ),
            history90d = listOf(
                PricePoint(0, 109900), PricePoint(15, 104900), PricePoint(30, 99900),
                PricePoint(45, 97900), PricePoint(60, 94900), PricePoint(75, 92900),
                PricePoint(90, 89900)
            )
        ),
        CatalogProduct(
            id = "pixel_9_pro_128",
            title = "Google Pixel 9 Pro 128GB",
            brand = "Google",
            category = "Phones",
            subtitle = "Unlocked · 6.3\" Super Actua OLED · Triple camera",
            msrpCents = 99900,
            rating = 4.7,
            reviewCount = 4190,
            offers = listOf(
                CatalogOffer("amazon", "Amazon", 79900, 0, couponCode = "CLIP50", deliveryEta = "Tomorrow", commissionRatePct = 3.0),
                CatalogOffer("bestbuy", "Best Buy", 84900, 0, deliveryEta = "Same day", commissionRatePct = 1.5),
                CatalogOffer("target", "Target", 87900, 0, deliveryEta = "2-day", commissionRatePct = 3.5),
                CatalogOffer("ebay", "eBay", 78900, 1299, deliveryEta = "5-day", commissionRatePct = 2.5)
            ),
            history90d = listOf(
                PricePoint(0, 99900), PricePoint(15, 94900), PricePoint(30, 89900),
                PricePoint(45, 89900), PricePoint(60, 84900), PricePoint(75, 82900),
                PricePoint(90, 79900)
            )
        ),
        CatalogProduct(
            id = "nintendo_switch_oled",
            title = "Nintendo Switch OLED",
            brand = "Nintendo",
            category = "Gaming",
            subtitle = "7\" OLED screen · 64GB storage · Dock included",
            msrpCents = 34999,
            rating = 4.8,
            reviewCount = 21340,
            offers = listOf(
                CatalogOffer("walmart", "Walmart", 29900, 0, deliveryEta = "2-day", commissionRatePct = 4.0),
                CatalogOffer("target", "Target", 31999, 0, deliveryEta = "2-day", commissionRatePct = 3.5),
                CatalogOffer("amazon", "Amazon", 31500, 0, deliveryEta = "Tomorrow", commissionRatePct = 3.0),
                CatalogOffer("bestbuy", "Best Buy", 34999, 0, deliveryEta = "1 hr pickup", commissionRatePct = 1.5)
            ),
            history90d = listOf(
                PricePoint(0, 34999), PricePoint(15, 34999), PricePoint(30, 32999),
                PricePoint(45, 31999), PricePoint(60, 30900), PricePoint(75, 30400),
                PricePoint(90, 29900)
            )
        ),
        CatalogProduct(
            id = "ps5_slim_digital",
            title = "PlayStation 5 Slim Digital",
            brand = "Sony",
            category = "Gaming",
            subtitle = "1TB NVMe SSD · 4K 120Hz · DualSense controller",
            msrpCents = 44999,
            rating = 4.8,
            reviewCount = 9730,
            offers = listOf(
                CatalogOffer("walmart", "Walmart", 37400, 0, deliveryEta = "2-day", commissionRatePct = 4.0),
                CatalogOffer("amazon", "Amazon", 37999, 0, deliveryEta = "Tomorrow", commissionRatePct = 3.0),
                CatalogOffer("bestbuy", "Best Buy", 39999, 0, deliveryEta = "Pickup", commissionRatePct = 1.5),
                CatalogOffer("target", "Target", 42499, 0, deliveryEta = "2-day", commissionRatePct = 3.5)
            ),
            history90d = listOf(
                PricePoint(0, 44999), PricePoint(15, 44999), PricePoint(30, 42499),
                PricePoint(45, 39999), PricePoint(60, 39999), PricePoint(75, 38499),
                PricePoint(90, 37400)
            )
        ),
        CatalogProduct(
            id = "dyson_v15_detect",
            title = "Dyson V15 Detect Cordless",
            brand = "Dyson",
            category = "Home",
            subtitle = "Fluffy Optic laser · 60 min runtime · HEPA filtration",
            msrpCents = 74999,
            rating = 4.7,
            reviewCount = 7415,
            offers = listOf(
                CatalogOffer("target", "Target", 56999, 0, couponCode = "HOME15", deliveryEta = "2-day", commissionRatePct = 3.5),
                CatalogOffer("amazon", "Amazon", 59900, 0, deliveryEta = "Tomorrow", commissionRatePct = 3.0),
                CatalogOffer("walmart", "Walmart", 59999, 0, deliveryEta = "3-day", commissionRatePct = 4.0),
                CatalogOffer("bestbuy", "Best Buy", 64999, 0, deliveryEta = "Pickup", commissionRatePct = 1.5)
            ),
            history90d = listOf(
                PricePoint(0, 74999), PricePoint(15, 69999), PricePoint(30, 64999),
                PricePoint(45, 64999), PricePoint(60, 59999), PricePoint(75, 58900),
                PricePoint(90, 56999)
            )
        ),
        CatalogProduct(
            id = "garmin_forerunner_265",
            title = "Garmin Forerunner 265",
            brand = "Garmin",
            category = "Wearables",
            subtitle = "AMOLED GPS · Training readiness · 13-day battery",
            msrpCents = 44999,
            rating = 4.8,
            reviewCount = 3280,
            offers = listOf(
                CatalogOffer("amazon", "Amazon", 34999, 0, deliveryEta = "Tomorrow", commissionRatePct = 3.0),
                CatalogOffer("walmart", "Walmart", 36900, 0, deliveryEta = "3-day", commissionRatePct = 4.0),
                CatalogOffer("bestbuy", "Best Buy", 39999, 0, deliveryEta = "Pickup", commissionRatePct = 1.5),
                CatalogOffer("ebay", "eBay", 34400, 899, deliveryEta = "4-day", commissionRatePct = 2.5)
            ),
            history90d = listOf(
                PricePoint(0, 44999), PricePoint(15, 42999), PricePoint(30, 39999),
                PricePoint(45, 38999), PricePoint(60, 37999), PricePoint(75, 35999),
                PricePoint(90, 34999)
            )
        )
    )
}

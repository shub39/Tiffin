package shub39.tiffin.ui

import shub39.tiffin.data.model.DailyMenu
import shub39.tiffin.data.model.Kitchen
import shub39.tiffin.mvi.TiffinUiState

internal val previewKitchens: List<Kitchen> = listOf(
    Kitchen(
        id = "aai-kitchen",
        name = "Aai's Kitchen",
        cuisine = "Maharashtrian",
        pricePerTiffin = 120,
        isVeg = true,
        rating = 4.8,
        description = "Homestyle Maharashtrian thali from a mother-daughter kitchen in Dadar — waran bhaat, poli and a fresh vegetable every day.",
        deliverySlots = listOf("12:30 PM – 1:30 PM", "7:30 PM – 8:30 PM"),
        weeklyMenu = listOf(
            DailyMenu("Monday", listOf("Poli", "Pithla", "Bhaat", "Thecha")),
            DailyMenu("Tuesday", listOf("Poli", "Vangi Bhaat", "Kadhi", "Koshimbir")),
            DailyMenu("Wednesday", listOf("Poli", "Batatyachi Bhaji", "Waran Bhaat")),
            DailyMenu("Thursday", listOf("Poli", "Chole", "Bhaat", "Mirchi Thecha")),
            DailyMenu("Friday", listOf("Poli", "Bhakri", "Pithla", "Bhaat")),
            DailyMenu("Saturday", listOf("Puri", "Amti", "Bhaat", "Koshimbir")),
            DailyMenu("Sunday", listOf("Poli", "Masale Bhaat", "Kadhi", "Papad")),
        ),
    ),
    Kitchen(
        id = "biryani-begum",
        name = "Biryani Begum",
        cuisine = "Hyderabadi",
        pricePerTiffin = 180,
        isVeg = false,
        rating = 4.7,
        description = "Slow-cooked dum biryani and mirchi ka salan from a Hyderabadi family kitchen, sealed in a clay handi.",
        deliverySlots = listOf("12:00 PM – 2:00 PM", "7:00 PM – 9:00 PM"),
        weeklyMenu = listOf(
            DailyMenu("Monday", listOf("Chicken Dum Biryani", "Mirchi Ka Salan", "Raita")),
            DailyMenu("Tuesday", listOf("Mutton Korma", "Sheermal", "Salad")),
        ),
    ),
    Kitchen(
        id = "ammas-rasoi",
        name = "Amma's Rasoi",
        cuisine = "South Indian",
        pricePerTiffin = 110,
        isVeg = true,
        rating = 4.9,
        description = "Crisp dosas, soft idlis and coconut chutney ground fresh every morning by Amma and her two daughters.",
        deliverySlots = listOf("8:00 AM – 9:00 AM", "1:00 PM – 2:00 PM", "8:00 PM – 9:00 PM"),
        weeklyMenu = listOf(
            DailyMenu("Monday", listOf("Idli", "Coconut Chutney", "Sambar")),
            DailyMenu("Tuesday", listOf("Masala Dosa", "Chutney", "Rasam")),
        ),
    ),
)

internal val previewHomeState: TiffinUiState = TiffinUiState(
    isLoading = false,
    kitchens = previewKitchens,
    now = 1_780_000_000_000L,
)

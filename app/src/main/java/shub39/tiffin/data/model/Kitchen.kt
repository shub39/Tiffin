package shub39.tiffin.data.model

data class Kitchen(
    val id: String,
    val name: String,
    val cuisine: String,
    val pricePerTiffin: Int,
    val isVeg: Boolean,
    val rating: Double,
    val description: String,
    val deliverySlots: List<String>,
    val weeklyMenu: List<DailyMenu>,
) {
    val initials: String
        get() = name
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
}

data class DailyMenu(
    val day: String,
    val dishes: List<String>,
)

enum class KitchenFilter(val label: String) {
    All("All"),
    Veg("Veg"),
    NonVeg("Non-veg"),
    TopRated("Top rated"),
}

fun List<Kitchen>.applyFilter(kitchenFilter: KitchenFilter): List<Kitchen> = when (kitchenFilter) {
    KitchenFilter.All -> this
    KitchenFilter.Veg -> filter { it.isVeg }
    KitchenFilter.NonVeg -> filter { !it.isVeg }
    KitchenFilter.TopRated -> filter { it.rating >= 4.7 }.sortedByDescending { it.rating }
}

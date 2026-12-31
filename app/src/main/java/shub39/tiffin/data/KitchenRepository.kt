package shub39.tiffin.data

import android.content.Context
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import shub39.tiffin.data.model.DailyMenu
import shub39.tiffin.data.model.Kitchen

interface KitchenRepository {
    suspend fun getKitchens(): List<Kitchen>
}

class AssetKitchenRepository(
    private val context: Context,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : KitchenRepository {
    override suspend fun getKitchens(): List<Kitchen> = withContext(ioDispatcher) {
        val raw = context.assets.open(ASSET_NAME).bufferedReader().use { it.readText() }
        parseKitchens(raw)
    }

    private companion object {
        const val ASSET_NAME = "kitchens.json"
    }
}

internal fun parseKitchens(json: String): List<Kitchen> {
    val array = JSONObject(json).getJSONArray("kitchens")
    return (0 until array.length()).map { index ->
        val obj = array.getJSONObject(index)
        Kitchen(
            id = obj.getString("id"),
            name = obj.getString("name"),
            cuisine = obj.getString("cuisine"),
            pricePerTiffin = obj.getInt("pricePerTiffin"),
            isVeg = obj.getBoolean("isVeg"),
            rating = obj.getDouble("rating"),
            description = obj.optString("description"),
            deliverySlots = obj.optJSONArray("deliverySlots").toStringList(),
            weeklyMenu = obj.optJSONArray("weeklyMenu").toDailyMenuList(),
        )
    }
}

private fun JSONArray?.toStringList(): List<String> {
    if (this == null) return emptyList()
    return (0 until length()).map { optString(it) }.filter { it.isNotBlank() }
}

private fun JSONArray?.toDailyMenuList(): List<DailyMenu> {
    if (this == null) return emptyList()
    return (0 until length()).mapNotNull { index ->
        val obj = optJSONObject(index) ?: return@mapNotNull null
        DailyMenu(
            day = obj.optString("day"),
            dishes = obj.optJSONArray("dishes").toStringList(),
        )
    }
}

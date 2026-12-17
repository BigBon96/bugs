package com.BigBon.bugs.models

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

/**
 * Скин жука — набор визуальных параметров.
 * typeColorRgb — цвета в формате "R,G,B" для каждого типа жука
 * sizeScale — общий множитель размера
 * texture — тип текстуры (solid, stripe, spots)
 * antennaType — тип усиков (thin, thick, curly)
 */
data class BugSkin(
    val name: String = "Стандартный",
    val typeColors: Map<BugType, String> = mapOf(
        BugType.NORMAL to "139,69,19",
        BugType.FAST to "255,165,0",
        BugType.RARE to "255,215,0"
    ),
    val sizeScale: Float = 1.0f,
    val texture: String = "solid",
    val antennaType: String = "thin"
) {
    fun getColor(type: BugType): Int {
        val rgb = typeColors[type] ?: "139,69,19"
        val parts = rgb.split(",").map { it.toIntOrNull() ?: 0 }
        return android.graphics.Color.rgb(
            parts.getOrElse(0) { 0 }.coerceIn(0, 255),
            parts.getOrElse(1) { 0 }.coerceIn(0, 255),
            parts.getOrElse(2) { 0 }.coerceIn(0, 255)
        )
    }

    fun toJson(): JSONObject {
        val colors = JSONObject()
        typeColors.forEach { (type, color) ->
            colors.put(type.name, color)
        }
        return JSONObject().apply {
            put("name", name)
            put("typeColors", colors)
            put("sizeScale", sizeScale)
            put("texture", texture)
            put("antennaType", antennaType)
        }
    }

    companion object {
        private const val PREFS_NAME = "bug_skins"
        private const val KEY_ACTIVE_SKIN = "active_skin"
        private const val KEY_SAVED_SKINS = "saved_skins"

        fun load(context: Context): BugSkin {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val skinJson = prefs.getString(KEY_ACTIVE_SKIN, null)
            return if (skinJson != null) {
                try {
                    fromJson(JSONObject(skinJson))
                } catch (e: Exception) {
                    defaultSkins().first()
                }
            } else {
                defaultSkins().first()
            }
        }

        fun saveActive(context: Context, skin: BugSkin) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().putString(KEY_ACTIVE_SKIN, skin.toJson().toString()).apply()
        }

        fun getSavedSkins(context: Context): List<BugSkin> {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val jsonStr = prefs.getString(KEY_SAVED_SKINS, null) ?: return emptyList()
            return try {
                val arr = JSONArray(jsonStr)
                (0 until arr.length()).mapNotNull { i ->
                    try {
                        fromJson(arr.getJSONObject(i))
                    } catch (e: Exception) {
                        null
                    }
                }
            } catch (e: Exception) {
                emptyList()
            }
        }

        fun saveSkinSet(context: Context, skin: BugSkin) {
            val skins = getSavedSkins(context).toMutableList()
            // Заменяем скин с таким же именем или добавляем новый
            val existingIndex = skins.indexOfFirst { it.name == skin.name }
            if (existingIndex >= 0) {
                skins[existingIndex] = skin
            } else {
                skins.add(skin)
            }
            saveAll(context, skins)
        }

        fun deleteSkinSet(context: Context, skinName: String) {
            val skins = getSavedSkins(context).filter { it.name != skinName }
            saveAll(context, skins)
        }

        private fun saveAll(context: Context, skins: List<BugSkin>) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val arr = JSONArray()
            skins.forEach { arr.put(it.toJson()) }
            prefs.edit().putString(KEY_SAVED_SKINS, arr.toString()).apply()
        }

        private fun fromJson(json: JSONObject): BugSkin {
            val colors = json.getJSONObject("typeColors")
            val typeColors = BugType.values().associateWith { type ->
                colors.optString(type.name, "139,69,19")
            }
            return BugSkin(
                name = json.optString("name", "Без имени"),
                typeColors = typeColors,
                sizeScale = json.optDouble("sizeScale", 1.0).toFloat(),
                texture = json.optString("texture", "solid"),
                antennaType = json.optString("antennaType", "thin")
            )
        }

        fun defaultSkins(): List<BugSkin> = listOf(
            BugSkin(
                name = "Классика",
                typeColors = mapOf(
                    BugType.NORMAL to "139,69,19",
                    BugType.FAST to "255,165,0",
                    BugType.RARE to "255,215,0"
                ),
                sizeScale = 1.0f,
                texture = "solid",
                antennaType = "thin"
            ),
            BugSkin(
                name = "Неон",
                typeColors = mapOf(
                    BugType.NORMAL to "0,255,128",
                    BugType.FAST to "255,0,255",
                    BugType.RARE to "255,255,0"
                ),
                sizeScale = 0.9f,
                texture = "spots",
                antennaType = "curly"
            ),
            BugSkin(
                name = "Морской",
                typeColors = mapOf(
                    BugType.NORMAL to "0,100,200",
                    BugType.FAST to "0,200,200",
                    BugType.RARE to "255,215,0"
                ),
                sizeScale = 1.1f,
                texture = "stripe",
                antennaType = "thick"
            )
        )
    }
}

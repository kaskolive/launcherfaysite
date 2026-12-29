package com.launcherfay.app.data

import androidx.room.TypeConverter
import com.launcherfay.app.model.AppLink
import org.json.JSONArray
import org.json.JSONObject

class Converters {
    @TypeConverter
    fun fromAppLinks(appLinks: List<AppLink>): String {
        val jsonArray = JSONArray()
        for (appLink in appLinks) {
            val jsonObject = JSONObject().apply {
                put("id", appLink.id)
                put("spaceId", appLink.spaceId)
                put("packageName", appLink.packageName)
                put("launchIntent", appLink.launchIntent)
                if (appLink.icon != null) {
                    put("icon", appLink.icon)
                } else {
                    put("icon", JSONObject.NULL)
                }
                put("enabled", appLink.enabled)
                appLink.annotation?.let { put("annotation", it) }
            }
            jsonArray.put(jsonObject)
        }
        return jsonArray.toString()
    }

    @TypeConverter
    fun toAppLinks(data: String): List<AppLink> {
        if (data.isBlank()) return emptyList()
        return runCatching {
            val jsonArray = JSONArray(data)
            List(jsonArray.length()) { index ->
                val obj = jsonArray.getJSONObject(index)
                AppLink(
                    id = obj.optLong("id", 0L),
                    spaceId = obj.optLong("spaceId", 0L),
                    packageName = obj.optString("packageName", ""),
                    launchIntent = obj.optString("launchIntent", ""),
                    icon = if (obj.isNull("icon")) null else obj.optString("icon"),
                    enabled = obj.optBoolean("enabled", true),
                    annotation = obj.optString("annotation", null)
                )
            }
        }.getOrDefault(emptyList())
    }
}

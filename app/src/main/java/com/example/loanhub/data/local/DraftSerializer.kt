package com.example.loanhub.data.local

import com.example.loanhub.domain.model.Draft
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object DraftSerializer {
    private val gson = Gson()
    private val type = object : TypeToken<List<Draft>>() {}.type

    fun toJson(drafts: List<Draft>): String = gson.toJson(drafts)

    fun fromJson(json: String): List<Draft> {
        if (json.isBlank()) return emptyList()
        return try {
            gson.fromJson<List<Draft>>(json, type) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }
}

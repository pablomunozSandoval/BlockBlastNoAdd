package com.example.blockblast.data

import android.content.Context
import com.example.blockblast.model.GameCatalog
import com.example.blockblast.model.GameSave
import org.json.JSONArray
import org.json.JSONObject

class GameStorage(context: Context) {
    private val prefs = context.getSharedPreferences("bloques_vestidor", Context.MODE_PRIVATE)

    fun load(): GameSave {
        val raw = prefs.getString("state", null) ?: return GameSave()
        return runCatching {
            val obj = JSONObject(raw)
            val ownArr = obj.optJSONArray("own") ?: JSONArray()
            val own = List(ownArr.length()) { ownArr.getString(it) }
            val wearObj = obj.optJSONObject("wear") ?: JSONObject()
            val wear = GameCatalog.items.map { it.group }.distinct().associateWith { g ->
                if (wearObj.isNull(g)) null else wearObj.optString(g, null)
            }
            GameSave(
                wins = obj.optInt("wins", 0),
                own = own,
                wear = wear,
                who = obj.optString("who", "girl")
            )
        }.getOrDefault(GameSave())
    }

    fun save(state: GameSave) {
        val obj = JSONObject().apply {
            put("wins", state.wins)
            put("own", JSONArray(state.own))
            put("wear", JSONObject().apply {
                state.wear.forEach { (k, v) -> put(k, v ?: JSONObject.NULL) }
            })
            put("who", state.who)
        }
        prefs.edit().putString("state", obj.toString()).apply()
    }
}
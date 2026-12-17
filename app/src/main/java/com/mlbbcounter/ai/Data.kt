package com.mlbbcounter.ai

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/** Active data is an imported pack if there is one, otherwise the files bundled in the APK. */
object Data {
    private fun active(c: Context) = File(c.filesDir, "pack.json")
    private fun previous(c: Context) = File(c.filesDir, "pack.prev.json")
    private fun json(c: Context) = active(c).takeIf { it.exists() }?.let { JSONObject(it.readText()) }
    private fun JSONArray.lines() = List(length()) { getString(it) }
    private fun asset(c: Context, name: String) = c.assets.open(name).bufferedReader().use { it.readText() }

    fun read(c: Context, name: String): String {
        val pack = json(c) ?: return asset(c, name)
        return if (name == "heroes.json") JSONObject().put("heroes", pack.getJSONArray("heroes")).toString()
        else pack.getJSONArray(name.substringBefore(".")).lines().joinToString("\n")
    }

    fun version(c: Context) = json(c)?.getInt("version") ?: 1
    fun patch(c: Context) = json(c)?.optString("patch", "not recorded") ?: "not recorded"

    private fun parse(o: JSONObject): Pack {
        val heroes = o.getJSONArray("heroes")
        return Pack(
            o.getInt("version"), o.optInt("minApp", 1), o.optString("checksum"),
            List(heroes.length()) { i ->
                val h = heroes.getJSONObject(i)
                listOf("name", "classes", "lanes", "damage").joinToString("|") { h.getString(it) }
            },
            o.getJSONArray("traits").lines(), o.getJSONArray("items").lines(), o.getJSONArray("stats").lines()
        )
    }

    /** Returns a message. The working data is only replaced after every check passes. */
    fun import(c: Context, text: String): String = runCatching {
        val required = asset(c, "items.csv").lines().filter { it.isNotBlank() }.map { it.substringBefore("|") }.toSet()
        val app = c.packageManager.getPackageInfo(c.packageName, 0).let {
            @Suppress("DEPRECATION") it.versionCode
        }
        val pack = parse(JSONObject(text))
        pack.problem(version(c), app, required)?.let { return it }
        val temp = File(c.filesDir, "pack.tmp").apply { writeText(text) }
        if (active(c).exists()) active(c).copyTo(previous(c), overwrite = true) else previous(c).delete()
        check(temp.renameTo(active(c)))
        changed(c)
        "Updated to version ${pack.version}."
    }.getOrElse { "Not imported: the file is not a readable data pack." }

    fun restore(c: Context): String {
        if (!active(c).exists()) return "Already using the bundled data."
        if (previous(c).exists()) check(previous(c).renameTo(active(c))) else active(c).delete()
        changed(c)
        return "Restored version ${version(c)}."
    }

    private fun changed(c: Context) {
        File(c.filesDir, "stats.csv").delete()
        HeroStore.invalidate()
    }

    fun export(c: Context): String {
        fun lines(name: String) = JSONArray(read(c, name).lines().filter { it.isNotBlank() })
        return JSONObject()
            .put("version", version(c)).put("patch", patch(c)).put("minApp", 10)
            .put("heroes", JSONObject(read(c, "heroes.json")).getJSONArray("heroes"))
            .put("traits", lines("traits.csv")).put("items", lines("items.csv"))
            .put("stats", JSONArray(StatsStore.text(c).lines().filter { it.isNotBlank() }))
            .toString(1)
    }
}

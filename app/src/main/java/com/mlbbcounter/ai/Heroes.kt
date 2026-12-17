package com.mlbbcounter.ai

import android.content.Context
import androidx.room.*
import org.json.JSONObject

@Entity(tableName = "heroes")
data class Hero(@PrimaryKey val name: String, val classes: String, val lanes: String, val damage: String)

@Dao
interface HeroDao {
    @Query("SELECT * FROM heroes ORDER BY name") fun all(): List<Hero>
    @Insert(onConflict = OnConflictStrategy.REPLACE) fun insert(heroes: List<Hero>)
}

@Database(entities = [Hero::class], version = 1, exportSchema = false)
abstract class GameDb : RoomDatabase() {
    abstract fun heroes(): HeroDao
}

object HeroStore {
    private var db: GameDb? = null

    /** Call off the main thread. Seeds the bundled sample once per app process (Stage 10 replaces this). */
    @Synchronized
    fun load(context: Context): List<Hero> {
        val open = db ?: Room.databaseBuilder(context.applicationContext, GameDb::class.java, "game.db").build()
            .also { new ->
                val json = context.assets.open("heroes.json").bufferedReader().use { it.readText() }
                val array = JSONObject(json).getJSONArray("heroes")
                new.heroes().insert(List(array.length()) { i ->
                    val o = array.getJSONObject(i)
                    Hero(o.getString("name"), o.getString("classes"), o.getString("lanes"), o.getString("damage"))
                })
                db = new
            }
        return open.heroes().all()
    }
}

val LANES = listOf("EXP", "Jungle", "Mid", "Gold", "Roam")

fun filterHeroes(heroes: List<Hero>, query: String, lane: String?) = heroes.filter {
    it.name.contains(query.trim(), ignoreCase = true) && (lane == null || lane in it.lanes.split("/"))
}

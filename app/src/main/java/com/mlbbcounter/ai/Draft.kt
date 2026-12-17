package com.mlbbcounter.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.File

enum class Side(val label: String) { ALLY_BAN("Ally ban"), ENEMY_BAN("Enemy ban"), ALLY("Ally"), ENEMY("Enemy") }

class Slot(val side: Side, val number: Int, val image: Bitmap, var name: String?, var score: Float, val empty: Boolean) {
    val text get() = "${side.label} $number: " + when {
        empty -> "empty"
        name == null -> "unidentified"
        else -> "$name (${(score * 100).toInt()}% similar)"
    }
}

object Draft {
    var latest: List<Slot> = emptyList()
    var review: List<Slot> = emptyList()

    /** Positions in units of screen height/1080, anchored to the left and right edges (landscape). */
    fun scan(screen: Bitmap, library: Library): List<Slot> {
        val k = screen.height / 1080f
        fun slot(side: Side, i: Int, cx: Float, cy: Float, size: Float): Slot {
            val s = (size * k).toInt()
            val crop = Bitmap.createBitmap(screen, (cx - s / 2).toInt(), (cy * k - s / 2).toInt(), s, s)
            val image = Bitmap.createScaledBitmap(crop, 96, 96, true)
            val pixels = Library.pixels(image)
            val empty = Matcher.contrast(pixels) < 18f
            val best = if (empty) null else library.best(pixels)
            val name = best?.takeIf { it.second >= Matcher.THRESHOLD }?.first
            return Slot(side, i + 1, image, name, best?.second ?: 0f, empty)
        }
        val w = screen.width
        return (0..4).flatMap { i ->
            val banX = (181 + i * 109.75f) * k
            val y = 207f + i * 172
            listOf(
                slot(Side.ALLY_BAN, i, banX, 45f, 70f),
                slot(Side.ENEMY_BAN, i, w - (620 - i * 109.75f) * k, 45f, 70f),
                slot(Side.ALLY, i, 235 * k, y, 130f),
                slot(Side.ENEMY, i, w - 225 * k, y, 130f)
            )
        }.sortedBy { it.side }
    }
}

/** Portraits the player has labelled, kept only on this phone. */
class Library(context: Context) {
    private val dir = File(context.filesDir, "samples").apply { mkdirs() }
    private var samples = load()

    private fun load() = dir.listFiles().orEmpty().mapNotNull { f ->
        BitmapFactory.decodeFile(f.path)?.let { f.name.substringBeforeLast('_') to pixels(it) }
    }

    val names get() = samples.map { it.first }.distinct().sorted()

    fun best(p: IntArray) = samples.map { it.first to Matcher.similarity(it.second, p) }.maxByOrNull { it.second }

    fun add(name: String, image: Bitmap) {
        val clean = name.replace(Regex("[^\\p{L}0-9 .'-]"), "").trim()
        if (clean.isEmpty()) return
        File(dir, "${clean}_${System.currentTimeMillis()}.png").outputStream()
            .use { image.compress(Bitmap.CompressFormat.PNG, 100, it) }
        samples = load()
    }

    companion object {
        fun pixels(b: Bitmap): IntArray {
            // Centre only, so the ban badge and frame edges count less.
            val c = Bitmap.createBitmap(b, b.width / 10, b.height / 10, b.width * 7 / 10, b.height * 7 / 10)
            val s = Bitmap.createScaledBitmap(c, 24, 24, true)
            return IntArray(576).also { s.getPixels(it, 0, 24, 0, 0, 24, 24) }
        }
    }
}

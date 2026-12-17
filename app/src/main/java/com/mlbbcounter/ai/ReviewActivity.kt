package com.mlbbcounter.ai

import android.app.Activity
import android.app.AlertDialog
import android.graphics.drawable.BitmapDrawable
import android.os.Bundle
import android.view.Gravity
import android.widget.*

/** Shows the last scan and lets the player name or correct each portrait. */
class ReviewActivity : Activity() {
    private lateinit var library: Library
    private var heroes = emptyList<Hero>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        library = Library(this)
        render()
        kotlin.concurrent.thread {
            val loaded = HeroStore.load(this)
            runOnUiThread { heroes = loaded; render() }
        }
    }

    private fun hero(name: String?) = heroes.find { it.name.equals(name, ignoreCase = true) }

    private fun render() {
        val list = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
            fitsSystemWindows = true
        }
        val slots = Draft.review
        val shown = slots.count { it.side == Side.ENEMY && !it.empty }
        list.addView(TextView(this).apply {
            textSize = 18f
            text = if (slots.isEmpty()) "No scan yet. Open the draft in landscape with capture running."
            else "Enemy slots filled: $shown/5, empty: ${5 - shown}\nTap a portrait to name or correct it."
        })
        slots.forEach { slot ->
            list.addView(TextView(this).apply {
                text = slot.text + hero(slot.name)?.let { "\n${it.classes}, usual lane ${it.lanes}" }.orEmpty()
                textSize = 16f
                gravity = Gravity.CENTER_VERTICAL
                compoundDrawablePadding = 24
                setPadding(0, 12, 0, 12)
                val icon = BitmapDrawable(resources, slot.image).apply { setBounds(0, 0, 144, 144) }
                setCompoundDrawables(icon, null, null, null)
                if (!slot.empty) setOnClickListener { label(slot) }
            })
        }
        setContentView(ScrollView(this).apply { addView(list) })
    }

    private fun label(slot: Slot) {
        val input = AutoCompleteTextView(this).apply {
            hint = "Hero name"
            setText(slot.name.orEmpty())
            threshold = 1
            setSingleLine()
            setAdapter(ArrayAdapter(this@ReviewActivity, android.R.layout.simple_dropdown_item_1line, (heroes.map { it.name } + library.names).distinct()))
        }
        AlertDialog.Builder(this).setTitle(slot.side.label).setView(input)
            .setPositiveButton("Save") { _, _ ->
                val name = input.text.toString().trim()
                if (name.isNotEmpty()) {
                    library.add(name, slot.image)
                    slot.name = name
                    slot.score = 1f
                    render()
                }
            }
            .setNegativeButton("Cancel", null).show()
    }
}

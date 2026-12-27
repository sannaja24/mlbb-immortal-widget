
package com.example.mlbbwidget

import android.app.Activity
import android.os.Bundle
import android.widget.*
import android.view.Gravity
import android.text.InputType
import android.app.AlertDialog
import java.util.Locale

class MainActivity : Activity() {

    private var win = 1
    private var lose = 0
    private var totalStars = 101

    private var protectionPoints = 0
    private var raisingPoints = 0

    private var lastStars = 101
    private var lastWin = 1
    private var lastLose = 0
    private var lastProtection = 0
    private var lastRaising = 0
    private var hasUndo = false

    private lateinit var info: TextView
    private lateinit var protectionInput: EditText
    private lateinit var raisingInput: EditText

    private val prefs by lazy {
        getSharedPreferences("mlbb_data", MODE_PRIVATE)
    }

    private fun rank(): String {
        if (totalStars >= 112) {
            val s = totalStars - 112
            return when {
                s >= 100 -> "MYTHICAL IMMORTAL"
                s >= 50 -> "MYTHICAL GLORY"
                s >= 25 -> "MYTHICAL HONOR"
                else -> "MYTHIC"
            }
        }

        val ranks = listOf(
            Triple("WARRIOR", 0, 3),
            Triple("ELITE", 9, 4),
            Triple("MASTER", 21, 4),
            Triple("GRANDMASTER", 37, 5),
            Triple("EPIC", 62, 5),
            Triple("LEGEND", 87, 5)
        )

        val divisions = mapOf(
            "WARRIOR" to listOf("III", "II", "I"),
            "ELITE" to listOf("III", "II", "I"),
            "MASTER" to listOf("IV", "III", "II", "I"),
            "GRANDMASTER" to listOf("V", "IV", "III", "II", "I"),
            "EPIC" to listOf("V", "IV", "III", "II", "I"),
            "LEGEND" to listOf("V", "IV", "III", "II", "I")
        )

        val current = ranks.lastOrNull {
            totalStars >= it.second
        } ?: ranks[0]

        val divisionIndex =
            ((totalStars - current.second) / current.third)
                .coerceAtMost(
                    divisions[current.first]!!.lastIndex
                )

        val star = (totalStars - current.second) % current.third
        val division = divisions[current.first]!![divisionIndex]

        return "${current.first} $division\n⭐ $star/${current.third}"
    }

    private fun threshold(): Int {
        return when {
            totalStars < 9 -> 100
            totalStars < 21 -> 200
            totalStars < 37 -> 300
            totalStars < 62 -> 500
            totalStars < 87 -> 700
            totalStars < 112 -> 1000
            else -> 1500
        }
    }

    private fun save() {
        prefs.edit()
            .putInt("win", win)
            .putInt("lose", lose)
            .putInt("stars", totalStars)
            .putInt("protection", protectionPoints)
            .putInt("raising", raisingPoints)
            .putInt("lastStars", lastStars)
            .putInt("lastWin", lastWin)
            .putInt("lastLose", lastLose)
            .putInt("lastProtection", lastProtection)
            .putInt("lastRaising", lastRaising)
            .putBoolean("undo", hasUndo)
            .apply()
    }

    private fun remember() {
        lastStars = totalStars
        lastWin = win
        lastLose = lose
        lastProtection = protectionPoints
        lastRaising = raisingPoints
        hasUndo = true
        save()
    }

    private fun update() {
        val total = win + lose
        val wr = if (total == 0) 0.0
        else win * 100.0 / total

        val rankName = rank()
        val limit = threshold()

        info.text = """
            🏆 ROAD TO IMMORTAL

            ━━━━━━━━━━━━━━━━━

            🏅 RANK
            $rankName

            ⭐ TOTAL BINTANG
            $totalStars

            ━━━━━━━━━━━━━━━━━

            🟢 WIN: $win
            🔴 LOSE: $lose

            📊 WIN RATE: ${"%.1f".format(Locale.US, wr)}%

            🎮 TOTAL MATCH: $total

            ━━━━━━━━━━━━━━━━━

            🛡️ STAR PROTECTION
            $protectionPoints / $limit

            ⚡ STAR RAISING
            ${if (totalStars >= 112) "NONAKTIF DI MYTHIC"
              else "$raisingPoints / $limit"}

            ━━━━━━━━━━━━━━━━━
            
            TARGET IMMORTAL: ${
                if (totalStars >= 112)
                    (100 - (totalStars - 112)).coerceAtLeast(0)
                else
                    100 + 112 - totalStars
            } BINTANG LAGI
        """.trimIndent()
    }

    private fun match(isWin: Boolean) {
        remember()

        if (isWin) {
            win++

            if (totalStars < 112 &&
                raisingPoints >= threshold()
            ) {
                totalStars += 2
                raisingPoints = 0
            } else {
                totalStars++
            }

        } else {
            lose++

            if (totalStars < 9) {
                // Warrior tidak kehilangan bintang
            } else if (protectionPoints >= threshold()) {
                protectionPoints = 0
            } else {
                totalStars = (totalStars - 1).coerceAtLeast(0)
            }
        }

        save()
        update()
    }

    private fun undo() {
        if (!hasUndo) {
            Toast.makeText(this, "Belum ada riwayat", Toast.LENGTH_SHORT).show()
            return
        }

        totalStars = lastStars
        win = lastWin
        lose = lastLose
        protectionPoints = lastProtection
        raisingPoints = lastRaising

        hasUndo = false
        save()
        update()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        win = prefs.getInt("win", 1)
        lose = prefs.getInt("lose", 0)
        totalStars = prefs.getInt("stars", 101)
        protectionPoints = prefs.getInt("protection", 0)
        raisingPoints = prefs.getInt("raising", 0)

        lastStars = prefs.getInt("lastStars", 101)
        lastWin = prefs.getInt("lastWin", 1)
        lastLose = prefs.getInt("lastLose", 0)
        lastProtection = prefs.getInt("lastProtection", 0)
        lastRaising = prefs.getInt("lastRaising", 0)
        hasUndo = prefs.getBoolean("undo", false)

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(24, 24, 24, 24)
        layout.gravity = Gravity.CENTER

        val scroll = ScrollView(this)
        scroll.addView(layout)

        info = TextView(this)
        info.textSize = 19f
        info.gravity = Gravity.CENTER
        info.setPadding(10, 20, 10, 25)

        protectionInput = EditText(this)
        protectionInput.hint = "Poin perlindungan bintang"
        protectionInput.inputType = InputType.TYPE_CLASS_NUMBER
        protectionInput.setText(protectionPoints.toString())

        raisingInput = EditText(this)
        raisingInput.hint = "Poin peningkatan bintang"
        raisingInput.inputType = InputType.TYPE_CLASS_NUMBER
        raisingInput.setText(raisingPoints.toString())

        fun addButton(text: String, action: () -> Unit) {
            val button = Button(this)
            button.text = text
            button.setOnClickListener { action() }
            layout.addView(button)
        }

        layout.addView(info)

        addButton("🟢 WIN +1 ⭐") {
            match(true)
        }

        addButton("🔴 LOSE -1 ⭐") {
            match(false)
        }

        layout.addView(protectionInput)
        layout.addView(raisingInput)

        addButton("💾 SIMPAN POIN") {
            protectionPoints =
                protectionInput.text.toString().toIntOrNull() ?: 0

            raisingPoints =
                raisingInput.text.toString().toIntOrNull() ?: 0

            protectionPoints = protectionPoints.coerceIn(0, threshold())
            raisingPoints = raisingPoints.coerceIn(0, threshold())

            protectionInput.setText(protectionPoints.toString())
            raisingInput.setText(raisingPoints.toString())

            save()
            update()

            Toast.makeText(this, "Poin disimpan!", Toast.LENGTH_SHORT).show()
        }

        addButton("↩ UNDO") {
            undo()
            protectionInput.setText(protectionPoints.toString())
            raisingInput.setText(raisingPoints.toString())
        }

        addButton("🔄 RESET DATA") {
            AlertDialog.Builder(this)
                .setTitle("Reset data?")
                .setMessage("Semua statistik akan kembali ke awal.")
                .setNegativeButton("BATAL", null)
                .setPositiveButton("RESET") { _, _ ->
                    win = 0
                    lose = 0
                    totalStars = 101
                    protectionPoints = 0
                    raisingPoints = 0
                    hasUndo = false

                    protectionInput.setText("0")
                    raisingInput.setText("0")

                    save()
                    update()
                }
                .show()
        }

        setContentView(scroll)
        update()
    }
}


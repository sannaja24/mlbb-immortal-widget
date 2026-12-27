package com.example.mlbbwidget

import android.app.Activity
import android.os.Bundle
import android.widget.*
import android.view.Gravity

class MainActivity : Activity() {

    private var win = 1
    private var lose = 0
    private var stars = 4

    private lateinit var info: TextView

    private fun update() {
        val total = win + lose
        val wr = if (total == 0) 0.0 else win * 100.0 / total

        info.text = """
            🏆 ROAD TO IMMORTAL 100

            RANK: LEGEND III

            ⭐ BINTANG: $stars

            🟢 WIN: $win
            🔴 LOSE: $lose

            📊 WIN RATE: ${"%.1f".format(wr)}%

            TOTAL MATCH: $total
        """.trimIndent()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.gravity = Gravity.CENTER
        layout.setPadding(24, 30, 24, 30)

        info = TextView(this)
        info.textSize = 22f
        info.gravity = Gravity.CENTER

        val winButton = Button(this)
        winButton.text = "WIN +1 ⭐"
        winButton.setOnClickListener {
            win++
            stars++
            update()
        }

        val loseButton = Button(this)
        loseButton.text = "LOSE"
        loseButton.setOnClickListener {
            lose++
            update()
        }

        layout.addView(info)
        layout.addView(winButton)
        layout.addView(loseButton)

        setContentView(layout)
        update()
    }
}

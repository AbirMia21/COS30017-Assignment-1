package com.example.gymapp

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "GymApp"
        private const val MAX_ELEMENTS = 10
        private const val MAX_SCORE = 20
        private const val DEDUCTION_POINTS = 2
        private const val K_SCORE = "score"
        private const val K_ELEMENT = "element"
        private const val K_DEDUCT = "deductTaken"
        private const val K_DONE = "routineDone"
    }

    private var score = 0
    private var element = 0               // 0..10 elements completed
    private var deductionTaken = false
    private var routineDone = false

    private lateinit var tvTitle: TextView
    private lateinit var tvScore: TextView
    private lateinit var tvElement: TextView
    private lateinit var btnPerform: Button
    private lateinit var btnDeduct: Button
    private lateinit var btnReset: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvTitle = findViewById(R.id.tvTitle)
        tvScore = findViewById(R.id.tvScore)
        tvElement = findViewById(R.id.tvElement)
        btnPerform = findViewById(R.id.btnPerform)
        btnDeduct = findViewById(R.id.btnDeduct)
        btnReset = findViewById(R.id.btnReset)

        if (savedInstanceState != null) {
            score = savedInstanceState.getInt(K_SCORE)
            element = savedInstanceState.getInt(K_ELEMENT)
            deductionTaken = savedInstanceState.getBoolean(K_DEDUCT)
            routineDone = savedInstanceState.getBoolean(K_DONE)
            Log.d(TAG, "state restored: score=$score element=$element deduct=$deductionTaken done=$routineDone")
        } else {
            Log.d(TAG, "fresh start")
        }

        btnPerform.setOnClickListener {
            if (routineDone) {
                Log.d(TAG, "perform ignored: routine done")
                return@setOnClickListener
            }
            if (deductionTaken) {
                Log.d(TAG, "perform blocked after deduction")
                return@setOnClickListener
            }
            if (element >= MAX_ELEMENTS) {
                Log.d(TAG, "perform ignored: at max elements")
                return@setOnClickListener
            }
            val nextElement = element + 1
            val pts = pointsFor(nextElement)
            score = (score + pts).coerceAtMost(MAX_SCORE)
            element = nextElement
            Log.d(TAG, "performed element $element, +$pts -> score=$score")
            if (element == MAX_ELEMENTS) {
                routineDone = true
                Toast.makeText(this, getString(R.string.msg_complete), Toast.LENGTH_SHORT).show()
                Log.d(TAG, "routine complete")
            }
            updateUI()
        }

        btnDeduct.setOnClickListener {
            if (routineDone) {
                Log.d(TAG, "deduct ignored: routine done")
                return@setOnClickListener
            }
            if (element == 0) {
                Log.d(TAG, "deduct blocked: no element done yet")
                return@setOnClickListener
            }
            if (deductionTaken) {
                Log.d(TAG, "deduct ignored: already taken")
                return@setOnClickListener
            }
            score = (score - DEDUCTION_POINTS).coerceAtLeast(0)
            deductionTaken = true
            Log.d(TAG, "deduction -$DEDUCTION_POINTS -> score=$score; lock further performs")
            updateUI()
        }

        btnReset.setOnClickListener {
            score = 0
            element = 0
            deductionTaken = false
            routineDone = false
            Log.d(TAG, "reset -> score=$score element=$element")
            updateUI()
        }

        updateUI()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(K_SCORE, score)
        outState.putInt(K_ELEMENT, element)
        outState.putBoolean(K_DEDUCT, deductionTaken)
        outState.putBoolean(K_DONE, routineDone)
        Log.d(TAG, "state saved")
    }

    private fun pointsFor(n: Int): Int = when (n) {
        in 1..3 -> 1      // Basic
        in 4..7 -> 2      // Intermediate
        in 8..10 -> 3     // Advanced
        else -> 0
    }

    private fun zoneColor(): Int {
        val next = (element + 1).coerceAtMost(MAX_ELEMENTS)
        val colorRes = when (next) {
            in 1..3 -> R.color.zone_basic   // blue
            in 4..7 -> R.color.zone_intermediate // green
            in 8..10 -> R.color.zone_advanced // orange
            else -> R.color.zone_advanced
        }
        return ContextCompat.getColor(this, colorRes)
    }

    private fun updateUI() {
        tvTitle.text = getString(R.string.app_name_title)
        tvScore.text = getString(R.string.score_fmt, score)
        tvScore.setTextColor(zoneColor())
        tvElement.text = getString(R.string.element_fmt, element, MAX_ELEMENTS)

        btnPerform.isEnabled = !routineDone && !deductionTaken && element < MAX_ELEMENTS
        btnDeduct.isEnabled = !routineDone && element > 0 && !deductionTaken
        btnReset.isEnabled = true
    }
}

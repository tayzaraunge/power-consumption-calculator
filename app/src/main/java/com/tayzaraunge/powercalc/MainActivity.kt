package com.tayzaraunge.powercalc

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.sqrt

class MainActivity : AppCompatActivity() {

    data class WireSpec(val mm2: Double, val awg: String, val maxAmp: Double)

    private val wireTable = listOf(
        WireSpec(1.5, "16 AWG", 16.0),
        WireSpec(2.5, "14 AWG", 20.0),
        WireSpec(4.0, "12 AWG", 25.0),
        WireSpec(6.0, "10 AWG", 32.0),
        WireSpec(10.0, "8 AWG", 50.0),
        WireSpec(16.0, "6 AWG", 63.0),
        WireSpec(25.0, "4 AWG", 80.0),
        WireSpec(35.0, "2 AWG", 100.0),
        WireSpec(50.0, "1/0 AWG", 125.0)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val rbSingleAc = findViewById<RadioButton>(R.id.rbSingleAc)
        val rbThreeAc = findViewById<RadioButton>(R.id.rbThreeAc)
        val rbDc = findViewById<RadioButton>(R.id.rbDc)
        val etVoltage = findViewById<EditText>(R.id.etVoltage)
        val etPower = findViewById<EditText>(R.id.etPower)
        val etLength = findViewById<EditText>(R.id.etLength)
        val etPf = findViewById<EditText>(R.id.etPf)
        val btnCalculate = findViewById<Button>(R.id.btnCalculate)
        val tvResult = findViewById<TextView>(R.id.tvResult)

        btnCalculate.setOnClickListener {
            val v = etVoltage.text.toString().toDoubleOrNull()
            val p = etPower.text.toString().toDoubleOrNull()
            val len = etLength.text.toString().toDoubleOrNull() ?: 10.0
            val pf = (etPf.text.toString().toDoubleOrNull() ?: 0.85).coerceIn(0.1, 1.0)

            if (v == null || p == null || v <= 0.0 || p <= 0.0) {
                tvResult.text = "Please enter valid Voltage and Power values."
                return@setOnClickListener
            }

            val current = when {
                rbDc.isChecked -> p / v
                rbThreeAc.isChecked -> p / (sqrt(3.0) * v * pf)
                else -> p / (v * pf)
            }

            val factor = if (rbDc.isChecked || rbSingleAc.isChecked) 2.0 else sqrt(3.0)
            val resistivity = 0.0175
            val maxDropVolts = v * 0.03
            val dropMinMm2 = if (maxDropVolts > 0.0) {
                (factor * resistivity * len * current) / maxDropVolts
            } else {
                1.5
            }

            val chosenWire = wireTable.firstOrNull {
                it.maxAmp >= current * 1.25 && it.mm2 >= dropMinMm2
            } ?: wireTable.last()

            val breakerSizes = listOf(6, 10, 16, 20, 25, 32, 40, 50, 63, 80, 100, 125)
            val breaker = breakerSizes.firstOrNull { it >= current * 1.25 } ?: 125

            tvResult.text = """
                Current: ${"%.2f".format(current)} A
                Wire Size: ${chosenWire.mm2} mm² (${chosenWire.awg})
                Suggested Breaker: ${breaker} A MCB
                Est. Voltage Drop (<=3%): ${"%.2f".format(maxDropVolts)} V limit
            """.trimIndent()
        }
    }
}

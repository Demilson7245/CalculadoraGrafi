package com.example.calculadora

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.textfield.TextInputEditText
import kotlin.math.*
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.animation.Easing
import com.google.android.material.floatingactionbutton.FloatingActionButton
import org.mariuszgromada.math.mxparser.Expression

class MainActivity : AppCompatActivity() {

    private lateinit var lineChart: LineChart
    private lateinit var etFunction: TextInputEditText
    private lateinit var btnPlot: MaterialButton
    private lateinit var btnClear: MaterialButton
    private lateinit var chipX2: Chip
    private lateinit var chipSin: Chip
    private lateinit var chipExp: Chip

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        lineChart = findViewById(R.id.lineChart)
        etFunction = findViewById(R.id.etFunction)
        btnPlot = findViewById(R.id.btnPlot)
        btnClear = findViewById(R.id.btnClear)
        chipX2 = findViewById(R.id.chipX2)
        chipSin = findViewById(R.id.chipSin)
        chipExp = findViewById(R.id.chipExp)

        setupChart()

        btnPlot.setOnClickListener {
            val function = etFunction.text.toString().trim()
            if (function.isEmpty()) {
                Toast.makeText(this, "Ingrese una función", Toast.LENGTH_SHORT).show()
            } else {
                plotFunction(function)
            }
        }

        btnClear.setOnClickListener {
            etFunction.setText("")
            lineChart.clear()
            lineChart.invalidate()
        }

        chipX2.setOnClickListener { etFunction.setText("x^2 - 4") }
        chipSin.setOnClickListener { etFunction.setText("sin(x)") }
        chipExp.setOnClickListener { etFunction.setText("exp(x)") }

        val fabReset = findViewById<FloatingActionButton>(R.id.fabResetView)
        fabReset.setOnClickListener {
            lineChart.fitScreen()
        }
    }

    private fun setupChart() {
        lineChart.setTouchEnabled(true)
        lineChart.isDragEnabled = true
        lineChart.setScaleEnabled(true)
        lineChart.setPinchZoom(true)

        lineChart.xAxis.position = XAxis.XAxisPosition.BOTTOM
        lineChart.axisRight.isEnabled = false

        val legend: Legend = lineChart.legend
        legend.isEnabled = false
    }

    private fun plotFunction(func: String) {
        val entries = ArrayList<Entry>()

        for (x in -100..100) {
            val xVal = x.toDouble() / 10
            val yVal = eval(func, xVal)
            if (yVal != null) {
                entries.add(Entry(xVal.toFloat(), yVal.toFloat()))
            }
        }

        if (entries.isEmpty()) {
            Toast.makeText(this, "No se pudo graficar la función", Toast.LENGTH_SHORT).show()
            return
        }

        val dataSet = LineDataSet(entries, "f(x)").apply {
            lineWidth = 2f
            setDrawCircles(false)
            setDrawValues(false)
        }

        lineChart.data = LineData(dataSet)
        lineChart.animateX(800, Easing.EaseInOutQuad)
        lineChart.invalidate()
    }

    private fun eval(func: String, x: Double): Double? {
        return try {
            val expression = Expression(func.replace("x", x.toString()))
            val result = expression.calculate()
            if (result.isNaN()) null else result
        } catch (e: Exception) {
            null
        }
    }
}

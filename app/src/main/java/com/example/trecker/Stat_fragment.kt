package com.example.trecker

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.trecker.databinding.StatFragmentBinding
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.getValue
import com.github.mikephil.charting.formatter.ValueFormatter
import java.io.File
import java.io.FileOutputStream


class Stat_fragment : Fragment() {
    private lateinit var binding: StatFragmentBinding
    private val viewModel: TaskViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding= StatFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val barChart = binding.barChart
        binding.buttonToArch.setOnClickListener {
            findNavController().navigate(R.id.action_stat_fragment_to_archive_fragment)
        }
        binding.buttonExportCSV.setOnClickListener {
            val tasks = viewModel.tasksForMonth.value
            if (!tasks.isNullOrEmpty()) {
                val savedFile = viewModel.saveTasksToInternalStorage(tasks)
                android.widget.Toast.makeText(requireContext(), "Сохранено: ${savedFile.name}", android.widget.Toast.LENGTH_SHORT).show()
            } else {
                android.widget.Toast.makeText(requireContext(), "Нет данных для сохранения", android.widget.Toast.LENGTH_SHORT).show()
            }
        }
        binding.buttonExportPDF.setOnClickListener {
            exportToPDF(binding.constrainLayout)
        }
        viewModel.tasksForMonth.observe(viewLifecycleOwner) { task ->
            if (task.isNullOrEmpty()) return@observe

            val completedCount = task.count { it.check }.toFloat()
            val totalCount = task.size.toFloat()
            val remainingCount = totalCount - completedCount

            val entries = listOf(
                PieEntry(completedCount, "Выполнено"),
                PieEntry(remainingCount, "Осталось")
            )

            val dataSet = PieDataSet(entries, "").apply {
                colors = listOf(Color.GREEN, Color.LTGRAY)
                valueTextSize = 14f
            }

            binding.pieChart.data = PieData(dataSet)
            binding.pieChart.centerText = "За месяц: ${task.size}"
            binding.pieChart.invalidate()

            barChart.xAxis.valueFormatter = object : ValueFormatter() {
                private val sdf = SimpleDateFormat("dd MMM", Locale.getDefault())
                override fun getFormattedValue(value: Float): String {
                    return sdf.format(Date(value.toLong() * 86400000L))
                }
            }
            val barEntries = task.filter { it.check }
                .groupBy { it.date / 86400000L }
                .map { (day, list) ->
                    com.github.mikephil.charting.data.BarEntry(day.toFloat(), list.size.toFloat())
                }.sortedBy { it.x }
            barChart.apply {
                description.isEnabled = false
                xAxis.position = XAxis.XAxisPosition.BOTTOM
                xAxis.setDrawGridLines(false)
                axisRight.isEnabled = false
                animateY(1000)
            }

            val barDataSet = BarDataSet(barEntries, "Выполненные задачи")
            barDataSet.color = Color.BLUE
            barDataSet.valueTextSize = 12f

            barChart.data = BarData(barDataSet)
            barChart.invalidate()
        }

    }
    fun exportToPDF(view: View) {
        val pdfDocument = PdfDocument()

        val pageInfo = PdfDocument.PageInfo.Builder(view.width, view.height, 1).create()
        val page = pdfDocument.startPage(pageInfo)

        val canvas: Canvas = page.canvas
        view.draw(canvas)

        pdfDocument.finishPage(page)

        val file = File(requireContext().filesDir, "statistics_report.pdf")

        try {
            pdfDocument.writeTo(FileOutputStream(file))
            android.widget.Toast.makeText(requireContext(), "PDF сохранен: ${file.name}", android.widget.Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            e.printStackTrace()
            android.widget.Toast.makeText(requireContext(), "Ошибка при создании PDF", android.widget.Toast.LENGTH_SHORT).show()
        }
        pdfDocument.close()
    }

}
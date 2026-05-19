package com.example.trecker

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.icu.util.Calendar
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.DatePicker
import android.widget.TextView
import android.widget.TimePicker
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.trecker.databinding.AddFragmentBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale


class Add_fragment : Fragment(), DatePickerDialog.OnDateSetListener,TimePickerDialog.OnTimeSetListener {
    private lateinit var buttonBack: Button
    private lateinit var buttonSave: Button
    private lateinit var textEnterDate: TextView
    private lateinit var textEnterTime: TextView
    private val calenadr= Calendar.getInstance()
    private val formatter= SimpleDateFormat("dd.MM.yyyy", Locale.US)
    val timeFormatter = SimpleDateFormat("HH:mm", Locale.US)
    private lateinit var binding: AddFragmentBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding= AddFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val taskDB = TaskDb.getDB(requireContext())
        textEnterDate=binding.textEnterDate
        textEnterTime=binding.textEnterTime
        buttonBack =binding.buttonBack
        buttonSave=binding.buttonSave
        buttonBack.setOnClickListener {
            findNavController().navigate(R.id.action_add_fragment_to_task_fragment)
        }
        val offset : Array<Long> = arrayOf(300000, 3600000,86400000)
        buttonSave.setOnClickListener {
            val taskName = binding.textEnterName.text.toString()
            if (taskName.isEmpty()) {
                binding.textEnterName.error = "Введите название задачи"
                binding.textEnterName.requestFocus()
                return@setOnClickListener
            }
            val triggerTime = calenadr.timeInMillis - offset[binding.timeSpin.selectedItemId.toInt()]
            val delay = triggerTime - System.currentTimeMillis()
            if (binding.notificationSwitch.isChecked && delay > 0) {
                scheduleWork(taskName, delay, "task_notify_$triggerTime")
            }
            val task=Task(
                null,
                false,
                binding.textEnterName.text.toString(),
                binding.textEnterDesc.text.toString(),
                calenadr.timeInMillis,
                binding.categorySpin.getSelectedItem().toString(),
                binding.prioritySpin.getSelectedItem().toString(),
                binding.repeatSpin.getSelectedItem().toString(),
                 offset[binding.timeSpin.selectedItemId.toInt()],
                 300000,
                binding.notificationSwitch.isChecked
            )
            lifecycleScope.launch(Dispatchers.IO) {
                taskDB.getDAO().insertTask(task)

                launch(Dispatchers.Main) {
                    findNavController().navigate(R.id.action_add_fragment_to_task_fragment)
                }
            }

        }
        textEnterDate.setOnClickListener {
            DatePickerDialog(
                requireContext(),
                this,
                calenadr.get(Calendar.YEAR),
                calenadr.get(Calendar.MONTH),
                calenadr.get(Calendar.DAY_OF_MONTH))
                .show()
        }
        textEnterTime.setOnClickListener {
            TimePickerDialog(
                requireContext(),
                this,
                calenadr.get(Calendar.HOUR_OF_DAY),
                calenadr.get(Calendar.MINUTE),
                true
            ).show()
        }


        val categories = arrayOf("Работа", "Дом", "Учеба")
        val priority = arrayOf("Высокий", "Средний", "Низкий")
        val repeat = arrayOf("Ежедневно", "Ежемесячно","Никогда")
        val time = arrayOf("5 мин", "1 час ","1 день")

        val catAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            categories
        )

        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.categorySpin.adapter = catAdapter
        binding.categorySpin.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {}
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        val prioAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            priority
        )
        prioAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.prioritySpin.adapter = prioAdapter
        binding.prioritySpin.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {}
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
        val repeatAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            repeat
        )
        repeatAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.repeatSpin.adapter = repeatAdapter
        binding.repeatSpin.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {}
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
        val timeAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            time
        )
        timeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.timeSpin.adapter = timeAdapter
        binding.timeSpin.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {}
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

    }

    override fun onDateSet(
        view: DatePicker?,
        year: Int,
        month: Int,
        dayOfMonth: Int
    ) {
        calenadr.set(year,month,dayOfMonth)
        binding.textEnterDate.text =formatter.format(calenadr.timeInMillis)
    }

    override fun onTimeSet(
        view: TimePicker?,
        hourOfDay: Int,
        minute: Int
    ) {
        calenadr.set(Calendar.HOUR_OF_DAY, hourOfDay)
        calenadr.set(Calendar.MINUTE, minute)
        textEnterTime.text = timeFormatter.format(calenadr.time)
    }
    private fun scheduleWork(taskName: String, delay: Long, tag: String) {
        val data = androidx.work.Data.Builder()
            .putString("TASK_NAME", taskName)
            .build()

        val workRequest = androidx.work.OneTimeWorkRequestBuilder<NotificationWorker>()
            .setInitialDelay(delay, java.util.concurrent.TimeUnit.MILLISECONDS)
            .setInputData(data)
            .addTag(tag)
            .build()

        androidx.work.WorkManager.getInstance(requireContext()).enqueue(workRequest)
    }

}
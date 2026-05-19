package com.example.trecker

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.trecker.databinding.TaskFragmentBinding


class Task_fragment : Fragment() {
    private val viewModel: TaskViewModel by viewModels()
    private lateinit var buttonArch: ImageButton
    private lateinit var buttonCal: ImageButton
    private lateinit var binding: TaskFragmentBinding
    private var adapter= Task_adapter()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding= TaskFragmentBinding.inflate(inflater, container, false)
        init()
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        buttonArch =view.findViewById(R.id.buttonToArchive)
        buttonArch.setOnClickListener {
            findNavController().navigate(R.id.action_task_fragment_to_archive_fragment)
        }
        buttonCal=view.findViewById(R.id.buttonToCal)
        buttonCal.setOnClickListener {
            findNavController().navigate(R.id.action_task_fragment_to_calendar_fragment)
        }

        viewModel.activeTask.observe(viewLifecycleOwner) { task ->
            adapter.submitList(task)
        }
        adapter.onDeleteClick= { task ->
            viewModel.deleteTask(task)
        }
        adapter.onStatusChange = { updatedTask ->
            viewModel.updateTask(updatedTask)
        }

            binding.filterGroup.setOnCheckedStateChangeListener { _, checkedIds ->
                val checkedId = checkedIds.firstOrNull()

                 when (checkedId) {
                     R.id.chipData -> {
                         showDatePicker()
                     }
                    R.id.chipLow ->  viewModel.setActiveFilter("Низкий")
                    R.id.chipMedium ->viewModel.setActiveFilter("Средний")
                    R.id.chipHigh ->viewModel.setActiveFilter("Высокий")
                    R.id.chipHome ->viewModel.setActiveFilter("Дом")
                    R.id.chipWork ->viewModel.setActiveFilter("Работа")
                    R.id.chipLearn ->viewModel.setActiveFilter("Учёба")
                    else -> {
                        viewModel.setActiveFilter(null)
                        viewModel.setActiveDateFilter(null)
                    }
                }
                viewModel.activeFilteredTasks.observe(viewLifecycleOwner) { task ->
                    adapter.submitList(task)

            }

        }

    }
    private fun init()=with(binding){
        taskView.layoutManager= LinearLayoutManager(requireContext())
        taskView.adapter=adapter
        addButton.setOnClickListener {
            findNavController().navigate(R.id.action_task_fragment_to_add_fragment)
        }
    }
    private fun showDatePicker() {
        val datePicker = com.google.android.material.datepicker.MaterialDatePicker.Builder.datePicker()
            .setTitleText("Выберите дату")
            .setSelection(com.google.android.material.datepicker.MaterialDatePicker.todayInUtcMilliseconds())
            .build()

        datePicker.addOnPositiveButtonClickListener { selection ->
            viewModel.setActiveDateFilter(selection)
        }

        datePicker.addOnCancelListener {
            binding.filterGroup.clearCheck()
        }

        datePicker.show(childFragmentManager, "DATE_PICKER")
    }

}
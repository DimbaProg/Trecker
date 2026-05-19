package com.example.trecker

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.trecker.databinding.ArchiveFragmentBinding
import com.example.trecker.databinding.TaskFragmentBinding
import kotlin.getValue

class Archive_fragment : Fragment() {
    private lateinit var buttonTask: ImageButton
    private lateinit var binding: ArchiveFragmentBinding
    private var adapter= Task_adapter()
    private val viewModel: TaskViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding= ArchiveFragmentBinding.inflate(inflater, container, false)
        init()
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        buttonTask =binding.buttonToTask
        buttonTask.setOnClickListener {
            findNavController().navigate(R.id.action_archive_fragment_to_task_fragment)
        }
        binding.buttonToStat.setOnClickListener {
            findNavController().navigate(R.id.action_archive_fragment_to_stat_fragment)

        }
        viewModel.completedTask.observe(viewLifecycleOwner) { task ->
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
                R.id.chipLow ->  viewModel.setArchiveFilter("Низкий")
                R.id.chipMedium ->viewModel.setArchiveFilter("Средний")
                R.id.chipHigh ->viewModel.setArchiveFilter("Высокий")
                R.id.chipHome ->viewModel.setArchiveFilter("Дом")
                R.id.chipWork ->viewModel.setArchiveFilter("Работа")
                R.id.chipLearn ->viewModel.setArchiveFilter("Учёба")
                else -> {
                    viewModel.setArchiveFilter(null)
                    viewModel.setArchiveDateFilter(null)
                }
            }
            viewModel.archiveFilteredTasks.observe(viewLifecycleOwner) { task ->
                adapter.submitList(task)

            }

        }
    }
    private fun init()=with(binding){
        taskView.layoutManager= LinearLayoutManager(requireContext())
        taskView.adapter=adapter
    }
    private fun showDatePicker() {
        val datePicker = com.google.android.material.datepicker.MaterialDatePicker.Builder.datePicker()
            .setTitleText("Выберите дату")
            .setSelection(com.google.android.material.datepicker.MaterialDatePicker.todayInUtcMilliseconds())
            .build()

        datePicker.addOnPositiveButtonClickListener { selection ->
            viewModel.setArchiveDateFilter(selection)
        }

        datePicker.addOnCancelListener {
            binding.filterGroup.clearCheck()
        }

        datePicker.show(childFragmentManager, "DATE_PICKER")
    }

}
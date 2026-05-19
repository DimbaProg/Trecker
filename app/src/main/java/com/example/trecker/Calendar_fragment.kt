package com.example.trecker

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.navigation.fragment.findNavController
import com.example.trecker.databinding.CalendarFragmentBinding
import androidx.compose.material3.MaterialTheme
import androidx.fragment.app.viewModels


class Calendar_fragment : Fragment() {
    private lateinit var binding: CalendarFragmentBinding
    private val viewModel: TaskViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = CalendarFragmentBinding.inflate(inflater, container, false)
        binding.composeView.apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                MaterialTheme {
                    CalendarScreen(
                        viewModel = viewModel,
                        onNavigateToTasks = {
                            findNavController().navigate(R.id.action_calendar_fragment_to_task_fragment)
                        }
                    )
                }
            }
        }
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.buttonToTask2.setOnClickListener {
            findNavController().navigate(R.id.action_calendar_fragment_to_task_fragment)
        }


    }
}
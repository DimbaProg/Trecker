package com.example.trecker

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.trecker.databinding.TaskItemBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class Task_adapter: RecyclerView.Adapter<Task_adapter.Task_holder>() {
 val task_list = ArrayList<Task>()

 var onDeleteClick: ((Task) -> Unit)? = null
 var onStatusChange: ((Task) -> Unit)? = null
 override fun onCreateViewHolder(
  parent: ViewGroup,
  viewType: Int
 ): Task_holder {
  val view = LayoutInflater.from(parent.context).inflate(R.layout.task_item, parent, false)

  return Task_holder(view)
 }

 override fun onBindViewHolder(
  holder: Task_holder,
  position: Int
 ) {
  holder.bind(task_list[position],onDeleteClick, onStatusChange)
 }

 override fun getItemCount(): Int {
  return task_list.size
 }

 fun submitList(newList: List<Task>) {
  task_list.clear()
  task_list.addAll(newList)
  notifyDataSetChanged()
 }

 class Task_holder(item: View) : RecyclerView.ViewHolder(item) {
  val formatter = SimpleDateFormat("dd.MM.yyyy : HH:mm", Locale.getDefault())
  val binding = TaskItemBinding.bind(item)

  fun bind(task: Task, onDeleteClick: ((Task) -> Unit)?, onStatusChange: ((Task) -> Unit)?) = with(binding)
  {
   checkBox.setOnCheckedChangeListener(null)
   checkBox.isChecked = task.check
   textName.text = task.name
   textDesc.text = task.desc
   textCategory.text=task.category
   textPriority.text=task.priority
   textRepeat.text=task.repeat
   textDate.text = formatter.format(Date(task.date))
   root.setOnLongClickListener {
    onDeleteClick?.invoke(task)
    true
   }
   checkBox.setOnCheckedChangeListener { _, isChecked ->
    if (bindingAdapterPosition != RecyclerView.NO_POSITION) {
     val updatedTask = task.copy(check = isChecked)
     onStatusChange?.invoke(updatedTask)
    }
   }

  }
 }
}
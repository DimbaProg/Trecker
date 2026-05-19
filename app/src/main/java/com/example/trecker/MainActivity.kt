package com.example.trecker

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.view.MenuItem
import androidx.navigation.findNavController
import com.example.trecker.CalendarWidget.Companion.NavigationKey
import com.example.trecker.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        val shouldNavigate = intent.getBooleanExtra(NavigationKey.name, false)

        if (shouldNavigate) {
            findNavController(R.id.nav_host_fragment_content_main).navigate(R.id.action_task_fragment_to_add_fragment)
        }
    }


    override fun onOptionsItemSelected(item: MenuItem): Boolean {

        return when (item.itemId) {
            R.id.action_settings -> true
            else -> super.onOptionsItemSelected(item)
        }
    }

}
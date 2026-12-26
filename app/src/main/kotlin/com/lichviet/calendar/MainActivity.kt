package com.lichviet.calendar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { LichVietApp() }
    }

    override fun onResume() {
        super.onResume()
        val app = applicationContext
        appScope.launch { Reminders.reschedule(app) }
    }
}

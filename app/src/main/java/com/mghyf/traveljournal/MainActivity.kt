package com.mghyf.traveljournal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mghyf.traveljournal.screen.TravelJournalApp
import com.mghyf.traveljournal.ui.theme.TravelJournalTheme
import com.mghyf.traveljournal.viewmodel.TravelViewModel
import com.mghyf.traveljournal.viewmodel.TravelViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as TravelJournalApplication).container

        setContent {
            TravelJournalTheme {
                val viewModel: TravelViewModel = viewModel(
                    factory = TravelViewModelFactory(container, this)
                )
                TravelJournalApp(viewModel = viewModel)
            }
        }
    }
}

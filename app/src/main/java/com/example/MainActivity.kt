package com.example

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AdhesiveViewModel
import com.example.ui.MainScreen
import com.example.ui.theme.TheRightAdhesiveTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TheRightAdhesiveTheme {
                val context = LocalContext.current
                val app = context.applicationContext as Application
                val viewModel: AdhesiveViewModel = viewModel(
                    factory = AdhesiveViewModel.Factory(app)
                )
                MainScreen(viewModel = viewModel)
            }
        }
    }
}

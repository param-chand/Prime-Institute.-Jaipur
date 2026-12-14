package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.local.PrimeDatabase
import com.example.data.repository.PrimeRepository
import com.example.ui.screens.PrimeAppRoot
import com.example.ui.state.PrimeViewModel
import com.example.ui.theme.PrimeInstituteTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PrimeInstituteTheme {
                val vm: PrimeViewModel = viewModel(
                    factory = viewModelFactory {
                        initializer {
                            val app = checkNotNull(this[APPLICATION_KEY])
                            val db = PrimeDatabase.getInstance(app)
                            PrimeViewModel(PrimeRepository(db.primeDao(), app))
                        }
                    }
                )
                val uiState by vm.uiState.collectAsStateWithLifecycle()
                PrimeAppRoot(uiState = uiState, viewModel = vm)
            }
        }
    }
}

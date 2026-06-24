package com.pictionary.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.pictionary.app.navigation.PictionaryNavGraph
import com.pictionary.app.ui.theme.PictionaryTheme
import com.pictionary.app.viewmodel.GameViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val wordRepository = (application as PictionaryApplication).wordRepository
        setContent {
            PictionaryTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val viewModel: GameViewModel = viewModel(
                        factory = GameViewModel.Factory(wordRepository)
                    )
                    PictionaryNavGraph(viewModel = viewModel)
                }
            }
        }
    }
}

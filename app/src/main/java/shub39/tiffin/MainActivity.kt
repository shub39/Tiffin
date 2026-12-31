package shub39.tiffin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import shub39.tiffin.mvi.TiffinViewModel
import shub39.tiffin.ui.TiffinApp

class MainActivity : ComponentActivity() {

    private val viewModel: TiffinViewModel by viewModels {
        TiffinViewModel.factory((application as TiffinApplication).container)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TiffinApp(viewModel = viewModel)
        }
    }
}

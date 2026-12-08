package com.example.quickscan

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.rememberNavController
import com.example.quickscan.camera.controller.CameraController
import com.example.quickscan.presentation.navigation.QuickScanNavHost
import com.example.quickscan.presentation.scanner.ScanViewModel
import com.example.quickscan.presentation.scanner.ScannerScreen
import com.example.quickscan.ui.theme.QuickScanTheme
import dagger.hilt.android.AndroidEntryPoint
import jakarta.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var cameraController: CameraController

    private val viewModel: ScanViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            QuickScanTheme {
                val navController = rememberNavController()

                QuickScanNavHost(
                    navController = navController,
                    cameraController = cameraController,
                    lifecycleOwner = this,
                    viewModel = viewModel
                )
            }
        }
    }

    override fun onDestroy() {
        Log.d("CameraController", "Activity destroyed")
        super.onDestroy()
    }
}

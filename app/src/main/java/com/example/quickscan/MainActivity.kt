package com.example.quickscan

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.navigation.compose.rememberNavController
import com.example.quickscan.camera.controller.CameraController
import com.example.quickscan.presentation.navigation.QuickScanNavHost
import com.example.quickscan.presentation.ScanViewModel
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

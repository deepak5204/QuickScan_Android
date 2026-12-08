package com.example.quickscan.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.LifecycleOwner
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.quickscan.camera.controller.CameraController
import com.example.quickscan.presentation.HomeScreen
import com.example.quickscan.presentation.history.ScanHistoryScreen
import com.example.quickscan.presentation.scanner.ScanViewModel
import com.example.quickscan.presentation.scanner.ScannerScreen
import androidx.compose.runtime.collectAsState


@Composable
fun QuickScanNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    cameraController: CameraController,
    lifecycleOwner: LifecycleOwner,
    viewModel: ScanViewModel
) {
    NavHost(
        navController = navController,
        startDestination = ScreenRoute.Home.route
    ){

        composable(ScreenRoute.Home.route) {
            HomeScreen(
                onStartScanning = {
                    navController.navigate(ScreenRoute.Scanner.route)
                },
                onOpenHistory = {
                    navController.navigate(ScreenRoute.History.route)
                }
            )
        }

        composable(ScreenRoute.Scanner.route) {
            ScannerScreen(
                cameraController = cameraController,
                lifecycleOwner = lifecycleOwner,
                viewModel = viewModel,
                onOpenHistory = {
                    navController.navigate(ScreenRoute.History.route)
                }
            )
        }


        composable(ScreenRoute.History.route) {
            ScanHistoryScreen(
                scanHistory = viewModel.uiState.collectAsState().value.scanHistory,
                onDeleteScan = viewModel::deleteScan,
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
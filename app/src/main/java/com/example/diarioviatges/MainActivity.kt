package com.example.diarioviatges

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.diarioviatges.ui.FormScreen
import com.example.diarioviatges.ui.HistoryScreen
import com.example.diarioviatges.ui.PostalScreen
import com.example.diarioviatges.ui.TravelDiaryViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface {
                    val navController = rememberNavController()
                    val diaryViewModel: TravelDiaryViewModel = viewModel()
                    val state by diaryViewModel.uiState.collectAsState()

                    NavHost(navController = navController, startDestination = "form") {
                        composable("form") {
                            FormScreen(
                                state = state,
                                viewModel = diaryViewModel,
                                onCreate = {
                                    if (diaryViewModel.createRoute() != null) {
                                        navController.navigate("postal")
                                    }
                                },
                                onHistory = { navController.navigate("history") }
                            )
                        }
                        composable("postal") {
                            val route = state.selectedRoute
                            if (route != null) {
                                PostalScreen(
                                    route = route,
                                    exportText = diaryViewModel.exportText(route),
                                    onBack = { navController.popBackStack() },
                                    onNewRoute = {
                                        diaryViewModel.clearForm()
                                        navController.popBackStack("form", false)
                                    }
                                )
                            }
                        }
                        composable("history") {
                            HistoryScreen(
                                routes = state.routes,
                                onBack = { navController.popBackStack() },
                                onSelect = {
                                    diaryViewModel.selectRoute(it)
                                    navController.navigate("postal")
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

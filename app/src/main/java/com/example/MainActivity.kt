package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.screens.CanvasWorkspaceScreen
import com.example.ui.screens.DocWorkspaceScreen
import com.example.ui.screens.MainHomeScreen
import com.example.ui.screens.SheetWorkspaceScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.ProjectViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Support modern immersive full edge-to-edge screens
        enableEdgeToEdge()
        
        setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                val projectViewModel: ProjectViewModel = viewModel()

                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "home",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        // 1. Core Home / Templates selection dashboard
                        composable("home") {
                            MainHomeScreen(
                                viewModel = projectViewModel,
                                onNavigateToCanvas = { id ->
                                    navController.navigate("canvas/$id")
                                },
                                onNavigateToDoc = { id ->
                                    navController.navigate("doc/$id")
                                },
                                onNavigateToSheet = { id ->
                                    navController.navigate("sheet/$id")
                                }
                            )
                        }

                        // 2. Canva Design element editor
                        composable(
                            route = "canvas/{projectId}",
                            arguments = listOf(navArgument("projectId") { type = NavType.IntType })
                        ) { backStackEntry ->
                            val id = backStackEntry.arguments?.getInt("projectId") ?: 0
                            CanvasWorkspaceScreen(
                                viewModel = projectViewModel,
                                projectId = id,
                                onNavigateBack = {
                                    navController.popBackStack()
                                    projectViewModel.saveCurrentProjectState()
                                }
                            )
                        }

                        // 3. Word-style Word document editor
                        composable(
                            route = "doc/{projectId}",
                            arguments = listOf(navArgument("projectId") { type = NavType.IntType })
                        ) { backStackEntry ->
                            val id = backStackEntry.arguments?.getInt("projectId") ?: 0
                            DocWorkspaceScreen(
                                viewModel = projectViewModel,
                                projectId = id,
                                onNavigateBack = {
                                    navController.popBackStack()
                                    projectViewModel.saveCurrentProjectState()
                                }
                            )
                        }

                        // 4. Excel-style Formula calculation grid spread
                        composable(
                            route = "sheet/{projectId}",
                            arguments = listOf(navArgument("projectId") { type = NavType.IntType })
                        ) { backStackEntry ->
                            val id = backStackEntry.arguments?.getInt("projectId") ?: 0
                            SheetWorkspaceScreen(
                                viewModel = projectViewModel,
                                projectId = id,
                                onNavigateBack = {
                                    navController.popBackStack()
                                    projectViewModel.saveCurrentProjectState()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    androidx.compose.material3.Text(text = "Hello $name!", modifier = modifier)
}

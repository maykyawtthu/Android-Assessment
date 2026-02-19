package com.assessment.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.assessment.app.ui.screens.LoginScreen
import com.assessment.app.ui.screens.PinScreen
import com.assessment.app.ui.screens.TextCheckScreen
import com.assessment.app.ui.theme.AssessmentTheme

@OptIn(ExperimentalComposeUiApi::class)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AssessmentTheme {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .semantics { testTagsAsResourceId = true }
                ) {
                    val navController = rememberNavController()

                    NavHost(
                        navController = navController,
                        startDestination = Screen.Login.route
                    ) {
                        composable(Screen.Login.route) {
                            LoginScreen(
                                onLoginSuccess = {
                                    navController.navigate(Screen.TextCheck.route)
                                }
                            )
                        }

                        composable(Screen.TextCheck.route) {
                            TextCheckScreen(
                                onTestText = {
                                    navController.navigate(Screen.Pin.route)
                                },
                                onNotTestText = {
                                    finishAffinity()
                                }
                            )
                        }

                        composable(Screen.Pin.route) {
                            PinScreen()
                        }
                    }
                }
            }
        }
    }
}
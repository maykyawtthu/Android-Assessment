package com.assessment.app

sealed class Screen(val route: String) {
    object Login: Screen(route = "login")
    object TextCheck: Screen(route = "text_check")
    object Pin: Screen(route = "pin")
}

package com.example.ternakku.ui.navigation

sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object HewanList : Screen("hewan_list")
    data object HewanDetail : Screen("hewan_detail/{hewanId}") {
        fun createRoute(hewanId: Int): String = "hewan_detail/$hewanId"
    }
    data object HewanCreate : Screen("hewan_form")
    data object HewanEdit : Screen("hewan_form/{hewanId}") {
        fun createRoute(hewanId: Int): String = "hewan_form/$hewanId"
    }
}

package com.tooearly.alarm.ui.nav

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.tooearly.alarm.R
import com.tooearly.alarm.ui.home.HomeScreen
import com.tooearly.alarm.ui.home.HomeViewModel
import com.tooearly.alarm.ui.settings.SettingsScreen
import com.tooearly.alarm.ui.story.StoryScreen

@Composable
fun NavGraph() {
    val nav = rememberNavController()
    val vm: HomeViewModel = viewModel()
    val ui by vm.ui.collectAsStateWithLifecycle()
    val first = ui.alarms.firstOrNull()
    val boy = first?.boyName?.takeIf { it.isNotBlank() } ?: stringResource(R.string.default_boy)
    val girl = first?.girlName?.takeIf { it.isNotBlank() } ?: stringResource(R.string.default_girl)

    NavHost(nav, startDestination = "home") {
        composable("home") { HomeScreen(vm, { nav.navigate("story") }, { nav.navigate("settings") }) }
        composable("settings") { SettingsScreen { nav.popBackStack() } }
        composable("story") {
            StoryScreen(boy, girl) { vm.markStorySeen(); nav.popBackStack() }
        }
    }
    LaunchedEffect(ui.loaded, ui.storySeen) {
        if (ui.loaded && !ui.storySeen) nav.navigate("story")
    }
}

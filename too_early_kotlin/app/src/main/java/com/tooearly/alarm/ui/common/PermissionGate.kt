package com.tooearly.alarm.ui.common

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable

/** Returns a function: ask(listOfPermissions). No-op when the list is empty. */
@Composable
fun rememberAskPermissions(onResult: (Map<String, Boolean>) -> Unit = {}): (List<String>) -> Unit {
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions(), onResult)
    return { perms -> if (perms.isNotEmpty()) launcher.launch(perms.toTypedArray()) }
}

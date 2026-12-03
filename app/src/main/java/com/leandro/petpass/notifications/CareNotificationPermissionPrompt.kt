package com.leandro.petpass.notifications

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

@Composable
fun CareNotificationPermissionPrompt(hasReminders: Boolean) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || !hasReminders) return

    val context = LocalContext.current
    val preferences = remember(context) {
        context.getSharedPreferences(PREFERENCES_NAME, 0)
    }
    val permissionGranted = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.POST_NOTIFICATIONS
    ) == PackageManager.PERMISSION_GRANTED
    var showPrompt by remember {
        mutableStateOf(
            !permissionGranted &&
                !preferences.getBoolean(PERMISSION_PROMPTED_KEY, false)
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {}

    if (showPrompt) {
        AlertDialog(
            onDismissRequest = {
                preferences.edit().putBoolean(PERMISSION_PROMPTED_KEY, true).apply()
                showPrompt = false
            },
            title = { Text("Ative os lembretes do PetPass") },
            text = {
                Text(
                    "Podemos avisar você um dia antes e no dia de vacinas, vermífugos, exames e consultas."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        preferences.edit().putBoolean(PERMISSION_PROMPTED_KEY, true).apply()
                        showPrompt = false
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                ) {
                    Text("Ativar notificações")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        preferences.edit().putBoolean(PERMISSION_PROMPTED_KEY, true).apply()
                        showPrompt = false
                    }
                ) {
                    Text("Agora não")
                }
            }
        )
    }
}

private const val PREFERENCES_NAME = "care_notification_preferences"
private const val PERMISSION_PROMPTED_KEY = "notification_permission_prompted"

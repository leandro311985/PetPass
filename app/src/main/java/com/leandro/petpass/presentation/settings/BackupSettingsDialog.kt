package com.leandro.petpass.presentation.settings

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.leandro.petpass.util.BackupManager
import kotlinx.coroutines.launch

@Composable
fun BackupSettingsDialog(
    backupManager: BackupManager,
    onDismissRequest: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/zip")
    ) { uri: Uri? ->
        if (uri != null) {
            isLoading = true
            statusMessage = "Exportando dados e fotos..."
            isError = false
            scope.launch {
                backupManager.exportBackup(uri)
                    .onSuccess {
                        isLoading = false
                        statusMessage = "Backup exportado com sucesso!"
                    }
                    .onFailure { error ->
                        isLoading = false
                        isError = true
                        statusMessage = "Falha ao exportar backup: ${error.message}"
                    }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            isLoading = true
            statusMessage = "Restaurando dados e fotos..."
            isError = false
            scope.launch {
                backupManager.importBackup(uri)
                    .onSuccess {
                        isLoading = false
                        statusMessage = "Dados restaurados com sucesso!"
                    }
                    .onFailure { error ->
                        isLoading = false
                        isError = true
                        statusMessage = "Falha ao restaurar backup: ${error.message}"
                    }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Storage,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Backup & Segurança",
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Salve todos os dados dos pets, históricos e fotos em um arquivo seguro ou restaure de um backup anterior.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (isLoading) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                        Text(
                            text = statusMessage ?: "Processando...",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                } else {
                    statusMessage?.let { msg ->
                        Text(
                            text = msg,
                            color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                OutlinedButton(
                    onClick = {
                        val fileName = "petpass_backup_${System.currentTimeMillis() / 1000}.petpass"
                        exportLauncher.launch(fileName)
                    },
                    enabled = !isLoading,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.CloudUpload,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Exportar Backup (.petpass)")
                }

                Button(
                    onClick = {
                        importLauncher.launch(arrayOf("*/*", "application/zip", "application/octet-stream"))
                    },
                    enabled = !isLoading,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.CloudDownload,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Restaurar Backup")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismissRequest) {
                Text("Fechar")
            }
        }
    )
}

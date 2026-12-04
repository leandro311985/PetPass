package com.leandro.petpass.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.tooling.preview.Preview
import com.leandro.petpass.ui.theme.PetPassTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.leandro.petpass.presentation.rgCard.PetRgInteractiveCard
import com.leandro.petpass.presentation.rgCard.PetRgUiModel
import com.leandro.petpass.util.CardExportUtils
import com.leandro.petpass.util.CardShareUtils
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PetPassHomeScreen(
    pets: List<PetHomeUiModel>,
    selectedPetIndex: Int,
    onSelectPet: (Int) -> Unit,
    onAddPetClick: () -> Unit,
    onPetDetailsClick: (String) -> Unit,
    onShareRgClick: (PetRgUiModel) -> Unit,
    onEditPetClick: (String) -> Unit,
    onNavigateToVaccines: (String) -> Unit,
    onNavigateToWeight: (String) -> Unit,
    onNavigateToExams: (String) -> Unit,
    onNavigateToJournal: (String) -> Unit = {},
    onBackupClick: () -> Unit = {},
    onCompleteReminder: (String) -> Unit
) {
    val currentPet = pets.getOrNull(selectedPetIndex)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showShareDialog by remember { mutableStateOf(false) }
    var reminderToComplete by remember { mutableStateOf<HealthReminderUiModel?>(null) }
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    if (showShareDialog && currentPet != null) {
        val pet = currentPet.rgData
        AlertDialog(
            onDismissRequest = { showShareDialog = false },
            title = { Text("Compartilhar RG do ${pet.name}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Escolha o formato de compartilhamento:")

                    OutlinedButton(
                        onClick = {
                            showShareDialog = false
                            CardShareUtils.sharePetInfoText(context, pet)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("📄 Compartilhar Texto com Link")
                    }

                    OutlinedButton(
                        onClick = {
                            showShareDialog = false
                            scope.launch {
                                val bitmap = CardExportUtils.generateCardBitmap(pet, isBack = false)
                                CardExportUtils.shareBitmap(context, bitmap, "RG_${pet.name}_Frente")
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("🖼️ Compartilhar Imagem (Alta Resolução)")
                    }

                    OutlinedButton(
                        onClick = {
                            showShareDialog = false
                            scope.launch {
                                CardExportUtils.sharePdf(context, pet)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("📑 Compartilhar PDF do RG (Frente e Verso)")
                    }

                    Button(
                        onClick = {
                            showShareDialog = false
                            scope.launch {
                                CardExportUtils.shareMedicalReportPdf(context, pet)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("🏥 Prontuário Veterinário Completo (PDF)")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showShareDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    reminderToComplete?.let { reminder ->
        AlertDialog(
            onDismissRequest = { reminderToComplete = null },
            title = { Text("Concluir cuidado?") },
            text = {
                Text("Deseja marcar ${reminder.category.lowercase()} “${reminder.title}” como realizado?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onCompleteReminder(reminder.id)
                        reminderToComplete = null
                    }
                ) {
                    Text("Sim, concluir")
                }
            },
            dismissButton = {
                TextButton(onClick = { reminderToComplete = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Pets,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "PetPass",
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onBackupClick) {
                        Icon(
                            imageVector = Icons.Default.Storage,
                            contentDescription = "Backup & Restauração",
                            tint = Color.White
                        )
                    }
                    IconButton(onClick = { /* Notificações */ }) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = "Notificações",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    actionIconContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        },
        bottomBar = {
            if (currentPet != null) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White
                ) {
                    val navColors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = Color.White,
                        indicatorColor = Color.White,
                        unselectedIconColor = Color.White.copy(alpha = 0.7f),
                        unselectedTextColor = Color.White.copy(alpha = 0.7f)
                    )

                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = { Icon(Icons.Default.Home, contentDescription = null) },
                        label = { Text("Início") },
                        colors = navColors
                    )
                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = {
                            selectedTab = 1
                            onNavigateToVaccines(currentPet.rgData.id)
                        },
                        icon = { Icon(Icons.Default.MedicalServices, contentDescription = null) },
                        label = { Text("Saúde") },
                        colors = navColors
                    )
                    NavigationBarItem(
                        selected = selectedTab == 2,
                        onClick = {
                            selectedTab = 2
                            onNavigateToJournal(currentPet.rgData.id)
                        },
                        icon = { Icon(Icons.Default.AutoStories, contentDescription = null) },
                        label = { Text("Momentos") },
                        colors = navColors
                    )
                }
            }
        }
    ) { innerPadding ->
        if (currentPet == null) {
            EmptyPetState(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                onAddPetClick = onAddPetClick
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(innerPadding)
            ) {
                PetSelectorRow(
                    pets = pets.map { it.rgData },
                    selectedIndex = selectedPetIndex,
                    onSelectPet = onSelectPet,
                    onAddPetClick = onAddPetClick,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    when (selectedTab) {
                        0 -> {
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.primary
                                    ),
                                    shape = RoundedCornerShape(20.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(20.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "Que bom ter vocês por aqui!",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color.White.copy(alpha = 0.9f)
                                        )
                                        Text(
                                            text = "Um espaço especial para ${currentPet.rgData.name}",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "Carteirinha do pet",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    PetRgInteractiveCard(pet = currentPet.rgData)
                                    TextButton(
                                        onClick = { onPetDetailsClick(currentPet.rgData.id) },
                                        modifier = Modifier.align(Alignment.End)
                                    ) {
                                        Text("Ver detalhes do pet")
                                    }
                                }
                            }
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            onShareRgClick(currentPet.rgData)
                                            showShareDialog = true
                                        },
                                        modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary
                                        ),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Share,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Compartilhar RG")
                                    }
                                    OutlinedButton(
                                        onClick = { onEditPetClick(currentPet.rgData.id) },
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Editar dados",
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                        1 -> {
                            item {
                                currentPet.medicalAlert?.let { alert ->
                                    MedicalAlertBanner(alertText = alert)
                                }
                            }
                            item {
                                HealthSummarySection(
                                    weightKg = currentPet.currentWeightKg,
                                    lastVetVisit = currentPet.lastVetVisit,
                                    onWeightClick = { onNavigateToWeight(currentPet.rgData.id) },
                                    onVaccinesClick = { onNavigateToVaccines(currentPet.rgData.id) },
                                    onExamsClick = { onNavigateToExams(currentPet.rgData.id) }
                                )
                            }
                            item {
                                Text(
                                    text = "Próximos cuidados",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                            if (currentPet.upcomingReminders.isEmpty()) {
                                item {
                                    Text(
                                        text = "Tudo em dia! Nenhum exame, vacina ou cuidado pendente.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            } else {
                                items(
                                    items = currentPet.upcomingReminders,
                                    key = { it.id }
                                ) { reminder ->
                                    HealthReminderCard(
                                        reminder = reminder,
                                        onCompleteClick = { reminderToComplete = reminder }
                                    )
                                }
                            }
                        }
                        else -> {
                            item {
                                Text(
                                    text = "Momentos de ${currentPet.rgData.name}",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            item {
                                Text(
                                    text = "Guarde fotos e lembranças especiais: o primeiro dia em casa, aniversários, viagens e muito mais.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            item {
                                PetJournalShortcut(
                                    onClick = { onNavigateToJournal(currentPet.rgData.id) }
                                )
                            }
                        }
                    }

                    item {
                        androidx.compose.foundation.layout.Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "PetPass • v1.0.6",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PetPassHomeScreenPreview() {
    PetPassTheme {
        PetPassHomeScreen(
            pets = listOf(
                PetHomeUiModel(
                    rgData = PetRgUiModel(
                        id = "1",
                        name = "Rex",
                        species = "Cão",
                        breed = "Golden Retriever",
                        birthDate = "10/05/2020",
                        gender = "Macho",
                        rga = "123.456-7",
                        microchip = "985141002345678",
                        ownerName = "Carlos Silva",
                        emergencyPhone = "(11) 99999-8888",
                        photoUrl = null,
                        qrCodeUrl = null
                    ),
                    currentWeightKg = 28.5,
                    lastVetVisit = "15/10/2023",
                    medicalAlert = "Alérgico a Dipirona",
                    upcomingReminders = listOf(
                        HealthReminderUiModel(
                            id = "r1",
                            title = "Vacina V10",
                            dueDate = "20/11/2023",
                            category = "Vacina",
                            isOverdue = false
                        ),
                        HealthReminderUiModel(
                            id = "r2",
                            title = "Vermífugo",
                            dueDate = "01/12/2023",
                            category = "Vermífugo",
                            isOverdue = false
                        )
                    )
                )
            ),
            selectedPetIndex = 0,
            onSelectPet = {},
            onAddPetClick = {},
            onPetDetailsClick = {},
            onShareRgClick = {},
            onEditPetClick = {},
            onNavigateToVaccines = {},
            onNavigateToWeight = {},
            onNavigateToExams = {},
            onCompleteReminder = {}
        )
    }
}

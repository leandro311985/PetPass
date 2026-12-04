package com.leandro.petpass.presentation.weight

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Surface
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.sp
import com.leandro.petpass.domain.model.WeightRecord
import com.leandro.petpass.presentation.common.DateVisualTransformation
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

private val PetPassMint = Color(0xFFE0F2F1)
private val PetPassGreen = Color(0xFF00695C)
private val PetPassGreenDark = Color(0xFF004D40)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeightScreen(
    petName: String,
    state: WeightUiState,
    onEvent: (WeightEvent) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        containerColor = Color(0xFFF5FAF9),
        topBar = {
            TopAppBar(
                title = {
                    Text("Histórico de peso", fontWeight = FontWeight.Bold)
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PetPassMint,
                    titleContentColor = PetPassGreenDark,
                    navigationIconContentColor = PetPassGreen
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = petName,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = PetPassGreenDark
                    )
                    Text(
                        text = "Acompanhe as pesagens e registre a evolução do seu pet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PetPassMint),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                tint = PetPassGreen
                            )
                            Text(
                                text = "Registrar peso",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = PetPassGreenDark,
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                        OutlinedTextField(
                            value = state.weight,
                            onValueChange = { onEvent(WeightEvent.WeightChanged(it)) },
                            label = { Text("Peso (kg) *") },
                            placeholder = { Text("Ex.: 12,5") },
                            singleLine = true,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.MonitorWeight,
                                    contentDescription = null,
                                    tint = PetPassGreen
                                )
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Decimal
                            ),
                            colors = petPassTextFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = state.measuredAt,
                            onValueChange = {
                                onEvent(WeightEvent.MeasuredAtChanged(it.filter(Char::isDigit).take(8)))
                            },
                            label = { Text("Data da pesagem *") },
                            placeholder = { Text("dd/mm/aaaa") },
                            singleLine = true,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.CalendarMonth,
                                    contentDescription = null,
                                    tint = PetPassGreen
                                )
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number
                            ),
                            visualTransformation = DateVisualTransformation,
                            colors = petPassTextFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = state.veterinarian,
                            onValueChange = { onEvent(WeightEvent.VeterinarianChanged(it)) },
                            label = { Text("Veterinário ou clínica (opcional)") },
                            singleLine = true,
                            colors = petPassTextFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = state.notes,
                            onValueChange = { onEvent(WeightEvent.NotesChanged(it)) },
                            label = { Text("Observações (opcional)") },
                            minLines = 2,
                            colors = petPassTextFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        state.errorMessage?.let { message ->
                            Text(
                                text = message,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        state.successMessage?.let { message ->
                            Text(
                                text = message,
                                color = PetPassGreen,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Button(
                            onClick = { onEvent(WeightEvent.Save) },
                            enabled = !state.isSaving,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PetPassGreen,
                                contentColor = Color.White
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (state.isSaving) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = Color.White
                                )
                                Text("Salvando...", modifier = Modifier.padding(start = 8.dp))
                            } else {
                                Text("Salvar peso")
                            }
                        }
                    }
                }
            }

            if (state.records.isNotEmpty()) {
                item {
                    WeightChartCard(records = state.records)
                }
            }

            item {
                Text(
                    text = "Histórico (${state.records.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = PetPassGreenDark
                )
            }

            if (state.records.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = PetPassMint)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MonitorWeight,
                                contentDescription = null,
                                tint = PetPassGreen,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = "Nenhuma pesagem registrada",
                                fontWeight = FontWeight.SemiBold,
                                color = PetPassGreenDark
                            )
                            Text(
                                text = "Os registros de peso aparecerão aqui.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(state.records, key = { it.id }) { record ->
                    WeightHistoryCard(record)
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun WeightChartCard(records: List<WeightRecord>) {
    if (records.isEmpty()) return

    val sortedRecords = remember(records) {
        records.reversed()
    }

    val latestWeight = sortedRecords.last().weightKg
    val firstWeight = sortedRecords.first().weightKg
    val weightDiff = latestWeight - firstWeight

    val ptBrLocale = Locale.forLanguageTag("pt-BR")
    val diffText = when {
        weightDiff > 0 -> "+${DecimalFormat("0.#", DecimalFormatSymbols(ptBrLocale)).format(weightDiff)} kg"
        weightDiff < 0 -> "${DecimalFormat("0.#", DecimalFormatSymbols(ptBrLocale)).format(weightDiff)} kg"
        else -> "Estável"
    }

    val diffColor = when {
        weightDiff > 0 -> Color(0xFF2E7D32)
        weightDiff < 0 -> Color(0xFFC62828)
        else -> PetPassGreen
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PetPassMint)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Evolução do Peso",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = PetPassGreenDark
                    )
                    Text(
                        text = "${sortedRecords.size} pesagens registradas",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    color = diffColor.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = diffText,
                        color = diffColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .padding(top = 8.dp, bottom = 4.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val width = size.width
                    val height = size.height
                    val paddingX = 32.dp.toPx()
                    val paddingY = 24.dp.toPx()

                    val chartWidth = width - (paddingX * 2)
                    val chartHeight = height - (paddingY * 2)

                    val weights = sortedRecords.map { it.weightKg }
                    val minW = (weights.minOrNull() ?: 0.0) * 0.95
                    val maxW = (weights.maxOrNull() ?: 1.0) * 1.05
                    val rangeW = if (maxW > minW) maxW - minW else 1.0

                    val points = sortedRecords.mapIndexed { index, record ->
                        val x = if (sortedRecords.size > 1) {
                            paddingX + (index.toFloat() / (sortedRecords.size - 1)) * chartWidth
                        } else {
                            width / 2f
                        }
                        val y = paddingY + chartHeight - (((record.weightKg - minW) / rangeW).toFloat() * chartHeight)
                        Offset(x, y)
                    }

                    val midY = paddingY + chartHeight / 2f
                    drawLine(
                        color = PetPassGreen.copy(alpha = 0.2f),
                        start = Offset(paddingX, midY),
                        end = Offset(width - paddingX, midY),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                    )

                    if (points.size > 1) {
                        val strokePath = Path().apply {
                            moveTo(points.first().x, points.first().y)
                            for (i in 0 until points.size - 1) {
                                val p1 = points[i]
                                val p2 = points[i + 1]
                                val controlPoint1 = Offset(p1.x + (p2.x - p1.x) / 2f, p1.y)
                                val controlPoint2 = Offset(p1.x + (p2.x - p1.x) / 2f, p2.y)
                                cubicTo(controlPoint1.x, controlPoint1.y, controlPoint2.x, controlPoint2.y, p2.x, p2.y)
                            }
                        }

                        val fillPath = Path().apply {
                            addPath(strokePath)
                            lineTo(points.last().x, height - paddingY)
                            lineTo(points.first().x, height - paddingY)
                            close()
                        }

                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(PetPassGreen.copy(alpha = 0.35f), Color.Transparent),
                                startY = paddingY,
                                endY = height - paddingY
                            )
                        )

                        drawPath(
                            path = strokePath,
                            color = PetPassGreen,
                            style = Stroke(width = 3.dp.toPx())
                        )
                    }

                    points.forEachIndexed { _, point ->
                        drawCircle(
                            color = PetPassGreen,
                            radius = 6.dp.toPx(),
                            center = point
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 3.dp.toPx(),
                            center = point
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun petPassTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = PetPassGreen,
    focusedLabelColor = PetPassGreen,
    cursorColor = PetPassGreen,
    focusedLeadingIconColor = PetPassGreen
)

@Composable
private fun WeightHistoryCard(record: WeightRecord) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = PetPassMint)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.MonitorWeight,
                    contentDescription = null,
                    tint = PetPassGreen,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "${DecimalFormat("0.##", DecimalFormatSymbols(Locale.forLanguageTag("pt-BR")).apply {
                        decimalSeparator = ','
                    }).format(record.weightKg)} kg",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = PetPassGreenDark,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
            Text(
                text = "Pesado em ${record.measuredAt}",
                style = MaterialTheme.typography.bodyMedium
            )
            record.veterinarian?.let { veterinarian ->
                Text(
                    text = veterinarian,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            record.notes?.let { notes ->
                Text(
                    text = notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun WeightScreenPreview() {
    com.leandro.petpass.ui.theme.PetPassTheme {
        WeightScreen(
            petName = "Rex",
            state = WeightUiState(
                records = listOf(
                    WeightRecord("3", "1", 28.5, "15/10/2023", "Dra. Ana", null),
                    WeightRecord("2", "1", 27.8, "10/05/2023", "Dr. Carlos", null),
                    WeightRecord("1", "1", 26.2, "01/01/2023", "Clínica Vet", null)
                )
            ),
            onEvent = {},
            onBack = {}
        )
    }
}

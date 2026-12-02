package com.leandro.petpass.presentation.petdetails

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.leandro.petpass.presentation.rgCard.PetRgUiModel
import com.leandro.petpass.ui.theme.PetOrange
import com.leandro.petpass.ui.theme.PetPassTheme
import com.leandro.petpass.util.PetAgeUtils

@Composable
fun PetDetailsScreen(
    pet: PetRgUiModel,
    onBack: () -> Unit,
    onEditPet: () -> Unit
) {
    var showMore by remember(pet.id) { mutableStateOf(false) }
    val ageText = remember(pet.birthDate) {
        PetAgeUtils.calculateAgeAndLifeStage(pet.birthDate).first
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(370.dp)
                .background(Color(0xFFFFD400))
        ) {
            if (!pet.photoUrl.isNullOrBlank()) {
                SubcomposeAsyncImage(
                    model = pet.photoUrl,
                    contentDescription = "Foto de ${pet.name}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    loading = {
                        PetPhotoPlaceholder(modifier = Modifier.fillMaxSize())
                    },
                    error = {
                        PetPhotoPlaceholder(modifier = Modifier.fillMaxSize())
                    }
                )
            } else {
                PetPhotoPlaceholder(modifier = Modifier.fillMaxSize())
            }

            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .padding(start = 20.dp, top = 24.dp)
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.94f))
                    .align(Alignment.TopStart)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Voltar",
                    tint = Color(0xFF202124)
                )
            }

            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 20.dp),
                color = Color.White.copy(alpha = 0.78f),
                shape = CircleShape
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(PetOrange)
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 22.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = pet.name,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF202124)
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = pet.breed.ifBlank { pet.species },
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(0xFF808080)
                    )
                }

                TextButton(onClick = onEditPet) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        tint = PetOrange,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Editar",
                        color = PetOrange,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            HorizontalDivider(color = Color(0xFFEEEEEE))
            Spacer(modifier = Modifier.height(12.dp))

            PetDetailRow(label = "Sexo", value = pet.gender)
            PetDetailRow(label = "Data de nascimento", value = pet.birthDate.toDetailDate())
            PetDetailRow(label = "Idade", value = ageText)

            if (showMore) {
                PetDetailRow(label = "Espécie", value = pet.species)
                PetDetailRow(label = "RGA", value = pet.rga.ifBlank { "Não informado" })
                PetDetailRow(label = "Microchip", value = pet.microchip.ifBlank { "Não informado" })
                PetDetailRow(label = "Tutor", value = pet.ownerName.ifBlank { "Não informado" })
                PetDetailRow(
                    label = "Contato de emergência",
                    value = pet.emergencyPhone.ifBlank { "Não informado" }
                )
            }

            TextButton(
                onClick = { showMore = !showMore },
                modifier = Modifier.align(Alignment.End)
            ) {
                Text(
                    text = if (showMore) "Ver menos" else "Ver mais",
                    color = Color(0xFF808080),
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
private fun PetDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            color = PetOrange,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp
        )
        Text(
            text = value.ifBlank { "Não informado" },
            modifier = Modifier.weight(1.25f),
            color = Color(0xFF424242),
            fontSize = 15.sp
        )
    }
}

@Composable
private fun PetPhotoPlaceholder(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.background(Color(0xFFFFD400)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Pets,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.9f),
            modifier = Modifier.size(88.dp)
        )
    }
}

private fun String.toDetailDate(): String =
    replace('/', '.').ifBlank { "Não informada" }

@Preview(showBackground = true)
@Composable
private fun PetDetailsScreenPreview() {
    PetPassTheme {
        PetDetailsScreen(
            pet = PetRgUiModel(
                id = "1",
                name = "Molly",
                species = "Cão",
                breed = "Golden retriever",
                birthDate = "05/08/2022",
                gender = "Fêmea",
                rga = "123.456-7",
                microchip = "985141002345678",
                ownerName = "Ana Silva",
                emergencyPhone = "(11) 99999-8888",
                photoUrl = null
            ),
            onBack = {},
            onEditPet = {}
        )
    }
}

package com.leandro.petpass.widget

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.leandro.petpass.MainActivity
import com.leandro.petpass.PetPassContainer
import kotlinx.coroutines.flow.firstOrNull

class PetPassWidget : GlanceAppWidget() {
    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val container = PetPassContainer(context.applicationContext)
        val pets = container.observePetsUseCase().firstOrNull()
        val pet = pets?.firstOrNull()

        val latestWeights = container.observeLatestWeightsUseCase().firstOrNull()
        val weightKg = pet?.id?.let { latestWeights?.get(it) }

        val vaccines = container.observeAllVaccinesUseCase().firstOrNull() ?: emptyList()
        val nextVaccine = pet?.let { p ->
            vaccines.filter { it.petId == p.id && !it.nextDueDate.isNullOrBlank() }
                .minByOrNull { it.nextDueDate ?: "" }
        }

        val petName = pet?.name ?: "PetPass"
        val petInfo = pet?.let { "${it.species} • ${it.breed}" } ?: "Abra para ver seus pets"
        val weightText = weightKg?.let { "Peso: $it kg" } ?: ""
        val nextCareText = nextVaccine?.let { "💉 ${it.name} (${it.nextDueDate})" } ?: "✨ Cuidados em dia"

        provideContent {
            val bgOrange = Color(0xFFFF6F00)
            val bgCard = Color(0xFFFFF3E0)
            val textDark = Color(0xFF3E2723)

            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(bgCard)
                    .padding(12.dp)
                    .clickable(actionStartActivity<MainActivity>()),
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .background(bgOrange)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🐾 $petName",
                        style = TextStyle(
                            color = androidx.glance.color.ColorProvider(day = Color.White, night = Color.White),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                Spacer(modifier = GlanceModifier.height(8.dp))

                Text(
                    text = petInfo,
                    style = TextStyle(
                        color = androidx.glance.color.ColorProvider(day = textDark, night = Color.White),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                )

                Spacer(modifier = GlanceModifier.height(6.dp))

                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = nextCareText,
                        style = TextStyle(
                            color = androidx.glance.color.ColorProvider(day = Color(0xFFE65100), night = Color(0xFFFFB74D)),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )

                    if (weightText.isNotBlank()) {
                        Spacer(modifier = GlanceModifier.width(8.dp))
                        Text(
                            text = "•  $weightText",
                            style = TextStyle(
                                color = androidx.glance.color.ColorProvider(day = textDark, night = Color.LightGray),
                                fontSize = 11.sp
                            )
                        )
                    }
                }
            }
        }
    }
}

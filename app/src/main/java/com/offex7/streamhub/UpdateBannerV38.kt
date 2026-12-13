package com.offex7.streamhub

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

@Composable
fun UpdateBannerV38(
    info: AppUpdateInfo?,
    downloading: Boolean,
    paused: Boolean,
    progress: Float,
    downloadedBytes: Long,
    totalBytes: Long?,
    onUpdate: () -> Unit,
    onLater: () -> Unit,
    onPauseResume: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val maxPanelHeight = (LocalConfiguration.current.screenHeightDp.dp * 0.62f).coerceAtLeast(220.dp)
    AnimatedVisibility(
        visible = info != null,
        modifier = modifier.windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.displayCutout)).padding(10.dp),
        enter = fadeIn(animationSpec = tween(160)),
        exit = fadeOut(animationSpec = tween(160))
    ) {
        info?.let { update ->
            Card(
                modifier = Modifier.fillMaxWidth().heightIn(max = maxPanelHeight),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF232323))
            ) {
                Column(
                    Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Доступно обновление", color = Color.White, fontSize = 17.sp, lineHeight = 23.sp, fontWeight = FontWeight.Bold)
                    Text("v" + update.versionName, color = Color(0xFF81C784), fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Bold)
                    update.changelog.trim().takeIf { it.isNotEmpty() }?.let { changelog ->
                        Text(changelog, color = Color.LightGray, fontSize = 12.sp, lineHeight = 17.sp, overflow = TextOverflow.Clip)
                    }
                    (totalBytes ?: update.fileSizeBytes)?.let { bytes ->
                        Text("Размер файла: " + formatMegabytes(bytes) + " МБ", color = Color.LightGray, fontSize = 11.sp)
                    }
                    if (downloading) {
                        if (totalBytes != null && totalBytes > 0L) {
                            LinearProgressIndicator(progress = { progress.coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
                        } else {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        }
                        val amountText = if (totalBytes != null && totalBytes > 0L) {
                            val percent = ((downloadedBytes.toDouble() / totalBytes.toDouble()) * 100.0).toInt().coerceIn(0, 100)
                            "Загружено: ${formatMegabytes(downloadedBytes)} МБ из ${formatMegabytes(totalBytes)} МБ (${percent}%)"
                        } else {
                            "Загружено: ${formatMegabytes(downloadedBytes)} МБ"
                        }
                        Text((if (paused) "Загрузка на паузе · " else "") + amountText, color = Color.LightGray, fontSize = 11.sp, lineHeight = 16.sp)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Button(onClick = onPauseResume, modifier = Modifier.weight(1f).heightIn(min = 48.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF303F9F))) {
                                Text(if (paused) "Загрузить" else "Пауза", color = Color.White, maxLines = 1, fontSize = 13.sp)
                            }
                            Button(onClick = onCancel, modifier = Modifier.weight(1f).heightIn(min = 48.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8E2424))) {
                                Text("Отменить", color = Color.White, maxLines = 1, fontSize = 13.sp)
                            }
                        }
                    } else {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Button(onClick = onUpdate, modifier = Modifier.weight(1f).heightIn(min = 48.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))) {
                                Text("Скачать", color = Color.White, maxLines = 1, fontSize = 13.sp, lineHeight = 18.sp)
                            }
                            Button(onClick = onLater, modifier = Modifier.heightIn(min = 48.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF303030))) {
                                Text("Позже", color = Color.White, maxLines = 1, fontSize = 13.sp, lineHeight = 18.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}


private fun formatMegabytes(bytes: Long): String =
    String.format(Locale.US, "%.1f", bytes.coerceAtLeast(0L) / 1_048_576.0)

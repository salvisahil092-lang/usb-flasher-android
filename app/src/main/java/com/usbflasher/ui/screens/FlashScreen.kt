package com.usbflasher.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.usbflasher.data.models.*
import com.usbflasher.ui.MainViewModel
import com.usbflasher.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlashScreen(viewModel: MainViewModel, navController: NavController) {
    val selectedOS by viewModel.selectedOS.collectAsStateWithLifecycle()
    val selectedDevice by viewModel.selectedDevice.collectAsStateWithLifecycle()
    val flashState by viewModel.flashState.collectAsStateWithLifecycle()
    val downloadState by viewModel.downloadState.collectAsStateWithLifecycle()

    val os = selectedOS ?: return
    val device = selectedDevice ?: return

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Flash USB", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = null, tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkSurface)
            )
        },
        containerColor = DarkBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Summary card
            FlashSummaryCard(os, device)

            // Download step
            DownloadStepCard(
                downloadState = downloadState,
                os = os,
                onDownload = { viewModel.downloadOS(os) }
            )

            // Flash step
            FlashStepCard(
                flashState = flashState,
                downloadState = downloadState,
                onFlash = { viewModel.startFlash() },
                onReset = { viewModel.resetFlash() },
                onBack = { navController.popBackStack() }
            )
        }
    }
}

@Composable
fun FlashSummaryCard(os: OSEntry, device: USBDeviceInfo) {
    val color = categoryColor(os.category.name)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(DarkCard)
            .border(1.dp, DarkBorder, RoundedCornerShape(12.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(os.name, color = Color.White, fontWeight = FontWeight.Bold)
            Text(os.version, color = color, fontSize = 12.sp)
        }
        Icon(Icons.Default.ArrowForward, contentDescription = null, tint = Color(0xFF8A9BB5))
        Spacer(Modifier.width(12.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(device.deviceName, color = Color.White, fontWeight = FontWeight.SemiBold)
            Text(device.sizeFormatted, color = Color(0xFF8A9BB5), fontSize = 12.sp)
        }
    }
}

@Composable
fun DownloadStepCard(downloadState: DownloadState, os: OSEntry, onDownload: () -> Unit) {
    val isDone = downloadState is DownloadState.Done
    val isError = downloadState is DownloadState.Error
    val color = if (isDone) FlasherGreen else FlasherBlue

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(DarkCard)
            .border(1.dp, if (isDone) FlasherGreen.copy(0.3f) else DarkBorder, RoundedCornerShape(12.dp))
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            StepCircle(number = "1", isDone = isDone, color = color)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Download OS Image", color = Color.White, fontWeight = FontWeight.SemiBold)
                Text(formatSize(os.fileSize), color = Color(0xFF8A9BB5), fontSize = 12.sp)
            }
            if (isDone) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = FlasherGreen)
            }
        }

        when (downloadState) {
            is DownloadState.Downloading -> {
                Spacer(Modifier.height(12.dp))
                val speedText = if (downloadState.speedKBps > 1024)
                    "%.1f MB/s".format(downloadState.speedKBps / 1024)
                else "%.0f KB/s".format(downloadState.speedKBps)

                LinearProgressIndicator(
                    progress = { downloadState.progress },
                    modifier = Modifier.fillMaxWidth(),
                    color = FlasherBlue,
                    trackColor = DarkBorder,
                    strokeCap = StrokeCap.Round
                )
                Spacer(Modifier.height(4.dp))
                Row {
                    Text(
                        "${(downloadState.progress * 100).toInt()}%",
                        color = FlasherBlue,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.weight(1f))
                    Text(speedText, color = Color(0xFF8A9BB5), fontSize = 12.sp)
                }
            }
            is DownloadState.Verifying -> {
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = FlasherCyan)
                    Spacer(Modifier.width(8.dp))
                    Text("Verifying checksum...", color = FlasherCyan, fontSize = 12.sp)
                }
            }
            is DownloadState.Error -> {
                Spacer(Modifier.height(8.dp))
                Text(downloadState.message, color = FlasherRed, fontSize = 12.sp)
            }
            is DownloadState.Idle -> {
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = onDownload,
                    colors = ButtonDefaults.buttonColors(containerColor = FlasherBlue),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Download")
                }
            }
            else -> Unit
        }
    }
}

@Composable
fun FlashStepCard(
    flashState: FlashState,
    downloadState: DownloadState,
    onFlash: () -> Unit,
    onReset: () -> Unit,
    onBack: () -> Unit
) {
    val isDownloadDone = downloadState is DownloadState.Done
    val isDone = flashState is FlashState.Done
    val isError = flashState is FlashState.Error
    val isActive = flashState !is FlashState.Idle && flashState !is FlashState.Done && !isError
    val color = when {
        isDone  -> FlasherGreen
        isError -> FlasherRed
        isActive -> FlasherOrange
        else    -> Color(0xFF8A9BB5)
    }

    // Spinner animation
    val infiniteTransition = rememberInfiniteTransition(label = "spin")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing)),
        label = "rotation"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(DarkCard)
            .border(1.dp, if (isDone) FlasherGreen.copy(0.3f) else if (isError) FlasherRed.copy(0.3f) else DarkBorder, RoundedCornerShape(12.dp))
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (isActive) {
                Box(modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(FlasherOrange.copy(0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp).rotate(rotation),
                        strokeWidth = 2.dp,
                        color = FlasherOrange
                    )
                }
            } else {
                StepCircle(number = "2", isDone = isDone, color = color)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Write to USB", color = Color.White, fontWeight = FontWeight.SemiBold)
                Text(
                    text = flashStateLabel(flashState),
                    color = color,
                    fontSize = 12.sp
                )
            }
            if (isDone) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = FlasherGreen)
            }
        }

        // Progress bar
        when (flashState) {
            is FlashState.Formatting -> {
                Spacer(Modifier.height(12.dp))
                LinearProgressIndicator(
                    progress = { flashState.progress },
                    modifier = Modifier.fillMaxWidth(),
                    color = FlasherOrange, trackColor = DarkBorder, strokeCap = StrokeCap.Round
                )
                Text("Formatting… ${(flashState.progress * 100).toInt()}%", color = Color(0xFF8A9BB5), fontSize = 12.sp)
            }
            is FlashState.Writing -> {
                Spacer(Modifier.height(12.dp))
                LinearProgressIndicator(
                    progress = { flashState.progress },
                    modifier = Modifier.fillMaxWidth(),
                    color = FlasherBlue, trackColor = DarkBorder, strokeCap = StrokeCap.Round
                )
                Spacer(Modifier.height(4.dp))
                Row {
                    Text("${(flashState.progress * 100).toInt()}%", color = FlasherBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.weight(1f))
                    Text("${flashState.speedMBps} MB/s · ETA ${flashState.etaSecs}s", color = Color(0xFF8A9BB5), fontSize = 12.sp)
                }
            }
            is FlashState.Error -> {
                Spacer(Modifier.height(8.dp))
                Text(flashState.message, color = FlasherRed, fontSize = 12.sp)
            }
            else -> Unit
        }

        Spacer(Modifier.height(12.dp))

        when {
            isDone -> {
                Text("✓ Your USB drive is ready to boot!", color = FlasherGreen, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(8.dp))
                Button(onClick = onBack, modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = FlasherGreen)) {
                    Text("Done", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
            isError -> {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onReset, modifier = Modifier.weight(1f)) { Text("Retry") }
                    Button(onClick = onBack, modifier = Modifier.weight(1f)) { Text("Back") }
                }
            }
            flashState is FlashState.Idle -> {
                Button(
                    onClick = onFlash,
                    enabled = isDownloadDone,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = FlasherOrange)
                ) {
                    Icon(Icons.Default.FlashOn, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Start Flashing", fontWeight = FontWeight.Bold)
                }
                if (!isDownloadDone) {
                    Text("Complete download first", color = Color(0xFF4A5568), fontSize = 11.sp,
                        modifier = Modifier.align(Alignment.CenterHorizontally))
                }
            }
            else -> Unit
        }
    }
}

@Composable
fun StepCircle(number: String, isDone: Boolean, color: Color) {
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(color.copy(alpha = 0.2f))
            .border(1.dp, color, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(number, color = color, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

fun flashStateLabel(state: FlashState): String = when (state) {
    is FlashState.Idle      -> "Waiting"
    is FlashState.Preparing -> "Preparing..."
    is FlashState.Formatting -> "Formatting USB..."
    is FlashState.Writing   -> "Writing image..."
    is FlashState.Verifying -> "Verifying..."
    is FlashState.Done      -> "Complete!"
    is FlashState.Error     -> "Error"
}

package com.usbflasher.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.usbflasher.data.models.*
import com.usbflasher.ui.MainViewModel
import com.usbflasher.ui.theme.*

// ─── Home Screen ─────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: MainViewModel, navController: NavController) {
    val isRooted by viewModel.isRooted.collectAsStateWithLifecycle()
    val connectedDevices by viewModel.connectedDevices.collectAsStateWithLifecycle()
    val selectedDevice by viewModel.selectedDevice.collectAsStateWithLifecycle()
    val selectedOS by viewModel.selectedOS.collectAsStateWithLifecycle()
    val flashState by viewModel.flashState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Usb, contentDescription = null, tint = FlasherCyan)
                        Spacer(Modifier.width(8.dp))
                        Text("USB Flasher", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkSurface),
                actions = {
                    // Root status badge
                    RootBadge(isRooted)
                    Spacer(Modifier.width(8.dp))
                }
            )
        },
        containerColor = DarkBackground
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // USB Device Section
            item {
                SectionHeader("Connected USB Drive", Icons.Default.Usb)
                Spacer(Modifier.height(8.dp))
                if (connectedDevices.isEmpty()) {
                    EmptyDeviceCard { viewModel.refreshDevices() }
                } else {
                    connectedDevices.forEach { device ->
                        USBDeviceCard(
                            device = device,
                            isSelected = device == selectedDevice,
                            onClick = { viewModel.selectDevice(device) }
                        )
                        Spacer(Modifier.height(8.dp))
                    }
                }
            }

            // OS Selection Section
            item {
                SectionHeader("Select OS", Icons.Default.Computer)
                Spacer(Modifier.height(8.dp))
                CategoryTabs(viewModel)
            }

            // OS Grid
            item {
                OSListSection(viewModel, navController)
            }

            // Flash Button
            item {
                FlashActionCard(
                    selectedOS = selectedOS,
                    selectedDevice = selectedDevice,
                    flashState = flashState,
                    onDownloadAndFlash = { navController.navigate("flash") },
                    onFormatOnly = { navController.navigate("format") }
                )
            }
        }
    }
}

// ─── Category Tabs ────────────────────────────────────────────────────────────

@Composable
fun CategoryTabs(viewModel: MainViewModel) {
    val activeCategory by viewModel.activeCategory.collectAsStateWithLifecycle()

    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(OSCategory.entries) { category ->
            val isActive = category == activeCategory
            val color = categoryColor(category.name)

            FilterChip(
                selected = isActive,
                onClick = { viewModel.setCategory(category) },
                label = {
                    Text(
                        text = when (category) {
                            OSCategory.WINDOWS -> "Windows"
                            OSCategory.LINUX -> "Linux"
                            OSCategory.RASPBERRY_PI -> "Raspberry Pi"
                        },
                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = color.copy(alpha = 0.2f),
                    selectedLabelColor = color,
                    containerColor = DarkCard
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isActive,
                    selectedBorderColor = color,
                    borderColor = DarkBorder
                )
            )
        }
    }
}

// ─── OS List ─────────────────────────────────────────────────────────────────

@Composable
fun OSListSection(viewModel: MainViewModel, navController: NavController) {
    val osList by viewModel.osList.collectAsStateWithLifecycle()
    val selectedOS by viewModel.selectedOS.collectAsStateWithLifecycle()
    val activeCategory by viewModel.activeCategory.collectAsStateWithLifecycle()
    val selectedRpiModel by viewModel.selectedRpiModel.collectAsStateWithLifecycle()

    // RPi model picker
    if (activeCategory == OSCategory.RASPBERRY_PI) {
        RpiModelPicker(selectedRpiModel) { viewModel.selectRpiModel(it) }
        Spacer(Modifier.height(12.dp))
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        osList.forEach { os ->
            OSEntryCard(
                os = os,
                isSelected = os == selectedOS,
                onClick = { viewModel.selectOS(os) }
            )
        }
    }
}

// ─── RPi Model Picker ────────────────────────────────────────────────────────

@Composable
fun RpiModelPicker(selected: RaspberryPiModel?, onSelect: (RaspberryPiModel) -> Unit) {
    val rpiColor = Color(0xFFC51A4A)
    Text("Select Raspberry Pi Model", color = Color(0xFF8A9BB5), fontSize = 12.sp)
    Spacer(Modifier.height(6.dp))
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(RaspberryPiModel.entries) { model ->
            val isSelected = model == selected
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isSelected) rpiColor.copy(0.2f) else DarkCard)
                    .border(1.dp, if (isSelected) rpiColor else DarkBorder, RoundedCornerShape(8.dp))
                    .clickable { onSelect(model) }
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(
                    text = model.displayName.replace("Raspberry Pi ", ""),
                    color = if (isSelected) rpiColor else Color(0xFF8A9BB5),
                    fontSize = 12.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}

// ─── OS Entry Card ────────────────────────────────────────────────────────────

@Composable
fun OSEntryCard(os: OSEntry, isSelected: Boolean, onClick: () -> Unit) {
    val color = categoryColor(os.category.name)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) color.copy(alpha = 0.12f) else DarkCard)
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = if (isSelected) color else DarkBorder,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { onClick() }
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Color indicator
            Box(
                modifier = Modifier
                    .size(4.dp, 40.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(color)
            )
            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = os.name,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                    if (os.isRecommended) {
                        Spacer(Modifier.width(8.dp))
                        RecommendedBadge()
                    }
                }
                Text(
                    text = os.version,
                    color = color,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = os.description,
                    color = Color(0xFF8A9BB5),
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.width(8.dp))
            Text(
                text = formatSize(os.fileSize),
                color = Color(0xFF8A9BB5),
                fontSize = 11.sp
            )

            if (isSelected) {
                Spacer(Modifier.width(8.dp))
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            }
        }
    }
}

// ─── USB Device Card ─────────────────────────────────────────────────────────

@Composable
fun USBDeviceCard(device: USBDeviceInfo, isSelected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) FlasherBlue.copy(0.12f) else DarkCard)
            .border(1.dp, if (isSelected) FlasherBlue else DarkBorder, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Usb, contentDescription = null, tint = FlasherCyan, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = device.deviceName, color = Color.White, fontWeight = FontWeight.SemiBold)
                Text(text = "${device.devicePath} · ${device.sizeFormatted}", color = Color(0xFF8A9BB5), fontSize = 12.sp)
            }
            if (isSelected) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = FlasherBlue, modifier = Modifier.size(20.dp))
            }
        }
    }
}

// ─── Flash Action Card ────────────────────────────────────────────────────────

@Composable
fun FlashActionCard(
    selectedOS: OSEntry?,
    selectedDevice: USBDeviceInfo?,
    flashState: FlashState,
    onDownloadAndFlash: () -> Unit,
    onFormatOnly: () -> Unit
) {
    val canFlash = selectedOS != null && selectedDevice != null && flashState is FlashState.Idle

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(DarkCard)
            .border(1.dp, DarkBorder, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Text("Ready to Flash", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Spacer(Modifier.height(4.dp))

        if (selectedOS != null && selectedDevice != null) {
            Text("${selectedOS.name} ${selectedOS.version} → ${selectedDevice.deviceName}",
                color = Color(0xFF8A9BB5), fontSize = 13.sp)
        } else {
            Text("Select an OS and USB drive above", color = Color(0xFF8A9BB5), fontSize = 13.sp)
        }

        Spacer(Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = onDownloadAndFlash,
                enabled = canFlash,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = FlasherBlue)
            ) {
                Icon(Icons.Default.FlashOn, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Flash USB")
            }

            OutlinedButton(
                onClick = onFormatOnly,
                enabled = selectedDevice != null && flashState is FlashState.Idle,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF8A9BB5)),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder)
            ) {
                Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Format")
            }
        }
    }
}

// ─── Helpers ─────────────────────────────────────────────────────────────────

@Composable
fun EmptyDeviceCard(onRefresh: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(DarkCard)
            .border(1.dp, DarkBorder, RoundedCornerShape(12.dp))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.UsbOff, contentDescription = null, tint = Color(0xFF8A9BB5), modifier = Modifier.size(32.dp))
            Spacer(Modifier.height(8.dp))
            Text("No USB drive detected", color = Color(0xFF8A9BB5))
            Text("Connect a USB drive via OTG", color = Color(0xFF4A5568), fontSize = 12.sp)
            Spacer(Modifier.height(12.dp))
            TextButton(onClick = onRefresh) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Refresh")
            }
        }
    }
}

@Composable
fun SectionHeader(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = FlasherCyan, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
    }
}

@Composable
fun RootBadge(isRooted: Boolean) {
    val (color, label) = if (isRooted)
        FlasherGreen to "ROOTED"
    else
        FlasherOrange to "NO ROOT"

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(color.copy(alpha = 0.15f))
            .border(1.dp, color, RoundedCornerShape(4.dp))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(label, color = color, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun RecommendedBadge() {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(FlasherGreen.copy(alpha = 0.15f))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text("RECOMMENDED", color = FlasherGreen, fontSize = 9.sp, fontWeight = FontWeight.Bold)
    }
}

fun formatSize(bytes: Long): String {
    val gb = bytes / (1024.0 * 1024.0 * 1024.0)
    val mb = bytes / (1024.0 * 1024.0)
    return if (gb >= 1.0) "%.1f GB".format(gb) else "%.0f MB".format(mb)
}

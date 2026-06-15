package com.usbflasher.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.usbflasher.core.download.ISODownloader
import com.usbflasher.core.flash.ISOFlasher
import com.usbflasher.core.format.FileSystem
import com.usbflasher.core.format.USBFormatter
import com.usbflasher.core.usb.RootExecutor
import com.usbflasher.core.usb.USBDeviceManager
import com.usbflasher.data.models.*
import com.usbflasher.data.repository.OSRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val context = application.applicationContext
    private val usbManager = USBDeviceManager(context)
    private val downloader = ISODownloader(context)
    private val flasher = ISOFlasher()
    private val formatter = USBFormatter()

    // ─── UI State ─────────────────────────────────────────────────────────────

    private val _isRooted = MutableStateFlow(false)
    val isRooted: StateFlow<Boolean> = _isRooted

    private val _connectedDevices = MutableStateFlow<List<USBDeviceInfo>>(emptyList())
    val connectedDevices: StateFlow<List<USBDeviceInfo>> = _connectedDevices

    private val _selectedDevice = MutableStateFlow<USBDeviceInfo?>(null)
    val selectedDevice: StateFlow<USBDeviceInfo?> = _selectedDevice

    private val _selectedOS = MutableStateFlow<OSEntry?>(null)
    val selectedOS: StateFlow<OSEntry?> = _selectedOS

    private val _selectedRpiModel = MutableStateFlow<RaspberryPiModel?>(null)
    val selectedRpiModel: StateFlow<RaspberryPiModel?> = _selectedRpiModel

    private val _flashState = MutableStateFlow<FlashState>(FlashState.Idle)
    val flashState: StateFlow<FlashState> = _flashState

    private val _downloadState = MutableStateFlow<DownloadState>(DownloadState.Idle)
    val downloadState: StateFlow<DownloadState> = _downloadState

    private val _activeCategory = MutableStateFlow(OSCategory.LINUX)
    val activeCategory: StateFlow<OSCategory> = _activeCategory

    val osList: StateFlow<List<OSEntry>> = _activeCategory.map { category ->
        when (category) {
            OSCategory.RASPBERRY_PI -> {
                val model = _selectedRpiModel.value
                if (model != null) OSRepository.getForRpiModel(model)
                else OSRepository.getByCategory(category)
            }
            else -> OSRepository.getByCategory(category)
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // ─── Init ─────────────────────────────────────────────────────────────────

    init {
        viewModelScope.launch {
            _isRooted.value = RootExecutor.isRooted()
            refreshDevices()
        }
    }

    // ─── USB ──────────────────────────────────────────────────────────────────

    fun refreshDevices() {
        viewModelScope.launch {
            _connectedDevices.value = usbManager.getConnectedDevices()
        }
    }

    fun selectDevice(device: USBDeviceInfo) {
        _selectedDevice.value = device
    }

    // ─── OS Selection ─────────────────────────────────────────────────────────

    fun setCategory(category: OSCategory) {
        _activeCategory.value = category
        _selectedOS.value = null
        if (category != OSCategory.RASPBERRY_PI) {
            _selectedRpiModel.value = null
        }
    }

    fun selectOS(os: OSEntry) {
        _selectedOS.value = os
    }

    fun selectRpiModel(model: RaspberryPiModel) {
        _selectedRpiModel.value = model
        viewModelScope.launch {
            // Trigger recomposition of osList
            _activeCategory.value = OSCategory.RASPBERRY_PI
        }
    }

    // ─── Download ─────────────────────────────────────────────────────────────

    fun downloadOS(osEntry: OSEntry) {
        viewModelScope.launch {
            // Check if already cached
            val cached = downloader.getCachedFilePath(osEntry)
            if (cached != null) {
                _downloadState.value = DownloadState.Done(cached)
                return@launch
            }

            downloader.download(osEntry).collect { state ->
                _downloadState.value = state
            }
        }
    }

    fun getCachedPath(osEntry: OSEntry): String? = downloader.getCachedFilePath(osEntry)

    // ─── Flash ────────────────────────────────────────────────────────────────

    fun startFlash() {
        val os = _selectedOS.value ?: return
        val device = _selectedDevice.value ?: return

        viewModelScope.launch {
            // Find the ISO file
            val isoPath = getCachedPath(os)
            if (isoPath == null) {
                _flashState.value = FlashState.Error("Please download the OS image first")
                return@launch
            }

            flasher.flash(isoPath, device.devicePath, os).collect { state ->
                _flashState.value = state
            }
        }
    }

    fun resetFlash() {
        _flashState.value = FlashState.Idle
    }

    // ─── Format only ──────────────────────────────────────────────────────────

    fun formatDevice(fileSystem: FileSystem = FileSystem.FAT32, label: String = "USB") {
        val device = _selectedDevice.value ?: return
        viewModelScope.launch {
            _flashState.value = FlashState.Preparing
            formatter.format(device.devicePath, fileSystem, label).collect { progress ->
                _flashState.value = FlashState.Formatting(progress)
            }
            _flashState.value = FlashState.Done
        }
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    val canFlash: Boolean
        get() = _selectedOS.value != null &&
                _selectedDevice.value != null &&
                _flashState.value is FlashState.Idle
}

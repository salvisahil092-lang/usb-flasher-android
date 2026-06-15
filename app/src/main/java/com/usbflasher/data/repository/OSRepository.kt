package com.usbflasher.data.repository

import com.usbflasher.data.models.*

object OSRepository {

    // ─── Windows ─────────────────────────────────────────────────────────────

    val windowsEntries = listOf(
        OSEntry(
            id = "win10",
            name = "Windows 10",
            version = "22H2",
            category = OSCategory.WINDOWS,
            description = "Stable, widely compatible. Best for older hardware.",
            downloadUrl = "https://software.download.prss.microsoft.com/dbazure/Win10_22H2_English_x64v1.iso",
            fileSize = 5_823_109_120L,
            checksum = "a6f470ca6d331eb353b4851f930a028d",
            flashMethod = FlashMethod.WINDOWS_COPY,
            isRecommended = false
        ),
        OSEntry(
            id = "win11",
            name = "Windows 11",
            version = "24H2",
            category = OSCategory.WINDOWS,
            description = "Latest Windows with TPM 2.0 requirement.",
            downloadUrl = "https://software.download.prss.microsoft.com/dbazure/Win11_24H2_English_x64.iso",
            fileSize = 6_812_254_208L,
            checksum = "sha256:verify_at_runtime",
            flashMethod = FlashMethod.WINDOWS_COPY,
            isRecommended = true
        )
    )

    // ─── Linux ───────────────────────────────────────────────────────────────

    val linuxEntries = listOf(
        OSEntry(
            id = "ubuntu_2404",
            name = "Ubuntu",
            version = "24.04 LTS",
            category = OSCategory.LINUX,
            description = "Best for beginners. Long-term support until 2029.",
            downloadUrl = "https://releases.ubuntu.com/24.04/ubuntu-24.04.1-desktop-amd64.iso",
            fileSize = 6_114_922_496L,
            checksum = "sha256:e240e4b801f7bb68c20d1356b60968ad0c33a41d9be24c9b3f7c8bfae5c2",
            flashMethod = FlashMethod.DD_RAW,
            isRecommended = true
        ),
        OSEntry(
            id = "debian_12",
            name = "Debian",
            version = "12 Bookworm",
            category = OSCategory.LINUX,
            description = "Rock-solid and minimal. Great for servers and advanced users.",
            downloadUrl = "https://cdimage.debian.org/debian-cd/current/amd64/iso-cd/debian-12.7.0-amd64-netinst.iso",
            fileSize = 661_651_456L,
            checksum = "sha256:8fde79cfc6b9bc94a4b54a6e44ff5535cb40d51e",
            flashMethod = FlashMethod.DD_RAW
        ),
        OSEntry(
            id = "kali_2024",
            name = "Kali Linux",
            version = "2024.3",
            category = OSCategory.LINUX,
            description = "Penetration testing & security auditing distro.",
            downloadUrl = "https://cdimage.kali.org/kali-2024.3/kali-linux-2024.3-installer-amd64.iso",
            fileSize = 4_294_967_296L,
            checksum = "sha256:verify_at_runtime",
            flashMethod = FlashMethod.DD_RAW
        ),
        OSEntry(
            id = "fedora_41",
            name = "Fedora Workstation",
            version = "41",
            category = OSCategory.LINUX,
            description = "Cutting-edge GNOME desktop. Backed by Red Hat.",
            downloadUrl = "https://download.fedoraproject.org/pub/fedora/linux/releases/41/Workstation/x86_64/iso/Fedora-Workstation-Live-x86_64-41-1.4.iso",
            fileSize = 2_252_341_248L,
            checksum = "sha256:verify_at_runtime",
            flashMethod = FlashMethod.DD_RAW
        ),
        OSEntry(
            id = "mint_22",
            name = "Linux Mint",
            version = "22 Wilma",
            category = OSCategory.LINUX,
            description = "Windows-like feel. Perfect for switchers.",
            downloadUrl = "https://mirrors.edge.kernel.org/linuxmint/stable/22/linuxmint-22-cinnamon-64bit.iso",
            fileSize = 2_952_790_016L,
            checksum = "sha256:verify_at_runtime",
            flashMethod = FlashMethod.DD_RAW,
            isRecommended = true
        ),
        OSEntry(
            id = "arch_latest",
            name = "Arch Linux",
            version = "2024.10",
            category = OSCategory.LINUX,
            description = "Minimalist, rolling release. For advanced users.",
            downloadUrl = "https://mirror.rackspace.com/archlinux/iso/latest/archlinux-x86_64.iso",
            fileSize = 1_073_741_824L,
            checksum = "sha256:verify_at_runtime",
            flashMethod = FlashMethod.DD_RAW
        ),
        OSEntry(
            id = "manjaro_gnome",
            name = "Manjaro",
            version = "24.1 Xahea",
            category = OSCategory.LINUX,
            description = "Arch-based but user-friendly. Great hardware support.",
            downloadUrl = "https://download.manjaro.org/gnome/24.1.0/manjaro-gnome-24.1.0-241001-linux610.iso",
            fileSize = 4_026_531_840L,
            checksum = "sha256:verify_at_runtime",
            flashMethod = FlashMethod.DD_RAW
        ),
        OSEntry(
            id = "pop_os",
            name = "Pop!_OS",
            version = "22.04 LTS",
            category = OSCategory.LINUX,
            description = "System76's distro. Excellent for developers and gamers.",
            downloadUrl = "https://iso.pop-os.org/22.04/amd64/intel/42/pop-os_22.04_amd64_intel_42.iso",
            fileSize = 2_684_354_560L,
            checksum = "sha256:verify_at_runtime",
            flashMethod = FlashMethod.DD_RAW
        )
    )

    // ─── Raspberry Pi ─────────────────────────────────────────────────────────

    val raspberryPiEntries = listOf(
        OSEntry(
            id = "rpios_64",
            name = "Raspberry Pi OS",
            version = "Bookworm 64-bit",
            category = OSCategory.RASPBERRY_PI,
            description = "Official OS with full desktop. Best starting point.",
            downloadUrl = "https://downloads.raspberrypi.com/raspios_arm64/images/raspios_arm64-2024-10-28/2024-10-22-raspios-bookworm-arm64.img.xz",
            fileSize = 1_258_291_200L,
            checksum = "sha256:verify_at_runtime",
            flashMethod = FlashMethod.DD_RAW,
            architecture = "arm64",
            raspberryPiModels = listOf(
                RaspberryPiModel.RPI_3, RaspberryPiModel.RPI_4,
                RaspberryPiModel.RPI_5, RaspberryPiModel.RPI_ZERO_2W,
                RaspberryPiModel.RPI_400
            ),
            isRecommended = true
        ),
        OSEntry(
            id = "rpios_32",
            name = "Raspberry Pi OS",
            version = "Bookworm 32-bit",
            category = OSCategory.RASPBERRY_PI,
            description = "Compatible with all Pi models including older ones.",
            downloadUrl = "https://downloads.raspberrypi.com/raspios_armhf/images/raspios_armhf-2024-10-28/2024-10-22-raspios-bookworm-armhf.img.xz",
            fileSize = 1_073_741_824L,
            checksum = "sha256:verify_at_runtime",
            flashMethod = FlashMethod.DD_RAW,
            architecture = "armhf",
            raspberryPiModels = RaspberryPiModel.entries
        ),
        OSEntry(
            id = "rpios_lite",
            name = "Raspberry Pi OS Lite",
            version = "Bookworm 64-bit",
            category = OSCategory.RASPBERRY_PI,
            description = "Headless / server. No desktop environment.",
            downloadUrl = "https://downloads.raspberrypi.com/raspios_lite_arm64/images/raspios_lite_arm64-2024-10-28/2024-10-22-raspios-bookworm-arm64-lite.img.xz",
            fileSize = 536_870_912L,
            checksum = "sha256:verify_at_runtime",
            flashMethod = FlashMethod.DD_RAW,
            architecture = "arm64",
            raspberryPiModels = listOf(
                RaspberryPiModel.RPI_3, RaspberryPiModel.RPI_4,
                RaspberryPiModel.RPI_5, RaspberryPiModel.RPI_ZERO_2W
            )
        ),
        OSEntry(
            id = "ubuntu_rpi",
            name = "Ubuntu Server",
            version = "24.04 LTS for RPi",
            category = OSCategory.RASPBERRY_PI,
            description = "Full Ubuntu experience on Raspberry Pi.",
            downloadUrl = "https://cdimage.ubuntu.com/releases/24.04/release/ubuntu-24.04.1-preinstalled-server-arm64+raspi.img.xz",
            fileSize = 1_610_612_736L,
            checksum = "sha256:verify_at_runtime",
            flashMethod = FlashMethod.DD_RAW,
            architecture = "arm64",
            raspberryPiModels = listOf(
                RaspberryPiModel.RPI_3, RaspberryPiModel.RPI_4,
                RaspberryPiModel.RPI_5, RaspberryPiModel.RPI_ZERO_2W
            )
        ),
        OSEntry(
            id = "kali_rpi",
            name = "Kali Linux for RPi",
            version = "2024.3",
            category = OSCategory.RASPBERRY_PI,
            description = "Penetration testing on Raspberry Pi.",
            downloadUrl = "https://cdimage.kali.org/kali-2024.3/kali-linux-2024.3-raspberry-pi-arm64.img.xz",
            fileSize = 2_147_483_648L,
            checksum = "sha256:verify_at_runtime",
            flashMethod = FlashMethod.DD_RAW,
            architecture = "arm64",
            raspberryPiModels = listOf(
                RaspberryPiModel.RPI_3, RaspberryPiModel.RPI_4,
                RaspberryPiModel.RPI_5, RaspberryPiModel.RPI_ZERO_2W
            )
        ),
        OSEntry(
            id = "retropie",
            name = "RetroPie",
            version = "4.8",
            category = OSCategory.RASPBERRY_PI,
            description = "Classic gaming emulation station.",
            downloadUrl = "https://github.com/RetroPie/RetroPie-Setup/releases/download/4.8/retropie-buster-4.8-rpi4_400.img.gz",
            fileSize = 1_342_177_280L,
            checksum = "sha256:verify_at_runtime",
            flashMethod = FlashMethod.DD_RAW,
            architecture = "armhf",
            raspberryPiModels = listOf(
                RaspberryPiModel.RPI_3, RaspberryPiModel.RPI_4,
                RaspberryPiModel.RPI_400
            )
        ),
        OSEntry(
            id = "home_assistant",
            name = "Home Assistant OS",
            version = "13.1",
            category = OSCategory.RASPBERRY_PI,
            description = "Smart home automation hub.",
            downloadUrl = "https://github.com/home-assistant/operating-system/releases/download/13.1/haos_rpi4-64-13.1.img.xz",
            fileSize = 1_073_741_824L,
            checksum = "sha256:verify_at_runtime",
            flashMethod = FlashMethod.DD_RAW,
            architecture = "arm64",
            raspberryPiModels = listOf(
                RaspberryPiModel.RPI_3, RaspberryPiModel.RPI_4,
                RaspberryPiModel.RPI_5
            )
        )
    )

    // ─── Accessors ────────────────────────────────────────────────────────────

    fun getAllEntries(): List<OSEntry> = windowsEntries + linuxEntries + raspberryPiEntries

    fun getByCategory(category: OSCategory): List<OSEntry> =
        getAllEntries().filter { it.category == category }

    fun getForRpiModel(model: RaspberryPiModel): List<OSEntry> =
        raspberryPiEntries.filter { model in it.raspberryPiModels }

    fun getById(id: String): OSEntry? = getAllEntries().find { it.id == id }
}

package com.example.data

import androidx.compose.ui.graphics.Color

/**
 * Structured App Catalog for TIBRO TECH ZONE.
 *
 * Adding a new app or attaching a live APK download link:
 * 1. Add a new `MarketplaceApp` entry to [apps] below.
 * 2. Set `apkDownloadUrl = "https://your-cdn.example.com/app-v1.apk"` and `isDemo = false`
 *    once a verified APK package URL is ready.
 */
object AppCatalogData {

    val apps: List<MarketplaceApp> = listOf(
        MarketplaceApp(
            id = "pulsechat-social",
            name = "PulseChat Live",
            developer = "Verdant Labs",
            packageName = "com.verdant.pulsechat.demo",
            category = AppCategory.SOCIAL_MEDIA,
            shortDescription = "Ultra-fast encrypted community rooms, voice lounges, and status reels.",
            fullDescription = "PulseChat Live brings clean dark-mode messaging, creator channels, and crystal-clear low-latency voice rooms into one lightweight Android package. Designed for fast switching on mobile data without battery drain.",
            highlights = listOf(
                "End-to-end encrypted group rooms up to 500 members",
                "AMOLED forest-black UI with zero bloated ad feeds",
                "Instant voice notes with automatic noise suppression",
                "Custom sticker packs and media compression toggle"
            ),
            version = "v4.2.0",
            fileSize = "34.6 MB",
            rating = 4.8,
            downloadCountLabel = "120K+ Demo Views",
            updatedDate = "Dec 02, 2026",
            minAndroidVersion = "Android 8.0+",
            apkDownloadUrl = null,
            sections = setOf(MarketplaceSection.FEATURED, MarketplaceSection.POPULAR),
            iconStyle = AppIconStyle(
                gradientStart = Color(0xFF0A3D22),
                gradientEnd = Color(0xFF05180E),
                accentTint = Color(0xFF22FF66),
                glyph = IconGlyph.PULSE_CHAT
            ),
            screenshots = listOf(
                ScreenshotPreview("Encrypted Channels", "Clean feed & instant replies", Color(0xFF0A2E1B), Color(0xFF22FF66), "18ms Ping"),
                ScreenshotPreview("Voice Lounges", "Crystal-clear spatial audio", Color(0xFF082217), Color(0xFF34D399), "48kHz HD"),
                ScreenshotPreview("Creator Stories", "Zero-lag status viewer", Color(0xFF0D3320), Color(0xFF00E5FF), "60 FPS")
            ),
            relatedAppIds = listOf("linguaflow-social", "soundwave-player", "zennotes-pro")
        ),
        MarketplaceApp(
            id = "linguaflow-social",
            name = "CircleSync Hub",
            developer = "NovaSphere Digital",
            packageName = "com.novasphere.circlesync.demo",
            category = AppCategory.SOCIAL_MEDIA,
            shortDescription = "Private family & creator micro-blogs with chronological timelines.",
            fullDescription = "CircleSync Hub puts you back in control of your social feed. Share high-res photo carousels, coordinate weekend events, and follow creators chronologically with zero algorithmic clutter.",
            highlights = listOf(
                "100% chronological feed with custom circle filters",
                "Lossless photo sharing up to 24MP",
                "Built-in event polls and RSVP calendar cards"
            ),
            version = "v2.9.4",
            fileSize = "28.1 MB",
            rating = 4.6,
            downloadCountLabel = "64K+ Demo Views",
            updatedDate = "Nov 28, 2026",
            minAndroidVersion = "Android 8.0+",
            apkDownloadUrl = null,
            sections = setOf(MarketplaceSection.LATEST),
            iconStyle = AppIconStyle(
                gradientStart = Color(0xFF0F4C3A),
                gradientEnd = Color(0xFF061B15),
                accentTint = Color(0xFF34D399),
                glyph = IconGlyph.LINGUA_FLOW
            ),
            screenshots = listOf(
                ScreenshotPreview("Chronological Feed", "No hidden ranking tricks", Color(0xFF0B2E24), Color(0xFF34D399), "Ad-Free"),
                ScreenshotPreview("Circle Polls", "Instant group consensus", Color(0xFF072119), Color(0xFF22FF66), "Live Sync")
            ),
            relatedAppIds = listOf("pulsechat-social", "shutterpro-cam")
        ),
        MarketplaceApp(
            id = "foreststream-media",
            name = "ForestStream 4K",
            developer = "Tibro Media Works",
            packageName = "com.tibromedia.foreststream.demo",
            category = AppCategory.ENTERTAINMENT,
            shortDescription = "Smooth local & network 4K HDR media player with gesture controls.",
            fullDescription = "ForestStream 4K is a powerhouse entertainment hub supporting MKV, MP4, HLS streams, hardware-accelerated 10-bit playback, and picture-in-picture mode with swipe gestures for brightness and volume.",
            highlights = listOf(
                "Hardware AV1 & HEVC 4K HDR decoding",
                "Auto-synced SRT/ASS subtitle styling",
                "Floating Picture-in-Picture & background audio"
            ),
            version = "v5.1.2",
            fileSize = "41.2 MB",
            rating = 4.9,
            downloadCountLabel = "250K+ Demo Views",
            updatedDate = "Dec 04, 2026",
            minAndroidVersion = "Android 9.0+",
            apkDownloadUrl = null,
            sections = setOf(MarketplaceSection.FEATURED, MarketplaceSection.POPULAR),
            iconStyle = AppIconStyle(
                gradientStart = Color(0xFF083B4C),
                gradientEnd = Color(0xFF04171E),
                accentTint = Color(0xFF00E5FF),
                glyph = IconGlyph.FOREST_STREAM
            ),
            screenshots = listOf(
                ScreenshotPreview("4K HDR Cinema", "Swipe brightness & seek", Color(0xFF082936), Color(0xFF00E5FF), "10-Bit HDR"),
                ScreenshotPreview("Smart Library", "Auto poster & metadata grid", Color(0xFF071D26), Color(0xFF22FF66), "AV1 Ready")
            ),
            relatedAppIds = listOf("soundwave-player", "reelforge-studio")
        ),
        MarketplaceApp(
            id = "soundwave-player",
            name = "SoundWave Hi-Res",
            developer = "Aether Audio",
            packageName = "com.aetheraudio.soundwave.demo",
            category = AppCategory.ENTERTAINMENT,
            shortDescription = "Lossless FLAC player, 10-band parametric EQ, and podcast queue.",
            fullDescription = "Experience studio-grade audio on any Android handset. SoundWave Hi-Res packs a 32-bit audio engine, parametric equalizer presets, gapless playback, and offline podcast management.",
            highlights = listOf(
                "Supports FLAC, ALAC, WAV, Opus, and MP3",
                "10-band EQ with bass boost & spatializer",
                "Smart sleep timer & lock-screen waveform"
            ),
            version = "v3.7.0",
            fileSize = "22.4 MB",
            rating = 4.7,
            downloadCountLabel = "95K+ Demo Views",
            updatedDate = "Nov 22, 2026",
            minAndroidVersion = "Android 8.0+",
            apkDownloadUrl = null,
            sections = setOf(MarketplaceSection.LATEST),
            iconStyle = AppIconStyle(
                gradientStart = Color(0xFF0F3D2E),
                gradientEnd = Color(0xFF051610),
                accentTint = Color(0xFF22FF66),
                glyph = IconGlyph.SOUND_WAVE
            ),
            screenshots = listOf(
                ScreenshotPreview("Hi-Res Deck", "Live spectrum visualizer", Color(0xFF0B2B20), Color(0xFF22FF66), "32-Bit DAC"),
                ScreenshotPreview("10-Band EQ", "Custom headphone profiles", Color(0xFF071D15), Color(0xFF34D399), "Lossless")
            ),
            relatedAppIds = listOf("foreststream-media", "motioncut-editor")
        ),
        MarketplaceApp(
            id = "shutterpro-cam",
            name = "ShutterPro RAW",
            developer = "OpticCraft Studio",
            packageName = "com.opticcraft.shutterpro.demo",
            category = AppCategory.PHOTOGRAPHY,
            shortDescription = "Manual DSLR controls, DNG RAW capture, and cinematic film LUTs.",
            fullDescription = "Unlock your Android sensor's true potential. ShutterPro RAW delivers full manual ISO, shutter speed, focus peaking, live RGB histograms, and 40+ curated emerald & film LUT profiles.",
            highlights = listOf(
                "Full Camera2 manual exposure & focus peaking",
                "16-bit DNG RAW + JPEG dual capture",
                "Night tripod long-exposure stacking mode"
            ),
            version = "v6.0.1",
            fileSize = "48.5 MB",
            rating = 4.9,
            downloadCountLabel = "180K+ Demo Views",
            updatedDate = "Dec 01, 2026",
            minAndroidVersion = "Android 10.0+",
            apkDownloadUrl = null,
            sections = setOf(MarketplaceSection.FEATURED, MarketplaceSection.POPULAR),
            iconStyle = AppIconStyle(
                gradientStart = Color(0xFF422C0B),
                gradientEnd = Color(0xFF171005),
                accentTint = Color(0xFFFFB74D),
                glyph = IconGlyph.SHUTTER_PRO
            ),
            screenshots = listOf(
                ScreenshotPreview("Pro Viewfinder", "Live histogram & focus peak", Color(0xFF291B07), Color(0xFFFFB74D), "16-Bit RAW"),
                ScreenshotPreview("Film LUT Lab", "One-tap cinematic tones", Color(0xFF1A1205), Color(0xFF22FF66), "40+ LUTs")
            ),
            relatedAppIds = listOf("lenslab-retouch", "reelforge-studio")
        ),
        MarketplaceApp(
            id = "lenslab-retouch",
            name = "LensLab AI Retouch",
            developer = "PixelMint Labs",
            packageName = "com.pixelmint.lenslab.demo",
            category = AppCategory.PHOTOGRAPHY,
            shortDescription = "Precision portrait lighting, skin-natural retouching, and object erase.",
            fullDescription = "LensLab AI Retouch keeps textures realistic while fixing harsh shadows, removing background distractions, and adding studio rim lighting in seconds directly on-device.",
            highlights = listOf(
                "Natural texture-preserving portrait studio",
                "Smart brush object removal & sky blend",
                "Batch preset export in original resolution"
            ),
            version = "v3.4.8",
            fileSize = "56.0 MB",
            rating = 4.7,
            downloadCountLabel = "110K+ Demo Views",
            updatedDate = "Nov 30, 2026",
            minAndroidVersion = "Android 9.0+",
            apkDownloadUrl = null,
            sections = setOf(MarketplaceSection.LATEST),
            iconStyle = AppIconStyle(
                gradientStart = Color(0xFF3A270C),
                gradientEnd = Color(0xFF140D04),
                accentTint = Color(0xFFFFD166),
                glyph = IconGlyph.LENS_LAB
            ),
            screenshots = listOf(
                ScreenshotPreview("Rim Light Studio", "Balanced studio glow", Color(0xFF241807), Color(0xFFFFD166), "4K Export"),
                ScreenshotPreview("Magic Erase", "Clean distraction removal", Color(0xFF171005), Color(0xFF22FF66), "On-Device")
            ),
            relatedAppIds = listOf("shutterpro-cam", "motioncut-editor")
        ),
        MarketplaceApp(
            id = "reelforge-studio",
            name = "ReelForge 4K Studio",
            developer = "FramePulse Tech",
            packageName = "com.framepulse.reelforge.demo",
            category = AppCategory.VIDEO_EDITING,
            shortDescription = "Multi-track 4K 60fps editor with keyframe curves and auto captions.",
            fullDescription = "Built for mobile filmmakers and short-form creators, ReelForge 4K Studio provides frame-accurate multi-layer timelines, speed ramping, chroma key, and crisp kinetic captions without watermarks.",
            highlights = listOf(
                "4K 60fps export with zero forced watermarks",
                "Smooth speed-ramp curves & optical flow",
                "Chroma key green-screen & LUT color wheels"
            ),
            version = "v5.3.0",
            fileSize = "78.4 MB",
            rating = 4.8,
            downloadCountLabel = "210K+ Demo Views",
            updatedDate = "Dec 03, 2026",
            minAndroidVersion = "Android 10.0+",
            apkDownloadUrl = null,
            sections = setOf(MarketplaceSection.FEATURED, MarketplaceSection.POPULAR),
            iconStyle = AppIconStyle(
                gradientStart = Color(0xFF471224),
                gradientEnd = Color(0xFF19060D),
                accentTint = Color(0xFFFF6B8B),
                glyph = IconGlyph.REEL_FORGE
            ),
            screenshots = listOf(
                ScreenshotPreview("Multi-Layer Timeline", "Pinch-zoom frame precision", Color(0xFF2B0B16), Color(0xFFFF6B8B), "4K 60FPS"),
                ScreenshotPreview("Color Wheels", "Lift, gamma & gain grading", Color(0xFF1A070E), Color(0xFF22FF66), "No Watermark")
            ),
            relatedAppIds = listOf("motioncut-editor", "shutterpro-cam")
        ),
        MarketplaceApp(
            id = "motioncut-editor",
            name = "MotionCut BeatSync",
            developer = "Kinetix Mobile",
            packageName = "com.kinetix.motioncut.demo",
            category = AppCategory.VIDEO_EDITING,
            shortDescription = "Beat-matched transitions, velocity edits, and social aspect presets.",
            fullDescription = "MotionCut BeatSync analyzes audio transients automatically so your clips snap directly onto the beat. Export vertical 9:16 reels or widescreen 16:9 montages in moments.",
            highlights = listOf(
                "Automatic beat marker detection on audio tracks",
                "60+ GPU-accelerated glitch & glow transitions",
                "One-tap 9:16, 1:1, and 16:9 aspect framing"
            ),
            version = "v2.5.1",
            fileSize = "61.9 MB",
            rating = 4.6,
            downloadCountLabel = "88K+ Demo Views",
            updatedDate = "Nov 26, 2026",
            minAndroidVersion = "Android 9.0+",
            apkDownloadUrl = null,
            sections = setOf(MarketplaceSection.LATEST),
            iconStyle = AppIconStyle(
                gradientStart = Color(0xFF3E162B),
                gradientEnd = Color(0xFF14070F),
                accentTint = Color(0xFFF472B6),
                glyph = IconGlyph.MOTION_CUT
            ),
            screenshots = listOf(
                ScreenshotPreview("Beat Marker Grid", "Auto-snapped clip cuts", Color(0xFF260D1A), Color(0xFFF472B6), "BeatSync"),
                ScreenshotPreview("FX Library", "GPU glow & motion blur", Color(0xFF170810), Color(0xFF22FF66), "60+ FX")
            ),
            relatedAppIds = listOf("reelforge-studio", "foreststream-media")
        ),
        MarketplaceApp(
            id = "cyberdrift-apex",
            name = "CyberDrift: Neon Apex",
            developer = "Velocity Forge Games",
            packageName = "com.velocityforge.cyberdrift.demo",
            category = AppCategory.GAMES,
            shortDescription = "120Hz street drifting across rain-slicked emerald cyber highways.",
            fullDescription = "Tear through neon-lit forest expressways in CyberDrift: Neon Apex. Tune turbo setups, master physics-driven tandem drifts, and compete in ghost time-trials at up to 120 FPS.",
            highlights = listOf(
                "Supports 60/90/120 FPS high-refresh displays",
                "28 customizable street & GT drift chassis",
                "Offline career mode + controller support"
            ),
            version = "v3.1.0",
            fileSize = "194.0 MB",
            rating = 4.9,
            downloadCountLabel = "430K+ Demo Views",
            updatedDate = "Dec 04, 2026",
            minAndroidVersion = "Android 10.0+",
            apkDownloadUrl = null,
            sections = setOf(MarketplaceSection.FEATURED, MarketplaceSection.POPULAR_GAMES),
            iconStyle = AppIconStyle(
                gradientStart = Color(0xFF24174A),
                gradientEnd = Color(0xFF0D081C),
                accentTint = Color(0xFFA78BFA),
                glyph = IconGlyph.CYBER_DRIFT
            ),
            screenshots = listOf(
                ScreenshotPreview("Emerald Highway", "Rain reflections & boost", Color(0xFF160E2E), Color(0xFFA78BFA), "120 FPS"),
                ScreenshotPreview("Garage Tuning", "Gear ratios & camber setup", Color(0xFF0E091E), Color(0xFF22FF66), "28 Cars")
            ),
            relatedAppIds = listOf("shadow-arena-tactics", "orbit-raid-zero")
        ),
        MarketplaceApp(
            id = "shadow-arena-tactics",
            name = "Shadow Arena: Pulse",
            developer = "IronLeaf Interactive",
            packageName = "com.ironleaf.shadowarena.demo",
            category = AppCategory.GAMES,
            shortDescription = "Fast 3v3 tactical sci-fi squad battles with zero pay-to-win gear.",
            fullDescription = "Shadow Arena: Pulse pits coordinated 3-player squads in 4-minute tactical skirmishes. Pick unique cyber-operators, control emerald energy nodes, and climb seasonal skill divisions.",
            highlights = listOf(
                "Balanced competitive kits with zero stat boosts",
                "4-minute quick matches built for mobile",
                "Customizable HUD & 120Hz touch sampling"
            ),
            version = "v2.8.5",
            fileSize = "245.5 MB",
            rating = 4.8,
            downloadCountLabel = "310K+ Demo Views",
            updatedDate = "Dec 01, 2026",
            minAndroidVersion = "Android 10.0+",
            apkDownloadUrl = null,
            sections = setOf(MarketplaceSection.POPULAR_GAMES),
            iconStyle = AppIconStyle(
                gradientStart = Color(0xFF1D244D),
                gradientEnd = Color(0xFF090C1C),
                accentTint = Color(0xFF818CF8),
                glyph = IconGlyph.SHADOW_ARENA
            ),
            screenshots = listOf(
                ScreenshotPreview("3v3 Tactical Map", "Real-time flank routes", Color(0xFF121733), Color(0xFF818CF8), "3v3 Arena"),
                ScreenshotPreview("Operator Loadout", "Skill synergy presets", Color(0xFF0B0E21), Color(0xFF22FF66), "Fair Play")
            ),
            relatedAppIds = listOf("cyberdrift-apex", "orbit-raid-zero")
        ),
        MarketplaceApp(
            id = "orbit-raid-zero",
            name = "Orbit Raid Zero",
            developer = "Starlight Pixel",
            packageName = "com.starlight.orbitraid.demo",
            category = AppCategory.GAMES,
            shortDescription = "Roguelike space-station shooter with procedural sectors & boss rushes.",
            fullDescription = "Pilot modular starfighters through derelict orbital rings in Orbit Raid Zero. Combine plasma mods, dodge bullet-hell barrages, and play completely offline anytime.",
            highlights = listOf(
                "100% playable offline with cloud save export",
                "120+ weapon module & drone combinations",
                "Crisp haptic feedback & adaptive triggers"
            ),
            version = "v1.9.3",
            fileSize = "112.0 MB",
            rating = 4.7,
            downloadCountLabel = "155K+ Demo Views",
            updatedDate = "Nov 29, 2026",
            minAndroidVersion = "Android 9.0+",
            apkDownloadUrl = null,
            sections = setOf(MarketplaceSection.POPULAR_GAMES, MarketplaceSection.LATEST),
            iconStyle = AppIconStyle(
                gradientStart = Color(0xFF1B1947),
                gradientEnd = Color(0xFF08071A),
                accentTint = Color(0xFFC084FC),
                glyph = IconGlyph.ORBIT_RAID
            ),
            screenshots = listOf(
                ScreenshotPreview("Sector Bosses", "Laser & plasma patterns", Color(0xFF121030), Color(0xFFC084FC), "Offline OK"),
                ScreenshotPreview("Ship Armory", "120+ modular upgrades", Color(0xFF0A091C), Color(0xFF22FF66), "60 FPS")
            ),
            relatedAppIds = listOf("cyberdrift-apex", "shadow-arena-tactics")
        ),
        MarketplaceApp(
            id = "zennotes-pro",
            name = "ZenNotes Markdown",
            developer = "Canopy Workspace",
            packageName = "com.canopy.zennotes.demo",
            category = AppCategory.PRODUCTIVITY,
            shortDescription = "Offline-first Markdown notebook with backlinks, PDF export, and vault lock.",
            fullDescription = "ZenNotes Markdown organizes study notes, dev snippets, and daily checklists in clean local folders. Includes bi-directional linking, code syntax blocks, and instant PDF rendering.",
            highlights = listOf(
                "Zero subscription — local Markdown .md files",
                "Bi-directional note graph & quick tags",
                "Biometric vault lock for private journals"
            ),
            version = "v4.0.2",
            fileSize = "18.7 MB",
            rating = 4.9,
            downloadCountLabel = "142K+ Demo Views",
            updatedDate = "Dec 02, 2026",
            minAndroidVersion = "Android 8.0+",
            apkDownloadUrl = null,
            sections = setOf(MarketplaceSection.FEATURED, MarketplaceSection.POPULAR),
            iconStyle = AppIconStyle(
                gradientStart = Color(0xFF0A3D29),
                gradientEnd = Color(0xFF04170F),
                accentTint = Color(0xFF34D399),
                glyph = IconGlyph.ZEN_NOTES
            ),
            screenshots = listOf(
                ScreenshotPreview("Markdown Editor", "Live split preview & code", Color(0xFF082B1D), Color(0xFF34D399), "Offline .md"),
                ScreenshotPreview("Knowledge Graph", "Connected topic clusters", Color(0xFF051C13), Color(0xFF22FF66), "Vault Lock")
            ),
            relatedAppIds = listOf("taskmatrix-focus", "codespark-ide")
        ),
        MarketplaceApp(
            id = "taskmatrix-focus",
            name = "TaskMatrix Sprint",
            developer = "Canopy Workspace",
            packageName = "com.canopy.taskmatrix.demo",
            category = AppCategory.PRODUCTIVITY,
            shortDescription = "Eisenhower priority boards, Pomodoro focus timer, and habit streaks.",
            fullDescription = "Turn overwhelming to-do lists into calm daily sprints. TaskMatrix Sprint pairs a 4-quadrant priority board with a distraction-free Pomodoro timer and weekly focus analytics.",
            highlights = listOf(
                "Drag-and-drop urgency vs importance matrix",
                "Ambient forest rain & focus timer modes",
                "Home screen widget for active sprint tasks"
            ),
            version = "v2.3.0",
            fileSize = "15.2 MB",
            rating = 4.7,
            downloadCountLabel = "72K+ Demo Views",
            updatedDate = "Nov 25, 2026",
            minAndroidVersion = "Android 8.0+",
            apkDownloadUrl = null,
            sections = setOf(MarketplaceSection.LATEST),
            iconStyle = AppIconStyle(
                gradientStart = Color(0xFF0C3B2E),
                gradientEnd = Color(0xFF041510),
                accentTint = Color(0xFF22FF66),
                glyph = IconGlyph.TASK_MATRIX
            ),
            screenshots = listOf(
                ScreenshotPreview("Priority Matrix", "Do, Schedule & Delegate", Color(0xFF082920), Color(0xFF22FF66), "Sprint Mode"),
                ScreenshotPreview("Deep Focus", "25m / 5m Pomodoro clock", Color(0xFF051A14), Color(0xFF34D399), "Zero Ads")
            ),
            relatedAppIds = listOf("zennotes-pro", "codespark-ide")
        ),
        MarketplaceApp(
            id = "turboclean-kit",
            name = "SysPulse Device Kit",
            developer = "Tibro Core Tools",
            packageName = "com.tibrotools.syspulse.demo",
            category = AppCategory.TOOLS,
            shortDescription = "Storage analyzer, APK inspector, battery health, and RAM monitor.",
            fullDescription = "SysPulse Device Kit gives power users transparent insights into storage hogs, installed APK signatures, real-time CPU/GPU thermals, and battery charge cycles—with zero fake booster tricks.",
            highlights = listOf(
                "Visual treemap for large files & duplicate media",
                "APK manifest & SHA-256 checksum inspector",
                "Real-time battery mAh & thermal monitor"
            ),
            version = "v3.8.1",
            fileSize = "14.4 MB",
            rating = 4.8,
            downloadCountLabel = "195K+ Demo Views",
            updatedDate = "Dec 04, 2026",
            minAndroidVersion = "Android 8.0+",
            apkDownloadUrl = null,
            sections = setOf(MarketplaceSection.POPULAR),
            iconStyle = AppIconStyle(
                gradientStart = Color(0xFF0D2E4A),
                gradientEnd = Color(0xFF04101C),
                accentTint = Color(0xFF60A5FA),
                glyph = IconGlyph.TURBO_CLEAN
            ),
            screenshots = listOf(
                ScreenshotPreview("Storage Treemap", "Find large leftover files", Color(0xFF091F33), Color(0xFF60A5FA), "SHA-256"),
                ScreenshotPreview("Thermal Monitor", "Live CPU & battery health", Color(0xFF051320), Color(0xFF22FF66), "14.4 MB")
            ),
            relatedAppIds = listOf("netguard-inspector", "zennotes-pro")
        ),
        MarketplaceApp(
            id = "netguard-inspector",
            name = "NetPulse Analyzer",
            developer = "SignalForge Labs",
            packageName = "com.signalforge.netpulse.demo",
            category = AppCategory.TOOLS,
            shortDescription = "Wi-Fi 6/7 channel radar, ping tester, and LAN device scanner.",
            fullDescription = "Diagnose slow Wi-Fi spots in seconds. NetPulse Analyzer maps channel congestion, measures jitter and packet loss, and lists devices connected to your local router.",
            highlights = listOf(
                "2.4GHz, 5GHz & 6GHz channel overlap graph",
                "Continuous ping & DNS latency benchmark",
                "Clean dark terminal-style export reports"
            ),
            version = "v2.2.7",
            fileSize = "12.9 MB",
            rating = 4.7,
            downloadCountLabel = "84K+ Demo Views",
            updatedDate = "Nov 27, 2026",
            minAndroidVersion = "Android 8.0+",
            apkDownloadUrl = null,
            sections = setOf(MarketplaceSection.LATEST),
            iconStyle = AppIconStyle(
                gradientStart = Color(0xFF0E2C47),
                gradientEnd = Color(0xFF04101B),
                accentTint = Color(0xFF38BDF8),
                glyph = IconGlyph.NET_GUARD
            ),
            screenshots = listOf(
                ScreenshotPreview("Wi-Fi Radar", "Signal dBm & channel map", Color(0xFF081D2E), Color(0xFF38BDF8), "Wi-Fi 7"),
                ScreenshotPreview("Ping & DNS", "Low-jitter server check", Color(0xFF05121D), Color(0xFF22FF66), "12.9 MB")
            ),
            relatedAppIds = listOf("turboclean-kit", "codespark-ide")
        ),
        MarketplaceApp(
            id = "codespark-ide",
            name = "CodeSpark Kotlin Lab",
            developer = "DevSprout Academy",
            packageName = "com.devsprout.codespark.demo",
            category = AppCategory.EDUCATION,
            shortDescription = "Interactive Kotlin, Python & Web lessons with offline code sandbox.",
            fullDescription = "Learn programming anywhere on your Android phone. CodeSpark Kotlin Lab pairs bite-sized interactive challenges with an instant offline syntax-highlighted editor and algorithm flashcards.",
            highlights = listOf(
                "Hands-on Kotlin, Python & TypeScript tracks",
                "Offline code runner with step-by-step hints",
                "Daily 10-minute streak challenges & quizzes"
            ),
            version = "v3.3.0",
            fileSize = "39.8 MB",
            rating = 4.9,
            downloadCountLabel = "165K+ Demo Views",
            updatedDate = "Dec 03, 2026",
            minAndroidVersion = "Android 8.0+",
            apkDownloadUrl = null,
            sections = setOf(MarketplaceSection.FEATURED, MarketplaceSection.POPULAR),
            iconStyle = AppIconStyle(
                gradientStart = Color(0xFF3D3408),
                gradientEnd = Color(0xFF171303),
                accentTint = Color(0xFFFACC15),
                glyph = IconGlyph.CODE_SPARK
            ),
            screenshots = listOf(
                ScreenshotPreview("Mobile IDE", "Syntax highlight & console", Color(0xFF262005), Color(0xFFFACC15), "Offline IDE"),
                ScreenshotPreview("Skill Tracks", "Kotlin, Python & UI paths", Color(0xFF171404), Color(0xFF22FF66), "40+ Modules")
            ),
            relatedAppIds = listOf("zennotes-pro", "taskmatrix-focus")
        )
    )
}

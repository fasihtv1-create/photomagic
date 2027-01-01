package com.example.data.catalog

import com.example.data.model.FilterPreset

object FilterCatalog {
    val categories = listOf("All", "Cinema", "Aesthetic", "Film", "Portrait", "B&W", "Mood")

    val presets: List<FilterPreset> = listOf(
        FilterPreset(id = "original", name = "Original", category = "All", accentHex = 0xFF8B5CF6L),
        // Cinema
        FilterPreset(
            id = "cinematic",
            name = "Cinematic",
            category = "Cinema",
            contrast = 0.24f,
            saturation = -0.15f,
            temperature = -0.12f,
            tintColorArgb = 0xFF0E4D64L,
            tintStrength = 0.14f,
            vignette = 0.28f,
            accentHex = 0xFF0EA5E9L
        ),
        FilterPreset(
            id = "teal_orange",
            name = "Teal Gold",
            category = "Cinema",
            contrast = 0.22f,
            saturation = 0.18f,
            temperature = 0.16f,
            tintColorArgb = 0xFF0D9488L,
            tintStrength = 0.12f,
            vignette = 0.22f,
            accentHex = 0xFF14B8A6L
        ),
        FilterPreset(
            id = "blockbuster",
            name = "Noir Dusk",
            category = "Cinema",
            brightness = -0.06f,
            contrast = 0.30f,
            saturation = -0.25f,
            temperature = -0.18f,
            vignette = 0.38f,
            accentHex = 0xFF475569L
        ),
        FilterPreset(
            id = "neon_night",
            name = "Neon Tokyo",
            category = "Cinema",
            contrast = 0.26f,
            saturation = 0.35f,
            tint = 0.28f,
            tintColorArgb = 0xFFC026D3L,
            tintStrength = 0.14f,
            vignette = 0.30f,
            accentHex = 0xFFD946EFL
        ),
        FilterPreset(
            id = "hdr",
            name = "HDR Vivid",
            category = "Cinema",
            contrast = 0.32f,
            saturation = 0.28f,
            brightness = 0.04f,
            vignette = 0.10f,
            accentHex = 0xFF6366F1L
        ),
        // Aesthetic / Korean / Soft Pink / Dreamy
        FilterPreset(
            id = "golden_hour",
            name = "Golden Hour",
            category = "Aesthetic",
            brightness = 0.08f,
            contrast = 0.10f,
            saturation = 0.22f,
            temperature = 0.38f,
            tintColorArgb = 0xFFF59E0BL,
            tintStrength = 0.14f,
            accentHex = 0xFFF59E0BL
        ),
        FilterPreset(
            id = "soft_pink",
            name = "Soft Pink",
            category = "Aesthetic",
            brightness = 0.08f,
            contrast = -0.06f,
            saturation = 0.08f,
            tint = 0.22f,
            tintColorArgb = 0xFFF472B6L,
            tintStrength = 0.16f,
            fade = 0.10f,
            accentHex = 0xFFEC4899L
        ),
        FilterPreset(
            id = "dreamy",
            name = "Dreamy",
            category = "Aesthetic",
            brightness = 0.10f,
            contrast = -0.14f,
            saturation = -0.08f,
            tintColorArgb = 0xFFC4B5FDL,
            tintStrength = 0.18f,
            fade = 0.16f,
            accentHex = 0xFFA78BFAL
        ),
        FilterPreset(
            id = "korean",
            name = "Korean",
            category = "Aesthetic",
            brightness = 0.12f,
            contrast = -0.08f,
            saturation = -0.14f,
            temperature = -0.06f,
            tint = 0.08f,
            fade = 0.14f,
            accentHex = 0xFFFDA4AFL
        ),
        FilterPreset(
            id = "aesthetic",
            name = "Aesthetic",
            category = "Aesthetic",
            brightness = 0.05f,
            contrast = 0.06f,
            saturation = -0.18f,
            temperature = 0.12f,
            tintColorArgb = 0xFFE9D5FFL,
            tintStrength = 0.10f,
            fade = 0.12f,
            accentHex = 0xFFC084FCL
        ),
        FilterPreset(
            id = "pastel_sky",
            name = "Pastel Mist",
            category = "Aesthetic",
            brightness = 0.10f,
            contrast = -0.10f,
            saturation = 0.06f,
            temperature = -0.14f,
            tintColorArgb = 0xFF7DD3FCL,
            tintStrength = 0.14f,
            fade = 0.12f,
            accentHex = 0xFF38BDF8L
        ),
        FilterPreset(
            id = "velvet_rose",
            name = "Velvet Rose",
            category = "Aesthetic",
            brightness = 0.02f,
            contrast = 0.14f,
            saturation = 0.10f,
            tint = 0.28f,
            tintColorArgb = 0xFFBE185DL,
            tintStrength = 0.12f,
            vignette = 0.24f,
            accentHex = 0xFFDB2777L
        ),
        FilterPreset(
            id = "peach_cream",
            name = "Peach Cream",
            category = "Aesthetic",
            brightness = 0.08f,
            contrast = -0.04f,
            saturation = 0.12f,
            temperature = 0.24f,
            tintColorArgb = 0xFFFDBA74L,
            tintStrength = 0.12f,
            fade = 0.10f,
            accentHex = 0xFFFB923CL
        ),
        // Film & Retro & Vintage
        FilterPreset(
            id = "vintage",
            name = "Vintage",
            category = "Film",
            contrast = 0.08f,
            saturation = -0.22f,
            sepia = 0.36f,
            fade = 0.16f,
            vignette = 0.30f,
            accentHex = 0xFFB45309L
        ),
        FilterPreset(
            id = "retro",
            name = "Retro 90s",
            category = "Film",
            contrast = 0.14f,
            saturation = -0.12f,
            temperature = 0.18f,
            tint = 0.10f,
            sepia = 0.18f,
            fade = 0.18f,
            vignette = 0.20f,
            accentHex = 0xFFD97706L
        ),
        FilterPreset(
            id = "film",
            name = "Analog Film",
            category = "Film",
            contrast = 0.18f,
            saturation = -0.10f,
            temperature = 0.08f,
            fade = 0.14f,
            vignette = 0.18f,
            accentHex = 0xFF84CC16L
        ),
        FilterPreset(
            id = "kodak_warm",
            name = "Kodak Gold",
            category = "Film",
            brightness = 0.04f,
            contrast = 0.16f,
            saturation = 0.14f,
            temperature = 0.28f,
            sepia = 0.12f,
            accentHex = 0xFFEAB308L
        ),
        FilterPreset(
            id = "fuji_mint",
            name = "Fuji Pro",
            category = "Film",
            brightness = 0.05f,
            contrast = 0.12f,
            saturation = -0.06f,
            tint = -0.18f,
            tintColorArgb = 0xFF10B981L,
            tintStrength = 0.08f,
            fade = 0.10f,
            accentHex = 0xFF10B981L
        ),
        FilterPreset(
            id = "polaroid",
            name = "Instant",
            category = "Film",
            brightness = 0.08f,
            contrast = 0.10f,
            saturation = -0.16f,
            sepia = 0.22f,
            fade = 0.24f,
            tintColorArgb = 0xFFFEF08AL,
            tintStrength = 0.08f,
            accentHex = 0xFFFACC15L
        ),
        FilterPreset(
            id = "sepia_classic",
            name = "Heirloom",
            category = "Film",
            contrast = 0.14f,
            sepia = 0.85f,
            vignette = 0.28f,
            accentHex = 0xFF92400EL
        ),
        // Portrait
        FilterPreset(
            id = "portrait",
            name = "Portrait",
            category = "Portrait",
            brightness = 0.06f,
            contrast = 0.08f,
            saturation = 0.05f,
            temperature = 0.12f,
            tint = 0.08f,
            vignette = 0.14f,
            accentHex = 0xFFFB7185L
        ),
        FilterPreset(
            id = "glow_skin",
            name = "Radiant",
            category = "Portrait",
            brightness = 0.10f,
            contrast = -0.04f,
            saturation = 0.10f,
            temperature = 0.18f,
            fade = 0.08f,
            accentHex = 0xFFF9A8D4L
        ),
        FilterPreset(
            id = "studio_clean",
            name = "Studio",
            category = "Portrait",
            brightness = 0.06f,
            contrast = 0.16f,
            saturation = -0.08f,
            temperature = -0.06f,
            accentHex = 0xFF94A3B8L
        ),
        FilterPreset(
            id = "bronze",
            name = "Sunkissed",
            category = "Portrait",
            contrast = 0.12f,
            saturation = 0.16f,
            temperature = 0.34f,
            sepia = 0.16f,
            accentHex = 0xFFEA580CL
        ),
        // Warm / Cool / Moody
        FilterPreset(
            id = "warm",
            name = "Warm",
            category = "Mood",
            brightness = 0.04f,
            saturation = 0.12f,
            temperature = 0.32f,
            accentHex = 0xFFF97316L
        ),
        FilterPreset(
            id = "cool",
            name = "Cool",
            category = "Mood",
            contrast = 0.06f,
            saturation = -0.08f,
            temperature = -0.34f,
            accentHex = 0xFF06B6D4L
        ),
        FilterPreset(
            id = "moody",
            name = "Moody",
            category = "Mood",
            brightness = -0.10f,
            contrast = 0.24f,
            saturation = -0.30f,
            temperature = -0.10f,
            vignette = 0.42f,
            accentHex = 0xFF334155L
        ),
        FilterPreset(
            id = "indigo_rain",
            name = "Midnight",
            category = "Mood",
            brightness = -0.12f,
            contrast = 0.20f,
            saturation = -0.16f,
            temperature = -0.26f,
            tintColorArgb = 0xFF4F46E5L,
            tintStrength = 0.18f,
            vignette = 0.32f,
            accentHex = 0xFF4F46E5L
        ),
        FilterPreset(
            id = "forest_deep",
            name = "Pine",
            category = "Mood",
            brightness = -0.06f,
            contrast = 0.18f,
            saturation = -0.22f,
            tint = -0.20f,
            tintColorArgb = 0xFF065F46L,
            tintStrength = 0.16f,
            vignette = 0.28f,
            accentHex = 0xFF059669L
        ),
        FilterPreset(
            id = "sunset_plum",
            name = "Plum Dusk",
            category = "Mood",
            contrast = 0.14f,
            saturation = 0.12f,
            tint = 0.24f,
            tintColorArgb = 0xFF7E22CEL,
            tintStrength = 0.18f,
            vignette = 0.26f,
            accentHex = 0xFF9333EAL
        ),
        // Black & White
        FilterPreset(
            id = "bw",
            name = "B&W",
            category = "B&W",
            contrast = 0.16f,
            grayscale = true,
            accentHex = 0xFF64748BL
        ),
        FilterPreset(
            id = "bw_noir",
            name = "Noir",
            category = "B&W",
            brightness = -0.08f,
            contrast = 0.42f,
            grayscale = true,
            vignette = 0.42f,
            accentHex = 0xFF1E293BL
        ),
        FilterPreset(
            id = "bw_silver",
            name = "Silver",
            category = "B&W",
            brightness = 0.08f,
            contrast = 0.10f,
            grayscale = true,
            fade = 0.18f,
            accentHex = 0xFFCBD5E1L
        )
    )

    fun byId(id: String): FilterPreset = presets.firstOrNull { it.id == id } ?: presets.first()
}

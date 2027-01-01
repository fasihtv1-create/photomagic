package com.example.data.catalog

import com.example.R
import com.example.data.model.StudioSample

data class StickerCategory(
    val id: String,
    val label: String,
    val items: List<String>
)

object StickerCatalog {
    val categories: List<StickerCategory> = listOf(
        StickerCategory(
            id = "magic",
            label = "Magic",
            items = listOf(
                "✨", "💫", "⭐", "🌟", "⚡", "🔮", "🪄", "💎", "👑", "🦋",
                "🦄", "🌈", "🔥", "💥", "🌙", "☄️", "🌌", "🪐", "🎆", "🎇"
            )
        ),
        StickerCategory(
            id = "love",
            label = "Love",
            items = listOf(
                "💖", "💗", "💓", "💞", "💕", "💘", "💝", "❤️", "🩷", "💜",
                "🤍", "🖤", "🩵", "💌", "💋", "🫶", "🥰", "😍", "😘", "🌹"
            )
        ),
        StickerCategory(
            id = "nature",
            label = "Nature",
            items = listOf(
                "🌸", "🌺", "🌷", "🌻", "🌼", "💐", "🪻", "🌿", "🍀", "🍃",
                "🌴", "🌊", "☀️", "⛅", "🌤️", "❄️", "🍁", "🍄", "🐚", "🕊️"
            )
        ),
        StickerCategory(
            id = "vibes",
            label = "Vibes",
            items = listOf(
                "🎉", "🎊", "🎈", "🎀", "🪩", "🎵", "🎶", "🎧", "🎸", "🎤",
                "📸", "🎬", "🎨", "☕", "🥐", "🍰", "🍓", "🍒", "🥂", "🍾"
            )
        ),
        StickerCategory(
            id = "travel",
            label = "Travel",
            items = listOf(
                "✈️", "🗼", "🏖️", "🌅", "🌄", "🏔️", "🏙️", "🌃", "🚗", "🛵",
                "🧭", "🗺️", "🧳", "🕶️", "👒", "⛵", "🎡", "🏰", "🗽", "🌍"
            )
        ),
        StickerCategory(
            id = "mood",
            label = "Faces",
            items = listOf(
                "😎", "🤩", "🥳", "😇", "😌", "😏", "🤭", "🥹", "😭", "🤯",
                "🤗", "🫡", "🫶", "✌️", "🤟", "👏", "🙌", "💯", "✅", "📍"
            )
        ),
        StickerCategory(
            id = "badges",
            label = "Badges",
            items = listOf(
                "NEW", "HOT", "VIP", "PRO", "LOVE", "VIBE", "XO", "2027", "MOOD", "GLOW",
                "FILM", "ART", "LIVE", "BEST", "GOLD", "MAGIC", "STAR", "COOL", "CHIC", "SNAP"
            )
        )
    )

    // 140 stickers total across 7 categories
    val allStickers: List<String> by lazy { categories.flatMap { it.items } }

    val studioSamples: List<StudioSample> = listOf(
        StudioSample(
            id = "sample_sunset",
            title = "Coastal Sunset",
            category = "Landscape",
            drawableRes = R.drawable.img_sample_sunset
        ),
        StudioSample(
            id = "sample_portrait",
            title = "Studio Portrait",
            category = "Portrait",
            drawableRes = R.drawable.img_sample_portrait
        ),
        StudioSample(
            id = "sample_cafe",
            title = "Parisian Cafe",
            category = "Lifestyle",
            drawableRes = R.drawable.img_sample_cafe
        )
    )
}

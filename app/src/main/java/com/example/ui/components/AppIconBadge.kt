package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Workspaces
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.example.data.AppCategory
import com.example.data.AppIconStyle
import com.example.data.IconGlyph

fun glyphToVector(glyph: IconGlyph): ImageVector = when (glyph) {
    IconGlyph.PULSE_CHAT -> Icons.Rounded.Forum
    IconGlyph.FOREST_STREAM -> Icons.Rounded.PlayCircle
    IconGlyph.SHUTTER_PRO -> Icons.Rounded.CameraAlt
    IconGlyph.REEL_FORGE -> Icons.Rounded.Movie
    IconGlyph.CYBER_DRIFT -> Icons.Rounded.DirectionsCar
    IconGlyph.SHADOW_ARENA -> Icons.Rounded.Shield
    IconGlyph.ZEN_NOTES -> Icons.Rounded.EditNote
    IconGlyph.TURBO_CLEAN -> Icons.Rounded.CleaningServices
    IconGlyph.CODE_SPARK -> Icons.Rounded.Code
    IconGlyph.SOUND_WAVE -> Icons.Rounded.GraphicEq
    IconGlyph.LENS_LAB -> Icons.Rounded.AutoFixHigh
    IconGlyph.MOTION_CUT -> Icons.Rounded.Videocam
    IconGlyph.ORBIT_RAID -> Icons.Rounded.RocketLaunch
    IconGlyph.NET_GUARD -> Icons.Rounded.NetworkCheck
    IconGlyph.TASK_MATRIX -> Icons.Rounded.TaskAlt
    IconGlyph.LINGUA_FLOW -> Icons.Rounded.Group
}

fun categoryVectorIcon(category: AppCategory): ImageVector = when (category) {
    AppCategory.SOCIAL_MEDIA -> Icons.Rounded.Forum
    AppCategory.ENTERTAINMENT -> Icons.Rounded.PlayCircle
    AppCategory.PHOTOGRAPHY -> Icons.Rounded.PhotoCamera
    AppCategory.VIDEO_EDITING -> Icons.Rounded.Movie
    AppCategory.GAMES -> Icons.Rounded.SportsEsports
    AppCategory.PRODUCTIVITY -> Icons.Rounded.Workspaces
    AppCategory.TOOLS -> Icons.Rounded.Build
    AppCategory.EDUCATION -> Icons.Rounded.School
}

fun categoryVectorIconByName(name: String): ImageVector =
    AppCategory.fromDisplayName(name)?.let { categoryVectorIcon(it) } ?: Icons.Rounded.Build

@Composable
fun AppIconBadge(
    iconStyle: AppIconStyle,
    contentDescription: String,
    size: Dp = 56.dp,
    logoUrl: String? = null,
    modifier: Modifier = Modifier
) {
    val cornerRadius = (size.value * 0.27f).dp
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(iconStyle.gradientStart, iconStyle.gradientEnd)
                )
            )
            .border(
                width = 1.dp,
                color = iconStyle.accentTint.copy(alpha = 0.55f),
                shape = shape
            ),
        contentAlignment = Alignment.Center
    ) {
        if (!logoUrl.isNullOrBlank()) {
            SubcomposeAsyncImage(
                model = logoUrl,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(size),
                loading = {
                    Icon(
                        imageVector = glyphToVector(iconStyle.glyph),
                        contentDescription = contentDescription,
                        tint = iconStyle.accentTint,
                        modifier = Modifier.size(size * 0.54f)
                    )
                },
                error = {
                    Icon(
                        imageVector = glyphToVector(iconStyle.glyph),
                        contentDescription = contentDescription,
                        tint = iconStyle.accentTint,
                        modifier = Modifier.size(size * 0.54f)
                    )
                }
            )
        } else {
            Icon(
                imageVector = glyphToVector(iconStyle.glyph),
                contentDescription = contentDescription,
                tint = iconStyle.accentTint,
                modifier = Modifier.size(size * 0.54f)
            )
        }
    }
}

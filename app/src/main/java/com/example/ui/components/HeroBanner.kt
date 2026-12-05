package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.ForestCardBorder
import com.example.ui.theme.ForestDeep
import com.example.ui.theme.ForestSurface
import com.example.ui.theme.ForestVoid
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftWhite

@Composable
fun HeroBanner(
    onExploreApps: () -> Unit,
    onExploreGames: () -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val isWide = maxWidth >= 640.dp
        val bannerHeight = if (isWide) 320.dp else 252.dp

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(bannerHeight)
                .testTag("hero_banner_card"),
            shape = RoundedCornerShape(24.dp),
            color = ForestVoid,
            border = BorderStroke(1.dp, ForestCardBorder),
            tonalElevation = 6.dp
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Full-bleed custom hero photo preserving the user's real identity on the right
                Image(
                    painter = painterResource(id = R.drawable.img_hero_banner),
                    contentDescription = stringResource(R.string.cd_hero_banner),
                    contentScale = ContentScale.Crop,
                    alignment = if (isWide) Alignment.CenterEnd else BiasAlignment(0.75f, 0f),
                    modifier = Modifier.fillMaxSize()
                )

                // Dark forest green directional scrim so left typography stays crisp on any screen width
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                0.0f to ForestVoid.copy(alpha = 0.96f),
                                0.42f to ForestDeep.copy(alpha = 0.84f),
                                0.65f to ForestDeep.copy(alpha = 0.36f),
                                1.0f to Color.Transparent
                            )
                        )
                )

                // Subtle bottom vignette for crisp button contrast
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color.Transparent,
                                0.68f to Color.Transparent,
                                1.0f to ForestVoid.copy(alpha = 0.65f)
                            )
                        )
                )

                // Left Hero Typography & CTA Actions
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .fillMaxWidth(if (isWide) 0.56f else 0.64f)
                        .padding(horizontal = if (isWide) 28.dp else 18.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Surface(
                        color = NeonGreen.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, NeonGreen.copy(alpha = 0.45f)),
                        shape = CircleShape
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(NeonGreen)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.brand_badge),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp
                                ),
                                color = NeonGreen
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = stringResource(R.string.brand_title),
                        style = if (isWide) {
                            MaterialTheme.typography.displayLarge
                        } else {
                            MaterialTheme.typography.displaySmall.copy(fontSize = 23.sp, lineHeight = 27.sp)
                        },
                        color = PureWhite
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = stringResource(R.string.brand_tagline),
                        style = if (isWide) {
                            MaterialTheme.typography.titleLarge
                        } else {
                            MaterialTheme.typography.titleMedium
                        },
                        color = NeonGreen
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = onExploreApps,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NeonGreen,
                                contentColor = ForestVoid
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            modifier = Modifier
                                .widthIn(min = 48.dp)
                                .height(48.dp)
                                .testTag("hero_explore_apps_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Apps,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.hero_cta_apps),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        if (isWide) {
                            OutlinedButton(
                                onClick = onExploreGames,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, NeonGreen.copy(alpha = 0.65f)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = ForestSurface.copy(alpha = 0.72f),
                                    contentColor = SoftWhite
                                ),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("hero_popular_games_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SportsEsports,
                                    contentDescription = null,
                                    tint = NeonGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.hero_cta_games),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.FooterSection
import com.example.ui.components.SectionHeaderRow
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.ForestCardBorder
import com.example.ui.theme.ForestDeep
import com.example.ui.theme.ForestSurface
import com.example.ui.theme.ForestSurfaceElevated
import com.example.ui.theme.ForestVoid
import com.example.ui.theme.MutedSage
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftWhite

@Composable
fun AboutUsScreen(
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(ForestVoid, ForestDeep, ForestVoid)))
            .testTag("about_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            SectionHeaderRow(
                title = stringResource(R.string.nav_about),
                subtitle = "The story and engineering behind TIBRO TECH ZONE"
            )
        }

        item {
            Surface(
                color = ForestSurface,
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, ForestCardBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_tibro_logo),
                        contentDescription = stringResource(R.string.cd_brand_logo),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .height(54.dp)
                            .width(164.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = stringResource(R.string.brand_tagline),
                        style = MaterialTheme.typography.titleMedium,
                        color = NeonGreen
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "TIBRO TECH ZONE is a modern Android discovery hub crafted for enthusiasts who want clean app curation, transparent version details, and straightforward APK installation guidance without cluttered ads or confusing redirects.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = SoftWhite
                    )
                }
            }
        }

        // Founder Spotlight Using Exact Uploaded Personal Photograph
        item {
            Surface(
                color = ForestSurface,
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, ForestCardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_founder_photo),
                        contentDescription = stringResource(R.string.cd_founder_photo),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(88.dp)
                            .clip(CircleShape)
                            .border(2.dp, NeonGreen, CircleShape)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "FOUNDER & CURATOR",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonGreen
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Ariyan Rakib Tibro",
                            style = MaterialTheme.typography.titleLarge,
                            color = PureWhite
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Passionate about Android software, mobile photography, productivity tools, and building trustworthy tech experiences.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SoftWhite.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                PillarCard(
                    icon = Icons.Rounded.VerifiedUser,
                    title = "Curated Catalog Architecture",
                    description = "Every listing organizes package name, version, file size, Android requirement, and installation steps in one clear structure."
                )
                PillarCard(
                    icon = Icons.Rounded.Bolt,
                    title = "Fast & Mobile-First Experience",
                    description = "Built with high-contrast forest green aesthetics, instant client-side search, and responsive layouts across phones and tablets."
                )
                PillarCard(
                    icon = Icons.Rounded.Security,
                    title = "Honest Demo & Verification Standards",
                    description = "All current listings are clearly labeled as Demo Catalog data until verified direct APK download links are attached."
                )
            }
        }

        item {
            FooterSection(onNavigate = onNavigate)
        }
    }
}

@Composable
fun ContactUsScreen(
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var launchedEmailNotice by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(ForestVoid, ForestDeep, ForestVoid)))
            .testTag("contact_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            SectionHeaderRow(
                title = stringResource(R.string.nav_contact),
                subtitle = "Reach out for app submissions, feedback, or support"
            )
        }

        item {
            Surface(
                color = ForestSurface,
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, ForestCardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        color = NeonGreen.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Email,
                            contentDescription = null,
                            tint = NeonGreen,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Direct Marketplace Support",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite
                        )
                        Text(
                            text = "ariyanrakibtibro@gmail.com",
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonGreen
                        )
                    }
                }
            }
        }

        item {
            Surface(
                color = ForestSurface,
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, ForestCardBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Send a Message",
                        style = MaterialTheme.typography.titleLarge,
                        color = PureWhite
                    )

                    ContactField(
                        value = name,
                        onValueChange = { name = it; errorMessage = null },
                        label = "Your Name",
                        tag = "contact_name_input"
                    )
                    ContactField(
                        value = email,
                        onValueChange = { email = it; errorMessage = null },
                        label = "Email Address",
                        tag = "contact_email_input"
                    )
                    ContactField(
                        value = subject,
                        onValueChange = { subject = it; errorMessage = null },
                        label = "Subject (e.g. App Submission)",
                        tag = "contact_subject_input"
                    )
                    ContactField(
                        value = message,
                        onValueChange = { message = it; errorMessage = null },
                        label = "Message",
                        minLines = 4,
                        tag = "contact_message_input"
                    )

                    if (errorMessage != null) {
                        Text(
                            text = errorMessage ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = CoralAlert
                        )
                    }

                    if (launchedEmailNotice) {
                        Surface(
                            color = NeonGreen.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, NeonGreen.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = NeonGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Opening your email app with your drafted message.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SoftWhite
                                )
                            }
                        }
                    }

                    Button(
                        onClick = {
                            when {
                                name.isBlank() || email.isBlank() || message.isBlank() -> {
                                    errorMessage = "Please fill in your name, email, and message."
                                }
                                !email.contains("@") -> {
                                    errorMessage = "Please enter a valid email address."
                                }
                                else -> {
                                    val emailSubject = subject.ifBlank { "TIBRO TECH ZONE Inquiry from $name" }
                                    val emailBody = "Name: $name\nReply-To: $email\n\n$message"
                                    val intent = Intent(Intent.ACTION_SENDTO).apply {
                                        data = Uri.parse("mailto:ariyanrakibtibro@gmail.com")
                                        putExtra(Intent.EXTRA_SUBJECT, emailSubject)
                                        putExtra(Intent.EXTRA_TEXT, emailBody)
                                    }
                                    runCatching { context.startActivity(intent) }
                                    launchedEmailNotice = true
                                    errorMessage = null
                                }
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonGreen,
                            contentColor = ForestVoid
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("contact_submit_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Send,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Compose Email Message",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        item {
            FooterSection(onNavigate = onNavigate)
        }
    }
}

@Composable
fun PrivacyPolicyScreen(
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LegalDocumentScreen(
        title = stringResource(R.string.nav_privacy),
        subtitle = "Effective Date: December 2026 • TIBRO TECH ZONE",
        icon = Icons.Rounded.PrivacyTip,
        sections = listOf(
            "1. Information We Collect" to "TIBRO TECH ZONE does not require account registration, login credentials, or invasive device tracking to browse Android app listings. Search queries and category filters stay locally on your device.",
            "2. External APK Links" to "When verified external APK download links are added by the site administrator, tapping Download APK will open the corresponding hosted package URL. Please review permissions requested by any Android package before installing.",
            "3. Contact Inquiries" to "If you reach out via the Contact Us screen, your message is composed directly through your chosen email application so you retain full control over what you send.",
            "4. Policy Updates" to "We may update this Privacy Policy as new catalog features or verified APK mirrors are introduced. Any revisions will appear directly on this page."
        ),
        testTagName = "privacy_screen",
        onNavigate = onNavigate,
        modifier = modifier
    )
}

@Composable
fun DisclaimerScreen(
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LegalDocumentScreen(
        title = stringResource(R.string.nav_disclaimer),
        subtitle = "Important Marketplace & APK Notice",
        icon = Icons.Rounded.Gavel,
        sections = listOf(
            "1. Demo Catalog Representation" to "Entries marked with the DEMO badge use structured demonstration metadata (versions, file sizes, descriptions, and visual previews) to showcase the TIBRO TECH ZONE marketplace layout. No fabricated APK download links are hosted.",
            "2. Sideloading Responsibility" to "Installing Android APK files from outside official device stores requires enabling 'Install unknown apps'. Users should always verify developer signatures and file integrity before installing any third-party APK.",
            "3. Trademarks & Independence" to "TIBRO TECH ZONE is an independent Android app marketplace brand and is not affiliated with, endorsed by, or connected to Google Play or Google LLC.",
            "4. Content Removal Requests" to "Developers or rights holders requesting updates, verification, or removal of any listing can contact ariyanrakibtibro@gmail.com."
        ),
        testTagName = "disclaimer_screen",
        onNavigate = onNavigate,
        modifier = modifier
    )
}

@Composable
private fun LegalDocumentScreen(
    title: String,
    subtitle: String,
    icon: ImageVector,
    sections: List<Pair<String, String>>,
    testTagName: String,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(ForestVoid, ForestDeep, ForestVoid)))
            .testTag(testTagName),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SectionHeaderRow(title = title, subtitle = subtitle)
        }

        item {
            Surface(
                color = ForestSurface,
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, ForestCardBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            color = NeonGreen.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = NeonGreen,
                                modifier = Modifier.padding(9.dp)
                            )
                        }
                        Text(
                            text = "TIBRO TECH ZONE Documentation",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = PureWhite
                        )
                    }

                    HorizontalDivider(color = ForestCardBorder)

                    sections.forEach { (heading, body) ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = heading,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = NeonGreen
                            )
                            Text(
                                text = body,
                                style = MaterialTheme.typography.bodyMedium,
                                color = SoftWhite.copy(alpha = 0.9f)
                            )
                        }
                    }
                }
            }
        }

        item {
            FooterSection(onNavigate = onNavigate)
        }
    }
}

@Composable
private fun PillarCard(
    icon: ImageVector,
    title: String,
    description: String
) {
    Surface(
        color = ForestSurface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, ForestCardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                color = ForestSurfaceElevated,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, ForestCardBorder),
                modifier = Modifier.size(44.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = NeonGreen,
                    modifier = Modifier.padding(10.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = PureWhite
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSage
                )
            }
        }
    }
}

@Composable
private fun ContactField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    minLines: Int = 1,
    tag: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = MutedSage) },
        minLines = minLines,
        maxLines = if (minLines == 1) 1 else 6,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = ForestSurfaceElevated,
            unfocusedContainerColor = ForestSurfaceElevated,
            focusedBorderColor = NeonGreen,
            unfocusedBorderColor = ForestCardBorder,
            focusedTextColor = PureWhite,
            unfocusedTextColor = PureWhite,
            cursorColor = NeonGreen
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag)
    )
}

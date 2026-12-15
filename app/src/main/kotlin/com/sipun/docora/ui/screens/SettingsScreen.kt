package com.sipun.docora.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import androidx.core.net.toUri
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.sipun.docora.R
import com.sipun.docora.ui.components.DocoraIcons
import com.sipun.docora.ui.theme.DocoraColors

private const val DOCORA_REPOSITORY = "https://github.com/Darkstar085/Docora"

@Composable
fun SettingsScreen(
    currentVersion: String,
    isCheckingUpdates: Boolean,
    onCheckForUpdates: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showAbout by remember { mutableStateOf(false) }

    BackHandler(enabled = showAbout) {
        showAbout = false
    }

    if (showAbout) {
        AboutScreen(
            currentVersion = currentVersion,
            isCheckingUpdates = isCheckingUpdates,
            onCheckForUpdates = onCheckForUpdates,
            onBack = { showAbout = false },
            modifier = modifier
        )
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DocoraColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, end = 20.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(48.dp)
                    .semantics { contentDescription = "Back" }
            ) {
                Icon(
                    imageVector = DocoraIcons.ArrowBack,
                    contentDescription = "Back",
                    tint = DocoraColors.TextPrimary
                )
            }
            Spacer(Modifier.width(4.dp))
            Column {
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.headlineMedium,
                    color = DocoraColors.TextPrimary
                )
                Text(
                    text = "Make Docora feel at home.",
                    style = MaterialTheme.typography.bodySmall,
                    color = DocoraColors.TextSecondary
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SettingsGroupedCard {
                SettingsRow(
                    icon = Icons.Rounded.Info,
                    title = "About",
                    subtitle = "App info, updates, and project links",
                    onClick = { showAbout = true }
                )
            }
        }
    }
}

@Composable
private fun AboutScreen(
    currentVersion: String,
    isCheckingUpdates: Boolean,
    onCheckForUpdates: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showSupportSheet by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DocoraColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, end = 20.dp, top = 12.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(48.dp)
                    .semantics { contentDescription = "Back" }
            ) {
                Icon(
                    imageVector = DocoraIcons.ArrowBack,
                    contentDescription = "Back",
                    tint = DocoraColors.TextPrimary
                )
            }
            Spacer(Modifier.width(4.dp))
            Text(
                text = "About",
                style = MaterialTheme.typography.headlineMedium,
                color = DocoraColors.TextPrimary
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = DocoraColors.Surface,
                border = BorderStroke(1.dp, DocoraColors.Outline)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = DocoraColors.PrimaryContainer,
                        modifier = Modifier.size(72.dp)
                    ) {
                        val appIcon = remember(context) {
                            ContextCompat.getDrawable(context, R.mipmap.ic_launcher)
                                ?.toBitmap()
                                ?.asImageBitmap()
                        }
                        if (appIcon != null) {
                            Image(
                                bitmap = appIcon,
                                contentDescription = "Docora",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(6.dp)
                                    .clip(RoundedCornerShape(16.dp))
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "Docora",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = DocoraColors.TextPrimary
                    )
                    Spacer(Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = DocoraColors.PrimaryContainer
                    ) {
                        Text(
                            text = "Version $currentVersion",
                            style = MaterialTheme.typography.labelMedium,
                            color = DocoraColors.PrimaryPressed,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "A fast offline document viewer & editor for Android.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = DocoraColors.TextSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(18.dp))
                    Button(
                        onClick = onCheckForUpdates,
                        enabled = !isCheckingUpdates,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DocoraColors.Primary,
                            contentColor = DocoraColors.OnPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        if (isCheckingUpdates) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = DocoraColors.OnPrimary,
                                strokeWidth = 2.dp
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Checking…", color = DocoraColors.OnPrimary)
                        } else {
                            Text(
                                text = "Check for updates",
                                color = DocoraColors.OnPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Tap to check GitHub Releases for a newer build",
                        style = MaterialTheme.typography.bodySmall,
                        color = DocoraColors.TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
            Text(
                text = "GET INVOLVED",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = DocoraColors.Primary,
                modifier = Modifier.padding(start = 8.dp, bottom = 8.dp)
            )

            SettingsGroupedCard {
                SettingsRow(
                    icon = ImageVector.vectorResource(R.drawable.ic_github),
                    title = "Source",
                    subtitle = "View source code on GitHub",
                    onClick = {
                        runCatching {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, DOCORA_REPOSITORY.toUri())
                            )
                        }
                    }
                )
                SettingsRow(
                    icon = Icons.Rounded.BugReport,
                    title = "Contact",
                    subtitle = "Report bugs or reach out on Telegram",
                    onClick = {
                        runCatching {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, "https://t.me/Darkstar085".toUri())
                            )
                        }
                    }
                )
                SettingsRow(
                    icon = Icons.Rounded.Favorite,
                    title = "Support",
                    subtitle = "Support Docora development",
                    onClick = { showSupportSheet = true }
                )
                SettingsRow(
                    icon = Icons.Rounded.Info,
                    title = "License",
                    subtitle = "Released under the MIT License • © 2026",
                    onClick = {
                        runCatching {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, "$DOCORA_REPOSITORY/blob/main/LICENSE".toUri())
                            )
                        }
                    }
                )
            }

            val heartComposition by rememberLottieComposition(
                LottieCompositionSpec.RawRes(R.raw.love)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Made with",
                    style = MaterialTheme.typography.bodySmall,
                    color = DocoraColors.TextSecondary
                )
                Spacer(Modifier.width(4.dp))
                LottieAnimation(
                    composition = heartComposition,
                    iterations = LottieConstants.IterateForever,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "by Sipun",
                    style = MaterialTheme.typography.bodySmall,
                    color = DocoraColors.TextSecondary
                )
            }
        }
    }

    if (showSupportSheet) {
        @OptIn(ExperimentalMaterial3Api::class)
        ModalBottomSheet(
            onDismissRequest = { showSupportSheet = false },
            containerColor = DocoraColors.Surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 28.dp)
            ) {
                Text(
                    text = "Support Docora",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = DocoraColors.TextPrimary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
                )
                SettingsGroupedCard {
                    SettingsRow(
                        icon = ImageVector.vectorResource(R.drawable.ic_upi),
                        title = "UPI (India)",
                        subtitle = "Instant payment via UPI",
                        onClick = {
                            showSupportSheet = false
                            runCatching {
                                context.startActivity(
                                    Intent(
                                        Intent.ACTION_VIEW,
                                        "upi://pay?pa=darkstar085@upi&pn=Docora&cu=INR".toUri()
                                    )
                                )
                            }
                        }
                    )
                    SettingsRow(
                        icon = ImageVector.vectorResource(R.drawable.ic_paypal),
                        title = "PayPal",
                        subtitle = "Donate internationally via PayPal",
                        onClick = {
                            showSupportSheet = false
                            runCatching {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, "https://paypal.me/Sipun".toUri())
                                )
                            }
                        }
                    )
                    SettingsRow(
                        icon = ImageVector.vectorResource(R.drawable.ic_kofi),
                        title = "Ko-fi",
                        subtitle = "Buy me a coffee on Ko-fi",
                        onClick = {
                            showSupportSheet = false
                            runCatching {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, "https://ko-fi.com/darkstar085".toUri())
                                )
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsGroupedCard(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = DocoraColors.Surface,
        border = BorderStroke(1.dp, DocoraColors.Outline)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 4.dp),
            content = content
        )
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(DocoraColors.Primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = DocoraColors.OnPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = DocoraColors.TextPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = DocoraColors.TextSecondary
                )
            }
        }
    }
}

package com.sipun.docora.ui.screens

import android.content.Intent
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import androidx.core.net.toUri
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.sipun.docora.R
import com.sipun.docora.data.AppTheme
import com.sipun.docora.data.DocoraAccentPresets
import com.sipun.docora.data.ThemeState
import com.sipun.docora.ui.components.DocoraIcons
import com.sipun.docora.ui.theme.DocoraColors
import com.sipun.docora.ui.theme.docoraGlassBorder
import com.sipun.docora.ui.theme.docoraGlassCardColor

private const val DOCORA_REPOSITORY = "https://github.com/Darkstar085/Docora"

private enum class SettingsSubPage {
    MAIN,
    APPEARANCE,
    PERMISSIONS,
    ABOUT
}

@Composable
fun SettingsScreen(
    currentVersion: String,
    isCheckingUpdates: Boolean,
    themeState: ThemeState,
    hasStoragePermission: Boolean,
    canInstallUpdates: Boolean,
    onThemeChange: (AppTheme) -> Unit,
    onPureBlackChange: (Boolean) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onAccentColorChange: (Long) -> Unit,
    onLiquidGlassChange: (Boolean) -> Unit,
    onRequestStoragePermission: () -> Unit,
    onOpenInstallPermissionSettings: () -> Unit,
    onCheckForUpdates: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var subPage by remember { mutableStateOf(SettingsSubPage.MAIN) }

    BackHandler(enabled = subPage != SettingsSubPage.MAIN) {
        subPage = SettingsSubPage.MAIN
    }

    when (subPage) {
        SettingsSubPage.APPEARANCE -> {
            AppearanceScreen(
                themeState = themeState,
                onThemeChange = onThemeChange,
                onPureBlackChange = onPureBlackChange,
                onDynamicColorChange = onDynamicColorChange,
                onAccentColorChange = onAccentColorChange,
                onLiquidGlassChange = onLiquidGlassChange,
                onBack = { subPage = SettingsSubPage.MAIN },
                modifier = modifier
            )
            return
        }
        SettingsSubPage.PERMISSIONS -> {
            PermissionsScreen(
                hasStoragePermission = hasStoragePermission,
                canInstallUpdates = canInstallUpdates,
                onRequestStoragePermission = onRequestStoragePermission,
                onOpenInstallPermissionSettings = onOpenInstallPermissionSettings,
                onBack = { subPage = SettingsSubPage.MAIN },
                modifier = modifier
            )
            return
        }
        SettingsSubPage.ABOUT -> {
            AboutScreen(
                currentVersion = currentVersion,
                isCheckingUpdates = isCheckingUpdates,
                onCheckForUpdates = onCheckForUpdates,
                onBack = { subPage = SettingsSubPage.MAIN },
                modifier = modifier
            )
            return
        }
        SettingsSubPage.MAIN -> Unit
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DocoraColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        SettingsTopBar(
            title = stringResource(R.string.settings_title),
            subtitle = stringResource(R.string.settings_subtitle),
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SettingsGroupedCard {
                SettingsRow(
                    icon = Icons.Rounded.Palette,
                    title = stringResource(R.string.settings_appearance),
                    subtitle = stringResource(R.string.settings_appearance_subtitle),
                    onClick = { subPage = SettingsSubPage.APPEARANCE }
                )
                SettingsRow(
                    icon = Icons.Rounded.VerifiedUser,
                    title = stringResource(R.string.settings_permissions),
                    subtitle = stringResource(R.string.settings_permissions_subtitle),
                    onClick = { subPage = SettingsSubPage.PERMISSIONS }
                )
                SettingsRow(
                    icon = Icons.Rounded.Info,
                    title = stringResource(R.string.settings_about),
                    subtitle = stringResource(R.string.settings_about_subtitle),
                    onClick = { subPage = SettingsSubPage.ABOUT }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AppearanceScreen(
    themeState: ThemeState,
    onThemeChange: (AppTheme) -> Unit,
    onPureBlackChange: (Boolean) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onAccentColorChange: (Long) -> Unit,
    onLiquidGlassChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDarkTheme = when (themeState.theme) {
        AppTheme.DARK -> true
        AppTheme.LIGHT -> false
        AppTheme.SYSTEM -> isSystemInDarkTheme()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DocoraColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        SettingsTopBar(
            title = stringResource(R.string.settings_appearance),
            subtitle = null,
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SettingsGroupedCard {
                Text(
                    text = stringResource(R.string.settings_theme_section),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = DocoraColors.Primary,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                )

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(50),
                    color = DocoraColors.SurfaceTinted
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        AppTheme.entries.forEach { mode ->
                            val active = themeState.theme == mode
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(50))
                                    .clickable { onThemeChange(mode) },
                                shape = RoundedCornerShape(50),
                                color = if (active) DocoraColors.Primary else Color.Transparent
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = stringResource(mode.labelRes),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (active) DocoraColors.OnPrimary else DocoraColors.TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }

                val switchColors = SwitchDefaults.colors(
                    checkedThumbColor = DocoraColors.OnPrimary,
                    checkedTrackColor = DocoraColors.Primary,
                    checkedBorderColor = Color.Transparent,
                    uncheckedThumbColor = DocoraColors.TextSecondary,
                    uncheckedTrackColor = DocoraColors.SurfaceTinted,
                    uncheckedBorderColor = DocoraColors.Outline
                )

                AnimatedVisibility(visible = isDarkTheme) {
                    SettingsRow(
                        icon = Icons.Rounded.DarkMode,
                        title = stringResource(R.string.settings_pure_black),
                        subtitle = stringResource(R.string.settings_pure_black_subtitle),
                        trailing = {
                            Switch(
                                checked = themeState.pureBlack,
                                onCheckedChange = onPureBlackChange,
                                colors = switchColors
                            )
                        },
                        onClick = { onPureBlackChange(!themeState.pureBlack) }
                    )
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    SettingsRow(
                        icon = Icons.Rounded.Palette,
                        title = stringResource(R.string.settings_dynamic_color),
                        subtitle = stringResource(R.string.settings_dynamic_color_subtitle),
                        trailing = {
                            Switch(
                                checked = themeState.dynamicColor,
                                onCheckedChange = onDynamicColorChange,
                                colors = switchColors
                            )
                        },
                        onClick = { onDynamicColorChange(!themeState.dynamicColor) }
                    )
                }

                SettingsRow(
                    icon = Icons.Rounded.AutoAwesome,
                    title = stringResource(R.string.settings_liquid_glass),
                    subtitle = stringResource(R.string.settings_liquid_glass_subtitle),
                    trailing = {
                        Switch(
                            checked = themeState.liquidGlass,
                            onCheckedChange = onLiquidGlassChange,
                            colors = switchColors
                        )
                    },
                    onClick = { onLiquidGlassChange(!themeState.liquidGlass) }
                )

                AnimatedVisibility(
                    visible = !themeState.dynamicColor || Build.VERSION.SDK_INT < Build.VERSION_CODES.S
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.settings_accent_color),
                            style = MaterialTheme.typography.titleMedium,
                            color = DocoraColors.TextPrimary
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            DocoraAccentPresets.forEach { argb ->
                                val swatchColor = Color(argb)
                                val selected = themeState.accentColor == argb
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(swatchColor)
                                        .then(
                                            if (selected) {
                                                Modifier.border(2.5.dp, DocoraColors.TextPrimary, CircleShape)
                                            } else {
                                                Modifier
                                            }
                                        )
                                        .clickable { onAccentColorChange(argb) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = stringResource(R.string.settings_selected_accent),
                                            tint = if (swatchColor.luminance() > 0.6f) Color.Black else Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PermissionsScreen(
    hasStoragePermission: Boolean,
    canInstallUpdates: Boolean,
    onRequestStoragePermission: () -> Unit,
    onOpenInstallPermissionSettings: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DocoraColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        SettingsTopBar(
            title = stringResource(R.string.settings_permissions),
            subtitle = null,
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SettingsGroupedCard {
                SettingsPermissionRow(
                    icon = Icons.Rounded.Folder,
                    title = stringResource(R.string.settings_perm_storage_title),
                    subtitle = stringResource(R.string.settings_perm_storage_subtitle),
                    allowed = hasStoragePermission,
                    onClick = onRequestStoragePermission
                )
                SettingsPermissionRow(
                    icon = Icons.Rounded.SystemUpdate,
                    title = stringResource(R.string.settings_perm_install_title),
                    subtitle = stringResource(R.string.settings_perm_install_subtitle),
                    allowed = canInstallUpdates,
                    onClick = onOpenInstallPermissionSettings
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
        SettingsTopBar(
            title = stringResource(R.string.settings_about),
            subtitle = null,
            onBack = onBack
        )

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
                                contentDescription = stringResource(R.string.app_name),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(6.dp)
                                    .clip(RoundedCornerShape(16.dp))
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = stringResource(R.string.app_name),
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
                            text = stringResource(R.string.settings_version, currentVersion),
                            style = MaterialTheme.typography.labelMedium,
                            color = DocoraColors.PrimaryPressed,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = stringResource(R.string.settings_about_tagline),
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
                            Text(stringResource(R.string.update_checking), color = DocoraColors.OnPrimary)
                        } else {
                            Text(
                                text = stringResource(R.string.update_check_for_updates),
                                color = DocoraColors.OnPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.settings_check_updates_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = DocoraColors.TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
            Text(
                text = stringResource(R.string.settings_get_involved),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = DocoraColors.Primary,
                modifier = Modifier.padding(start = 8.dp, bottom = 8.dp)
            )

            SettingsGroupedCard {
                SettingsRow(
                    icon = ImageVector.vectorResource(R.drawable.ic_github),
                    title = stringResource(R.string.settings_source),
                    subtitle = stringResource(R.string.settings_source_subtitle),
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
                    title = stringResource(R.string.settings_contact),
                    subtitle = stringResource(R.string.settings_contact_subtitle),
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
                    title = stringResource(R.string.settings_support),
                    subtitle = stringResource(R.string.settings_support_subtitle),
                    onClick = { showSupportSheet = true }
                )
                SettingsRow(
                    icon = Icons.Rounded.Info,
                    title = stringResource(R.string.settings_license),
                    subtitle = stringResource(R.string.settings_license_subtitle),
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
                    text = stringResource(R.string.settings_made_with),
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
                    text = stringResource(R.string.settings_by_author),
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
                    text = stringResource(R.string.settings_support_docora),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = DocoraColors.TextPrimary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
                )
                SettingsGroupedCard {
                    SettingsRow(
                        icon = ImageVector.vectorResource(R.drawable.ic_upi),
                        title = stringResource(R.string.settings_upi_title),
                        subtitle = stringResource(R.string.settings_upi_subtitle),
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
                        title = stringResource(R.string.settings_paypal_title),
                        subtitle = stringResource(R.string.settings_paypal_subtitle),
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
                        title = stringResource(R.string.settings_kofi_title),
                        subtitle = stringResource(R.string.settings_kofi_subtitle),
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
private fun SettingsTopBar(
    title: String,
    subtitle: String?,
    onBack: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 8.dp, end = 20.dp, top = 12.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val backLabel = stringResource(R.string.action_back)
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .size(48.dp)
                .semantics { contentDescription = backLabel }
        ) {
            Icon(
                imageVector = DocoraIcons.ArrowBack,
                contentDescription = backLabel,
                tint = DocoraColors.TextPrimary
            )
        }
        Spacer(Modifier.width(4.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = DocoraColors.TextPrimary
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = DocoraColors.TextSecondary
                )
            }
        }
    }
}

@Composable
private fun SettingsGroupedCard(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = docoraGlassCardColor(DocoraColors.Surface),
        border = docoraGlassBorder(BorderStroke(1.dp, DocoraColors.Outline))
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
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    val content: @Composable () -> Unit = {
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
            if (trailing != null) {
                Spacer(Modifier.width(12.dp))
                trailing()
            }
        }
    }

    if (onClick != null) {
        Surface(onClick = onClick, color = Color.Transparent, content = content)
    } else {
        Surface(color = Color.Transparent, content = content)
    }
}

@Composable
private fun SettingsPermissionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    allowed: Boolean,
    onClick: () -> Unit
) {
    SettingsRow(
        icon = icon,
        title = title,
        subtitle = subtitle,
        trailing = {
            Surface(
                shape = RoundedCornerShape(50),
                color = if (allowed) DocoraColors.PrimaryContainer else DocoraColors.Primary
            ) {
                Text(
                    text = stringResource(if (allowed) R.string.settings_allowed else R.string.settings_allow),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (allowed) DocoraColors.PrimaryPressed else DocoraColors.OnPrimary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        },
        onClick = onClick
    )
}

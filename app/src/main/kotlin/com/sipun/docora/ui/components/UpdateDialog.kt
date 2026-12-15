package com.sipun.docora.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sipun.docora.R
import com.sipun.docora.data.AppReleaseInfo
import com.sipun.docora.model.formatFileSize
import com.sipun.docora.ui.theme.DocoraColors

@Composable
fun SettingsDialog(
    currentVersion: String,
    isChecking: Boolean,
    onCheckForUpdates: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DocoraColors.Surface,
        shape = RoundedCornerShape(26.dp),
        title = {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.titleLarge,
                color = DocoraColors.TextPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = DocoraColors.SurfaceTinted),
                    border = BorderStroke(1.dp, DocoraColors.Outline)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SystemUpdate,
                                contentDescription = null,
                                tint = DocoraColors.Primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.update_app_updates),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = DocoraColors.TextPrimary
                                )
                                Text(
                                    text = stringResource(R.string.update_current_version, currentVersion),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = DocoraColors.TextSecondary
                                )
                            }
                        }
                        Button(
                            onClick = onCheckForUpdates,
                            enabled = !isChecking,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DocoraColors.Primary,
                                contentColor = DocoraColors.OnPrimary
                            )
                        ) {
                            if (isChecking) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = DocoraColors.OnPrimary,
                                    strokeWidth = 2.dp
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(stringResource(R.string.update_checking), color = DocoraColors.OnPrimary)
                            } else {
                                Text(stringResource(R.string.update_check_for_updates), color = DocoraColors.OnPrimary)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_close), color = DocoraColors.Primary, fontWeight = FontWeight.SemiBold)
            }
        }
    )
}

@Composable
fun UpdateAvailableDialog(
    release: AppReleaseInfo,
    currentVersion: String,
    isDownloaded: Boolean,
    onDownloadOrOpen: () -> Unit,
    onInstall: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        containerColor = DocoraColors.Surface,
        icon = {
            Icon(
                imageVector = Icons.Rounded.SystemUpdate,
                contentDescription = null,
                tint = DocoraColors.Primary,
                modifier = Modifier.size(36.dp)
            )
        },
        title = {
            Text(
                text = stringResource(if (isDownloaded) R.string.update_ready else R.string.update_available),
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = DocoraColors.TextPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(R.string.update_version_ready_summary, release.versionName, currentVersion),
                    style = MaterialTheme.typography.bodyMedium,
                    color = DocoraColors.TextSecondary
                )
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = DocoraColors.SurfaceTinted),
                    border = BorderStroke(1.dp, DocoraColors.Outline)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        UpdateInfoRow(
                            icon = Icons.Rounded.NewReleases,
                            label = stringResource(R.string.update_label_version),
                            value = "v${release.versionName}"
                        )
                        UpdateInfoRow(
                            icon = Icons.Rounded.Inventory2,
                            label = stringResource(R.string.update_label_download_size),
                            value = if (release.apkSizeBytes > 0L) formatFileSize(release.apkSizeBytes) else "—"
                        )
                        release.releaseDate?.let { date ->
                            UpdateInfoRow(
                                icon = Icons.Rounded.CalendarToday,
                                label = stringResource(R.string.update_label_released),
                                value = date
                            )
                        }
                    }
                }
                if (release.notes.isNotBlank()) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = stringResource(R.string.update_whats_new),
                            style = MaterialTheme.typography.labelLarge,
                            color = DocoraColors.TextPrimary
                        )
                        Text(
                            text = release.notes,
                            style = MaterialTheme.typography.bodySmall,
                            color = DocoraColors.TextSecondary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 160.dp)
                                .verticalScroll(rememberScrollState())
                        )
                    }
                }
            }
        },
        confirmButton = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, DocoraColors.Outline),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Text(stringResource(R.string.update_later), color = DocoraColors.TextPrimary, maxLines = 1, softWrap = false)
                }
                Button(
                    onClick = if (isDownloaded) onInstall else onDownloadOrOpen,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DocoraColors.Primary,
                        contentColor = DocoraColors.OnPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Download,
                        contentDescription = null,
                        tint = DocoraColors.OnPrimary,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(
                            when {
                                isDownloaded -> R.string.update_install
                                release.apkUrl != null -> R.string.update_download
                                else -> R.string.action_open
                            }
                        ),
                        color = DocoraColors.OnPrimary,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    )
}

@Composable
fun DownloadProgressDialog(
    versionName: String,
    downloadedBytes: Long,
    totalBytes: Long,
    onCancel: () -> Unit
) {
    val progress = if (totalBytes > 0L) {
        (downloadedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    val percent = (progress * 100f).toInt().coerceIn(0, 100)

    AlertDialog(
        onDismissRequest = {},
        shape = RoundedCornerShape(28.dp),
        containerColor = DocoraColors.Surface,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Download,
                contentDescription = null,
                tint = DocoraColors.Primary,
                modifier = Modifier.size(34.dp)
            )
        },
        title = {
            Text(
                text = stringResource(R.string.update_downloading),
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = DocoraColors.TextPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(R.string.update_version_name, versionName),
                    style = MaterialTheme.typography.bodyMedium,
                    color = DocoraColors.TextSecondary
                )
                if (totalBytes > 0L) {
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                        color = DocoraColors.Primary,
                        trackColor = DocoraColors.PrimaryContainer
                    )
                } else {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                        color = DocoraColors.Primary,
                        trackColor = DocoraColors.PrimaryContainer
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val ratioText = if (totalBytes > 0L) {
                        "${formatFileSize(downloadedBytes)} / ${formatFileSize(totalBytes)}"
                    } else {
                        formatFileSize(downloadedBytes)
                    }
                    Text(
                        text = ratioText,
                        style = MaterialTheme.typography.bodySmall,
                        color = DocoraColors.TextSecondary
                    )
                    if (totalBytes > 0L) {
                        Text(
                            text = "$percent%",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = DocoraColors.TextPrimary
                        )
                    }
                }
            }
        },
        confirmButton = {
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, DocoraColors.Outline)
            ) {
                Text(stringResource(R.string.action_cancel), color = DocoraColors.TextPrimary)
            }
        }
    )
}

@Composable
fun UpToDateDialog(
    currentVersion: String,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        containerColor = DocoraColors.Surface,
        icon = {
            Icon(
                imageVector = Icons.Rounded.CheckCircleOutline,
                contentDescription = null,
                tint = DocoraColors.Primary,
                modifier = Modifier.size(36.dp)
            )
        },
        title = {
            Text(
                text = stringResource(R.string.update_up_to_date_title),
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = DocoraColors.TextPrimary
            )
        },
        text = {
            Text(
                text = stringResource(R.string.update_up_to_date_message, currentVersion),
                style = MaterialTheme.typography.bodyMedium,
                color = DocoraColors.TextSecondary
            )
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DocoraColors.Primary,
                    contentColor = DocoraColors.OnPrimary
                )
            ) {
                Text(stringResource(R.string.action_ok), color = DocoraColors.OnPrimary)
            }
        }
    )
}

@Composable
private fun UpdateInfoRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = DocoraColors.Primary,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = DocoraColors.TextSecondary,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = DocoraColors.TextPrimary
        )
    }
}

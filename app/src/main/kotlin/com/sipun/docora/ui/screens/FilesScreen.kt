package com.sipun.docora.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.HorizontalDivider
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sipun.docora.R
import com.sipun.docora.model.DeviceDocument
import com.sipun.docora.model.DocCategory
import com.sipun.docora.model.FileViewMode
import com.sipun.docora.model.SortOption
import com.sipun.docora.model.formatFileSize
import com.sipun.docora.model.formatModifiedDate
import com.sipun.docora.model.formatShortDate
import com.sipun.docora.ui.components.DocoraIcons
import com.sipun.docora.ui.components.DocoraTopBar
import com.sipun.docora.ui.components.FileTypeBadge
import com.sipun.docora.ui.theme.DocoraColors
import com.sipun.docora.ui.theme.LocalLiquidGlassEnabled
import com.sipun.docora.ui.theme.docoraGlassBorder
import com.sipun.docora.ui.theme.docoraGlassCardColor
import com.sipun.docora.ui.theme.docoraGlassSelectedColor
import com.sipun.docora.ui.theme.docoraMenuBorder
import com.sipun.docora.ui.theme.docoraMenuShape
import com.sipun.docora.ui.theme.docoraOverlayGlassColor

@Composable
fun FilesScreen(
    documents: List<DeviceDocument>,
    isScanning: Boolean,
    scanError: String?,
    hasStoragePermission: Boolean,
    hasFolderAccess: Boolean,
    sortOption: SortOption,
    filterCategory: DocCategory?,
    viewMode: FileViewMode,
    listState: LazyListState,
    gridState: LazyGridState,
    bottomInset: PaddingValues,
    onSortChange: (SortOption) -> Unit,
    onFilterChange: (DocCategory?) -> Unit,
    onViewModeChange: (FileViewMode) -> Unit,
    onRescan: () -> Unit,
    onRequestStoragePermission: () -> Unit,
    onAddFolder: () -> Unit,
    onOpenDocument: (DeviceDocument) -> Unit,
    onShareDocument: (DeviceDocument) -> Unit,
    onRenameDocument: (DeviceDocument, String) -> Unit,
    onDeleteDocument: (DeviceDocument) -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var detailsTarget by remember { mutableStateOf<DeviceDocument?>(null) }
    var renameTarget by remember { mutableStateOf<DeviceDocument?>(null) }
    var renameInput by remember { mutableStateOf("") }
    var deleteTarget by remember { mutableStateOf<DeviceDocument?>(null) }

    Column(modifier = modifier.fillMaxSize()) {
        DocoraTopBar(
            title = stringResource(R.string.tab_files),
            subtitle = stringResource(R.string.files_subtitle),
            onSettingsClick = onSettingsClick
        )

        FileLayoutToolbar(
            sortOption = sortOption,
            filterCategory = filterCategory,
            viewMode = viewMode,
            onSortChange = onSortChange,
            onFilterChange = onFilterChange,
            onViewModeChange = onViewModeChange
        )

        when {
            isScanning && documents.isEmpty() -> {
                FileLibraryState(
                    title = stringResource(R.string.files_scanning_title),
                    message = stringResource(R.string.files_scanning_message),
                    isLoading = true,
                    primaryLabel = null,
                    onPrimaryClick = null,
                    secondaryLabel = null,
                    onSecondaryClick = null
                )
            }
            scanError != null && documents.isEmpty() -> {
                FileLibraryState(
                    title = stringResource(R.string.files_scan_error_title),
                    message = scanError,
                    isLoading = false,
                    primaryLabel = stringResource(R.string.action_retry),
                    onPrimaryClick = onRescan,
                    secondaryLabel = stringResource(if (!hasStoragePermission) R.string.files_grant_permission else R.string.files_add_folder),
                    onSecondaryClick = if (!hasStoragePermission) onRequestStoragePermission else onAddFolder
                )
            }
            documents.isEmpty() -> {
                when {
                    filterCategory != null -> {
                        FileLibraryState(
                            title = stringResource(R.string.files_no_matching_title),
                            message = stringResource(R.string.files_no_matching_message, stringResource(filterCategory.filterLabelRes).lowercase()),
                            isLoading = false,
                            primaryLabel = stringResource(R.string.files_show_all),
                            onPrimaryClick = { onFilterChange(null) },
                            secondaryLabel = stringResource(R.string.files_rescan),
                            onSecondaryClick = onRescan
                        )
                    }
                    !hasStoragePermission && !hasFolderAccess -> {
                        FileLibraryState(
                            title = stringResource(R.string.files_allow_access_title),
                            message = stringResource(R.string.files_allow_access_message),
                            isLoading = false,
                            primaryLabel = stringResource(R.string.files_grant_permission),
                            onPrimaryClick = onRequestStoragePermission,
                            secondaryLabel = stringResource(R.string.files_add_folder),
                            onSecondaryClick = onAddFolder
                        )
                    }
                    else -> {
                        FileLibraryState(
                            title = stringResource(R.string.files_none_found_title),
                            message = stringResource(R.string.files_none_found_message),
                            isLoading = false,
                            primaryLabel = stringResource(R.string.files_rescan),
                            onPrimaryClick = onRescan,
                            secondaryLabel = stringResource(if (!hasStoragePermission) R.string.files_grant_permission else R.string.files_add_folder),
                            onSecondaryClick = if (!hasStoragePermission) onRequestStoragePermission else onAddFolder
                        )
                    }
                }
            }
            else -> {
                if (!hasStoragePermission) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = DocoraColors.SurfaceTinted,
                        border = BorderStroke(1.dp, DocoraColors.Outline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.files_banner_title),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = DocoraColors.TextPrimary
                                )
                                Text(
                                    text = stringResource(R.string.files_banner_subtitle),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = DocoraColors.TextSecondary
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Button(
                                onClick = onRequestStoragePermission,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DocoraColors.Primary,
                                    contentColor = DocoraColors.Surface
                                ),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text(stringResource(R.string.files_grant), fontSize = 12.sp)
                            }
                        }
                    }
                }

                val internalStorageLabel = stringResource(R.string.files_internal_storage)
                val folderGroups = remember(documents, internalStorageLabel) {
                    documents
                        .groupBy { it.sourceLabel.ifBlank { internalStorageLabel } }
                        .entries
                        .sortedBy { it.key.substringAfterLast('/').lowercase() }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val filesStr = pluralStringResource(R.plurals.files_count, documents.size, documents.size)
                    val countText = if (viewMode == FileViewMode.FOLDERS) {
                        val foldersStr = pluralStringResource(R.plurals.folders_count, folderGroups.size, folderGroups.size)
                        stringResource(R.string.files_count_folders, filesStr, foldersStr)
                    } else {
                        stringResource(R.string.files_count_found, filesStr)
                    }
                    Text(
                        text = countText,
                        style = MaterialTheme.typography.bodySmall,
                        color = DocoraColors.TextSecondary,
                        modifier = Modifier.weight(1f)
                    )
                    if (!hasStoragePermission) {
                        TextButton(
                            onClick = onAddFolder,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(stringResource(R.string.files_add_folder), fontSize = 12.sp, color = DocoraColors.Primary)
                        }
                    }
                    val rescanCd = stringResource(R.string.files_rescan_cd)
                    Surface(
                        onClick = onRescan,
                        shape = RoundedCornerShape(50),
                        color = docoraGlassCardColor(DocoraColors.SurfaceTinted),
                        border = docoraGlassBorder(BorderStroke(1.dp, DocoraColors.Outline)),
                        modifier = Modifier.semantics { contentDescription = rescanCd }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = DocoraIcons.Refresh,
                                contentDescription = null,
                                tint = DocoraColors.Primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = stringResource(R.string.files_rescan),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = DocoraColors.Primary
                            )
                        }
                    }
                }

                when (viewMode) {
                    FileViewMode.LIST -> FileList(
                        documents = documents,
                        listState = listState,
                        bottomInset = bottomInset,
                        onOpen = onOpenDocument,
                        onShare = onShareDocument,
                        onRename = { doc ->
                            renameTarget = doc
                            renameInput = doc.name
                        },
                        onDelete = { deleteTarget = it },
                        onDetails = { detailsTarget = it }
                    )
                    FileViewMode.GRID -> FileGrid(
                        documents = documents,
                        gridState = gridState,
                        bottomInset = bottomInset,
                        onOpen = onOpenDocument,
                        onShare = onShareDocument,
                        onRename = { doc ->
                            renameTarget = doc
                            renameInput = doc.name
                        },
                        onDelete = { deleteTarget = it },
                        onDetails = { detailsTarget = it }
                    )
                    FileViewMode.FOLDERS -> FolderFileList(
                        folderGroups = folderGroups,
                        bottomInset = bottomInset,
                        onOpen = onOpenDocument,
                        onShare = onShareDocument,
                        onRename = { doc ->
                            renameTarget = doc
                            renameInput = doc.name
                        },
                        onDelete = { deleteTarget = it },
                        onDetails = { detailsTarget = it }
                    )
                }
            }
        }
    }

    detailsTarget?.let { doc ->
        val glassOn = LocalLiquidGlassEnabled.current
        AlertDialog(
            onDismissRequest = { detailsTarget = null },
            containerColor = docoraOverlayGlassColor(DocoraColors.Surface),
            shape = RoundedCornerShape(26.dp),
            title = {
                Text(
                    stringResource(R.string.details_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = if (glassOn) Color.White else DocoraColors.TextPrimary
                )
            },
            text = {
                val primary = if (glassOn) Color.White else DocoraColors.TextPrimary
                val secondary = if (glassOn) Color.White.copy(alpha = 0.8f) else DocoraColors.TextSecondary
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(stringResource(R.string.details_name, doc.name), style = MaterialTheme.typography.bodyMedium, color = primary)
                    Text(stringResource(R.string.details_type, stringResource(doc.category.labelRes), doc.extension.uppercase()), style = MaterialTheme.typography.bodyMedium, color = secondary)
                    Text(stringResource(R.string.details_size, formatFileSize(doc.sizeBytes)), style = MaterialTheme.typography.bodyMedium, color = secondary)
                    Text(stringResource(R.string.details_modified, formatModifiedDate(doc.modifiedMillis)), style = MaterialTheme.typography.bodyMedium, color = secondary)
                    Text(stringResource(R.string.details_source, doc.sourceLabel), style = MaterialTheme.typography.bodyMedium, color = secondary)
                }
            },
            confirmButton = {
                TextButton(onClick = { detailsTarget = null }) { Text(stringResource(R.string.action_close)) }
            }
        )
    }

    renameTarget?.let { doc ->
        val glassOn = LocalLiquidGlassEnabled.current
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            containerColor = docoraOverlayGlassColor(DocoraColors.Surface),
            shape = RoundedCornerShape(26.dp),
            title = {
                Text(
                    stringResource(R.string.files_rename_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = if (glassOn) Color.White else DocoraColors.TextPrimary
                )
            },
            text = {
                OutlinedTextField(
                    value = renameInput,
                    onValueChange = { renameInput = it },
                    label = { Text(stringResource(R.string.files_file_name_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onRenameDocument(doc, renameInput)
                        renameTarget = null
                    },
                    enabled = renameInput.isNotBlank()
                ) { Text(stringResource(R.string.action_rename)) }
            },
            dismissButton = {
                TextButton(onClick = { renameTarget = null }) { Text(stringResource(R.string.action_cancel)) }
            }
        )
    }

    deleteTarget?.let { doc ->
        val glassOn = LocalLiquidGlassEnabled.current
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            containerColor = docoraOverlayGlassColor(DocoraColors.Surface),
            shape = RoundedCornerShape(26.dp),
            title = {
                Text(
                    stringResource(R.string.files_delete_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = if (glassOn) Color.White else DocoraColors.TextPrimary
                )
            },
            text = {
                Text(
                    stringResource(R.string.files_delete_message, doc.name),
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (glassOn) Color.White.copy(alpha = 0.85f) else DocoraColors.TextPrimary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteDocument(doc)
                        deleteTarget = null
                    }
                ) { Text(stringResource(R.string.action_delete), color = DocoraColors.Error) }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text(stringResource(R.string.action_cancel)) }
            }
        )
    }
}

@Composable
private fun FileLayoutToolbar(
    sortOption: SortOption,
    filterCategory: DocCategory?,
    viewMode: FileViewMode,
    onSortChange: (SortOption) -> Unit,
    onFilterChange: (DocCategory?) -> Unit,
    onViewModeChange: (FileViewMode) -> Unit
) {
    var sortExpanded by remember { mutableStateOf(false) }
    var filterExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box {
            SortMenuChip(
                label = stringResource(R.string.files_sort),
                icon = DocoraIcons.Sort,
                active = sortOption != SortOption.DATE_NEWEST,
                onClick = { sortExpanded = true }
            )
            DropdownMenu(
                expanded = sortExpanded,
                onDismissRequest = { sortExpanded = false },
                shape = docoraMenuShape(),
                containerColor = docoraOverlayGlassColor(DocoraColors.Surface),
                border = docoraMenuBorder()
            ) {
                SortOption.entries.forEach { option ->
                    val active = option == sortOption
                    val glassOn = LocalLiquidGlassEnabled.current
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = stringResource(option.labelRes),
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                color = when {
                                    glassOn -> Color.White
                                    active -> DocoraColors.Primary
                                    else -> DocoraColors.TextPrimary
                                }
                            )
                        },
                        trailingIcon = if (active) {
                            {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = if (glassOn) Color.White else DocoraColors.Primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        } else null,
                        modifier = if (active && glassOn) {
                            Modifier
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(DocoraColors.Primary)
                        } else Modifier,
                        onClick = {
                            onSortChange(option)
                            sortExpanded = false
                        }
                    )
                }
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            SortMenuChip(
                label = filterCategory?.let { stringResource(it.filterLabelRes) } ?: stringResource(R.string.files_filter),
                icon = DocoraIcons.Filter,
                active = filterCategory != null,
                onClick = { filterExpanded = true }
            )
            DropdownMenu(
                expanded = filterExpanded,
                onDismissRequest = { filterExpanded = false },
                shape = docoraMenuShape(),
                containerColor = docoraOverlayGlassColor(DocoraColors.Surface),
                border = docoraMenuBorder()
            ) {
                val glassOn = LocalLiquidGlassEnabled.current
                val allActive = filterCategory == null
                DropdownMenuItem(
                    text = {
                        Text(
                            text = stringResource(R.string.files_all_supported),
                            fontWeight = if (allActive) FontWeight.SemiBold else FontWeight.Normal,
                            color = when {
                                glassOn -> Color.White
                                allActive -> DocoraColors.Primary
                                else -> DocoraColors.TextPrimary
                            }
                        )
                    },
                    trailingIcon = if (allActive) {
                        {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = if (glassOn) Color.White else DocoraColors.Primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    } else null,
                    modifier = if (allActive && glassOn) {
                        Modifier
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(DocoraColors.Primary)
                    } else Modifier,
                    onClick = {
                        onFilterChange(null)
                        filterExpanded = false
                    }
                )
                DocCategory.entries.forEach { category ->
                    val active = filterCategory == category
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = stringResource(category.filterLabelRes),
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                color = when {
                                    glassOn -> Color.White
                                    active -> DocoraColors.Primary
                                    else -> DocoraColors.TextPrimary
                                }
                            )
                        },
                        trailingIcon = if (active) {
                            {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = if (glassOn) Color.White else DocoraColors.Primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        } else null,
                        modifier = if (active && glassOn) {
                            Modifier
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(DocoraColors.Primary)
                        } else Modifier,
                        onClick = {
                            onFilterChange(category)
                            filterExpanded = false
                        }
                    )
                }
            }
        }

        FileViewToggle(
            viewMode = viewMode,
            onViewModeChange = onViewModeChange
        )
    }
}

@Composable
private fun SortMenuChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    active: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (active) docoraGlassSelectedColor() else docoraGlassCardColor(DocoraColors.Surface),
        border = docoraGlassBorder(BorderStroke(1.dp, DocoraColors.Outline)),
        modifier = Modifier.heightIn(min = 48.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (active) DocoraColors.PrimaryPressed else DocoraColors.TextPrimary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (active) DocoraColors.PrimaryPressed else DocoraColors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Icon(
                imageVector = DocoraIcons.ChevronDown,
                contentDescription = null,
                tint = DocoraColors.TextSecondary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun FileViewToggle(
    viewMode: FileViewMode,
    onViewModeChange: (FileViewMode) -> Unit
) {
    val options = listOf(
        Triple(FileViewMode.LIST, DocoraIcons.ListView, stringResource(R.string.files_view_list)),
        Triple(FileViewMode.GRID, DocoraIcons.GridView, stringResource(R.string.files_view_grid)),
        Triple(FileViewMode.FOLDERS, DocoraIcons.Folder, stringResource(R.string.files_view_folders))
    )
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = docoraGlassCardColor(DocoraColors.Surface),
        border = docoraGlassBorder(BorderStroke(1.dp, DocoraColors.Outline))
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            options.forEachIndexed { index, (mode, icon, label) ->
                if (index > 0) Spacer(Modifier.width(2.dp))
                val selected = viewMode == mode
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (selected) docoraGlassSelectedColor()
                            else Color.Transparent
                        )
                        .clickable { onViewModeChange(mode) }
                        .semantics { contentDescription = label },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = if (selected) DocoraColors.PrimaryPressed else DocoraColors.TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FolderFileList(
    folderGroups: List<Map.Entry<String, List<DeviceDocument>>>,
    bottomInset: PaddingValues,
    onOpen: (DeviceDocument) -> Unit,
    onShare: (DeviceDocument) -> Unit,
    onRename: (DeviceDocument) -> Unit,
    onDelete: (DeviceDocument) -> Unit,
    onDetails: (DeviceDocument) -> Unit
) {
    var expandedFolders by remember { mutableStateOf(emptySet<String>()) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 4.dp,
            bottom = bottomInset.calculateBottomPadding() + 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        folderGroups.forEach { (folderPath, folderDocs) ->
            val isExpanded = folderPath in expandedFolders
            val folderTitle = folderPath.substringAfterLast('/')
            val hasParentPath = '/' in folderPath

            item(key = "folder::$folderPath") {
                Surface(
                    onClick = {
                        expandedFolders = if (isExpanded) {
                            expandedFolders - folderPath
                        } else {
                            expandedFolders + folderPath
                        }
                    },
                    shape = RoundedCornerShape(18.dp),
                    color = if (isExpanded) DocoraColors.SurfaceTinted else DocoraColors.Surface,
                    border = BorderStroke(1.dp, DocoraColors.Outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(DocoraColors.PrimaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = DocoraIcons.Folder,
                                contentDescription = null,
                                tint = DocoraColors.PrimaryPressed,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = folderTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = DocoraColors.TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val subtitle = if (hasParentPath) {
                                "${folderDocs.size} ${if (folderDocs.size == 1) "file" else "files"} · $folderPath"
                            } else {
                                "${folderDocs.size} ${if (folderDocs.size == 1) "file" else "files"}"
                            }
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = DocoraColors.TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            imageVector = DocoraIcons.ChevronDown,
                            contentDescription = stringResource(if (isExpanded) R.string.files_collapse_folder else R.string.files_expand_folder),
                            tint = DocoraColors.TextSecondary,
                            modifier = Modifier
                                .size(20.dp)
                                .rotate(if (isExpanded) 180f else 0f)
                        )
                    }
                }
            }

            if (isExpanded) {
                items(folderDocs, key = { "$folderPath::${it.id}" }) { doc ->
                    FileListRow(
                        doc = doc,
                        onOpen = { onOpen(doc) },
                        onShare = { onShare(doc) },
                        onRename = { onRename(doc) },
                        onDelete = { onDelete(doc) },
                        onDetails = { onDetails(doc) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FileList(
    documents: List<DeviceDocument>,
    listState: LazyListState,
    bottomInset: PaddingValues,
    onOpen: (DeviceDocument) -> Unit,
    onShare: (DeviceDocument) -> Unit,
    onRename: (DeviceDocument) -> Unit,
    onDelete: (DeviceDocument) -> Unit,
    onDetails: (DeviceDocument) -> Unit
) {
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 4.dp,
            bottom = bottomInset.calculateBottomPadding() + 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(documents, key = { it.id }) { doc ->
            FileListRow(
                doc = doc,
                onOpen = { onOpen(doc) },
                onShare = { onShare(doc) },
                onRename = { onRename(doc) },
                onDelete = { onDelete(doc) },
                onDetails = { onDetails(doc) }
            )
        }
    }
}

@Composable
private fun FileListRow(
    doc: DeviceDocument,
    onOpen: () -> Unit,
    onShare: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
    onDetails: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Surface(
        onClick = onOpen,
        shape = RoundedCornerShape(20.dp),
        color = DocoraColors.Surface,
        tonalElevation = 1.dp,
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 72.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FileTypeBadge(category = doc.category, size = 44.dp)
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = doc.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = DocoraColors.TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${formatFileSize(doc.sizeBytes)} · ${formatModifiedDate(doc.modifiedMillis)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = DocoraColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box {
                val moreActionsFor = stringResource(R.string.action_more_actions_for, doc.name)
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier
                        .size(48.dp)
                        .semantics { contentDescription = moreActionsFor }
                ) {
                    Icon(
                        imageVector = DocoraIcons.MoreVert,
                        contentDescription = stringResource(R.string.action_more_actions),
                        tint = DocoraColors.TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                DocumentOverflowMenu(
                    expanded = menuExpanded,
                    canModify = doc.canModify,
                    onDismiss = { menuExpanded = false },
                    onOpen = onOpen,
                    onShare = onShare,
                    onRename = onRename,
                    onDelete = onDelete,
                    onDetails = onDetails
                )
            }
        }
    }
}

@Composable
private fun FileGrid(
    documents: List<DeviceDocument>,
    gridState: LazyGridState,
    bottomInset: PaddingValues,
    onOpen: (DeviceDocument) -> Unit,
    onShare: (DeviceDocument) -> Unit,
    onRename: (DeviceDocument) -> Unit,
    onDelete: (DeviceDocument) -> Unit,
    onDetails: (DeviceDocument) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        state = gridState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 4.dp,
            bottom = bottomInset.calculateBottomPadding() + 16.dp
        ),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(documents, key = { it.id }) { doc ->
            FileGridCard(
                doc = doc,
                onOpen = { onOpen(doc) },
                onShare = { onShare(doc) },
                onRename = { onRename(doc) },
                onDelete = { onDelete(doc) },
                onDetails = { onDetails(doc) }
            )
        }
    }
}

@Composable
private fun FileGridCard(
    doc: DeviceDocument,
    onOpen: () -> Unit,
    onShare: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
    onDetails: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Surface(
        onClick = onOpen,
        shape = RoundedCornerShape(20.dp),
        color = DocoraColors.Surface,
        tonalElevation = 1.dp,
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                FileTypeBadge(category = doc.category, size = 44.dp)
                Box {
                    val moreActionsFor = stringResource(R.string.action_more_actions_for, doc.name)
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier
                            .size(40.dp)
                            .semantics { contentDescription = moreActionsFor }
                    ) {
                        Icon(
                            imageVector = DocoraIcons.MoreVert,
                            contentDescription = stringResource(R.string.action_more_actions),
                            tint = DocoraColors.TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    DocumentOverflowMenu(
                        expanded = menuExpanded,
                        canModify = doc.canModify,
                        onDismiss = { menuExpanded = false },
                        onOpen = onOpen,
                        onShare = onShare,
                        onRename = onRename,
                        onDelete = onDelete,
                        onDetails = onDetails
                    )
                }
            }
            Column {
                Text(
                    text = doc.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = DocoraColors.TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${formatFileSize(doc.sizeBytes)} · ${formatShortDate(doc.modifiedMillis)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = DocoraColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun DocumentOverflowMenu(
    expanded: Boolean,
    canModify: Boolean,
    onDismiss: () -> Unit,
    onOpen: () -> Unit,
    onShare: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
    onDetails: () -> Unit
) {
    val glassOn = LocalLiquidGlassEnabled.current
    val itemColor = if (glassOn) Color.White else DocoraColors.TextPrimary
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        shape = docoraMenuShape(),
        containerColor = docoraOverlayGlassColor(DocoraColors.Surface),
        border = docoraMenuBorder()
    ) {
        DropdownMenuItem(
            text = { Text(stringResource(R.string.action_open), color = itemColor) },
            leadingIcon = {
                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = itemColor, modifier = Modifier.size(18.dp))
            },
            onClick = {
                onDismiss()
                onOpen()
            }
        )
        DropdownMenuItem(
            text = { Text(stringResource(R.string.action_share), color = itemColor) },
            leadingIcon = {
                Icon(Icons.Rounded.Share, contentDescription = null, tint = itemColor, modifier = Modifier.size(18.dp))
            },
            onClick = {
                onDismiss()
                onShare()
            }
        )
        if (canModify) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.action_rename), color = itemColor) },
                leadingIcon = {
                    Icon(Icons.Rounded.Edit, contentDescription = null, tint = itemColor, modifier = Modifier.size(18.dp))
                },
                onClick = {
                    onDismiss()
                    onRename()
                }
            )
        }
        DropdownMenuItem(
            text = { Text(stringResource(R.string.action_details), color = itemColor) },
            leadingIcon = {
                Icon(Icons.Rounded.Info, contentDescription = null, tint = itemColor, modifier = Modifier.size(18.dp))
            },
            onClick = {
                onDismiss()
                onDetails()
            }
        )
        if (canModify) {
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                color = if (glassOn) Color.White.copy(alpha = 0.14f) else DocoraColors.Outline
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.action_delete), color = DocoraColors.Error) },
                leadingIcon = {
                    Icon(Icons.Rounded.Delete, contentDescription = null, tint = DocoraColors.Error, modifier = Modifier.size(18.dp))
                },
                onClick = {
                    onDismiss()
                    onDelete()
                }
            )
        }
    }
}

@Composable
private fun FileLibraryState(
    title: String,
    message: String,
    isLoading: Boolean,
    primaryLabel: String?,
    onPrimaryClick: (() -> Unit)?,
    secondaryLabel: String?,
    onSecondaryClick: (() -> Unit)?
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp)
            .padding(bottom = 96.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (isLoading) {
            CircularProgressIndicator(color = DocoraColors.Primary)
            Spacer(Modifier.height(16.dp))
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = DocoraColors.TextPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = DocoraColors.TextSecondary,
            textAlign = TextAlign.Center
        )
        if (primaryLabel != null && onPrimaryClick != null) {
            Spacer(Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = onPrimaryClick,
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DocoraColors.Primary),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(primaryLabel, color = DocoraColors.OnPrimary)
                }
                if (secondaryLabel != null && onSecondaryClick != null) {
                    OutlinedButton(
                        onClick = onSecondaryClick,
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(secondaryLabel, color = DocoraColors.Primary)
                    }
                }
            }
        }
    }
}

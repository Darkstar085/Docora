package com.sipun.docora.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
            title = "Files",
            subtitle = "Documents on your device",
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
                    title = "Scanning documents…",
                    message = "Looking through device storage for supported files.",
                    isLoading = true,
                    primaryLabel = null,
                    onPrimaryClick = null,
                    secondaryLabel = null,
                    onSecondaryClick = null
                )
            }
            scanError != null && documents.isEmpty() -> {
                FileLibraryState(
                    title = "Unable to scan documents",
                    message = scanError,
                    isLoading = false,
                    primaryLabel = "Retry",
                    onPrimaryClick = onRescan,
                    secondaryLabel = if (!hasStoragePermission) "Grant permission" else "Add folder",
                    onSecondaryClick = if (!hasStoragePermission) onRequestStoragePermission else onAddFolder
                )
            }
            documents.isEmpty() -> {
                when {
                    filterCategory != null -> {
                        FileLibraryState(
                            title = "No matching files",
                            message = "No ${filterCategory.filterLabel.lowercase()} found on your device.",
                            isLoading = false,
                            primaryLabel = "Show all files",
                            onPrimaryClick = { onFilterChange(null) },
                            secondaryLabel = "Rescan",
                            onSecondaryClick = onRescan
                        )
                    }
                    !hasStoragePermission && !hasFolderAccess -> {
                        FileLibraryState(
                            title = "Allow all files access",
                            message = "Grant storage permission so Docora can scan and list all documents on your device directly.",
                            isLoading = false,
                            primaryLabel = "Grant permission",
                            onPrimaryClick = onRequestStoragePermission,
                            secondaryLabel = "Add folder",
                            onSecondaryClick = onAddFolder
                        )
                    }
                    else -> {
                        FileLibraryState(
                            title = "No documents found",
                            message = "No supported documents were found in your accessible storage.",
                            isLoading = false,
                            primaryLabel = "Rescan",
                            onPrimaryClick = onRescan,
                            secondaryLabel = if (!hasStoragePermission) "Grant permission" else "Add folder",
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
                                    text = "Allow all-files access",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = DocoraColors.TextPrimary
                                )
                                Text(
                                    text = "Scan all device folders directly without picking folders.",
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
                                Text("Grant", fontSize = 12.sp)
                            }
                        }
                    }
                }

                val folderGroups = remember(documents) {
                    documents
                        .groupBy { it.sourceLabel.ifBlank { "Internal storage" } }
                        .entries
                        .sortedBy { it.key.substringAfterLast('/').lowercase() }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val countText = if (viewMode == FileViewMode.FOLDERS) {
                        "${documents.size} ${if (documents.size == 1) "file" else "files"} · ${folderGroups.size} ${if (folderGroups.size == 1) "folder" else "folders"}"
                    } else {
                        "${documents.size} ${if (documents.size == 1) "file" else "files"} found"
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
                            Text("Add folder", fontSize = 12.sp, color = DocoraColors.Primary)
                        }
                    }
                    IconButton(
                        onClick = onRescan,
                        modifier = Modifier
                            .size(40.dp)
                            .semantics { contentDescription = "Rescan files" }
                    ) {
                        Icon(
                            imageVector = DocoraIcons.Refresh,
                            contentDescription = "Rescan files",
                            tint = DocoraColors.Primary,
                            modifier = Modifier.size(18.dp)
                        )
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
        AlertDialog(
            onDismissRequest = { detailsTarget = null },
            containerColor = DocoraColors.Surface,
            shape = RoundedCornerShape(22.dp),
            title = { Text("Document details", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Name: ${doc.name}", style = MaterialTheme.typography.bodyMedium, color = DocoraColors.TextPrimary)
                    Text("Type: ${doc.category.label} (.${doc.extension.uppercase()})", style = MaterialTheme.typography.bodyMedium)
                    Text("Size: ${formatFileSize(doc.sizeBytes)}", style = MaterialTheme.typography.bodyMedium)
                    Text("Modified: ${formatModifiedDate(doc.modifiedMillis)}", style = MaterialTheme.typography.bodyMedium)
                    Text("Source: ${doc.sourceLabel}", style = MaterialTheme.typography.bodyMedium)
                }
            },
            confirmButton = {
                TextButton(onClick = { detailsTarget = null }) { Text("Close") }
            }
        )
    }

    renameTarget?.let { doc ->
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            containerColor = DocoraColors.Surface,
            shape = RoundedCornerShape(22.dp),
            title = { Text("Rename document", style = MaterialTheme.typography.titleLarge) },
            text = {
                OutlinedTextField(
                    value = renameInput,
                    onValueChange = { renameInput = it },
                    label = { Text("File name") },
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
                ) { Text("Rename") }
            },
            dismissButton = {
                TextButton(onClick = { renameTarget = null }) { Text("Cancel") }
            }
        )
    }

    deleteTarget?.let { doc ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            containerColor = DocoraColors.Surface,
            shape = RoundedCornerShape(22.dp),
            title = { Text("Delete document?", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    "\"${doc.name}\" will be permanently removed from your device.",
                    style = MaterialTheme.typography.bodyLarge
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteDocument(doc)
                        deleteTarget = null
                    }
                ) { Text("Delete", color = DocoraColors.Error) }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text("Cancel") }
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
                label = "Sort",
                icon = DocoraIcons.Sort,
                active = sortOption != SortOption.DATE_NEWEST,
                onClick = { sortExpanded = true }
            )
            DropdownMenu(
                expanded = sortExpanded,
                onDismissRequest = { sortExpanded = false },
                containerColor = DocoraColors.Surface
            ) {
                SortOption.entries.forEach { option ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = option.label,
                                fontWeight = if (option == sortOption) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (option == sortOption) DocoraColors.Primary else DocoraColors.TextPrimary
                            )
                        },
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
                label = filterCategory?.filterLabel ?: "Filter",
                icon = DocoraIcons.Filter,
                active = filterCategory != null,
                onClick = { filterExpanded = true }
            )
            DropdownMenu(
                expanded = filterExpanded,
                onDismissRequest = { filterExpanded = false },
                containerColor = DocoraColors.Surface
            ) {
                DropdownMenuItem(
                    text = {
                        Text(
                            text = "All supported files",
                            fontWeight = if (filterCategory == null) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (filterCategory == null) DocoraColors.Primary else DocoraColors.TextPrimary
                        )
                    },
                    onClick = {
                        onFilterChange(null)
                        filterExpanded = false
                    }
                )
                DocCategory.entries.forEach { category ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = category.filterLabel,
                                fontWeight = if (filterCategory == category) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (filterCategory == category) DocoraColors.Primary else DocoraColors.TextPrimary
                            )
                        },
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
        color = if (active) DocoraColors.PrimaryContainer else DocoraColors.Surface,
        border = BorderStroke(1.dp, DocoraColors.Outline),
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
        Triple(FileViewMode.LIST, DocoraIcons.ListView, "List view"),
        Triple(FileViewMode.GRID, DocoraIcons.GridView, "Grid view"),
        Triple(FileViewMode.FOLDERS, DocoraIcons.Folder, "Folder view")
    )
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = DocoraColors.Surface,
        border = BorderStroke(1.dp, DocoraColors.Outline)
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
                            if (selected) DocoraColors.PrimaryContainer
                            else DocoraColors.Surface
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
                            contentDescription = if (isExpanded) "Collapse folder" else "Expand folder",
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
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier
                        .size(48.dp)
                        .semantics { contentDescription = "More actions for ${doc.name}" }
                ) {
                    Icon(
                        imageVector = DocoraIcons.MoreVert,
                        contentDescription = "More actions",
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
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier
                            .size(40.dp)
                            .semantics { contentDescription = "More actions for ${doc.name}" }
                    ) {
                        Icon(
                            imageVector = DocoraIcons.MoreVert,
                            contentDescription = "More actions",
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
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        containerColor = DocoraColors.Surface
    ) {
        DropdownMenuItem(
            text = { Text("Open") },
            onClick = {
                onDismiss()
                onOpen()
            }
        )
        DropdownMenuItem(
            text = { Text("Share") },
            onClick = {
                onDismiss()
                onShare()
            }
        )
        if (canModify) {
            DropdownMenuItem(
                text = { Text("Rename") },
                onClick = {
                    onDismiss()
                    onRename()
                }
            )
            DropdownMenuItem(
                text = { Text("Delete", color = DocoraColors.Error) },
                onClick = {
                    onDismiss()
                    onDelete()
                }
            )
        }
        DropdownMenuItem(
            text = { Text("Details") },
            onClick = {
                onDismiss()
                onDetails()
            }
        )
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

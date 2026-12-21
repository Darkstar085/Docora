package com.sipun.docora.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sipun.docora.R
import com.sipun.docora.model.DocCategory
import com.sipun.docora.model.RecentDocument
import com.sipun.docora.model.RecentGroup
import com.sipun.docora.model.formatFileSize
import com.sipun.docora.model.formatModifiedDate
import com.sipun.docora.model.formatRecentTime
import com.sipun.docora.model.recentGroupFor
import com.sipun.docora.ui.components.DocoraIcons
import com.sipun.docora.ui.components.DocoraTopBar
import com.sipun.docora.ui.components.FileTypeBadge
import com.sipun.docora.ui.theme.DocoraColors
import com.sipun.docora.ui.theme.docoraGlassBorder
import com.sipun.docora.ui.theme.docoraGlassCardColor

@Composable
fun RecentScreen(
    recentDocuments: List<RecentDocument>,
    selectedCategory: DocCategory?,
    listState: LazyListState,
    bottomInset: PaddingValues,
    onSelectCategory: (DocCategory?) -> Unit,
    onOpenRecent: (RecentDocument) -> Unit,
    onRemoveRecent: (RecentDocument) -> Unit,
    onOpenPicker: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var detailsTarget by remember { mutableStateOf<RecentDocument?>(null) }

    val filtered = remember(recentDocuments, selectedCategory) {
        if (selectedCategory == null) recentDocuments
        else recentDocuments.filter { it.category == selectedCategory }
    }

    val grouped = remember(filtered) {
        val now = System.currentTimeMillis()
        RecentGroup.entries.mapNotNull { group ->
            val items = filtered.filter { recentGroupFor(it.lastOpenedMillis, now) == group }
            if (items.isEmpty()) null else group to items
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        DocoraTopBar(
            title = stringResource(R.string.tab_recent),
            subtitle = stringResource(R.string.recent_subtitle),
            onSettingsClick = onSettingsClick
        )

        RecentTypeFilters(
            selectedCategory = selectedCategory,
            onSelectCategory = onSelectCategory
        )

        if (filtered.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 32.dp)
                    .padding(bottom = 96.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = if (selectedCategory == null) {
                        stringResource(R.string.recent_empty_title)
                    } else {
                        stringResource(R.string.recent_empty_filtered_title, stringResource(selectedCategory.labelRes).lowercase())
                    },
                    style = MaterialTheme.typography.titleLarge,
                    color = DocoraColors.TextPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(
                        if (selectedCategory == null) {
                            R.string.recent_empty_subtitle
                        } else {
                            R.string.recent_empty_filtered_subtitle
                        }
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = DocoraColors.TextSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = if (selectedCategory == null) onOpenPicker else {
                        { onSelectCategory(null) }
                    },
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DocoraColors.Primary),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    if (selectedCategory == null) {
                        Icon(
                            imageVector = DocoraIcons.Folder,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.recent_open_document), color = DocoraColors.OnPrimary)
                    } else {
                        Text(stringResource(R.string.recent_show_all), color = DocoraColors.OnPrimary)
                    }
                }
            }
        } else {
            RecentFileGroups(
                groups = grouped,
                listState = listState,
                bottomInset = bottomInset,
                onOpen = onOpenRecent,
                onRemove = onRemoveRecent,
                onDetails = { detailsTarget = it }
            )
        }
    }

    detailsTarget?.let { doc ->
        AlertDialog(
            onDismissRequest = { detailsTarget = null },
            containerColor = DocoraColors.Surface,
            shape = RoundedCornerShape(22.dp),
            title = { Text(stringResource(R.string.details_title), style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(stringResource(R.string.details_name, doc.name), style = MaterialTheme.typography.bodyMedium, color = DocoraColors.TextPrimary)
                    Text(stringResource(R.string.details_type, stringResource(doc.category.labelRes), doc.extension.uppercase()), style = MaterialTheme.typography.bodyMedium)
                    Text(stringResource(R.string.details_size, formatFileSize(doc.sizeBytes)), style = MaterialTheme.typography.bodyMedium)
                    Text(stringResource(R.string.details_last_opened, formatModifiedDate(doc.lastOpenedMillis)), style = MaterialTheme.typography.bodyMedium)
                }
            },
            confirmButton = {
                TextButton(onClick = { detailsTarget = null }) { Text(stringResource(R.string.action_close)) }
            }
        )
    }
}

@Composable
private fun RecentTypeFilters(
    selectedCategory: DocCategory?,
    onSelectCategory: (DocCategory?) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RecentFilterChip(
            label = stringResource(R.string.recent_filter_all),
            category = null,
            selected = selectedCategory == null,
            onClick = { onSelectCategory(null) }
        )
        DocCategory.entries.forEach { category ->
            RecentFilterChip(
                label = stringResource(category.labelRes),
                category = category,
                selected = selectedCategory == category,
                onClick = { onSelectCategory(category) }
            )
        }
    }
}

@Composable
private fun RecentFilterChip(
    label: String,
    category: DocCategory?,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = if (selected) DocoraColors.Primary else docoraGlassCardColor(DocoraColors.Surface),
        border = if (selected) null else docoraGlassBorder(BorderStroke(1.dp, DocoraColors.Outline)),
        modifier = Modifier.heightIn(min = 48.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (category != null) {
                FileTypeBadge(category = category, size = 20.dp)
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (selected) DocoraColors.OnPrimary else DocoraColors.TextPrimary
            )
        }
    }
}

@Composable
private fun RecentFileGroups(
    groups: List<Pair<RecentGroup, List<RecentDocument>>>,
    listState: LazyListState,
    bottomInset: PaddingValues,
    onOpen: (RecentDocument) -> Unit,
    onRemove: (RecentDocument) -> Unit,
    onDetails: (RecentDocument) -> Unit
) {
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 6.dp,
            bottom = bottomInset.calculateBottomPadding() + 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        groups.forEach { (group, docs) ->
            item(key = "header_${group.name}") {
                Text(
                    text = stringResource(group.titleRes),
                    style = MaterialTheme.typography.titleMedium,
                    color = DocoraColors.TextPrimary,
                    modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
                )
            }
            items(docs, key = { "${group.name}_${it.uriString}" }) { doc ->
                RecentDocumentRow(
                    doc = doc,
                    group = group,
                    onOpen = { onOpen(doc) },
                    onRemove = { onRemove(doc) },
                    onDetails = { onDetails(doc) }
                )
            }
        }
    }
}

@Composable
private fun RecentDocumentRow(
    doc: RecentDocument,
    group: RecentGroup,
    onOpen: () -> Unit,
    onRemove: () -> Unit,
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
                    text = "${formatFileSize(doc.sizeBytes)} · ${formatRecentTime(doc.lastOpenedMillis, group)}",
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
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    containerColor = DocoraColors.Surface
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.action_open)) },
                        onClick = {
                            menuExpanded = false
                            onOpen()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.action_details)) },
                        onClick = {
                            menuExpanded = false
                            onDetails()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.recent_remove), color = DocoraColors.Error) },
                        onClick = {
                            menuExpanded = false
                            onRemove()
                        }
                    )
                }
            }
        }
    }
}

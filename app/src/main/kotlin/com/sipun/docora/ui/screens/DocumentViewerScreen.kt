package com.sipun.docora.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sipun.docora.model.OpenDocument
import com.sipun.docora.model.PresentationSlide
import com.sipun.docora.model.SheetCell
import com.sipun.docora.ui.components.DocoraIcons
import com.sipun.docora.ui.theme.DocoraColors

@Composable
fun DocumentViewerScreen(
    document: OpenDocument,
    page: Int,
    bitmap: Bitmap?,
    cells: List<SheetCell>,
    slides: List<PresentationSlide>,
    busy: Boolean,
    status: String,
    editingCell: SheetCell?,
    editCellValue: String,
    showWordEditor: Boolean,
    wordText: String,
    cellReference: (Int, Int) -> String,
    onBack: () -> Unit,
    onPreviousPage: () -> Unit,
    onNextPage: () -> Unit,
    onOpenWordEditor: () -> Unit,
    onDismissWordEditor: () -> Unit,
    onWordTextChange: (String) -> Unit,
    onInsertWordText: () -> Unit,
    onSelectCell: (SheetCell) -> Unit,
    onDismissCellEditor: () -> Unit,
    onEditCellValueChange: (String) -> Unit,
    onApplyCellEdit: () -> Unit,
    onSaveCopy: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(48.dp)
                    .semantics { contentDescription = "Close document" }
            ) {
                Icon(
                    imageVector = DocoraIcons.ArrowBack,
                    contentDescription = "Back",
                    tint = DocoraColors.TextPrimary
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = document.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = DocoraColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = when (document.format) {
                        "pdf" -> "PDF · ${document.pages} pages"
                        "word" -> "Word · ${document.pages} pages"
                        "presentation" -> "PowerPoint · ${document.pages} slides"
                        else -> "Spreadsheet"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = DocoraColors.TextSecondary
                )
            }
        }

        if (document.format == "pdf" || document.format == "word") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(onClick = onPreviousPage, enabled = page > 0) {
                    Text("Previous")
                }
                Text(
                    text = "${page + 1} / ${document.pages.coerceAtLeast(1)}",
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelLarge
                )
                OutlinedButton(
                    onClick = onNextPage,
                    enabled = page + 1 < document.pages
                ) {
                    Text("Next")
                }
            }
            if (document.format == "word") {
                TextButton(onClick = onOpenWordEditor) {
                    Text("Insert text", color = DocoraColors.Primary)
                }
            }
            Spacer(Modifier.height(6.dp))
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(20.dp),
                color = DocoraColors.Surface,
                shadowElevation = 2.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = "Document page ${page + 1}",
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            text = if (busy) "Loading page…" else "Page preview unavailable",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        } else if (document.format == "presentation") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(onClick = onPreviousPage, enabled = page > 0) {
                    Text("Previous")
                }
                Text(
                    text = "Slide ${page + 1} / ${document.pages.coerceAtLeast(1)}",
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelLarge
                )
                OutlinedButton(
                    onClick = onNextPage,
                    enabled = page + 1 < document.pages
                ) {
                    Text("Next")
                }
            }
            Spacer(Modifier.height(8.dp))
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(20.dp),
                color = DocoraColors.Surface,
                shadowElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp)
                ) {
                    val slide = slides.getOrNull(page)
                    Text(
                        text = slide?.title?.takeIf { it.isNotBlank() } ?: "Slide ${page + 1}",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = DocoraColors.TextPrimary
                    )
                    Spacer(Modifier.height(12.dp))
                    slide?.paragraphs.orEmpty().forEach { paragraph ->
                        Text(
                            text = paragraph,
                            modifier = Modifier.padding(vertical = 5.dp),
                            fontSize = 16.sp,
                            color = DocoraColors.TextPrimary
                        )
                    }
                }
            }
        } else if (document.format == "spreadsheet") {
            Text(
                text = "Tap a cell to edit it",
                style = MaterialTheme.typography.bodySmall,
                color = DocoraColors.TextSecondary,
                modifier = Modifier.padding(bottom = 6.dp)
            )
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(31) { row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                    ) {
                        (0..12).forEach { column ->
                            val cell = cells.firstOrNull { it.row == row && it.column == column }
                            Card(
                                onClick = { onSelectCell(cell ?: SheetCell(row, column, "")) },
                                colors = CardDefaults.cardColors(containerColor = DocoraColors.Surface),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .width(112.dp)
                                    .padding(end = 4.dp, bottom = 4.dp)
                            ) {
                                Text(
                                    text = cell?.text.orEmpty(),
                                    modifier = Modifier.padding(8.dp),
                                    maxLines = 2,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = DocoraColors.TextPrimary
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onSaveCopy,
                modifier = Modifier.weight(1f),
                enabled = !busy,
                shape = RoundedCornerShape(20.dp)
            ) {
                Text("Save copy")
            }
            OutlinedButton(
                onClick = onRefresh,
                modifier = Modifier.weight(1f),
                enabled = !busy,
                shape = RoundedCornerShape(20.dp)
            ) {
                Text("Refresh")
            }
        }
        Text(
            text = status,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            style = MaterialTheme.typography.bodySmall,
            color = DocoraColors.TextSecondary
        )
    }

    editingCell?.let { selected ->
        AlertDialog(
            onDismissRequest = onDismissCellEditor,
            containerColor = DocoraColors.Surface,
            shape = RoundedCornerShape(22.dp),
            title = { Text("Edit ${cellReference(selected.row, selected.column)}") },
            text = {
                OutlinedTextField(
                    value = editCellValue,
                    onValueChange = onEditCellValueChange,
                    label = { Text("Value or formula") }
                )
            },
            confirmButton = {
                TextButton(onClick = onApplyCellEdit) { Text("Apply") }
            },
            dismissButton = {
                TextButton(onClick = onDismissCellEditor) { Text("Cancel") }
            }
        )
    }

    if (showWordEditor) {
        AlertDialog(
            onDismissRequest = onDismissWordEditor,
            containerColor = DocoraColors.Surface,
            shape = RoundedCornerShape(22.dp),
            title = { Text("Insert text at cursor") },
            text = {
                OutlinedTextField(
                    value = wordText,
                    onValueChange = onWordTextChange,
                    label = { Text("Text") }
                )
            },
            confirmButton = {
                TextButton(onClick = onInsertWordText) { Text("Insert") }
            },
            dismissButton = {
                TextButton(onClick = onDismissWordEditor) { Text("Cancel") }
            }
        )
    }
}

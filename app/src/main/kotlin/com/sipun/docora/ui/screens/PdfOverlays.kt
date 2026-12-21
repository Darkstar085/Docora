package com.sipun.docora.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Article
import androidx.compose.material.icons.automirrored.rounded.NoteAdd
import androidx.compose.material.icons.automirrored.rounded.RotateRight
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.BorderColor
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Compress
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.Crop
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FileCopy
import androidx.compose.material.icons.rounded.FindReplace
import androidx.compose.material.icons.rounded.FormatClear
import androidx.compose.material.icons.rounded.FormatListNumbered
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.LayersClear
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SaveAs
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sipun.docora.model.PdfBookmarkItem
import com.sipun.docora.model.PdfCommentItem
import com.sipun.docora.ui.theme.DocoraColors
import com.sipun.docora.ui.theme.DocoraGlassBottomSheetOverlay
import com.sipun.docora.ui.theme.LocalLiquidGlassEnabled
import java.io.File
import org.json.JSONArray
import org.json.JSONObject

private sealed interface PdfToolDialog {
    data object FillSign : PdfToolDialog
    data object Redact : PdfToolDialog
    data object Watermark : PdfToolDialog
    data object HeaderFooter : PdfToolDialog
    data object RemoveMarks : PdfToolDialog
    data object SignPdf : PdfToolDialog
    data object ExportOffice : PdfToolDialog
    data class Info(val title: String, val body: String) : PdfToolDialog
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdfMoreToolsBottomSheet(
    currentPageOneBased: Int,
    pageCount: Int,
    isSpeaking: Boolean,
    onDismiss: () -> Unit,
    onToggleThumbnails: () -> Unit,
    onRotatePage: () -> Unit,
    onDuplicatePage: () -> Unit,
    onInsertBlankPage: () -> Unit,
    onDeletePage: () -> Unit,
    onReversePages: () -> Unit,
    onCropMargins: () -> Unit,
    onToggleReadAloud: () -> Unit,
    onOpenReadingMode: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenComments: () -> Unit,
    onExtractPageText: () -> Unit,
    onWordCount: () -> Unit,
    onCompressPdf: () -> Unit,
    onSaveAsPdf: () -> Unit,
    onOpenProtect: () -> Unit,
    onFlatten: () -> Unit,
    onListSignatures: () -> Unit,
    onRefresh: () -> Unit,
    onRunEngineCommand: (String, String) -> Unit = { _, _ -> },
    onOpenFormFiller: (() -> Unit)? = null,
    onExportPdfToOffice: ((String) -> Unit)? = null,
    onExtractCurrentPage: ((Int) -> Unit)? = null
) {
    var activeDialog by remember { mutableStateOf<PdfToolDialog?>(null) }
    val closeAll = {
        activeDialog = null
        onDismiss()
    }

    if (activeDialog == null) {
        DocoraGlassBottomSheetOverlay(
            onDismissRequest = onDismiss,
            containerColor = DocoraColors.Surface
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                item {
                    Text(
                        "PDF Tools",
                        style = MaterialTheme.typography.titleLarge,
                        color = if (LocalLiquidGlassEnabled.current) Color.White else DocoraColors.TextPrimary,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }
                item { ToolSectionHeader("Pages") }
                item {
                    ToolSheetRow(Icons.Rounded.ViewCarousel, "Page thumbnails") {
                        onDismiss(); onToggleThumbnails()
                    }
                    ToolSheetRow(Icons.AutoMirrored.Rounded.RotateRight, "Rotate page $currentPageOneBased (90°)") {
                        onDismiss(); onRotatePage()
                    }
                    ToolSheetRow(Icons.Rounded.FileCopy, "Duplicate page $currentPageOneBased") {
                        onDismiss(); onDuplicatePage()
                    }
                    ToolSheetRow(Icons.AutoMirrored.Rounded.NoteAdd, "Insert blank page after $currentPageOneBased") {
                        onDismiss(); onInsertBlankPage()
                    }
                    if (pageCount > 1) {
                        ToolSheetRow(Icons.Rounded.DeleteOutline, "Delete page $currentPageOneBased") {
                            onDismiss(); onDeletePage()
                        }
                        ToolSheetRow(Icons.Rounded.SwapVert, "Reverse page order") {
                            onDismiss(); onReversePages()
                        }
                    }
                    ToolSheetRow(Icons.Rounded.Crop, "Trim page margins") {
                        onDismiss(); onCropMargins()
                    }
                    ToolSheetRow(Icons.Rounded.ContentCut, "Extract current page ($currentPageOneBased)") {
                        onDismiss()
                        if (onExtractCurrentPage != null) {
                            onExtractCurrentPage(currentPageOneBased)
                        } else {
                            onRunEngineCommand(
                                "page_extract",
                                JSONObject().put("pages", JSONArray().put(currentPageOneBased)).toString()
                            )
                        }
                    }
                }
                item { ToolSectionHeader("Forms & Fill-and-Sign") }
                item {
                    if (onOpenFormFiller != null) {
                        ToolSheetRow(Icons.Rounded.EditNote, "Fill PDF form fields") {
                            onDismiss(); onOpenFormFiller()
                        }
                    }
                    ToolSheetRow(Icons.Rounded.BorderColor, "Fill-and-Sign") {
                        activeDialog = PdfToolDialog.FillSign
                    }
                    ToolSheetRow(Icons.Rounded.Refresh, "Reset form fields") {
                        onDismiss(); onRunEngineCommand("form_reset", "{}")
                    }
                }
                item { ToolSectionHeader("Redact & Marks") }
                item {
                    ToolSheetRow(Icons.Rounded.FindReplace, "Redact text or PII") {
                        activeDialog = PdfToolDialog.Redact
                    }
                    ToolSheetRow(Icons.Rounded.Description, "Add watermark") {
                        activeDialog = PdfToolDialog.Watermark
                    }
                    ToolSheetRow(Icons.AutoMirrored.Rounded.Article, "Header & footer") {
                        activeDialog = PdfToolDialog.HeaderFooter
                    }
                    ToolSheetRow(Icons.Rounded.FormatClear, "Remove marks") {
                        activeDialog = PdfToolDialog.RemoveMarks
                    }
                }
                item { ToolSectionHeader("Reading & Inspect") }
                item {
                    ToolSheetRow(
                        Icons.AutoMirrored.Rounded.VolumeUp,
                        if (isSpeaking) "Stop read aloud" else "Read page $currentPageOneBased aloud"
                    ) {
                        onDismiss(); onToggleReadAloud()
                    }
                    ToolSheetRow(Icons.Rounded.Contrast, "Reading mode") {
                        onDismiss(); onOpenReadingMode()
                    }
                    ToolSheetRow(Icons.Rounded.Bookmarks, "Bookmarks") {
                        onDismiss(); onOpenBookmarks()
                    }
                    ToolSheetRow(Icons.Rounded.Description, "Comments & markups list") {
                        onDismiss(); onOpenComments()
                    }
                    ToolSheetRow(Icons.Rounded.ContentCut, "Extract text from page $currentPageOneBased") {
                        onDismiss(); onExtractPageText()
                    }
                    ToolSheetRow(Icons.Rounded.FormatListNumbered, "Word count") {
                        onDismiss(); onWordCount()
                    }
                }
                item { ToolSectionHeader("Optimize & Export") }
                item {
                    ToolSheetRow(Icons.Rounded.Compress, "Compress & save reduced PDF") {
                        onDismiss(); onCompressPdf()
                    }
                    ToolSheetRow(Icons.Rounded.SaveAs, "Save copy") {
                        onDismiss(); onSaveAsPdf()
                    }
                    ToolSheetRow(Icons.Rounded.SaveAs, "Export PDF to Office") {
                        activeDialog = PdfToolDialog.ExportOffice
                    }
                    ToolSheetRow(Icons.Rounded.Refresh, "Refresh view") {
                        onDismiss(); onRefresh()
                    }
                }
                item { ToolSectionHeader("Security & Signatures") }
                item {
                    ToolSheetRow(Icons.Rounded.Lock, "Password protect / unprotect") {
                        onDismiss(); onOpenProtect()
                    }
                    ToolSheetRow(Icons.Rounded.LayersClear, "Flatten annotations & form fields") {
                        onDismiss(); onFlatten()
                    }
                    ToolSheetRow(Icons.Rounded.HistoryEdu, "Sign PDF / Create Digital ID") {
                        activeDialog = PdfToolDialog.SignPdf
                    }
                    ToolSheetRow(Icons.Rounded.VerifiedUser, "Digital signatures") {
                        onDismiss(); onListSignatures()
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }

    when (val dialog = activeDialog) {
        PdfToolDialog.FillSign -> PdfFillSignDialog(
            currentPageOneBased = currentPageOneBased,
            onRunEngineCommand = onRunEngineCommand,
            onDismiss = closeAll
        )
        PdfToolDialog.Redact -> PdfRedactDialog(
            currentPageOneBased = currentPageOneBased,
            onRunEngineCommand = onRunEngineCommand,
            onDismiss = closeAll
        )
        PdfToolDialog.Watermark -> PdfWatermarkDialog(
            onRunEngineCommand = onRunEngineCommand,
            onDismiss = closeAll
        )
        PdfToolDialog.HeaderFooter -> PdfHeaderFooterDialog(
            onRunEngineCommand = onRunEngineCommand,
            onDismiss = closeAll
        )
        PdfToolDialog.RemoveMarks -> PdfRemoveMarksDialog(
            onRunEngineCommand = onRunEngineCommand,
            onDismiss = closeAll
        )
        PdfToolDialog.SignPdf -> PdfSignDialog(
            currentPageOneBased = currentPageOneBased,
            onRunEngineCommand = onRunEngineCommand,
            onDismiss = closeAll
        )
        PdfToolDialog.ExportOffice -> PdfExportOfficeDialog(
            onSelectFormat = { format ->
                if (onExportPdfToOffice != null) {
                    closeAll()
                    onExportPdfToOffice(format)
                } else {
                    activeDialog = PdfToolDialog.Info(
                        title = "Export to .${format.uppercase()}",
                        body = "Office export to .$format is ready for the viewer export flow. Connect onExportPdfToOffice in DocumentViewerScreen to choose an output file."
                    )
                }
            },
            onDismiss = closeAll
        )
        is PdfToolDialog.Info -> ReadableOutputDialog(
            title = dialog.title,
            body = dialog.body,
            onDismiss = closeAll
        )
        null -> Unit
    }
}

@Composable
private fun ToolSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        color = if (LocalLiquidGlassEnabled.current) Color.White else DocoraColors.Primary,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(top = 10.dp, bottom = 2.dp)
    )
}

@Composable
private fun ToolSheetRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    val glassOn = LocalLiquidGlassEnabled.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (glassOn) Color.White.copy(alpha = 0.11f) else DocoraColors.SurfaceTinted,
        border = if (glassOn) BorderStroke(0.85.dp, Color.White.copy(alpha = 0.18f)) else null,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (glassOn) Color.White else DocoraColors.Primary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = if (glassOn) Color.White else DocoraColors.TextPrimary
            )
        }
    }
}

@Composable
private fun SelectableOptionRow(
    label: String,
    selected: Boolean,
    textColor: Color? = null,
    onClick: () -> Unit
) {
    val glassOn = LocalLiquidGlassEnabled.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = when {
            glassOn && selected -> DocoraColors.Primary
            glassOn -> Color.White.copy(alpha = 0.11f)
            selected -> DocoraColors.PrimaryContainer
            else -> DocoraColors.SurfaceTinted
        },
        border = when {
            glassOn && selected -> null
            glassOn -> BorderStroke(0.85.dp, Color.White.copy(alpha = 0.18f))
            selected -> BorderStroke(1.dp, DocoraColors.Primary)
            else -> null
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = textColor ?: when {
                glassOn -> Color.White
                selected -> DocoraColors.PrimaryPressed
                else -> DocoraColors.TextPrimary
            }
        )
    }
}

@Composable
fun PdfBookmarksDialog(
    currentPage: Int,
    bookmarks: List<PdfBookmarkItem>,
    onSelectPage: (Int) -> Unit,
    onAddBookmark: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var addingTitle by remember { mutableStateOf("") }
    var showAddInput by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DocoraColors.Surface,
        shape = RoundedCornerShape(22.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text("Bookmarks", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                IconButton(onClick = { showAddInput = !showAddInput }) {
                    Icon(Icons.Rounded.BookmarkAdd, contentDescription = "Add bookmark", tint = DocoraColors.Primary)
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (showAddInput) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = addingTitle,
                            onValueChange = { addingTitle = it },
                            label = { Text("Bookmark title (Page $currentPage)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = {
                                onAddBookmark(addingTitle.trim())
                                addingTitle = ""
                                showAddInput = false
                            },
                            enabled = addingTitle.isNotBlank()
                        ) { Text("Add") }
                    }
                }
                if (bookmarks.isEmpty()) {
                    Text(
                        "No bookmarks in this PDF yet. Tap the bookmark icon above to add one for page $currentPage.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else {
                    LazyColumn(modifier = Modifier.heightIn(max = 320.dp)) {
                        items(bookmarks) { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(enabled = item.page != null) {
                                        item.page?.let(onSelectPage)
                                        onDismiss()
                                    }
                                    .padding(start = (item.level * 12).dp, top = 10.dp, bottom = 10.dp, end = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.bodyLarge,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                item.page?.let { p ->
                                    Spacer(Modifier.width(8.dp))
                                    Text("p.${p + 1}", style = MaterialTheme.typography.labelMedium, color = DocoraColors.Primary)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
fun PdfCommentsDialog(
    comments: List<PdfCommentItem>,
    onJumpToPage: (Int) -> Unit,
    onDeleteComment: (PdfCommentItem) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DocoraColors.Surface,
        shape = RoundedCornerShape(22.dp),
        title = { Text("Comments (${comments.size})", style = MaterialTheme.typography.titleLarge) },
        text = {
            if (comments.isEmpty()) {
                Text("No comments or highlights on this PDF yet.", style = MaterialTheme.typography.bodyMedium)
            } else {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 340.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(comments) { item ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = DocoraColors.SurfaceTinted,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onJumpToPage(item.page)
                                    onDismiss()
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${item.kind} · Page ${item.page + 1}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = DocoraColors.Primary
                                    )
                                    if (item.contents.isNotBlank()) {
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = item.contents,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = DocoraColors.TextPrimary
                                        )
                                    }
                                }
                                IconButton(onClick = { onDeleteComment(item) }) {
                                    Icon(
                                        Icons.Rounded.DeleteOutline,
                                        contentDescription = "Delete comment",
                                        tint = DocoraColors.Error
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
fun PdfReadingModeDialog(
    currentMode: String,
    onSelectMode: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val modes = listOf(
        "off" to "Original colors",
        "black-on-white" to "High contrast (Black on white)",
        "white-on-black" to "Dark mode (White on black)",
        "yellow-on-black" to "Yellow on black",
        "green-on-black" to "Green on black"
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DocoraColors.Surface,
        shape = RoundedCornerShape(22.dp),
        title = { Text("Reading mode", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                modes.forEach { (id, label) ->
                    SelectableOptionRow(
                        label = label,
                        selected = id == currentMode,
                        onClick = {
                            onSelectMode(id)
                            onDismiss()
                        }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun PdfProtectDialog(
    onProtect: (String) -> Unit,
    onRemoveProtection: () -> Unit,
    onDismiss: () -> Unit
) {
    var password by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DocoraColors.Surface,
        shape = RoundedCornerShape(22.dp),
        title = { Text("PDF Security", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Set an open password for this PDF (takes effect when you save a copy), or remove existing protection.",
                    style = MaterialTheme.typography.bodyMedium
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Open password") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                TextButton(
                    onClick = {
                        onRemoveProtection()
                        onDismiss()
                    }
                ) {
                    Text("Remove existing protection", color = DocoraColors.Error)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onProtect(password)
                    onDismiss()
                },
                enabled = password.isNotBlank()
            ) { Text("Protect") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun ReadableOutputDialog(
    title: String,
    body: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var copied by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DocoraColors.Surface,
        shape = RoundedCornerShape(22.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                IconButton(onClick = {
                    val clipboard = context.getSystemService(android.content.ClipboardManager::class.java)
                    clipboard?.setPrimaryClip(android.content.ClipData.newPlainText(title, body))
                    copied = true
                }) {
                    Icon(
                        imageVector = if (copied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                        contentDescription = "Copy text",
                        tint = DocoraColors.Primary
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 360.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = DocoraColors.TextPrimary
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
private fun PdfFillSignDialog(
    currentPageOneBased: Int,
    onRunEngineCommand: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    val types = listOf(
        "text" to "Text",
        "check" to "Checkmark (✓)",
        "cross" to "Cross (✕)",
        "line" to "Line",
        "date" to "Today's Date"
    )
    var selectedType by remember { mutableStateOf("text") }
    var textValue by remember { mutableStateOf("") }
    var xInput by remember { mutableStateOf("200") }
    var yInput by remember { mutableStateOf("300") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DocoraColors.Surface,
        shape = RoundedCornerShape(22.dp),
        title = { Text("Fill & Sign (Page $currentPageOneBased)", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 380.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                types.forEach { (id, label) ->
                    SelectableOptionRow(label = label, selected = selectedType == id) {
                        selectedType = id
                    }
                }
                if (selectedType == "text") {
                    OutlinedTextField(
                        value = textValue,
                        onValueChange = { textValue = it },
                        label = { Text("Text") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = xInput,
                        onValueChange = { xInput = it },
                        label = { Text("X (pt)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = yInput,
                        onValueChange = { yInput = it },
                        label = { Text("Y (pt)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val x = xInput.toDoubleOrNull() ?: 200.0
                    val y = yInput.toDoubleOrNull() ?: 300.0
                    val args = JSONObject()
                        .put("page", currentPageOneBased)
                        .put("type", selectedType)
                        .put("at", JSONArray().put(x).put(y))
                    if (selectedType == "text") {
                        args.put("text", textValue.trim())
                    }
                    onRunEngineCommand("fill_sign_add", args.toString())
                    onDismiss()
                },
                enabled = selectedType != "text" || textValue.isNotBlank()
            ) { Text("Place") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun PdfRedactDialog(
    currentPageOneBased: Int,
    onRunEngineCommand: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    val options = listOf(
        "word" to "Word or phrase",
        "email" to "Email addresses",
        "phone" to "Phone numbers",
        "ssn" to "SSN",
        "credit-card" to "Credit card numbers",
        "date" to "Dates"
    )
    var selectedMode by remember { mutableStateOf("word") }
    var searchText by remember { mutableStateOf("") }
    var currentPageOnly by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DocoraColors.Surface,
        shape = RoundedCornerShape(22.dp),
        title = { Text("Redact Text or PII", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 400.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                options.forEach { (id, label) ->
                    SelectableOptionRow(label = label, selected = selectedMode == id) {
                        selectedMode = id
                    }
                }
                if (selectedMode == "word") {
                    OutlinedTextField(
                        value = searchText,
                        onValueChange = { searchText = it },
                        label = { Text("Word or phrase to redact") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Current page only (p.$currentPageOneBased)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = DocoraColors.TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = currentPageOnly,
                        onCheckedChange = { currentPageOnly = it }
                    )
                }
                ToolSectionHeader("Actions on Existing Marks")
                SelectableOptionRow(
                    label = "Apply redactions (permanent)",
                    selected = false,
                    textColor = DocoraColors.Error
                ) {
                    onRunEngineCommand("redact_apply", "{}")
                    onDismiss()
                }
                SelectableOptionRow(label = "Clear pending marks", selected = false) {
                    onRunEngineCommand("redact_clear", "{}")
                    onDismiss()
                }
                SelectableOptionRow(label = "Audit redactions", selected = false) {
                    onRunEngineCommand("doc_audit_redactions", "{}")
                    onDismiss()
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val args = JSONObject()
                    if (selectedMode == "word") {
                        args.put("find", searchText.trim())
                    } else {
                        args.put("pattern", selectedMode)
                    }
                    if (currentPageOnly) {
                        args.put("page", currentPageOneBased)
                    }
                    onRunEngineCommand("redact_mark", args.toString())
                    onDismiss()
                },
                enabled = selectedMode != "word" || searchText.isNotBlank()
            ) { Text("Mark") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PdfWatermarkDialog(
    onRunEngineCommand: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var text by remember { mutableStateOf("CONFIDENTIAL") }
    val sliderState = remember { SliderState(value = 0.25f) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DocoraColors.Surface,
        shape = RoundedCornerShape(22.dp),
        title = { Text("Add Watermark", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("Watermark text") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "Opacity: ${(sliderState.value * 100).toInt()}%",
                    style = MaterialTheme.typography.bodyMedium,
                    color = DocoraColors.TextPrimary
                )
                Slider(
                    state = sliderState,
                    onValueChange = { sliderState.value = it.coerceIn(0.1f, 0.8f) },
                    colors = SliderDefaults.colors(
                        thumbColor = DocoraColors.Primary,
                        activeTrackColor = DocoraColors.Primary
                    )
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val args = JSONObject()
                        .put("text", text.trim())
                        .put("opacity", sliderState.value.toDouble())
                    onRunEngineCommand("doc_watermark", args.toString())
                    onDismiss()
                },
                enabled = text.isNotBlank()
            ) { Text("Apply") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun PdfHeaderFooterDialog(
    onRunEngineCommand: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var header by remember { mutableStateOf("") }
    var footer by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DocoraColors.Surface,
        shape = RoundedCornerShape(22.dp),
        title = { Text("Header & Footer", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = header,
                    onValueChange = { header = it },
                    label = { Text("Header text (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = footer,
                    onValueChange = { footer = it },
                    label = { Text("Footer text (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val args = JSONObject()
                    if (header.isNotBlank()) args.put("header_center", header.trim())
                    if (footer.isNotBlank()) args.put("footer_center", footer.trim())
                    onRunEngineCommand("doc_header_footer", args.toString())
                    onDismiss()
                },
                enabled = header.isNotBlank() || footer.isNotBlank()
            ) { Text("Apply") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun PdfRemoveMarksDialog(
    onRunEngineCommand: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    val kinds = listOf(
        "watermark" to "Remove watermarks",
        "header_footer" to "Remove headers & footers",
        "background" to "Remove backgrounds"
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DocoraColors.Surface,
        shape = RoundedCornerShape(22.dp),
        title = { Text("Remove Marks", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                kinds.forEach { (kind, label) ->
                    SelectableOptionRow(label = label, selected = false) {
                        onRunEngineCommand("doc_remove_marks", JSONObject().put("kind", kind).toString())
                        onDismiss()
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun PdfSignDialog(
    currentPageOneBased: Int,
    onRunEngineCommand: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val idsDir = remember { File(context.filesDir, "digital-ids").apply { mkdirs() } }
    val idFiles = remember(idsDir) {
        idsDir.listFiles { file -> file.isFile && file.extension.equals("p12", ignoreCase = true) }
            ?.sortedBy { it.name.lowercase() }
            ?: emptyList()
    }
    var createMode by remember { mutableStateOf(idFiles.isEmpty()) }
    var selectedIdPath by remember { mutableStateOf(idFiles.firstOrNull()?.absolutePath) }
    var name by remember { mutableStateOf("") }
    var organization by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DocoraColors.Surface,
        shape = RoundedCornerShape(22.dp),
        title = { Text("Digital Signature", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 400.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf(false to "Sign PDF", true to "Create ID").forEach { (isCreate, label) ->
                        Surface(
                            onClick = { createMode = isCreate },
                            shape = RoundedCornerShape(12.dp),
                            color = if (createMode == isCreate) DocoraColors.PrimaryContainer else DocoraColors.SurfaceTinted,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                label,
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp),
                                fontWeight = if (createMode == isCreate) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (createMode == isCreate) DocoraColors.PrimaryPressed else DocoraColors.TextPrimary
                            )
                        }
                    }
                }
                if (createMode) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Full name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = organization,
                        onValueChange = { organization = it },
                        label = { Text("Organization (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("ID password (min 8 chars)") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else if (idFiles.isEmpty()) {
                    Text(
                        "No local Digital IDs found yet. Switch to Create ID to generate one.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else {
                    idFiles.forEach { file ->
                        SelectableOptionRow(
                            label = file.nameWithoutExtension,
                            selected = selectedIdPath == file.absolutePath
                        ) {
                            selectedIdPath = file.absolutePath
                        }
                    }
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("ID password") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        label = { Text("Reason (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (createMode) {
                        val safeName = name.trim().replace(Regex("[^A-Za-z0-9_-]"), "_").ifBlank { "id" }
                        val idFile = File(idsDir, "${safeName}_${System.currentTimeMillis()}.p12")
                        val args = JSONObject()
                            .put("name", name.trim())
                            .put("password", password)
                            .put("path", idFile.absolutePath)
                        if (organization.isNotBlank()) args.put("organization", organization.trim())
                        onRunEngineCommand("sign_id_create", args.toString())
                    } else {
                        val signedDir = File(context.filesDir, "signed").apply { mkdirs() }
                        val outFile = File(signedDir, "signed_${System.currentTimeMillis()}.pdf")
                        val args = JSONObject()
                            .put("id", selectedIdPath)
                            .put("password", password)
                            .put("out", outFile.absolutePath)
                            .put("page", currentPageOneBased)
                            .put("rect", JSONArray().put(72).put(72).put(260).put(128))
                        if (reason.isNotBlank()) args.put("reason", reason.trim())
                        onRunEngineCommand("sign_document", args.toString())
                    }
                    onDismiss()
                },
                enabled = if (createMode) {
                    name.isNotBlank() && password.length >= 8
                } else {
                    selectedIdPath != null && password.isNotEmpty()
                }
            ) { Text(if (createMode) "Create ID" else "Sign PDF") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun PdfExportOfficeDialog(
    onSelectFormat: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val formats = listOf(
        "docx" to "Word Document (.docx)",
        "xlsx" to "Excel Workbook (.xlsx)",
        "html" to "Web Page (.html)",
        "rtf" to "Rich Text (.rtf)",
        "md" to "Markdown (.md)"
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DocoraColors.Surface,
        shape = RoundedCornerShape(22.dp),
        title = { Text("Export PDF to Office", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                formats.forEach { (ext, label) ->
                    SelectableOptionRow(label = label, selected = false) {
                        onSelectFormat(ext)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

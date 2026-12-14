package com.sipun.docora

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.util.Xml
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sipun.docora.engine.DocoraSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.util.UUID
import java.util.zip.ZipFile

private data class OpenDocument(val name: String, val path: String, val format: String, val pages: Int)
private data class SheetCell(val row: Int, val column: Int, val text: String)
private data class PresentationSlide(val title: String, val paragraphs: List<String>)

class MainActivity : ComponentActivity() {
    private val engine by lazy { DocoraSession() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(Modifier.fillMaxSize()) {
                    DocoraHome(this, engine)
                }
            }
        }
    }
}

@Composable
private fun DocoraHome(context: Context, engine: DocoraSession) {
    val scope = rememberCoroutineScope()
    var document by remember { mutableStateOf<OpenDocument?>(null) }
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    var cells by remember { mutableStateOf<List<SheetCell>>(emptyList()) }
    var slides by remember { mutableStateOf<List<PresentationSlide>>(emptyList()) }
    var page by remember { mutableIntStateOf(0) }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Open a document stored on your device.") }
    var editing by remember { mutableStateOf<SheetCell?>(null) }
    var editValue by remember { mutableStateOf("") }
    var wordText by remember { mutableStateOf("") }
    var showWordEditor by remember { mutableStateOf(false) }

    val open = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            busy = true
            try {
                val selected = withContext(Dispatchers.IO) { copyDocument(context, uri) }
                val (format, pageCount) = if (selected.second.extension.equals("pptx", ignoreCase = true)) {
                    slides = withContext(Dispatchers.IO) { readPresentation(selected.second) }
                    "presentation" to slides.size
                } else {
                    slides = emptyList()
                    val info = withContext(Dispatchers.IO) { JSONObject(engine.open(selected.second.absolutePath)) }
                    info.optString("format") to info.optInt("pages")
                }
                document = OpenDocument(selected.first, selected.second.absolutePath, format, pageCount)
                page = 0
                status = "Opened " + selected.first
            } catch (error: Exception) {
                document = null
                status = error.message ?: "Unable to open this document."
            } finally { busy = false }
        }
    }

    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("*/*")) { uri ->
        if (uri != null && document != null) scope.launch {
            busy = true
            try {
                withContext(Dispatchers.IO) {
                    val current = document ?: error("No document is open.")
                    context.contentResolver.openOutputStream(uri, "wt")?.use { output ->
                        if (current.format == "presentation") {
                            File(current.path).inputStream().use { it.copyTo(output) }
                        } else {
                            val extension = current.name.substringAfterLast('.', "").takeIf { it.matches(Regex("[A-Za-z0-9]{1,10}")) } ?: "bin"
                            val temporary = File.createTempFile("docora-export-", ".$extension", context.cacheDir)
                            try {
                                engine.save(temporary.absolutePath)
                                temporary.inputStream().use { it.copyTo(output) }
                            } finally { temporary.delete() }
                        }
                    } ?: error("Unable to write to the selected location.")
                }
                status = "Saved a copy."
            } catch (error: Exception) {
                status = error.message ?: "Unable to save the document."
            } finally { busy = false }
        }
    }

    LaunchedEffect(document?.path, page) {
        val current = document ?: return@LaunchedEffect
        if (current.format == "pdf" || current.format == "word") {
            bitmap = withContext(Dispatchers.IO) {
                runCatching { engine.renderPage(page.toUInt(), 1.35f).toBitmap() }.getOrNull()
            }
        }
    }

    LaunchedEffect(document?.path, document?.format) {
        if (document?.format == "spreadsheet") {
            cells = withContext(Dispatchers.IO) { readCells(engine) }
        }
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(top = 22.dp, bottom = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("Docora", fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text("Your documents, in one place", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Button(
                onClick = {
                    open.launch(arrayOf(
                        "application/pdf", "application/msword",
                        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                        "application/vnd.oasis.opendocument.text", "application/rtf", "text/plain",
                        "text/markdown", "application/vnd.ms-excel",
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                        "application/vnd.ms-excel.sheet.macroEnabled.12",
                        "application/vnd.oasis.opendocument.spreadsheet", "text/csv", "text/tab-separated-values",
                        "application/vnd.openxmlformats-officedocument.presentationml.presentation"
                    ))
                },
                enabled = !busy
            ) { Text("Open") }
        }

        val current = document
        if (current == null) {
            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center) {
                Text("One home for your files", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text("Open and work with PDF, Word, spreadsheet and PowerPoint documents. Files stay on your device.")
                Spacer(Modifier.height(22.dp))
                Text("PDF · DOCX · DOC · ODT · RTF · TXT · PPTX")
                Text("XLSX · XLS · XLSM · XLSB · ODS · CSV · TSV")
            }
        } else {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(current.name, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    Text(
                        if (current.format == "pdf") "PDF · ${current.pages} pages"
                        else if (current.format == "word") "Word · ${current.pages} pages"
                        else if (current.format == "presentation") "PowerPoint · ${current.pages} slides" else "Spreadsheet",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp
                    )
                }
                TextButton(onClick = { document = null; bitmap = null; cells = emptyList(); slides = emptyList() }) { Text("Close") }
            }
            Spacer(Modifier.height(12.dp))

            if (current.format == "pdf" || current.format == "word") {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(onClick = { page = (page - 1).coerceAtLeast(0) }, enabled = page > 0) { Text("Previous") }
                    Text("${page + 1} / ${current.pages}", Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    OutlinedButton(
                        onClick = { page = (page + 1).coerceAtMost((current.pages - 1).coerceAtLeast(0)) },
                        enabled = page + 1 < current.pages
                    ) { Text("Next") }
                }
                if (current.format == "word") {
                    TextButton(onClick = { showWordEditor = true }) { Text("Insert text") }
                }
                Card(Modifier.fillMaxWidth().weight(1f)) {
                    Box(Modifier.fillMaxSize().padding(8.dp), contentAlignment = Alignment.Center) {
                        if (bitmap != null) Image(bitmap!!.asImageBitmap(), "Document page ${page + 1}", Modifier.fillMaxSize())
                        else Text(if (busy) "Loading page…" else "Page preview unavailable")
                    }
                }
            } else if (current.format == "presentation") {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(onClick = { page = (page - 1).coerceAtLeast(0) }, enabled = page > 0) { Text("Previous") }
                    Text("Slide ${page + 1} / ${current.pages}", Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    OutlinedButton(onClick = { page = (page + 1).coerceAtMost((current.pages - 1).coerceAtLeast(0)) }, enabled = page + 1 < current.pages) { Text("Next") }
                }
                Card(Modifier.fillMaxWidth().weight(1f)) {
                    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp)) {
                        val slide = slides.getOrNull(page)
                        Text(slide?.title?.takeIf { it.isNotBlank() } ?: "Slide ${page + 1}", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(12.dp))
                        slide?.paragraphs.orEmpty().forEach { paragraph -> Text(paragraph, Modifier.padding(vertical = 5.dp), fontSize = 16.sp) }
                    }
                }
            } else if (current.format == "spreadsheet") {
                Text("Tap a cell to edit it", color = MaterialTheme.colorScheme.onSurfaceVariant)
                LazyColumn(Modifier.weight(1f)) {
                    items(31) { row ->
                        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
                            (0..12).forEach { column ->
                                val cell = cells.firstOrNull { it.row == row && it.column == column }
                                Card(
                                    onClick = {
                                        val selected = cell ?: SheetCell(row, column, "")
                                        editing = selected
                                        editValue = selected.text
                                    },
                                    modifier = Modifier.width(112.dp).padding(end = 3.dp, bottom = 3.dp)
                                ) { Text(cell?.text.orEmpty(), Modifier.padding(8.dp), maxLines = 2) }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = { export.launch(current.name) },
                    Modifier.weight(1f),
                    enabled = !busy
                ) { Text("Save copy") }
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            busy = true
                            try {
                                when (current.format) {
                                    "spreadsheet" -> cells = withContext(Dispatchers.IO) { readCells(engine) }
                                    "presentation" -> status = "PowerPoint preview is read-only"
                                    else -> bitmap = withContext(Dispatchers.IO) { engine.renderPage(page.toUInt(), 1.35f).toBitmap() }
                                }
                                status = "Document refreshed"
                            } catch (error: Exception) {
                                status = error.message ?: "Refresh failed"
                            } finally { busy = false }
                        }
                    },
                    Modifier.weight(1f),
                    enabled = !busy
                ) { Text("Refresh") }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(status, Modifier.fillMaxWidth().padding(vertical = 10.dp), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
    }

    editing?.let { selected ->
        AlertDialog(
            onDismissRequest = { editing = null },
            title = { Text("Edit ${cellReference(selected.row, selected.column)}") },
            text = { OutlinedTextField(editValue, { editValue = it }, label = { Text("Value or formula") }) },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        busy = true
                        try {
                            val args = JSONObject().put("cell", cellReference(selected.row, selected.column)).put("input", editValue).toString()
                            withContext(Dispatchers.IO) { engine.execute("cell.set", args) }
                            cells = withContext(Dispatchers.IO) { readCells(engine) }
                            editing = null
                            status = "Cell updated"
                        } catch (error: Exception) {
                            status = error.message ?: "Unable to update cell"
                        } finally { busy = false }
                    }
                }) { Text("Apply") }
            },
            dismissButton = { TextButton(onClick = { editing = null }) { Text("Cancel") } }
        )
    }

    if (showWordEditor) {
        AlertDialog(
            onDismissRequest = { showWordEditor = false },
            title = { Text("Insert text at cursor") },
            text = { OutlinedTextField(wordText, { wordText = it }, label = { Text("Text") }) },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        busy = true
                        try {
                            withContext(Dispatchers.IO) {
                                engine.execute("text.insert", JSONObject().put("text", wordText).toString())
                            }
                            bitmap = withContext(Dispatchers.IO) { engine.renderPage(page.toUInt(), 1.35f).toBitmap() }
                            wordText = ""
                            showWordEditor = false
                            status = "Text inserted"
                        } catch (error: Exception) {
                            status = error.message ?: "Unable to insert text"
                        } finally { busy = false }
                    }
                }) { Text("Insert") }
            },
            dismissButton = { TextButton(onClick = { showWordEditor = false }) { Text("Cancel") } }
        )
    }
}

private fun copyDocument(context: Context, uri: Uri): Pair<String, File> {
    val name = context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
        ?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null } ?: "document"
    val safeName = name.replace(Regex("[^A-Za-z0-9._ -]"), "_")
    val folder = File(context.filesDir, "documents").apply { mkdirs() }
    val file = File(folder, "${UUID.randomUUID()}-$safeName")
    context.contentResolver.openInputStream(uri)?.use { input ->
        file.outputStream().use { output -> input.copyTo(output) }
    } ?: error("Unable to read the selected document.")
    return name to file
}

private fun readPresentation(file: File): List<PresentationSlide> {
    ZipFile(file).use { archive ->
        val entries = java.util.Collections.list(archive.entries())
            .filter { it.name.startsWith("ppt/slides/slide") && it.name.endsWith(".xml") }
            .sortedBy { it.name.substringAfter("slide").substringBefore(".").toIntOrNull() ?: Int.MAX_VALUE }
        if (entries.isEmpty()) error("No slides were found in this PowerPoint file.")
        return entries.map { entry ->
            val paragraphs = mutableListOf<String>()
            archive.getInputStream(entry).use { input ->
                val parser = Xml.newPullParser()
                parser.setInput(input, "UTF-8")
                var paragraph = StringBuilder()
                var event = parser.eventType
                while (event != org.xmlpull.v1.XmlPullParser.END_DOCUMENT) {
                    when (event) {
                        org.xmlpull.v1.XmlPullParser.START_TAG -> if (parser.name == "t") paragraph.append(parser.nextText())
                        org.xmlpull.v1.XmlPullParser.END_TAG -> if (parser.name == "p") {
                            paragraph.toString().trim().takeIf { it.isNotEmpty() }?.let(paragraphs::add)
                            paragraph = StringBuilder()
                        }
                    }
                    event = parser.next()
                }
            }
            PresentationSlide(paragraphs.firstOrNull().orEmpty(), paragraphs.drop(1))
        }
    }
}

private fun readCells(engine: DocoraSession): List<SheetCell> {
    val data = JSONObject(engine.spreadsheetViewport(0u, 0u, 30u, 12u)).getJSONArray("cells")
    return buildList {
        for (index in 0 until data.length()) {
            val cell = data.getJSONObject(index)
            add(SheetCell(cell.getInt("row"), cell.getInt("column"), cell.optString("text")))
        }
    }
}

private fun com.sipun.docora.engine.RenderedPage.toBitmap(): Bitmap {
    val output = Bitmap.createBitmap(width.toInt(), height.toInt(), Bitmap.Config.ARGB_8888)
    val pixels = IntArray(width.toInt() * height.toInt())
    for (index in pixels.indices) {
        val offset = index * 4
        val red = rgba[offset].toInt() and 0xff
        val green = rgba[offset + 1].toInt() and 0xff
        val blue = rgba[offset + 2].toInt() and 0xff
        val alpha = rgba[offset + 3].toInt() and 0xff
        pixels[index] = (alpha shl 24) or (red shl 16) or (green shl 8) or blue
    }
    output.setPixels(pixels, 0, width.toInt(), 0, 0, width.toInt(), height.toInt())
    return output
}

internal fun cellReference(row: Int, column: Int): String {
    var value = column + 1
    val letters = StringBuilder()
    while (value > 0) {
        val remainder = (value - 1) % 26
        letters.append(('A'.code + remainder).toChar())
        value = (value - 1) / 26
    }
    return letters.reverse().append(row + 1).toString()
}

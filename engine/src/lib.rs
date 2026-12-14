#![forbid(unsafe_code)]

use std::sync::{Arc, Mutex};

use serde_json::{Value, json};
use thiserror::Error;

use pdfcraft::MobileSession as PdfSession;
use wordcraft::MobileSession as WordSession;
use gridcraft::MobileSession as GridSession;

uniffi::setup_scaffolding!();

#[derive(Debug, Error, uniffi::Error)]
#[uniffi(flat_error)]
pub enum DocoraError {
    #[error("{0}")]
    Document(String),
    #[error("No document is open")]
    NoDocument,
    #[error("This format does not have pages")]
    NoPages,
    #[error("Password required")]
    NeedsPassword,
    #[error("Incorrect password")]
    WrongPassword,
}

#[derive(Debug, Clone, uniffi::Record)]
pub struct RenderedPage {
    pub width: u32,
    pub height: u32,
    pub rgba: Vec<u8>,
}

#[derive(Debug, Clone, Copy, PartialEq, Eq)]
enum DocumentFormat {
    Pdf,
    Word,
    Spreadsheet,
}

impl DocumentFormat {
    fn from_path(path: &str) -> Result<Self, DocoraError> {
        let extension = std::path::Path::new(path)
            .extension()
            .and_then(|value| value.to_str())
            .unwrap_or_default()
            .to_ascii_lowercase();

        match extension.as_str() {
            "pdf" => Ok(Self::Pdf),
            "doc" | "docx" | "odt" | "rtf" | "txt" | "md" => Ok(Self::Word),
            "xls" | "xlsx" | "xlsm" | "xlsb" | "ods" | "csv" | "tsv" => {
                Ok(Self::Spreadsheet)
            }
            _ => Err(DocoraError::Document(format!(
                "Unsupported document format: .{extension}"
            ))),
        }
    }
}

#[derive(Debug, Clone, Copy)]
enum ActiveDocument {
    Pdf(u64),
    Word,
    Spreadsheet,
}

#[derive(uniffi::Object)]
pub struct DocoraSession {
    pdf: Arc<PdfSession>,
    word: Arc<WordSession>,
    spreadsheet: Arc<GridSession>,
    active: Mutex<Option<ActiveDocument>>,
}

#[uniffi::export]
impl DocoraSession {
    #[uniffi::constructor]
    pub fn new() -> Arc<Self> {
        std::panic::set_hook(Box::new(|info| {
            let msg = format!("{info}\n");
            let _ = std::fs::write("/data/user/0/com.sipun.docora/files/panic.log", msg);
        }));
        Arc::new(Self {
            pdf: PdfSession::new(),
            word: WordSession::new(),
            spreadsheet: GridSession::new(),
            active: Mutex::new(None),
        })
    }

    /// Open a supported local document and return its display metadata as JSON.
    pub fn open(&self, path: String) -> Result<String, DocoraError> {
        self.open_with_password(path, None)
    }

    pub fn open_with_password(
        &self,
        path: String,
        password: Option<String>,
    ) -> Result<String, DocoraError> {
        if !std::path::Path::new(&path).is_absolute() {
            return Err(DocoraError::Document(
                "The document path must be absolute".into(),
            ));
        }

        let format = DocumentFormat::from_path(&path)?;
        let metadata = match format {
            DocumentFormat::Pdf => {
                let info = self.pdf.open(path, password).map_err(map_pdf_error)?;
                *self.active.lock().unwrap_or_else(|e| e.into_inner()) =
                    Some(ActiveDocument::Pdf(info.id));
                json!({
                    "format": "pdf",
                    "name": info.name,
                    "title": info.title,
                    "pages": info.pages.len(),
                    "width": info.pages.first().map(|page| page.width),
                    "height": info.pages.first().map(|page| page.height),
                    "dirty": info.dirty
                })
            }
            DocumentFormat::Word => {
                let info = self.word.open(path, password).map_err(map_word_error)?;
                *self.active.lock().unwrap_or_else(|e| e.into_inner()) =
                    Some(ActiveDocument::Word);
                word_open_json(&info)
            }
            DocumentFormat::Spreadsheet => {
                let info = self.spreadsheet.open(path, password).map_err(map_grid_error)?;
                *self.active.lock().unwrap_or_else(|e| e.into_inner()) =
                    Some(ActiveDocument::Spreadsheet);
                json!({
                    "format": "spreadsheet",
                    "title": info.title,
                    "sheets": info.sheets.iter().filter(|sheet| !sheet.hidden).map(|sheet| sheet.name.clone()).collect::<Vec<_>>(),
                    "activeSheet": info.active_sheet,
                    "dirty": info.dirty
                })
            }
        };

        Ok(metadata.to_string())
    }

    /// Render a PDF or Word page into tightly packed RGBA pixels.
    pub fn render_page(&self, page: u32, scale: f32) -> Result<RenderedPage, DocoraError> {
        if !scale.is_finite() || !(0.05..=12.0).contains(&scale) {
            return Err(DocoraError::Document(
                "Render scale must be between 0.05 and 12".into(),
            ));
        }

        match self.active_document()? {
            ActiveDocument::Pdf(document) => {
                let image = self
                    .pdf
                    .render_page(document, page, scale, None)
                    .map_err(document_error)?;
                Ok(RenderedPage {
                    width: image.width,
                    height: image.height,
                    rgba: image.rgba,
                })
            }
            ActiveDocument::Word => {
                let image = self
                    .word
                    .render_page(page, scale)
                    .map_err(document_error)?;
                Ok(RenderedPage {
                    width: image.width,
                    height: image.height,
                    rgba: image.rgba,
                })
            }
            ActiveDocument::Spreadsheet => Err(DocoraError::NoPages),
        }
    }

    /// Run a native engine command. The arguments must be a JSON object.
    pub fn execute(&self, command: String, arguments: String) -> Result<String, DocoraError> {
        let value: Value = if arguments.trim().is_empty() {
            json!({})
        } else {
            serde_json::from_str(&arguments)
                .map_err(|error| DocoraError::Document(error.to_string()))?
        };

        let result = match self.active_document()? {
            ActiveDocument::Pdf(document) => {
                let mut args = value;
                if let Some(object) = args.as_object_mut() {
                    object.entry("doc").or_insert(json!(document));
                }
                self.pdf
                    .execute(command, args.to_string())
                    .map_err(document_error)?
            }
            ActiveDocument::Word => self
                .word
                .execute(command, value.to_string())
                .map_err(document_error)?,
            ActiveDocument::Spreadsheet => self
                .spreadsheet
                .execute(command, value.to_string())
                .map_err(document_error)?,
        };
        Ok(result)
    }

    /// Save to the supplied absolute path.
    pub fn save(&self, path: String) -> Result<(), DocoraError> {
        if !std::path::Path::new(&path).is_absolute() {
            return Err(DocoraError::Document(
                "The save path must be absolute".into(),
            ));
        }

        match self.active_document()? {
            ActiveDocument::Pdf(document) => self
                .pdf
                .execute(
                    "doc_save".into(),
                    json!({ "doc": document, "path": path, "full": true }).to_string(),
                )
                .map(|_| ())
                .map_err(document_error),
            ActiveDocument::Word => {
                let bytes = self.word.save_bytes(path.clone()).map_err(document_error)?;
                std::fs::write(&path, bytes)
                    .map_err(|error| DocoraError::Document(error.to_string()))
            }
            ActiveDocument::Spreadsheet => self
                .spreadsheet
                .save(Some(path))
                .map(|_| ())
                .map_err(document_error),
        }
    }

    /// Return the visible spreadsheet area as JSON for the native grid view.
    pub fn spreadsheet_viewport(
        &self,
        first_row: u32,
        first_column: u32,
        last_row: u32,
        last_column: u32,
    ) -> Result<String, DocoraError> {
        self.require_spreadsheet()?;
        let row_count = u64::from(last_row).saturating_sub(u64::from(first_row)).saturating_add(1);
        let column_count = u64::from(last_column).saturating_sub(u64::from(first_column)).saturating_add(1);
        if last_row < first_row
            || last_column < first_column
            || row_count.saturating_mul(column_count) > 10_000
        {
            return Err(DocoraError::Document(
                "The requested spreadsheet area is invalid or too large".into(),
            ));
        }

        let view = self.spreadsheet.viewport(
            first_row,
            first_column,
            last_row,
            last_column,
            0.0,
        );
        let sv = self.spreadsheet.sheet_view();
        let rows = view
            .rows
            .iter()
            .map(|row| json!({ "index": row.index, "start": row.start, "size": row.size }))
            .collect::<Vec<_>>();
        let columns = view
            .cols
            .iter()
            .map(|column| {
                json!({
                    "index": column.index,
                    "start": column.start,
                    "size": column.size
                })
            })
            .collect::<Vec<_>>();
        let cells = view
            .cells
            .iter()
            .map(|cell| {
                let color = (!cell.auto_color).then(|| argb_to_hex(cell.color));
                json!({
                    "row": cell.row,
                    "column": cell.col,
                    "text": cell.text,
                    "color": color,
                    "autoColor": cell.auto_color,
                    "fill": cell.fill.map(argb_to_hex),
                    "font": cell.font,
                    "size": cell.size,
                    "bold": cell.bold,
                    "italic": cell.italic,
                    "underline": cell.underline,
                    "strike": cell.strike,
                    "across": across_name(cell.across),
                    "down": down_name(cell.down),
                    "wrap": cell.wrap,
                    "numeric": cell.numeric,
                    "centred": cell.centred,
                    "shrink": cell.shrink,
                    "indent": cell.indent,
                    "rotation": cell.rotation,
                    "borders": {
                        "left": edge_json(cell.left),
                        "top": edge_json(cell.top),
                        "right": edge_json(cell.right),
                        "bottom": edge_json(cell.bottom)
                    },
                    "filterButton": cell.filter_button,
                    "filtered": cell.filtered
                })
            })
            .collect::<Vec<_>>();
        let merges = view
            .merges
            .iter()
            .map(cell_range_json)
            .collect::<Vec<_>>();

        Ok(json!({
            "sheet": view.sheet,
            "revision": view.revision,
            "rows": rows,
            "columns": columns,
            "cells": cells,
            "merges": merges,
            "sheetView": {
                "frozenRows": sv.frozen_rows,
                "frozenCols": sv.frozen_cols,
                "usedRows": sv.used_rows,
                "usedCols": sv.used_cols,
                "showFormulas": sv.show_formulas,
                "gridlines": sv.gridlines,
                "headings": sv.headings,
                "autofilter": sv.autofilter,
                "defaultColWidth": sv.default_col_width,
                "defaultRowHeight": sv.default_row_height,
                "rightToLeft": sv.right_to_left
            }
        })
        .to_string())
    }

    pub fn sheet_info(&self) -> Result<String, DocoraError> {
        self.require_spreadsheet()?;
        let info = self.spreadsheet.info();
        Ok(json!({
            "documentId": info.document_id,
            "revision": info.revision,
            "title": info.title,
            "activeSheet": info.active_sheet,
            "dirty": info.dirty,
            "canUndo": info.can_undo,
            "canRedo": info.can_redo,
            "undoLabel": info.undo_label,
            "redoLabel": info.redo_label,
            "calcMode": info.calc_mode,
            "sheets": info.sheets.iter().map(|s| json!({
                "name": s.name,
                "hidden": s.hidden,
                "protected": s.protected,
                "password": s.password,
                "tabColor": s.tab_color.map(argb_to_hex)
            })).collect::<Vec<_>>()
        })
        .to_string())
    }

    pub fn sheet_selection(&self) -> Result<String, DocoraError> {
        self.require_spreadsheet()?;
        Ok(grid_selection_json(&self.spreadsheet.selection()).to_string())
    }

    pub fn sheet_select(&self, row: u32, col: u32, extend: bool) -> Result<String, DocoraError> {
        self.require_spreadsheet()?;
        let sel = self.spreadsheet.select(row, col, extend).map_err(map_grid_error)?;
        Ok(grid_selection_json(&sel).to_string())
    }

    pub fn sheet_select_range(
        &self,
        r1: u32,
        c1: u32,
        r2: u32,
        c2: u32,
    ) -> Result<String, DocoraError> {
        self.require_spreadsheet()?;
        let range = normalized_range(r1, c1, r2, c2);
        let sel = self.spreadsheet.select_range(range).map_err(map_grid_error)?;
        Ok(grid_selection_json(&sel).to_string())
    }

    pub fn sheet_commit(&self, input: String, move_dir: String) -> Result<String, DocoraError> {
        self.require_spreadsheet()?;
        let sel = self.spreadsheet.commit(input, move_dir).map_err(map_grid_error)?;
        Ok(grid_selection_json(&sel).to_string())
    }

    pub fn sheet_cell_format(&self) -> Result<String, DocoraError> {
        self.require_spreadsheet()?;
        let fmt = self.spreadsheet.cell_format();
        Ok(json!({
            "font": fmt.font,
            "size": fmt.size,
            "bold": fmt.bold,
            "italic": fmt.italic,
            "underline": fmt.underline,
            "strike": fmt.strike,
            "across": across_name(fmt.across),
            "down": down_name(fmt.down),
            "wrap": fmt.wrap,
            "merged": fmt.merged,
            "readingOrder": fmt.reading_order,
            "rotation": fmt.rotation,
            "indent": fmt.indent,
            "numberKind": fmt.number_kind,
            "numberCode": fmt.number_code,
            "rowHeight": fmt.row_height,
            "colWidth": fmt.col_width
        })
        .to_string())
    }

    pub fn sheet_selection_stats(&self) -> Result<String, DocoraError> {
        self.require_spreadsheet()?;
        let value = match self.spreadsheet.selection_stats() {
            Some(st) => json!({
                "count": st.count,
                "numeric": st.numeric,
                "sum": st.sum,
                "average": st.average,
                "max": st.max,
                "min": st.min
            }),
            None => Value::Null,
        };
        Ok(value.to_string())
    }

    pub fn sheet_color_choices(&self) -> Result<String, DocoraError> {
        self.require_spreadsheet()?;
        let cc = self.spreadsheet.color_choices();
        let map_swatch = |s: &gridcraft::Swatch| {
            json!({
                "color": s.color,
                "hex": argb_to_hex(s.argb),
                "argb": s.argb
            })
        };
        Ok(json!({
            "theme": cc.theme.iter().map(|row| row.iter().map(map_swatch).collect::<Vec<_>>()).collect::<Vec<_>>(),
            "standard": cc.standard.iter().map(map_swatch).collect::<Vec<_>>()
        })
        .to_string())
    }

    pub fn sheet_filter_column(&self, row: u32, col: u32) -> Result<String, DocoraError> {
        self.require_spreadsheet()?;
        let values = self.spreadsheet.filter_column(row, col);
        let list = values
            .into_iter()
            .map(|v| json!({ "text": v.text, "shown": v.shown }))
            .collect::<Vec<_>>();
        Ok(Value::Array(list).to_string())
    }

    pub fn sheet_objects(&self) -> Result<String, DocoraError> {
        self.require_spreadsheet()?;
        let objects = self.spreadsheet.objects();
        let list = objects
            .into_iter()
            .map(|o| {
                json!({
                    "kind": o.kind,
                    "index": o.index,
                    "id": o.id,
                    "x": o.x,
                    "y": o.y,
                    "width": o.width,
                    "height": o.height,
                    "shape": o.shape,
                    "fill": o.fill.map(argb_to_color_hex),
                    "line": o.line.map(argb_to_color_hex),
                    "text": o.text,
                    "alt": o.alt,
                    "rotation": o.rotation,
                    "flipH": o.flip_h,
                    "flipV": o.flip_v,
                    "preset": o.preset,
                    "decorative": o.decorative
                })
            })
            .collect::<Vec<_>>();
        Ok(Value::Array(list).to_string())
    }

    pub fn sheet_chart_prims(
        &self,
        index: u32,
        width: f32,
        height: f32,
    ) -> Result<String, DocoraError> {
        self.require_spreadsheet()?;
        let prims = self.spreadsheet.chart_prims(index, width, height);
        let list = prims.into_iter().map(chart_prim_json).collect::<Vec<_>>();
        Ok(Value::Array(list).to_string())
    }

    pub fn sheet_export_pdf_bytes(&self, args_json: String) -> Result<Vec<u8>, DocoraError> {
        self.require_spreadsheet()?;
        let mut params: Value = if args_json.trim().is_empty() {
            json!({})
        } else {
            serde_json::from_str(&args_json)
                .map_err(|error| DocoraError::Document(error.to_string()))?
        };
        if let Some(obj) = params.as_object_mut() {
            obj.remove("path");
        }
        let raw = self
            .spreadsheet
            .execute("file.exportPdf".into(), params.to_string())
            .map_err(map_grid_error)?;
        let out: Value = serde_json::from_str(&raw)
            .map_err(|error| DocoraError::Document(error.to_string()))?;
        let encoded = out
            .get("base64")
            .and_then(Value::as_str)
            .ok_or_else(|| DocoraError::Document("PDF export did not return base64 bytes".into()))?;
        decode_base64(encoded)
    }

    /// Return PDF outline / bookmarks as JSON.
    pub fn pdf_outline(&self) -> Result<String, DocoraError> {
        let ActiveDocument::Pdf(document) = self.active_document()? else {
            return Ok("[]".to_string());
        };
        let entries = self.pdf.outline(document).map_err(document_error)?;
        let list = entries
            .into_iter()
            .map(|entry| {
                json!({
                    "title": entry.title,
                    "level": entry.level,
                    "page": entry.page,
                    "children": entry.children
                })
            })
            .collect::<Vec<_>>();
        Ok(Value::Array(list).to_string())
    }

    /// Return PDF comments / annotations as JSON.
    pub fn pdf_comments(&self) -> Result<String, DocoraError> {
        let ActiveDocument::Pdf(document) = self.active_document()? else {
            return Ok("[]".to_string());
        };
        let comments = self.pdf.comments(document).map_err(document_error)?;
        let list = comments
            .into_iter()
            .map(|item| {
                json!({
                    "page": item.page,
                    "index": item.index,
                    "subtype": item.subtype,
                    "kind": item.kind,
                    "author": item.author,
                    "contents": item.contents,
                    "modified": item.modified
                })
            })
            .collect::<Vec<_>>();
        Ok(Value::Array(list).to_string())
    }

    /// Search a single PDF page and return matching contexts and bounding rects as JSON.
    pub fn pdf_find_in_page(&self, page: u32, query: String) -> Result<String, DocoraError> {
        let ActiveDocument::Pdf(document) = self.active_document()? else {
            return Ok("[]".to_string());
        };
        let hits = self
            .pdf
            .find_in_page(document, page, query, false, false)
            .map_err(document_error)?;
        let list = hits
            .into_iter()
            .map(|hit| {
                json!({
                    "page": hit.range.page,
                    "start": hit.range.start,
                    "end": hit.range.end,
                    "context": hit.context,
                    "rects": hit.rects
                })
            })
            .collect::<Vec<_>>();
        Ok(Value::Array(list).to_string())
    }

    /// Return live document state (undo/redo availability, dirty flag) as JSON.
    pub fn document_info(&self) -> Result<String, DocoraError> {
        match self.active_document()? {
            ActiveDocument::Pdf(document) => {
                let info = self.pdf.document(document).map_err(document_error)?;
                Ok(json!({
                    "format": "pdf",
                    "pages": info.pages.len(),
                    "dirty": info.dirty,
                    "undo": info.undo,
                    "redo": info.redo
                })
                .to_string())
            }
            ActiveDocument::Word => {
                let info = self.word.document_info();
                Ok(word_document_info_json(&info).to_string())
            }
            ActiveDocument::Spreadsheet => {
                let info = self.spreadsheet.info();
                Ok(json!({
                    "format": "spreadsheet",
                    "dirty": info.dirty,
                    "canUndo": info.can_undo,
                    "canRedo": info.can_redo,
                    "undoLabel": info.undo_label,
                    "redoLabel": info.redo_label
                })
                .to_string())
            }
        }
    }

    /// Place the caret in a Word document at (x, y) on a page and return nearby text.
    pub fn word_tap(&self, page: u32, x: f32, y: f32) -> Result<String, DocoraError> {
        if !matches!(self.active_document()?, ActiveDocument::Word) {
            return Err(DocoraError::Document("The active document is not a Word document".into()));
        }
        self.word.tap(page, x, y, false).map_err(document_error)?;
        let around = self.word.text_around(160, 160);
        Ok(json!({
            "before": around.before,
            "after": around.after
        })
        .to_string())
    }

    /// Return PDF page dimensions (points, displayed orientation) as JSON.
    pub fn pdf_page_sizes(&self) -> Result<String, DocoraError> {
        let ActiveDocument::Pdf(document) = self.active_document()? else {
            return Ok("[]".to_string());
        };
        let info = self.pdf.document(document).map_err(document_error)?;
        let list = info
            .pages
            .into_iter()
            .map(|p| {
                json!({
                    "width": p.width,
                    "height": p.height,
                    "rotation": p.rotation
                })
            })
            .collect::<Vec<_>>();
        Ok(Value::Array(list).to_string())
    }

    /// Select text between two page-point positions (points, top-left origin) and return text + line rects.
    pub fn pdf_select_drag(
        &self,
        page: u32,
        start_x: f32,
        start_y: f32,
        end_x: f32,
        end_y: f32,
    ) -> Result<String, DocoraError> {
        let ActiveDocument::Pdf(document) = self.active_document()? else {
            return Ok("null".to_string());
        };
        let Some(a) = self.pdf.nearest_glyph(document, page, start_x, start_y).map_err(document_error)? else {
            return Ok("null".to_string());
        };
        let Some(b) = self.pdf.nearest_glyph(document, page, end_x, end_y).map_err(document_error)? else {
            return Ok("null".to_string());
        };
        let range = pdfcraft::TextRange {
            page,
            start: a.min(b),
            end: a.max(b).saturating_add(1),
        };
        let rects = self.pdf.text_rects(document, range.clone()).map_err(document_error)?;
        let text = self.pdf.text_of(document, range).map_err(document_error)?;
        Ok(json!({
            "page": page,
            "text": text,
            "rects": rects
        })
        .to_string())
    }

    /// Select the word at (x, y) in PDF page points and return its text and line rects.
    pub fn pdf_word_at(&self, page: u32, x: f32, y: f32) -> Result<String, DocoraError> {
        let ActiveDocument::Pdf(document) = self.active_document()? else {
            return Ok("null".to_string());
        };
        let Some(range) = self.pdf.word_at(document, page, x, y, 12.0).map_err(document_error)? else {
            return Ok("null".to_string());
        };
        let rects = self.pdf.text_rects(document, range.clone()).map_err(document_error)?;
        let text = self.pdf.text_of(document, range).map_err(document_error)?;
        Ok(json!({
            "page": page,
            "text": text,
            "rects": rects
        })
        .to_string())
    }

    /// Return plain text of a single PDF page (for Read Aloud and quick copy).
    pub fn pdf_plain_text(&self, page: u32) -> Result<String, DocoraError> {
        let ActiveDocument::Pdf(document) = self.active_document()? else {
            return Ok(String::new());
        };
        self.pdf.page_plain_text(document, page).map_err(document_error)
    }

    pub fn pdf_widgets(&self, page: u32) -> Result<String, DocoraError> {
        let ActiveDocument::Pdf(document) = self.active_document()? else {
            return Ok("[]".to_string());
        };
        let widgets = self.pdf.widgets(document).map_err(map_pdf_error)?;
        let list = widgets
            .into_iter()
            .filter(|w| w.page == page)
            .map(|w| {
                let options = w
                    .options
                    .chunks(2)
                    .map(|pair| {
                        let export = pair.first().cloned().unwrap_or_default();
                        let label = pair.get(1).cloned().unwrap_or_else(|| export.clone());
                        json!({ "export": export, "label": label })
                    })
                    .collect::<Vec<_>>();
                json!({
                    "field": w.field,
                    "kind": w.kind,
                    "page": w.page,
                    "rect": w.rect,
                    "export": w.export,
                    "on": w.on,
                    "value": w.value,
                    "options": options,
                    "readOnly": w.read_only,
                    "multiline": w.multiline,
                    "password": w.password,
                    "maxLength": w.max_length,
                    "editable": w.editable,
                    "multiSelect": w.multi_select
                })
            })
            .collect::<Vec<_>>();
        Ok(Value::Array(list).to_string())
    }

    pub fn word_new(&self, template: String) -> Result<String, DocoraError> {
        let info = self.word.new_document(template).map_err(map_word_error)?;
        *self.active.lock().unwrap_or_else(|e| e.into_inner()) = Some(ActiveDocument::Word);
        Ok(word_open_json(&info).to_string())
    }

    pub fn word_set_view(&self, mode: String, width: f32) -> Result<String, DocoraError> {
        self.require_word()?;
        let info = self.word.set_view(mode, width).map_err(map_word_error)?;
        Ok(word_document_info_json(&info).to_string())
    }

    pub fn word_set_dark(&self, dark: bool) -> Result<(), DocoraError> {
        self.require_word()?;
        self.word.set_dark(dark);
        Ok(())
    }

    pub fn word_export_bytes(&self, name: String) -> Result<Vec<u8>, DocoraError> {
        self.require_word()?;
        self.word.export_bytes(name).map_err(map_word_error)
    }

    pub fn word_tap_at(
        &self,
        page: u32,
        x: f32,
        y: f32,
        extend: bool,
    ) -> Result<String, DocoraError> {
        self.require_word()?;
        self.word.tap(page, x, y, extend).map_err(map_word_error)?;
        let view = self.word.selection_view();
        let around = self.word.text_around(160, 160);
        let mut out = word_selection_view_json(&view);
        if let Some(obj) = out.as_object_mut() {
            obj.insert(
                "textAround".into(),
                json!({
                    "before": around.before,
                    "selected": around.selected,
                    "after": around.after
                }),
            );
        }
        Ok(out.to_string())
    }

    pub fn word_select_at(
        &self,
        page: u32,
        x: f32,
        y: f32,
        unit: String,
    ) -> Result<String, DocoraError> {
        self.require_word()?;
        self.word
            .select_at(page, x, y, unit)
            .map_err(map_word_error)?;
        Ok(word_selection_view_json(&self.word.selection_view()).to_string())
    }

    pub fn word_set_selection_end(
        &self,
        end: String,
        page: u32,
        x: f32,
        y: f32,
    ) -> Result<String, DocoraError> {
        self.require_word()?;
        self.word
            .set_selection_end(end, page, x, y)
            .map_err(map_word_error)?;
        Ok(word_selection_view_json(&self.word.selection_view()).to_string())
    }

    pub fn word_selection_view(&self) -> Result<String, DocoraError> {
        self.require_word()?;
        Ok(word_selection_view_json(&self.word.selection_view()).to_string())
    }

    pub fn word_type_text(&self, text: String) -> Result<String, DocoraError> {
        self.require_word()?;
        self.word.type_text(text).map_err(map_word_error)?;
        Ok(word_selection_view_json(&self.word.selection_view()).to_string())
    }

    pub fn word_delete_around(&self, before: u32, after: u32) -> Result<String, DocoraError> {
        self.require_word()?;
        self.word
            .delete_around(before, after)
            .map_err(map_word_error)?;
        Ok(word_selection_view_json(&self.word.selection_view()).to_string())
    }

    pub fn word_text_around(&self, before: u32, after: u32) -> Result<String, DocoraError> {
        self.require_word()?;
        let around = self.word.text_around(before, after);
        Ok(json!({
            "before": around.before,
            "selected": around.selected,
            "after": around.after
        })
        .to_string())
    }

    pub fn word_run_shortcut(&self, combo: String) -> Result<String, DocoraError> {
        self.require_word()?;
        let handled = self.word.run_shortcut(combo).map_err(map_word_error)?;
        Ok(json!({
            "handled": handled,
            "selection": word_selection_view_json(&self.word.selection_view())
        })
        .to_string())
    }

    pub fn word_format_state(&self) -> Result<String, DocoraError> {
        self.require_word()?;
        let st = self.word.format_state();
        Ok(json!({
            "font": st.font,
            "size": st.size,
            "bold": st.bold,
            "italic": st.italic,
            "underline": st.underline,
            "strikethrough": st.strikethrough,
            "subscript": st.subscript,
            "superscript": st.superscript,
            "color": st.color,
            "highlight": st.highlight,
            "styleName": st.style_name,
            "align": st.align,
            "rtl": st.rtl,
            "bullets": st.bullets,
            "numbering": st.numbering,
            "multilevel": st.multilevel,
            "lineSpacing": st.line_spacing,
            "spaceBefore": st.space_before,
            "spaceAfter": st.space_after,
            "firstLine": st.first_line,
            "inTable": st.in_table,
            "object": st.object,
            "objectInline": st.object_inline,
            "objectIcon": st.object_icon,
            "story": st.story,
            "cellValign": st.cell_valign,
            "noteHere": st.note_here
        })
        .to_string())
    }

    pub fn word_color_choices(&self) -> Result<String, DocoraError> {
        self.require_word()?;
        let cc = self.word.color_choices();
        let swatch = |s: &wordcraft::Swatch| {
            json!({
                "name": s.name,
                "hex": format!("#{}", s.hex),
                "label": s.label
            })
        };
        Ok(json!({
            "theme": cc.theme.iter().map(|row| row.iter().map(swatch).collect::<Vec<_>>()).collect::<Vec<_>>(),
            "standard": cc.standard.iter().map(swatch).collect::<Vec<_>>(),
            "highlights": cc.highlights.iter().map(swatch).collect::<Vec<_>>()
        })
        .to_string())
    }

    pub fn word_page_setup(&self) -> Result<String, DocoraError> {
        self.require_word()?;
        let ps = self.word.page_setup();
        Ok(json!({
            "width": ps.width,
            "height": ps.height,
            "landscape": ps.landscape,
            "marginTop": ps.margin_top,
            "marginBottom": ps.margin_bottom,
            "marginLeft": ps.margin_left,
            "marginRight": ps.margin_right
        })
        .to_string())
    }

    pub fn word_review_state(&self) -> Result<String, DocoraError> {
        self.require_word()?;
        let rs = self.word.review_state();
        Ok(json!({
            "trackChanges": rs.track_changes,
            "showMarkup": rs.show_markup,
            "markup": rs.markup,
            "comments": rs.comments,
            "revisions": rs.revisions,
            "commentHere": rs.comment_here
        })
        .to_string())
    }

    pub fn word_find_view(&self) -> Result<String, DocoraError> {
        self.require_word()?;
        let fv = self.word.find_view();
        Ok(json!({
            "count": fv.count,
            "current": fv.current,
            "matches": fv.matches.into_iter().map(page_rect_json).collect::<Vec<_>>(),
            "currentRects": fv.current_rects.into_iter().map(page_rect_json).collect::<Vec<_>>(),
            "currentLines": fv.current_lines.into_iter().map(page_rect_json).collect::<Vec<_>>()
        })
        .to_string())
    }

    pub fn word_clear_find(&self) -> Result<(), DocoraError> {
        self.require_word()?;
        self.word.clear_find();
        Ok(())
    }

    pub fn word_plain_text(&self) -> Result<String, DocoraError> {
        self.require_word()?;
        let bytes = self.word.export_bytes("doc.txt".into()).map_err(map_word_error)?;
        Ok(String::from_utf8_lossy(&bytes).into_owned())
    }
}

impl DocoraSession {
    fn active_document(&self) -> Result<ActiveDocument, DocoraError> {
        self.active
            .lock()
            .unwrap_or_else(|error| error.into_inner())
            .as_ref()
            .copied()
            .ok_or(DocoraError::NoDocument)
    }

    fn require_word(&self) -> Result<(), DocoraError> {
        if !matches!(self.active_document()?, ActiveDocument::Word) {
            return Err(DocoraError::Document(
                "The active document is not a Word document".into(),
            ));
        }
        Ok(())
    }

    fn require_spreadsheet(&self) -> Result<(), DocoraError> {
        if !matches!(self.active_document()?, ActiveDocument::Spreadsheet) {
            return Err(DocoraError::Document(
                "The active document is not a spreadsheet".into(),
            ));
        }
        Ok(())
    }
}

fn document_error(error: impl std::fmt::Display) -> DocoraError {
    DocoraError::Document(error.to_string())
}

fn map_pdf_error(error: pdfcraft::MobileError) -> DocoraError {
    match error {
        pdfcraft::MobileError::NeedsPassword => DocoraError::NeedsPassword,
        pdfcraft::MobileError::WrongPassword => DocoraError::WrongPassword,
        other => DocoraError::Document(other.to_string()),
    }
}

fn map_word_error(error: wordcraft::MobileError) -> DocoraError {
    match error {
        wordcraft::MobileError::NeedsPassword => DocoraError::NeedsPassword,
        wordcraft::MobileError::WrongPassword => DocoraError::WrongPassword,
        other => DocoraError::Document(other.to_string()),
    }
}

fn map_grid_error(error: gridcraft::MobileError) -> DocoraError {
    match error {
        gridcraft::MobileError::NeedsPassword => DocoraError::NeedsPassword,
        gridcraft::MobileError::WrongPassword => DocoraError::WrongPassword,
        other => DocoraError::Document(other.to_string()),
    }
}

fn argb_to_hex(argb: i32) -> String {
    format!("#{:06X}", (argb as u32) & 0x00FF_FFFF)
}

fn argb_to_color_hex(argb: i32) -> String {
    let raw = argb as u32;
    let alpha = (raw >> 24) & 0xFF;
    if alpha == 0xFF {
        format!("#{:06X}", raw & 0x00FF_FFFF)
    } else {
        format!("#{:08X}", raw)
    }
}

fn stroke_name(stroke: gridcraft::Stroke) -> &'static str {
    match stroke {
        gridcraft::Stroke::Thin => "thin",
        gridcraft::Stroke::Medium => "medium",
        gridcraft::Stroke::Thick => "thick",
        gridcraft::Stroke::Dashed => "dashed",
        gridcraft::Stroke::Dotted => "dotted",
        gridcraft::Stroke::Double => "double",
        gridcraft::Stroke::Hair => "hair",
        gridcraft::Stroke::MediumDashed => "mediumDashed",
        gridcraft::Stroke::DashDot => "dashDot",
        gridcraft::Stroke::MediumDashDot => "mediumDashDot",
        gridcraft::Stroke::DashDotDot => "dashDotDot",
        gridcraft::Stroke::MediumDashDotDot => "mediumDashDotDot",
        gridcraft::Stroke::SlantDashDot => "slantDashDot",
    }
}

fn edge_json(edge: Option<gridcraft::Edge>) -> Value {
    match edge {
        Some(e) => json!({
            "stroke": stroke_name(e.stroke),
            "color": argb_to_hex(e.color)
        }),
        None => Value::Null,
    }
}

fn across_name(across: gridcraft::Across) -> &'static str {
    match across {
        gridcraft::Across::General => "general",
        gridcraft::Across::Left => "left",
        gridcraft::Across::Center => "center",
        gridcraft::Across::Right => "right",
        gridcraft::Across::Fill => "fill",
        gridcraft::Across::Justify => "justify",
        gridcraft::Across::CenterAcross => "centerAcross",
        gridcraft::Across::Distributed => "distributed",
    }
}

fn down_name(down: gridcraft::Down) -> &'static str {
    match down {
        gridcraft::Down::Top => "top",
        gridcraft::Down::Center => "center",
        gridcraft::Down::Bottom => "bottom",
        gridcraft::Down::Justify => "justify",
        gridcraft::Down::Distributed => "distributed",
    }
}

fn text_anchor_name(anchor: gridcraft::TextAnchor) -> &'static str {
    match anchor {
        gridcraft::TextAnchor::Start => "start",
        gridcraft::TextAnchor::Middle => "middle",
        gridcraft::TextAnchor::End => "end",
    }
}

fn cell_range_json(r: &gridcraft::CellRange) -> Value {
    json!({
        "firstRow": r.first_row,
        "firstCol": r.first_col,
        "lastRow": r.last_row,
        "lastCol": r.last_col
    })
}

fn normalized_range(r1: u32, c1: u32, r2: u32, c2: u32) -> gridcraft::CellRange {
    gridcraft::CellRange {
        first_row: r1.min(r2),
        first_col: c1.min(c2),
        last_row: r1.max(r2),
        last_col: c1.max(c2),
    }
}

fn grid_selection_json(sel: &gridcraft::SelectionView) -> Value {
    json!({
        "activeRow": sel.active_row,
        "activeCol": sel.active_col,
        "ranges": sel.ranges.iter().map(cell_range_json).collect::<Vec<_>>(),
        "nameBox": sel.name_box,
        "formula": sel.formula,
        "editable": sel.editable
    })
}

fn chart_prim_json(prim: gridcraft::ChartPrim) -> Value {
    match prim {
        gridcraft::ChartPrim::Rect {
            x,
            y,
            w,
            h,
            fill,
            stroke,
            stroke_width,
            radius,
        } => json!({
            "type": "rect",
            "x": x,
            "y": y,
            "w": w,
            "h": h,
            "fill": fill.map(argb_to_color_hex),
            "stroke": stroke.map(argb_to_color_hex),
            "strokeWidth": stroke_width,
            "radius": radius
        }),
        gridcraft::ChartPrim::Line {
            points,
            color,
            width,
            dash,
        } => json!({
            "type": "line",
            "points": points,
            "color": argb_to_color_hex(color),
            "width": width,
            "dash": dash
        }),
        gridcraft::ChartPrim::Polygon {
            points,
            fill,
            stroke,
            stroke_width,
        } => json!({
            "type": "polygon",
            "points": points,
            "fill": argb_to_color_hex(fill),
            "stroke": stroke.map(argb_to_color_hex),
            "strokeWidth": stroke_width
        }),
        gridcraft::ChartPrim::Wedge {
            cx,
            cy,
            r_outer,
            r_inner,
            a0,
            a1,
            fill,
            stroke,
            stroke_width,
        } => json!({
            "type": "wedge",
            "cx": cx,
            "cy": cy,
            "rOuter": r_outer,
            "rInner": r_inner,
            "a0": a0,
            "a1": a1,
            "fill": argb_to_color_hex(fill),
            "stroke": stroke.map(argb_to_color_hex),
            "strokeWidth": stroke_width
        }),
        gridcraft::ChartPrim::Circle {
            cx,
            cy,
            r,
            fill,
            stroke,
            stroke_width,
        } => json!({
            "type": "circle",
            "cx": cx,
            "cy": cy,
            "r": r,
            "fill": fill.map(argb_to_color_hex),
            "stroke": stroke.map(argb_to_color_hex),
            "strokeWidth": stroke_width
        }),
        gridcraft::ChartPrim::Text {
            x,
            y,
            text,
            size,
            color,
            bold,
            across,
            down,
            rotation,
        } => json!({
            "type": "text",
            "x": x,
            "y": y,
            "text": text,
            "size": size,
            "color": argb_to_color_hex(color),
            "bold": bold,
            "across": text_anchor_name(across),
            "down": text_anchor_name(down),
            "rotation": rotation
        }),
    }
}

fn word_pages_json(pages: &[wordcraft::PageSize]) -> Vec<Value> {
    pages
        .iter()
        .map(|p| {
            json!({
                "width": p.width,
                "height": p.height,
                "markup": p.markup
            })
        })
        .collect()
}

fn word_open_json(info: &wordcraft::DocumentInfo) -> Value {
    json!({
        "format": "word",
        "pages": info.pages.len(),
        "pageSizes": word_pages_json(&info.pages),
        "revision": info.revision,
        "dirty": info.dirty,
        "canUndo": info.can_undo,
        "canRedo": info.can_redo,
        "undoLabel": info.undo_label,
        "redoLabel": info.redo_label
    })
}

fn word_document_info_json(info: &wordcraft::DocumentInfo) -> Value {
    json!({
        "format": "word",
        "pageCount": info.pages.len(),
        "pages": word_pages_json(&info.pages),
        "revision": info.revision,
        "dirty": info.dirty,
        "canUndo": info.can_undo,
        "canRedo": info.can_redo,
        "undoLabel": info.undo_label,
        "redoLabel": info.redo_label
    })
}

fn caret_box_json(c: wordcraft::CaretBox) -> Value {
    json!({
        "page": c.page,
        "x": c.x,
        "top": c.top,
        "height": c.height,
        "width": c.width
    })
}

fn page_rect_json(r: wordcraft::PageRect) -> Value {
    json!({
        "page": r.page,
        "x": r.x,
        "y": r.y,
        "width": r.width,
        "height": r.height
    })
}

fn word_selection_view_json(view: &wordcraft::SelectionView) -> Value {
    json!({
        "collapsed": view.collapsed,
        "focus": view.focus.map(caret_box_json),
        "anchor": view.anchor.map(caret_box_json),
        "rects": view.rects.iter().copied().map(page_rect_json).collect::<Vec<_>>(),
        "objectFrame": view.object_frame.map(page_rect_json),
        "equation": view.equation.map(page_rect_json)
    })
}

fn decode_base64(input: &str) -> Result<Vec<u8>, DocoraError> {
    let mut out = Vec::with_capacity((input.len() * 3) / 4);
    let mut buf: u32 = 0;
    let mut bits: u8 = 0;
    let mut saw_pad = false;
    for byte in input.bytes() {
        if byte.is_ascii_whitespace() {
            continue;
        }
        if byte == b'=' {
            saw_pad = true;
            continue;
        }
        if saw_pad {
            return Err(DocoraError::Document("Invalid base64 padding".into()));
        }
        let val = match byte {
            b'A'..=b'Z' => byte - b'A',
            b'a'..=b'z' => byte - b'a' + 26,
            b'0'..=b'9' => byte - b'0' + 52,
            b'+' => 62,
            b'/' => 63,
            _ => return Err(DocoraError::Document("Invalid base64 character".into())),
        };
        buf = (buf << 6) | u32::from(val);
        bits += 6;
        if bits >= 8 {
            bits -= 8;
            out.push(((buf >> bits) & 0xFF) as u8);
        }
    }
    Ok(out)
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn routes_supported_extensions() {
        assert_eq!(DocumentFormat::from_path("/docs/report.PDF").unwrap(), DocumentFormat::Pdf);
        assert_eq!(DocumentFormat::from_path("/docs/letter.docx").unwrap(), DocumentFormat::Word);
        assert_eq!(
            DocumentFormat::from_path("/docs/budget.xlsx").unwrap(),
            DocumentFormat::Spreadsheet
        );
    }

    #[test]
    fn rejects_unknown_extensions() {
        assert!(DocumentFormat::from_path("/docs/archive.zip").is_err());
        assert!(DocumentFormat::from_path("/docs/no-extension").is_err());
    }

    #[test]
    fn formats_argb_colors_as_hex() {
        assert_eq!(argb_to_hex(0xFF1A_2B3Cu32 as i32), "#1A2B3C");
        assert_eq!(argb_to_hex(0x00FF_00FFu32 as i32), "#FF00FF");
        assert_eq!(argb_to_color_hex(0xFF1A_2B3Cu32 as i32), "#1A2B3C");
        assert_eq!(argb_to_color_hex(0x801A_2B3Cu32 as i32), "#801A2B3C");
    }

    #[test]
    fn formats_borders_and_ranges() {
        let edge = edge_json(Some(gridcraft::Edge {
            stroke: gridcraft::Stroke::MediumDashDot,
            color: 0xFFAA_BBCCu32 as i32,
        }));
        assert_eq!(edge["stroke"], "mediumDashDot");
        assert_eq!(edge["color"], "#AABBCC");
        assert_eq!(edge_json(None), Value::Null);

        let r = normalized_range(5, 8, 2, 1);
        assert_eq!(
            r,
            gridcraft::CellRange {
                first_row: 2,
                first_col: 1,
                last_row: 5,
                last_col: 8,
            }
        );
    }

    #[test]
    fn decodes_base64_payloads() {
        assert_eq!(decode_base64("").unwrap(), Vec::<u8>::new());
        assert_eq!(decode_base64("SGVsbG8=").unwrap(), b"Hello");
        assert_eq!(decode_base64("SGVsbG8h\n").unwrap(), b"Hello!");
        assert_eq!(decode_base64("YQ==").unwrap(), b"a");
        assert!(decode_base64("SGVsbG8=A").is_err());
        assert!(decode_base64("SGVsbG8?").is_err());
    }

    #[test]
    fn word_session_roundtrip() {
        let session = DocoraSession::new();
        let opened: Value = serde_json::from_str(&session.word_new("blank".into()).unwrap()).unwrap();
        assert_eq!(opened["format"], "word");
        assert_eq!(opened["pages"], 1);

        session.word_type_text("Hello Docora".into()).unwrap();
        assert!(session.word_plain_text().unwrap().contains("Hello Docora"));

        let info: Value = serde_json::from_str(&session.document_info().unwrap()).unwrap();
        assert_eq!(info["format"], "word");
        assert_eq!(info["canUndo"], true);
        assert!(info["pages"].is_array());
    }
}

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
        if !std::path::Path::new(&path).is_absolute() {
            return Err(DocoraError::Document(
                "The document path must be absolute".into(),
            ));
        }

        let format = DocumentFormat::from_path(&path)?;
        let metadata = match format {
            DocumentFormat::Pdf => {
                let info = self.pdf.open(path, None).map_err(document_error)?;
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
                let info = self.word.open(path, None).map_err(document_error)?;
                *self.active.lock().unwrap_or_else(|e| e.into_inner()) =
                    Some(ActiveDocument::Word);
                json!({
                    "format": "word",
                    "pages": info.pages.len(),
                    "revision": info.revision,
                    "dirty": info.dirty
                })
            }
            DocumentFormat::Spreadsheet => {
                let info = self.spreadsheet.open(path, None).map_err(document_error)?;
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
        if !matches!(self.active_document()?, ActiveDocument::Spreadsheet) {
            return Err(DocoraError::Document(
                "The active document is not a spreadsheet".into(),
            ));
        }
        let row_count = u64::from(last_row).saturating_sub(u64::from(first_row)).saturating_add(1);
        let column_count = u64::from(last_column).saturating_sub(u64::from(first_column)).saturating_add(1);
        if last_row < first_row
            || last_column < first_column
            || row_count.saturating_mul(column_count) > 2_000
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
                json!({
                    "row": cell.row,
                    "column": cell.col,
                    "text": cell.text,
                    "color": cell.color,
                    "fill": cell.fill,
                    "font": cell.font,
                    "size": cell.size,
                    "bold": cell.bold,
                    "italic": cell.italic,
                    "wrap": cell.wrap,
                    "numeric": cell.numeric
                })
            })
            .collect::<Vec<_>>();

        Ok(json!({
            "sheet": view.sheet,
            "revision": view.revision,
            "rows": rows,
            "columns": columns,
            "cells": cells
        })
        .to_string())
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
}

fn document_error(error: impl std::fmt::Display) -> DocoraError {
    DocoraError::Document(error.to_string())
}

#[cfg(test)]
mod tests {
    use super::DocumentFormat;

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
}

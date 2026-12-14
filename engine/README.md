# Native engines

Docora links pinned Android mobile libraries from PdfCraft, WordCraft and GridCraft through Cargo Git dependencies. Each upstream project retains its own workspace and lockfile.

- PdfCraft: PDF open, render, page metadata and PDF automation commands.
- WordCraft: DOCX/ODT/RTF/text open, render, edit commands and export.
- GridCraft: XLSX/ODS/CSV open, cell viewport, edit commands and save.

The wrapper exposes a small format-neutral API to Kotlin using UniFFI. Upstream revisions are pinned in `Cargo.toml`; update them deliberately and review their licenses before changing pins.

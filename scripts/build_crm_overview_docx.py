from datetime import date
from pathlib import Path
import re

from docx import Document
from docx.enum.section import WD_SECTION
from docx.enum.table import WD_ALIGN_VERTICAL
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Cm, Inches, Pt, RGBColor


ROOT = Path("/Users/lijiahao/Desktop/Customer Management")
MD_PATH = ROOT / "docs" / "crm-system-overview.md"
OUT_PATH = ROOT / "out" / "客户关系管理系统建设汇报材料.docx"

TITLE = "客户关系管理系统建设汇报材料"
SUBTITLE = "销售部门客户资产沉淀与项目机会管理方案（讨论稿）"
DOC_DATE = "2026-06-18"

PAGE_WIDTH_DXA = 12240
CONTENT_WIDTH_DXA = 9360
TABLE_INDENT_DXA = 120
CELL_MARGIN_DXA = {"top": 100, "bottom": 100, "start": 140, "end": 140}

BLUE = RGBColor(46, 116, 181)
DARK_BLUE = RGBColor(31, 77, 120)
INK = RGBColor(34, 34, 34)
MUTED = RGBColor(102, 102, 102)
LIGHT_FILL = "F2F4F7"
PALE_BLUE = "E8EEF5"
BORDER = "D9E2EC"


def set_run_font(run, size=None, bold=None, italic=None, color=None, east_asia="Microsoft YaHei", latin="Calibri"):
    run.font.name = latin
    run._element.rPr.rFonts.set(qn("w:ascii"), latin)
    run._element.rPr.rFonts.set(qn("w:hAnsi"), latin)
    run._element.rPr.rFonts.set(qn("w:eastAsia"), east_asia)
    if size is not None:
        run.font.size = Pt(size)
    if bold is not None:
        run.bold = bold
    if italic is not None:
        run.italic = italic
    if color is not None:
        run.font.color.rgb = color


def configure_paragraph(paragraph, before=0, after=6, line=1.10, left_indent=None, first_line_indent=None):
    fmt = paragraph.paragraph_format
    fmt.space_before = Pt(before)
    fmt.space_after = Pt(after)
    fmt.line_spacing = line
    if left_indent is not None:
        fmt.left_indent = Inches(left_indent)
    if first_line_indent is not None:
        fmt.first_line_indent = Inches(first_line_indent)


def shade_cell(cell, fill):
    tc_pr = cell._tc.get_or_add_tcPr()
    shd = tc_pr.find(qn("w:shd"))
    if shd is None:
        shd = OxmlElement("w:shd")
        tc_pr.append(shd)
    shd.set(qn("w:fill"), fill)


def set_cell_margins(cell, margins=CELL_MARGIN_DXA):
    tc_pr = cell._tc.get_or_add_tcPr()
    tc_mar = tc_pr.find(qn("w:tcMar"))
    if tc_mar is None:
        tc_mar = OxmlElement("w:tcMar")
        tc_pr.append(tc_mar)
    for side, value in margins.items():
        node = tc_mar.find(qn(f"w:{side}"))
        if node is None:
            node = OxmlElement(f"w:{side}")
            tc_mar.append(node)
        node.set(qn("w:w"), str(value))
        node.set(qn("w:type"), "dxa")


def set_cell_width(cell, width_dxa):
    tc_pr = cell._tc.get_or_add_tcPr()
    tc_w = tc_pr.find(qn("w:tcW"))
    if tc_w is None:
        tc_w = OxmlElement("w:tcW")
        tc_pr.append(tc_w)
    tc_w.set(qn("w:w"), str(width_dxa))
    tc_w.set(qn("w:type"), "dxa")


def set_table_geometry(table, widths_dxa, indent_dxa=TABLE_INDENT_DXA):
    tbl = table._tbl
    tbl_pr = tbl.tblPr

    tbl_w = tbl_pr.find(qn("w:tblW"))
    if tbl_w is None:
        tbl_w = OxmlElement("w:tblW")
        tbl_pr.append(tbl_w)
    tbl_w.set(qn("w:w"), str(sum(widths_dxa)))
    tbl_w.set(qn("w:type"), "dxa")

    tbl_ind = tbl_pr.find(qn("w:tblInd"))
    if tbl_ind is None:
        tbl_ind = OxmlElement("w:tblInd")
        tbl_pr.append(tbl_ind)
    tbl_ind.set(qn("w:w"), str(indent_dxa))
    tbl_ind.set(qn("w:type"), "dxa")

    tbl_layout = tbl_pr.find(qn("w:tblLayout"))
    if tbl_layout is None:
        tbl_layout = OxmlElement("w:tblLayout")
        tbl_pr.append(tbl_layout)
    tbl_layout.set(qn("w:type"), "fixed")

    tbl_grid = tbl.tblGrid
    if tbl_grid is None:
        tbl_grid = OxmlElement("w:tblGrid")
        tbl.insert(0, tbl_grid)
    for child in list(tbl_grid):
        tbl_grid.remove(child)
    for width in widths_dxa:
        grid_col = OxmlElement("w:gridCol")
        grid_col.set(qn("w:w"), str(width))
        tbl_grid.append(grid_col)

    for row in table.rows:
        for idx, cell in enumerate(row.cells):
            width = widths_dxa[min(idx, len(widths_dxa) - 1)]
            set_cell_width(cell, width)
            set_cell_margins(cell)
            cell.vertical_alignment = WD_ALIGN_VERTICAL.CENTER


def set_table_borders(table, color=BORDER):
    tbl_pr = table._tbl.tblPr
    borders = tbl_pr.find(qn("w:tblBorders"))
    if borders is None:
        borders = OxmlElement("w:tblBorders")
        tbl_pr.append(borders)
    for edge in ("top", "left", "bottom", "right", "insideH", "insideV"):
        tag = borders.find(qn(f"w:{edge}"))
        if tag is None:
            tag = OxmlElement(f"w:{edge}")
            borders.append(tag)
        tag.set(qn("w:val"), "single")
        tag.set(qn("w:sz"), "6")
        tag.set(qn("w:space"), "0")
        tag.set(qn("w:color"), color)


def paragraph_bottom_border(paragraph, color="2E74B5", size="12"):
    p_pr = paragraph._p.get_or_add_pPr()
    p_bdr = p_pr.find(qn("w:pBdr"))
    if p_bdr is None:
        p_bdr = OxmlElement("w:pBdr")
        p_pr.append(p_bdr)
    bottom = p_bdr.find(qn("w:bottom"))
    if bottom is None:
        bottom = OxmlElement("w:bottom")
        p_bdr.append(bottom)
    bottom.set(qn("w:val"), "single")
    bottom.set(qn("w:sz"), size)
    bottom.set(qn("w:space"), "6")
    bottom.set(qn("w:color"), color)


def add_masthead(doc):
    p = doc.add_paragraph()
    configure_paragraph(p, before=8, after=2, line=1.0)
    r = p.add_run("内部汇报材料")
    set_run_font(r, size=10.5, bold=True, color=MUTED)

    p = doc.add_paragraph()
    configure_paragraph(p, before=0, after=3, line=1.0)
    r = p.add_run(TITLE)
    set_run_font(r, size=22, bold=True, color=INK)

    p = doc.add_paragraph()
    configure_paragraph(p, before=0, after=14, line=1.15)
    r = p.add_run(SUBTITLE)
    set_run_font(r, size=12.5, color=MUTED)

    rows = [
        ("汇报对象", "公司领导"),
        ("适用部门", "销售部门"),
        ("材料定位", "CRM一期系统范围和业务框架讨论稿"),
        ("形成依据", "销售访谈、销售易CRM客户管理模块参考、现阶段业务梳理"),
        ("日期", DOC_DATE),
    ]
    for label, value in rows:
        p = doc.add_paragraph()
        configure_paragraph(p, before=0, after=2, line=1.1)
        lr = p.add_run(f"{label}：")
        set_run_font(lr, size=10.5, bold=True, color=INK)
        vr = p.add_run(value)
        set_run_font(vr, size=10.5, color=INK)

    rule = doc.add_paragraph()
    configure_paragraph(rule, before=8, after=14, line=1.0)
    paragraph_bottom_border(rule)


def add_heading(doc, text, level):
    style = {1: "Heading 1", 2: "Heading 2", 3: "Heading 3"}[level]
    p = doc.add_paragraph(style=style)
    if level == 1:
        configure_paragraph(p, before=14, after=7, line=1.10)
        size, color = 16, BLUE
    elif level == 2:
        configure_paragraph(p, before=10, after=5, line=1.10)
        size, color = 13, BLUE
    else:
        configure_paragraph(p, before=8, after=4, line=1.10)
        size, color = 12, DARK_BLUE
    p.clear()
    r = p.add_run(text)
    set_run_font(r, size=size, bold=True, color=color)


def add_body_paragraph(doc, text):
    if not text:
        return
    p = doc.add_paragraph()
    configure_paragraph(p, before=0, after=6, line=1.10)
    r = p.add_run(text)
    set_run_font(r, size=11, color=INK)


def add_bullet(doc, text, ordered=False):
    p = doc.add_paragraph(style="List Number" if ordered else "List Bullet")
    configure_paragraph(p, before=0, after=5, line=1.167, left_indent=0.5, first_line_indent=-0.25)
    p.clear()
    r = p.add_run(text)
    set_run_font(r, size=11, color=INK)


def add_code_block(doc, lines):
    clean = "\n".join(lines).strip()
    if not clean:
        return
    table = doc.add_table(rows=1, cols=1)
    set_table_geometry(table, [CONTENT_WIDTH_DXA], indent_dxa=TABLE_INDENT_DXA)
    set_table_borders(table, color="DDE6F1")
    cell = table.cell(0, 0)
    shade_cell(cell, "F8FAFC")
    p = cell.paragraphs[0]
    configure_paragraph(p, before=2, after=2, line=1.12)
    r = p.add_run(clean)
    set_run_font(r, size=9.5, color=RGBColor(45, 55, 72), latin="Consolas", east_asia="Microsoft YaHei")

    spacer = doc.add_paragraph()
    configure_paragraph(spacer, before=0, after=4, line=1.0)


def add_markdown_table(doc, table_lines):
    rows = []
    for line in table_lines:
        parts = [p.strip() for p in line.strip().strip("|").split("|")]
        if all(re.fullmatch(r":?-{3,}:?", p or "") for p in parts):
            continue
        rows.append(parts)
    if not rows:
        return

    col_count = max(len(r) for r in rows)
    for row in rows:
        row.extend([""] * (col_count - len(row)))

    table = doc.add_table(rows=len(rows), cols=col_count)
    table.style = "Table Grid"
    widths = [1900, 2450, 5010] if col_count == 3 else [CONTENT_WIDTH_DXA // col_count] * col_count
    widths[-1] += CONTENT_WIDTH_DXA - sum(widths)
    set_table_geometry(table, widths, indent_dxa=TABLE_INDENT_DXA)
    set_table_borders(table)

    for r_idx, row in enumerate(rows):
        for c_idx, value in enumerate(row):
            cell = table.cell(r_idx, c_idx)
            if r_idx == 0:
                shade_cell(cell, LIGHT_FILL)
            p = cell.paragraphs[0]
            configure_paragraph(p, before=0, after=0, line=1.12)
            run = p.add_run(value)
            set_run_font(run, size=10.3, bold=(r_idx == 0), color=INK)
            if c_idx == 0:
                p.alignment = WD_ALIGN_PARAGRAPH.CENTER

    spacer = doc.add_paragraph()
    configure_paragraph(spacer, before=0, after=6, line=1.0)


def classify_list_item(line):
    ordered = re.match(r"^\d+\.\s+(.+)$", line)
    if ordered:
        return True, ordered.group(1).strip()
    bullet = re.match(r"^-\s+(.+)$", line)
    if bullet:
        return False, bullet.group(1).strip()
    return None, None


def build_docx():
    md_text = MD_PATH.read_text(encoding="utf-8")
    lines = md_text.splitlines()

    doc = Document()
    section = doc.sections[0]
    section.top_margin = Inches(1.0)
    section.bottom_margin = Inches(1.0)
    section.left_margin = Inches(1.0)
    section.right_margin = Inches(1.0)
    section.header_distance = Inches(0.492)
    section.footer_distance = Inches(0.492)

    styles = doc.styles
    normal = styles["Normal"]
    normal.font.name = "Calibri"
    normal._element.rPr.rFonts.set(qn("w:ascii"), "Calibri")
    normal._element.rPr.rFonts.set(qn("w:hAnsi"), "Calibri")
    normal._element.rPr.rFonts.set(qn("w:eastAsia"), "Microsoft YaHei")
    normal.font.size = Pt(11)

    for style_name, size, color in [
        ("Heading 1", 16, BLUE),
        ("Heading 2", 13, BLUE),
        ("Heading 3", 12, DARK_BLUE),
    ]:
        style = styles[style_name]
        style.font.name = "Calibri"
        style._element.rPr.rFonts.set(qn("w:ascii"), "Calibri")
        style._element.rPr.rFonts.set(qn("w:hAnsi"), "Calibri")
        style._element.rPr.rFonts.set(qn("w:eastAsia"), "Microsoft YaHei")
        style.font.size = Pt(size)
        style.font.bold = True
        style.font.color.rgb = color

    header = section.header.paragraphs[0]
    configure_paragraph(header, before=0, after=0, line=1.0)
    header.alignment = WD_ALIGN_PARAGRAPH.RIGHT
    hr = header.add_run("客户关系管理系统建设汇报材料")
    set_run_font(hr, size=9, color=MUTED)

    footer = section.footer.paragraphs[0]
    configure_paragraph(footer, before=0, after=0, line=1.0)
    footer.alignment = WD_ALIGN_PARAGRAPH.CENTER
    fr = footer.add_run("讨论稿")
    set_run_font(fr, size=9, color=MUTED)

    add_masthead(doc)

    in_code = False
    code_lines = []
    table_lines = []
    skip_first_title = False

    def flush_table():
        nonlocal table_lines
        if table_lines:
            add_markdown_table(doc, table_lines)
            table_lines = []

    for raw in lines:
        line = raw.rstrip()

        if line.startswith("# "):
            if line[2:].strip() == TITLE:
                skip_first_title = True
                continue

        if line.startswith("```"):
            flush_table()
            if in_code:
                add_code_block(doc, code_lines)
                code_lines = []
                in_code = False
            else:
                in_code = True
                code_lines = []
            continue

        if in_code:
            code_lines.append(line)
            continue

        if line.strip().startswith("|") and line.strip().endswith("|"):
            table_lines.append(line)
            continue
        else:
            flush_table()

        stripped = line.strip()
        if not stripped:
            continue

        if stripped.startswith("### "):
            add_heading(doc, stripped[4:].strip(), 3)
        elif stripped.startswith("## "):
            add_heading(doc, stripped[3:].strip(), 1)
        elif stripped.startswith("# "):
            if skip_first_title:
                skip_first_title = False
                continue
            add_heading(doc, stripped[2:].strip(), 1)
        else:
            ordered, item = classify_list_item(stripped)
            if item is not None:
                add_bullet(doc, item, ordered=ordered)
            else:
                add_body_paragraph(doc, stripped)

    flush_table()

    # A compact closing note helps leadership understand the proposed first release boundary.
    doc.add_page_break()
    add_heading(doc, "汇报建议", 1)
    add_body_paragraph(doc, "建议向领导汇报时，将第一版范围收敛为“客户管理 + 销售机会/项目管理”两条主线。")
    add_body_paragraph(doc, "第一阶段先保证销售愿意录、查得到、接得住；第二阶段再做阶段统计、公海回收、提醒和外部系统集成。")

    OUT_PATH.parent.mkdir(parents=True, exist_ok=True)
    doc.save(OUT_PATH)
    return OUT_PATH


if __name__ == "__main__":
    path = build_docx()
    print(path)

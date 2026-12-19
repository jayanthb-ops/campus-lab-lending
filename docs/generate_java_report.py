import subprocess
from pathlib import Path
from docx import Document
from docx.shared import Inches, Pt, RGBColor
from docx.oxml import OxmlElement, parse_xml
from docx.oxml.ns import nsdecls, qn
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.text.paragraph import Paragraph

ROOT = Path(__file__).resolve().parent.parent
SAMPLE_DOCX = ROOT.parent.parent / "dbms project" / "DBMS_Micro_Project_Sample_Report.docx"
OUT_DOCX = ROOT.parent / "Campus_Lab_Equipment_Lending_Report.docx"
OUT_PDF = ROOT.parent / "Campus_Lab_Equipment_Lending_Report.pdf"
ASSETS = ROOT / "docs" / "assets"
SCREENSHOTS = ASSETS / "screenshots"

PROJECT_TITLE = "Campus Lab & Equipment Lending System"
COURSE_NAME = "Object-Oriented Programming with Java"

MEMBERS = [
    ("Hari Nitesh Selvaraj", "1BF25CS098"),
    ("Harshith Kempaiah Santhosh", "1BF25CS105"),
    ("Jayanth Bharadwaj", "1BF25CS114"),
    ("Gaargi L", "1BF25CS088"),
]

GUIDE_NAME = "Dr. Chandrakala G Raju"
GUIDE_DESIGNATION = "Associate Professor, Department of CSE,"
HOD_NAME = "Dr. Latha N R"
HOD_DESIGNATION = "HOD (Cluster D), Dept. of CSE"

FONT_NAME = "Times New Roman"
CODE_FONT = "DejaVu Sans Mono"
BODY_COLOR = RGBColor(15, 23, 42)
MUTED_COLOR = RGBColor(51, 65, 85)


def set_run_font(run, name=FONT_NAME, size=11, bold=False, italic=False, underline=False, color=None):
    run.font.name = name
    run.font.size = Pt(size)
    run.bold = bold
    run.italic = italic
    run.underline = underline
    if color is not None:
        run.font.color.rgb = color


def insert_paragraph_after(
    paragraph,
    text="",
    bold=False,
    italic=False,
    underline=False,
    font_size=11,
    color=None,
    space_before=0,
    space_after=6,
    line_spacing=1.15,
    align=WD_ALIGN_PARAGRAPH.JUSTIFY,
    keep_with_next=False,
):
    new_p = OxmlElement("w:p")
    paragraph._p.addnext(new_p)
    p = Paragraph(new_p, paragraph._parent)
    p.alignment = align
    p.paragraph_format.space_before = Pt(space_before)
    p.paragraph_format.space_after = Pt(space_after)
    p.paragraph_format.line_spacing = line_spacing
    p.paragraph_format.keep_with_next = keep_with_next
    if text:
        run = p.add_run(text)
        set_run_font(run, FONT_NAME, font_size, bold=bold, italic=italic, underline=underline, color=color)
    return p


def insert_rich_paragraph_after(
    paragraph,
    segments,
    font_size=11,
    space_before=0,
    space_after=5,
    line_spacing=1.15,
    align=WD_ALIGN_PARAGRAPH.JUSTIFY,
    left_indent=0.0,
):
    new_p = OxmlElement("w:p")
    paragraph._p.addnext(new_p)
    p = Paragraph(new_p, paragraph._parent)
    p.alignment = align
    p.paragraph_format.space_before = Pt(space_before)
    p.paragraph_format.space_after = Pt(space_after)
    p.paragraph_format.line_spacing = line_spacing
    if left_indent:
        p.paragraph_format.left_indent = Inches(left_indent)
    for seg in segments:
        txt = seg[0]
        b = seg[1] if len(seg) > 1 else False
        it = seg[2] if len(seg) > 2 else False
        u = seg[3] if len(seg) > 3 else False
        run = p.add_run(txt)
        set_run_font(run, FONT_NAME, font_size, bold=b, italic=it, underline=u)
    return p


def insert_bullet_after(paragraph, lead_bold, body_text, font_size=11, space_after=4):
    new_p = OxmlElement("w:p")
    paragraph._p.addnext(new_p)
    p = Paragraph(new_p, paragraph._parent)
    p.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
    p.paragraph_format.left_indent = Inches(0.28)
    p.paragraph_format.first_line_indent = Inches(-0.16)
    p.paragraph_format.space_after = Pt(space_after)
    p.paragraph_format.line_spacing = 1.15

    r_bul = p.add_run("•  ")
    set_run_font(r_bul, FONT_NAME, font_size, bold=True)
    if lead_bold:
        r_lead = p.add_run(lead_bold)
        set_run_font(r_lead, FONT_NAME, font_size, bold=True)
    if body_text:
        r_body = p.add_run(body_text)
        set_run_font(r_body, FONT_NAME, font_size, bold=False)
    return p


def insert_subheading_after(paragraph, text, space_before=10, space_after=4):
    return insert_paragraph_after(
        paragraph,
        text,
        bold=True,
        font_size=12.5,
        space_before=space_before,
        space_after=space_after,
        align=WD_ALIGN_PARAGRAPH.LEFT,
        keep_with_next=True,
    )


def insert_code_block_after(paragraph, code_text, font_size=7.8):
    new_p = OxmlElement("w:p")
    paragraph._p.addnext(new_p)
    p = Paragraph(new_p, paragraph._parent)
    p.alignment = WD_ALIGN_PARAGRAPH.LEFT
    pPr = p._p.get_or_add_pPr()
    shd = parse_xml(f'<w:shd {nsdecls("w")} w:fill="F1F5F9"/>')
    pPr.append(shd)
    pBdr = parse_xml(
        f'<w:pBdr {nsdecls("w")}>'
        '<w:top w:val="single" w:sz="4" w:space="4" w:color="CBD5E1"/>'
        '<w:bottom w:val="single" w:sz="4" w:space="4" w:color="CBD5E1"/>'
        '<w:left w:val="single" w:sz="12" w:space="8" w:color="334155"/>'
        '<w:right w:val="single" w:sz="4" w:space="4" w:color="CBD5E1"/>'
        '</w:pBdr>'
    )
    pPr.append(pBdr)
    run = p.add_run(code_text.strip())
    set_run_font(run, CODE_FONT, font_size, color=BODY_COLOR)
    p.paragraph_format.space_before = Pt(4)
    p.paragraph_format.space_after = Pt(6)
    p.paragraph_format.line_spacing = 1.08
    p.paragraph_format.left_indent = Inches(0.1)
    p.paragraph_format.right_indent = Inches(0.08)
    return p


def insert_image_after(paragraph, img_path, caption_text, width_inches=6.15):
    new_p = OxmlElement("w:p")
    paragraph._p.addnext(new_p)
    p = Paragraph(new_p, paragraph._parent)
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.paragraph_format.space_before = Pt(6)
    p.paragraph_format.space_after = Pt(3)
    p.paragraph_format.keep_with_next = True
    run = p.add_run()
    run.add_picture(str(img_path), width=Inches(width_inches))

    cap = insert_paragraph_after(
        p,
        caption_text,
        bold=True,
        italic=True,
        font_size=10,
        color=MUTED_COLOR,
        space_before=1,
        space_after=8,
        align=WD_ALIGN_PARAGRAPH.CENTER,
    )
    return cap


def insert_table_after(paragraph, headers, rows, col_widths=None, font_size=9.2):
    tbl = OxmlElement("w:tbl")
    tblPr = parse_xml(
        f'<w:tblPr {nsdecls("w")}>'
        '<w:tblW w:w="9360" w:type="dxa"/>'
        '<w:tblBorders>'
        '<w:top w:val="single" w:sz="6" w:space="0" w:color="94A3B8"/>'
        '<w:bottom w:val="single" w:sz="6" w:space="0" w:color="94A3B8"/>'
        '<w:left w:val="single" w:sz="6" w:space="0" w:color="94A3B8"/>'
        '<w:right w:val="single" w:sz="6" w:space="0" w:color="94A3B8"/>'
        '<w:insideH w:val="single" w:sz="4" w:space="0" w:color="CBD5E1"/>'
        '<w:insideV w:val="single" w:sz="4" w:space="0" w:color="CBD5E1"/>'
        '</w:tblBorders>'
        '</w:tblPr>'
    )
    tbl.append(tblPr)

    if col_widths:
        tblGrid = OxmlElement("w:tblGrid")
        for w in col_widths:
            gridCol = OxmlElement("w:gridCol")
            gridCol.set(qn("w:w"), str(int(w * 1440)))
            tblGrid.append(gridCol)
        tbl.append(tblGrid)

    sz_half_pts = int(font_size * 2)

    def make_row(cells_data, is_header=False):
        tr = OxmlElement("w:tr")
        trPr = OxmlElement("w:trPr")
        trPr.append(parse_xml(f'<w:cantSplit {nsdecls("w")}/>'))
        if is_header:
            trPr.append(parse_xml(f'<w:tblHeader {nsdecls("w")}/>'))
        tr.append(trPr)

        for idx, val in enumerate(cells_data):
            tc = OxmlElement("w:tc")
            tcPr = OxmlElement("w:tcPr")
            if col_widths and idx < len(col_widths):
                w_dxa = int(col_widths[idx] * 1440)
                tcPr.append(parse_xml(f'<w:tcW {nsdecls("w")} w:w="{w_dxa}" w:type="dxa"/>'))
            if is_header:
                tcPr.append(parse_xml(f'<w:shd {nsdecls("w")} w:fill="DCE6F1"/>'))
            tcPr.append(
                parse_xml(
                    f'<w:tcMar {nsdecls("w")}>'
                    '<w:top w:w="75" w:type="dxa"/>'
                    '<w:bottom w:w="75" w:type="dxa"/>'
                    '<w:left w:w="100" w:type="dxa"/>'
                    '<w:right w:w="100" w:type="dxa"/>'
                    '</w:tcMar>'
                )
            )
            tcPr.append(parse_xml(f'<w:vAlign {nsdecls("w")} w:val="center"/>'))
            tc.append(tcPr)

            p = OxmlElement("w:p")
            pPr = OxmlElement("w:pPr")
            pPr.append(parse_xml(f'<w:spacing {nsdecls("w")} w:before="0" w:after="0" w:line="260" w:lineRule="auto"/>'))
            if is_header:
                pPr.append(parse_xml(f'<w:jc {nsdecls("w")} w:val="center"/>'))
            p.append(pPr)

            r = OxmlElement("w:r")
            rPr = OxmlElement("w:rPr")
            rPr.append(parse_xml(f'<w:rFonts {nsdecls("w")} w:ascii="{FONT_NAME}" w:hAnsi="{FONT_NAME}"/>'))
            rPr.append(parse_xml(f'<w:sz {nsdecls("w")} w:val="{sz_half_pts}"/>'))
            if is_header:
                rPr.append(parse_xml(f'<w:b {nsdecls("w")}/>'))
            rPr.append(parse_xml(f'<w:color {nsdecls("w")} w:val="0F172A"/>'))
            r.append(rPr)
            t = OxmlElement("w:t")
            t.text = str(val)
            r.append(t)
            p.append(r)
            tc.append(p)
            tr.append(tc)
        return tr

    tbl.append(make_row(headers, is_header=True))
    for row in rows:
        tbl.append(make_row(row, is_header=False))

    paragraph._p.addnext(tbl)
    spacer = OxmlElement("w:p")
    sp_pPr = OxmlElement("w:pPr")
    sp_pPr.append(parse_xml(f'<w:spacing {nsdecls("w")} w:before="0" w:after="80"/>'))
    spacer.append(sp_pPr)
    tbl.addnext(spacer)
    return Paragraph(spacer, paragraph._parent)


def remove_paragraph(p):
    elem = p._element
    parent = elem.getparent()
    if parent is not None:
        parent.remove(elem)


def replace_text_keep_style(paragraph, old_str, new_str):
    for run in paragraph.runs:
        if old_str in run.text:
            run.text = run.text.replace(old_str, new_str)


def set_paragraph_text_keep_first_run(paragraph, new_text):
    if not paragraph.runs:
        r = paragraph.add_run(new_text)
        set_run_font(r, FONT_NAME, 12, bold=True)
        return
    paragraph.runs[0].text = new_text
    for r in paragraph.runs[1:]:
        r.text = ""


def update_cover_members_table(doc):
    """Populate the 4-column cover table cleanly with the 4 Java project members."""
    tbl = doc.tables[0]
    tbl_el = tbl._tbl

    tblPr = tbl_el.tblPr
    for child in list(tblPr):
        if child.tag.endswith("tblW") or child.tag.endswith("tblInd"):
            tblPr.remove(child)
    tblPr.append(parse_xml(f'<w:tblW {nsdecls("w")} w:w="9360" w:type="dxa"/>'))
    tblPr.append(parse_xml(f'<w:jc {nsdecls("w")} w:val="center"/>'))

    for child in list(tbl_el):
        if child.tag.endswith("tblGrid") or child.tag.endswith("tr"):
            tbl_el.remove(child)

    tblGrid = OxmlElement("w:tblGrid")
    for _ in MEMBERS:
        gc = OxmlElement("w:gridCol")
        gc.set(qn("w:w"), "2340")  # 9360 / 4 = 2340 dxa (1.625 in each)
        tblGrid.append(gc)
    tbl_el.append(tblGrid)

    def build_row(values):
        tr = OxmlElement("w:tr")
        for val in values:
            tc = OxmlElement("w:tc")
            tcPr = OxmlElement("w:tcPr")
            tcPr.append(parse_xml(f'<w:tcW {nsdecls("w")} w:w="2340" w:type="dxa"/>'))
            tcPr.append(
                parse_xml(
                    f'<w:tcMar {nsdecls("w")}>'
                    '<w:top w:w="30" w:type="dxa"/><w:bottom w:w="30" w:type="dxa"/>'
                    '<w:left w:w="40" w:type="dxa"/><w:right w:w="40" w:type="dxa"/>'
                    '</w:tcMar>'
                )
            )
            tc.append(tcPr)
            p = OxmlElement("w:p")
            pPr = OxmlElement("w:pPr")
            pPr.append(parse_xml(f'<w:jc {nsdecls("w")} w:val="center"/>'))
            pPr.append(parse_xml(f'<w:spacing {nsdecls("w")} w:before="0" w:after="20" w:line="240" w:lineRule="auto"/>'))
            p.append(pPr)
            r = OxmlElement("w:r")
            rPr = OxmlElement("w:rPr")
            rPr.append(parse_xml(f'<w:rFonts {nsdecls("w")} w:ascii="{FONT_NAME}" w:hAnsi="{FONT_NAME}"/>'))
            rPr.append(parse_xml(f'<w:b {nsdecls("w")}/>'))
            rPr.append(parse_xml(f'<w:sz {nsdecls("w")} w:val="23"/>'))  # 11.5pt
            r.append(rPr)
            t = OxmlElement("w:t")
            t.text = val
            r.append(t)
            p.append(r)
            tc.append(p)
            tr.append(tc)
        return tr

    tbl_el.append(build_row([m[0] for m in MEMBERS]))
    tbl_el.append(build_row([m[1] for m in MEMBERS]))


def update_certificate_members(cert_para):
    """Rewrite Certificate paragraph cleanly matching Page 2 layout with the 4 Java team members."""
    p_el = cert_para._p
    for child in list(p_el):
        if not child.tag.endswith("pPr"):
            p_el.remove(child)

    def add_seg(txt, bold=False):
        r = cert_para.add_run(txt)
        set_run_font(r, FONT_NAME, 12, bold=bold)

    add_seg("     This is to certify that the micro project work entitled ")
    add_seg(f"“{PROJECT_TITLE}”", bold=True)
    add_seg(" carried out by ")
    for idx, (name, usn) in enumerate(MEMBERS):
        if idx > 0 and idx < len(MEMBERS) - 1:
            add_seg(", ")
        elif idx == len(MEMBERS) - 1:
            add_seg(" and ")
        add_seg(f"{name} ({usn})", bold=True)
    add_seg(" bona fide students of BMS College of Engineering in partial fulfillment for the completion of the course ")
    add_seg(f"“{COURSE_NAME}”")
    add_seg(" in ")
    add_seg("Third Semester of Engineering", bold=True)
    add_seg(" of BMS College of Engineering during the year ")
    add_seg("2026-27", bold=True)
    add_seg(" is found to be satisfactory.")


def update_certificate_signatures(p_sig, p_blank1, p_blank2):
    """Align Guide & HOD signatures, names, and designations cleanly on Page 2."""
    def write_two_col_line(p, left_text, right_text, bold=False, font_size=11.5, space_after=2):
        p_el = p._p
        for child in list(p_el):
            if not child.tag.endswith("pPr"):
                p_el.remove(child)
        pPr = p_el.get_or_add_pPr()
        for existing in list(pPr.findall(qn("w:tabs"))):
            pPr.remove(existing)
        pPr.append(parse_xml(f'<w:tabs {nsdecls("w")}><w:tab w:val="left" w:pos="5200"/></w:tabs>'))
        p.paragraph_format.space_before = Pt(0)
        p.paragraph_format.space_after = Pt(space_after)
        p.paragraph_format.line_spacing = 1.15
        r_l = p.add_run(left_text)
        set_run_font(r_l, FONT_NAME, font_size, bold=bold)
        r_tab = p.add_run("\t")
        set_run_font(r_tab, FONT_NAME, font_size, bold=bold)
        r_r = p.add_run(right_text)
        set_run_font(r_r, FONT_NAME, font_size, bold=bold)

    write_two_col_line(p_sig, "Signature of the Guide", "Signature of the HOD", bold=False, font_size=12, space_after=4)
    write_two_col_line(p_blank1, GUIDE_NAME, HOD_NAME, bold=True, font_size=11.5, space_after=1)
    write_two_col_line(p_blank2, "Associate Professor, Dept. of CSE", HOD_DESIGNATION, bold=False, font_size=10.5, space_after=18)


def setup_section_numbering_before(doc, target_paragraph):
    for r in target_paragraph.runs:
        for br in list(r._r.findall(qn("w:br"))):
            if br.get(qn("w:type")) == "page":
                r._r.remove(br)

    sec0 = doc.sections[0]
    sec0_pr = sec0._sectPr

    brk_p = OxmlElement("w:p")
    brk_pPr = OxmlElement("w:pPr")
    sp = parse_xml(f'<w:spacing {nsdecls("w")} w:before="0" w:after="0"/>')
    brk_pPr.append(sp)

    front_sectPr = parse_xml(sec0_pr.xml)
    for tag in ("headerReference", "footerReference", "pgNumType", "titlePg"):
        for el in list(front_sectPr.findall(qn(f"w:{tag}"))):
            front_sectPr.remove(el)
    brk_pPr.append(front_sectPr)
    brk_p.append(brk_pPr)
    target_paragraph._p.addprevious(brk_p)

    for tag in ("pgNumType", "titlePg"):
        for el in list(sec0_pr.findall(qn(f"w:{tag}"))):
            sec0_pr.remove(el)
    sec0_pr.append(parse_xml(f'<w:pgNumType {nsdecls("w")} w:start="1"/>'))

    sec0.different_first_page_header_footer = False
    ftr = sec0.footer
    ftr.is_linked_to_previous = False
    for p in list(ftr.paragraphs):
        remove_paragraph(p)

    fp = ftr.add_paragraph()
    fp.alignment = WD_ALIGN_PARAGRAPH.CENTER
    fp.paragraph_format.space_before = Pt(0)
    fp.paragraph_format.space_after = Pt(0)

    def add_field_part(fld_type=None, instr=None):
        r = fp.add_run()
        set_run_font(r, FONT_NAME, 11)
        if fld_type:
            r._r.append(parse_xml(f'<w:fldChar {nsdecls("w")} w:fldCharType="{fld_type}"/>'))
        if instr:
            r._r.append(parse_xml(f'<w:instrText {nsdecls("w")} xml:space="preserve">{instr}</w:instrText>'))

    add_field_part(fld_type="begin")
    add_field_part(instr=" PAGE ")
    add_field_part(fld_type="separate")
    r_val = fp.add_run("1")
    set_run_font(r_val, FONT_NAME, 11)
    add_field_part(fld_type="end")


def update_toc_entries(doc, page_map=None):
    """Rewrite TOC labels P48..P60 to match Java OOP report sections and verified page numbers."""
    toc_rows = [
        (48, "1. Problem Statement", page_map.get("1. Problem Statement", 1) if page_map else 1),
        (49, "2. Design", page_map.get("2. Design", 3) if page_map else 3),
        (50, "2.1 System Architecture", page_map.get("2.1 System Architecture", 3) if page_map else 3),
        (51, "2.2 UML Class Diagram & OOP Design", page_map.get("2.2 UML Class Diagram & OOP Design", 4) if page_map else 4),
        (52, "2.3 Persistence & Branch-Isolated Schema", page_map.get("2.3 Persistence & Branch-Isolated Schema", 6) if page_map else 6),
        (53, "3. Implementation", page_map.get("3. Implementation", 8) if page_map else 8),
        (54, "3.1 Domain Models & Polymorphism", page_map.get("3.1 Domain Models & Polymorphism", 8) if page_map else 8),
        (55, "3.2 Services, Access Control & Seeding", page_map.get("3.2 Services, Access Control & Seeding", 10) if page_map else 10),
        (56, "3.3 SQL Console & Automated Verification", page_map.get("3.3 SQL Console & Automated Verification", 12) if page_map else 12),
        (57, "3.4 Frontend (Swing UI) & Exporters", page_map.get("3.4 Frontend (Swing UI) & Exporters", 14) if page_map else 14),
        (58, "4. Output", page_map.get("4. Output", 16) if page_map else 16),
        (59, "5. Conclusion", page_map.get("5. Conclusion", 21) if page_map else 21),
        (60, "6. References", page_map.get("6. References", 22) if page_map else 22),
    ]
    paras = list(doc.paragraphs)
    for idx, label, pg in toc_rows:
        p = paras[idx]
        t_elems = list(p._p.iter(qn("w:t")))
        if len(t_elems) >= 2:
            t_elems[0].text = label
            for mid in t_elems[1:-1]:
                mid.text = ""
            t_elems[-1].text = str(pg)


def read_snippet(rel_path, start_line=1, end_line=100):
    lines = (ROOT / rel_path).read_text().splitlines()
    return "\n".join(lines[start_line - 1:end_line])


def build_docx(page_map=None):
    doc = Document(str(SAMPLE_DOCX))
    doc.core_properties.title = f"{PROJECT_TITLE} - Project Report"
    doc.core_properties.author = ", ".join(m[0] for m in MEMBERS)
    paras = list(doc.paragraphs)

    # 1. Keep Page 1 & Page 2 layout/logos/college intact, updating Title, Course, Members, Guide & HOD
    replace_text_keep_style(paras[4], "XYZ", PROJECT_TITLE)
    replace_text_keep_style(paras[6], "Database Management Systems (26CS3IPDBM)", COURSE_NAME)
    replace_text_keep_style(paras[12], "XYZ", GUIDE_NAME)
    set_paragraph_text_keep_first_run(paras[13], GUIDE_DESIGNATION)
    update_cover_members_table(doc)
    update_certificate_members(paras[36])
    update_certificate_signatures(paras[40], paras[41], paras[42])

    # Update section subheadings in template anchors to fit OOP Java architecture
    set_paragraph_text_keep_first_run(paras[67], "2.1 System Architecture")
    set_paragraph_text_keep_first_run(paras[73], "2.2 UML Class Diagram & OOP Design")
    set_paragraph_text_keep_first_run(paras[78], "2.3 Persistence & Branch-Isolated Schema")
    set_paragraph_text_keep_first_run(paras[83], "3.1 Domain Models & Polymorphism")
    set_paragraph_text_keep_first_run(paras[87], "3.2 Services, Access Control & Seeding")
    set_paragraph_text_keep_first_run(paras[91], "3.3 SQL Console & Automated Verification")
    set_paragraph_text_keep_first_run(paras[106], "3.4 Frontend (Swing UI) & Exporters")

    anchors = {
        "problem": paras[61],
        "arch": paras[67],
        "uml": paras[73],
        "schema": paras[78],
        "models": paras[83],
        "services": paras[87],
        "sqltest": paras[91],
        "stack": paras[106],
        "output": paras[111],
        "conclusion": paras[115],
        "refs": paras[119],
    }

    setup_section_numbering_before(doc, anchors["problem"])

    to_remove = (
        list(range(62, 66))
        + list(range(68, 73))
        + list(range(74, 78))
        + list(range(79, 82))
        + list(range(84, 87))
        + list(range(88, 91))
        + list(range(92, 106))
        + list(range(107, 111))
        + list(range(112, 115))
        + list(range(116, 119))
        + [122]
    )
    for idx in to_remove:
        remove_paragraph(paras[idx])

    for key in ("problem", "arch", "uml", "schema", "models", "services", "sqltest", "stack", "output", "conclusion", "refs"):
        anchors[key].paragraph_format.keep_with_next = True

    # ------------------------------------------------------------------
    # 1. PROBLEM STATEMENT
    # ------------------------------------------------------------------
    cur = anchors["problem"]
    cur = insert_subheading_after(cur, "1.1 Background", space_before=6)
    cur = insert_paragraph_after(
        cur,
        "College Physics and Chemistry laboratories manage hundreds of shared apparatus kits, precision measuring instruments, glassware bundles, and safety gear across daily practical sessions. In conventional setups, equipment checkouts, returns, and damage checks are maintained in manual paper registers. As a result, lab assistants struggle to track which session currently holds an instrument, damaged units go unlogged until the next semester, and teachers lack quick visibility into branch-specific equipment availability before scheduling practicals."
    )

    cur = insert_subheading_after(cur, "1.2 Problem Definition")
    cur = insert_paragraph_after(
        cur,
        "The “Campus Lab & Equipment Lending System” (CampusLab) solves these challenges through a pure-Java object-oriented desktop application powered by Java Swing, polymorphic domain models, role- and department-scoped access control, serialized file repositories, a read-only SQL Console, and a zero-dependency PDF 1.4 / CSV export engine. It enforces strict separation between Physics and Chemistry departments—giving Physics teachers 5 dedicated Physics labs (PHY-1 to PHY-5) with Physics experiment presets and Chemistry teachers 5 dedicated Chemistry labs (CHM-1 to CHM-5) with Chemistry experiment presets."
    )

    cur = insert_subheading_after(cur, "1.3 Objectives")
    for body in [
        "Model laboratory roles and equipment polymorphically using Java interfaces (Identifiable, Lendable) and abstract base classes (User -> Teacher, LabFaculty; Equipment -> ApparatusKit, MeasuringInstrument, LabTool).",
        "Partition laboratories, teachers, lab faculty, and inventory cleanly into Physics (5 labs: Lab 1–Lab 5) and Chemistry (5 labs: Lab 1–Lab 5) with pre-configured branch experiment templates (e.g., Focal Length of a Convex Lens for Physics; Qualitative Salt Analysis for Chemistry).",
        "Provide a real-time Live Session Room counter where teachers and lab assistants issue equipment one unit at a time, record returns directly, track live session duration, and end sessions immediately without mandatory pre-completion forms.",
        "Streamline post-session reporting with direct report locking, hideable equipment damage logs, and one-click printable PDF 1.4 and CSV exports.",
        "Integrate a read-only SQL Console (SELECT, SHOW TABLES, DESCRIBE) for ad-hoc inspection of all 7 serialized repositories and validate the entire system via an automated self-contained 152-assertion test suite.",
    ]:
        cur = insert_bullet_after(cur, "", body)

    cur = insert_subheading_after(cur, "1.4 Data & Persistence Requirements")
    cur = insert_table_after(
        cur,
        ["Data Store (.dat)", "Domain Entity", "Attributes & Seeded Volume"],
        [
            ["laboratories.dat", "Laboratory", "10 labs: 5 Physics (PHY-1..PHY-5, Lab 1..Lab 5) & 5 Chemistry (CHM-1..CHM-5, Lab 1..Lab 5)"],
            ["users.dat", "User (Teacher / LabFaculty)", "4 single-branch Teachers (2 Physics, 2 Chemistry) & 3 branch-assigned Lab Faculty"],
            ["equipment.dat", "Equipment (3 subclasses)", "15 polymorphic kits, instruments & lab tools partitioned across Physics & Chemistry labs"],
            ["sessions.dat", "LabSession", "8 sessions (1 live ACTIVE, 5 COMPLETED, 2 PLANNED) with co-teachers & assistants"],
            ["requests.dat", "EquipmentRequest", "8+ lending requests tracking Pending, Approved, Checked Out, Returned, and Verified states"],
            ["transactions.dat", "LendingTransaction", "Immutable audit trail capturing Request, Checkout, Return, Verification & Damage Flag events"],
            ["reports.dat", "SessionReport & DamageEntry", "Auto-summarized session reports with damage/missing logs and direct locking support"],
        ],
        col_widths=[1.35, 1.65, 3.50],
        font_size=9.0,
    )

    cur = insert_subheading_after(cur, "1.5 Scope and Users")
    cur = insert_rich_paragraph_after(cur, [
        ("Users. ", True),
        ("(i) Teachers (Physics or Chemistry) start live sessions or plan sessions using branch-specific experiment presets and labs, link/issue equipment at the Live Room counter, record returns, directly end live sessions, and lock session reports. ", False),
        ("(ii) Lab Faculty / Assistants manage inventory (add, edit, reassign within assigned labs, toggle maintenance, update condition), approve/checkout requests, verify returned equipment condition/damage, and export consolidated PDF/CSV reports.", False),
    ])

    # ------------------------------------------------------------------
    # 2. DESIGN
    # ------------------------------------------------------------------
    cur = anchors["arch"]
    cur = insert_paragraph_after(
        cur,
        "CampusLab follows a clean 3-layer object-oriented architecture separating Presentation (Java Swing UI), Business Services & Exporters, and Repository Persistence. All views communicate exclusively through service methods in AppContext and automatically refresh on the Swing Event Dispatch Thread via the DataChangeListener Observer pattern whenever underlying data changes."
    )
    arch_img = ASSETS / "architecture_diagram.png"
    if arch_img.exists():
        cur = insert_image_after(cur, arch_img, "Fig 2.1: 3-Layer OOP System Architecture of CampusLab", 6.35)

    cur = insert_table_after(
        cur,
        ["Package", "Layer", "Key Classes & Responsibilities"],
        [
            ["com.campuslab.ui", "Presentation", "Theme, IconFactory, LoginFrame, MainFrame, DashboardHomePanel, SessionPanel, LiveSessionRoomPanel, SessionDialogs, EquipmentPanel, LendingPanel, SessionReportPanel, AnalyticsPanel, SqlConsolePanel, ProfilePanel"],
            ["com.campuslab.service", "Business Logic", "AppContext, AuthService, EquipmentService, SessionService, LendingService, ReportService, AnalyticsService"],
            ["com.campuslab.model", "Domain Model", "Identifiable, Lendable, User, Teacher, LabFaculty, Laboratory, Equipment, ApparatusKit, MeasuringInstrument, LabTool, LabSession, EquipmentRequest, LendingTransaction, SessionReport, DamageEntry"],
            ["com.campuslab.export", "Export Engine", "ReportExporter, SimplePdfWriter (pure-Java PDF 1.4), PdfReportExporter, CsvReportExporter"],
            ["com.campuslab.repository", "Persistence", "Repository<T, ID>, InMemoryFileRepository<T>, DataStore, DataChangeListener"],
            ["com.campuslab.exception", "Guardrails", "LabSystemException, AuthenticationException, UnauthorizedAccessException, ValidationException, EntityNotFoundException, InsufficientEquipmentException, ReportLockedException"],
        ],
        col_widths=[1.65, 1.15, 3.70],
        font_size=8.8,
    )

    # 2.2 UML Class Diagram & OOP Design
    cur = anchors["uml"]
    cur = insert_paragraph_after(
        cur,
        "The domain layer leverages core Object-Oriented Programming principles—abstraction, inheritance, polymorphism, encapsulation, and interface-based contracts. Both User and Equipment are abstract classes exposing polymorphic behavior (getDashboardTitle() and getSpecificDetails()), while Identifiable and Lendable define uniform repository and stock-allocation contracts."
    )
    uml_img = ASSETS / "uml_class_diagram.png"
    if uml_img.exists():
        cur = insert_image_after(cur, uml_img, "Fig 2.2: UML Class Diagram showing Interfaces, Inheritance Hierarchies, and Domain Associations", 6.35)

    cur = insert_table_after(
        cur,
        ["OOP Concept", "Where Applied in CampusLab", "Benefit"],
        [
            ["Abstraction & Inheritance", "User -> Teacher, LabFaculty; Equipment -> ApparatusKit, MeasuringInstrument, LabTool; LabSystemException -> 6 subclasses", "Eliminates duplicate identity/stock logic while allowing specialized attributes per role & equipment type"],
            ["Polymorphism", "Equipment.getSpecificDetails(), User.getDashboardTitle(), ReportExporter interface (PdfReportExporter / CsvReportExporter)", "UI tables and exporters format any equipment or export target uniformly without type-specific boilerplate"],
            ["Encapsulation", "Equipment.allocate() / release() guard stock bounds; SessionReport.locked prevents mutation after lock", "Prevents negative available counts, invalid condition transitions, or tampering with locked reports"],
            ["Generics & Repository", "Repository<T extends Identifiable, String> and InMemoryFileRepository<T>", "Single type-safe CRUD + predicate query implementation reused across all 7 domain stores"],
            ["Observer Pattern", "DataStore.addChangeListener() / notifyChanged() -> MainFrame.onDataChanged()", "Keeps Overview KPIs, Live Room badges, Inventory, Lending, and Reports synchronized in real time"],
        ],
        col_widths=[1.35, 2.75, 2.40],
        font_size=8.8,
    )

    # 2.3 Persistence & Branch-Isolated Schema
    cur = anchors["schema"]
    cur = insert_paragraph_after(
        cur,
        "Persistence is implemented without external database servers using Java Object Serialization backed by InMemoryFileRepository<T> instances in DataStore. Each repository maintains an in-memory LinkedHashMap synchronized to disk (data/*.dat) on every write."
    )
    cur = insert_table_after(
        cur,
        ["Entity / Store", "Primary Key & Foreign Keys", "Integrity & Branch Isolation Rules"],
        [
            ["Laboratory", "id (PK: LAB-001..LAB-010)", "department ∈ {Physics, Chemistry}; 5 labs per branch named Lab 1..Lab 5 (PHY-1..5, CHM-1..5)"],
            ["User", "id (PK: USR-T* / USR-F*)", "Unique username; single department per Teacher; LabFaculty holds assignedLabIds restricted to branch"],
            ["Equipment", "id (PK), laboratoryId (FK)", "availableQuantity ∈ [0, totalQuantity]; cannot reassign/remove while active requests exist"],
            ["LabSession", "id (PK), teacherId (FK), laboratoryId (FK)", "SessionService verifies teacher.department == lab.department; supports direct completion"],
            ["EquipmentRequest", "id (PK), sessionId (FK), equipmentId (FK)", "Stock reserved/allocated on checkout and restored on verified return"],
            ["LendingTransaction", "id (PK), requestId (FK), actorUserId (FK)", "Append-only immutable audit records for every state transition"],
            ["SessionReport", "id (PK), sessionId (FK)", "Direct locking sets locked=true and enforces ReportLockedException on subsequent edits"],
        ],
        col_widths=[1.25, 1.95, 3.30],
        font_size=8.8,
    )

    # ------------------------------------------------------------------
    # 3. IMPLEMENTATION
    # ------------------------------------------------------------------
    cur = anchors["models"]
    cur = insert_paragraph_after(
        cur,
        "The abstract Equipment base class implements Identifiable and Lendable, encapsulating thread-safe stock allocation, return release, damaged unit withholding, and automatic EquipmentStatus recomputation, while subclasses supply domain-specific specs."
    )
    cur = insert_code_block_after(cur, read_snippet("src/com/campuslab/model/Equipment.java", 1, 72))

    # 3.2 Services, Access Control & Seeding
    cur = anchors["services"]
    cur = insert_paragraph_after(
        cur,
        "Service classes enforce role-based and department-based authorization before mutating DataStore. AuthService.getAccessibleLaboratoriesForCurrentUser() restricts Teachers to their branch laboratories and Lab Faculty to their assigned laboratories, while SessionService enforces matching departments on session creation and allows ending live sessions directly."
    )
    cur = insert_code_block_after(cur, read_snippet("src/com/campuslab/service/AuthService.java", 278, 298))
    cur = insert_code_block_after(cur, read_snippet("src/com/campuslab/service/SessionService.java", 26, 48))

    # 3.3 SQL Console & Automated Verification
    cur = anchors["sqltest"]
    cur = insert_paragraph_after(
        cur,
        "To mirror interactive DBMS inspection inside the Java desktop application, SqlConsolePanel provides a read-only SQL Console supporting SHOW TABLES, DESCRIBE <table>, and SELECT <cols | * | COUNT(*)> FROM <table> [WHERE ...] [ORDER BY ... ASC|DESC] [LIMIT n] with AS column aliases while blocking all write keywords (INSERT, UPDATE, DELETE, DROP, ALTER) and multi-statement chaining."
    )
    cur = insert_code_block_after(cur, read_snippet("src/com/campuslab/ui/SqlConsolePanel.java", 193, 224))
    cur = insert_paragraph_after(
        cur,
        "Automated verification is implemented in test/com/campuslab/CampusLabTestRunner.java (run via ./test.sh). The self-contained suite exercises all 6 modules, branch isolation, live counter lending, direct session ending, direct report locking, SQL Console queries, sideways & vertical scroll isolation (5 rounds per table), and offscreen Swing layout overlap checks across 4 user accounts—passing 152 assertions across 3 consecutive runs."
    )

    # 3.4 Frontend (Swing UI) & Exporters
    cur = anchors["stack"]
    cur = insert_table_after(
        cur,
        ["Layer / Component", "Technology / File", "Key Responsibilities"],
        [
            ["Design System", "Theme.java, IconFactory.java", "Carbon & Crimson dark palette, RoundedBorder/RoundedPanel/RoundedButton, dark modal popups, strict vertical vs Shift+sideways table scrolling, auto-fit columns"],
            ["Shell & Navigation", "LoginFrame.java, MainFrame.java", "Centered search bar, CampusLab Overview logo button, top-right My Profile button, animated collapsible rail with live session count badge"],
            ["Branch Session Presets", "SessionDialogs.java, SessionPanel.java", "Cards-only session board; branch-filtered labs & pre-configured experiment presets (Focal Length of a Convex Lens, Salt Analysis, etc.)"],
            ["Live Room & Inventory", "LiveSessionRoomPanel.java, EquipmentPanel.java", "Live timer, counter lending & Record Return, direct End Live Session, collapsible live inventory filters (no Apply button)"],
            ["Reports & SQL Console", "SessionReportPanel.java, SqlConsolePanel.java", "Direct Lock Report, hideable Equipment Damage Log, interactive read-only SQL inspector"],
            ["PDF & CSV Export", "SimplePdfWriter.java, PdfReportExporter.java, CsvReportExporter.java", "Pure-Java PDF 1.4 byte-offset xref generator (Session, Inventory, Consolidated Analytics, Architecture Guide) & CSV export"],
        ],
        col_widths=[1.45, 2.05, 3.00],
        font_size=8.8,
    )

    # ------------------------------------------------------------------
    # 4. OUTPUT
    # ------------------------------------------------------------------
    cur = anchors["output"]
    cur = insert_paragraph_after(
        cur,
        "The screenshots below show the live CampusLab Java Swing desktop application running at 1280×800 across all workspace views."
    )
    output_shots = [
        ("ui_00_login.png", "Fig 4.1: Role-Based Sign-In Portal (Teacher & Lab Faculty with Demo Switcher)"),
        ("ui_01_overview.png", "Fig 4.2: Overview Dashboard with KPI Cards, Scoped Analytics Charts & Full-Width Tables"),
        ("ui_02_sessions.png", "Fig 4.3: Laboratory Sessions Cards View with Collapsible Session Inspector"),
        ("ui_03_liveroom.png", "Fig 4.4: Live Session Room Counter (Lab Equipment Shelf, Confirmed Tray & Direct End Live Session)"),
        ("ui_04_inventory.png", "Fig 4.5: Equipment Inventory Table with Sideways Scrolling & Collapsible Live Filters"),
        ("ui_05_lending.png", "Fig 4.6: Equipment Lending Lifecycle & Immutable Transaction Audit History"),
        ("ui_06_reports.png", "Fig 4.7: Session Reports Table with Direct Lock Report & Hideable Equipment Damage Log"),
        ("ui_07_sql_console.png", "Fig 4.8: Interactive Read-Only SQL Console Inspecting Branch Laboratories"),
        ("ui_08_analytics.png", "Fig 4.9: Consolidated Analytics & PDF/CSV Export Workspace"),
        ("ui_09_profile.png", "Fig 4.10: My Profile Page with Account Summary, Password Update & Sign Out"),
    ]
    for fname, cap in output_shots:
        p = SCREENSHOTS / fname
        if p.exists():
            cur = insert_image_after(cur, p, cap, 6.05)

    # ------------------------------------------------------------------
    # 5. CONCLUSION
    # ------------------------------------------------------------------
    cur = anchors["conclusion"]
    cur = insert_paragraph_after(
        cur,
        "The “Campus Lab & Equipment Lending System” successfully delivers a complete, pure-Java object-oriented laboratory management and equipment lending platform. Using polymorphic User and Equipment hierarchies, generic file repositories, Observer-driven Swing panels, strict Physics/Chemistry branch isolation across 10 laboratories (Lab 1–Lab 5 per branch), a streamlined Live Session Room counter, direct report locking, a read-only SQL Console, and a zero-dependency PDF 1.4 exporter, the application eliminates manual register errors and enforces full equipment accountability."
    )

    cur = insert_subheading_after(cur, "Limitations")
    for txt in [
        "Persistence uses local serialized binary files (data/*.dat) suited for single-workstation lab counters rather than multi-terminal concurrent network access.",
        "The built-in SQL Console executes read-only SELECT, SHOW TABLES, and DESCRIBE queries over in-memory repositories and does not support multi-table SQL JOIN syntax.",
        "Authentication verifies hashed credentials locally without institutional LDAP/SSO integration.",
    ]:
        cur = insert_bullet_after(cur, "", txt)

    cur = insert_subheading_after(cur, "Future Enhancements")
    for txt in [
        "Migrate Repository<T, ID> backing storage to JDBC (MySQL/PostgreSQL) for multi-lab networked counter synchronization.",
        "Add barcode/QR scanner input in the Live Session Room for instant equipment checkout and return logging.",
        "Add automated email/desktop reminders for overdue checked-out equipment and low available stock alerts.",
    ]:
        cur = insert_bullet_after(cur, "", txt)

    # ------------------------------------------------------------------
    # 6. REFERENCES
    # ------------------------------------------------------------------
    # Remove default DBMS references P120, P121 and insert Java OOP references
    ref_anchor = anchors["refs"]
    remove_paragraph(paras[120])
    remove_paragraph(paras[121])
    refs = [
        "[1]\tHerbert Schildt, “Java: The Complete Reference”, 12th Edition, McGraw Hill Education.",
        "[2]\tCay S. Horstmann, “Core Java Volume I — Fundamentals”, 12th Edition, Pearson.",
        "[3]\tOracle Corporation, “The Java Tutorials — Creating a GUI With Swing & Java 2D Graphics”. https://docs.oracle.com/javase/tutorial/uiswing/",
        "[4]\tErich Gamma, Richard Helm, Ralph Johnson, John Vlissides, “Design Patterns: Elements of Reusable Object-Oriented Software” (Observer, Repository, Template Method).",
        "[5]\tAdobe Systems / ISO 32000-1, “PDF 1.4 Reference — Cross-Reference Tables and Type1 Fonts”.",
    ]
    cur_ref = ref_anchor
    for r_txt in refs:
        cur_ref = insert_paragraph_after(cur_ref, r_txt, font_size=11, space_after=4, align=WD_ALIGN_PARAGRAPH.LEFT)

    update_toc_entries(doc, page_map)
    doc.save(str(OUT_DOCX))
    return OUT_DOCX


def convert_to_pdf(docx_path):
    subprocess.run(
        ["libreoffice", "--headless", "--convert-to", "pdf", "--outdir", str(docx_path.parent), str(docx_path)],
        check=True,
        stdout=subprocess.PIPE,
        stderr=subprocess.PIPE,
    )
    return docx_path.with_suffix(".pdf")


def detect_toc_pages(pdf_path):
    raw = subprocess.check_output(["pdftotext", str(pdf_path), "-"], text=True)
    pages = raw.split("\f")
    start_idx = None
    for idx, txt in enumerate(pages):
        if "PROBLEM STATEMENT" in txt and "1.1 Background" in txt:
            start_idx = idx
            break
    if start_idx is None:
        return {}

    targets = [
        ("1. Problem Statement", "PROBLEM STATEMENT"),
        ("2. Design", "DESIGN"),
        ("2.1 System Architecture", "2.1 System Architecture"),
        ("2.2 UML Class Diagram & OOP Design", "2.2 UML Class Diagram & OOP Design"),
        ("2.3 Persistence & Branch-Isolated Schema", "2.3 Persistence & Branch-Isolated Schema"),
        ("3. Implementation", "IMPLEMENTATION"),
        ("3.1 Domain Models & Polymorphism", "3.1 Domain Models & Polymorphism"),
        ("3.2 Services, Access Control & Seeding", "3.2 Services, Access Control & Seeding"),
        ("3.3 SQL Console & Automated Verification", "3.3 SQL Console & Automated Verification"),
        ("3.4 Frontend (Swing UI) & Exporters", "3.4 Frontend (Swing UI) & Exporters"),
        ("4. Output", "\nOUTPUT\n"),
        ("5. Conclusion", "\nCONCLUSION\n"),
        ("6. References", "\nREFERENCES\n"),
    ]
    found = {}
    for idx in range(start_idx, len(pages)):
        logical_page = idx - start_idx + 1
        body = "\n" + pages[idx] + "\n"
        for toc_key, marker in targets:
            if toc_key not in found and marker in body:
                found[toc_key] = logical_page
    return found


def main():
    print("Pass 1: Building initial DOCX...")
    out_docx = build_docx()
    print("Converting to PDF to measure exact page numbers...")
    out_pdf = convert_to_pdf(out_docx)
    page_map = detect_toc_pages(out_pdf)
    print("Detected exact TOC page numbers:", page_map)
    print("Pass 2: Rebuilding DOCX with verified TOC page numbers...")
    out_docx = build_docx(page_map=page_map)
    out_pdf = convert_to_pdf(out_docx)
    print("Done! Generated:")
    print(" -", out_docx)
    print(" -", out_pdf)


if __name__ == "__main__":
    main()

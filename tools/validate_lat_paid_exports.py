"""Validate the explicitly fictional exports pulled from the actual LAT build.

This checks saved artifacts, not purchase provenance or every paid workflow.
"""
from pathlib import Path
import csv
import hashlib
import json
import pymupdf

ROOT = Path(__file__).resolve().parents[1]


def validate():
    folder = ROOT / 'output/lat-023-paid'
    pdf = folder / 'paid-history.pdf'
    csv_file = folder / 'paid-history.csv'
    with pymupdf.open(pdf) as document:
        text = '\n'.join(page.get_text() for page in document)
        assert len(document) == 2
        assert 'qatwo' in text and 'qaserviice' in text
        assert text.count('roadworthiness') == 2
        for page in document:
            assert all(x0 >= 0 and y0 >= 0 and x1 <= 595.5 and y1 <= 842.5
                       for x0, y0, x1, y1, *_ in page.get_text('words'))
    with csv_file.open(encoding='utf-8-sig', newline='') as stream:
        rows = list(csv.reader(stream))
    assert len(rows) == 2 and all(len(row) == 10 for row in rows)
    assert rows[1][:3] == ['2026-11-28', 'Service', 'qaserviice']
    assert all(not value for value in rows[1][3:])
    result = {
        'version': '0.2.3 (5)',
        'source': 'Actual Amazon-distributed LAT on KFTRWI API 28; verified existing entitlement',
        'pdfPages': 2, 'csvRecords': 1, 'csvColumns': 10,
        'fictionalVehicle': 'qatwo', 'fictionalService': 'qaserviice',
        'pdfAndCsvContent': 'PASS', 'pdfBounds': 'PASS', 'disclosureEveryPage': 'PASS',
        'files': {p.name: hashlib.sha256(p.read_bytes()).hexdigest() for p in [pdf, csv_file]},
        'scope': 'Manual native picker saves plus artifact inspection; no new checkout. '
                 'Share chooser opened and cancelled; no recipient delivery. '
                 'Paid backup form opened and cancelled; full LAT backup export remains untested.'
    }
    (ROOT / 'deliverables/reports/lat-023-paid-export-validation.json').write_text(
        json.dumps(result, indent=2) + '\n', encoding='utf-8')
    print('Actual LAT PDF/CSV PASS: 2 pages, 1 fictional service record, 10 CSV columns')


if __name__ == '__main__':
    validate()

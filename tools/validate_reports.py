"""Inspect and render PDFs produced by the actual Android renderer on the test device."""
from pathlib import Path
import json
import pymupdf as fitz
import unicodedata
from PIL import Image,ImageDraw

ROOT=Path(__file__).resolve().parents[1]
REPORTS=ROOT/'deliverables/sample-reports'
OUTPUT=ROOT/'deliverables/reports/pdf-validation'

def main():
    OUTPUT.mkdir(parents=True,exist_ok=True)
    results=[]
    for path in sorted(REPORTS.glob('*.pdf')):
        pdf=fitz.open(path)
        text='\n'.join(page.get_text() for page in pdf)
        private=[token for token in ['SECRET NOTES','PRIVATE-VIN','SHOULD-NOT-EXPORT'] if token in text]
        disclosure='vérifié indépendamment' if path.stem.endswith('_FR') else 'not an independently verified'
        # French line breaks may separate the phrase; normalize whitespace first.
        disclosure_pages=[disclosure in ' '.join(unicodedata.normalize('NFKC',page.get_text()).split()) for page in pdf]
        normalized=' '.join(unicodedata.normalize('NFKC',text).split())
        compact=''.join(normalized.split())
        stress=path.stem.endswith('_STRESS')
        french=path.stem.endswith('_FR')
        expected_count=35 if stress else 34
        count_label=f'{expected_count} entrées consignées' if french else f'{expected_count} recorded entries'
        total_label='6120,00' if french else '£6,300.00GBP' if stress else '£6,120.00GBP'
        financial_match=count_label in normalized and total_label in compact
        images=[]
        for index,page in enumerate(pdf):
            pix=page.get_pixmap(matrix=fitz.Matrix(1,1),alpha=False)
            output=OUTPUT/f'{path.stem}-page-{index+1:02}.png'
            pix.save(output)
            image=Image.open(output).convert('RGB');image.thumbnail((298,421));images.append(image)
        sheet=Image.new('RGB',(620,((len(images)+1)//2)*454),'#DDE3E6')
        draw=ImageDraw.Draw(sheet)
        for index,image in enumerate(images):
            x=10+(index%2)*310;y=10+(index//2)*454
            sheet.paste(image,(x,y));draw.text((x,y+424),f'Page {index+1}',fill='#172B42')
        sheet.save(OUTPUT/f'{path.stem}-contact-sheet.png')
        result={'file':str(path.relative_to(ROOT)),'pages':len(pdf),'extracted_characters':len(text),'private_tokens_found':private,'disclosure_every_page':all(disclosure_pages),'expected_fixture_count_and_total':financial_match,'status':'PASS' if len(pdf)>0 and not private and all(disclosure_pages) and financial_match else 'FAIL','visual_review':'NOT TESTED'}
        results.append(result)
        (OUTPUT/f'{path.stem}.txt').write_text(text,encoding='utf-8')
        pdf.close()
    if not results: raise SystemExit('BLOCKED: no device-generated report PDFs available.')
    (OUTPUT/'validation.json').write_text(json.dumps(results,ensure_ascii=False,indent=2),encoding='utf-8')
    print(json.dumps(results,ensure_ascii=True,indent=2))
    if any(result['status']!='PASS' for result in results):raise SystemExit(1)

if __name__=='__main__':main()

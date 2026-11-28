"""Render actual device PDFs and check privacy/geometry. Linguistic review is separate."""
from pathlib import Path
import json
import pymupdf as fitz
from PIL import Image, ImageDraw

ROOT=Path(__file__).resolve().parents[1]
SOURCE=ROOT/'output/pdf/worldwide'
OUT=ROOT/'deliverables/reports/worldwide-pdf'

def main():
    manifest=json.loads((SOURCE/'manifest.json').read_text(encoding='utf-8'))
    assert len(manifest)==22
    OUT.mkdir(parents=True,exist_ok=True)
    rows=[];thumbnails=[]
    for item in manifest:
        pdf=fitz.open(SOURCE/item['file'])
        text='\n'.join(p.get_text() for p in pdf)
        private=[token for token in ['PRIVATE-VIN','PRIVATE-REG','PRIVATE-INVOICE','SECRET NOTES'] if token in text]
        outside=[]
        for number,page in enumerate(pdf):
            for word in page.get_text('words'):
                if word[0]<0 or word[1]<0 or word[2]>595.5 or word[3]>842.5:outside.append(number+1)
            path=OUT/f"{item['locale']}-{number+1:02}.png"
            page.get_pixmap(matrix=fitz.Matrix(1,1),alpha=False).save(path)
            if number in {0,len(pdf)-1}:
                thumb=Image.open(path).convert('RGB');thumb.thumbnail((238,337));thumbnails.append((item['locale'],number+1,thumb.copy()))
        assert not private and not outside,(item['locale'],private,outside)
        assert len(pdf)==item['pages'] and len(pdf)>=2
        if item['locale']=='tr-TR':assert 'Destekleyici belgeler' in pdf[-1].get_text(),'Orphaned document notice'
        rows.append({'locale':item['locale'],'pages':len(pdf),'privacy':'PASS','page_bounds':'PASS','native_rendering':'PASS','linguistic_review':'NOT TESTED','visual_review':'NOT TESTED'})
        pdf.close()
    for start in range(0,len(thumbnails),8):
        group=thumbnails[start:start+8]
        sheet=Image.new('RGB',(1000,740),'#DDE3E6');draw=ImageDraw.Draw(sheet)
        for i,(locale,page,thumbnail) in enumerate(group):
            x=10+(i%4)*250;y=8+(i//4)*370;sheet.paste(thumbnail,(x,y));draw.text((x,y+340),f'{locale} / page {page}',fill='#172B42')
        sheet.save(OUT/f'contact-{start//8+1:02}.png')
    (OUT/'validation.json').write_text(json.dumps(rows,ensure_ascii=False,indent=2),encoding='utf-8')
    (ROOT/'deliverables/reports/worldwide-fixture-manifest.json').write_text(json.dumps({'locales':len(rows),'total_pages':sum(row['pages'] for row in rows),'fixture':'synthetic structured repair; GBP 180; no private invoice fields'},indent=2),encoding='utf-8')
    print(f'{len(rows)} locale PDFs passed privacy, native rendering and page bounds checks. Visual and linguistic review remain separate.')

if __name__=='__main__':main()

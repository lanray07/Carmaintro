"""Validate real device captures; keep draft assets distinct from approved marketing."""
from pathlib import Path
import hashlib
import json
from PIL import Image
from localize import TARGETS

ROOT=Path(__file__).resolve().parents[1]
OUT=ROOT/'deliverables/store-assets/native-drafts'
SCREENS=('dashboard','privacy','report','history')
ALLOWED={(800,480),(1024,600),(1280,720),(1280,800),(1920,1080),(1920,1200),(2560,1600)}

def package():
    rows=[]
    for locale in TARGETS:
        for screen in SCREENS:
            file=OUT/f'{locale}-{screen}.png'
            with Image.open(file) as image:
                size=image.size
                assert size in ALLOWED or size[::-1] in ALLOWED, f'Unsupported store dimensions: {file.name}: {size}'
                assert image.format=='PNG' and image.mode in ('RGB','RGBA'),file.name
                image.verify()
            rows.append({'locale':locale,'screen':screen,'file':file.name,'size':size,'sha256':hashlib.sha256(file.read_bytes()).hexdigest(),'source':'StoreScreenshotTest, isolated QA 0.2.5 on KFTRWI/API 28; fictional Tourer 2020 record','linguistic_review':'PENDING','marketing_approved':False})
    (OUT/'manifest.json').write_text(json.dumps(rows,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    print(f'Validated {len(rows)} native screenshots across {len(TARGETS)} locale targets. Human and marketing approval remain pending.')

if __name__=='__main__':package()

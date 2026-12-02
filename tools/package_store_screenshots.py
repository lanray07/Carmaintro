"""Validate real device captures; keep draft assets distinct from approved marketing."""
from pathlib import Path
import hashlib
import json
import xml.etree.ElementTree as ET
from PIL import Image
from localize import TARGETS

ROOT=Path(__file__).resolve().parents[1]
OUT=ROOT/'deliverables/store-assets/native-drafts'
SCREENS=('dashboard','privacy','report','history')
ALLOWED={(800,480),(1024,600),(1280,720),(1280,800),(1920,1080),(1920,1200),(2560,1600)}

def package():
    result=ROOT/'app/build/outputs/androidTest-results/connected/qa'
    suites=[ET.parse(file).getroot() for file in result.glob('TEST-*.xml')]
    assert any(suite.get('name')=='com.carmaintro.app.StoreScreenshotTest' and suite.get('tests')=='1' and suite.get('failures')=='0' and suite.get('errors')=='0' for suite in suites),'A successful current StoreScreenshotTest result is required'
    metadata=json.loads((ROOT/'app/build/outputs/apk/qa/output-metadata.json').read_text(encoding='utf-8'))['elements'][0]
    assert metadata['versionName']=='0.2.5' and metadata['versionCode']==7,'Unexpected capture build'
    apk=ROOT/'app/build/outputs/apk/qa'/metadata['outputFile']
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
    manifest={'version':metadata['versionName'],'version_code':metadata['versionCode'],'qa_apk_sha256':hashlib.sha256(apk.read_bytes()).hexdigest(),'capture_test':'com.carmaintro.app.StoreScreenshotTest.localizedResaleListingCaptures','assets':rows}
    (OUT/'manifest.json').write_text(json.dumps(manifest,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    print(f'Validated {len(rows)} native screenshots across {len(TARGETS)} locale targets. Human and marketing approval remain pending.')

if __name__=='__main__':package()

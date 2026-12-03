"""Validate real device captures; keep draft assets distinct from approved marketing."""
from pathlib import Path
import hashlib
import json
import re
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
    assert any(suite.get('failures')=='0' and suite.get('errors')=='0' and any(
        case.get('classname')=='com.carmaintro.app.StoreScreenshotTest' and case.get('name')=='localizedResaleListingCaptures'
        and case.find('skipped') is None for case in suite.findall('testcase')) for suite in suites),'A successful current StoreScreenshotTest result is required'
    metadata=json.loads((ROOT/'app/build/outputs/apk/qa/output-metadata.json').read_text(encoding='utf-8'))['elements'][0]
    source=(ROOT/'app/build.gradle.kts').read_text(encoding='utf-8')
    version=re.search(r'versionName\s*=\s*"([^"]+)"',source).group(1)
    code=int(re.search(r'versionCode\s*=\s*(\d+)',source).group(1))
    assert metadata['versionName']==version and metadata['versionCode']==code,'Capture APK differs from the current source version'
    apk=ROOT/'app/build/outputs/apk/qa'/metadata['outputFile']
    apk_hash=hashlib.sha256(apk.read_bytes()).hexdigest()
    provenance=json.loads((OUT/'capture-provenance.json').read_text(encoding='utf-8'))
    assert provenance.get('completed') is True and provenance.get('package')=='com.carmaintro.app.qa','Incomplete or non-isolated capture run'
    assert (provenance['version'],provenance['version_code'])==(version,code),'Stale capture version'
    assert provenance['qa_apk_sha256']==apk_hash,'Screenshots were captured from a different QA APK'
    captured={item['file']:item for item in provenance['captures']}
    expected={f'{locale}-{screen}.png' for locale in TARGETS for screen in SCREENS}
    assert len(captured)==len(provenance['captures']) and set(captured)==expected,'Incomplete or duplicate capture set'
    rows=[]
    for locale in TARGETS:
        for screen in SCREENS:
            file=OUT/f'{locale}-{screen}.png'
            capture=captured[file.name]
            digest=hashlib.sha256(file.read_bytes()).hexdigest()
            assert (capture['locale'],capture['screen'])==(locale,screen) and capture['sha256']==digest,f'Stale or modified capture: {file.name}'
            with Image.open(file) as image:
                size=image.size
                assert size in ALLOWED or size[::-1] in ALLOWED, f'Unsupported store dimensions: {file.name}: {size}'
                assert image.format=='PNG' and image.mode in ('RGB','RGBA'),file.name
                image.verify()
            rows.append({'locale':locale,'screen':screen,'file':file.name,'size':size,'sha256':digest,'source':f"StoreScreenshotTest, isolated QA {version} on {provenance['device']}/API {provenance['api']}; fictional Tourer 2020 record",'linguistic_review':'PENDING','marketing_approved':False})
    manifest={'version':version,'version_code':code,'qa_apk_sha256':apk_hash,'capture_test':'com.carmaintro.app.StoreScreenshotTest.localizedResaleListingCaptures','assets':rows}
    (OUT/'manifest.json').write_text(json.dumps(manifest,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    print(f'Validated {len(rows)} native screenshots across {len(TARGETS)} locale targets. Human and marketing approval remain pending.')

if __name__=='__main__':package()

"""Collect actual artifacts and test XML summaries; never infer a passing test from a file name."""
from pathlib import Path
import csv
import hashlib
import json
import shutil
import xml.etree.ElementTree as ET
import os
import zipfile
import re

ROOT=Path(__file__).resolve().parents[1]
DEST=ROOT/'deliverables'

def include_source(path):
    relative=path.relative_to(ROOT)
    if set(relative.parts)&{'.git','.gradle','.kotlin','.wrangler','node_modules','build','deliverables','tmp','output','__pycache__'}:return False
    name=path.name
    if name=='local.properties' or (name.startswith('.env') and name!='.env.example') or name.startswith('.dev.vars'):return False
    if path.suffix.lower() in {'.jks','.keystore','.p12','.pfx','.key','.dpapi','.crmsigning'}:return False
    if path.suffix.lower()=='.pem' and name!='AppstoreAuthenticationKey.pem':return False
    return True

def collect():
    source_zip=DEST/'android/Carmaintro-source.zip'
    source_zip.parent.mkdir(parents=True,exist_ok=True)
    with zipfile.ZipFile(source_zip,'w',zipfile.ZIP_DEFLATED) as archive:
        for directory,folders,files in os.walk(ROOT):
            folders[:]=[folder for folder in folders if folder not in {'.git','.gradle','.kotlin','.wrangler','node_modules','build','deliverables','tmp','output','__pycache__'}]
            for name in sorted(files):
                path=Path(directory)/name
                if not include_source(path):continue
                archive.write(path,path.relative_to(ROOT))
        for relative in ['deliverables/android/README.md','deliverables/reports/RELEASE_READINESS.md','deliverables/reports/WORLDWIDE_VALIDATION.md','deliverables/reports/AMAZON_SANDBOX_VALIDATION.md','deliverables/reports/LAT_RELEASE_VALIDATION.md','deliverables/amazon/amazon.sdktester.json','deliverables/amazon/app-record-plan.json','deliverables/reports/DEVICE_COMPATIBILITY.md','deliverables/reports/SECURITY_REPORT.md','deliverables/reports/VOICE_AND_AI.md','deliverables/localization/coverage.json']:
            path=ROOT/relative
            if path.exists():archive.write(path,path.relative_to(ROOT))
        for path in (DEST/'brand-assets/icons').rglob('*'):
            if path.is_file():archive.write(path,path.relative_to(ROOT))
        for folder in ['release-qa','recreation-qa']:
            for path in (DEST/'sample-reports'/folder).glob('*'):
                if path.is_file():archive.write(path,path.relative_to(ROOT))
        for name in ['LAT_BILLING_EDGES.md','REPORT_RECREATION_QA.md','REPORT_ACCESSIBILITY_QA.md','PREMIUM_ENFORCEMENT_VALIDATION.md','LOCALIZATION_024_QA.md','LAT_024_RESTORE_RETENTION.md','CI_RECOVERY_024.md']:
            path=DEST/'reports'/name
            if path.is_file():archive.write(path,path.relative_to(ROOT))
    for source,destination in [
        ('app/build/outputs/apk/debug/app-debug.apk','android/debug/Carmaintro-debug.apk'),
        ('app/build/outputs/apk/release/app-release-unsigned.apk','android/release/Carmaintro-release-unsigned.apk')]:
        path=ROOT/source
        if path.exists():
            if 'unsigned' in source and path.stat().st_mtime<(ROOT/'app/build/outputs/apk/debug/app-debug.apk').stat().st_mtime:continue
            target=DEST/destination;target.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(path,target)
    tests=[]
    for folder in ['app/build/test-results/testDebugUnitTest','app/build/outputs/androidTest-results/connected']:
        directory=ROOT/folder
        if directory.exists():
            for path in directory.rglob('TEST-*.xml'):
                # Old connected-test XML must not be presented as evidence for a newer APK.
                apk=ROOT/'app/build/outputs/apk/debug/app-debug.apk'
                if apk.exists() and path.stat().st_mtime<apk.stat().st_mtime:continue
                try:
                    root=ET.parse(path).getroot()
                    tests.append({'source':str(path.relative_to(ROOT)),'tests':int(root.attrib.get('tests',0)),'failures':int(root.attrib.get('failures',0)),'errors':int(root.attrib.get('errors',0)),'skipped':int(root.attrib.get('skipped',0))})
                except ET.ParseError:
                    tests.append({'source':str(path.relative_to(ROOT)),'status':'FAIL','reason':'Malformed test XML'})
    device_logs=[DEST/'reports/worldwide-device-tests.log',DEST/'reports/premium-icon-device-tests.log',DEST/'reports/amazon-key-regression-device-tests.log',DEST/'reports/lat-resale-regression-device-tests.log']
    device_log=max((path for path in device_logs if path.exists()),key=lambda path:path.stat().st_mtime,default=device_logs[0])
    apk=ROOT/'app/build/outputs/apk/debug/app-debug.apk'
    if device_log.exists() and apk.exists() and device_log.stat().st_mtime>=apk.stat().st_mtime:
        output=device_log.read_text(encoding='utf-8-sig',errors='replace')
        result=re.search(r'OK \((\d+) tests?\)',output)
        tests.append({'source':str(device_log.relative_to(ROOT)),'tests':int(result.group(1)) if result else 0,'status':'PASS' if result and 'FAILURES!!!' not in output else 'FAIL','apk_sha256':hashlib.sha256(apk.read_bytes()).hexdigest()})
    (DEST/'reports/test-summary.json').write_text(json.dumps(tests,indent=2),encoding='utf-8')
    rows=[]
    for path in sorted(DEST.rglob('*')):
        if path.is_file() and path.name!='DELIVERABLES_MANIFEST.csv':
            rows.append([str(path.relative_to(ROOT)),path.stat().st_size,hashlib.sha256(path.read_bytes()).hexdigest()])
    with (DEST/'DELIVERABLES_MANIFEST.csv').open('w',newline='',encoding='utf-8') as stream:
        writer=csv.writer(stream);writer.writerow(['path','bytes','sha256']);writer.writerows(rows)
    print(f'Collected {len(rows)} real files and {len(tests)} test reports.')

if __name__=='__main__':collect()

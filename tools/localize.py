"""Development-time Android translation validation and optional DeepL integration.

Validate: python tools/localize.py
Translate an approved locale: DEEPL_API_KEY in environment, then --translate de
No credentials, private records, or network clients are included in the Android app.
"""
import argparse
import csv
import hashlib
import json
import os
from pathlib import Path
import re
import urllib.parse
import urllib.request
import xml.etree.ElementTree as ET
from xml.sax.saxutils import escape

ROOT = Path(__file__).resolve().parents[1]
RES = ROOT / 'app/src/main/res'
OUT = ROOT / 'deliverables/localization'
TARGETS = ['en-GB','en-US','en-AU','es-ES','es-419','fr-FR','fr-CA','de-DE','it-IT','pt-BR','pt-PT','nl-NL','pl-PL','sv-SE','ja-JP','hi-IN','ar','tr-TR','id-ID','ko-KR','zh-Hans','zh-Hant']
PLACEHOLDER = re.compile(r'%(?:\d+\$)?[dsf]|\{[\w]+\}')
FOLDERS={'en-GB':['values'],'en-US':['values','values-en-rUS'],'en-AU':['values','values-en-rAU'],'es-ES':['values-es'],'es-419':['values-es','values-b+es+419'],'fr-FR':['values-fr'],'fr-CA':['values-fr','values-fr-rCA'],'de-DE':['values-de'],'it-IT':['values-it'],'pt-BR':['values-pt','values-pt-rBR'],'pt-PT':['values-pt'],'nl-NL':['values-nl'],'pl-PL':['values-pl'],'sv-SE':['values-sv'],'ja-JP':['values-ja'],'hi-IN':['values-hi'],'ar':['values-ar'],'tr-TR':['values-tr'],'id-ID':['values-in'],'ko-KR':['values-ko'],'zh-Hans':['values-b+zh+Hans'],'zh-Hant':['values-b+zh+Hant']}
FORMS={'ar':{'zero','one','two','few','many','other'},'pl':{'one','few','many','other'},'ja':{'other'},'ko':{'other'},'zh':{'other'},'id':{'other'}}

def read(path):
    nodes=[node for node in ET.parse(path).getroot() if node.tag=='string']
    names=[node.attrib['name'] for node in nodes]
    if len(set(names))!=len(names):raise ValueError(f'Duplicate string in {path}')
    return {node.attrib['name']: ''.join(node.itertext()) for node in nodes}

def validate():
    OUT.mkdir(parents=True, exist_ok=True)
    source = read(RES/'values/strings.xml')
    rows = []
    invalid = []
    plural_source=ET.parse(RES/'values/plurals.xml').getroot()
    for locale in TARGETS:
        lang = locale.split('-')[0]
        translated={};plural_nodes={}
        for folder in FOLDERS[locale]:
            path=RES/folder/'strings.xml'
            if path.exists():translated.update(read(path))
            path=RES/folder/'plurals.xml'
            if path.exists():
                nodes=list(ET.parse(path).getroot());names=[n.attrib['name'] for n in nodes]
                if len(set(names))!=len(names):raise ValueError(f'Duplicate plural in {path}')
                plural_nodes.update({node.attrib['name']:node for node in nodes})
        missing = sorted(set(source)-set(translated))
        if missing:invalid.append(f'{locale}:missing-strings:{len(missing)}')
        missing_plurals={n.attrib['name'] for n in plural_source}-set(plural_nodes)
        if missing_plurals:invalid.append(f'{locale}:missing-plurals:{len(missing_plurals)}')
        for node in plural_source:
            translated_node=plural_nodes.get(node.attrib['name'])
            if translated_node is not None:
                forms={item.attrib['quantity']:item.text or '' for item in translated_node}
                required=FORMS.get(lang,{'one','other'})
                if not required.issubset(forms):invalid.append(f'{locale}:{node.attrib["name"]}:missing-plural-form')
                expected=sorted(PLACEHOLDER.findall(node.find("item[@quantity='other']").text))
                for quantity,value in forms.items():
                    if sorted(PLACEHOLDER.findall(value))!=expected:invalid.append(f'{locale}:{node.attrib["name"]}:{quantity}')
        for key, value in translated.items():
            if key not in source or sorted(PLACEHOLDER.findall(source[key])) != sorted(PLACEHOLDER.findall(value)):
                invalid.append(f'{locale}:{key}')
        rows.append({'locale': locale, 'resource_folders':FOLDERS[locale],'source_strings': len(source), 'translated_strings': len(set(translated)&set(source)), 'source_plurals':len(plural_source),'translated_plurals':len(plural_nodes),'coverage_percent': round(100*(len(source)-len(missing))/len(source),2), 'human_review': 'NOT TESTED', 'voice_device_test': 'NOT TESTED', 'listing_approved': False, 'missing_keys': missing})
    (OUT/'coverage.json').write_text(json.dumps({'locales':rows,'invalid_placeholders':invalid,'note':'Missing resources fall back to English. Coverage is not translation quality or device compatibility.'},ensure_ascii=False,indent=2),encoding='utf-8')
    with (OUT/'locale-matrix.csv').open('w',newline='',encoding='utf-8') as stream:
        writer=csv.writer(stream);writer.writerow(['locale','interface_coverage','review','listing','distribution','speech','tts','inspection_jurisdiction'])
        for row in rows: writer.writerow([row['locale'],row['coverage_percent'],'NOT TESTED','NOT TESTED','NOT TESTED','NOT TESTED','NOT TESTED','user-selected; independent of language'])
    print(f'Validated {len(source)} source strings across {len(rows)} target locales; placeholder errors: {len(invalid)}')
    if invalid: raise SystemExit(1)

def translate(language):
    key=os.environ.get('DEEPL_API_KEY')
    if not key: raise SystemExit('BLOCKED: set DEEPL_API_KEY for an approved translation account. No request was sent.')
    if language not in {'de','es','it','pt','nl','pl','sv','ja','ar','tr','id','ko','zh','hi','fr'}: raise SystemExit('Unsupported target code')
    source=read(RES/'values/strings.xml')
    cachepath=OUT/'translation-cache.json'
    cache=json.loads(cachepath.read_text(encoding='utf-8')) if cachepath.exists() else {}
    translated={}
    for name,text in source.items():
        digest=hashlib.sha256((language+'\0'+text).encode()).hexdigest()
        if digest not in cache:
            placeholders=PLACEHOLDER.findall(text)
            protected=PLACEHOLDER.sub(lambda match: '<x>'+escape(match.group())+'</x>',text)
            body=urllib.parse.urlencode({'text':protected,'target_lang':language.upper(),'tag_handling':'xml','ignore_tags':'x'}).encode()
            request=urllib.request.Request('https://api-free.deepl.com/v2/translate',data=body,headers={'Authorization':'DeepL-Auth-Key '+key})
            with urllib.request.urlopen(request,timeout=30) as response: value=json.load(response)['translations'][0]['text']
            value=re.sub(r'</?x>','',value)
            if sorted(placeholders)!=sorted(PLACEHOLDER.findall(value)): raise SystemExit(f'Placeholder validation failed for {name}')
            cache[digest]=value
            OUT.mkdir(parents=True,exist_ok=True);cachepath.write_text(json.dumps(cache,ensure_ascii=False,indent=2),encoding='utf-8')
        translated[name]=cache[digest]
    # Stage only: require terminology and safety review before integrating or advertising.
    destination=OUT/'staged'/f'values-{language}'/'strings.xml'
    destination.parent.mkdir(parents=True,exist_ok=True)
    destination.write_text('<resources>\n'+''.join(f'  <string name="{name}">{escape(value).replace(chr(39),chr(92)+chr(39))}</string>\n' for name,value in translated.items())+'</resources>\n',encoding='utf-8')
    print(f'Staged {len(translated)} translations at {destination}. Human review required.')

if __name__=='__main__':
    parser=argparse.ArgumentParser();parser.add_argument('--translate');args=parser.parse_args()
    if args.translate: translate(args.translate)
    validate()

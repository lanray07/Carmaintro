"""Build reviewable listing copy from implemented, localized product capabilities."""
from pathlib import Path
import json
from localize import FOLDERS, TARGETS, RES, read

ROOT=Path(__file__).resolve().parents[1]
OUT=ROOT/'deliverables/store-assets/metadata/localized-drafts'
OUT.mkdir(parents=True,exist_ok=True)
manifest=[]
for locale in TARGETS:
    strings={}
    for folder in FOLDERS[locale]:
        path=RES/folder/'strings.xml'
        if path.exists():strings.update(read(path))
    def text(key):return strings[key].replace("\\'","'").replace('\\"','"')
    headline=text('resale_intro')
    feature_keys=['maintenance','record_history','running_costs','fuel_consumption','charging_rate','quotes','documents','encrypted_backup','report_title']
    description=text('welcome_body')+'\n\n'+text('resale_intro')+'\n\n'+'\n'.join('• '+text(key) for key in feature_keys)+'\n\n'+text('report_disclosure')+'\n\n'+text('document_privacy')+'\n\n'+text('purchase_one_time')
    file=OUT/f'{locale}.md'
    file.write_text('# '+text('app_name')+'\n\n'+headline+'\n\n'+description+'\n',encoding='utf-8')
    manifest.append({'locale':locale,'file':file.name,'title':text('app_name'),'headline_characters':len(headline),'description_characters':len(description),'candidate_search_terms':[text(k) for k in ['maintenance','service','fuel','expenses','report_title']],'linguistic_review':'NOT TESTED','store_policy_limits':'NOT VERIFIED','listing_approved':False,'search_volume':'NOT MEASURED'})
(OUT/'manifest.json').write_text(json.dumps(manifest,ensure_ascii=False,indent=2),encoding='utf-8')
print(f'Generated {len(manifest)} localized listing drafts. Store policy, language and search-demand review remain required.')

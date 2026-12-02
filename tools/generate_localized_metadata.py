"""Build reviewable listing copy from implemented, localized product capabilities."""
from pathlib import Path
import json
from localize import FOLDERS, TARGETS, RES, read

ROOT=Path(__file__).resolve().parents[1]
OUT=ROOT/'deliverables/store-assets/metadata/localized-drafts'
OUT.mkdir(parents=True,exist_ok=True)
manifest=[]
amazon={}
amazon_locales={'en-US':'en-US','en-GB':'en-GB','en-AU':'en-AU','en-IN':'en-GB','de-DE':'de-DE','es-ES':'es-ES','es-MX':'es-419','fr-FR':'fr-FR','it-IT':'it-IT','ja-JP':'ja-JP','nl-NL':'nl-NL','pl-PL':'pl-PL','pt-BR':'pt-BR','pt-PT':'pt-PT','sv-SE':'sv-SE'}
for locale in TARGETS:
    strings={}
    for folder in FOLDERS[locale]:
        path=RES/folder/'strings.xml'
        if path.exists():strings.update(read(path))
    def text(key):return strings[key].replace("\\'","'").replace('\\"','"')
    headline=text('resale_intro')
    feature_keys=['report_title','maintenance','record_history','running_costs','fuel_consumption','charging_rate','quotes','documents']
    description='\n\n'.join([text('welcome_body'),headline,'\n'.join('• '+text(key) for key in feature_keys),text('premium_access_note'),text('report_disclosure'),text('document_privacy'),text('purchase_one_time'),text('purchase_privacy')])
    for store_locale,source_locale in amazon_locales.items():
        if locale==source_locale:
            fields={'title':text('app_name'),'short_description':headline,'long_description':description,'features':'\n'.join(text(key) for key in feature_keys),'keywords':', '.join(text(k) for k in ['maintenance','service','fuel','expenses','report_title']),'source_locale':locale,'linguistic_review':'DRAFT — owner/human review pending','premium_policy_version':1}
            assert len(fields['title'])<=200 and len(headline)<=1200 and len(description)<=4000, f'Amazon field exceeds observed console limit: {store_locale}'
            amazon[store_locale]=fields
    file=OUT/f'{locale}.md'
    file.write_text('# '+text('app_name')+'\n\n'+headline+'\n\n'+description+'\n',encoding='utf-8')
    manifest.append({'locale':locale,'file':file.name,'title':text('app_name'),'headline_characters':len(headline),'description_characters':len(description),'candidate_search_terms':[text(k) for k in ['maintenance','service','fuel','expenses','report_title']],'linguistic_review':'NOT TESTED','store_policy_limits':'NOT VERIFIED','listing_approved':False,'search_volume':'NOT MEASURED'})
(OUT/'manifest.json').write_text(json.dumps(manifest,ensure_ascii=False,indent=2),encoding='utf-8')
(OUT/'amazon-submission-drafts.json').write_text(json.dumps(amazon,ensure_ascii=False,indent=2),encoding='utf-8')
print(f'Generated {len(manifest)} localized listing drafts. Store policy, language and search-demand review remain required.')

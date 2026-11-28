"""Import Codex-authored translation drafts; reject incomplete or reordered catalogs."""
import json
import sys
from pathlib import Path
from xml.sax.saxutils import escape
import xml.etree.ElementTree as ET

ROOT=Path(__file__).resolve().parents[1]
RES=ROOT/'app/src/main/res'
def write(locale, data):
    source=[n.attrib['name'] for n in ET.parse(RES/'values/strings.xml').getroot()]
    snapshot=json.loads((ROOT/'tools/locales/catalog-keys.json').read_text(encoding='utf-8'))
    if source[:len(snapshot)]!=snapshot:raise ValueError('Source catalog order changed. Update the keyed translation catalog before importing positional drafts.')
    extra=set(source)-set(snapshot)
    existing=RES/f'values-{locale}'/'strings.xml'
    supplemental=[node for node in ET.parse(existing).getroot() if node.attrib['name'] in extra] if existing.exists() else []
    if {node.attrib['name'] for node in supplemental}!=extra:raise ValueError('Generate supplemental workflow translations before reimporting this draft.')
    source=snapshot
    if len(data)!=len(source):raise ValueError(f'{locale}: expected {len(source)} strings, got {len(data)}')
    target=RES/f'values-{locale}';target.mkdir(exist_ok=True)
    def android(value):
        # Android treats both quotes and apostrophes specially, even in XML text.
        return escape(value).replace('"','\\"').replace("'","\\'")
    (target/'strings.xml').write_text('<resources>\n'+''.join(f'    <string name="{k}">{android(v)}</string>\n' for k,v in zip(source,data))+''.join(ET.tostring(n,encoding='unicode') for n in supplemental)+'</resources>\n',encoding='utf-8')
if __name__=='__main__':
    path=Path(sys.argv[2]);raw=path.read_text(encoding='utf-8')
    write(sys.argv[1],json.loads(raw) if path.suffix=='.json' else raw.splitlines())

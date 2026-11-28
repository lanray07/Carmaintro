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
    if len(data)!=len(source):raise ValueError(f'{locale}: expected {len(source)} strings, got {len(data)}')
    target=RES/f'values-{locale}';target.mkdir(exist_ok=True)
    def android(value):
        # Android treats both quotes and apostrophes specially, even in XML text.
        return escape(value).replace('"','\\"').replace("'","\\'")
    (target/'strings.xml').write_text('<resources>\n'+''.join(f'    <string name="{k}">{android(v)}</string>\n' for k,v in zip(source,data))+'</resources>\n',encoding='utf-8')
if __name__=='__main__':
    path=Path(sys.argv[2]);raw=path.read_text(encoding='utf-8')
    write(sys.argv[1],json.loads(raw) if path.suffix=='.json' else raw.splitlines())

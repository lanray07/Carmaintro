"""Generate a readable owner-review copy from the canonical public HTML."""
from html.parser import HTMLParser
from pathlib import Path
import re

ROOT=Path(__file__).resolve().parents[1]
class Review(HTMLParser):
    def __init__(self):super().__init__();self.active=False;self.parts=[];self.links=[]
    def handle_starttag(self,tag,attrs):
        if tag=='main':self.active=True
        if not self.active:return
        if tag in ('h1','h2'):self.parts.append('\n\n'+('# ' if tag=='h1' else '## '))
        elif tag=='p':self.parts.append('\n\n')
        elif tag=='li':self.parts.append('\n- ')
        elif tag=='a':self.parts.append('[');self.links.append(dict(attrs).get('href',''))
        elif tag=='strong':self.parts.append('**')
    def handle_endtag(self,tag):
        if not self.active:return
        if tag=='a':self.parts.append(']('+self.links.pop()+')')
        elif tag=='strong':self.parts.append('**')
        elif tag in ('p','h1','h2','li','ul','header','footer'):self.parts.append('\n')
        if tag=='main':self.active=False
    def handle_data(self,data):
        if self.active:self.parts.append(re.sub(r'\s+',' ',data))

if __name__=='__main__':
    parser=Review();parser.feed((ROOT/'docs/public/privacy.html').read_text(encoding='utf-8'))
    body=re.sub(r'\n{3,}','\n\n','\n'.join(line.strip() for line in ''.join(parser.parts).splitlines())).strip()
    intro='# Privacy notice — published 2 December 2026\n\nThe owner approved publication naming **Lanray** as operator and **banksmi@mail.com** as public privacy contact. The text below is generated from the deployed `docs/public/privacy.html`; no company suffix or registered address has been inferred. This product notice is not a legal-compliance certification. Ongoing regional legal and provider-arrangement review remains a release responsibility.\n\nPublic address: https://carmaintro-privacy.lanraybanks.workers.dev/privacy. HTTPS GET/HEAD, exact source content, response headers, Amazon URL persistence and navigation from the Amazon-distributed Fire build were verified on 2 December 2026. The full external notice is English; native privacy summaries and policy-link UI are localized drafts.\n\n---\n\n'
    (ROOT/'docs/PRIVACY_POLICY_DRAFT.md').write_text(intro+body+'\n',encoding='utf-8')
    print('Rendered the privacy notice from canonical public HTML.')

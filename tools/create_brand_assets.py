from pathlib import Path
import json,csv
from PIL import Image,ImageDraw
out=Path('deliverables/brand-assets/icons');out.mkdir(parents=True,exist_ok=True)
svg='''<svg xmlns="http://www.w3.org/2000/svg" width="1024" height="1024" viewBox="0 0 108 108"><rect width="108" height="108" rx="22" fill="#172B42"/><path fill="#258D7A" d="M20 44 30 28h43l13 19v25h-8v-8H30v8h-8V48zm13-9-6 12h50l-8-12z"/><path d="m42 60 9 9 19-19" fill="none" stroke="#FAF8F3" stroke-width="6" stroke-linecap="round" stroke-linejoin="round"/></svg>'''
(out/'carmaintro-master.svg').write_text(svg,encoding='utf-8')
for size in (1024,512,192):
 scale=size/108
 im=Image.new('RGBA',(size,size),(0,0,0,0));d=ImageDraw.Draw(im)
 d.rounded_rectangle((0,0,size,size),radius=22*scale,fill='#172B42')
 d.polygon([(x*scale,y*scale) for x,y in [(20,44),(30,28),(73,28),(86,47),(86,72),(78,72),(78,64),(30,64),(30,72),(22,72),(22,48)]],fill='#258D7A')
 d.polygon([(x*scale,y*scale) for x,y in [(33,35),(27,47),(77,47),(69,35)]],fill='#172B42')
 d.line([(42*scale,60*scale),(51*scale,69*scale),(70*scale,50*scale)],fill='#FAF8F3',width=round(6*scale),joint='curve')
 im.save(out/f'carmaintro-{size}.png')
print('Exported original SVG and 3 icon PNG sizes.')

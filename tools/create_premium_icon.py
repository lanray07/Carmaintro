"""Original vector-first Carmaintro icon. One geometry feeds SVG, Android and PNG exports."""
from pathlib import Path
import json
import re
import xml.etree.ElementTree as ET
from PIL import Image,ImageDraw
import aggdraw

ROOT=Path(__file__).resolve().parents[1]
OUT=ROOT/'deliverables/brand-assets/icons/premium-v2'
OUT.mkdir(parents=True,exist_ok=True)
LAYERS=[
 ('body','M28 50 L34 39 C36 35 39 33 43 33 L65 33 C70 33 73 36 75 40 L81 52 L81 70 C81 74 79 76 75 76 L72 76 L72 68 L36 68 L36 76 L32 76 C28 76 26 73 26 70 L26 56 C26 53 27 52 28 50 Z','#F6F3E9'),
 ('glass','M38 41 C39 38 41 37 44 37 L64 37 C67 37 69 39 70 41 L74 49 L34 49 Z','#1A3848'),
 ('face','M29 54 C41 51 66 51 78 54 L78 63 C78 67 75 69 71 69 L36 69 C32 69 29 67 29 63 Z',('teal','#2DA489','#166E61',52,70)),
 ('lamp-left','M34 56 L40 56 C41 56 42 57 42 58 C42 59 41 60 40 60 L34 60 C33 60 32 59 32 58 C32 57 33 56 34 56 Z','#FAF8F3'),
 ('lamp-right','M68 56 L74 56 C75 56 76 57 76 58 C76 59 75 60 74 60 L68 60 C67 60 66 59 66 58 C66 57 67 56 68 56 Z','#FAF8F3'),
 ('grille','M46 60 L60 60 C61 60 62 61 62 62 C62 63 61 64 60 64 L46 64 C45 64 44 63 44 62 C44 61 45 60 46 60 Z','#103E40'),
 ('page-shadow','M65 62 L72 62 L81 69 L81 79 C81 83 78 85 74 85 L63 85 C59 85 56 82 56 78 L56 68 C56 64 60 62 65 62 Z','#40102030'),
 ('page','M65 60 L72 60 L79 67 L79 77 C79 80 77 82 74 82 L63 82 C60 82 58 80 58 77 L58 66 C58 62 61 60 65 60 Z','#D9BD83'),
 ('fold','M72 60 L72 65 C72 67 73 67 75 67 L79 67 Z','#F6E3B3'),
 ('line-one','M64 70 L72 70 C73 70 73 72 72 72 L64 72 C63 72 63 70 64 70 Z','#263C48'),
 ('line-two','M64 75 L70 75 C71 75 71 77 70 77 L64 77 C63 77 63 75 64 75 Z','#263C48')
]
def rgb(value):return tuple(int(value[i:i+2],16) for i in (1,3,5))
def gradient(size,top,bottom,start=0,end=108):
    image=Image.new('RGBA',(size,size));draw=ImageDraw.Draw(image);a=rgb(top);b=rgb(bottom)
    for y in range(size):
        t=max(0,min(1,(y*108/size-start)/(end-start)))
        draw.line((0,y,size,y),fill=tuple(round(x+(z-x)*t) for x,z in zip(a,b))+(255,))
    return image
def symbol_mask(size,d):
    mask=Image.new('L',(size,size));draw=aggdraw.Draw(mask);scale=size/108
    # Scale before curve flattening so small-radius curves stay smooth in store exports.
    scaled=re.sub(r'-?\d+(?:\.\d+)?',lambda m:str(float(m.group())*scale*.94+scale*3.24),d)
    draw.symbol((0,0),aggdraw.Symbol(scaled),aggdraw.Brush('white'));draw.flush();return mask
def png(size):
    image=gradient(size,'#234354','#10283A')
    for name,d,fill in LAYERS:
        mask=symbol_mask(size,d)
        if isinstance(fill,tuple):layer=gradient(size,fill[1],fill[2],fill[3],fill[4])
        elif len(fill)==9:
            alpha=int(fill[1:3],16);layer=Image.new('RGBA',(size,size),rgb('#'+fill[3:])+(alpha,))
            mask=mask.point(lambda x:x*alpha//255)
        else:layer=Image.new('RGBA',(size,size),fill)
        image.paste(layer,(0,0),mask)
    return image.convert('RGB')

defs='<defs><linearGradient id="bg" x1="0" y1="0" x2="0" y2="1"><stop stop-color="#234354"/><stop offset="1" stop-color="#10283A"/></linearGradient><linearGradient id="teal" x1="0" y1="52" x2="0" y2="70" gradientUnits="userSpaceOnUse"><stop stop-color="#2DA489"/><stop offset="1" stop-color="#166E61"/></linearGradient></defs>'
paths=[]
for name,d,fill in LAYERS:
    opacity=''
    if isinstance(fill,tuple):color='url(#teal)'
    elif len(fill)==9:color='#'+fill[3:];opacity=f' opacity="{int(fill[1:3],16)/255:.4f}"'
    else:color=fill
    paths.append(f'<path id="{name}" d="{d}" fill="{color}"{opacity}/>')
svg='<svg xmlns="http://www.w3.org/2000/svg" width="1024" height="1024" viewBox="0 0 108 108">'+defs+'<path fill="url(#bg)" d="M0 0 L108 0 L108 108 L0 108Z"/><g transform="translate(3.24 3.24) scale(.94)">'+''.join(paths)+'</g></svg>\n'
(OUT/'carmaintro-premium-master.svg').write_text(svg,encoding='utf-8')
for size in [1024,512,192,114,96,48]:png(size*2).resize((size,size),Image.Resampling.LANCZOS).save(OUT/f'carmaintro-premium-{size}.png')
diamond='M3 8 L7 3 L17 3 L21 8 L12 22 Z M3 8 L21 8 M7 3 L9 8 L12 22 L15 8 L17 3'
(OUT/'premium-diamond.svg').write_text('<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" width="256" height="256"><path d="'+diamond+'" fill="none" stroke="#99712B" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"/></svg>\n',encoding='utf-8')

ANDROID='http://schemas.android.com/apk/res/android';AAPT='http://schemas.android.com/aapt'
ET.register_namespace('android',ANDROID);ET.register_namespace('aapt',AAPT)
def attr(**values):return {f'{{{ANDROID}}}{key}':str(value) for key,value in values.items()}
def vector():return ET.Element('vector',attr(width='108dp',height='108dp',viewportWidth=108,viewportHeight=108))
def path(parent,d,fill):
    node=ET.SubElement(parent,'path',attr(pathData=d))
    if isinstance(fill,tuple):
        item=ET.SubElement(node,f'{{{AAPT}}}attr',{'name':'android:fillColor'})
        grad=ET.SubElement(item,'gradient',attr(startX=0,startY=fill[3],endX=0,endY=fill[4],type='linear'))
        ET.SubElement(grad,'item',attr(offset=0,color=fill[1]));ET.SubElement(grad,'item',attr(offset=1,color=fill[2]))
    else:node.set(f'{{{ANDROID}}}fillColor',fill)
    return node
def save(root,name):
    ET.indent(root,space='    ');ET.ElementTree(root).write(ROOT/'app/src/main/res/drawable'/name,encoding='utf-8',xml_declaration=True)
foreground=vector();group=ET.SubElement(foreground,'group',attr(pivotX=54,pivotY=54,scaleX='.94',scaleY='.94'))
for name,d,fill in LAYERS:path(group,d,fill)
save(foreground,'ic_brand_premium.xml')
background=vector();path(background,'M0 0 L108 0 L108 108 L0 108 Z',('bg','#234354','#10283A',0,108));save(background,'ic_brand_background.xml')
mono=vector();g=ET.SubElement(mono,'group',attr(pivotX=54,pivotY=54,scaleX='.94',scaleY='.94'))
outer=LAYERS[0][1]+' '+LAYERS[1][1]+' '+LAYERS[2][1]
path(g,outer,'#FFFFFF').set(f'{{{ANDROID}}}fillType','evenOdd')
path(g,LAYERS[7][1]+' '+LAYERS[9][1]+' '+LAYERS[10][1],'#FFFFFF').set(f'{{{ANDROID}}}fillType','evenOdd');save(mono,'ic_brand_monochrome_premium.xml')
(OUT/'DESIGN.md').write_text('# Carmaintro premium icon v2\n\nOriginal vector-first artwork: ivory vehicle, teal enamel front and warm-gold history document on deep navy. The document is a record motif, not a verification badge. No text, stock assets or third-party logo is used. SVG, Android adaptive layers, monochrome mask and PNGs share the same paths. No image-generation model was used.\n\nThe app store PNG is full-bleed and opaque; the launcher applies its own mask. Existing v1 master assets are retained.\n',encoding='utf-8')
print('Exported premium v2 SVG, Android layers and six PNG sizes.')

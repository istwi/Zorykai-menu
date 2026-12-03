#!/usr/bin/env python3
"""Deterministic, pixel-aligned 1.21.1 purchase-only art. No container/inventory texture overrides."""
from pathlib import Path
from PIL import Image, ImageDraw
import json,zipfile,hashlib
ROOT=Path(__file__).resolve().parents[1]
PACK=ROOT/'resource-pack'; NS='zorykaimenus_purchase'
import shutil
for old in [PACK/'assets/minecraft',PACK/f'assets/{NS}/models',PACK/f'assets/{NS}/textures/item']:
 if old.exists():shutil.rmtree(old)
# Original variable-width 5x7 pixel lettering; no global Minecraft font override.
PATTERNS={
'A':'01110/10001/10001/11111/10001/10001/10001',
'C':'01111/10000/10000/10000/10000/10000/01111',
'F':'11111/10000/10000/11110/10000/10000/10000',
'I':'111/010/010/010/010/010/111',
'M':'10001/11011/10101/10101/10001/10001/10001',
'P':'11110/10001/10001/11110/10000/10000/10000',
'Q':'01110/10001/10001/10001/10101/10010/01101',
'S':'01111/10000/10000/01110/00001/00001/11110',
'T':'11111/00100/00100/00100/00100/00100/00100',
'U':'10001/10001/10001/10001/10001/10001/01110',
'V':'10001/10001/10001/10001/10001/01010/00100',
'Z':'11111/00001/00010/00100/01000/10000/11111',
'a':'00000/00000/01110/00001/01111/10001/01111',
'c':'00000/00000/01111/10000/10000/10000/01111',
'd':'00001/00001/01111/10001/10001/10001/01111',
'e':'00000/00000/01110/10001/11111/10000/01111',
'f':'00110/01001/01000/11100/01000/01000/01000',
'g':'00000/00000/01111/10001/10001/01111/00001/01110',
'h':'10000/10000/11110/10001/10001/10001/10001',
'i':'010/000/110/010/010/010/111',
'l':'110/010/010/010/010/010/111',
'm':'00000/00000/11010/10101/10101/10101/10101',
'n':'00000/00000/11110/10001/10001/10001/10001',
'o':'00000/00000/01110/10001/10001/10001/01110',
'p':'00000/00000/11110/10001/10001/10001/11110/10000',
'r':'00000/00000/10110/11000/10000/10000/10000',
's':'00000/00000/01111/10000/01110/00001/11110',
'á':'00010/00100/01110/00001/01111/10001/01111',
'ó':'00010/00100/01110/10001/10001/10001/01110',
't':'0100/0100/1110/0100/0100/0101/0010',
'u':'00000/00000/10001/10001/10001/10011/01101',
'x':'00000/00000/10001/01010/00100/01010/10001',
'0':'01110/10001/10011/10101/11001/10001/01110',
'1':'010/110/010/010/010/010/111',
'4':'00010/00110/01010/10010/11111/00010/00010',
'6':'00110/01000/10000/11110/10001/10001/01110',
'+':'00000/00100/00100/11111/00100/00100/00000',
'-':'00000/00000/00000/11111/00000/00000/00000',
'.':'0/0/0/0/0/1/1',
' ':'000/000/000/000/000/000/000'
}
def save_json(path,data):path.parent.mkdir(parents=True,exist_ok=True);path.write_text(json.dumps(data,ensure_ascii=False,indent=2)+'\n')
def width(value):return sum(len(PATTERNS[ch].split('/')[0])+1 for ch in value)-1
LABELS=[]
def text(im,xy,value,color):
 d=ImageDraw.Draw(im);x,y=xy;start=x
 for ch in value:
  lines=PATTERNS[ch].split('/')
  for row,line in enumerate(lines):
   for col,v in enumerate(line):
    if v=='1':d.point((x+col,y+row),fill=color)
  x+=len(lines[0])+1
 LABELS.append((start,y,x-1,y+max(len(PATTERNS[ch].split('/')) for ch in value),value))
BLUE='#667ca5';LIGHT='#ffffff';DARK='#c6c6c6';EDGE='#373737'
im=Image.new('RGBA',(256,256),(0,0,0,0));d=ImageDraw.Draw(im)
# Preserve the real container frame and inventory transition; mask only its interior.
d.rectangle((7,4,168,125),fill=DARK)
text(im,((176-width('Confirmar compra'))//2,6),'Confirmar compra','#303030')
d.line((7,14,168,14),fill='#929292');d.line((7,15,168,15),fill='#ffffff')
def bevel(rect,raised=True):
 x1,y1,x2,y2=rect
 d.rectangle(rect,fill='#bcbcbc' if raised else '#8b8b8b')
 if raised:
  for y in range(y1+1,y2):
   shade=202-(y-y1)*18//max(1,y2-y1);d.line((x1+1,y,x2-1,y),fill=(shade,shade,shade,255))
 top,bottom=('#373737','#373737') if raised else ('#373737','#ffffff')
 d.line((x1,y2,x1,y1,x2,y1),fill=top)
 d.line((x1,y2,x2,y2,x2,y1),fill=bottom)
 if raised:
  d.line((x1+1,y2-2,x1+1,y1+1,x2-2,y1+1),fill='#ffffff')
  d.line((x1+1,y2-1,x2-1,y2-1,x2-1,y1+1),fill='#909090')
 else:
  d.line((x1+1,y2-1,x1+1,y1+1,x2-1,y1+1),fill='#686868')
# Large 3x3 product frame; no redundant labels or financial indicator grid.
PRODUCT_FRAME=(7,17,60,73)
MAXIMUM_FRAME=(61,53,167,73)
bevel(PRODUCT_FRAME,False)
# Recessed display with a three-pixel rim; the native item remains centered at (34,44).
d.line((8,72,8,18,59,18),fill='#555555')
d.line((9,71,9,19,58,19),fill='#717171')
d.line((10,70,10,20,57,20),fill='#7c7c7c')
d.line((9,71,58,71,58,19),fill='#a5a5a5')
d.line((10,70,57,70,57,20),fill='#959595')
for col,row,label in [(3,0,'-1'),(6,0,'+1'),(3,1,'-10'),(6,1,'+10')]:
 x,y=7+18*col,17+18*row
 bevel((x,y,x+52,y+17));text(im,(x+19+(34-width(label))//2,22+18*row),label,'#404040')
bevel(MAXIMUM_FRAME);text(im,(109,59),'Máximo','#404040')
# Breathing room separates the product/quantity region from the final decisions.
d.line((16,80,159,80),fill='#a0a0a0');d.line((16,81,159,81),fill='#ffffff')
for first,label in [(0,'Comprar'),(3,'Cancelar'),(6,'Voltar')]:
 x=7+18*first;bevel((x,86,x+52,123))
 text(im,(x+(54-width(label))//2,113),label,'#404040')
ICON_SLOTS=[10,3,6,12,15,22,37,40,43]
for x1,y1,x2,y2,label in LABELS:
 assert 0<=x1<x2<=175 and 0<=y1<y2<=125,(label,x1,y1,x2,y2)
 for slot in ICON_SLOTS:
  ix,iy=8+18*(slot%9),18+18*(slot//9)
  if slot==22:ix+=7
  if slot in [37,40,43]:iy+=3
  assert x2<=ix or x1>=ix+16 or y2<=iy or y1>=iy+16,('Label overlaps item',label,slot)
# Item footprints must stay strictly inside the footer and maximum borders.
for slot,rect in [(22,(61,53,167,73)),(37,(7,86,59,123)),(40,(61,86,113,123)),(43,(115,86,167,123))]:
 ix,iy=8+18*(slot%9),18+18*(slot//9)
 if slot==22:ix+=7
 if slot in [37,40,43]:iy+=3
 assert rect[0]<ix and rect[1]<iy and ix+15<rect[2] and iy+15<rect[3],('Item touches border',slot)
# Equal bottom edge and centered horizontal groups in the upper section.
assert PRODUCT_FRAME[3]==MAXIMUM_FRAME[3]
assert abs((PRODUCT_FRAME[0]+PRODUCT_FRAME[2])/2-(26+7.5))<=0.5
# Chest + label form a centered group inside the maximum panel.
assert abs(((87+109+width('Máximo'))/2)-((61+167+1)/2))<=1
p=PACK/f'assets/{NS}/textures/gui/purchase_confirm.png';p.parent.mkdir(parents=True,exist_ok=True);im.save(p)
save_json(PACK/'pack.mcmeta',{'pack':{'pack_format':34,'description':'Zorykai • compra simples em estilo vanilla • 1.21.1'}})
save_json(PACK/f'assets/{NS}/font/ui.json',{'providers':[{'type':'space','advances':{'\ue100':-8}},{'type':'bitmap','file':f'{NS}:gui/purchase_confirm.png','height':256,'ascent':13,'chars':['\ue000']}]})
# Simple icon and enlarged texture preview are original procedural art, not a screenshot of gameplay.
icon=Image.new('RGBA',(64,64),DARK);ImageDraw.Draw(icon).rounded_rectangle((2,2,61,61),radius=6,outline=BLUE,width=2);text(icon,(29,28),'Z',LIGHT);icon.save(PACK/'pack.png')
preview=im.crop((0,0,176,126)).resize((1056,756),Image.Resampling.NEAREST)
preview.save(ROOT/'docs/purchase-preview.png')
out=ROOT/'dist/v1.4.6';out.mkdir(parents=True,exist_ok=True)
# Reserved model marker applies only to detached menu button stacks.
import copy
for key,entry in json.loads((ROOT/'tools/purchase_model_bases.json').read_text()).items():
 ns,name=key.split(':');base=entry['base'];model=f'{NS}:item/{name}'
 save_json(PACK/f'assets/{NS}/models/item/{name}_base.json',base)
 shifted=copy.deepcopy(base)
 gui=copy.deepcopy(entry['gui']);gui['translation']=entry['offset']
 shifted.setdefault('display',{})['gui']=gui
 save_json(PACK/f'assets/{NS}/models/item/{name}_shifted.json',shifted)
 carrier=copy.deepcopy(base)
 carrier['overrides']=[{'predicate':{'custom_model_data':8910406},'model':model+'_shifted'}, {'predicate':{'custom_model_data':8910407},'model':model+'_base'}]
 save_json(PACK/f'assets/{ns}/models/item/{name}.json',carrier)
with zipfile.ZipFile(out/'Zorykai-Purchase-1.4.6.zip','w',zipfile.ZIP_DEFLATED,compresslevel=9) as z:
 for f in sorted(PACK.rglob('*')):
  if f.is_file():
   info=zipfile.ZipInfo(f.relative_to(PACK).as_posix(),(2026,12,3,0,0,0));info.compress_type=zipfile.ZIP_DEFLATED;info.external_attr=0o644<<16;z.writestr(info,f.read_bytes())
data=(out/'Zorykai-Purchase-1.4.6.zip').read_bytes();(out/'RESOURCEPACK-SHA1.txt').write_text(hashlib.sha1(data).hexdigest()+'\n')
print('Pack SHA-1:',hashlib.sha1(data).hexdigest())

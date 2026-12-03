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
PATTERNS={
'A':'010/101/111/101/101','B':'110/101/110/101/110','C':'011/100/100/100/011','D':'110/101/101/101/110','E':'111/100/110/100/111','F':'111/100/110/100/100','G':'011/100/101/101/011','H':'101/101/111/101/101','I':'111/010/010/010/111','J':'001/001/001/101/010','K':'101/101/110/101/101','L':'100/100/100/100/111','M':'101/111/111/101/101','N':'101/111/111/111/101','O':'010/101/101/101/010','P':'110/101/110/100/100','Q':'010/101/101/111/011','R':'110/101/110/101/101','S':'011/100/010/001/110','T':'111/010/010/010/010','U':'101/101/101/101/111','V':'101/101/101/101/010','W':'101/101/111/111/101','X':'101/101/010/101/101','Y':'101/101/010/010/010','Z':'111/001/010/100/111',
'0':'111/101/101/101/111','1':'010/110/010/010/111','2':'110/001/010/100/111','3':'110/001/010/001/110','4':'101/101/111/001/001','5':'111/100/110/001/110','6':'011/100/111/101/111','7':'111/001/010/010/010','8':'111/101/111/101/111','9':'111/101/111/001/110','+':'000/010/111/010/000','-':'000/000/111/000/000','.':'000/000/000/000/010','$':'010/111/110/011/010','%':'101/001/010/100/101',' ':'000/000/000/000/000'}
def save_json(path,data):path.parent.mkdir(parents=True,exist_ok=True);path.write_text(json.dumps(data,ensure_ascii=False,indent=2)+'\n')
def text(im,xy,value,color,scale=1):
 d=ImageDraw.Draw(im);x,y=xy
 for ch in value.upper():
  for row,line in enumerate(PATTERNS.get(ch,PATTERNS[' ']).split('/')):
   for col,v in enumerate(line):
    if v=='1':d.rectangle((x+col*scale,y+row*scale,x+(col+1)*scale-1,y+(row+1)*scale-1),fill=color)
  x+=4*scale
BLUE='#5555ff';LIGHT='#aaaaff';DARK='#0b101f';EDGE='#252f55'
im=Image.new('RGBA',(256,256),(0,0,0,0));d=ImageDraw.Draw(im)
d.rectangle((0,0,175,125),fill=DARK);d.rectangle((1,1,174,124),outline=BLUE);d.line((2,2,173,2),fill=LIGHT);d.rectangle((4,4,171,15),fill='#101b3f',outline=BLUE)
text(im,(24,5),'CONFIRMAR COMPRA',LIGHT,2)
text(im,(8,5),'Z',BLUE,2);text(im,(160,5),'Z',BLUE,2)
def box(col,row,width=1):
 x,y=7+18*col,17+18*row;d.rectangle((x,y,x+18*width-1,y+17),fill='#111b2c',outline=EDGE);d.line((x+1,y+1,x+18*width-2,y+1),fill=BLUE)
box(0,0,3);d.rectangle((7,17,60,70),fill='#101a2a',outline=BLUE);text(im,(20,21),'PRODUTO',LIGHT);text(im,(18,62),'DETALHES','#8998b5')
for row,pair in enumerate([('UNID.','SALDO'),('VIP','TOTAL'),('APOS','QTD')]):
 for col,label in zip([3,6],pair):
  box(col,row,3);x=28+18*col;y=21+18*row;text(im,(x,y),label,LIGHT);text(im,(x,y+7),'VALOR','#8593ad')
for col,w in [(0,2),(2,2),(4,1),(5,2),(7,2)]:box(col,3,w)
text(im,(28,79),'X1',LIGHT);text(im,(62,79),'X16',LIGHT);text(im,(116,79),'X64',LIGHT);text(im,(154,79),'MAX',LIGHT)
for col,w,label in [(0,2,'-10'),(2,2,'-1'),(5,2,'+1'),(7,2,'+10')]:
 box(col,4,w);text(im,(28+18*col,96),label,LIGHT)
box(4,4)
for col,label,color in [(0,'VOLTAR',LIGHT),(3,'COMPRAR','#75fa91'),(6,'CANCELAR','#ff7272')]:
 box(col,5,3);text(im,(27+18*col,114),label,color)
p=PACK/f'assets/{NS}/textures/gui/purchase_confirm.png';p.parent.mkdir(parents=True,exist_ok=True);im.save(p)
save_json(PACK/'pack.mcmeta',{'pack':{'pack_format':34,'description':'Zorykai • confirmação de COMPRA exclusiva • 1.21.1'}})
save_json(PACK/f'assets/{NS}/font/ui.json',{'providers':[{'type':'space','advances':{'\ue100':-8}},{'type':'bitmap','file':f'{NS}:gui/purchase_confirm.png','height':256,'ascent':13,'chars':['\ue000']}]})
# Simple icon and enlarged texture preview are original procedural art, not a screenshot of gameplay.
icon=Image.new('RGBA',(64,64),DARK);ImageDraw.Draw(icon).rectangle((1,1,62,62),outline=BLUE,width=3);text(icon,(12,17),'Z',LIGHT,8);icon.save(PACK/'pack.png')
preview=im.crop((0,0,176,126)).resize((1056,756),Image.Resampling.NEAREST)
preview.save(ROOT/'docs/purchase-preview.png')
out=ROOT/'dist/v1.4.0';out.mkdir(parents=True,exist_ok=True)
with zipfile.ZipFile(out/'Zorykai-Purchase-1.4.0.zip','w',zipfile.ZIP_DEFLATED,compresslevel=9) as z:
 for f in sorted(PACK.rglob('*')):
  if f.is_file():
   info=zipfile.ZipInfo(f.relative_to(PACK).as_posix(),(2026,12,3,0,0,0));info.compress_type=zipfile.ZIP_DEFLATED;info.external_attr=0o644<<16;z.writestr(info,f.read_bytes())
data=(out/'Zorykai-Purchase-1.4.0.zip').read_bytes();(out/'RESOURCEPACK-SHA1.txt').write_text(hashlib.sha1(data).hexdigest()+'\n')
print('Pack SHA-1:',hashlib.sha1(data).hexdigest())

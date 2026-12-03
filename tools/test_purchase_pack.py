#!/usr/bin/env python3
"""Validate isolation, alpha extent, bitmap metrics, absence of global models and deterministic SHA-1."""
from pathlib import Path
from PIL import Image
import json,hashlib,zipfile,subprocess
root=Path(__file__).resolve().parents[1];pack=root/'resource-pack';out=root/'dist/v1.4.6'
assert json.loads((pack/'pack.mcmeta').read_text())['pack']['pack_format']==34
im=Image.open(pack/'assets/zorykaimenus_purchase/textures/gui/purchase_confirm.png')
assert im.getchannel('A').crop((0,0,7,256)).getbbox() is None
assert im.getchannel('A').crop((169,0,256,256)).getbbox() is None
assert im.size==(256,256) and im.getchannel('A').crop((0,126,256,256)).getbbox() is None
font=json.loads((pack/'assets/zorykaimenus_purchase/font/ui.json').read_text())['providers'];assert font[0]['advances']['\ue100']==-8
assert font[1]['chars']==['\ue000'] and font[1]['ascent']==13 and font[1]['height']==256
# Only guarded item model selectors; no container textures, block textures or global font overrides.
inputs=json.loads((root/'tools/purchase_model_bases.json').read_text())
allowed=set()
for key,entry in inputs.items():
 ns,name=key.split(':');path=f'assets/{ns}/models/item/{name}.json';allowed.add(path)
 carrier=json.loads((pack/path).read_text());base=entry['base']
 assert {k:v for k,v in carrier.items() if k!='overrides'}==base
 overrides=carrier['overrides'];assert [v['predicate']['custom_model_data'] for v in overrides]==[8910406,8910407]
 for value in [0,1,8910405,8910406,8910407,16000000]:
  selected=None
  for v in overrides:
   if value>=v['predicate']['custom_model_data']:selected=v['model']
  assert (selected is not None and selected.endswith('_shifted'))==(value==8910406)
 local=f'assets/zorykaimenus_purchase/models/item/{name}'
 assert json.loads((pack/(local+'_base.json')).read_text())==base
 shifted=json.loads((pack/(local+'_shifted.json')).read_text());gui=shifted['display']['gui']
 assert gui['translation']==entry['offset']
 for attr in ['rotation','scale']:assert gui.get(attr,[0,0,0] if attr=='rotation' else [1,1,1])==entry['gui'].get(attr,[0,0,0] if attr=='rotation' else [1,1,1])
for path in (pack/'assets').rglob('*'):
 if path.is_file() and not path.relative_to(pack).as_posix().startswith('assets/zorykaimenus_purchase/'):
  assert path.relative_to(pack).as_posix() in allowed

source=(root/'src/main/java/com/zorykai/menus/gui/Menus.java').read_text();baseline=subprocess.check_output(['git','show','74ab8e9:src/main/java/com/zorykai/menus/gui/Menus.java'],cwd=root,text=True)
# Existing sales renderer, ordinary renderer, navigation and inventory locking remain byte-for-byte.
assert source[source.index(' private void renderConfirm('):]==baseline[baseline.index(' private void renderConfirm('):]
assert source[:source.index(' public void confirm(')]==baseline[:baseline.index(' public void confirm(')]
assert (root/'src/main/java/com/zorykai/menus/gui/LockedMenu.java').read_bytes()==subprocess.check_output(['git','show','74ab8e9:src/main/java/com/zorykai/menus/gui/LockedMenu.java'],cwd=root)
for name in ['Journal','InventoryPlan','DurableInventory']:
 p=f'src/main/java/com/zorykai/menus/shops/{name}.java';assert (root/p).read_bytes()==subprocess.check_output(['git','show','74ab8e9:'+p],cwd=root)
zipfile_path=out/'Zorykai-Purchase-1.4.6.zip';assert hashlib.sha1(zipfile_path.read_bytes()).hexdigest()==(out/'RESOURCEPACK-SHA1.txt').read_text().strip()
with zipfile.ZipFile(zipfile_path) as z:assert z.testzip() is None and 'pack.mcmeta' in z.namelist()
print('Pack format, private font, alpha bounds, no global textures; guarded menu-only models, unchanged sales/menus/journal/inventory core and SHA-1: PASS')

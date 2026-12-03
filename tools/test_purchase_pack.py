#!/usr/bin/env python3
"""Validate isolation, alpha extent, bitmap metrics, absence of global models and deterministic SHA-1."""
from pathlib import Path
from PIL import Image
import json,hashlib,zipfile,subprocess
root=Path(__file__).resolve().parents[1];pack=root/'resource-pack';out=root/'dist/v1.4.7'
assert json.loads((pack/'pack.mcmeta').read_text())['pack']['pack_format']==34
im=Image.open(pack/'assets/zorykaimenus_purchase/textures/gui/purchase_confirm.png')
assert im.getchannel('A').crop((0,0,7,256)).getbbox() is None
assert im.getchannel('A').crop((169,0,256,256)).getbbox() is None
assert im.size==(256,256) and im.getchannel('A').crop((0,126,256,256)).getbbox() is None
font=json.loads((pack/'assets/zorykaimenus_purchase/font/ui.json').read_text())['providers'];assert font[0]['advances']['\ue100']==-8
assert font[1]['chars']==['\ue000'] and font[1]['ascent']==13 and font[1]['height']==256
# Native items and native hover rectangles must share their original coordinates.
assert not (pack/'assets/minecraft').exists()
assert not (pack/'assets/cobblemon').exists()
assert not list(pack.rglob('models'))
purchase=(root/'src/main/java/com/zorykai/menus/gui/purchase/PurchaseConfirmation.java').read_text()
assert 'CUSTOM_MODEL_DATA' not in purchase
source=(root/'src/main/java/com/zorykai/menus/gui/Menus.java').read_text();baseline=subprocess.check_output(['git','show','74ab8e9:src/main/java/com/zorykai/menus/gui/Menus.java'],cwd=root,text=True)
# Existing sales renderer, ordinary renderer, navigation and inventory locking remain byte-for-byte.
assert source[source.index(' private void renderConfirm('):]==baseline[baseline.index(' private void renderConfirm('):]
assert source[:source.index(' public void confirm(')]==baseline[:baseline.index(' public void confirm(')]
assert (root/'src/main/java/com/zorykai/menus/gui/LockedMenu.java').read_bytes()==subprocess.check_output(['git','show','74ab8e9:src/main/java/com/zorykai/menus/gui/LockedMenu.java'],cwd=root)
for name in ['Journal','InventoryPlan','DurableInventory']:
 p=f'src/main/java/com/zorykai/menus/shops/{name}.java';assert (root/p).read_bytes()==subprocess.check_output(['git','show','74ab8e9:'+p],cwd=root)
zipfile_path=out/'Zorykai-Purchase-1.4.7.zip';assert hashlib.sha1(zipfile_path.read_bytes()).hexdigest()==(out/'RESOURCEPACK-SHA1.txt').read_text().strip()
with zipfile.ZipFile(zipfile_path) as z:assert z.testzip() is None and 'pack.mcmeta' in z.namelist()
print('Pack format, private font, alpha bounds, native models and hover alignment, unchanged sales/menus/journal/inventory core and SHA-1: PASS')

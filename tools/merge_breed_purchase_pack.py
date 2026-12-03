#!/usr/bin/env python3
"""Merge the verified user Breed pack with purchase assets, preserving every existing byte."""
from pathlib import Path,PurePosixPath
import zipfile,hashlib,json,argparse
parser=argparse.ArgumentParser(description=__doc__)
parser.add_argument('breed',type=Path);parser.add_argument('purchase',type=Path);parser.add_argument('output',type=Path)
a=parser.parse_args()
def entries(path):
 with zipfile.ZipFile(path) as z:
  assert z.testzip() is None
  result={}
  for info in z.infolist():
   if info.is_dir():continue
   p=PurePosixPath(info.filename)
   if p.is_absolute() or '..' in p.parts or '\\' in info.filename:raise ValueError('Unsafe ZIP path')
   data=z.read(info)
   if info.filename in result and result[info.filename]!=data:raise ValueError('Conflicting duplicate ZIP entry')
   result[info.filename]=data
  return result
old=entries(a.breed);new=entries(a.purchase)
assert hashlib.sha1(a.breed.read_bytes()).hexdigest()=='44487b383398cd6f827750295bd5b026f436d1b9','Original Breed ZIP does not match supplied SHA-1'
assert json.loads(old['pack.mcmeta'])['pack']['pack_format']==34
assert json.loads(new['pack.mcmeta'])['pack']['pack_format']==34
added={n:d for n,d in new.items() if n.startswith('assets/zorykaimenus_purchase/')}
assert added and all(n not in old or old[n]==d for n,d in added.items()),'Conflicting asset'
combined=old|added;a.output.parent.mkdir(parents=True,exist_ok=True)
with zipfile.ZipFile(a.output,'w',zipfile.ZIP_DEFLATED,compresslevel=9) as z:
 for name,data in sorted(combined.items()):
  info=zipfile.ZipInfo(name,(2026,12,3,0,0,0));info.compress_type=zipfile.ZIP_DEFLATED;info.external_attr=0o644<<16;z.writestr(info,data)
actual=entries(a.output)
assert all(actual[n]==data for n,data in old.items())
assert all(actual[n]==data for n,data in added.items())
report={'originalSha1':hashlib.sha1(a.breed.read_bytes()).hexdigest(),'purchaseSha1':hashlib.sha1(a.purchase.read_bytes()).hexdigest(),'combinedSha1':hashlib.sha1(a.output.read_bytes()).hexdigest(),'combinedSha256':hashlib.sha256(a.output.read_bytes()).hexdigest(),'originalFiles':len(old),'combinedFiles':len(actual),'addedFiles':sorted(set(actual)-set(old)),'allOriginalFilesByteIdentical':True,'originalPackMetadataPreserved':True,'originalCreditsAndLicensesPreserved':True,'breedPackId':'cd77918b-6448-4bb4-8c7f-de4fda6a318a'}
a.output.with_suffix('.validation.json').write_text(json.dumps(report,indent=2)+'\n');a.output.with_suffix('.sha1').write_text(report['combinedSha1']+'\n');print(json.dumps(report,indent=2))

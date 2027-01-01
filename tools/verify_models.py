"""Validate all multipart cable states against resources packed into the mod."""
import zipfile,json,itertools,sys
from pathlib import Path
base=Path(__file__).resolve().parents[1]
version=next(s.split('=',1)[1].strip() for s in (base/'gradle.properties').read_text().splitlines() if s.startswith('modVersion='))
if len(sys.argv)>1:version=sys.argv[1]
jar=zipfile.ZipFile(base/'build/libs'/f'nexus-{version}.jar')
names=set(jar.namelist())
assert not jar.testzip()
n=0
for name in names:
    if not name.startswith('assets/nexus/') or not name.endswith('.json'):continue
    model=json.loads(jar.read(name))
    for path in model.get('textures',{}).values():
        if path.startswith('nexus:'):assert 'assets/nexus/textures/'+path[6:]+'.png' in names,path
    for el in model.get('elements',[]):
        assert all(-16<=a<b<=32 for a,b in zip(el['from'],el['to']))
        assert all(face['texture'][1:] in model['textures'] for face in el['faces'].values())
    if '/blockstates/' not in name:continue
    for part in [item['apply'] for item in model.get('multipart',[])]+list(model.get('variants',{}).values()):
        assert 'assets/nexus/models/'+part['model'][6:]+'.json' in names,part
    if '/cable_' not in name:continue
    key=Path(name).stem
    for side in 'up down east west north south'.split():
        for part in [side,side+'_plug',side+'_long',side+'_long_plug','foot_'+side,'link_'+side]:
            assert f'assets/nexus/models/block/{key}_{part}.json' in names
            n+=1
    arm=json.loads(jar.read(f'assets/nexus/models/block/{key}_east.json'))['elements']
    width=max(q['to'][2] for q in arm)-min(q['from'][2] for q in arm)
    assert 2<=width<=4.06,(key,width)
assert n==288
mixer_models=[name for name in names if name.startswith('assets/nexus/models/block/pg25_') and name.endswith('.json')]
assert len(mixer_models)==13,mixer_models
for name in mixer_models:
    for box in json.loads(jar.read(name)).get('elements',[]):
        assert all(0<=lo<hi<=16 for lo,hi in zip(box['from'],box['to'])),name
assert len(json.loads(jar.read('assets/nexus/blockstates/pg25_casing.json'))['variants'])==52
print('PASS 12 PG25 mixer parts + standalone casing; all models confined to block cells')
print('PASS',n,'cable parts, geometry, widths and texture references')

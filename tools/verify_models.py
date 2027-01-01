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
mixer_models=[name for name in names if name.startswith('assets/nexus/models/block/pg25_') and name.endswith('.json') and 'pg25_tower' not in name and 'pg25_dual_pipe' not in name]
assert len(mixer_models)==13,mixer_models
for name in mixer_models:
    for box in json.loads(jar.read(name)).get('elements',[]):
        assert all(0<=lo<hi<=16 for lo,hi in zip(box['from'],box['to'])),name
assert len(json.loads(jar.read('assets/nexus/blockstates/pg25_casing.json'))['variants'])==52
print('PASS 12 PG25 mixer parts + standalone casing; all models confined to block cells')
print('PASS',n,'cable parts, geometry, widths and texture references')

tower_models=[name for name in names if name.startswith(('assets/nexus/models/block/pg25_tower','assets/nexus/models/block/pg25_dual_pipe')) and name.endswith('.json')]
assert len(tower_models)>250
for name in tower_models:
    for box in json.loads(jar.read(name)).get('elements',[]):
        bounds=(16,16,17.2) if name.endswith(('pg25_tower_makeup.json','pg25_tower_energy.json','pg25_tower_dual.json')) else (16,16,16)
        assert all(0<=lo<hi<=bound for lo,hi,bound in zip(box['from'],box['to'],bounds)),name
assert len(json.loads(jar.read('assets/nexus/blockstates/pg25_tower_casing.json'))['variants'])==453*4
print('PASS',len(tower_models),'V tower and dual duct cell models')

mesh_count=0
for name in tower_models:
    model=json.loads(jar.read(name))
    if model.get('loader')!='neoforge:obj':continue
    path='assets/nexus/'+model['model'].split(':',1)[1]
    vertices=[];faces=0
    for line in jar.read(path).decode('ascii').splitlines():
        fields=line.split()
        if fields[0]=='v':
            v=tuple(map(float,fields[1:]))
            assert len(v)==3 and all(-1.0001<=x<=2.0001 for x in v),(path,v)
            vertices.append(v)
        elif fields[0]=='f':
            ids=list(map(int,fields[1:]))
            assert 3<=len(ids)<=4 and all(0<i<=len(vertices) for i in ids),path
            faces+=1
        elif fields[0]=='mtllib':
            assert str(Path(path).parent/fields[1]).replace(chr(92),'/') in names,path
    assert faces>0,path
    mesh_count+=1
assert mesh_count==273,mesh_count
assert 'assets/nexus/textures/block/m_tower_white.png' in names
print('PASS',mesh_count,'native OBJ sections with real polygons and original material library')

# Every connection mask must select one and only one central coupling.
duct=json.loads(jar.read('assets/nexus/blockstates/pg25_dual_pipe.json'))['multipart']
sides=['west','east','down','up','north','south']
def matches(when,state):
    if 'OR' in when:return any(matches(w,state) for w in when['OR'])
    return all(state[k]==v for k,v in when.items())
for mask in range(64):
    state={f:str(bool(mask&(1<<i))).lower() for i,f in enumerate(sides)}
    centers=[e for e in duct if ('_straight_' in e['apply']['model'] or e['apply']['model'].endswith('_socket')) and matches(e['when'],state)]
    assert len(centers)==1,mask
assert sum('cab_thermal_socket' in e['apply']['model'] for e in json.loads(jar.read('assets/nexus/blockstates/server_rack.json'))['multipart'])==4
print('PASS 64 paired duct masks and 4 rear rack socket orientations')

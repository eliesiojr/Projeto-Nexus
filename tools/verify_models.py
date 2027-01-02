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
    return all(state[k] in v.split('|') for k,v in when.items())
for mask in range(64):
    state={f:str(bool(mask&(1<<i))).lower() for i,f in enumerate(sides)}
    centers=[e for e in duct if ('_straight_' in e['apply']['model'] or e['apply']['model'].endswith('_socket')) and matches(e['when'],state)]
    assert len(centers)==1,mask
rack=json.loads(jar.read('assets/nexus/blockstates/server_rack.json'))['multipart']
assert not any('cab_thermal_socket' in e['apply']['model'] for e in rack)
print('PASS 64 paired duct masks')

# The three shelf IDs share the same fronts and PG25 socket states.
shelf=json.loads(jar.read('assets/nexus/blockstates/drive.json'))['multipart']
for kind in ('storage_shelf','compute_shelf'):
    assert json.loads(jar.read(f'assets/nexus/blockstates/{kind}.json'))['multipart']==shelf,kind
front_names=('storage_shelf_panel','cab_expansion_0','cab_expansion_1','cab_expansion_2')
fronts=[e for e in shelf if e['apply']['model'].split('/')[-1].startswith(front_names+('compute_shelf_panel',))]
sockets=[e for e in shelf if e['apply']['model']=='nexus:block/cab_thermal_socket']
network_ports=('','cab_data_ports','cab_link_down','cab_fe_down','cab_link_rear','cab_fe_rear')
socket_states=[e for e in shelf if 'net_port' in e['when']]
for turn,facing in enumerate(('north','east','south','west')):
    for frame,hw,port,net,psu in itertools.product(range(16),range(4),('false','true'),range(6),('false','true')):
        state=dict(facing=facing,frame=str(frame),hardware=str(hw),thermal_port=port,net_port=str(net),psu_installed=psu)
        suffix='_west' if frame&1 else '_east' if frame&4 else ''
        selected=[e['apply'] for e in fronts if matches(e['when'],state)]
        assert selected==[dict(model='nexus:block/'+front_names[hw]+suffix,y=turn*90)],state
        selected=[e['apply'] for e in sockets if matches(e['when'],state)]
        assert selected==([dict(model='nexus:block/cab_thermal_socket',y=turn*90)] if port=='true' else []),state
        model=network_ports[net]
        expected=[model] if model else []
        if net>=2:
            prefix=model.rsplit('_',1)[0]+'_psu_'
            expected.append(prefix+'mount')
            if psu=='true':expected.append(prefix+'installed')
        selected=[e['apply'] for e in socket_states if matches(e['when'],state)]
        assert selected==[dict(model='nexus:block/'+name,y=turn*90) for name in expected],state
for name,suffix in itertools.product(front_names,('','_west','_east')):
    elements=json.loads(jar.read(f'assets/nexus/models/block/{name}{suffix}.json'))['elements']
    tags={face['tintindex'] for el in elements for face in el['faces'].values() if 'tintindex' in face}
    assert tags==(set(range(100,108)) if name=='storage_shelf_panel' else set()),(name,suffix,tags)
print('PASS 6144 shelf state combinations per ID, including SSD tags, PG25, DATA, LINK, FE and PSU')
# The three compute fronts share three slim service rows; only the top
# hardware row differs by type, rather than a vertically stretched board.
for suffix in ('','_west','_east'):
    compute=[json.loads(jar.read(f'assets/nexus/models/block/cab_expansion_{j}{suffix}.json'))['elements'] for j in range(3)]
    lower=[[e for e in rows if e['to'][1]<12.4] for rows in compute]
    assert lower[0]==lower[1]==lower[2] and lower[0],suffix
    for rows in compute:
        assert all(0<=e['from'][1]<e['to'][1]<=16 for e in rows),suffix
        assert all(any(y<=e['from'][1] and e['to'][1]<=y+4 for e in rows) for y in (0,4,8,12)),suffix
        assert any(e['from'][1]>=12.4 for e in rows),suffix
print('PASS narrow four-row compute fronts, no fake SSD tags')

rear_models=('cab_rear_nic','cab_rear_psu_1','cab_rear_psu_2')
socket_states=[e for e in rack if 'net_port' in e['when']]
fronts=[e for e in rack if 'hardware' in e['when']]
assert not any('installed' in e['when'] for e in rack)
for turn,facing in enumerate(('north','east','south','west')):
    for net,mask in itertools.product(range(6),range(8)):
        state=dict(facing=facing,net_port=str(net),rear_installed=str(mask))
        if net==1:
            expected=['cab_cpu_formed','cab_nic_mount']
            if mask&1:expected.append('cab_nic_installed')
            expected.append('cab_data_ports')
        else:
            expected=['cab_cpu']+[name for bit,name in enumerate(rear_models) if mask&(1<<bit)]
        selected=[e['apply'] for e in socket_states if matches(e['when'],state)]
        assert selected==[dict(model='nexus:block/'+name,y=turn*90) for name in expected],state
    for frame,hw in itertools.product(range(4),range(4)):
        state=dict(facing=facing,frame=str(frame),hardware=str(hw))
        suffix='_west' if frame&1 else ''
        selected=[e['apply'] for e in fronts if matches(e['when'],state)]
        assert selected==[dict(model='nexus:block/'+front_names[hw]+suffix,y=turn*90)],state

# Verify that the parts occupy the back of the correct thirds and that each
# empty bay can be seen through the rear face in both the chassis and the item.
for name,(bottom,top) in zip(rear_models,((32/3,16),(16/3,32/3),(0,16/3))):
    elements=json.loads(jar.read(f'assets/nexus/models/block/{name}.json'))['elements']
    assert all(bottom<=box['from'][1]<box['to'][1]<=top and
               12<=box['from'][2]<box['to'][2]<=17 for box in elements),name
    assert max(box['to'][2] for box in elements)>16,name
    for body in ('cab_cpu','server_rack'):
        elements=json.loads(jar.read(f'assets/nexus/models/block/{body}.json'))['elements']
        center=(top+bottom)/2
        assert not any(box['from'][0]<8<box['to'][0] and
                       box['from'][1]<center<box['to'][1] and box['to'][2]>13
                       for box in elements),(body,name)
assert not any('/cab_slot_' in name or '/rack_slot_' in name or '/cab_guides' in name for name in names)
print('PASS 192 controller port/rear states and 64 interchangeable front states, plus fallback rear geometry')

def elements(name):
    return json.loads(jar.read(f'assets/nexus/models/block/{name}.json'))['elements']

def bounds(parts,axis):
    return min(el['from'][axis] for el in parts),max(el['to'][axis] for el in parts)

data=elements('cab_data_ports')
top=[el for el in data if el['from'][1]>=16]
rear=[el for el in data if el['to'][2]>16]
assert top and rear and all(el['from'][1]<16 for el in rear)
assert bounds(top,0)==bounds(top,2)==(5.55,10.45)
assert bounds(top,1)==(16,17)
assert bounds(rear,2)==(16,17.18)
assert bounds(elements('cab_nic_mount'),1)[0]>10.45

for name,side in (('link',1),('fe',-1)):
    down=elements(f'cab_{name}_down')
    rear=elements(f'cab_{name}_rear')
    psu=elements(f'cab_{name}_psu_mount')+elements(f'cab_{name}_psu_installed')
    assert bounds(down,0)==bounds(down,2)==bounds(rear,0)==bounds(rear,1)==(5.55,10.45),name
    assert bounds(down,1)==(-1,0) and bounds(rear,2)==(16,17),name
    thermal=elements('cab_thermal_socket')
    if side==1:
        assert bounds(psu,0)[0]>max(bounds(rear,0)[1],bounds(thermal,0)[1]),name
    else:
        assert bounds(psu,0)[1]<min(bounds(rear,0)[0],bounds(thermal,0)[0]),name
    assert bounds(psu,2)[0]==16 and bounds(psu,2)[1]>17,name
print('PASS centered socket axes, protrusion and rear PSU clearance from LINK, FE and PG25')

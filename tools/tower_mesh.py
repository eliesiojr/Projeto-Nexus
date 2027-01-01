"""Bake the original smooth V-tower concept into section-local NeoForge OBJ meshes."""
from collections import defaultdict
from itertools import product
from math import floor
from PIL import Image
from torre_v6 import model as concept, colors

def section_cells(W,D,H):
 mid=(W-1)//2
 for y,z,x in product(range(H),range(D),range(W)):
  inset=0 if H==2 or y==0 else (W-2)*(H-1-y)//(2*(H-2))
  if y==0:
   if z==D-1 and x in (0,mid,W-1):continue
   if x not in (0,mid,W-1) and z not in (0,D-1) and z%3:continue
  elif not (y==1 and z==0 and x==mid) and (x<inset or x>=W-inset or not(x in (inset,W-1-inset) or z in (0,D-1) or y==H-1)):continue
  yield x,y,z

def clip(poly,axis,edge,sign):
 if not poly:return []
 out=[]
 for u,v in zip(poly,poly[1:]+poly[:1]):
  inside=(u[axis]-edge)*sign>=-1e-8
  next_inside=(v[axis]-edge)*sign>=-1e-8
  if inside:out.append(u)
  if inside!=next_inside:
   t=(edge-u[axis])/(v[axis]-u[axis])
   out.append(tuple(a+(b-a)*t for a,b in zip(u,v)))
 # Remove identical consecutive vertices at a cell boundary.
 return [p for i,p in enumerate(out) if any(abs(a-b)>1e-7 for a,b in zip(p,out[i-1]))]

def bake(W,D,H):
 cells=set(section_cells(W,D,H))
 # The concept extends a few pixels at the front and rear. Fit those
 # protrusions into the approved outer footprint without changing its silhouette.
 raw=concept(W,D,H,True,native_ports=True)
 bounds=[(min(p[k] for face,_ in raw for p in face),max(p[k] for face,_ in raw for p in face)) for k in range(3)]
 rows=defaultdict(list)
 port_cells={(x,0,D-1) for x in (0,(W-1)//2,W-1)}
 dims=(W,H,D)
 for face,mat in raw:
  poly=[tuple((v-lo)/(hi-lo)*dim for v,(lo,hi),dim in zip(p,bounds,dims)) for p in face]
  ranges=[]
  for k,dim in enumerate(dims):
   lo=min(p[k] for p in poly);hi=max(p[k] for p in poly)
   first=max(0,min(dim-1,floor(lo+1e-7)))
   last=max(first,min(dim-1,floor(hi-1e-7)))
   ranges.append(range(first,last+1))
  for cell in product(*ranges):
   piece=poly
   for axis,n in enumerate(cell):
    piece=clip(clip(piece,axis,n,1),axis,n+1,-1)
   if len(piece)<3 or cell in port_cells:continue
   owner=cell if cell in cells else min(cells,key=lambda c:(sum((a-b)**2 for a,b in zip(c,cell)),c))
   # ponytail: keep the established formation and assign an adjacent visible
   # overhang to its closest casing; no new required blocks or save migration.
   local=[tuple(round(v-n,6) for v,n in zip(p,owner)) for p in piece]
   assert all(-1.0001<=v<=2.0001 for p in local for v in p),(W,D,H,cell,owner)
   if len(local)<=4:rows[owner].append((local,mat))
   else:
    for i in range(1,len(local)-1):rows[owner].append(([local[0],local[i],local[i+1]],mat))
 return cells,rows

def generate(a,save,model,dirs,tower_ids,tower_casing):
 mesh_dir=a/'models/block/tower_mesh';mesh_dir.mkdir(parents=True,exist_ok=True)
 tex=a/'textures/block/m_tower_white.png'
 Image.new('RGB',(16,16),'white').save(tex)
 for name,idx in [('dark',0),('shell',1),('panel',2),('rim',3),('light',4),('mint',5),('hot',6),('black',7),('blue',8),('fe',9)]:
  Image.new('RGB',(16,16),colors[idx]).save(a/f'textures/block/m_tower_{name}.png')
 (mesh_dir/'tower.mtl').write_text(''.join('newmtl m%d\nKd %.4f %.4f %.4f\nmap_Kd nexus:block/m_tower_white\n'%((i,)+tuple(v/255 for v in bytes.fromhex(c[1:]))) for i,c in enumerate(colors)),encoding='ascii')
 variants={}
 for tid,W,D,H,offset in zip(tower_ids,(3,4,5),(2,5,9),(2,4,8),(0,12,92)):
  cells,rows=bake(W,D,H)
  total=0
  for x,y,z in sorted(cells):
   role=1+offset+x+W*(z+D*y)
   controller=y==1 and z==0 and x==(W-1)//2
   name=tid if controller else f'{tower_casing}_{role}'
   faces=rows.get((x,y,z),[])
   if faces:
    lines=['mtllib tower.mtl','o section'];idx=1
    for face,mat in sorted(faces,key=lambda f:f[1]):
     lines.extend('v %.6f %.6f %.6f'%p for p in face)
     lines.append('usemtl m%d'%mat)
     lines.append('f '+' '.join(str(n) for n in range(idx,idx+len(face))))
     idx+=len(face)
    (mesh_dir/(name+'.obj')).write_text('\n'.join(lines)+'\n',encoding='ascii')
    save(a/f'models/block/{name}.json',dict(loader='neoforge:obj',model='nexus:models/block/tower_mesh/'+name+'.obj',automatic_culling=False,shade_quads=True,emissive_ambient=False,ambientocclusion=False,textures=dict(particle='nexus:block/m_shell')))
    total+=len(faces)
   else:model(name,[])
   if not controller:
    for i,f in enumerate(dirs):variants[f'facing={f},section={role}']=dict(model='nexus:block/'+name,y=i*90)
  print(f'{tid}: {total} polygon fragments, {len(rows)} visible sections')
 for role in range(453):
  for i,f in enumerate(dirs):variants.setdefault(f'facing={f},section={role}',dict(model='nexus:block/'+tower_casing,y=i*90))
 save(a/f'blockstates/{tower_casing}.json',dict(variants=variants))

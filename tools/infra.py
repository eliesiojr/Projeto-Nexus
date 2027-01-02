import json
from pathlib import Path
root=Path(__file__).resolve().parents[1]/'src/main/resources'
a=root/'assets/nexus'
data=root/'data/nexus'
def save(p,v):
 p.parent.mkdir(parents=True,exist_ok=True)
 p.write_bytes((json.dumps(v,ensure_ascii=False,separators=(',',':'))+'\n').encode())
def read(p):return json.loads(p.read_text(encoding='utf8'))
lang={p:read(p) for p in (a/'lang').glob('*.json')}
def register(id,pt,en,recipe,block=True):
 for p,v in lang.items():v[('block.' if block else 'item.')+'nexus.'+id]=pt if p.stem=='pt_br' else en
 save(data/f'recipe/{id}.json',dict(type='minecraft:crafting_shapeless',ingredients=[dict(item='minecraft:'+n[1:] if n.startswith('@') else 'nexus:'+n) for n in recipe.split()],result=dict(id='nexus:'+id,count=1)))
 if block:
  loot=read(data/'loot_table/blocks/mini_rack.json')
  loot['pools'][0]['entries'][0]['name']='nexus:'+id
  save(data/f'loot_table/blocks/{id}.json',loot)
  save(a/f'models/item/{id}.json',dict(parent='nexus:block/'+id))
  save(a/f'blockstates/{id}.json',dict(variants={'facing='+f:dict(model='nexus:block/'+id,y=i*90) for i,f in enumerate(dirs)}))
dirs=['north','east','south','west']
def box(mat,x,y,z,w,h,d):
 return {'from':[x,y,z],'to':[round(x+w,3),round(y+h,3),round(z+d,3)],'faces':{f:dict(texture='#'+mat) for f in dirs+['up','down']}}
def model(name,parts,item=False):
 mats={f['texture'][1:] for part in parts for f in part['faces'].values()}
 obj=dict(parent='minecraft:block/block',textures={m:'nexus:block/m_'+m for m in sorted(mats)},elements=parts)
 obj['textures']['particle']='nexus:block/m_shell'
 if item:obj['display']={'gui':dict(rotation=[30,210,0],translation=[0,0,0],scale=[.79]*3)}
 if item and name.startswith('gpu_'):obj['display']['gui']['scale']=[.84]*3
 save(a/('models/item' if item else 'models/block')/(name+'.json'),obj)
blocks={
'server_rack':('Rack modular','Modular Rack','mini_rack controller case case @glass @iron_block'),
'link_hub':('Central LINK','LINK Hub','case photonic photonic engineering cable_fiber cable_fiber'),
'data_switch':('Switch DATA','DATA Switch','case logic calculation cable_cat6 @comparator'),
'heat_sink':('Dissipador','Heat Sink','@iron_ingot @iron_ingot @copper_ingot @copper_ingot @iron_bars'),
'chiller':('Chiller','Chiller','case heat_sink @packed_ice @bucket engineering'),
'pump':('Bomba de circulação','Circulation Pump','case @piston @copper_ingot logic'),
'radiator':('Radiador','Radiator','heat_sink heat_sink @iron_bars @copper_block @iron_ingot'),
'coolant_pipe':('Tubo refrigerante','Coolant Pipe','@copper_ingot @glass @iron_nugget')}
for name,v in blocks.items():register(name,*v)
# Service rails and recessed port covers. The door uses the same smoked glass as the mini-rack.
frame=[box('black',1,1,8.8,14,14,6.8)]
for side in (0,1):
 x=14.85*side
 frame.extend([box('shell',x,.4,1.45,1.15,15.2,14.4),
               box('rim',x+.17,1,1.27,.82,14,.22),
               box('black',15.91*side,1.6,3,.09,12.8,11.6)])
 for i in range(13):
  frame.append(box('shell',15.91*side-.035,1.83+i*.96,3.15,.16,.57,11.3))
 for y in [1.8,5.8,10,14]:
  frame.append(box('iron',x+.37,y,1.16,.38,.38,.22))
 for y in [1,14.4]:
  frame.append(box('steel',x+.25,y,2,.6,.52,13.1))
for y in [0,15]:
 frame.extend([box('shell',0,y,1.44,16,1,14.53),box('rim',.24,y+.18,1.25,15.52,.52,.26)])
for i in range(6):frame.append(box('steel',1.2,1.16+i*2.68,2.62,13.6,.16,6.4))
for i in range(4):frame.append(box('brass',2+i*.62,15.29,1.18,.37,.31,.11))
frame+=[box('black',5.6,15.95,5.6,4.8,.08,4.8),box('blue',6.25,16,6.25,3.5,.09,3.5),box('rubber',7,16.04,7,2,.11,2)]
model('rack_frame',frame)
for part in frame:
 part['to'][2]=min(part['to'][2],12.17)
full=frame[:]
# Pixel art impeller. Only its north face uses the full sprite, regardless of scale.
def rotor_texture():
 from math import atan2, hypot, tau
 from PIL import Image
 tex=Image.new('RGB',(32,32))
 for v in range(32):
  for u in range(32):
   x,y=u-15.5,v-15.5
   r=hypot(x,y)
   phase=(atan2(y,x)*7/tau+.055*r)%1
   color='202b36'
   if r<15.5:color='52606b' if y>0 else '11181e'
   if r<14.4:color='0b1119'
   if 3<r<13.7 and phase<.78-.023*r:
    color='92a5b1' if phase<.10 else ('566878' if phase<.38 else '344554')
   if r<4.5:color='17202a'
   if r<3.5:color='71818d'
   if r<2:color='26313b'
   if abs(x)>12 and abs(y)>12 and max(abs(x),abs(y))<15:color='82909a'
   tex.putpixel((u,v),tuple(bytes.fromhex(color)))
 tex.save(a/'textures/block/m_rotor.png')
rotor_texture()
def fan(cx,cy,z,s):
 panel=box('black',cx-s/2,cy-s/2,z,s,s,.14*s)
 panel['faces']['north']=dict(texture='#rotor',uv=[0,0,16,16])
 return [panel,box('rim',cx-.09*s,cy-.09*s,z-.04*s,.18*s,.18*s,.055*s)]
def blower_textures():
 from PIL import Image
 from math import hypot,atan2,tau
 metal=(163,148,122)
 Image.new('RGB',(16,16),metal).save(a/'textures/block/m_champagne.png')
 tex=Image.new('RGB',(32,32),metal)
 for y in range(32):
  for x in range(32):
   u,v=x-15.5,y-15.5
   r=hypot(u,v)
   if r>15.4:continue
   c=(12,14,16)
   if 8.6<r<13.6 and (atan2(v,u)*24/tau+r*.055)%1<.42:c=(49,54,57)
   if r<8:c=(58,61,63) if v<6 else (39,42,43)
   tex.putpixel((x,y),c)
 tex.save(a/'textures/block/m_blower.png')
blower_textures()
def accelerator_tray(trim,t):
 b=[]
 def add(*args):b.append(box(*args))
 # Open silver rails and PCB. No vertical faceplate across the two intakes.
 add('shell',2.13,6.44,.46,11.74,.23,15.36)
 add('pcb',2.25,6.67,.61,11.5,.24,15.03)
 add('steel',2.05,6.46,.27,11.9,.36,.37)
 for x in (1.89,13.79):
  add('steel',x,6.44,.29,.32,1.86,15.55)
  add('iron',x-.03,8.3,.29,.38,.12,15.55)
  add('rim',x-.08,6.45,.16,.48,2.14,.61)
  for z in (1.4,7.2,13.6):add('rim',x-.026,7.11,z,.372,.31,.31)
 for x in (2.75,8.36):
  add('black',x,6.91,.93,4.89,1.48,8.59)
  add('champagne',x+.04,7.01,.8,4.81,1.66,8.43)
  add('rubber',x+.22,7.13,.68,4.45,1.36,.16)
  for i in range(4):add('shell',x+.28,7.25+i*.31,.61,4.33,.09,.09)
  for d in (.03,4.06):
   add('rubber',x+d,7.04,2.66,.8,1.68,3.88)
   add('shell',x+d+.1,8.67,2.37,.6,.04,4.46)
  add('champagne',x+1.09,8.67,5.91,2.71,.022,2.71)
  b[-1]['faces']['up']=dict(texture='#blower',uv=[0,0,16,16])
  add(trim,x+.26,6.92,.49,4.37,.17,.38)
  if t:add(trim,x+1.13,8.67,1.17,2.63,.04,.35)
  add('rim',x+.23,7.08,9.22,4.43,1.36,.45)
 # Rear controller, exposed chips, fin stack and bus connectors.
 add('rim',6.27,6.91,10.16,3.46,.32,2.99)
 for n in range(9):add('steel',6.34+n*.38,7.23,10.24,.19,.83,2.84)
 for x in (2.65,10.25):
  for u,z,w in ((0,10.07,1.1),(1.58,10.34,1.43),(.21,11.98,1.97)):
   add('black',x+u,6.91,z,w,.42,1.21)
   add('rim',x+u+.12,7.33,z+.12,w-.24,.1,.97)
 for x,w in ((2.69,1.81),(5.03,1.4),(7.07,2.3),(10.01,1.1),(11.63,1.66)):
  add('rim',x,6.91,13.96,w,.99,1.31)
  add('steel',x,7.9,13.96,w,.13,1.31)
 add('steel',2.2,6.91,15.43,11.6,1.25,.33)
 for i in range(t):add(trim,2.44+i*.85,6.91,13.41,.52,.12,.33)
 return b
def hardware(k,t):
 # Horizontal inventory models. A single module occupies one rack slot.
 trim=['iron','copper','brass','blue','purple','mint'][t-1]
 b=[]
 def add(*v):b.append(box(*v))
 def fingers(n,x,z,y,step):
  for i in range(n):add('brass',x+i*step,y,z,step*.75,.51,1.06)
 if k=='cpu':
  add('pcb',1.5,6.85,1.9,13,.66,12.58)
  add('black',3.21,7.51,3.31,9.58,.59,9.16)
  add(trim,4.04,8.1,4.09,7.92,.88,7.57)
  add(trim,1.63,7.51,13.37,12.74,.77,.94)
  fingers(7,1.78,1.05,6.97,1.43)
  add('steel',13,7.5,2.29,.93,.17,.91)
 elif k=='ram':
  add('pcb',.69,5.55,1.47,14.62,.64,13.03)
  add(trim,.52,5.47,1.04,14.96,1.63,.79)
  for i in range(6):
   z=2.54+i*2.16
   add('black',1.14,6.19,z-.28,13.72,.79,1.05)
   add('pcb',1.68,6.89,z,12.64,3.11,.53)
   add('brass',1.85,6.97,z-.08,12.3,.27,.14)
   for x in (1.12,14.21):add('rim',x,6.88,z-.22,.67,1.43,.96)
   for j in range(6):add('rubber',2+j*2.05,7.43,z-.23,1.57,1.98,.3)
 elif k=='gpu':
  return accelerator_tray(trim,t)
 elif k=='nic':
  add('pcb',1.24,6.68,3,13.3,.62,10.45)
  add('steel',.47,5.9,2.23,15.06,3.79,.86)
  add('rim',.5,6.08,3,.64,3.56,10.62)
  for i in range(3):
   x=1.52+i*3.21
   add('rim',x,6.38,1.91,2.93,2.71,3.03)
   add('black',x+.23,6.74,1.72,2.47,2.04,.21)
   add('brass',x+.42,8.36,1.59,2.09,.28,.16)
  add('rubber',11.33,6.43,1.9,2.32,2.68,2.37)
  for x in (11.64,12.65):add('pcb',x,7,1.77,.63,1.32,.19)
  add(trim,14.01,6.12,1.49,.89,3.14,.94)
  for x,z,w in [(2.14,7,2.35),(6.12,6.47,4.2),(11.75,8,1.81)]:
   add('black',x,7.3,z,w,.52,w)
   add('rim',x+.23,7.82,z+.23,w-.46,.14,w-.46)
  for i in range(7):add('brass',5+i,7.29,12.31,.73,.09,.92)
  for z in (6.1,9.11):add('brass',14.45,6.74,z,1.04,.39,2.47)
 else:
  for x in (.56,8.18):
   add('steel',x,5.36,1.58,7.26,4.95,13.65)
   add('rim',x+.1,5.52,1.26,7.06,4.63,.45)
   b.extend(fan(x+2.39,7.86,1.05,4.18))
   add('black',x+4.69,6.27,.89,2.12,3.18,.47)
   for dx,h in ((5.04,7.18),(5.58,8.12),(6.12,7.18)):add('iron',x+dx,h,.66,.27,.63,.28)
   add('copper',x+6.26,5.62,.37,.72,1.76,.91)
   add('iron',x+1.16,10.31,4.42,4.94,.09,7.78)
   for j in range(5):add('rim',x+1.68,10.4,5.29+j*.54,3.87 if j%2 else 2.54,.04,.22)
   for j in range(7):add('shell',x+1.65+j*.56,10.4,9.15,.17 if j%2 else .32,.04,1.74)
   add(trim,x+.12,10.31,2.06,7.02,.17,.95)
   for j in range(4):add('black',x+7.24,6.53,4+j*1.24,.06,.46,.65)
 # Tier markers are inlaid in the board or on the supply cover.
 x,y,z={'cpu':(12.87,7.51,4),'ram':(.76,6.19,2.25),'nic':(2.1,7.3,10.5),'psu':(.85,10.31,4.54)}[k]
 for i in range(t):add(trim,x,y,z+i*(.42 if k=='nic' else 1.23),.52,.17,.33 if k=='nic' else .78)
 return b
def rack_tray(j):
 # Same slide pitch and mask as the original rack. The glass ends at z=1.36.
 y=round(12.1-j*2.68,2)
 parts=[]
 def add(m,x,h,z,w,t,d):
  parts.append(box(m,round(x,3),round(y+h,3),z,w,t,d))
 if j==2:
  # The open front exposes the two separate exhaust grilles behind the glass.
  for part in accelerator_tray('steel',0):
   for end in ('from','to'):
    u,v,w=part[end]
    cx=5.195 if u<8 else 10.805
    if part['faces']['up']['texture']=='#blower':u=cx+(u-cx)*.45/1.055
    part[end]=[round(8+(u-8)*1.055,3),round(y+.19+(v-6.44)*.89,3),round(1.51+w*.45,3)]
   parts.append(part)
  return parts
 add('shell',1.38,0,2.25,13.24,.25,6.48)
 add('pcb',1.56,.25,2.34,12.88,.16,6.26)
 add('black',1.56,.41,2.35,12.88,1.81,.24)
 add('rim',1.47,.02,1.98,13.06,.22,.44)
 for x in (1.42,13.93):
  add('rim',x,.24,2.12,.65,2.08,6.57)
  add('steel',x,.31,1.71,.65,1.84,.43)
  add('rubber',x+.1,.54,1.55,.45,1.36,.2)
  add('iron',x+.13,1.47,1.47,.39,.3,.13)
 add('mint',1.65,.72,1.46,.19,.36,.13)
 if j==0:
  add('black',6.21,.41,3.68,3.58,.51,3.62)
  add('iron',6.51,.92,3.93,2.98,.42,3.12)
  # Twin fin stacks and a copper heat spreader around the socket.
  add('copper',2.32,.51,2.04,11.36,1.31,.38)
  for x in (2.45,9.89):
   for i in range(7):add('steel',x+.54*i,.26,1.79,.31,2.03,6.32)
  add('pcb',6.26,.21,1.9,3.48,2.12,.52)
  add('copper',6.63,.33,1.69,2.74,1.88,.28)
  add('iron',6.87,.51,1.53,2.26,1.52,.19)
  add('rim',7.58,.86,1.47,.84,.84,.09)
 elif j==1:
  # Two rows of DIMMs, keyed gold fingers and light retaining clips.
  for h in (.32,1.39):
   add('pcb',2.59,h,1.89,10.82,.88,.53)
   for x in (2.31,13.32):add('steel',x,h,1.62,.37,.88,.74)
   for i in range(8):
    x=2.94+i*1.27+(.28 if i>=4 else 0)
    add('rubber',x,h+.25,1.68,.97,.56,.26)
   for x in (2.87,8.22):add('brass',x,h+.04,1.77,4.91,.13,.16)
  for i in range(6):
   z=2.85+i
   add('pcb',2.55,.41,z,10.9,1.79,.26)
   for x in (2.23,13.31):add('rim',x,.41,z-.06,.46,.93,.42)
   for x in (2.95,5.58,8.21,10.84):add('black',x,.72,z-.14,2.21,1.19,.16)
 return parts
for j in range(3):full+=rack_tray(j)
# Turn a north-facing detail onto each horizontal side.
def quarter(part,n):
 lo,hi=part['from'][:],part['to'][:]
 for _ in range(n):
  lo,hi=[16-hi[2],lo[1],lo[0]],[16-lo[2],hi[1],hi[0]]
 return box(part['faces']['up']['texture'][1:],*lo,*[r-l for l,r in zip(lo,hi)])
def socket(n,trim):
 p=[box(trim,5.68,5.92,.32,4.64,4.16,1.87),box('black',6.01,6.26,.18,3.98,3.48,.22),
    box('rubber',6.51,6.65,.09,2.98,2.7,.13),box('steel',7.32,6.36,.04,1.36,.41,.16)]
 for i in range(5):p.append(box('brass',6.9+.49*i,8.83,.03,.25,.46,.14))
 if n==2:
  # A slim keyed inlet. The brass edge identifies the input without a giant bezel.
  for e in p:
   for v in (e['from'],e['to']):
    for axis in (0,1):v[axis]=round(8+(v[axis]-8)*.68,3)
 return [quarter(e,n) for e in p]
def vertical(b,m,x,z,y,w,h):
 # Stepped footprint of a cylindrical casting.
 for dx,dz,start in ((1,.52,-.26),(.82,.15,-.41),(.82,.15,.26),(.52,.09,-.5),(.52,.09,.41)):
  b.append(box(m,x-w*dx/2,y,z+w*start,w*dx,h,w*dz))
def foot(b):
 for x in (1,12):
  b.extend([box('rubber',x,0,1,3,.68,14),box('rim',x+.26,.68,1.25,2.48,.8,13.5)])
for name in list(blocks)[1:]:
 b=[]
 def add(*args):b.append(box(*args))
 if name=='heat_sink':
  # Passive sandwich below the rack, with exposed copper heat pipes.
  for y in (0,14.78):
   add('shell',.3,y,.3,15.4,1.18 if y else 1.22,15.4)
   add('rim',.12,y+.34,.12,15.76,.38,15.76)
  add('black',1.56,1.22,1.56,12.88,13.56,12.88)
  for i in range(11):
   y=1.63+i*1.22
   add('rim',1,y,1,14,.52,14)
   add('steel',1.12,y+.33,.93,13.76,.16,.13)
  for n in range(4):
   for x in (3.06,11.96):
    b.append(quarter(box('copper',x,1.25,.44,.98,13.5,.95),n))
    for y in (1.22,13.83):b.append(quarter(box('shell',x-.16,y,.24,1.3,.95,1.22),n))
  add('copper',3,15.93,3,10,.07,10)
 elif name=='coolant_pipe':
  b=[box('shell',6.5,6.5,6.5,3,3,3)]
  state=[dict(apply=dict(model='nexus:block/pipe_socket'))]
  model('pipe_socket',b)
  for i,f in enumerate(['west','east','down','up','north','south']):
   ax=i//2;end=i%2;arm=[]
   for pos,w,m,t in [(0,6.54,'shell',2.6),(0,.83,'shell',3.7),(.83,.27,'copper',3.22),(1.1,.43,'rim',3.46),(5.94,.56,'shell',3.12)]:
    pt=[8-t/2]*3;size=[t]*3;pt[ax]=16-w-pos if end else pos;size[ax]=w
    arm.append(box(m,*pt,*size))
   model('pipe_'+f,arm)
   state.append(dict(when={f:'true'},apply=dict(model='nexus:block/pipe_'+f)))
   if ax==0:b+=arm
  save(a/'blockstates/coolant_pipe.json',dict(multipart=state))
 elif name=='data_switch':
  add('black',.76,4.96,.94,14.48,6.08,14.12)
  for y in (4.64,10.56):
   add('shell',.29,y,.7,15.42,.8,14.6)
   add('rim',.36,y+.19,.56,15.28,.19,.25)
  for n in range(4):
   b+=socket(n,'brass' if n==2 else 'steel')
   for x in (1.26,10.82):
    for i in range(4):b.append(quarter(box('rim',x,6+i*.67,.63,3.91,.26,.41),n))
    for i in range(3):b.append(quarter(box('mint' if i==0 else 'pcb',x+.95*i,9.22,.59,.58,.39,.45),n))
  switch_parts=[dict(when=dict(facing=f),apply=dict(model='nexus:block/data_switch',y=n*90)) for n,f in enumerate(dirs)]
  for y,sign in ((11.36,1),(4.64,-1)):
   def plate(m,w,h):add(m,8-w/2,y if sign>0 else y-h,8-w/2,w,h,w)
   plate('rim',5.32,.51);plate('black',4.62,.86);plate('steel',3.85,.96);plate('rubber',3.2,1.03)
   start=len(b)
   plate('shell',3.42,4.31)
   for h,t,m,w in [(1.21,.32,'rim',3.78),(2.91,.76,'rim',3.87),(3.67,.45,'steel',4.1),(4.12,.52,'rubber',3.81)]:
    add(m,8-w/2,round(y+h if sign>0 else y-h-t,3),8-w/2,w,t,w)
   side='up' if sign>0 else 'down'
   model('data_switch_'+side,b[start:])
   del b[start:]
   switch_parts.append(dict(when={side:'true'},apply=dict(model='nexus:block/data_switch_'+side)))
  save(a/'blockstates/data_switch.json',dict(multipart=switch_parts))
  for x in (1.4,12.3):
   for i in range(8):add('black',x,11.35,3.23+i*1.27,2.3,.08,.53)
 elif name=='link_hub':
  # Open four-post frame with optical transceivers on the horizontal axes.
  for y in (.34,14.31):
   add('shell',.57,y,.57,14.86,1.35,14.86)
   add('rim',.39,y+.34,.39,15.22,.23,15.22)
  for n in range(4):
   for part in [box('rim',1.08,1.69,1.08,1.76,12.62,1.76),box('black',1.5,2,1, .93,12,.18),
                box('shell',4.6,4.83,1.2,6.8,6.34,4.42),box('steel',5.4,5.56,.84,5.2,4.88,.48),
                box('rubber',5.77,5.91,.65,4.46,4.18,.29)]:
    b.append(quarter(part,n))
   for x in (6.07,8.15):
    b.append(quarter(box('pcb',x,6.8,.42,1.78,2.4,.32),n))
    b.append(quarter(box('black',x+.27,7.13,.32,1.24,1.74,.14),n))
    b.append(quarter(box('mint',x+.17,9.47,.51,.89,.31,.22),n))
  vertical(b,'black',8,8,1.69,8.76,12.62)
  for y in (2.21,3.45,11.95,13.19):vertical(b,'rim',8,8,y,10,.58)
  for y in (3.05,12.79):vertical(b,'pcb',8,8,y,9.28,.32)
  for i in range(9):add('black',3.33+i*1.1,15.65,3.27,.56,.1,9.46)
 elif name=='pump':
  foot(b)
  add('shell',.81,1.45,1.37,14.38,.93,13.26)
  add('rim',4,2.38,4,8,2.6,9)
  # Horizontal motor and stepped volute, front intake and discharge riser.
  for z,l,w,m in [(4.8,9.57,7.55,'shell'),(13.61,1.61,7.98,'rim'),(2.37,3.22,10.32,'rim'),(2.01,.38,8.76,'steel'),(1.57,.48,7.64,'shell'),(.91,.71,5.63,'copper'),(.25,.68,4.42,'rim'),(.13,.14,3.08,'black')]:
   add(m,8-w/2,8-w*.3,z,w,w*.6,l)
   add(m,8-w*.3,8-w/2,z,w*.6,w*.2,l)
   add(m,8-w*.3,8+w*.3,z,w*.6,w*.2,l)
  for i in range(6):
   z=6.32+i*1.19
   add('rim',3.76,5.28,z,8.48,5.44,.49)
   add('rim',5.3,3.76,z,5.4,8.48,.46)
  add('copper',6.66,11.5,3.17,2.68,3.81,6.17)
  add('rim',6.08,14.69,6.08,3.84,1.31,3.84)
  for x in (4.87,10.58):
   for y in (6,9.38):add('iron',x,y,1.36,.55,.55,.35)
  for x in (0,11.7):
   add('shell',x,6.51,6.51,4.3,2.98,2.98)
   add('copper',x+.36 if x==0 else 14.97,6.3,6.3,.67,3.4,3.4)
 elif name=='radiator':
  # Two full-height heat exchangers with a central pair of recessed rotors.
  for z in (.86,10.37):
   add('black',.94,.94,z,14.12,14.12,4.77)
   for i in range(13):add('rim',1.2,1.35+i*1.09,z-.16,13.6,.46,5.08)
  for y in (.26,14.72):add('shell',.33,y,.61,15.34,1.02,14.78)
  for x in (.42,14.56):
   add('shell',x,1.24,1.03,1.02,13.48,13.94)
   for z in (2.03,12.91):add('copper',x-.17,1.3,z,1.36,13.4,1.06)
   for i in range(8):add('rim',x-.14,2.09+i*1.58,4,1.3,.52,8)
  add('black',4.43,1.29,.47,7.14,13.42,.36)
  for y in (4.72,11.28):b+=fan(8,y,.31,6.28)
  for x in (4.21,11.37):add('steel',x,1.24,.21,.42,13.5,.54)
  for x in (1.53,12.03):
   for i in range(4):add('black',x,15.73,3+i*2.92,2.44,.1,1.42)
  add('shell',5.81,5.81,5.45,4.38,4.38,5.1)
  for y in (0,15.68):add('rim',6.15,y,6.15,3.7,.32,3.7)
 elif name=='chiller':
  foot(b)
  add('shell',.63,1.38,.86,14.74,1.16,14.28)
  add('shell',.68,2.54,7.46,14.64,12.24,7.72)
  add('rim',.5,14.76,.92,15,1.11,14.19)
  # Insulated tank, sight strip and a compressor behind angled-looking louvers.
  vertical(b,'rim',4.3,4.62,2.54,6.32,12.22)
  for y in (2.7,4.01,12.95,14.08):vertical(b,'shell',4.3,4.62,y,6.83,.59)
  add('black',3.45,4.56,1.2,1.7,8.35,.36)
  add('blue',3.83,4.92,1.08,.89,5.7,.14)
  for i in range(6):add('iron',3.52,5.45+i*1.29,1,.43,.15,.23)
  add('black',8.18,2.54,1.61,6.89,12.22,6.1)
  for i in range(8):add('rim',8.39,3.03+i*.91,1.05,6.47,.44,.89)
  add('shell',8.12,10.56,.92,7.03,4.13,1.21)
  add('screen',8.71,11.36,.72,4.18,2.49,.23)
  for i,h in enumerate((.54,.91,1.43,1.09,.72)):add('mint',9.22+i*.67,11.87,.63,.32,h,.14)
  for y in (11.55,12.98):add('steel',13.52,y,.69,.89,.81,.4)
  for i in range(9):add('black',15.31,4+i*1.02,8.46,.11,.49,5.4)
  for i in range(8):add('black',8.54,15.86,2.5+i*1.43,5.18,.08,.65)
 model(name,b)
for idx,k in enumerate(['cpu','ram','gpu','nic','psu']):
 for t in range(1,7):
  id=f'{k}_{t}';tier=['Basic','Advanced','Elite','Ultimate','Quantum','Singularity'][t-1]
  title=('RAM '+str([1,4,16,64,128,256][t-1])+' GB') if k=='ram' else k.upper()+' '+tier
  mat=['logic','calculation','engineering','photonic','quantum','singular'][t-1]
  base=['@gold_ingot','@quartz','@diamond','@repeater','@copper_block'][idx]
  recipe=base+' '+mat+' '+('@iron_ingot' if t==1 else (k+'_'+str(t-1)+' ')*2+'@gold_ingot')
  register(id,title.replace('PSU','Fonte'),title,recipe,False)
  model(id,hardware(k,t),True)
for p,v in lang.items():p.write_bytes((json.dumps(v,ensure_ascii=False,indent=2)+'\n').encode())

register('wireless_terminal','Terminal sem fio','Wireless terminal','terminal logic @ender_pearl @glass engineering',False)
register('range_booster','Amplificador de alcance','Range booster','case @lightning_rod @redstone @ender_pearl logic')
register('dimensional_relay','Relé interdimensional','Dimensional relay','range_booster quantum @ender_eye @nether_star photonic')
model('wireless_terminal',[box('shell',3,1,6.8,10,14,2.4),box('rim',3.45,1.45,6.45,9.1,13.1,.5),box('screen',4,4,6.14,8,9.8,.45),box('mint',6.65,2.31,6,2.7,.62,.5)]+[box('blue',4.7+i*1.78,5,6,1.07,1.7+i*1.54,.24) for i in range(4)],True)
for key in ('range_booster','dimensional_relay'):
 b=[box('shell',1,0,1,14,3,14),box('rim',.75,2.2,.75,14.5,.55,14.5),box('screen',4,1,.6,8,1,.52)]
 if key=='range_booster':
  for x in (3,7,11):
   b.extend([box('rubber',x,3,7,2,2,2),box('steel',x+.45,5,7.45,1.1,9,1.1),box('mint',x+.36,14,7.36,1.28,1,1.28)])
 else:
  for i in (2,12):b.append(box('steel',i,3,6,2,11,4))
  b.extend([box('rim',2,13,6,12,2,4),box('blue',5.4,5.4,5.4,5.2,5.2,5.2),box('mint',6.6,6.6,5,2.8,2.8,.5)])
 model(key,b)
# Thermal plant, twin resin columns and refillable charges.
register('cooling_plant','Central antiga de refrigeração','Legacy cooling plant','chiller case engineering calculation @copper_block @comparator')
register('demineralizer','Desmineralizador','Demineralizer','case @sand @charcoal @glass @copper_ingot logic @bucket')
register('pg_mixer','Misturador de concentrado','Concentrate mixer','case @cauldron @piston @copper_block logic engineering')
register('mixing_tower','Torre antiga de produção de PG25','Legacy PG25 production tower','case tower_casing tower_casing engineering calculation pump')
register('tower_casing','Revestimento da torre','Tower casing','@iron_ingot @copper_ingot @glass @iron_ingot')

# V8 mixer: one 48x32x32 model split by block coordinates; assembled casing
# sections are selected by the controller. Geometry never crosses a cell.
register('pg25_mixer','Controlador do misturador PG25','PG25 mixer controller','case logic engineering pump @redstone')
register('pg25_casing','Carcaça do misturador PG25','PG25 mixer casing','@iron_ingot @copper_ingot @glass')
for key,pt,en,mat in [
 ('pg25_water_port','Entrada de água tratada','Treated water inlet','blue'),
 ('pg25_concentrate_port','Entrada de concentrado','Concentrate inlet','purple'),
 ('pg25_output_port','Saída de PG25','PG25 outlet','mint'),
 ('pg25_energy_port','Entrada de energia PG25','PG25 power inlet','brass')]:
 register(key,pt,en,'pg25_casing @copper_ingot @redstone' if mat=='brass' else 'pg25_casing @copper_ingot @bucket')
assembly=[]
def mixer_box(*args):assembly.append(box(*args))
# stepped drums, horizontal trim and front gauges
from math import sqrt
def mixer_drum(mat,x,z,y,r,h):
 for i in range(9):
  dz=-r+(i+.5)*2*r/9
  w=sqrt(max(0,r*r-dz*dz))
  mixer_box(mat,x-w,y,z-r+i*2*r/9,2*w,h,2*r/9)
mixer_box('shell',.5,1,1,47,2,30)
for x in (1,45):
 for z in (1,29):
  mixer_box('steel',x,3,z,2,26,2)
for z in (1,29):mixer_box('rim',1,27,z,46,2,2)
for x in (1,45):mixer_box('rim',x,27,1,2,2,30)
# Rear service rails carry the sockets instead of leaving them suspended.
# They are tied to the base and both rear corner posts.
mixer_box('steel',1,5.5,27,46,4.5,2)
mixer_box('steel',1,22,27,46,3.5,2)
for x,y in ((8,8),(24,8),(40,8),(24,24)):
 if y==8:
  mixer_box('rim',x-2,3,27,4,3,2)
 else:
  mixer_box('rim',x-2,25,27,4,3,2)
 # Individual mounting flange and four visible fasteners.
 mixer_box('rim',x-4,y-4,26.8,8,8,1.2)
 for dx in (-3.25,3.25):
  for dy in (-3.25,3.25):
   mixer_box('black',x+dx-.32,y+dy-.32,28,.64,.64,.45)
for x,mat,r,z in [(8,'purple',5.2,9),(24,'mint',7.4,14),(40,'blue',5.2,9)]:
 mixer_drum('shell',x,z,4,r,19)
 for y in (4,7,20,23):
  mixer_drum('rim',x,z,y,r+.45,1)
 for y in (9,18):mixer_drum(mat,x,z,y,r+.18,.6)
 mixer_box('black',x-2.2,8,z-r-.4,4.4,11,.7)
 for i in range(7):mixer_box(mat if i<5 else 'steel',x-1.6,9+i*1.35,z-r-.65,3.2,1,.35)
 if x!=24:
  mixer_box('steel',x-1,24,z-1,2,4,2)
  mixer_box('steel',min(x,24),27,z-1,abs(x-24),2,2)
  mixer_box('steel',x-1,7,z,2,2,20-z)
 else:
  mixer_drum('black',x,z,24,3.6,5)
  mixer_drum('rim',x,z,29,5,2)
  for k in range(5):mixer_box('black',20,31,11+k*1.5,8,.7,.6)
 mixer_box(mat,x-1,7,20,2,2,9)
 for size,depth,material in [(6,28,'black'),(4.5,29,mat),(2.8,30.5,'rubber')]:
  mixer_box(material,x-size/2,8-size/2,depth,size,size,min(2,32-depth))
# controller panel and rear power socket
mixer_box('steel',18,18,1,12,9,3)
mixer_box('black',19,19,.5,10,7,1)
mixer_box('screen',20,21,.2,8,4,.5)
for i,mat in enumerate(('blue','mint','purple')):mixer_box(mat,20.6+i*2.5,21.5,.05,1.8,2.8,.25)
mixer_box('brass',21,19.5,.1,6,.55,.4)
mixer_box('steel',23,23,19,2,2,10)
for size,depth,mat in [(6,28,'black'),(4.5,29,'brass'),(2.8,30.5,'rubber')]:
 mixer_box(mat,24-size/2,24-size/2,depth,size,size,min(2,32-depth))
model('pg25_casing',[box('shell',0,0,0,16,16,16),box('rim',1,1,0,14,1,.2),box('rim',1,14,0,14,1,.2)])
variants={}
for x in range(3):
 for z in range(2):
  for y in range(2):
   id='pg25_casing'
   if z==0 and x==1 and y==0:id='pg25_mixer'
   elif z==1 and y==1:id=('pg25_concentrate_port','pg25_output_port','pg25_water_port')[x]
   elif z==1 and x==1 and y==0:id='pg25_energy_port'
   role=1+x+3*z+6*y
   name=id if id!='pg25_casing' else f'{id}_{role}'
   origin=(16*x,16*(1-y),16*z)
   parts=[]
   for el in assembly:
    lo=[round(max(a,b)-b,3) for a,b in zip(el['from'],origin)]
    hi=[round(min(a,b+16)-b,3) for a,b in zip(el['to'],origin)]
    if all(a<b for a,b in zip(lo,hi)):
     parts.append(box(el['faces']['north']['texture'][1:],*lo,*(b-a for a,b in zip(lo,hi))))
   assert parts,name
   model(name,parts)
   if id=='pg25_casing':
    for i,f in enumerate(dirs):variants[f'facing={f},section={role}']=dict(model='nexus:block/'+name,y=i*90)
for i,f in enumerate(dirs):variants[f'facing={f},section=0']=dict(model='nexus:block/pg25_casing',y=i*90)
# Unused sections resolve to standalone casing rather than missing textures.
for role in range(1,13):
 for i,f in enumerate(dirs):variants.setdefault(f'facing={f},section={role}',dict(model='nexus:block/pg25_casing',y=i*90))
save(a/'blockstates/pg25_casing.json',dict(variants=variants))

# V8 fixed V tower: the same cell indices as Pg25Tower.Layout.
tower_ids=('pg25_tower_small','pg25_tower_medium','pg25_tower_large')
tower_casing='pg25_tower_casing'
register(tower_casing,'Carcaça da torre em V','V tower casing','case @iron_ingot heat_sink')
for name,pt,en in zip(tower_ids,('Torre PG25 pequena','Torre PG25 média','Torre PG25 grande'),('Small PG25 tower','Medium PG25 tower','Large PG25 tower')):
 register(name,pt,en,'pg25_tower_casing logic engineering pump')
for name,pt,en,recipe in [
 ('pg25_tower_makeup','Reposição PG25','PG25 makeup inlet','pg25_tower_casing @bucket @copper_ingot'),
 ('pg25_tower_energy','Energia da torre PG25','PG25 tower power inlet','pg25_tower_casing @redstone @copper_ingot'),
 ('pg25_tower_dual','Tomada de duto duplo PG25','PG25 dual duct socket','pg25_tower_casing coolant_pipe @copper_ingot'),
 ('pg25_dual_pipe','Duto duplo PG25','PG25 dual duct','coolant_pipe @copper_ingot @glass')]:
 register(name,pt,en,recipe)
standalone=[box('shell',0,0,0,16,16,16),box('rim',0,1,0,16,1,.3),box('rim',0,14,0,16,1,.3)]
model(tower_casing,standalone)
# Raised flange shared by the tower and the rear of a processing rack.
# The colored lanes are stacked vertically and align to the paired pipe.
def thermal_socket(colors):
 dual=len(colors)==2
 w,h=(5.6,6.6) if dual else (9,9)
 b=[box('tower_shell',8-w/2,8-h/2,15.1,w,h,1.15),
    box('tower_dark',8-w/2+.35,8-h/2+.35,16.25,w-.7,h-.7,.55)]
 for x in (8-w/2+.35,8+w/2-.85):
  for y in (8-h/2+.35,8+h/2-.85):b.append(box('tower_light',x,y,16.25,.5,.5,.25))
 for i,color in enumerate(colors):
  cy=9 if dual and i==0 else 7 if dual else 8
  rw,rh=(2.6,1.95) if dual else (6.3,6.3)
  x,y=8-rw/2,cy-rh/2
  t=.25 if dual else .75
  b.append(box('tower_black',x,y,16.8,rw,rh,.08))
  for dx in (0,rw-t):b.append(box(color,x+dx,y,16.88,t,rh,.32))
  for dy in (0,rh-t):b.append(box(color,x+t,y+dy,16.88,rw-2*t,t,.32))
 return b
for name,colors in [('pg25_tower_makeup',['tower_mint']),('pg25_tower_energy',['tower_fe']),('pg25_tower_dual',['tower_blue','tower_hot'])]:
 b=[box('tower_dark',0,0,0,16,3.7,16),box('tower_rim',0,3.7,10,16,.8,6),
    box('tower_shell',.2,4.5,8.5,15.6,8.1,6.4),box('tower_panel',.45,3.2,14.9,15.1,9.25,.35)]
 b+=thermal_socket(colors)
 model(name,b)
model('cab_thermal_socket',thermal_socket(['tower_blue','tower_hot']))
from tower_mesh import generate as generate_v_towers
generate_v_towers(a,save,model,dirs,tower_ids,tower_casing)
# Native dual duct: closely paired square tubes, stacked on horizontal runs.
# Vertical runs rotate the pair behind a dark transition at the elbows.
name='pg25_dual_pipe'
sides=['west','east','down','up','north','south']
def duct_pair(ax,start,length):
 parts=[]
 cross=0 if ax==1 else 1
 for j,mat in enumerate(('tower_blue','tower_hot')):
  p=[7.25]*3;s=[1.5]*3;p[ax]=start;s[ax]=length
  p[cross]=(8.25 if j==0 else 6.25) if ax!=1 else (6.25+j*2)
  parts.append(box(mat,*p,*s))
 return parts
def duct_clamp(ax,start,length,mat):
 p=[6.15]*3;s=[3.7]*3;p[ax]=start;s[ax]=length
 return box(mat,*p,*s)
state=[]
for i,f in enumerate(sides):
 ax=i//2;end=i%2
 arm=duct_pair(ax,9.5 if end else 0,6.5)
 arm.append(duct_clamp(ax,12.2 if end else 3.1,.7,'tower_rim'))
 model(name+'_'+f,arm)
 state.append(dict(when={f:'true'},apply=dict(model='nexus:block/'+name+'_'+f)))
for ax in range(3):
 # For a straight run the colored lanes remain continuous through the middle.
 center=duct_pair(ax,6.5,3)
 center.append(duct_clamp(ax,7.7,.6,'tower_dark'))
 model(name+'_straight_'+str(ax),center)
 state.append(dict(when={f:str(i//2==ax).lower() for i,f in enumerate(sides)},apply=dict(model='nexus:block/'+name+'_straight_'+str(ax))))
# Other shapes use one compact, dark coupling to conceal the bend and lane transition.
nonstraight=[{f:str(bool(mask&(1<<i))).lower() for i,f in enumerate(sides)} for mask in range(64) if mask not in (3,12,48)]
model(name+'_socket',[box('tower_dark',6.15,6.15,6.15,3.7,3.7,3.7)])
state.append(dict(when={'OR':nonstraight},apply=dict(model='nexus:block/'+name+'_socket')))
model(name,duct_pair(0,0,16)+[duct_clamp(0,3.1,.7,'tower_rim'),duct_clamp(0,7.7,.6,'tower_dark'),duct_clamp(0,12.2,.7,'tower_rim')])
save(a/f'blockstates/{name}.json',dict(multipart=state))


for key,pt,en in [('demin_water','Água desmineralizada','Demineralized water'),('pg_concentrate','Concentrado de propilenoglicol','Propylene glycol concentrate'),('coolant','Fluido refrigerante PG25','PG25 coolant')]:
 for path,strings in lang.items():
  name=pt if path.stem=='pt_br' else en
  strings['item.nexus.'+key]=('Balde de '+pt.lower().replace('pg25','PG25')) if path.stem=='pt_br' else en+' bucket'
  for prefix in ('block','fluid'):strings[prefix+'.nexus.'+key]=name
 save(a/f'blockstates/{key}.json',dict(variants={'':dict(model='nexus:block/'+key)}))
 save(a/f'models/block/{key}.json',dict(textures=dict(particle='minecraft:block/water_still')))
for key in ('pg_mixer','mixing_tower','tower_casing'):
 b=[box('shell',0,0,0,16,16,16)] if key=='tower_casing' else [box('shell',0,0,2,16,16,14)]
 if key=='tower_casing':
  for n in range(4):
   b.extend(quarter(q,n) for q in [box('rim',1,.8,-.04,14,14.4,.18),box('shell',1.4,1.2,-.09,13.2,13.6,.12),box('copper',7.6,0,-.19,.8,16,.2)])
 elif key=='mixing_tower':
  b.extend([box('rim',0,0,.3,16,16,2),box('black',1.2,1.4,.1,13.6,13.2,.3),box('screen',2,7,0,12,6.7,.28)])
  for i,c in enumerate(['blue','brass','mint']):
   b.extend([box(c,3+i*4,8,.0-.1,2,1+i*1.25,.21),box('steel',2.5+i*4,2,-.2,3,3,.6),box(c,3+i*4,2.5,-.3,2,2,.2)])
 else:
  b+=[box('rim',0,0,0,16,2,16),box('rim',0,14,0,16,2,16),box('black',1,2,1,14,12,2)]
  b+=fan(8,8,.66,10)
  for x in (1,14):b.append(box('copper',x,2,0,1,12,1))
 model(key,b)
for key,color in [('demin_water','blue'),('pg_concentrate','brass'),('coolant','mint')]:
 b=[]
 vertical(b,'steel',8,8,1,9,9)
 vertical(b,'rim',8,8,1,9.8,1.2)
 vertical(b,'rim',8,8,9,9.8,1.2)
 vertical(b,color,8,8,10.2,8.5,.45)
 for x in (3,12):b.append(box('iron',x,8,7.5,1,6,1))
 b.extend([box('rubber',3,13,7.4,10,1,1.2),box('black',5.7,3,3.3,4.6,5,.4),box(color,6.2,3.5,3,3.6,4,.35)])
 if key=='coolant':b.append(box('shell',6,5.15,2.8,4,.7,.3))
 model(key,b,True)
for key in ('cooling_plant','demineralizer'):
 b=[];foot(b)
 b.extend([box('shell',.45,1.4,.8,15.1,1,14.5),box('shell',.45,2.4,8,15.1,12,7.3),box('rim',.45,14.4,.8,15.1,1.2,14.5)])
 if key=='demineralizer':
  for x,mat in ((4.4,'brass'),(11.6,'blue')):
   vertical(b,'steel',x,5.4,2.4,6,12)
   for y in (2.5,4,12,13.6):vertical(b,'rim',x,5.4,y,6.5,.75)
   b.extend([box('black',x-1.2,5,2.2,2.4,6.7,.55),box(mat,x-.74,5.36,2,1.48,5.86,.28)])
  b.append(box('copper',4,12.35,1.6,8,.7,1))
 else:
  b.append(box('black',1,2.4,1.7,14,12,6.3))
  for x in (1,14):b.append(box('steel',x,2.4,1,1,12,1.3))
  b.extend([box('rim',2.4,9,1,11.2,4.8,.85),box('screen',2.9,9.55,.85,8,3.7,.3)])
  for i in range(7):b.append(box('mint',3.6+i*.92,10.1,.66,.61,.44+i*.3,.23))
  for x in (5,11):b+=fan(x,5.6,1,5.4)
  b+=socket(2,'copper')
 model(key,b)
# A joined frame has columns only on the cabinet perimeter. The insert remains local.
register('storage_rack','Servidor de armazenamento','Storage server','drive engineering logic case @iron_block')
register('storage_shelf','Bandeja de armazenamento','Storage shelf','drive case @iron_ingot')
register('compute_shelf','Bandeja de processamento','Processing shelf','compute_basic calculation engineering case @iron_block')
# All modules share one front plane, recessed cartridge guides and perimeter.
from PIL import Image
glass=Image.new('RGBA',(32,32),(75,111,133,40))
for v in range(32):
 for u in range(32):
  if (u+v)%32 in (1,2,5):glass.putpixel((u,v),(175,212,225,32))
glass.save(a/'textures/block/m_smoke.png')
def translucent(name,parts):
 model(name,parts)
 path=a/f'models/block/{name}.json'
 obj=read(path);obj['render_type']='minecraft:translucent';save(path,obj)
from copy import deepcopy
def panel(name,geometry):
 # Extend each joined edge halfway across the standard cartridge gap.
 for suffix,lo,hi in [('',1.05,14.95),('_west',0,14.95),('_east',1.05,16)]:
  pieces=deepcopy(geometry)
  for piece in pieces:
   for key in ('from','to'):
    x=piece[key][0]
    piece[key][0]=round(lo+(x-1.05)*(hi-lo)/13.9,3)
  model(name+suffix,pieces)
shell=[box('shell',0,0,6.65,16,16,9.35),box('black',0,0,6.24,16,16,.42)]
model('cab_body',shell)
# The model faces north. Its +X edge is on the viewer's left.
for n,x in [('left',14.97),('right',0)]:
 model('cab_'+n,[box('shell',x,0,1.06,1.03,16,8.9),box('shell',x,0,.66,1.03,16,.42),box('steel',x+.32,0,.55,.26,16,.14)])
for n,y in [('top',15.48),('bottom',0)]:
 model('cab_'+n,[box('shell',0,y,.69,16,.52,6),box('rim',0,y+.12,.54,16,.25,.16)])
# Individually model the moving drawer, recesses, fasteners, handle and LEDs.
for k in ['storage_rack','storage_shelf','compute_shelf']:
 face=[]
 def detail(*args):face.append(box(*args))
 for i in range(4):
  y=.43+i*4
  if k=='compute_shelf':detail('black',1.06,y,3.19,13.88,3.14,3.28)
  detail('rim',1.12,y,2.63,13.76,.24,3.76)
  detail('steel',1.17,y+.11,2.49,13.66,.13,.54)
  if k=='compute_shelf':
   detail('rim',1.21,y+.31,2.88,13.58,2.66,1.82)
   detail('steel',1.32,y+.42,2.59,13.36,2.43,.54)
   detail('black',1.8,y+.68,2.29,6.25,1.87,.54)
   for j in range(3):detail('rim',2.01,y+.89+j*.53,2.13,5.83,.2,.31)
   detail('rubber',8.46,y+.7,2.38,5.26,1.84,.32)
   detail('pcb',8.84,y+1.01,2.32,3.71,1.14,.22)
   detail('mint',12.95,y+1.42,2.22,.42,.42,.41)
   for x in (1.59,13.96):detail('iron',x,y+.55,1.37,.43,2.1,1.31)
   for x in (2.33,6.81):detail('shell',x,y+.58,1.32,.42,.49,1.31)
   detail('shell',2.31,y+.53,1.05,4.94,.52,.55)
  else:
   for x in (1.22,8.12):
    for edge in (x,x+6.52):
     detail('rim',edge,y+.26,2.72,.14,2.83,3.58)
    detail('rubber',x+.16,y+1.01,5.91,6.34,1.13,.39)
    detail('brass',x+2.13,y+1.32,5.8,2.4,.24,.15)
    first=len(face)
    detail('rim',x,y+.35,2.82,6.66,2.64,1.4)
    detail('steel',x+.09,y+.49,2.5,6.48,2.35,.57)
    detail('black',x+.38,y+.77,2.31,4.76,1.8,.41)
    detail('pcb',x+.61,y+1.38,2.21,4.3,.91,.16)
    detail('shell',x+.59,y+.81,1.43,.42,.61,1.16)
    detail('shell',x+4.46,y+.81,1.43,.42,.61,1.16)
    detail('shell',x+.54,y+.79,1.07,4.39,.61,.59)
    detail('rim',x+.65,y+1.18,1.01,4.14,.16,.22)
    detail('rubber',x+5.43,y+.74,2.16,.81,1.86,.44)
    detail('mint',x+5.58,y+1.77,2.01,.49,.46,.29)
    detail('iron',x+5.61,y+1.02,1.79,.42,.44,.43)
    for piece in face[first:]:
     for fce in piece['faces'].values():fce['tintindex']=100+(3-i)*2+int(x<8)
 if k!='compute_shelf':panel(k+'_panel',face)
 else:service_face=deepcopy(face)
 for piece in face:
  for fce in piece['faces'].values():fce.pop('tintindex',None)
 if k=='storage_rack':
  detail('black',5.85,15.91,5.85,4.3,.13,4.3)
  detail('steel',6.3,16.04,6.3,3.4,.08,3.4)
  detail('rubber',6.76,16.12,6.76,2.48,.05,2.48)
  detail('brass',1.47,15.14,1.86,3.79,.22,.72)

 model(k,shell+face+sum((read(a/f'models/block/cab_{n}.json')['elements'] for n in ('left','right','top','bottom')),[]))
# Recessed rear compartments, with a shared back wall and divider rails.
rear_bays=[box('shell',x,0,12.17,1.22,16,3.83) for x in (0,14.78)]
for y in (0,5.13,10.47,15.62):
 rear_bays.append(box('steel',1.22,y,12.17,13.56,.38,3.83))
rear_modules=('nic','psu_1','psu_2')
for name,y in zip(rear_modules,(11.16,5.82,.65)):
 for x in (1.22,14.39):
  rear_bays.append(box('rim',x,y,12.17,.39,3.91,3.62))
 for x in (2.06,13.47):
  rear_bays.append(box('iron',x,y+3.36,12.18,.47,.44,.22))
 module=[box('steel',1.66,y,12.4,12.68,3.85,3.18),
         box('rubber',1.83,y+.23,15.58,12.34,3.39,.18)]
 for x in (2.04,13.49):
  module.append(box('iron',x,y+.33,15.76,.47,.44,.17))
  module.append(box('iron',x,y+3.08,15.76,.47,.44,.17))
 if name=='nic':
  module.extend([box('pcb',3.12,y+.65,15.76,8.35,2.15,.16),
                 box('steel',3.65,y+1.07,15.92,4.92,1.25,.19),
                 box('mint',10.77,y+2.02,15.92,.38,.39,.11),
                 box('brass',4.3,y+.56,15.92,5.48,.21,.11)])
 else:
  for v in range(5):
   module.append(box('rim',2.88,y+.51+v*.58,15.76,7.25,.24,.19))
  for h in (.66,2.73):
   module.append(box('rim',11.39,y+h,15.76,1.32,.45,.33))
  module.append(box('iron',11.75,y+.87,16.02,.6,2.12,.31))
  module.append(box('copper',13.09,y+1.06,15.76,.21,1.68,.14))
 model('cab_rear_'+name,module)
cpu=[box('black',0,0,9.85,16,15.92,2.32),box('shell',0,15.61,6.67,16,.35,5.5)]
model('cab_cpu',cpu+frame[-3:]+rear_bays)
model('server_rack',full+rear_bays+read(a/'models/block/door_closed.json')['elements'])
# The formed controller shares the shelves' exterior socket plane.
model('cab_cpu_formed',cpu+[box('shell',0,0,12.17,16,16,3.83)])

def cabinet_socket(trim,side,rear_panel=0):
 # Square keyed collar, recessed contact bed and four pins from the cabinet study.
 b=[box('tower_black',5.55,5.55,16,4.9,4.9,.5),
    box('rubber',6.25,6.25,16.5,3.5,3.5,.12)]
 for x in (5.85,9.65):
  b.append(box(trim,x,5.85,16.5,.5,4.3,.5))
 for y in (5.85,9.65):
  b.append(box(trim,6.35,y,16.5,3.3,.5,.5))
 for i in range(4):
  b.append(box('tower_fe',6.76+i*.72,6.43,16.62,.32,.62,.15))
 for el in b:
  x0,y0,z0=el['from']
  x1,y1,z1=el['to']
  if side=='up':
   el['from'],el['to']=[x0,z0,round(16-y1,3)],[x1,z1,round(16-y0,3)]
  elif side=='down':
   el['from'],el['to']=[x0,round(16-z1,3),y0],[x1,round(16-z0,3),y1]
  else:
   el['from'][2],el['to'][2]=round(z0+rear_panel,3),round(z1+rear_panel,3)
 return b

# The upper rear plate and vents sit below the socket contact plane.
data_rear=[box('steel',.3,1.25,16,15.4,13.5,.18)]
for x in (3,12):
 for y in (5.72,6.37,7.02,7.67,8.32,8.97,9.62):
  data_rear.append(box('tower_black',x,y,16.18,1,.24,.21))
model('cab_data_ports',data_rear+cabinet_socket('tower_mint','rear',rear_panel=.18)+cabinet_socket('tower_mint','up'))
for name,trim in (('link','purple'),('fe','tower_fe')):
 for side in ('down','rear'):
  model(f'cab_{name}_{side}',cabinet_socket(trim,side))

# NIC tabs are high on the controller; the DATA socket stays centred and separate.
model('cab_nic_mount',[box('tower_black',5.5,11.45,16.18,5,2.45,.04),
                       box('rim',5.5,11.45,16.22,5,.24,.34),
                       box('rim',5.5,13.66,16.22,5,.24,.34)])
model('cab_nic_installed',[box('pcb',5.8,11.73,16.22,4.4,1.89,.36),
                           box('steel',6.25,12,16.58,2.6,1.35,.22),
                           box('tower_mint',9.29,12.41,16.58,.46,.46,.29)])
# The two PSU cassettes sit on the outer edges, clear of the PG25 and data ports.
for name,x in (('link',11.65),('fe',.35)):
 mount=[box('tower_black',x,2.05,16,4,11.9,.23),
        box('steel',x,2.05,16.23,4,.5,.56),box('steel',x,13.45,16.23,4,.5,.56)]
 for rail in (x,x+3.72):
  mount.append(box('steel',rail,2.55,16.23,.28,10.9,.56))
 model(f'cab_{name}_psu_mount',mount)
 grille=box('tower_black',x+.42,8.37,16.77,3.16,3.2,.42)
 grille['faces']['south']=dict(texture='#rotor',uv=[0,0,16,16])
 model(f'cab_{name}_psu_installed',[
     box('steel',x+.29,2.56,16.23,3.42,10.88,.54),grille,
     box('rim',x+1.72,9.68,17.19,.56,.56,.16),
     box('tower_black',x+.44,4.28,16.77,3.12,2.12,.4),
     box('copper',x+.61,4.57,17.17,2.78,.55,.19)])
# One replaceable CPU/RAM/GPU module, presented with the original narrow
# horizontal hardware tray and three matching ventilation/service faces.
# The lower faces are part of the same module, never extra SSD/hardware slots.
for j in range(3):
 parts=[deepcopy(piece) for piece in service_face if piece['to'][1]<12.4]
 tray=rack_tray(j)
 for piece in tray:
  for key in ('from','to'):
   x,y,z=piece[key]
   piece[key]=[round(8+(x-8)*1.023,3),round(12.43+(y-(12.1-2.68*j))*1.25,3),round(z+.42,3)]
 # Original compute-shelf service fronts supply the dense lower rows. The
 # continuous outer rails identify all four rows as one replaceable assembly.
 parts+=tray
 for x in (1.17,14.61):parts.append(box('steel',x,.43,1.36,.22,14.94,.22))
 panel('cab_expansion_'+str(j),parts)
# Frameless meeting edges. The handle stays on the outer post.
for side in ['left','right']:
 for opened in (False,True):
  key='cab_leaf_'+side+('_open' if opened else '_shut')
  def leaf(m,x,y,z,w,h,d):
   if opened:
    return box(m,round((.29+z if side=='right' else 15.71-z-d),3),y,round(.68-x-w,3),d,h,w)
   return box(m,round(x if side=='right' else 16-x-w,3),y,z,w,h,d)
  pane=leaf('smoke',.87,0,.31,15.13,16,.07)
  for f in pane['faces'].values():f['uv']=[0,0,16,16]
  translucent(key+'_pane',[pane])
  b=[leaf('rubber',.12,0,.04,.77,16,.68),leaf('rim',.36,0,-.02,.21,16,.13),
     leaf('shell',15.4,0,.05,.55,16,.61),leaf('steel',15.44,0,-.02,.12,16,.1)]
  if not opened:b=b[:2]
  for y in (1.31,13.45):b.append(leaf('rim',.02,y,-.11,.94,1.24,.85))
  model(key,b)
  for label,y in [('top',15.39),('bottom',0)]:
   model(key+'_'+label,[leaf('shell',.88,y,.07,15.12,.61,.61),leaf('rim',.9,y+.15,0,15.10,.14,.15)])
  model(key+'_handle',[leaf('rim',.43,y,-.48,1.14,.55,1.04) for y in (4.89,10.61)]+
       [leaf('iron',1.04,4.9,-.79,.51,6.25,.46),leaf('rubber',.99,5.76,-.88,.61,4.51,.49)])
def emit(n,**k):parts.append(dict(when=dict(facing=f,**k),apply=dict(model='nexus:block/'+n,y=i*90)))
for k in ['storage_rack','storage_shelf','compute_shelf','server_rack']:
 parts=[]
 shelf=k.endswith('_shelf')
 count=16 if shelf else 4
 for i,f in enumerate(dirs):
  if k=='server_rack':
   fallback='0|2|3|4|5'
   emit('cab_cpu',net_port=fallback)
   emit('cab_cpu_formed',net_port='1')
   emit('cab_nic_mount',net_port='1')
   emit('cab_nic_installed',net_port='1',rear_installed='1|3|5|7')
   for bit,name in enumerate(rear_modules):
    emit('cab_rear_'+name,net_port=fallback,rear_installed='|'.join(str(v) for v in range(8) if v&(1<<bit)))
  else:
   emit('cab_body')
  if shelf or k=='server_rack':emit('cab_data_ports',net_port='1')
  if shelf:
   emit('cab_thermal_socket',thermal_port='true')
   for name,down,rear in (('link','2','4'),('fe','3','5')):
    emit(f'cab_{name}_down',net_port=down)
    emit(f'cab_{name}_rear',net_port=rear)
    emit(f'cab_{name}_psu_mount',net_port=down+'|'+rear)
    emit(f'cab_{name}_psu_installed',net_port=down+'|'+rear,psu_installed='true')
  for suffix,join in [('',0),('_west',1),('_east',4)]:
   frames='|'.join(str(v) for v in range(count) if (1 if v&1 else v&4)==join)
   if not frames:continue
   if shelf or k=='server_rack':
    emit('storage_shelf_panel'+suffix,frame=frames,hardware='0')
    for j in range(3):emit('cab_expansion_'+str(j)+suffix,frame=frames,hardware=str(j+1))
   else:emit(k+'_panel'+suffix,frame=frames)
  for n,bit in [('right',1),('bottom',2),('left',4),('top',8)]:
   emit('cab_'+n,frame='|'.join(str(v) for v in range(count) if not v&bit))
  for v in range(count):
   side='left' if v&1 else 'right'
   for opened in (False,True):
    key='cab_leaf_'+side+('_open' if opened else '_shut')
    opts=dict(open=str(opened).lower(),frame=str(v))
    emit(key,**opts);emit(key+'_pane',**opts)
    if not v&8:emit(key+'_top',**opts)
    if not v&2:emit(key+'_bottom',**opts)
    if not v&8 and not v&1:emit(key+'_handle',**opts)
 save(a/('blockstates/'+k+'.json'),dict(multipart=parts))
for p,v in lang.items():p.write_bytes((json.dumps(v,ensure_ascii=False,indent=2)+'\n').encode())
for glass_name in ('door_open','door_closed','server_rack'):
 path=a/f'models/block/{glass_name}.json'
 obj=read(path)
 obj['render_type']='minecraft:translucent'
 save(path,obj)
for old in ('storage_rack','storage_shelf'):
 save(data/f'recipe/{old}.json',dict(type='minecraft:crafting_shapeless',ingredients=[dict(item='nexus:'+old)],result=dict(id='nexus:drive',count=1)))
# Continuous risers and louvers, rooftop axial fans and a load-bearing controller cap.
wall=[box('shell',.75,0,.75,14.5,16,14.5)]
for n in range(4):
 strips=[box('steel',.15,0,.15,1.4,16,1.4),box('black',2,0,.54,12,16,.27),
         box('copper',2.1,0,.16,.68,16,.56),box('rim',13.25,0,.2,.55,16,.4)]
 strips.extend(box('rim',3.2,i+.36,.26,9.6,.68,.36) for i in range(0,16,2))
 wall.extend(quarter(q,n) for q in strips)
model('tower_casing',wall)
roof=[box('rim',0,15,0,16,1,16),box('black',1,16,1,14,.14,14)]
roof[-1]['faces']['up']=dict(texture='#rotor',uv=[0,0,16,16])
model('tower_cap',roof+[box('steel',7,16.14,7,2,.22,2)])
support=[box('shell',1,9,1,14,6,14),box('rim',.25,15,.25,15.5,1,15.5)]
for n in range(4):
 support.extend(quarter(box('black',2,y,.93,12,.53,.14),n) for y in (10,11.3,12.6,13.9))
model('controller_cap',support)
for id,extra in [('controller','controller_cap'),('tower_casing','tower_cap')]:
 parts=[dict(when=dict(facing=f),apply=dict(model='nexus:block/'+id,y=90*i)) for i,f in enumerate(dirs)]
 parts.append(dict(when=dict(cap='true'),apply=dict(model='nexus:block/'+extra)))
 save(a/f'blockstates/{id}.json',dict(multipart=parts))
# Extend the end of a DATA cable into the plate cell, with a return to its mounting face.
axes=['west','east','down','up','north','south']
for idx,face in enumerate(axes):
 lo=[6.75]*3
 size=[2.5]*3
 lo[idx//2]=6.75 if idx%2 else 0
 size[idx//2]=9.25
 model('plate_arm_'+face,[box('rubber',*lo,*size)])
 # Axial mounting collar. Runtime extends only the outer end to the target surface.
 collars=[]
 for width,depth,material in [(9,2.25,'rim'),(8,1.6,'rubber')]:
  start=[8-width/2]*3
  dims=[width]*3
  start[idx//2]=16-depth if idx%2 else 0
  dims[idx//2]=depth
  if width==9:
   dims[idx//2]-=1.3
   if idx%2==0:start[idx//2]+=1.3
  collars.append(box(material,*start,*dims))
 model('provider_mount_'+face,collars)
register('provider_face','Provedor de padrões de face','Flat Pattern Provider','provider')
save(data/'recipe/provider_from_face.json',dict(type='minecraft:crafting_shapeless',ingredients=[dict(item='nexus:provider_face')],result=dict(id='nexus:provider',count=1)))
# Rear data socket with paired bus traces. Gold contacts and keyed rails face the machine.
pcb=[box('shell',1,1,13.6,14,14,1.7),box('iron',1.4,1.4,13.38,13.2,13.2,.22),
 box('black',2,2,13.2,12,12,.2),box('rim',4.75,5,12,6.5,6,1.3),box('rubber',5.35,5.55,11.93,5.3,4.9,.15),
 box('black',6,6.2,11.87,4,3.6,.1),box('mint',7,10.55,11.92,2,.24,.12),
 box('black',2,2,15.3,12,12,.4),box('rim',4,4,15.7,8,8,.16)]
for x in (1.45,13.65):
 pcb.append(box('steel',x,1.5,15.3,.9,13,.7))
 for y in (1.5,13.65):pcb.append(box('rubber',x,y,13.26,.85,.85,.18))
for i in range(6):
 pcb.append(box('brass',5.27+i*.99,5.25,15.86,.53,5.5,.14))
 pcb.append(box('brass',6.2+i*.64,6.4,11.8,.32,.72,.1))
for i in range(3):
 for x in (2.68+i*.65,13.1-i*.65):
  y=3+i*.61
  pcb.extend([box('steel',x,y,13.09,.22,16-2*y,.13),box('mint',x-.09,7.6+i*.35,13,.4,.72,.16)])
  for yy in (y,15.8-y):pcb.append(box('steel',min(x,8),yy,13.09,abs(x-8)+.21,.2,.13))
for x in (6.4,7.8,9.2):
 pcb.append(box('mint',x,7.9,13.0,.42,5.4,.16))
model('provider_face',pcb)
save(a/'blockstates/provider_face.json',dict(variants={'facing='+face:dict(model='nexus:block/provider_face',**rot) for face,rot in zip(dirs+['up','down'],[dict(y=i*90) for i in range(4)]+[dict(x=270),dict(x=90)])}))
for key in ('importer','exporter','external','terminal_face','patterns_face','provider_face'):
 path=a/f'blockstates/{key}.json'
 old=read(path)
 parts=([dict(when=dict(facing=k.split('=')[1]),apply=v) for k,v in old['variants'].items()]
        if 'variants' in old else old['multipart'][:6])
 for idx,face in enumerate(axes):
  options=[{face:'true'}]+[{'facing':axes[idx^1],n:'true'} for n in axes if n!=face]
  parts.append(dict(when=dict(OR=options),apply=dict(model='nexus:block/plate_arm_'+face)))
 save(path,dict(multipart=parts))
for id,pt,en,material,color in [('fluid_card','Cartão de fluidos','Fluid Card','@lapis_lazuli','blue'),('chemical_card','Cartão de químicos','Chemical Card','@slime_ball','mint')]:
 register(id,pt,en,'logic @gold_ingot '+material,False)
 pieces=[box('shell',1,4,2,14,1,11),box(color,2,5,3,12,.45,9),box('black',5,5.45,5,6,.7,5)]
 pieces.extend(box('brass',x,4,12,1,1,2) for x in range(2,14,2))
 model(id,pieces,True)
for p,v in lang.items():
 v['block.nexus.external']='Armazenamento externo' if p.stem=='pt_br' else 'External Storage'
 v['item.nexus.capacity_card']='Cartão de expansão de filtros e padrões' if p.stem=='pt_br' else 'Filter and Pattern Expansion Card'
# One module, shared assets and block states. Old identifiers stay readable.
save(a/'blockstates/drive.json',read(a/'blockstates/storage_shelf.json'))
for p,v in lang.items():v['block.nexus.drive']='Drive modular' if p.stem=='pt_br' else 'Modular Drive'

# Dev.27 automation and progression
for k,pt,en,recipe,accent in [
 ('formation_plane','Plano de formação','Formation Plane','case engineering @glass @dispenser','mint'),
 ('annihilation_plane','Plano de coleta','Annihilation Plane','case engineering @diamond_pickaxe @hopper','brass'),
 ('level_emitter','Emissor de nível','Level Emitter','logic @comparator @redstone','copper'),
 ('stock_interface','Interface de estoque','Stock Interface','engineering case @chest @hopper','blue'),
 ('circuit_press','Prensa de circuitos','Circuit Press','engineering case @piston @iron_block @redstone logic','steel')]:
 register(k,pt,en,recipe)
 parts=[box('shell',0,0,1,16,16,15),box('rim',1,1,.6,14,14,.5),box('black',2,2,.3,12,12,.4)]
 if k.endswith('plane'):
  for i in range(4):
   r=2+i*1.45
   parts+=[box(accent,r,r,.1,16-r*2,.45,.25),box(accent,r,15.55-r,.1,16-r*2,.45,.25),box(accent,r,r,.1,.45,16-r*2,.25),box(accent,15.55-r,r,.1,.45,16-r*2,.25)]
 elif k=='level_emitter':
  for i in range(5):parts.append(box(accent,3+2*i,3,0,1.4,2+i*1.95,.42))
 elif k=='stock_interface':
  for i in range(3):
   parts.extend([box('steel',2.5,3+i*3.5,.12,11,2.8,.3),box(accent,3,4+i*3.5,0,4,.65,.18)])
 else:
  parts.extend([box('steel',3,2,.05,10,2,.45),box('iron',4,8,.02,8,3,.5),box('copper',6,11,0,4,3,.6),box('mint',4,4,.1,8,.6,.25)])
 model(k,parts)
for k,pt,en in [('resonant_shard','Fragmento ressonante','Resonant Shard'),('etched_board','Placa gravada','Etched Board'),('resonant_chip','Chip ressonante','Resonant Chip'),('matrix_extractor','Extrator de matriz','Matrix Extractor')]:
 for p,v in lang.items():v['item.nexus.'+k]=pt if p.stem=='pt_br' else en
 if k=='matrix_extractor':
  register(k,pt,en,'engineering photonic @netherite_ingot @diamond_pickaxe etched_board',False)
  model(k,[box('shell',6,1,6,4,10,4),box('brass',3,10,5,10,3,6),box('mint',4,13,6,2,3,4),box('mint',10,13,6,2,3,4)],True)
 elif k=='resonant_shard':model(k,[box('mint',5,2,6,5,10,4),box('blue',6,12,7,3,3,2)],True)
 else:model(k,[box('mint' if k=='etched_board' else 'blue',1,5,1,14,1,14),box('black',4,6,4,8,2,8)]+[box('brass',i,5,14,1,1,2) for i in range(2,15,2)],True)
for k,pt,en in [('resonant_crystal','Cristal ressonante','Resonant Crystal'),('resonant_matrix','Matriz ressonante','Resonant Matrix')]:
 for p,v in lang.items():v['block.nexus.'+k]=pt if p.stem=='pt_br' else en
 save(a/f'blockstates/{k}.json',dict(variants={'':dict(model='nexus:block/'+k)}))
 save(a/f'models/item/{k}.json',dict(parent='nexus:block/'+k))
 b=[box('shell' if k.endswith('matrix') else 'blue',0,0,0,16,16,16)]
 for n in range(4):
  for i in range(4):b.append(quarter(box('mint',2+i*3,2+i*2,-.06,2,3,.1),n))
 b.extend([box('mint',3,16,3,10,.08,10),box('black',5,16.08,5,6,.05,6)])
 model(k,b)
loot=read(data/'loot_table/blocks/mini_rack.json')
loot['pools'][0]['entries'][0]['name']='nexus:resonant_shard'
save(data/'loot_table/blocks/resonant_crystal.json',loot)
save(data.parent/'mekanism/tags/block/cardboard_blacklist.json',dict(replace=False,values=['nexus:resonant_matrix']))
save(data.parent/'minecraft/tags/block/mineable/pickaxe.json',dict(replace=False,values=['nexus:resonant_crystal']))
save(data.parent/'c/tags/block/ores/resonant.json',dict(replace=False,values=['nexus:resonant_crystal']))
save(data/'worldgen/configured_feature/matrix.json',dict(type='minecraft:ore',config=dict(size=3,discard_chance_on_air_exposure=0.0,targets=[dict(target=dict(predicate_type='minecraft:block_match',block='minecraft:end_stone'),state={'Name':'nexus:resonant_matrix'})])))
save(data/'worldgen/placed_feature/matrix.json',dict(feature='nexus:matrix',placement=[dict(type='minecraft:rarity_filter',chance=12),dict(type='minecraft:in_square'),dict(type='minecraft:height_range',height=dict(type='minecraft:uniform',min_inclusive=dict(absolute=28),max_inclusive=dict(absolute=65))),dict(type='minecraft:biome')]))
save(data/'neoforge/biome_modifier/matrix.json',dict(type='neoforge:add_features',biomes=['minecraft:end_highlands','minecraft:end_midlands'],features='nexus:matrix',step='underground_ores'))
for key,part in [('quantum','etched_board'),('singular','resonant_chip'),('server_rack','etched_board'),('energy_card_3','etched_board'),('energy_card_4','resonant_chip')]:
 path=data/f'recipe/{key}.json'
 recipe=read(path)
 if not any(v.get('item')=='nexus:'+part for v in recipe['ingredients']):recipe['ingredients'].append(dict(item='nexus:'+part))
 save(path,recipe)
for p,v in lang.items():p.write_bytes((json.dumps(v,ensure_ascii=False,indent=2)+'\n').encode())
model('tower_base',[box('shell',0,0,0,16,2.4,16),box('steel',0,2.4,0,16,.4,16)])
model('tower_marker',[box('brass',0,0,0,16,.55,16)])
save(a/'blockstates/tower_casing.json',dict(multipart=[
 dict(apply=dict(model='nexus:block/tower_casing')),
 dict(when=dict(course='1'),apply=dict(model='nexus:block/tower_base')),
 dict(when=dict(course='3'),apply=dict(model='nexus:block/tower_cap')),
 dict(when=dict(course='0'),apply=dict(model='nexus:block/tower_marker'))]))

assert len(read(a/'models/block/tower_casing.json')['elements'])>40
assert read(a/'blockstates/drive.json')==read(a/'blockstates/storage_shelf.json')==read(a/'blockstates/compute_shelf.json')
for old in ('storage_rack','storage_shelf'):
 assert read(data/f'recipe/{old}.json')['result']['id']=='nexus:drive'

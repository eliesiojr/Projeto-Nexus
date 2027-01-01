"""Nexus geometry. Coordinates in sixteenths of a block, front faces north."""
import itertools, json, random
from pathlib import Path
from PIL import Image
A=Path(__file__).resolve().parents[1]/'src/main/resources/assets/nexus'
def save(path,data):
    (A/(path+'.json')).write_text(json.dumps(data,separators=(',',':'))+'\n',encoding='utf8')
colors=dict(black='14191f',rubber='222b33',shell='303c47',iron='455361',rim='647381',steel='93a1a6',paint='869598',
    copper='b07849',brass='c79f60',mint='79c8aa',blue='6b9dbb',purple='a08ebc',pcb='224444',screen='152c39',glass='506475')
rng=random.Random(34)
for mat,col in colors.items():
    image=Image.new('RGBA',(16,16))
    for i,j in itertools.product(range(16),repeat=2):
        noise=rng.choice([-4,-2,0,0,1,3])+(5 if j==0 else -6 if j==15 else 0)
        image.putpixel((i,j),tuple(int(col[c:c+2],16)+noise for c in (0,2,4))+(65 if mat=='glass' else 255,))
    image.save(A/f'textures/block/m_{mat}.png')
sides='west east down up north south'.split()
def box(lo,hi,m):
    assert all(-16<=x<y<=32 for x,y in zip(lo,hi)),(lo,hi)
    return {'from':lo,'to':hi,'faces':{s:{'texture':'#'+m,'uv':[0,0,16,16],**({'tintindex':0} if m=='paint' else {})} for s in sides}}
def model(name,parts,item=False):
    mats={p['faces']['up']['texture'][1:] for p in parts}
    obj={'parent':'minecraft:block/block','textures':{'particle':'nexus:block/m_shell',**{m:'nexus:block/m_'+m for m in sorted(mats)}},'elements':parts}
    if item:obj['display']={'gui':{'rotation':[30,225,0],'translation':[0,0,0],'scale':[.78]*3}}
    if 'glass' in mats:obj['render_type']='minecraft:translucent'
    save('models/block/'+name,obj)
def ref(key):return {'model':'nexus:block/'+key}
center=[8,8,8]
def bar(axis,start,end,w,h,m,off=0,lift=0):
    u,v=[(2,1),(0,2),(0,1)][axis]
    lo=center.copy(); hi=center.copy()
    lo[axis]=start;hi[axis]=end
    lo[u]+=off-w/2;hi[u]+=off+w/2
    lo[v]+=lift-h/2;hi[v]+=lift+h/2
    return box(lo,hi,m)
tiers='copper cat5 cat6 cat7 cat8 fiber advanced quantum'.split()
for i,tier in enumerate(tiers):
    key='cable_'+tier
    r=1.5+i*.25
    accent=['copper','steel','brass','mint','blue','blue','purple','brass'][i]
    def run(ax,a,b):
        # Stepped shoulders leave the cross section visibly chamfered.
        def rail(*args):return bar(ax,a,b,*args)
        if i<5:
            w=r*2-.5
            out=[rail(w,w-1,'rubber'),rail(w-1,w,'shell')]
            if i in (1,2,4):out.append(rail(.72,.22,'paint',0,w/2+.11))
            if i==2:out.extend(rail(.46,.25,'iron',s*.96,w/2+.125) for s in (-1,1))
            if i==4:out.extend(rail(.75,.35,'iron',s*1.02,w/2+.175) for s in (-1,1))
            for sign in [-1,1]:
                out.append(rail(.25,.55,accent,sign*(w/2+.125),0))
                if i>=3:out.append(rail(.6,.55,'iron',sign*(w/2-.3),w/2-.225))
            if i==3:out.append(rail(1,.35,'paint',0,w/2+.175))
            if i==4:out.append(rail(w-1,.5,'black',0,-w/2-.25))
            return out
        # Fiber bundles in open cable trays with parallel jackets.
        n=i-3
        out=[rail(2*r,1,'iron',0,-r+.5)]
        for sign in [-1,1]:
            out.append(rail(.5,r,'shell',sign*(r-.25),.06))
            out.append(rail(.55,.4,'rim',sign*(r-.25),r/2+.26))
        for k in range(n):
            pitch=(2*r-1)/n
            x=(k-(n-1)*.5)*pitch
            out.append(rail(pitch-.18,r+.1,'black',x,1.15-r/2))
            out.append(rail(pitch-.45,.48,'paint' if k%2==0 else accent,x,1.44))
        if i>=6:out.append(rail(2*r-1,.48,'shell',0,-r+1.24))
        if i==7:out.extend(rail(.5,.5,'brass',x,2) for x in (-2,2))
        return out
    # All standalone meshes use the block center. The renderer moves them to the selected face.
    radius=[1,1.125,1.25,1.375,1.5,1.625,1.8125,2][i]
    k=radius/r
    joint=radius+.31
    def shrink(geo,axis=None):
        for el in geo:
            for corner in ('from','to'):
                el[corner]=[round(8+(v-8)*k,5) if axis!=j else v for j,v in enumerate(el[corner])]
        return geo
    def piece(name,geo):model(key+'_'+name,geo)
    for axis in range(3):
        geo=shrink(run(axis,8-joint,8+joint),axis)
        geo+=[bar(axis,7.57,8.43,2*radius+.15,2*radius+.15,'iron'),
              bar(axis,7.83,8.17,2*radius+.25,2*radius+.25,'paint')]
        piece('xyz'[axis],geo)
    junction=[box([8-joint]*3,[8+joint]*3,'shell')]
    junction.extend([bar(1,8+joint,8.13+joint,2*joint-.25,2*joint-.25,'rim'),
                     bar(1,8.13+joint,8.19+joint,2*joint-.55,2*joint-.55,'rubber'),
                     bar(1,8.19+joint,8.25+joint,2*joint-1,.38,'paint')])
    piece('hub',junction)
    for j,side in enumerate(sides):
        ax=j//2
        sign=1 if j%2 else -1
        def bounds(a,b):
            return sorted((8+sign*a,8+sign*b))
        def collar(a,b,w,m):return bar(ax,*bounds(a,b),w,w,m)
        shoe=[collar(radius+.1,2.78,2*radius-.62,'black'),collar(2.78,3,2*radius+.9,'iron')]
        for x in (-radius,radius):
            for z in (-radius+.15,radius-.15):shoe.append(bar(ax,*bounds(2.64,2.78),.31,.31,'steel',x,z))
        piece('foot_'+side,shoe)
        piece('link_'+side,shrink(run(ax,*bounds(joint,5-joint)),ax))
        for length,suffix in [(8,''),(13,'_long')]:
            a,b=bounds(joint,length)
            piece(side+suffix,shrink(run(ax,a,b),ax))
            socket=[collar(length-.55,length-.012,2*radius+1.1,'iron'),
                    collar(length-.87,length-.55,2*radius+.92,'black'),
                    collar(length-1.22,length-.87,2*radius+.66,'paint'),
                    collar(length-1.75,length-1.22,2*radius+.34,'rubber')]
            socket+=shrink(run(ax,*bounds(joint,length-1.75)),ax)
            piece(side+suffix+'_plug',socket)
    save('blockstates/'+key,{'variants':{'':ref(key+'_hub')}})
    preview=shrink(run(0,0,16),0)
    for x in (1,13):
        preview.extend([bar(0,x,x+1.6,2*radius+.86,2*radius+.86,'iron'),bar(0,x+.55,x+1,2*radius+1,2*radius+1,'paint')])
    model(key,preview,True)
def b(x,y,z,X,Y,Z,m):parts.append(box([x,y,z],[X,Y,Z],m))
def frame(x,y,z,X,Y,Z,t,m):
    for a in (x,X-t):b(a,y,z,a+t,Y,Z,m)
    for a in (y,Y-t):b(x+t,a,z,X-t,a+t,Z,m)
def vents(x,y,z,n,w):
    b(x,y,z,x+w,y+n, z+.5,'black')
    for j in range(n):b(x+.2,y+j+.18,z-.28,x+w-.2,y+j+.52,z,'iron')
def foot():
    for x in (1,12):
        for z in (1,12):b(x,0,z,x+3,1,z+3,'black')
def cabinet(z):
    b(.5,1,z+1,15.5,15,15.5,'black')
    for x in (0,14.75):
        b(x,.5,z,x+1.25,15.5,16,'shell')
        for j in range(9):
            a=-.12 if x==0 else 16
            b(a,2+j*1.35,z+1,a+.12,2.4+j*1.35,15,'rim' if j==8 else 'iron')
    for y in (.2,14.65):b(1.25,y,z,14.75,y+1.15,16,'iron')
    b(1.6,15.8,z+1,14.4,16,15.5,'shell')
    for x in (3,9):
        for j in range(6):b(x,16,6+j,x+4,16.08,6.48+j,'black')
    foot()
def console(z,p):
    frame(1,2,z,15,15,z+1.3,.8,'iron')
    frame(1.8,2.8,z+.25,14.2,14.2,z+1.3,.6,'black')
    b(2.4,3.4,z+.65,13.6,13.6,z+1.35,'screen')
    for x in range(3):
        for y in range(3):
            X=3.25+2.8*x; Y=4.5+2.8*y
            b(X,Y,z+.53,X+2.15,Y+2.13,z+.65,'pcb' if not p else 'shell')
            if not p or x==1 or y==2:b(X+.46,Y+.46,z+.39,X+1.6,Y+1.6,z+.53,'mint' if not p else 'purple')
    for j in range(6):b(12,5+j,z+.5,13,5.37+j,z+.65,'blue' if j<4 else 'iron')
    b(2,1,z-.25,14,2,z+1.4,'shell')
    for j in range(9):b(3+j,1.25,z-.5,3.65+j,1.66,z-.25,'rim' if j!=8 else 'brass')
dirs=['north','east','south','west']
def rotations(name,extra=''):
    return {'facing='+s+extra:{**ref(name),'y':90*i} for i,s in enumerate(dirs)}
for key in 'generator controller drive provider fabricator terminal patterns terminal_face patterns_face external importer exporter mini_rack'.split():
    parts=[]
    states=rotations(key)
    if key=='drive':
        cabinet(1)
        for x in (1.65,8.23):
            for j in range(4):
                y=2.1+j*3
                b(x,y,1.15,x+6.1,y+2.6,2.4,'shell')
                frame(x,y,.77,x+6.1,y+2.6,1.15,.23,'rim')
                b(x+.45,y+.65,.42,x+4.82,y+1.92,1.15,'black')
                b(x+.76,y+1.45,.18,x+4.49,y+1.87,.42,'iron')
                b(x+5.1,y+.62,.68,x+5.59,y+1.33,1.15,'mint')
    elif key=='mini_rack':
        cabinet(1.5)
        # Recess the midplane to expose the physical trays.
        parts[0]=box([.5,1,9],[15.5,15,15.5],'black')
        for x in (1.35,13.95):
            b(x,1.35,2,x+.7,14.65,9,'rim')
            for j in range(6):b(x+.15,2+j*2.12,1.82,x+.55,2.48+j*2.12,2,'black')
        for y in (1.6,5.7,9.8,14):b(2.05,y,2.45,13.95,y+.4,9,'iron')
        base=parts[:]; states={}
        for filled,opened in itertools.product((False,True),repeat=2):
            parts=base[:]
            if filled:
                for y in (2.1,6.2,10.3):
                    for j in range(7):
                        x=2.55+j*1.58
                        b(x,y,2.6,x+1.21,y+3.3,8.8,'pcb')
                        b(x+.12,y+.36,2.3,x+1.09,y+2.93,2.6,'black')
                        b(x,y,2.12,x+.24,y+3.3,2.6,'steel')
                        b(x+.48,y+.1,2.23,x+1.08,y+.4,2.6,'mint' if j%3 else 'brass')
            name=key+('_full' if filled else '_empty')+('_open' if opened else '_closed')
            states.update(rotations(name,',open='+str(opened).lower()+',powered='+str(filled).lower()))
            model(name,parts)
            if filled and not opened:model(key,parts)
        parts=[]
        frame(.6,.5,.32,15.4,15.5,1.36,.81,'rubber')
        b(1.41,1.31,.88,14.59,14.69,1,'glass')
        b(1.41,7.79,.6,14.59,8.18,.88,'shell')
        b(1.05,6,.06,1.72,9.6,.32,'rim')
        model('door_closed',parts)
        for p in parts:
            x,y,z=p['from'];X,Y,Z=p['to']
            p['from']=[14+z,y,x-15.4];p['to']=[14+Z,Y,X-15.4]
        model('door_open',parts)
        pieces=[]
        for state,entry in states.items():pieces.append({'when':dict(t.split('=') for t in state.split(',')),'apply':entry})
        for opened in ('open','closed'):
            for i,s in enumerate(dirs):
                pieces.append({'when':{'facing':s,'open':str(opened=='open').lower()},'apply':{**ref('door_'+opened),'y':i*90}})
        save('blockstates/'+key,{'multipart':pieces})
        continue
    elif key=='fabricator':
        foot()
        b(.5,1,1,15.5,3,15,'iron')
        b(1,3,12,15,13,15,'shell')
        for x in (1,13):
            for z in (2,10):
                b(x,3,z,x+2,13,z+2,'rim')
                for y in (3,11):b(x-.25,y,z-.25,x+2.25,y+2,z+2.25,'rubber')
        b(.5,13,1,15.5,15.5,15,'iron')
        b(4,11,4,12,13,11,'black')
        b(6,9,6,10,11,9,'steel')
        b(5,8.45,5,11,9,10,'copper')
        b(3,3,2,13,3.5,12,'black')
        for x in (4,7,10):
            for z in (3,6,9):b(x,3.5,z,x+2.45,3.84,z+2.45,'rim')
        vents(3,13.3,.5,2,10)
    elif key=='generator':
        foot();b(1,1,1,15,4,15,'shell')
        b(2,4,8,14,14,15,'rubber')
        for x in (2,6.25,10.5):
            b(x,4,3,x+3.5,13,7,'iron')
            for y in range(5,12):b(x-.2,y,2.5,x+3.7,y+.62,7.5,'copper')
            b(x+.78,13,4,x+2.72,15,11,'rim')
        vents(3,1.4,.55,2,10)
    elif key=='controller':
        # Low, broad switch chassis, upper processor cartridge and two heat sinks.
        foot()
        b(.5,1,1,15.5,9,15,'shell')
        b(.25,1,1,.95,9,15,'rim');b(15.05,1,1,15.75,9,15,'rim')
        b(1,2,.75,15,8,1,'black')
        for x in (1.5,4.88,8.26,11.64):
            frame(x,3,.24,x+2.85,6.15,1,.36,'rim')
            for j in range(4):b(x+.59+j*.45,3.55,.5,x+.82+j*.45,4.39,.75,'brass')
            b(x,6.66,.62,x+1.4,7.15,.75,'mint')
        for x in (1,11):
            for j in range(5):b(x+j*.82,9,3,x+.44+j*.82,12.5,14,'iron')
        b(5.55,9.4,2,10.45,13.1,14,'rubber')
        frame(5.15,9,2,10.85,13.5,14,.43,'rim')
        b(5.5,13.5,3,10.5,13.9,13,'iron')
        for j in range(3):b(6,10+j,1.8,9.9,10.4+j,2,'blue' if j==0 else 'rim')
    elif key=='provider':
        cabinet(2)
        for j in range(9):
            x=1.85+j*1.39
            b(x,4,1,x+1.1,13,3,'iron')
            b(x+.2,5,.7,x+.9,12.2,1,'black')
            b(x+.3,4.4,.68,x+.8,4.84,1,'purple')
        vents(2,1.55,1.5,2,12)
    elif key.startswith(('terminal','patterns')):
        if key.endswith('_face'):
            b(2,2,14.92,14,14,16,'rubber')
            console(13.5,key.startswith('patterns'))
        else:
            b(1,0,7,15,1,15,'black');b(1,1,9,15,5,15,'shell');b(5,4,9,11,13,13,'iron')
            b(1,2,6,15,15,9,'rubber')
            console(4.65,key=='patterns')
    else:
        # Face peripherals share a flange. Only the importer has a wide intake.
        b(3,3,14.5,13,13,16,'rubber')
        frame(3,3,13.82,13,13,14.5,.65,'rim')
        if key=='importer':
            for j in range(4):
                r=2+j*.93
                frame(8-r,8-r,12.9-j,8+r,8+r,14-j,.59,'mint' if j==2 else 'iron')
            b(6,6,13.62,10,10,14.5,'black')
            for x in (6.8,7.85,8.9):b(x,6.53,13.31,x+.34,9.47,13.62,'steel')
        elif key=='exporter':
            for j in range(4):
                r=3.95-j*.74
                b(8-r,8-r,13-j*1.5,8+r,8+r,14.5-j*1.5,'brass' if j==1 else 'shell')
            frame(6.3,6.3,7.5,9.7,9.7,8.5,.48,'rim')
            b(6.78,6.78,8.43,9.22,9.22,8.5,'black')
            for x in (4.4,10.65):b(x,7,10.3,x+.95,9,13,'copper')
        else:
            b(3.65,4,12.5,12.35,12,14.5,'shell')
            for x in (4.19,8.61):
                frame(x,4.5,10,x+3.2,11.5,12.5,.55,'steel')
                b(x+.55,5.05,11.3,x+2.65,10.95,12.5,'pcb')
                for j in range(3):b(x+.82,6+1.3*j,10.6,x+2.38,6.6+1.3*j,11.3,'brass')
            b(7.56,5.6,11.6,8.44,10.4,12.5,'blue')
        states['facing=up']={**ref(key),'x':270}
        states['facing=down']={**ref(key),'x':90}
    if key.startswith('patterns'):
        z=13.5 if key.endswith('_face') else 4.65
        for x in (1.4,13.5):b(x,3,z-.45,x+1.1,14,z,'purple')
        b(4,14.5,z-.35,12,15.8,z,'rubber')
        b(5,15,z-.51,11,15.42,z-.35,'steel')
    model(key,parts)
    if not key.endswith('_face'):save('blockstates/'+key,{'variants':states})
# Inventory components. Family silhouettes and physical notch counts also work without color.
tiers='1k 4k 16k 64k 256k 1m 4m 16m 64m 256m'.split()
def item(name):
    mats={p['faces']['up']['texture'][1:] for p in parts}
    obj={'parent':'minecraft:block/block','textures':{'particle':'nexus:block/m_shell',**{m:'nexus:block/m_'+m for m in sorted(mats)}},
         'elements':parts,'display':{'gui':{'rotation':[17,208,0],'translation':[0,0,0],'scale':[.9]*3}}}
    save('models/item/'+name,obj)
def pins(n,x,y,z):
    for j in range(n):b(x+j*1.35,y,z,x+.82+j*1.35,y+2,z+.72,'brass')
def pads(x,y,n,m='black'):
    for j in range(n):
        b(x+j*2.25,y,6,x+1.68+j*2.25,y+3.2,7,m)
        b(x+.18+j*2.25,y+2.44,5.85,x+1.5+j*2.25,y+2.75,6,'rim')
for key in 'case blank_pattern compute_basic logic calculation engineering alloy photonic crystal ceramic quantum singular'.split()+[k+t for k in ('ssd_','core_') for t in tiers]:
    parts=[]
    if key.startswith(('ssd_','core_')):
        i=tiers.index(key.split('_')[1])
        col='copper steel brass mint blue purple copper mint purple brass'.split()[i]
        if key.startswith('ssd'):
            b(1,3,6,15,13,10,'rubber')
            b(1,3,5.45,15,5,6,'iron')
            b(1,11,5.45,15,13,6,'rim')
            b(1,5,5.7,15,11,6,'shell')
            b(2,5.5,5.2,5,10.5,5.7,col)
            for j in range(i//3+1):b(6+j*2,6,5,7.44+j*2,10,5.7,'black')
            for j in range(i%3+1):b(2+j*2.5,11.5,5,3.9+j*2.5,12.52,5.45,col)
            b(12.5,3.52,5,14,4.48,5.45,'mint')
            pins(8,2.9,1.3,7)
        else:
            b(3,2,7,13,14,8.5,'pcb')
            b(3,12.5,6.62,13,14,7,col);pins(7,3.5,.55,7)
            for j in range(i//3+1):
                y=3+j*2.35
                b(4,y,5.9,12,y+1.87,7,'rubber')
                b(4.12,y+.15,5.75,4.55,y+1.63,5.9,'rim')
            for j in range(i%3+1):b(4+j*3,12.75,6.27,5.45+j*3,13.66,6.62,'black')
    elif key=='case':
        frame(1,3,5.5,15,13,10,1.42,'iron')
        for y in (5,10):b(2.42,y,7,13.58,y+1,9,'rubber')
    elif key=='blank_pattern':
        b(3,1,7,13,15,8.25,'steel');frame(4,5,6.65,12,13,7,.65,'rim')
        b(4,2,6.45,12,4,7,'shell');pins(4,5.5,2,5.98)
    elif key=='compute_basic':
        b(.5,3,7,15.5,13,12,'shell')
        for y in (3,11.9):b(.5,y,4,15.5,y+1.1,7,'rim')
        for x in (1.2,8.5):
            frame(x,4.6,4,x+6.25,11,7,.74,'black')
            for y in range(5,11):b(x+.74,y,4.8,x+5.51,y+.47,6,'iron')
            b(x+2,6.6,4,x+4.25,8.8,4.8,'copper')
    elif key in ('logic','calculation','engineering'):
        b(2,2,7,14,14,9,'pcb')
        for t in (1,13):
            pins(7,3.4,t,7.5)
            for j in range(7):b(t,3.4+j*1.35,7.5,t+2,4.22+j*1.35,8.22,'brass')
        if key=='logic':
            b(4,4,5,12,12,7,'rubber');b(5,5,4.5,11,11,5,'mint')
        elif key=='calculation':
            for x in (3.5,8.5):
                for y in (3.5,8.5):b(x,y,5,x+4,y+4,7,'blue')
        else:
            for j in range(4):b(3.5+j*2.5,3,4.8,5+j*2.5,13,7,'copper')
    elif key=='alloy':
        for x,y in [(1,3),(8.5,3),(4.75,8)]:
            b(x,y,5,x+6.5,y+3.6,11,'copper');b(x+.55,y+3.6,5.5,x+5.95,y+4.6,10.5,'brass')
    elif key=='ceramic':
        for j in range(3):
            b(1+j,3+j*3,6-j,13+j,5+j*3,12-j,'steel')
            b(1+j,3+j*3,5.85-j,4+j,4+j*3,6-j,'rim')
    elif key=='crystal':
        for j,w in enumerate([1,2,3,4,4,3,2,1]):
            b(8-w,j*2,8-w*.7,8+w,j*2+2,8+w*.7,'blue')
            b(8-w,j*2,7.68-w*.7,9-w,j*2+2,8-w*.7,'mint')
    elif key=='photonic':
        b(1,3,7,15,13,8,'pcb');pads(2,8,5);pins(8,2.8,1.3,7)
        for y in (4,6):b(2,y,6,14,y+.84,7,'mint')
    elif key=='quantum':
        frame(1,1,6,15,15,10,1.6,'purple');frame(4,4,4,12,12,12,1.25,'iron')
        b(6,6,3,10,10,13,'blue')
        for x in (3,11):b(x,7.4,7,x+2,8.6,9,'steel')
    else:
        b(3,3,3,13,13,13,'black')
        for x in (1,12):
            for y in (1,12):b(x,y,1,x+3,y+3,15,'brass')
        frame(4,4,2,12,12,3,1.25,'purple')
        b(6,6,1.75,10,10,3,'rubber')
    item(key)
parts=[]
b(2,1,6,14,15,10,'shell');b(3,1.5,6.5,14.5,14.5,9.5,'steel')
b(2,1,5,14,15,6.5,'pcb');b(1.75,1,4.75,4,15,10,'rubber')
for y in (2,12):b(1.68,y,4.5,4.15,y+1,10.1,'brass')
for x in (5.8,11):b(x,5,4.55,x+1.35,11,5,'mint')
for j in range(4):b(7+j,9-j,4.55,8+j,10.35-j,5,'mint')
b(10,.3,6,12,2,7,'brass')
item('manual')

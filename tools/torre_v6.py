from pathlib import Path
import numpy as np, math
from PIL import Image,ImageDraw
from visual_fonts import bold_font
dest=Path(__file__).resolve().parents[1]/'docs/visual/torre-v'
colors=['#141d26','#2e3e4b','#586d7b','#90a2ab','#bcc9ca','#41c6bc','#bc8048','#0b121a','#459ee9','#e9b649','#b486d7']
def model(W,D,H,strong=False,native_ports=False):
 faces=[]
 def box(x,y,z,w,h,d,c,rot=0,angle=0):
  a,b=math.cos(rot),math.sin(rot);u,v=math.cos(angle),math.sin(angle)
  p=np.array([[i*w,j*h,k*d] for k in (-.5,.5) for j in (-.5,.5) for i in (-.5,.5)])@np.array([[a*u,b,a*v],[-b*u,a,-b*v],[-v,0,u]])+[x,y,z]
  for f in [[0,2,3,1],[4,5,7,6],[0,4,6,2],[1,3,7,5],[2,6,7,3],[0,1,5,4]]:faces.append((p[f],c))
 bottom=.21*W;top=W/2-.1;low=max(.84,.24*H);high=H-.32
 slope=math.atan((top-bottom)/(high-low));length=math.hypot(top-bottom,high-low)
 for sign in (-1,1):
  bays=math.ceil(D/3) if strong else D
  if strong:
   # Lower skid and continuous saddle. Paired gussets at each panel boundary.
   box(sign*(W/2-.14),.18,0,.28,.29,D,1)
   box(sign*(W/2-.14),.33,0,.292,.065,D,3)
   box(sign*bottom,low-.075,0,.48,.24,D,1)
   box(sign*(bottom+.24),low-.075,0,.05,.14,D,3)
   for i in range(bays+1):
    z=((-4.31,-1.75,.66,4.31) if D==9 else (-2.31,-.48,2.31) if D==5 else (-.84,.84))[i]
    if sign==1:box(0,.18,z,W-.18,.27,.36,2)
    box(sign*(W/2-.23),.05,z,.46,.1,.54,0)
    box(sign*(W/2-.14),.4,z,.12,.09,.12,0)
    foot=top-.16; neck=bottom+.11
    rise=low-.42
    for j in range(16):
     outer=foot-(foot-neck)*(j+.5)/16
     box(sign*(outer+.68)/2,.31+rise*(j+.5)/16,z,outer-.68,rise/16+.002,.23,2)
    box(sign*(foot+neck)/2,.31+rise/2,z,.16,math.hypot(foot-neck,rise),.32,3,sign*math.atan((foot-neck)/rise))
    box(sign*.74,.31+rise/2,z,.2,rise,.32,3)
    box(sign*(foot+.52)/2,.34,z,foot-.48,.13,.38,3)
    box(sign*bottom,low-.18,z,.46,.14,.36,3)
  else:
   box(sign*top,.075,0,.19,.15,D,2)
   for i in range(D+1):
    z=(D-.2)*(i/D-.5)
    box(0,.12,z,2*top,.14,.14,2)
    box(sign*bottom,low/2,z,.17,low,.16,3)
    box(sign*top,.19,z,.12,.05,.12,0)
  def panel(t,r,z,w,h,d,c):
   box(sign*(bottom+t*(top-bottom)+r*math.cos(slope)),low+t*(high-low)-r*math.sin(slope),z,w,h,d,c,-sign*slope)
  panel(.5,0,0,.18,length,D-.15,0)
  n=int(length*9)
  for i in range(n):panel((i+.5)/n,.102,0,.04,.047,D-.16,2 if i%4 else 3)
  for i in range(bays+1):
   z=(D-.22)*(i/bays-.5)
   panel(.5,.132,z,.085,length,.22 if strong else .105,3)
   for t in (.06,.94):panel(t,.18,z,.035,.08,.08,0)
  if strong:
   for i in range(bays):
    z=D*((i+.5)/bays-.5)
    panel(.5,.16,z,.09,.16,D/bays-.2,1)
    panel(.5,.21,z,.03,.065,D/bays-.2,3)
  for t in (0,1):panel(t,.11,0,.14,.125,D,4)
  for z in (-D/2+.05,D/2-.05):
   panel(.5,-.04,z,.26,length,.13,4)
   for j in range(20):
    x=bottom+(top-bottom)*j/20
    box(sign*x/2,low+(high-low)*(j+.5)/20,z,x,(high-low)/20+.001,.07,2)
   box(0,low/2,z+.02,2*bottom-.2,low-.24,.08,1)
 box(0,high+.02,0,W,.16,D,3)
 box(0,high+.108,0,W-.09,.025,D-.08,1)
 for x in [-W/2+.06,W/2-.06,0]:box(x,high+.14,0,.09,.07,D,4)
 count=max(2,round(D/(W*.43)));r=min(W*.22,D/count*.45)
 for s in (-1,1):
  for j in range(count):
   x=s*W*.25;z=D*((j+.5)/count-.5)
   for i in range(12):
    a=i*math.pi/6
    box(x+math.cos(a)*r,H-.095,z+math.sin(a)*r,r*.12,.19,r*.54,0,0,a)
    if i%2==0:box(x+math.cos(a)*r*.49,H-.09,z+math.sin(a)*r*.49,r*.8,.08,r*.32,2,0,a+.32)
   box(x,H-.08,z,r*.43,.14,r*.43,3)
   for i in range(-2,3):box(x+i*.29*r,H-.012,z,.025,.024,r*1.54,7)
 z=-D/2
 # Sheet-metal joints and folded lips on both ends
 for side in (-1,1):
  face=side*D/2
  count=max(2,round(high-low))
  for n in range(count+1):
   y=low+.065+(high-low-.13)*n/count
   half=bottom+(top-bottom)*(y-low)/(high-low)-.11
   box(0,y,face+side*.003,2*half,.042,.042,1)
   box(0,y+.028,face+side*.014,2*half,.018,.032,3)
   for x in (-half+.105,half-.105):
    box(x,y+.087,face+side*.014,.065,.065,.048,1)
    box(x,y+.087,face+side*.043,.039,.039,.022,4)
  # Fold along each angled edge
  for sign in (-1,1):
   box(sign*((top+bottom)/2-.095),(low+high)/2,face+side*.024,.06,length-.09,.065,3,-sign*slope)
 if H>=4:
  for n in range(4):box(0,high-.26-n*.105,D/2+.018,W*.32,.055,.046,1)
 if H>4:
  for j in range(5):box(0,high-.35-.11*j,z-.02,W*.38,.07,.05,0)
 t=min(1.92,H-.7)
 scale=.71 if H==2 else 1
 box(0,t,z-.06,1.06*scale,.86*scale,.16,0)
 box(0,t+.05*scale,z-.15,.88*scale,.55*scale,.04,1)
 for i,c in enumerate([8,5,10]):
  box((i-1)*.23*scale*(-1 if native_ports else 1),t+.05*scale,z-.18,.14*scale,.35*scale,.03,c)
 box(0,t-.29*scale,z-.15,.64*scale,.065*scale,.04,9)
 if H>2:
  for side in (-1,1):
   box(side*.66,t,z-.1,.09,.87,.12,1)
   box(side*.66,t,z-.17,.04,.64,.05,6)
 # Backplane with four grid-aligned connections
 rear=D/2
 box(0,1 if W==3 else .73,rear-.16,W-.04,1.91 if W==3 else 1.32,.42,1)
 slots={3:[(1,1.5),(1,.5),(-1,1.5),(-1,.5)],4:[(1.5,.5),(.5,.5),(-.5,.5),(-1.5,.5)],5:[(2,.5),(1,.5),(-1,.5),(-2,.5)]}[W]
 box(0,low-.035,0,2*bottom,.14,D-.34,1)
 box(0,low-.11,rear-(.9 if W==3 else 1.45),2*bottom+.12,.15,.68 if W==3 else 1.42,2)
 if native_ports:
  # Four internal lines terminate in three physical rear sockets. The socket
  # blocks themselves are rendered by their own models in the game.
  for x,c in [(-W/2+.5,5),((W-1)//2+.5-W/2-.12,8),((W-1)//2+.5-W/2+.12,6),(W/2-.5,9)]:
   target=max(-bottom+.14,min(bottom-.14,x))
   h=min(.55,low-.35);a=rear-.9
   box(x,h,(a+rear-.24)/2,.12,.12,rear-.24-a,3)
   box((x+target)/2,h,a,max(.12,abs(x-target)),.12,.12,3)
   box(target,(low-.13+h)/2,a,.12,low-.13-h,.12,3)
   for xx in (x,target):box(xx,h,a,.18,.18,.18,c)
   box(target,low-.17,a,.22,.09,.22,0)
 else:
  for i,((x,y),c) in enumerate(zip(slots,[8,10,9,5])):
   box(x,y,rear+.071,.89,.88,.05,2)
   box(x,y,rear+.098,.68,.66,.06,0)
   box(x,y,rear+.138,.54,.52,.045,c)
   box(x,y,rear+.17,.36,.34,.04,7)
   for side in (-1,1):box(x+side*.055,y+.365,rear+.111,.11,.065,.035,c)
   box(x,y+(.31 if i==3 else .42),rear+.111,.08,.06,.035,c)
   # Compact top ports descend inside the rear housing.
   side=1 if x>0 else -1
   u=side*bottom*(.77 if i in [0,3] else .29)
   a=rear-({3:.75,4:1.1,5:1.21}[W] if i in [0,3] else {3:1.08,4:1.77,5:1.93}[W])
   h={3:.405,4:.49,5:.85}[W]
   w={3:.10,4:.145,5:.21}[W]
   v=side*(.54 if i in [0,3] else .21) if W==3 else x
   if W==3:box(v,h,rear-.36,w+.06,w+.06,.1,c)
   box(v,h,(rear-.36+a)/2,w,w,rear-.36-a,3 if i!=2 else 1)
   box((v+u)/2,h,a,max(w,abs(v-u)),w,w,3)
   box(u,(low-.16+h)/2,a,w,low-.16-h,w,3)
   for xx in (v,u):box(xx,h,a,w*1.28,w*1.28,w*1.28,1)
   box(v,h,a+.17,w*1.1,w*1.1,.08,c)
   box(u,low-.21,a,w*1.27,.075,w*1.27,c)
   box(u,low-.15,a,w*1.65,.09,w*1.65,0)
  # Service rail and fasteners for rear sockets
  for x,y in slots:
   for side in (-1,1):
    for v in (-1,1):box(x+side*.385,y+v*.38,rear+.11,.053,.053,.039,4)
 if W!=4:
  height=1.82 if W==3 else 1.17
  yy=1 if W==3 else .73
  box(0,yy,rear+.063,.82,height,.05,2)
  for dy in (-height*.46,0,height*.46):
   box(0,yy+dy,rear+.09,.81,.035,.028,1)
   box(0,yy+dy+.024,rear+.095,.81,.014,.022,3)
   for x in (-.33,.33):box(x,yy+dy+.055,rear+.106,.045,.045,.025,4)
 for side in (-1,1):
  for n in range(bays):
   zz=D*((n+.5)/bays-.5)
   box(side*W/2,.23,zz,.018,.026,D/bays-.16,3)
   for dz in (-.38,.38):box(side*(W/2+.013),.15,zz+dz*D/bays,.034,.06,.06,3)
 # Raised Nexus wordmark facing the controller side
 glyphs=[[17,25,25,21,19,19,17],[31,16,16,30,16,16,31],[17,17,10,4,10,17,17],[17,17,17,17,17,17,14],[15,16,16,14,1,1,30]]
 ly={2:.57,4:2.98,8:5.55}[H]
 kfac=W/5
 box(0,ly,z-.033,3.08*kfac,.94*kfac,.09,0)
 for i,rows in enumerate(glyphs):
  for j,bits in enumerate(rows):
   for k in range(5):
    if bits & (16>>k):box((6*i+k-14)*.092*kfac*(-1 if native_ports else 1),ly+(3-j)*.092*kfac,z-.093,.092*kfac,.092*kfac,.042,5 if i==2 else 4)
 return faces
def render(faces,name,width,height,eye):
 obj=['mtllib torre.mtl'];buf=np.full((height,width,3),[227,234,236],dtype=np.uint8);depth=np.full((height,width),-1e5)
 eye=np.array(eye,dtype=float);eye/=np.linalg.norm(eye)
 right=np.cross(eye,[0,1,0]);right/=np.linalg.norm(right)
 mat=np.stack([right,np.cross(eye,right),eye],1)
 allp=np.vstack([p for p,c in faces])@mat
 scale=min((width-40)/np.ptp(allp[:,0]),(height-48)/np.ptp(allp[:,1]))
 shift=np.array([width/2,height/2,0])-(allp.min(0)+allp.max(0))*scale/2
 for p,c in faces:
  for v in p:obj.append('v %.5f %.5f %.5f'%tuple(v))
  obj.extend(['usemtl m%d'%c,'f -4 -3 -2 -1'])
  normal=np.cross(p[1]-p[0],p[3]-p[0]);normal/=np.linalg.norm(normal)
  if normal@eye<=.0001:continue
  q=p@mat*scale+shift
  x,y=q.min(0)[:2].astype(int);X,Y=q.max(0)[:2].astype(int)+1
  yy,xx=np.mgrid[y:Y,x:X];a,b=q[1]-q[0],q[3]-q[0]
  u,v=np.linalg.inv(np.stack([a[:2],b[:2]],1))@np.array([xx.ravel()-q[0,0],yy.ravel()-q[0,1]])
  d=(q[0,2]+a[2]*u+b[2]*v).reshape(xx.shape);old=depth[y:Y,x:X]
  mask=((u>=0)&(u<=1)&(v>=0)&(v<=1)).reshape(xx.shape)&(d>old)
  old[mask]=d[mask];buf[y:Y,x:X][mask]=np.clip(np.array(list(bytes.fromhex(colors[c][1:])))*(.83+normal@[-.12,.33,-.18]),0,255)
 if name: (dest/(name+'.obj')).write_text('\n'.join(obj))
 return Image.fromarray(buf)
if __name__ == '__main__':
 dest=dest/'rev6'
 dest.mkdir(exist_ok=True)
 (dest/'torre.mtl').write_text(''.join('newmtl m%d\nKd %.3f %.3f %.3f\n'%((i,)+tuple(v/255 for v in bytes.fromhex(c[1:]))) for i,c in enumerate(colors)))


 for rear in (False,True):
  im=Image.new('RGB',(1650,810),'#e3eaec')
  draw=ImageDraw.Draw(im)
  def label(x,y,t,sz):draw.text((x,y),t,font=bold_font(sz),fill='#213749')
  label(42,25,'NEXUS   /   PG25      •      '+('CONEXÕES TRASEIRAS' if rear else 'TERMINAL FRONTAL'),30)
  for i,dims in enumerate([(3,2,2),(4,5,4),(5,9,8)]):
   f=model(*dims,True)
   name='x'.join(map(str,dims))
   view=render(f,None if rear else name,1100,1220,[-.4,.28,1] if rear else [.5,.33,-1])
   im.paste(view.resize((550,610),Image.Resampling.LANCZOS),(i*550,84))
   label(i*550+55,710,' × '.join(map(str,dims))+'   blocos',24)
   label(i*550+55,749,('2 colunas de 2 portas' if i==0 else '4 portas em linha') if rear else ('Tela a 1,30 blocos' if i==0 else 'Tela a 1,92 bloco'),20)
  im.save(dest/('portas.png' if rear else 'torres.png'))

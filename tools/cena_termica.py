from pathlib import Path
import json
here=Path(__file__).resolve().parent
v=(here/'torre_v6.py').read_text(encoding='utf8')
exec(v[:v.index('dest=dest/')])
source=v
src=(here/'gabinete_conceito.py').read_text(encoding='utf8')
exec(src[src.index('exec('):src.index('im=Image.new')])
dest=dest/'cena'
dest.mkdir(exist_ok=True)
exec(v[v.index(' def box'):v.index(' bottom=')].replace('\n ','\n').lstrip())
colors.extend(['#647581','#70818c','#556773','#374956','#96aab3'])
def put(m,x,y,z):
 for q,c in m:faces.append((q+[x,y,z],c))
def machine(n,x,y,z):
 m=json.loads((here.parent/'src/main/resources/assets/nexus/models/block'/(n+'.json')).read_text())
 for e in m['elements']:
  a=np.array(e['from'])/16;b=np.array(e['to'])/16
  c=dict(black=7,brass=9,copper=6,mint=5,rim=2,rotor=0,rubber=0,screen=5,shell=1,steel=3,iron=4)[next(iter(e['faces'].values()))['texture'][1:]]
  box(*((a+b)/2+[x-.5,y,z-.5]),*(b-a),c)
def run(x,y,z,X,Y,Z,c,w=.117):
 a=np.array([x,y,z]);b=np.array([X,Y,Z]);axis=np.argmax(abs(b-a))
 sizes=np.full(3,w);sizes[axis]+=abs(b-a)[axis]
 box(*((a+b)/2),*sizes,c)
 for t in [a,b]:
  box(*t,w*1.33,w*1.33,w*1.33,0)
 if sizes[axis]>.75:
  for frac in (.18,.82):
   dim=np.full(3,w*1.21);dim[axis]=.074
   box(*(a+(b-a)*frac),*dim,3)
def scene(close):
 global faces
 faces=[]
 put([(q*[-1,1,-1],c) for q,c in model(4,5,4,True)],0,0,2.5)
 machine('cooling_plant',4.5,1,.5)
 for x in [3.5,4.5,5.5]:
  machine('pump' if x==4.5 else 'radiator',x,0,.5)
  if x!=4.5:machine('radiator',x,1,.5)
 for x in [3.5,5.5]:machine('radiator',x,2,.5)
 machine('pump',4.5,2,.5)
 for x,c in [(-1.5,8),(-.5,10),(.5,9),(1.5,5)]:
  run(x,.5,-.16,x,.5,-.65,c,.15)
  if x<1:run(x,.5,-.65,x,.02,-.65,c,.15)
  else:
   run(x,.5,-.65,2.55,.5,-.65,c,.15)
   run(2.55,.5,-.65,2.55,1.5,-.65,c,.15)
   run(2.55,1.5,-.65,2.55,1.5,.5,c,.15)
   run(2.55,1.5,.5,2.55,1.5,1.5,c,.15)
   run(2.55,1.5,1.5,4.5,1.5,1.5,c,.15)
   run(4.5,1.5,1.5,4.5,1.5,.95,c,.15)
 box(4.5,1.50,-.063,.36,.44,.079,0)
 for dy,col in [(.095,8),(-.095,6)]:box(4.5,1.5+dy,-.11,.20,.17,.04,col)
 for x in [8,11,14,17]:
  put(rack(3,False),x,0,.5)
 for a,b in [(4.5,7.5),(8.5,10.5),(11.5,13.5),(14.5,16.5)]:
  if close and a>9:continue
  for y,c in [(1.595,8),(1.405,6)]:
   for t in [a,b]:run(t,y,-.125 if t==4.5 else -.04,t,y,-.64,c)
   run(a,y,-.64,b,y,-.64,c)
  box((a+b)/2,1.5,-.64,.11,.39,.19,1)
  box((a+b)/2,1.5,-.74,.065,.07,.02,3)
 for x in range(-3,20):
  for z in range(-2,6):
   box(x+.5,-.08,z+.5,.99,.16,.99,11+(x*3+z)%2)
   box(x+.5,-.006,z+.5,1,.001,1,14)
   if z==0 and x>=3:box(x+.5,.001,z+.5,1,.002,.99,13)
 for x in range(-3,20):
  for y in range(5):
   box(x+.5,y+.5,5.4,.995,.995,.3,14 if y!=3 else 15)
 if close:
  # Frame the central thermal station and the first two racks
  faces=[(q,c) for q,c in faces if q[:,0].min()>2.87 and q[:,0].max()<12.03 and q[:,2].max()<2.2 and q[:,2].min()>-1.01]
 view=render(faces,None,3200,1480 if close else 1150,[.32,.39,-1] if close else [.21,.38,-1])
 view=view.resize((1600,740 if close else 575),Image.Resampling.LANCZOS)
 img=Image.new('RGB',(1600,view.height+112),'#e3eaec');img.paste(view,(0,59))
 d=ImageDraw.Draw(img)
 def txt(x,y,t,n=21,col='#253949'):d.text((x,y),t,font=ImageFont.truetype('C:/Windows/Fonts/segoeuib.ttf',n),fill=col,anchor='mm')
 txt(800,32,'NEXUS    /    '+('CENTRAL TÉRMICA E CONEXÕES TRASEIRAS' if close else 'TORRE PG25     •     CENTRAL TÉRMICA     •     QUATRO GABINETES'),26)
 txt(435,img.height-29,'Central térmica' if close else 'Reposição de PG25',21,'#087963');txt(810,img.height-29,'Ida do fluido frio  →',21,'#156f9e');txt(1190,img.height-29,'←  Retorno aquecido',21,'#b85627')
 img.save(dest/('detalhe.png' if close else 'conjunto.png'))
scene(False)
scene(True)
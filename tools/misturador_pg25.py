from pathlib import Path
source=Path(__file__).with_name('torre_v6.py').read_text(encoding='utf8')
exec(source[:source.index(' bottom=')].replace('def model(W,D,H,strong=False,native_ports=False):','def mixer():')+"""
 box(0,.13,0,2.96,.17,1.92,1)
 for s in [-1,1]:
  for z in [-.83,.83]:
   box(1.31*s,.07,z,.3,.14,.27,0)
   box(1.4*s,.9,z,.11,1.58,.11,3)
  box(1.4*s,1.69,0,.13,.12,1.83,2)
  box(0,1.69,s*.83,2.9,.12,.13,2)
 def drum(x,z,y,r,h,c):
  for i in range(3):box(x,y,z,r*1.98,h,r*.54,c,0,i*math.pi/3)
  for i in range(3):box(x,y,z,r*.54,h,r*1.98,c,0,i*math.pi/3)
 for x,c in [(-1,8),(0,5),(1,10)]:
  r=.32 if x else .49
  z=-.24 if x else 0
  drum(x,z,.86,r,1.12,1)
  for y in [.31,.44,1.32,1.46]:
   drum(x,z,y,r+.035,.085,3 if y in [.31,1.46] else 0)
  for y in [.5,1.26]:drum(x,z,y,r+.015,.04,c)
  box(x,.875,z-r,.31,.72,.08,0)
  for i in range(7):
   box(x,.585+i*.096,z-r-.044,.23,.074,.023,c if i<(5 if x else 4) else 2)
  for dx in [-.12,.12]:box(x+dx,1.46,z-r,.046,.06,.06,0)
  box(x,.5,.78,.12,.12,.4,c)
  for a,b,mat in [(.38,.874,0),(.3,.92,c),(.2,.954,7)]:box(x,.5,b,a,a,.064,mat)
  if x:
   box(x,1.61,z,.14,.28,.14,3)
   box(x*.73,1.75,z,.66,.14,.14,3)
   box(x*.43,1.61,z,.14,.35,.14,3)
   for k in [.94,.56]:box(x*k,1.75,z,.09,.18,.18,c)
   box(x,.48,.23,.15,.15,.9,2)
  else:
   drum(0,0,1.64,.21,.36,0)
   drum(0,0,1.86,.305,.16,2)
   for i in range(7):box(0,1.955,(i-3)*.068,.4,.04,.037,0)
 box(0,1.5,.55,.13,.13,.80,1)
 box(0,.5,.65,.16,.16,.50,2)
 box(0,1.42,-.60,.18,.13,.42,1)
 for a,b,mat in [(.38,.874,0),(.3,.92,9),(.2,.954,7)]:box(0,1.5,b,a,a,.064,mat)
 box(0,1.42,-.81,.73,.5,.2,0)
 box(0,1.44,-.916,.61,.35,.024,1)
 for x,c in [(-.18,8),(0,5),(.18,10)]:box(x,1.46,-.937,.1,.18,.02,c)
 box(0,1.29,-.938,.46,.035,.019,9)
 for i in range(10):box(0,.215,-.72+i*.15,1.37,.025,.054,2)
 return faces
"""+source[source.index('def render'):source.index("if __name__")])
dest=dest/'rev8'
dest.mkdir(exist_ok=True)
(dest/'torre.mtl').write_text(''.join('newmtl m%d\nKd %.3f %.3f %.3f\n'%((i,)+tuple(v/255 for v in bytes.fromhex(c[1:]))) for i,c in enumerate(colors)))
im=Image.new('RGB',(1540,740),'#e3eaec')
d=ImageDraw.Draw(im)
def label(x,y,s,n=21):d.text((x,y),s,font=bold_font(n),fill='#253949',anchor='mm')
label(770,42,'NEXUS    /    MISTURADOR DE PG25      •      3 × 2 × 2',30)
for i in range(2):
 v=render(mixer(),None if i else 'misturador',1480,1060,[.42,.38,1 if i else -1])
 im.paste(v.resize((740,530),Image.Resampling.LANCZOS),(15+i*770,88))
 label(385+i*770,652,'Frente    /    Reservatórios e agitador' if not i else 'Traseira    /    Conexões',24)
 label(385+i*770,694,'Água tratada    →    PG25 morno    ←    Concentrado' if not i else 'Roxo e azul entram    •    Verde sai    •    Amarelo recebe FE',18)
im.save(dest/'misturador.png')

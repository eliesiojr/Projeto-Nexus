from pathlib import Path
source=Path(__file__).with_name('torre_v6.py').read_text(encoding='utf8')
exec(source[:source.index(' bottom=')].replace('def model(W,D,H,strong=False):','def rack(h,front):')+"""
 colors[8]='#308bc2';colors[6]='#d37e40'
 box(0,h/2,.05,1.94,h-.02,.86,1)
 for x in [-.97,.97]:
  box(x,h/2,0,.06,h,1,0)
  for j in range(5*h):box(x,h/2+(j-2.5*h)*.19+.095,0,.075,.055,.82,2)
 for y in [.035,h-.035]:box(0,y,-.45,1.91,.07,.12,2)
 def socket(x,y,c):
  for w,z,m in [(.28,-.475,0),(.232,-.507,c),(.18,-.53,7)]:box(x,y,z,w,w,.044,m)
  for i in range(4):box(x-.066+i*.044,y-.064,-.554,.018,.036,.008,9)
 if front:
  for i in range(2):
   x=i-.5
   for j in range(h):
    y=h-j-.5
    box(x,y,-.425,.925,.93,.09,0)
    for k in range(4):
     v=y+.315-k*.21
     if j==0 and i==0:
      box(x,v,-.488,.81,.167,.043,2)
      for a in range(18):box(x-.34+a*.04,v,-.514,.018,.13,.02,6 if k==0 else 1)
     elif j==0 or (j==1 and i==0 and h==3):
      box(x,v,-.476,.81,.154,.035,1)
      for a in range(6):box(x-.31+a*.12,v,-.51,.086,.105,.035,3 if j else 5)
     else:
      for a in [-.213,.213]:
       box(x+a,v,-.48,.405,.167,.055,2)
       box(x+a,v,-.51,.31,.105,.025,7)
       box(x+a-.11,v,-.528,.035,.025,.012,5)
  box(.9,h/2,-.54,.045,.45,.07,3)
 else:
  box(0,h-.5,-.395,1.86,.73,.1,2)
  for x in [-.5,.5]:
   socket(x,h-.5,5)
   for j in range(8):box(x+.23*(1 if x<0 else -1),h-.64+.04*j,-.46,.074,.017,.03,0)
   for size,col,y in [(.35,7,h),(.27,5,h+.02),(.20,7,h+.035)]:box(x,y,0,size,.023,size,col)
   y=h-1.5
   box(x,y,-.46,.272,.43,.08,7)
   for dy,c in [(.095,8),(-.095,6)]:
    box(x,y+dy,-.51,.22,.164,.06,c)
    box(x,y+dy,-.54,.16,.119,.036,0)
    box(x*.42,y+dy,-.45,.445,.055,.05,c)
   if h==3:socket(x,.5,10 if x<0 else 9)
   else:
    for size,col,v in [(.34,7,0),(.27,10 if x<0 else 9,-.02),(.2,7,-.04)]:box(x,v,0,size,.023,size,col)
   fx=x*1.58
   box(fx,.5,-.4,.26,.71,.075,3)
   box(fx,.61,-.46,.22,.26,.052,0)
   for a in range(4):box(fx,.61,-.503,.205,.03,.028,2,a*.785)
   box(fx,.61,-.526,.095,.095,.024,4)
   box(fx,.34,-.46,.215,.126,.045,7)
   box(fx,.31,-.498,.195,.046,.052,6)
  for k in range(5):box(0,h-.19-k*.143,-.453,.23,.071,.035,1)
  for k in range(4):box(0,.24+k*.15,-.442,.21,.062,.035,0)
  for k in range(5):box(0,h-.975+k*.03,-.4,1.81,.013,.04,0)
 return faces
"""+source[source.index('def render'):source.index('for rear in (False,True)')].replace("dest=dest/'rev6'","dest=dest.parent/'gabinete-c'"))
im=Image.new('RGB',(1520,790),'#e3eaec');d=ImageDraw.Draw(im)
def text(x,y,t,size=22,color='#233849'):
 d.text((x,y),t,font=ImageFont.truetype('C:/Windows/Fonts/segoeuib.ttf',size),fill=color,anchor='mm')
text(760,45,'NEXUS    /    GABINETE MODULAR',32)
for i,(h,f,title,desc) in enumerate([(3,True,'Frente  2 × 3','Seis posições modulares'),(3,False,'Traseira  2 × 3','NIC acima • fontes abaixo'),(2,False,'Traseira  2 × 2','LINK e FE pela base')]):
 v=render(rack(h,f),('frente' if f else 'traseira')+str(h),930,1080,[.34,.26,-1])
 im.paste(v.resize((465,540),Image.Resampling.LANCZOS),(i*500+27,96))
 text(i*500+260,676,title,25);text(i*500+260,714,desc,20)
for i,(c,t) in enumerate([(5,'DATA'),(8,'PG25 frio'),(6,'Retorno'),(10,'LINK'),(9,'Energia')]):
 x=286+i*213;d.rectangle((x,758,x+18,776),colors[c]);text(x+87,765,t,19)
im.save(dest/'gabinetes.png')

im=Image.new('RGB',(1520,555),'#e3eaec');d=ImageDraw.Draw(im)
text(760,46,'NEXUS    /    CIRCULAÇÃO FECHADA COM DUTO DUPLO',30)
blue='#197ba7';hot='#b75b26';metal='#354c5a'
def line(x,y,a,b,c):d.line((x,y,a,b),c,9)
def arrow(x,y,s,c):d.polygon([(x+14*s,y),(x-9*s,y-14),(x-9*s,y+14)],fill=c)
d.rounded_rectangle((42,130,273,436),10,fill=metal)
text(157,248,'Central térmica',24,'white')
text(157,290,'Bomba + radiadores',17,'#b4cbd5')
for i in range(4):
 x=380+i*280
 d.rounded_rectangle((x,130,x+210,436),10,fill=metal)
 text(x+105,165,'Rack '+str(i+1),23,'white')
 text(x+105,290,'Troca de calor',17,'white')
 a=273 if i==0 else x-70
 b=x+210 if i<3 else x+105
 line(a,218,b,218,blue);line(a,368,b,368,hot)
 arrow(x-36,218,1,blue);arrow(x-36,368,-1,hot)
 line(x+105,218,x+105,264,blue);line(x+105,313,x+105,368,hot)
 d.polygon([(x+105,271),(x+95,256),(x+115,256)],fill=blue)
 d.polygon([(x+105,353),(x+95,338),(x+115,338)],fill=hot)
text(505,493,'→  Ida de PG25 frio',23,blue);text(1015,493,'←  Retorno de PG25 aquecido',23,hot)
im.save(dest/'circuito.png')

"""Build original pixel sprites, models, translations, loot and starter recipes. Python 3 + Pillow."""
import json
from pathlib import Path
from PIL import Image,ImageDraw
root=Path(__file__).resolve().parents[1]/'src/main/resources'
a=root/'assets/nexus'
d=root/'data/nexus'
def save(path,obj):
    path.parent.mkdir(parents=True,exist_ok=True)
    path.write_text(json.dumps(obj,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
def png(path,img):
    path.parent.mkdir(parents=True,exist_ok=True)
    img.save(path)
sizes='1k 4k 16k 64k 256k 1m 4m 16m 64m 256m'.split()
blocks=dict(zip('controller cable_copper cable_cat5 cable_cat6 drive terminal generator mini_rack provider fabricator patterns external importer exporter'.split(),
'Controlador compacto|Cabo de cobre|Cabo CAT 5|Cabo CAT 6|Drive Basic|Terminal de itens|Gerador de partida|Mini Rack 6U|Provedor Basic|Fabricator Basic|Terminal de padrões|Armazenamento externo|Importador Basic|Exportador Basic'.split('|')))
items=dict(zip('case blank_pattern compute_basic logic calculation engineering alloy photonic crystal ceramic quantum singular'.split(),
'Carcaça de SSD|Padrão em branco|Servidor de cálculo Basic|Processador lógico|Processador de cálculo|Processador de engenharia|Liga condutora|Circuito fotônico|Cristal estabilizado|Cerâmica fria|Núcleo quântico|Matriz singular'.split('|')))
blocks.update(cable_cat7='Cabo CAT 7',cable_cat8='Cabo CAT 8',cable_fiber='Fibra óptica',
              cable_advanced='Fibra avançada',cable_quantum='Fibra quântica',
              terminal_face='Terminal de itens · face',patterns_face='Terminal de padrões · face')
palette=['#bd764f','#aab6b5','#d5a453','#6eb688','#6391a9','#5587bd','#a088c7','#ae6674','#5cbcc4','#e3bf80']
for s in sizes:
    items['ssd_'+s]='SSD '+s.upper()
    items['core_'+s]='Núcleo de '+s.upper()
dark='#13191f'; gun='#303a43'; mid='#515e69'; edge='#899398'; gold='#c2995b'; green='#88c79e'
for key in ['housing']+list(blocks):
    img=Image.new('RGB',(16,16),dark)
    g=ImageDraw.Draw(img)
    def r(*v):g.rectangle(v[:4],fill=v[4])
    def line(*v):g.line(v[:-1],fill=v[-1])
    r(1,1,14,14,mid);r(2,2,13,13,gun);r(3,3,12,12,dark)
    for x in (1,14):
        for y in (1,14):r(x,y,x,y,edge)
    if key.startswith('cable'):
        tier='cable_copper cable_cat5 cable_cat6 cable_cat7 cable_cat8 cable_fiber cable_advanced cable_quantum'.split().index(key)
        r(0,0,15,15,gun)
        for y in range(1,16,4):r(0,y,15,y+1,mid if tier else palette[0])
        for x in (0,13):r(x,0,x+2,15,dark);r(x+1,0,x+1,15,palette[tier])
        for x in range(tier+1):r(4+x,6,4+x,9,edge if x%2==0 else dark)
    elif key in ('drive','mini_rack'):
        for y in range(3,14,3):
            for x in (3,9):
                r(x,y,x+3,y+1,mid);r(x,y,x+3,y,edge);r(x+3,y+1,x+3,y+1,green)
        if key=='mini_rack':
            r(4,4,11,9,gun)
            for x in range(5,12,2):r(x,4,x,9,'#819394');r(x,5,x,7,dark)
            line(2,13,6,9,'#5d707e');r(13,6,13,9,gold)
    elif key.startswith(('terminal','patterns')):
        face=key.split('_')[0]
        r(2,2,13,11,dark);r(3,3,12,10,'#23433c' if face=='terminal' else '#423854')
        for y in (4,7):
            for x in (4,7,10):r(x,y,x+1,y+1,green if face=='terminal' else '#b5a2d8')
        r(4,12,11,12,edge);r(12,12,12,12,gold)
    elif key=='provider':
        for x in (3,7,11):
            r(x,4,x+1,11,'#afa0c6');r(x,11,x+1,11,gold);r(x,6,x,9,mid)
    elif key=='fabricator':
        r(3,3,12,4,edge);r(6,4,9,6,mid);r(7,7,8,8,gold);r(4,10,11,11,mid);r(5,9,10,9,gold)
    elif key in ('importer','exporter','external'):
        c=green if key=='importer' else gold
        for y in range(4,12):r(7,y,8,y,c)
        for t in range(4):
            if key!='importer':r(7-t,4+t,8+t,4+t,c)
            if key!='exporter':r(7-t,11-t,8+t,11-t,c)
    elif key=='generator':
        for x in (4,7,10):r(x,4,x+1,8,'#a76c44');r(x,4,x+1,4,gold)
        r(4,10,11,11,mid)
    elif key=='controller':
        for x in (3,9):
            for y in (3,9):
                r(x,y,x+3,y+3,mid);r(x+1,y+1,x+2,y+2,dark);r(x,y,x,y,green)
        r(5,7,10,7,gold)
    else:
        for y in range(4,13,2):r(3,y,12,y,mid)
    png(a/f'textures/block/{key}.png',img)
    if key=='housing':continue
    save(a/f'blockstates/{key}.json',{'variants':{'':{'model':'nexus:block/'+key}}})
    model={'parent':'minecraft:block/cube_column','textures':{'side':'nexus:block/'+key,'end':'nexus:block/housing'}}
    if key.startswith('cable'):
        model={'textures':{'particle':'nexus:block/'+key,'wire':'nexus:block/'+key},'elements':[]}
        def cube(low,high):
            return {'from':low,'to':high,'faces':{side:{'texture':'#wire','uv':[0,0,16,16]} for side in 'up down north south east west'.split()}}
        parts=[{'apply':{'model':'nexus:block/'+key+'_hub'}}]
        hub=cube([5]*3,[11]*3)
        save(a/f'models/block/{key}_hub.json',{**model,'elements':[hub]})
        for i,side in enumerate('west east down up north south'.split()):
            lo=[6]*3;hi=[10]*3
            lo[i//2],hi[i//2]=(11,16) if i%2 else (0,5)
            save(a/f'models/block/{key}_{side}.json',{**model,'elements':[cube(lo,hi)]})
            parts.append({'when':{side:'true'},'apply':{'model':f'nexus:block/{key}_{side}'}})
        model['elements']=[hub,cube([0,6,6],[5,10,10]),cube([11,6,6],[16,10,10])]
        save(a/f'blockstates/{key}.json',{'multipart':parts})
    if key.endswith('_face'):
        model={'textures':{'particle':'nexus:block/'+key,'screen':'nexus:block/'+key,'side':'nexus:block/housing'},
               'elements':[{'from':[1,1,13],'to':[15,15,16],'faces':{s:{'texture':'#screen' if s=='north' else '#side','uv':[0,0,16,16]} for s in 'up down north south east west'.split()}}]}
        save(a/f'blockstates/{key}.json',{'variants':{'facing='+s:{'model':'nexus:block/'+key,'x':x,'y':y} for s,x,y in [('north',0,0),('east',0,90),('south',0,180),('west',0,270),('up',270,0),('down',90,0)]}})
    save(a/f'models/block/{key}.json',model)
    save(a/f'models/item/{key}.json',{'parent':'nexus:block/'+key})
    save(d/f'loot_table/blocks/{key}.json',{'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:item','name':'nexus:'+key}],'conditions':[{'condition':'minecraft:survives_explosion'}]}]})
for i,key in enumerate(items):
    img=Image.new('RGBA',(16,16))
    g=ImageDraw.Draw(img)
    c=palette[sizes.index(key.split('_')[1])] if key.startswith(('ssd_','core_')) else palette[i%10]
    if key.startswith('ssd_') or key in ('case','blank_pattern','compute_basic'):
        r(1,2,14,13,dark);r(2,3,13,12,mid);r(3,4,12,11,gun)
        for x in range(4,13,2):r(x,13,x,14,gold)
        if key.startswith('ssd_'):
            r(3,4,12,6,c);r(4,8,9,10,dark);r(11,9,11,10,green)
            for x in range(sizes.index(key[4:])+1):r(3+x,11,3+x,11,edge)
        elif key=='compute_basic':
            for x in range(4,13,3):r(x,5,x+1,10,gold)
        elif key=='blank_pattern':r(3,4,12,11,'#c1cacc')
    elif key in ('crystal','quantum','singular'):
        g.polygon([(7,0),(14,6),(8,15),(1,9)],fill=dark)
        g.polygon([(7,2),(12,6),(8,13),(3,9)],fill=c)
        line(7,2,8,13,edge);line(3,9,12,6,'#ececec')
    else:
        for x in range(3,14,2):
            r(x,0,x,15,gold);r(0,x,15,x,gold)
        r(2,2,13,13,dark);r(3,3,12,12,gun);r(4,4,11,11,c);r(5,5,10,10,dark)
        r(6,6,9,9,c);r(6,6,9,6,'#dedede')
    png(a/f'textures/item/{key}.png',img)
    save(a/f'models/item/{key}.json',{'parent':'minecraft:item/generated','textures':{'layer0':'nexus:item/'+key}})
items['manual']='Manual do Nexus'
lang={f'{t}.nexus.{k}':v for t,entries in [('block',blocks),('item',items)] for k,v in entries.items()}
save(a/'lang/pt_br.json',lang)
save(a/'lang/en_us.json',{k:k.split('.')[-1].replace('_',' ').title() for k in lang})
def name(key):return ('nexus:' if key in items or key in blocks else 'minecraft:')+key
def recipe(key,parts,n=1):
    save(d/f'recipe/{key}.json',{'type':'minecraft:crafting_shapeless','ingredients':[{'item':name(x)} for x in parts.split()],'result':{'id':name(key),'count':n}})
for line in """controller iron_block logic logic copper_ingot redstone
drive iron_block logic copper_ingot copper_ingot iron_ingot
terminal glass logic copper_ingot redstone
patterns terminal engineering crafting_table
generator furnace copper_ingot copper_ingot iron_ingot redstone
mini_rack iron_block iron_block glass
compute_basic calculation logic iron_block redstone quartz
provider engineering blank_pattern chest
fabricator crafting_table engineering piston
external hopper copper_ingot logic
importer hopper logic redstone
exporter hopper logic repeater
case iron_ingot iron_ingot glass copper_ingot
logic quartz gold_ingot redstone
calculation quartz glass redstone
engineering diamond redstone quartz
alloy gold_ingot copper_ingot redstone
photonic crystal logic glass
crystal amethyst_shard amethyst_shard glowstone_dust redstone
ceramic prismarine_shard prismarine_shard packed_ice alloy
quantum photonic photonic ceramic ceramic ender_pearl engineering
singular quantum quantum quantum quantum netherite_ingot nether_star crystal crystal
core_1k logic quartz quartz redstone redstone redstone redstone""".splitlines():
    recipe(*line.split(' ',1))
recipe('blank_pattern','glass copper_ingot redstone quartz',2)
recipe('manual','book redstone')
recipe('cable_copper','copper_ingot copper_ingot redstone',4)
recipe('cable_cat5','cable_copper iron_ingot redstone',2)
recipe('cable_cat6','cable_cat5 gold_ingot redstone',2)
for prev,new,part in zip('cat6 cat7 cat8 fiber advanced'.split(),'cat7 cat8 fiber advanced quantum'.split(),'engineering alloy photonic ceramic quantum'.split()):
    recipe('cable_'+new,'cable_'+prev+' '+part)
for name0 in ('patterns','terminal'):
    recipe(name0+'_face',name0)
    save(d/f'recipe/{name0}_from_face.json',{'type':'minecraft:crafting_shapeless','ingredients':[{'item':'nexus:'+name0+'_face'}],'result':{'id':'nexus:'+name0}})
for i,s in enumerate(sizes):
    if i:recipe('core_'+s,('core_'+sizes[i-1]+' ')*3+'logic calculation calculation engineering alloy photonic crystal ceramic quantum singular'.split()[i])
    recipe('ssd_'+s,'case core_'+s)

# Final block models and connection states.
import runpy
runpy.run_path(str(Path(__file__).with_name('industrial.py')))

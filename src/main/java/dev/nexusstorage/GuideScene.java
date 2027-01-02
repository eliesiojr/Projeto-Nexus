package dev.nexusstorage;

import com.mojang.math.Axis;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.*;
import dev.nexusstorage.core.DiskPolicy;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.util.RandomSource;
import net.neoforged.neoforge.client.RenderTypeHelper;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.minecraft.core.Direction;

/** Local, non-interactive models. No world edits or block entities. */
final class GuideScene {
    record Part(String id,int x,int y,int z,int stage){}
    final List<Part> parts=new ArrayList<>();
    final String[] steps;
    final String[] path;
    final String fault;
    final int scale;
    GuideScene(String id){
        int slot=ServerRack.index(id);
        if(slot>=0){
            int tier=id.charAt(id.length()-1)-'0';
            scale=27;
            add("drive",0,0,0,0);add("drive",1,0,0,0);add("drive",1,1,0,0);add("server_rack",0,1,0,1);
            steps=new String[]{"Monte o gabinete com três Drives. Deixe o canto superior esquerdo livre para o rack.",
                slot<3?"Abra o vidro com Shift e mão vazia. Clique com o módulo em uma posição frontal vazia.":
                    slot==3?"Clique com a NIC na traseira do controlador.":"Clique com a fonte em um dos dois compartimentos traseiros da fileira inferior.",
                Guide.description(id),switch(slot){
                    case 0->"Com GPU VI e fabricadores suficientes, esta CPU permite até "+tier+" vias de bancada.";
                    case 1->"Limite desta RAM: "+(256*tier)+" etapas. Um plano de "+(256*tier+1)+" etapas passa do limite.";
                    case 2->"Com CPU VI, use até "+Math.min(6,1+tier)+" fabricadores em paralelo. Uma CPU I limita a uma via.";
                    case 3->"As quatro portas juntas oferecem até "+4*ServerRack.PORT[tier]+" canais. Confira cada rota com o analisador.";
                    default->"Compare o consumo interno do painel com o teto de "+ServerRack.SUPPLY[tier]+" FE/t desta fonte.";
                }};
            path=new String[]{"server_rack",id,"analyzer"};
            fault="Se o rack parar, confira alimentação, calor e encaixes obrigatórios.";
            return;
        }
        if(id.startsWith("ssd_")||id.startsWith("core_")){
            String size=id.substring(id.indexOf('_')+1);
            var disk=DiskPolicy.tier(Arrays.asList(Nexus.SIZES).indexOf(size));
            scale=26;
            add("drive",-1,0,0,0);add("controller",0,0,0,1);add("terminal",1,0,0,1);
            steps=new String[]{"Combine o núcleo "+size.toUpperCase(Locale.ROOT)+" com a carcaça. Instale o SSD em uma baia livre do Drive.",
                "Conecte o Drive a um controlador alimentado. Abra o terminal e deposite 64 pedras no disco vazio.",
                "Uma variante custa "+disk.bytesPerType()+" bytes. A pilha inteira soma 8 bytes de carga. Uso total: "+disk.used(1,64)+" bytes.",
                "Guarde mais 8 blocos de terra. Agora são 2 tipos e "+disk.used(2,72)+" bytes. Este SSD aceita até "+disk.maxTypes()+" tipos."};
            path=new String[]{"core_"+size,"case","ssd_"+size,"drive"};
            fault="Sem espaço com bytes livres? Confira tipos e componentes distintos.";
            return;
        }
        switch(id){
            case Pg25Mixer.ID,Pg25Mixer.CASING,Pg25Mixer.WATER,Pg25Mixer.CONCENTRATE,Pg25Mixer.OUTPUT,Pg25Mixer.ENERGY,"coolant" -> {
                scale=24;
                for(int x=-1;x<=1;x++)for(int z=0;z<2;z++)for(int y=0;y<2;y++){
                    String piece=Pg25Mixer.expected(x,z,y);
                    add(piece,x,1-y,z,piece.equals(Pg25Mixer.ID)?2:piece.equals(Pg25Mixer.CASING)?0:1);
                }
                steps=new String[]{"Use sete carcaças, na mesma direção, deixando espaço para as quatro portas e o controlador.",
                    "Vista da frente: atrás embaixo, água azul à esquerda, PG25 no meio e concentrado roxo à direita. FE acima do PG25.",
                    "Coloque o controlador na frente, centro superior. As 12 peças assumem o desenho da máquina.",
                    "Forneça 750 mB tratados, 250 mB de concentrado e 4.000 FE por 1.000 mB de PG25."};
                path=ids("demin_water pg_concentrate pg25_mixer coolant");
                fault="Incompleta? Confira posição, orientação e dono das 12 peças.";
            }
            case Pg25Tower.SMALL,Pg25Tower.MEDIUM,Pg25Tower.LARGE,Pg25Tower.CASING,Pg25Tower.MAKEUP,Pg25Tower.ENERGY,Pg25Tower.DUAL,Pg25Tower.PIPE -> {
                var size=Pg25Tower.layout(id);
                if(size==null)size=Pg25Tower.LAYOUTS[0];
                scale=30/Math.max(1,size.h()/2);
                for(int y=0;y<size.h();y++)for(int z=0;z<size.depth();z++)for(int x=0;x<size.w();x++){
                    String piece=size.expected(x,z,y);
                    if(piece!=null)add(piece,x-size.mid(),y,z-size.depth()/2,y==0?(Pg25Tower.part(piece)&&!piece.equals(Pg25Tower.CASING)?1:0):2);
                }
                steps=new String[]{"Monte a base nos pontos mostrados. Mantenha livres os espaços vazios.",
                    "Atrás na base: reposição verde, duto duplo azul/cobre, energia amarela.",
                    "Empilhe as carcaças e o controlador conforme o modelo. Use o mesmo dono e orientação em todas as peças.",
                    "Forneça PG25 morno e FE. Ligue o duto a uma tomada traseira na segunda fileira do gabinete."};
                path=ids("pg25_mixer coolant pg25_dual_pipe server_rack");
                fault="Sem circuito? Confira a montagem, as faces traseiras, o duto e o gabinete.";
            }
            case "tower_casing","mixing_tower" -> {
                scale=19;
                for(int y=0;y<2;y++)for(int z=-1;z<=1;z++)for(int x=-1;x<=1;x++){
                    if(x==0&&z==0)continue;
                    boolean front=x==0&&z==1&&y==0;
                    add(front?"mixing_tower":"tower_casing",x,y,z,front?1:y*2);
                }
                steps=new String[]{"Assente 7 carcaças em U. Reserve o meio da frente e mantenha livre o centro do anel.",
                    "Feche a frente com o controlador voltado para você. A base agora tem oito blocos.",
                    "Empilhe 8 carcaças. Deixe o centro vazio nos dois andares. O total é 15 carcaças e 1 controlador.",
                    "Forneça 750 mB tratados, 250 mB de concentrado e 4.000 FE. Retire um balde de PG25."};
                path=ids("demin_water pg_concentrate mixing_tower coolant");
                fault="Torre incompleta? Confira o centro e os cantos dos dois anéis.";
            }
            case "server_rack","storage_shelf","storage_rack","compute_shelf" -> {
                scale=28;
                add("drive",0,0,0,0);add("drive",1,0,0,0);add("drive",1,1,0,1);add("server_rack",0,1,0,2);
                steps=new String[]{"Alinhe dois Drives. Para um 2×3, acrescente uma fileira abaixo do 2×2 mostrado.",
                    "Coloque outro Drive à direita no alto. Cada posição aceita até oito SSDs ou um módulo CPU, RAM ou GPU.",
                    "Complete o alto à esquerda com o rack. Instale a NIC atrás dele e as fontes atrás na fileira inferior.",
                    "Abra com Shift e mão vazia. DATA no topo e atrás no alto. PG25 atrás na 2ª fileira. LINK à esquerda, FE à direita na base."};
                path=ids("cpu_1 ram_1 nic_1 psu_1");
                fault="Confira a orientação de cada bloco e a cobertura térmica no painel.";
            }
            case "provider","provider_face","fabricator","patterns","blank_pattern","encoded_pattern","mini_rack","compute_basic" -> {
                scale=25;
                boolean furnace=id.startsWith("provider");
                add("mini_rack",-1,0,0,0);add(furnace?id:"provider",0,0,0,1);add(furnace?"furnace":"fabricator",1,0,0,2);
                steps=furnace?new String[]{"Use uma rede ativa com Drive e Mini Rack. Reserve espaço no SSD para o vidro.",
                    "Conecte o provedor à rede. Na versão de face, deixe a conexão de dados atrás.",
                    "Encoste a fornalha no provedor e abasteça com carvão. Aponte a entrada para cima e a saída para baixo.",
                    "Grave 1 areia para 1 vidro no modo máquina. Instale o padrão, guarde areia e peça um vidro."}
                    :new String[]{"Instale o servidor básico no Mini Rack de uma rede ativa. Guarde um tronco de carvalho.",
                    "Ligue o provedor à rede. Reserve dois padrões em branco no terminal de padrões.",
                    "Encoste o Fabricator. Grave separadamente tronco para 4 tábuas e 2 tábuas para 4 gravetos.",
                    "Peça 4 gravetos. O Fabricator executa duas receitas e sobram 2 tábuas no estoque."};
                path=furnace?new String[]{"sand",id,"furnace","glass"}:ids("oak_log oak_planks fabricator stick");
                fault=furnace?"Sem vidro? Verifique combustível e acesso à saída inferior.":"Pedido parado? Verifique os dois padrões e o servidor do Mini Rack.";
            }
            case "demineralizer","demin_water","pg_mixer","pg_concentrate" -> {
                scale=27;
                add("demineralizer",-1,0,0,0);add("pg_mixer",1,0,0,2);
                steps=new String[]{"Ligue 2.000 FE ao desmineralizador. Insira um balde de água comum.",
                    "Retire 1.000 mB tratados. Separe 250 mB para o concentrado e 750 mB para o misturador PG25.",
                    "Alimente o misturador com os 250 mB, 4 açúcares, 1 slime, 1 redstone e 1.000 FE.",
                    "Retire 250 mB de concentrado com um tanque. Para um balde inteiro faça quatro lotes."};
                path=ids("water_bucket demin_water pg_mixer pg_concentrate");
                fault="Balde vazio? Um balde exige 1.000 mB disponíveis na saída.";
            }
            case "importer","exporter","external" -> {
                scale=26;
                boolean ext=id.equals("external"),out=id.equals("exporter");
                String face=ext?id:out?id:"importer";
                add("controller",-1,0,0,0);add(face,0,0,0,1);add("chest",1,0,0,2);
                path=ext?ids("chest external terminal"):out?ids("drive exporter chest"):ids("chest importer drive");
                steps=new String[]{"Parta de uma rede ativa. Garanta um canal disponível e um Drive com espaço.",
                    "Fixe a face de trabalho contra o baú e ligue a parte de trás à rede.",
                    ext?"Coloque 16 pedras no baú. Abra o terminal. O estoque continua fisicamente no baú.":"Clique com pedra no filtro. O filtro guarda a referência e não consome a amostra.",
                    ext?"Retire 1 pedra pelo terminal e confira as 15 restantes no baú.":out?"Guarde 16 pedras na rede. Confira se chegam ao baú.":"Coloque 16 pedras no baú. Confira a entrada no SSD pelo terminal."};
                fault="Confira a direção da face e o espaço no destino.";
            }
            default -> {
                scale=24;
                add("controller",0,0,0,0);add("generator",-1,0,0,1);add("drive",1,0,0,2);add("terminal",0,1,0,3);
                steps=new String[]{"Coloque o controlador. Reserve três faces livres para ligar os aparelhos sem usar cabos.",
                    "Encoste o gerador à esquerda. Use carvão para reservar 10.000 FE.",
                    "Encoste o Drive à direita e instale um SSD de 1K em uma baia livre.",
                    "Ligue o terminal acima. Guarde 64 pedras, retire uma e confira se restaram 63."};
                path=ids("generator controller drive terminal");
                fault="Sem estoque? Confira a energia do gerador e o SSD instalado.";
            }
        }
    }
    static String[] ids(String s){return s.split(" ");}
    void add(String id,int x,int y,int z,int step){parts.add(new Part(id,x,y,z,step));}
    static ItemStack stack(String id){
        var vanilla=net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.withDefaultNamespace(id));
        return (vanilla==Items.AIR?Guide.item(id):vanilla).getDefaultInstance();
    }
    private static final Direction[] MODEL_FACES=Arrays.copyOf(Direction.values(),Direction.values().length+1);
    private static final float[] FULL_BRIGHTNESS={1,1,1,1};
    private static final int[] FULL_LIGHT={LightTexture.FULL_BRIGHT,LightTexture.FULL_BRIGHT,LightTexture.FULL_BRIGHT,LightTexture.FULL_BRIGHT};

    private static void drawTowerModel(Minecraft mc,GuiGraphics g,BlockState state){
        // OBJ materials store their diffuse color in the baked vertices; renderSingleBlock discards it.
        var model=mc.getBlockRenderer().getBlockModel(state);
        var random=RandomSource.create(42);
        for(var layer:model.getRenderTypes(state,random,ModelData.EMPTY)){
            var buffer=g.bufferSource().getBuffer(RenderTypeHelper.getEntityRenderType(layer,false));
            for(var face:MODEL_FACES){
                random.setSeed(42);
                for(var quad:model.getQuads(state,face,random,ModelData.EMPTY,layer))
                    buffer.putBulkData(g.pose().last(),quad,FULL_BRIGHTNESS,1,1,1,1,FULL_LIGHT,OverlayTexture.NO_OVERLAY,true);
            }
        }
    }
    void draw(GuiGraphics g,int cx,int cy,int stage,float angle,float progress){
        var mc=Minecraft.getInstance();
        var pose=g.pose();
        g.flush();
        pose.pushPose();
        pose.translate(cx,cy,120);
        pose.scale(scale,-scale,scale);
        pose.mulPose(Axis.XP.rotationDegrees(25));
        pose.mulPose(Axis.YP.rotationDegrees(angle));
        float midX=0,midY=0;
        for(var p:parts){midY=Math.max(midY,p.y/2f);}
        if(parts.size()==4&&scale>=27)midX=.5f;
        var last=parts.getLast();
        boolean cabinet=last.id.equals("server_rack")&&stage>=last.stage;
        var towerSize=parts.stream().map(p->Pg25Tower.layout(p.id)).filter(java.util.Objects::nonNull).findFirst().orElse(null);
        for(var p:parts){
            if(p.stage>stage)continue;
            var item=stack(p.id).getItem();
            if(!(item instanceof BlockItem block))continue;
            var state=block.getBlock().defaultBlockState();
            if(block.getBlock() instanceof ScreenPlate){
                state=state.setValue(BlockStateProperties.FACING,Direction.WEST)
                    .setValue(Cable.ENDS.get(Direction.WEST),true);
            }
            if(state.hasProperty(BlockStateProperties.HORIZONTAL_FACING))
                state=state.setValue(BlockStateProperties.HORIZONTAL_FACING,
                    p.id.equals("provider_face")||p.id.equals("importer")||p.id.equals("exporter")||p.id.equals("external")?Direction.EAST:Direction.SOUTH);
            if(cabinet){
                int frame=(p.x==0?1:4)|(p.y==0?8:2);
                int port=p.y==1?Cabinet.DATA:p.x==0?Cabinet.LINK_DOWN:Cabinet.FE_DOWN;
                state=state.setValue(p==last?Cabinet.CORNER:Cabinet.FRAME,frame)
                    .setValue(Cabinet.NET_PORT,port).setValue(BlockStateProperties.OPEN,stage==3);
                if(p.y==0)state=state.setValue(Cabinet.THERMAL_PORT,true);
            }
            if(p.id.equals(Pg25Mixer.ID)||Pg25Mixer.part(p.id)){
                state=state.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.NORTH);
                if(p.id.equals(Pg25Mixer.CASING)&&stage>=2)state=state.setValue(Chassis.MixerCasing.SECTION,Pg25Mixer.section(p.x,p.z,1-p.y));
            }
            if(Pg25Tower.isTower(p.id)||Pg25Tower.part(p.id)){
                state=state.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.NORTH);
                if(p.id.equals(Pg25Tower.CASING)&&stage>=2&&towerSize!=null)
                    state=state.setValue(Chassis.VTowerCasing.SECTION,towerSize.section(p.x+towerSize.mid(),p.z+towerSize.depth()/2,p.y));
            }
            pose.pushPose();
            pose.translate(p.x-.5f-midX,p.y-.5f-midY+(p.stage==stage?.35f*Math.max(0,1-progress*6):0),p.z-.5f);
            if(Pg25Tower.isTower(p.id)||p.id.equals(Pg25Tower.CASING)&&stage>=2)drawTowerModel(mc,g,state);
            else mc.getBlockRenderer().renderSingleBlock(state,pose,g.bufferSource(),LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
        g.flush();
        pose.popPose();
    }
}

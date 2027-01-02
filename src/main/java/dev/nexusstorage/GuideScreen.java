package dev.nexusstorage;

import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;

final class GuideScreen extends Screen {
    private record Page(int chapter,String item,int recipe){}
    private record Link(int x,int y,int w,int h,Runnable click,ItemStack hover){}
    private final List<Link> links=new ArrayList<>();
    private final Deque<Page> history=new ArrayDeque<>();
    private final Map<String,List<RecipeHolder<CraftingRecipe>>> recipes=new HashMap<>();
    private Page page=new Page(0,"",0);
    private int left,top,mx,my;
    private float zoom;
    private String query="";
    private boolean typing,paused;
    private GuideScene scene;
    private String sceneId="";
    private long started;
    private int stage,rotation,offset;
    boolean assembled(){return page.recipe==-1&&stage==3&&paused&&rotation==1;}
    int sx(int x){return left+Math.round(x*zoom);}
    int sy(int y){return top+Math.round(y*zoom);}
    private static boolean supported(String id){
        if(ThermalProcess.processor(id)||Pg25Mixer.part(id)||Pg25Tower.part(id)||id.equals(Pg25Tower.PIPE)
            ||ServerRack.index(id)>=0||id.startsWith("ssd_")||id.startsWith("core_"))return true;
        return switch(id){
            case "controller","generator","drive","terminal","manual","tower_casing","coolant",
                "server_rack","storage_shelf","storage_rack","compute_shelf","provider","provider_face","fabricator","patterns",
                "blank_pattern","encoded_pattern","mini_rack","compute_basic","demin_water",
                "pg_concentrate","importer","exporter","external" -> true;
            default -> false;
        };
    }
    private void resetScene(){
        started=net.minecraft.Util.getMillis();
        stage=0;rotation=0;paused=false;
    }
    private void build(GuiGraphics g){
        if(!page.item.equals(sceneId)){
            sceneId=page.item;
            scene=new GuideScene(sceneId);
            resetScene();
        }
        long elapsed=net.minecraft.Util.getMillis()-started;
        if(!paused)stage=(int)(elapsed/6500%4);
        float fraction=paused?1:(elapsed%6500)/6500f;
        g.fill(135,56,272,174,0xff101c26);
        for(int i=0;i<9;i++)g.fill(137+i*16,56,138+i*16,174,0xff1a2b36);
        for(int i=0;i<7;i++)g.fill(135,62+16*i,272,63+16*i,0xff1a2b36);
        scene.draw(g,203,111,stage,-30+rotation*90,fraction);
        label(g,"PASSO "+(stage+1)+" / 4",281,60,TEAL);
        g.drawWordWrap(font,Component.literal(scene.steps[stage]),281,74,133,INK);
        for(int i=0;i<4;i++)g.fill(281+i*33,129,311+i*33,131,i<=stage?TEAL:0xff41515b);
        g.drawWordWrap(font,Component.literal(scene.fault),281,137,133,0xffffc37c);
        button(g,135,178,21,"<",()->{stage=(stage+3)%4;paused=true;},false);
        button(g,158,178,57,paused?"Continuar":"Pausar",()->{
            paused=!paused;
            if(!paused)started=net.minecraft.Util.getMillis()-stage*6500L;
        },false);
        button(g,217,178,21,">",()->{stage=(stage+1)%4;paused=true;},false);
        button(g,240,178,32,"Girar",()->rotation=(rotation+1)%4,false);
        if(ThermalProcess.processor(page.item)||page.item.equals("tower_casing"))
            button(g,137,196,82,"Como operar",()->go(new Page(page.chapter,page.item,-100)),false);
        else button(g,137,196,82,"Reiniciar",this::resetScene,false);
        button(g,222,196,50,"Receita",()->go(new Page(page.chapter,page.item,0)),false);
        for(int i=0;i<scene.path.length;i++){
            int x=282+i*34;
            icon(g,x,183,GuideScene.stack(scene.path[i]));
            if(i>0&& !page.item.equals("server_rack")){
                int pos=x-13+(int)(fraction*10);
                g.fill(pos,192,pos+3,194,TEAL);
            }
        }
    }
    private static String normalized(String value){
        return java.text.Normalizer.normalize(value.toLowerCase(Locale.ROOT),java.text.Normalizer.Form.NFD)
            .replaceAll("\\p{M}","");
    }
    private List<String> results=List.of();
    private void find(){
        String needle=normalized(query);
        results=Guide.keys().stream().filter(id->normalized(id+" "+Guide.item(id).getDescription().getString()).contains(needle)).toList();
        offset=0;
    }
    @Override public boolean charTyped(char c,int modifiers){
        if(typing && !Character.isISOControl(c)){
            if(font.width(query+c)<79){query+=c;find();}
            return true;
        }
        return super.charTyped(c,modifiers);
    }
    @Override public boolean keyPressed(int key,int scan,int modifiers){
        if(key==70 && hasControlDown()){typing=true;find();return true;}
        if(typing){
            if(key==256){typing=false;query="";}
            if(key==259&&!query.isEmpty()){query=query.substring(0,query.length()-1);find();}
            if(key==257&&offset<results.size())visit(results.get(offset));
            return true;
        }
        return super.keyPressed(key,scan,modifiers);
    }
    @Override public boolean mouseScrolled(double x,double y,double dx,double dy){
        if(typing){offset=Math.clamp(offset-(int)Math.signum(dy),0,Math.max(0,results.size()-7));return true;}
        return super.mouseScrolled(x,y,dx,dy);
    }
    private void sidePanel(GuiGraphics g){
        g.fill(312,9,416,214,0xff13212c);
        label(g,"NEXUS  /  GUIA",321,17,TEAL);
        String id=page.item.isEmpty()?Guide.chapters.get(page.chapter).keys().getFirst():page.item;
        if(page.item.isEmpty()&&page.chapter==0)id="controller";
        var stack=Guide.item(id).getDefaultInstance();
        g.pose().pushPose();g.pose().translate(332,36,0);g.pose().scale(4,4,1);
        g.renderItem(stack,0,0);g.pose().popPose();
        g.drawWordWrap(font,stack.getHoverName(),320,109,91,INK);
        g.fill(320,140,407,141,0xff334858);
        label(g,"ATALHOS",320,150,MUTED);
        label(g,"Ctrl+F  Buscar",320,164,INK);
        label(g,"Direito  Voltar",320,177,INK);
        if(thermalChapter()){
            button(g,320,192,88,"Conceito V8",()->go(new Page(page.chapter,page.item,-101)),false);
        }else if(page.item.isEmpty()){
            String target=id;
            button(g,320,192,88,"Abrir peça",()->visit(target),false);
        }
    }
    private static final int INK=0xffecf4fa, MUTED=0xffa4bac8,TEAL=0xff56deca, PAPER=0xff1c2b37;
    private final net.minecraft.core.HolderLookup.Provider registries;
    GuideScreen(net.minecraft.core.HolderLookup.Provider registries){
        super(Component.literal("Manual do Nexus"));
        this.registries=registries;
    }
    void addRecipe(RecipeHolder<CraftingRecipe> r){
        if(r.value().isSpecial())return;
        String id=Guide.key(r.value().getResultItem(registries).getItem());
        if(!id.isEmpty())recipes.computeIfAbsent(id,k->new ArrayList<>()).add(r);
    }
    static void simulate(){Minecraft.getInstance().setScreen(new CraftScreen(null));}
    static void open(){open("");}
    static void open(String item){
        var mc=Minecraft.getInstance();
        if(mc.level==null)return;
        var guide=new GuideScreen(mc.level.registryAccess());
        for(var r:mc.level.getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING)){
            guide.addRecipe(r);
        }
        guide.recipes.values().forEach(list->list.sort(Comparator.comparing(r->r.id().toString())));
        if(!item.isEmpty())guide.visit(item);
        mc.setScreen(guide);
    }
    @Override public boolean isPauseScreen(){return false;}
    @Override protected void init(){zoom=Math.min(1f,Math.min(width/424f,height/222f));left=(width-Math.round(424*zoom))/2;top=(height-Math.round(222*zoom))/2;}
    private void go(Page next){
        typing=false;query="";resetScene();if(next.equals(page))return;
        if(history.size()==64)history.removeLast();
        history.push(page);page=next;
    }
    boolean operating(){return page.recipe==-100;}
    boolean showing(String id){return page.item.equals(id);}
    private void visit(String id){int i=Guide.chapterOf(id);if(i>=0)go(new Page(i,id,0));}
    private static String example(String id){
        return switch(id){
            case "energy_card_1","energy_card_2","energy_card_3","energy_card_4"->"Bateria → Importador → cabo → Provedor → fornalha elétrica. Instale um cartão em cada ponta. A rede só retira o que a máquina aceita.";
            case "controller"->"Encoste o gerador, o Drive e o terminal em três faces. Coloque carvão no gerador e um SSD no Drive. Guarde pedra no terminal.";
            case "demineralizer"->"Forneça 2.000 FE. Use um balde de água na máquina. Espere um segundo e retire a água tratada com um balde vazio.";
            case "mixing_tower","tower_casing"->"Faça dois anéis de 3×3 com centro vazio. Na base, substitua o meio da frente pelo controlador. Use 750 mB de água tratada e 250 mB de concentrado.";
            case "pg_mixer"->"Para um balde de concentrado, repita a receita quatro vezes. Use um tanque para retirar volumes menores.";
            case "provider","provider_face"->"Encoste uma fornalha já abastecida. Grave o padrão de areia para vidro no modo máquina e peça vidro na rede.";
            case "external"->"Fixe no baú de minério. Ao retirar ferro do terminal, confira o saldo no baú. O ferro fica no baú até a retirada.";
            case "importer"->"Fixe na saída da fornalha. Escolha ferro no filtro. As barras produzidas passam da fornalha para o Drive.";
            case "exporter"->"Fixe no topo de uma fornalha abastecida. Filtre areia e confira se o vidro começa a ser produzido.";
            case "cooling_plant"->"Para quatro radiadores, encoste uma bomba e abasteça com 4.000 mB de PG25. Ligue o tubo à tomada térmica da segunda fileira.";
            case "generator"->"Coloque um gerador junto ao controlador e use um carvão. Confira no painel se a reserva de 10.000 FE diminui com o uso.";
            case "terminal","terminal_face"->"Instale um Drive e um SSD. Guarde 16 pedras e retire metade com o botão direito. Para liberar o terminal a um colega, use uma etiqueta com o nome dele. Repita para revogar.";
            case "patterns","patterns_face"->"Deixe um padrão em branco na rede. Abra Padrões, selecione a receita de gravetos pelo JEI ou EMI e grave no provedor.";
            case "mini_rack","compute_basic"->"Instale o servidor Basic no Mini Rack. Adicione um provedor e um Fabricador à rede. Grave tábuas e peça uma fabricação.";
            case "fabricator"->"Coloque o Fabricador ao lado do provedor. Com um tronco no SSD, grave a receita de tábuas e peça quatro unidades.";
            case "heat_sink"->"Encaixe na tomada térmica da segunda fileira de um rack básico. Abra o painel e confira se a cobertura alcança 100%. Se faltar capacidade, passe ao chiller.";
            case "chiller"->"Encaixe na tomada térmica traseira. Adicione um balde de PG25. Para ampliar, feche um circuito que passe pela bomba e pelo radiador.";
            case "pump"->"Encoste uma bomba na central para operar até quatro radiadores. O quinto precisa da segunda bomba e de mais fluido.";
            case "radiator"->"Acrescente um radiador à central com bomba e abasteça com mais 1.000 mB. Veja a capacidade no painel.";
            case "coolant_pipe"->"Ligue a central à tomada térmica da segunda fileira por uma linha contínua. Confira no painel se o rack detectou a central.";
            case "link_hub"->"Ligue duas fibras separadas nas laterais da central. Leve cada fibra à tomada LINK roxa de um rack diferente, sem ramificações.";
            case "data_switch"->"Conecte DATA atrás e distribua o sinal pelas outras faces. A soma divide até 512 canais. Não encadeie switches.";
            case "wireless_terminal"->"Clique no terminal fixo com o portátil. Afaste-se 20 blocos e use-o no ar para abrir o estoque.";
            case "range_booster"->"Encoste um amplificador no terminal vinculado. Teste o portátil a 40 blocos. Com um amplificador, o alcance sobe para 64.";
            case "dimensional_relay"->"Ligue o relé ao terminal vinculado. Mantenha a base carregada, entre no Nether e abra o portátil.";
            case "level_emitter"->"Selecione ferro com um clique. Ajuste 64 como meta. Coloque uma lâmpada ao lado e deposite 64 barras nos SSDs.";
            case "stock_interface"->"Aponte a frente para um barril. Clique com uma tocha e ajuste a meta para 16. Ao retirar quatro tochas, a rede repõe quatro.";
            case "formation_plane"->"Deixe a frente livre e guarde terra no SSD. Clique no plano com terra. Use o controle por sinal para liberar a colocação.";
            case "annihilation_plane"->"Selecione terra, libere espaço no SSD e coloque terra à frente. A coleta para se o dono sair da dimensão.";
            case "circuit_press","etched_board","resonant_chip"->"Use FE diretamente na prensa. Aplique um circuito lógico com 4.000 FE ou um fragmento com 16.000 FE. O produto vai para seu inventário.";
            case "resonant_matrix","resonant_crystal","resonant_shard","matrix_extractor"->"Nas ilhas externas do End, procure a matriz entre Y 28 e 65. Exponha suas faces ao ar. Minere só os cristais. Use o extrator na matriz para mudar a fazenda de lugar.";
            case "fluid_card","chemical_card"->"Instale o cartão na face. Abra o filtro e clique com o botão direito usando o recipiente cheio para selecionar o conteúdo.";
            case "fluid_ssd","chemical_ssd"->"Insira o SSD no Drive. Abra os reservatórios e use um tanque compatível para guardar e retirar o recurso.";
            case "capacity_card"->"Com um cartão, o filtro passa de nove a 27 espaços. Limpe os espaços adicionais antes de remover o cartão.";
            case "acceleration_card"->"Instale um cartão no exportador. Com espaço na máquina, até oito itens saem por operação.";
            case "analyzer","smart_module"->"Aplique o módulo inteligente em um cabo. Mire nele e compare o uso exibido com a leitura do analisador.";
            default->id.startsWith("cable_")?"Ligue o controlador ao Drive e ao terminal. Confira dois canais no analisador. Use corante para identificar a linha.":Guide.chapters.get(Guide.chapterOf(id)).lesson();
        };
    }
    private static final String[] TOPICS={"CPU e canais","RAM e etapas","GPU e Fabricators","NIC e portas DATA","Fonte e consumo","Provedor e cartões","Pedidos e filas"};
    private static final String[] NOTES={
        "Basic permite 1 via. Singularity permite 6. Cada via executa uma etapa de bancada em 10 ticks com GPU e Fabricators suficientes. Sem GPU, só uma via.",
        "64 gravetos exigem 16 etapas com tábuas prontas. Partindo de 8 troncos, some 8 etapas de tábuas. São 24 etapas para os mesmos 64 itens. O SSD guarda os itens.",
        "Uma CPU IV e uma GPU II liberam 3 vias. Com 2 Fabricators livres, só 2 trabalham. Repetir módulos aumenta a soma de níveis.",
        "Cada NIC tem 4 portas. Com CPU VI e NIC II, o teto é 4 × 32 = 128 canais. Um cabo mais fraco ainda limita seu trecho.",
        "Some 4 FE/t ao consumo de todos os módulos e da NIC. Duas fontes somam potência. Reserve energia adicional para resfriar.",
        "Quatro vagas divididas entre capacidade e aceleração. Com 2 de cada, guarde 45 padrões e envie até 6 etapas de bancada por janela, se houver vias e máquinas.",
        "Cada gabinete de processamento tem uma fila. A RAM somada limita etapas; CPU/GPU somadas limitam vias. Use outro gabinete ou Mini Rack para outra fila."
    };
    private void compare(int topic){go(new Page(page.chapter,"",-2-topic));}
    boolean comparing(int topic){return page.recipe==-2-topic;}
    private void comparison(GuiGraphics g,int topic){
        label(g,TOPICS[topic],137,13,TEAL);
        label(g,(topic+1)+"/"+TOPICS.length,282,13,MUTED);
        String[] cols=switch(topic){
            case 0 -> new String[]{"Nível","Canais","Vias"};
            case 1 -> new String[]{"Nível","GB","Etapas"};
            case 2 -> new String[]{"GPU","Com CPU VI","Vias"};
            case 3 -> new String[]{"Nível","Porta","Total"};
            case 4 -> new String[]{"Nível","FE/t","Por peça"};
            case 5 -> new String[]{"Cap./Ac.","Padrões","Envios"};
            default -> new String[]{"Executor","Etapas","Vias"};
        };
        String[] levels={"I","II","III","IV","V","VI"};
        for(int row=-1;row<(topic==5?5:topic==6?2:6);row++){
            int t=row+1,y=29+t*12;
            if(row%2==0)g.fill(135,y-2,305,y+10,0xff273e4d);
            String[] cells=row<0?cols:switch(topic){
                case 0 -> new String[]{levels[row],""+ServerRack.CPU[t],""+t};
                case 1 -> new String[]{levels[row],""+ServerRack.MEMORY[t],""+(256*t)};
                case 2 -> new String[]{levels[row],"CPU VI",""+Math.min(6,t+1)};
                case 3 -> new String[]{levels[row],""+ServerRack.PORT[t],""+(ServerRack.PORT[t]*4)};
                case 4 -> new String[]{levels[row],""+ServerRack.SUPPLY[t],""+ServerRack.WATTS[t]};
                case 5 -> new String[]{row+" / "+(4-row),""+(9+18*row),""+(8-row)};
                default -> new String[][]{{"Mini Rack","256","1"},{"Gabinete","Soma RAM","CPU/GPU"}}[row];
            };
            for(int j=0;j<3;j++)label(g,cells[j],new int[]{137,196,253}[j],y,row<0?TEAL:INK);
        }
        int y=topic==6?82:topic==5?106:117;
        g.drawWordWrap(font,Component.literal(NOTES[topic]),137,y,166,INK);
        button(g,137,195,76,"< Anterior",()->compare((topic+TOPICS.length-1)%TOPICS.length),false);
        button(g,220,195,82,"Próxima >",()->compare((topic+1)%TOPICS.length),false);
    }
    boolean rear;
    boolean preview(){return page.recipe==-101||page.recipe==-102;}
    private boolean thermalChapter(){return page.chapter==Guide.chapterOf(Pg25Mixer.ID)||page.chapter==Guide.chapterOf(Pg25Tower.SMALL);}
    private void previewPg(GuiGraphics g){
        boolean mixer=page.recipe==-101;
        label(g,"ILUSTRAÇÕES DO CONCEITO V8",137,12,0xffffc37c);
        button(g,137,29,130,"Misturador de PG25",()->go(new Page(page.chapter,page.item,-101)),mixer);
        button(g,270,29,144,"Torre de refrigeração",()->go(new Page(page.chapter,page.item,-102)),!mixer);
        var texture=net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Nexus.ID,
            "textures/gui/pg25_"+(mixer?"mixer":"cooler")+(rear?1:0)+".png");
        g.blit(texture,137,51,144,108,0f,0f,512,384,512,384);
        button(g,137,164,69,"Frente",()->rear=false,!rear);
        button(g,211,164,70,"Traseira",()->rear=true,rear);
        label(g,mixer?"Mistura":"Resfriamento",289,53,TEAL);
        String lesson=mixer?(rear?"Azul recebe água tratada. Roxo recebe concentrado. Amarelo recebe FE. Verde envia PG25 morno à torre.":
            "O agitador combina 750 mB de água tratada e 250 mB de concentrado para produzir 1.000 mB de PG25 morno."):
            (rear?"O duto duplo envia PG25 frio e traz o retorno quente. A reposição entra no estágio morno. Cada circulação consome 40% do volume.":
            "O radiador resfria o retorno quente até morno. O compressor resfria o morno até frio. Só então o PG25 volta aos racks.");
        g.drawWordWrap(font,Component.literal(lesson),289,69,122,INK);
        String target=mixer?Pg25Mixer.ID:Pg25Tower.SMALL;
        button(g,306,187,108,"Montagem 3D",()->go(new Page(Guide.chapterOf(target),target,-1)),false);
    }
    private void operation(GuiGraphics g){
        label(g,"Operação térmica",137,16,TEAL);
        String instruction=switch(page.item){
            case "pg25_mixer"->"Complete a estrutura de 3×2×2. Coloque o controlador no centro superior frontal. Ligue cada fluido na porta traseira da sua cor e FE na amarela. Abra o painel pela frente.";
            case "pg_mixer"->"Clique com 4 açúcares, depois com 1 bola de slime e 1 redstone. Forneça 250 mB de água tratada e 1.000 FE para obter 250 mB de concentrado. Shift e mão vazia retiram sobras.";
            case "demineralizer"->"Use um balde de água e forneça 2.000 FE. Retire 1.000 mB com o balde vazio. A 25%, com abastecimento contínuo, sai um balde a cada quatro segundos.";
            case Pg25Tower.SMALL,Pg25Tower.MEDIUM,Pg25Tower.LARGE->"Ligue PG25 morno, FE e duto duplo atrás. Abra o painel pela frente. A reserva elétrica dura cerca de 30 s em regime nominal. Mantenha a reposição de PG25.";
            default->"Na torre de produção antiga, 750 mB de água tratada, 250 mB de concentrado e 4.000 FE rendem 1.000 mB de PG25. Retire o fluido pela saída do controlador.";
        };
        g.drawWordWrap(font,Component.literal(instruction),137,34,166,INK);
        label(g,"Painel",137,113,TEAL);
        String panel=Pg25Tower.isTower(page.item)?
            "Passe o mouse sobre FE e tanques. Veja o fluxo no painel. Se estiver zerado, confira o duto, o gabinete e a reposição." :
            "Clique com a mão vazia. Passe o mouse sobre FE e tanques. Auto usa os recursos disponíveis. Pausar conserva os insumos. Saída cheia? Retire o produto.";
        g.drawWordWrap(font,Component.literal(panel),137,127,166,INK);
        button(g,137,195,158,"< Exemplo",()->go(new Page(page.chapter,page.item,-1)),false);
    }
    private void back(){typing=false;query="";resetScene();if(!history.isEmpty())page=history.pop();else page=new Page(0,"",0);}
    private boolean over(int x,int y,int w,int h){return mx>=x && mx<x+w && my>=y && my<y+h;}
    private void label(GuiGraphics g,String s,int x,int y,int color){g.drawString(font,s,x,y,color,false);}
    private void button(GuiGraphics g,int x,int y,int w,String text,Runnable click,boolean selected){
        boolean focus=selected || over(x,y,w,15);
        g.fill(x,y,x+w,y+15,focus?0xff165c59:0xff253746);
        label(g,text,x+4,y+4,focus?0xffffffff:INK);
        links.add(new Link(x,y,w,15,click,ItemStack.EMPTY));
    }
    private void icon(GuiGraphics g,int x,int y,ItemStack stack){
        String id=Guide.key(stack.getItem());
        g.fill(x,y,x+20,y+20,over(x,y,20,20)?0xff48cfbe:0xff445969);
        g.fill(x+1,y+1,x+19,y+19,0xff101c27);
        if(stack.isEmpty())return;
        g.renderItem(stack,x+2,y+2);
        g.renderItemDecorations(font,stack,x+2,y+2);
        links.add(new Link(x,y,20,20,()->visit(id),stack));
    }
    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float delta){
        renderBackground(g,mouseX,mouseY,delta);
        g.pose().pushPose();g.pose().translate(left,top,0);g.pose().scale(zoom,zoom,1);
        links.clear();mx=(int)((mouseX-left)/zoom);my=(int)((mouseY-top)/zoom);
        g.fill(0,0,424,222,0xff405569);
        g.fill(1,1,423,221,PAPER);g.fill(5,5,122,217,0xff111e29);
        g.fill(122,5,126,217,0xff304554);g.fill(126,5,128,217,0xff223341);
        button(g,10,8,107,typing?query+"_":"Buscar...  Ctrl+F",()->{typing=true;find();},typing);
        button(g,10,26,107,"Comparar níveis",()->compare(0),page.recipe<=-2 && page.recipe>=-8);
        g.fill(13,44,113,45,0xffa6ae9f);
        if(typing){
            label(g,results.size()+" resultados",13,48,MUTED);
            for(int i=0;i<7&&i+offset<results.size();i++){
                String id=results.get(i+offset);
                button(g,10,60+i*17,107,font.plainSubstrByWidth(Guide.item(id).getDescription().getString(),99),()->visit(id),false);
            }
        }else{
        int group=page.chapter/7*7;
        for(int i=group;i<Math.min(group+7,Guide.chapters.size());i++){
            int idx=i;
            button(g,10,49+16*(i-group),107,(i+1)+" "+Guide.chapters.get(i).title(),()->go(new Page(idx,"",0)),page.chapter==i);
        }
        button(g,10,163,107,group+7<Guide.chapters.size()?"Mais etapas >":"< Início",()->go(new Page(group+7<Guide.chapters.size()?group+7:0,"",0)),false);
        }
        button(g,10,183,107,"Testar autocraft",()->minecraft.setScreen(new CraftScreen(this)),true);
        button(g,10,200,56,"< Voltar",this::back,false);
        button(g,69,200,47,"Fechar",this::onClose,false);
        var ch=Guide.chapters.get(page.chapter);
        if(!preview()&&(page.recipe!=-1||!supported(page.item)))sidePanel(g);
        if(preview())previewPg(g);
        else if(page.recipe==-100)operation(g);
        else if(page.recipe<=-2)comparison(g,-2-page.recipe);
        else if(page.item.isEmpty()){
            label(g,"ETAPA "+(page.chapter+1)+" / "+Guide.chapters.size(),137,15,TEAL);
            label(g,ch.title(),137,31,INK);
            g.drawWordWrap(font,Component.literal(ch.lesson()),137,48,167,INK);
            label(g,"Abra uma peça",137,132,MUTED);
            int j=0;
            for(String id:ch.keys()){
                if(id.equals("storage_rack")||id.equals("storage_shelf"))continue;
                icon(g,137+(j%6)*27,146+(j/6)*23,Guide.item(id).getDefaultInstance());j++;
            }
            if(page.chapter>0)button(g,137,195,73,"< Anterior",()->go(new Page(page.chapter-1,"",0)),false);
            if(page.chapter+1<Guide.chapters.size())button(g,220,195,82,"Próxima >",()->go(new Page(page.chapter+1,"",0)),false);
        }else{
            var stack=Guide.item(page.item).getDefaultInstance();
            icon(g,137,12,stack);
            g.drawWordWrap(font,stack.getHoverName(),162,14,page.recipe==-1&&supported(page.item)?245:141,TEAL);
            boolean demo=page.recipe<0;
            button(g,137,37,79,"Função",()->go(new Page(page.chapter,page.item,0)),!demo);
            button(g,220,37,82,"Exemplo",()->go(new Page(page.chapter,page.item,-1)),demo);
            if(demo&&supported(page.item)){
                if(thermalChapter())button(g,312,37,102,"Conceito V8",()->go(new Page(page.chapter,page.item,-101)),false);
                else label(g,"MONTAGEM 3D",319,41,TEAL);
                build(g);
            }else{
            String detail=demo?example(page.item):Guide.description(page.item);
            int line=0;
            var lines=font.split(Component.literal(detail),166);
            int stepY=demo?Math.min(9,79/Math.max(1,lines.size())):Math.min(9,62/Math.max(1,lines.size()));
            for(var part:lines){
                g.drawString(font,part,137,56+line*stepY,INK,false);line++;
            }
            if(demo){
                {
                    var path=switch(page.item){
                        case "provider","provider_face"->List.of("drive",page.item,"furnace");
                        case "fabricator"->List.of("drive","provider","fabricator");
                        case "pg_mixer","pg_concentrate"->List.of("demin_water","pg_mixer","pg_concentrate");
                        case "cooling_plant","coolant_pipe","pump","radiator"->List.of("cooling_plant","coolant_pipe","server_rack");
                        case "demineralizer","demin_water"->List.of("generator","demineralizer","demin_water");
                        case "resonant_chip","resonant_shard"->List.of("resonant_shard","circuit_press","resonant_chip");
                        case "circuit_press","etched_board"->List.of("logic","circuit_press","etched_board");
                        case "energy_card_1","energy_card_2","energy_card_3","energy_card_4"->List.of("importer","cable_cat5","exporter");
                        default->List.<String>of();
                    };
                    for(int i=0;i<path.size();i++){
                        icon(g,149+55*i,152,(path.get(i).equals("furnace")?Items.FURNACE:Guide.item(path.get(i))).getDefaultInstance());
                        if(i<2)label(g,"→",178+i*55,158,(System.currentTimeMillis()/600)%2==i?TEAL:MUTED);
                    }
                    if(ThermalProcess.processor(page.item))
                        button(g,137,191,154,"Como operar",()->go(new Page(page.chapter,page.item,-100)),false);
                    else button(g,137,191,154,"Ver etapa completa",()->go(new Page(page.chapter,"",0)),false);
                }
            }else{

            var list=recipes.getOrDefault(page.item,List.of());
            if(page.item.equals("demin_water")){
                label(g,"Desmineralizador",137,118,TEAL);
                icon(g,137,140,net.minecraft.world.item.Items.WATER_BUCKET.getDefaultInstance());
                label(g,"+ 2.000 FE  ->",160,144,INK);
                icon(g,245,140,Guide.item("demin_water").getDefaultInstance());
            }else if(page.item.equals("coolant")||page.item.equals("pg_concentrate")){
                boolean pg=page.item.equals("coolant");
                label(g,pg?"Misturador PG25":"Misturador químico",137,118,TEAL);
                icon(g,137,139,Guide.item(pg?Pg25Mixer.ID:"pg_mixer").getDefaultInstance());
                label(g,pg?"1.000 mB":"250 mB",162,144,INK);
                icon(g,245,139,Guide.item(page.item).getDefaultInstance());
            }else if(Guide.beyondBench(page.item)){
                label(g,"Obtenção",137,131,TEAL);
                button(g,137,151,154,"Ver procedimento",()->go(new Page(page.chapter,page.item,-1)),true);
            }else if(list.isEmpty())g.drawWordWrap(font,Component.literal("Sem receita de bancada disponível nesta instância."),137,125,161,MUTED);
            else{
                var r=list.get(page.recipe).value();
                int cols=r instanceof ShapedRecipe shape?shape.getWidth():3;
                label(g,"Bancada de trabalho",137,118,TEAL);
                int j=0;
                for(var ingredient:r.getIngredients()){
                    var possibilities=ingredient.getItems();
                    int index=possibilities.length==0?0:(int)((System.currentTimeMillis()/1300)%possibilities.length);
                    icon(g,137+j%cols*21,130+j/cols*21,possibilities.length==0?ItemStack.EMPTY:possibilities[index]);j++;
                }
                label(g,"->",205,157,INK);
                icon(g,222,151,r.getResultItem(registries));
                if(list.size()>1)button(g,248,153,55,(page.recipe+1)+"/"+list.size()+" >",()->go(new Page(page.chapter,page.item,(page.recipe+1)%list.size())),false);
                label(g,r instanceof ShapedRecipe?"Respeite a posição dos itens.":"Posição livre na bancada.",137,200,MUTED);
            }
        }
        }
        }
        for(var a:links)if(!a.hover.isEmpty() && over(a.x,a.y,a.w,a.h)){
            g.pose().popPose();g.renderTooltip(font,a.hover,mouseX,mouseY);return;
        }
        g.pose().popPose();
    }
    @Override public boolean mouseClicked(double x,double y,int button){
        if(button==1){back();return true;}
        if(button==0)for(var a:links)if(x>=sx(a.x)&&x<sx(a.x+a.w)&&y>=sy(a.y)&&y<sy(a.y+a.h)){
            a.click.run();return true;
        }
        return super.mouseClicked(x,y,button);
    }
}

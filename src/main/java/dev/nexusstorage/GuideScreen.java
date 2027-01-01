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
    private static final int INK=0xff243541, MUTED=0xff465f64,TEAL=0xff13695d, PAPER=0xffeee9d7;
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
    @Override protected void init(){left=(width-316)/2;top=(height-222)/2;}
    private void go(Page next){
        if(next.equals(page))return;
        if(history.size()==64)history.removeLast();
        history.push(page);page=next;
    }
    boolean operating(){return page.recipe==-100;}
    boolean showing(String id){return page.item.equals(id);}
    private void visit(String id){int i=Guide.chapterOf(id);if(i>=0)go(new Page(i,id,0));}
    private static String example(String id){
        return switch(id){
            case "drive"->"Exemplo: quatro Drives alinhados guardam 32 SSDs. Ligue o cabo no alto à esquerda e conecte a rede a um controlador compacto.";
            case "server_rack"->"Complete um quadrado com o rack no alto à esquerda e três Drives. São 24 baias. Abra com Shift e mão vazia pela frente. Dispensa controlador compacto.";
            case "energy_card_1","energy_card_2","energy_card_3","energy_card_4"->"Bateria → Importador → cabo → Provedor → fornalha elétrica. Instale um cartão em cada ponta. A rede só retira o que a máquina aceita.";
            case "controller"->"Encoste o gerador, o Drive e o terminal em três faces. Coloque carvão no gerador e um SSD no Drive. Guarde pedra no terminal.";
            case "demineralizer"->"Forneça 2.000 FE. Use um balde de água na máquina. Espere um segundo e retire a água tratada com um balde vazio.";
            case "mixing_tower","tower_casing"->"Faça dois anéis de 3×3 com centro vazio. Na base, substitua o meio da frente pelo controlador. Use 750 mB de água tratada e 250 mB de concentrado.";
            case "pg_mixer"->"Para um balde de concentrado, repita a receita quatro vezes. Use um tanque para retirar volumes menores.";
            case "provider","provider_face"->"Encoste uma fornalha já abastecida. Grave o padrão de areia para vidro no modo máquina e peça vidro na rede.";
            case "external"->"Fixe no baú de minério. Ao retirar ferro do terminal, confira o saldo no baú. O ferro fica no baú até a retirada.";
            case "importer"->"Fixe na saída da fornalha. Escolha ferro no filtro. As barras produzidas passam da fornalha para o Drive.";
            case "exporter"->"Fixe no topo de uma fornalha abastecida. Filtre areia e confira se o vidro começa a ser produzido.";
            case "cooling_plant"->"Para quatro radiadores, encoste uma bomba e abasteça com 4.000 mB de PG25. Ligue o tubo à traseira do rack.";
            case "generator"->"Coloque um gerador junto ao controlador e use um carvão. Confira no painel se a reserva de 10.000 FE diminui com o uso.";
            case "terminal","terminal_face"->"Instale um Drive e um SSD. Guarde 16 pedras e retire metade com o botão direito. Para liberar o terminal a um colega, use uma etiqueta com o nome dele. Repita para revogar.";
            case "patterns","patterns_face"->"Deixe um padrão em branco na rede. Abra Padrões, selecione a receita de gravetos pelo JEI ou EMI e grave no provedor.";
            case "mini_rack","compute_basic"->"Instale o servidor Basic no Mini Rack. Adicione um provedor e um Fabricador à rede. Grave tábuas e peça uma fabricação.";
            case "fabricator"->"Coloque o Fabricador ao lado do provedor. Com um tronco no SSD, grave a receita de tábuas e peça quatro unidades.";
            case "compute_shelf"->"No gabinete 2×2, troque um Drive por esta bandeja. Sobram 16 baias e há uma fila de cálculo a mais.";
            case "heat_sink"->"Encaixe atrás do rack com hardware básico. Abra o painel e confira se a cobertura alcança 100%. Se faltar capacidade, passe ao chiller.";
            case "chiller"->"Encoste atrás do rack. Adicione um balde de PG25. Para ampliar, feche um circuito que passe pela bomba e pelo radiador.";
            case "pump"->"Encoste uma bomba na central para operar até quatro radiadores. O quinto precisa da segunda bomba e de mais fluido.";
            case "radiator"->"Acrescente um radiador à central com bomba e abasteça com mais 1.000 mB. Veja a capacidade no painel.";
            case "coolant_pipe"->"Ligue a central à parte traseira do rack por uma linha contínua. Confira no painel se o rack detectou a central.";
            case "link_hub"->"Ligue duas fibras separadas nas laterais da central. Leve cada fibra ao topo de um rack diferente. Não faça ramificações.";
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
        "CPU IV e GPU II liberam 3 vias. Com 2 Fabricators livres, só 2 trabalham. CPU VI com GPU V já atinge 6 vias. A GPU VI mantém esse teto.",
        "Cada NIC tem 4 portas. Com CPU VI e NIC II, o teto é 4 × 32 = 128 canais. Um cabo mais fraco ainda limita seu trecho.",
        "A fonte recebe FE. Some 4 FE/t às quatro peças. No nível VI são 4 + 4 × 256 = 1.028 FE/t internos. Reserve energia extra para resfriar.",
        "Quatro vagas divididas entre capacidade e aceleração. Com 2 de cada, guarde 45 padrões e envie até 6 etapas de bancada por janela, se houver vias e máquinas.",
        "Cada executor livre recebe um pedido. Um rack com uma bandeja aceita dois pedidos. A bandeja tem sua própria fila de 256 etapas e uma via. As memórias ficam separadas."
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
        for(int row=-1;row<(topic==5?5:topic==6?3:6);row++){
            int t=row+1,y=29+t*12;
            if(row%2==0)g.fill(135,y-2,305,y+10,0xffdce2d6);
            String[] cells=row<0?cols:switch(topic){
                case 0 -> new String[]{levels[row],""+ServerRack.CPU[t],""+t};
                case 1 -> new String[]{levels[row],""+ServerRack.MEMORY[t],""+(256*t)};
                case 2 -> new String[]{levels[row],"CPU VI",""+Math.min(6,t+1)};
                case 3 -> new String[]{levels[row],""+ServerRack.PORT[t],""+(ServerRack.PORT[t]*4)};
                case 4 -> new String[]{levels[row],""+ServerRack.SUPPLY[t],""+ServerRack.WATTS[t]};
                case 5 -> new String[]{row+" / "+(4-row),""+(9+18*row),""+(8-row)};
                default -> new String[][]{{"Mini Rack","256","1"},{"Bandeja","256","1"},{"Rack VI","1.536","6"}}[row];
            };
            for(int j=0;j<3;j++)label(g,cells[j],new int[]{137,196,253}[j],y,row<0?TEAL:INK);
        }
        int y=topic==6?82:topic==5?106:117;
        g.drawWordWrap(font,Component.literal(NOTES[topic]),137,y,166,INK);
        button(g,137,195,76,"< Anterior",()->compare((topic+TOPICS.length-1)%TOPICS.length),false);
        button(g,220,195,82,"Próxima >",()->compare((topic+1)%TOPICS.length),false);
    }
    private void operation(GuiGraphics g){
        label(g,"Operação térmica",137,16,TEAL);
        String instruction=switch(page.item){
            case "pg_mixer"->"Clique com 4 açúcares, depois com 1 bola de slime e 1 redstone. Forneça 250 mB de água tratada e 1.000 FE para obter 250 mB de concentrado. Shift e mão vazia retiram sobras.";
            case "demineralizer"->"Use um balde de água e forneça 2.000 FE. Retire 1.000 mB com o balde vazio. A 25%, com abastecimento contínuo, sai um balde a cada quatro segundos.";
            default->"Com dois andares, 750 mB de água tratada, 250 mB de concentrado e 4.000 FE rendem 1.000 mB de PG25. Circuito só mostra os estágios. Os dutos de retorno ainda estão em desenvolvimento.";
        };
        g.drawWordWrap(font,Component.literal(instruction),137,34,166,INK);
        label(g,"Painel",137,113,TEAL);
        g.drawWordWrap(font,Component.literal("Clique com a mão vazia. Passe o mouse sobre FE e tanques. Auto usa os recursos disponíveis. Pausar conserva os insumos. Saída cheia? Retire o produto."),137,127,166,INK);
        button(g,137,195,158,"< Exemplo",()->go(new Page(page.chapter,page.item,-1)),false);
    }
    private void back(){if(!history.isEmpty())page=history.pop();else page=new Page(0,"",0);}
    private boolean over(int x,int y,int w,int h){return mx>=x && mx<x+w && my>=y && my<y+h;}
    private void label(GuiGraphics g,String s,int x,int y,int color){g.drawString(font,s,x,y,color,false);}
    private void button(GuiGraphics g,int x,int y,int w,String text,Runnable click,boolean selected){
        boolean focus=selected || over(x,y,w,15);
        g.fill(x,y,x+w,y+15,focus?TEAL:0xffd6d7c9);
        label(g,text,x+4,y+4,focus?0xffffffff:INK);
        links.add(new Link(x,y,w,15,click,ItemStack.EMPTY));
    }
    private void icon(GuiGraphics g,int x,int y,ItemStack stack){
        String id=Guide.key(stack.getItem());
        g.fill(x,y,x+20,y+20,over(x,y,20,20)?0xff8fcdbb:0xffc8cbbc);
        g.fill(x+1,y+1,x+19,y+19,0xffe0dfd0);
        if(stack.isEmpty())return;
        g.renderItem(stack,x+2,y+2);
        g.renderItemDecorations(font,stack,x+2,y+2);
        links.add(new Link(x,y,20,20,()->visit(id),stack));
    }
    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float delta){
        renderBackground(g,mouseX,mouseY,delta);
        g.pose().pushPose();g.pose().translate(left,top,0);
        links.clear();mx=mouseX-left;my=mouseY-top;
        g.fill(0,0,316,222,0xff16272d);
        g.fill(4,4,312,218,PAPER);g.fill(5,5,122,217,0xffdfe0d2);
        g.fill(122,5,126,217,0xffbebfaf);g.fill(126,5,128,217,0xfffcf8e9);
        label(g,"N E X U S",14,15,TEAL);button(g,10,26,107,"Comparar níveis",()->compare(0),page.recipe<=-2 && page.recipe!=-100);
        g.fill(13,44,113,45,0xffa6ae9f);
        int group=page.chapter/7*7;
        for(int i=group;i<Math.min(group+7,Guide.chapters.size());i++){
            int idx=i;
            button(g,10,49+16*(i-group),107,(i+1)+" "+Guide.chapters.get(i).title(),()->go(new Page(idx,"",0)),page.chapter==i);
        }
        button(g,10,163,107,group+7<Guide.chapters.size()?"Mais etapas >":"< Início",()->go(new Page(group+7<Guide.chapters.size()?group+7:0,"",0)),false);
        button(g,10,183,107,"Testar autocraft",()->minecraft.setScreen(new CraftScreen(this)),true);
        button(g,10,200,56,"< Voltar",this::back,false);
        button(g,69,200,47,"Fechar",this::onClose,false);
        var ch=Guide.chapters.get(page.chapter);
        if(page.recipe==-100)operation(g);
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
            g.drawWordWrap(font,stack.getHoverName(),162,14,141,TEAL);
            boolean demo=page.recipe<0;
            button(g,137,37,79,"Função",()->go(new Page(page.chapter,page.item,0)),!demo);
            button(g,220,37,82,"Exemplo",()->go(new Page(page.chapter,page.item,-1)),demo);
            String detail=demo?example(page.item):Guide.description(page.item);
            int line=0;
            var lines=font.split(Component.literal(detail),166);
            int stepY=demo?Math.min(9,79/Math.max(1,lines.size())):Math.min(9,62/Math.max(1,lines.size()));
            for(var part:lines){
                g.drawString(font,part,137,56+line*stepY,INK,false);line++;
            }
            if(demo){
                if(page.item.equals("drive")||page.item.equals("server_rack")||page.item.equals("mixing_tower")||page.item.equals("tower_casing")){
                    boolean tower=page.item.equals("mixing_tower")||page.item.equals("tower_casing");
                    int count=tower?9:4;
                    int step=(int)((System.currentTimeMillis()/650)%(count+4));
                    for(int i=0;i<count;i++){
                        if(tower&&i==4)continue;
                        String id=tower?(i==7?"mixing_tower":"tower_casing"):(i==0&&page.item.equals("server_rack")?"server_rack":"drive");
                        int cols=tower?3:2;
                        icon(g,139+i%cols*21,138+i/cols*21,i<=step?Guide.item(id).getDefaultInstance():ItemStack.EMPTY);
                    }
                    label(g,tower?"Base · topo":"Frente · 2×2",209,151,TEAL);
                    label(g,tower?"Centro livre":"Alinhe as faces",209,165,MUTED);
                    if(tower)button(g,205,181,98,"Como operar",()->go(new Page(page.chapter,page.item,-100)),false);
                }else {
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
                label(g,pg?"Torre PG25":"Misturador químico",137,118,TEAL);
                icon(g,137,139,Guide.item(pg?"mixing_tower":"pg_mixer").getDefaultInstance());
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
        for(var a:links)if(!a.hover.isEmpty() && over(a.x,a.y,a.w,a.h)){
            g.pose().popPose();g.renderTooltip(font,a.hover,mouseX,mouseY);return;
        }
        g.pose().popPose();
    }
    @Override public boolean mouseClicked(double x,double y,int button){
        if(button==1){back();return true;}
        if(button==0)for(var a:links)if(x>=left+a.x && x<left+a.x+a.w && y>=top+a.y && y<top+a.y+a.h){
            a.click.run();return true;
        }
        return super.mouseClicked(x,y,button);
    }
}

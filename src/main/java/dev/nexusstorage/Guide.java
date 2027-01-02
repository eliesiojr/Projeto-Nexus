package dev.nexusstorage;

import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import dev.nexusstorage.core.DiskPolicy;

final class Guide {
    record Chapter(String title,String lesson,List<String> keys){}
    static Chapter chapter(String title,String lesson,String ids){
        return new Chapter(title,lesson,List.of(ids.split(" ")));
    }
    static final List<Chapter> chapters=List.of(
        chapter("Primeira rede","Faça o processador lógico. Encoste o gerador, o Drive e o terminal em faces diferentes do controlador. Use carvão no gerador. Instale um SSD de 1K e guarde uma pilha pelo terminal.",
            "manual logic controller generator drive terminal case core_1k ssd_1k"),
        chapter("Cabos e canais","Um canal mantém um aparelho conectado. Cada trecho divide sua capacidade entre os aparelhos que passam por ele. Quatro terminais ocupam todo o cobre. Um cabo melhor ainda depende do limite do controlador.",
            "cable_copper cable_cat5 cable_cat6 cable_cat7 cable_cat8 cable_fiber cable_advanced cable_quantum analyzer smart_module"),
        chapter("Baús e terminais","Agache e coloque o módulo na face de um baú. Ligue o lado exposto à rede. Escolha acesso externo para manter os itens no baú. Para copiar o estoque para os SSDs esvaziando o baú, use o importador.",
            "external importer exporter terminal_face patterns_face fluid_ssd chemical_ssd capacity_card acceleration_card fluid_card chemical_card"),
        chapter("Fabricação","Instale o servidor no Mini Rack. Conecte o provedor e encoste nele o Fabricator. Guarde um tronco e dois padrões vazios. Ensine tábuas e gravetos pelo terminal de padrões e peça gravetos. Sobram duas tábuas.",
            "calculation engineering mini_rack compute_basic provider provider_face fabricator blank_pattern patterns encoded_pattern"),
        chapter("Novos materiais","Prepare ligas e cristais para os níveis superiores. Junte circuitos e cerâmica para o núcleo quântico. Guarde a estrela do Nether para a matriz do último nível. Abra cada peça para seguir a cadeia de ingredientes.",
            "alloy crystal photonic ceramic quantum singular"),
        chapter("Núcleos","Desmonte apenas um SSD vazio pelo ícone de picareta do Drive. Separe três núcleos do mesmo nível para fazer o próximo. Reaproveite a carcaça e adicione o núcleo novo.",
            "core_4k core_16k core_64k core_256k core_1m core_4m core_16m core_64m core_256m"),
        chapter("Energia FE","Instale um cartão no importador da bateria e outro no exportador ou provedor da máquina. Um cabo de dados liga os dois. Alimente o rack separadamente. Shift e mão vazia retiram o cartão.",
            "energy_card_1 energy_card_2 energy_card_3 energy_card_4"),
        chapter("Troca de SSD","Abra o Drive. Selecione a origem laranja e depois o destino verde. Confira o papel e confirme no botão verde. O excedente fica na origem. Para ejetar, use Shift e clique na baia.",
            "ssd_4k ssd_16k ssd_64k ssd_256k ssd_1m ssd_4m ssd_16m ssd_64m ssd_256m"),
        chapter("Servidores","Instale CPU e RAM em posições frontais distintas. A GPU é opcional. Atrás, instale uma NIC no controlador e até duas fontes na fileira inferior. Ligue FE e refrigere.",
            "server_rack heat_sink chiller pump radiator coolant_pipe data_switch link_hub cooling_plant"),
        chapter("CPU e RAM","CPUs somam canais e vias, RAMs somam 256 etapas por nível, GPUs somam vias até o limite da CPU. Uma fila por gabinete. NIC, fontes e calor limitam os recursos.",
            "cpu_1 cpu_2 cpu_3 cpu_4 cpu_5 cpu_6 ram_1 ram_2 ram_3 ram_4 ram_5 ram_6"),
        chapter("GPU e NIC","DATA: duas tomadas no topo e duas atrás na primeira fileira. LINK: à esquerda, sob o 2×2 ou atrás da fileira inferior do 2×3. Use fibra exclusiva.",
            "gpu_1 gpu_2 gpu_3 gpu_4 gpu_5 gpu_6 nic_1 nic_2 nic_3 nic_4 nic_5 nic_6"),
        chapter("Gabinetes","Monte 2×2 ou 2×3 com o rack no alto à esquerda. Abra a frente com Shift e mão vazia. Cada posição aceita até oito SSDs ou um módulo CPU, RAM ou GPU. Tipos podem se repetir.",
            "compute_shelf storage_rack storage_shelf"),
        chapter("Mistura de PG25","Use água tratada e concentrado no misturador 3×2×2 para obter PG25 morno. Leve a saída à tomada verde de reposição da torre em V.",
            "demineralizer demin_water pg_mixer pg_concentrate tower_casing mixing_tower pg25_mixer pg25_casing pg25_water_port pg25_concentrate_port pg25_output_port pg25_energy_port"),
        chapter("Acesso sem fio","Clique no terminal da rede com o portátil para vincular. Use no ar para abrir. A rede e o terminal precisam estar carregados.",
            "wireless_terminal range_booster dimensional_relay"),
        chapter("Fontes","As fontes somam o teto interno. Ligue FE externo à tomada amarela à direita, sob o 2×2 ou atrás da fileira inferior do 2×3. Esquerda e direita são vistas da frente.",
            "psu_1 psu_2 psu_3 psu_4 psu_5 psu_6"),
        chapter("Automação","Ligue o cabo por trás. Clique na máquina com a amostra e abra o painel com mão vazia. A seta aponta para a frente de trabalho.","formation_plane annihilation_plane stock_interface level_emitter"),
        chapter("Ressonância","Procure matrizes nas ilhas externas do End. Libere espaço ao redor para cultivar cristais. Use fragmentos na prensa para o último nível.","circuit_press etched_board resonant_shard resonant_crystal resonant_matrix matrix_extractor resonant_chip"),
        chapter("Torres PG25","Ligue o duto duplo da torre a uma das duas tomadas traseiras na segunda fileira do gabinete. A torre tem cerca de 30 s de reserva elétrica em regime nominal, com reposição de PG25.",
            "pg25_tower_small pg25_tower_medium pg25_tower_large pg25_tower_casing pg25_tower_makeup pg25_tower_energy pg25_tower_dual pg25_dual_pipe coolant")
    );
    static List<String> keys(){return chapters.stream().flatMap(c->c.keys.stream()).toList();}
    static Item item(String key){return BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(Nexus.ID,key));}
    static String key(Item item){var id=BuiltInRegistries.ITEM.getKey(item);return id.getNamespace().equals(Nexus.ID)?id.getPath():"";}
    static int chapterOf(String key){
        for(int i=0;i<chapters.size();i++)if(chapters.get(i).keys.contains(key))return i;
        return -1;
    }
    static boolean beyondBench(String id){
        return Set.of("resonant_shard","resonant_matrix","resonant_crystal","resonant_chip","etched_board","storage_shelf","storage_rack","encoded_pattern","demin_water","coolant","pg_concentrate").contains(id);
    }
    static String description(String id){
        int slot=ServerRack.index(id);
        if(slot>=0){
            int t=id.charAt(id.length()-1)-'0';
            return switch(slot){
                case 0->"Até "+ServerRack.CPU[t]+" canais por servidor.";
                case 1->ServerRack.MEMORY[t]+" GB de RAM. Necessária para inicializar.";
                case 2->"GPU opcional. Libera uma via adicional por nível, limitada pela CPU e pelos fabricadores disponíveis.";
                case 3->"Quatro portas DATA de "+ServerRack.PORT[t]+" canais cada.";
                default->"Suporta até "+ServerRack.SUPPLY[t]+" FE/t de carga interna.";
            }+(slot<4?" Consome "+ServerRack.WATTS[t]+" FE/t.":"");
        }
        if(id.startsWith("ssd_") || id.startsWith("core_")){
            int tier=Arrays.asList(Nexus.SIZES).indexOf(id.split("_")[1]);
            var p=DiskPolicy.tier(tier);
            return id.startsWith("ssd_")?"Instale no Drive modular. Aceita até "+p.maxTypes()+" tipos. Cada tipo usa "+p.bytesPerType()+" bytes e cada grupo de oito itens ocupa mais um byte. Itens com atributos diferentes contam separadamente.":
                "Combine com uma carcaça para montar o SSD de "+Nexus.SIZES[tier].toUpperCase(Locale.ROOT)+". "+(tier==9?"Último nível. Exige a matriz singular.":"Três destes entram na receita do núcleo de "+Nexus.SIZES[tier+1].toUpperCase(Locale.ROOT)+".");
        }
        if(id.startsWith("cable_")){
            int n=4<<chapters.get(1).keys.indexOf(id);
            return "Transporta até "+n+" canais. Clique no chão ou na parede para fixar. Use um corante para marcar o trecho. A cor identifica o caminho e permite ligar trechos de cores diferentes.";
        }
        return switch(id){
            case "formation_plane"->"Coloca um bloco simples do SSD no espaço livre à frente. Selecione um bloco com clique direito. O dono deve estar online na dimensão.";
            case "annihilation_plane"->"Recolhe blocos simples que soltam a própria amostra e dispensam ferramenta. Exige dono online e espaço no SSD.";
            case "stock_interface"->"Mantém o estoque no inventário à frente. Clique com uma amostra. Ajuste a meta e habilite fabricação no painel.";
            case "level_emitter"->"Emite nível 15 quando o total da amostra nos SSDs atinge o limite. Ligue a saída à sua automação.";
            case "circuit_press"->"Ligue FE. Clique com um circuito lógico para gravar uma placa ou com fragmento para produzir um chip ressonante.";
            case "etched_board"->"Grave um circuito lógico na prensa por 4.000 FE. Esta placa entra no núcleo quântico.";
            case "resonant_chip"->"Use um fragmento na prensa com 16.000 FE para fabricar o chip da singularidade.";
            case "resonant_matrix"->"Matriz cultivável das ilhas do End. Mantenha faces expostas. Só o extrator Nexus permite recolher a matriz.";
            case "resonant_crystal"->"Cresce em faces livres da matriz. A mineração rende fragmentos. Deixe espaço para novos cristais.";
            case "resonant_shard"->"Minere os cristais ao redor da matriz. Processe um fragmento por vez na prensa.";
            case "matrix_extractor"->"Clique com o botão direito na matriz para movê-la. Durabilidade de 16 extrações.";
            case "storage_rack"->"Modelo antigo. Use o Drive modular para novos gabinetes.";
            case "storage_shelf","compute_shelf"->"Até oito SSDs ou um módulo CPU, RAM ou GPU. As linhas abaixo do módulo integram sua carcaça. Módulos repetidos somam recursos no controlador.";
            case "manual"->"Use o livro para abrir o guia. Escolha um capítulo e clique em um ícone. Na receita, clique nos ingredientes Nexus para ver como produzi-los. Voltar retorna à página anterior.";
            case "logic"->"Primeiro circuito da rede. Faça cinco para o controlador, o Drive, o terminal e o núcleo de 1K. Comece juntando quartzo, ouro e redstone.";
            case "analyzer"->"Clique em um aparelho ou cabo para medir os canais locais e os canais da rede. Também mostra a carga do controlador.";
            case "smart_module"->"Use em um cabo para ver a ocupação ao olhar para ele. Use o analisador agachado para retirar o módulo. A cor e o cartão de energia são preservados.";
            case "controller"->"Distribui 16 canais e recebe energia FE. Use um por rede. Se dois controladores se tocarem pelo cabo, separe as redes.";
            case "energy_card_1","energy_card_2","energy_card_3","energy_card_4"->"Instale na face. Limite compartilhado de "+EnergyRoute.rate(item(id).getDefaultInstance())+" FE/t. O armazenamento externo permite inverter o fluxo. Cartões no cabo ainda alimentam o controlador.";
            case "generator"->"Abra com a mão vazia. Encoste no controlador ou use cabos com cartões. Clique com carvão ou carvão vegetal para adicionar 10.000 FE por unidade. Reabasteça quando os terminais desligarem.";
            case "drive"->"Instale até oito SSDs. Num gabinete com rack, a posição também pode receber um módulo CPU, RAM ou GPU no lugar dos SSDs. Para agrupar só Drives, alinhe duas colunas e ligue dados no alto à esquerda.";
            case "terminal","terminal_face"->"Na Rede, clique para retirar e clique de novo para guardar. O botão direito pega metade. Shift + clique guarda a pilha do inventário. Use o botão do meio para pedir."+(id.endsWith("face")?" Versão fina de face.":"");
            case "case"->"Invólucro reutilizável. No Drive, escolha um SSD vazio e confirme duas vezes na picareta. Deixe dois espaços no inventário para a carcaça e o núcleo.";
            case "external"->"Os dois contatos permitem consultar e retirar itens do baú sem ocupar bytes no SSD. Se o baú for removido, seu conteúdo deixa de aparecer na rede.";
            case "importer"->"Abra com a mão vazia. No filtro, clique com o esquerdo para importar o item ou com o direito para importar o conteúdo do tanque ou balde. Mão vazia limpa.";
            case "exporter"->"Envia à face vizinha. Clique no filtro com o direito para escolher o conteúdo do recipiente ou com o esquerdo para escolher o item. Sem filtro não exporta.";
            case "calculation"->"Circuito de quatro células. Use para montar o servidor de cálculo que será instalado no Mini Rack.";
            case "engineering"->"Circuito com aletas de cobre. Separe três para o terminal de padrões, o provedor e o Fabricator. Cada um exige um diamante.";
            case "mini_rack"->"Instale o servidor de cálculo com o botão direito. O conjunto usa dois canais. Agache e clique com a mão vazia para abrir a porta. Consulte o rack para ver a etapa atual.";
            case "compute_basic"->"Ocupa as seis unidades do Mini Rack. Planeja a sequência de produção com as receitas ensinadas. O Fabricator ou a fornalha executa o trabalho.";
            case "provider_face"->"Fixe os contatos na máquina e conecte o cabo à tomada traseira. As laterais não recebem dados. Use o mesmo padrão e cartão de energia do provedor em bloco.";
            case "provider"->"Use o repetidor no painel para bloquear envio se ocupado. Instale cartões de espaço ou aceleração. Shift retira o último. No padrão, Ctrl + clique escolhe face e Alt + roda escolhe slot.";
            case "wireless_terminal"->"Vincule ao terminal de bloco ou de face. Alcance inicial de 32 blocos. Mantenha o dispositivo na mão.";
            case "range_booster"->"Encoste no terminal vinculado. Cada amplificador ativo soma 32 blocos de alcance.";
            case "dimensional_relay"->"Encoste no terminal vinculado para acessar de outra dimensão. O destino precisa estar carregado.";
            case "fabricator"->"Prensa de bancada automática. Encoste no provedor e ligue à rede. Para uma primeira experiência, ensine tábuas e peça uma execução com um tronco no SSD.";
            case "fluid_card","chemical_card"->"Clique com o cartão no importador, exportador ou armazenamento externo. Libera "+(id.equals("fluid_card")?"fluidos":"químicos do Mekanism")+". Shift com mão vazia retira o cartão.";
            case "capacity_card"->"Expande o filtro em 18 posições por cartão. Instale em um dos quatro espaços do importador ou exportador. Limpe os filtros excedentes para remover.";
            case "acceleration_card"->"Aumenta o limite de 1 para 8, 32, 64 ou 96 itens por operação. Também acelera fluidos e químicos. Divide as quatro vagas com a capacidade.";
            case "fluid_ssd"->"Instale em uma baia do Drive. Guarda até 64.000 mB de um fluido. Abra a gota na Rede e use um recipiente. Shift + clique na baia ejeta o SSD.";
            case "chemical_ssd"->"Instale em uma baia do Drive. Guarda até 64.000 mB de um químico do Mekanism. Abra a molécula na Rede. Shift + clique na baia ejeta o SSD.";
            case "encoded_pattern"->"Guarda uma receita. Coloque no campo de saída para consultar ou na lista de padrões para instalar. Uma cópia custa um padrão em branco.";
            case "blank_pattern"->"Cada receita ensinada gasta um padrão em branco. O terminal procura primeiro nos SSDs e depois no seu inventário. Uma fabricação desta receita rende dois padrões.";
            case "patterns","patterns_face"->"Use + no JEI ou EMI ou arraste itens para a grade. A seta grava a receita no provedor. Clique na saída de padrão para levar uma cópia no cursor.";
            case "alloy"->"Barras condutoras para fabricar cerâmica e reforçar o cabo CAT 8. Reserve ouro e cobre antes de ampliar a rede.";
            case "crystal"->"Material para o circuito fotônico e a matriz singular. Use fragmentos de ametista, pó de pedra luminosa e redstone.";
            case "photonic"->"Placa com duas trilhas ópticas. Permite fabricar a primeira fibra e entra no núcleo quântico.";
            case "ceramic"->"Placas isolantes para a fibra avançada e o núcleo quântico. Prepare gelo compactado e fragmentos de prismarinho.";
            case "quantum"->"Componente para a fibra quântica e o núcleo de 64M. Reserve quatro unidades para a matriz singular.";
            case "singular"->"Última etapa dos materiais. Combine a matriz com três núcleos de 64M para montar o núcleo de 256M. Depois encaixe em uma carcaça.";
            case "server_rack"->"Controlador no alto à esquerda do 2×2 ou 2×3. Sua bandeja também aceita até oito SSDs ou um módulo CPU, RAM ou GPU. Atrás: NIC no controlador e até duas fontes na fileira inferior.";
            case "link_hub"->"Até quatro racks. Ligue uma fibra sem ramificações de cada lateral da central à tomada LINK roxa de cada gabinete.";
            case "data_switch"->"Entrada na traseira. Divide até 512 canais entre as outras faces. Use um switch por caminho.";
            case "heat_sink"->"Encaixe diretamente em uma tomada térmica traseira da segunda fileira. Dissipa 96. Use um por servidor.";
            case "chiller"->"Encaixe em uma tomada térmica traseira da segunda fileira. Com refrigerante dissipa 384 ou 1200 em anel. Drene com um balde.";
            case "pump","radiator","coolant_pipe"->"Na central, encoste os módulos e ligue o tubo a uma tomada térmica traseira. No chiller local, feche um anel com bomba e radiador.";
            case "cooling_plant"->"Ligue o tubo térmico ao rack. Abasteça com 1.000 mB por radiador. Até 16 radiadores e quatro por bomba.";
            case "demineralizer"->"Conecte água e energia. Produz 1.000 mB de água tratada por segundo por 2.000 FE.";
            case "demin_water"->"Água do desmineralizador. Alimente o misturador químico e o misturador PG25. Na central antiga, dissipa 720 por radiador.";
            case Pg25Tower.SMALL,Pg25Tower.MEDIUM,Pg25Tower.LARGE->{
                var size=Pg25Tower.layout(id);
                yield "Torre em V: "+size.w()+" × "+size.depth()+" × "+size.h()+" (L × P × A). Complete a estrutura vazada e conecte PG25 morno, FE e duto duplo pelas tomadas traseiras.";
            }
            case Pg25Tower.CASING->"Carcaça da torre em V; revela o trecho do modelo ao formar.";
            case Pg25Tower.MAKEUP->"Entrada traseira de reposição PG25.";
            case Pg25Tower.ENERGY->"Entrada traseira de FE.";
            case Pg25Tower.DUAL->"Tomada traseira para ida fria e retorno quente, em duto duplo.";
            case Pg25Tower.PIPE->"Duto de duas vias isoladas, ligado à torre e aos gabinetes.";
            case "pg25_mixer"->"Monte 3×2×2: controlador no centro superior frontal; 7 carcaças e 4 portas traseiras. 750 mB tratados + 250 mB concentrado + 4.000 FE por lote.";
            case "pg25_casing"->"Preencha os sete espaços sem controlador ou porta; todas as peças devem apontar para a mesma frente.";
            case "pg25_water_port"->"Entrada de água tratada: esquerda inferior, vista pela frente.";
            case "pg25_concentrate_port"->"Entrada de concentrado: direita inferior, vista pela frente.";
            case "pg25_output_port"->"Saída de PG25: centro inferior traseiro.";
            case "pg25_energy_port"->"Entrada FE: centro superior traseiro.";
            case "pg_mixer"->"4 açúcares, 1 slime, 1 redstone e 250 mB de água tratada geram 250 mB de concentrado por 1.000 FE.";
            case "pg_concentrate"->"Produza no misturador químico. Leve à porta roxa do misturador PG25. A torre de produção antiga recebe no controlador.";
            case "tower_casing"->"Faça anéis 3×3 com centro vazio. Substitua o meio de uma lateral da base pelo controlador voltado para fora.";
            case "mixing_tower"->"Torre de produção antiga. Monte 2 a 6 andares. Cada andar acima da base libera 1.000 mB/s. Ligue FE e os dois fluidos no controlador.";
            case "coolant"->"Produza 1.000 mB de PG25 de reposição com 750 mB de água tratada, 250 mB de concentrado e 4.000 FE no misturador PG25.";
            default->throw new IllegalArgumentException(id);
        };
    }
}

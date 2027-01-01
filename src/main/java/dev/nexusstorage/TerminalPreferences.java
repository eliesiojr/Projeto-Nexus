package dev.nexusstorage;

import java.util.Properties;
import java.nio.file.Files;
import net.neoforged.fml.loading.FMLPaths;

final class TerminalPreferences {
    static final int SORT=0,VIEW=1,SOURCE=2,DIRECTION=3,SIZE=4,THEME=5,SEARCH=6,
        REMEMBER=7,FOCUS=8,SYNC=9,CLEAR=10,PIN=11,NOTIFY=12,RETURN=13;
    static final String[] names={"Ordenar por","Exibir","Origem","Ordem","Altura da rede","Tema","Pesquisa",
        "Lembrar última busca","Focar busca ao abrir","Sincronizar busca","Limpar busca externa ao abrir",
        "Fixar último pedido","Avisar ao concluir","Ao fechar a bancada"};
    private static final String[] keys={"sort","view","source","reverse","height","light","external",
        "remember","focus","sync","clearExternal","pin","notify","return"};
    private static final String[][] choices={{"Rede","Nome","Quantidade","Mod"},{"Todos","Em estoque","Fabricáveis"},
        {"Todas","SSDs","Externa"},{"Normal","Inversa"},{"Normal","Compacta","Máxima","4 linhas","5 linhas"},{"Escuro","Claro"},
        {"Nexus","Externa"},{"Não","Sim"},{"Não","Sim"},{"Não","Sim"},{"Não","Sim"},{"Não","Sim"},{"Não","Sim"},{"Inventário","Rede"}};
    static String lastQuery="";
    private final int[] values=new int[keys.length];
    private final java.nio.file.Path file=FMLPaths.CONFIGDIR.get().resolve("nexus-terminal.properties");
    TerminalPreferences(){
        if(System.getenv("NEXUS_TERMINAL_TEST")!=null || !Files.exists(file))return;
        var data=new Properties();
        try(var in=Files.newInputStream(file)){
            data.load(in);
            for(int i=0;i<keys.length;i++){
                int v=data.getProperty(keys[i],"0").charAt(0)-'0';
                if(v>=0 && v<choices[i].length)values[i]=v;
            }
        }catch(Exception e){System.err.println("Nexus · Preferências do terminal inválidas "+e);}
    }
    boolean on(int i){return values[i]!=0;}
    String label(int i){return choices[i][values[i]];}
    void cycle(int key,int button){
        values[key]=Math.floorMod(values[key]+(button==1?-1:1),choices[key].length);
        if(!on(REMEMBER))lastQuery="";
        if(System.getenv("NEXUS_TERMINAL_TEST")!=null)return;
        var data=new Properties();
        for(int i=0;i<keys.length;i++)data.setProperty(keys[i],""+values[i]);
        try(var out=Files.newOutputStream(file)){data.store(out,"Nexus");}
        catch(java.io.IOException e){System.err.println("Nexus · Falha ao salvar preferências "+e);}
    }
    int packet(int maxRows){
        int lines=Math.min(maxRows,switch(values[SIZE]){case 1->2;case 2->maxRows;case 3->4;case 4->5;default->3;});
        return values[SORT]|values[VIEW]<<2|values[SOURCE]<<4|values[DIRECTION]<<6|values[PIN]<<7
            |values[NOTIFY]<<8|values[RETURN]<<9|(lines-2)<<10;
    }
}

package dev.nexusstorage;

import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;

final class CraftScreen extends Screen {
    private final Screen parent;
    private static CraftDemo training(){
        var d=new CraftDemo();
        d.saved.addAll(d.preview().fresh());
        return d;
    }
    CraftDemo demo=training();
    private CraftDemo.Plan plan=demo.preview();
    private final List<Hit> hits=new ArrayList<>();
    private record Hit(int x,int y,int w,int h,Runnable action){}
    private static final String[] TABS={"Rede","Craft","Padrões","Fila"};
    int page=3;
    private EditBox search;
    private int filter;
    private final ItemStack[] bag=new ItemStack[36];
    private final Map<Integer,Item> visibleItems=new HashMap<>();
    PatternDraft draft;
    private final Deque<CraftDemo.Recipe> trail=new ArrayDeque<>();
    CraftDemo.Recipe viewed;
    private int returnPage;
    private boolean returnLibrary;
    private void inspect(CraftDemo.Recipe recipe){
        if(recipe==null){say("Sem receita no catálogo");return;}
        if(!recipe.source().isEmpty()){openViewer(recipe);return;}
        if(viewed!=null)trail.push(viewed);
        else {returnPage=page;returnLibrary=library;}
        viewed=recipe;page=5;focusAmount();
    }
    private void closeView(){
        if(!trail.isEmpty()){viewed=trail.pop();return;}
        viewed=null;page=returnPage;library=returnLibrary;focusAmount();
    }
    private void readOnly(){
        var r=viewed;
        int position=new ArrayList<>(demo.saved).indexOf(r);
        var variants=demo.saved.stream().filter(option->option.item()==r.item() && option.source().isEmpty()).toList();
        label(13,49,"Consulta de padrão",mint);
        icon(14,63,r.item(),r.yieldCount());
        wrap(39,66,131,CraftDemo.name(r.item()),text);
        var layout=new PatternDraft(demo,r).grid;
        for(int i=0;i<9;i++){
            int x=17+i%3*21,y=92+i/3*21;
            Item t=layout[i];
            if(t==null)bevel(x,y,20,20,base,true);
            else{
                icon(x,y,t,1);
                if(demo.book.containsKey(t)){
                    rect(x+1,y+1,4,3,mint);
                    if(hover(x,y,20,20))hint="Ver padrão de "+CraftDemo.name(t);
                    hits.add(new Hit(x,y,20,20,()->{
                        var next=demo.book.get(t);
                        if(returnPage==4)for(var step:demo.history.get(historyIndex).steps())
                            if(step.recipe().item()==t)next=step.recipe();
                        inspect(next);
                    }));
                }
            }
        }
        label(90,118,"->",mint);icon(113,113,r.item(),r.yieldCount());
        if(r.furnace()){icon(113,89,Items.COAL,1);label(86,140,"Combustível",sub);}
        wrap(13,162,152,"Clique nos itens com marca verde.",sub);
        button(13,185,152,trail.isEmpty()?"< Voltar":"< Padrão anterior",false,this::closeView);
        label(187,49,r.machine(),mint);
        if(position>=0){
            label(187,66,"Provedor "+(1+position/9),text);
            label(187,79,"Posição "+(1+position%9)+" / 9",text);
            label(187,95,"Gravado",mint);
        }else wrap(187,66,111,returnPage==4?"Histórico. Esta versão não está gravada.":"Receita disponível. Ainda sem padrão gravado.",warn);
        if(!variants.isEmpty() && (variants.size()>1 || position<0))
            button(186,114,115,"Ver outro salvo",false,()->viewed=variants.get((variants.indexOf(r)+1)%variants.size()));
        if(position<0){
            button(186,142,115,"Salvar padrão",true,demo.active()?null:()->{
                if(new PatternDraft(demo,r).apply(true)){refresh();say("Padrão instalado");}
                else say("Falta padrão em branco");
            });
            button(186,163,115,"Ajustar receita",false,demo.active()?null:this::editViewed);
        }else{
            button(186,142,115,"Editar padrão",false,demo.active()?null:this::editViewed);
            button(186,163,115,"Novo a partir dele",false,demo.active()?null:()->{editViewed();copyOnly=true;});
        }
        if(position>=0)button(186,183,115,"Ir ao provedor",false,()->{provider=position/9;selectedSlot=position%9;nav(6);});
        else label(187,190,"Custo: 1 em branco",sub);
    }
    private boolean copyOnly;
    private CraftDemo.Recipe editingView;
    private void editViewed(){
        editingView=viewed;viewed=null;
        draft=new PatternDraft(demo,editingView);
        page=1;library=true;copyOnly=false;replacement=null;focusAmount();
    }
    private boolean resumeView(CraftDemo.Recipe result){
        if(editingView==null)return false;
        viewed=result!=null && result.item()==editingView.item()?result:editingView;
        editingView=null;draft=null;replacement=null;copyOnly=false;
        refresh();page=5;focusAmount();return true;
    }
    private int provider,selectedSlot,stepPage,historyPage;
    private void providers(){
        var slots=new ArrayList<>(demo.saved);
        int count=Math.max(1,(slots.size()+8)/9);
        provider=Math.min(provider,count-1);
        label(13,49,"Provedores da rede",mint);
        button(13,64,24,"<",false,provider>0?()->{provider--;selectedSlot=0;}:null);
        mid(38,68,105,"Provedor "+(provider+1),text);
        button(144,64,24,">",false,provider+1<count?()->{provider++;selectedSlot=0;}:null);
        for(int i=0;i<9;i++){
            int k=provider*9+i,x=13+i%3*22,y=89+i/3*22,idx=i;
            if(k>=slots.size()){bevel(x,y,20,20,base,true);continue;}
            var recipe=slots.get(k);icon(x,y,recipe.item(),recipe.yieldCount());
            if(i==selectedSlot)rect(x+1,y+18,18,2,mint);
            hits.add(new Hit(x,y,20,20,()->selectedSlot=idx));
        }
        label(86,93,"Instalados",sub);
        label(86,107,Math.min(9,slots.size()-9*provider)+" / 9",text);
        wrap(13,164,152,"Escolha um padrão para editar no próprio slot.",sub);
        int k=9*provider+selectedSlot;
        if(k>=slots.size()){
            wrap(187,53,110,"Nenhum padrão instalado. Grave uma receita na aba Padrões.",sub);
            button(186,183,115,"Ver receitas",true,this::showLibrary);return;
        }
        var r=slots.get(k);
        label(187,49,"Slot "+(selectedSlot+1),mint);
        wrap(187,65,110,CraftDemo.name(r.item()),text);
        label(187,91,r.machine(),sub);
        var grid=new PatternDraft(demo,r).grid;
        for(int i=0;i<9;i++){
            int x=187+i%3*21,y=104+i/3*21;
            var part=grid[i];
            if(part==null)bevel(x,y,20,20,base,true);
            else {icon(x,y,part,1);if(demo.book.containsKey(part)){
                rect(x+1,y+1,4,3,mint);
                hits.add(new Hit(x,y,20,20,()->{if(r.source().isEmpty())inspect(r);inspect(demo.book.get(part));}));
            }}
        }
        button(186,168,115,"Ver padrão",false,()->inspect(r));
        button(186,186,115,"Editar no slot",true,demo.active()?null:()->{if(!r.source().isEmpty())openViewer(r);else{inspect(r);editViewed();}});
    }
    private PatternDraft manual;
    private void bench(){
        grid();
        if(manual==null){manual=new PatternDraft(demo,demo.book.get(Items.STICK));Arrays.fill(manual.grid,null);}
        label(184,49,"Bancada 3x3",mint);
        for(int i=0;i<9;i++){
            int x=184+20*(i%3),y=66+20*(i/3),idx=i;
            Item part=manual.grid[i];
            if(part!=null)icon(x,y,part,1);else bevel(x,y,20,20,base,true);

            hits.add(new Hit(x,y,20,20,()->{
                if(manual.held!=null){manual.grid[idx]=manual.held;manual.held=null;}
                else manual.grid[idx]=null;
            }));
        }
        label(249,92,"->",sub);
        var recipe=manual.match();
        if(recipe==null)bevel(272,86,20,20,base,true);
        else {
            icon(272,86,recipe.item(),recipe.yieldCount());
            hits.add(new Hit(272,86,20,20,()->{
                if(demo.active()){say("Rede ocupada");return;}
                if(recipe.inputs().stream().anyMatch(i->demo.stock.getOrDefault(i.item(),0)<i.count())){
                    say("Faltam ingredientes");return;
                }
                for(var i:recipe.inputs())demo.stock.merge(i.item(),-i.count(),Integer::sum);
                if(recipe.item()==CraftDemo.BLANK)demo.blanks+=recipe.yieldCount();
                else demo.stock.merge(recipe.item(),recipe.yieldCount(),Integer::sum);
                refresh();say("Enviado à rede");
            }));
        }
        wrap(184,132,115,manual.held!=null?"Selecionado: "+CraftDemo.name(manual.held):recipe!=null?"Clique na saída para fabricar na rede.":"Escolha um item na rede e clique na grade. Direito limpa.",sub);

        button(183,187,117,"Limpar grade",false,()->{Arrays.fill(manual.grid,null);manual.held=null;});
    }
    final Deque<PatternDraft> parents=new ArrayDeque<>();
    private CraftDemo.Recipe replacement;
    private boolean library;
    private int historyIndex;
    private int origin=1;
    private String notice="";
    private int noticeTicks;
    private boolean terminal(){return page==3 || page==0 || page==7;}
    private void say(String s){notice=s;noticeTicks=56;}
    boolean light,reset;
    private int left,top,mx,my,text,sub,mint,base,deep,slot,edge,shade,warn;
    private GuiGraphics g;
    private String hint;
    CraftScreen(Screen parent){super(Component.literal("Nexus · Simulador"));this.parent=parent;}
    private EditBox amount;
    private int needed=1;
    @Override protected void init(){
        left=(width-314)/2;top=(height-224)/2;
        String old=amount==null?"1":amount.getValue();
        amount=new EditBox(font,left+190,top+107,106,12,Component.literal("Quantidade a fabricar"));
        amount.setBordered(false);
        amount.setMaxLength(32);
        amount.setFilter(s->s.matches("[0-9=+*/()\\-]*"));
        amount.setValue(old);
        amount.setResponder(s->refresh());
        addWidget(amount);
        String previous=search==null?"":search.getValue();
        search=new EditBox(font,left+12,top+48,91,11,Component.literal("Buscar item"));
        search.setBordered(false);search.setMaxLength(44);
        search.setHint(Component.literal("Buscar item..."));
        search.setValue(previous);addWidget(search);
        focusAmount();
    }
    private boolean editing(){return page==0 && !demo.active();}
    private void focusAmount(){
        search.visible=terminal();
        amount.visible=editing();
        if(editing()){
            setFocused(amount);
            amount.moveCursorToEnd(false);amount.setHighlightPos(0);
        }else setFocused(null);
    }
    private void adjust(int d){
        String s=amount.getValue();
        int value=RequestAmount.requested(s);
        int next=Math.clamp(Math.max(0,value)+d,1,RequestAmount.MAX);
        amount.setValue((s.startsWith("=")?"=":"")+next);
        focusAmount();
    }
    @Override public boolean keyPressed(int key,int scan,int mods){
        if(key==256 && viewed!=null){closeView();return true;}
        if(key==256 && draft!=null){backDraft();return true;}
        if(key==256 && page!=3){nav(3);return true;}
        if(terminal() && page!=7 && !search.isFocused() && !amount.isFocused() && minecraft.options.keyPickItem.matches(key,scan)){
            Item item=hovered(mx,my);
            if(item!=null){request(item);return true;}
        }
        if(page!=7 && search.isFocused() && (key==257 || key==335)){
            for(var item:demo.products)if(visibleItems.containsValue(item)){request(item);break;}
            return true;
        }
        if(editing() && (key==257 || key==335)){
            submitOrder();
            return true;
        }
        return super.keyPressed(key,scan,mods);
    }
    @Override public boolean isPauseScreen(){return false;}
    @Override public void onClose(){minecraft.setScreen(parent);}
    @Override public void tick(){
        if(noticeTicks>0)noticeTicks--;
        int before=demo.completed;
        demo.tick();
        if(before!=demo.completed && !demo.active()){refresh();focusAmount();}
    }
    private void rect(int x,int y,int w,int h,int c){g.fill(x,y,x+w,y+h,c);}
    private void label(int x,int y,String s,int c){g.drawString(font,s,x,y,c,false);}
    private void mid(int x,int y,int w,String s,int c){label(x+(w-font.width(s))/2,y,s,c);}
    private void wrap(int x,int y,int w,String s,int c){g.drawWordWrap(font,Component.literal(s),x,y,w,c);}
    private void bevel(int x,int y,int w,int h,int c,boolean down){
        rect(x,y,w,h,down?shade:edge);rect(x+1,y+1,w-1,h-1,down?edge:shade);rect(x+1,y+1,w-2,h-2,c);
    }
    private boolean hover(int x,int y,int w,int h){return mx>=x && my>=y && mx<x+w && my<y+h;}
    private void button(int x,int y,int w,String name,boolean primary,Runnable action){
        boolean over=action!=null && hover(x,y,w,16);
        bevel(x,y,w,16,primary && action!=null?mint:action==null?deep:slot,false);
        mid(x,y+4,w,name,action==null?sub:primary?deep:text);
        if(over)rect(x+1,y+14,w-2,1,primary?deep:mint);
        if(action!=null)hits.add(new Hit(x,y,w,16,action));
    }
    private void icon(int x,int y,Item item,int n){
        bevel(x,y,20,20,slot,true);
        g.renderItem(item.getDefaultInstance(),x+2,y+2);
        if(n>1){
            String s=n>=1000000?(n/1000000)+"M":n>=1000?(n/1000)+"k":""+n;
            g.pose().pushPose();g.pose().translate(x+19,y+13,210);g.pose().scale(.8f,.8f,1);
            rect(-font.width(s)-1,-1,font.width(s)+2,9,0xbb101820);
            g.drawString(font,s,-font.width(s),0,0xffffffff,true);g.pose().popPose();
        }
        if(hover(x,y,20,20))hint=CraftDemo.name(item)+" × "+n;
    }
    private void refresh(){
        if(demo.active())return;
        needed=RequestAmount.extra(amount.getValue(),demo.stock.getOrDefault(demo.goal(),0));
        demo.quantity=Math.max(1,needed);
        plan=demo.preview();
    }
    private void nav(int i){

        if(i==0 && demo.active())i=2;
        editingView=null;stepPage=historyPage=0;viewed=null;trail.clear();copyOnly=false;draft=null;parents.clear();library=false;replacement=null;reset=false;page=i;focusAmount();
        if(!demo.active())refresh();
    }
    private void choose(int i){
        if(demo.active())return;
        demo.product=i;amount.setValue("1");refresh();focusAmount();
    }
    private Item hovered(int x,int y){
        if(x<7 || x>=169 || y<63 || y>=117)return null;
        return visibleItems.get((y-63)/18*9+(x-7)/18);
    }
    private void request(Item item){
        if(demo.active()){nav(2);return;}
        int i=demo.products.indexOf(item);
        if(i<0){say("Sem padrão para este item");return;}
        choose(i);nav(0);
    }
    private void withdraw(Item item,boolean half){
        if(demo.active()){say("Aguarde o pedido atual");return;}
        int n=demo.stock.getOrDefault(item,0);
        if(n==0){request(item);return;}
        for(int i=0;i<bag.length;i++)if(bag[i]==null){
            int take=Math.min(n,item.getDefaultInstance().getMaxStackSize());
            if(half)take=(take+1)/2;
            bag[i]=new ItemStack(item,take);demo.stock.put(item,n-take);
            nav(3);return;
        }
        say("Inventário cheio");
    }
    private void deposit(int i){
        if(bag[i]==null || demo.active())return;
        demo.stock.merge(bag[i].getItem(),bag[i].getCount(),Integer::sum);bag[i]=null;refresh();
    }
    private String norm(String s){
        return java.text.Normalizer.normalize(s,java.text.Normalizer.Form.NFD).replaceAll("\\p{M}","").toLowerCase(Locale.ROOT);
    }
    private void grid(){
        visibleItems.clear();
        bevel(7,42,100,17,deep,true);
        button(109,42,60,new String[]{"Todos","Estoque","Fabricar"}[filter],false,()->filter=(filter+1)%3);
        Set<Item> keys=new LinkedHashSet<>(demo.products);
        keys.addAll(demo.stock.keySet());
        int index=0;
        for(var item:keys){
            int n=demo.stock.getOrDefault(item,0);
            boolean craft=demo.products.contains(item);
            if(page==7 && n==0 || n==0 && !craft || filter==1 && n==0 || filter==2 && !craft)continue;
            if(!norm(CraftDemo.name(item)+" "+item.getDescription().getString()).contains(norm(search.getValue())))continue;
            visibleItems.put(index++,item);
        }
        for(int i=0;i<27;i++){
            int x=7+18*(i%9),y=63+18*(i/9);
            Item item=visibleItems.get(i);
            if(item==null){bevel(x,y,18,18,base,true);continue;}
            int n=demo.stock.getOrDefault(item,0);
            bevel(x,y,18,18,slot,true);
            g.renderItem(item.getDefaultInstance(),x+1,y+1);
            if(n>0){
                String value=n>999999?n/1000000+"M":n>999?n/1000+"k":""+n;
                g.pose().pushPose();g.pose().translate(x+17,y+11,210);g.pose().scale(.75f,.75f,1);
                g.drawString(font,value,-font.width(value),0,0xffffffff,true);g.pose().popPose();
            }
            boolean craft=demo.products.contains(item);
            if(craft && page!=7){
                rect(x+1,y+1,4,3,mint);
                if(n==0){
                    g.pose().pushPose();g.pose().translate(x+1,y+11,210);g.pose().scale(.56f,.63f,1);
                    rect(0,-1,29,10,0xee13232b);label(1,0,"Craft",0xff90f5d2);g.pose().popPose();
                }
            }
            if(hover(x,y,18,18))hint=CraftDemo.name(item)+" · "+(n>0?n+" un.":"Fabricar")+(craft?" · "+minecraft.options.keyPickItem.getTranslatedKeyMessage().getString():"");
        }
        label(7,127,"Inventário de teste",sub);
        for(int i=0;i<36;i++){
            int j=i,x=7+i%9*18,y=137+i/9*18+(i>=27?2:0);
            bevel(x,y,18,18,base,true);
            if(bag[i]!=null){
                g.renderItem(bag[i],x+1,y+1);g.renderItemDecorations(font,bag[i],x+1,y+1);
                if(hover(x,y,18,18))hint=CraftDemo.name(bag[i].getItem())+" · Devolver à rede";
                hits.add(new Hit(x,y,18,18,()->deposit(j)));
            }
        }
        bevel(176,42,132,168,deep,true);
    }
    private void submitOrder(){
        if(demo.active() || needed<=0)return;
        refresh();
        if(needed<=0)return;
        if(!plan.missing().isEmpty()){nav(1);say("Faltam recursos");return;}
        if(demo.start())nav(2);else say("Receita ausente em Padrões");
    }
    private void order(){
        grid();
        Item item=demo.goal();
        label(187,48,"Produto",sub);icon(187,61,item,1);
        wrap(211,63,89,CraftDemo.name(item),text);
        if(demo.active()){
            wrap(187,101,111,"Há um pedido em andamento.",sub);
            button(187,186,113,"Ver produção",true,()->nav(2));return;
        }
        for(int i=0;i<4;i++){
            int q=new int[]{1,10,100,1000}[i],x=183+new int[]{0,24,52,85}[i],w=new int[]{22,26,31,37}[i];
            button(x,84,w,"+"+q,false,()->adjust(q));
            button(x,121,w,"-"+q,false,()->adjust(-q));
        }
        bevel(184,102,119,17,deep,true);
        rect(185,117,117,1,needed>0?mint:warn);
        if(hover(184,102,119,17))hint="Digite 12, 3*64 ou =32 para completar o estoque.";
        var last=plan.steps().getLast();
        label(187,143,"Em estoque: "+demo.stock.getOrDefault(item,0),sub);
        if(needed>0){
            label(187,157,"Fabricar: "+(last.times()*last.recipe().yieldCount()),mint);
            label(187,171,plan.fresh().isEmpty()?"Enter para iniciar":"Receita ausente",sub);
        }else wrap(187,157,112,needed==0?"Meta já atingida.":"Use um inteiro de 1 a 9.999.999.",warn);
        button(183,186,51,"Prévia",false,needed>0?()->nav(1):null);
        button(236,186,66,"Fabricar",true,needed>0?this::submitOrder:null);
    }
    private void steps(CraftDemo.Plan p,boolean run){
        label(12,48,run?"Ordem de produção":"Etapas do pedido",mint);
        if(p.steps().size()>5){
            if(run && demo.active())stepPage=demo.completed/5;
            button(136,44,34,(stepPage+1)+"/"+((p.steps().size()+4)/5),false,()->stepPage=(stepPage+1)%((p.steps().size()+4)/5));
        }
        for(int i=stepPage*5;i<Math.min(p.steps().size(),stepPage*5+5);i++){
            var step=p.steps().get(i);var r=step.recipe();
            int y=62+i%5*24;
            boolean now=run && i==demo.completed && !demo.cancelled;
            rect(11,y,160,23,now?slot:base);
            icon(13,y+1,r.item(),step.times()*r.yieldCount());
            label(37,y+2,CraftDemo.name(r.item()),text);
            String status=run?(i<demo.completed?"Pronto":demo.cancelled?"Cancelado":now?(demo.paused?"Pausado":"Em curso"):"Na fila"):
                p.fresh().contains(r)?"Ausente":"OK";
            label(37,y+13,r.machine()+" / "+status,now || status.equals("Pronto")?mint:sub);
            if(run){
                label(158,y+7,">",mint);
                hits.add(new Hit(11,y,160,23,()->inspect(r)));
            }
            if(hover(34,y,137,22)){
                var pieces=new ArrayList<String>();
                for(var in:r.inputs())pieces.add(in.count()*step.times()+" × "+CraftDemo.name(in.item()));
                if(step.fuel()>0)pieces.add(step.fuel()+" × Carvão");
                hint=String.join(" + ",pieces);
            }
        }
    }
    private void contents(Map<Item,Integer> items,int x,int y,int cols){
        int i=0;
        for(var e:items.entrySet())if(e.getValue()>0){
            icon(x+22*(i%cols),y+22*(i/cols),e.getKey(),e.getValue());i++;
        }
    }
    private void openRecipe(CraftDemo.Recipe r){
        if(demo.active())return;
        origin=page;
        boolean lib=library;
        nav(1);library=lib;
        draft=new PatternDraft(demo,r);
    }
    private void child(Item i){
        if(i==null)return;
        var next=demo.book.get(i);
        if(next==null){say("Ingrediente básico");return;}
        if(parents.size()>=12){say("Volte uma etapa");return;}
        parents.push(draft);
        draft=new PatternDraft(demo,next);replacement=null;
    }
    private void backDraft(){
        replacement=null;
        if(!parents.isEmpty()){draft=parents.pop();refresh();return;}
        if(resumeView(null))return;
        draft=null;
        if(library){refresh();return;}
        nav(origin);
    }
    private void finishDraft(CraftDemo.Recipe r){
        if(!parents.isEmpty()){backDraft();return;}
        if(resumeView(r))return;
        draft=null;replacement=null;copyOnly=false;refresh();
        if(!library)nav(origin);
    }
    private void saveDraft(boolean encode){
        var recipe=draft.match();
        if(recipe==null)return;
        if(recipe.item()==CraftDemo.BLANK){
            if(recipe.inputs().stream().anyMatch(i->demo.stock.getOrDefault(i.item(),0)<i.count())){
                say("Faltam materiais");return;
            }
            for(var i:recipe.inputs())demo.stock.merge(i.item(),-i.count(),Integer::sum);
            demo.blanks+=recipe.yieldCount();backDraft();say("Dois padrões criados");return;
        }

        if(!draft.apply(encode)){say("Falta padrão em branco");return;}
        finishDraft(recipe);say(encode?"Padrão gravado":"Receita atualizada");
    }
    private void editor(){
        label(12,48,parents.isEmpty()?"Escolha um ingrediente":"< "+CraftDemo.name(parents.peek().initial.item()),mint);
        if(!parents.isEmpty())hits.add(new Hit(11,44,158,15,this::backDraft));
        for(int i=0;i<draft.palette.size();i++){
            var item=draft.palette.get(i);
            int x=i<16?11+i%8*20:11+(i-16)*20,y=i<16?61+i/8*20:104;
            icon(x,y,item,1);
            if(draft.held==item)rect(x+1,y+18,18,2,mint);
            hits.add(new Hit(x,y,20,20,()->draft.held=item));
        }

        for(int i=0;i<9;i++){
            int j=i,x=17+i%3*20,y=130+i/3*20;
            if(draft.grid[i]==null)bevel(x,y,20,20,base,true);
            else icon(x,y,draft.grid[i],1);
            boolean link=demo.book.containsKey(draft.grid[i]);
            if(link)rect(x+1,y+1,4,3,mint);
            if(hover(x,y,20,20)){
                rect(x+1,y+18,18,2,mint);
                if(link)hint=CraftDemo.name(draft.grid[i])+" / Abrir padrão";
            }
            hits.add(new Hit(x,y,20,20,()->{
                replacement=null;
                if(draft.held!=null && !hasShiftDown()){draft.grid[j]=draft.held;draft.held=null;}
                else child(draft.grid[j]);
            }));
        }
        label(85,154,"->",mint);
        var r=draft.match();
        if(r==null)bevel(107,148,20,20,base,true);
        else icon(107,148,r.item(),r.yieldCount());
        if(draft.machine!=0){
            icon(139,148,Items.COAL,1);
            if(hover(139,148,20,20))hint="Combustível da máquina. Não entra no molde.";
        }
        if(draft.alternatives().size()>1){
            button(82,181,86,"Alternativas >",false,()->{draft.next();replacement=null;});
        }
        label(12,194,parents.isEmpty()?"Grade 3x3":"Nível "+(parents.size()+1),sub);
        label(186,48,copyOnly?"Novo padrão":"Editar padrão",mint);
        button(186,61,115,new String[]{"Bancada  >","Fornalha  >","Alto-forno  >"}[draft.machine],false,()->draft.machine=(draft.machine+1)%3);
        if(r!=null){
            wrap(187,83,112,r.yieldCount()+" × "+CraftDemo.name(r.item()),text);
            boolean blank=r.item()==CraftDemo.BLANK;
            boolean known=demo.saved.contains(r);
            boolean replace=!copyOnly && draft.canReplace();
            if(!r.equals(replacement))replacement=null;
            wrap(187,106,112,blank?"Vidro, cobre, redstone e quartzo.":known?"Padrão já gravado.":replace?"Atualizar é grátis.":"Custo de gravação: 1 padrão em branco.",sub);
            if(replace)button(186,126,115,replacement==null?"Atualizar atual":"Confirmar troca",false,()->{
                if(replacement==null){replacement=r;return;}
                if(draft.replace()){finishDraft(r);say("Atualizado sem custo");}
            });
            button(186,146,115,blank?"Criar 2 padrões":known?"Usar gravado":replace?"Nova opção (-1)":"Gravar padrão",true,()->saveDraft(true));
            if(!blank)button(186,165,115,"Usar como receita",false,()->saveDraft(false));
        }else{
            wrap(187,84,110,"Sem receita válida neste protótipo.",warn);
            wrap(187,116,110,draft.machine==0?"Revise a posição e os materiais.":"Use ferro bruto no primeiro espaço e esvazie os demais.",sub);
        }
        button(186,185,54,"Desfazer",false,draft::restore);
        button(242,185,59,"Voltar",false,this::backDraft);
        button(98,106,70,"Limpar",false,()->Arrays.fill(draft.grid,null));
    }
    private void openViewer(CraftDemo.Recipe installed){
        if(minecraft.player!=null)minecraft.setScreen(new ViewerScreen(this,minecraft.player.getInventory(),installed));
    }
    void installed(CraftDemo.Recipe r){
        int i=new ArrayList<>(demo.saved).indexOf(r);
        provider=i/9;selectedSlot=i%9;nav(6);say("Padrão instalado");
    }
    private void showLibrary(){
        nav(1);library=true;
    }
    private void catalog(){
        label(13,49,"Escolha um produto",mint);
        int j=0;
        for(var r:demo.book.values()){
            int x=12+(j%7)*22,y=64+(j/7)*23;
            icon(x,y,r.item(),1);
            long n=demo.saved.stream().filter(s->s.item()==r.item()).count();
            if(n>0)rect(x+1,y+1,5,3,mint);
            if(hover(x,y,20,20))hint=CraftDemo.name(r.item())+" / "+n+" gravados";
            hits.add(new Hit(x,y,20,20,()->inspect(r)));j++;
        }
        wrap(13,161,151,"Clique num componente com marca verde para abrir sua receita.",sub);
        label(186,49,"Biblioteca",mint);
        label(186,68,"Gravados: "+demo.saved.size(),text);
        label(186,82,"Em branco: "+(demo.blanks+demo.bag),text);
        boolean world=minecraft.player!=null && minecraft.level!=null;
        boolean viewer=net.neoforged.fml.ModList.get().isLoaded("jei") || net.neoforged.fml.ModList.get().isLoaded("emi");
        button(186,99,115,"Importar JEI / EMI",false,world && viewer && !demo.active()?()->openViewer(null):null);
        label(187,120,!world?"Entre em um mundo":!viewer?"Instale JEI ou EMI":"Uma receita por vez",sub);
        button(186,140,115,"Provedores",false,()->nav(6));
        button(186,163,115,"Padrão vazio",false,()->openRecipe(demo.book.get(CraftDemo.BLANK)));
        button(186,184,115,"Nova grade",true,demo.active()?null:()->{
            openRecipe(demo.book.get(demo.goal()));Arrays.fill(draft.grid,null);draft.machine=0;
        });
    }
    private void history(){
        label(12,49,"Últimos pedidos",mint);
        if(demo.history.isEmpty()){
            wrap(13,70,147,"Conclua ou cancele um pedido para consultar as receitas usadas aqui.",sub);
            button(186,182,115,"Terminal",true,()->nav(3));return;
        }
        historyIndex=Math.min(historyIndex,demo.history.size()-1);
        var past=demo.history.get(historyIndex);
        var output=past.steps().getLast();
        icon(13,68,output.recipe().item(),output.times()*output.recipe().yieldCount());
        label(39,69,CraftDemo.name(output.recipe().item()),text);
        label(39,81,past.cancelled()?"Cancelado":"Concluído",sub);
        button(13,99,29,"<",false,historyIndex>0?()->historyIndex--:null);
        mid(43,103,94,(historyIndex+1)+" / "+demo.history.size(),text);
        button(137,99,29,">",false,historyIndex+1<demo.history.size()?()->historyIndex++:null);
        wrap(13,127,148,"Abra uma etapa para consultar a receita usada. O pedido original fica preservado.",sub);
        button(13,184,152,"Pedir este item",true,demo.active()?null:()->request(output.recipe().item()));
        label(187,49,"Abrir padrão",mint);
        int y=64;
        if(past.steps().size()>6){
            button(263,44,38,(historyPage+1)+"/"+((past.steps().size()+5)/6),false,()->historyPage=(historyPage+1)%((past.steps().size()+5)/6));
        }else historyPage=0;
        for(var step:past.steps().stream().skip(historyPage*6).limit(6).toList()){
            var r=step.recipe();
            icon(185,y,r.item(),r.yieldCount());
            wrap(209,y+1,91,CraftDemo.name(r.item()),hover(185,y,117,20)?mint:text);
            hits.add(new Hit(185,y,117,20,()->inspect(r)));
            y+=23;
        }
    }
    private void patterns(){
        if(draft!=null){editor();return;}
        if(library){catalog();return;}
        if(demo.active()){steps(demo.current,false);wrap(187,51,110,"Padrões já gravados. Acompanhe o pedido na aba Produção.",sub);
            button(187,186,113,"Ver produção",true,()->nav(2));return;}
        steps(plan,false);
        button(13,186,152,"< Ajustar quantidade",false,()->nav(0));
        label(187,48,"Usar do estoque",text);
        contents(plan.used(),187,61,5);
        label(187,109,"Etapas: "+plan.steps().size(),mint);
        if(!plan.missing().isEmpty()){
            label(187,138,"Faltam materiais",warn);contents(plan.missing(),187,151,5);
            button(187,186,113,"Suprir no teste",false,()->{
                plan.missing().forEach((item,n)->{
                    if(item==CraftDemo.BLANK)demo.bag+=n;
                    else demo.stock.merge(item,n,Integer::sum);
                });
                refresh();nav(0);
            });
        }else{
            wrap(187,138,112,plan.fresh().isEmpty()?"Tudo pronto para fabricar.":"Receita ausente. Use a aba Padrões.",sub);
            if(plan.fresh().isEmpty())button(187,186,113,"Fabricar",true,this::submitOrder);

        }
    }
    private void production(){
        if(demo.current==null){
            wrap(16,56,146,"Nenhum pedido na fila. Escolha um produto e revise os materiais antes de começar.",text);
            button(187,186,113,"Fazer pedido",true,()->nav(3));return;
        }
        var p=demo.current;
        steps(p,true);
        boolean running=demo.active();
        label(187,48,"Mini Rack 6U",mint);
        label(187,64,demo.completed+" / "+p.steps().size()+" etapas",text);
        rect(187,78,112,6,shade);
        rect(187,78,(int)(112*(demo.completed+demo.ticks/(double)demo.duration())/p.steps().size()),6,mint);
        if(running){
            var r=p.steps().get(demo.completed).recipe();
            icon(187,93,r.item(),1);
            wrap(212,95,85,r.furnace()?r.machine():"Fabricator",text);
            wrap(187,119,111,"Ao cancelar, peças prontas e padrões ficam na rede.",sub);
            button(187,164,113,demo.paused?"Retomar":"Pausar",true,()->demo.paused=!demo.paused);
            button(187,186,113,"Cancelar pedido",false,()->{demo.cancel();refresh();});
        }else{
            var item=p.steps().getLast().recipe().item();
            label(187,94,demo.cancelled?"Cancelado":"Concluído",demo.cancelled?warn:mint);
            int n=demo.stock.getOrDefault(item,0);
            icon(187,108,item,n);
            wrap(211,109,87,CraftDemo.name(item),text);
            label(187,137,"No estoque: "+n,sub);
            button(187,164,113,"Ver estoque",true,()->nav(3));
            button(187,186,113,"Novo pedido",false,()->nav(3));
        }
    }
    private void inventory(){
        grid();
        button(183,48,117,demo.active()?"Em produção >":"Monitor de pedidos",demo.active(),()->nav(2));
        label(184,71,"Como fabricar",mint);
        wrap(184,84,116,"Craft ou clique do meio para pedir. Shift + clique para ver o padrão.",sub);

        button(183,142,117,"Biblioteca ("+demo.saved.size()+")",false,demo.active()?null:this::showLibrary);
        button(183,163,117,"Bancada",false,()->nav(7));
        button(183,184,117,reset?"Confirmar reset":"Reiniciar teste",false,()->{
            if(!reset){reset=true;return;}
            demo=training();manual=null;provider=selectedSlot=0;Arrays.fill(bag,null);filter=0;search.setValue("");amount.setValue("1");nav(3);
        });
    }
    @Override public void render(GuiGraphics graphics,int x,int y,float partial){
        renderBackground(graphics,x,y,partial);
        g=graphics;mx=x-left;my=y-top;hits.clear();hint=null;
        text=light?0xff162835:0xffedf5f7;sub=light?0xff354d58:0xffb8cbd6;
        mint=light?0xff146b59:0xff84e3c4;base=light?0xffcbd3da:0xff343f4a;
        deep=light?0xffacbac4:0xff202b34;slot=light?0xffe2e9ed:0xff495966;
        edge=light?0xfffcfeff:0xff657681;shade=light?0xff889ba8:0xff1b242e;
        warn=light?0xff8a2e14:0xffffb783;
        g.pose().pushPose();g.pose().translate(left,top,0);
        rect(-2,-2,318,228,0xff101820);bevel(0,0,314,224,base,false);
        label(8,8,"N E X U S",mint);label(63,8,"Autocraft",text);label(131,8,"SIMULADOR",warn);
        button(211,4,72,light?"Tema claro":"Tema escuro",false,()->light=!light);
        button(286,4,21,"X",false,this::onClose);
        for(int i=0;i<TABS.length;i++){
            int j=new int[]{3,7,1,2}[i];
            int activeTab=page==5 || page==6?1:page==0 || (page==1 && !library && draft==null)?3:page;
            button(7+75*i,23,74,TABS[i],j==activeTab,()->{
                if(j==1)showLibrary();else nav(j);
            });
        }
        if(!terminal()){bevel(7,42,169,165,deep,true);bevel(180,42,127,165,deep,true);}
        switch(page){case 0->order();case 1->patterns();case 2->production();case 3->inventory();case 4->history();case 5->readOnly();case 6->providers();case 7->bench();}
        label(9,213,noticeTicks>0?notice:"Estoque simulado",noticeTicks>0?warn:sub);
        String state=demo.active()?(demo.paused?"Pausado":"Em produção"):"Sem consumo real";
        label(305-font.width(state),213,state,mint);
        g.pose().popPose();
        if(terminal()){search.setTextColor(text);search.render(g,x,y,partial);}
        if(editing()){
            amount.setTextColor(text);
            amount.render(g,x,y,partial);
        }
        if(hint!=null)g.renderTooltip(font,Component.literal(hint),x,y);
    }
    @Override public boolean mouseClicked(double x,double y,int key){
        if(page==7 && key==1 && hover(184,66,60,60)){
            manual.grid[(mx-184)/20+(my-66)/20*3]=null;manual.held=null;return true;
        }
        if(terminal()){
            Item item=hovered((int)x-left,(int)y-top);
            if(item!=null){
                if(page!=7 && hasShiftDown() && demo.book.containsKey(item))inspect(demo.book.get(item));
                else if(page==7){if(key==0)manual.held=item;else if(key==1)withdraw(item,true);}
                else if(minecraft.options.keyPickItem.matchesMouse(key))request(item);
                else if(key==0 || key==1)withdraw(item,key==1);
                hits.clear();return true;
            }
            if(key==1 && search.isMouseOver(x,y)){search.setValue("");return true;}
        }
        if(draft!=null && minecraft.options.keyPickItem.matchesMouse(key)){
            int gx=(int)x-left-17,gy=(int)y-top-130;
            if(gx>=0 && gy>=0 && gx<60 && gy<60)child(draft.grid[gx/20+gy/20*3]);
            return true;
        }
        if(draft!=null && key==1){
            int gx=(int)x-left-17,gy=(int)y-top-130;
            if(gx>=0 && gy>=0 && gx<60 && gy<60)draft.grid[gx/20+gy/20*3]=null;
            draft.held=null;return true;
        }
        if(key==0)for(var h:hits)if(x>=left+h.x && x<left+h.x+h.w && y>=top+h.y && y<top+h.y+h.h){
            h.action.run();hits.clear();return true;
        }
        return super.mouseClicked(x,y,key);
    }
}

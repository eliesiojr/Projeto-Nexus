package dev.nexusstorage;

import java.util.*;
import net.minecraft.world.item.Items;
import static dev.nexusstorage.TerminalPreferences.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import static dev.nexusstorage.TerminalMenu.*;

final class TerminalScreen extends AbstractContainerScreen<TerminalMenu> {
    private static final String[] TABS={"Rede","Craft","Padrões","Fila"};
    private final TerminalPreferences prefs=new TerminalPreferences();
    private boolean settings,emi,viewer;
    private int offset,anchor;
    private boolean external(){return viewer && prefs.on(SEARCH);}
    private String externalText(){return emi?NexusEmi.search():NexusJei.search();}
    private void externalText(String text){if(emi)NexusEmi.search(text);else NexusJei.search(text);}
    private void applyPrefs(){
        int max=Math.clamp(3+(height-(emi?241:228))/20,3,5);
        PacketDistributor.sendToServer(new TerminalAction(menu.containerId,menu.val(REV),"prefs",prefs.packet(max),""));
    }
    private void configure(int key,int b){
        if(b>1)return;
        prefs.cycle(key,b);
        if(key<=SIZE || key>=PIN)applyPrefs();
        if(key==SEARCH){
            search.setValue(external()?externalText():"");searchDelay=1;
        }
        if(key==SYNC && prefs.on(SYNC))externalText(search.getValue());
    }
    private void settings(boolean open){
        settings=open;menu.preferencesOpen=open;hits.clear();setFocused(null);
        if(!open && prefs.on(FOCUS) && !external())setFocused(search);
    }
    private void rail(){
        int tab=menu.val(TAB);
        boolean side=leftPos>=23;
        int[] keys=tab==STOCK?new int[]{SORT,DIRECTION,VIEW,SOURCE,SIZE,-1}:
            tab==BENCH?new int[]{SORT,DIRECTION,SOURCE,-1}:tab==PATTERNS?new int[]{SORT,DIRECTION,-1}:new int[]{-1};
        for(int i=0;i<keys.length;i++){
            int key=keys[i],x=side?-21:310-19*(keys.length-i),y=offset+(side?23+20*i:2);
            box(x,y,19,19,over(x,y,19,19)?slot:base,false);
            if(key>=0 && prefs.on(key))fill(x+1,y+17,17,1,mint);
            TerminalGlyph.draw(g,key,x+3,y+3,txt,mint,key==DIRECTION && prefs.on(key));
            if(over(x,y,19,19))hint=key<0?"Configurações":TerminalPreferences.names[key]+" • "+prefs.label(key)+"  |  Direito para voltar";
            hits.add(new Hit(x,y,19,19,b->{if(key<0)settings(true);else configure(key,b);}));
        }
    }
    private void preferences(){
        label(10,9,"N E X U S    /    Configurações",mint);
        button(288,5,17,"X",false,()->settings(false));
        int y=28;
        for(int k=THEME;k<=RETURN;k++){
            if(!viewer && (k==SEARCH || k==SYNC || k==CLEAR))continue;
            if(external() && k>=REMEMBER && k<=SYNC || !external() && k==CLEAR)continue;
            int key=k;
            boolean hover=over(8,y,298,20);
            fill(8,y,298,20,hover?slot:deep);
            String value=k==SEARCH && external()?(emi?"EMI":"JEI"):prefs.label(k);
            TerminalGlyph.draw(g,key,12,y+3,txt,mint,false);
            label(32,y+6,TerminalPreferences.names[k],txt);
            label(298-font.width(value),y+6,value,prefs.on(k)?mint:sub);
            hits.add(new Hit(8,y,298,20,b->configure(key,b)));
            y+=22;
        }
    }

    private boolean compact;
    private int mx,my,txt,sub,mint,base,deep,slot,edge,shade,warn;
    private int order=-1,seen=-1,lastTab=-1;
    private int ghostMask,ghostButton,dragPattern=-1;
    private boolean nativeClick;
    private int sourceSlot=-1;
    private boolean swiping;
    private boolean confirming;
    private EditBox search,amount,chemicalAmount;
    private boolean editingFluid;
    private int searchDelay;
    private GuiGraphics g;
    private record Hit(int x,int y,int w,int h,java.util.function.IntConsumer action){}
    private final List<Hit> hits=new ArrayList<>();
    private ItemStack tip=ItemStack.EMPTY;
    private String hint="";
    TerminalScreen(TerminalMenu menu,Inventory inv,Component title){
        super(menu,inv,title);imageWidth=314;imageHeight=224;
    }
    @Override protected void init(){
        super.init();
        var mods=net.neoforged.fml.ModList.get();
        if(mods.isLoaded("jei") || mods.isLoaded("emi"))leftPos=Math.max(width>=360?23:3,Math.min(leftPos,width-imageWidth-105));
        if(width>=426)leftPos=Math.max(leftPos,23);
        compact=mods.isLoaded("emi") && height<270;
        if(compact)topPos=Math.max(2,Math.min(topPos,height-237));
        anchor=topPos;emi=mods.isLoaded("emi");viewer=emi || mods.isLoaded("jei");
        boolean first=search==null;
        if(first && external() && prefs.on(CLEAR))externalText("");
        String q=first?(external()?externalText():prefs.on(REMEMBER)?TerminalPreferences.lastQuery:""):search.getValue(),n=amount==null?"1":amount.getValue();
        search=addWidget(new EditBox(font,leftPos+11,topPos+48,89,11,Component.literal("Pesquisar")));
        search.setMaxLength(48);search.setBordered(false);search.setValue(q);search.setHint(Component.literal("Buscar…"));
        search.setResponder(value->searchDelay=4);
        amount=addWidget(new EditBox(font,leftPos+190,topPos+107,106,12,Component.literal("Quantidade")));
        amount.setMaxLength(32);amount.setBordered(false);amount.setValue(n);
        chemicalAmount=addWidget(new EditBox(font,leftPos+236,topPos+178,34,11,Component.literal("mB")));
        search.setTextShadow(false);amount.setTextShadow(false);chemicalAmount.setTextShadow(false);
        chemicalAmount.setMaxLength(5);chemicalAmount.setBordered(false);chemicalAmount.visible=false;
        chemicalAmount.setFilter(s->s.matches("[0-9]*"));
        applyPrefs();
        if(!q.isEmpty())searchDelay=1;
        if(prefs.on(FOCUS) && !external() && !settings)setFocused(search);
        amount.setFilter(s->s.matches("[0-9=+*/()\\-]*"));
    }
    static boolean transfer(TerminalMenu menu,net.minecraft.world.item.crafting.RecipeHolder<?> recipe,boolean apply){
        var player=net.minecraft.client.Minecraft.getInstance().player;
        if(player==null || player.containerMenu!=menu || recipe==null || recipe.id().toString().length()>320
            || !TerminalMenu.supports(menu.val(TAB),recipe.value()))return false;
        if(apply)PacketDistributor.sendToServer(new TerminalAction(menu.containerId,menu.val(REV),"transfer",menu.val(TAB),recipe.id().toString()));
        return true;
    }
    private void send(String op,int i,String value){
        PacketDistributor.sendToServer(new TerminalAction(menu.containerId,menu.val(REV),op,i,value));
        order=-1;confirming=false;setFocused(null);hits.clear();
    }
    private boolean wasFrozen;
    @Override protected void containerTick(){
        super.containerTick();
        boolean frozen=menu.val(TAB)==STOCK && !settings && hasShiftDown();
        if(frozen!=wasFrozen){
            wasFrozen=frozen;
            PacketDistributor.sendToServer(new TerminalAction(menu.containerId,menu.val(REV),"freeze",frozen?1:0,""));
        }
        if(external() && !settings){
            String text=externalText();
            if(!search.getValue().equals(text.substring(0,Math.min(48,text.length()))))search.setValue(text);
        }
        if(searchDelay>0 && --searchDelay==0){
            if(!external() && prefs.on(REMEMBER))TerminalPreferences.lastQuery=search.getValue();
            if(!external() && viewer && prefs.on(SYNC))externalText(search.getValue());
            PacketDistributor.sendToServer(new TerminalAction(menu.containerId,menu.val(REV),"search",0,search.getValue()));
        }
    }
    private int routeAt(double x,double y){
        if(!machineTarget())return -1;
        if(y>=topPos+172 && y<topPos+192){
            if(x>=leftPos+184 && x<leftPos+204)return 12;
            if(x>=leftPos+208 && x<leftPos+228 && Reservoir.mek())return 13;
        }
        return processSlot(x,y);
    }
    private int processSlot(double x,double y){
        if(!machineTarget())return -1;
        if(x>=leftPos+272 && x<leftPos+292)
            for(int k=0;k<3;k++)if(y>=topPos+outputY(k)&&y<topPos+outputY(k)+20)return k+9;
        return ghostAt(x,y);
    }
    @Override public boolean mouseScrolled(double x,double y,double dx,double dy){
        int cell=processSlot(x,y);
        if(cell>=0 && hasAltDown() && dy!=0){send("route",cell,dy>0?"+":"-");return true;}
        if(cell>=0 && dy!=0){
            var medium=ProcessResource.of(menu.item(cell<9?27+cell:cell==9?36:130+cell));
            if(medium!=null){
                int delta=hasControlDown()?1:hasShiftDown()?250:10;
                send("medium",cell,Integer.toString(Math.clamp(medium.amount()+(dy>0?delta:-delta),1,Reservoir.LIMIT)));return true;
            }
        }
        if(!settings && menu.val(PAGES)>1 && x>=leftPos && x<leftPos+imageWidth && y>topPos+41+offset && y<topPos+125 && dy!=0){
            if(menu.val(TAB)==BUS || menu.val(TAB)==STOCK){
                if(!scrolling)lastScroll=-1;
                scrollTo(menu.val(PAGE)+(dy>0?-1:1));
            }else send("page",dy>0?-1:1);return true;
        }
        return false;
    }
    private void send(String op,int i){send(op,i,"");}
    private void tab(int i){search.setValue("");send("tab",i);}
    private void request(int i){
        order=i;amount.visible=true;amount.setValue("1");setFocused(amount);amount.moveCursorToEnd(false);amount.setHighlightPos(0);
    }
    private void submit(){
        if(order>=0 && RequestAmount.requested(amount.getValue())>0)send("order",order,amount.getValue());
    }
    private void commitDose(){
        int n=chemicalAmount.getValue().isEmpty()?0:Integer.parseInt(chemicalAmount.getValue());
        if(n>=1 && n<=Reservoir.LIMIT)send(editingFluid?"fluid":"dose",n,"=");
        setFocused(null);
    }
    boolean machineTarget(){return !settings && menu.val(TAB)==PATTERNS && menu.val(MODE)==5;}
    boolean ghostFluid(Object value){
        if(!machineTarget())return false;
        var fluid=value instanceof net.neoforged.neoforge.fluids.FluidStack fs?fs.getFluid():
            value instanceof net.minecraft.world.level.material.Fluid f?f:null;
        if(fluid==null)return false;
        editingFluid=true;
        send("fluid",1000,net.minecraft.core.registries.BuiltInRegistries.FLUID.getKey(fluid).toString());return true;
    }
    boolean ghostOutput(int index,ItemStack item){
        if(!machineTarget() || item.isEmpty() || !item.getComponentsPatch().isEmpty())return false;
        send("output",index,net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item.getItem()).toString());return true;
    }
    static int outputY(int i){return i==0?87:i==1?66:108;}
    boolean chemicalTarget(){return Reservoir.mek() && !settings && menu.val(TAB)==PATTERNS && menu.val(MODE)==5;}
    boolean ghostChemical(Object value){
        if(!chemicalTarget())return false;
        var key=ChemicalBus.key(value);
        if(key==null)return false;
        editingFluid=false;send("dose",1,key.toString());return true;
    }
    @Override public boolean keyPressed(int key,int scan,int mods){
        if(settings){if(key==256)settings(false);return true;}
        if(chemicalAmount.isFocused()){
            if(key==256)setFocused(null);
            else if(key==257 || key==335)commitDose();
            else chemicalAmount.keyPressed(key,scan,mods);
            return true;
        }
        if(key==256){
            if(order>=0 || confirming){order=-1;confirming=false;setFocused(null);}
            else if(menu.val(TAB)==PATTERNS && menu.val(11)!=0)send("back",0);
            else onClose();
            return true;
        }
        if(key==257 || key==335){
            if(order>=0)submit();else if(search.isFocused())send("search",0,search.getValue());
            return true;
        }
        if(amount.isFocused() || search.isFocused()){
            if(key==258)return true;
            (amount.isFocused()?amount:search).keyPressed(key,scan,mods);return true;
        }
        if(minecraft.options.keyInventory.matches(key,scan)){onClose();return true;}
        if(minecraft.options.keyPickItem.matches(key,scan) && menu.val(TAB)==STOCK && mx>=7 && order<0 && mx<307 && my>=63+offset && my<123){
            int i=(my-63-offset)/20*15+(mx-7)/20;if(menu.craftable(i))request(i);return true;
        }
        return super.keyPressed(key,scan,mods);
    }
    boolean busGhost(Object value){return busGhost(0,value);}
    boolean busGhost(int idx,Object value){
        if(menu.val(TAB)!=BUS)return false;
        var key=net.minecraft.core.registries.BuiltInRegistries.ITEM;
        if(value instanceof ItemStack s && !s.isEmpty() && s.getComponentsPatch().isEmpty()){
            send("bus",idx*4+0,key.getKey(s.getItem()).toString());return true;
        }
        if(value instanceof net.neoforged.neoforge.fluids.FluidStack stack)value=stack.getFluid();
        if(value instanceof net.minecraft.world.level.material.Fluid fluid){
            send("bus",idx*4+1,net.minecraft.core.registries.BuiltInRegistries.FLUID.getKey(fluid).toString());return true;
        }
        if(Reservoir.mek()){
            var id=ChemicalBus.key(value);
            if(id!=null){send("bus",idx*4+2,id.toString());return true;}
        }
        return false;
    }
    int ghostAt(double x,double y){
        int a=(int)Math.floor(x-leftPos-184),b=(int)Math.floor(y-topPos-67);
        if(settings || menu.val(TAB)!=PATTERNS || a<0 || a>=60 || b<0 || b>=60)return -1;
        int cell=a/20+3*(b/20);
        return menu.val(MODE)==3 && cell>0 || menu.val(MODE)==4 && cell>2?-1:cell;
    }
    boolean ghostIngredient(int i,ItemStack stack){
        if(menu.val(TAB)!=PATTERNS || i<0 || i>=9 || stack.isEmpty() || !stack.getComponentsPatch().isEmpty())return false;
        send("ghost",1<<i,net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());return true;
    }
    private int realSlot(double x,double y){
        for(var s:menu.slots)if(s.isActive() && x>=leftPos+s.x-1 && x<leftPos+s.x+17 && y>=topPos+s.y-1 && y<topPos+s.y+17)return s.index;
        return -1;
    }
    @Override public boolean mouseClicked(double x,double y,int b){
        mx=(int)(x-leftPos);my=(int)(y-topPos);
        int routing=routeAt(x,y);
        if(routing>=0 && hasControlDown() && menu.getCarried().isEmpty()){
            send("route",routing,b==2?"reset":b==1?"prev":"next");return true;
        }
        int mediumSlot=processSlot(x,y);
        if(mediumSlot>=0 && hasAltDown() && b==0 && !menu.getCarried().isEmpty()){
            send("medium",mediumSlot,"sample");return true;
        }
        int rail=menu.val(TAB)==BUS?171:308;
        if(!settings && order<0 && (menu.val(TAB)==BUS || menu.val(TAB)==STOCK) && menu.val(PAGES)>1 && over(rail,60+offset,5,61-offset)){
            scrolling=true;lastScroll=-1;return mouseDragged(x,y,b,0,0);
        }
        if(settings || x<leftPos || x>=leftPos+imageWidth || y<topPos || y<topPos+offset+23){
            for(Hit h:hits)if(x>=leftPos+h.x && y>=topPos+h.y && x<leftPos+h.x+h.w && y<topPos+h.y+h.h){
                h.action.accept(b);return true;
            }
            if(settings || x<leftPos || y<topPos+offset)return false;
        }
        if(x>=leftPos+imageWidth || y>=topPos+imageHeight)return false;
        if(chemicalAmount.visible && chemicalAmount.isMouseOver(x,y)){
            setFocused(chemicalAmount);chemicalAmount.moveCursorToEnd(false);chemicalAmount.setHighlightPos(0);return true;
        }
        if(chemicalAmount.visible && chemicalAmount.isFocused()){
            String before=Long.toString(ResourceIcon.of(menu.item(editingFluid?139:26),!editingFluid).amount());
            if(!chemicalAmount.getValue().equals(before)){commitDose();return true;}
        }
        for(EditBox box:List.of(search,amount))if(box.visible && box.isMouseOver(x,y)){
            if(box==search && b==1){search.setValue("");send("search",0);return true;}
            setFocused(box);box.mouseClicked(x,y,b);return true;
        }
        setFocused(null);
        nativeClick=false;sourceSlot=-1;swiping=false;
        int cell=ghostAt(x,y);
        if(cell>=0 && (b==0 || b==1)){
            if(b==1 || !menu.getCarried().isEmpty()){ghostMask=1<<cell;ghostButton=b;}
            else if((menu.val(LINKS)&1<<cell)!=0)send("child",cell);
            else if(menu.val(MODE)==5)send("ghost",1<<cell,"-");
            return true;
        }
        int slotId=realSlot(x,y);
        if(slotId>=0){
            if(menu.val(TAB)==PATTERNS && hasShiftDown() && slotId>=40 && slotId<76){send("inventory",slotId-40);return true;}
            nativeClick=true;
            if(menu.getCarried().isEmpty() && !menu.item(slotId).isEmpty())sourceSlot=slotId;
            boolean holding=!menu.getCarried().isEmpty();
            boolean handled=super.mouseClicked(x,y,b);
            if(holding && (b==0 || b==1))super.mouseDragged(x,y,b,0,0);
            return handled;
        }
        for(Hit hit:hits)if(x>=leftPos+hit.x && y>=topPos+hit.y && x<leftPos+hit.x+hit.w && y<topPos+hit.y+hit.h){
            hit.action.accept(b);return true;
        }
        return true;
    }
    private void placeGhost(int mask,String value){
        send("ghost",mask,value);
        if(sourceSlot>=40 && sourceSlot<76 && !menu.getCarried().isEmpty()){
            minecraft.gameMode.handleInventoryMouseClick(menu.containerId,sourceSlot,0,net.minecraft.world.inventory.ClickType.PICKUP,minecraft.player);
        }
        sourceSlot=-1;
    }
    @Override public boolean mouseReleased(double x,double y,int b){
        if(scrolling){scrolling=false;lastScroll=-1;return true;}
        if(settings)return true;
        if(dragPattern>=0){
            int row=dragPattern;dragPattern=-1;
            if(ghostAt(x,y)>=0 || (x>=leftPos+7 && x<leftPos+307 && y>=topPos+42 && y<topPos+210))send("inspect",row);
            return true;
        }
        if(ghostMask!=0){
            int mask=ghostMask;ghostMask=0;placeGhost(mask,ghostButton==1?(menu.getCarried().isEmpty()?"~":"+"):"");return true;
        }
        if(nativeClick){
            nativeClick=false;
            int busSlot=busAt(x,y);
            if(busSlot>=0 && sourceSlot>=40 && sourceSlot<76 && !menu.getCarried().isEmpty()){
                send("bus",4*busSlot+(b==1?1:0));
                minecraft.gameMode.handleInventoryMouseClick(menu.containerId,sourceSlot,0,net.minecraft.world.inventory.ClickType.PICKUP,minecraft.player);
                sourceSlot=-1;return true;
            }
            int cell=ghostAt(x,y);
            if(sourceSlot>=0 && cell>=0 && !menu.getCarried().isEmpty()){
                placeGhost(1<<cell,"");return true;
            }
            int target=realSlot(x,y);
            if(sourceSlot>=0 && target>=0 && target!=sourceSlot && !swiping && !menu.getCarried().isEmpty())
                super.mouseClicked(x,y,b);
            return super.mouseReleased(x,y,b);
        }
        return false;
    }
    @Override public boolean mouseDragged(double x,double y,int b,double dx,double dy){
        if(scrolling){scrollTo((int)Math.round((y-topPos-60-offset)*(menu.val(PAGES)-1)/(60-offset)));return true;}
        if(dragPattern>=0)return true;
        int cell=ghostAt(x,y);
        if(ghostMask!=0){if(cell>=0)ghostMask|=1<<cell;return true;}
        if(nativeClick){
            if(cell>=0 && sourceSlot>=0 && !menu.getCarried().isEmpty()){
                ghostMask=1<<cell;ghostButton=b;nativeClick=false;return true;
            }
            int target=realSlot(x,y);
            if(sourceSlot>=0 && !swiping && target>=0 && target!=sourceSlot && !menu.getCarried().isEmpty()){
                super.mouseClicked(x,y,b);swiping=true;
            }
            return super.mouseDragged(x,y,b,dx,dy);
        }
        return false;
    }
    private boolean over(int x,int y,int w,int h){return mx>=x && mx<x+w && my>=y && my<y+h;}
    private void fill(int x,int y,int w,int h,int c){g.fill(x,y,x+w,y+h,c);}
    private void box(int x,int y,int w,int h,int c,boolean inset){
        fill(x,y,w,h,inset?shade:edge);fill(x+1,y+1,w-1,h-1,inset?edge:shade);fill(x+1,y+1,w-2,h-2,c);
    }
    private void label(int x,int y,String s,int c){g.drawString(font,s,x,y,c,false);}
    private void wrap(int x,int y,int w,String s,int c){g.drawWordWrap(font,Component.literal(s),x,y,w,c);}
    private void button(int x,int y,int w,String name,boolean primary,Runnable act){
        box(x,y,w,16,act==null?deep:primary?mint:slot,false);
        label(x+(w-font.width(name))/2,y+4,name,act==null?sub:primary?deep:txt);
        if(act!=null){
            if(over(x,y,w,16))fill(x+1,y+14,w-2,1,primary?deep:mint);
            hits.add(new Hit(x,y,w,16,b->{if(b==0)act.run();}));
        }
    }
    private void action(int y,String name,boolean primary,Runnable a){button(183,y,117,name,primary,a);}
    private String shortCount(long n){
        return n>=1000000000?n/1000000000+"G":n>=1000000?n/1000000+"M":n>=1000?n/1000+"k":""+n;
    }
    private void icon(int x,int y,int size,int idx,String count,boolean marked,java.util.function.IntConsumer click){
        var stack=menu.item(idx);
        boolean hover=over(x,y,size,size);
        box(x,y,size,size,stack.isEmpty()?base:slot,true);
        if(!stack.isEmpty()){
            var resource=(machineTarget() && (idx>=27&&idx<=36||idx==140||idx==141)
                    || menu.val(TAB)==STOCK && (idx<27||idx>=76 && idx<=93||idx>=106 && idx<=135)
                        && menu.craftable(idx<27?idx:idx<94?idx-49:idx-61)
                    || (menu.val(TAB)==QUEUE || menu.val(TAB)==PATTERNS) && idx<27 && menu.craftable(idx))
                    ?ProcessResource.of(stack):null;
            if(resource!=null){
                var info=ResourceIcon.of(stack,resource.gas());
                info.draw(g,x+(size-16)/2,y+(size-16)/2);
                if(menu.val(TAB)!=QUEUE)count=Integer.toString(resource.amount());
                if(hover)hint=info.name()+" · "+resource.amount()+" mB"+(machineTarget()?" · Roda ±10, Shift ±250, Ctrl ±1":"");
            }else{
                g.renderItem(stack,x+(size-16)/2,y+(size-16)/2);
                PatternModel.draw(g,stack,x+(size-16)/2,y+(size-16)/2);
                if(hover)tip=stack;
            }
            if(!count.isEmpty()){
                g.pose().pushPose();g.pose().translate(x+size-1,y+size-7,210);
                float scale=Math.min(.75f,(float)(size-2)/font.width(count));g.pose().scale(scale,.73f,1);
                fill(-font.width(count),0,font.width(count),9,0xb0101820);
                g.drawString(font,count,-font.width(count),0,count.equals("Craft")?0xff98efcf:0xffffffff,true);
                g.pose().popPose();
            }
            if(marked)fill(x+1,y+1,4,3,mint);
        }
        if(hover || order==idx || (idx<27 && menu.val(SELECT)==idx))fill(x+1,y+size-2,size-2,2,mint);
        if(click!=null)hits.add(new Hit(x,y,size,size,click));
    }
    private String msg(int idx){return menu.item(idx).isEmpty()?"":menu.item(idx).getHoverName().getString();}
    private void pick(int i,int b){
        int tab=menu.val(TAB);
        if(!menu.getCarried().isEmpty()){
            if(tab==STOCK || tab==BENCH)send(b==1?"putOne":"put",i);
            else if(tab==PATTERNS)send("install",i);
            return;
        }
        if(menu.item(rowSlot(i)).isEmpty())return;
        if(tab==STOCK || tab==BENCH){
            if(hasShiftDown() && b==1)send("inspect",i);
            else if(tab==STOCK && (minecraft.options.keyPickItem.matchesMouse(b) || menu.amount(i)==0) && menu.craftable(i))request(i);
            else if(b==0 || b==1)send(hasShiftDown()?"quick":b==0?"take":"half",i);
        }else if(tab==PATTERNS)dragPattern=i;
        else if(tab==RECOVERY)send("restore",i);
        else send("select",i);
    }
    private int rowSlot(int i){return i<27?i:i<45?i+49:i+61;}
    private void grid(){
        int p=menu.val(PAGE),pages=menu.val(PAGES);
        box(7,42+offset,98,17,deep,true);
        if(external())label(11,47+offset,font.plainSubstrByWidth((emi?"EMI  ":"JEI  ")+search.getValue(),90),sub);
        if(menu.val(TAB)==STOCK && order<0)scrollbar();
        else if(pages>1){
            button(107,42+offset,16,"<",false,p>0?()->send("page",-1):null);
            String number=(p+1)+"/"+pages;
            label(138-font.width(number)/2,46+offset,number,sub);
            button(153,42+offset,16,">",false,p+1<pages?()->send("page",1):null);
        }
        boolean wide=menu.val(TAB)==STOCK && order<0;
        int cols=wide?15:9;
        if(menu.val(TAB)==PATTERNS || menu.val(TAB)==TANKS)groups();
        else for(int i=0;i<cols*(3-offset/20);i++){
            int j=i,size=wide?20:18,x=7+size*(i%cols),y=63+offset+size*(i/cols);
            long n=menu.amount(i);
            boolean craft=menu.craftable(i) && menu.val(TAB)==STOCK;
            icon(x,y,size,rowSlot(i),n==0 && craft?"Craft":n>1?shortCount(n):"",craft,b->pick(j,b));
            if(over(x,y,size,size) && !menu.item(rowSlot(i)).isEmpty())
                hint=msg(rowSlot(i))+(n>0?" × "+n:"")+(craft?" • Botão do meio para pedir":"");
        }
        label(7,126,"Inventário",sub);
        for(int i=0;i<36;i++)box(7+i%9*18,137+i/9*18+(i>=27?2:0),18,18,base,true);
        if(!wide)box(176,42,132,168,deep,true);
    }
    private int tankRow;
    private int tankColor(boolean chemical){
        boolean light=prefs.on(THEME);
        return chemical?(light?0xff8037ad:0xffd79dfa):(light?0xff116ba0:0xff68dfff);
    }
    private void category(boolean chemical,int x,int y){
        TerminalGlyph.draw(g,chemical?TerminalGlyph.CHEMICAL:TerminalGlyph.FLUID,x,y,txt,tankColor(chemical),false);
    }
    private void groups(){
        boolean open=menu.val(EXPANDED)==1,tanks=menu.val(TAB)==TANKS;
        if(menu.item(136).isEmpty())label(9,70,tanks?"Sem SSDs":"Sem provedores",sub);
        for(int i=0;i<(open?1:3);i++){
            int y=62+i*20,n=i;
            var stack=menu.item(136+i);
            if(stack.isEmpty())continue;
            String title=msg(136+i);
            box(7,y,162,19,over(7,y,162,19)?slot:deep,true);
            if(tanks){
                boolean chemical=menu.item(27+i).is(Reservoir.ssd(true));
                var content=ResourceIcon.of(stack,chemical);
                category(chemical,10,y+3);
                if(content.texture()!=null)content.draw(g,28,y+1);
                else box(28,y+1,16,16,base,true);
                label(48,y+6,font.plainSubstrByWidth(content.name(),68),txt);
                String amount=content.amount()+" mB";
                label(165-font.width(amount),y+6,amount,sub);
                if(over(7,y,162,19)){
                    tankRow=i;if(font.width(content.name())>68)hint=content.name();
                }
                hits.add(new Hit(7,y,162,19,b->{if(b<=1)send("tank",2*n+b);}));
                continue;
            }else{
                g.renderItem(stack,9,y+1);
                var parts=title.split(" · ");
                if(parts.length>=3){
                    label(28,y+2,font.plainSubstrByWidth(parts[0],100),txt);
                    label(28,y+10,font.plainSubstrByWidth(parts[2],116),sub);
                    label(132,y+6,parts[1],mint);
                }else label(28,y+6,font.plainSubstrByWidth(title,127),txt);
            }
            label(156,y+6,open?"−":"+",mint);
            if(over(7,y,162,19))hint=title;
            hits.add(new Hit(7,y,162,19,b->send("group",n)));
        }
        if(open)for(int i=0;i<9;i++){
            int n=i;
            icon(7+i*18,84,18,i,"",false,b->pick(n,b));
        }
    }
    int busX(int k){int cols=Math.max(3,menu.val(13));return 7+(9-cols)*9+k%cols*18;}
    int busY(int k){return 60+offset+k/Math.max(3,menu.val(13))*18;}
    int busIndex(int k){return menu.val(PAGE)*menu.val(13)+k;}
    int busAt(double x,double y){
        if(menu.val(TAB)!=BUS)return -1;
        for(int k=0;k<menu.val(HEIGHT)*menu.val(13);k++)
            if(x>=leftPos+busX(k) && x<leftPos+busX(k)+18 && y>=topPos+busY(k) && y<topPos+busY(k)+18)return busIndex(k);
        return -1;
    }
    private boolean scrolling;
    private int lastScroll=-1;
    private void scrollTo(int row){
        int dest=Math.clamp(row,0,menu.val(PAGES)-1);
        if(dest!=lastScroll){lastScroll=dest;send("scroll",dest);}
    }
    private void scrollbar(){
        if(menu.val(PAGES)<=1)return;
        int x=menu.val(TAB)==BUS?171:308,y=60+offset,h=61-offset;
        fill(x,y,4,h,deep);
        int thumb=Math.max(8,h/menu.val(PAGES));
        fill(x,y+menu.val(PAGE)*(h-thumb)/(menu.val(PAGES)-1),4,thumb,mint);
    }
    private void meter(int y,String name,int value,int max,int accent){
        label(9,y,name,sub);
        String units=String.format(java.util.Locale.GERMANY,"%,d FE",value);
        label(198-font.width(units),y,units,txt);
        box(9,y+11,189,8,deep,true);
        fill(10,y+12,Math.round(187f*value/max),6,accent);
        if(over(9,y,189,19))hint=String.format(java.util.Locale.GERMANY,"%,d / %,d FE",value,max);
    }
    private void analyzer(){
        label(9,9,"N E X U S",mint);label(70,9,"Analisador",txt);
        int status=menu.val(6),cap=menu.val(2);
        int hardware=menu.val(15);
        boolean rack=hardware>0 && hardware<=7;
        String message=rack && hardware!=6?ServerRack.stateLabel(hardware):status==0?"Sem controlador válido":
            status==1?"Sem energia":menu.val(11)==0?"Sem rota DATA":"Rede ativa";
        label(9,30,message,status==2 && menu.val(11)!=0?mint:warn);
        label(9,47,menu.val(5)+" blocos",sub);
        label(9,66,"Rede",sub);label(110,66,menu.val(1)+" / "+menu.val(3)+" canais",txt);
        box(9,78,189,8,deep,true);fill(10,79,187*menu.val(1)/Math.max(1,menu.val(3)),6,mint);
        if(cap>0){
            label(9,96,hardware==8?"Switch DATA":menu.val(7)==1?"Inteligente":"Cabo",sub);label(110,96,menu.val(4)+" / "+cap+" canais",txt);
            box(9,108,189,8,deep,true);fill(10,109,187*menu.val(4)/cap,6,menu.val(4)==cap?warn:mint);
        }else if(menu.val(12)>0){
            label(9,95,"Rack  "+menu.val(4)+"/"+menu.val(13)+" canais",txt);
            label(9,108,menu.val(12)+" °C     "+menu.val(14)+" FE/t",menu.val(12)>=75?warn:sub);
        }else label(9,96,"Dispositivo • "+menu.val(10)+" canais",sub);
        label(7,126,"Inventário",sub);
        for(int k=0;k<36;k++)box(7+k%9*18,137+k/9*18+(k>=27?2:0),18,18,base,true);
        if(status>0 || rack)label(95,47,String.format(java.util.Locale.GERMANY,"%,d FE",(menu.val(8)&65535)+(menu.val(9)<<16)),txt);
    }
    private void generator(){
        int fuel=(menu.val(1)&65535)+(menu.val(2)<<16);
        int stored=(menu.val(4)&65535)+(menu.val(5)<<16);
        int limit=menu.val(6),flow=menu.val(7);
        label(9,9,"N E X U S",mint);label(70,9,"Gerador",txt);
        box(9,28,24,24,deep,true);
        g.renderItem(Items.COAL.getDefaultInstance(),13,32);
        if(over(9,28,24,24))hint="Carvão ou carvão vegetal • 10.000 FE";
        hits.add(new Hit(9,28,24,24,b->send("fuel",b)));
        String status=menu.val(8)==0?"Sem controlador":limit==0?"Sem rota de energia":fuel==0?"Sem combustível":flow>0?"Fornecendo energia":"Em espera";
        label(41,28,status,flow>0?mint:sub);
        label(41,42,flow+" / "+limit+" FE/t",txt);
        meter(63,"Reserva",fuel,1000000,0xffeda956);
        meter(90,menu.val(9)==1?"Gabinete":"Controlador",stored,3276800,mint);
        label(7,126,"Inventário",sub);
        for(int k=0;k<36;k++)box(7+k%9*18,137+k/9*18+(k>=27?2:0),18,18,base,true);
    }
    private void bus(){
        label(8,10+offset,"N E X U S",mint);
        label(76,10+offset,menu.val(SELECT)==1?"Importador":"Exportador",txt);
        if(menu.val(CHANNELS)<0)label(8,29+offset,"Offline",warn);
        label(8,44+offset,"Filtros",sub);
        if(over(8,42+offset,43,13))hint="Esquerdo • item    Direito • conteúdo";
        {int x=151,y=38+offset;
        box(x,y,18,18,over(x,y,18,18)?slot:base,false);
        TerminalGlyph.draw(g,SIZE,x+3,y+2,txt,mint,false);
        if(over(x,y,18,18))hint="Altura • "+prefs.label(SIZE)+"   |   "+menu.val(12)+" filtros";
        hits.add(new Hit(x,y,18,18,b->configure(SIZE,b)));}
        for(int k=0;k<menu.val(HEIGHT)*menu.val(13);k++){
            int idx=busIndex(k),a=busX(k),b=busY(k),kind=menu.val(16+k);
            var stack=menu.item(rowSlot(k));
            box(a,b,18,18,over(a,b,18,18)?slot:deep,true);
            if(!stack.isEmpty()){
                if(kind==0){g.renderItem(stack,a+1,b+1);if(over(a,b,18,18))tip=stack;}
                else{
                    var content=ResourceIcon.of(stack,kind==2);content.draw(g,a+1,b+1);
                    if(content.texture()==null)category(kind==2,a+3,b+3);
                    if(over(a,b,18,18))hint=content.name();
                }
            }
            hits.add(new Hit(a,b,18,18,key->{if(key<=1)send("bus",4*idx+key);}));
        }
        for(int k=0;k<4;k++){
            int n=k,y=40+Math.min(0,offset)+19*k;
            box(182,y,18,18,deep,true);
            var card=menu.item(27+k);
            if(!card.isEmpty())g.renderItem(card,183,y+1);
            if(over(182,y,18,18))hint=card.isEmpty()?"Capacidade ou aceleração":msg(27+k)+" • "+menu.val(14)+" itens/op.";
            hits.add(new Hit(182,y,18,18,b->send("card",n)));
        }
        box(182,116,18,18,menu.val(15)==1?warn:deep,true);
        g.renderItem(net.minecraft.world.item.Items.REDSTONE.getDefaultInstance(),183,117);
        if(over(182,116,18,18))hint=menu.val(15)==1?"Exige sinal de redstone":"Sempre ativo";
        hits.add(new Hit(182,116,18,18,b->send("redstone",0)));
        scrollbar();
        if(!msg(37).isEmpty())label(8,27+offset,font.plainSubstrByWidth(msg(37),160),warn);
        label(7,126,"Inventário",sub);
        for(int k=0;k<36;k++)box(7+k%9*18,137+k/9*18+(k>=27?2:0),18,18,base,true);
    }
    private void quantity(){
        icon(184,49,20,rowSlot(order),"",false,null);
        var ordered=menu.item(rowSlot(order));var material=ProcessResource.of(ordered);
        String name=material==null?msg(rowSlot(order)):ResourceIcon.of(ordered,material.gas()).name();
        wrap(208,50,92,font.plainSubstrByWidth(name,154),txt);
        for(int i=0;i<4;i++){
            int n=new int[]{1,10,100,1000}[i],x=183+new int[]{0,24,52,85}[i],w=new int[]{22,26,31,37}[i];
            button(x,82,w,"+"+n,false,()->adjust(n));button(x,122,w,"-"+n,false,()->adjust(-n));
        }
        box(184,102,118,17,base,true);
        label(186,148,ProcessResource.of(menu.item(rowSlot(order)))==null?"Quantidade":"Quantidade em mB",sub);
        var requested=ProcessResource.of(menu.item(rowSlot(order)));
        label(186,163,requested==null?"Estoque  "+menu.amount(order):"Por ciclo  "+requested.amount()+" mB",txt);
        if(over(184,101,117,19))hint="Use 2*16 ou =32 para completar o estoque";
        button(183,185,47,"Voltar",false,()->{order=-1;setFocused(null);});
        button(232,185,68,"Fabricar",true,RequestAmount.requested(amount.getValue())>0?this::submit:null);
    }
    private void adjust(int n){
        String s=amount.getValue();int current=RequestAmount.requested(s);
        amount.setValue((s.startsWith("=")?"=":"")+Math.clamp(Math.max(current,0)+n,1,RequestAmount.MAX));setFocused(amount);
    }
    private void details(){
        int tab=menu.val(TAB),selected=menu.val(SELECT);
        if(order>=0){quantity();return;}
        if(tab==STOCK){
            if(menu.val(RESOURCES)>0){
                boolean both=menu.val(RESOURCES)==3;
                if(both)category(true,270,44+offset);
                category(menu.val(RESOURCES)==2,291,44+offset);
                int start=both?266:287;
                if(over(start,41+offset,307-start,19))hint="SSDs de fluidos e químicos";
                hits.add(new Hit(start,41+offset,307-start,19,b->tab(TANKS)));
            }
            if(menu.val(14)>0){
                g.renderItem(net.minecraft.world.item.Items.ENDER_CHEST.getDefaultInstance(),184,138);
                if(over(184,138,18,18))hint="Recuperar itens • "+menu.val(14);
                hits.add(new Hit(184,138,18,18,b->tab(RECOVERY)));
            }
        }else if(tab==BENCH || tab==PATTERNS){
            boolean pattern=tab==PATTERNS;
            label(184,50,pattern?(switch(menu.val(MODE)){case 5->"Máquina";case 2->"Processar";case 3->"Cortar";case 4->"Ferraria";default->"Padrão";}):"Bancada",mint);
            button(283,46,17,"X",false,()->send(pattern?"erase":"clear",-1));
            if(!pattern){
                hits.removeLast();
                hits.add(new Hit(283,46,17,16,b->send(b==1?"store":"clear",-1)));
            }
            if(over(283,46,17,16))hint=pattern?"Limpar grade":"Limpar • Esquerdo para inventário, direito para rede";
            for(int i=0;i<9;i++){
                int x=184+20*(i%3),y=67+20*(i/3);
                if(pattern){
                    if(menu.val(MODE)==3 && i>0 || menu.val(MODE)==4 && i>2)continue;
                    icon(x,y,20,27+i,menu.item(27+i).getCount()>1?""+menu.item(27+i).getCount():"",(menu.val(LINKS)&1<<i)!=0,null);
                    if((ghostMask&1<<i)!=0)fill(x+1,y+1,18,18,0x6684e3c4);
                }else box(x,y,20,20,slot,true);
            }
            label(250,92,"→",mint);
            if(pattern)pattern();
            else box(272,87,20,20,slot,true);
        }else if(tab==TANKS){
            if(menu.item(136+tankRow).isEmpty())tankRow=0;
            var stack=menu.item(136+tankRow);
            if(!stack.isEmpty()){
                boolean chemical=menu.item(27+tankRow).is(Reservoir.ssd(true));
                var content=ResourceIcon.of(stack,chemical);
                category(chemical,184,48);
                label(202,51,chemical?"SSD químico":"SSD de fluidos",mint);
                box(184,70,20,20,base,true);
                content.draw(g,186,72);
                label(209,76,font.plainSubstrByWidth(content.name(),91),txt);
                label(184,100,content.amount()+" / "+Reservoir.LIMIT+" mB",sub);
                fill(184,114,115,4,slot);
                fill(184,114,(int)(115*content.amount()/Reservoir.LIMIT),4,tankColor(chemical));
                wrap(184,132,114,msg(136+tankRow),sub);
                if(over(182,68,121,54))hint="Com recipiente • Esquerdo deposita, direito retira";
            }
        }else if(tab==RECOVERY){
            label(184,50,"Recuperação",mint);
            if(menu.item(0).isEmpty())label(184,72,"Nenhum item",sub);
            action(185,"Voltar à rede",false,()->tab(STOCK));
        }else{
            label(184,50,"Fila de produção",mint);
            if(selected<0 || menu.item(selected).isEmpty()){
                if(menu.item(0).isEmpty())label(184,72,"Sem pedidos",sub);return;
            }
            wrap(184,67,113,font.plainSubstrByWidth(msg(selected),175),txt);
            if(tab==QUEUE){
                int total=Math.max(1,menu.val(12)),done=Math.clamp(total-menu.amount(selected),0,total);
                label(184,92,"Etapas  "+done+" / "+total,sub);
                fill(184,133,114,3,slot);fill(184,133,114*done/total,3,mint);
                label(184,105,font.plainSubstrByWidth(msg(38),115),sub);
                label(184,118,font.plainSubstrByWidth(msg(39),115),mint);
                if(over(184,102,116,30))hint=msg(38)+" · "+msg(39);
                action(145,menu.val(PAUSED)==1?"Retomar":"Pausar",true,()->send("pause",selected));
                action(165,confirming?"Confirmar cancel.":"Cancelar pedido",false,()->{
                    if(confirming)send("cancel",selected);else confirming=true;
                });
            }
            action(185,"Ver padrão",false,()->send("inspect",selected));
        }
    }
    int modeX(int k){return leftPos<23?184+20*k:viewer?-21:316;}
    int modeY(int k){return leftPos<23?191:viewer?94+20*k:23+20*k;}
    private void pattern(){
        int saved=menu.val(INSTALLED),n=menu.val(15);
        boolean available=menu.val(MODE)!=0 && !menu.item(105).isEmpty();
        int[] modes={0,5,3,4};
        String[] names={"Bancada","Máquina","Cortador","Ferraria"};
        for(int k=0;k<4;k++){
            int mode=modes[k],x=modeX(k),y=modeY(k);
            int current=menu.val(MODE);
            boolean chosen=(current==1?0:current==2?5:current)==mode;

            box(x,y,19,19,chosen?slot:base,false);
            if(chosen)fill(x+1,y+17,17,1,mint);
            TerminalGlyph.draw(g,30+k,x+3,y+3,txt,mint,false);
            if(over(x,y,19,19))hint=names[k];
            if(!chosen)hits.add(new Hit(x,y,19,19,b->send("process",mode)));
        }
        if(menu.val(MODE)==5){
            if(menu.item(26).isEmpty() && !menu.item(139).isEmpty())editingFluid=true;
            if(menu.item(139).isEmpty() && !menu.item(26).isEmpty())editingFluid=false;
            for(boolean liquid:new boolean[]{true,false}){
                if(!liquid && !chemicalTarget())continue;
                int x=liquid?184:208;
                box(x,172,20,20,slot,true);
                var sample=menu.item(liquid?139:26);
                if(sample.isEmpty()){
                    category(!liquid,x+3,175);
                    if(over(x,172,20,20))hint=liquid?"Fluido opcional • balde ou tanque":"Químico opcional • tanque";
                }else{
                    var c=ResourceIcon.of(sample,!liquid);c.draw(g,x+2,174);
                    if(over(x,172,20,20))hint=c.name()+" • "+c.amount()+" mB • Direito remove";
                    if(editingFluid==liquid){
                        fill(x+1,190,18,1,mint);
                        box(232,173,41,18,base,true);label(278,178,"mB",sub);
                        chemicalAmount.visible=true;chemicalAmount.setY(topPos+178);
                        if(!chemicalAmount.isFocused() && !chemicalAmount.getValue().equals(Long.toString(c.amount())))chemicalAmount.setValue(Long.toString(c.amount()));
                        if(over(232,173,41,18))hint="mB por execução • Enter para aplicar";
                    }
                }
                hits.add(new Hit(x,172,20,20,b->{
                    editingFluid=liquid;
                    if(b==1 || !menu.getCarried().isEmpty())send(liquid?"fluid":"dose",b==1?0:liquid?1000:1);
                }));
            }
            for(int k=0;k<3;k++){
                int index=k,y=outputY(k);
                if(k!=0){
                    var side=menu.item(139+k);
                    icon(272,y,20,139+k,side.getCount()>1?""+side.getCount():"",false,null);
                }
                hits.add(new Hit(272,y,20,20,b->send("output",index,b==1?"-":"")));
                if(over(272,y,20,20) && ProcessResource.of(menu.item(k==0?36:139+k))==null)hint=(k==0?"Saída principal":"Subproduto "+k)+" • Alt + recipiente para mB";
            }
        }
        icon(272,87,20,36,menu.item(36).getCount()>1?""+menu.item(36).getCount():"",false,null);
        if(menu.val(MODE)==5){
            fill(272,88,1,18,mint);
            g.pose().pushPose();g.pose().translate(0,0,230);
            for(int i=0;i<PatternRoute.SIZE;i++){
                int code=menu.val(ROUTE+i);
                if(code==0)continue;
                int px=i<9?184+i%3*20:i<12?272:i==12?184:208;
                int py=i<9?67+i/3*20:i<12?outputY(i-9):172;
                fill(px+1,py+1,7,8,deep);
                label(px+2,py+1,"·↑↓FTED".substring(code&7,(code&7)+1),mint);
            }
            g.pose().popPose();
        }
        if(available && menu.val(MODE)!=5 && over(272,87,20,20))hint=msg(36)+" • "+msg(38);
        if(menu.val(11)!=0)button(245,46,17,"<",false,()->send("back",0));
        if(menu.val(ALTS)>1)button(264,46,17,">",false,()->send("variant",0));
        if(over(245,46,17,16) && menu.val(11)!=0)hint="Padrão anterior";
        if(over(264,46,17,16) && menu.val(ALTS)>1)hint="Outra receita";
        icon(184,141,22,104,menu.item(104).isEmpty()?"":""+menu.item(104).getCount(),false,b->send("blank",b));
        if(over(184,141,22,22))hint="Padrões em branco • "+n+" extras na rede e inventário";
        button(212,144,52,"→",true,!available || saved==1?null:()->send(saved==2?"replace":"save",0));
        if(over(212,144,52,16))hint=saved==1?"Já instalado":saved==2?"Substituir no provedor":"Gravar no provedor";
        icon(271,141,22,105,"",false,b->{
            if(!menu.getCarried().isEmpty())send("paper",0);
            else if(available)send("paper",0);
        });
        if(over(271,141,22,22))hint=menu.getCarried().isEmpty()?"Retirar cópia • 1 padrão em branco":"Carregar padrão";
        if(saved==1 && over(271,141,22,22))hint=msg(39)+" • Cópia custa 1 padrão";
        else if(saved==2){button(272,192,20,"+",false,()->send("save",0));if(over(272,192,20,16))hint="Instalar como outra opção";}
    }
    @Override protected void renderLabels(GuiGraphics graphics,int x,int y){}

    @Override public void render(GuiGraphics graphics,int x,int y,float partial){
        if(menu.val(TAB)==BUS || menu.val(TAB)==GENERATOR || menu.val(TAB)==ANALYZER){imageWidth=208;leftPos=(width-imageWidth)/2;}
        int lines=(menu.val(TAB)==STOCK || menu.val(TAB)==BUS) && order<0 && !settings?Math.clamp(menu.val(HEIGHT),2,5):3;
        offset=(3-lines)*20;topPos=anchor-offset/2;
        search.setY(topPos+48+offset);amount.setY(topPos+107);
        super.render(graphics,x,y,partial);
        if(settings)return;
        if(dragPattern>=0){
            graphics.pose().pushPose();graphics.pose().translate(0,0,400);
            graphics.renderItem(menu.item(dragPattern),x-8,y-8);graphics.pose().popPose();
        }else if(menu.getCarried().isEmpty()){
            int route=routeAt(x,y);
            if(route>=0 && (hasControlDown() || hasAltDown() || menu.val(ROUTE+route)!=0))
                hint=PatternRoute.describe(menu.val(ROUTE+route))+" · Ctrl + clique: face · Alt + roda: slot";
            if(!hint.isEmpty())graphics.renderTooltip(font,Component.literal(hint),x,y);
            else if(!tip.isEmpty())graphics.renderTooltip(font,tip,x,y);
            else renderTooltip(graphics,x,y);
        }
    }
    @Override protected void renderBg(GuiGraphics graphics,float partial,int x,int y){
        g=graphics;mx=x-leftPos;my=y-topPos;hits.clear();tip=ItemStack.EMPTY;hint="";
        int t=menu.val(TAB);chemicalAmount.visible=false;
        if(seen!=menu.val(REV)){
            seen=menu.val(REV);order=-1;confirming=false;
            if(lastTab!=t){if(lastTab!=-1){search.setValue(external()?externalText():"");if(external())searchDelay=1;}lastTab=t;}
            if(menu.val(MODE)!=0 && !search.isFocused() && !chemicalAmount.isFocused())setFocused(null);
        }
        boolean light=prefs.on(THEME);
        txt=light?0xff162835:0xffedf5f7;sub=light?0xff354d58:0xffb8cbd6;
        mint=light?0xff146b59:0xff84e3c4;base=light?0xffcbd3da:0xff343f4a;
        deep=light?0xffacbac4:0xff202b34;slot=light?0xffe2e9ed:0xff495966;
        edge=light?0xfffcfeff:0xff657681;shade=light?0xff889ba8:0xff1b242e;
        warn=light?0xff8a2e14:0xffffb783;
        g.pose().pushPose();g.pose().translate(leftPos,topPos,0);
        int panelHeight=compact?212:224;
        fill(-2,offset-2,imageWidth+4,panelHeight+4-offset,0xff101820);box(0,offset,imageWidth,panelHeight-offset,base,false);
        if(settings){search.visible=false;amount.visible=false;preferences();g.pose().popPose();return;}
        if(t==ANALYZER){search.visible=false;amount.visible=false;setFocused(null);analyzer();g.pose().popPose();return;}
        if(t==GENERATOR){search.visible=false;amount.visible=false;setFocused(null);generator();g.pose().popPose();return;}
        if(t==BUS){search.visible=false;amount.visible=false;setFocused(null);bus();g.pose().popPose();return;}
        rail();
        label(8,8+offset,"N E X U S",mint);label(63,8+offset,"Terminal",txt);
        int channels=menu.val(CHANNELS);
        if(channels<0)label(116,8+offset,"Offline",warn);
        for(int i=0;i<TABS.length;i++){int j=i;button(7+75*i,23+offset,74,TABS[i],t==j,()->tab(j));}
        search.visible=!external();
        amount.visible=order>=0;
        grid();details();
        String status=msg(37);
        if(!status.isEmpty()){
            if(compact){
                fill(60,5+offset,131,14,base);
                label(62,8+offset,font.plainSubstrByWidth(status,127),warn);
                if(over(60,5+offset,131,14))hint=status;
            }else{
                label(9,212,font.plainSubstrByWidth(status,297),warn);
                if(over(9,210,297,13))hint=status;
            }
        }
        g.pose().popPose();
        if(search.visible){search.setTextColor(txt);search.render(g,x,y,partial);}
        if(chemicalAmount.visible){chemicalAmount.setTextColor(txt);chemicalAmount.render(g,x,y,partial);}
        if(amount.visible){amount.setTextColor(txt);amount.render(g,x,y,partial);}

    }
}

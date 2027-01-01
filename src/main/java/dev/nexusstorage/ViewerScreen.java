package dev.nexusstorage;

import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.*;

final class ViewerScreen extends AbstractContainerScreen<ViewerMenu> {
    private final CraftScreen parent;
    private final CraftDemo.Recipe original;
    private String status="";
    private CraftDemo.Recipe confirmed;
    private Button save;
    ViewerScreen(ViewerMenu menu,Inventory inventory,Component title){
        super(menu,inventory,title);
        parent=null;original=null;imageWidth=192;imageHeight=168;
    }
    ViewerScreen(CraftScreen parent,Inventory inventory,CraftDemo.Recipe original){
        super(new ViewerMenu(0,inventory),inventory,Component.literal("Nexus • Padrões"));
        this.parent=parent;this.original=original;menu.pending=original;
        imageWidth=192;imageHeight=168;
    }
    @Override protected void init(){
        super.init();
        status="";
        save=addRenderableWidget(Button.builder(Component.literal(original==null?"Salvar padrão":"Atualizar slot"),b->install())
            .bounds(leftPos+7,topPos+141,110,20).build());
        addRenderableWidget(Button.builder(Component.literal("Voltar"),b->{
            if(parent==null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,0);
            else onClose();
        })
            .bounds(leftPos+121,topPos+141,64,20).build());
    }
    private void install(){
        var r=menu.pending;
        if(r==null)return;
        if(parent==null){
            net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                new SavePattern(menu.containerId,net.minecraft.resources.ResourceLocation.parse(r.source())));
            return;
        }
        if(parent.demo.active())return;
        var d=parent.demo;
        if(original!=null){
            if(original.item()!=r.item()){status="Escolha o mesmo produto";return;}
            if(!d.saved.contains(original) || d.saved.contains(r)){status="Padrão já instalado";return;}
            if(!r.equals(confirmed)){confirmed=r;status="Clique de novo para trocar";return;}
            var saved=new ArrayList<>(d.saved);
            saved.set(saved.indexOf(original),r);
            d.saved.clear();d.saved.addAll(saved);
        }else{
            var draft=new PatternDraft(d,r);
            var match=draft.match();
            if(match!=null && match.item()==r.item() && match.yieldCount()==r.yieldCount() && match.furnace()==r.furnace()
                && match.blast()==r.blast() && match.inputs().size()==r.inputs().size() && match.inputs().containsAll(r.inputs())
                && r.source().equals(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(r.item()).toString())){
                if(!draft.apply(true)){status="Falta padrão em branco";return;}
                r=match;
            }else if(!d.saved.contains(r)){
                if(d.blanks>0)d.blanks--;
                else if(d.bag>0)d.bag--;
                else{status="Falta padrão em branco";return;}
                d.saved.add(r);
            }
        }
        parent.installed(r);
        onClose();
    }
    @Override public void onClose(){if(parent==null)super.onClose();else minecraft.setScreen(parent);}
    @Override public void render(GuiGraphics g,int x,int y,float partial){
        super.render(g,x,y,partial);
        if(menu.pending==null)return;
        int a=x-leftPos-8,b=y-topPos-41;
        if(a>=0 && b>=0 && a<63 && b<63){
            Item part=menu.pending.layout().get(a/21+b/21*3);
            if(part!=Items.AIR)g.renderTooltip(font,part.getDefaultInstance(),x,y);
        }
    }
    @Override public void removed(){if(parent==null)super.removed();}
    @Override protected void renderLabels(GuiGraphics g,int x,int y){}
    @Override protected void renderBg(GuiGraphics g,float partial,int mx,int my){
        int x=leftPos,y=topPos;
        g.fill(x,y,x+192,y+168,0xff1c2933);
        g.drawString(font,"NEXUS  /  Padrões",x+8,y+8,0xff8ee4cc,false);
        g.drawString(font,"Use + na receita do JEI ou EMI",x+8,y+23,0xffdbe7ed,false);
        var r=menu.pending;
        save.active=r!=null && (parent==null || !parent.demo.active());
        for(int i=0;i<9;i++){
            int a=x+8+i%3*21,b=y+41+i/3*21;
            g.fill(a,b,a+20,b+20,0xff4c606e);
            if(r==null || r.layout().get(i)==Items.AIR)continue;
            g.renderItem(r.layout().get(i).getDefaultInstance(),a+2,b+2);
            if(parent!=null && !menu.options.isEmpty() && menu.options.get(i).size()>1)g.fill(a,b,a+5,b+2,0xff8ee4cc);
        }
        if(r!=null){
            g.drawString(font,r.machine(),x+83,y+43,0xff8ee4cc,false);
            g.drawString(font,"->",x+82,y+65,0xffdbe7ed,false);
            ItemStack out=new ItemStack(r.item(),r.yieldCount());
            g.renderItem(out,x+105,y+61);g.renderItemDecorations(font,out,x+105,y+61);
            g.drawWordWrap(font,out.getHoverName(),x+82,y+84,102,0xffdbe7ed);
            g.drawString(font,font.plainSubstrByWidth(r.source(),174),x+8,y+109,0xffaac5d6,false);
        }
        g.drawString(font,parent==null?"Salva a receita, aceita tags":!status.isEmpty()?status:menu.options.stream().anyMatch(o->o.size()>1)?"Clique na marca para alternar":"Prévia • rede simulada",x+8,y+126,0xffefcf94,false);
    }
    @Override public boolean mouseClicked(double x,double y,int button){
        int a=(int)x-leftPos-8,b=(int)y-topPos-41;
        if(a>=0 && b>=0 && a<63 && b<63){if(parent!=null)menu.cycle(a/21+b/21*3);confirmed=null;status="";return true;}
        return super.mouseClicked(x,y,button);
    }
}

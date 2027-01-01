package dev.nexusstorage;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;

/** Dev-only layout fixture. The client resolves all icons from real item stacks. */
final class TerminalPreview extends Screen {
    boolean light;
    private int text,muted,accent,base,recess,slot,rim,shadow;
    private static final String[] LABELS={"Estoque","Padrões","Fabricação","Discos","Rede"};
    private static final Item[] STOCK={
        Items.IRON_INGOT,Items.COPPER_INGOT,Items.GOLD_INGOT,Items.REDSTONE,Items.QUARTZ,Items.IRON_BLOCK,Items.DIAMOND,Items.EMERALD,Items.COAL,
        Items.LAPIS_LAZULI,Items.AMETHYST_SHARD,Items.GLOWSTONE_DUST,Items.RAW_IRON,Items.ENDER_PEARL,Items.NETHERITE_INGOT,Items.GLASS,Items.OAK_LOG,Items.OAK_PLANKS,
        Items.STICK,Items.PAPER,Items.BOOK,Items.REPEATER,Items.COMPARATOR,Items.PISTON,Items.HOPPER,Items.CHEST,Items.FURNACE,
        Guide.item("logic"),Guide.item("calculation"),Guide.item("engineering"),Guide.item("core_1k"),Guide.item("case"),
        Guide.item("ssd_1k"),Guide.item("cable_cat6"),Guide.item("drive"),Guide.item("controller")};
    private static final int[] Q={8420,6540,3216,2884,1520,840,524,398,256,184,136,124,107,68,42,38,36,32,31,28,26,24,22,20,18,17,16,15,14,13,12,11,10,9,8,7};
    private static final Item[] HOT={Guide.item("manual"),Items.DIAMOND_PICKAXE,Items.DIAMOND_SWORD,Items.TORCH,Items.COOKED_BEEF,Guide.item("terminal"),Guide.item("cable_cat6"),Guide.item("importer"),Guide.item("exporter")};
    TerminalPreview(){super(Component.literal("Nexus"));}
    private void rect(GuiGraphics g,int x,int y,int w,int h,int c){g.fill(x,y,x+w,y+h,c);}
    private void txt(GuiGraphics g,String s,int x,int y,int c){g.drawString(font,s,x,y,c,false);}
    private void mid(GuiGraphics g,String s,int x,int y,int w,int c){txt(g,s,x+(w-font.width(s))/2,y,c);}
    private void bevel(GuiGraphics g,int x,int y,int w,int h,int fill,boolean down){
        rect(g,x,y,w,h,down?shadow:rim);
        rect(g,x+1,y+1,w-1,h-1,down?rim:shadow);
        rect(g,x+1,y+1,w-2,h-2,fill);
    }
    private void cell(GuiGraphics g,int x,int y,Item item,int count,boolean focus){
        bevel(g,x,y,20,20,item==null?base:slot,true);
        if(focus){rect(g,x,y,20,20,accent);rect(g,x+1,y+1,18,18,slot);}
        if(item==null)return;
        ItemStack stack=item.getDefaultInstance();
        g.renderItem(stack,x+2,y+2);
        if(count>1){
            String label=count>=1000?(count/1000)+","+(count%1000/100)+"k":""+count;
            g.pose().pushPose();
            g.pose().translate(x+19,y+13,210);
            g.pose().scale(.75f,.75f,1);
            rect(g,-font.width(label)-1,-1,font.width(label)+2,9,0x99131c26);
            g.drawString(font,label,-font.width(label),0,0xffffffff,true);
            g.pose().popPose();
        }
    }
    @Override public void render(GuiGraphics g,int mx,int my,float partial){
        renderBackground(g,mx,my,partial);
        text=light?0xff162835:0xffedf5f7;muted=light?0xff354d58:0xffb8cbd6;
        accent=light?0xff146b59:0xff84e3c4;base=light?0xffcbd3da:0xff343f4a;
        recess=light?0xffacbac4:0xff202b34;slot=light?0xffe2e9ed:0xff495966;
        rim=light?0xfffcfeff:0xff657681;shadow=light?0xff889ba8:0xff1b242e;
        g.pose().pushPose();g.pose().translate((width-342)/2,(height-234)/2,0);
        rect(g,-2,-2,346,238,0xff101820);bevel(g,0,0,342,234,base,false);
        txt(g,"N E X U S",8,7,accent);txt(g,"Terminal de rede",65,7,muted);
        rect(g,199,9,4,4,accent);txt(g,"Online",207,7,accent);
        bevel(g,248,4,71,14,slot,false);mid(g,light?"Tema claro":"Tema escuro",248,7,71,text);
        bevel(g,321,4,14,14,slot,false);txt(g,"?",326,7,text);
        for(int i=0;i<5;i++){
            int x=7+i*66;rect(g,x,21,64,16,i==0?recess:slot);
            mid(g,LABELS[i],x,25,64,i==0?accent:muted);
        }
        rect(g,7,36,64,1,accent);
        bevel(g,7,41,131,14,recess,true);txt(g,"Buscar item...",12,44,muted);txt(g,"/",129,44,muted);
        bevel(g,141,41,46,14,slot,false);mid(g,"Qtd.",141,44,46,text);
        for(int i=0;i<27;i++){
            int k=i<18?i:i+9;
            cell(g,7+20*(i%9),58+20*(i/9),STOCK[k],Q[k],i==0);
        }
        txt(g,"Inventário",7,123,text);
        for(int i=0;i<36;i++){
            Item item=i<6?STOCK[i]:i>=27?HOT[i-27]:null;
            cell(g,7+20*(i%9),135+20*(i/9)+(i>=27?3:0),item,i<6?new int[]{24,16,5,64,32,4}[i]:i==30?28:i==31?12:i==33?16:1,false);
        }
        bevel(g,193,41,142,116,recess,true);
        txt(g,"Bancada",201,48,text);txt(g,"3 x 3",297,48,accent);
        rect(g,200,60,127,1,base);
        for(int i=0;i<9;i++)cell(g,202+20*(i%3),66+20*(i/3),i==4?Items.COPPER_INGOT:i==7?Items.REDSTONE:null,1,false);
        txt(g,"->",271,92,accent);cell(g,297,86,Guide.item("cable_copper"),4,true);
        cell(g,202,86,Items.COPPER_INGOT,1,false);
        bevel(g,201,132,126,18,accent,false);mid(g,"Fabricar 4 cabos",201,137,126,recess);
        bevel(g,193,161,142,57,recess,true);
        txt(g,"Item selecionado",201,167,muted);cell(g,201,179,Items.IRON_INGOT,1,false);
        txt(g,"Barra de ferro",227,180,text);txt(g,"8.420 no estoque",227,191,accent);
        bevel(g,201,202,126,13,slot,false);mid(g,"Retirar 1 unidade",201,205,126,text);
        txt(g,"7 / 16 canais",8,222,muted);txt(g,"32.400 FE",107,222,muted);
        txt(g,"5 / 8 baias",193,222,muted);txt(g,"Mini Rack 6U",269,222,accent);
        g.pose().popPose();
    }
}

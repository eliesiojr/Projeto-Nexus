package dev.nexusstorage;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

final class ThermalScreen extends AbstractContainerScreen<ThermalMenu> {
    private static boolean night;
    private boolean loop;
    private String tip;
    private int ink, tile, accent;
    private static final String[] MODES={"Auto","25%","50%","75%","100%"};
    private static final String[] STATUS={"Aguardando ciclo","Saída cheia","Falta fluido","Faltam ingredientes","Falta energia","Torre incompleta"};
    ThermalScreen(ThermalMenu m,Inventory inv,Component title){
        super(m,inv,title);
        imageWidth=222;imageHeight=214;
    }
    @Override protected void renderLabels(GuiGraphics g,int x,int y){}
    private void text(GuiGraphics g,String s,int x,int y){
        g.drawString(font,s,x-font.width(s)/2,y,ink,false);
    }
    private void key(GuiGraphics g,String s,int x,int y,int w,boolean selected){
        g.fill(x,y,x+w,y+15,tile);
        if(selected)g.fill(x,y+13,x+w,y+15,accent);
        text(g,s,x+w/2,y+3);
    }
    @Override protected void renderBg(GuiGraphics g,float partial,int mx,int my){
        g.pose().pushPose();
        g.pose().translate(leftPos,topPos,0);
        int x=mx-leftPos,y=my-topPos;
        tip=null;
        ink=night?0xffe0eeee:0xff19303d;
        tile=night?0xff314653:0xffe7eef2;
        accent=night?0xff49dac4:0xff007868;
        g.fill(0,0,222,214,night?0xff192831:0xffc3d1da);
        g.fill(0,0,222,2,accent);
        int type=menu.get(0);
        text(g,switch(type){case 1->"Desmineralizador";case 2->"Misturador";default->"Torre PG25";},59,9);
        if(type==3)key(g,loop?"Produção":"Circuito",115,5,60,loop);
        key(g,night?"Claro":"Escuro",177,5,40,false);
        int energy=menu.amount(3),cap=menu.amount(5);
        text(g,"FE",14,26);
        g.fill(8,37,20,92,0xff14222c);
        g.fill(10,90-(int)(51L*energy/Math.max(1,cap)),18,90,0xff77cf65);
        if(x>=6&&x<23&&y>=25&&y<94)tip=energy+" / "+cap+" FE";
        String[] labels=loop?new String[]{"Quente","Morno","Frio"}:switch(type){
            case 1->new String[]{"Água","Tratada"};
            case 2->new String[]{"Tratada","Concentrado"};
            default->new String[]{"Tratada","Concentr.","PG25"};
        };
        boolean active=!loop&&menu.get(1)>0&&menu.get(16)>0;
        for(int i=0;i<labels.length;i++){
            int cx=labels.length==3?50+i*69:68+i*102;
            int n=loop?menu.amount(10+i*2):menu.get(7+i);
            int max=Math.max(1,menu.get(21));
            int color=loop?(i==0?0xffed7153:i==1?0xffdcac55:0xff52c7ee)
                :i==0?0xff529ee4:i==1&&type!=1?0xffb083dc:0xff39c6ad;
            text(g,labels[i],cx,26);
            g.fill(cx-19,37,cx+19,78,0xff152632);
            if(!loop)g.fill(cx-17,76-37*n/max,cx+17,76,color);
            else g.fill(cx-17,39,cx+17,41,color);
            g.drawCenteredString(font,n+"",cx,54,0xffffffff);
            if(Math.abs(x-cx)<20&&y>=37&&y<78)tip=n+(loop?"":" / "+max)+" mB";
            if(i>0){
                int mid=cx-(labels.length==3?35:51);
                text(g,type==3&&!loop&&i==1?"+":">",mid,54);
                if(active){
                    int pos=mid-10+(int)(minecraft.level.getGameTime()%18);
                    g.fill(pos,66,pos+3,68,accent);
                }
            }
        }
        String status=loop?"Circuito sem conexão":menu.get(1)==0?"Desligada":active?
            menu.get(16)+" mB/s":STATUS[menu.get(17)];
        text(g,status,119,84);
        if(!loop && menu.get(1)>0 && menu.get(22)>0 && menu.get(17)==0 && !active){
            g.fill(79,94,159,96,tile);
            g.fill(79,94,79+20*menu.get(22),96,accent);
            if(x>=79 && x<159 && y>=82 && y<97)tip="Próximo lote: "+25*menu.get(22)+"%";
        }
        if(!loop){
            key(g,menu.get(1)==0?"Ligar":"Pausar",6,98,45,menu.get(1)>0);
            for(int i=0;i<5;i++)key(g,MODES[i],53+i*33,98,31,menu.get(2)==i);
            if(x>=53&&x<84&&y>=98&&y<113)tip="Máximo possível com os recursos disponíveis";
        }
        if(type==2){
            var ingredients=new net.minecraft.world.item.Item[]{
                net.minecraft.world.item.Items.SUGAR,net.minecraft.world.item.Items.SLIME_BALL,net.minecraft.world.item.Items.REDSTONE};
            for(int i=0;i<3;i++){
                int left=32+58*i;
                var stack=ingredients[i].getDefaultInstance();
                g.renderItem(stack,left,115);
                text(g,menu.get(18+i)+(i==0?"/4":"/1"),left+33,119);
                if(x>=left&&x<left+50&&y>=115&&y<131)tip=stack.getHoverName().getString()+" • clique na máquina para inserir";
            }
        }
        for(var slot:menu.slots)g.fill(slot.x-1,slot.y-1,slot.x+16,slot.y+16,tile);
        g.pose().popPose();
    }
    @Override public boolean mouseClicked(double mx,double my,int b){
        double x=mx-leftPos,y=my-topPos;
        if(b==0&&y>=5&&y<20){
            if(x>=177&&x<217){night=!night;return true;}
            if(menu.get(0)==3&&x>=115&&x<175){loop=!loop;return true;}
        }
        if(b==0&&!loop&&y>=98&&y<113){
            for(int i=0;i<=5;i++){
                int start=i==0?6:53+(i-1)*33;
                if(x>=start&&x<start+(i==0?45:31)){
                    minecraft.gameMode.handleInventoryButtonClick(menu.containerId,i);
                    return true;
                }
            }
        }
        return super.mouseClicked(mx,my,b);
    }
    @Override public void render(GuiGraphics g,int x,int y,float partial){
        super.render(g,x,y,partial);
        renderTooltip(g,x,y);
        if(tip!=null)g.renderTooltip(font,Component.literal(tip),x,y);
    }
}

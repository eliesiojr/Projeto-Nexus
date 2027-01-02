package dev.nexusstorage;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

final class ThermalScreen extends AbstractContainerScreen<ThermalMenu> {
    private static boolean night=true;
    private static final String[] MODES={"Auto","25%","50%","75%","100%"};
    private static final String[] STATUS={"Aguardando","Saída cheia","Falta fluido","Faltam itens","Falta FE","Incompleta","Sem circuito"};
    private final int[] history=new int[48];
    private int samples,ink,well,edge,mint,muted,base;
    private long last=-1;
    private String tip;
    private boolean loop;
    ThermalScreen(ThermalMenu m,Inventory inv,Component title){
        super(m,inv,title);
        imageWidth=300;imageHeight=236;
    }
    @Override protected void renderLabels(GuiGraphics g,int x,int y){}
    @Override protected void containerTick(){
        long tick=minecraft.level.getGameTime();
        if(last<0||tick-last>=20){
            last=tick;
            history[samples++%history.length]=menu.get(16);
        }
    }
    private void text(GuiGraphics g,String s,int x,int y,int c){
        g.drawString(font,s,x-font.width(s)/2,y,c,false);
    }
    private void frame(GuiGraphics g,int x,int y,int w,int h,int border,int fill){
        g.fill(x,y,x+w,y+h,border);
        g.fill(x+1,y+1,x+w-1,y+h-1,fill);
    }
    private void tank(GuiGraphics g,int cx,int i,String name,int color,int x,int y){
        boolean stages=loop||menu.get(0)==5;
        boolean large=stages&&i==1;
        int w=large?23:17,top=large?34:39,bottom=large?95:91;
        int n=stages?menu.amount(10+i*2):menu.get(7+i);
        int max=loop?Math.max(16000,n):Math.max(1,menu.get(21));
        text(g,name,cx,top-11,large?mint:ink);
        frame(g,cx-w,top,2*w,bottom-top,edge,well);
        int surface=bottom-2-(int)((long)(bottom-top-4)*n/max);
        if(n>0){
            surface=Math.min(bottom-3,surface);
            g.fillGradient(cx-w+2,surface,cx+w-2,bottom-2,color,0xff000000|((color&0xfefefe)>>>1));
            g.fill(cx-w+2,surface,cx+w-2,surface+1,0x99ffffff);
            if(menu.get(16)>0&&menu.get(1)>0&&!loop)
                for(int j=0;j<8;j++){
                    int by=bottom-4-(int)((minecraft.level.getGameTime()/2+j*7)%47);
                    int bx=cx-w+4+j*11%(w*2-9);
                    if(by>surface)g.fill(bx,by,bx+2,by+2,0x5fffffff);
                }
        }
        g.fill(cx-w+5,top+2,cx-w+7,bottom-2,0x23ffffff);
        for(int j=1;j<10;j++){
            int yy=top+(bottom-top)*j/10;
            g.fill(cx+w-(j%2==0?7:5),yy,cx+w-1,yy+1,0x9992b0bd);
        }
        text(g,n+" mB",cx,bottom+3,ink);
        if(Math.abs(x-cx)<=w&&y>=top&&y<bottom)tip=name+" • "+n+(loop?"":" / "+max)+" mB";
    }
    private void graph(GuiGraphics g){
        frame(g,185,154,103,76,edge,well);
        for(int i=0;i<4;i++)g.fill(187,166+i*16,286,167+i*16,0x207899ab);
        int peak=1;
        for(int n:history)peak=Math.max(peak,n);
        int prev=-1;
        for(int i=0;i<Math.min(48,samples);i++){
            int x=188+2*i,v=history[(Math.max(0,samples-48)+i)%48],y=225-v*55/peak;
            g.fill(x,y,x+2,227,0x3321c4ab);
            if(prev<0)prev=y;
            g.fill(x,Math.min(prev,y),x+2,Math.max(prev,y)+1,mint);
            prev=y;
        }
        text(g,menu.get(16)+" mB/s",236,158,ink);
    }
    @Override protected void renderBg(GuiGraphics g,float partial,int mx,int my){
        g.pose().pushPose();
        g.pose().translate(leftPos,topPos,0);
        int x=mx-leftPos,y=my-topPos,type=menu.get(0);
        tip=null;
        base=night?0xff1b2a35:0xffe5edf0;
        well=night?0xff0e1d27:0xffcbd9e0;
        edge=night?0xff405968:0xff91a8b2;
        mint=night?0xff43e2cc:0xff00685c;
        ink=night?0xffedf6ff:0xff182e3a;
        muted=night?0xffa9c1d1:0xff435c69;
        int gold=night?0xffffbd49:0xff975600;
        frame(g,0,0,300,236,edge,base);
        g.fill(1,20,299,21,edge);g.fill(1,138,299,139,edge);
        labelHeader(g,type,x,y);
        int energy=menu.amount(3),cap=Math.max(1,menu.amount(5));
        text(g,"FE",18,28,gold);
        frame(g,12,39,12,53,edge,well);
        for(int j=0;j<16;j++)if(energy*16L>j*(long)cap)
            g.fill(14,87-j*3,22,89-j*3,gold);
        text(g,100L*energy/cap+"%",18,96,gold);
        if(x<33&&y>22&&y<108)tip=energy+" / "+cap+" FE";
        boolean stages=loop||type==5;
        String[] names=stages?new String[]{"Quente","Morno","Frio"}:switch(type){
            case 1->new String[]{"Água","Tratada"};
            case 2->new String[]{"Tratada","Concentrado"};
            default->new String[]{"Tratada","Concentrado","PG25"};
        };
        for(int i=0;i<names.length;i++){
            int cx=names.length==3?66+98*i:79+167*i;
            int color=stages?(i==0?0xfff48646:i==1?0xff2ed9b5:0xff58b9fc)
                :i==0?0xff52affd:i==1&&type!=1?0xffb487e6:0xff3ddac4;
            tank(g,cx,i,names[i],color,x,y);
            if(i>0){
                int mid=cx-(names.length==3?49:84);
                boolean plus=type>=3&&!stages&&i==1;
                frame(g,mid-15,56,30,14,edge,well);
                if(plus)text(g,"+",mid,59,ink);
                else for(int k=0;k<3;k++)
                    text(g,">",mid-8+k*8,59,!loop&&menu.get(1)>0&&menu.get(16)>0&&minecraft.level.getGameTime()/5%3==k?mint:muted);
            }
        }
        if(type==5){
            g.pose().pushPose();g.pose().translate(115,72,0);g.pose().scale(.8f,.8f,1);
            text(g,"Radiador",0,0,muted);g.pose().popPose();
            g.pose().pushPose();g.pose().translate(213,72,0);g.pose().scale(.8f,.8f,1);
            text(g,"Compressor",0,0,muted);g.pose().popPose();
        }
        if(type==2)for(int i=0;i<3;i++){
            int px=122+30*i;
            var item=switch(i){case 0->net.minecraft.world.item.Items.SUGAR;case 1->net.minecraft.world.item.Items.SLIME_BALL;default->net.minecraft.world.item.Items.REDSTONE;};
            g.renderItem(item.getDefaultInstance(),px+3,33);
            text(g,""+menu.get(18+i),px+11,77,ink);
            if(x>=px&&x<px+24&&y>=30&&y<90)tip=item.getDescription().getString()+" • "+(i==0?4:1)+" por lote";
        }
        if(loop){
            text(g,"Radiador",115,72,muted);text(g,"Compressor",213,72,muted);
            text(g,"Circuito legado desativado",150,120,muted);
        }else{
            frame(g,11,112,278,21,edge,well);
            for(int i=0;i<5;i++){
                int start=13+i*55;
                boolean selected=menu.get(2)==i;
                if(selected)frame(g,start,114,54,17,mint,night?0xff144d49:0xffbce9e2);
                text(g,MODES[i],start+27,119,selected?mint:muted);
            }
            if(x>=13&&x<67&&y>=114&&y<131)tip="Máximo possível com os recursos disponíveis";
            if(menu.get(1)>0 && menu.get(22)>0 && menu.get(17)==0 && menu.get(16)==0)
                g.fill(12,109,12+69*menu.get(22),111,mint);
        }
        g.drawString(font,"Inventário",13,143,muted,false);
        if(type==5){
            text(g,"Reposição "+menu.get(7)+" mB",126,143,muted);
            if(x>=76&&x<177&&y>=143&&y<152)tip="Reposição PG25 • "+menu.get(7)+" / "+menu.get(23)+" mB";
        }
        for(var slot:menu.slots)frame(g,slot.x-1,slot.y-1,18,18,edge,well);
        if(!loop){
            text(g,type==5?"Circulação":"Produção",236,143,muted);graph(g);
            if(x>=185&&x<288&&y>=154&&y<230)tip="Últimos "+Math.min(48,samples)+" s • escala automática";
        }else{
            text(g,"Retorno",236,162,muted);
            text(g,"Quente > Morno",236,176,ink);
            text(g,"Resfriamento",236,197,muted);
            text(g,"Morno > Frio",236,211,ink);
        }
        g.pose().popPose();
    }
    private void labelHeader(GuiGraphics g,int type,int x,int y){
        text(g,"NEXUS",23,6,mint);
        g.fill(43,5,44,16,edge);
        String title=loop?"Refrigeração":type==1?"Desmineralizador":type==2?"Concentrado":type==4?"Misturador PG25":type==5?"Torre em V":"Torre antiga";
        g.drawString(font,title,49,6,ink,false);
        boolean on=menu.get(1)==1;
        String state=loop?"Inativo":!on?"Pausada":menu.get(16)>0?(type==5?"Resfriando":"Produzindo"):STATUS[menu.get(17)];
        text(g,state,185,6,on&&!loop&&menu.get(16)>0?mint:muted);
        if(type==3){
            frame(g,223,3,34,15,edge,well);
            text(g,loop?"Voltar":"Fluxo",240,6,ink);
        }
        frame(g,260,3,15,15,edge,well);
        g.fill(264,7,271,14,muted);g.fill(267,7,271,14,base);
        if(x>=260&&x<275&&y>=3&&y<18)tip=night?"Tema claro":"Tema escuro";
        if(!loop){
            int c=on?mint:muted;
            frame(g,278,3,17,15,c,well);
            g.fill(286,5,287,10,c);g.fill(283,8,284,13,c);
            g.fill(289,8,290,13,c);g.fill(284,13,289,14,c);
            if(x>=278&&x<295&&y>=3&&y<18)tip=on?"Pausar":"Ligar";
        }
    }
    @Override public boolean mouseClicked(double mx,double my,int b){
        double x=mx-leftPos,y=my-topPos;
        if(b==0&&y>=3&&y<18){
            if(x>=260&&x<275){night=!night;return true;}
            if(menu.get(0)==3&&x>=223&&x<257){loop=!loop;return true;}
            if(!loop&&x>=278&&x<295){minecraft.gameMode.handleInventoryButtonClick(menu.containerId,0);return true;}
        }
        if(b==0&&!loop&&y>=114&&y<131&&x>=13&&x<288){
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId,1+(int)((x-13)/55));
            return true;
        }
        return super.mouseClicked(mx,my,b);
    }
    @Override public void render(GuiGraphics g,int x,int y,float partial){
        super.render(g,x,y,partial);
        renderTooltip(g,x,y);
        if(tip!=null)g.renderTooltip(font,Component.literal(tip),x,y);
    }
}

package dev.nexusstorage;

import java.util.*;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;

/** Nine ingredients, main result, two byproducts, legacy fluid and chemical. */
final class PatternRoute {
    static final int SIZE=14,MAX=2047;
    static final String[] FACES={"Automático","Cima","Baixo","Frente","Trás","Esquerda","Direita"};
    final int[] values=new int[SIZE];
    static int slot(int value){return (value>>3)-1;}
    static Direction face(int value,BlockState machine,Direction touching){
        var front=machine.hasProperty(HORIZONTAL_FACING)?machine.getValue(HORIZONTAL_FACING):Direction.NORTH;
        return switch(value&7){
            case 1->Direction.UP;case 2->Direction.DOWN;case 3->front;case 4->front.getOpposite();
            case 5->front.getClockWise();case 6->front.getCounterClockWise();default->touching;
        };
    }
    static String describe(int code){
        return FACES[code&7]+" · "+(slot(code)<0?"qualquer slot":"slot "+(slot(code)+1));
    }
    String encode(String base){
        if(base.isEmpty())return "";
        var out=new StringBuilder(base);
        for(int i=0;i<values.length;i++)if(values[i]!=0)out.append('?').append(i).append('=').append(values[i]);
        return out.length()<=8192?out.toString():"";
    }
    boolean parse(String[] raw){
        if(raw.length>SIZE+1)return false;
        for(int n=1;n<raw.length;n++){
            int split=raw[n].indexOf('=');
            if(split<1)return false;
            try{
                int index=Integer.parseInt(raw[n].substring(0,split));
                int value=Integer.parseInt(raw[n].substring(split+1));
                if(index<0||index>=SIZE||value<1||value>MAX||(value&7)==7||values[index]!=0)return false;
                values[index]=value;
            }catch(NumberFormatException e){return false;}
        }
        return true;
    }
}

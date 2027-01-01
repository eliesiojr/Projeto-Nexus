package dev.nexusstorage;

/** Numeric expression parser for the isolated simulator. Never executes code. */
final class RequestAmount {
    static final int MAX=9999999;
    private final String raw;
    private int cursor;
    private RequestAmount(String value){raw=value;}
    static int requested(String value){
        if(value.length()>32)return -1;
        var parser=new RequestAmount(value.startsWith("=")?value.substring(1):value);
        try{
            double n=parser.sum();
            if(parser.cursor!=parser.raw.length() || !Double.isFinite(n) || n<1 || n>MAX || Math.abs(n-Math.rint(n))>1e-8)return -1;
            return (int)Math.round(n);
        }catch(IllegalArgumentException ex){return -1;}
    }
    static int extra(String value,int stored){
        int n=requested(value);
        if(n<1)return -1;
        return value.startsWith("=")?Math.max(0,n-stored):n;
    }
    private boolean eat(char token){
        if(cursor==raw.length() || raw.charAt(cursor)!=token)return false;
        cursor++;return true;
    }
    private double sum(){
        double n=term();
        while(true){if(eat('+'))n+=term();else if(eat('-'))n-=term();else return n;}
    }
    private double term(){
        double n=part();
        while(true){if(eat('*'))n*=part();else if(eat('/'))n/=part();else return n;}
    }
    private double part(){
        if(eat('(')){
            double n=sum();
            if(!eat(')'))throw new IllegalArgumentException();
            return n;
        }
        int start=cursor;
        while(cursor<raw.length() && Character.isDigit(raw.charAt(cursor)))cursor++;
        if(start==cursor || cursor-start>9)throw new IllegalArgumentException();
        return Integer.parseInt(raw.substring(start,cursor));
    }
}

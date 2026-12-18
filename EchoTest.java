class EchoTest {
 static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
 static void move(Echo e,float x,float z,boolean jump){
    float dx=x-e.hero.x,dz=z-e.hero.z;
    boolean stop=Math.hypot(dx,dz)<.27;
    e.tick(stop?0:dx,stop?0:dz,false,jump);
 }
 static void waitFor(Echo e,int n){while(n-->0)e.tick(0,0,false,false);}
 static void play(int n){
    Echo e=new Echo();e.start(n);
    e.toggle();
    for(int i=0;i<360;i++){
        if(e.route.key&&i<143)move(e,0,1.55f,false);
        else move(e,e.px,e.pz,false);
    }
    e.toggle();waitFor(e,540);
    check(e.occupied()&&e.bridge>.99f,"placa "+n);
    if(e.route.key)check(e.route.charged,"memória");
    if(e.route.island)check(!e.route.supports(0,-5.5f),"travessia antecipada");
    boolean first=false,second=false;
    for(int i=0;i<1400&&!e.won;i++){
        float z=e.hero.z;
        boolean jump=false;
        float a=n==2?-3.48f:n==3?-1.48f:n==6?-.49f:-100;
        float b=n==3?-4.48f:n==6?-5.48f:-100;
        if(!first&&z<a){first=jump=true;}
        if(!second&&z<b){second=jump=true;}
        if(z>1.06f)move(e,0,.53f,false);
        else if(n>=5&&z< -3.46f&&e.route.extension<.97f){
            if(!e.route.latched)move(e,1.78f*e.route.sign,-4,false);
            else move(e,0,-4,false);
        }else move(e,0,z-1,jump);
        check(e.fall==0,"queda "+n+" "+e.hero.x+" "+e.hero.z);
    }
    check(e.won,"portal "+n);
    System.out.println("PASS "+n);
 }
 public static void main(String[] args){
    for(int n=1;n<=Course.LAST;n++)play(n);
    Echo e=new Echo();e.start(4);
    for(int i=0;i<300;i++)move(e,e.px,e.pz,false);
    e.toggle();waitFor(e,860);
    check(e.active()&&e.occupied()&&!e.route.charged&&e.bridge==0,"atalho indevido");
    e.start(6);waitFor(e,10);
    check(!e.route.latched&&e.count==0&&!e.route.charged,"reinício");
 }
}

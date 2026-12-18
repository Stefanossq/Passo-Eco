class EchoTest {
 public static void main(String[] args){
  for(int n=1;n<=3;n++){
   Echo e=new Echo();e.start(n);
   e.toggle();
   for(int i=0;i<340;i++){
    float dx=e.px-e.hero.x,dz=e.pz-e.hero.z;
    boolean stop=Math.hypot(dx,dz)<.29;
    e.tick(stop?0:dx,stop?0:dz,false,false);
   }
   e.toggle();
   for(int i=0;i<560;i++)e.tick(0,0,false,false);
   if(!e.occupied())throw new AssertionError("Plate");
   boolean jumped=false,again=false;
   for(int i=0;i<1000&&!e.won;i++){
    float z=e.hero.z;
    boolean jump=false;
    if(n>1&&!jumped&&z<(n==2?-3.44:-1.49)){jumped=true;jump=true;}
    if(n==3&&!again&&z< -4.56){again=true;jump=true;}
    e.tick(-e.hero.x,z>1.1f?.55f-z:-1,false,jump);
    if(e.fall>0)throw new AssertionError("fall "+e.hero.x+" "+e.hero.z);
   }
   if(!e.won)throw new AssertionError("win");
   System.out.println("PASS "+n);
  }
 }
}

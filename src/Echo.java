import static java.lang.Math.*;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;

// Cada amostra guarda também a pose. O eco não depende da taxa de renderização.
final class Echo {
    final float[][] tape=new float[721][52];
    int count,play,level=1;
    final float[] trail=new float[30];
    boolean recording,won;
    float clock,bridge,fall,px=-2.65f,pz=1.14f;
    Course route;
    Stride hero,friend;
    float ending;
    void finale(float dt){
        if(ending==0){
            hero=runner();friend=runner();friend.phase=.5f;
            hero.ground=friend.ground=1.05f;
            hero.z=friend.z=-11.85f;
        }
        ending+=dt;
        float d=.82f-.44f*min(1,ending/2.45f);
        hero.x=-d;friend.x=d;
        float speed=ending<2.55f?.51f:0;
        hero.tick(dt,0,-1,speed,false);friend.tick(dt,0,-1,speed,false);
        float k=min(1,ending/2);
        for(Stride s:new Stride[]{hero,friend}){
            int i=s==hero?9:15;
            s.joints[i*3]+=(s==hero?1:-1)*k*.14f;
            s.joints[i*3+1]+=k*.13f;
        }
    }
    Stride runner(){
        Stride s=new Stride();s.course=route;s.px=px;s.pz=pz;return s;
    }
    void start(int stage){
        ending=0;level=stage;route=new Course(stage);
        bridge=clock=fall=0;count=play=0;
        px=stage==2||stage==6?2.65f:-2.65f;

        recording=won=false;spawn();
    }
    void spawn(){
        hero=runner();hero.x=px>0?-2.24f:2.24f;hero.z=2.7f;
        hero.tick(0,0,0,0,false);fall=0;
    }
    boolean on(float x,float z,float h){return abs(x-px)<.76&&abs(z-pz)<.76&&h<.2;}
    boolean occupied(){return active()&&on(tape[play][0],tape[play][2],tape[play][1]);}
    boolean active(){return !recording&&count>0;}
    void toggle(){
        if(won||fall>0)return;
        if(recording){if(count>0)replay();return;}
        if(hero.z<0)return;
        recording=true;count=play=0;
        route.charged=route.latched=route.visited=false;
    }
    void replay(){
        recording=false;play=0;
        hero=runner();hero.x=tape[0][0];hero.z=tape[0][2];hero.heading=tape[0][3];
        hero.tick(0,0,0,0,false);
    }
    void tick(float dx,float dz,boolean fast,boolean jump){
        float dt=1f/120;
        clock+=dt;
        if(won){if(level==Course.LAST)finale(dt);return;}
        if(active()&&play<count-1)play++;
        if(active()&&route.amber(tape[play][0],tape[play][2],tape[play][1]))route.charged=true;
        boolean pressure=level<=3?occupied()||on(hero.x,hero.z,hero.ground+hero.lift)
                :occupied()&&(!route.key||route.charged);
        bridge=max(0,min(1,bridge+dt*(pressure?.79f:-.77f)));
        route.update(bridge,dt);
        if(fall>0){
            fall+=dt;
            if(fall>.69f){if(recording){recording=false;count=0;}spawn();}
            return;
        }
        hero.tick(dt,dx,dz,fast?5.45f:2.75f,jump);
        hero.x=max(-5.82f,min(5.82f,hero.x));hero.z=max(-15.4f,min(7.8f,hero.z));
        if(!hero.flying&&!route.supports(hero.x,hero.z)){fall=dt;return;}
        if(!hero.flying&&route.relay(hero.x,hero.z)&&pressure)route.latched=true;
        if(recording){
            if(route.amber(hero.x,hero.z,hero.ground+hero.lift))route.visited=true;
            float[] a=tape[count++];
            a[0]=hero.x;a[1]=hero.ground+hero.lift;a[2]=hero.z;a[3]=hero.heading;
            System.arraycopy(hero.joints,0,a,4,48);
            if(count>=720)replay();
        }
        won=hero.z<=-12.9f&&abs(hero.x)<1.47f&&occupied()&&(!route.key||route.charged)&&(!route.island||route.latched);
    }
    void bind(ShaderProgram shader){
        float[] a=tape[play];
        for(int i=0;i<15;i++){
            float[] v=tape[play*i/15];
            trail[i*2]=v[0];trail[i*2+1]=v[2];
        }
        shader.setUniform2fv("trail[0]",trail,0,30);
        shader.setUniformf("ghost",a[0],a[1],a[2]);
        shader.setUniformf("gdir",(float)cos(a[3]),(float)sin(a[3]));
        shader.setUniform3fv("G[0]",a,4,48);
        if(ending>0){
            shader.setUniformf("ghost",friend.x,friend.ground,friend.z);
            shader.setUniformf("gdir",1f,0f);
            shader.setUniform3fv("G[0]",friend.joints,0,48);
        }
        shader.setUniformf("state",bridge,clock,active()?1:0,(float)level);
        shader.setUniformf("plate",px,pz);
        shader.setUniform3fv("slabs[0]",route.tiles,0,24);
        shader.setUniformf("switches",route.key?1:0,route.island?route.sign:0,
            route.charged||recording&&route.visited?1:0,route.latched?1:0);
    }
}

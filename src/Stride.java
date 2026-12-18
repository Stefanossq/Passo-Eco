import com.badlogic.gdx.math.Vector3;
import static java.lang.Math.*;

// Eixos locais: lateral, altura, frente. O ciclo avança pela distância percorrida.
final class Stride {
    final float[] joints=new float[16*3];
    float x,z=5,heading,pace,phase,ground,lift,vy,clock,land,lean,bank;
    boolean flying;
    static float bridge,px,pz;
    static int level;
    static boolean support(float x,float z){
        if(z>=0||z<=-8)return true;
        int i=(int)(-z);
        if(level==2&&i==4||level==3&&(i==2||i==5))return false;
        float center=level==3?(i<3?-.62f:i<6?.62f:0):0;
        return bridge>(i*.09f+.25f)&&abs(x-center)<1.05f;
    }
    static float floorAt(float x,float z){
        if(z<=-9)return min(1.05f,.15f*(float)floor((-z-9)*2.5f));
        return abs(x-px)<.78f&&abs(z-pz)<.78f?.075f:0;
    }
    float height(float side,float forward){
        return floorAt(x+side*(float)cos(heading)+forward*(float)sin(heading),
            z+side*(float)sin(heading)-forward*(float)cos(heading));
    }
    void put(int index,float a,float b,float c){
        joints[index*3]=a;joints[index*3+1]=b;joints[index*3+2]=c;
    }
    void tick(float dt,float dx,float dz,float speed,boolean jump){
        clock+=dt;
        float turn=0;
        if(dx!=0||dz!=0){
            double diff=atan2(dx,-dz)-heading;
            turn=(float)atan2(sin(diff),cos(diff));
            heading+=turn*(1-(float)exp(-14*dt));
        }else speed=0;
        float old=pace;
        pace+=max(-17*dt,min(12*dt,speed-pace));
        lean+=(pace-old)*.055f-lean*dt*6;
        bank+=(max(-.16f,min(.16f,turn*pace*.09f))-bank)*dt*7;
        float dist=pace*dt;
        float prevX=x,prevZ=z;
        x+=dist*sin(heading);z-=dist*cos(heading);
        x=max(-22,min(22,x));z=max(-22,min(22,z));
        dist=(float)hypot(x-prevX,z-prevZ);
        float terrain=floorAt(x,z);
        if(jump&&!flying){vy=5.4f;flying=true;}
        if(flying){
            vy-=14*dt;lift+=vy*dt;
            if(lift+ground<=terrain){lift=0;vy=0;ground=terrain;flying=false;land=.15f;}
        }else ground+=(terrain-ground)*(1-(float)exp(-22*dt));
        land*=exp(-11*dt);
        float run=max(0,min(1,(pace-1.5f)/3.6f));
        float stride=1.16f+1.54f*run;
        if(!flying)phase=(phase+dist/stride)%1;
        float amount=min(1,dt>0?dist/dt*1.1f:pace*1.1f);
        float air=flying?min(1,max(0,(lift+ground-terrain)*5)):0;
        float wave=(float)cos(phase*2*PI)*amount;
        float hip=.949f-.050f*amount-land+.009f*(float)sin(clock*3)*(1-amount)
            -amount*(.037f+.045f*run)*(float)cos((phase-.12)*4*PI)-.08f*air;
        float sway=.032f*wave;
        float tilt=.12f*run+lean;
        put(0,sway,hip,0);
        put(1,sway+bank*.46f,hip+.39f,tilt);
        put(2,sway+bank*.58f,hip+.56f,tilt+.035f);
        put(3,sway+bank*.67f,hip+.733f,tilt+.063f);
        for(int i=0;i<2;i++){
            int side=1-i*2,j=4+6*i;
            float q=(phase+.5f*i)%1,stance=.54f-.23f*run;
            float v=max(0,(q-stance)/(1-stance));
            float arch=(float)sin(PI*v);
            float reach=stride*stance*.5f;
            float foot=(q<stance?reach-stride*q:-reach*(float)cos(PI*v)-.22f*run*arch)*amount;
            float heel=(.09f+.34f*run)*arch*amount;
            float toe=(.04f+.18f*run)*arch*amount;
            foot+=(side*.395f-foot)*air;
            heel+=(.33f-.055f*side-heel)*air;
            toe=toe*(1-air)+air*(.1f-.06f*side);float sx=side*.112f;
            float base=max(height(sx,foot),height(sx,foot+.15f))-ground-lift;
            float ankle=.096f+heel+max(-.17f,base)*(1-air);
            float root=hip-.02f,travel=foot-.038f*side*wave;
            // Cinématica inversa de dois segmentos, joelho sempre para frente.
            float down=root-ankle;
            float len=max(.03f,(float)hypot(travel,down));
            float bow=(float)sqrt(max(0,.425f*.425f-len*len*.25f));
            put(j,sx+sway,root,.038f*side*wave);
            put(j+1,sx*1.09f+sway*.45f,root-down*.5f+travel/len*bow,foot-travel*.5f+down/len*bow);
            put(j+2,sx,ankle,foot);
            put(j+3,sx,max(base+.054f,ankle-.04f-toe),foot+.155f-.075f*arch*run);
            float swing=-side*(wave*(1-air)+.82f*air);
            float shoulder=hip+.405f;
            float elbow=tilt-.06f+(.15f+.07f*run)*swing;
            float y=shoulder-(float)sqrt(max(.012f,.285f*.285f-(elbow-tilt)*(elbow-tilt)));
            put(j+4,side*.265f+sway+bank*.35f,y,elbow);
            float angle=.26f+amount*(.70f+.42f*run)+swing*.62f;
            put(j+5,side*.223f+sway+bank*.35f,y-.305f*(float)cos(angle),elbow+.305f*(float)sin(angle));
        }
    }
}


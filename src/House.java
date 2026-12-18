import java.nio.*;
import java.nio.file.*;
import java.util.Random;
import static java.lang.Math.*;

// Horizonte • 120 BPM, 32 compassos. O final dos delays retorna ao início.
public final class House {
    static final int SR=44100,B=SR/2,N=B*128;
    static final double TAU=2*PI;
    static final int[][] chords={{57,60,64,67,71},{53,57,60,64,67},{60,64,67,71,74},{55,59,62,67,69}};
    static final int[] bass={33,29,36,31};
    static final int[] motif={76,79,81,84,83,79,76,74,72,76,79,83,86,83,79,74};
    final float[] mix=new float[2*N],lead=new float[2*N];
    final Random rng=new Random(614);
    double noise(){return 2*rng.nextDouble()-1;}
    void add(float[] track,int n,double s,double pan){
        int i=2*(n%N);track[i]+=s*(1-pan);track[i+1]+=s*(1+pan);
    }
    void note(double beat,int key,double dur,double gain,double pan,int type){
        int start=(int)(beat*B),size=(int)(dur*SR);
        double freq=440*pow(2,(key-69)/12.);
        for(int j=0;j<size;j++){
            double t=j/(double)SR,p=TAU*t*freq;
            double env=min(1,t*210)*min(1,(dur-t)*26);
            double tone;
            if(type==0)tone=(sin(p)+.32*sin(2*p)+.13*sin(3*p))*exp(-t*3);
            else if(type==1)tone=(sin(p)+.35*sin(1.005*p)+.22*sin(2*p))*exp(-t*4.3);
            else tone=sin(p+1.65*exp(-t*13)*sin(2*p))*exp(-t*5.7);
            add(lead,start+j,tone*env*gain,pan);
        }
    }
    void drum(double beat,int kind,double gain){
        int start=(int)(beat*B);
        double last=0,lp=0;
        for(int j=0;j<SR*.46;j++){
            double t=j/(double)SR,w=noise(),s;
            if(kind==0){
                s=sin(TAU*(48*t+3.45*(1-exp(-t*49))))*exp(-t*8.4)+.105*w*exp(-t*350);
            }else if(kind==1){
                lp+=.38*(w-lp);
                s=(lp-last)*(.62*exp(-t*17)+(t<.036?exp(-110*(t%.012)):0));
                last+=.12*(lp-last);
            }else{
                s=(w-last)*exp(-t*(kind==2?19:86));
                last=w;
            }
            add(mix,start+j,s*gain*min(1,j/24.),kind>=2?(kind==2?.26:-.24):0);
        }
    }
    byte[] render(){
        for(int bar=0;bar<32;bar++){
            double b=4*bar;
            int h=bar%4;boolean drop=bar>=16&&bar<20;
            for(int j=0;j<4;j++){
                if(!drop&&!(bar%8==7&&j==3))drum(b+j,0,.81);
                if(j%2==1&&!drop)drum(b+j,1,.6);
                if(!drop||bar==19)drum(b+j+.5,2,.13);
                if(bar%16>=4)drum(b+j+.774,3,.073);
                if(!drop){
                    note(b+j+.462,bass[h]+(j==3?12:0),.235,.34,0,0);
                    if(j%2==0)note(b+j+.795,bass[h],.088,.21,0,0);
                }
            }
            for(double k:new double[]{0,.78,1.56,2.51,3.28}){
                if(drop&&k!=0&&k!=2.51)continue;
                int i=0;
                for(int n:chords[h])note(b+k,n,drop?1.13:.52,.065,(i++-2)*.21,1);
            }
            if(bar>=2&&bar<30){
                int j=0;
                for(double k:new double[]{.28,1.5,2.26,3.04}){
                    int n=motif[(4*h+j++)%16];
                    if(bar>=20&&j==3)n+=12;
                    if(!drop||j%2==0)note(b+k,n,.77,.162,.25*sin(b+k),2);
                }
            }
            if(bar%8==7)for(int j=0;j<4;j++)drum(b+3+j*.25,3,.045+j*.025);
        }
        ByteBuffer out=ByteBuffer.allocate(44+4*N).order(ByteOrder.LITTLE_ENDIAN);
        out.putInt(0x46464952).putInt(36+4*N).putInt(0x45564157).putInt(0x20746d66).putInt(16);
        out.putShort((short)1).putShort((short)2).putInt(SR).putInt(4*SR).putShort((short)4).putShort((short)16);
        out.putInt(0x61746164).putInt(4*N);
        for(int i=0;i<N;i++){
            double pump=.21+.79*(1-exp(-(i%B)/3000.));
            for(int c=0;c<2;c++){
                int j=i*2+c;
                double wet=lead[j]+.21*lead[2*((i+N-16538)%N)+1-c]+.09*lead[2*((i+N-33075)%N)+c];
                out.putShort((short)(30200*min(1.,min(i,N-1-i)/170.)*tanh(1.28*(mix[j]+wet*pump))));
            }
        }
        return out.array();
    }
    public static void main(String[] args)throws Exception{Files.write(Path.of("Horizonte.wav"),new House().render());}
}

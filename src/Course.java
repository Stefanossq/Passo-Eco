import static java.lang.Math.*;

// Posição, meia largura e elevação de cada laje, compartilhadas com o shader.
final class Course {
    static final int LAST=6;
    static final String[] names={"","Travessia","Fenda","Desvio","Memória","Revezamento","Convergência"};
    final float[] tiles=new float[24];
    final int level;
    final boolean key,island;
    final float sign;
    boolean charged,latched,visited;
    float extension;
    Course(int n){
        level=n;key=n==4||n==6;island=n>=5;sign=n==6?-1:1;
        update(0,0);
    }
    boolean amber(float x,float z,float h){
        return key&&abs(x)<.69f&&abs(z-1.55f)<.69f&&h<.2f;
    }
    boolean relay(float x,float z){
        return island&&abs(x-sign*1.78f)<.66f&&abs(z+4)<.66f;
    }
    void update(float bridge,float dt){
        extension=min(1,extension+(latched?1.35f:-1.35f)*dt);
        extension=max(0,extension);
        for(int i=0;i<8;i++){
            float center=level==3?(i<3?-.62f:i<6?.62f:0):0;
            float width=1.05f;
            float k=bridge-i*.09f;
            if(level==2&&i==4||level==3&&(i==2||i==5))width=0;
            if(level==4)center=i<4?-.68f:.68f;
            if(island){
                if(i==3||i==4){center=sign*.91f;width=1.8f;k=1;}
                else if(i>=5){center=-sign*.62f;k=min(k,extension-(i-5)*.15f);}
                else center=sign*.55f;
                if(level==6&&(i==1||i==6))width=0;
            }
            tiles[3*i]=center;tiles[3*i+1]=width;tiles[3*i+2]=max(0,min(1,k*4));
        }
    }
    boolean supports(float x,float z){
        if(z>=0||z<=-8)return true;
        int i=3*(int)(-z);
        return tiles[i+2]>=.999f&&abs(x-tiles[i])<tiles[i+1];
    }
    String hint(Echo e){
        if(e.won)return level==LAST?"Ciclo completo   ·   Enter para recomeçar":"Enter para a próxima travessia";
        if(e.fall>0)return "Voltando ao início";
        if(e.recording)return key&&!visited?"Passe pelo losango dourado":"Pare no círculo verde e pressione E";
        if(!e.active())return key?"Grave do losango ao círculo":"Grave até o círculo verde";
        if(e.play<e.count-1)return "O eco está repetindo seus passos";
        if(key&&!charged)return "Grave de novo passando pelo losango";
        if(!e.occupied())return "Termine a gravação no círculo verde";
        if(island&&!latched)return "Pise na estrela violeta da ilha";
        return level==1||level==4?"Atravesse o arco dourado":"Salte os vãos e alcance o arco";
    }
}

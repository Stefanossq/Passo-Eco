import com.badlogic.gdx.*;
import com.badlogic.gdx.backends.lwjgl3.*;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import static com.badlogic.gdx.Input.Keys.*;
import static java.lang.Math.*;

public class Passo extends ApplicationAdapter {
    ShaderProgram shader;
    Mesh quad;
    Texture sky,atlas;
    Score score=new Score();
    Echo game=new Echo();
    Overlay ui;
    float angle,tilt,zoom,acc,camX,camZ,cy;
    boolean jump;
    int frame;
    static boolean film;
    public static void main(String[] args){
        film=args.length>0;
        var cfg=new Lwjgl3ApplicationConfiguration();
        cfg.setTitle("PASSO   /   ECO      WASD   Mover     Shift   Correr     Espaço   Pular     Mouse   Câmera     E   Gravar / Reproduzir");
        cfg.setWindowedMode(1280,720);cfg.disableAudio(film);
        cfg.setOpenGLEmulation(Lwjgl3ApplicationConfiguration.GLEmulation.GL30,3,3);
        cfg.setInitialVisible(!film);cfg.useVsync(!film);cfg.setForegroundFPS(film?0:120);
        new Lwjgl3Application(new Passo(),cfg);
    }
    public void create(){
        shader=new ShaderProgram("#version 330 core\nin vec3 a_position;void main(){gl_Position=vec4(a_position,1.);}",Gdx.files.internal("shape.frag").readString().replace("// WORLD",Gdx.files.internal("world.glsl").readString()));
        if(!shader.isCompiled())throw new IllegalStateException(shader.getLog());
        sky=new Texture("sky.png");atlas=new Texture("atlas.png");
        sky.setFilter(Texture.TextureFilter.Linear,Texture.TextureFilter.Linear);
        atlas.setFilter(Texture.TextureFilter.Linear,Texture.TextureFilter.Linear);
        if(!film)score.start();
        ui=new Overlay();reset(1);
        quad=new Mesh(true,3,0,VertexAttribute.Position());
        quad.setVertices(new float[]{-1,-1,0,3,-1,0,-1,3,0});
        Gdx.input.setInputProcessor(new InputAdapter(){
            public boolean scrolled(float x,float y){zoom=max(3.8f,min(9,zoom+y*.29f));return true;}
        });
    }
    boolean held(int key){return Gdx.input.isKeyPressed(key);}
    boolean tap(int key){return Gdx.input.isKeyJustPressed(key);}
    void reset(int stage){
        game.start(stage);jump=false;angle=0;tilt=.266f;zoom=7.35f;camX=-.12f;camZ=1.6f;cy=.79f;acc=0;
    }
    void update(float dt){
        if(tap(ESCAPE))Gdx.app.exit();
        if(tap(M))score.toggle();
        if(tap(R))reset(game.level);
        for(int n=1;n<=Course.LAST;n++)if(tap(NUM_0+n))reset(n);
        if(game.won&&tap(ENTER))reset(game.level%Course.LAST+1);
        if(Gdx.input.isTouched()){
            angle-=Gdx.input.getDeltaX()*.006f;
            tilt=max(.065f,min(1.1f,tilt+Gdx.input.getDeltaY()*.005f));
        }
        if(tap(Input.Keys.E))game.toggle();
        if(tap(Q)){angle=0;tilt=.43f;zoom=5.95f;}
        if(game.active()&&game.hero.z<1.6f&&!Gdx.input.isTouched()&&game.level<=3&&abs(angle)<.51f){
            angle*=exp(-6*dt);tilt+=(.43f-tilt)*(1-(float)exp(-5*dt));
        }
        jump|=tap(SPACE);
        int f=(held(W)?1:0)-(held(S)?1:0),s=(held(D)?1:0)-(held(A)?1:0);
        float dx=s*(float)cos(angle)-f*(float)sin(angle);
        float dz=-s*(float)sin(angle)-f*(float)cos(angle);
        boolean run=held(SHIFT_LEFT)||held(SHIFT_RIGHT);
        Stride h=game.hero;
        if(film){
            if(frame==12||frame==86)game.toggle();
            h=game.hero;
            float tx=frame<86?game.px:0,tz=frame<86?game.pz:h.z>1.05f?.59f:-14;
            dx=tx-h.x;dz=tz-h.z;
            if(frame<13||frame>=86&&frame<178||hypot(dx,dz)<.28)dx=dz=0;
            run=frame>=178;
            angle=.37f*max(0,min(1,(215-frame)/52f));
        }
        acc+=dt;
        while(acc>=1f/120){
            game.tick(dx,dz,run,jump);jump=false;acc-=1f/120;
        }
        h=game.hero;
        float follow=1-(float)exp(-10*dt);
        float intro=max(0,min(1,h.z/2f));
        camX+=(h.x*(1-.96f*intro)-.1f*intro-camX)*follow;
        camZ+=(h.z-.97f-camZ)*follow;
        cy+=(.79f+h.ground+.55f*h.lift-cy)*follow;
    }
    public void render(){
        update(film?1f/30:min(.055f,Gdx.graphics.getDeltaTime()));
        int w=Gdx.graphics.getWidth(),h=Gdx.graphics.getHeight();
        Stride runner=game.hero;
        float len=zoom*(float)cos(tilt);
        shader.bind();
        sky.bind(1);atlas.bind(2);Gdx.gl.glActiveTexture(GL20.GL_TEXTURE0);
        shader.setUniformi("gardens",1);shader.setUniformi("panels",2);
        shader.setUniformf("musicTime",score.beat(game.clock));
        shader.setUniformf("ending",game.ending);
        game.bind(shader);
        shader.setUniformf("size",(float)w,(float)h);
        shader.setUniformf("aim",camX,cy,camZ);
        shader.setUniformf("eye",camX+len*(float)sin(angle),cy+zoom*(float)sin(tilt),camZ+len*(float)cos(angle));
        if(game.ending>0){
            float q=min(1,game.ending/3.5f);q=q*q*(3-2*q);
            shader.setUniformf("aim",0,2.19f,-13.28f);
            shader.setUniformf("eye",.45f*(1-q),2.30f,-7.25f-1.21f*q);
        }
        shader.setUniformf("root",runner.x,runner.ground+runner.lift-11*game.fall*game.fall,runner.z);
        shader.setUniformf("dir",(float)cos(runner.heading),(float)sin(runner.heading));
        shader.setUniform3fv("J[0]",runner.joints,0,48);
        quad.render(shader,GL20.GL_TRIANGLES);
        if(game.ending==0||game.ending>4.45f)ui.draw(game);
        if(film){
            Pixmap p=Pixmap.createFromFrameBuffer(0,0,w,h);
            PixmapIO.writePNG(Gdx.files.local(String.format("../ecoFrames/%04d.png",frame)),p,1,true);
            p.dispose();
            if(++frame>=322){System.out.println("WIN "+game.won+" plate "+game.occupied()+" player "+runner.x+" "+runner.z);Gdx.app.exit();}
        }
    }
    public void dispose(){score.dispose();sky.dispose();atlas.dispose();ui.dispose();quad.dispose();shader.dispose();}
}

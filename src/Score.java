import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import java.nio.file.*;

final class Score {
    Music music;
    boolean muted;
    volatile boolean closed;
    void start(){
        // A distribuição traz o WAV. No Git a partitura gera o áudio em segundo plano.
        if(Gdx.files.internal("Horizonte.wav").exists()){open(null);return;}
        Thread thread=new Thread(()->{
            try{
                Path p=Files.createTempFile("passo-house-",".wav");
                p.toFile().deleteOnExit();
                Files.write(p,new House().render());
                if(!closed)Gdx.app.postRunnable(()->open(p));
            }catch(Exception ex){Gdx.app.error("Trilha",ex.toString());}
        },"Horizonte");
        thread.setDaemon(true);thread.start();
    }
    void open(Path file){
        if(closed)return;
        try{
            music=Gdx.audio.newMusic(file==null?Gdx.files.internal("Horizonte.wav"):Gdx.files.absolute(file.toString()));
            music.setLooping(true);music.setVolume(muted?0:.59f);music.play();
        }catch(Exception ex){Gdx.app.error("Trilha",ex.toString());}
    }
    void toggle(){muted=!muted;if(music!=null)music.setVolume(muted?0:.59f);}
    float beat(float time){return music!=null&&music.isPlaying()?music.getPosition():time;}
    void dispose(){closed=true;if(music!=null)music.dispose();}
}


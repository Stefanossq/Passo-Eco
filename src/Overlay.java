import java.awt.*;
import java.awt.image.*;
import java.nio.ByteBuffer;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Matrix4;

final class Overlay {
    final SpriteBatch batch=new SpriteBatch();
    final Color ink=new Color(42,39,56),mint=new Color(43,173,137);
    final Font bold=new Font("Segoe UI",Font.BOLD,22);
    final BufferedImage img=new BufferedImage(1280,154,BufferedImage.TYPE_INT_ARGB);
    final Pixmap pix=new Pixmap(1280,154,Pixmap.Format.RGBA8888);
    final Texture tex=new Texture(pix);
    int last=-1;
    Overlay(){
        batch.setProjectionMatrix(new Matrix4().setToOrtho2D(0,0,1280,720));
        tex.setFilter(Texture.TextureFilter.Linear,Texture.TextureFilter.Linear);
    }
    void label(Graphics2D g,String s,int x,int y,int size){
        g.setFont(bold.deriveFont((float)size));g.drawString(s,x-g.getFontMetrics().stringWidth(s)/2,y);
    }
    void refresh(Echo e){
        Graphics2D g=img.createGraphics();
        g.setComposite(AlphaComposite.Clear);g.fillRect(0,0,1280,154);
        g.setComposite(AlphaComposite.SrcOver);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        boolean dark=e.level==2||e.level==6;
        g.setColor(dark?new Color(22,24,58,176):new Color(255,251,240,195));
        g.fillRoundRect(18,14,229,71,32,32);
        if(!e.won)g.fillRoundRect(920,20,320,45,45,45);
        g.setColor(dark?Color.WHITE:ink);label(g,"ECO    |    0"+e.level+" / 06",129,51,24);
        label(g,Course.names[e.level],136,75,16);
        if(!e.won)label(g,"M   Som     Q   Alinhar     R   Reiniciar",1080,49,16);
        g.setColor(dark?new Color(21,26,61,230):new Color(255,248,230,240));g.fillRoundRect(429,96,422,56,56,56);
        g.setColor(dark?Color.WHITE:ink);
        if(e.won||!(e.recording||e.active())){
            label(g,(e.won?"":"[ E ]   ")+e.route.hint(e),640,131,18);
        }else{
            label(g,e.route.hint(e),640,119,16);
            int n=e.recording?e.count:e.play;
            float u=e.recording?n/720f:(n+1f)/e.count;
            g.setColor(new Color(214,205,189));g.fillRoundRect(459,135,279,5,5,5);
            g.setColor(dark?new Color(105,246,208):mint);
            for(int j=0;j<56*u;j++){
                int a=3+(int)(7*Math.pow(Math.sin(j*.37+e.clock*4),4));
                g.fillRoundRect(459+j*5,138-a/2,4,a,4,4);
            }
            g.setColor(dark?Color.WHITE:ink);label(g,e.recording?String.format(java.util.Locale.US,"%.1f s",n/120f):"[ E ]",785,143,14);
        }
        g.dispose();
        ByteBuffer buf=pix.getPixels();buf.clear();
        for(int v:((DataBufferInt)img.getRaster().getDataBuffer()).getData()){
            buf.put((byte)(v>>16));buf.put((byte)(v>>8));buf.put((byte)v);buf.put((byte)(v>>>24));
        }
        buf.flip();tex.draw(pix,0,0);
    }
    void draw(Echo e){
        int key=(int)(e.clock*15)+e.level*100000+(e.won?1000000:0);
        if(last!=key){refresh(e);last=key;}
        batch.begin();
        batch.draw(tex,0,630,1280,90,0,0,1280,90,false,false);
        batch.draw(tex,0,24,1280,64,0,90,1280,64,false,false);
        batch.end();
    }
    void dispose(){tex.dispose();pix.dispose();batch.dispose();}
}

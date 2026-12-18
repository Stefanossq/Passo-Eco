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
    final BufferedImage img=new BufferedImage(1280,124,BufferedImage.TYPE_INT_ARGB);
    final Pixmap pix=new Pixmap(1280,124,Pixmap.Format.RGBA8888);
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
        g.setComposite(AlphaComposite.Clear);g.fillRect(0,0,1280,124);
        g.setComposite(AlphaComposite.SrcOver);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(ink);label(g,"ECO    |    0"+e.level+" / 03",129,51,24);
        if(!e.won)label(g,"Q   Alinhar     R   Reiniciar",1114,49,16);
        g.setColor(new Color(255,248,230,240));g.fillRoundRect(429,66,422,56,56,56);
        g.setColor(ink);g.fillRoundRect(452,77,34,34,9,9);
        g.setColor(Color.WHITE);label(g,e.won?"↵":"E",469,100,19);
        g.setColor(ink);
        if(e.won)label(g,e.level==3?"Fim da travessia   ·   Jogar de novo":"Travessia completa   ·   Próxima",667,101,18);
        else if(!e.active()&&!e.recording)label(g,"Grave um caminho até a placa",666,101,19);
        else {
            int n=e.recording?e.count:e.play;
            float frac=e.recording?n/720f:(n+1f)/e.count;
            for(int i=0;i<34;i++){
                int h=(int)(5+17*Math.pow(Math.sin(i*.48+e.clock*4),4));
                g.setColor(i<34*frac?mint:new Color(214,205,189));g.fillRoundRect(505+i*6,94-h/2,4,h,4,4);
            }
            g.setColor(ink);label(g,e.recording?String.format(java.util.Locale.US,"%.1f s",n/120f):e.occupied()?"Ativo":e.play+1<e.count?"Eco":"Regravar",775,101,17);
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
        batch.draw(tex,0,660,1280,60,0,0,1280,60,false,false);
        batch.draw(tex,0,24,1280,64,0,60,1280,64,false,false);
        batch.end();
    }
    void dispose(){tex.dispose();pix.dispose();batch.dispose();}
}

package cz.pohadky.mujkoutek;

import android.content.Context;
import android.graphics.*;
import android.view.View;

/** Static artwork, rendered at the device's actual pixel density. */
final class Night extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final boolean owl;
    private Shader sky;
    Night(Context context, boolean owl) {
        super(context);
        this.owl = owl;
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }
    protected void onSizeChanged(int w,int h,int oldW,int oldH) {
        if(!owl && h>0) sky = new LinearGradient(0,0,0,h,
            new int[]{0xff171831,0xff343266,0xff614987},null,Shader.TileMode.CLAMP);
    }
    void oval(float x,float y,float a,float b,int color) {
        p.setColor(color);
        drawing.drawOval(x-a,y-b,x+a,y+b,p);
    }
    private Canvas drawing;
    void shape(int color,float... xy) {
        Path path=new Path();
        path.moveTo(xy[0],xy[1]);
        for(int i=2;i<xy.length;i+=2)path.lineTo(xy[i],xy[i+1]);
        path.close();p.setColor(color);drawing.drawPath(path,p);
    }
    void star(float x,float y,float r,int color) {
        shape(color,x,y-r,x+r*.23f,y-r*.23f,x+r*.77f,y,x+r*.23f,y+r*.23f,
              x,y+r,x-r*.23f,y+r*.23f,x-r*.77f,y,x-r*.23f,y-r*.23f);
    }
    protected void onDraw(Canvas c) {
        drawing=c;
        int w=getWidth(),h=getHeight();
        float unit=getResources().getDisplayMetrics().density;
        int gold=0xffffd477,ink=0xff252044,cream=0xfffff2da;
        c.save();
        if(owl) {
            float s=Math.min(w,h)/120f;
            c.translate((w-120*s)/2,(h-120*s)/2);c.scale(s,s);
            Path moon=new Path();
            moon.moveTo(67,5);moon.cubicTo(-14,0,-12,121,71,112);
            moon.cubicTo(95,109,108,90,111,72);
            moon.cubicTo(65,118,0,37,67,5);c.drawPath(moon,paint(gold));
            star(93,16,10,gold);star(109,34,5,cream);star(13,21,5,cream);
            int blue=0xff7884ef;
            oval(64,68,33,33,blue);
            oval(64,76,23,22,cream);
            for(int x:new int[]{56,72})oval(x,96,7,4,0xffffa457);
            for(int side:new int[]{-1,1}) {
                c.save();c.translate(64,0);c.scale(side,1);
                shape(blue,8,35,32,21,30,51);
                oval(30,75,9,15,0xff5457b7);
                c.restore();
            }
            oval(64,51,35,28,blue);
            for(int x:new int[]{49,79}) {
                oval(x,52,16,17,cream);oval(x,52,10,11,ink);
                oval(x-3,48,3.8f,3.8f,Color.WHITE);oval(x+4,55,1.6f,1.6f,Color.WHITE);
                oval(x+(x<64?-6:6),64,5,2.7f,0xffff9a99);
            }
            shape(0xffff934b,58,60,64,57,70,60,64,68);
            shape(0xff42bcae,71,75,91,85,80,87,79,94,66,79);
            oval(64,75,24,5,0xff80e6ce);star(64,86,5,0xffffae47);
        } else {
            p.setShader(sky);c.drawRect(0,0,w,h,p);p.setShader(null);
            for(int i=1;i<=w/unit*h/unit/3900;i++) {
                float x=w*((i*137)%499)/499f,y=h*((i*311)%503)/503f;
                if(i%6==0)star(x,y,4*unit,0xaffeebba);
                else oval(x,y,unit,unit,0x70ffffff);
            }
            for(int layer=0;layer<2;layer++)
                for(int i=0;i<w/(42*unit)+3;i++)
                    oval((42*i-18*layer)*unit,h+unit*layer*26,46*unit,
                        (42+22*(float)Math.cos(i*1.6+layer))*unit,layer==0?0xff7965a5:0xff9a86c2);
        }
        c.restore();drawing=null;
    }
    Paint paint(int color){p.setColor(color);return p;}
}

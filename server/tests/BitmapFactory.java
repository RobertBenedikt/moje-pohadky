package android.graphics;
public class BitmapFactory {
 public static class Options { public boolean inJustDecodeBounds; public int outWidth,outHeight; }
 public static void decodeByteArray(byte[] b,int i,int n,Options o)throws java.io.IOException{
  java.awt.image.BufferedImage image=javax.imageio.ImageIO.read(new java.io.ByteArrayInputStream(b));
  o.outWidth=image.getWidth();o.outHeight=image.getHeight();
 }
}

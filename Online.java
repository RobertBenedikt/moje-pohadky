package cz.pohadky.mujkoutek;

import android.graphics.BitmapFactory;
import java.io.*;
import java.net.*;
import java.security.MessageDigest;
import java.util.*;
import javax.net.ssl.HttpsURLConnection;

final class Online {
    static final long DAY=86400000L;
    static final class Busy extends IOException {}
    static String id(String name) throws Exception {
        byte[] bytes=MessageDigest.getInstance("SHA-256").digest(name.getBytes("UTF-8"));
        return android.util.Base64.encodeToString(bytes,11);
    }
    static byte[] read(String url,byte[] body,int limit) throws IOException {
        HttpsURLConnection c=(HttpsURLConnection)new URL(url).openConnection();
        c.setInstanceFollowRedirects(false);
        c.setConnectTimeout(6000);c.setReadTimeout(16000);
        c.setUseCaches(false);
        try{
            if(body!=null){
                c.setRequestMethod("POST");c.setDoOutput(true);
                c.setRequestProperty("Content-Type","text/plain; charset=UTF-8");
                c.setFixedLengthStreamingMode(body.length);
                try(OutputStream out=c.getOutputStream()){out.write(body);}
            }
            int status=c.getResponseCode();
            if(status==429)throw new Busy();
            if(status==204&&body!=null)return null;
            if(status!=200||c.getContentLength()>limit)throw new IOException();
            try(InputStream in=c.getInputStream()){
                ByteArrayOutputStream buf=new ByteArrayOutputStream();
                byte[] block=new byte[8192];
                for(int n;(n=in.read(block))!=-1;){
                    if(buf.size()+n>limit)throw new IOException();
                    buf.write(block,0,n);
                }
                return buf.toByteArray();
            }
        }finally{c.disconnect();}
    }
    static boolean fresh(File file){
        return file.isFile() && file.lastModified()>System.currentTimeMillis()-
                (file.length()==0?7:120)*DAY;
    }
    static void clean(File dir,boolean all){
        File[] files=dir.listFiles();
        if(files==null)return;
        Arrays.sort(files,(a,b)->Long.compare(b.lastModified(),a.lastModified()));
        long size=0;
        for(File f:files){
            if(all||!fresh(f)||f.getName().endsWith(".tmp")||(size+=f.length())>100L*1024*1024)f.delete();
        }
    }
    static byte[] download(String title)throws Exception{
        byte[] response=read("https://kliktel.cz/pohadky/cover",title.getBytes("UTF-8"),128);
        if(response==null)return new byte[0];
        return picture(new String(response,"UTF-8"));
    }
    static byte[] picture(String path)throws IOException{
        if(!path.matches("/[A-Za-z0-9_-]{1,100}[.]jpg"))throw new IOException();
        byte[] image=read("https://image.tmdb.org/t/p/w500"+path,null,1500000);
        BitmapFactory.Options opts=new BitmapFactory.Options();
        opts.inJustDecodeBounds=true;
        BitmapFactory.decodeByteArray(image,0,image.length,opts);
        if(opts.outWidth<1||opts.outHeight<1||opts.outWidth>800||opts.outHeight>1800)throw new IOException();
        return image;
    }
    static void save(File file,byte[] data)throws IOException{
        File tmp=new File(file.getPath()+".tmp");
        try(FileOutputStream out=new FileOutputStream(tmp)){out.write(data);}
        if(!tmp.renameTo(file))throw new IOException();
    }
}

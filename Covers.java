package cz.pohadky.mujkoutek;

import java.util.Locale;

final class Covers {
    static String key(String name){
        int dot=name.lastIndexOf('.');
        return (dot>0?name.substring(0,dot):name).toLowerCase(Locale.ROOT);
    }
    static String find(java.util.Map<String,String> files,String name){
        String base=key(name);
        for(String suffix:new String[]{"","-fanart","-poster"})
            for(String ext:new String[]{".jpg",".jpeg",".png",".webp"}){
                String uri=files.get(base+suffix+ext);
                if(uri!=null)return uri;
            }
        return null;
    }
    // Ignore near-black frames, solid colours and predominantly blank title cards.
    static double score(int[] pixels){
        double sum=0,squares=0,saturation=0;
        int useful=0;
        for(int c:pixels){
            int r=(c>>16)&255,g=(c>>8)&255,b=c&255;
            int y=(3*r+6*g+b)/10;
            sum+=y;squares+=y*y;
            saturation+=Math.max(r,Math.max(g,b))-Math.min(r,Math.min(g,b));
            if(y>32&&y<247)useful++;
        }
        double n=pixels.length,mean=sum/n;
        if(useful<n*.2||mean<24)return -1;
        double contrast=Math.sqrt(Math.max(0,squares/n-mean*mean));
        return contrast<7?-1:(contrast+saturation/n*.6)*useful/n;
    }
}

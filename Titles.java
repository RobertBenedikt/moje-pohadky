package cz.pohadky.mujkoutek;
import java.text.Normalizer;
import java.util.Locale;
class Titles {
 static String fold(String s){
    return Normalizer.normalize(s,Normalizer.Form.NFD).replaceAll("\\p{M}+","").toLowerCase(Locale.ROOT);
 }
 static String name(String s){return s.replaceFirst("\\.[^.]+$","").replace('_',' ').trim();}
 static boolean video(String s,String mime){
    return mime!=null&&mime.startsWith("video/")||s.matches("(?i).*\\.(mp4|m4v|webm|mkv|avi|mov|3gp|ts|mpeg|mpg)$");
 }
 static boolean lookupAllowed(String name){
    return name.length()<=150 && !name.trim().isEmpty()
        && !name.matches("(?i) *(?:(?:vid(?:eo)?|img|dsc|mov|pxl|mvimg)[ -]*)?[0-9][0-9 .-]{4,}.*")
        && !name.matches("(?i) *(?:vid(?:eo)?|img|dsc|mov|pxl|mvimg)[ -]*[0-9]+.*");
 }
 static boolean pin(String s){return s.matches("[0-9]{4}");}
}

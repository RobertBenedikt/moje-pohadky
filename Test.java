package cz.pohadky.mujkoutek;
class Test {
 public static void main(String[] args){
    java.util.Map<String,String> art=new java.util.HashMap<>();
    art.put("krtek.01-fanart.jpg","art");
    assert Covers.find(art,"Krtek.01.mkv").equals("art");
    assert Covers.find(art,"Krtek.02.mp4")==null;
    art.put("krtek.01.png","local");
    assert Covers.find(art,"Krtek.01.mp4").equals("local");
    assert Covers.score(new int[576])<0;
    assert Covers.score(new int[]{0xffffff,0xffffff,0xffffff,0})<0;
    assert Covers.score(new int[]{0xff3030,0xffee00,0x33cc99,0x222288})>0;
    assert Preview.index(-1)==1 && Preview.index(4)==1;
    assert Preview.width(1)==140;
    for(int available:new int[]{296,576,776,1256}){
        int previous=0;
        for(int i=0;i<4;i++){
            int columns=Math.max(1,(available+10)/(Preview.width(i)+10));
            int width=(available-(columns-1)*10)/columns;
            assert width>=previous && width<=available;
            assert Preview.height(width,78)>=78;
            previous=width;
        }
    }
    assert Preview.height(320,78)==180;
    assert Titles.fold("ŽLUŤOUČKÝ Kůň").equals("zlutoucky kun");
    assert Titles.name("Díl_1.MP4").equals("Díl 1");
    assert Titles.video("abc.MKV",null);
    assert Titles.video("abc","video/mp4");
    assert !Titles.video("foto.jpg","image/jpeg");
    assert !Titles.lookupAllowed("VID 001")&&!Titles.lookupAllowed("IMG 20251212 151020");
    assert Titles.lookupAllowed("101 dalmatinů")&&Titles.lookupAllowed("Krtek S01E03");
    assert Titles.pin("0123")&&!Titles.pin("123")&&!Titles.pin("12345")&&!Titles.pin("a123");
 }
}

package cz.pohadky.mujkoutek;
class Test {
 public static void main(String[] args){
    java.util.Set<Long> positions=new java.util.HashSet<>();
    for(int i=0;i<12;i++){
        long at=Preview.position(60000,i);
        assert at>0 && at<60000000L && positions.add(at);
        assert Preview.position(0,i)>0;
    }
    assert Preview.position(60000,0)==5400000L;
    String frame=Preview.stamp("krtek",100,123);
    assert frame.equals(Preview.stamp("krtek",100,123));
    assert !frame.equals(Preview.stamp("krtek",100,124));
    assert !frame.equals(Preview.stamp("krtek",101,123));
    assert !frame.equals(Preview.stamp("jiny",100,123));
    assert Preview.stamp("krtek",100,0)==null;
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
    String original="VID_001.mp4";
    String renamed=Titles.display(original,"  Prasátko Peppa S01E01  ");
    assert renamed.equals("Prasátko Peppa S01E01");
    assert Titles.lookupAllowed(renamed)&&!Titles.lookupAllowed(Titles.display(original,null));
    String idx=Titles.searchIndex(renamed,original,"Složka");
    assert idx.contains("prasatko")&&idx.contains("vid_001")&&idx.contains("vid 001")&&idx.contains("slozka");
    assert Titles.display(original,"  ").equals("VID 001");
    assert Titles.display(original,null).equals("VID 001");
    assert Titles.fold("ŽLUŤOUČKÝ Kůň").equals("zlutoucky kun");
    assert Titles.name("Díl_1.MP4").equals("Díl 1");
    assert Titles.video("abc.MKV",null);
    assert Titles.video("abc","video/mp4");
    assert !Titles.video("foto.jpg","image/jpeg");
    assert !Titles.lookupAllowed("VID 001")&&!Titles.lookupAllowed("IMG 20251212 151020");
    assert Titles.lookupAllowed("101 dalmatinů")&&Titles.lookupAllowed("Krtek S01E03");
    ParentTimer timer=new ParentTimer();
    assert timer.seconds(123)==0;
    timer.unlock(123);
    assert timer.seconds(123)==300 && timer.seconds(300122)==1 && timer.seconds(300123)==0;
    timer.unlock(400000);timer.lock();assert timer.seconds(400001)==0;
    Hunt hunt=new Hunt(10);
    hunt.found=2;hunt.local=1;hunt.stored=1;hunt.errors=1;
    assert hunt.percent()==50 && hunt.summary().contains("Zbývá 5");
    hunt.missing=5;
    assert hunt.done()==10 && hunt.percent()==100 && !hunt.summary().contains("Zbývá");
    assert new Hunt(0).percent()==100;
    assert Titles.pin("0123")&&!Titles.pin("123")&&!Titles.pin("12345")&&!Titles.pin("a123");
 }
}

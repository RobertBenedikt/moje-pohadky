package cz.pohadky.mujkoutek;
class Test {
 public static void main(String[] args){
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
    assert Titles.pin("0123")&&!Titles.pin("123")&&!Titles.pin("12345")&&!Titles.pin("a123");
 }
}

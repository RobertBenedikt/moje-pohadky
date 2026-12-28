package cz.pohadky.mujkoutek;
class Test {
 public static void main(String[] args){
    assert Titles.fold("ŽLUŤOUČKÝ Kůň").equals("zlutoucky kun");
    assert Titles.name("Díl_1.MP4").equals("Díl 1");
    assert Titles.video("abc.MKV",null);
    assert Titles.video("abc","video/mp4");
    assert !Titles.video("foto.jpg","image/jpeg");
    assert Titles.pin("0123")&&!Titles.pin("123")&&!Titles.pin("12345")&&!Titles.pin("a123");
 }
}

package cz.pohadky.mujkoutek;

import javax.imageio.ImageIO;
import java.io.ByteArrayInputStream;
class TestOnline {
    public static void main(String[] args) throws Exception {
        for(String title:args) {
            byte[] data=Online.download(title);
            if(title.equals("VID_001")){
                assert data.length==0;
            }else{
                assert data.length>0;
                assert ImageIO.read(new ByteArrayInputStream(data)).getWidth()>0;
            }
            System.out.println(title+" OK "+data.length);
        }
    }
}

package cz.pohadky.mujkoutek;

final class Preview {
    private static final int[] POINTS={9,25,40,56,71,87,16,33,48,64,78,92};
    static long position(long ms,int index){
        return ms>0 ? ms*10L*POINTS[index] : (index+1)*5000000L;
    }
    static String stamp(String key,long size,long modified) {
        return modified<=0 ? null : key+"|"+size+"|"+modified;
    }
    private static final int[] WIDTHS = {112,140,200,280};
    static int index(int value) {
        return value>=0 && value<WIDTHS.length ? value : 1;
    }
    static int width(int index) { return WIDTHS[index(index)]; }
    static int height(int width,int minimum) { return Math.max(minimum,width*9/16); }
}

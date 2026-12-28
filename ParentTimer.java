package cz.pohadky.mujkoutek;

final class ParentTimer {
    static final long DURATION=5*60*1000L;
    private long until;
    void unlock(long now){until=now+DURATION;}
    void lock(){until=0;}
    int seconds(long now){return (int)Math.max(0,(until-now+999)/1000);}
}

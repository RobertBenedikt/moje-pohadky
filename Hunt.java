package cz.pohadky.mujkoutek;

final class Hunt {
    int total,found,stored,local,missing,errors;
    Hunt(int total){this.total=total;}
    int done(){return found+stored+local+missing+errors;}
    int percent(){return total==0?100:(int)(100L*done()/total);}
    String summary(){
        return "Nové obaly "+found+" · Uložené "+stored+" · Vlastní "+local+
            " · Bez obalu "+missing+(errors>0?" · Chyby "+errors:"")+
            (done()<total?" · Zbývá "+(total-done())+" · Zkus ↻":"");
    }
}

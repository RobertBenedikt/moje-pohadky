package cz.pohadky.mujkoutek;
import android.app.*;
import java.io.File;
import android.content.*;
import android.database.Cursor;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.*;
import android.provider.DocumentsContract;
import android.provider.DocumentsContract.Document;
import android.util.LruCache;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.util.concurrent.*;
import java.security.*;
import android.util.Base64;

public class Library extends Activity {
 static final int BG=0xff171831,CARD=0xff2b2c52,WHITE=0xfffcf8ff,GOLD=0xffffd477,MINT=0xff80e6ce;
 SharedPreferences prefs;
 LinearLayout root;
 GridView grid;
 TextView message,starTab;
 EditText search;
 boolean favorites,authorized,loading,failed;
 volatile int generation;int scroll;
 String query="";
 final ThreadFactory background=task->new Thread(()->{
    android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND);
    task.run();
 },"preview");
 final ExecutorService scan=Executors.newSingleThreadExecutor(),
    images=Executors.newFixedThreadPool(2,background),
    sampling=Executors.newSingleThreadExecutor(background);
 final LruCache<String,Bitmap> cache=new LruCache<String,Bitmap>((int)Math.min(32L<<20,Runtime.getRuntime().maxMemory()/8)){
    protected int sizeOf(String key,Bitmap image){return image.getAllocationByteCount();}
 };
 volatile int playbackEpoch;
 boolean fromVideo(Movie m){return prefs.getBoolean("frame:"+m.key,false);}
 File frames(){return new File(getCacheDir(),"frames");}
 void trimFrames(){
    File[] files=frames().listFiles();
    if(files==null)return;
    Map<File,Long> times=new HashMap<>();
    for(File f:files)times.put(f,f.lastModified());
    Arrays.sort(files,(a,b)->Long.compare(times.get(b),times.get(a)));
    long bytes=0;
    for(File f:files)if((bytes+=f.length())>48L*1024*1024)f.delete();
 }
 final ArrayList<Movie> all=new ArrayList<>(),shown=new ArrayList<>();
 static class Movie{
    volatile String title;
    String stamp,key,folder,match,filename,art;Uri uri;
    Movie(Uri u,String name,String dir){
        filename=name;uri=u;key=u.toString();folder=dir;
    }
    void rename(String value){
        title=Titles.display(filename,value);
        match=Titles.searchIndex(title,filename,folder);
    }
 }
 int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 GradientDrawable bg(int color,int r){GradientDrawable b=new GradientDrawable();b.setColor(color);b.setCornerRadius(dp(r));return b;}
 LinearLayout line(boolean vertical){
    LinearLayout l=new LinearLayout(this);l.setOrientation(vertical?1:0);l.setGravity(Gravity.CENTER);return l;
 }
 TextView text(String s,int size,int c){
    TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(c);
    t.setGravity(Gravity.CENTER);t.setTypeface(Typeface.DEFAULT_BOLD);return t;
 }
 TextView button(String s,int color,Runnable click){
    TextView b=text(s,17,color==CARD?WHITE:BG);b.setBackground(bg(color,19));
    b.setPadding(dp(9),dp(5),dp(9),dp(5));b.setMinHeight(dp(50));b.setMinWidth(dp(50));
    b.setOnClickListener(v->click.run());b.setFocusable(true);return b;
 }
 void gap(LinearLayout l,int n){l.addView(new View(this),dp(n),dp(n));}
 void flex(LinearLayout l,View v){l.addView(v,new LinearLayout.LayoutParams(0,-2,1));}
 void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
 public void onCreate(Bundle b){
    super.onCreate(b);prefs=getSharedPreferences("library",0);
    getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);
    home();refresh();
 }
 void home(){
    if(grid!=null)grid.setAdapter(null);
    if(root!=null)root.removeCallbacks(dismissBanner);
    root=line(true);root.setPadding(dp(12),dp(8),dp(12),0);
    root.setFocusableInTouchMode(true);
    head=line(false);
    head.addView(new Night(this,true),dp(60),dp(60));
    TextView title=text("Moje pohádky",23,GOLD);
    title.setContentDescription("Moje pohádky. Podrž pro nastavení rodičů.");
    title.setGravity(Gravity.CENTER_VERTICAL);title.setMinHeight(dp(54));
    title.setOnLongClickListener(v->{if(sizePanel==null)ask(false);return true;});
    title.setOnClickListener(v->{if(unlocked()&&sizePanel==null)settings();});
    flex(head,title);
    unlock=button("🔓",MINT,this::lockParent);
    unlock.setTextSize(14);
    unlock.setContentDescription("Rodičovské nastavení odemčeno. Kliknutím zamknout.");
    unlock.setVisibility(View.GONE);head.addView(unlock);
    if(unlocked()){timer.removeCallbacks(tick);tick.run();}
    TextView reload=button("↻",CARD,()->refresh());reload.setTextSize(25);reload.setContentDescription("Načíst znovu");
    head.addView(reload);root.addView(head,-1,-2);
    LinearLayout row=searchRow=line(false);
    search=new EditText(this);search.setHint("Hledat…");search.setHintTextColor(0xffbebddd);
    search.setSingleLine();search.setTextColor(WHITE);search.setBackground(bg(CARD,18));
    search.setPadding(dp(12),0,dp(8),0);search.setMinHeight(dp(50));search.setText(query);
    flex(row,search);gap(row,6);
    TextView clear=button("×",CARD,()->{search.setText("");favorites=false;filter();});
    clear.setContentDescription("Ukázat vše");row.addView(clear);gap(row,6);
    starTab=button("★",GOLD,()->{favorites=!favorites;filter();});starTab.setTextSize(24);
    starTab.setContentDescription("Oblíbené pohádky");row.addView(starTab);root.addView(row,-1,-2);
    search.addTextChangedListener(new android.text.TextWatcher(){
        public void beforeTextChanged(CharSequence s,int a,int b,int c){}
        public void onTextChanged(CharSequence s,int a,int b,int c){query=s.toString();filter();}
        public void afterTextChanged(android.text.Editable e){}
    });
    gap(root,10);message=text("",16,MINT);root.addView(message,-1,-2);
    if(!prefs.contains("tree")){
        ScrollView sv=new ScrollView(this);sv.setFillViewport(true);LinearLayout welcome=line(true);
        Night icon=new Night(this,true);
        welcome.addView(icon,dp(168),dp(168));gap(welcome,12);
        welcome.addView(text("Ahoj, já jsem sovička Luna!",28,GOLD));
        welcome.addView(text("Popros rodiče, aby vybrali složku s pohádkami.",18,WHITE));
        gap(welcome,18);welcome.addView(button("Nastavit knihovnu",MINT,()->ask(false)));
        gap(welcome,14);welcome.addView(text("Rodiče později otevřou nastavení podržením názvu aplikace nahoře.",14,WHITE));
        sv.addView(welcome);root.addView(sv,-1,0);((LinearLayout.LayoutParams)sv.getLayoutParams()).weight=1;
        grid=null;
    }else{
        makeBanner();
        grid=new GridView(this);grid.setNumColumns(GridView.AUTO_FIT);grid.setColumnWidth(dp(previewWidth()));
        grid.setHorizontalSpacing(dp(10));grid.setVerticalSpacing(dp(12));grid.setStretchMode(GridView.STRETCH_COLUMN_WIDTH);
        grid.setAdapter(cards);root.addView(grid,new LinearLayout.LayoutParams(-1,0,1));
        filter();grid.setSelection(scroll);
    }
    FrameLayout scene=new FrameLayout(this);
    scene.addView(new Night(this,false),-1,-1);
    scene.addView(root,-1,-1);
    setContentView(scene);root.requestFocus();
 }
 String hash(String pin,String salt){
    try{return Base64.encodeToString(MessageDigest.getInstance("SHA-256").digest((salt+pin).getBytes("UTF-8")),Base64.NO_WRAP);}
    catch(Exception e){throw new IllegalStateException(e);}
 }
 final ParentTimer session=new ParentTimer();
 final Handler timer=new Handler(Looper.getMainLooper());
 TextView unlock;
 boolean unlocked(){return session.seconds(SystemClock.elapsedRealtime())>0;}
 final Runnable tick=new Runnable(){
    public void run(){
        int left=session.seconds(SystemClock.elapsedRealtime());
        if(left==0){lockParent();return;}
        unlock.setVisibility(View.VISIBLE);
        unlock.setText(String.format(Locale.ROOT,"🔓 %d:%02d",left/60,left%60));
        timer.postDelayed(this,1000);
    }
 };
 void lockParent(){
    session.lock();
    timer.removeCallbacks(tick);
    if(unlock!=null)unlock.setVisibility(View.GONE);
    selectionId++;
    if(parent!=null)parent.dismiss();
    endPreview(false);
 }
 void settings(){
    if(!unlocked()){lockParent();return;}
    if(!prefs.contains("tree")){pick();return;}
    parent=new AlertDialog.Builder(this).setTitle("Pro rodiče")
      .setItems(new String[]{"Velikost náhledů · "+sizes[sizeIndex()],"Vybrat složku · "+DocumentsContract.getTreeDocumentId(Uri.parse(prefs.getString("tree",""))),"Změnit PIN","Obaly a informace o TMDB","Vybrat obal pohádky"},(x,i)->{
          if(!unlocked()){lockParent();return;}
          if(i==0) chooseSize();
          else if(i==1) pick();
          else if(i==2) ask(true);
          else if(i==3) onlineSettings();
          else pickMovie();
      }).setNeutralButton("Zamknout",(d,i)->lockParent()).setNegativeButton("Zavřít",null).show();
 }
 void ask(boolean change){
    if(!change&&unlocked()){settings();return;}
    if(change&&!unlocked()){lockParent();return;}
    boolean create=change||!prefs.contains("pin");
    LinearLayout panel=line(true);panel.setPadding(dp(18),dp(10),dp(18),0);
    EditText first=digits("Čtyřmístný PIN"),again=digits("Zopakuj PIN");
    panel.addView(first,-1,-2);if(create)panel.addView(again,-1,-2);
    AlertDialog d=new AlertDialog.Builder(this).setTitle(create?"Zvol rodičovský PIN":"PIN rodiče")
        .setView(panel).setNegativeButton("Zrušit",null).setPositiveButton("Pokračovat",null).create();
    d.show();d.getButton(-1).setOnClickListener(v->{
        if(change&&!unlocked()){lockParent();return;}
        String pin=first.getText().toString();
        if(!Titles.pin(pin)){first.setError("Zadej čtyři číslice");return;}
        if(create){
            if(!pin.equals(again.getText().toString())){again.setError("PIN se liší");return;}
            String salt=UUID.randomUUID().toString();
            prefs.edit().putString("salt",salt).putString("pin",hash(pin,salt)).apply();
        }else{
            if(prefs.getLong("wait",0)>System.currentTimeMillis()){toast("Počkej chvíli a zkus to znovu.");return;}
            if(!hash(pin,prefs.getString("salt","")).equals(prefs.getString("pin",""))){
                int n=prefs.getInt("tries",0)+1;
                prefs.edit().putInt("tries",n%5).putLong("wait",n%5==0?System.currentTimeMillis()+30000:0).apply();
                first.setText("");first.setError(n%5==0?"Počkej 30 sekund":"Nesprávný PIN");return;
            }
            prefs.edit().remove("tries").remove("wait").apply();
        }
        d.dismiss();
        if(change){lockParent();toast("PIN je změněný. Nastavení zamčeno.");return;}
        session.unlock(SystemClock.elapsedRealtime());
        tick.run();
        settings();
    });
    parent=d;
 }
 final String[] sizes={"Malé","Střední","Velké","Největší"};

 int sizeIndex(){return Preview.index(prefs.getInt("previewSize",1));}
 int previewWidth(){return Preview.width(sizeIndex());}
 LinearLayout head,searchRow,sizePanel;
 int pendingSize;
 void chooseSize(){
    if(grid==null||sizePanel!=null)return;
    root.requestFocus();
    banner.setVisibility(View.GONE);
    searchRow.setVisibility(View.GONE);
    sizePanel=line(true);
    sizePanel.setPadding(0,dp(6),0,dp(6));
    sizePanel.setBackground(bg(BG,18));
    LinearLayout choices=line(false);
    TextView[] buttons=new TextView[sizes.length];
    for(int i=0;i<sizes.length;i++){
        final int index=i;
        TextView b=button(sizes[i],CARD,()->{
            pendingSize=index;
            highlight(buttons);
            resizeGrid(index);
        });
        b.setTextSize(14);
        b.setPadding(dp(2),dp(4),dp(2),dp(4));
        buttons[i]=b;
        flex(choices,b);
        if(i+1<sizes.length)gap(choices,4);
    }
    pendingSize=sizeIndex();
    highlight(buttons);
    sizePanel.addView(choices,-1,-2);
    gap(sizePanel,5);
    LinearLayout actions=line(false);
    flex(actions,button("Zrušit",CARD,()->endPreview(false)));
    gap(actions,8);
    flex(actions,button("Uložit",MINT,()->endPreview(true)));
    sizePanel.addView(actions,-1,-2);
    root.addView(sizePanel,-1,-2);
 }
 void highlight(TextView[] buttons){
    for(int i=0;i<buttons.length;i++){
        boolean active=i==pendingSize;
        buttons[i].setSelected(active);
        buttons[i].setBackground(bg(active?GOLD:CARD,16));
        buttons[i].setTextColor(active?BG:WHITE);
    }
 }
 void resizeGrid(int index){
    int first=grid.getFirstVisiblePosition();
    grid.setColumnWidth(dp(Preview.width(index)));
    grid.requestLayout();
    grid.setSelection(first);
 }
 void endPreview(boolean saveSize){
    if(sizePanel==null)return;
    if(saveSize&&unlocked())prefs.edit().putInt("previewSize",pendingSize).apply();
    else resizeGrid(sizeIndex());
    root.removeView(sizePanel);
    sizePanel=null;
    head.setVisibility(View.VISIBLE);drawBanner();
    searchRow.setVisibility(View.VISIBLE);
    root.requestFocus();
 }
 AlertDialog parent;
 final ExecutorService downloads=Executors.newSingleThreadExecutor();
 File covers(){return new File(getFilesDir(),"tmdb");}
 void onlineSettings(){
    ScrollView scrollView=new ScrollView(this);
    LinearLayout panel=line(true);panel.setPadding(dp(18),dp(10),dp(18),dp(8));
    CheckBox enable=new CheckBox(this);
    enable.setText("Automaticky doplňovat obaly");
    enable.setChecked(prefs.getBoolean("online",false));
    panel.addView(enable);
    panel.addView(text("Při načtení knihovny pošleme názvy videí bez vlastního obalu přes KlikTel do TMDB. Videa ani cesty ke složkám neodesíláme. Obrázky nejsou věkově ověřené. Stáhnou se z TMDB a zůstanou v zařízení až 120 dní. Mohou se využít mobilní data. Shody nemusí být přesné.",15,WHITE));
    gap(panel,16);
    ImageView logo=new ImageView(this);
    logo.setImageResource(getResources().getIdentifier("tmdb","drawable",getPackageName()));
    logo.setContentDescription("TMDB");
    panel.addView(logo,dp(120),dp(20));
    panel.addView(text("This product uses the TMDB API but is not endorsed or certified by TMDB.",14,WHITE));
    scrollView.addView(panel);
    parent=new AlertDialog.Builder(this).setTitle("Obaly z TMDB").setView(scrollView)
      .setPositiveButton("Uložit",(d,i)->{
          if(!unlocked()){lockParent();return;}
          prefs.edit().putBoolean("online",enable.isChecked()).apply();
          refresh();
      }).setNegativeButton("Zrušit",null).show();
 }
 LinearLayout banner;
 TextView bannerTitle,bannerCount;
 ProgressBar progress;
 String lastTitle,lastCount;
 int lastPercent;
 boolean finished;
 final Runnable dismissBanner=()->{
    if(banner!=null)banner.setVisibility(View.GONE);
    lastTitle=null;
 };
 void makeBanner(){
    banner=line(false);banner.setBackground(bg(CARD,16));
    banner.setPadding(dp(5),dp(6),dp(8),dp(6));
    banner.addView(new Night(this,true),dp(54),dp(54));
    LinearLayout body=line(true);
    bannerTitle=text("",15,GOLD);bannerCount=text("",13,WHITE);
    progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
    progress.setMax(100);
    progress.setProgressTintList(android.content.res.ColorStateList.valueOf(MINT));
    body.addView(bannerTitle,-1,-2);body.addView(progress,-1,dp(10));
    body.addView(bannerCount,-1,-2);flex(banner,body);
    banner.setOnClickListener(v->{if(finished)dismissBanner.run();});
    root.addView(banner,-1,-2);
    drawBanner();
    if(finished)root.postDelayed(dismissBanner,12000);
 }
 void drawBanner(){
    if(banner==null)return;
    banner.setVisibility(lastTitle==null||sizePanel!=null?View.GONE:View.VISIBLE);
    bannerTitle.setText(lastTitle);bannerCount.setText(lastCount);
    progress.setProgress(lastPercent);
    progress.setVisibility(finished?View.GONE:View.VISIBLE);
 }
 void reportHunt(int token,Hunt h,boolean end){
    int percent=h.percent();
    String title=end?(h.done()<h.total?"Luna hledání přerušila":"Luna dokončila hledání · "+h.done()+" z "+h.total)
            :"Luna hledá obaly · "+percent+" %";
    String line=end?h.summary():"Zpracováno "+h.done()+" z "+h.total+" · Nové obaly "+h.found;
    runOnUiThread(()->{
        if(token!=generation)return;
        lastTitle=title;lastCount=line;lastPercent=percent;finished=end;
        drawBanner();
        if(end)root.postDelayed(dismissBanner,12000);
    });
 }
 File manualDir(){return new File(getFilesDir(),"selected");}
 File chosenFile(Movie m)throws Exception{return new File(manualDir(),Online.id(m.key));}
 String chosenKey(Movie m)throws Exception{return "selected."+Online.id(m.key);}
 void redraw(Movie m){
    cache.remove(m.key);
    if(grid!=null)for(int j=0;j<grid.getChildCount();j++){
        View v=grid.getChildAt(j);
        if(v instanceof Tile&&((Tile)v).item==m)((Tile)v).bind(m);
    }
 }
 void syncCovers(ArrayList<Movie> items,int token){
    boolean enabled=prefs.getBoolean("online",false);
    downloads.execute(()->{
        if(token!=generation)return;
        trimFrames();File dir=covers();dir.mkdirs();Online.clean(dir,!enabled);
        synchronized(Online.class){Online.clean(manualDir(),false);}
        if(!enabled||items.isEmpty())return;
        Hunt h=new Hunt(items.size());
        reportHunt(token,h,false);
        int failures=0;
        for(Movie m:items){
            if(token!=generation||Thread.currentThread().isInterrupted())return;
            boolean requested=false;
            try{
                String lookupTitle=m.title;
                String selected=prefs.getString(chosenKey(m),null);
                File file=selected==null?new File(dir,Online.id(lookupTitle)):chosenFile(m);
                if(fromVideo(m)||selected==null&&m.art!=null)h.local++;
                else if(selected==null&&!Titles.lookupAllowed(lookupTitle))h.missing++;
                else if(Online.fresh(file)){
                    if(file.length()>0)h.stored++;else h.missing++;
                }else{
                    requested=true;
                    byte[] data=selected==null?Online.download(lookupTitle):Online.picture(selected);
                    if(token!=generation)return;
                    synchronized(Online.class){
                        if(!fromVideo(m)&&(selected==null||selected.equals(prefs.getString(chosenKey(m),null)))){
                            file.getParentFile().mkdirs();
                            Online.save(file,data);
                        }
                    }
                    failures=0;
                    if(data.length>0){
                        h.found++;
                        runOnUiThread(()->{if(token==generation)redraw(m);});
                    }else h.missing++;
                }
            }catch(Online.Busy e){h.errors++;break;}
            catch(Exception e){h.errors++;if(++failures>=3)break;}
            if(requested||h.done()%50==0)reportHunt(token,h,false);
            if(requested&&h.done()<h.total)try{Thread.sleep(1000);}
            catch(InterruptedException e){return;}
        }
        Online.clean(dir,false);
        reportHunt(token,h,true);
    });
 }
 final ExecutorService manual=Executors.newSingleThreadExecutor();
 volatile int selectionId;
 void pickMovie(){
    if(loading||all.isEmpty()){toast(loading?"Počkej na načtení knihovny.":"Ve složce nejsou videa.");return;}
    LinearLayout panel=line(true);
    EditText q=new EditText(this);q.setHint("Hledat v knihovně");q.setSingleLine(true);
    panel.addView(q,-1,-2);
    ListView list=new ListView(this);panel.addView(list,-1,dp(280));
    ArrayList<Movie> matches=new ArrayList<>();
    ArrayAdapter<String> rows=new ArrayAdapter<>(this,android.R.layout.simple_list_item_1);
    list.setAdapter(rows);
    Runnable update=()->{
        String term=Titles.fold(q.getText().toString().trim());
        matches.clear();rows.setNotifyOnChange(false);rows.clear();
        for(Movie m:all)if(m.match.contains(term)){
            matches.add(m);rows.add(m.title+" · "+m.filename+(m.folder.isEmpty()?"":" · "+m.folder));
        }
        rows.notifyDataSetChanged();
    };
    q.addTextChangedListener(new android.text.TextWatcher(){
        public void beforeTextChanged(CharSequence s,int a,int b,int c){}
        public void onTextChanged(CharSequence s,int a,int b,int c){update.run();}
        public void afterTextChanged(android.text.Editable e){}
    });
    update.run();
    parent=new AlertDialog.Builder(this).setTitle("Vyber pohádku").setView(panel)
        .setNegativeButton("Zavřít",null).show();
    list.setOnItemClickListener((v,row,i,id)->{
        if(!unlocked()){lockParent();return;}
        parent.dismiss();findPicture(matches.get(i),false);
    });
 }
 void saveTitle(Movie m,String value){
    if(!unlocked()){lockParent();return;}
    String key="title:"+m.key;
    if(value.isEmpty()||value.equals(Titles.name(m.filename)))prefs.edit().remove(key).apply();
    else prefs.edit().putString(key,value).apply();
    m.rename(value);
    cache.remove(m.key);
    Collections.sort(all,(a,b)->a.match.compareTo(b.match));
    filter();
    int index=shown.indexOf(m);
    if(index>=0)grid.setSelection(index);
 }
 void findPicture(Movie m,boolean direct){
    if(!unlocked()||sizePanel!=null)return;
    if(loading){toast("Počkej na načtení knihovny.");return;}
    LinearLayout panel=line(true);panel.setPadding(dp(12),0,dp(12),0);
    EditText title=new EditText(this);title.setSingleLine(true);title.setText(m.title);
    title.setHint("Název a případně rok");title.setSelectAllOnFocus(true);
    title.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(150)});
    panel.addView(title,-1,-2);
    LinearLayout edit=line(false);
    TextView save=button("Uložit název",MINT,()->{
        String value=title.getText().toString().trim();
        if(value.isEmpty()){title.setError("Zadej název");return;}
        if(!unlocked()){lockParent();return;}
        saveTitle(m,value);
        toast("Název uložen v knihovně.");
    });
    TextView reset=button("Obnovit název",CARD,()->{
        if(!unlocked()){lockParent();return;}
        saveTitle(m,"");
        title.setText(m.title);
        toast("Obnoven název ze souboru.");
    });
    save.setTextSize(14);reset.setTextSize(14);
    flex(edit,save);gap(edit,6);flex(edit,reset);panel.addView(edit,-1,-2);
    TextView note=text("Hledat odešle zadaný název přes KlikTel do TMDB. Kliknutím na obrázek ho uložíš jen pro toto video.",14,WHITE);
    panel.addView(note,-1,-2);
    LinearLayout rows=line(true);ScrollView sc=new ScrollView(this);sc.addView(rows);
    panel.addView(sc,-1,Math.min(dp(280),getResources().getDisplayMetrics().heightPixels/3));
    AlertDialog dialog=new AlertDialog.Builder(this).setTitle(m.filename).setView(panel)
        .setPositiveButton("Hledat",null).setNeutralButton("Z videa",null)
        .setNegativeButton(direct?"Zavřít":"Zpět",(d,i)->{if(!direct&&unlocked())pickMovie();}).create();
    parent=dialog;dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);dialog.setOnDismissListener(d->selectionId++);dialog.show();
    title.addTextChangedListener(new android.text.TextWatcher(){
        public void beforeTextChanged(CharSequence s,int a,int b,int c){}
        public void onTextChanged(CharSequence s,int a,int b,int c){
            selectionId++;rows.removeAllViews();
            note.setText("Hledat odešle dotaz přes KlikTel do TMDB. Název se uloží samostatně.");
        }
        public void afterTextChanged(android.text.Editable e){}
    });
    dialog.getButton(-3).setOnClickListener(v->{
        if(!unlocked()){lockParent();return;}
        ((android.view.inputmethod.InputMethodManager)getSystemService(INPUT_METHOD_SERVICE))
            .hideSoftInputFromWindow(title.getWindowToken(),0);
        sc.scrollTo(0,0);
        chooseFrame(m,dialog,rows,note);
    });
    Runnable searchNow=()->{
        if(!unlocked()){lockParent();return;}
        String term=title.getText().toString().trim();
        if(term.isEmpty()){title.setError("Zadej název");return;}
        int seq=++selectionId;sc.scrollTo(0,0);rows.removeAllViews();note.setText("Luna hledá obrázky…");
        ((android.view.inputmethod.InputMethodManager)getSystemService(INPUT_METHOD_SERVICE))
            .hideSoftInputFromWindow(title.getWindowToken(),0);
        manual.execute(()->{
            if(seq!=selectionId)return;
            int shownCount=0;
            try{
                byte[] raw=Online.read("https://kliktel.cz/pohadky/choices",term.getBytes("UTF-8"),24000);
                org.json.JSONArray hits=new org.json.JSONArray(new String(raw,"UTF-8"));
                for(int i=0;i<Math.min(13,hits.length());i++){
                    if(seq!=selectionId)return;
                    org.json.JSONObject row=hits.getJSONObject(i);
                    String label=row.getString("label"),path=row.getString("path");
                    byte[] data;
                    try{data=Online.picture(path);}catch(java.io.IOException e){continue;}
                    BitmapFactory.Options opts=new BitmapFactory.Options();opts.inSampleSize=2;
                    Bitmap bitmap=BitmapFactory.decodeByteArray(data,0,data.length,opts);
                    if(bitmap==null)continue;
                    shownCount++;
                    runOnUiThread(()->{
                        if(seq!=selectionId||!dialog.isShowing())return;
                        note.setText("Klikni na obrázek pro uložení.");
                        LinearLayout card=line(false);card.setBackground(bg(CARD,14));
                        ImageView pic=new ImageView(this);pic.setImageBitmap(bitmap);
                        card.addView(pic,dp(132),dp(112));flex(card,text(label,14,WHITE));
                        card.setOnClickListener(v->saveSelection(m,path,data,dialog,false));
                        rows.addView(card,-1,-2);gap(rows,6);
                    });
                }
                if(shownCount==0){
                    String reason=hits.length()==0?"Nic jsem nenašla. Zkus jiný název nebo rok.":"Obrázky se nepodařilo načíst.";
                    runOnUiThread(()->{if(seq==selectionId)note.setText(reason);});
                }
            }catch(Exception e){
                runOnUiThread(()->{if(seq==selectionId)note.setText("Hledání se nezdařilo. Zkus to později.");});
            }
        });
    };
    dialog.getButton(-1).setOnClickListener(v->searchNow.run());
    title.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);
    title.setOnEditorActionListener((v,id,event)->{searchNow.run();return true;});
 }
 File pinned(Movie m)throws Exception{return new File(getFilesDir(),"scene-"+Online.id(m.key)+".jpg");}
 Bitmap frameAt(MediaMetadataRetriever r,long at,int mode){
    Bitmap raw=Build.VERSION.SDK_INT>=27?r.getScaledFrameAtTime(at,mode,480,270):r.getFrameAtTime(at,mode);
    if(raw==null)return null;
    float ratio=Math.min(1f,480f/Math.max(raw.getWidth(),raw.getHeight()));
    Bitmap small=Bitmap.createScaledBitmap(raw,Math.max(1,(int)(raw.getWidth()*ratio)),Math.max(1,(int)(raw.getHeight()*ratio)),true);
    if(raw!=small)raw.recycle();
    return small;
 }
 int[] signature(Bitmap small){
    Bitmap probe=Bitmap.createScaledBitmap(small,32,18,true);
    int[] pixels=new int[32*18];
    probe.getPixels(pixels,0,32,0,0,32,18);
    if(probe!=small)probe.recycle();
    return pixels;
 }

 void chooseFrame(Movie m,AlertDialog dialog,LinearLayout rows,TextView note){
    int seq=++selectionId;
    rows.removeAllViews();
    note.setText("Luna vybírá scény… Kliknutím uložíš obrázek.");
    LinearLayout options=line(false);
    flex(options,button("Vybere Luna",CARD,()->saveSelection(m,null,null,dialog,true)));
    gap(options,6);
    flex(options,button("Automaticky",CARD,()->saveSelection(m,null,null,dialog,false)));
    rows.addView(options,-1,-2);
    LinearLayout[] pairs=new LinearLayout[3];
    for(int i=0;i<pairs.length;i++){
        pairs[i]=line(false);
        rows.addView(pairs[i],-1,-2);
    }
    rows.addView(text("Vybere Luna použije snímek z videa. Automaticky opět povolí i obaly.",14,WHITE),-1,-2);
    sampling.execute(()->{
        if(seq!=selectionId)return;
        MediaMetadataRetriever r=new MediaMetadataRetriever();
        Set<Integer> seen=new HashSet<>();
        try{
            r.setDataSource(Library.this,m.uri);
            long ms=0;
            try{ms=Long.parseLong(r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION));}
            catch(NumberFormatException ignored){}
            for(int i=0;i<12&&seen.size()<6;i++){
                if(seq!=selectionId)return;
                try{
                    long at=Preview.position(ms,i);
                    Bitmap image=frameAt(r,at,MediaMetadataRetriever.OPTION_CLOSEST);
                    if(image==null)continue;
                    int[] pixels=signature(image);
                    if(Covers.score(pixels)<0||!seen.add(Arrays.hashCode(pixels))){
                        image.recycle();continue;
                    }
                    int index=seen.size()-1;
                    runOnUiThread(()->{
                        if(seq!=selectionId||!dialog.isShowing()||!unlocked())return;
                        LinearLayout row=pairs[index/2];
                        ImageView pic=new ImageView(this);
                        pic.setPadding(dp(3),dp(4),dp(3),dp(4));
                        pic.setScaleType(ImageView.ScaleType.FIT_CENTER);
                        pic.setImageBitmap(image);
                        pic.setContentDescription("Vybrat snímek "+(index+1));
                        pic.setOnClickListener(v->{
                            if(seq==selectionId)saveSelection(m,null,null,dialog,true,image);
                        });
                        row.addView(pic,new LinearLayout.LayoutParams(0,dp(110),1));
                    });
                }catch(RuntimeException ignored){}
            }
        }catch(Exception ignored){}finally{try{r.release();}catch(Exception ignored){}}
        boolean empty=seen.isEmpty();
        runOnUiThread(()->{
            if(seq==selectionId&&dialog.isShowing())note.setText(empty?
                "Snímky se nepodařilo získat. Původní obrázek zůstává.":
                "Klikni na obrázek, který se má zobrazit v knihovně.");
        });
    });
 }
 void saveSelection(Movie m,String path,byte[] data,AlertDialog dialog,boolean frame){
    saveSelection(m,path,data,dialog,frame,null);
 }
 void saveSelection(Movie m,String path,byte[] data,AlertDialog dialog,boolean frame,Bitmap image){
    if(!unlocked()){lockParent();return;}
    dialog.dismiss();selectionId++;
    manual.execute(()->{
        try{
            File scene=pinned(m);
            if(image!=null){
                java.io.ByteArrayOutputStream bytes=new java.io.ByteArrayOutputStream();
                if(!image.compress(Bitmap.CompressFormat.JPEG,93,bytes))throw new java.io.IOException();
                Online.save(scene,bytes.toByteArray());
            }
            synchronized(Online.class){
                manualDir().mkdirs();
                File target=chosenFile(m);
                if(path==null){
                    target.delete();
                    prefs.edit().remove(chosenKey(m)).putBoolean("frame:"+m.key,frame).putBoolean("scene:"+m.key,image!=null).apply();
                }else{
                    Online.save(target,data);
                    prefs.edit().putString(chosenKey(m),path).remove("frame:"+m.key).remove("scene:"+m.key).apply();
                }
            }
            if(image==null)scene.delete();
            runOnUiThread(()->{
                if(isDestroyed())return;
                redraw(m);toast(frame?"Náhled z videa.":path==null?"Automatický výběr obnoven.":"Obal uložen.");
            });
        }catch(Exception e){runOnUiThread(()->toast("Obal se nepodařilo změnit."));}
    });
 }
 EditText digits(String hint){
    EditText e=new EditText(this);e.setHint(hint);e.setInputType(18);e.setSaveEnabled(false);
    e.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(4)});return e;
 }
 long pickerUntil;
 void pick(){
    pickerUntil=SystemClock.elapsedRealtime()+ParentTimer.DURATION;
    authorized=true;
    try{startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE)
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION),42);}
    catch(Exception e){authorized=false;toast("Chybí systémový výběr složky.");}
 }
 protected void onActivityResult(int request,int result,Intent data){
    super.onActivityResult(request,result,data);
    if(request!=42||!authorized)return;
    authorized=false;
    if(SystemClock.elapsedRealtime()>=pickerUntil){toast("Výběr vypršel. Zadej PIN znovu.");return;}
    if(result!=RESULT_OK||data==null||data.getData()==null)return;
    Uri tree=data.getData();String old=prefs.getString("tree","");
    try{getContentResolver().takePersistableUriPermission(tree,1);}
    catch(Exception e){toast("Složku nelze uložit. Zkus jinou.");return;}
    if(!old.equals(tree.toString()))prefs.edit().putBoolean("online",false).apply();
    prefs.edit().putString("tree",tree.toString()).apply();
    if(!old.isEmpty()&&!old.equals(tree.toString()))try{getContentResolver().releasePersistableUriPermission(Uri.parse(old),1);}catch(Exception ignored){}
    all.clear();shown.clear();favorites=false;query="";scroll=0;home();refresh();
 }
 void refresh(){
    if(!prefs.contains("tree"))return;
    Uri tree=Uri.parse(prefs.getString("tree",""));
    root.removeCallbacks(dismissBanner);dismissBanner.run();
    int token=++generation;loading=true;failed=false;cache.evictAll();filter();
    scan.execute(()->{
        ArrayList<Movie> items=new ArrayList<>();
        boolean error=false;
        try{
            ArrayDeque<String[]> dirs=new ArrayDeque<>();HashSet<String> seen=new HashSet<>();
            dirs.add(new String[]{DocumentsContract.getTreeDocumentId(tree),""});
            while(!dirs.isEmpty()&&token==generation){
                String[] dir=dirs.removeFirst();if(!seen.add(dir[0]))continue;
                int start=items.size();
                Map<String,String> art=new HashMap<>();
                Uri children=DocumentsContract.buildChildDocumentsUriUsingTree(tree,dir[0]);
                try(Cursor c=getContentResolver().query(children,new String[]{Document.COLUMN_DOCUMENT_ID,Document.COLUMN_DISPLAY_NAME,Document.COLUMN_MIME_TYPE,Document.COLUMN_SIZE,Document.COLUMN_LAST_MODIFIED},null,null,null)){
                    if(c==null){error=true;continue;}
                    while(c.moveToNext()&&token==generation){
                        String id=c.getString(0),name=c.getString(1),mime=c.getString(2);
                        if(name==null||name.startsWith(".")||id==null)continue;
                        if(Document.MIME_TYPE_DIR.equals(mime))dirs.add(new String[]{id,name});
                        else if(name.toLowerCase(Locale.ROOT).matches(".*[.](jpg|jpeg|png|webp)"))
                            art.put(name.toLowerCase(Locale.ROOT),DocumentsContract.buildDocumentUriUsingTree(tree,id).toString());
                        else if(Titles.video(name,mime)){
                            Movie movie=new Movie(DocumentsContract.buildDocumentUriUsingTree(tree,id),name,dir[1]);
                            movie.stamp=Preview.stamp(movie.key,c.getLong(3),c.getLong(4));
                            items.add(movie);
                        }
                    }
                }catch(Exception e){error=true;}
                for(int i=start;i<items.size();i++){
                    Movie movie=items.get(i);
                    movie.rename(prefs.getString("title:"+movie.key,null));
                    movie.art=Covers.find(art,movie.filename);
                }
            }
            Collections.sort(items,(a,b)->a.match.compareTo(b.match));
        }catch(Exception e){error=true;}
        final boolean warning=error;
        runOnUiThread(()->{
            if(token!=generation||isDestroyed())return;
            all.clear();all.addAll(items);loading=false;failed=warning;filter();syncCovers(items,token);
        });
    });
 }
 boolean fav(Movie m){return prefs.getBoolean("star"+m.key,false);}
 void filter(){
    if(grid==null)return;
    String q=Titles.fold(query.trim());shown.clear();
    for(Movie m:all)if((!favorites||fav(m))&&m.match.contains(q))shown.add(m);
    starTab.setBackground(bg(favorites?GOLD:CARD,19));starTab.setTextColor(favorites?BG:GOLD);
    String note=loading?"Hledám pohádky…":failed?"Zkontroluj SD kartu a klepni na ↻":!shown.isEmpty()?"":!q.isEmpty()?"Nic jsem nenašel. Zkus ×.":favorites?"Přidej pohádku klepnutím na hvězdičku.":"Ve složce nejsou videa.";
    message.setText(note);message.setVisibility(note.isEmpty()?8:0);cards.notifyDataSetChanged();
 }
 class Tile extends LinearLayout{
    ImageView cover=new ImageView(Library.this);
    TextView title=text("",16,WHITE),star=button("☆",BG,()->{}),resume=text("",13,MINT);
    volatile Movie item;
    Tile(){
        super(Library.this);setOrientation(VERTICAL);setBackground(bg(CARD,16));
        FrameLayout top=new FrameLayout(Library.this){
            protected void onMeasure(int widthSpec,int heightSpec){
                int w=MeasureSpec.getSize(widthSpec);
                super.onMeasure(widthSpec,MeasureSpec.makeMeasureSpec(Preview.height(w,dp(78)),MeasureSpec.EXACTLY));
            }
        };
        top.setBackground(bg(0xff211e46,18));top.setClipToOutline(true);
        top.addView(cover,-1,-1);top.addView(star,new FrameLayout.LayoutParams(dp(50),dp(50),Gravity.END|Gravity.TOP));
        star.setTextSize(25);addView(top,-1,-2);
        title.setLines(2);title.setEllipsize(android.text.TextUtils.TruncateAt.END);title.setPadding(dp(6),0,dp(6),0);
        title.setMinHeight(dp(52));addView(title,-1,-2);
        resume.setPadding(0,0,0,dp(8));addView(resume,-1,-2);
        setOnLongClickListener(v->{
            if(!unlocked()||sizePanel!=null||item==null)return false;
            findPicture(item,true);
            return true;
        });
        setOnClickListener(v->{if(sizePanel==null)play(item);});star.setOnClickListener(v->{
            if(sizePanel!=null)return;
            prefs.edit().putBoolean("star"+item.key,!fav(item)).apply();filter();
        });
    }
    volatile int binding;
    void bind(Movie m){
        int currentBind=++binding;
        item=m;title.setText(m.title);star.setText(fav(m)?"★":"☆");star.setTextColor(GOLD);
        star.setContentDescription((fav(m)?"Odebrat z oblíbených ":"Přidat do oblíbených ")+m.title);
        resume.setText(prefs.getInt("pos"+m.key,0)>0?"▶  Pokračovat":"▶  Pustit");
        Bitmap b=cache.get(m.key);
        if(b!=null){show(b);return;}
        cover.setScaleType(ImageView.ScaleType.CENTER_INSIDE);cover.setImageDrawable(getApplicationInfo().loadIcon(getPackageManager()));
        if(video!=null)return;
        int token=generation,epoch=playbackEpoch;
        images.execute(()->{
            if(stale(currentBind,token,epoch))return;
            Bitmap result=null;
            if(fromVideo(m)){
                if(prefs.getBoolean("scene:"+m.key,false))try{
                    result=BitmapFactory.decodeFile(pinned(m).getPath());
                }catch(Exception ignored){}
            }else{
                try{
                    if(prefs.contains(chosenKey(m))){
                        File chosen=chosenFile(m);
                        if(Online.fresh(chosen))result=readCover(Uri.fromFile(chosen).toString());
                    }
                }catch(Exception ignored){}
                if(result==null)result=readCover(m.art);
                if(result==null&&prefs.getBoolean("online",false))try{
                    File file=new File(covers(),Online.id(m.title));
                    if(Online.fresh(file)&&file.length()>0)result=readCover(Uri.fromFile(file).toString());
                }catch(Exception ignored){}
            }
            if(result!=null){deliver(m,result,currentBind,token,epoch);return;}
            File frame=null;
            try{
                if(m.stamp!=null){
                    frame=new File(frames(),Online.id(m.stamp)+".jpg");
                    if(frame.isFile())result=BitmapFactory.decodeFile(frame.getPath());
                }
            }catch(Exception ignored){}
            if(result!=null){deliver(m,result,currentBind,token,epoch);return;}
            final File target=frame;
            // Decode video only for tiles that stay visible after scrolling.
            timer.postDelayed(()->{
                if(stale(currentBind,token,epoch)||!isAttachedToWindow()||sampling.isShutdown())return;
                sampling.execute(()->{
                    if(stale(currentBind,token,epoch))return;
                    Bitmap shot=sample(m,token,currentBind,epoch);
                    if(shot==null||stale(currentBind,token,epoch))return;
                    deliver(m,shot,currentBind,token,epoch);
                    if(target!=null&&epoch==playbackEpoch)try{
                        java.io.ByteArrayOutputStream bytes=new java.io.ByteArrayOutputStream();
                        if(shot.compress(Bitmap.CompressFormat.JPEG,90,bytes)){
                            target.getParentFile().mkdirs();
                            Online.save(target,bytes.toByteArray());
                        }
                    }catch(Exception ignored){}
                });
            },110);
        });
    }
    boolean stale(int id,int token,int epoch){
        return binding!=id||token!=generation||epoch!=playbackEpoch;
    }
    void deliver(Movie m,Bitmap image,int id,int token,int epoch){
        runOnUiThread(()->{
            if(stale(id,token,epoch))return;
            cache.put(m.key,image);
            show(image);
        });
    }
    Bitmap sample(Movie m,int token,int id,int epoch){
        MediaMetadataRetriever r=new MediaMetadataRetriever();
        Bitmap best=null;
        double high=-1;
        try{
            r.setDataSource(Library.this,m.uri);
            long ms=0;
            try{ms=Long.parseLong(r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION));}
            catch(NumberFormatException ignored){}
            for(int percent:new int[]{32,55,18,72,43}){
                if(stale(id,token,epoch))break;
                long at=ms>0?ms*10L*percent:percent*500000L;
                try{
                    Bitmap small=frameAt(r,at,MediaMetadataRetriever.OPTION_CLOSEST_SYNC);
                    if(small==null)continue;
                    double score=Covers.score(signature(small));
                    if(score>high){
                        if(best!=null)best.recycle();
                        best=small;high=score;
                    }else small.recycle();
                    if(high>85)break;
                }catch(RuntimeException ignored){}
            }
        }catch(Exception ignored){}finally{try{r.release();}catch(Exception ignored){}}
        return best;
    }
    void show(Bitmap b){cover.setScaleType(ImageView.ScaleType.FIT_CENTER);cover.setImageBitmap(b);}
 }
 Bitmap readCover(String path){
    if(path==null)return null;
    try{
        Uri uri=Uri.parse(path);
        BitmapFactory.Options opts=new BitmapFactory.Options();
        opts.inJustDecodeBounds=true;
        try(java.io.InputStream in=getContentResolver().openInputStream(uri)){
            BitmapFactory.decodeStream(in,null,opts);
        }
        if(opts.outWidth<=0||opts.outHeight<=0)return null;
        opts.inJustDecodeBounds=false;opts.inSampleSize=1;
        while(Math.max(opts.outWidth,opts.outHeight)/opts.inSampleSize>800)opts.inSampleSize*=2;
        try(java.io.InputStream in=getContentResolver().openInputStream(uri)){
            return BitmapFactory.decodeStream(in,null,opts);
        }
    }catch(Exception ignored){return null;}
 }
 final BaseAdapter cards=new BaseAdapter(){
    public int getCount(){return shown.size();}
    public Object getItem(int i){return shown.get(i);}
    public long getItemId(int i){return i;}
    public View getView(int i,View old,ViewGroup p){
        Tile t=old==null?new Tile():(Tile)old;t.bind(shown.get(i));return t;
    }
 };
 VideoView video;
 Movie current;
 LinearLayout controls;
 TextView pause;
 SeekBar seek;
 boolean prepared,drag;
 int saved;
 final Runnable hide=()->{if(video!=null&&video.isPlaying())controls.setVisibility(8);};
 final Runnable clock=new Runnable(){
    public void run(){
        if(video==null||!prepared)return;
        if(!drag)seek.setProgress(video.getCurrentPosition());
        video.postDelayed(this,500);
    }
 };
 void reveal(){
    controls.setVisibility(0);video.removeCallbacks(hide);video.postDelayed(hide,3500);
    pause.setText(video.isPlaying()?"Ⅱ":"▶");
 }
 void jump(int ms){
    if(!prepared)return;
    if(ms<=0)saved=0;video.seekTo(Math.max(0,Math.min(video.getDuration()-1,ms)));reveal();
 }
 void play(Movie m){
    lockParent();
    playbackEpoch++;scroll=grid.getFirstVisiblePosition();current=m;saved=prefs.getInt("pos"+m.key,0);drag=false;
    FrameLayout screen=new FrameLayout(this);screen.setBackgroundColor(Color.BLACK);
    VideoView v=video=new VideoView(this);screen.addView(v,new FrameLayout.LayoutParams(-1,-1,Gravity.CENTER));
    screen.setOnClickListener(x->{if(controls.getVisibility()==0&&v.isPlaying())controls.setVisibility(8);else reveal();});
    controls=line(true);controls.setPadding(dp(6),dp(6),dp(6),dp(8));controls.setBackgroundColor(0xbb14142c);
    seek=new SeekBar(this);seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
        public void onProgressChanged(SeekBar s,int i,boolean user){}
        public void onStartTrackingTouch(SeekBar s){drag=true;v.removeCallbacks(hide);}
        public void onStopTrackingTouch(SeekBar s){drag=false;jump(s.getProgress());}
    });
    controls.addView(seek,-1,dp(42));LinearLayout row=line(false);
    flex(row,button("⌂",GOLD,()->finishMovie(false)));gap(row,5);
    flex(row,button("−10",CARD,()->jump(v.getCurrentPosition()-10000)));gap(row,5);
    pause=button("▶",MINT,()->{if(!prepared)return;if(v.isPlaying())v.pause();else v.start();reveal();});
    flex(row,pause);gap(row,5);flex(row,button("+10",CARD,()->jump(v.getCurrentPosition()+10000)));gap(row,5);
    flex(row,button("↺",GOLD,()->jump(0)));controls.addView(row,-1,-2);
    screen.addView(controls,new FrameLayout.LayoutParams(-1,-2,Gravity.BOTTOM));setContentView(screen);
    screen.setSystemUiVisibility(5894);
    v.setOnPreparedListener(mp->{
        if(video!=v)return;
        prepared=true;seek.setMax(v.getDuration());if(saved>0&&saved<v.getDuration())v.seekTo(saved);
        if(!isFinishing())v.start();reveal();clock.run();
    });
    v.setOnCompletionListener(mp->{if(video==v)finishMovie(true);});
    v.setOnErrorListener((mp,a,b)->{if(video==v){finishMovie(false);toast("Video nejde přehrát. Zkontroluj SD kartu nebo formát videa.");}return true;});
    v.setVideoURI(m.uri);
 }
 void save(){
    if(video!=null&&prepared){
        int pos=video.getCurrentPosition();
        if(pos>0)saved=pos;
        prefs.edit().putInt("pos"+current.key,saved).apply();
    }
 }
 void finishMovie(boolean done){
    if(video==null)return;
    if(done)prefs.edit().remove("pos"+current.key).apply();else save();
    release();home();
 }
 void release(){
    VideoView v=video;video=null;prepared=false;
    if(v!=null){v.removeCallbacks(clock);v.removeCallbacks(hide);v.stopPlayback();}
 }
 public void onBackPressed(){
    if(sizePanel!=null){endPreview(false);return;}
    if(video!=null)finishMovie(false);
    else if(favorites||!query.isEmpty()){favorites=false;search.setText("");filter();}
    else finish();
 }
 protected void onPause(){
    lockParent();
    if(video!=null){save();video.pause();reveal();}
    super.onPause();
 }
 protected void onStop(){
    lockParent();
    if(video!=null)finishMovie(false);
    super.onStop();
 }
 protected void onDestroy(){timer.removeCallbacks(tick);generation++;release();scan.shutdownNow();images.shutdownNow();sampling.shutdownNow();downloads.shutdownNow();selectionId++;manual.shutdownNow();super.onDestroy();}
}

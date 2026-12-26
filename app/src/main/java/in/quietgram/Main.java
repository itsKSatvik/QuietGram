package in.quietgram;

import android.app.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.provider.Settings;
import android.content.*;
import android.content.res.ColorStateList;
import java.time.*;
import java.time.format.*;
import static in.quietgram.Rules.*;
import static in.quietgram.Rules.Page.*;

public class Main extends Activity {
    static final int BG=0xff101117,CARD=0xff1e202b,INK=0xfff6f6fb,MUTED=0xffb1b5c7,
        LIME=0xffd6f88d,VIOLET=0xffc9baff,SOFT=0xff303343;
    Config c;
    LinearLayout body,bar;
    ScrollView sc;
    int tab,mode;
    String state;
    Handler h=new Handler(Looper.getMainLooper());
    Runnable tick=new Runnable(){public void run(){
        if(!stamp().equals(state)) render();
        h.postDelayed(this,1500);
    }};
    String stamp(){return Guard.connected+" "+c.mode()+" "+c.scheduled()+" "+c.paused()+" "+(c.remaining()+59999)/60000+" "+LocalDate.now();}
    int d(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    void pad(View v,int x,int y){v.setPadding(d(x),d(y),d(x),d(y));}
    void bg(View v,int color,int corner){
        GradientDrawable g=new GradientDrawable(); g.setColor(color); g.setCornerRadius(d(corner)); v.setBackground(g);
    }
    void put(LinearLayout p,View v,int weight,int gap){
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(weight>0?0:-1,-2,weight);
        lp.topMargin=d(gap); p.addView(v,lp);
    }
    LinearLayout box(LinearLayout p,boolean horizontal,int color,int weight,int gap){
        LinearLayout v=new LinearLayout(this);
        v.setOrientation(horizontal?0:1);v.setGravity(Gravity.CENTER_VERTICAL);
        if(p!=null)put(p,v,weight,gap);
        if(color!=0)bg(v,color,22);
        return v;
    }
    TextView label(LinearLayout p,String s,int size,int color,int weight,int gap){
        TextView v=new TextView(this); v.setText(s); v.setTextColor(color); v.setTextSize(size);
        if(size>=16)v.setTypeface(Typeface.create("sans-serif-medium",0));
        v.setLineSpacing(d(2),1);put(p,v,weight,gap);return v;
    }
    TextView button(LinearLayout p,String s,int color,int weight,View.OnClickListener click){
        TextView v=label(p,s,15,color==LIME||color==VIOLET?BG:INK,weight,0);
        v.setGravity(Gravity.CENTER);bg(v,color,16);pad(v,5,10);v.setMinHeight(d(48));
        v.setOnClickListener(click); v.setFocusable(true); return v;
    }
    LinearLayout card(String title,int accent){
        LinearLayout v=box(body,false,CARD,0,14);pad(v,17,14);
        label(v,title,19,accent,0,0);return v;
    }
    interface Change {void set(boolean val);}
    void toggle(LinearLayout p,String title,String hint,boolean checked,Change change){
        LinearLayout line=box(p,true,0,0,8);
        LinearLayout words=box(line,false,0,1,0);pad(words,0,5);
        label(words,title,16,INK,0,0);
        if(hint!=null)label(words,hint,13,MUTED,0,2);
        Switch sw=new Switch(this);sw.setChecked(checked);sw.setContentDescription(title);
        sw.setMinHeight(d(48));sw.setSwitchMinWidth(d(48));
        int[][] states={{android.R.attr.state_checked},{}};
        sw.setThumbTintList(new ColorStateList(states,new int[]{LIME,MUTED}));
        sw.setTrackTintList(new ColorStateList(states,new int[]{0xff627950,0xff515464}));
        line.addView(sw);line.setOnClickListener(v->sw.toggle());
        sw.setOnCheckedChangeListener((v,value)->change.set(value));
    }
    void rule(LinearLayout p,Page page,String title,String hint){
        int editing=mode;
        toggle(p,title,hint,c.on(page,editing),b->c.p.edit().putBoolean(editing+"."+page,b).apply());
    }
    protected void onCreate(Bundle b){
        super.onCreate(b);
        if(b!=null)tab=b.getInt("tab");
        c=new Config(getSharedPreferences("settings",0));
        getWindow().setStatusBarColor(BG); getWindow().setNavigationBarColor(BG);
        LinearLayout root=box(null,false,BG,0,0);
        root.setOnApplyWindowInsetsListener((v,i)->{
            v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());return i;
        });
        sc=new ScrollView(this);sc.setVerticalScrollBarEnabled(false);root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
        body=box(null,false,0,0,0);pad(body,18,20);sc.addView(body);
        bar=box(root,true,CARD,0,0);pad(bar,8,8);
        setContentView(root);
    }
    protected void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b); b.putInt("tab",tab);}
    protected void onResume(){super.onResume();render();h.postDelayed(tick,1500);}
    protected void onPause(){h.removeCallbacks(tick);super.onPause();}
    void render(){
        state=stamp();mode=c.mode();
        body.removeAllViews();bar.removeAllViews();
        String[] titles={"Controls","Activity","Settings"};
        for(int i=0;i<3;i++){
            int n=i;button(bar,titles[i],tab==i?VIOLET:CARD,1,v->{tab=n;render();sc.scrollTo(0,0);});
        }
        label(body,"QUIETGRAM     /     02",12,VIOLET,0,0).setLetterSpacing(0.13f);
        label(body,tab==0?"Focus controls":tab==1?"Your week":"Settings",30,INK,0,6);
        if(tab==0) controls(); else if(tab==1) activity(); else settings();
    }
    void controls(){
        boolean enabled=Guard.connected, paused=c.paused();
        LinearLayout hero=box(body,false,enabled&&!paused?LIME:VIOLET,0,14);pad(hero,16,14);
        LinearLayout row=box(hero,true,0,0,0);
        LinearLayout a=box(row,false,0,2,0);
        String status=!enabled?"Set up access":paused?"Paused":"Active";
        label(a,status,23,BG,0,0);
        label(a,!enabled?"Accessibility is off":paused?(c.remaining()>0?((c.remaining()+59999)/60000)+" min left":"Until resumed"):names[mode]+(c.scheduled()?"  •  Scheduled":"  •  Manual"),14,BG,0,2);
        button(row,!enabled?"Set up":paused?"Resume":"Break",BG,1,v->{
            if(!enabled){tab=2;render();sc.scrollTo(0,0);}
            else if(paused){c.pause(0);render();}
            else new AlertDialog.Builder(this).setTitle("Pause both apps").setItems(new String[]{"5 minutes","15 minutes","30 minutes","Until I resume"},(x,n)->{c.pause(new int[]{5,15,30,-1}[n]);render();}).show();
        });
        LinearLayout tabs=box(body,true,CARD,0,14);pad(tabs,4,4);
        for(int i=0;i<3;i++){
            int n=i;
            button(tabs,names[n],n==mode?SOFT:CARD,1,v->{
                if(c.scheduled()){Toast.makeText(this,"Turn off the Study schedule in Settings to switch.",Toast.LENGTH_LONG).show();return;}
                c.p.edit().putInt("mode",n).apply();render();
            }).setTextColor(n==mode?LIME:MUTED);
        }
        label(body,"Switch on what you want to block in "+names[mode]+".",14,MUTED,0,12);
        LinearLayout ig=card("Instagram",VIOLET);
        rule(ig,REEL,"Reels","Includes Reels opened from chats");
        rule(ig,HOME,"Home feed","Cover posts below the Stories row");
        rule(ig,EXPLORE,"Explore","Cover the discovery grid");
        rule(ig,STORY,"Stories",null);
        rule(ig,INSTANT,"Instants","Inside Instagram only");
        LinearLayout yt=card("YouTube",0xffffaca6);
        rule(yt,SHORTS,"Shorts","Exit the Shorts player on detection");
        label(yt,"Regular videos, search and subscriptions stay available.",14,MUTED,0,8);
        label(body,"Each mode remembers its own switches. Messages and calls stay available.",14,MUTED,0,16);
    }
    void activity(){
        LocalDate today=LocalDate.now();
        int ig=0,yt=0,max=1;
        int[] days=new int[7];
        for(int i=0;i<7;i++){
            LocalDate date=today.minusDays(6-i);
            int a=c.count(date,false),b=c.count(date,true);ig+=a;yt+=b;days[i]=a+b;max=Math.max(max,days[i]);
        }
        LinearLayout hero=box(body,false,LIME,0,14);pad(hero,18,16);
        label(hero,"Blocks today",16,BG,0,0);label(hero,""+days[6],42,BG,0,0);
        label(hero,(ig+yt)+" in the last 7 days",15,BG,0,0);
        LinearLayout graph=card("Daily blocks",INK);
        LinearLayout bars=box(graph,true,0,0,12);bars.setGravity(Gravity.BOTTOM);
        for(int i=0;i<7;i++){
            LinearLayout col=box(bars,false,0,1,0);col.setGravity(Gravity.CENTER_HORIZONTAL);
            label(col,""+days[i],12,INK,0,0).setGravity(Gravity.CENTER);
            View v=new View(this);bg(v,days[i]==0?SOFT:i==6?LIME:VIOLET,8);
            col.addView(v,d(17),d(4+110*days[i]/max));
            label(col,today.minusDays(6-i).format(DateTimeFormatter.ofPattern("EEE",java.util.Locale.ENGLISH)),12,MUTED,0,7).setGravity(Gravity.CENTER);
        }
        label(graph,"Instagram    "+ig+"       YouTube    "+yt,15,INK,0,20);
        label(body,"Counts feed covers and Back actions. Rapid repeats are grouped. Counts are approximate and stored locally.",14,MUTED,0,18);
        LinearLayout actions=box(body,true,0,0,16);
        button(actions,"Clear activity",CARD,1,v->new AlertDialog.Builder(this).setMessage("Delete all daily counts?").setPositiveButton("Delete",(x,n)->{
            SharedPreferences.Editor edit=c.p.edit();
            for(String key:c.p.getAll().keySet()) if(key.matches("(ig|yt)[0-9-]+"))edit.remove(key);
            edit.apply();render();
        }).setNegativeButton("Cancel",null).show());
    }
    String time(int n){return String.format(java.util.Locale.ROOT,"%02d:%02d",n/60,n%60);}
    void pick(boolean start){
        int t=start?c.start():c.end();
        new TimePickerDialog(this,(v,hour,min)->{
            int value=hour*60+min;
            if(value==(start?c.end():c.start())){Toast.makeText(this,"Choose different start and end times",Toast.LENGTH_SHORT).show();return;}
            c.p.edit().putInt(start?"start":"end",value).apply();render();
        },t/60,t%60,true).show();
    }
    void settings(){
        LinearLayout service=card("Accessibility",LIME);
        label(service,"QuietGram can inspect screen structure, cover feeds and go back in Instagram and YouTube. No internet permission. Disable the service to revoke access.",14,MUTED,0,8);
        button(box(service,true,0,0,12),"Open Android settings",SOFT,1,v->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        LinearLayout schedule=card("Daily schedule",VIOLET);
        toggle(schedule,"Use Study mode","Return to your manual mode afterwards",c.p.getBoolean("schedule",false),b->{c.p.edit().putBoolean("schedule",b).apply();render();});
        LinearLayout times=box(schedule,true,0,0,12);
        button(times,"From "+time(c.start()),SOFT,1,v->pick(true));
        button(times,"To "+time(c.end()),SOFT,1,v->pick(false));
        label(schedule,c.start()>c.end()?"Ends the following day.":"Uses your phone’s local time.",13,MUTED,0,8);
        LinearLayout cover=card("Instagram cover",VIOLET);
        label(cover,"Adjust where the cover starts if it overlaps Stories or leaves posts visible.",14,MUTED,0,8);
        int edge=c.p.getInt("edge",0);
        button(box(cover,true,0,0,10),edge==0?"Automatic":edge+" dp from the top",SOFT,1,v->{
            int[] values={0,120,140,160,180,200,220,240,260};
            String[] options=new String[values.length];
            for(int i=0;i<values.length;i++)options[i]=i==0?"Automatic":values[i]+" dp";
            new AlertDialog.Builder(this).setTitle("Cover position").setItems(options,(x,n)->{c.p.edit().putInt("edge",values[n]).apply();render();}).show();
        });
        label(body,"QuietGram 0.2   •   Screen detection may change with app updates.",13,MUTED,0,18);
    }
}

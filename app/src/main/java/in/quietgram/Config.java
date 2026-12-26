package in.quietgram;
import android.content.SharedPreferences;
import java.time.*;
import static in.quietgram.Rules.*;

final class Config {
    final SharedPreferences p;
    Config(SharedPreferences prefs){p=prefs;}
    int start(){return p.getInt("start",540);}
    int end(){return p.getInt("end",1020);}
    boolean scheduled(){
        return p.getBoolean("schedule",false) && within(LocalTime.now().toSecondOfDay()/60,start(),end());
    }
    int mode(){return scheduled()?1:p.getInt("mode",0);}
    boolean on(Page page,int mode){return p.getBoolean(mode+"."+page,defaultOn(page,mode));}
    long remaining(){return Math.max(0,p.getLong("until",0)-System.currentTimeMillis());}
    boolean paused(){return p.getBoolean("paused",false)||remaining()>0;}
    void pause(int minutes){
        p.edit().putBoolean("paused",minutes<0).putLong("until",minutes>0?System.currentTimeMillis()+60000L*minutes:0).apply();
    }
    int count(LocalDate day,boolean yt){return p.getInt((yt?"yt":"ig")+day,0);}
    void record(boolean yt){
        LocalDate day=LocalDate.now();
        SharedPreferences.Editor edit=p.edit();
        for(String key:p.getAll().keySet()){
            if(key.matches("(yt|ig)[0-9]{4}-[0-9]{2}-[0-9]{2}") && key.substring(2).compareTo(day.minusDays(6).toString())<0) edit.remove(key);
        }
        edit.putInt((yt?"yt":"ig")+day,count(day,yt)+1).apply();
    }
}

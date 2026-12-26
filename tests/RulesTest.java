package in.quietgram;
import static in.quietgram.Rules.*;
import static in.quietgram.Rules.Action.*;
import static in.quietgram.Rules.Page.*;
public class RulesTest {
    static int count;
    static void expect(Object actual,Object expected){
        count++;
        if(actual!=expected) throw new AssertionError(count+" got "+actual+" expected "+expected);
    }
    public static void main(String[] args){
        Rules r=new Rules();
        for(int m=0;m<3;m++){
            for(Page p:new Page[]{CHAT,CALL,UNKNOWN}) expect(r.decide(p,m),ALLOW);
            for(Page p:new Page[]{HOME,EXPLORE}) expect(r.decide(p,m),COVER);
            for(Page p:new Page[]{STORY,INSTANT}) expect(r.decide(p,m),m==2?BACK:ALLOW);
            expect(r.decide(REEL,m),BACK);
            expect(r.decide(CHAT,m),ALLOW);
            expect(r.decide(REEL,m),BACK);
            expect(r.decide(REEL,m),BACK);
        }
        Scan s=new Scan();
        s.add("feed_tab",false); expect(s.page(),UNKNOWN);
        s.add("feed_tab",true); expect(s.page(),HOME);
        s.add("direct_thread_root",false); expect(s.page(),CHAT);
        s.add("clips_viewer_container",false); expect(s.page(),REEL);
        s.add("reel_viewer_container",false); expect(s.page(),STORY);
        s.add("video_call_controls",false); expect(s.page(),CALL);
        for(int m=0;m<3;m++)expect(r.decide(SHORTS,m),BACK);
        for(Page p:Page.values()) expect(r.decide(p,false),ALLOW);
        Scan yt=new Scan();yt.youtube=true;
        yt.add("clips_viewer_container",true);expect(yt.page(),UNKNOWN);
        yt.add("shorts_container",false);expect(yt.page(),UNKNOWN);
        yt.add("reel_progress_bar",false);expect(yt.page(),SHORTS);
        yt.add("watch_metadata",false);expect(yt.page(),UNKNOWN);
        Scan player=new Scan();player.youtube=true;
        player.add("reel_watch_fragment_root",false);expect(player.page(),SHORTS);
        Scan ig=new Scan();ig.add("reel_watch_fragment_root",true);expect(ig.page(),UNKNOWN);
        ig.add("search_tab",true);expect(ig.page(),EXPLORE);
        ig.add("row_search_user",false);expect(ig.page(),UNKNOWN);
        for(int i=0;i<1440;i++){
            expect(within(i,540,1020),i>=540 && i<1020);
            expect(within(i,1320,120),i>=1320 || i<120);
            expect(within(i,300,300),false);
        }
        System.out.println(count+" checks passed");
    }
}

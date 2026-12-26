package in.quietgram;

final class Rules {
    enum Page { UNKNOWN, CALL, CHAT, INSTANT, STORY, REEL, HOME, EXPLORE, SHORTS }
    enum Action { ALLOW, BACK, COVER }
    static final String[] names={"Social","Study","Exam"};
    static boolean within(int now,int start,int end){
        return start<end ? now>=start && now<end : start>end && (now>=start || now<end);
    }
    static boolean defaultOn(Page p,int mode){
        return p==Page.SHORTS || p==Page.HOME || p==Page.EXPLORE || p==Page.REEL ||
            (mode==2 && (p==Page.STORY || p==Page.INSTANT));
    }
    Action decide(Page page,int mode){return decide(page,defaultOn(page,mode));}
    Action decide(Page page,boolean on){
        if(!on) return Action.ALLOW;
        switch(page){
            case HOME: case EXPLORE: return Action.COVER;
            case INSTANT: case STORY: return Action.BACK;
            case SHORTS: case REEL: return Action.BACK;
            default: return Action.ALLOW;
        }
    }
    static class Scan {
        boolean youtube,shortPlayer,progress,shortContainer,regular,searching;
        boolean chat,instant,story,reel,home,explore,call,profile;
        void add(String id,boolean selected){
            if(youtube){
                if(id.equals("reel_watch_fragment_root") || id.equals("reel_watch_fragment") || id.equals("shorts_player_root")) shortPlayer=true;
                if(id.equals("reel_progress_bar") || id.equals("reel_player_page_container")) progress=true;
                if(id.equals("shorts_container") || id.equals("reel_recycler")) shortContainer=true;
                if(id.equals("watch_player") || id.equals("watch_metadata")) regular=true;
                return;
            }
            if(id.startsWith("search_result") || id.startsWith("row_search_user")) searching=true;
            if(id.startsWith("video_call_") || id.startsWith("rtc_call_") || id.startsWith("audio_call_")) call=true;
            if(id.startsWith("direct_thread_") || id.startsWith("direct_inbox_") || id.equals("row_thread_composer") || id.equals("direct_text_editor")) chat=true;
            if(id.startsWith("instants_viewer") || id.startsWith("instant_camera") || id.startsWith("moonshot_viewer") || id.startsWith("instants_camera")) instant=true;
            if(id.startsWith("reel_viewer_") || id.startsWith("story_viewer_") || id.equals("reel_viewer")) story=true;
            if(id.startsWith("clips_viewer_") || id.equals("clips_viewer") || id.equals("clips_video_container") || (selected && (id.equals("clips_tab") || id.equals("reels_tab")))) reel=true;
            if(selected && id.equals("feed_tab")) home=true;
            if(selected && (id.equals("search_tab") || id.equals("explore_tab"))) explore=true;
            if(id.startsWith("row_profile_header") || id.equals("profile_header")) profile=true;
        }
        Page page(){
            if(youtube) return !regular && (shortPlayer || (shortContainer && progress)) ? Page.SHORTS : Page.UNKNOWN;
            if(call) return Page.CALL;
            if(instant) return Page.INSTANT;
            if(story) return Page.STORY;
            if(reel) return Page.REEL;
            if(chat) return Page.CHAT;
            if(profile || searching) return Page.UNKNOWN;
            if(home) return Page.HOME;
            if(explore) return Page.EXPLORE;
            return Page.UNKNOWN;
        }
    }
}

package in.quietgram;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.*;
import android.view.*;
import android.graphics.*;
import android.os.*;
import android.widget.TextView;
import android.content.*;
import static in.quietgram.Rules.*;

public class Guard extends AccessibilityService {
    static volatile boolean connected;
    private final Rules rules=new Rules();
    private final Handler h=new Handler(Looper.getMainLooper());
    private Config config;
    private String eventApp="";
    private long lastScan=-500, counted=-5000;
    private Page covered;
    private final Runnable resume=this::check;
    private WindowManager wm;
    private TextView curtain;
    private int top,bottom,left,width,visited;
    private long lastBack=-5000;

    private final Runnable update=this::check;
    protected void onServiceConnected(){
        config=new Config(getSharedPreferences("settings",0));
        wm=getSystemService(WindowManager.class);
        connected=true;
    }
    public void onAccessibilityEvent(AccessibilityEvent e){
        String app=String.valueOf(e.getPackageName());
        if(!app.equals("com.instagram.android") && !app.equals("com.google.android.youtube")) return;
        eventApp=app;
        h.removeCallbacks(update);
        h.postDelayed(update,Math.max(0,75-(SystemClock.uptimeMillis()-lastScan)));
    }
    int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    private void inspect(AccessibilityNodeInfo node,Scan scan,int depth){
        if(++visited>600 || depth>45) return;
        String id=node.getViewIdResourceName();
        if(id!=null && node.isVisibleToUser()){
            id=id.substring(id.lastIndexOf('/')+1);
            scan.add(id,node.isSelected());

            Rect b=new Rect(); node.getBoundsInScreen(b);
            if(id.equals("reel_tray") || id.equals("reel_tray_container") || id.equals("stories_tray"))
                top=Math.max(top,b.bottom);
            if((id.equals("feed_tab") || id.equals("tab_bar") || id.equals("search_tab")) && b.top>top)
                bottom=Math.min(bottom,b.top);
        }
        for(int i=0;i<node.getChildCount() && visited<600;i++){
            AccessibilityNodeInfo child=node.getChild(i);
            if(child!=null){inspect(child,scan,depth+1); child.recycle();}
        }
    }
    private void check(){

        lastScan=SystemClock.uptimeMillis();
        h.removeCallbacks(resume);
        if(config==null || config.paused()){
            clear();
            if(config!=null && config.remaining()>0) h.postDelayed(resume,config.remaining()+100);
            return;
        }
        AccessibilityNodeInfo root=getRootInActiveWindow();
        if(root==null){clear();return;}
        Rect r=new Rect();
        Scan scan=new Scan();
        try {
            if(eventApp.isEmpty() || !eventApp.equals(String.valueOf(root.getPackageName()))){clear();return;}
            scan.youtube=eventApp.equals("com.google.android.youtube");
            root.getBoundsInScreen(r); left=r.left; width=r.width();
            top=r.top; bottom=r.bottom-dp(75); visited=0;
            inspect(root,scan,0);
        } finally {root.recycle();}
        int mode=config.mode();
        Page page=scan.page();
        long now=SystemClock.uptimeMillis();
        Action action=rules.decide(page,config.on(page,mode));
        if(action==Action.COVER){
            if(page==Page.HOME && !config.on(Page.STORY,mode)){
                int edge=config.p.getInt("edge",0);
                if(edge>0) top=r.top+dp(edge);
                else if(top==r.top) top=r.top+dp(182);
            }
            else top=r.top+dp(85);
            if(bottom>top && width>0){
                cover(page);
                if(covered!=page && now-counted>1300){config.record(false); counted=now;}
                covered=page;
                h.postDelayed(update,300);
                return;
            }
        }
        hide();
        if(action==Action.BACK && now-lastBack>900){
            lastBack=now;
            if(performGlobalAction(GLOBAL_ACTION_BACK) && now-counted>1300){
                config.record(scan.youtube); counted=now;
            }
        }
    }
    private void cover(Page page){
        WindowManager.LayoutParams p=new WindowManager.LayoutParams(width,bottom-top,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.OPAQUE);
        p.gravity=Gravity.TOP|Gravity.LEFT; p.y=top; p.x=left;
        if(curtain==null){
            TextView v=new TextView(this);
            v.setGravity(Gravity.CENTER); v.setTextColor(0xffbdf3d2); v.setTextSize(19);
            v.setBackgroundColor(0xff14161f);
            v.setPadding(dp(18),0,dp(18),0);
            v.setTextColor(0xffd6f88d); v.setTextSize(17);
            v.setClickable(true);
            wm.addView(v,p); curtain=v;
        } else {
            WindowManager.LayoutParams old=(WindowManager.LayoutParams)curtain.getLayoutParams();
            if(old.y!=top || old.height!=p.height || old.width!=width || old.x!=left) wm.updateViewLayout(curtain,p);
        }
        if(curtain.getTag()!=page){
            curtain.setTag(page);
            curtain.setText(page==Page.HOME?"QuietGram  •  Home hidden\n\nUse the tabs below to open messages.":"QuietGram  •  Explore hidden\n\nSearch for a friend above.");
        }
    }
    private void hide(){covered=null;if(curtain!=null){wm.removeViewImmediate(curtain); curtain=null;}}
    private void clear(){h.removeCallbacks(update); hide();}
    public void onInterrupt(){clear();}
    public void onDestroy(){connected=false;h.removeCallbacksAndMessages(null);clear();super.onDestroy();}
}

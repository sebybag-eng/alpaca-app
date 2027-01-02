package com.example.alpacahelper;

import android.app.Activity;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.content.Intent;
import android.provider.Settings;
import android.content.SharedPreferences;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.io.InputStream;

public class MainActivity extends Activity {
    LinearLayout root; CountDownTimer timer; TextView timerText; Button timerButton;
    SharedPreferences prefs;
    int marked = 0;
    @Override public void onCreate(Bundle b) {
        super.onCreate(b); prefs=getSharedPreferences("tap", MODE_PRIVATE); showHome();
    }
    TextView text(String s,int size){ TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setPadding(12,10,12,10); return t; }
    Button btn(String s, Runnable r){ Button b=new Button(this); b.setText(s); b.setOnClickListener(v->r.run()); return b; }
    void base(String title){ root=new LinearLayout(this); root.setOrientation(1); root.setPadding(16,18,16,16); ScrollView sc=new ScrollView(this); sc.addView(root); setContentView(sc); root.addView(text(title,24)); }
    void showHome(){ base("Alpaca Helper"); root.addView(text("One app • Timer • Tile tracker • Power-up guide • Auto clicker • Library check",14));
        root.addView(btn("45-second timer",()->showTimer()));
        root.addView(btn("16-tile tracker",()->showTiles()));
        root.addView(btn("Power-up guide",()->showPowers()));
        root.addView(btn("Auto Clicker settings",()->showClicker()));
        root.addView(btn("Check native library file",()->showLibrary()));
        root.addView(btn("WebSocket Connect",()->startActivity(new Intent(this, WebSocketActivity.class))));
        root.addView(text("Note: This app does not modify WePlay, bypass protections, or guarantee game results.",13));
    }
    void back(){ root.addView(btn("← Home",()->showHome())); }
    void showTimer(){ base("45-second timer"); timerText=text("45",40); timerText.setGravity(Gravity.CENTER); root.addView(timerText);
        timerButton=btn("Start",()->{ if(timer!=null) timer.cancel(); timerButton.setEnabled(false); timer=new CountDownTimer(45000,1000){ public void onTick(long ms){timerText.setText(String.valueOf((ms+999)/1000));} public void onFinish(){timerText.setText("Time up!");timerButton.setEnabled(true);timerButton.setText("Start again");}}.start(); }); root.addView(timerButton);
        root.addView(btn("Reset",()->{if(timer!=null)timer.cancel();timerText.setText("45");timerButton.setEnabled(true);timerButton.setText("Start");})); back(); }
    void showTiles(){ base("16-tile tracker"); root.addView(text("Tap a tile to cycle: Unchecked → Seen → Done.",14));
        for(int row=0;row<4;row++){ LinearLayout line=new LinearLayout(this); for(int col=0;col<4;col++){ final int n=row*4+col; Button b=new Button(this); b.setText("Tile "+(n+1)+"\nUnchecked"); b.setTextSize(10); b.setOnClickListener(v->{int state=(int)b.getTag()==0?1:((int)b.getTag()==1?2:0);b.setTag(state);b.setText("Tile "+(n+1)+"\n"+(state==0?"Unchecked":state==1?"Seen":"Done"));}); b.setTag(0); line.addView(b,new LinearLayout.LayoutParams(0,-2,1));} root.addView(line); } back(); }
    void showPowers(){ base("Power-up guide"); String[][] data={{"Uplift","Use when the game offers a way to raise or move an item."},{"Hammer","Use only after checking which tile or item will be affected."},{"Undo","Use to reverse your most recent move when available."},{"Finger","Use for a targeted selection when the game asks for one."},{"Shuffle","Use when the current arrangement is difficult to work with."}}; for(String[] p:data){root.addView(text(p[0]+"\n"+p[1],16));} back(); }
    void showClicker(){ base("Auto Clicker"); root.addView(text("This feature requires you to enable the app's Accessibility Service yourself. Use only where automation is permitted. It taps a fixed point you choose; it does not solve or hack a game.",14));
        EditText x=new EditText(this); x.setHint("X coordinate (e.g. 500)"); x.setInputType(2); root.addView(x);
        EditText y=new EditText(this); y.setHint("Y coordinate (e.g. 900)"); y.setInputType(2); root.addView(y);
        EditText interval=new EditText(this); interval.setHint("Interval in milliseconds (minimum 500)"); interval.setInputType(2); root.addView(interval);
        root.addView(btn("Open Accessibility Settings",()->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))));
        root.addView(btn("Start tapping",()->{try{int px=Integer.parseInt(x.getText().toString()),py=Integer.parseInt(y.getText().toString()),ms=Math.max(500,Integer.parseInt(interval.getText().toString()));prefs.edit().putInt("x",px).putInt("y",py).putInt("interval",ms).putBoolean("running",true).apply(); Toast.makeText(this,"Tap service set to run. Enable Alpaca Helper in Accessibility Settings.",Toast.LENGTH_LONG).show();}catch(Exception e){Toast.makeText(this,"Enter valid X, Y and interval values.",Toast.LENGTH_SHORT).show();}}));
        root.addView(btn("Stop tapping",()->{prefs.edit().putBoolean("running",false).apply();Toast.makeText(this,"Tap automation stopped.",Toast.LENGTH_SHORT).show();})); back(); }
    void showLibrary(){ base("Native library check"); root.addView(text("This safe check only looks for the file. It does not execute unknown native code.",14));
        root.addView(btn("Choose .so file",()->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("*/*");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,7);}));
        root.addView(text("Select libalpacabot.so from your device to confirm that it is accessible. This does not prove that it is compatible or safe.",14)); back(); }
    @Override protected void onActivityResult(int req,int res,Intent data){super.onActivityResult(req,res,data);if(req==7&&res==RESULT_OK&&data!=null){Toast.makeText(this,"File selected: "+data.getData().getLastPathSegment(),Toast.LENGTH_LONG).show();}}
}

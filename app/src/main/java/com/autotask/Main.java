package com.autotask;
import android.app.*;import android.os.*;import android.content.*;import android.provider.Settings;import android.widget.*;import java.time.*;
public class Main extends Activity {
 SharedPreferences p; TextView status; Handler h=new Handler(Looper.getMainLooper());
 static String day(){return LocalDate.now(ZoneId.of("Asia/Kolkata")).toString();}
 static void reset(SharedPreferences p){if(!day().equals(p.getString("day","")))p.edit().putString("day",day()).putInt("count",0).putBoolean("armed",false).putBoolean("execute",false).putBoolean("ready",false).remove("ledger").putString("state","Start monitoring while flat").apply();}
 void show(){reset(p);status.setText("Completed trades: "+p.getInt("count",0)+" / 3\nNotification access: "+(Monitor.connected?"Connected":"Disconnected")+"\n"+p.getString("state","Not started"));}
 void button(LinearLayout l,String s,Runnable r){Button b=new Button(this);b.setText(s);l.addView(b);b.setOnClickListener(v->r.run());}
 public void onCreate(Bundle b){super.onCreate(b);p=getSharedPreferences("task",0);reset(p);LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(32,48,32,32);setContentView(l);TextView t=new TextView(this);t.setText("AUTO TASK V4 • Observation");t.setTextSize(24);l.addView(t);status=new TextView(this);l.addView(status);
 button(l,"Notification access",()->startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)));
 button(l,"Start monitoring",()->{if(!Monitor.connected){Toast.makeText(this,"Enable notification access first",Toast.LENGTH_LONG).show();return;}new AlertDialog.Builder(this).setMessage("Start while flat with no earlier untracked trades. Automatic locking is disabled in this validation build.").setNegativeButton("Cancel",null).setPositiveButton("Start",(d,w)->{p.edit().putBoolean("armed",true).putBoolean("ready",false).putBoolean("execute",false).putString("state","Monitoring notifications").apply();show();}).show();});
 button(l,"Stop monitoring",()->{p.edit().putBoolean("armed",false).putBoolean("ready",false).putBoolean("execute",false).putString("state","Stopped").apply();show();});
 button(l,"Open Groww",()->{Intent i=getPackageManager().getLaunchIntentForPackage("com.nextbillion.groww");if(i!=null)startActivity(i);});h.post(refresh);}
 Runnable refresh=new Runnable(){public void run(){show();h.postDelayed(this,1000);}};protected void onDestroy(){h.removeCallbacks(refresh);super.onDestroy();}
}
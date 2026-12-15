package com.autotask;
import android.app.*;import android.os.*;import android.content.*;import android.provider.Settings;import android.widget.*;import java.time.*;
public class Main extends Activity {
 SharedPreferences p; TextView status; Handler h=new Handler(Looper.getMainLooper());
 static String day(){return LocalDate.now(ZoneId.of("Asia/Kolkata")).toString();}
 static void reset(SharedPreferences p){if(!day().equals(p.getString("day","")))p.edit().putString("day",day()).putBoolean("armed",false).putBoolean("execute",false).putBoolean("ready",false).putBoolean("chargeExceeded",false).remove("charges").remove("chargeTime").remove("ledger").putString("state","Start charges monitoring").apply();}
 void show(){reset(p);status.setText("Blocked charges: Rs "+p.getString("charges","Unknown")+" / 195\nAccessibility: "+(Agent.connected?"Connected":"Disconnected")+"\n"+p.getString("state","Not started"));}
 void button(LinearLayout l,String s,Runnable r){Button b=new Button(this);b.setText(s);l.addView(b);b.setOnClickListener(v->r.run());}
 public void onCreate(Bundle b){super.onCreate(b);p=getSharedPreferences("task",0);reset(p);LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(32,48,32,32);setContentView(l);TextView t=new TextView(this);t.setText("SJH2130 V6 • Charges");t.setTextSize(24);l.addView(t);status=new TextView(this);l.addView(status);
 button(l,"Accessibility access",()->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
 button(l,"Start monitoring",()->{if(!Agent.connected){Toast.makeText(this,"Enable accessibility first",Toast.LENGTH_LONG).show();return;}p.edit().putBoolean("armed",true).putBoolean("execute",false).putBoolean("ready",false).putString("state","Open Groww Today's activity to read charges").apply();show();});
 button(l,"Stop",()->{p.edit().putBoolean("armed",false).putBoolean("execute",false).putBoolean("ready",false).putString("state","Stopped").apply();show();});
 button(l,"Confirm flat and test lock",()->{if(!Agent.connected||!p.getBoolean("chargeExceeded",false)||System.currentTimeMillis()-p.getLong("chargeTime",0)>120000){Toast.makeText(this,"Fresh charges above Rs 195 required",Toast.LENGTH_LONG).show();return;}new AlertDialog.Builder(this).setMessage("Confirm all F&O and commodity positions closed and pending orders cancelled. Lock cannot be reversed today. Navigate to Groww lock screen within 60 seconds.").setNegativeButton("Cancel",null).setPositiveButton("Confirm",(d,w)->{p.edit().putBoolean("armed",false).putBoolean("flatConfirmed",true).putBoolean("swiped",false).putBoolean("execute",true).putLong("deadline",System.currentTimeMillis()+60000).putString("state","Awaiting lock screen").apply();openGroww();}).show();});
 button(l,"Open Groww",()->openGroww());h.post(refresh);}
 void openGroww(){Intent i=getPackageManager().getLaunchIntentForPackage("com.nextbillion.groww");if(i!=null)startActivity(i);}
 Runnable refresh=new Runnable(){public void run(){show();h.postDelayed(this,1000);}};protected void onDestroy(){h.removeCallbacks(refresh);super.onDestroy();}
}
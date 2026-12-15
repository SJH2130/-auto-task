package com.autotask;
import android.service.notification.*;
import android.app.Notification;
import android.content.*;
import android.os.Bundle;
import org.json.*;
public class Monitor extends NotificationListenerService {
 static boolean connected=false;
 public void onListenerConnected(){connected=true;}
 public void onListenerDisconnected(){connected=false;getSharedPreferences("task",0).edit().putBoolean("armed",false).putBoolean("ready",false).putBoolean("execute",false).putString("state","Notification access interrupted").apply();}
 public void onNotificationPosted(StatusBarNotification n){
 if(!"com.nextbillion.groww".equals(n.getPackageName()))return;
 SharedPreferences p=getSharedPreferences("task",0);Main.reset(p);
 if(!p.getBoolean("armed",false))return;
 try{
 Bundle b=n.getNotification().extras;
 String body=String.valueOf(b.getCharSequence(Notification.EXTRA_BIG_TEXT,b.getCharSequence(Notification.EXTRA_TEXT,"")));
 GrowwExecutionParser.Fill f=GrowwExecutionParser.parse(n.getPackageName(),body);
 if(f==null)return;
 JSONArray a=new JSONArray(p.getString("ledger","[]"));SellCounter c=new SellCounter();
 String id=n.getKey()+":"+n.getPostTime();
 for(int i=0;i<a.length();i++){JSONArray x=a.getJSONArray(i);if(id.equals(x.getString(0)))return;c.execution(x.getString(0),x.getString(1),x.getString(2),x.getLong(3));}
 c.execution(id,f.exchange+":"+f.instrument,f.side,f.quantity);
 a.put(new JSONArray().put(id).put(f.exchange+":"+f.instrument).put(f.side).put(f.quantity));
 p.edit().putString("ledger",a.toString()).putInt("count",c.completed()).putBoolean("ready",false).putString("state",c.uncertain()?"Uncertain notification history":c.eligible()?"Three trades observed; broker verification required":"Monitoring in observation mode").apply();
 }catch(Exception e){p.edit().putBoolean("armed",false).putBoolean("ready",false).putString("state","Notification processing failed").apply();}
 }
}
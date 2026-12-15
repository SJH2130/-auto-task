package com.autotask;
import android.accessibilityservice.*;import android.view.accessibility.*;import android.os.*;import android.content.*;import android.graphics.*;import java.util.*;
public class Agent extends AccessibilityService {
 static boolean connected=false;
 Handler h=new Handler(Looper.getMainLooper());
 final Runnable tick=new Runnable(){public void run(){check();h.postDelayed(this,500);}};
 public void onServiceConnected(){connected=true;h.post(tick);}
 public void onDestroy(){connected=false;h.removeCallbacks(tick);super.onDestroy();}
 public void onInterrupt(){getSharedPreferences("task",0).edit().putBoolean("execute",false).apply();}
 public void onAccessibilityEvent(AccessibilityEvent e){}
 void stop(SharedPreferences p,String s){p.edit().putBoolean("execute",false).putBoolean("ready",false).putString("state",s).apply();}
 void collect(AccessibilityNodeInfo a,Set<String> labels){if(a==null)return;if(a.isVisibleToUser()){if(a.getText()!=null)labels.add(a.getText().toString());if(a.getContentDescription()!=null)labels.add(a.getContentDescription().toString());}for(int i=0;i<a.getChildCount();i++)collect(a.getChild(i),labels);}
 void observeCharges(SharedPreferences p){
 if(!p.getBoolean("armed",false))return;
 AccessibilityNodeInfo root=getRootInActiveWindow();
 if(root==null||!"com.nextbillion.groww".contentEquals(root.getPackageName()))return;
 Set<String> labels=new HashSet<>();collect(root,labels);
 if(!labels.contains("Today's activity")&&!labels.contains("Today’s activity"))return;
 List<AccessibilityNodeInfo> nodes=root.findAccessibilityNodeInfosByText("Blocked for charges");
 if(nodes.size()!=1)return;
 AccessibilityNodeInfo label=nodes.get(0);
 if(!label.isVisibleToUser()||!"Blocked for charges".contentEquals(label.getText()==null?"":label.getText()))return;
 AccessibilityNodeInfo parent=label.getParent();if(parent==null)return;
 Set<String> row=new HashSet<>();collect(parent,row);
 java.math.BigDecimal amount=null;
 for(String v:row){java.math.BigDecimal a=ChargeLimit.parse(v);if(a!=null){if(amount!=null)return;amount=a;}}
 if(amount==null)return;
 p.edit().putString("charges",amount.toPlainString()).putLong("chargeTime",System.currentTimeMillis()).putBoolean("chargeExceeded",ChargeLimit.exceeded(amount)).putString("state",ChargeLimit.exceeded(amount)?"Charges exceeded; verify positions before locking":"Charges within limit").apply();
 }
 void check(){
 SharedPreferences p=getSharedPreferences("task",0);Main.reset(p);
 if(!p.getBoolean("execute",false)){observeCharges(p);return;}
 if(System.currentTimeMillis()>p.getLong("deadline",0)){stop(p,"Lock not verified; check Groww");return;}
 android.app.KeyguardManager k=(android.app.KeyguardManager)getSystemService(KEYGUARD_SERVICE);if(k.isKeyguardLocked()){stop(p,"Phone locked; action stopped");return;}
 AccessibilityNodeInfo root=getRootInActiveWindow();if(root==null||!"com.nextbillion.groww".contentEquals(root.getPackageName()))return;
 Set<String> labels=new HashSet<>();collect(root,labels);
 LockScreen.State state=LockScreen.classify("com.nextbillion.groww",labels);
 if(state==LockScreen.State.LOCKED){stop(p,"Groww confirmed F&O locked until 11:59 PM");return;}
 if(state!=LockScreen.State.ACTIVATION||p.getBoolean("swiped",false))return;
 if(!p.getBoolean("flatConfirmed",false)){stop(p,"Positions and pending orders not verified");return;}
 List<AccessibilityNodeInfo> nodes=root.findAccessibilityNodeInfosByText("Slide to lock F&O");
 AccessibilityNodeInfo slider=null;
 for(AccessibilityNodeInfo n:nodes)if(n.isVisibleToUser()&&("Slide to lock F&O".contentEquals(n.getText()==null?"":n.getText())||"Slide to lock F&O".contentEquals(n.getContentDescription()==null?"":n.getContentDescription()))){if(slider!=null){stop(p,"Ambiguous slider");return;}slider=n;}
 if(slider==null)return;
 Rect b=new Rect();slider.getBoundsInScreen(b);Rect screen=new Rect();root.getBoundsInScreen(screen);
 if(b.width()<screen.width()*0.55||b.height()<24||b.height()>screen.height()*0.2||!screen.contains(b)){stop(p,"Slider bounds not verified");return;}
 Path path=new Path();path.moveTo(b.left+b.height()/2f,b.exactCenterY());path.lineTo(b.right-b.height()/2f,b.exactCenterY());
 p.edit().putBoolean("swiped",true).apply();
 if(!dispatchGesture(new GestureDescription.Builder().addStroke(new GestureDescription.StrokeDescription(path,0,650)).build(),new GestureResultCallback(){public void onCancelled(GestureDescription g){stop(p,"Swipe cancelled; verify manually");}},h))stop(p,"Swipe unavailable");
 }
}
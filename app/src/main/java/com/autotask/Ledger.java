package com.autotask;
import java.util.*;
public class Ledger {
 final Set<String> seen=new HashSet<>(); final Map<String,Long> positions=new HashMap<>(); int count;
 public boolean fill(String id,String side,String symbol,long qty){if(id.isEmpty()||symbol.isEmpty()||qty<=0||(!side.equals("BUY")&&!side.equals("SELL")))throw new IllegalArgumentException();if(seen.contains(id))return false;long old=positions.getOrDefault(symbol,0L),next=Math.addExact(old,side.equals("BUY")?qty:-qty);if(old!=0&&next!=0&&Long.signum(old)!=Long.signum(next))throw new IllegalArgumentException("Position reversal");seen.add(id);positions.put(symbol,next);if(old!=0&&next==0)count++;return true;}
 public boolean flat(){for(long q:positions.values())if(q!=0)return false;return true;}
}
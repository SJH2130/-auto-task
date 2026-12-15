package com.autotask;
import java.util.*;
public final class SellCounter {
 private final Map<String,Long> open = new HashMap<>();
 private final Set<String> seen = new HashSet<>();
 private int exits;
 private boolean uncertain;
 public void execution(String id,String instrument,String side,long quantity) {
  if(id==null||id.trim().isEmpty()||instrument==null||instrument.trim().isEmpty()||quantity<=0||(!"BUY".equals(side)&&!"SELL".equals(side))){uncertain=true;return;}
  if(!seen.add(id))return;
  long previous=open.getOrDefault(instrument,0L);
  if("BUY".equals(side)){try{open.put(instrument,Math.addExact(previous,quantity));}catch(ArithmeticException e){uncertain=true;}return;}
  if(previous<quantity){uncertain=true;return;}
  long remaining=previous-quantity;
  open.put(instrument,remaining);
  if(remaining==0)exits++;
 }
 public int completed(){return exits;}
 public boolean eligible(){return !uncertain&&exits>=3&&open.values().stream().allMatch(q->q==0);}
 public boolean uncertain(){return uncertain;}
}

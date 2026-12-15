package com.autotask;
public class SellCounterTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
 for(int i=0;i<100;i++){
 SellCounter c=new SellCounter();
 for(int j=0;j<3;j++){String id=i+"-"+j; c.execution(id+"b","NIFTY","BUY",100);c.execution(id+"s1","NIFTY","SELL",50);c.execution(id+"s1","NIFTY","SELL",50);check(c.completed()==j);c.execution(id+"s2","NIFTY","SELL",50);check(c.completed()==j+1);}
 check(c.eligible());c.execution("open","BANKNIFTY","BUY",1);check(!c.eligible());
 SellCounter d=new SellCounter();d.execution("short","NIFTY","SELL",1);check(d.uncertain()&&!d.eligible());
 }
 System.out.println("100 scenario iterations passed");
 }
}
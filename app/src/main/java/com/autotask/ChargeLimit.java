package com.autotask;
import java.math.BigDecimal;
public final class ChargeLimit {
 public static final BigDecimal LIMIT=new BigDecimal("185.00");
 public static BigDecimal parse(String value){
 if(value==null)return null;
 String s=value.trim().replace("₹","").replace(",","").trim();
 if(!s.matches("[0-9]+(\\.[0-9]{1,2})?"))return null;
 try{return new BigDecimal(s);}catch(NumberFormatException e){return null;}
 }
 public static boolean exceeded(BigDecimal value){return value!=null&&value.compareTo(LIMIT)>0;}
 private ChargeLimit(){}
}
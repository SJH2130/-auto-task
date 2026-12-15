package com.autotask;
import java.util.regex.*;
import java.util.Locale;
public final class GrowwExecutionParser {
 private static final Pattern EXEC = Pattern.compile("^((?:NIFTY|BANKNIFTY|FINNIFTY|MIDCPNIFTY|SENSEX|BANKEX)\\s+\\d{1,2}\\s+[A-Za-z]{3}\\s+\\d+(?:\\.\\d+)?\\s+(?:Put|Call))\\s*,\\s*(?:delivery|intraday)\\s+(buy|sell)\\s+order\\s+for\\s+(\\d+)\\s+qty\\s+at\\s+Rs\\s+(\\d+(?:\\.\\d+)?)\\s+has been executed on (NSE|BSE)\\.?$",Pattern.CASE_INSENSITIVE);
 public static final class Fill {
  public final String instrument,side,price,exchange;
  public final long quantity;
  Fill(String i,String s,long q,String p,String e){instrument=i;side=s;quantity=q;price=p;exchange=e;}
 }
 public static Fill parse(String packageName,String body){
  if(!"com.nextbillion.groww".equals(packageName)||body==null)return null;
  Matcher m=EXEC.matcher(body.trim().replaceAll("\\s+"," "));
  if(!m.matches())return null;
  try{long q=Long.parseLong(m.group(3));if(q<=0)return null;return new Fill(m.group(1).toUpperCase(Locale.ROOT),m.group(2).toUpperCase(Locale.ROOT),q,m.group(4),m.group(5).toUpperCase(Locale.ROOT));}catch(NumberFormatException e){return null;}
 }
}

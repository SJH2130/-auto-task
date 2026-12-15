package com.autotask;
import java.util.Set;
public final class LockScreen {
 public enum State { UNKNOWN, ACTIVATION, LOCKED }
 public static State classify(String pkg, Set<String> labels) {
  if (!"com.nextbillion.groww".equals(pkg) || labels == null) return State.UNKNOWN;
  if (labels.contains("F&O Trading is locked") && labels.contains("Trading is locked till 11:59 PM today")) return State.LOCKED;
  if (labels.contains("Lock F&O Trading") && labels.contains("Slide to lock F&O") && labels.contains("This action cannot be reversed.")) return State.ACTIVATION;
  return State.UNKNOWN;
 }
 private LockScreen(){}
}

package dev.rilith.swinginglanterns.api;

@FunctionalInterface
public interface SwingListener {
   SwingListener NONE = event -> {};

   void onSwing(SwingEvent var1);
}

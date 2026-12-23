package dev.rilith.swinginglanterns.api;

final class NoDelegateHooks implements DelegateHooks<Object, Object> {
   static final NoDelegateHooks INSTANCE = new NoDelegateHooks();

   private NoDelegateHooks() {
   }
}

package dev.rilith.swinginglanterns.api;

public interface DelegateHooks<B, R> {
   default void beforeImmediateDraw(B blockEntity) {
   }

   default void afterImmediateDraw(B blockEntity) {
   }

   default void afterExtract(B blockEntity, R renderState) {
   }

   static <B, R> DelegateHooks<B, R> none() {
      return NoDelegateHooks.INSTANCE;
   }
}

package dev.rilith.swinginglanterns.api;

public interface SwingingType<S> {
   String id();

   boolean claims(S var1);

   SwingBody body(S var1);

   default boolean enabled() {
      return true;
   }

   default DelegateHooks<?, ?> hooks() {
      return DelegateHooks.none();
   }

   default SwingListener listener() {
      return SwingListener.NONE;
   }

   default int serverSwingEventType() {
      return -1;
   }

   default S previewState() {
      return null;
   }
}

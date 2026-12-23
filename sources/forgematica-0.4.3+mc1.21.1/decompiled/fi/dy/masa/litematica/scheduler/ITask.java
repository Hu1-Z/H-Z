package fi.dy.masa.litematica.scheduler;

public interface ITask {
   String getDisplayName();

   void init();

   boolean canExecute();

   boolean execute();

   boolean shouldRemove();

   void stop();

   TaskTimer getTimer();

   void createTimer(int var1);
}

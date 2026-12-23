package net.geforcemods.securitycraft.api;

public interface IEMPAffected {
   default void shutDown() {
      this.setShutDown(true);
   }

   default void reactivate() {
      this.setShutDown(false);
   }

   boolean isShutDown();

   void setShutDown(boolean var1);
}

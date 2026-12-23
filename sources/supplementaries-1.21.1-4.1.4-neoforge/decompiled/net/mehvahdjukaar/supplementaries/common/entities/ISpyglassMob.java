package net.mehvahdjukaar.supplementaries.common.entities;

public interface ISpyglassMob {
   default float getSpyglassMaxSeeDistance() {
      return 70.0F;
   }

   default double getStartUsingSpyglassDistance() {
      return 18.0;
   }

   boolean isUsingSpyglass();

   void setUsingSpyglass(boolean var1);
}

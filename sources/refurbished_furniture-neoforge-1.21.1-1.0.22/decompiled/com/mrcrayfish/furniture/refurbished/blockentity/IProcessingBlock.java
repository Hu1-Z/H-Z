package com.mrcrayfish.furniture.refurbished.blockentity;

public interface IProcessingBlock {
   default IProcessingBlock.EnergyMode getEnergyMode() {
      return IProcessingBlock.EnergyMode.ONLY_WHEN_PROCESSING;
   }

   int getEnergy();

   void addEnergy(int var1);

   boolean requiresEnergy();

   int retrieveEnergy(boolean var1);

   int updateAndGetTotalProcessingTime();

   int getTotalProcessingTime();

   int getProcessingTime();

   void setProcessingTime(int var1);

   void onCompleteProcess();

   boolean canProcess();

   default boolean processTick() {
      boolean processing = false;
      if (this.canProcess()) {
         if (this.requiresEnergy() && this.getEnergy() <= 0 && this.retrieveEnergy(true) > 0) {
            this.addEnergy(this.retrieveEnergy(false));
         }

         if (!this.requiresEnergy() || this.getEnergy() > 0) {
            processing = true;
            int totalProcessingTime = this.updateAndGetTotalProcessingTime();
            int processingTime = this.getProcessingTime();
            if (processingTime < totalProcessingTime) {
               this.setProcessingTime(processingTime + 1);
               if (this.requiresEnergy() && this.getEnergyMode() == IProcessingBlock.EnergyMode.ONLY_WHEN_PROCESSING) {
                  this.addEnergy(-1);
               }
            }

            if (processingTime >= totalProcessingTime) {
               this.onCompleteProcess();
               this.setProcessingTime(0);
            }
         }
      }

      if (this.requiresEnergy() && this.getEnergyMode() == IProcessingBlock.EnergyMode.ALWAYS_CONSUME && this.getEnergy() > 0) {
         this.addEnergy(-1);
      }

      if (!processing) {
         this.setProcessingTime(0);
      }

      return processing;
   }

   enum EnergyMode {
      ALWAYS_CONSUME,
      ONLY_WHEN_PROCESSING;
   }
}

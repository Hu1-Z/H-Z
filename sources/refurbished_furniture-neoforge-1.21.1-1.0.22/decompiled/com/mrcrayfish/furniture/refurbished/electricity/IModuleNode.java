package com.mrcrayfish.furniture.refurbished.electricity;

import com.mrcrayfish.furniture.refurbished.Config;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public interface IModuleNode extends IElectricityNode {
   AABB DEFAULT_NODE_BOX = new AABB(0.375, 0.375, 0.375, 0.625, 0.625, 0.625);

   @Override
   default boolean isSourceNode() {
      return false;
   }

   @Override
   default AABB getNodeInteractBox() {
      return DEFAULT_NODE_BOX;
   }

   default void updateNodePoweredState() {
      if ((Boolean)Config.SERVER.electricity.cheats.everythingIsPowered.get()) {
         if (!this.isNodePowered()) {
            this.setNodePowered(true);
         }
      } else {
         if (!this.isNodeReceivingPower()) {
            if (this.isNodePowered()) {
               this.setNodePowered(false);
            }
         } else if (!this.isNodePowered()) {
            this.setNodePowered(true);
         }
      }
   }

   @Override
   default void earlyNodeTick(Level level) {
      this.getPowerSources().clear();
   }

   default void moduleTick(Level level) {
      if (!level.isClientSide) {
         this.updateNodePoweredState();
         this.setNodeReceivingPower(false);
      }
   }
}

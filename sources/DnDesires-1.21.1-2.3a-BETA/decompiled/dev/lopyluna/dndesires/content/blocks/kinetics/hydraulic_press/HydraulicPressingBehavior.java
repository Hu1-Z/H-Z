package dev.lopyluna.dndesires.content.blocks.kinetics.hydraulic_press;

import com.simibubi.create.content.kinetics.press.PressingBehaviour;
import com.simibubi.create.content.kinetics.press.PressingBehaviour.PressingBehaviourSpecifics;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;

public class HydraulicPressingBehavior extends PressingBehaviour {
   HydraulicPressBE be;
   boolean nextTick;

   public <T extends HydraulicPressBE & PressingBehaviourSpecifics> HydraulicPressingBehavior(T be) {
      super(be);
      this.be = be;
   }

   public void read(CompoundTag compound, Provider registries, boolean clientPacket) {
      this.nextTick = compound.getBoolean("NextTick");
      super.read(compound, registries, clientPacket);
   }

   public void write(CompoundTag compound, Provider registries, boolean clientPacket) {
      compound.putBoolean("NextTick", this.nextTick);
      super.write(compound, registries, clientPacket);
   }

   public void tick() {
      if (this.nextTick) {
         this.be.processRecipe();
         this.nextTick = false;
      }

      super.tick();
      Level level = this.getWorld();
      if (!level.isClientSide && this.runningTicks == 120 && this.specifics.getKineticSpeed() != 0.0F) {
         this.nextTick = true;
      }
   }
}

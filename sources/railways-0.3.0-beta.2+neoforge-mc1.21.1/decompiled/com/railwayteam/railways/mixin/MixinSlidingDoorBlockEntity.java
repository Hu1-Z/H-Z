package com.railwayteam.railways.mixin;

import com.railwayteam.railways.content.extended_sliding_doors.SlidingDoorMode;
import com.simibubi.create.content.decoration.slidingDoor.SlidingDoorBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollOptionBehaviour;
import java.util.List;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SlidingDoorBlockEntity.class, remap = false)
public class MixinSlidingDoorBlockEntity implements SlidingDoorMode.IHasDoorMode {
   @Unique
   private ScrollOptionBehaviour<SlidingDoorMode> railways$doorModeScroll;

   @Inject(method = "addBehaviours", at = @At("RETURN"))
   private void addScrollBehaviour(List<BlockEntityBehaviour> behaviours, CallbackInfo ci) {
      SlidingDoorBlockEntity this_ = (SlidingDoorBlockEntity)this;
      this.railways$doorModeScroll = new ScrollOptionBehaviour<SlidingDoorMode>(
         SlidingDoorMode.class, Component.translatable("create.sliding_door.mode"), this_, new SlidingDoorMode.SlidingDoorValueBoxTransform()
      ) {
         public void read(CompoundTag nbt, Provider provider, boolean clientPacket) {
            super.read(nbt, provider, clientPacket);
            this.setValue(this.value);
         }
      };
      this.railways$doorModeScroll.requiresWrench();
      behaviours.add(this.railways$doorModeScroll);
   }

   @Override
   public SlidingDoorMode railways$getSlidingDoorMode() {
      return this.railways$doorModeScroll == null ? SlidingDoorMode.NORMAL : (SlidingDoorMode)this.railways$doorModeScroll.get();
   }
}

package org.cnpccombat.mixin;

import net.minecraft.nbt.CompoundTag;
import noppes.npcs.entity.data.DataDisplay;
import org.cnpccombat.api.NpcAnimGroupMirror;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DataDisplay.class)
public abstract class DataDisplayMixin implements NpcAnimGroupMirror {
   @Unique
   private static final String CNPC$ANIM_GROUP_KEY = "CnpcCombatAnimGroupMirror";
   @Unique
   private static final int CNPC$MAX_LENGTH = 256;
   @Unique
   @Nullable
   private String cnpc$animGroupMirror;
   @Unique
   private boolean cnpc$attackAnimationsEnabled = true;

   @Nullable
   @Override
   public String cnpc$getAnimGroupMirror() {
      return this.cnpc$animGroupMirror;
   }

   @Override
   public void cnpc$setAnimGroupMirror(@Nullable String groupId) {
      if (groupId != null && !groupId.isBlank() && groupId.length() <= 256) {
         this.cnpc$animGroupMirror = groupId;
      } else {
         this.cnpc$animGroupMirror = null;
      }
   }

   @Override
   public boolean cnpc$areAttackAnimationsEnabled() {
      return this.cnpc$attackAnimationsEnabled;
   }

   @Override
   public void cnpc$setAttackAnimationsEnabled(boolean enabled) {
      this.cnpc$attackAnimationsEnabled = enabled;
   }

   @Inject(method = "readToNBT", at = @At("TAIL"), remap = false)
   private void cnpc$readAnimGroupMirror(CompoundTag compound, CallbackInfo ci) {
      if (compound != null && compound.contains("CnpcCombatAnimGroupMirror", 8)) {
         this.cnpc$setAnimGroupMirror(compound.getString("CnpcCombatAnimGroupMirror"));
      } else {
         this.cnpc$animGroupMirror = null;
      }

      this.cnpc$attackAnimationsEnabled = compound == null
         || !compound.contains("CnpcCombatAttackAnimationsEnabled", 1)
         || compound.getBoolean("CnpcCombatAttackAnimationsEnabled");
   }

   @Inject(method = "save", at = @At("TAIL"), remap = false)
   private void cnpc$saveAnimGroupMirror(CompoundTag compound, CallbackInfoReturnable<CompoundTag> cir) {
      String group = this.cnpc$animGroupMirror;
      if (compound != null && group != null && !group.isBlank()) {
         compound.putString("CnpcCombatAnimGroupMirror", group);
      }

      if (compound != null && !this.cnpc$attackAnimationsEnabled) {
         compound.putBoolean("CnpcCombatAttackAnimationsEnabled", false);
      }
   }
}

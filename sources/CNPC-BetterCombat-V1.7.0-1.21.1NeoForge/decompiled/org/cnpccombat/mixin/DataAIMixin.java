package org.cnpccombat.mixin;

import net.minecraft.nbt.CompoundTag;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.entity.data.DataAI;
import org.cnpccombat.api.NpcAnimGroupData;
import org.cnpccombat.api.NpcAnimGroupMirror;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DataAI.class)
public abstract class DataAIMixin implements NpcAnimGroupData {
   @Unique
   private static final String CNPC$KEY = "CnpcCombatAttackAnimGroup";
   @Unique
   private static final int CNPC$MAX_LENGTH = 256;
   @Shadow(remap = false)
   private EntityNPCInterface npc;
   @Unique
   @Nullable
   private String cnpc$attackAnimGroup;

   @Nullable
   @Override
   public String cnpc$getAttackAnimGroup() {
      return this.cnpc$attackAnimGroup;
   }

   @Override
   public void cnpc$setAttackAnimGroup(@Nullable String groupId) {
      if (groupId != null && !groupId.isBlank() && groupId.length() <= 256) {
         this.cnpc$attackAnimGroup = groupId;
      } else {
         this.cnpc$attackAnimGroup = null;
      }

      this.cnpc$syncMirror();
   }

   @Unique
   private void cnpc$syncMirror() {
      EntityNPCInterface owner = this.npc;
      if (owner != null && owner.display != null) {
         if (owner.display instanceof NpcAnimGroupMirror mirror) {
            mirror.cnpc$setAnimGroupMirror(this.cnpc$attackAnimGroup);
         }
      }
   }

   @Override
   public void cnpc$pushToClient() {
      EntityNPCInterface owner = this.npc;
      if (owner != null) {
         if (owner.level() != null && !owner.level().isClientSide) {
            owner.updateClient();
         }
      }
   }

   @Inject(method = "readToNBT", at = @At("TAIL"), remap = false)
   private void cnpc$readAnimGroup(CompoundTag compound, CallbackInfo ci) {
      if (compound != null && compound.contains("CnpcCombatAttackAnimGroup", 8)) {
         this.cnpc$setAttackAnimGroup(compound.getString("CnpcCombatAttackAnimGroup"));
      } else {
         this.cnpc$setAttackAnimGroup(null);
      }
   }

   @Inject(method = "save", at = @At("TAIL"), remap = false)
   private void cnpc$saveAnimGroup(CompoundTag compound, CallbackInfoReturnable<CompoundTag> cir) {
      String group = this.cnpc$attackAnimGroup;
      if (compound != null && group != null && !group.isBlank()) {
         compound.putString("CnpcCombatAttackAnimGroup", group);
      }
   }
}

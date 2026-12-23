package top.cnpcplus.mixin;

import net.minecraft.nbt.CompoundTag;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.cnpcplus.persist.NpcDataExternalStore;

@Mixin(value = EntityNPCInterface.class, remap = false)
public abstract class MixinEntityNPCDataStores {
   @Inject(
      method = "readAdditionalSaveData(Lnet/minecraft/nbt/CompoundTag;)V",
      at = @At(value = "INVOKE", target = "Lnoppes/npcs/entity/data/DataDisplay;readToNBT(Lnet/minecraft/nbt/CompoundTag;)V"),
      require = 1,
      remap = false
   )
   private void cnpcplus$attachExternalData(CompoundTag tag, CallbackInfo ci) {
      EntityNPCInterface npc = (EntityNPCInterface)this;
      NpcDataExternalStore.SPAWNER.prepareLoad(npc, tag);
      NpcDataExternalStore.INVENTORY.prepareLoad(npc, tag);
      NpcDataExternalStore.ADVANCED.prepareLoad(npc, tag);
      NpcDataExternalStore.RESISTANCES.prepareLoad(npc, tag);
   }

   @Inject(method = "addAdditionalSaveData(Lnet/minecraft/nbt/CompoundTag;)V", at = @At("RETURN"), require = 1, remap = false)
   private void cnpcplus$stripExternalData(CompoundTag tag, CallbackInfo ci) {
      EntityNPCInterface npc = (EntityNPCInterface)this;
      NpcDataExternalStore.SPAWNER.saveNpc(npc, tag);
      NpcDataExternalStore.INVENTORY.saveNpc(npc, tag);
      NpcDataExternalStore.ADVANCED.saveNpc(npc, tag);
      NpcDataExternalStore.RESISTANCES.saveNpc(npc, tag);
   }
}

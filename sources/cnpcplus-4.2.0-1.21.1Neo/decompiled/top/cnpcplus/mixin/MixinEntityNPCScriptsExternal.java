package top.cnpcplus.mixin;

import bin.cnpcplus.accessor.LinkedScriptSyncAccess;
import net.minecraft.nbt.CompoundTag;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.cnpcplus.persist.NpcScriptExternalStore;

@Mixin(value = EntityNPCInterface.class, remap = false)
public abstract class MixinEntityNPCScriptsExternal {
   @Inject(method = "readAdditionalSaveData(Lnet/minecraft/nbt/CompoundTag;)V", at = @At("RETURN"), require = 1, remap = false)
   private void cnpcplus$restoreExternalScripts(CompoundTag tag, CallbackInfo ci) {
      EntityNPCInterface npc = (EntityNPCInterface)this;
      if (NpcScriptExternalStore.prepareLoad(npc, tag)) {
         if (npc.linkedData == null
            || npc.linkedData.data == null
            || !((LinkedScriptSyncAccess)npc.linkedData).cnpcplus$isScriptSync()
            || !npc.linkedData.data.contains("Scripts", 9) && !npc.linkedData.data.contains("ScriptEnabled")) {
            npc.script.load(tag);
         }
      }
   }

   @Inject(method = "addAdditionalSaveData(Lnet/minecraft/nbt/CompoundTag;)V", at = @At("RETURN"), require = 1, remap = false)
   private void cnpcplus$externalizeScripts(CompoundTag tag, CallbackInfo ci) {
      EntityNPCInterface npc = (EntityNPCInterface)this;
      NpcScriptExternalStore.saveNpc(npc, tag);
   }
}

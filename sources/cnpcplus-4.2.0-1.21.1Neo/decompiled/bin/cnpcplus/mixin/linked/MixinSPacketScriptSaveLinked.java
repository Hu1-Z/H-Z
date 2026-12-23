package bin.cnpcplus.mixin.linked;

import bin.cnpcplus.accessor.LinkedScriptSyncAccess;
import noppes.npcs.controllers.LinkedNpcController;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.packets.PacketServerBasic;
import noppes.npcs.packets.server.SPacketScriptSave;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SPacketScriptSave.class, remap = false)
public class MixinSPacketScriptSaveLinked {
   @Shadow
   private int type;

   @Inject(method = "handle", at = @At("RETURN"), remap = false)
   private void cnpcplus$saveLinkedScripts(CallbackInfo ci) {
      if (this.type == 0) {
         EntityNPCInterface npc = ((PacketServerBasic)this).npc;
         if (npc != null && npc.linkedData != null) {
            if (((LinkedScriptSyncAccess)npc.linkedData).cnpcplus$isScriptSync()) {
               npc.script.save(npc.linkedData.data);
               npc.linkedData.time = System.currentTimeMillis();
               LinkedNpcController.Instance.save();
            }
         }
      }
   }
}

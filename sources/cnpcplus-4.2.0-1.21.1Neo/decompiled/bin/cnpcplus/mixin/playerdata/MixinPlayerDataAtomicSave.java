package bin.cnpcplus.mixin.playerdata;

import java.io.File;
import net.minecraft.nbt.CompoundTag;
import noppes.npcs.CustomNpcs;
import noppes.npcs.controllers.data.PlayerData;
import noppes.npcs.util.NBTJsonUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = PlayerData.class, remap = false)
public class MixinPlayerDataAtomicSave {
   @Inject(method = "loadPlayerData", at = @At("HEAD"), cancellable = true, remap = false)
   private static void cnpcplus$fallbackToNewFile(String player, CallbackInfoReturnable<CompoundTag> cir) {
      String filename = player != null && !player.isEmpty() ? player : "noplayername";
      File saveDir = CustomNpcs.getLevelSaveDirectory("playerdata");
      File json = new File(saveDir, filename + ".json");
      File jsonNew = new File(saveDir, filename + ".json_new");
      if (!json.exists() && jsonNew.exists()) {
         try {
            cir.setReturnValue(NBTJsonUtil.LoadFile(jsonNew));
         } catch (Exception var7) {
         }
      }
   }
}

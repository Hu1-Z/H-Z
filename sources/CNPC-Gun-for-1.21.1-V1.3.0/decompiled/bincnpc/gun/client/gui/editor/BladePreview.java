package bincnpc.gun.client.gui.editor;

import bincnpc.gun.common.api.SafeJson;
import com.google.gson.JsonObject;
import mods.flammpfeil.slashblade.capability.slashblade.BladeStateAccess;
import mods.flammpfeil.slashblade.registry.ComboStateRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

final class BladePreview {
   private BladePreview() {
   }

   static String pose(ItemStack blade, JsonObject action, JsonObject parameters, long now) {
      if (blade != null && !blade.isEmpty() && action != null) {
         String type = SafeJson.string(parameters, "artsType", SafeJson.string(action, "defaultArtsType", "Success"));
         String id = SafeJson.string(SafeJson.objectField(action, "previewStages"), type, SafeJson.string(action, "stageId", ""));
         ResourceLocation stage = ResourceLocation.tryParse(id);
         if (stage == null) {
            return "";
         }

         BladeStateAccess.of(blade).ifPresent(state -> {
            state.setComboSeq(stage);
            state.setLastActionTime(now);
         });
         return "combo:" + stage;
      } else {
         return "";
      }
   }

   static void clear(ItemStack blade, long now) {
      if (blade != null && !blade.isEmpty()) {
         BladeStateAccess.of(blade).ifPresent(state -> {
            state.setComboSeq(ComboStateRegistry.NONE.getId());
            state.setLastActionTime(now);
         });
      }
   }
}

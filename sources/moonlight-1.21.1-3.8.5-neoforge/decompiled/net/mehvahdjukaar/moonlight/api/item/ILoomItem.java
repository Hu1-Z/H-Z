package net.mehvahdjukaar.moonlight.api.item;

import java.util.function.Supplier;
import net.mehvahdjukaar.moonlight.api.client.LoomItemRenderer;
import net.mehvahdjukaar.moonlight.core.Moonlight;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public interface ILoomItem {
   ResourceLocation DEFAULT_LOOM_ICON = Moonlight.res("item/gui_slots/empty_slot_banner");

   DyeColor getLoomBaseColor(ItemStack var1);

   default ResourceLocation getLoomSlotIcon() {
      return DEFAULT_LOOM_ICON;
   }

   @Nullable
   default Supplier<LoomItemRenderer> getLoomRenderer() {
      return null;
   }
}

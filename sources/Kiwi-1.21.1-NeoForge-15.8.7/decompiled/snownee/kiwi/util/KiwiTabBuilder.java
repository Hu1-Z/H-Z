package snownee.kiwi.util;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab.Builder;
import net.minecraft.world.item.CreativeModeTab.Row;

public class KiwiTabBuilder extends Builder {
   public final ResourceLocation id;

   public KiwiTabBuilder(ResourceLocation id) {
      super(Row.TOP, 0);
      this.id = id;
      this.title(Component.translatable("itemGroup.%s.%s".formatted(id.getNamespace(), id.getPath())));
   }
}

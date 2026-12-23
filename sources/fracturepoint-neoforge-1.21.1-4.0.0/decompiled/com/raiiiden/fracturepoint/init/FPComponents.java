package com.raiiiden.fracturepoint.init;

import com.mojang.serialization.Codec;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.component.ItemContainerContents;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredRegister.DataComponents;

public final class FPComponents {
   public static final DataComponents COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, "fracturepoint");
   public static final DeferredHolder<DataComponentType<?>, DataComponentType<ItemContainerContents>> STORAGE = COMPONENTS.registerComponentType(
      "storage", builder -> builder.persistent(ItemContainerContents.CODEC).networkSynchronized(ItemContainerContents.STREAM_CODEC).cacheEncoding()
   );
   public static final DeferredHolder<DataComponentType<?>, DataComponentType<Map<String, ItemContainerContents>>> FITTED = COMPONENTS.registerComponentType(
      "fitted",
      builder -> builder.persistent(Codec.unboundedMap(Codec.STRING, ItemContainerContents.CODEC))
         .networkSynchronized(ByteBufCodecs.map(HashMap::new, ByteBufCodecs.STRING_UTF8, ItemContainerContents.STREAM_CODEC))
         .cacheEncoding()
   );

   private FPComponents() {
   }
}

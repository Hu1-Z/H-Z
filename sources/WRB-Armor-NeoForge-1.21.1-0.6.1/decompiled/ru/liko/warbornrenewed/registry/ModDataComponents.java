package ru.liko.warbornrenewed.registry;

import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredRegister.DataComponents;

public class ModDataComponents {
   public static final DataComponents DATA_COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, "warbornrenewed");
   public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> NVG_DOWN = DATA_COMPONENTS.registerComponentType(
      "nvg_down", builder -> builder.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL)
   );
   public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> HELMET_OPEN = DATA_COMPONENTS.registerComponentType(
      "helmet_open", builder -> builder.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL)
   );
   public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> ARMOR_VARIANT = DATA_COMPONENTS.registerComponentType(
      "armor_variant", builder -> builder.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8)
   );
   public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> ARMOR_COLOR = DATA_COMPONENTS.registerComponentType(
      "armor_color", builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.INT)
   );
   public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> REB_ENABLED = DATA_COMPONENTS.registerComponentType(
      "reb_enabled", builder -> builder.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL)
   );
   public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> PACK_ID = DATA_COMPONENTS.registerComponentType(
      "pack_id", builder -> builder.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8)
   );

   public static void register(IEventBus eventBus) {
      DATA_COMPONENTS.register(eventBus);
   }
}

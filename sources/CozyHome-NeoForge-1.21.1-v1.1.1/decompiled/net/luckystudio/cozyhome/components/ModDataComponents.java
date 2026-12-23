package net.luckystudio.cozyhome.components;

import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;
import net.luckystudio.cozyhome.CozyHome;
import net.luckystudio.cozyhome.registry.ModRegistries;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponentType.Builder;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.RegisterEvent;

public class ModDataComponents {
   private static final List<ModRegistries.Entry<DataComponentType<?>>> COMPONENTS = new ArrayList<>();
   public static final DataComponentType<Float> YAW = register("yaw", builder -> builder.persistent(Codec.FLOAT));
   public static final DataComponentType<Float> PITCH = register("pitch", builder -> builder.persistent(Codec.FLOAT));

   public static <T> DataComponentType<T> register(String path, UnaryOperator<Builder<T>> builderOperator) {
      DataComponentType<T> component = builderOperator.apply(DataComponentType.builder()).build();
      COMPONENTS.add(new ModRegistries.Entry<>(path, component));
      return component;
   }

   public static void onRegister(RegisterEvent event) {
      ModRegistries.registerAll(event, Registries.DATA_COMPONENT_TYPE, COMPONENTS);
   }

   public static void registerModDataComponents() {
      CozyHome.LOGGER.info("Registering Mod Data Components for cozyhome");
   }
}

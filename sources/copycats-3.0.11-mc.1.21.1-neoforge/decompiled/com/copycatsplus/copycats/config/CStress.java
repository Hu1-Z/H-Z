package com.copycatsplus.copycats.config;

import com.simibubi.create.Create;
import com.tterrag.registrate.builders.BlockBuilder;
import com.tterrag.registrate.util.nullness.NonNullUnaryOperator;
import it.unimi.dsi.fastutil.objects.Object2DoubleMap;
import it.unimi.dsi.fastutil.objects.Object2DoubleOpenHashMap;
import java.util.HashMap;
import java.util.Map;
import java.util.function.DoubleSupplier;
import net.createmod.catnip.config.ConfigBase;
import net.createmod.catnip.registry.RegisteredObjectsHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class CStress extends ConfigBase {
   private static final int VERSION = 1;
   private static final Object2DoubleMap<ResourceLocation> DEFAULT_IMPACTS = new Object2DoubleOpenHashMap();
   private static final Object2DoubleMap<ResourceLocation> DEFAULT_CAPACITIES = new Object2DoubleOpenHashMap();
   protected final Map<ResourceLocation, ConfigValue<Double>> capacities = new HashMap<>();
   protected final Map<ResourceLocation, ConfigValue<Double>> impacts = new HashMap<>();

   public void registerAll(Builder builder) {
      builder.comment(new String[]{".", CStress.Comments.su, CStress.Comments.impact}).push("impact");
      DEFAULT_IMPACTS.forEach((id, value) -> this.impacts.put(id, builder.define(id.getPath(), value)));
      builder.pop();
      builder.comment(new String[]{".", CStress.Comments.su, CStress.Comments.capacity}).push("capacity");
      DEFAULT_CAPACITIES.forEach((id, value) -> this.capacities.put(id, builder.define(id.getPath(), value)));
      builder.pop();
   }

   @NotNull
   public String getName() {
      return "stressValues.v1";
   }

   @Nullable
   public DoubleSupplier getImpact(Block block) {
      ResourceLocation id = RegisteredObjectsHelper.getKeyOrThrow(block);
      ConfigValue<Double> value = this.impacts.get(id);
      DoubleSupplier impactSupplier;
      if (value == null) {
         impactSupplier = null;
      } else {
         impactSupplier = value::get;
      }

      return impactSupplier;
   }

   @Nullable
   public DoubleSupplier getCapacity(Block block) {
      ResourceLocation id = RegisteredObjectsHelper.getKeyOrThrow(block);
      ConfigValue<Double> value = this.capacities.get(id);
      DoubleSupplier capacitySupplier;
      if (value == null) {
         capacitySupplier = null;
      } else {
         capacitySupplier = value::get;
      }

      return capacitySupplier;
   }

   public static <B extends Block, P> NonNullUnaryOperator<BlockBuilder<B, P>> setNoImpact() {
      return setImpact(0.0);
   }

   public static <B extends Block, P> NonNullUnaryOperator<BlockBuilder<B, P>> setImpact(double value) {
      return builder -> {
         assertFromCreate(builder);
         ResourceLocation id = Create.asResource(builder.getName());
         DEFAULT_IMPACTS.put(id, value);
         return builder;
      };
   }

   public static <B extends Block, P> NonNullUnaryOperator<BlockBuilder<B, P>> setCapacity(double value) {
      return builder -> {
         assertFromCreate(builder);
         ResourceLocation id = Create.asResource(builder.getName());
         DEFAULT_CAPACITIES.put(id, value);
         return builder;
      };
   }

   private static void assertFromCreate(BlockBuilder<?, ?> builder) {
      if (!builder.getOwner().getModid().equals("copycats")) {
         throw new IllegalStateException("Non-Copycats+ blocks cannot be added to Copycats+ config.");
      }
   }

   private static class Comments {
      static String su = "[in Stress Units]";
      static String impact = "Configure the individual stress impact of mechanical blocks. Note that this cost is doubled for every speed increase it receives.";
      static String capacity = "Configure how much stress a source can accommodate for.";
   }
}

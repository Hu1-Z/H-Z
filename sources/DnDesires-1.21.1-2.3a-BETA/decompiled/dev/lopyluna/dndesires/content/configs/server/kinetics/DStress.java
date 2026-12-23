package dev.lopyluna.dndesires.content.configs.server.kinetics;

import com.tterrag.registrate.builders.BlockBuilder;
import com.tterrag.registrate.util.nullness.NonNullUnaryOperator;
import dev.lopyluna.dndesires.DnDesires;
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

public class DStress extends ConfigBase {
   private static final Object2DoubleMap<ResourceLocation> DEFAULT_IMPACTS = new Object2DoubleOpenHashMap();
   private static final Object2DoubleMap<ResourceLocation> DEFAULT_CAPACITIES = new Object2DoubleOpenHashMap();
   protected final Map<ResourceLocation, ConfigValue<Double>> capacities = new HashMap<>();
   protected final Map<ResourceLocation, ConfigValue<Double>> impacts = new HashMap<>();

   public void registerAll(Builder builder) {
      builder.comment(new String[]{".", DStress.Comments.su, DStress.Comments.impact}).push("impact");
      DEFAULT_IMPACTS.forEach((id, value) -> this.impacts.put(id, builder.define(id.getPath(), value)));
      builder.pop();
      builder.comment(new String[]{".", DStress.Comments.su, DStress.Comments.capacity}).push("capacity");
      DEFAULT_CAPACITIES.forEach((id, value) -> this.capacities.put(id, builder.define(id.getPath(), value)));
      builder.pop();
   }

   @NotNull
   public String getName() {
      return "stressValues";
   }

   @Nullable
   public DoubleSupplier getImpact(Block block) {
      ConfigValue<Double> value = this.impacts.get(RegisteredObjectsHelper.getKeyOrThrow(block));
      return value == null ? null : value::get;
   }

   @Nullable
   public DoubleSupplier getCapacity(Block block) {
      ConfigValue<Double> value = this.capacities.get(RegisteredObjectsHelper.getKeyOrThrow(block));
      return value == null ? null : value::get;
   }

   public static <B extends Block, P> NonNullUnaryOperator<BlockBuilder<B, P>> setNoImpact() {
      return setImpact(0.0);
   }

   public static <B extends Block, P> NonNullUnaryOperator<BlockBuilder<B, P>> setImpact(double value) {
      return builder -> {
         assertFromCreateD2D(builder);
         DEFAULT_IMPACTS.put(DnDesires.loc(builder.getName()), value);
         return builder;
      };
   }

   public static <B extends Block, P> NonNullUnaryOperator<BlockBuilder<B, P>> setCapacity(double value) {
      return builder -> {
         assertFromCreateD2D(builder);
         DEFAULT_CAPACITIES.put(DnDesires.loc(builder.getName()), value);
         return builder;
      };
   }

   private static void assertFromCreateD2D(BlockBuilder<?, ?> builder) {
      if (!builder.getOwner().getModid().equals("dndesires")) {
         throw new IllegalStateException("Non-Create Desires 2 Dreams blocks cannot be added to Create Desires 2 Dreams config.");
      }
   }

   private static class Comments {
      static String su = "[in Stress Units]";
      static String impact = "Configure the individual stress impact of mechanical blocks. Note that this cost is doubled for every speed increase it receives.";
      static String capacity = "Configure how much stress a source can accommodate for.";
   }
}

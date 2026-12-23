package com.alcatrazescapee.primalwinter.platform;

import com.alcatrazescapee.primalwinter.client.ReloadableLevelRenderer;
import com.alcatrazescapee.primalwinter.util.ConfigPacket;
import com.google.common.collect.ImmutableSet;
import com.mojang.logging.LogUtils;
import java.util.Collection;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.DoubleSupplier;
import java.util.function.IntSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.dimension.LevelStem;
import org.slf4j.Logger;

public abstract class Config {
   public static final Logger LOGGER = LogUtils.getLogger();
   public BooleanSupplier enableWeatherCommand;
   public BooleanSupplier enableSnowAccumulationDuringWorldgen;
   public BooleanSupplier enableSnowAccumulationDuringWeather;
   public DoubleSupplier fogDensity;
   public IntSupplier snowDensity;
   public BooleanSupplier windSounds;
   public BooleanSupplier snowSounds;
   public IntSupplier fogColorDay;
   public IntSupplier fogColorNight;
   private Set<ResourceKey<Biome>> winterBiomesView = Set.of();
   private Set<ResourceKey<Level>> winterDimensionsView = Set.of();

   public final void loadWinterBiomes(MinecraftServer server) {
      this.winterDimensionsView = ImmutableSet.copyOf(this.winterDimensions());
      this.winterBiomesView = server.registryAccess()
         .registryOrThrow(Registries.LEVEL_STEM)
         .entrySet()
         .stream()
         .filter(e -> this.isWinterDimension(ResourceKey.create(Registries.DIMENSION, ((ResourceKey)e.getKey()).location())))
         .flatMap(e -> ((LevelStem)e.getValue()).generator().getBiomeSource().possibleBiomes().stream())
         .flatMap(holder -> holder.unwrapKey().stream())
         .collect(ImmutableSet.toImmutableSet());
      LOGGER.info("Loaded winter dimensions={}, biomes={}", this.winterDimensionsView.size(), this.winterBiomesView.size());
   }

   public final void syncTo(ServerPlayer player) {
      this.syncTo(player, new ConfigPacket(this.winterDimensionsView));
   }

   public final void onSync(ConfigPacket packet) {
      this.winterDimensionsView = ImmutableSet.copyOf(packet.winterDimensions());
      ((ReloadableLevelRenderer)Minecraft.getInstance().levelRenderer).primalWinter$reload();
   }

   public final boolean isWinterDimension(ResourceKey<Level> dimension) {
      return this.winterDimensionsView.contains(dimension);
   }

   public final boolean isWinterBiome(ResourceKey<Biome> biome) {
      assert this.winterDimensionsView.isEmpty() || !this.winterBiomesView.isEmpty();
      return this.winterBiomesView.contains(biome);
   }

   protected abstract Collection<ResourceKey<Level>> winterDimensions();

   protected abstract void syncTo(ServerPlayer var1, ConfigPacket var2);
}

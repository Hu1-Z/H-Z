package com.alcatrazescapee.primalwinter;

import com.alcatrazescapee.primalwinter.platform.ForgeConfig;
import com.alcatrazescapee.primalwinter.platform.NetworkSetupCallback;
import com.alcatrazescapee.primalwinter.platform.XPlatform;
import com.alcatrazescapee.primalwinter.util.EventHandler;
import com.alcatrazescapee.primalwinter.world.PrimalWinterFeatures;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.data.worldgen.placement.MiscOverworldPlacements;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biome.TemperatureModifier;
import net.minecraft.world.level.levelgen.GenerationStep.Decoration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.world.BiomeGenerationSettingsBuilder;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ClimateSettingsBuilder;
import net.neoforged.neoforge.common.world.BiomeModifier.Phase;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo.BiomeInfo.Builder;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries.Keys;

@Mod("primalwinter")
public final class ForgePrimalWinter {
   public static final ModContainer MOD = (ModContainer)ModList.get().getModContainerById("primalwinter").orElseThrow();
   public static final IEventBus EVENT_BUS = Objects.requireNonNull(MOD.getEventBus());
   public static final ForgeConfig CONFIG = (ForgeConfig)XPlatform.INSTANCE.config();
   public static final DeferredRegister<MapCodec<? extends BiomeModifier>> BIOME_MODIFIERS = DeferredRegister.create(
      Keys.BIOME_MODIFIER_SERIALIZERS, "primalwinter"
   );
   public static final Supplier<MapCodec<? extends ForgePrimalWinter.Instance>> CODEC = BIOME_MODIFIERS.register(
      "instance",
      () -> RecordCodecBuilder.mapCodec(
         instance -> instance.group(
               PlacedFeature.LIST_CODEC.fieldOf("surface_structures").forGetter(c -> c.surfaceStructures),
               PlacedFeature.LIST_CODEC.fieldOf("top_layer_modification").forGetter(c -> c.topLayerModification)
            )
            .apply(instance, ForgePrimalWinter.Instance::new)
      )
   );

   public ForgePrimalWinter() {
      PrimalWinter.earlySetup();
      EVENT_BUS.addListener(event -> PrimalWinter.lateSetup());
      EVENT_BUS.addListener(event -> {
         final PayloadRegistrar register = event.registrar(ModList.get().getModFileById("primalwinter").versionString());
         PrimalWinter.networkingSetup(new NetworkSetupCallback() {
            @Override
            public <T extends CustomPacketPayload> void registerS2C(Type<T> type, StreamCodec<ByteBuf, T> codec, Consumer<T> handler) {
               register.playToClient(type, codec, (payload, context) -> context.enqueueWork(() -> handler.accept((T)payload)));
            }
         });
      });
      EVENT_BUS.addListener(event -> CONFIG.updateCaches());
      EVENT_BUS.addListener(event -> CONFIG.updateCaches());
      BIOME_MODIFIERS.register(EVENT_BUS);
      NeoForge.EVENT_BUS.addListener(event -> EventHandler.registerCommands(event.getDispatcher()));
      NeoForge.EVENT_BUS.addListener(event -> EventHandler.setLevelToThunder(event.getLevel()));
      NeoForge.EVENT_BUS.addListener(event -> {
         if (event.getEntity() instanceof ServerPlayer player) {
            EventHandler.onPlayerJoinWorld(player);
         }
      });
      ForgeConfig config = (ForgeConfig)XPlatform.INSTANCE.config();
      MOD.registerConfig(net.neoforged.fml.config.ModConfig.Type.COMMON, config.common);
      MOD.registerConfig(net.neoforged.fml.config.ModConfig.Type.CLIENT, config.client);
      if (FMLLoader.getDist() == Dist.CLIENT) {
         ForgePrimalWinterClient.setupClient();
      }
   }

   public record Instance(HolderSet<PlacedFeature> surfaceStructures, HolderSet<PlacedFeature> topLayerModification) implements BiomeModifier {
      public void modify(Holder<Biome> biome, Phase phase, Builder builder) {
         if (!biome.unwrapKey().filter(XPlatform.INSTANCE.config()::isWinterBiome).isEmpty() && phase == Phase.MODIFY) {
            ClimateSettingsBuilder climate = builder.getClimateSettings();
            climate.setHasPrecipitation(true);
            climate.setTemperature(-0.5F);
            climate.setTemperatureModifier(TemperatureModifier.NONE);
            builder.getSpecialEffects().waterColor(3750089).waterFogColor(329011);
            BiomeGenerationSettingsBuilder settings = builder.getGenerationSettings();

            for (Holder<PlacedFeature> feature : this.surfaceStructures) {
               settings.addFeature(Decoration.SURFACE_STRUCTURES, feature);
            }

            settings.getFeatures(Decoration.TOP_LAYER_MODIFICATION)
               .removeIf(holder -> holder.unwrapKey().map(key -> key == MiscOverworldPlacements.FREEZE_TOP_LAYER).orElse(false));

            for (Holder<PlacedFeature> feature : this.topLayerModification) {
               settings.addFeature(Decoration.TOP_LAYER_MODIFICATION, feature);
            }

            PrimalWinterFeatures.addSpawns(builder.getMobSpawnSettings()::addSpawn);
         }
      }

      public MapCodec<? extends BiomeModifier> codec() {
         return ForgePrimalWinter.CODEC.get();
      }
   }
}

package com.vinlanx.explosionoverhaul.client;

import com.vinlanx.explosionoverhaul.Config;
import com.vinlanx.explosionoverhaul.CraterDeformer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import me.shedaniel.clothconfig2.api.AbstractConfigListEntry;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ModConfigScreen {
   public static Screen create(Screen parent) {
      ConfigBuilder builder = ConfigBuilder.create().setParentScreen(parent).setTitle(Component.translatable("title.explosionoverhaul.config"));
      ConfigEntryBuilder entryBuilder = builder.entryBuilder();
      ConfigCategory serverCategory = builder.getOrCreateCategory(Component.translatable("category.explosionoverhaul.server"));
      builder.setSavingRunnable(() -> {
         Config.CLIENT_SPEC.save();
         Config.COMMON_SPEC.save();
         ExplosionTextureManager.getInstance().reload();
      });
      serverCategory.addEntry(
         entryBuilder.startBooleanToggle(
               Component.translatable("option.explosionoverhaul.enableFallingBlocks"), (Boolean)Config.COMMON.enableFallingBlocks.get()
            )
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.enableFallingBlocks")})
            .setSaveConsumer(Config.COMMON.enableFallingBlocks::set)
            .build()
      );
      serverCategory.addEntry(
         entryBuilder.startBooleanToggle(
               Component.translatable("option.explosionoverhaul.enableExplosionClustering"), (Boolean)Config.COMMON.enableExplosionClustering.get()
            )
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.enableExplosionClustering")})
            .setSaveConsumer(Config.COMMON.enableExplosionClustering::set)
            .build()
      );
      serverCategory.addEntry(
         entryBuilder.startBooleanToggle(
               Component.translatable("option.explosionoverhaul.enableCraterDestruction"), (Boolean)Config.COMMON.enableCraterDestruction.get()
            )
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.enableCraterDestruction")})
            .setSaveConsumer(Config.COMMON.enableCraterDestruction::set)
            .build()
      );
      serverCategory.addEntry(
         entryBuilder.startBooleanToggle(
               Component.translatable("option.explosionoverhaul.enableGlassBreaking"), (Boolean)Config.COMMON.enableGlassBreaking.get()
            )
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.enableGlassBreaking")})
            .setSaveConsumer(Config.COMMON.enableGlassBreaking::set)
            .build()
      );
      serverCategory.addEntry(
         entryBuilder.startBooleanToggle(
               Component.translatable("option.explosionoverhaul.enableDripstoneFalling"), (Boolean)Config.COMMON.enableDripstoneFalling.get()
            )
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.enableDripstoneFalling")})
            .setSaveConsumer(Config.COMMON.enableDripstoneFalling::set)
            .build()
      );
      serverCategory.addEntry(
         entryBuilder.startBooleanToggle(Component.translatable("option.explosionoverhaul.enableLampFlicker"), (Boolean)Config.COMMON.enableLampFlicker.get())
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.enableLampFlicker")})
            .setSaveConsumer(Config.COMMON.enableLampFlicker::set)
            .build()
      );
      serverCategory.addEntry(entryBuilder.startTextDescription(Component.literal(" ")).build());
      serverCategory.addEntry(entryBuilder.startTextDescription(Component.translatable("option.explosionoverhaul.craterSettingsHeader")).build());
      serverCategory.addEntry(
         entryBuilder.startIntSlider(
               Component.translatable("option.explosionoverhaul.craterSizeMultiplier"),
               (int)((Double)Config.COMMON.craterSizeMultiplier.get() * 100.0),
               10,
               5000
            )
            .setDefaultValue(100)
            .setTextGetter(value -> {
               double val = value.intValue() / 100.0;
               String text = String.format("%.2fx", val);
               if (val > 10.0) {
                  text = text + " §c(EXTREME!)";
               }

               return Component.literal(text);
            })
            .setTooltipSupplier(value -> Optional.of(generateCraterTable(value.intValue() / 100.0)))
            .setSaveConsumer(newValue -> Config.COMMON.craterSizeMultiplier.set(newValue.intValue() / 100.0))
            .build()
      );
      serverCategory.addEntry(
         entryBuilder.startIntSlider(
               Component.translatable("option.explosionoverhaul.craterCoreRatio"), (int)((Double)Config.COMMON.craterCoreRatio.get() * 100.0), 10, 95
            )
            .setDefaultValue(70)
            .setTextGetter(value -> Component.literal(value + "%"))
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.craterCoreRatio")})
            .setSaveConsumer(newValue -> Config.COMMON.craterCoreRatio.set(newValue.intValue() / 100.0))
            .build()
      );
      serverCategory.addEntry(entryBuilder.startTextDescription(Component.literal(" ")).build());
      serverCategory.addEntry(
         entryBuilder.startTextDescription(Component.literal("--- Async Crater Pipeline ---"))
            .setTooltip(new Component[]{Component.literal("Computes crater geometry off-thread and applies block changes in batches per tick.")})
            .build()
      );
      serverCategory.addEntry(
         entryBuilder.startBooleanToggle(Component.translatable("option.explosionoverhaul.enableAsyncCrater"), (Boolean)Config.COMMON.enableAsyncCrater.get())
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.enableAsyncCrater")})
            .setSaveConsumer(Config.COMMON.enableAsyncCrater::set)
            .build()
      );
      serverCategory.addEntry(
         entryBuilder.startIntSlider(Component.translatable("option.explosionoverhaul.maxClusterPower"), (Integer)Config.COMMON.maxClusterPower.get(), 4, 1000)
            .setDefaultValue(100)
            .setTextGetter(v -> Component.literal(String.valueOf(v)))
            .setTooltipSupplier(
               v -> {
                  if (v >= 500) {
                     return Optional.of(
                        new Component[]{
                           Component.translatable("tooltip.explosionoverhaul.maxClusterPower"),
                           Component.literal(""),
                           Component.literal("⚠ ")
                              .withStyle(new ChatFormatting[]{ChatFormatting.RED, ChatFormatting.BOLD})
                              .append(
                                 Component.translatable("warning.explosionoverhaul.crashRisk")
                                    .withStyle(new ChatFormatting[]{ChatFormatting.DARK_RED, ChatFormatting.BOLD})
                              )
                        }
                     );
                  } else if (v >= 300) {
                     return Optional.of(
                        new Component[]{
                           Component.translatable("tooltip.explosionoverhaul.maxClusterPower"),
                           Component.literal(""),
                           Component.translatable("warning.explosionoverhaul.severeRenderingLag").withStyle(ChatFormatting.DARK_RED)
                        }
                     );
                  } else {
                     return v >= 150
                        ? Optional.of(
                           new Component[]{
                              Component.translatable("tooltip.explosionoverhaul.maxClusterPower"),
                              Component.literal(""),
                              Component.translatable("warning.explosionoverhaul.renderingLag").withStyle(ChatFormatting.GOLD)
                           }
                        )
                        : Optional.of(new Component[]{Component.translatable("tooltip.explosionoverhaul.maxClusterPower")});
                  }
               }
            )
            .setSaveConsumer(Config.COMMON.maxClusterPower::set)
            .build()
      );
      int availableThreads = Runtime.getRuntime().availableProcessors();
      int maxThreadsForSystem = Math.min(32, availableThreads);
      serverCategory.addEntry(
         entryBuilder.startIntSlider(
               Component.translatable("option.explosionoverhaul.craterMaxThreads"), (Integer)Config.COMMON.craterMaxThreads.get(), 0, maxThreadsForSystem
            )
            .setDefaultValue(0)
            .setTextGetter(v -> Component.literal(v == 0 ? "Auto (" + availableThreads + ")" : String.valueOf(v)))
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.craterMaxThreads")})
            .setSaveConsumer(Config.COMMON.craterMaxThreads::set)
            .build()
      );
      serverCategory.addEntry(
         entryBuilder.startIntSlider(
               Component.translatable("option.explosionoverhaul.craterApplyBlocksPerTick"), (Integer)Config.COMMON.craterApplyBlocksPerTick.get(), 0, 150000
            )
            .setDefaultValue(50000)
            .setTextGetter(v -> Component.literal(v + " blocks/tick"))
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.craterApplyBlocksPerTick")})
            .setSaveConsumer(Config.COMMON.craterApplyBlocksPerTick::set)
            .build()
      );
      serverCategory.addEntry(
         entryBuilder.startIntSlider(
               Component.translatable("option.explosionoverhaul.craterMaxFallingBlocksPerTick"),
               (Integer)Config.COMMON.craterMaxFallingBlocksPerTick.get(),
               0,
               2000
            )
            .setDefaultValue(500)
            .setTextGetter(v -> Component.literal(v + " entities/tick"))
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.craterMaxFallingBlocksPerTick")})
            .setSaveConsumer(Config.COMMON.craterMaxFallingBlocksPerTick::set)
            .build()
      );
      serverCategory.addEntry(
         entryBuilder.startBooleanToggle(
               Component.translatable("option.explosionoverhaul.enableDirectChunkWrites"), (Boolean)Config.COMMON.enableDirectChunkWrites.get()
            )
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.enableDirectChunkWrites")})
            .setSaveConsumer(Config.COMMON.enableDirectChunkWrites::set)
            .build()
      );
      serverCategory.addEntry(
         entryBuilder.startIntSlider(
               Component.translatable("option.explosionoverhaul.craterChunksPerTick"), (Integer)Config.COMMON.craterChunksPerTick.get(), 0, 500
            )
            .setDefaultValue(120)
            .setTextGetter(v -> Component.literal(v + " chunks/tick"))
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.craterChunksPerTick")})
            .setSaveConsumer(Config.COMMON.craterChunksPerTick::set)
            .build()
      );
      serverCategory.addEntry(entryBuilder.startTextDescription(Component.literal(" ")).build());
      serverCategory.addEntry(entryBuilder.startTextDescription(Component.translatable("option.explosionoverhaul.glassBreakingSettings")).build());
      serverCategory.addEntry(
         entryBuilder.startIntSlider(
               Component.translatable("option.explosionoverhaul.glassBreakingIntervalTicks"), (Integer)Config.COMMON.glassBreakingIntervalTicks.get(), 1, 20
            )
            .setDefaultValue(1)
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.glassBreakingIntervalTicks")})
            .setSaveConsumer(Config.COMMON.glassBreakingIntervalTicks::set)
            .build()
      );
      serverCategory.addEntry(
         entryBuilder.startIntSlider(
               Component.translatable("option.explosionoverhaul.glassBlocksPerCycle"), (Integer)Config.COMMON.glassBlocksPerCycle.get(), 10, 500
            )
            .setDefaultValue(70)
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.glassBlocksPerCycle")})
            .setSaveConsumer(Config.COMMON.glassBlocksPerCycle::set)
            .build()
      );
      serverCategory.addEntry(entryBuilder.startTextDescription(Component.literal(" ")).build());
      serverCategory.addEntry(entryBuilder.startTextDescription(Component.translatable("option.explosionoverhaul.lampFlickerSettings")).build());
      serverCategory.addEntry(
         entryBuilder.startIntSlider(
               Component.translatable("option.explosionoverhaul.lampFlickerSearchRadius"), (Integer)Config.COMMON.lampFlickerSearchRadius.get(), 1, 100
            )
            .setDefaultValue(50)
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.lampFlickerSearchRadius")})
            .setSaveConsumer(Config.COMMON.lampFlickerSearchRadius::set)
            .build()
      );
      serverCategory.addEntry(entryBuilder.startTextDescription(Component.translatable("option.explosionoverhaul.dripstoneFallingSettings")).build());
      serverCategory.addEntry(
         entryBuilder.startIntSlider(
               Component.translatable("option.explosionoverhaul.dripstoneFallingSearchRadius"),
               (Integer)Config.COMMON.dripstoneFallingSearchRadius.get(),
               1,
               100
            )
            .setDefaultValue(50)
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.dripstoneFallingSearchRadius")})
            .setSaveConsumer(Config.COMMON.dripstoneFallingSearchRadius::set)
            .build()
      );
      ConfigCategory ambientCategory = builder.getOrCreateCategory(Component.translatable("category.explosionoverhaul.ambient"));
      Config.Common.Ambient ambientConfig = Config.COMMON.ambient;
      ambientCategory.addEntry(
         entryBuilder.startBooleanToggle(
               Component.translatable("option.explosionoverhaul.enableAmbientExplosions"), (Boolean)ambientConfig.enableAmbientExplosions.get()
            )
            .setDefaultValue(false)
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.enableAmbientExplosions")})
            .setSaveConsumer(ambientConfig.enableAmbientExplosions::set)
            .build()
      );
      ambientCategory.addEntry(
         entryBuilder.startIntSlider(
               Component.translatable("option.explosionoverhaul.minTimeBetweenExplosions"), (Integer)ambientConfig.minTimeBetweenExplosions.get() / 20, 5, 3600
            )
            .setDefaultValue(60)
            .setTextGetter(value -> Component.literal(value + " s"))
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.minTimeBetweenExplosions")})
            .setSaveConsumer(newValue -> ambientConfig.minTimeBetweenExplosions.set(newValue * 20))
            .build()
      );
      ambientCategory.addEntry(
         entryBuilder.startIntSlider(
               Component.translatable("option.explosionoverhaul.maxTimeBetweenExplosions"),
               (Integer)ambientConfig.maxTimeBetweenExplosions.get() / 20,
               10,
               3600
            )
            .setDefaultValue(300)
            .setTextGetter(value -> Component.literal(value + " s"))
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.maxTimeBetweenExplosions")})
            .setSaveConsumer(newValue -> ambientConfig.maxTimeBetweenExplosions.set(newValue * 20))
            .build()
      );
      ambientCategory.addEntry(
         entryBuilder.startIntSlider(
               Component.translatable("option.explosionoverhaul.minExplosionDistance"), (Integer)ambientConfig.minExplosionDistance.get(), 100, 10000
            )
            .setDefaultValue(501)
            .setTextGetter(value -> Component.literal(value + " blocks"))
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.minExplosionDistance")})
            .setSaveConsumer(ambientConfig.minExplosionDistance::set)
            .build()
      );
      ambientCategory.addEntry(
         entryBuilder.startIntSlider(
               Component.translatable("option.explosionoverhaul.maxExplosionDistance"), (Integer)ambientConfig.maxExplosionDistance.get(), 200, 10000
            )
            .setDefaultValue(5001)
            .setTextGetter(value -> Component.literal(value + " blocks"))
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.maxExplosionDistance")})
            .setSaveConsumer(ambientConfig.maxExplosionDistance::set)
            .build()
      );
      ambientCategory.addEntry(
         entryBuilder.startIntSlider(
               Component.translatable("option.explosionoverhaul.maxAmbientExplosionPower"),
               (int)((Double)ambientConfig.maxAmbientExplosionPower.get() * 10.0),
               400,
               2000
            )
            .setDefaultValue(800)
            .setTextGetter(value -> Component.literal(String.format("%.1f", value.intValue() / 10.0)))
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.maxAmbientExplosionPower")})
            .setSaveConsumer(newValue -> ambientConfig.maxAmbientExplosionPower.set(newValue.intValue() / 10.0))
            .build()
      );
      Config.Common.Ambient.Scenarios scenariosConfig = ambientConfig.scenarios;
      ambientCategory.addEntry(entryBuilder.startTextDescription(Component.literal(" ")).build());
      ambientCategory.addEntry(
         entryBuilder.startTextDescription(Component.translatable("option.explosionoverhaul.scenariosHeader"))
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.scenariosHeader")})
            .build()
      );
      ambientCategory.addEntry(
         entryBuilder.startIntSlider(
               Component.translatable("option.explosionoverhaul.singleExplosionWeight"), (Integer)scenariosConfig.singleExplosionWeight.get(), 0, 100
            )
            .setTextGetter(v -> Component.literal(v + "%"))
            .setDefaultValue(70)
            .setSaveConsumer(scenariosConfig.singleExplosionWeight::set)
            .build()
      );
      ambientCategory.addEntry(
         entryBuilder.startIntSlider(
               Component.translatable("option.explosionoverhaul.chainReactionWeight"), (Integer)scenariosConfig.chainReactionWeight.get(), 0, 100
            )
            .setTextGetter(v -> Component.literal(v + "%"))
            .setDefaultValue(15)
            .setSaveConsumer(scenariosConfig.chainReactionWeight::set)
            .build()
      );
      ambientCategory.addEntry(
         entryBuilder.startIntSlider(Component.translatable("option.explosionoverhaul.shellingWeight"), (Integer)scenariosConfig.shellingWeight.get(), 0, 100)
            .setTextGetter(v -> Component.literal(v + "%"))
            .setDefaultValue(15)
            .setSaveConsumer(scenariosConfig.shellingWeight::set)
            .build()
      );
      ambientCategory.addEntry(entryBuilder.startTextDescription(Component.translatable("option.explosionoverhaul.chainReactionSettingsHeader")).build());
      ambientCategory.addEntry(
         entryBuilder.startIntSlider(
               Component.translatable("option.explosionoverhaul.minChainReactionShots"), (Integer)scenariosConfig.minChainReactionShots.get(), 2, 20
            )
            .setDefaultValue(3)
            .setSaveConsumer(scenariosConfig.minChainReactionShots::set)
            .build()
      );
      ambientCategory.addEntry(
         entryBuilder.startIntSlider(
               Component.translatable("option.explosionoverhaul.maxChainReactionShots"), (Integer)scenariosConfig.maxChainReactionShots.get(), 2, 20
            )
            .setDefaultValue(7)
            .setSaveConsumer(scenariosConfig.maxChainReactionShots::set)
            .build()
      );
      ambientCategory.addEntry(
         entryBuilder.startIntSlider(
               Component.translatable("option.explosionoverhaul.minTimeBetweenChainShots"), (Integer)scenariosConfig.minTimeBetweenChainShots.get(), 5, 200
            )
            .setTextGetter(v -> Component.literal(String.format("%.2fs", v.intValue() / 20.0)))
            .setDefaultValue(10)
            .setSaveConsumer(scenariosConfig.minTimeBetweenChainShots::set)
            .build()
      );
      ambientCategory.addEntry(
         entryBuilder.startIntSlider(
               Component.translatable("option.explosionoverhaul.maxTimeBetweenChainShots"), (Integer)scenariosConfig.maxTimeBetweenChainShots.get(), 10, 400
            )
            .setTextGetter(v -> Component.literal(String.format("%.2fs", v.intValue() / 20.0)))
            .setDefaultValue(40)
            .setSaveConsumer(scenariosConfig.maxTimeBetweenChainShots::set)
            .build()
      );
      ambientCategory.addEntry(entryBuilder.startTextDescription(Component.translatable("option.explosionoverhaul.shellingSettingsHeader")).build());
      ambientCategory.addEntry(
         entryBuilder.startIntSlider(
               Component.translatable("option.explosionoverhaul.minShellingDelay"), (Integer)scenariosConfig.minShellingDelay.get(), 20, 400
            )
            .setTextGetter(v -> Component.literal(String.format("%.2fs", v.intValue() / 20.0)))
            .setDefaultValue(40)
            .setSaveConsumer(scenariosConfig.minShellingDelay::set)
            .build()
      );
      ambientCategory.addEntry(
         entryBuilder.startIntSlider(
               Component.translatable("option.explosionoverhaul.maxShellingDelay"), (Integer)scenariosConfig.maxShellingDelay.get(), 20, 400
            )
            .setTextGetter(v -> Component.literal(String.format("%.2fs", v.intValue() / 20.0)))
            .setDefaultValue(140)
            .setSaveConsumer(scenariosConfig.maxShellingDelay::set)
            .build()
      );
      ambientCategory.addEntry(entryBuilder.startTextDescription(Component.literal(" ")).build());
      ambientCategory.addEntry(
         entryBuilder.startTextDescription(Component.translatable("option.explosionoverhaul.powerTiersHeader"))
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.powerTiersHeader")})
            .build()
      );
      ambientCategory.addEntry(
         entryBuilder.startIntSlider(
               Component.translatable("option.explosionoverhaul.tier1_weight"), (Integer)ambientConfig.powerTiers.tier1_weight.get(), 0, 100
            )
            .setTextGetter(v -> Component.literal(v + "%"))
            .setDefaultValue(50)
            .setSaveConsumer(ambientConfig.powerTiers.tier1_weight::set)
            .build()
      );
      ambientCategory.addEntry(
         entryBuilder.startIntSlider(
               Component.translatable("option.explosionoverhaul.tier2_weight"), (Integer)ambientConfig.powerTiers.tier2_weight.get(), 0, 100
            )
            .setTextGetter(v -> Component.literal(v + "%"))
            .setDefaultValue(25)
            .setSaveConsumer(ambientConfig.powerTiers.tier2_weight::set)
            .build()
      );
      ambientCategory.addEntry(
         entryBuilder.startIntSlider(
               Component.translatable("option.explosionoverhaul.tier3_weight"), (Integer)ambientConfig.powerTiers.tier3_weight.get(), 0, 100
            )
            .setTextGetter(v -> Component.literal(v + "%"))
            .setDefaultValue(15)
            .setSaveConsumer(ambientConfig.powerTiers.tier3_weight::set)
            .build()
      );
      ambientCategory.addEntry(
         entryBuilder.startIntSlider(
               Component.translatable("option.explosionoverhaul.tier4_weight"), (Integer)ambientConfig.powerTiers.tier4_weight.get(), 0, 100
            )
            .setTextGetter(v -> Component.literal(v + "%"))
            .setDefaultValue(8)
            .setSaveConsumer(ambientConfig.powerTiers.tier4_weight::set)
            .build()
      );
      ambientCategory.addEntry(
         entryBuilder.startIntSlider(
               Component.translatable("option.explosionoverhaul.tier5_weight"), (Integer)ambientConfig.powerTiers.tier5_weight.get(), 0, 100
            )
            .setTextGetter(v -> Component.literal(v + "%"))
            .setDefaultValue(2)
            .setSaveConsumer(ambientConfig.powerTiers.tier5_weight::set)
            .build()
      );
      ambientCategory.addEntry(entryBuilder.startTextDescription(Component.literal(" ")).build());
      ambientCategory.addEntry(entryBuilder.startTextDescription(Component.translatable("option.explosionoverhaul.soundTypesHeader")).build());
      ambientCategory.addEntry(
         entryBuilder.startBooleanToggle(
               Component.translatable("option.explosionoverhaul.enableSurfaceSounds"), (Boolean)ambientConfig.soundTypes.enableSurfaceSounds.get()
            )
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.enableSurfaceSounds")})
            .setDefaultValue(true)
            .setSaveConsumer(ambientConfig.soundTypes.enableSurfaceSounds::set)
            .build()
      );
      ambientCategory.addEntry(
         entryBuilder.startBooleanToggle(
               Component.translatable("option.explosionoverhaul.enableCaveSounds"), (Boolean)ambientConfig.soundTypes.enableCaveSounds.get()
            )
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.enableCaveSounds")})
            .setDefaultValue(true)
            .setSaveConsumer(ambientConfig.soundTypes.enableCaveSounds::set)
            .build()
      );
      ambientCategory.addEntry(
         entryBuilder.startBooleanToggle(
               Component.translatable("option.explosionoverhaul.enableAmbientCaveDust"), (Boolean)ambientConfig.soundTypes.enableAmbientCaveDust.get()
            )
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.enableAmbientCaveDust")})
            .setDefaultValue(true)
            .setSaveConsumer(ambientConfig.soundTypes.enableAmbientCaveDust::set)
            .build()
      );
      ConfigCategory renderCategory = builder.getOrCreateCategory(Component.translatable("category.explosionoverhaul.render"));
      renderCategory.addEntry(
         entryBuilder.startEnumSelector(
               Component.translatable("option.explosionoverhaul.glowTextureQuality"),
               Config.Client.GlowTextureQuality.class,
               (Config.Client.GlowTextureQuality)Config.CLIENT.glowTextureQuality.get()
            )
            .setDefaultValue(Config.Client.GlowTextureQuality.QUALITY_256)
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.glowTextureQuality")})
            .setSaveConsumer(Config.CLIENT.glowTextureQuality::set)
            .setEnumNameProvider(value -> Component.literal(value == Config.Client.GlowTextureQuality.QUALITY_64 ? "64x" : "256x"))
            .build()
      );
      renderCategory.addEntry(
         entryBuilder.startEnumSelector(
               Component.translatable("option.explosionoverhaul.particleRenderMode"),
               Config.Client.ParticleRenderMode.class,
               (Config.Client.ParticleRenderMode)Config.CLIENT.particleRenderMode.get()
            )
            .setDefaultValue(Config.Client.ParticleRenderMode.VANILA)
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.particleRenderMode")})
            .setSaveConsumer(Config.CLIENT.particleRenderMode::set)
            .setEnumNameProvider(value -> {
               if (value == Config.Client.ParticleRenderMode.VANILA) {
                  return Component.literal("Vanilla-like");
               } else {
                  return value == Config.Client.ParticleRenderMode.REALISTIC_2 ? Component.literal("Realistic 2") : Component.literal("Realistic");
               }
            })
            .build()
      );
      renderCategory.addEntry(
         entryBuilder.startIntSlider(
               Component.translatable("option.explosionoverhaul.particleSizeScale"), (int)((Double)Config.CLIENT.particleSizeScale.get() * 100.0), 10, 500
            )
            .setDefaultValue(100)
            .setTextGetter(value -> Component.literal(String.format("%.2fx", value.intValue() / 100.0)))
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.particleSizeScale")})
            .setSaveConsumer(newValue -> Config.CLIENT.particleSizeScale.set(newValue.intValue() / 100.0))
            .build()
      );
      renderCategory.addEntry(
         entryBuilder.startBooleanToggle(
               Component.translatable("option.explosionoverhaul.enableExplosionParticles"), (Boolean)Config.CLIENT.enableExplosionParticles.get()
            )
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.enableExplosionParticles")})
            .setSaveConsumer(Config.CLIENT.enableExplosionParticles::set)
            .build()
      );
      renderCategory.addEntry(entryBuilder.startTextDescription(Component.literal(" ")).build());
      renderCategory.addEntry(
         entryBuilder.startBooleanToggle(
               Component.translatable("option.explosionoverhaul.enablePlasmaParticles"), (Boolean)Config.CLIENT.enablePlasmaParticles.get()
            )
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.enablePlasmaParticles")})
            .setSaveConsumer(Config.CLIENT.enablePlasmaParticles::set)
            .build()
      );
      renderCategory.addEntry(
         entryBuilder.startBooleanToggle(
               Component.translatable("option.explosionoverhaul.enablePlasmaSmokeTrail"), (Boolean)Config.CLIENT.enablePlasmaSmokeTrail.get()
            )
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.enablePlasmaSmokeTrail")})
            .setSaveConsumer(Config.CLIENT.enablePlasmaSmokeTrail::set)
            .build()
      );
      renderCategory.addEntry(
         entryBuilder.startIntSlider(
               Component.translatable("option.explosionoverhaul.plasmaSmokeFrequency"), (int)((Double)Config.CLIENT.plasmaSmokeFrequency.get() * 100.0), 0, 100
            )
            .setDefaultValue(25)
            .setTextGetter(value -> Component.literal(value + "%"))
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.plasmaSmokeFrequency")})
            .setSaveConsumer(newValue -> Config.CLIENT.plasmaSmokeFrequency.set(newValue.intValue() / 100.0))
            .build()
      );
      renderCategory.addEntry(
         entryBuilder.startIntSlider(Component.translatable("option.explosionoverhaul.plasmaSmokeCount"), (Integer)Config.CLIENT.plasmaSmokeCount.get(), 0, 5)
            .setDefaultValue(1)
            .setTextGetter(value -> Component.literal(String.valueOf(value)))
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.plasmaSmokeCount")})
            .setSaveConsumer(Config.CLIENT.plasmaSmokeCount::set)
            .build()
      );
      renderCategory.addEntry(entryBuilder.startTextDescription(Component.literal(" ")).build());
      renderCategory.addEntry(
         entryBuilder.startBooleanToggle(Component.translatable("option.explosionoverhaul.enableFlashEffect"), (Boolean)Config.CLIENT.enableFlashEffect.get())
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.enableFlashEffect")})
            .setSaveConsumer(Config.CLIENT.enableFlashEffect::set)
            .build()
      );
      renderCategory.addEntry(
         entryBuilder.startIntSlider(
               Component.translatable("option.explosionoverhaul.flashMaxOpacity"), (int)((Double)Config.CLIENT.flashMaxOpacity.get() * 100.0), 0, 100
            )
            .setDefaultValue(50)
            .setTextGetter(value -> Component.literal(value + "%"))
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.flashMaxOpacity")})
            .setSaveConsumer(newValue -> Config.CLIENT.flashMaxOpacity.set(newValue.intValue() / 100.0))
            .build()
      );
      renderCategory.addEntry(entryBuilder.startTextDescription(Component.literal(" ")).build());
      renderCategory.addEntry(
         entryBuilder.startBooleanToggle(Component.translatable("option.explosionoverhaul.enableLineSparks"), (Boolean)Config.CLIENT.enableLineSparks.get())
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.enableLineSparks")})
            .setSaveConsumer(Config.CLIENT.enableLineSparks::set)
            .build()
      );
      renderCategory.addEntry(
         entryBuilder.startIntSlider(
               Component.translatable("option.explosionoverhaul.lineSparkAmountMultiplier"),
               (int)((Double)Config.CLIENT.lineSparkAmountMultiplier.get() * 100.0),
               0,
               500
            )
            .setDefaultValue(100)
            .setTextGetter(value -> Component.literal(String.format("%d%%", value)))
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.lineSparkAmountMultiplier")})
            .setSaveConsumer(newValue -> Config.CLIENT.lineSparkAmountMultiplier.set(newValue.intValue() / 100.0))
            .build()
      );
      renderCategory.addEntry(entryBuilder.startTextDescription(Component.literal(" ")).build());
      renderCategory.addEntry(
         entryBuilder.startBooleanToggle(
               Component.translatable("option.explosionoverhaul.enableGroundDustEffect"), (Boolean)Config.CLIENT.enableGroundDustEffect.get()
            )
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.enableGroundDustEffect")})
            .setSaveConsumer(Config.CLIENT.enableGroundDustEffect::set)
            .build()
      );
      renderCategory.addEntry(
         entryBuilder.startIntSlider(
               Component.translatable("option.explosionoverhaul.groundDustQuality"), (int)((Double)Config.CLIENT.groundDustQuality.get() * 100.0), 0, 100
            )
            .setDefaultValue(100)
            .setTextGetter(value -> Component.literal(value + "%"))
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.groundDustQuality")})
            .setSaveConsumer(newValue -> Config.CLIENT.groundDustQuality.set(newValue.intValue() / 100.0))
            .build()
      );
      renderCategory.addEntry(
         entryBuilder.startIntSlider(
               Component.translatable("option.explosionoverhaul.groundDustRaycastFrequency"), (Integer)Config.CLIENT.groundDustRaycastFrequency.get(), 1, 20
            )
            .setDefaultValue(10)
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.groundDustRaycastFrequency")})
            .setSaveConsumer(Config.CLIENT.groundDustRaycastFrequency::set)
            .build()
      );
      renderCategory.addEntry(entryBuilder.startTextDescription(Component.literal(" ")).build());
      renderCategory.addEntry(
         entryBuilder.startBooleanToggle(
               Component.translatable("option.explosionoverhaul.enableGroundMistEffect"), (Boolean)Config.CLIENT.enableGroundMistEffect.get()
            )
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.enableGroundMistEffect")})
            .setSaveConsumer(Config.CLIENT.enableGroundMistEffect::set)
            .build()
      );
      renderCategory.addEntry(
         entryBuilder.startIntSlider(
               Component.translatable("option.explosionoverhaul.groundMistQuality"), (int)((Double)Config.CLIENT.groundMistQuality.get() * 100.0), 0, 100
            )
            .setDefaultValue(100)
            .setTextGetter(value -> Component.literal(value + "%"))
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.groundMistQuality")})
            .setSaveConsumer(newValue -> Config.CLIENT.groundMistQuality.set(newValue.intValue() / 100.0))
            .build()
      );
      renderCategory.addEntry(
         entryBuilder.startIntSlider(
               Component.translatable("option.explosionoverhaul.groundMistRaycastFrequency"), (Integer)Config.CLIENT.groundMistRaycastFrequency.get(), 1, 20
            )
            .setDefaultValue(10)
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.groundMistRaycastFrequency")})
            .setSaveConsumer(Config.CLIENT.groundMistRaycastFrequency::set)
            .build()
      );
      renderCategory.addEntry(entryBuilder.startTextDescription(Component.literal(" ")).build());
      renderCategory.addEntry(
         entryBuilder.startBooleanToggle(
               Component.translatable("option.explosionoverhaul.enableShockwaveEffect"), (Boolean)Config.CLIENT.enableShockwaveEffect.get()
            )
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.enableShockwaveEffect")})
            .setSaveConsumer(Config.CLIENT.enableShockwaveEffect::set)
            .build()
      );
      renderCategory.addEntry(entryBuilder.startTextDescription(Component.literal(" ")).build());
      renderCategory.addEntry(
         entryBuilder.startBooleanToggle(Component.translatable("option.explosionoverhaul.enableWindEffect"), (Boolean)Config.CLIENT.enableWindEffect.get())
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.enableWindEffect")})
            .setSaveConsumer(Config.CLIENT.enableWindEffect::set)
            .build()
      );
      renderCategory.addEntry(
         entryBuilder.startIntSlider(
               Component.translatable("option.explosionoverhaul.windSpeedMultiplier"), (int)((Double)Config.CLIENT.windSpeedMultiplier.get() * 100.0), 100, 200
            )
            .setDefaultValue(100)
            .setTextGetter(value -> Component.literal(String.format("%.2fx", value.intValue() / 100.0)))
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.windSpeedMultiplier")})
            .setSaveConsumer(newValue -> Config.CLIENT.windSpeedMultiplier.set(newValue.intValue() / 100.0))
            .build()
      );
      ConfigCategory cameraCategory = builder.getOrCreateCategory(Component.translatable("category.explosionoverhaul.camera"));
      cameraCategory.addEntry(
         entryBuilder.startBooleanToggle(Component.translatable("option.explosionoverhaul.enableCameraShake"), (Boolean)Config.CLIENT.enableCameraShake.get())
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.enableCameraShake")})
            .setSaveConsumer(Config.CLIENT.enableCameraShake::set)
            .build()
      );
      cameraCategory.addEntry(
         entryBuilder.startIntSlider(
               Component.translatable("option.explosionoverhaul.cameraShakeAmplifier"), (int)((Double)Config.CLIENT.cameraShakeAmplifier.get() * 10.0), 0, 100
            )
            .setDefaultValue(10)
            .setTextGetter(value -> Component.literal(String.format("%.1fx", value.intValue() / 10.0)))
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.cameraShakeAmplifier")})
            .setSaveConsumer(newValue -> Config.CLIENT.cameraShakeAmplifier.set(newValue.intValue() / 10.0))
            .build()
      );
      cameraCategory.addEntry(entryBuilder.startTextDescription(Component.translatable("option.explosionoverhaul.cameraServerHeader")).build());
      cameraCategory.addEntry(
         entryBuilder.startBooleanToggle(Component.translatable("option.explosionoverhaul.enablePlayerShake"), (Boolean)Config.COMMON.enablePlayerShake.get())
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.enablePlayerShake")})
            .setSaveConsumer(Config.COMMON.enablePlayerShake::set)
            .build()
      );
      cameraCategory.addEntry(
         entryBuilder.startIntSlider(
               Component.translatable("option.explosionoverhaul.playerShakeAmplifier"), (int)((Double)Config.COMMON.playerShakeAmplifier.get() * 10.0), 0, 100
            )
            .setDefaultValue(10)
            .setTextGetter(value -> Component.literal(String.format("%.1fx", value.intValue() / 10.0)))
            .setTooltip(new Component[]{Component.translatable("option.explosionoverhaul.playerShakeAmplifier")})
            .setSaveConsumer(newValue -> Config.COMMON.playerShakeAmplifier.set(newValue.intValue() / 10.0))
            .build()
      );
      ConfigCategory scanCategory = builder.getOrCreateCategory(Component.translatable("category.explosionoverhaul.scan"));
      scanCategory.addEntry(entryBuilder.startTextDescription(Component.translatable("option.explosionoverhaul.scanSettingsHeader")).build());
      int availableCores = Runtime.getRuntime().availableProcessors();
      int maxThreads = Math.min(32, availableCores);
      scanCategory.addEntry(
         entryBuilder.startIntSlider(
               Component.translatable("option.explosionoverhaul.maxScanThreads"), (Integer)Config.COMMON.scan.maxScanThreads.get(), 0, maxThreads
            )
            .setDefaultValue(0)
            .setTextGetter(value -> value == 0 ? Component.literal("Auto (" + availableCores + " threads)") : Component.literal(String.valueOf(value)))
            .setTooltip(
               new Component[]{
                  Component.literal(
                     "Maximum number of threads to use for chunk scanning.\n0 = Auto-detect (recommended): automatically uses all "
                        + availableCores
                        + " available threads\n1 = Single-threaded (slowest but safest for low-end servers)\n2-"
                        + maxThreads
                        + " = Custom thread count (available range for your system)\nYour system supports up to "
                        + availableCores
                        + " threads.\nMore threads = faster scanning but higher CPU usage."
                  )
               }
            )
            .setSaveConsumer(Config.COMMON.scan.maxScanThreads::set)
            .build()
      );
      scanCategory.addEntry(
         entryBuilder.startIntSlider(
               Component.translatable("option.explosionoverhaul.cpuUsagePercent"), (Integer)Config.COMMON.scan.cpuUsagePercent.get(), 1, 100
            )
            .setDefaultValue(75)
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.cpuUsagePercent")})
            .setSaveConsumer(Config.COMMON.scan.cpuUsagePercent::set)
            .build()
      );
      scanCategory.addEntry(
         entryBuilder.startBooleanToggle(
               Component.translatable("option.explosionoverhaul.enableBlockIndexing"), (Boolean)Config.COMMON.scan.enableBlockIndexing.get()
            )
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.enableBlockIndexing")})
            .setSaveConsumer(Config.COMMON.scan.enableBlockIndexing::set)
            .build()
      );
      scanCategory.addEntry(
         entryBuilder.startBooleanToggle(
               Component.translatable("option.explosionoverhaul.showScanProgressHUD"), (Boolean)Config.COMMON.scan.showScanProgressHUD.get()
            )
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.showScanProgressHUD")})
            .setSaveConsumer(Config.COMMON.scan.showScanProgressHUD::set)
            .build()
      );
      ConfigCategory soundsCategory = builder.getOrCreateCategory(Component.translatable("category.explosionoverhaul.sounds"));
      soundsCategory.addEntry(
         entryBuilder.startBooleanToggle(
               Component.translatable("option.explosionoverhaul.enableAdvancedSoundSpeed"), (Boolean)Config.COMMON.enableAdvancedSoundSpeed.get()
            )
            .setDefaultValue(false)
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.enableAdvancedSoundSpeed")})
            .setSaveConsumer(Config.COMMON.enableAdvancedSoundSpeed::set)
            .build()
      );
      ConfigCategory concussionCategory = builder.getOrCreateCategory(Component.translatable("category.explosionoverhaul.concussion"));
      concussionCategory.addEntry(
         entryBuilder.startBooleanToggle(Component.translatable("option.explosionoverhaul.enableConcussion"), (Boolean)Config.CLIENT.enableConcussion.get())
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.enableConcussion")})
            .setSaveConsumer(Config.CLIENT.enableConcussion::set)
            .build()
      );
      concussionCategory.addEntry(
         entryBuilder.startIntSlider(
               Component.translatable("option.explosionoverhaul.concussionDurationMultiplier"),
               (int)((Double)Config.CLIENT.concussionDurationMultiplier.get() * 100.0),
               0,
               500
            )
            .setDefaultValue(100)
            .setTextGetter(value -> Component.literal(String.format("%.2fx", value.intValue() / 100.0)))
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.concussionDurationMultiplier")})
            .setSaveConsumer(newValue -> Config.CLIENT.concussionDurationMultiplier.set(newValue.intValue() / 100.0))
            .build()
      );
      concussionCategory.addEntry(
         entryBuilder.startIntSlider(
               Component.translatable("option.explosionoverhaul.concussionChanceMultiplier"),
               (int)((Double)Config.CLIENT.concussionChanceMultiplier.get() * 100.0),
               0,
               500
            )
            .setDefaultValue(100)
            .setTextGetter(value -> Component.literal(value + "%"))
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.concussionChanceMultiplier")})
            .setSaveConsumer(newValue -> Config.CLIENT.concussionChanceMultiplier.set(newValue.intValue() / 100.0))
            .build()
      );
      concussionCategory.addEntry(
         entryBuilder.startBooleanToggle(
               Component.translatable("option.explosionoverhaul.enableHeartbeatPulse"), (Boolean)Config.CLIENT.enableHeartbeatPulse.get()
            )
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.enableHeartbeatPulse")})
            .setSaveConsumer(Config.CLIENT.enableHeartbeatPulse::set)
            .build()
      );
      concussionCategory.addEntry(
         entryBuilder.startBooleanToggle(Component.translatable("option.explosionoverhaul.enableCameraSway"), (Boolean)Config.CLIENT.enableCameraSway.get())
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.enableCameraSway")})
            .setSaveConsumer(Config.CLIENT.enableCameraSway::set)
            .build()
      );
      concussionCategory.addEntry(
         entryBuilder.startIntSlider(
               Component.translatable("option.explosionoverhaul.cameraSwayIntensity"), (int)((Double)Config.CLIENT.cameraSwayIntensity.get() * 100.0), 0, 500
            )
            .setDefaultValue(100)
            .setTextGetter(value -> Component.literal(String.format("%.2fx", value.intValue() / 100.0)))
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.cameraSwayIntensity")})
            .setSaveConsumer(newValue -> Config.CLIENT.cameraSwayIntensity.set(newValue.intValue() / 100.0))
            .build()
      );
      concussionCategory.addEntry(
         entryBuilder.startBooleanToggle(Component.translatable("option.explosionoverhaul.enableDeafness"), (Boolean)Config.CLIENT.enableDeafness.get())
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.enableDeafness")})
            .setSaveConsumer(Config.CLIENT.enableDeafness::set)
            .build()
      );
      concussionCategory.addEntry(
         entryBuilder.startBooleanToggle(Component.translatable("option.explosionoverhaul.enableLowPass"), (Boolean)Config.CLIENT.enableLowPass.get())
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.enableLowPass")})
            .setSaveConsumer(Config.CLIENT.enableLowPass::set)
            .build()
      );
      concussionCategory.addEntry(
         entryBuilder.startIntSlider(
               Component.translatable("option.explosionoverhaul.deafnessChanceMultiplier"),
               (int)((Double)Config.CLIENT.deafnessChanceMultiplier.get() * 100.0),
               0,
               500
            )
            .setDefaultValue(100)
            .setTextGetter(value -> Component.literal(value + "%"))
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.deafnessChanceMultiplier")})
            .setSaveConsumer(newValue -> Config.CLIENT.deafnessChanceMultiplier.set(newValue.intValue() / 100.0))
            .build()
      );
      concussionCategory.addEntry(
         entryBuilder.startIntSlider(
               Component.translatable("option.explosionoverhaul.lowPassChanceMultiplier"),
               (int)((Double)Config.CLIENT.lowPassChanceMultiplier.get() * 100.0),
               0,
               500
            )
            .setDefaultValue(100)
            .setTextGetter(value -> Component.literal(value + "%"))
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.lowPassChanceMultiplier")})
            .setSaveConsumer(newValue -> Config.CLIENT.lowPassChanceMultiplier.set(newValue.intValue() / 100.0))
            .build()
      );
      concussionCategory.addEntry(
         entryBuilder.startBooleanToggle(Component.translatable("option.explosionoverhaul.showHeartbeatHUD"), (Boolean)Config.CLIENT.showHeartbeatHUD.get())
            .setDefaultValue(false)
            .setTooltip(new Component[]{Component.translatable("tooltip.explosionoverhaul.showHeartbeatHUD")})
            .setSaveConsumer(Config.CLIENT.showHeartbeatHUD::set)
            .build()
      );
      ConfigCategory blacklistCategory = builder.getOrCreateCategory(Component.translatable("category.explosionoverhaul.blacklists"));
      blacklistCategory.addEntry(
         new ModConfigScreen.LinkButtonEntry(
            Component.translatable("option.explosionoverhaul.blacklist_button"),
            Component.translatable("tooltip.explosionoverhaul.blacklist_button"),
            () -> Minecraft.getInstance().setScreen(new BlacklistScreen(parent))
         )
      );
      return builder.build();
   }

   private static Component[] generateCraterTable(double multiplier) {
      List<Component> lines = new ArrayList<>();
      lines.add(Component.translatable("tooltip.explosionoverhaul.craterSizeMultiplier.title"));
      lines.add(Component.literal(""));
      lines.add(Component.literal("§bPower §8| §aApprox. Diameter"));
      lines.add(Component.literal("§7--------------------------"));
      int[] powerLevels = new int[]{4, 10, 20, 30, 40, 50, 60, 70, 80, 90, 100};

      for (int power : powerLevels) {
         float baseRadius = CraterDeformer.calculateRadius(power);
         float diameter = (float)(baseRadius * multiplier * 2.0);
         String formattedLine = String.format("§f%-12d§8| §a~%.1f blocks", power, diameter);
         lines.add(Component.literal(formattedLine));
      }

      lines.add(Component.literal("§7--------------------------"));
      lines.add(Component.translatable("tooltip.explosionoverhaul.craterSizeMultiplier.footer"));
      lines.add(Component.literal(""));
      lines.add(Component.translatable("tooltip.explosionoverhaul.craterShapeInfo"));
      return lines.toArray(new Component[0]);
   }

   public static class LinkButtonEntry extends AbstractConfigListEntry<Object> {
      private final Button button;
      private final Component tooltip;

      public LinkButtonEntry(Component fieldName, Component tooltip, Runnable action) {
         super(fieldName, false);
         this.tooltip = tooltip;
         this.button = Button.builder(fieldName, b -> action.run()).build();
         this.button.setWidth(200);
      }

      public void render(
         GuiGraphics graphics, int index, int y, int x, int entryWidth, int entryHeight, int mouseX, int mouseY, boolean isSelected, float delta
      ) {
         this.button.setX(x + entryWidth / 2 - 100);
         this.button.setY(y);
         this.button.render(graphics, mouseX, mouseY, delta);
         if (mouseX >= this.button.getX()
            && mouseX <= this.button.getX() + this.button.getWidth()
            && mouseY >= this.button.getY()
            && mouseY <= this.button.getY() + this.button.getHeight()) {
            graphics.renderTooltip(Minecraft.getInstance().font, this.tooltip, mouseX, mouseY);
         }
      }

      public List<? extends GuiEventListener> children() {
         return Collections.singletonList(this.button);
      }

      public List<? extends NarratableEntry> narratables() {
         return Collections.singletonList(this.button);
      }

      public Object getValue() {
         return null;
      }

      public Optional<Object> getDefaultValue() {
         return Optional.empty();
      }

      public void save() {
      }
   }
}

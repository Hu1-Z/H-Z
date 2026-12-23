package com.macatmovie.livingwind.client.gui;

import com.electronwill.nightconfig.core.UnmodifiableConfig;
import com.electronwill.nightconfig.core.UnmodifiableConfig.Entry;
import com.macatmovie.livingwind.config.ClientWindConfig;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.neoforge.client.gui.ConfigurationScreen.ConfigurationSectionScreen;
import net.neoforged.neoforge.client.gui.ConfigurationScreen.ConfigurationSectionScreen.Context;
import net.neoforged.neoforge.client.gui.ConfigurationScreen.ConfigurationSectionScreen.Element;
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue;
import net.neoforged.neoforge.common.ModConfigSpec.ListValueSpec;
import net.neoforged.neoforge.common.ModConfigSpec.Range;
import net.neoforged.neoforge.common.ModConfigSpec.ValueSpec;
import org.jetbrains.annotations.Nullable;

public final class LivingWindConfigurationSectionScreen extends ConfigurationSectionScreen {
   private static final List<String> COMMON_COMPAT = List.of(
      "fallingLeavesPlus",
      "theBeyond",
      "seasonalCompatibility",
      "createWindmills",
      "aeronautics",
      "highSeas",
      "createAtmospherics",
      "smallShips",
      "treasureBalloons",
      "delightOfFlight",
      "superbWarfare",
      "gliderWind"
   );
   private final Map<String, LivingWindConfigurationSectionScreen.SectionInfo> commonSections = new LinkedHashMap<>();

   public LivingWindConfigurationSectionScreen(Screen parent, Type type, ModConfig modConfig, Component title) {
      super(parent, type, modConfig, title);
   }

   private LivingWindConfigurationSectionScreen(
      Context parentContext, Screen parent, Map<String, Object> valueSpecs, String key, Set<? extends Entry> entrySet, Component title
   ) {
      super(parentContext, parent, valueSpecs, key, entrySet, title);
   }

   @Nullable
   protected Element createSection(String key, UnmodifiableConfig subconfig, UnmodifiableConfig subsection) {
      if (subconfig.isEmpty()) {
         return null;
      } else {
         Component sectionName = this.getTranslationComponent(key);
         if (this.context.keylist().isEmpty() && "dimensions".equals(key)) {
            Component help = Component.literal("Configure wind behavior in each dimension.");
            Button open = Button.builder(
                  Component.translatable("livingwind.config.configure"), button -> this.minecraft.setScreen(new DimensionSettingsScreen(this))
               )
               .tooltip(Tooltip.create(help))
               .width(150)
               .build();
            return new Element(Component.translatable("livingwind.config.dimensionModes"), help, open, false);
         } else if (this.context.keylist().isEmpty() && COMMON_COMPAT.contains(key)) {
            this.commonSections.put(key, new LivingWindConfigurationSectionScreen.SectionInfo(subconfig.valueMap(), subsection.entrySet(), sectionName));
            return null;
         } else {
            Button open = Button.builder(
                  Component.translatable("livingwind.config.configure"),
                  button -> this.minecraft
                     .setScreen(
                        (Screen)this.sectionCache
                           .computeIfAbsent(
                              key,
                              ignored -> new LivingWindConfigurationSectionScreen(
                                 this.context, this, subconfig.valueMap(), key, subsection.entrySet(), sectionName
                              )
                           )
                     )
               )
               .tooltip(Tooltip.create(this.shortTooltip(key, null)))
               .width(150)
               .build();
            return new Element(sectionName, this.shortTooltip(key, null), open, false);
         }
      }
   }

   protected Collection<? extends Element> createSyntheticValues() {
      if (this.commonSections.isEmpty()) {
         return super.createSyntheticValues();
      }

      Component label = Component.translatable("livingwind.config.section.compatibility");
      Component help = Component.literal("Configure integrations with other mods.");
      Button open = Button.builder(
            Component.translatable("livingwind.config.configure"),
            b -> this.minecraft
               .setScreen(new LivingWindCommonCompatibilityScreen(this, new ArrayList<>(this.commonSections.keySet()), this::openCommonSection))
         )
         .tooltip(Tooltip.create(help))
         .width(150)
         .build();
      return List.of(new Element(label, help, open, false));
   }

   private void openCommonSection(String key, Screen backScreen) {
      LivingWindConfigurationSectionScreen.SectionInfo info = this.commonSections.get(key);
      if (info != null) {
         this.minecraft.setScreen(new LivingWindConfigurationSectionScreen(this.context, backScreen, info.specs(), key, info.entries(), info.title()));
      }
   }

   protected Component getTooltipComponent(String key, Range<?> range) {
      if ("checkShelter".equals(key) && this.context.keylist().contains("entityWind")) {
         return Component.translatableWithFallback(
            "livingwind.config.entityWindCheckShelter.tooltip",
            "ON: Keep entity wind limited to exposed areas. OFF: Skip per-entity shelter checks for better performance, allowing wind to move entities indoors and underground. Particle and sound shelter are unaffected."
         );
      }

      String description;
      if ("responseMultipliers".equals(key)) {
         description = "Adjust wind response for individual particles (0 = none, 1 = normal).";
      } else if ("filter".equals(key)) {
         description = "Edit additional IDs in the particle wind blacklist.";
      } else {
         description = this.getComment(key);
         if (description == null) {
            description = "";
         }

         description = description.replace('\n', ' ').trim();
         if (description.startsWith("Optional ")) {
            description = description.substring(9);
         }

         int end = description.indexOf(". ");
         if (end > 10) {
            description = description.substring(0, end + 1);
         }

         if (description.length() > 125) {
            description = description.substring(0, 122).trim() + "...";
         }
      }

      return Component.translatableWithFallback(this.getTranslationKey(key) + ".tooltip", description);
   }

   private Component shortTooltip(String key, Range<?> range) {
      return this.getTooltipComponent(key, range);
   }

   @Nullable
   protected Element createBooleanValue(String key, ValueSpec spec, Supplier<Boolean> source, Consumer<Boolean> target) {
      if ("streamsReflowingDefaultsMigrated".equals(key) && this.context.keylist().contains("particleWind")) {
         return null;
      } else {
         return "showHud".equals(key) && this.context.keylist().contains("debug") ? null : super.createBooleanValue(key, spec, source, target);
      }
   }

   @Nullable
   protected <T extends Enum<T>> Element createEnumValue(String key, ValueSpec spec, Supplier<T> source, Consumer<T> target) {
      if (!this.context.keylist().contains("dimensions") || !"netherWindMode".equals(key) && !"endWindMode".equals(key) && !"defaultDimensionMode".equals(key)) {
         return "hudMode".equals(key) && this.context.keylist().contains("debug")
            ? super.createEnumValue(key, spec, () -> ClientWindConfig.debugHudMode(), next -> {
               ClientWindConfig.DEBUG_HUD.set(false);
               target.accept((T)next);
            })
            : super.createEnumValue(key, spec, source, target);
      } else {
         return null;
      }
   }

   @Nullable
   protected Element createDoubleValue(final String key, ValueSpec spec, Supplier<Double> source, final Consumer<Double> target) {
      if (("volume".equals(key) || "directionalWindVolume".equals(key)) && this.context.keylist().contains("windAudio")
         || "windImpact".equals(key) && this.context.keylist().contains("fancyWorldAnimations")
         || "forceMultiplier".equals(key) && this.context.keylist().contains("aeronautics")
         || "windMultiplier".equals(key)
            && (
               this.context.keylist().contains("treasureBalloons")
                  || this.context.keylist().contains("delightOfFlight")
                  || this.context.keylist().contains("superbWarfare")
                  || this.context.keylist().contains("createAtmospherics")
            )
         || "strengthFluctuation".equals(key) && this.context.keylist().contains("weather")
         || this.context.keylist().contains("entityWind")
            && ("clearWeatherMultiplier".equals(key) || "rainMultiplier".equals(key) || "thunderMultiplier".equals(key))) {
         final boolean percent = "strengthFluctuation".equals(key);
         final double maxVolume = this.context.keylist().contains("createAtmospherics")
            ? 3.0
            : (
               percent
                  ? 1.0
                  : (
                     "windImpact".equals(key)
                        ? 12.0
                        : (
                           !"forceMultiplier".equals(key)
                                 && !"windMultiplier".equals(key)
                                 && (
                                    !this.context.keylist().contains("entityWind")
                                       || !"clearWeatherMultiplier".equals(key) && !"rainMultiplier".equals(key) && !"thunderMultiplier".equals(key)
                                 )
                              ? 3.0
                              : 5.0
                        )
                  )
            );
         final double actualInitial = Math.max(0.0, Math.min(maxVolume, source.get()));
         double initial = actualInitial / maxVolume;
         AbstractSliderButton slider = new AbstractSliderButton(
            0,
            0,
            150,
            20,
            Component.literal(percent ? String.format(Locale.ROOT, "%.0f%%", actualInitial * 100.0) : String.format(Locale.ROOT, "%.2f", actualInitial)),
            initial
         ) {
            private double lastApplied = actualInitial;

            protected void updateMessage() {
               double actual = Math.round(this.value * maxVolume * 100.0) / 100.0;
               this.setMessage(Component.literal(percent ? String.format(Locale.ROOT, "%.0f%%", actual * 100.0) : String.format(Locale.ROOT, "%.2f", actual)));
            }

            protected void applyValue() {
               double actual = Math.round(this.value * maxVolume * 100.0) / 100.0;
               if (Double.compare(actual, this.lastApplied) != 0) {
                  this.lastApplied = actual;
                  target.accept(actual);
                  LivingWindConfigurationSectionScreen.this.onChanged(key);
               }

               this.updateMessage();
            }
         };
         return new Element(this.getTranslationComponent(key), this.shortTooltip(key, null), slider, false);
      } else {
         return super.createDoubleValue(key, spec, source, target);
      }
   }

   @Nullable
   protected <T> Element createList(String key, ListValueSpec spec, ConfigValue<List<T>> list) {
      if ("projectileBlacklistExceptions".equals(key) && this.context.keylist().contains("entityWind")) {
         return null;
      } else if ("projectileBlacklist".equals(key) && this.context.keylist().contains("entityWind")) {
         Component name = this.getTranslationComponent(key);
         Component help = Component.literal("Protect selected projectile types from wind deflection; only checked when projectile wind is enabled.");
         Button open = Button.builder(Component.translatable("livingwind.config.edit"), button -> this.minecraft.setScreen(new ProjectileBlacklistScreen(this)))
            .tooltip(Tooltip.create(help))
            .build();
         return new Element(name, help, open, false);
      } else if ("dimensionModes".equals(key) && this.context.keylist().contains("dimensions")) {
         Component name = this.getTranslationComponent(key);
         Button open = Button.builder(Component.translatable("livingwind.config.edit"), button -> this.minecraft.setScreen(new DimensionSettingsScreen(this)))
            .tooltip(Tooltip.create(Component.literal("Set wind behavior for each dimension.")))
            .build();
         return new Element(name, Component.literal("Choose a mode for each dimension."), open, false);
      } else if ("dimensionBlacklist".equals(key) && this.context.keylist().contains("dimensions")) {
         return null;
      } else if ("builtinBlacklistExceptions".equals(key) && this.context.keylist().contains("particleWind")) {
         return null;
      } else if ("leafTypeOverrides".equals(key) && this.context.keylist().contains("windLeaves")) {
         Component name = this.getTranslationComponent(key);
         Button open = Button.builder(
               Component.translatable("livingwind.config.configure"),
               button -> this.minecraft
                  .setScreen(new LeafTypeMappingScreen(this, (List<? extends String>)ClientWindConfig.LEAF_TYPE_OVERRIDES.get(), values -> {
                     ClientWindConfig.LEAF_TYPE_OVERRIDES.set(values);
                     ClientWindConfig.LEAF_TYPE_OVERRIDES.save();
                  }))
            )
            .tooltip(Tooltip.create(this.shortTooltip(key, null)))
            .build();
         return new Element(name, this.shortTooltip(key, null), open, false);
      } else if ("filter".equals(key) && this.context.keylist().contains("particleWind")) {
         Component name = this.getTranslationComponent(key);
         Button open = Button.builder(Component.translatable("livingwind.config.edit"), button -> this.minecraft.setScreen(new ParticleFilterListScreen(this)))
            .tooltip(Tooltip.create(this.shortTooltip(key, null)))
            .build();
         return new Element(name, this.shortTooltip(key, null), open, false);
      } else if ("blockEmitterOverrides".equals(key) && this.context.keylist().contains("ambientParticles")) {
         Component name = this.getTranslationComponent(key);
         Component help = Component.literal("Customize which blocks emit tiny windblown pixels, including mod compatibility presets.");
         Button open = Button.builder(Component.translatable("livingwind.config.edit"), button -> this.minecraft.setScreen(new AmbientEmitterListScreen(this)))
            .tooltip(Tooltip.create(help))
            .build();
         return new Element(name, help, open, false);
      } else if ("responseMultipliers".equals(key) && this.context.keylist().contains("particleWind")) {
         Component name = this.getTranslationComponent(key);
         Button open = Button.builder(
               Component.translatable("livingwind.config.edit"), button -> this.minecraft.setScreen(new ParticleResponseMultiplierListScreen(this))
            )
            .tooltip(Tooltip.create(this.shortTooltip(key, null)))
            .build();
         return new Element(name, this.shortTooltip(key, null), open, false);
      } else {
         return super.createList(key, spec, list);
      }
   }

   private record SectionInfo(Map<String, Object> specs, Set<? extends Entry> entries, Component title) {
   }
}

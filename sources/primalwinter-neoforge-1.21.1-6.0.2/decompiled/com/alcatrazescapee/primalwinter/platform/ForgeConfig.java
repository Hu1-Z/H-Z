package com.alcatrazescapee.primalwinter.platform;

import com.alcatrazescapee.primalwinter.util.ConfigPacket;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue;
import net.neoforged.neoforge.network.PacketDistributor;

public class ForgeConfig extends Config {
   public final ModConfigSpec common;
   public final ModConfigSpec client;
   private final ConfigValue<List<? extends String>> winterDimensions;
   private final ConfigValue<String> fogColorDayValue;
   private final ConfigValue<String> fogColorNightValue;
   private int fogColorDayCache = -1;
   private int fogColorNightCache = -1;

   ForgeConfig() {
      Builder common = new Builder();
      Builder client = new Builder();
      this.enableWeatherCommand = common.comment(new String[]{"", " Should the vanilla /weather be disabled?"})
         .translation(this.key("enableWeatherCommand"))
         .gameRestart()
         .define("enableWeatherCommand", false);
      this.enableSnowAccumulationDuringWorldgen = common.comment(
            new String[]{
               "",
               " If true, snow will be layered higher than one layer during world generation.",
               "",
               " Note: due to snow layers being > 1 block tall, this tends to prevent most passive (and hostile) mob spawning on the surface, since there are no places to spawn."
            }
         )
         .translation(this.key("enableSnowAccumulationDuringWorldgen"))
         .define("enableSnowAccumulationDuringWorldgen", false);
      this.enableSnowAccumulationDuringWeather = common.comment(new String[]{"", "If true, snow will be layered higher than one layer during weather (snow)."})
         .translation(this.key("enableSnowAccumulationDuringWeather"))
         .define("enableSnowAccumulationDuringWeather", true);
      this.winterDimensions = common.comment(
            new String[]{
               "",
               " A list of dimensions that will be modified by Primal Winter.",
               " Dimensions on this list, and all biomes that they may generate, **will** be modified. Note that this means if a biome is generated in a winter dimension, and a non-winter dimension **that biome will be broken**."
            }
         )
         .translation(this.key("winterDimensions"))
         .defineListAllowEmpty(
            "winterDimensions",
            () -> List.of(Level.OVERWORLD.location().toString()),
            () -> Level.OVERWORLD.location().toString(),
            o -> o instanceof String s && ResourceLocation.tryParse(s) != null
         );
      this.fogDensity = client.comment(new String[]{"", " How dense the fog effect during a snowstorm is."})
         .translation(this.key("fogDensity"))
         .defineInRange("fogDensity", 0.1, 0.0, 1.0);
      this.snowDensity = client.comment(
            new String[]{
               "", " How visually dense the snow weather effect is. Normally, vanilla sets this to 5 with fast graphics, and 10 with fancy graphics."
            }
         )
         .translation(this.key("snowDensity"))
         .defineInRange("snowDensity", 15, 1, 15);
      this.snowSounds = client.comment(new String[]{"", " Enable snow (actually rain) weather sounds."})
         .translation(this.key("snowSounds"))
         .define("snowSounds", true);
      this.windSounds = client.comment(new String[]{"", "Enable wind / snow storm weather sounds."})
         .translation(this.key("windSounds"))
         .define("windSounds", true);
      this.fogColorDay = () -> this.fogColorDayCache;
      this.fogColorDayValue = client.comment(new String[]{"", " This is the fog color during the day. It must be an RGB hex string."})
         .translation(this.key("fogColorDay"))
         .define("fogColorDay", "bfbfd8", this::isColor);
      this.fogColorNight = () -> this.fogColorNightCache;
      this.fogColorNightValue = client.comment(new String[]{"", " This is the fog color during the night. It must be an RGB hex string."})
         .translation(this.key("fogColorNight"))
         .define("fogColorNight", "0c0c19", this::isColor);
      this.common = common.build();
      this.client = client.build();
   }

   public void updateCaches() {
      this.fogColorDayCache = this.extractColor(this.fogColorDayValue);
      this.fogColorNightCache = this.extractColor(this.fogColorNightValue);
   }

   @Override
   protected Collection<ResourceKey<Level>> winterDimensions() {
      return ((List)this.winterDimensions.get())
         .stream()
         .<ResourceLocation>map(ResourceLocation::tryParse)
         .filter(Objects::nonNull)
         .map(e -> ResourceKey.create(Registries.DIMENSION, e))
         .toList();
   }

   @Override
   protected void syncTo(ServerPlayer player, ConfigPacket packet) {
      PacketDistributor.sendToPlayer(player, packet, new CustomPacketPayload[0]);
   }

   private String key(String path) {
      return "primalwinter.config." + path;
   }

   private boolean isColor(Object o) {
      if (o instanceof String s) {
         try {
            Integer.parseInt(s, 16);
            return true;
         } catch (NumberFormatException e) {
            return false;
         }
      } else {
         return false;
      }
   }

   private int extractColor(ConfigValue<String> value) {
      try {
         return Integer.parseInt((String)value.get());
      } catch (NumberFormatException e) {
         return -1;
      }
   }
}

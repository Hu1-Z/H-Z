package com.duffopuffo.weatherglass.client;

import com.duffopuffo.weatherglass.WeatherGlass;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.LevelResource;
import org.jetbrains.annotations.Nullable;

public final class PlainGlass {
   private static final Path FILE = Path.of("config", "weatherglass-no-weather.txt");
   private static final String[] WORDS = new String[]{"no weather", "senza meteo"};
   private static final Map<String, Set<Long>> ALL = new HashMap<>();
   private static volatile Set<Long> current = ConcurrentHashMap.newKeySet();
   @Nullable
   private static ClientLevel currentLevel;
   private static boolean loaded;
   private static int ticks;

   private PlainGlass() {
   }

   public static boolean named(ItemStack stack) {
      if (stack.has(DataComponents.CUSTOM_NAME) && stack.getItem() instanceof BlockItem item && GlassBlocks.is(item.getBlock().defaultBlockState())) {
         String name = stack.getHoverName().getString().toLowerCase(Locale.ROOT);

         for (String word : WORDS) {
            if (name.contains(word)) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   @Nullable
   public static Component tooltip(ItemStack stack) {
      return named(stack) ? Component.translatable("weatherglass.no_weather.tooltip").withStyle(ChatFormatting.DARK_GRAY) : null;
   }

   public static boolean has(BlockPos pos) {
      Set<Long> places = current;
      return !places.isEmpty() && places.contains(pos.asLong());
   }

   public static boolean placing(ItemStack stack, BlockPos pos) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.level == null) {
         return false;
      }

      update(mc);
      long at = pos.asLong();
      boolean had = current.contains(at);
      boolean plain = named(stack);
      if (plain != had) {
         if (plain) {
            current.add(at);
         } else {
            current.remove(at);
         }

         changed(mc, pos);
      }

      return had;
   }

   public static void failed(BlockPos pos, boolean had) {
      Minecraft mc = Minecraft.getInstance();
      long at = pos.asLong();
      if (current.contains(at) != had) {
         if (had) {
            current.add(at);
         } else {
            current.remove(at);
         }

         changed(mc, pos);
      }
   }

   public static void tick(Minecraft mc) {
      update(mc);
      ClientLevel level = mc.level;
      if (level != null && !current.isEmpty() && ++ticks % 100 == 0) {
         MutableBlockPos pos = new MutableBlockPos();
         boolean removed = current.removeIf(at -> {
            pos.set(at);
            return level.hasChunkAt(pos) && !GlassBlocks.is(level.getBlockState(pos));
         });
         if (removed) {
            save();
         }
      }
   }

   private static void update(Minecraft mc) {
      ClientLevel level = mc.level;
      if (level != currentLevel) {
         currentLevel = level;
         if (level == null) {
            current = ConcurrentHashMap.newKeySet();
         } else {
            load();
            current = ALL.computeIfAbsent(world(mc) + "|" + level.dimension().location(), key -> ConcurrentHashMap.newKeySet());
            if (!current.isEmpty()) {
               mc.levelRenderer.allChanged();
            }
         }
      }
   }

   private static String world(Minecraft mc) {
      if (mc.getSingleplayerServer() != null) {
         Path root = mc.getSingleplayerServer().getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();
         return "local:" + (root.getFileName() != null ? root.getFileName().toString() : "world");
      } else {
         return mc.getCurrentServer() != null ? "server:" + mc.getCurrentServer().ip.toLowerCase(Locale.ROOT) : "server:?";
      }
   }

   private static void changed(Minecraft mc, BlockPos pos) {
      mc.levelRenderer.setBlocksDirty(pos.getX(), pos.getY(), pos.getZ(), pos.getX(), pos.getY(), pos.getZ());
      save();
   }

   private static void load() {
      if (!loaded) {
         loaded = true;
         if (Files.exists(FILE)) {
            try {
               for (String line : Files.readAllLines(FILE, StandardCharsets.UTF_8)) {
                  int split = line.lastIndexOf(32);
                  if (!line.isBlank() && !line.startsWith("#") && split >= 0) {
                     try {
                        String[] xyz = line.substring(split + 1).split(",");
                        long at = BlockPos.asLong(Integer.parseInt(xyz[0]), Integer.parseInt(xyz[1]), Integer.parseInt(xyz[2]));
                        ALL.computeIfAbsent(line.substring(0, split), key -> ConcurrentHashMap.newKeySet()).add(at);
                     } catch (RuntimeException var6) {
                     }
                  }
               }
            } catch (IOException e) {
               WeatherGlass.LOG.warn("Weather Glass: could not read {}", FILE, e);
            }
         }
      }
   }

   private static void save() {
      List<String> lines = new ArrayList<>();
      lines.add("# Weather Glass: places of glass named \"no weather\" (or \"senza meteo\"), kept free of the weather. world|dimension x,y,z");

      for (Entry<String, Set<Long>> entry : ALL.entrySet()) {
         for (long at : entry.getValue()) {
            lines.add(entry.getKey() + " " + BlockPos.getX(at) + "," + BlockPos.getY(at) + "," + BlockPos.getZ(at));
         }
      }

      try {
         Files.createDirectories(FILE.getParent());
         Files.write(FILE, lines, StandardCharsets.UTF_8);
      } catch (IOException e) {
         WeatherGlass.LOG.warn("Weather Glass: could not write {}", FILE, e);
      }
   }
}

package dev.lootchest.admin;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.loading.FMLPaths;
import org.slf4j.Logger;

public final class SoundPadCatalog {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final String FILE_NAMESPACE = "lootchest_soundpad";
   static final ResourceLocation DETSTVO = ResourceLocation.fromNamespaceAndPath("lootchestadmin", "detstvo_ili");
   private static final int MAX_VANILLA_SOUNDS = 64;
   private static final int MAX_CUSTOM_SOUNDS = 128;
   private static final long MAX_FILE_SIZE = 33554432L;

   private SoundPadCatalog() {
   }

   public static void initialize() {
      try {
         Files.createDirectories(directory());
         copyDefault("README.txt");
         copyDefault("minecraft-sounds.json");
      } catch (IOException var1) {
         LOGGER.warn("Could not initialize the soundpad directory", var1);
      }
   }

   public static Path directory() {
      return FMLPaths.GAMEDIR.get().resolve("soundpad");
   }

   private static void copyDefault(String var0) throws IOException {
      Path var1 = directory().resolve(var0);
      if (!Files.exists(var1, LinkOption.NOFOLLOW_LINKS)) {
         try (InputStream var2 = SoundPadCatalog.class.getResourceAsStream("/soundpad/" + var0)) {
            if (var2 != null) {
               Files.copy(var2, var1);
            }
         }
      }
   }

   public static List<SoundPadCatalog.Clip> read() {
      ArrayList var0 = new ArrayList();
      Path var1 = directory().resolve("minecraft-sounds.json");

      try {
         if (Files.isRegularFile(var1, LinkOption.NOFOLLOW_LINKS) && Files.size(var1) < 100000L) {
            try (BufferedReader var2 = Files.newBufferedReader(var1)) {
               for (JsonElement var4 : JsonParser.parseReader(var2).getAsJsonArray()) {
                  JsonObject var5 = var4.getAsJsonObject();
                  ResourceLocation var6 = ResourceLocation.tryParse(var5.get("id").getAsString());
                  if (var6 != null && BuiltInRegistries.SOUND_EVENT.containsKey(var6) && var0.stream().noneMatch(var1x -> var1x.id().equals(var6))) {
                     var0.add(new SoundPadCatalog.Clip(var6, shortName(var5.get("name").getAsString()), null));
                     if (var0.size() == 64) {
                        break;
                     }
                  }
               }
            }
         }
      } catch (IOException | RuntimeException var9) {
         LOGGER.warn("Could not read soundpad/minecraft-sounds.json", var9);
      }

      if (var0.stream().noneMatch(var0x -> var0x.id().equals(DETSTVO))) {
         var0.add(new SoundPadCatalog.Clip(DETSTVO, "Детство Ильи", null));
      }

      var0.addAll(localFiles());
      return var0;
   }

   public static List<SoundPadCatalog.Clip> localFiles() {
      ArrayList var0 = new ArrayList();

      try (Stream var1 = Files.list(directory())) {
         var1.filter(SoundPadCatalog::isAudioFile)
            .sorted(Comparator.comparing(var0x -> var0x.getFileName().toString(), String.CASE_INSENSITIVE_ORDER))
            .limit(128L)
            .forEach(var1x -> {
               String var2 = var1x.getFileName().toString();
               ResourceLocation var3 = ResourceLocation.fromNamespaceAndPath("lootchest_soundpad", hashName(var2));
               var0.add(new SoundPadCatalog.Clip(var3, shortName(var2.substring(0, var2.length() - 4)), var1x));
            });
      } catch (IOException var6) {
         LOGGER.warn("Could not scan the soundpad directory", var6);
      }

      return var0;
   }

   private static String shortName(String var0) {
      String var1 = var0.replaceAll("\\p{Cntrl}", " ").strip();
      return var1.length() <= 80 ? var1 : var1.substring(0, 80);
   }

   private static boolean isAudioFile(Path var0) {
      String var1 = var0.getFileName().toString().toLowerCase(Locale.ROOT);
      if ((var1.endsWith(".ogg") || var1.endsWith(".mp3")) && Files.isRegularFile(var0, LinkOption.NOFOLLOW_LINKS)) {
         try {
            if (Files.size(var0) > 33554432L) {
               return false;
            }

            try (InputStream var2 = Files.newInputStream(var0, LinkOption.NOFOLLOW_LINKS)) {
               byte[] var3 = var2.readNBytes(4);
               if (var3.length < 4) {
                  return false;
               } else {
                  return var1.endsWith(".mp3")
                     ? var3[0] == 73 && var3[1] == 68 && var3[2] == 51 || (var3[0] & 255) == 255 && (var3[1] & 224) == 224
                     : var3[0] == 79 && var3[1] == 103 && var3[2] == 103 && var3[3] == 83;
               }
            }
         } catch (IOException var7) {
            return false;
         }
      } else {
         return false;
      }
   }

   private static String hashName(String var0) {
      try {
         byte[] var1 = MessageDigest.getInstance("SHA-256").digest(var0.getBytes(StandardCharsets.UTF_8));
         return HexFormat.of().formatHex(var1, 0, 16);
      } catch (NoSuchAlgorithmException var2) {
         throw new IllegalStateException(var2);
      }
   }

   public record Clip(ResourceLocation id, String name, Path file) {
   }
}

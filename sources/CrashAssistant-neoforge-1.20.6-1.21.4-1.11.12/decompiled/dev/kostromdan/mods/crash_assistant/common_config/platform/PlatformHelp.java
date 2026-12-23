package dev.kostromdan.mods.crash_assistant.common_config.platform;

import dev.kostromdan.mods.crash_assistant.common_config.config.CrashAssistantConfig;
import dev.kostromdan.mods.crash_assistant.common_config.utils.ProcessHelper;
import dev.kostromdan.mods.crash_assistant.common_config.utils.maven_version_cmp.VersionUtils;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public enum PlatformHelp {
   FORGE("https://discord.minecraftforge.net", "Minecraft Forge Discord", "#player-support channel"),
   NEOFORGE("https://discord.neoforged.net", "NeoForge Discord", "#user_support channel"),
   FABRIC("https://discord.gg/v6v4pMv", "Fabric Discord", "#player-support channel"),
   QUILT("https://discord.quiltmc.org/", "QuiltMC Discord", "#player-support channel"),
   UNKNOWN("https://discord.gg/moddedmc", "ModdedMC Discord", "#player-help channel"),
   CLEANROOM("https://discord.gg/sgQxDJdrnY", "Cleanroom Discord", "#lobby channel"),
   LEGACY_MODDING("https://discord.com/invite/AJxEFs6YBN", "Legacy Modding Discord", "#modding-help forums");

   private String helpLink;
   private String helpName;
   private String helpChannel;
   public static PlatformHelp platform = UNKNOWN;
   public static boolean modLoadedWithConnector = false;
   public static String loaderJarName = "UNDEFINED";
   public static String minecraftVersion = "UNDEFINED";
   public static final String OS = System.getProperty("os.name").toLowerCase(Locale.ROOT);
   public static final String javaVersion = ProcessHelper.getJavaVersion();
   public static String childProcessesPIDs = "UNDEFINED";

   PlatformHelp(String helpLink, String helpName, String helpChannel) {
      this.helpLink = helpLink;
      this.helpName = helpName;
      this.helpChannel = helpChannel;
   }

   public void setPlatformDataFromOtherPlatform(PlatformHelp p) {
      this.helpLink = p.helpLink;
      this.helpName = p.helpName;
      this.helpChannel = p.helpChannel;
   }

   public String serializePlatformData() {
      String joined = String.join("\n", this.helpLink, this.helpName, this.helpChannel);
      return Base64.getEncoder().encodeToString(joined.getBytes(StandardCharsets.UTF_8));
   }

   public void deserializePlatformData(String data) {
      String decoded = new String(Base64.getDecoder().decode(data), StandardCharsets.UTF_8);
      String[] parts = decoded.split("\n", 3);
      if (parts.length < 3) {
         throw new IllegalArgumentException("Invalid serialized platform data: expected 3 parts, got " + parts.length);
      }

      this.helpLink = parts[0];
      this.helpName = parts[1];
      this.helpChannel = parts[2];
   }

   public static boolean isLinkDefault() {
      return Objects.equals(CrashAssistantConfig.get("general.help_link"), "CHANGE_ME");
   }

   public static String getActualHelpLink() {
      return !isLinkDefault() ? CrashAssistantConfig.get("general.help_link") : platform.helpLink;
   }

   public static String getActualHelpName() {
      return !isLinkDefault() ? CrashAssistantConfig.get("text.support_name") : platform.helpName;
   }

   public static String getActualHelpChannel() {
      return !isLinkDefault() ? CrashAssistantConfig.get("text.support_place") : platform.helpChannel;
   }

   public static List<String> getOrderedInJarPaths() {
      List<String> paths = new ArrayList<>();
      switch (platform) {
         case NEOFORGE:
            paths.add("META-INF/neoforge.mods.toml");
            paths.add("META-INF/mods.toml");
            paths.add("fabric.mod.json");
            break;
         case FABRIC:
         case QUILT:
            paths.add("fabric.mod.json");
            paths.add("META-INF/mods.toml");
            paths.add("META-INF/neoforge.mods.toml");
            break;
         case FORGE:
            if (VersionUtils.isLowerThanOrEqual(minecraftVersion, "1.12.2")) {
               paths.add("mcmod.info");
            }

            paths.add("META-INF/mods.toml");
            paths.add("META-INF/neoforge.mods.toml");
            paths.add("fabric.mod.json");
            break;
         default:
            paths.add("META-INF/mods.toml");
            paths.add("META-INF/neoforge.mods.toml");
            paths.add("fabric.mod.json");
            paths.add("mcmod.info");
      }

      return paths;
   }

   public static boolean isLinux() {
      return OS.contains("nux");
   }

   public static boolean isMacOS() {
      return OS.contains("mac");
   }

   public static boolean isWindows() {
      return OS.contains("win");
   }

   public static boolean isFabricBased() {
      return platform == FABRIC || platform == QUILT;
   }

   public static boolean isForgeBased() {
      return platform == FORGE || platform == NEOFORGE;
   }

   public static int parseJdkMajorVersion(String jdepsVersionOutput) {
      if (jdepsVersionOutput != null && !jdepsVersionOutput.trim().isEmpty()) {
         String version = jdepsVersionOutput.trim();
         if (version.startsWith("1.")) {
            String[] parts = version.split("\\.");
            if (parts.length >= 2) {
               try {
                  return Integer.parseInt(parts[1]);
               } catch (NumberFormatException e) {
                  return -1;
               }
            }
         }

         StringBuilder majorVersionStr = new StringBuilder();

         for (char c : version.toCharArray()) {
            if (Character.isDigit(c)) {
               majorVersionStr.append(c);
            } else if (c == '.' || c == '-' || c == '+' || majorVersionStr.length() != 0) {
               break;
            }
         }

         if (majorVersionStr.length() > 0) {
            try {
               return Integer.parseInt(majorVersionStr.toString());
            } catch (NumberFormatException e) {
               return -1;
            }
         } else {
            return -1;
         }
      } else {
         return -1;
      }
   }

   public static int getCurrentJdkMajorVersion() {
      return parseJdkMajorVersion(javaVersion);
   }

   public static boolean isJdkVersionSufficient(String jdepsVersionOutput) {
      int parsedMajorVersion = parseJdkMajorVersion(jdepsVersionOutput);
      int currentMajorVersion = getCurrentJdkMajorVersion();
      return parsedMajorVersion != -1 && currentMajorVersion != -1 ? parsedMajorVersion >= currentMajorVersion : true;
   }
}

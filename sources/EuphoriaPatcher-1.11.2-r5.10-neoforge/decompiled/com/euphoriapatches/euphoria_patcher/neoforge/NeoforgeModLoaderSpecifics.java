package com.euphoriapatches.euphoria_patcher.neoforge;

import com.euphoriapatches.euphoria_patcher.logging.EuphoriaLogger;
import com.euphoriapatches.euphoria_patcher.util.Biomes;
import com.euphoriapatches.euphoria_patcher.util.Dimensions;
import com.euphoriapatches.euphoria_patcher.util.mod.ModLoaderSpecifics;
import java.lang.reflect.Method;
import java.nio.file.Path;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;
import org.lwjgl.glfw.GLFW;

public class NeoforgeModLoaderSpecifics extends ModLoaderSpecifics {
   private final Path shaderpacksPath = this.resolveShaderpacks(FMLPaths.GAMEDIR.get().resolve("shaderpacks"));
   private final Path configDirectory = FMLPaths.CONFIGDIR.get();
   private static final Biomes.Cache biomeCache = new Biomes.Cache();

   @Override
   public Path getShaderpacksPath() {
      return this.shaderpacksPath;
   }

   @Override
   public String getInstanceName() {
      return "NeoForge";
   }

   @Override
   public Path getConfigDirectory() {
      return this.configDirectory;
   }

   @Override
   public boolean serverCheck() {
      try {
         Method getDistMethod = FMLEnvironment.class.getMethod("getDist");
         Object dist = getDistMethod.invoke(null);
         if (dist == Dist.DEDICATED_SERVER) {
            System.err.println("[EuphoriaPatcher] Server Detected! The Euphoria Patcher Mod disables itself gracefully on a server. Disabling...");
            return true;
         }
      } catch (NoSuchMethodException e) {
         if (FMLEnvironment.dist == Dist.DEDICATED_SERVER) {
            System.err.println("[EuphoriaPatcher] Server Detected! The Euphoria Patcher Mod disables itself gracefully on a server. Disabling...");
            return true;
         }
      } catch (Throwable var4) {
      }

      return false;
   }

   @Override
   public String getCurrentDimension() {
      return Dimensions.getCurrentDimension(this.getCurrentDimensionID());
   }

   @Override
   public boolean isCurrentDimensionInMappings() {
      return Dimensions.isCurrentDimensionInMappings(this.getCurrentDimensionID());
   }

   @Override
   public boolean setClipboard(String str) {
      try {
         Minecraft minecraft = Minecraft.getInstance();
         Object window = minecraft.getWindow();
         Class<?> windowClass = window.getClass();

         long windowHandle;
         try {
            windowHandle = (Long)windowClass.getMethod("handle").invoke(window);
            this.debugLog("Using handle() method to get window handle");
         } catch (NoSuchMethodException e1) {
            windowHandle = (Long)windowClass.getMethod("getWindow").invoke(window);
            this.debugLog("Using getWindow() method to get window handle");
         }

         try {
            GLFW.glfwSetClipboardString(windowHandle, str);
         } catch (Throwable t) {
            this.debugLog("GLFW clipboard failed, trying SDL3: " + t.getMessage());
            Class<?> sdlClipboardClass = Class.forName("org.lwjgl.sdl.SDLClipboard");
            sdlClipboardClass.getMethod("SDL_SetClipboardText", CharSequence.class).invoke(null, str);
         }

         return true;
      } catch (Throwable e) {
         this.debugLog("Error setting clipboard: " + e.getMessage());
         return false;
      }
   }

   @Override
   public boolean isTimeAdvancing() {
      return GameRuleChecker.getInstance().isTimeAdvancing();
   }

   @Override
   public Object getLevel() {
      try {
         return Minecraft.getInstance().level;
      } catch (Throwable t) {
         this.debugLog("Error getting level: " + t.getMessage());
         return null;
      }
   }

   @Override
   public String getCurrentBiomeName() {
      try {
         if (biomeCache.isValid()) {
            return biomeCache.getBiomeId();
         }

         Minecraft minecraft = Minecraft.getInstance();
         Level level = minecraft.level;
         LocalPlayer player = minecraft.player;
         if (level != null && player != null) {
            BlockPos pos = player.blockPosition();
            String biomeId = Biomes.parseId(level.getBiome(pos).unwrapKey());
            if (!Objects.equals(biomeId, biomeCache.getBiomeId())) {
               this.debugLog("Current biome ID: " + biomeId);
            }

            return biomeCache.update(biomeId);
         } else {
            return null;
         }
      } catch (Throwable t) {
         this.debugLog("Error getting current biome: " + t.getMessage());
         return null;
      }
   }

   @Override
   public boolean isCurrentBiomeModded() {
      return Biomes.isModded(this.getCurrentBiomeName());
   }

   private String getCurrentDimensionID() {
      try {
         this.debugLog("Getting current dimension ID");
         Level level = (Level)this.getLevel();
         if (level == null) {
            this.debugLog("Minecraft or level is null, defaulting to 'minecraft:overworld'");
            return "minecraft:overworld";
         }

         String dimensionString = level.dimension().toString();
         this.debugLog("Dimension toString(): " + dimensionString);
         String currentDimensionId;
         if (dimensionString.contains("/")) {
            currentDimensionId = dimensionString.substring(dimensionString.indexOf("/") + 1).replace("]", "").trim();
         } else {
            currentDimensionId = "minecraft:overworld";
         }

         this.debugLog("Current dimension ID: " + currentDimensionId);
         return currentDimensionId;
      } catch (Throwable t) {
         this.debugLog("Unexpected error getting current dimension ID: " + t.getMessage());
         return "minecraft:overworld";
      }
   }

   private void debugLog(String message) {
      EuphoriaLogger.debugLog("[NeoforgeModLoaderSpecifics] " + message);
   }
}

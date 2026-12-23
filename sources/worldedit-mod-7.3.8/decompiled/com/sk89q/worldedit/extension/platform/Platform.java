package com.sk89q.worldedit.extension.platform;

import com.sk89q.worldedit.LocalConfiguration;
import com.sk89q.worldedit.entity.Player;
import com.sk89q.worldedit.internal.util.NonAbstractForCompatibility;
import com.sk89q.worldedit.registry.Keyed;
import com.sk89q.worldedit.util.SideEffect;
import com.sk89q.worldedit.util.io.ResourceLoader;
import com.sk89q.worldedit.util.translation.TranslationManager;
import com.sk89q.worldedit.world.DataFixer;
import com.sk89q.worldedit.world.World;
import com.sk89q.worldedit.world.registry.Registries;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import org.enginehub.piston.CommandManager;

public interface Platform extends Keyed {
   ResourceLoader getResourceLoader();

   TranslationManager getTranslationManager();

   Registries getRegistries();

   int getDataVersion();

   DataFixer getDataFixer();

   boolean isValidMobType(String type);

   void reload();

   int schedule(long delay, long period, Runnable task);

   @Nullable
   default Watchdog getWatchdog() {
      return null;
   }

   List<? extends World> getWorlds();

   @Nullable
   Player matchPlayer(Player player);

   @Nullable
   World matchWorld(World world);

   void registerCommands(CommandManager commandManager);

   @Deprecated
   default void registerGameHooks() {
      this.setGameHooksEnabled(true);
   }

   void setGameHooksEnabled(boolean enabled);

   LocalConfiguration getConfiguration();

   String getVersion();

   String getPlatformName();

   String getPlatformVersion();

   @NonAbstractForCompatibility(delegateName = "getPlatformName", delegateParams = {})
   @Override
   default String id() {
      return "legacy:" + this.getPlatformName().toLowerCase(Locale.ROOT).replaceAll("[^a-z_.-]", "_");
   }

   Map<Capability, Preference> getCapabilities();

   Set<SideEffect> getSupportedSideEffects();

   long getTickCount();
}

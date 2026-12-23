package com.sk89q.worldedit.fabric;

import com.google.common.collect.Iterables;
import com.google.common.collect.Sets;
import com.sk89q.worldedit.entity.Player;
import com.sk89q.worldedit.extension.platform.AbstractPlatform;
import com.sk89q.worldedit.extension.platform.Actor;
import com.sk89q.worldedit.extension.platform.Capability;
import com.sk89q.worldedit.extension.platform.MultiUserPlatform;
import com.sk89q.worldedit.extension.platform.Preference;
import com.sk89q.worldedit.extension.platform.Watchdog;
import com.sk89q.worldedit.fabric.internal.ExtendedChunk;
import com.sk89q.worldedit.util.SideEffect;
import com.sk89q.worldedit.util.lifecycle.Lifecycled;
import com.sk89q.worldedit.world.DataFixer;
import com.sk89q.worldedit.world.World;
import com.sk89q.worldedit.world.registry.Registries;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.class_155;
import net.minecraft.class_2818;
import net.minecraft.class_2960;
import net.minecraft.class_3176;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3324;
import net.minecraft.class_5268;
import net.minecraft.class_7924;
import org.enginehub.piston.CommandManager;

class FabricPlatform extends AbstractPlatform implements MultiUserPlatform {
   private final FabricWorldEdit mod;
   private final FabricDataFixer dataFixer;
   private final Lifecycled<Optional<Watchdog>> watchdog;
   private boolean hookingEvents = false;
   private static final Set<SideEffect> SUPPORTED_SIDE_EFFECTS_NO_MIXIN = Sets.immutableEnumSet(
      SideEffect.VALIDATION, new SideEffect[]{SideEffect.ENTITY_AI, SideEffect.LIGHTING, SideEffect.NEIGHBORS}
   );
   private static final Set<SideEffect> SUPPORTED_SIDE_EFFECTS = Sets.immutableEnumSet(
      Iterables.concat(SUPPORTED_SIDE_EFFECTS_NO_MIXIN, Collections.singleton(SideEffect.UPDATE))
   );

   FabricPlatform(FabricWorldEdit mod) {
      this.mod = mod;
      this.dataFixer = new FabricDataFixer(this.getDataVersion());
      this.watchdog = FabricWorldEdit.LIFECYCLED_SERVER.map(server -> server instanceof class_3176 ? Optional.of((Watchdog)server) : Optional.empty());
   }

   boolean isHookingEvents() {
      return this.hookingEvents;
   }

   @Override
   public Registries getRegistries() {
      return FabricRegistries.getInstance();
   }

   @Override
   public int getDataVersion() {
      return class_155.method_16673().method_37912().method_38494();
   }

   @Override
   public DataFixer getDataFixer() {
      return this.dataFixer;
   }

   @Override
   public boolean isValidMobType(String type) {
      return FabricWorldEdit.getRegistry(class_7924.field_41266).method_10250(class_2960.method_60654(type));
   }

   @Override
   public void reload() {
      this.getConfiguration().load();
      super.reload();
   }

   @Override
   public int schedule(long delay, long period, Runnable task) {
      return -1;
   }

   @Nullable
   @Override
   public Watchdog getWatchdog() {
      return this.watchdog.value().flatMap(Function.identity()).orElse(null);
   }

   @Override
   public List<? extends World> getWorlds() {
      Iterable<class_3218> worlds = FabricWorldEdit.LIFECYCLED_SERVER.valueOrThrow().method_3738();
      List<World> ret = new ArrayList<>();

      for (class_3218 world : worlds) {
         ret.add(new FabricWorld(world));
      }

      return ret;
   }

   @Nullable
   @Override
   public Player matchPlayer(Player player) {
      if (player instanceof FabricPlayer) {
         return player;
      }

      class_3222 entity = FabricWorldEdit.LIFECYCLED_SERVER.valueOrThrow().method_3760().method_14566(player.getName());
      return entity != null ? new FabricPlayer(entity) : null;
   }

   @Nullable
   @Override
   public World matchWorld(World world) {
      if (world instanceof FabricWorld) {
         return world;
      }

      for (class_3218 ws : FabricWorldEdit.LIFECYCLED_SERVER.valueOrThrow().method_3738()) {
         if (((class_5268)ws.method_8401()).method_150().equals(world.getName())) {
            return new FabricWorld(ws);
         }
      }

      return null;
   }

   @Override
   public void registerCommands(CommandManager manager) {
   }

   @Override
   public void setGameHooksEnabled(boolean enabled) {
      this.hookingEvents = enabled;
   }

   public FabricConfiguration getConfiguration() {
      return this.mod.getConfig();
   }

   @Override
   public String getVersion() {
      return this.mod.getInternalVersion();
   }

   @Override
   public String getPlatformName() {
      return "Fabric-Official";
   }

   @Override
   public String getPlatformVersion() {
      return this.mod.getInternalVersion();
   }

   @Override
   public String id() {
      return "enginehub:fabric";
   }

   @Override
   public Map<Capability, Preference> getCapabilities() {
      Map<Capability, Preference> capabilities = new EnumMap<>(Capability.class);
      capabilities.put(Capability.CONFIGURATION, Preference.PREFER_OTHERS);
      capabilities.put(Capability.WORLDEDIT_CUI, Preference.NORMAL);
      capabilities.put(Capability.GAME_HOOKS, Preference.NORMAL);
      capabilities.put(Capability.PERMISSIONS, Preference.NORMAL);
      capabilities.put(Capability.USER_COMMANDS, Preference.NORMAL);
      capabilities.put(Capability.WORLD_EDITING, Preference.PREFERRED);
      return capabilities;
   }

   @Override
   public Set<SideEffect> getSupportedSideEffects() {
      return ExtendedChunk.class.isAssignableFrom(class_2818.class) ? SUPPORTED_SIDE_EFFECTS : SUPPORTED_SIDE_EFFECTS_NO_MIXIN;
   }

   @Override
   public long getTickCount() {
      return FabricWorldEdit.LIFECYCLED_SERVER.valueOrThrow().method_3780();
   }

   @Override
   public Collection<Actor> getConnectedUsers() {
      List<Actor> users = new ArrayList<>();
      class_3324 scm = FabricWorldEdit.LIFECYCLED_SERVER.valueOrThrow().method_3760();

      for (class_3222 entity : scm.method_14571()) {
         if (entity != null) {
            users.add(new FabricPlayer(entity));
         }
      }

      return users;
   }
}

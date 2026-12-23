package com.sk89q.worldedit.neoforge;

import com.google.common.base.Preconditions;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.sk89q.worldedit.LocalSession;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.command.util.PermissionCondition;
import com.sk89q.worldedit.event.platform.PlatformReadyEvent;
import com.sk89q.worldedit.event.platform.PlatformUnreadyEvent;
import com.sk89q.worldedit.event.platform.PlatformsRegisteredEvent;
import com.sk89q.worldedit.event.platform.SessionIdleEvent;
import com.sk89q.worldedit.extension.platform.Capability;
import com.sk89q.worldedit.extension.platform.Platform;
import com.sk89q.worldedit.extension.platform.PlatformManager;
import com.sk89q.worldedit.internal.anvil.ChunkDeleter;
import com.sk89q.worldedit.internal.event.InteractionDebouncer;
import com.sk89q.worldedit.internal.util.LogManagerCompat;
import com.sk89q.worldedit.neoforge.net.handler.WECUIPacketHandler;
import com.sk89q.worldedit.util.Direction;
import com.sk89q.worldedit.util.Location;
import com.sk89q.worldedit.world.biome.BiomeCategory;
import com.sk89q.worldedit.world.biome.BiomeType;
import com.sk89q.worldedit.world.block.BlockCategory;
import com.sk89q.worldedit.world.block.BlockType;
import com.sk89q.worldedit.world.entity.EntityType;
import com.sk89q.worldedit.world.generation.ConfiguredFeatureType;
import com.sk89q.worldedit.world.generation.StructureType;
import com.sk89q.worldedit.world.item.ItemCategory;
import com.sk89q.worldedit.world.item.ItemType;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.HolderSet.ListBacked;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.CommandEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.LeftClickBlock;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickItem;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import org.apache.logging.log4j.Logger;
import org.enginehub.piston.Command;

@Mod("worldedit")
public class NeoForgeWorldEdit {
   private static final Logger LOGGER = LogManagerCompat.getLogger();
   public static final String MOD_ID = "worldedit";
   public static final String CUI_PLUGIN_CHANNEL = "cui";
   private NeoForgePermissionsProvider provider;
   public static NeoForgeWorldEdit inst;
   private InteractionDebouncer debouncer;
   private NeoForgePlatform platform;
   private NeoForgeConfiguration config;
   private Path workingDir;
   private ModContainer container;

   public NeoForgeWorldEdit(IEventBus modBus) {
      inst = this;
      modBus.addListener(this::init);
      modBus.register(WECUIPacketHandler.class);
      NeoForge.EVENT_BUS.register(ThreadSafeCache.getInstance());
      NeoForge.EVENT_BUS.register(this);
   }

   private void init(FMLCommonSetupEvent event) {
      this.container = ModLoadingContext.get().getActiveContainer();
      this.workingDir = FMLPaths.CONFIGDIR.get().resolve("worldedit");
      if (!Files.exists(this.workingDir)) {
         try {
            Files.createDirectory(this.workingDir);
         } catch (IOException e) {
            throw new UncheckedIOException(e);
         }
      }

      this.setupPlatform();
      LOGGER.info("WorldEdit for NeoForge (version {}) is loaded", this.getInternalVersion());
   }

   private void setupPlatform() {
      this.platform = new NeoForgePlatform(this);
      this.debouncer = new InteractionDebouncer(this.platform);
      WorldEdit.getInstance().getPlatformManager().register(this.platform);
      this.config = new NeoForgeConfiguration(this);
      this.provider = new NeoForgePermissionsProvider.VanillaPermissionsProvider(this.platform);
   }

   private void setupRegistries(MinecraftServer server) {
      for (ResourceLocation name : BuiltInRegistries.BLOCK.keySet()) {
         String key = name.toString();
         if (BlockType.REGISTRY.get(key) == null) {
            BlockType.REGISTRY
               .register(key, new BlockType(key, input -> NeoForgeAdapter.adapt(NeoForgeAdapter.adapt(input.getBlockType()).defaultBlockState())));
         }
      }

      for (ResourceLocation name : BuiltInRegistries.ITEM.keySet()) {
         String key = name.toString();
         if (ItemType.REGISTRY.get(key) == null) {
            ItemType.REGISTRY.register(key, new ItemType(key));
         }
      }

      for (ResourceLocation name : BuiltInRegistries.ENTITY_TYPE.keySet()) {
         String key = name.toString();
         if (EntityType.REGISTRY.get(key) == null) {
            EntityType.REGISTRY.register(key, new EntityType(key));
         }
      }

      for (ResourceLocation name : server.registryAccess().registryOrThrow(Registries.BIOME).keySet()) {
         String key = name.toString();
         if (BiomeType.REGISTRY.get(key) == null) {
            BiomeType.REGISTRY.register(key, new BiomeType(key));
         }
      }

      server.registryAccess().registryOrThrow(Registries.BLOCK).getTagNames().<ResourceLocation>map(TagKey::location).forEach(namex -> {
         String keyx = namex.toString();
         if (BlockCategory.REGISTRY.get(keyx) == null) {
            BlockCategory.REGISTRY.register(keyx, new BlockCategory(keyx));
         }
      });
      server.registryAccess().registryOrThrow(Registries.ITEM).getTagNames().<ResourceLocation>map(TagKey::location).forEach(namex -> {
         String keyx = namex.toString();
         if (ItemCategory.REGISTRY.get(keyx) == null) {
            ItemCategory.REGISTRY.register(keyx, new ItemCategory(keyx));
         }
      });
      Registry<Biome> biomeRegistry = server.registryAccess().registryOrThrow(Registries.BIOME);
      biomeRegistry.getTagNames()
         .forEach(
            tagKey -> {
               String keyx = tagKey.location().toString();
               if (BiomeCategory.REGISTRY.get(keyx) == null) {
                  BiomeCategory.REGISTRY
                     .register(
                        keyx,
                        new BiomeCategory(
                           keyx,
                           () -> biomeRegistry.getTag(tagKey)
                              .stream()
                              .flatMap(ListBacked::stream)
                              .<Biome>map(Holder::value)
                              .map(NeoForgeAdapter::adapt)
                              .collect(Collectors.toSet())
                        )
                     );
               }
            }
         );

      for (ResourceLocation name : server.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE).keySet()) {
         String key = name.toString();
         if (ConfiguredFeatureType.REGISTRY.get(key) == null) {
            ConfiguredFeatureType.REGISTRY.register(key, new ConfiguredFeatureType(key));
         }
      }

      for (ResourceLocation name : server.registryAccess().registryOrThrow(Registries.STRUCTURE).keySet()) {
         String key = name.toString();
         if (StructureType.REGISTRY.get(key) == null) {
            StructureType.REGISTRY.register(key, new StructureType(key));
         }
      }
   }

   @SubscribeEvent
   public void registerCommands(RegisterCommandsEvent event) {
      WorldEdit.getInstance().getEventBus().post(new PlatformsRegisteredEvent());
      PlatformManager manager = WorldEdit.getInstance().getPlatformManager();
      Platform commandsPlatform = manager.queryCapability(Capability.USER_COMMANDS);
      if (commandsPlatform == this.platform && this.platform.isHookingEvents()) {
         for (Command command : manager.getPlatformCommandManager().getCommandManager().getAllCommands().toList()) {
            CommandWrapper.register(event.getDispatcher(), command);
            Set<String> perms = command.getCondition().as(PermissionCondition.class).map(PermissionCondition::getPermissions).orElseGet(Collections::emptySet);
            if (!perms.isEmpty()) {
               perms.forEach(this.getPermissionsProvider()::registerPermission);
            }
         }
      }
   }

   @SubscribeEvent
   public void serverAboutToStart(ServerAboutToStartEvent event) {
      Path delChunks = this.workingDir.resolve("delete_chunks.json");
      if (Files.exists(delChunks)) {
         ChunkDeleter.runFromFile(delChunks, true);
      }
   }

   @SubscribeEvent
   public void serverStopping(ServerStoppingEvent event) {
      WorldEdit worldEdit = WorldEdit.getInstance();
      worldEdit.getSessionManager().unload();
      WorldEdit.getInstance().getEventBus().post(new PlatformUnreadyEvent(this.platform));
   }

   @SubscribeEvent
   public void serverStarted(ServerStartedEvent event) {
      this.setupRegistries(event.getServer());
      this.config.load();
      WorldEdit.getInstance().getEventBus().post(new PlatformReadyEvent(this.platform));
   }

   private boolean skipEvents() {
      return this.platform == null || !this.platform.isHookingEvents();
   }

   private boolean skipInteractionEvent(Player player, InteractionHand hand) {
      return this.skipEvents() || hand != InteractionHand.MAIN_HAND || player.level().isClientSide || !(player instanceof ServerPlayer);
   }

   @SubscribeEvent
   public void onLeftClickBlock(LeftClickBlock event) {
      if (!this.skipInteractionEvent(event.getEntity(), event.getHand()) && !event.getUseItem().isFalse()) {
         ServerPlayer playerEntity = (ServerPlayer)event.getEntity();
         WorldEdit we = WorldEdit.getInstance();
         NeoForgePlayer player = NeoForgeAdapter.adaptPlayer(playerEntity);
         NeoForgeWorld world = this.getWorld((ServerLevel)playerEntity.level());
         Direction direction = NeoForgeAdapter.adaptEnumFacing(event.getFace());
         BlockPos blockPos = event.getPos();
         Location pos = new Location(world, blockPos.getX(), blockPos.getY(), blockPos.getZ());
         boolean result = we.handleBlockLeftClick(player, pos, direction) || we.handleArmSwing(player);
         this.debouncer.setLastInteraction(player, result);
         if (result) {
            event.setCanceled(true);
         }
      }
   }

   @SubscribeEvent
   public void onRightClickBlock(RightClickBlock event) {
      if (!this.skipInteractionEvent(event.getEntity(), event.getHand()) && !event.getUseItem().isFalse()) {
         ServerPlayer playerEntity = (ServerPlayer)event.getEntity();
         WorldEdit we = WorldEdit.getInstance();
         NeoForgePlayer player = NeoForgeAdapter.adaptPlayer(playerEntity);
         NeoForgeWorld world = this.getWorld((ServerLevel)playerEntity.level());
         Direction direction = NeoForgeAdapter.adaptEnumFacing(event.getFace());
         BlockPos blockPos = event.getPos();
         Location pos = new Location(world, blockPos.getX(), blockPos.getY(), blockPos.getZ());
         boolean result = we.handleBlockRightClick(player, pos, direction) || we.handleRightClick(player);
         this.debouncer.setLastInteraction(player, result);
         if (result) {
            event.setCanceled(true);
         }
      }
   }

   public void onLeftClickAir(ServerPlayer playerEntity, InteractionHand hand) {
      if (!this.skipInteractionEvent(playerEntity, hand)) {
         WorldEdit we = WorldEdit.getInstance();
         NeoForgePlayer player = NeoForgeAdapter.adaptPlayer(playerEntity);
         Optional<Boolean> previousResult = this.debouncer.getDuplicateInteractionResult(player);
         if (!previousResult.isPresent()) {
            boolean result = we.handleArmSwing(player);
            this.debouncer.setLastInteraction(player, result);
         }
      }
   }

   @SubscribeEvent
   public void onRightClickItem(RightClickItem event) {
      if (!this.skipInteractionEvent(event.getEntity(), event.getHand())) {
         ServerPlayer playerEntity = (ServerPlayer)event.getEntity();
         WorldEdit we = WorldEdit.getInstance();
         NeoForgePlayer player = NeoForgeAdapter.adaptPlayer(playerEntity);
         Optional<Boolean> previousResult = this.debouncer.getDuplicateInteractionResult(player);
         if (previousResult.isPresent()) {
            if (previousResult.get()) {
               event.setCanceled(true);
            }
         } else {
            boolean result = we.handleRightClick(player);
            this.debouncer.setLastInteraction(player, result);
            if (result) {
               event.setCanceled(true);
            }
         }
      }
   }

   @SubscribeEvent
   public void onCommandEvent(CommandEvent event) throws CommandSyntaxException {
      ParseResults<CommandSourceStack> parseResults = event.getParseResults();
      if (!(((CommandSourceStack)parseResults.getContext().getSource()).getEntity() instanceof ServerPlayer player && player.level().isClientSide)) {
         if (parseResults.getContext().getCommand() == CommandWrapper.FAKE_COMMAND) {
            event.setCanceled(true);
            WorldEdit.getInstance()
               .getEventBus()
               .post(
                  new com.sk89q.worldedit.event.platform.CommandEvent(
                     NeoForgeAdapter.adaptCommandSource((CommandSourceStack)parseResults.getContext().getSource()), "/" + parseResults.getReader().getString()
                  )
               );
         }
      }
   }

   @SubscribeEvent
   public void onPlayerLogOut(PlayerLoggedOutEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         this.debouncer.clearInteraction(NeoForgeAdapter.adaptPlayer(player));
         WorldEdit.getInstance().getEventBus().post(new SessionIdleEvent(new NeoForgePlayer.SessionKeyImpl(player)));
      }
   }

   NeoForgeConfiguration getConfig() {
      return this.config;
   }

   public LocalSession getSession(ServerPlayer player) {
      Preconditions.checkNotNull(player);
      return WorldEdit.getInstance().getSessionManager().get(NeoForgeAdapter.adaptPlayer(player));
   }

   public NeoForgeWorld getWorld(ServerLevel world) {
      Preconditions.checkNotNull(world);
      return new NeoForgeWorld(world);
   }

   public Platform getPlatform() {
      return this.platform;
   }

   public Path getWorkingDir() {
      return this.workingDir;
   }

   String getInternalVersion() {
      return this.container.getModInfo().getVersion().toString();
   }

   public void setPermissionsProvider(NeoForgePermissionsProvider provider) {
      this.provider = provider;
   }

   public NeoForgePermissionsProvider getPermissionsProvider() {
      return this.provider;
   }
}

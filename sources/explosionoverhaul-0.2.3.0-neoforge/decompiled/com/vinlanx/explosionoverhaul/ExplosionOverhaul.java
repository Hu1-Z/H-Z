package com.vinlanx.explosionoverhaul;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.logging.LogUtils;
import com.vinlanx.explosionoverhaul.client.Blur;
import com.vinlanx.explosionoverhaul.client.ClientBootstrap;
import com.vinlanx.explosionoverhaul.client.ClientEffects;
import com.vinlanx.explosionoverhaul.client.ConcussionAudioEffect;
import com.vinlanx.explosionoverhaul.client.CustomGlowParticleProvider;
import com.vinlanx.explosionoverhaul.client.ExplosionTextureManager;
import com.vinlanx.explosionoverhaul.client.ExplosionWindController;
import com.vinlanx.explosionoverhaul.client.LineSparkParticleProvider;
import com.vinlanx.explosionoverhaul.client.ModKeyMappings;
import com.vinlanx.explosionoverhaul.client.PlasmaParticle;
import com.vinlanx.explosionoverhaul.client.SmokeParticle;
import com.vinlanx.explosionoverhaul.client.TestWatermarkOverlay;
import com.vinlanx.explosionoverhaul.client.compat.RenderGuiOverlayEvent;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.PreparableReloadListener.PreparationBarrier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut;
import net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent;
import net.neoforged.neoforge.event.level.LevelEvent.Unload;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent.Post;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.slf4j.Logger;

@Mod("explosionoverhaul")
public class ExplosionOverhaul {
   public static final String MODID = "explosionoverhaul";
   public static final Logger LOGGER = LogUtils.getLogger();
   private static final Map<String, ExplosionOverhaul.ExplosionSourceMode> SOURCE_MODES = new HashMap<>();
   private static final List<String> EXPLOSION_BLACKLIST = new ArrayList<>();
   private static final List<String> DEFAULT_BLACKLIST = List.of(
      "ancient_elements:block_of_raw_infernal_ore",
      "ancient_elements:celestium_ore",
      "ancient_elements:deepslate_frost_ore",
      "ancient_elements:deepslate_jungle_steel_ore",
      "ancient_elements:deepslate_lead_ore",
      "ancient_elements:deepslate_steel_ore",
      "ancient_elements:deepslate_tin_ore",
      "ancient_elements:deepslate_titanium_ore",
      "ancient_elements:ender_steel_ore",
      "ancient_elements:endrium_ore",
      "ancient_elements:frost_ore",
      "ancient_elements:infernal_ore",
      "ancient_elements:jungle_steel_ore",
      "ancient_elements:lead_ore",
      "ancient_elements:meteorite_ore",
      "ancient_elements:nether_steel_ore",
      "ancient_elements:palladium_ore",
      "ancient_elements:spectrillium_ore",
      "ancient_elements:steel_ore",
      "ancient_elements:tin_ore",
      "ancient_elements:titanium_ore",
      "ancient_elements:void_steel_ore",
      "mofus_better_end_:void_portal_block",
      "mofus_better_end_:void_portal_igniter",
      "mofus_better_end_:star_portal"
   );
   private static final Path CONFIG_DIR = Paths.get("config", "explosionoverhaul");
   private static final Path OLD_COMMON = Paths.get("config", "explosionoverhaul-common.toml");
   private static final Path OLD_CLIENT = Paths.get("config", "explosionoverhaul-client.toml");
   private static final Path NEW_COMMON = CONFIG_DIR.resolve("explosionoverhaul-common.toml");
   private static final Path NEW_CLIENT = CONFIG_DIR.resolve("explosionoverhaul-client.toml");
   private static final Path BLACKLIST_JSON = CONFIG_DIR.resolve("DestroyingBlacklist.json");
   private static final Path SOURCE_MODES_JSON = CONFIG_DIR.resolve("ExplosionSourceBlacklist.json");
   private static final List<ExplosionOverhaul.DelayedSound> delayedSounds = Collections.synchronizedList(new ArrayList<>());
   private static final List<ExplosionOverhaul.DelayedParticle> delayedParticles = Collections.synchronizedList(new ArrayList<>());

   @SubscribeEvent
   public static void onServerTick(Post event) {
   }

   private static void ensureConfigDirectory() {
      try {
         Files.createDirectories(CONFIG_DIR);
         writeConfigReadme();
      } catch (Exception e) {
         LOGGER.warn("Failed to create config/explosionoverhaul directory", e);
      }
   }

   private static void writeConfigReadme() {
      Path readmePath = CONFIG_DIR.resolve("README.md");
      if (!Files.exists(readmePath)) {
         try {
            String content = "# Explosion Overhaul Config Helpers\n\n## Blacklist Files (.json)\n\n### DestroyingBlacklist.json\n- **Format**: `[\"namespace:block_id\", ...]`\n- **Effect**: Blocks listed here are immune to explosion craters.\n\n### GlassBlacklist.json\n- **Format**: `[\"namespace:block_id\", ...]`\n- **Effect**: Blocks listed here won't be shattered by the glass-breaking system.\n\n### ExplosionSourceBlacklist.json\n- **Format**: `{\"namespace:entity_id\": \"MODE\"}`\n- **Modes**:\n  - `DEFAULT`: Standard mod behavior (crater + concussion + sounds).\n  - `VANILLA`: Reverts to vanilla explosion logic for this source.\n  - `NO_DESTRUCTION`: Concussions and sounds only (no crater or glass breaking).\n  - `NO_DESTRUCTION_GLASSWORKS`: Like NO_DESTRUCTION, but glass still shatters.\n\n**Note**: Invalid JSON (extra commas, comments) will cause the mod to use defaults. Restart the game/server for changes to take effect.\n\nhttps://www.youtube.com/watch?v=dQw4w9WgXcQ";
            Files.writeString(readmePath, content);
         } catch (Exception e) {
            LOGGER.warn("Failed to write config README.md", e);
         }
      }
   }

   private static void migrateOldTomlIfPresent() {
      try {
         if (Files.exists(OLD_COMMON)) {
            ensureConfigDirectory();
            if (!Files.exists(NEW_COMMON)) {
               Files.move(OLD_COMMON, NEW_COMMON);
            } else {
               byte[] oldBytes = Files.readAllBytes(OLD_COMMON);
               Files.write(NEW_COMMON, oldBytes, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.CREATE);
               Files.delete(OLD_COMMON);
            }
         }

         if (Files.exists(OLD_CLIENT)) {
            ensureConfigDirectory();
            if (!Files.exists(NEW_CLIENT)) {
               Files.move(OLD_CLIENT, NEW_CLIENT);
            } else {
               byte[] oldBytes = Files.readAllBytes(OLD_CLIENT);
               Files.write(NEW_CLIENT, oldBytes, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.CREATE);
               Files.delete(OLD_CLIENT);
            }
         }
      } catch (Exception e) {
         LOGGER.warn("Failed to migrate old toml configs", e);
      }
   }

   private static void loadBlacklistFromJson() {
      ensureConfigDirectory();
      Gson gson = new GsonBuilder().setPrettyPrinting().create();

      try {
         if (!Files.exists(BLACKLIST_JSON)) {
            try (Writer w = Files.newBufferedWriter(BLACKLIST_JSON)) {
               gson.toJson(DEFAULT_BLACKLIST, w);
            }

            EXPLOSION_BLACKLIST.clear();
            EXPLOSION_BLACKLIST.addAll(DEFAULT_BLACKLIST);
            return;
         }

         try (Reader r = Files.newBufferedReader(BLACKLIST_JSON)) {
            List<String> list = (List<String>)gson.fromJson(r, (new TypeToken<List<String>>() {}).getType());
            if (list != null) {
               EXPLOSION_BLACKLIST.clear();
               EXPLOSION_BLACKLIST.addAll(list);
            }
         }
      } catch (Exception e) {
         LOGGER.warn("Failed to load DestroyingBlacklist.json, falling back to defaults", e);
         EXPLOSION_BLACKLIST.clear();
         EXPLOSION_BLACKLIST.addAll(DEFAULT_BLACKLIST);
      }
   }

   private static void loadSourceModesFromJson() {
      ensureConfigDirectory();
      Gson gson = new GsonBuilder().setPrettyPrinting().create();

      try {
         if (!Files.exists(SOURCE_MODES_JSON)) {
            ensureConfigDirectory();
            SOURCE_MODES.clear();

            try (Writer w = Files.newBufferedWriter(SOURCE_MODES_JSON)) {
               gson.toJson(SOURCE_MODES, w);
            }

            return;
         }

         try (Reader r = Files.newBufferedReader(SOURCE_MODES_JSON)) {
            Map<String, ExplosionOverhaul.ExplosionSourceMode> map = (Map<String, ExplosionOverhaul.ExplosionSourceMode>)gson.fromJson(
               r, (new TypeToken<Map<String, ExplosionOverhaul.ExplosionSourceMode>>() {}).getType()
            );
            if (map != null) {
               SOURCE_MODES.clear();
               SOURCE_MODES.putAll(map);
            }
         }
      } catch (Exception e) {
         LOGGER.warn("Failed to load ExplosionSourceBlacklist.json", e);
      }
   }

   public static ExplosionOverhaul.ExplosionSourceMode getSourceMode(String id) {
      return SOURCE_MODES.getOrDefault(id, ExplosionOverhaul.ExplosionSourceMode.DEFAULT);
   }

   public static Map<String, ExplosionOverhaul.ExplosionSourceMode> getSourceModes() {
      return new HashMap<>(SOURCE_MODES);
   }

   public static void setSourceModes(Map<String, ExplosionOverhaul.ExplosionSourceMode> modes) {
      SOURCE_MODES.clear();
      SOURCE_MODES.putAll(modes);
      Gson gson = new GsonBuilder().setPrettyPrinting().create();

      try (Writer w = Files.newBufferedWriter(SOURCE_MODES_JSON)) {
         gson.toJson(SOURCE_MODES, w);
      } catch (Exception e) {
         LOGGER.warn("Failed to save ExplosionSourceBlacklist.json", e);
      }
   }

   public static List<String> getExplosionBlacklistList() {
      return new ArrayList<>(EXPLOSION_BLACKLIST);
   }

   public static List<String> getDefaultExplosionBlacklist() {
      return new ArrayList<>(DEFAULT_BLACKLIST);
   }

   public static void setExplosionBlacklistFromList(List<String> list) {
      EXPLOSION_BLACKLIST.clear();

      for (String s : list) {
         if (s != null && !s.isBlank()) {
            EXPLOSION_BLACKLIST.add(s.trim());
         }
      }

      Gson gson = new GsonBuilder().setPrettyPrinting().create();

      try (Writer w = Files.newBufferedWriter(BLACKLIST_JSON)) {
         gson.toJson(getExplosionBlacklistList(), w);
      } catch (Exception e) {
         LOGGER.warn("Failed to save DestroyingBlacklist.json", e);
      }
   }

   public static boolean isBlockBlacklisted(Block block) {
      ResourceLocation blockId = BuiltInRegistries.BLOCK.getKey(block);
      if (blockId != null) {
         String blockName = blockId.toString();
         return EXPLOSION_BLACKLIST.contains(blockName);
      } else {
         return false;
      }
   }

   public static boolean isBlockStateBlacklisted(BlockState state) {
      ResourceLocation blockId = BuiltInRegistries.BLOCK.getKey(state.getBlock());
      if (blockId != null) {
         String blockName = blockId.toString();
         return EXPLOSION_BLACKLIST.contains(blockName);
      } else {
         return false;
      }
   }

   public ExplosionOverhaul(IEventBus modEventBus, ModContainer modContainer) {
      modContainer.registerConfig(Type.COMMON, Config.COMMON_SPEC, "explosionoverhaul/explosionoverhaul-common.toml");
      modContainer.registerConfig(Type.CLIENT, Config.CLIENT_SPEC, "explosionoverhaul/explosionoverhaul-client.toml");
      ModSounds.register(modEventBus);
      ModParticles.register(modEventBus);
      ModBlocks.register(modEventBus);
      ModItems.register(modEventBus);
      ModBlockEntities.register(modEventBus);
      ModCreativeTabs.register(modEventBus);
      NeoForge.EVENT_BUS.register(ServerEventHandler.class);
      NeoForge.EVENT_BUS.register(BlockIndexManager.class);
      modEventBus.register(PacketHandler.class);
      modEventBus.addListener(this::commonSetup);
      ClientDistExecutor.run(() -> ClientBootstrap.initialize(modEventBus, modContainer));
   }

   private void commonSetup(FMLCommonSetupEvent event) {
      migrateOldTomlIfPresent();
      loadBlacklistFromJson();
      loadSourceModesFromJson();
      event.enqueueWork(PacketHandler::register);
   }

   @SubscribeEvent
   public static void onServerTick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event) {
      RedstoneLampEffects.onServerTick();
      if (event.getServer() != null) {
         for (ServerLevel level : event.getServer().getAllLevels()) {
            DripstoneEffects.onServerTick(level);
         }
      }

      GlassBreakingEffects.onServerTick();
      AmbientExplosionManager.onServerTick(event.getServer().overworld());
      if (ServerLifecycleHooks.getCurrentServer() != null) {
         AsyncCraterManager.onServerTick(ServerLifecycleHooks.getCurrentServer());
      }

      delayedSounds.removeIf(delayedSound -> {
         delayedSound.ticksRemaining--;
         if (delayedSound.ticksRemaining <= 0L) {
            delayedSound.play();
            return true;
         } else {
            return false;
         }
      });
      delayedParticles.removeIf(delayedParticle -> {
         delayedParticle.ticksRemaining--;
         if (delayedParticle.ticksRemaining <= 0L) {
            delayedParticle.spawn();
            if (delayedParticle.durationTicks > 1L) {
               delayedParticle.durationTicks--;
               delayedParticle.ticksRemaining = 1L;
               return false;
            } else {
               return true;
            }
         } else {
            return false;
         }
      });
   }

   @SubscribeEvent
   public static void onLevelUnload(Unload event) {
      if (event.getLevel() instanceof ServerLevel level) {
         AsyncCraterManager.onLevelUnload(level);
      }
   }

   @SubscribeEvent
   public static void onServerStopped(ServerStoppedEvent event) {
      AsyncCraterManager.shutdown();
   }

   @SubscribeEvent
   public static void onPlayerLogin(PlayerLoggedInEvent event) {
      if (event.getEntity() instanceof ServerPlayer) {
         AmbientExplosionManager.onPlayerLoggedIn((ServerPlayer)event.getEntity());
      }
   }

   @SubscribeEvent
   public static void onPlayerLogout(PlayerLoggedOutEvent event) {
      if (event.getEntity() instanceof ServerPlayer) {
         AmbientExplosionManager.onPlayerLoggedOut((ServerPlayer)event.getEntity());
      }
   }

   public static void addDelayedSound(
      ServerPlayer player, SoundEvent sound, SoundSource source, float x, float y, float z, float volume, float pitch, long seed, long delayTicks
   ) {
      if (player.connection != null) {
         if (delayTicks <= 0L) {
            player.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound), source, x, y, z, volume, pitch, seed));
         } else {
            delayedSounds.add(new ExplosionOverhaul.DelayedSound(player, sound, source, x, y, z, volume, pitch, seed, delayTicks));
         }
      }
   }

   public static void addDelayedParticle(
      ServerLevel level,
      BlockParticleOption particleOption,
      double x,
      double y,
      double z,
      int count,
      double dx,
      double dy,
      double dz,
      double speed,
      long delayTicks,
      long durationTicks
   ) {
      if (delayTicks <= 0L && durationTicks <= 1L) {
         level.sendParticles(particleOption, x, y, z, count, dx, dy, dz, speed);
      } else {
         delayedParticles.add(
            new ExplosionOverhaul.DelayedParticle(level, particleOption, x, y, z, count, dx, dy, dz, speed, delayTicks, Math.max(1L, durationTicks))
         );
      }
   }

   public static class CaveEffects {
      private static final int PLAYER_EFFECT_RADIUS = 10;

      public static void spawnFallingBlocksAndDust(ServerLevel level, Vec3 explosionPos, ServerPlayer player, float power, long initialDelayTicks) {
         RandomSource random = level.getRandom();
         long maxEffectOverallDurationTicks = (2 + random.nextInt(5)) * 20;
         int totalEffectSpawns = 15 + (int)(power / 5.0F * 3.0F);
         totalEffectSpawns = Math.min(totalEffectSpawns, 60);

         for (int i = 0; i < totalEffectSpawns; i++) {
            long individualDelay = initialDelayTicks + random.nextInt((int)maxEffectOverallDurationTicks / 2);
            long randomDurationTicks = 10 + random.nextInt(40);
            spawnEffectAtPlayer(level, player, individualDelay, random, power, randomDurationTicks);
         }
      }

      private static void spawnEffectAtPlayer(ServerLevel level, ServerPlayer player, long delayTicks, RandomSource random, float power, long durationTicks) {
         int xOffset = random.nextInt(21) - 10;
         int zOffset = random.nextInt(21) - 10;
         int ySearchStart = (int)player.getY() + 3 + random.nextInt(4);
         BlockPos playerBlockPos = player.blockPosition();
         BlockPos checkPosBase = new BlockPos(playerBlockPos.getX() + xOffset, ySearchStart, playerBlockPos.getZ() + zOffset);
         BlockPos effectPos = null;

         for (int i = 0; i < 8; i++) {
            BlockPos currentCheck = checkPosBase.below(i);
            if (level.isLoaded(currentCheck) && !(currentCheck.getY() <= player.getY() - 1.0)) {
               BlockState currentState = level.getBlockState(currentCheck);
               if (currentState.isSolid() && !currentState.isAir()) {
                  BlockState aboveState = level.getBlockState(currentCheck.above());
                  if (aboveState.isAir() || level.getBlockState(currentCheck.below()).isAir()) {
                     effectPos = currentCheck;
                     break;
                  }
               }
            }
         }

         if (effectPos != null && effectPos.getY() > level.getMinBuildHeight()) {
            BlockState blockState = level.getBlockState(effectPos);
            if (blockState.isAir()) {
               return;
            }

            ResourceLocation registryName = BuiltInRegistries.BLOCK.getKey(blockState.getBlock());
            String name = registryName != null ? registryName.getPath() : "";
            boolean isSpecialBlock = name.contains("bedrock")
               || name.contains("end_portal")
               || name.contains("end_portal_frame")
               || name.contains("command_block")
               || name.contains("barrier");
            if (isSpecialBlock) {
               return;
            }

            int particleCount = 8 + (int)(power / 10.0F * 1.5);
            particleCount = Math.min(particleCount, 25);
            ExplosionOverhaul.addDelayedParticle(
               level,
               new BlockParticleOption(ParticleTypes.FALLING_DUST, blockState),
               effectPos.getX() + 0.5,
               effectPos.getY() + 0.2,
               effectPos.getZ() + 0.5,
               particleCount,
               0.3,
               0.3,
               0.3,
               0.02,
               delayTicks,
               durationTicks
            );
            if (random.nextDouble() < 0.3 + power * 0.02) {
               ExplosionOverhaul.addDelayedSound(
                  player,
                  ModSounds.DUST_SOUND.get(),
                  SoundSource.BLOCKS,
                  effectPos.getX() + 0.5F,
                  effectPos.getY() + 0.5F,
                  effectPos.getZ() + 0.5F,
                  0.6F + random.nextFloat() * 0.4F,
                  0.85F + random.nextFloat() * 0.3F,
                  player.getRandom().nextLong(),
                  delayTicks + random.nextInt(10)
               );
            }

            if (random.nextDouble() < 0.03 + power * 0.005 && power > 10.0F) {
               ExplosionOverhaul.addDelayedSound(
                  player,
                  ModSounds.FALLING_STONES_SOUND.get(),
                  SoundSource.BLOCKS,
                  effectPos.getX() + 0.5F,
                  effectPos.getY() + 0.5F,
                  effectPos.getZ() + 0.5F,
                  0.8F + random.nextFloat() * 0.2F,
                  0.9F + random.nextFloat() * 0.2F,
                  player.getRandom().nextLong(),
                  delayTicks + random.nextInt(20)
               );
            }
         }
      }
   }

   public static class ClientSetup {
      private static boolean hasPreWarmed = false;

      public static void init(FMLClientSetupEvent event) {
         ExplosionTextureManager.getInstance().reload();
      }

      public static void registerReloadListeners(RegisterClientReloadListenersEvent event) {
         event.registerReloadListener(new ExplosionOverhaul.ClientSetup.TexturePreloader());
      }

      public static void registerShaders(RegisterShadersEvent event) {
         try {
            event.registerShader(
               new ShaderInstance(
                  event.getResourceProvider(), ResourceLocation.fromNamespaceAndPath("explosionoverhaul", "blur"), DefaultVertexFormat.POSITION_TEX
               ),
               Blur::setShader
            );
         } catch (IOException e) {
            ExplosionOverhaul.LOGGER.warn("Failed to load core shaders", e);
         }
      }

      public static void registerParticleFactories(RegisterParticleProvidersEvent event) {
         event.registerSpriteSet(ModParticles.CUSTOM_GLOW.get(), CustomGlowParticleProvider::new);
         event.registerSpriteSet(ModParticles.PLASMA.get(), PlasmaParticle.Provider::new);
         event.registerSpriteSet(ModParticles.CUSTOM_SMOKE.get(), SmokeParticle.Provider::new);
         event.registerSpriteSet((ParticleType)ModParticles.LINE_SPARK.get(), LineSparkParticleProvider::new);
         ExplosionOverhaul.LOGGER.info("Registered custom particle providers.");
      }

      public static void registerGuiLayers(RegisterGuiLayersEvent event) {
         event.registerAboveAll(ResourceLocation.fromNamespaceAndPath("explosionoverhaul", "hud_layers"), (guiGraphics, deltaTracker) -> {
            RenderGuiOverlayEvent.Post all = new RenderGuiOverlayEvent.Post(guiGraphics, ResourceLocation.fromNamespaceAndPath("minecraft", "all"));
            Blur.render(Blur.RenderStage.HUD);
            ScanProgressHUD.onRenderGuiOverlay(all);
            ScanPromptHUD.onRenderGuiOverlay(all);
            ScanInfoHUD.onRenderGuiOverlay(all);
            ScanLoadPromptHUD.onRenderGuiOverlay(all);
            ScanLoadInfoHUD.onRenderGuiOverlay(all);
            RenderGuiOverlayEvent.Post crosshair = new RenderGuiOverlayEvent.Post(guiGraphics, ResourceLocation.fromNamespaceAndPath("minecraft", "crosshair"));
            ClientEffects.renderFlash(crosshair);
            ConcussionAudioEffect.renderHeartbeatHUD(guiGraphics);
            TestWatermarkOverlay.render(guiGraphics);
         });
      }

      public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
         ModKeyMappings.register(event);
      }

      public static void registerBlockEntityRenderers(RegisterRenderers event) {
         event.registerBlockEntityRenderer(ModBlockEntities.VINLANX_THE_LIGHT.get(), VinlanxTheLightRenderer::new);
      }

      @SubscribeEvent
      public static void onClientTick(net.neoforged.neoforge.client.event.ClientTickEvent.Post event) {
         ClientEffects.onClientTick();
         if (!hasPreWarmed && Minecraft.getInstance().level != null && Minecraft.getInstance().player != null) {
            ExplosionOverhaul.LOGGER.info("Pre-warming explosion particle render pipeline...");
            ClientLevel level = Minecraft.getInstance().level;
            double x = Minecraft.getInstance().player.getX();
            double y = -200.0;
            double z = Minecraft.getInstance().player.getZ();
            level.addParticle(new PlasmaParticleOptions(1.0F), x, y, z, 0.0, 0.0, 0.0);
            ExplosionOverhaul.LOGGER.info("Pre-warming 'glow' animation...");
            level.addParticle(new CustomGlowParticleOptions(0, 1.0F, 0.01F, 0, (float)y, 4.0F, 0.0F), x, y, z, 0.0, 0.0, 0.0);
            ExplosionOverhaul.LOGGER.info("Pre-warming 'glow_2' animation...");
            level.addParticle(new CustomGlowParticleOptions(0, 1.0F, 0.01F, 1, (float)y, 4.0F, 0.0F), x, y, z, 0.0, 0.0, 0.0);
            ExplosionOverhaul.LOGGER.info("Pre-warming 'sglow' animation...");
            level.addParticle(new CustomGlowParticleOptions(0, 1.0F, 0.01F, 2, (float)y, 4.0F, 0.0F), x, y, z, 0.0, 0.0, 0.0);
            hasPreWarmed = true;
            ExplosionOverhaul.LOGGER.info("Explosion particle pipeline pre-warmed successfully.");
         }
      }

      @SubscribeEvent
      public static void onPlayerLogout(LoggingOut event) {
         ExplosionOverhaul.LOGGER.info("Player logged out, resetting particle pre-warmer and scan HUDs.");
         hasPreWarmed = false;
         ExplosionWindController.reset();
         ScanProgressHUD.reset();
         ScanPromptHUD.setVisible(false);
         ScanLoadPromptHUD.setVisible(false);
         ScanInfoHUD.setVisible(false);
         ScanLoadInfoHUD.setVisible(false);
      }

      public static void onRenderGuiOverlay(RenderGuiOverlayEvent.Post event) {
         if (event.getOverlay().id().getPath().equals("all")) {
            Blur.render(Blur.RenderStage.HUD);
         }

         if (event.getOverlay().id().getPath().equals("crosshair")) {
            ClientEffects.renderFlash(event);
            ConcussionAudioEffect.renderHeartbeatHUD(event.getGuiGraphics());
         }
      }

      public static class TexturePreloader implements PreparableReloadListener {
         public CompletableFuture<Void> reload(
            PreparationBarrier pPreparationBarrier,
            ResourceManager pResourceManager,
            ProfilerFiller pPreparationsProfiler,
            ProfilerFiller pReloadProfiler,
            Executor pBackgroundExecutor,
            Executor pGameExecutor
         ) {
            CompletableFuture<List<ResourceLocation>> prepareFuture = CompletableFuture.supplyAsync(
               () -> {
                  ExplosionOverhaul.LOGGER.info("Scanning for all mod textures to preload...");
                  return pResourceManager.listResources("textures", path -> path.getNamespace().equals("explosionoverhaul") && path.getPath().endsWith(".png"))
                     .keySet()
                     .stream()
                     .toList();
               },
               pBackgroundExecutor
            );
            return prepareFuture.thenCompose(locationsToLoad -> pPreparationBarrier.wait(locationsToLoad).thenRunAsync(() -> {
               if (locationsToLoad.isEmpty()) {
                  ExplosionOverhaul.LOGGER.warn("Did not find any textures to preload for mod '{}'.", "explosionoverhaul");
               } else {
                  ExplosionOverhaul.LOGGER.info("Preloading {} textures from '{}' to GPU...", locationsToLoad.size(), "explosionoverhaul");
                  TextureManager textureManager = Minecraft.getInstance().getTextureManager();

                  for (ResourceLocation location : locationsToLoad) {
                     textureManager.getTexture(location);
                  }

                  ExplosionTextureManager.getInstance().reload();
                  ExplosionOverhaul.LOGGER.info("Finished preloading all textures for the mod.");
               }
            }, pGameExecutor));
         }
      }
   }

   public static class DelayedParticle {
      public ServerLevel level;
      public BlockParticleOption particleOption;
      public double x;
      public double y;
      public double z;
      public int count;
      public double dx;
      public double dy;
      public double dz;
      public double speed;
      public long ticksRemaining;
      public long durationTicks;

      public DelayedParticle(
         ServerLevel level,
         BlockParticleOption particleOption,
         double x,
         double y,
         double z,
         int count,
         double dx,
         double dy,
         double dz,
         double speed,
         long ticksRemaining,
         long durationTicks
      ) {
         this.level = level;
         this.particleOption = particleOption;
         this.x = x;
         this.y = y;
         this.z = z;
         this.count = count;
         this.dx = dx;
         this.dy = dy;
         this.dz = dz;
         this.speed = speed;
         this.ticksRemaining = ticksRemaining;
         this.durationTicks = durationTicks;
      }

      public void spawn() {
         int particlesPerSpawn = Math.max(1, this.count / (int)Math.max(1L, this.durationTicks));
         this.level.sendParticles(this.particleOption, this.x, this.y, this.z, particlesPerSpawn, this.dx, this.dy, this.dz, this.speed);
      }
   }

   public static class DelayedSound {
      public ServerPlayer player;
      public SoundEvent sound;
      public SoundSource source;
      public float x;
      public float y;
      public float z;
      public float volume;
      public float pitch;
      public long seed;
      public long ticksRemaining;

      public DelayedSound(
         ServerPlayer player, SoundEvent sound, SoundSource source, float x, float y, float z, float volume, float pitch, long seed, long ticksRemaining
      ) {
         this.player = player;
         this.sound = sound;
         this.source = source;
         this.x = x;
         this.y = y;
         this.z = z;
         this.volume = volume;
         this.pitch = pitch;
         this.seed = seed;
         this.ticksRemaining = ticksRemaining;
      }

      public void play() {
         if (this.player.connection != null) {
            this.player
               .connection
               .send(
                  new ClientboundSoundPacket(
                     BuiltInRegistries.SOUND_EVENT.wrapAsHolder(this.sound), this.source, this.x, this.y, this.z, this.volume, this.pitch, this.seed
                  )
               );
         }
      }
   }

   public enum ExplosionSourceMode {
      DEFAULT,
      VANILLA,
      NO_DESTRUCTION,
      NO_DESTRUCTION_GLASSWORKS;
   }
}

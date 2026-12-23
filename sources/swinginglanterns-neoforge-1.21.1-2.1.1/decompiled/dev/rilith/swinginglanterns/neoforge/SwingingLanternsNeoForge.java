package dev.rilith.swinginglanterns.neoforge;

import dev.rilith.swinginglanterns.SwingingLanterns;
import dev.rilith.swinginglanterns.blockentity.SwingingLanternBlockEntity;
import dev.rilith.swinginglanterns.config.LanternConfig;
import dev.rilith.swinginglanterns.neoforge.addon.NeoForgeAddonActions;
import dev.rilith.swinginglanterns.neoforge.client.NeoForgeAddonActionsClient;
import dev.rilith.swinginglanterns.neoforge.client.SwingingLanternsNeoForgeClient;
import dev.rilith.swinginglanterns.network.PlayerPassThroughEnabledPayload;
import dev.rilith.swinginglanterns.registry.AddonRegistry;
import dev.rilith.swinginglanterns.registry.SwingingLanternBlockEntityTypes;
import dev.rilith.swinginglanterns.util.LanternBlockEntityRefresher;
import java.lang.reflect.Constructor;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityType.BlockEntitySupplier;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;
import net.neoforged.neoforge.event.level.ChunkEvent.Load;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod("swinginglanterns")
public final class SwingingLanternsNeoForge {
   private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister.create(
      BuiltInRegistries.BLOCK_ENTITY_TYPE, "swinginglanterns"
   );
   private static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SwingingLanternBlockEntity>> LANTERN = BLOCK_ENTITY_TYPES.register(
      "lantern", () -> {
         BlockEntityType<SwingingLanternBlockEntity> type = createLanternBlockEntityType(SwingingLanternBlockEntityTypes.lanternBlocks());
         SwingingLanternBlockEntityTypes.setLantern(type);
         return type;
      }
   );

   public SwingingLanternsNeoForge(IEventBus modBus, ModContainer modContainer) {
      Dist dist = currentDist();
      boolean isClient = dist == Dist.CLIENT;
      boolean dedicatedServer = dist == Dist.DEDICATED_SERVER;
      BLOCK_ENTITY_TYPES.register(modBus);
      SwingingLanterns.init(isClient, dedicatedServer);
      modBus.addListener(SwingingLanternsNeoForge::registerPayloads);
      modBus.addListener(SwingingLanternsNeoForge::onCommonSetup);
      IEventBus gameBus = NeoForge.EVENT_BUS;
      gameBus.addListener(SwingingLanternsNeoForge::onChunkLoad);
      gameBus.addListener(SwingingLanternsNeoForge::onPlayerJoin);
      if (isClient) {
         modBus.addListener(SwingingLanternsNeoForge::onClientSetup);
         SwingingLanternsNeoForgeClient.registerConfigScreen(modContainer);
         SwingingLanternsNeoForgeClient.init(modBus, gameBus);
         NeoForgeAddonActionsClient.init(gameBus);
      }
   }

   private static void onCommonSetup(FMLCommonSetupEvent event) {
      event.enqueueWork(AddonRegistry::runCommon);
   }

   private static void onClientSetup(FMLClientSetupEvent event) {
      event.enqueueWork(() -> {
         AddonRegistry.runClient();
         SwingingLanternsNeoForgeClient.registerAddonConfigScreens();
      });
   }

   private static void registerPayloads(RegisterPayloadHandlersEvent event) {
      PayloadRegistrar registrar = event.registrar("swinginglanterns").optional();
      NeoForgeAddonActions.registerPayloads(registrar);
      registrar.playToClient(
         PlayerPassThroughEnabledPayload.ID, PlayerPassThroughEnabledPayload.CODEC, SwingingLanternsNeoForge::handlePlayerPassThroughOnClient
      );
   }

   public static BlockEntityType<SwingingLanternBlockEntity> lanternBlockEntityType() {
      return (BlockEntityType<SwingingLanternBlockEntity>)LANTERN.get();
   }

   private static void handlePlayerPassThroughOnClient(PlayerPassThroughEnabledPayload payload, IPayloadContext context) {
      context.enqueueWork(() -> SwingingLanternsNeoForgeClient.onPassThroughPayload());
   }

   @SubscribeEvent
   private static void onChunkLoad(Load event) {
      if (!(event.getLevel() instanceof Level world && world.isClientSide())) {
         if (event.getChunk() instanceof LevelChunk worldChunk) {
            LanternBlockEntityRefresher.backfillLanternBlockEntities(worldChunk);
         }
      }
   }

   @SubscribeEvent
   private static void onPlayerJoin(PlayerLoggedInEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         NeoForgeAddonActions.onPlayerJoin(player);
         LanternConfig cfg = SwingingLanterns.CONFIG;
         if (cfg != null && cfg.playerPassThroughLanternColliders) {
            if (player.connection.hasChannel(PlayerPassThroughEnabledPayload.ID)) {
               PacketDistributor.sendToPlayer(player, PlayerPassThroughEnabledPayload.INSTANCE, new CustomPacketPayload[0]);
            }
         }
      }
   }

   private static Dist currentDist() {
      try {
         return (Dist)FMLEnvironment.class.getMethod("getDist").invoke(null);
      } catch (ReflectiveOperationException ignored) {
         try {
            return (Dist)FMLEnvironment.class.getField("dist").get(null);
         } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Unable to resolve NeoForge distribution", exception);
         }
      }
   }

   private static BlockEntityType<SwingingLanternBlockEntity> createLanternBlockEntityType(Block[] blocks) {
      BlockEntitySupplier<SwingingLanternBlockEntity> factory = SwingingLanternBlockEntity::new;
      LinkedHashSet<Block> validBlocks = new LinkedHashSet<>(Arrays.asList(blocks));

      try {
         Class<?> dataFixerType = Class.forName("com.mojang.datafixers.types.Type");
         Constructor<?> constructor = findBlockEntityTypeConstructor(BlockEntitySupplier.class, Set.class, dataFixerType);
         if (constructor != null) {
            return (BlockEntityType<SwingingLanternBlockEntity>)constructor.newInstance(factory, validBlocks, null);
         }

         constructor = findBlockEntityTypeConstructor(BlockEntitySupplier.class, Set.class);
         if (constructor != null) {
            return (BlockEntityType<SwingingLanternBlockEntity>)constructor.newInstance(factory, validBlocks);
         }

         constructor = findBlockEntityTypeConstructor(BlockEntitySupplier.class, Block[].class);
         if (constructor != null) {
            return (BlockEntityType<SwingingLanternBlockEntity>)constructor.newInstance(factory, blocks);
         }
      } catch (ReflectiveOperationException exception) {
         throw new IllegalStateException("Unable to create Swinging Lantern block entity type on NeoForge", exception);
      }

      throw new IllegalStateException("No compatible NeoForge BlockEntityType constructor found");
   }

   private static Constructor<?> findBlockEntityTypeConstructor(Class<?>... parameterTypes) {
      try {
         return BlockEntityType.class.getConstructor(parameterTypes);
      } catch (NoSuchMethodException ignored) {
         return null;
      }
   }
}

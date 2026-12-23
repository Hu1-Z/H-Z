package net.mcreator.createstuffadditions.network;

import net.mcreator.createstuffadditions.CreateSaMod;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedData.Factory;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries.Keys;

@EventBusSubscriber(bus = Bus.MOD)
public class CreateSaModVariables {
   public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(Keys.ATTACHMENT_TYPES, "create_sa");
   public static double db_y = 0.0;
   public static double db_z = 0.0;
   public static double db_x = 0.0;

   @SubscribeEvent
   public static void init(FMLCommonSetupEvent event) {
      CreateSaMod.addNetworkMessage(
         CreateSaModVariables.SavedDataSyncMessage.TYPE,
         CreateSaModVariables.SavedDataSyncMessage.STREAM_CODEC,
         CreateSaModVariables.SavedDataSyncMessage::handleData
      );
   }

   @EventBusSubscriber
   public static class EventBusVariableHandlers {
      @SubscribeEvent
      public static void onPlayerLoggedIn(PlayerLoggedInEvent event) {
         if (event.getEntity() instanceof ServerPlayer player) {
            SavedData mapdata = CreateSaModVariables.MapVariables.get(event.getEntity().level());
            SavedData worlddata = CreateSaModVariables.WorldVariables.get(event.getEntity().level());
            if (mapdata != null) {
               PacketDistributor.sendToPlayer(player, new CreateSaModVariables.SavedDataSyncMessage(0, mapdata), new CustomPacketPayload[0]);
            }

            if (worlddata != null) {
               PacketDistributor.sendToPlayer(player, new CreateSaModVariables.SavedDataSyncMessage(1, worlddata), new CustomPacketPayload[0]);
            }
         }
      }

      @SubscribeEvent
      public static void onPlayerChangedDimension(PlayerChangedDimensionEvent event) {
         if (event.getEntity() instanceof ServerPlayer player) {
            SavedData worlddata = CreateSaModVariables.WorldVariables.get(event.getEntity().level());
            if (worlddata != null) {
               PacketDistributor.sendToPlayer(player, new CreateSaModVariables.SavedDataSyncMessage(1, worlddata), new CustomPacketPayload[0]);
            }
         }
      }
   }

   public static class MapVariables extends SavedData {
      public static final String DATA_NAME = "create_sa_mapvars";
      public boolean CsaFlying = false;
      public double brassJetpackMaxHeight = 28.0;
      public double andesiteJetpackMaxHeight = 18.0;
      public double copperJetpackMaxHeight = 18.0;
      public double netheriteJetpackMaxHeight = 28.0;
      public boolean enableAboveCloudEnchant = false;
      public double brassJetpackSpeed = 0.06;
      public double andesiteJetpackSpeed = 0.08;
      public double copperJetpackSpeed = 0.02;
      public double netheriteJetpackSpeed = 0.08;
      public double grapplinWhiskSpeed = 0.2;
      public double gadgetCapacity = 1600.0;
      public double smallTankCapacity = 800.0;
      public double mediumTankCapacity = 1600.0;
      public double largeTankCapacity = 3200.0;
      public boolean enableDiggingEnchant = true;
      public boolean enableImpactEnchant = true;
      public boolean enableGravityGunEnchant = true;
      public boolean enableHellfireEnchant = true;
      public boolean enableDrillDroneModule = true;
      public boolean enableFanDroneModule = true;
      public boolean enableMagnetDroneModule = true;
      public boolean enableVaultDroneModule = true;
      public boolean MagnetModuleBlockLimitation = false;
      public boolean enableChunkEaterEnchant = false;
      static CreateSaModVariables.MapVariables clientSide = new CreateSaModVariables.MapVariables();

      public static CreateSaModVariables.MapVariables load(CompoundTag tag, Provider lookupProvider) {
         CreateSaModVariables.MapVariables data = new CreateSaModVariables.MapVariables();
         data.read(tag, lookupProvider);
         return data;
      }

      public void read(CompoundTag nbt, Provider lookupProvider) {
         this.CsaFlying = nbt.getBoolean("CsaFlying");
         this.brassJetpackMaxHeight = nbt.getDouble("brassJetpackMaxHeight");
         this.andesiteJetpackMaxHeight = nbt.getDouble("andesiteJetpackMaxHeight");
         this.copperJetpackMaxHeight = nbt.getDouble("copperJetpackMaxHeight");
         this.netheriteJetpackMaxHeight = nbt.getDouble("netheriteJetpackMaxHeight");
         this.enableAboveCloudEnchant = nbt.getBoolean("enableAboveCloudEnchant");
         this.brassJetpackSpeed = nbt.getDouble("brassJetpackSpeed");
         this.andesiteJetpackSpeed = nbt.getDouble("andesiteJetpackSpeed");
         this.copperJetpackSpeed = nbt.getDouble("copperJetpackSpeed");
         this.netheriteJetpackSpeed = nbt.getDouble("netheriteJetpackSpeed");
         this.grapplinWhiskSpeed = nbt.getDouble("grapplinWhiskSpeed");
         this.gadgetCapacity = nbt.getDouble("gadgetCapacity");
         this.smallTankCapacity = nbt.getDouble("smallTankCapacity");
         this.mediumTankCapacity = nbt.getDouble("mediumTankCapacity");
         this.largeTankCapacity = nbt.getDouble("largeTankCapacity");
         this.enableDiggingEnchant = nbt.getBoolean("enableDiggingEnchant");
         this.enableImpactEnchant = nbt.getBoolean("enableImpactEnchant");
         this.enableGravityGunEnchant = nbt.getBoolean("enableGravityGunEnchant");
         this.enableHellfireEnchant = nbt.getBoolean("enableHellfireEnchant");
         this.enableDrillDroneModule = nbt.getBoolean("enableDrillDroneModule");
         this.enableFanDroneModule = nbt.getBoolean("enableFanDroneModule");
         this.enableMagnetDroneModule = nbt.getBoolean("enableMagnetDroneModule");
         this.enableVaultDroneModule = nbt.getBoolean("enableVaultDroneModule");
         this.MagnetModuleBlockLimitation = nbt.getBoolean("MagnetModuleBlockLimitation");
         this.enableChunkEaterEnchant = nbt.getBoolean("enableChunkEaterEnchant");
      }

      public CompoundTag save(CompoundTag nbt, Provider lookupProvider) {
         nbt.putBoolean("CsaFlying", this.CsaFlying);
         nbt.putDouble("brassJetpackMaxHeight", this.brassJetpackMaxHeight);
         nbt.putDouble("andesiteJetpackMaxHeight", this.andesiteJetpackMaxHeight);
         nbt.putDouble("copperJetpackMaxHeight", this.copperJetpackMaxHeight);
         nbt.putDouble("netheriteJetpackMaxHeight", this.netheriteJetpackMaxHeight);
         nbt.putBoolean("enableAboveCloudEnchant", this.enableAboveCloudEnchant);
         nbt.putDouble("brassJetpackSpeed", this.brassJetpackSpeed);
         nbt.putDouble("andesiteJetpackSpeed", this.andesiteJetpackSpeed);
         nbt.putDouble("copperJetpackSpeed", this.copperJetpackSpeed);
         nbt.putDouble("netheriteJetpackSpeed", this.netheriteJetpackSpeed);
         nbt.putDouble("grapplinWhiskSpeed", this.grapplinWhiskSpeed);
         nbt.putDouble("gadgetCapacity", this.gadgetCapacity);
         nbt.putDouble("smallTankCapacity", this.smallTankCapacity);
         nbt.putDouble("mediumTankCapacity", this.mediumTankCapacity);
         nbt.putDouble("largeTankCapacity", this.largeTankCapacity);
         nbt.putBoolean("enableDiggingEnchant", this.enableDiggingEnchant);
         nbt.putBoolean("enableImpactEnchant", this.enableImpactEnchant);
         nbt.putBoolean("enableGravityGunEnchant", this.enableGravityGunEnchant);
         nbt.putBoolean("enableHellfireEnchant", this.enableHellfireEnchant);
         nbt.putBoolean("enableDrillDroneModule", this.enableDrillDroneModule);
         nbt.putBoolean("enableFanDroneModule", this.enableFanDroneModule);
         nbt.putBoolean("enableMagnetDroneModule", this.enableMagnetDroneModule);
         nbt.putBoolean("enableVaultDroneModule", this.enableVaultDroneModule);
         nbt.putBoolean("MagnetModuleBlockLimitation", this.MagnetModuleBlockLimitation);
         nbt.putBoolean("enableChunkEaterEnchant", this.enableChunkEaterEnchant);
         return nbt;
      }

      public void syncData(LevelAccessor world) {
         this.setDirty();
         if (world instanceof Level && !world.isClientSide()) {
            PacketDistributor.sendToAllPlayers(new CreateSaModVariables.SavedDataSyncMessage(0, this), new CustomPacketPayload[0]);
         }
      }

      public static CreateSaModVariables.MapVariables get(LevelAccessor world) {
         return world instanceof ServerLevelAccessor serverLevelAcc
            ? (CreateSaModVariables.MapVariables)serverLevelAcc.getLevel()
               .getServer()
               .getLevel(Level.OVERWORLD)
               .getDataStorage()
               .computeIfAbsent(new Factory(CreateSaModVariables.MapVariables::new, CreateSaModVariables.MapVariables::load), "create_sa_mapvars")
            : clientSide;
      }
   }

   public record SavedDataSyncMessage(int dataType, SavedData data) implements CustomPacketPayload {
      public static final Type<CreateSaModVariables.SavedDataSyncMessage> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("create_sa", "saved_data_sync"));
      public static final StreamCodec<RegistryFriendlyByteBuf, CreateSaModVariables.SavedDataSyncMessage> STREAM_CODEC = StreamCodec.of((buffer, message) -> {
         buffer.writeInt(message.dataType);
         if (message.data != null) {
            buffer.writeNbt(message.data.save(new CompoundTag(), buffer.registryAccess()));
         }
      }, buffer -> {
         int dataType = buffer.readInt();
         CompoundTag nbt = buffer.readNbt();
         SavedData data = null;
         if (nbt != null) {
            data = (SavedData)(dataType == 0 ? new CreateSaModVariables.MapVariables() : new CreateSaModVariables.WorldVariables());
            if (data instanceof CreateSaModVariables.MapVariables mapVariables) {
               mapVariables.read(nbt, buffer.registryAccess());
            } else if (data instanceof CreateSaModVariables.WorldVariables worldVariables) {
               worldVariables.read(nbt, buffer.registryAccess());
            }
         }

         return new CreateSaModVariables.SavedDataSyncMessage(dataType, data);
      });

      public Type<CreateSaModVariables.SavedDataSyncMessage> type() {
         return TYPE;
      }

      public static void handleData(CreateSaModVariables.SavedDataSyncMessage message, IPayloadContext context) {
         if (context.flow() == PacketFlow.CLIENTBOUND && message.data != null) {
            context.enqueueWork(
                  () -> {
                     if (message.dataType == 0) {
                        CreateSaModVariables.MapVariables.clientSide
                           .read(message.data.save(new CompoundTag(), context.player().registryAccess()), context.player().registryAccess());
                     } else {
                        CreateSaModVariables.WorldVariables.clientSide
                           .read(message.data.save(new CompoundTag(), context.player().registryAccess()), context.player().registryAccess());
                     }
                  }
               )
               .exceptionally(e -> {
                  context.connection().disconnect(Component.literal(e.getMessage()));
                  return null;
               });
         }
      }
   }

   public static class WorldVariables extends SavedData {
      public static final String DATA_NAME = "create_sa_worldvars";
      static CreateSaModVariables.WorldVariables clientSide = new CreateSaModVariables.WorldVariables();

      public static CreateSaModVariables.WorldVariables load(CompoundTag tag, Provider lookupProvider) {
         CreateSaModVariables.WorldVariables data = new CreateSaModVariables.WorldVariables();
         data.read(tag, lookupProvider);
         return data;
      }

      public void read(CompoundTag nbt, Provider lookupProvider) {
      }

      public CompoundTag save(CompoundTag nbt, Provider lookupProvider) {
         return nbt;
      }

      public void syncData(LevelAccessor world) {
         this.setDirty();
         if (world instanceof ServerLevel level) {
            PacketDistributor.sendToPlayersInDimension(level, new CreateSaModVariables.SavedDataSyncMessage(1, this), new CustomPacketPayload[0]);
         }
      }

      public static CreateSaModVariables.WorldVariables get(LevelAccessor world) {
         return world instanceof ServerLevel level
            ? (CreateSaModVariables.WorldVariables)level.getDataStorage()
               .computeIfAbsent(new Factory(CreateSaModVariables.WorldVariables::new, CreateSaModVariables.WorldVariables::load), "create_sa_worldvars")
            : clientSide;
      }
   }
}

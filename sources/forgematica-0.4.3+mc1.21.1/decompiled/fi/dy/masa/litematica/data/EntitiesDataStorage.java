package fi.dy.masa.litematica.data;

import com.google.gson.JsonObject;
import com.mojang.datafixers.util.Either;
import fi.dy.masa.litematica.Litematica;
import fi.dy.masa.litematica.config.Configs;
import fi.dy.masa.litematica.network.ServuxLitematicaHandler;
import fi.dy.masa.litematica.network.ServuxLitematicaPacket;
import fi.dy.masa.litematica.util.EntityUtils;
import fi.dy.masa.litematica.util.PositionUtils;
import fi.dy.masa.litematica.world.WorldSchematic;
import fi.dy.masa.malilib.interfaces.IClientTickHandler;
import fi.dy.masa.malilib.interfaces.IDataSyncer;
import fi.dy.masa.malilib.mixin.entity.IMixinAbstractHorseEntity;
import fi.dy.masa.malilib.mixin.entity.IMixinPiglinEntity;
import fi.dy.masa.malilib.mixin.network.IMixinDataQueryHandler;
import fi.dy.masa.malilib.network.ClientPlayHandler;
import fi.dy.masa.malilib.network.IPluginClientPlayHandler;
import fi.dy.masa.malilib.util.InventoryUtils;
import fi.dy.masa.malilib.util.WorldUtils;
import fi.dy.masa.malilib.util.nbt.NbtUtils;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.tuple.Pair;

public class EntitiesDataStorage implements IClientTickHandler, IDataSyncer {
   private static final EntitiesDataStorage INSTANCE = new EntitiesDataStorage();
   private static final ServuxLitematicaHandler<ServuxLitematicaPacket.Payload> HANDLER = ServuxLitematicaHandler.getInstance();
   private final Minecraft mc;
   private boolean servuxServer = false;
   private boolean hasInValidServux = false;
   private String servuxVersion;
   private final long chunkTimeoutMs = 5000L;
   private boolean checkOpStatus = true;
   private boolean hasOpStatus = false;
   private long lastOpCheck = 0L;
   private final ConcurrentHashMap<BlockPos, Pair<Long, Pair<BlockEntity, CompoundTag>>> blockEntityCache = new ConcurrentHashMap<>();
   private final ConcurrentHashMap<Integer, Pair<Long, Pair<Entity, CompoundTag>>> entityCache = new ConcurrentHashMap<>();
   private final long cacheTimeout = 4L;
   private final long longCacheTimeout = 30L;
   private boolean shouldUseLongTimeout = false;
   private long serverTickTime = 0L;
   private final Set<BlockPos> pendingBlockEntitiesQueue = new LinkedHashSet<>();
   private final Set<Integer> pendingEntitiesQueue = new LinkedHashSet<>();
   private final Set<ChunkPos> pendingChunks = new LinkedHashSet<>();
   private final Set<ChunkPos> completedChunks = new LinkedHashSet<>();
   private final Map<ChunkPos, Long> pendingChunkTimeout = new HashMap<>();
   private final Map<Integer, Either<BlockPos, Integer>> transactionToBlockPosOrEntityId = new HashMap<>();
   private ClientLevel clientWorld;
   private boolean sentBackupPackets = false;
   private boolean receivedBackupPackets = false;
   private final HashMap<ChunkPos, Set<BlockPos>> pendingBackupChunk_BlockEntities = new HashMap<>();
   private final HashMap<ChunkPos, Set<Integer>> pendingBackupChunk_Entities = new HashMap<>();

   public static EntitiesDataStorage getInstance() {
      return INSTANCE;
   }

   @Nullable
   public Level getWorld() {
      return WorldUtils.getBestWorld(this.mc);
   }

   public ClientLevel getClientWorld() {
      if (this.clientWorld == null) {
         this.clientWorld = this.mc.level;
      }

      return this.clientWorld;
   }

   private EntitiesDataStorage() {
      this.mc = Minecraft.getInstance();
   }

   public void onClientTick(Minecraft mc) {
      long now = System.currentTimeMillis();
      if (now - this.serverTickTime > 50L) {
         if (!Configs.Generic.ENTITY_DATA_SYNC.getBooleanValue()) {
            this.serverTickTime = now;
            if (!DataManager.getInstance().hasIntegratedServer() && this.hasServuxServer()) {
               this.servuxServer = false;
               HANDLER.unregisterPlayReceiver();
            }

            if (!Configs.Generic.ENTITY_DATA_SYNC_BACKUP.getBooleanValue()) {
               if (!this.pendingBlockEntitiesQueue.isEmpty()) {
                  this.pendingBlockEntitiesQueue.clear();
               }

               if (!this.pendingEntitiesQueue.isEmpty()) {
                  this.pendingEntitiesQueue.clear();
               }

               return;
            }
         } else if (Configs.Generic.ENTITY_DATA_SYNC.getBooleanValue()
            && !DataManager.getInstance().hasIntegratedServer()
            && !this.hasServuxServer()
            && !this.hasInValidServux
            && this.getWorld() != null) {
            HANDLER.registerPlayReceiver(ServuxLitematicaPacket.Payload.ID, HANDLER::receivePlayPayload);
            this.requestMetadata();
         }

         this.tickCache(now);

         for (int i = 0; i < Configs.Generic.SERVER_NBT_REQUEST_RATE.getIntegerValue(); i++) {
            if (!this.pendingBlockEntitiesQueue.isEmpty()) {
               Iterator<BlockPos> iter = this.pendingBlockEntitiesQueue.iterator();
               BlockPos pos = iter.next();
               iter.remove();
               if (this.hasServuxServer()) {
                  this.requestServuxBlockEntityData(pos);
               } else if (this.shouldUseQuery()) {
                  this.requestQueryBlockEntity(pos);
               }
            }

            if (!this.pendingEntitiesQueue.isEmpty()) {
               Iterator<Integer> iter = this.pendingEntitiesQueue.iterator();
               int entityId = iter.next();
               iter.remove();
               if (this.hasServuxServer()) {
                  this.requestServuxEntityData(entityId);
               } else if (this.shouldUseQuery()) {
                  this.requestQueryEntityData(entityId);
               }
            }
         }

         this.serverTickTime = System.currentTimeMillis();
      }
   }

   public ResourceLocation getNetworkChannel() {
      return ServuxLitematicaHandler.CHANNEL_ID;
   }

   private ClientPacketListener getVanillaHandler() {
      return this.mc.player != null ? this.mc.player.connection : null;
   }

   public IPluginClientPlayHandler<ServuxLitematicaPacket.Payload> getNetworkHandler() {
      return HANDLER;
   }

   public void reset(boolean isLogout) {
      if (isLogout) {
         Litematica.debugLog("EntitiesDataStorage#reset() - log-out");
         HANDLER.reset(this.getNetworkChannel());
         HANDLER.resetFailures(this.getNetworkChannel());
         this.servuxServer = false;
         this.hasInValidServux = false;
         this.sentBackupPackets = false;
         this.receivedBackupPackets = false;
         this.checkOpStatus = false;
         this.hasOpStatus = false;
         this.lastOpCheck = 0L;
      } else {
         Litematica.debugLog("EntitiesDataStorage#reset() - dimension change or log-in");
         long now = System.currentTimeMillis();
         this.serverTickTime = now - (this.getCacheTimeout() + 5000L);
         this.tickCache(now);
         this.serverTickTime = now;
         this.clientWorld = this.mc.level;
         this.checkOpStatus = true;
         this.lastOpCheck = now;
      }

      this.blockEntityCache.clear();
      this.entityCache.clear();
      this.pendingBlockEntitiesQueue.clear();
      this.pendingEntitiesQueue.clear();
      this.completedChunks.clear();
      this.pendingChunks.clear();
      this.pendingChunkTimeout.clear();
      this.pendingBackupChunk_BlockEntities.clear();
      this.pendingBackupChunk_Entities.clear();
   }

   private boolean shouldUseQuery() {
      if (this.hasOpStatus) {
         return true;
      }

      if (this.checkOpStatus) {
         if (System.currentTimeMillis() - this.lastOpCheck < 900000L) {
            return true;
         }

         this.checkOpStatus = false;
      }

      return false;
   }

   public void resetOpCheck() {
      this.hasOpStatus = false;
      this.checkOpStatus = true;
      this.lastOpCheck = System.currentTimeMillis();
   }

   private long getCacheTimeout() {
      int modifier = Configs.Generic.ENTITY_DATA_SYNC_BACKUP.getBooleanValue() ? 5 : 1;
      return (long)(Mth.clamp(Configs.Generic.ENTITY_DATA_SYNC_CACHE_TIMEOUT.getFloatValue() * modifier, 1.0F, 500.0F) * 1000.0F);
   }

   private long getCacheTimeoutLong() {
      int modifier = Configs.Generic.ENTITY_DATA_SYNC_BACKUP.getBooleanValue() ? 5 : 1;
      return (long)(Mth.clamp(Configs.Generic.ENTITY_DATA_SYNC_CACHE_TIMEOUT.getFloatValue() * modifier * 30.0F, 120.0F, 300.0F * modifier) * 1000.0F);
   }

   private void tickCache(long nowTime) {
      long blockTimeout = this.getCacheTimeout();
      long entityTimeout = this.getCacheTimeout();
      boolean beEmpty = false;
      boolean entEmpty = false;
      if (this.shouldUseLongTimeout) {
         blockTimeout = this.getCacheTimeoutLong();
         entityTimeout = this.getCacheTimeoutLong();
         if (!this.hasServuxServer() && this.getIfReceivedBackupPackets()) {
            blockTimeout += 3000L;
            entityTimeout += 3000L;
         }
      }

      synchronized (this.blockEntityCache) {
         int count = 0;

         for (BlockPos pos : this.blockEntityCache.keySet()) {
            Pair<Long, Pair<BlockEntity, CompoundTag>> pair = this.blockEntityCache.get(pos);
            if (nowTime - (Long)pair.getLeft() <= blockTimeout && (Long)pair.getLeft() <= nowTime) {
               count++;
            } else {
               this.blockEntityCache.remove(pos);
            }
         }

         if (count == 0) {
            beEmpty = true;
         }
      }

      synchronized (this.entityCache) {
         int var18 = 0;

         for (Integer entityId : this.entityCache.keySet()) {
            Pair<Long, Pair<Entity, CompoundTag>> pair = this.entityCache.get(entityId);
            if (nowTime - (Long)pair.getLeft() <= entityTimeout && (Long)pair.getLeft() <= nowTime) {
               var18++;
            } else {
               this.entityCache.remove(entityId);
            }
         }

         if (var18 == 0) {
            entEmpty = true;
         }
      }

      if (beEmpty && entEmpty && this.shouldUseLongTimeout) {
         this.shouldUseLongTimeout = false;
      }
   }

   @Nullable
   public CompoundTag getFromBlockEntityCacheNbt(BlockPos pos) {
      return this.blockEntityCache.containsKey(pos) ? (CompoundTag)((Pair)this.blockEntityCache.get(pos).getRight()).getRight() : null;
   }

   @Nullable
   public BlockEntity getFromBlockEntityCache(BlockPos pos) {
      return this.blockEntityCache.containsKey(pos) ? (BlockEntity)((Pair)this.blockEntityCache.get(pos).getRight()).getLeft() : null;
   }

   @Nullable
   public CompoundTag getFromEntityCacheNbt(int entityId) {
      return this.entityCache.containsKey(entityId) ? (CompoundTag)((Pair)this.entityCache.get(entityId).getRight()).getRight() : null;
   }

   @Nullable
   public Entity getFromEntityCache(int entityId) {
      return this.entityCache.containsKey(entityId) ? (Entity)((Pair)this.entityCache.get(entityId).getRight()).getLeft() : null;
   }

   public void setIsServuxServer() {
      this.servuxServer = true;
      this.hasInValidServux = false;
   }

   public boolean hasServuxServer() {
      return this.servuxServer;
   }

   public boolean hasBackupStatus() {
      return Configs.Generic.ENTITY_DATA_SYNC_BACKUP.getBooleanValue() && this.hasOpStatus;
   }

   public void setServuxVersion(String ver) {
      if (ver != null && !ver.isEmpty()) {
         this.servuxVersion = ver;
         Litematica.debugLog("LitematicDataChannel: joining Servux version {}", ver);
      } else {
         this.servuxVersion = "unknown";
      }
   }

   public String getServuxVersion() {
      return this.servuxVersion;
   }

   public int getPendingBlockEntitiesCount() {
      return this.pendingBlockEntitiesQueue.size();
   }

   public int getPendingEntitiesCount() {
      return this.pendingEntitiesQueue.size();
   }

   public int getBlockEntityCacheCount() {
      return this.blockEntityCache.size();
   }

   public int getEntityCacheCount() {
      return this.entityCache.size();
   }

   public boolean getIfReceivedBackupPackets() {
      return Configs.Generic.ENTITY_DATA_SYNC_BACKUP.getBooleanValue() ? this.sentBackupPackets & this.receivedBackupPackets : false;
   }

   public void onGameInit() {
      ClientPlayHandler.getInstance().registerClientPlayHandler(HANDLER);
      HANDLER.registerPlayPayload(ServuxLitematicaPacket.Payload.ID, ServuxLitematicaPacket.Payload.CODEC, 6);
   }

   public void onWorldPre() {
      if (!DataManager.getInstance().hasIntegratedServer()) {
         HANDLER.registerPlayReceiver(ServuxLitematicaPacket.Payload.ID, HANDLER::receivePlayPayload);
      }
   }

   public void onWorldJoin() {
   }

   public void requestMetadata() {
      if (!DataManager.getInstance().hasIntegratedServer() && Configs.Generic.ENTITY_DATA_SYNC.getBooleanValue()) {
         CompoundTag nbt = new CompoundTag();
         nbt.putString("version", fi.dy.masa.litematica.Reference.MOD_STRING);
         HANDLER.encodeClientData(ServuxLitematicaPacket.MetadataRequest(nbt));
      }
   }

   public boolean receiveServuxMetadata(CompoundTag data) {
      if (!DataManager.getInstance().hasIntegratedServer()) {
         Litematica.debugLog("LitematicDataChannel: received METADATA from Servux");
         if (Configs.Generic.ENTITY_DATA_SYNC.getBooleanValue()) {
            if (data.getInt("version") != 1) {
               Litematica.LOGGER.warn("LitematicDataChannel: Mis-matched protocol version!");
            }

            this.setServuxVersion(data.getString("servux"));
            this.setIsServuxServer();
            return true;
         }
      }

      return false;
   }

   public void onPacketFailure() {
      this.servuxServer = false;
      this.hasInValidServux = true;
   }

   @Nullable
   public Pair<BlockEntity, CompoundTag> requestBlockEntity(Level world, BlockPos pos) {
      if (world instanceof WorldSchematic) {
         return this.refreshBlockEntityFromWorld(world, pos);
      }

      if (this.blockEntityCache.containsKey(pos)) {
         if (!DataManager.getInstance().hasIntegratedServer()
            && (Configs.Generic.ENTITY_DATA_SYNC.getBooleanValue() || Configs.Generic.ENTITY_DATA_SYNC_BACKUP.getBooleanValue())
            && System.currentTimeMillis() - (Long)this.blockEntityCache.get(pos).getLeft() > this.getCacheTimeout() / 4L) {
            this.pendingBlockEntitiesQueue.add(pos);
         }

         return world instanceof ServerLevel ? this.refreshBlockEntityFromWorld(world, pos) : (Pair)this.blockEntityCache.get(pos).getRight();
      } else {
         if (!(world.getBlockState(pos).getBlock() instanceof EntityBlock)) {
            return null;
         }

         if (!DataManager.getInstance().hasIntegratedServer()
            && (Configs.Generic.ENTITY_DATA_SYNC.getBooleanValue() || Configs.Generic.ENTITY_DATA_SYNC_BACKUP.getBooleanValue())) {
            this.pendingBlockEntitiesQueue.add(pos);
         }

         return this.refreshBlockEntityFromWorld(this.getClientWorld(), pos);
      }
   }

   @Nullable
   private Pair<BlockEntity, CompoundTag> refreshBlockEntityFromWorld(Level world, BlockPos pos) {
      if (world != null && world.getBlockState(pos).hasBlockEntity()) {
         BlockEntity be = world.getChunkAt(pos).getBlockEntity(pos);
         if (be != null) {
            CompoundTag nbt = be.saveWithFullMetadata(world.registryAccess());
            Pair<BlockEntity, CompoundTag> pair = Pair.of(be, nbt);
            if (!(world instanceof WorldSchematic)) {
               synchronized (this.blockEntityCache) {
                  this.blockEntityCache.put(pos, Pair.of(System.currentTimeMillis(), pair));
               }
            }

            return pair;
         }
      }

      return null;
   }

   @Nullable
   public Pair<Entity, CompoundTag> requestEntity(Level world, int entityId) {
      if (world instanceof WorldSchematic) {
         return this.refreshEntityFromWorld(world, entityId);
      }

      if (this.entityCache.containsKey(entityId)) {
         if (!DataManager.getInstance().hasIntegratedServer()
            && (Configs.Generic.ENTITY_DATA_SYNC.getBooleanValue() || Configs.Generic.ENTITY_DATA_SYNC_BACKUP.getBooleanValue())
            && System.currentTimeMillis() - (Long)this.entityCache.get(entityId).getLeft() > this.getCacheTimeout() / 4L) {
            this.pendingEntitiesQueue.add(entityId);
         }

         return world instanceof ServerLevel ? this.refreshEntityFromWorld(world, entityId) : (Pair)this.entityCache.get(entityId).getRight();
      } else {
         if (!DataManager.getInstance().hasIntegratedServer()
            && (Configs.Generic.ENTITY_DATA_SYNC.getBooleanValue() || Configs.Generic.ENTITY_DATA_SYNC_BACKUP.getBooleanValue())) {
            this.pendingEntitiesQueue.add(entityId);
         }

         return this.refreshEntityFromWorld(this.getClientWorld(), entityId);
      }
   }

   @Nullable
   private Pair<Entity, CompoundTag> refreshEntityFromWorld(Level world, int entityId) {
      if (world != null) {
         Entity entity = world.getEntity(entityId);
         CompoundTag nbt = new CompoundTag();
         if (entity != null && entity.saveAsPassenger(nbt)) {
            Pair<Entity, CompoundTag> pair = Pair.of(entity, nbt.copy());
            if (!(world instanceof WorldSchematic)) {
               synchronized (this.entityCache) {
                  this.entityCache.put(entityId, Pair.of(System.currentTimeMillis(), pair));
               }
            }

            return pair;
         }
      }

      return null;
   }

   @Nullable
   public Container getBlockInventory(Level world, BlockPos pos, boolean useNbt) {
      if (world instanceof WorldSchematic) {
         return InventoryUtils.getInventory(world, pos);
      }

      if (this.blockEntityCache.containsKey(pos)) {
         Container inv = null;
         if (useNbt) {
            inv = InventoryUtils.getNbtInventory((CompoundTag)((Pair)this.blockEntityCache.get(pos).getRight()).getRight(), -1, world.registryAccess());
         } else {
            BlockEntity be = (BlockEntity)((Pair)this.blockEntityCache.get(pos).getRight()).getLeft();
            BlockState state = world.getBlockState(pos);
            if (state.is(BlockTags.AIR) || !state.hasBlockEntity()) {
               synchronized (this.blockEntityCache) {
                  this.blockEntityCache.remove(pos);
                  return null;
               }
            }

            if (be instanceof Container inv1) {
               if (be instanceof ChestBlockEntity && state.hasProperty(ChestBlock.TYPE)) {
                  ChestType type = (ChestType)state.getValue(ChestBlock.TYPE);
                  if (type != ChestType.SINGLE) {
                     BlockPos posAdj = pos.relative(ChestBlock.getConnectedDirection(state));
                     if (!world.hasChunkAt(posAdj)) {
                        return null;
                     }

                     BlockState stateAdj = world.getBlockState(posAdj);
                     BlockEntity dataAdj = this.getFromBlockEntityCache(posAdj);
                     if (dataAdj == null) {
                        this.requestBlockEntity(world, posAdj);
                     }

                     if (stateAdj.getBlock() == state.getBlock()
                        && dataAdj instanceof ChestBlockEntity inv2
                        && stateAdj.getValue(ChestBlock.TYPE) != ChestType.SINGLE
                        && stateAdj.getValue(ChestBlock.FACING) == state.getValue(ChestBlock.FACING)) {
                        Container invRight = (Container)(type == ChestType.RIGHT ? inv1 : inv2);
                        Container invLeft = (Container)(type == ChestType.RIGHT ? inv2 : inv1);
                        inv = new CompoundContainer(invRight, invLeft);
                     }
                  } else {
                     inv = inv1;
                  }
               } else {
                  inv = inv1;
               }
            }
         }

         if (inv != null) {
            return inv;
         }
      }

      if (Configs.Generic.ENTITY_DATA_SYNC.getBooleanValue() || Configs.Generic.ENTITY_DATA_SYNC_BACKUP.getBooleanValue()) {
         this.requestBlockEntity(world, pos);
      }

      return null;
   }

   @Nullable
   public Container getEntityInventory(Level world, int entityId, boolean useNbt) {
      if (world instanceof WorldSchematic) {
         return null;
      }

      if (this.entityCache.containsKey(entityId) && this.getWorld() != null) {
         Container inv = null;
         if (useNbt) {
            inv = InventoryUtils.getNbtInventory(
               (CompoundTag)((Pair)this.entityCache.get(entityId).getRight()).getRight(), -1, this.getWorld().registryAccess()
            );
         } else {
            Entity entity = (Entity)((Pair)this.entityCache.get(entityId).getRight()).getLeft();
            if (entity instanceof Container) {
               inv = (Container)entity;
            } else if (entity instanceof Player player) {
               inv = new SimpleContainer((ItemStack[])player.getInventory().items.toArray(new ItemStack[36]));
            } else if (entity instanceof Villager) {
               inv = ((Villager)entity).getInventory();
            } else if (entity instanceof AbstractHorse) {
               inv = ((IMixinAbstractHorseEntity)entity).malilib_getHorseInventory();
            } else if (entity instanceof Piglin) {
               inv = ((IMixinPiglinEntity)entity).malilib_getInventory();
            }
         }

         if (inv != null) {
            return inv;
         }
      }

      if (Configs.Generic.ENTITY_DATA_SYNC.getBooleanValue() || Configs.Generic.ENTITY_DATA_SYNC_BACKUP.getBooleanValue()) {
         this.requestEntity(world, entityId);
      }

      return null;
   }

   private void requestQueryBlockEntity(BlockPos pos) {
      if (Configs.Generic.ENTITY_DATA_SYNC_BACKUP.getBooleanValue()) {
         ClientPacketListener handler = this.getVanillaHandler();
         if (handler != null) {
            this.sentBackupPackets = true;
            handler.getDebugQueryHandler().queryBlockEntityTag(pos, nbtCompound -> this.handleBlockEntityData(pos, nbtCompound, null));
            this.transactionToBlockPosOrEntityId.put(((IMixinDataQueryHandler)handler.getDebugQueryHandler()).malilib_currentTransactionId(), Either.left(pos));
         }
      }
   }

   private void requestQueryEntityData(int entityId) {
      if (Configs.Generic.ENTITY_DATA_SYNC_BACKUP.getBooleanValue()) {
         ClientPacketListener handler = this.getVanillaHandler();
         if (handler != null) {
            this.sentBackupPackets = true;
            handler.getDebugQueryHandler().queryEntityTag(entityId, nbtCompound -> this.handleEntityData(entityId, nbtCompound));
            this.transactionToBlockPosOrEntityId
               .put(((IMixinDataQueryHandler)handler.getDebugQueryHandler()).malilib_currentTransactionId(), Either.right(entityId));
         }
      }
   }

   private void requestServuxBlockEntityData(BlockPos pos) {
      if (Configs.Generic.ENTITY_DATA_SYNC.getBooleanValue()) {
         HANDLER.encodeClientData(ServuxLitematicaPacket.BlockEntityRequest(pos));
      }
   }

   private void requestServuxEntityData(int entityId) {
      if (Configs.Generic.ENTITY_DATA_SYNC.getBooleanValue()) {
         HANDLER.encodeClientData(ServuxLitematicaPacket.EntityRequest(entityId));
      }
   }

   public void requestServuxBulkEntityData(ChunkPos chunkPos, int minY, int maxY) {
      if (this.hasServuxServer()) {
         CompoundTag req = new CompoundTag();
         this.completedChunks.remove(chunkPos);
         this.pendingChunks.add(chunkPos);
         this.pendingChunkTimeout.put(chunkPos, Util.getMillis());
         minY = Mth.clamp(minY, -60, 319);
         maxY = Mth.clamp(maxY, -60, 319);
         req.putString("Task", "BulkEntityRequest");
         req.putInt("minY", minY);
         req.putInt("maxY", maxY);
         Litematica.debugLog(
            "EntitiesDataStorage#requestServuxBulkEntityData(): for chunkPos [{}] to Servux (minY [{}], maxY [{}])", chunkPos.toString(), minY, maxY
         );
         HANDLER.encodeClientData(ServuxLitematicaPacket.BulkNbtRequest(chunkPos, req));
      }
   }

   public void requestBackupBulkEntityData(ChunkPos chunkPos, int minY, int maxY) {
      if (this.getIfReceivedBackupPackets() && !this.hasServuxServer()) {
         this.completedChunks.remove(chunkPos);
         minY = Mth.clamp(minY, -60, 319);
         maxY = Mth.clamp(maxY, -60, 319);
         ClientLevel world = this.getClientWorld();
         ChunkAccess chunk = world != null ? world.getChunk(chunkPos.x, chunkPos.z, ChunkStatus.FULL, false) : null;
         if (chunk != null) {
            BlockPos pos1 = new BlockPos(chunkPos.getMinBlockX(), minY, chunkPos.getMinBlockZ());
            BlockPos pos2 = new BlockPos(chunkPos.getMaxBlockX(), maxY, chunkPos.getMaxBlockZ());
            AABB bb = PositionUtils.createEnclosingAABB(pos1, pos2);
            Set<BlockPos> teSet = chunk.getBlockEntitiesPos();
            List<Entity> entList = world.getEntities(null, bb, EntityUtils.NOT_PLAYER);
            Litematica.debugLog(
               "EntitiesDataStorage#requestBackupBulkEntityData(): for chunkPos {} (minY [{}], maxY [{}]) // Request --> TE: [{}], E: [{}]",
               chunkPos.toString(),
               minY,
               maxY,
               teSet.size(),
               entList.size()
            );

            for (BlockPos tePos : teSet) {
               if (tePos.getX() >= chunkPos.getMinBlockX()
                  && tePos.getX() <= chunkPos.getMaxBlockX()
                  && tePos.getZ() >= chunkPos.getMinBlockZ()
                  && tePos.getZ() <= chunkPos.getMaxBlockZ()
                  && tePos.getY() >= minY
                  && tePos.getY() <= maxY) {
                  this.requestBlockEntity(world, tePos);
               }
            }

            if (teSet.size() > 0) {
               this.pendingBackupChunk_BlockEntities.put(chunkPos, teSet);
            }

            Set<Integer> entSet = new LinkedHashSet<>();

            for (Entity entity : entList) {
               this.requestEntity(world, entity.getId());
               entSet.add(entity.getId());
            }

            if (entSet.size() > 0) {
               this.pendingBackupChunk_Entities.put(chunkPos, entSet);
            }

            if (teSet.size() <= 0 && entSet.size() <= 0) {
               this.completedChunks.add(chunkPos);
            } else {
               this.pendingChunks.add(chunkPos);
               this.pendingChunkTimeout.put(chunkPos, Util.getMillis());
            }
         }
      }
   }

   private boolean markBackupBlockEntityComplete(ChunkPos chunkPos, BlockPos pos) {
      if (this.getIfReceivedBackupPackets() && !this.hasServuxServer()) {
         if (this.pendingChunks.contains(chunkPos) && this.pendingBackupChunk_BlockEntities.containsKey(chunkPos)) {
            Set<BlockPos> teSet = this.pendingBackupChunk_BlockEntities.get(chunkPos);
            if (teSet.contains(pos)) {
               teSet.remove(pos);
               if (teSet.isEmpty()) {
                  Litematica.debugLog("EntitiesDataStorage#markBackupBlockEntityComplete(): ChunkPos {} - Block Entity List Complete!", chunkPos.toString());
                  this.pendingBackupChunk_BlockEntities.remove(chunkPos);
                  this.pendingChunks.remove(chunkPos);
                  this.pendingChunkTimeout.remove(chunkPos);
                  this.completedChunks.add(chunkPos);
                  return true;
               }

               this.pendingBackupChunk_BlockEntities.replace(chunkPos, teSet);
            }
         }

         return false;
      } else {
         return true;
      }
   }

   private boolean markBackupEntityComplete(ChunkPos chunkPos, int entityId) {
      if (this.getIfReceivedBackupPackets() && !this.hasServuxServer()) {
         if (this.pendingChunks.contains(chunkPos) && this.pendingBackupChunk_Entities.containsKey(chunkPos)) {
            Set<Integer> entSet = this.pendingBackupChunk_Entities.get(chunkPos);
            if (entSet.contains(entityId)) {
               entSet.remove(entityId);
               if (entSet.isEmpty()) {
                  Litematica.debugLog("EntitiesDataStorage#markBackupEntityComplete(): ChunkPos {} - EntitiyList Complete!", chunkPos.toString());
                  this.pendingBackupChunk_Entities.remove(chunkPos);
                  this.pendingChunks.remove(chunkPos);
                  this.pendingChunkTimeout.remove(chunkPos);
                  this.completedChunks.add(chunkPos);
                  return true;
               }

               this.pendingBackupChunk_Entities.replace(chunkPos, entSet);
            }
         }

         return false;
      } else {
         return true;
      }
   }

   @Nullable
   public BlockEntity handleBlockEntityData(BlockPos pos, CompoundTag nbt, @Nullable ResourceLocation type) {
      this.pendingBlockEntitiesQueue.remove(pos);
      if (nbt != null && this.getClientWorld() != null) {
         BlockEntity blockEntity = this.getClientWorld().getBlockEntity(pos);
         if (blockEntity == null || type != null && !type.equals(BlockEntityType.getKey(blockEntity.getType()))) {
            Optional<Reference<BlockEntityType<?>>> opt = BuiltInRegistries.BLOCK_ENTITY_TYPE.getHolder(type);
            if (opt.isPresent()) {
               BlockEntityType<?> beType = (BlockEntityType<?>)opt.get().value();
               if (beType.isValid(this.getClientWorld().getBlockState(pos))) {
                  BlockEntity blockEntity2 = beType.create(pos, this.getClientWorld().getBlockState(pos));
                  if (blockEntity2 != null) {
                     if (!nbt.contains("id", 8)) {
                        ResourceLocation id = BlockEntityType.getKey(beType);
                        if (id != null) {
                           nbt.putString("id", id.toString());
                        }
                     }

                     synchronized (this.blockEntityCache) {
                        this.blockEntityCache.put(pos, Pair.of(System.currentTimeMillis(), Pair.of(blockEntity2, nbt)));
                     }

                     if (Configs.Generic.ENTITY_DATA_LOAD_NBT.getBooleanValue()) {
                        blockEntity2.loadWithComponents(nbt, this.getClientWorld().registryAccess());
                        this.getClientWorld().setBlockEntity(blockEntity2);
                     }

                     ChunkPos chunkPos = new ChunkPos(pos);
                     if (this.hasPendingChunk(chunkPos) && !this.hasServuxServer()) {
                        this.markBackupBlockEntityComplete(chunkPos, pos);
                     }

                     return blockEntity2;
                  }
               }
            }

            return null;
         } else {
            if (!nbt.contains("id", 8)) {
               ResourceLocation id = BlockEntityType.getKey(blockEntity.getType());
               if (id != null) {
                  nbt.putString("id", id.toString());
               }
            }

            synchronized (this.blockEntityCache) {
               this.blockEntityCache.put(pos, Pair.of(System.currentTimeMillis(), Pair.of(blockEntity, nbt)));
            }

            blockEntity.loadWithComponents(nbt, this.getClientWorld().registryAccess());
            ChunkPos chunkPos = new ChunkPos(pos);
            if (this.hasPendingChunk(chunkPos) && !this.hasServuxServer()) {
               this.markBackupBlockEntityComplete(chunkPos, pos);
            }

            return blockEntity;
         }
      } else {
         return null;
      }
   }

   @Nullable
   public Entity handleEntityData(int entityId, CompoundTag nbt) {
      this.pendingEntitiesQueue.remove(entityId);
      if (nbt != null && this.getClientWorld() != null) {
         Entity entity = this.getClientWorld().getEntity(entityId);
         if (entity != null) {
            if (!nbt.contains("id", 8)) {
               ResourceLocation id = EntityType.getKey(entity.getType());
               if (id != null) {
                  nbt.putString("id", id.toString());
               }
            }

            synchronized (this.entityCache) {
               this.entityCache.put(entityId, Pair.of(System.currentTimeMillis(), Pair.of(entity, nbt)));
            }

            if (Configs.Generic.ENTITY_DATA_LOAD_NBT.getBooleanValue()) {
               EntityUtils.loadNbtIntoEntity(entity, nbt);
            }

            if (this.hasPendingChunk(entity.chunkPosition()) && !this.hasServuxServer()) {
               this.markBackupEntityComplete(entity.chunkPosition(), entityId);
            }
         }

         return entity;
      } else {
         return null;
      }
   }

   public void handleBulkEntityData(int transactionId, @Nullable CompoundTag nbt) {
      if (nbt != null) {
         if (nbt.contains("Task") && nbt.getString("Task").equals("BulkEntityReply") || !nbt.contains("Task")) {
            ListTag tileList = nbt.contains("TileEntities") ? nbt.getList("TileEntities", 10) : new ListTag();
            ListTag entityList = nbt.contains("Entities") ? nbt.getList("Entities", 10) : new ListTag();
            ChunkPos chunkPos = new ChunkPos(nbt.getInt("chunkX"), nbt.getInt("chunkZ"));
            this.shouldUseLongTimeout = true;

            for (int i = 0; i < tileList.size(); i++) {
               CompoundTag te = tileList.getCompound(i);
               BlockPos pos = NbtUtils.readBlockPos(te);
               ResourceLocation type = ResourceLocation.parse(te.getString("id"));
               this.handleBlockEntityData(pos, te, type);
            }

            for (int i = 0; i < entityList.size(); i++) {
               CompoundTag ent = entityList.getCompound(i);
               Vec3 pos = NbtUtils.readEntityPositionFromTag(ent);
               int entityId = ent.getInt("entityId");
               this.handleEntityData(entityId, ent);
            }

            this.pendingChunks.remove(chunkPos);
            this.pendingChunkTimeout.remove(chunkPos);
            this.completedChunks.add(chunkPos);
            Litematica.debugLog(
               "EntitiesDataStorage#handleBulkEntityData(): [ChunkPos {}] received TE: [{}], and E: [{}] entiries from Servux",
               chunkPos.toString(),
               tileList.size(),
               entityList.size()
            );
         }
      }
   }

   public void handleVanillaQueryNbt(int transactionId, CompoundTag nbt) {
      if (this.checkOpStatus) {
         this.hasOpStatus = true;
         this.checkOpStatus = false;
         this.lastOpCheck = System.currentTimeMillis();
      }

      Either<BlockPos, Integer> either = this.transactionToBlockPosOrEntityId.remove(transactionId);
      if (either != null) {
         this.receivedBackupPackets = true;
         either.ifLeft(pos -> this.handleBlockEntityData(pos, nbt, null)).ifRight(entityId -> this.handleEntityData(entityId, nbt));
      }
   }

   public boolean hasPendingChunk(ChunkPos pos) {
      return !this.hasServuxServer() && !this.getIfReceivedBackupPackets() ? false : this.pendingChunks.contains(pos);
   }

   private void checkForPendingChunkTimeout(ChunkPos pos) {
      if (this.hasServuxServer() && this.hasPendingChunk(pos) || this.getIfReceivedBackupPackets() && this.hasPendingChunk(pos)) {
         long now = Util.getMillis();
         if (!fi.dy.masa.litematica.util.WorldUtils.isClientChunkLoaded(this.mc.level, pos.x, pos.z)) {
            this.pendingChunkTimeout.replace(pos, now);
            return;
         }

         long duration = now - this.pendingChunkTimeout.get(pos);
         if (duration > this.getChunkTimeoutMs()) {
            Litematica.debugLog(
               "EntitiesDataStorage#checkForPendingChunkTimeout(): [ChunkPos {}] has timed out waiting for data, marking complete without Receiving Entity Data.",
               pos.toString()
            );
            this.pendingChunkTimeout.remove(pos);
            this.pendingChunks.remove(pos);
            this.completedChunks.add(pos);
         }
      }
   }

   private long getChunkTimeoutMs() {
      if (this.hasServuxServer()) {
         return 5000L;
      } else {
         return this.getIfReceivedBackupPackets() ? 5000L + 3000L : 1000L;
      }
   }

   public boolean hasCompletedChunk(ChunkPos pos) {
      if (!this.hasServuxServer() && !this.getIfReceivedBackupPackets()) {
         return true;
      }

      this.checkForPendingChunkTimeout(pos);
      return this.completedChunks.contains(pos);
   }

   public void markCompletedChunkDirty(ChunkPos pos) {
      if (this.hasServuxServer() || this.getIfReceivedBackupPackets()) {
         this.completedChunks.remove(pos);
      }
   }

   public JsonObject toJson() {
      return new JsonObject();
   }

   public void fromJson(JsonObject obj) {
   }
}

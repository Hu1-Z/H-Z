package com.moulberry.axiom.mixin.world_properties;

import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.AxiomServer;
import com.moulberry.axiom.annotations.ServerAnnotations;
import com.moulberry.axiom.exceptions.FaultyImplementationError;
import com.moulberry.axiom.hooks.MinecraftServerExt;
import com.moulberry.axiom.hooks.ServerLevelExt;
import com.moulberry.axiom.hooks.ThreadedLevelLightEngineExt;
import com.moulberry.axiom.marker.MarkerData;
import com.moulberry.axiom.packets.AxiomClientboundMarkerData;
import com.moulberry.axiom.packets.AxiomClientboundPacket;
import com.moulberry.axiom.utils.StarlightHelper;
import com.moulberry.axiom.world_properties.server.ServerWorldPropertiesRegistry;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.minecraft.class_124;
import net.minecraft.class_1297;
import net.minecraft.class_1923;
import net.minecraft.class_1937;
import net.minecraft.class_2561;
import net.minecraft.class_2672;
import net.minecraft.class_2676;
import net.minecraft.class_2806;
import net.minecraft.class_2818;
import net.minecraft.class_2874;
import net.minecraft.class_3215;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3227;
import net.minecraft.class_3230;
import net.minecraft.class_3695;
import net.minecraft.class_3898;
import net.minecraft.class_5269;
import net.minecraft.class_5321;
import net.minecraft.class_5455;
import net.minecraft.class_5577;
import net.minecraft.class_6335;
import net.minecraft.class_6880;
import net.minecraft.class_8563;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_3218.class)
public abstract class MixinServerLevel extends class_1937 implements ServerLevelExt {
   @Shadow
   @Final
   private List<class_3222> field_18261;
   @Shadow
   @Final
   private MinecraftServer field_13959;
   @Unique
   private ServerWorldPropertiesRegistry worldPropertiesRegistry;
   @Unique
   private Set<class_3222> listeningForLevelChanges = new HashSet<>();
   @Unique
   private final Map<UUID, MarkerData> previousMarkerData = new HashMap<>();
   @Unique
   private final LongSet pendingChunksToSend = new LongOpenHashSet();
   @Unique
   private final Long2ObjectMap<short[][]> pendingLightSectionUpdates = new Long2ObjectOpenHashMap();
   @Unique
   private final LongSet pendingLightChunks = new LongOpenHashSet();
   @Unique
   private final List<CompletableFuture<?>> waitForPendingLightTasks = new ArrayList<>();
   @Unique
   private final LongSet starlightRelightChunks = new LongOpenHashSet();
   private static boolean promptedForStarlightInstall = false;
   @Unique
   private int totalLightUpdates = 0;
   @Unique
   private int completedLightUpdates = 0;
   @Unique
   private int ticksSinceLightUpdate = 0;
   private static final class_3230<class_1923> RELIGHT = class_3230.method_20628("axiom_relight", Comparator.comparingLong(class_1923::method_8324), 300);

   protected MixinServerLevel(
      class_5269 writableLevelData,
      class_5321<class_1937> resourceKey,
      class_5455 registryAccess,
      class_6880<class_2874> holder,
      Supplier<class_3695> supplier,
      boolean bl,
      boolean bl2,
      long l,
      int i
   ) {
      super(writableLevelData, resourceKey, registryAccess, holder, supplier, bl, bl2, l, i);
   }

   @Shadow
   public abstract class_3215 method_14178();

   @Shadow
   public abstract List<class_3222> method_18456();

   @Shadow
   protected abstract class_5577<class_1297> method_31592();

   @Inject(method = "<init>", at = @At("RETURN"))
   public void afterInit(CallbackInfo ci) {
      this.worldPropertiesRegistry = new ServerWorldPropertiesRegistry((class_3218)this);
   }

   @Override
   public ServerWorldPropertiesRegistry axiom$getWorldProperties() {
      return this.worldPropertiesRegistry;
   }

   @Override
   public void axiom$sendToAxiomPlayers(AxiomClientboundPacket packet) {
      for (class_3222 player : this.listeningForLevelChanges) {
         packet.send(player);
      }
   }

   @Unique
   private void updateListeningPlayers() {
      if (this.field_18261.isEmpty()) {
         this.listeningForLevelChanges.clear();
      } else {
         Set<class_3222> oldListening = this.listeningForLevelChanges;
         this.listeningForLevelChanges = new HashSet<>();
         AxiomServer axiomServer = ((MinecraftServerExt)this.field_13959).axiom$getAxiomServer();

         for (class_3222 player : this.field_18261) {
            if (axiomServer.activeAxiomPlayers.contains(player.method_5667())) {
               this.listeningForLevelChanges.add(player);
               if (!oldListening.contains(player)) {
                  this.worldPropertiesRegistry.registerFor(player);
                  if (!this.previousMarkerData.isEmpty()) {
                     List<MarkerData> markerData = new ArrayList<>(this.previousMarkerData.values());
                     new AxiomClientboundMarkerData(markerData, Set.of()).send(player);
                  }

                  ServerAnnotations.sendAll((class_3218)this, player);
               }
            }
         }
      }
   }

   @Override
   public void axiom$processTasks() {
      this.updateListeningPlayers();
      this.updateMarkerEntities();
      this.updateLighting();
   }

   @Unique
   private void updateMarkerEntities() {
      if (!this.listeningForLevelChanges.isEmpty()) {
         List<MarkerData> changedData = new ArrayList<>();
         Set<UUID> allMarkers = new HashSet<>();

         for (class_1297 entity : this.method_31592().method_31803()) {
            if (entity instanceof class_6335 marker) {
               MarkerData currentData = MarkerData.createFrom(marker);
               MarkerData previousData = this.previousMarkerData.get(marker.method_5667());
               if (!Objects.equals(currentData, previousData)) {
                  this.previousMarkerData.put(marker.method_5667(), currentData);
                  changedData.add(currentData);
               }

               allMarkers.add(marker.method_5667());
            }
         }

         Set<UUID> oldUuids = new HashSet<>(this.previousMarkerData.keySet());
         oldUuids.removeAll(allMarkers);
         this.previousMarkerData.keySet().removeAll(oldUuids);
         if (!changedData.isEmpty() || !oldUuids.isEmpty()) {
            AxiomClientboundMarkerData dataPacket = new AxiomClientboundMarkerData(changedData, oldUuids);
            this.axiom$sendToAxiomPlayers(dataPacket);
         }
      }
   }

   @Override
   public void axiom$markChunkDirty(int cx, int cz) {
      this.pendingChunksToSend.add(class_1923.method_8331(cx, cz));
   }

   @Override
   public short[] axiom$getPendingLightUpdates(int cx, int cy, int cz) {
      short[][] allUpdates = (short[][])this.pendingLightSectionUpdates.computeIfAbsent(class_1923.method_8331(cx, cz), k -> new short[this.method_32890()][]);
      short[] section = allUpdates[cy - this.method_32891()];
      if (section == null) {
         section = new short[256];
         allUpdates[cy - this.method_32891()] = section;
         this.totalLightUpdates++;
      }

      return section;
   }

   @Override
   public void axiom$relightChunkStarlight(int cx, int cz) {
      this.starlightRelightChunks.add(class_1923.method_8331(cx, cz));
   }

   @Unique
   private void updateLighting() {
      class_3898 chunkMap = this.method_14178().field_17254;
      LongIterator longIterator = this.pendingChunksToSend.longIterator();

      while (longIterator.hasNext()) {
         class_1923 chunkPos = new class_1923(longIterator.nextLong());
         List<class_3222> players = chunkMap.method_17210(chunkPos, false);
         if (!players.isEmpty()) {
            class_2818 chunk = this.method_8497(chunkPos.field_9181, chunkPos.field_9180);
            class_2672 packet = new class_2672(chunk, this.method_22336(), null, null);

            for (class_3222 player : players) {
               player.field_13987.method_14364(packet);
            }
         }
      }

      this.pendingChunksToSend.clear();
      this.waitForPendingLightTasks.removeIf(CompletableFuture::isDone);
      if (!this.waitForPendingLightTasks.isEmpty()) {
         this.ticksSinceLightUpdate++;
      } else if (this.pendingLightSectionUpdates.isEmpty() && this.starlightRelightChunks.isEmpty()) {
         this.completedLightUpdates = 0;
         this.totalLightUpdates = 0;
         this.ticksSinceLightUpdate = 0;
         if (!this.pendingLightChunks.isEmpty()) {
            LongSet sentLitChunks = new LongOpenHashSet();
            longIterator = this.pendingLightChunks.longIterator();

            while (longIterator.hasNext()) {
               class_1923 centerChunkPos = new class_1923(longIterator.nextLong());
               this.method_14178()
                  .field_17254
                  .method_17263()
                  .method_20444(RELIGHT, centerChunkPos, class_8563.method_51829(class_2806.field_12805) - 1, centerChunkPos);

               for (int x = -1; x <= 1; x++) {
                  for (int z = -1; z <= 1; z++) {
                     class_1923 chunkPos = new class_1923(centerChunkPos.field_9181 + x, centerChunkPos.field_9180 + z);
                     if (sentLitChunks.add(chunkPos.method_8324())) {
                        List<class_3222> players = chunkMap.method_17210(chunkPos, false);
                        if (!players.isEmpty()) {
                           class_2676 packet = new class_2676(chunkPos, this.method_22336(), null, null);

                           for (class_3222 player : players) {
                              player.field_13987.method_14364(packet);
                           }
                        }
                     }
                  }
               }
            }

            this.pendingLightChunks.clear();
         }
      } else {
         this.ticksSinceLightUpdate++;
         class_3227 lightEngine = this.method_14178().method_17293();
         boolean hasStarlight = Axiom.hasStarlight();
         if (hasStarlight) {
            if (!this.pendingLightSectionUpdates.isEmpty()) {
               throw new FaultyImplementationError();
            }

            Set<class_1923> chunksToRelight = new HashSet<>();
            LongIterator iterator = this.starlightRelightChunks.iterator();

            while (iterator.hasNext()) {
               long pos = iterator.nextLong();
               class_1923 chunkPos = new class_1923(pos);
               chunksToRelight.add(chunkPos);
               if (this.pendingLightChunks.add(pos)) {
                  this.method_14178().field_17254.method_17263().method_17290(RELIGHT, chunkPos, class_8563.method_51829(class_2806.field_12805) - 1, chunkPos);
               }
            }

            this.starlightRelightChunks.clear();
            CompletableFuture<Void> future = new CompletableFuture<>();
            this.waitForPendingLightTasks.add(future);
            StarlightHelper.relightChunks(lightEngine, chunksToRelight, chunkPos -> {}, num -> future.complete(null));
         } else {
            if (!this.starlightRelightChunks.isEmpty()) {
               throw new FaultyImplementationError();
            }

            int doTaskCount = Math.max((this.totalLightUpdates - this.completedLightUpdates) / 100, 8);
            ObjectIterator<Entry<short[][]>> iterator = this.pendingLightSectionUpdates.long2ObjectEntrySet().iterator();

            while (iterator.hasNext()) {
               Entry<short[][]> entry = (Entry<short[][]>)iterator.next();
               long pos = entry.getLongKey();
               short[][] all = (short[][])entry.getValue();
               int cx = class_1923.method_8325(pos);
               int cz = class_1923.method_8332(pos);
               boolean allEmpty = true;
               boolean finished = false;

               for (int i = all.length - 1; i >= 0; i--) {
                  if (i == 0) {
                     finished = true;
                  }

                  short[] array = all[i];
                  if (array != null) {
                     all[i] = null;
                     boolean empty = true;

                     for (short v : array) {
                        if (v != 0) {
                           empty = false;
                           allEmpty = false;
                           break;
                        }
                     }

                     this.completedLightUpdates++;
                     if (!empty) {
                        ((ThreadedLevelLightEngineExt)lightEngine).axiom$checkSectionBlocks(cx, i + this.method_32891(), cz, array);
                        if (--doTaskCount <= 0) {
                           break;
                        }
                     }
                  }
               }

               if (!allEmpty) {
                  if (this.pendingLightChunks.add(class_1923.method_8331(cx, cz))) {
                     class_1923 chunkPos = new class_1923(cx, cz);
                     this.method_14178()
                        .field_17254
                        .method_17263()
                        .method_17290(RELIGHT, chunkPos, class_8563.method_51829(class_2806.field_12805) - 1, chunkPos);
                  }

                  CompletableFuture<?> future = ((ThreadedLevelLightEngineExt)lightEngine).axiom$waitForPendingTasks(cx, cz);
                  this.waitForPendingLightTasks.add(future);
               }

               if (finished) {
                  iterator.remove();
               }

               if (doTaskCount == 0) {
                  break;
               }
            }
         }

         lightEngine.method_17303();
         if (this.totalLightUpdates > 64 && this.ticksSinceLightUpdate > 20) {
            int percentage = 100 * this.completedLightUpdates / this.totalLightUpdates;
            String text = "Lighting: " + this.completedLightUpdates + "/" + this.totalLightUpdates + " (" + percentage + "%)";
            class_2561 component = class_2561.method_43470(text).method_27692(class_124.field_1054);

            for (class_3222 player : this.field_18261) {
               if (player.method_7325()) {
                  player.method_7353(component, true);
               }
            }
         }
      }
   }
}

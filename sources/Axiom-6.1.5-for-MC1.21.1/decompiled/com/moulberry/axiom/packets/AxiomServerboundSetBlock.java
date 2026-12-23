package com.moulberry.axiom.packets;

import com.moulberry.axiom.VersionUtils;
import com.moulberry.axiom.restrictions.AxiomPermission;
import com.moulberry.axiom.utils.NetworkHelper;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents.Before;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1747;
import net.minecraft.class_1750;
import net.minecraft.class_1799;
import net.minecraft.class_2244;
import net.minecraft.class_2248;
import net.minecraft.class_2320;
import net.minecraft.class_2323;
import net.minecraft.class_2338;
import net.minecraft.class_2343;
import net.minecraft.class_2350;
import net.minecraft.class_2382;
import net.minecraft.class_2540;
import net.minecraft.class_2586;
import net.minecraft.class_2680;
import net.minecraft.class_2818;
import net.minecraft.class_2826;
import net.minecraft.class_2902;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3965;
import net.minecraft.class_4076;
import net.minecraft.class_4158;
import net.minecraft.class_6880;
import net.minecraft.class_7477;
import net.minecraft.class_8528;
import net.minecraft.class_2338.class_2339;
import net.minecraft.class_2818.class_2819;
import net.minecraft.class_2902.class_2903;
import net.minecraft.server.MinecraftServer;

public class AxiomServerboundSetBlock implements AxiomServerboundPacket {
   private static final class_2960 IDENTIFIER = class_2960.method_60654("axiom:set_block");
   private final Map<class_2338, class_2680> blocks;
   private final boolean updateNeighbors;
   private final Set<class_2338> preventUpdatesAt;
   private final int reason;
   private final boolean breaking;
   private final class_3965 blockHit;
   private final class_1268 hand;
   private final int sequenceId;
   public static final int REASON_REPLACEMODE = 1;
   public static final int REASON_TINKER = 2;
   public static final int REASON_FORCEPLACE = 4;
   public static final int REASON_NOUPDATES = 8;
   public static final int REASON_CUSTOMSHAPEUPDATE = 16;
   public static final int REASON_CUSTOMPLACEMENT = 32;
   public static final int REASON_INFINITEREACH = 64;
   public static final int REASON_ANGEL = 128;
   public static final int REASON_SYMMETRY = 256;
   public static final int REASON_LIQUIDPLACE = 512;
   public static final int REASON_SKIPINTERACTION = 1024;

   public AxiomServerboundSetBlock(
      Map<class_2338, class_2680> blocks,
      boolean updateNeighbors,
      int reason,
      boolean breaking,
      class_3965 blockHitResult,
      class_1268 interactionHand,
      int sequenceId
   ) {
      this(blocks, updateNeighbors, Set.of(), reason, breaking, blockHitResult, interactionHand, sequenceId);
   }

   public AxiomServerboundSetBlock(
      Map<class_2338, class_2680> blocks,
      boolean updateNeighbors,
      Set<class_2338> preventUpdatesAt,
      int reason,
      boolean breaking,
      class_3965 blockHitResult,
      class_1268 interactionHand,
      int sequenceId
   ) {
      this.blocks = new LinkedHashMap<>(blocks);
      this.updateNeighbors = updateNeighbors;
      this.preventUpdatesAt = updateNeighbors ? new HashSet<>(preventUpdatesAt) : Set.of();
      this.reason = reason;
      this.breaking = breaking;
      this.blockHit = blockHitResult;
      this.hand = interactionHand;
      this.sequenceId = sequenceId;
   }

   public AxiomServerboundSetBlock(class_2540 friendlyByteBuf) {
      this.blocks = NetworkHelper.readLinkedHashMap(friendlyByteBuf, buf -> buf.method_10811(), NetworkHelper::readBlockState);
      this.updateNeighbors = friendlyByteBuf.readBoolean();
      if (this.updateNeighbors) {
         this.preventUpdatesAt = NetworkHelper.readLinkedHashSet(friendlyByteBuf, buf -> buf.method_10811());
      } else {
         this.preventUpdatesAt = Set.of();
      }

      this.reason = friendlyByteBuf.method_10816();
      this.breaking = friendlyByteBuf.readBoolean();
      this.blockHit = NetworkHelper.readBlockHitResult(friendlyByteBuf);
      this.hand = (class_1268)friendlyByteBuf.method_10818(class_1268.class);
      this.sequenceId = friendlyByteBuf.method_10816();
   }

   @Override
   public boolean useTunnel() {
      return true;
   }

   @Override
   public class_2960 id() {
      return IDENTIFIER;
   }

   @Override
   public void write(class_2540 friendlyByteBuf) {
      NetworkHelper.writeMap(friendlyByteBuf, this.blocks, (buf, pos) -> buf.method_10807(pos), NetworkHelper::writeBlockState);
      friendlyByteBuf.method_52964(this.updateNeighbors);
      if (this.updateNeighbors) {
         NetworkHelper.writeCollection(friendlyByteBuf, this.preventUpdatesAt, (buf, pos) -> buf.method_10807(pos));
      }

      friendlyByteBuf.method_10804(this.reason);
      friendlyByteBuf.method_52964(this.breaking);
      NetworkHelper.writeBlockHitResult(friendlyByteBuf, this.blockHit);
      friendlyByteBuf.method_10817(this.hand);
      friendlyByteBuf.method_10804(this.sequenceId);
   }

   @Override
   public void handle(MinecraftServer server, class_3222 player) {
      if (AxiomServerboundPacket.canUseAxiom(player, AxiomPermission.BUILD_PLACE)) {
         if (this.sequenceId >= 0) {
            player.field_13987.method_41255(this.sequenceId);
         }

         if (this.breaking) {
            class_3218 serverLevel = player.method_51469();
            class_2680 block = serverLevel.method_8320(this.blockHit.method_17777());
            class_2586 blockEntity = serverLevel.method_8321(this.blockHit.method_17777());
            class_1269 attackResult = ((AttackBlockCallback)AttackBlockCallback.EVENT.invoker())
               .interact(player, serverLevel, class_1268.field_5808, this.blockHit.method_17777(), this.blockHit.method_17780());
            if (attackResult != class_1269.field_5811) {
               return;
            }

            boolean breakBlockResult = ((Before)PlayerBlockBreakEvents.BEFORE.invoker())
               .beforeBlockBreak(serverLevel, player, this.blockHit.method_17777(), block, blockEntity);
            if (!breakBlockResult) {
               return;
            }
         } else {
            class_1269 result = ((UseBlockCallback)UseBlockCallback.EVENT.invoker()).interact(player, player.method_51469(), this.hand, this.blockHit);
            if (result != class_1269.field_5811) {
               return;
            }
         }

         class_1750 blockPlaceContext = new class_1750(player, this.hand, player.method_5998(this.hand), this.blockHit);
         class_3218 level = player.method_51469();
         if (this.updateNeighbors) {
            if (this.preventUpdatesAt.isEmpty()) {
               for (Entry<class_2338, class_2680> entry : this.blocks.entrySet()) {
                  level.method_8652(entry.getKey(), entry.getValue(), 3);
               }
            } else {
               class_2350[] directions = class_2350.values();
               class_2339 mutable = new class_2339();
               Map<class_2338, class_2680> delayedSetWithoutUpdates = new LinkedHashMap<>(Math.min(this.blocks.size(), this.preventUpdatesAt.size()));

               for (Entry<class_2338, class_2680> entry : this.blocks.entrySet()) {
                  boolean updateNeighborsForThisBlock = true;

                  for (class_2350 direction : directions) {
                     if (this.preventUpdatesAt.contains(mutable.method_25505((class_2382)entry.getKey(), direction))) {
                        updateNeighborsForThisBlock = false;
                        break;
                     }
                  }

                  if (this.preventUpdatesAt.contains(entry.getKey())) {
                     delayedSetWithoutUpdates.put(entry.getKey(), entry.getValue());
                     if (!updateNeighborsForThisBlock) {
                        continue;
                     }
                  }

                  level.method_8652(entry.getKey(), entry.getValue(), updateNeighborsForThisBlock ? 3 : 18);
               }

               for (Entry<class_2338, class_2680> entry : delayedSetWithoutUpdates.entrySet()) {
                  setWithoutUpdates(level, entry.getKey(), entry.getValue());
               }
            }
         } else {
            for (Entry<class_2338, class_2680> entry : this.blocks.entrySet()) {
               setWithoutUpdates(level, entry.getKey(), entry.getValue());
            }
         }

         if (!this.breaking) {
            class_2338 clickedPos = blockPlaceContext.method_8037();
            if (this.blocks.containsKey(clickedPos)) {
               class_1799 inHand = player.method_5998(this.hand);
               class_2680 blockState = player.method_51469().method_8320(clickedPos);
               class_1747.method_7714(player.method_51469(), player, clickedPos, inHand);
               class_2586 blockEntity = player.method_51469().method_8321(clickedPos);
               if (blockEntity != null) {
                  blockEntity.method_58683(inHand);
               }

               class_2248 block = blockState.method_26204();
               if (!(block instanceof class_2244) && !(block instanceof class_2320) && !(block instanceof class_2323)) {
                  blockState.method_26204().method_9567(player.method_51469(), clickedPos, blockState, player, inHand);
               }
            }
         }
      }
   }

   private static void setWithoutUpdates(class_3218 level, class_2338 blockPos, class_2680 blockState) {
      int bx = blockPos.method_10263();
      int by = blockPos.method_10264();
      int bz = blockPos.method_10260();
      int x = bx & 15;
      int y = by & 15;
      int z = bz & 15;
      int cx = bx >> 4;
      int cy = by >> 4;
      int cz = bz >> 4;
      class_2818 chunk = level.method_8497(cx, cz);
      chunk.method_12008(true);
      int sectionIndex = level.method_31603(cy);
      if (sectionIndex >= 0 && sectionIndex < level.method_32890()) {
         class_2826 section = chunk.method_38259(sectionIndex);
         boolean hasOnlyAir = section.method_38292();
         class_2902 worldSurface = null;
         class_2902 oceanFloor = null;
         class_2902 motionBlocking = null;
         class_2902 motionBlockingNoLeaves = null;

         for (Entry<class_2903, class_2902> heightmap : chunk.method_12011()) {
            switch ((class_2903)heightmap.getKey()) {
               case field_13202:
                  worldSurface = heightmap.getValue();
                  break;
               case field_13200:
                  oceanFloor = heightmap.getValue();
                  break;
               case field_13197:
                  motionBlocking = heightmap.getValue();
                  break;
               case field_13203:
                  motionBlockingNoLeaves = heightmap.getValue();
            }
         }

         class_2680 old = section.method_12256(x, y, z, blockState, true);
         if (blockState != old) {
            class_2248 block = blockState.method_26204();
            motionBlocking.method_12597(x, by, z, blockState);
            motionBlockingNoLeaves.method_12597(x, by, z, blockState);
            oceanFloor.method_12597(x, by, z, blockState);
            worldSurface.method_12597(x, by, z, blockState);
            if (VersionUtils.hasDifferentLightProperties(chunk, blockPos, old, blockState)) {
               class_8528 sources = chunk.method_12018();
               if (sources != null) {
                  sources.method_51536(chunk, x, by, z);
               }

               level.method_14178().method_17293().method_15513(blockPos);
            }

            if (!old.method_27852(block) && old.method_31709() && !VersionUtils.helperShouldChangedStateKeepBlockEntity(blockState, old)) {
               chunk.method_12041(blockPos);
            }

            Optional<class_6880<class_4158>> newPoi = class_7477.method_43989(blockState);
            Optional<class_6880<class_4158>> oldPoi = class_7477.method_43989(old);
            if (!Objects.equals(oldPoi, newPoi)) {
               if (oldPoi.isPresent()) {
                  level.method_19494().method_19112(blockPos);
               }

               newPoi.ifPresent(holder -> level.method_19494().method_19115(blockPos, holder));
            }

            if (blockState.method_31709()) {
               class_2586 blockEntity = chunk.method_12201(blockPos, class_2819.field_12859);
               if (blockEntity != null && !blockEntity.method_61176(blockState)) {
                  chunk.method_12041(blockPos);
                  blockEntity = null;
               }

               if (blockEntity == null) {
                  blockEntity = ((class_2343)block).method_10123(blockPos, blockState);
                  if (blockEntity != null) {
                     chunk.method_12216(blockEntity);
                  }
               } else {
                  blockEntity.method_31664(blockState);
                  chunk.method_31723(blockEntity);
               }
            }

            level.method_14178().method_14128(blockPos);
         }

         boolean nowHasOnlyAir = section.method_38292();
         if (hasOnlyAir != nowHasOnlyAir) {
            level.method_14178().method_17293().method_15551(class_4076.method_18676(cx, cy, cz), nowHasOnlyAir);
         }
      }
   }

   public static void register() {
      AxiomServerboundPacket.register(IDENTIFIER, AxiomServerboundSetBlock::new);
   }
}

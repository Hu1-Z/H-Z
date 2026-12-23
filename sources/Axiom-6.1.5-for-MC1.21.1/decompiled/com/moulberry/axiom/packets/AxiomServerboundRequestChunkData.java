package com.moulberry.axiom.packets;

import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.AxiomServer;
import com.moulberry.axiom.restrictions.AxiomPermission;
import com.moulberry.axiom.utils.PositionUtils;
import com.moulberry.axiom.world_modification.CompressedBlockEntity;
import io.netty.buffer.Unpooled;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.io.ByteArrayOutputStream;
import java.text.NumberFormat;
import java.util.Comparator;
import net.minecraft.class_1923;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2487;
import net.minecraft.class_2540;
import net.minecraft.class_2586;
import net.minecraft.class_2680;
import net.minecraft.class_2806;
import net.minecraft.class_2818;
import net.minecraft.class_2826;
import net.minecraft.class_2841;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3230;
import net.minecraft.class_5321;
import net.minecraft.class_7924;
import net.minecraft.class_8563;
import net.minecraft.class_2338.class_2339;
import net.minecraft.class_2818.class_2819;
import net.minecraft.class_4970.class_4971;
import net.minecraft.server.MinecraftServer;

public class AxiomServerboundRequestChunkData implements AxiomServerboundPacket {
   public static final class_2960 IDENTIFIER = class_2960.method_60654("axiom:request_chunk_data");
   private final long id;
   private final class_5321<class_1937> world;
   private final LongSet blockEntities;
   private final LongSet chunkSections;
   private final boolean sendBlockEntitiesInChunks;
   private static final class_3230<class_1923> CHUNK_REQUEST = class_3230.method_20628(
      "axiom_chunk_request", Comparator.comparingLong(class_1923::method_8324), 5
   );

   public AxiomServerboundRequestChunkData(
      long id, class_5321<class_1937> world, LongSet blockEntities, LongSet chunkSections, boolean sendBlockEntitiesInChunks
   ) {
      this.id = id;
      this.world = world;
      this.blockEntities = blockEntities;
      this.chunkSections = chunkSections;
      this.sendBlockEntitiesInChunks = sendBlockEntitiesInChunks;
   }

   public static AxiomServerboundRequestChunkData read(class_2540 friendlyByteBuf) {
      long id = friendlyByteBuf.readLong();
      class_5321<class_1937> world = friendlyByteBuf.method_44112(class_7924.field_41223);
      boolean sendBlockEntitiesInChunks = friendlyByteBuf.readBoolean();
      LongSet blockEntities = new LongOpenHashSet();
      int count = friendlyByteBuf.method_10816();

      for (int i = 0; i < count; i++) {
         blockEntities.add(friendlyByteBuf.readLong());
      }

      LongSet chunkSections = new LongOpenHashSet();
      count = friendlyByteBuf.method_10816();

      for (int i = 0; i < count; i++) {
         chunkSections.add(friendlyByteBuf.readLong());
      }

      return new AxiomServerboundRequestChunkData(id, world, blockEntities, chunkSections, sendBlockEntitiesInChunks);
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
      friendlyByteBuf.method_52974(this.id);
      friendlyByteBuf.method_44116(this.world);
      friendlyByteBuf.method_52964(this.sendBlockEntitiesInChunks);
      if (this.blockEntities == null) {
         friendlyByteBuf.method_10804(0);
      } else {
         friendlyByteBuf.method_10804(this.blockEntities.size());
         LongIterator iterator = this.blockEntities.longIterator();

         while (iterator.hasNext()) {
            friendlyByteBuf.method_52974(iterator.nextLong());
         }
      }

      if (this.chunkSections == null) {
         friendlyByteBuf.method_10804(0);
      } else {
         friendlyByteBuf.method_10804(this.chunkSections.size());
         LongIterator iterator = this.chunkSections.longIterator();

         while (iterator.hasNext()) {
            friendlyByteBuf.method_52974(iterator.nextLong());
         }
      }
   }

   @Override
   public void handle(MinecraftServer server, class_3222 player) {
      if (!AxiomServerboundPacket.canUseAxiom(player, AxiomPermission.CHUNK_REQUEST)) {
         new AxiomClientboundResponseChunkData(this.id, true, new Long2ObjectOpenHashMap(), new Long2ObjectOpenHashMap()).send(player);
      } else {
         class_3218 level = server.method_3847(this.world);
         if (level != null && level == player.method_51469()) {
            boolean shouldSendBlockEntities = AxiomServer.hasPermission(player, AxiomPermission.CHUNK_REQUESTBLOCKENTITY);
            boolean warnedAboutNonExistant = false;
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            class_2339 mutableBlockPos = new class_2339();
            Long2ObjectMap<CompressedBlockEntity> blockEntityMap = new Long2ObjectOpenHashMap();
            if (shouldSendBlockEntities) {
               LongIterator iterator = this.blockEntities.iterator();

               while (iterator.hasNext()) {
                  long pos = iterator.nextLong();
                  class_2586 blockEntity = level.method_8321(mutableBlockPos.method_16363(pos));
                  if (blockEntity != null) {
                     class_2487 tag = blockEntity.method_38244(server.method_30611());
                     blockEntityMap.put(pos, CompressedBlockEntity.compress(tag, baos));
                  } else if (!warnedAboutNonExistant) {
                     warnedAboutNonExistant = true;
                     Axiom.LOGGER
                        .warn(
                           "Client requested block entity data at {}, but block was {}",
                           class_2338.method_10092(pos),
                           level.method_8320(mutableBlockPos.method_16363(pos))
                        );
                  }
               }
            }

            int playerSectionX = player.method_31477() >> 4;
            int playerSectionZ = player.method_31479() >> 4;
            LongIterator iterator = this.chunkSections.iterator();
            LongSet addedTicketSet = new LongOpenHashSet();

            while (iterator.hasNext()) {
               long pos = iterator.nextLong();
               int sx = class_2338.method_10061(pos);
               int sz = class_2338.method_10083(pos);
               int distance = Math.abs(playerSectionX - sx) + Math.abs(playerSectionZ - sz);
               if (distance <= 256 && addedTicketSet.add(class_1923.method_8331(sx, sz))) {
                  class_1923 chunkPos = new class_1923(sx, sz);
                  level.method_14178()
                     .field_17254
                     .method_17263()
                     .method_17290(CHUNK_REQUEST, chunkPos, class_8563.method_51829(class_2806.field_12803), chunkPos);
               }
            }

            Long2ObjectMap<class_2841<class_2680>> sections = new Long2ObjectOpenHashMap();
            iterator = this.chunkSections.iterator();

            while (iterator.hasNext()) {
               long pos = iterator.nextLong();
               int sx = class_2338.method_10061(pos);
               int sy = class_2338.method_10071(pos);
               int sz = class_2338.method_10083(pos);
               int distance = Math.abs(playerSectionX - sx) + Math.abs(playerSectionZ - sz);
               if (distance <= 256) {
                  class_2818 chunk = level.method_8497(sx, sz);
                  int sectionIndex = chunk.method_31603(sy);
                  if (sectionIndex >= 0 && sectionIndex < chunk.method_32890()) {
                     class_2826 section = chunk.method_38259(sectionIndex);
                     if (section.method_38292()) {
                        sections.put(pos, null);
                     } else {
                        class_2841<class_2680> container = section.method_12265();
                        sections.put(pos, container);
                        if (this.sendBlockEntitiesInChunks && shouldSendBlockEntities && section.method_19523(class_4971::method_31709)) {
                           for (int x = 0; x < 16; x++) {
                              for (int y = 0; y < 16; y++) {
                                 for (int z = 0; z < 16; z++) {
                                    class_2680 blockState = (class_2680)container.method_12321(x, y, z);
                                    if (blockState.method_31709()) {
                                       mutableBlockPos.method_10103(sx * 16 + x, sy * 16 + y, sz * 16 + z);
                                       class_2586 blockEntity = chunk.method_12201(mutableBlockPos, class_2819.field_12859);
                                       if (blockEntity != null) {
                                          class_2487 tag = blockEntity.method_38244(server.method_30611());
                                          blockEntityMap.put(mutableBlockPos.method_10063(), CompressedBlockEntity.compress(tag, baos));
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }

            boolean firstPart = true;
            int maxSize = 1048512;
            class_2540 buf = new class_2540(Unpooled.buffer());
            buf.method_52974(this.id);
            ObjectIterator var41 = blockEntityMap.long2ObjectEntrySet().iterator();

            while (var41.hasNext()) {
               Entry<CompressedBlockEntity> entry = (Entry<CompressedBlockEntity>)var41.next();
               int beforeWriterIndex = buf.writerIndex();
               buf.method_52974(entry.getLongKey());
               ((CompressedBlockEntity)entry.getValue()).write(buf);
               if (buf.writerIndex() >= maxSize) {
                  if (firstPart) {
                     Axiom.dbg(
                        "AxiomServerboundRequestChunkData - Warning: More than "
                           + NumberFormat.getInstance().format(maxSize)
                           + " bytes in a single part. Forcing send..."
                     );
                     buf.method_52974(PositionUtils.MIN_POSITION_LONG);
                     buf.method_52974(PositionUtils.MIN_POSITION_LONG);
                     buf.method_52964(false);
                     new AxiomClientboundResponseChunkData(buf).send(player);
                     buf = new class_2540(Unpooled.buffer());
                     buf.method_52974(this.id);
                  } else {
                     int copiedSize = buf.writerIndex() - beforeWriterIndex;
                     byte[] copied = new byte[copiedSize];
                     buf.method_52952(beforeWriterIndex, copied);
                     buf.method_52990(beforeWriterIndex);
                     buf.method_52974(PositionUtils.MIN_POSITION_LONG);
                     buf.method_52974(PositionUtils.MIN_POSITION_LONG);
                     buf.method_52964(false);
                     new AxiomClientboundResponseChunkData(buf).send(player);
                     buf = new class_2540(Unpooled.buffer());
                     buf.method_52974(this.id);
                     buf.method_52983(copied);
                     firstPart = true;
                  }
               } else {
                  firstPart = false;
               }
            }

            buf.method_52974(PositionUtils.MIN_POSITION_LONG);
            var41 = sections.long2ObjectEntrySet().iterator();

            while (var41.hasNext()) {
               Entry<class_2841<class_2680>> entry = (Entry<class_2841<class_2680>>)var41.next();
               int beforeWriterIndex = buf.writerIndex();
               buf.method_52974(entry.getLongKey());
               class_2841<class_2680> container = (class_2841<class_2680>)entry.getValue();
               if (container == null) {
                  buf.method_52964(false);
               } else {
                  buf.method_52964(true);
                  ((class_2841)entry.getValue()).method_12325(buf);
               }

               if (buf.writerIndex() >= maxSize) {
                  if (firstPart) {
                     Axiom.dbg(
                        "AxiomServerboundRequestChunkData - Warning: More than "
                           + NumberFormat.getInstance().format(maxSize)
                           + " bytes in a single part. Forcing send..."
                     );
                     buf.method_52974(PositionUtils.MIN_POSITION_LONG);
                     buf.method_52964(false);
                     new AxiomClientboundResponseChunkData(buf).send(player);
                     buf = new class_2540(Unpooled.buffer());
                     buf.method_52974(this.id);
                     buf.method_52974(PositionUtils.MIN_POSITION_LONG);
                  } else {
                     int copiedSize = buf.writerIndex() - beforeWriterIndex;
                     byte[] copied = new byte[copiedSize];
                     buf.method_52952(beforeWriterIndex, copied);
                     buf.method_52990(beforeWriterIndex);
                     buf.method_52974(PositionUtils.MIN_POSITION_LONG);
                     buf.method_52964(false);
                     new AxiomClientboundResponseChunkData(buf).send(player);
                     buf = new class_2540(Unpooled.buffer());
                     buf.method_52974(this.id);
                     buf.method_52974(PositionUtils.MIN_POSITION_LONG);
                     buf.method_52983(copied);
                     firstPart = true;
                  }
               } else {
                  firstPart = false;
               }
            }

            buf.method_52974(PositionUtils.MIN_POSITION_LONG);
            buf.method_52964(true);
            new AxiomClientboundResponseChunkData(buf).send(player);
         } else {
            new AxiomClientboundResponseChunkData(this.id, true, new Long2ObjectOpenHashMap(), new Long2ObjectOpenHashMap()).send(player);
         }
      }
   }

   public static void register() {
      AxiomServerboundPacket.register(IDENTIFIER, AxiomServerboundRequestChunkData::read);
   }
}

package com.moulberry.axiom.world_modification;

import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.AxiomClient;
import com.moulberry.axiom.exceptions.FaultyImplementationError;
import com.moulberry.axiom.packets.AxiomServerboundSetBuffer;
import com.moulberry.axiom.restrictions.AxiomPermission;
import com.moulberry.axiom.utils.PositionUtils;
import io.netty.buffer.Unpooled;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.shorts.Short2ObjectMap;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2540;
import net.minecraft.class_2680;
import net.minecraft.class_2841;
import net.minecraft.class_310;
import net.minecraft.class_5321;
import net.minecraft.class_746;

public interface DispatchTask {
   int tick(int var1);

   boolean isDone();

   static DispatchTask blockOrBiome(class_5321<class_1937> dimension, BlockOrBiomeBuffer blockOrBiomeBuffer) {
      if (blockOrBiomeBuffer instanceof BlockBuffer blockBuffer) {
         return new DispatchTask.Block(dimension, UUID.randomUUID(), blockBuffer);
      } else if (blockOrBiomeBuffer instanceof BiomeBuffer biomeBuffer) {
         return new DispatchTask.Biome(dimension, UUID.randomUUID(), biomeBuffer);
      } else {
         throw new FaultyImplementationError();
      }
   }

   class Biome implements DispatchTask {
      private final class_5321<class_1937> dimension;
      private final UUID uuid;
      private final BiomeBuffer biomeBuffer;
      private final List<Entry<byte[]>> entries;
      private class_2540 buf = null;
      private int pendingSend = 0;

      public Biome(class_5321<class_1937> dimension, UUID uuid, BiomeBuffer biomeBuffer) {
         this.dimension = dimension;
         this.uuid = uuid;
         this.biomeBuffer = biomeBuffer;
         class_746 player = class_310.method_1551().field_1724;
         int sortChunkX;
         int sortChunkY;
         int sortChunkZ;
         if (player != null) {
            sortChunkX = player.method_31477() >> 4;
            sortChunkY = player.method_31478() >> 4;
            sortChunkZ = player.method_31479() >> 4;
         } else {
            sortChunkX = 0;
            sortChunkY = 0;
            sortChunkZ = 0;
         }

         this.entries = new ArrayList<>(biomeBuffer.map.map.long2ObjectEntrySet());
         this.entries.sort(Comparator.comparingLong(entry -> {
            long pos = entry.getLongKey();
            int posX = class_2338.method_10061(pos);
            int posY = class_2338.method_10071(pos);
            int posZ = class_2338.method_10083(pos);
            return Math.abs(posX - sortChunkX) + Math.abs(posY - sortChunkY) + Math.abs(posZ - sortChunkZ);
         }));
      }

      @Override
      public int tick(int maxSendable) {
         if (maxSendable > 0 && !this.isDone()) {
            int sent = 0;
            int maxSize = 2000000;
            Iterator<Entry<byte[]>> iterator = this.entries.iterator();

            while (iterator.hasNext() && this.pendingSend < maxSendable) {
               Entry<byte[]> entry = iterator.next();
               iterator.remove();
               if (this.buf != null && this.buf.writerIndex() + 4096 + 8L + 8L >= maxSize) {
                  this.buf.method_52974(PositionUtils.MIN_POSITION_LONG);
                  this.buf.method_10804(maxSendable - this.pendingSend);
                  new AxiomServerboundSetBuffer(this.buf).send();
                  this.buf = null;
                  sent += this.pendingSend;
                  maxSendable -= this.pendingSend;
                  this.pendingSend = 0;
               }

               if (this.buf == null) {
                  this.buf = new class_2540(Unpooled.buffer());
                  this.buf.method_44116(this.dimension);
                  this.buf.method_10797(this.uuid);
                  this.buf.method_52997(1);
                  this.buf.method_52997(this.biomeBuffer.paletteSize);

                  for (int i = 0; i < this.biomeBuffer.paletteSize; i++) {
                     this.buf.method_44116(this.biomeBuffer.palette[i]);
                  }

                  this.buf.method_52997(this.biomeBuffer.map.getDefaultValue());
               }

               this.pendingSend++;
               this.buf.method_52974(entry.getLongKey());
               this.buf.method_52983((byte[])entry.getValue());
            }

            if (this.buf != null && this.pendingSend <= maxSendable) {
               this.buf.method_52974(PositionUtils.MIN_POSITION_LONG);
               this.buf.method_10804(maxSendable - this.pendingSend);
               new AxiomServerboundSetBuffer(this.buf).send();
               this.buf = null;
               sent += this.pendingSend;
               this.pendingSend = 0;
            }

            return sent;
         } else {
            return 0;
         }
      }

      @Override
      public boolean isDone() {
         return this.entries.isEmpty() && this.buf == null;
      }
   }

   class Block implements DispatchTask {
      private final class_5321<class_1937> dimension;
      private final UUID uuid;
      private final BlockBuffer blockBuffer;
      private final List<Entry<class_2841<class_2680>>> entries;
      private class_2540 buf = null;
      private int pendingSend = 0;

      public Block(class_5321<class_1937> dimension, UUID uuid, BlockBuffer blockBuffer) {
         this.dimension = dimension;
         this.uuid = uuid;
         this.blockBuffer = blockBuffer;
         class_746 player = class_310.method_1551().field_1724;
         int sortChunkX;
         int sortChunkZ;
         if (player != null) {
            sortChunkX = player.method_31477() >> 4;
            sortChunkZ = player.method_31479() >> 4;
         } else {
            sortChunkX = 0;
            sortChunkZ = 0;
         }

         this.entries = new ArrayList<>(blockBuffer.entrySet());
         this.entries.sort(AxiomServerboundSetBuffer.createBlockBufferOrderComparator(sortChunkX, sortChunkZ));
      }

      @Override
      public int tick(int maxSendable) {
         if (maxSendable > 0 && !this.isDone()) {
            int sent = 0;
            int maxSize = 2000000;
            Iterator<Entry<class_2841<class_2680>>> iterator = this.entries.iterator();

            while (iterator.hasNext() && this.pendingSend < maxSendable) {
               Entry<class_2841<class_2680>> entry = iterator.next();
               long pos = entry.getLongKey();
               class_2841<class_2680> container = (class_2841<class_2680>)entry.getValue();
               iterator.remove();
               boolean firstChunk;
               if (this.buf == null) {
                  this.buf = new class_2540(Unpooled.buffer());
                  this.buf.method_44116(this.dimension);
                  this.buf.method_10797(this.uuid);
                  this.buf.method_52997(0);
                  firstChunk = true;
               } else {
                  firstChunk = false;
               }

               int beforeWriterIndex = this.buf.writerIndex();
               this.pendingSend++;
               this.buf.method_52974(pos);
               container.method_12325(this.buf);
               Short2ObjectMap<CompressedBlockEntity> blockEntities = this.blockBuffer.getBlockEntityChunkMap(entry.getLongKey());
               if (blockEntities != null && AxiomClient.hasPermission(AxiomPermission.BUILD_NBT)) {
                  this.buf.method_10804(blockEntities.size());
                  ObjectIterator copiedSize = blockEntities.short2ObjectEntrySet().iterator();

                  while (copiedSize.hasNext()) {
                     it.unimi.dsi.fastutil.shorts.Short2ObjectMap.Entry<CompressedBlockEntity> blockEntityEntry = (it.unimi.dsi.fastutil.shorts.Short2ObjectMap.Entry<CompressedBlockEntity>)copiedSize.next();
                     this.buf.method_52998(blockEntityEntry.getShortKey());
                     ((CompressedBlockEntity)blockEntityEntry.getValue()).write(this.buf);
                  }
               } else {
                  this.buf.method_10804(0);
               }

               if (this.buf.writerIndex() >= maxSize) {
                  if (firstChunk) {
                     Axiom.dbg(
                        "AxiomServerboundSetBuffer - Warning: More than "
                           + NumberFormat.getInstance().format(maxSize)
                           + " bytes in a single section. Forcing send..."
                     );
                     this.buf.method_52974(PositionUtils.MIN_POSITION_LONG);
                     this.buf.method_10804(maxSendable - this.pendingSend);
                     new AxiomServerboundSetBuffer(this.buf).send();
                     this.buf = null;
                     sent += this.pendingSend;
                     maxSendable -= this.pendingSend;
                     this.pendingSend = 0;
                  } else {
                     int copiedSize = this.buf.writerIndex() - beforeWriterIndex;
                     byte[] copied = new byte[copiedSize];
                     this.buf.method_52952(beforeWriterIndex, copied);
                     this.buf.method_52990(beforeWriterIndex);
                     this.buf.method_52974(PositionUtils.MIN_POSITION_LONG);
                     this.buf.method_10804(maxSendable - (this.pendingSend - 1));
                     new AxiomServerboundSetBuffer(this.buf).send();
                     this.buf = null;
                     sent += this.pendingSend - 1;
                     maxSendable -= this.pendingSend - 1;
                     this.pendingSend = 1;
                     this.buf = new class_2540(Unpooled.buffer());
                     this.buf.method_44116(this.dimension);
                     this.buf.method_10797(this.uuid);
                     this.buf.method_52997(0);
                     this.buf.method_52983(copied);
                  }
               }
            }

            if (this.buf != null && this.pendingSend <= maxSendable) {
               this.buf.method_52974(PositionUtils.MIN_POSITION_LONG);
               this.buf.method_10804(maxSendable - this.pendingSend);
               new AxiomServerboundSetBuffer(this.buf).send();
               this.buf = null;
               sent += this.pendingSend;
               this.pendingSend = 0;
            }

            return sent;
         } else {
            return 0;
         }
      }

      @Override
      public boolean isDone() {
         return this.entries.isEmpty() && this.buf == null;
      }
   }
}

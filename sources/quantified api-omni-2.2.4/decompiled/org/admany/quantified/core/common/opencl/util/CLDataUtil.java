package org.admany.quantified.core.common.opencl.util;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiConsumer;
import org.admany.quantified.core.common.opencl.core.OpenCLContext;
import org.lwjgl.system.MemoryUtil;

public final class CLDataUtil {
   private static final AtomicInteger instanceCounter = new AtomicInteger(0);

   public static ByteBuffer createKernelBuffer(OpenCLContext context, Map<String, Object> params) {
      CLDataUtil.MemoryLayout layout = new CLDataUtil.MemoryLayout();

      for (Entry<String, Object> entry : params.entrySet()) {
         String key = entry.getKey();
         Object value = entry.getValue();
         CLDataUtil.DataType type = inferDataType(key);
         if (value instanceof byte[] data) {
            layout.allocateInitialized(key, type, data);
         } else if (value instanceof Integer size) {
            layout.allocate(key, type, size);
         } else if (value instanceof ByteBuffer buffer) {
            byte[] data = new byte[buffer.remaining()];
            buffer.get(data);
            buffer.rewind();
            layout.allocateInitialized(key, type, data);
         }
      }

      return layout.construct();
   }

   public static ByteBuffer createComputeBuffer(OpenCLContext context, long size, long flags) {
      if (context != null && context.isHealthy()) {
         CLDataUtil.MemoryLayout layout = new CLDataUtil.MemoryLayout(128);
         layout.allocate("computeBuffer", CLDataUtil.DataType.RESULT_BUFFER, (int)size);
         ByteBuffer buffer = layout.construct();
         long handle = context.createBuffer(flags, size);
         if (handle != 0L) {
            buffer.putLong(16, handle);
            buffer.putLong(24, size);
            buffer.putInt(32, layout.getAllocation("computeBuffer").offset());
         }

         return buffer;
      } else {
         throw new IllegalStateException("CL context unavailable");
      }
   }

   public static void writeLong(ByteBuffer buffer, String key, long value, CLDataUtil.MemoryLayout layout) {
      CLDataUtil.Allocation alloc = layout.getAllocation(key);
      if (alloc != null && alloc.offset() > 0) {
         buffer.putLong(alloc.offset(), value);
      }
   }

   public static void writeInt(ByteBuffer buffer, String key, int value, CLDataUtil.MemoryLayout layout) {
      CLDataUtil.Allocation alloc = layout.getAllocation(key);
      if (alloc != null && alloc.offset() > 0) {
         buffer.putInt(alloc.offset(), value);
      }
   }

   public static void writeFloat(ByteBuffer buffer, String key, float value, CLDataUtil.MemoryLayout layout) {
      CLDataUtil.Allocation alloc = layout.getAllocation(key);
      if (alloc != null && alloc.offset() > 0) {
         buffer.putFloat(alloc.offset(), value);
      }
   }

   public static long readLong(ByteBuffer buffer, String key, CLDataUtil.MemoryLayout layout) {
      CLDataUtil.Allocation alloc = layout.getAllocation(key);
      return alloc != null && alloc.offset() > 0 ? buffer.getLong(alloc.offset()) : 0L;
   }

   public static void transferToBuffer(ByteBuffer dest, int offset, byte[] source) {
      if (source != null && source.length > 0) {
         dest.position(offset);
         dest.put(source);
         dest.rewind();
      }
   }

   public static void transferFromBuffer(ByteBuffer source, int offset, byte[] dest) {
      if (dest != null && dest.length > 0) {
         source.position(offset);
         source.get(dest);
         source.rewind();
      }
   }

   private static CLDataUtil.DataType inferDataType(String key) {
      return switch (key.toLowerCase()) {
         case "buffercache", "cache" -> CLDataUtil.DataType.BUFFER_CACHE;
         case "kernelparams", "params" -> CLDataUtil.DataType.KERNEL_PARAMS;
         case "resultbuffer", "result" -> CLDataUtil.DataType.RESULT_BUFFER;
         case "workspacedata", "workspace" -> CLDataUtil.DataType.WORKSPACE_DATA;
         case "computegrid", "grid" -> CLDataUtil.DataType.COMPUTE_GRID;
         case "texturedata", "texture" -> CLDataUtil.DataType.TEXTURE_DATA;
         default -> CLDataUtil.DataType.WORKSPACE_DATA;
      };
   }

   private static int alignTo(int value, int alignment) {
      return value + alignment - 1 & ~(alignment - 1);
   }

   public record Allocation(int offset, int size, CLDataUtil.DataType type, boolean initialized) {
   }

   public record DataBlock(byte[] content, CLDataUtil.DataType type) {
      public DataBlock(byte[] content) {
         this(content, CLDataUtil.DataType.WORKSPACE_DATA);
      }
   }

   public enum DataType {
      BUFFER_CACHE(8, "BC"),
      KERNEL_PARAMS(8, "KP"),
      RESULT_BUFFER(8, "RB"),
      WORKSPACE_DATA(16, "WD"),
      COMPUTE_GRID(32, "CG"),
      TEXTURE_DATA(64, "TX");

      private final int alignment;
      private final String code;

      DataType(int alignment, String code) {
         this.alignment = alignment;
         this.code = code;
      }

      public int alignment() {
         return this.alignment;
      }

      public String code() {
         return this.code;
      }
   }

   public static class MemoryLayout {
      private final ConcurrentHashMap<String, CLDataUtil.Allocation> allocations = new ConcurrentHashMap<>();
      private final AtomicInteger totalSize = new AtomicInteger(256);
      private final int headerSize;
      private final int instanceId;

      public MemoryLayout(int headerSize) {
         this.headerSize = headerSize;
         this.instanceId = CLDataUtil.instanceCounter.incrementAndGet();
         this.totalSize.set(CLDataUtil.alignTo(headerSize, 64));
      }

      public MemoryLayout() {
         this(256);
      }

      public CLDataUtil.MemoryLayout allocate(String key, CLDataUtil.DataType type, int size) {
         if (this.allocations.containsKey(key)) {
            throw new IllegalStateException("Allocation '" + key + "' already exists");
         }

         int offset = CLDataUtil.alignTo(this.totalSize.get(), type.alignment());
         this.allocations.put(key, new CLDataUtil.Allocation(offset, size, type, false));
         this.totalSize.set(offset + size);
         return this;
      }

      public CLDataUtil.MemoryLayout allocateInitialized(String key, CLDataUtil.DataType type, byte[] data) {
         this.allocate(key, type, data.length);
         CLDataUtil.Allocation alloc = this.allocations.get(key);
         this.allocations.put(key, new CLDataUtil.Allocation(alloc.offset(), alloc.size(), alloc.type(), true));
         return this;
      }

      public ByteBuffer construct() {
         int finalSize = CLDataUtil.alignTo(this.totalSize.get(), 64);
         ByteBuffer buffer = MemoryUtil.memAlloc(finalSize).order(ByteOrder.nativeOrder());
         buffer.putInt(0, this.instanceId);
         buffer.putInt(4, this.allocations.size());
         buffer.putInt(8, this.headerSize);
         int tableOffset = this.headerSize;
         int entryIndex = 0;

         for (Entry<String, CLDataUtil.Allocation> entry : this.allocations.entrySet()) {
            CLDataUtil.Allocation alloc = entry.getValue();
            int entryOffset = tableOffset + entryIndex * 20;
            buffer.putInt(entryOffset, alloc.offset());
            buffer.putInt(entryOffset + 4, alloc.size());
            buffer.putInt(entryOffset + 8, alloc.type().ordinal());
            buffer.putInt(entryOffset + 12, entry.getKey().hashCode());
            buffer.put((byte)(alloc.initialized() ? 1 : 0));
            entryIndex++;
         }

         return buffer.flip();
      }

      public CLDataUtil.Allocation getAllocation(String key) {
         return this.allocations.get(key);
      }

      public int getTotalSize() {
         return CLDataUtil.alignTo(this.totalSize.get(), 64);
      }

      public void forEachAllocation(BiConsumer<String, CLDataUtil.Allocation> consumer) {
         this.allocations.forEach(consumer);
      }
   }
}

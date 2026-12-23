package org.lwjgl.util.nfd;

import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import javax.annotation.Nullable;
import org.lwjgl.BufferUtils;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.system.NativeResource;
import org.lwjgl.system.NativeType;
import org.lwjgl.system.Struct;
import org.lwjgl.system.StructBuffer;

@NativeType("struct nfdpathsetenum_t")
public class NFDPathSetEnum extends Struct<NFDPathSetEnum> implements NativeResource {
   public static final int SIZEOF;
   public static final int ALIGNOF;

   private static native int offsets(long var0);

   protected NFDPathSetEnum(long address, @Nullable ByteBuffer container) {
      super(address, container);
   }

   protected NFDPathSetEnum create(long address, @Nullable ByteBuffer container) {
      return new NFDPathSetEnum(address, container);
   }

   public NFDPathSetEnum(ByteBuffer container) {
      super(MemoryUtil.memAddress(container), __checkContainer(container, SIZEOF));
   }

   public int sizeof() {
      return SIZEOF;
   }

   public static NFDPathSetEnum malloc() {
      return new NFDPathSetEnum(MemoryUtil.nmemAllocChecked(SIZEOF), null);
   }

   public static NFDPathSetEnum calloc() {
      return new NFDPathSetEnum(MemoryUtil.nmemCallocChecked(1L, SIZEOF), null);
   }

   public static NFDPathSetEnum create() {
      ByteBuffer container = BufferUtils.createByteBuffer(SIZEOF);
      return new NFDPathSetEnum(MemoryUtil.memAddress(container), container);
   }

   public static NFDPathSetEnum create(long address) {
      return new NFDPathSetEnum(address, null);
   }

   @Nullable
   public static NFDPathSetEnum createSafe(long address) {
      return address == 0L ? null : new NFDPathSetEnum(address, null);
   }

   public static NFDPathSetEnum.Buffer malloc(int capacity) {
      return new NFDPathSetEnum.Buffer(MemoryUtil.nmemAllocChecked(__checkMalloc(capacity, SIZEOF)), capacity);
   }

   public static NFDPathSetEnum.Buffer calloc(int capacity) {
      return new NFDPathSetEnum.Buffer(MemoryUtil.nmemCallocChecked(capacity, SIZEOF), capacity);
   }

   public static NFDPathSetEnum.Buffer create(int capacity) {
      ByteBuffer container = __create(capacity, SIZEOF);
      return new NFDPathSetEnum.Buffer(MemoryUtil.memAddress(container), container, -1, 0, capacity, capacity);
   }

   public static NFDPathSetEnum.Buffer create(long address, int capacity) {
      return new NFDPathSetEnum.Buffer(address, capacity);
   }

   @Nullable
   public static NFDPathSetEnum.Buffer createSafe(long address, int capacity) {
      return address == 0L ? null : new NFDPathSetEnum.Buffer(address, capacity);
   }

   public static NFDPathSetEnum malloc(MemoryStack stack) {
      return new NFDPathSetEnum(stack.nmalloc(ALIGNOF, SIZEOF), null);
   }

   public static NFDPathSetEnum calloc(MemoryStack stack) {
      return new NFDPathSetEnum(stack.ncalloc(ALIGNOF, 1, SIZEOF), null);
   }

   public static NFDPathSetEnum.Buffer malloc(int capacity, MemoryStack stack) {
      return new NFDPathSetEnum.Buffer(stack.nmalloc(ALIGNOF, capacity * SIZEOF), capacity);
   }

   public static NFDPathSetEnum.Buffer calloc(int capacity, MemoryStack stack) {
      return new NFDPathSetEnum.Buffer(stack.ncalloc(ALIGNOF, capacity, SIZEOF), capacity);
   }

   static {
      LibNFD.initialize();
      MemoryStack stack = MemoryStack.stackPush();
      Throwable var1 = null;

      try {
         IntBuffer offsets = stack.mallocInt(1);
         SIZEOF = offsets(MemoryUtil.memAddress(offsets));
         ALIGNOF = offsets.get(0);
      } catch (Throwable var10) {
         var1 = var10;
         throw var10;
      } finally {
         if (stack != null) {
            if (var1 != null) {
               try {
                  stack.close();
               } catch (Throwable var9) {
                  var1.addSuppressed(var9);
               }
            } else {
               stack.close();
            }
         }
      }
   }

   public static class Buffer extends StructBuffer<NFDPathSetEnum, NFDPathSetEnum.Buffer> implements NativeResource {
      private static final NFDPathSetEnum ELEMENT_FACTORY = NFDPathSetEnum.create(-1L);

      public Buffer(ByteBuffer container) {
         super(container, container.remaining() / NFDPathSetEnum.SIZEOF);
      }

      public Buffer(long address, int cap) {
         super(address, null, -1, 0, cap, cap);
      }

      Buffer(long address, @Nullable ByteBuffer container, int mark, int pos, int lim, int cap) {
         super(address, container, mark, pos, lim, cap);
      }

      protected NFDPathSetEnum.Buffer self() {
         return this;
      }

      protected NFDPathSetEnum getElementFactory() {
         return ELEMENT_FACTORY;
      }
   }
}

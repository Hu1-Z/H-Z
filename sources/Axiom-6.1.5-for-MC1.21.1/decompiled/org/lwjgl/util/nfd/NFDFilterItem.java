package org.lwjgl.util.nfd;

import java.nio.ByteBuffer;
import javax.annotation.Nullable;
import org.lwjgl.BufferUtils;
import org.lwjgl.system.Checks;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.system.NativeResource;
import org.lwjgl.system.NativeType;
import org.lwjgl.system.Struct;
import org.lwjgl.system.StructBuffer;
import org.lwjgl.system.Struct.Layout;
import org.lwjgl.system.Struct.Member;

@NativeType("struct nfdfilteritem_t")
public class NFDFilterItem extends Struct<NFDFilterItem> implements NativeResource {
   public static final int SIZEOF;
   public static final int ALIGNOF;
   public static final int NAME;
   public static final int SPEC;

   protected NFDFilterItem(long address, @Nullable ByteBuffer container) {
      super(address, container);
   }

   protected NFDFilterItem create(long address, @Nullable ByteBuffer container) {
      return new NFDFilterItem(address, container);
   }

   public NFDFilterItem(ByteBuffer container) {
      super(MemoryUtil.memAddress(container), __checkContainer(container, SIZEOF));
   }

   public int sizeof() {
      return SIZEOF;
   }

   @NativeType("nfdchar_t const *")
   public ByteBuffer name() {
      return nname(this.address());
   }

   @NativeType("nfdchar_t const *")
   public String nameString() {
      return nnameString(this.address());
   }

   @NativeType("nfdchar_t const *")
   public ByteBuffer spec() {
      return nspec(this.address());
   }

   @NativeType("nfdchar_t const *")
   public String specString() {
      return nspecString(this.address());
   }

   public NFDFilterItem name(@NativeType("nfdchar_t const *") ByteBuffer value) {
      nname(this.address(), value);
      return this;
   }

   public NFDFilterItem spec(@NativeType("nfdchar_t const *") ByteBuffer value) {
      nspec(this.address(), value);
      return this;
   }

   public NFDFilterItem set(ByteBuffer name, ByteBuffer spec) {
      this.name(name);
      this.spec(spec);
      return this;
   }

   public NFDFilterItem set(NFDFilterItem src) {
      MemoryUtil.memCopy(src.address(), this.address(), SIZEOF);
      return this;
   }

   public static NFDFilterItem malloc() {
      return new NFDFilterItem(MemoryUtil.nmemAllocChecked(SIZEOF), null);
   }

   public static NFDFilterItem calloc() {
      return new NFDFilterItem(MemoryUtil.nmemCallocChecked(1L, SIZEOF), null);
   }

   public static NFDFilterItem create() {
      ByteBuffer container = BufferUtils.createByteBuffer(SIZEOF);
      return new NFDFilterItem(MemoryUtil.memAddress(container), container);
   }

   public static NFDFilterItem create(long address) {
      return new NFDFilterItem(address, null);
   }

   @Nullable
   public static NFDFilterItem createSafe(long address) {
      return address == 0L ? null : new NFDFilterItem(address, null);
   }

   public static NFDFilterItem.Buffer malloc(int capacity) {
      return new NFDFilterItem.Buffer(MemoryUtil.nmemAllocChecked(__checkMalloc(capacity, SIZEOF)), capacity);
   }

   public static NFDFilterItem.Buffer calloc(int capacity) {
      return new NFDFilterItem.Buffer(MemoryUtil.nmemCallocChecked(capacity, SIZEOF), capacity);
   }

   public static NFDFilterItem.Buffer create(int capacity) {
      ByteBuffer container = __create(capacity, SIZEOF);
      return new NFDFilterItem.Buffer(MemoryUtil.memAddress(container), container, -1, 0, capacity, capacity);
   }

   public static NFDFilterItem.Buffer create(long address, int capacity) {
      return new NFDFilterItem.Buffer(address, capacity);
   }

   @Nullable
   public static NFDFilterItem.Buffer createSafe(long address, int capacity) {
      return address == 0L ? null : new NFDFilterItem.Buffer(address, capacity);
   }

   public static NFDFilterItem malloc(MemoryStack stack) {
      return new NFDFilterItem(stack.nmalloc(ALIGNOF, SIZEOF), null);
   }

   public static NFDFilterItem calloc(MemoryStack stack) {
      return new NFDFilterItem(stack.ncalloc(ALIGNOF, 1, SIZEOF), null);
   }

   public static NFDFilterItem.Buffer malloc(int capacity, MemoryStack stack) {
      return new NFDFilterItem.Buffer(stack.nmalloc(ALIGNOF, capacity * SIZEOF), capacity);
   }

   public static NFDFilterItem.Buffer calloc(int capacity, MemoryStack stack) {
      return new NFDFilterItem.Buffer(stack.ncalloc(ALIGNOF, capacity, SIZEOF), capacity);
   }

   public static ByteBuffer nname(long struct) {
      return MemoryUtil.memByteBufferNT1(MemoryUtil.memGetAddress(struct + NAME));
   }

   public static String nnameString(long struct) {
      return MemoryUtil.memUTF8(MemoryUtil.memGetAddress(struct + NAME));
   }

   public static ByteBuffer nspec(long struct) {
      return MemoryUtil.memByteBufferNT1(MemoryUtil.memGetAddress(struct + SPEC));
   }

   public static String nspecString(long struct) {
      return MemoryUtil.memUTF8(MemoryUtil.memGetAddress(struct + SPEC));
   }

   public static void nname(long struct, ByteBuffer value) {
      if (Checks.CHECKS) {
         Checks.checkNT1(value);
      }

      MemoryUtil.memPutAddress(struct + NAME, MemoryUtil.memAddress(value));
   }

   public static void nspec(long struct, ByteBuffer value) {
      if (Checks.CHECKS) {
         Checks.checkNT1(value);
      }

      MemoryUtil.memPutAddress(struct + SPEC, MemoryUtil.memAddress(value));
   }

   public static void validate(long struct) {
      Checks.check(MemoryUtil.memGetAddress(struct + NAME));
      Checks.check(MemoryUtil.memGetAddress(struct + SPEC));
   }

   static {
      Layout layout = __struct(new Member[]{__member(POINTER_SIZE), __member(POINTER_SIZE)});
      SIZEOF = layout.getSize();
      ALIGNOF = layout.getAlignment();
      NAME = layout.offsetof(0);
      SPEC = layout.offsetof(1);
   }

   public static class Buffer extends StructBuffer<NFDFilterItem, NFDFilterItem.Buffer> implements NativeResource {
      private static final NFDFilterItem ELEMENT_FACTORY = NFDFilterItem.create(-1L);

      public Buffer(ByteBuffer container) {
         super(container, container.remaining() / NFDFilterItem.SIZEOF);
      }

      public Buffer(long address, int cap) {
         super(address, null, -1, 0, cap, cap);
      }

      Buffer(long address, @Nullable ByteBuffer container, int mark, int pos, int lim, int cap) {
         super(address, container, mark, pos, lim, cap);
      }

      protected NFDFilterItem.Buffer self() {
         return this;
      }

      protected NFDFilterItem getElementFactory() {
         return ELEMENT_FACTORY;
      }

      @NativeType("nfdchar_t const *")
      public ByteBuffer name() {
         return NFDFilterItem.nname(this.address());
      }

      @NativeType("nfdchar_t const *")
      public String nameString() {
         return NFDFilterItem.nnameString(this.address());
      }

      @NativeType("nfdchar_t const *")
      public ByteBuffer spec() {
         return NFDFilterItem.nspec(this.address());
      }

      @NativeType("nfdchar_t const *")
      public String specString() {
         return NFDFilterItem.nspecString(this.address());
      }

      public NFDFilterItem.Buffer name(@NativeType("nfdchar_t const *") ByteBuffer value) {
         NFDFilterItem.nname(this.address(), value);
         return this;
      }

      public NFDFilterItem.Buffer spec(@NativeType("nfdchar_t const *") ByteBuffer value) {
         NFDFilterItem.nspec(this.address(), value);
         return this;
      }
   }
}

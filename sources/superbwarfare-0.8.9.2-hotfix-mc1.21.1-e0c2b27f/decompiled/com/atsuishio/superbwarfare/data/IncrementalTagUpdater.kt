package com.atsuishio.superbwarfare.data

import io.netty.buffer.Unpooled
import it.unimi.dsi.fastutil.ints.IntList
import java.io.DataInput
import java.io.DataOutput
import java.util.ArrayList
import java.util.Arrays
import java.util.SortedSet
import kotlin.enums.EnumEntries
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.IntTag
import net.minecraft.nbt.ListTag
import net.minecraft.nbt.NbtAccounter
import net.minecraft.nbt.Tag
import net.minecraft.nbt.TagTypes
import net.minecraft.network.FriendlyByteBuf

@SourceDebugExtension(["SMAP\nIncrementalTagUpdater.kt\nKotlin\n*S Kotlin\n*F\n+ 1 IncrementalTagUpdater.kt\ncom/atsuishio/superbwarfare/data/IncrementalTagUpdater\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,411:1\n1869#2,2:412\n1869#2,2:414\n1056#2:416\n1869#2,2:417\n1869#2,2:419\n*S KotlinDebug\n*F\n+ 1 IncrementalTagUpdater.kt\ncom/atsuishio/superbwarfare/data/IncrementalTagUpdater\n*L\n210#1:412,2\n217#1:414,2\n256#1:416\n256#1:417,2\n266#1:419,2\n*E\n"])
public object IncrementalTagUpdater {
   public fun test() {
      val var2: Array<java.util.List> = arrayOfNulls(11)
      var var3: CompoundTag = CompoundTag()
      var3.putInt("aaa", 114)
      var3.putInt("bbb", 114)
      val var26: CompoundTag = CompoundTag()
      var26.putInt("aaa", 114)
      var26.putInt("bbb", 114)
      var2[0] = this.compare(var3, var26)
      var3 = CompoundTag()
      var3.putInt("aaa", 114)
      var3.putInt("bbb", 114)
      val var28: CompoundTag = CompoundTag()
      var28.putInt("aaa", 114)
      var28.putInt("bbb", 514)
      var2[1] = this.compare(var3, var28)
      var3 = CompoundTag()
      var3.putInt("aaa", 114)
      val var30: CompoundTag = CompoundTag()
      var30.putInt("aaa", 114)
      var30.putInt("bbb", 514)
      var2[2] = this.compare(var3, var30)
      var3 = CompoundTag()
      var3.putInt("aaa", 114)
      val var32: CompoundTag = CompoundTag()
      var32.putInt("aaa", 514)
      var32.putInt("bbb", 1919)
      var2[3] = this.compare(var3, var32)
      var3 = CompoundTag()
      var3.putInt("aaa", 114)
      var3.putInt("bbb", 514)
      val var34: CompoundTag = CompoundTag()
      var34.putInt("aaa", 114)
      var2[4] = this.compare(var3, var34)
      var3 = CompoundTag()
      var3.putInt("aaa", 114)
      val var36: CompoundTag = CompoundTag()
      var var6: CompoundTag = CompoundTag()
      var6.putInt("bbb", 114)
      var36.put("aaa", var6 as Tag)
      var2[5] = this.compare(var3, var36)
      var3 = CompoundTag()
      var6 = CompoundTag()
      var6.putInt("bbb", 514)
      var3.put("aaa", var6 as Tag)
      val var38: CompoundTag = CompoundTag()
      var6 = CompoundTag()
      var6.putInt("bbb", 114)
      var38.put("aaa", var6 as Tag)
      var2[6] = this.compare(var3, var38)
      var3 = CompoundTag()
      var6 = CompoundTag()
      var6.putInt("bbb", 514)
      var3.put("aaa", var6 as Tag)
      val var40: CompoundTag = CompoundTag()
      var6 = CompoundTag()
      var6.putString("bbb", "diffType")
      var40.put("aaa", var6 as Tag)
      var2[7] = this.compare(var3, var40)
      var3 = CompoundTag()
      var6 = CompoundTag()
      var6.putInt("bbb", 514)
      var3.put("aaa", var6 as Tag)
      val var10005: CompoundTag = CompoundTag()
      val var10006: IncrementalTagUpdater.Operation = IncrementalTagUpdater.Operation.ADD
      val var10007: ArrayDeque = ArrayDeque()
      val var42: CompoundTag = CompoundTag()
      var42.putInt("bbb", 514)
      var2[8] = this.compare(var3, this.updateTag(var10005, CollectionsKt.listOf(IncrementalTagUpdater.Patch(var10006, var10007, "aaa", var42 as Tag))))
      var3 = CompoundTag()
      var3.putInt("aaa", 1)
      var3.putInt("bbb", 2)
      var3.putInt("ddd", 4)
      val var44: CompoundTag = CompoundTag()
      var44.putInt("aaa", 1)
      var44.putInt("bbb", 2)
      var44.putInt("ccc", 3)
      var44.putInt("ddd", 4)
      var2[9] = this.compare(
         var3,
         this.updateTag(
            var44,
            CollectionsKt.listOf(IncrementalTagUpdater.Patch(IncrementalTagUpdater.Operation.REMOVE, ArrayDeque(CollectionsKt.listOf(2)), null, null, 12, null))
         )
      )
      var3 = CompoundTag()
      var3.putInt("aaa", 1)
      var3.putInt("bbb", 514)
      val var46: CompoundTag = CompoundTag()
      var46.putInt("aaa", 1)
      var46.putInt("bbb", 2)
      var2[10] = this.compare(
         var3,
         this.updateTag(
            var46,
            CollectionsKt.listOf(
               IncrementalTagUpdater.Patch(
                  IncrementalTagUpdater.Operation.UPDATE, ArrayDeque(CollectionsKt.listOf(1)), null, IntTag.valueOf(514) as Tag, 4, null
               )
            )
         )
      )
      System.out.println(CollectionsKt.listOf(var2))
      test$testPatchSerialize({ 
         val var10000: IncrementalTagUpdater.Operation = IncrementalTagUpdater.Operation.ADD
         val var0: CompoundTag = CompoundTag()
         var0.putInt("bbb", 514)
         IncrementalTagUpdater.TagPatch(CollectionsKt.listOf(IncrementalTagUpdater.Patch(var10000, null, "aaa", var0 as Tag, 2, null)))
      })
      test$testPatchSerialize(
         { 
            IncrementalTagUpdater.TagPatch(
               CollectionsKt.listOf(
                  IncrementalTagUpdater.Patch(
                     IncrementalTagUpdater.Operation.UPDATE, ArrayDeque(CollectionsKt.listOf(11)), null, IntTag.valueOf(114) as Tag, 4, null
                  )
               )
            )
         }
      )
      test$testPatchSerialize({ 
         val var10000: IncrementalTagUpdater.Operation = IncrementalTagUpdater.Operation.UPDATE
         val var10001: ArrayDeque = ArrayDeque(CollectionsKt.listOf(11))
         val var0: ListTag = ListTag()
         var0.add(IntTag.valueOf(114))
         var0.add(IntTag.valueOf(514))
         var0.add(IntTag.valueOf(1919))
         IncrementalTagUpdater.TagPatch(CollectionsKt.listOf(IncrementalTagUpdater.Patch(var10000, var10001, null, var0 as Tag, 4, null)))
      })
      test$testPatchSerialize(
         { 
            IncrementalTagUpdater.TagPatch(
               CollectionsKt.listOf(
                  IncrementalTagUpdater.Patch(IncrementalTagUpdater.Operation.REMOVE, ArrayDeque(CollectionsKt.listOf(11)), null, null, 12, null)
               )
            )
         }
      )
   }

   public fun compare(oldTag: CompoundTag, newTag: CompoundTag): List<com.atsuishio.superbwarfare.data.IncrementalTagUpdater.Patch> {
      val var3: java.util.List = ArrayList()
      INSTANCE.recursiveCompare(ArrayDeque(), var3, oldTag, newTag)
      return CollectionsKt.toList(var3)
   }

   private fun recursiveCompare(
      path: ArrayDeque<Int>,
      diffList: MutableList<com.atsuishio.superbwarfare.data.IncrementalTagUpdater.Patch>,
      oldTag: CompoundTag,
      newTag: CompoundTag
   ) {
      var var10000: java.util.Set = oldTag.getAllKeys()
      val sortedOldKeys: SortedSet = CollectionsKt.toSortedSet(var10000)
      var10000 = newTag.getAllKeys()
      val sortedNewKeys: SortedSet = CollectionsKt.toSortedSet(var10000)

      for (`$i$f$forEach` in sortedNewKeys) {
         val var25: Tag = newTag.get(`$i$f$forEach`)
         val var26: Tag = oldTag.get(`$i$f$forEach`)
         if (var26 != null && !(var26 == var25)) {
            (path as java.util.Collection).add(CollectionsKt.indexOf(sortedNewKeys, `$i$f$forEach`))
            if (var25 is CompoundTag) {
               if (var26 is CompoundTag) {
                  this.recursiveCompare(path, diffList, var26 as CompoundTag, var25 as CompoundTag)
               } else {
                  diffList.add(
                     IncrementalTagUpdater.Patch(IncrementalTagUpdater.Operation.UPDATE, ArrayDeque(path as java.util.Collection), null, var25, 4, null)
                  )
               }
            } else {
               diffList.add(IncrementalTagUpdater.Patch(IncrementalTagUpdater.Operation.UPDATE, ArrayDeque(path as java.util.Collection), null, var25, 4, null))
            }

            path.removeLast()
         }
      }

      for (var20 in SetsKt.minus(sortedOldKeys, sortedNewKeys)) {
         (path as java.util.Collection).add(CollectionsKt.indexOf(sortedOldKeys, var20 as java.lang.String))
         diffList.add(IncrementalTagUpdater.Patch(IncrementalTagUpdater.Operation.REMOVE, ArrayDeque(path as java.util.Collection), null, null, 12, null))
         path.removeLast()
      }

      for (var21 in SetsKt.minus(sortedNewKeys, sortedOldKeys)) {
         val var22: java.lang.String = var21 as java.lang.String
         val var27: Tag = newTag.get(var21 as java.lang.String)
         diffList.add(IncrementalTagUpdater.Patch(IncrementalTagUpdater.Operation.ADD, ArrayDeque(path as java.util.Collection), var22, var27))
      }
   }

   public fun updateTag(tag: CompoundTag, patches: List<com.atsuishio.superbwarfare.data.IncrementalTagUpdater.Patch>): CompoundTag {
      for (`element$iv` in CollectionsKt.sortedWith(patches, IncrementalTagUpdater$updateTag$$inlined$sortedBy$1())) {
         updateTag$applyPatch(tag, `element$iv` as IncrementalTagUpdater.Patch)
      }

      return tag
   }

   public fun FriendlyByteBuf.writeTagPatch(patch: com.atsuishio.superbwarfare.data.IncrementalTagUpdater.TagPatch) {
      `$this$writeTagPatch`.writeVarInt(patch.patches.size())

      for (`element$iv` in patch.patches) {
         val it: IncrementalTagUpdater.Patch = `element$iv` as IncrementalTagUpdater.Patch
         `$this$writeTagPatch`.writeByte((`element$iv` as IncrementalTagUpdater.Patch).operation.ordinal())
         val tag: IntArray = CollectionsKt.toIntArray(it.path as java.util.Collection)
         `$this$writeTagPatch`.writeIntIdList(IntList.of(Arrays.copyOf(tag, tag.length)))
         if (it.operation === IncrementalTagUpdater.Operation.ADD) {
            val var10001: java.lang.String = it.name
            `$this$writeTagPatch`.writeUtf(var10001)
         }

         if (it.operation != IncrementalTagUpdater.Operation.REMOVE) {
            val var10000: Tag = it.value
            `$this$writeTagPatch`.writeByte(var10000.getId())
            var10000.write(IncrementalTagUpdater.ByteBufWrapper(`$this$writeTagPatch`))
         }
      }
   }

   public fun FriendlyByteBuf.readTagPatch(): com.atsuishio.superbwarfare.data.IncrementalTagUpdater.TagPatch {
      val size: Int = `$this$readTagPatch`.readVarInt()
      val var3: java.util.List = CollectionsKt.createListBuilder()
      val `$this$readTagPatch_u24lambda_u2441`: java.util.List = var3

      repeat(size) { var6 ->
         val op: IncrementalTagUpdater.Operation = IncrementalTagUpdater.Operation.getEntries().get(`$this$readTagPatch`.readByte()) as IncrementalTagUpdater.Operation
         val path: IntList = `$this$readTagPatch`.readIntIdList()
         var name: java.lang.String = null
         var tag: Tag = null
         if (op === IncrementalTagUpdater.Operation.ADD) {
            name = `$this$readTagPatch`.readUtf()
         }

         if (op != IncrementalTagUpdater.Operation.REMOVE) {
            tag = TagTypes.getType(`$this$readTagPatch`.readByte())
               .load(IncrementalTagUpdater.ByteBufWrapper(`$this$readTagPatch`), NbtAccounter.unlimitedHeap())
            }

         `$this$readTagPatch_u24lambda_u2441`.add(IncrementalTagUpdater.Patch(op, ArrayDeque(path as java.util.Collection), name, tag))
      }

      return IncrementalTagUpdater.TagPatch(CollectionsKt.build(var3))
   }

   @JvmStatic
   fun `test$testPatchSerialize`(generatePatch: () -> IncrementalTagUpdater.TagPatch) {
      val buf: FriendlyByteBuf = FriendlyByteBuf(Unpooled.buffer())
      val originalPatch: IncrementalTagUpdater.TagPatch = generatePatch() as IncrementalTagUpdater.TagPatch
      INSTANCE.writeTagPatch(buf, originalPatch)
      if (!(INSTANCE.readTagPatch(FriendlyByteBuf(buf.copy())) == originalPatch)) {
         throw IllegalArgumentException("Failed requirement.".toString())
      }
   }

   private class ByteBufWrapper(buf: FriendlyByteBuf) : DataInput, DataOutput {
      public final val buf: FriendlyByteBuf

      init {
         this.buf = buf
      }

      public override fun readFully(b: ByteArray) {
         val var2: Int = b.length

         repeat(var2) { var3 ->
            b[var3] = this.readByte()
         }
      }

      public override fun readFully(b: ByteArray, off: Int, len: Int) {
         repeat(len) { var4 ->
            b[var4 + off] = this.readByte()
         }
      }

      public override fun skipBytes(n: Int): Int {
         this.buf.skipBytes(n)
         return n
      }

      public override fun readBoolean(): Boolean {
         return this.buf.readBoolean()
      }

      public override fun readByte(): Byte {
         return this.buf.readByte()
      }

      public override fun readUnsignedByte(): Int {
         return this.buf.readUnsignedByte()
      }

      public override fun readShort(): Short {
         return this.buf.readShort()
      }

      public override fun readUnsignedShort(): Int {
         return this.buf.readUnsignedShort()
      }

      public override fun readChar(): Char {
         return this.buf.readChar()
      }

      public override fun readInt(): Int {
         return this.buf.readVarInt()
      }

      public override fun readLong(): Long {
         return this.buf.readVarLong()
      }

      public override fun readFloat(): Float {
         return this.buf.readFloat()
      }

      public override fun readDouble(): Double {
         return this.buf.readDouble()
      }

      public override fun readLine(): String {
         throw IllegalStateException("unsupported operation!".toString())
      }

      public override fun readUTF(): String {
         val var10000: java.lang.String = this.buf.readUtf()
         return var10000
      }

      public override fun write(b: Int) {
         this.buf.writeVarInt(b)
      }

      public override fun write(b: ByteArray) {
         this.buf.writeByteArray(b)
      }

      public override fun write(b: ByteArray, off: Int, len: Int) {
         this.buf.writeByteArray(CollectionsKt.toByteArray(ArraysKt.slice(b, RangesKt.until(off, off + len))))
      }

      public override fun writeBoolean(v: Boolean) {
         this.buf.writeBoolean(v)
      }

      public override fun writeByte(v: Int) {
         this.buf.writeByte(v)
      }

      public override fun writeShort(v: Int) {
         this.buf.writeShort(v)
      }

      public override fun writeChar(v: Int) {
         this.buf.writeChar(v)
      }

      public override fun writeInt(v: Int) {
         this.buf.writeVarInt(v)
      }

      public override fun writeLong(v: Long) {
         this.buf.writeVarLong(v)
      }

      public override fun writeFloat(v: Float) {
         this.buf.writeFloat(v)
      }

      public override fun writeDouble(v: Double) {
         this.buf.writeDouble(v)
      }

      public override fun writeBytes(s: String) {
         this.writeUTF(s)
      }

      public override fun writeChars(s: String) {
         this.writeUTF(s)
      }

      public override fun writeUTF(s: String) {
         this.buf.writeUtf(s)
      }
   }

   public enum class Operation {
      UPDATE,
      REMOVE,
      ADD;

      @JvmStatic
      fun getEntries(): EnumEntries<IncrementalTagUpdater.Operation> {
         $ENTRIES
      }
   }

   public data class Patch(operation: com.atsuishio.superbwarfare.data.IncrementalTagUpdater.Operation,
      path: ArrayDeque<Int> = ArrayDeque(),
      name: String? = null,
      value: Tag? = null
   ) {
      public final val operation: com.atsuishio.superbwarfare.data.IncrementalTagUpdater.Operation
      public final val path: ArrayDeque<Int>
      public final val name: String?
      public final val value: Tag?

      init {
         this.operation = operation
         this.path = path
         this.name = name
         this.value = value
      }

      public operator fun component1(): com.atsuishio.superbwarfare.data.IncrementalTagUpdater.Operation {
         return this.operation
      }

      public operator fun component2(): ArrayDeque<Int> {
         return this.path
      }

      public operator fun component3(): String? {
         return this.name
      }

      public operator fun component4(): Tag? {
         return this.value
      }

      public fun copy(
         operation: com.atsuishio.superbwarfare.data.IncrementalTagUpdater.Operation = this.operation,
         path: ArrayDeque<Int> = this.path,
         name: String? = this.name,
         value: Tag? = this.value
      ): com.atsuishio.superbwarfare.data.IncrementalTagUpdater.Patch {
         return IncrementalTagUpdater.Patch(operation, path, name, value)
      }

      public override fun toString(): String {
         return "Patch(operation=${this.operation}, path=${this.path}, name=${this.name}, value=${this.value})"
      }

      public override fun hashCode(): Int {
         return ((this.operation.hashCode() * 31 + this.path.hashCode()) * 31 + (if (this.name == null) 0 else this.name.hashCode())) * 31
            + (if (this.value == null) 0 else this.value.hashCode())
         }

      public override operator fun equals(other: Any?): Boolean {
         label40@
         if (this === other) {
            return true
         } else {
            return other is IncrementalTagUpdater.Patch
               && this.operation === (other as IncrementalTagUpdater.Patch).operation
               && this.path == (other as IncrementalTagUpdater.Patch).path
               && this.name == (other as IncrementalTagUpdater.Patch).name
               && this.value == (other as IncrementalTagUpdater.Patch).value
            }
      }
   }

   public data class TagPatch(patches: List<com.atsuishio.superbwarfare.data.IncrementalTagUpdater.Patch>) {
      public final val patches: List<com.atsuishio.superbwarfare.data.IncrementalTagUpdater.Patch>

      init {
         this.patches = patches
      }

      public operator fun component1(): List<com.atsuishio.superbwarfare.data.IncrementalTagUpdater.Patch> {
         return this.patches
      }

      public fun copy(patches: List<com.atsuishio.superbwarfare.data.IncrementalTagUpdater.Patch> = this.patches): com.atsuishio.superbwarfare.data.IncrementalTagUpdater.TagPatch {
         return IncrementalTagUpdater.TagPatch(patches)
      }

      public override fun toString(): String {
         return "TagPatch(patches=${this.patches})"
      }

      public override fun hashCode(): Int {
         return this.patches.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         label22@
         if (this === other) {
            return true
         } else {
            return other is IncrementalTagUpdater.TagPatch && this.patches == (other as IncrementalTagUpdater.TagPatch).patches
         }
      }
   }
}

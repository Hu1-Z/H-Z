package com.atsuishio.superbwarfare.block.property

import kotlin.enums.EnumEntries
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.Vec3i
import net.minecraft.util.StringRepresentable

public enum class BlockPart(partName: String, x: Int, y: Int, z: Int) : StringRepresentable {
   FLB("flb", 0, 0, 0),
   FRB("frb", 0, 0, 1),
   FLU("flu", 0, 1, 0),
   FRU("fru", 0, 1, 1),
   BLB("blb", 1, 0, 0),
   BRB("brb", 1, 0, 1),
   BLU("blu", 1, 1, 0),
   BRU("bru", 1, 1, 1);

   private final val partName: String
   public final val x: Int
   public final val y: Int
   public final val z: Int

   init {
      this.partName = partName
      this.x = x
      this.y = y
      this.z = z
   }

   public fun relative(pos: BlockPos, direction: Direction): BlockPos {
      val var10000: BlockPos = BlockPos
var var10002: BlockPos
      when (BlockPart.WhenMappings.$EnumSwitchMapping$0[direction.ordinal()]) {
         1, 2, 3 -> var10002 = pos.offset(this.x, this.y, this.z)
         4 -> var10002 = pos.offset(-this.z, this.y, this.x)
         5 -> var10002 = pos.offset(-this.x, this.y, -this.z)
         6 -> var10002 = pos.offset(this.z, this.y, -this.x)
         else -> throw NoWhenBranchMatchedException()
      }

      var10000./* $VF: Unable to resugar constructor */<init>(var10002 as Vec3i)
      return var10000
   }

   public fun relativeNegative(pos: BlockPos, direction: Direction): BlockPos {
      val var10000: BlockPos = BlockPos
var var10002: BlockPos
      when (BlockPart.WhenMappings.$EnumSwitchMapping$0[direction.ordinal()]) {
         1, 2, 3 -> var10002 = pos.offset(-this.x, -this.y, -this.z)
         4 -> var10002 = pos.offset(this.z, -this.y, -this.x)
         5 -> var10002 = pos.offset(this.x, -this.y, this.z)
         6 -> var10002 = pos.offset(-this.z, -this.y, this.x)
         else -> throw NoWhenBranchMatchedException()
      }

      var10000./* $VF: Unable to resugar constructor */<init>(var10002 as Vec3i)
      return var10000
   }

   public override fun toString(): String {
      return this.partName
   }

   public open fun getSerializedName(): String {
      return this.partName
   }

   @JvmStatic
   fun getEntries(): EnumEntries<BlockPart> {
      $ENTRIES
   }
}

package com.atsuishio.superbwarfare.tools

import com.atsuishio.superbwarfare.entity.OBBEntity
import com.atsuishio.superbwarfare.tools.OBB.Part##Lambda_0_162
import com.google.gson.annotations.SerializedName
import java.util.Optional
import kotlin.enums.EnumEntries
import kotlin.jvm.internal.SourceDebugExtension
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import org.jetbrains.annotations.NotNull
import org.joml.Intersectiond
import org.joml.Math
import org.joml.Quaterniond
import org.joml.Quaterniondc
import org.joml.Vector2d
import org.joml.Vector3d
import org.joml.Vector3dc

@SourceDebugExtension(["SMAP\nOBB.kt\nKotlin\n*S Kotlin\n*F\n+ 1 OBB.kt\ncom/atsuishio/superbwarfare/tools/OBB\n+ 2 ArraysJVM.kt\nkotlin/collections/ArraysKt__ArraysJVMKt\n*L\n1#1,940:1\n37#2,2:941\n*S KotlinDebug\n*F\n+ 1 OBB.kt\ncom/atsuishio/superbwarfare/tools/OBB\n*L\n241#1:941,2\n*E\n"])
@JvmRecord
public data class OBB(center: Vector3d, extents: Vector3d, rotation: Quaterniond, part: com.atsuishio.superbwarfare.tools.OBB.Part) : Record {
   @JvmField
   @NotNull
   public final val center: Vector3d

   public final val extents: Vector3d
   public final val rotation: Quaterniond

   @JvmField
   @NotNull
   public final val part: com.atsuishio.superbwarfare.tools.OBB.Part

   init {
      this.center = center
      this.extents = extents
      this.rotation = rotation
      this.part = part
   }

   public fun setCenter(center: Vector3d?) {
      this.center.set(center as Vector3dc)
   }

   public fun setExtents(extents: Vector3d?) {
      this.extents.set(extents as Vector3dc)
   }

   public fun updateRotation(rotation: Quaterniond?) {
      this.rotation.set(rotation as Quaterniondc)
   }

   public fun getAxesInto(out: Array<Vector3d>) {
      out[0].set(1.0, 0.0, 0.0)
      this.rotation.transform(out[0])
      out[1].set(0.0, 1.0, 0.0)
      this.rotation.transform(out[1])
      out[2].set(0.0, 0.0, 1.0)
      this.rotation.transform(out[2])
   }

   public fun getAxes(): Array<Vector3d> {
      val out: Array<Vector3d> = arrayOf(Vector3d(), Vector3d(), Vector3d())
      this.getAxesInto(out)
      return out
   }

   public fun getEmbeddingFace(vec3: Vec3): Int {
      val axes: Array<Vector3d> = AXES_A.get()
      this.getAxesInto(axes)
      val rel: Vector3d = Companion.vec3ToVector3d(vec3).sub(this.center as Vector3dc)
      val projX: Double = Math.abs(rel.dot(axes[0] as Vector3dc))
      val projY: Double = Math.abs(rel.dot(axes[1] as Vector3dc))
      val projZ: Double = Math.abs(rel.dot(axes[2] as Vector3dc))
      var min: Double = java.lang.Double.MAX_VALUE
      var index: Int = 0
      val dx: Double = this.extents.x - projX
      val dy: Double = this.extents.y - projY
      val dz: Double = this.extents.z - projZ
      if (dx < java.lang.Double.MAX_VALUE) {
         min = dx
         index = 1
      }

      if (dy < min) {
         min = dy
         index = 2
      }

      if (dz < min) {
         index = 3
      }

      return index * (if (rel.dot(axes[index - 1] as Vector3dc) < 0.0) -1 else 1)
   }

   public fun getEmbeddingDepth(vec3: Vec3): Double {
      val axes: Array<Vector3d> = AXES_A.get()
      this.getAxesInto(axes)
      val rel: Vector3d = Companion.vec3ToVector3d(vec3).sub(this.center as Vector3dc)
      val projX: Double = Math.abs(rel.dot(axes[0] as Vector3dc))
      val projY: Double = Math.abs(rel.dot(axes[1] as Vector3dc))
      val projZ: Double = Math.abs(rel.dot(axes[2] as Vector3dc))
      val dx: Double = this.extents.x - projX
      val dy: Double = this.extents.y - projY
      val dz: Double = this.extents.z - projZ
      var minDepth: Double = java.lang.Double.MAX_VALUE
      if (Math.abs(dx) < Math.abs(java.lang.Double.MAX_VALUE)) {
         minDepth = dx
      }

      if (Math.abs(dy) < Math.abs(minDepth)) {
         minDepth = dy
      }

      if (Math.abs(dz) < Math.abs(minDepth)) {
         minDepth = dz
      }

      return minDepth
   }

   public fun getVertices(): Array<Vector3d> {
      val vertices: Array<Vector3d> = arrayOfNulls(8)
      val localVertices: Array<Vector3d> = arrayOf(
         Vector3d(-this.extents.x, -this.extents.y, -this.extents.z),
         Vector3d(this.extents.x, -this.extents.y, -this.extents.z),
         Vector3d(this.extents.x, this.extents.y, -this.extents.z),
         Vector3d(-this.extents.x, this.extents.y, -this.extents.z),
         Vector3d(-this.extents.x, -this.extents.y, this.extents.z),
         Vector3d(this.extents.x, -this.extents.y, this.extents.z),
         Vector3d(this.extents.x, this.extents.y, this.extents.z),
         Vector3d(-this.extents.x, this.extents.y, this.extents.z)
      )

      repeat(7) { var6 ->
         val `$i$f$toTypedArray`: Vector3d = localVertices[var6]
         localVertices[var6].rotate(this.rotation as Quaterniondc)
         `$i$f$toTypedArray`.add(this.center as Vector3dc)
         vertices[var6] = `$i$f$toTypedArray`
      }

      return ArraysKt.filterNotNull(vertices).toArray(arrayOfNulls(0))
   }

   public fun clip(pFrom: Vector3d, pTo: Vector3d): Optional<Vector3d> {
      val axes: Array<Vector3d> = AXES_A.get()
      this.getAxesInto(axes)
      val localFrom: Vector3d = this.worldToLocal(pFrom, axes)
      val dir: Vector3d = Vector3d(this.worldToLocal(pTo, axes) as Vector3dc).sub(localFrom as Vector3dc)
      var tEnter: Double = 0.0
      var tExit: Double = 1.0

      repeat(2) { localHit ->
         val min: Double = -this.extents.get(localHit)
         val max: Double = this.extents.get(localHit)
         val origin: Double = localFrom.get(localHit)
         val direction: Double = dir.get(localHit)
         if (Math.abs(direction) < 1.0E-7F) {
            if (!(min <= origin) || !(origin <= max)) {
               val var10000: Optional = Optional.empty()
               return var10000
            }
         } else {
            val tNear: Double = Math.min((min - origin) / direction, (max - origin) / direction)
            val tFar: Double = Math.max((min - origin) / direction, (max - origin) / direction)
            if (tNear > tEnter) {
               tEnter = tNear
            }

            if (tFar < tExit) {
               tExit = tFar
            }

            if (tEnter > tExit) {
               val var29: Optional = Optional.empty()
               return var29
            }
         }
      }

      val var28: Vector3d = Vector3d(dir as Vector3dc).mul(tEnter).add(localFrom as Vector3dc)
      val var30: Optional = Optional.of(this.localToWorld(var28, axes))
      return var30
   }

   private fun worldToLocal(worldPoint: Vector3d, axes: Array<Vector3d>): Vector3d {
      val rel: Vector3d = Vector3d(worldPoint as Vector3dc).sub(this.center as Vector3dc)
      return Vector3d(rel.dot(axes[0] as Vector3dc), rel.dot(axes[1] as Vector3dc), rel.dot(axes[2] as Vector3dc))
   }

   private fun localToWorld(localPoint: Vector3d, axes: Array<Vector3d>): Vector3d {
      val result: Vector3d = Vector3d(this.center as Vector3dc)
      result.add(axes[0].mul(localPoint.x, Vector3d()) as Vector3dc)
      result.add(axes[1].mul(localPoint.y, Vector3d()) as Vector3dc)
      result.add(axes[2].mul(localPoint.z, Vector3d()) as Vector3dc)
      return result
   }

   public fun inflate(amount: Double): OBB {
      val var10002: Vector3d = this.center
      val var10003: Vector3d = Vector3d(this.extents as Vector3dc).add(amount, amount, amount)
      return OBB(var10002, var10003, this.rotation, this.part)
   }

   public fun inflate(x: Double, y: Double, z: Double): OBB {
      val var10002: Vector3d = this.center
      val var10003: Vector3d = Vector3d(this.extents as Vector3dc).add(x, y, z)
      return OBB(var10002, var10003, this.rotation, this.part)
   }

   public fun move(vec3: Vec3): OBB {
      return OBB(Vector3d(this.center.x + vec3.x, this.center.y + vec3.y, this.center.z + vec3.z), this.extents, this.rotation, this.part)
   }

   public fun contains(vec3: Vec3): Boolean {
      val axes: Array<Vector3d> = AXES_A.get()
      this.getAxesInto(axes)
      val rel: Vector3d = Companion.vec3ToVector3d(vec3).sub(this.center as Vector3dc)
      return Math.abs(rel.dot(axes[0] as Vector3dc)) <= this.extents.x
         && Math.abs(rel.dot(axes[1] as Vector3dc)) <= this.extents.y
         && Math.abs(rel.dot(axes[2] as Vector3dc)) <= this.extents.z
      }

   public operator fun component1(): Vector3d {
      return this.center
   }

   public operator fun component2(): Vector3d {
      return this.extents
   }

   public operator fun component3(): Quaterniond {
      return this.rotation
   }

   public operator fun component4(): com.atsuishio.superbwarfare.tools.OBB.Part {
      return this.part
   }

   public fun copy(
      center: Vector3d = this.center,
      extents: Vector3d = this.extents,
      rotation: Quaterniond = this.rotation,
      part: com.atsuishio.superbwarfare.tools.OBB.Part = this.part
   ): OBB {
      return OBB(center, extents, rotation, part)
   }

   public override fun toString(): String {
      return "OBB(center=${this.center}, extents=${this.extents}, rotation=${this.rotation}, part=${this.part})"
   }

   public override fun hashCode(): Int {
      return ((this.center.hashCode() * 31 + this.extents.hashCode()) * 31 + this.rotation.hashCode()) * 31 + this.part.hashCode()
   }

   public override operator fun equals(other: Any?): Boolean {
      label40@
      if (this === other) {
         return true
      } else {
         return other is OBB
            && this.center == (other as OBB).center
            && this.extents == (other as OBB).extents
            && this.rotation == (other as OBB).rotation
            && this.part === (other as OBB).part
         }
   }

   @JvmStatic
   fun {
      var var10000: ThreadLocal = ThreadLocal.withInitial({ 
         arrayOf(Vector3d(), Vector3d(), Vector3d())
      })
      AXES_A = var10000
      var10000 = ThreadLocal.withInitial({ 
         arrayOf(Vector3d(), Vector3d(), Vector3d())
      })
      AXES_B = var10000
   }

   public companion object {
      @JvmField
      @NotNull
      public final val AXES_A: ThreadLocal<Array<Vector3d>>

      @JvmField
      @NotNull
      public final val AXES_B: ThreadLocal<Array<Vector3d>>

      public fun isColliding(obb: OBB, other: OBB): Boolean {
         val axes1: Array<Vector3d> = OBB.AXES_A.get()
         obb.getAxesInto(axes1)
         val axes2: Array<Vector3d> = OBB.AXES_B.get()
         other.getAxesInto(axes2)
         return Intersectiond.testObOb(obb.center, axes1[0], axes1[1], axes1[2], obb.extents, other.center, axes2[0], axes2[1], axes2[2], other.extents)
      }

      public fun isColliding(obb: OBB, aabb: AABB): Boolean {
         val axes: Array<Vector3d> = OBB.AXES_A.get()
         obb.getAxesInto(axes)
         val aabbCenter: Vector3d = Vector3d(aabb.getCenter().x, aabb.getCenter().y, aabb.getCenter().z)
         val aabbHalfExtents: Vector3d = Vector3d(aabb.getXsize() / 2.0, aabb.getYsize() / 2.0, aabb.getZsize() / 2.0)
         return Intersectiond.testObOb(
            obb.center.x,
            obb.center.y,
            obb.center.z,
            axes[0].x,
            axes[0].y,
            axes[0].z,
            axes[1].x,
            axes[1].y,
            axes[1].z,
            axes[2].x,
            axes[2].y,
            axes[2].z,
            obb.extents.x,
            obb.extents.y,
            obb.extents.z,
            aabbCenter.x,
            aabbCenter.y,
            aabbCenter.z,
            1.0,
            0.0,
            0.0,
            0.0,
            1.0,
            0.0,
            0.0,
            0.0,
            1.0,
            aabbHalfExtents.x,
            aabbHalfExtents.y,
            aabbHalfExtents.z
         )
      }

      public fun computeObbAabbMtv(obbCenter: Vector3d, obbAxes: Array<Vector3d>, obbExtents: Vector3d, aabb: AABB): Vector3d? {
         val obbAxis0: Vector3d = obbAxes[0]
         val obbAxis1: Vector3d = obbAxes[1]
         val obbAxis2: Vector3d = obbAxes[2]
         val extX: Double = obbExtents.x
         val extY: Double = obbExtents.y
         val extZ: Double = obbExtents.z
         val aabbCenterX: Double = (aabb.minX + aabb.maxX) * 0.5
         val aabbCenterY: Double = (aabb.minY + aabb.maxY) * 0.5
         val aabbCenterZ: Double = (aabb.minZ + aabb.maxZ) * 0.5
         val aabbHalfX: Double = aabb.getXsize() * 0.5
         val aabbHalfY: Double = aabb.getYsize() * 0.5
         val aabbHalfZ: Double = aabb.getZsize() * 0.5
         val dX: Double = obbCenter.x - aabbCenterX
         val dY: Double = obbCenter.y - aabbCenterY
         val dZ: Double = obbCenter.z - aabbCenterZ
         var minOverlap: Double = 0.0
         minOverlap = java.lang.Double.MAX_VALUE
         var mtvAxisX: Double = 0.0
         var mtvAxisY: Double = 0.0
         var mtvAxisZ: Double = 0.0
         var pushNegative: Boolean = false
         val obbAxesArr: Array<Vector3d> = arrayOf(obbAxis0, obbAxis1, obbAxis2)
         val var70: DoubleArray = doubleArrayOf(extX, extY, extZ)

         repeat(2) { var71 ->
            val a: Vector3d = obbAxesArr[var71]
            val j: Double = obbAxesArr[var71].x
            val axisY: Double = obbAxesArr[var71].y
            val axisZ: Double = a.z
            val centerDist: Double = dX * obbAxesArr[var71].x + dY * a.y + dZ * a.z
            val overlap: Double = var70[var71]
               + (Math.abs(obbAxesArr[var71].x) * aabbHalfX + Math.abs(axisY) * aabbHalfY + Math.abs(axisZ) * aabbHalfZ)
               - Math.abs(centerDist)
               if (overlap < 0.0) {
               return null
            }

            if (overlap < minOverlap) {
               minOverlap = overlap
               mtvAxisX = j
               mtvAxisY = axisY
               mtvAxisZ = axisZ
               pushNegative = centerDist < 0.0
            }
         }

         var var74: OBB.Companion = this
         var axisYx: Double = Math.abs(obbAxis0.x) * extX + Math.abs(obbAxis1.x) * extY + Math.abs(obbAxis2.x) * extZ + aabbHalfX - Math.abs(dX)
         if (axisYx < 0.0) {
            return null
         } else {
            if (axisYx < minOverlap) {
               minOverlap = axisYx
               mtvAxisX = 1.0
               mtvAxisY = 0.0
               mtvAxisZ = 0.0
               pushNegative = dX < 0.0
            }

            var74 = this
            axisYx = Math.abs(obbAxis0.y) * extX + Math.abs(obbAxis1.y) * extY + Math.abs(obbAxis2.y) * extZ + aabbHalfY - Math.abs(dY)
            if (axisYx < 0.0) {
               return null
            } else {
               if (axisYx < minOverlap) {
                  minOverlap = axisYx
                  mtvAxisX = 0.0
                  mtvAxisY = 1.0
                  mtvAxisZ = 0.0
                  pushNegative = dY < 0.0
               }

               var74 = this
               axisYx = Math.abs(obbAxis0.z) * extX + Math.abs(obbAxis1.z) * extY + Math.abs(obbAxis2.z) * extZ + aabbHalfZ - Math.abs(dZ)
               if (axisYx < 0.0) {
                  return null
               } else {
                  if (axisYx < minOverlap) {
                     minOverlap = axisYx
                     mtvAxisX = 0.0
                     mtvAxisY = 0.0
                     mtvAxisZ = 1.0
                     pushNegative = dZ < 0.0
                  }

                  repeat(2) { var72 ->
                     val var77: Vector3d = obbAxesArr[var72]

                     repeat(2) { var81 ->
                        var var84: Double = 0.0
axisYx = 0.0
var axisZx: Double = 0.0
                        when (var81) {
                           0 -> {
                              var84 = 0.0
                              axisYx = var77.z
                              axisZx = -var77.y
                           }
                           1 -> {
                              var84 = -var77.z
                              axisYx = 0.0
                              axisZx = var77.x
                           }
                           else -> {
                              var84 = var77.y
                              axisYx = -var77.x
                              axisZx = 0.0
                           }
                        }

                        val lenSq: Double = var84 * var84 + axisYx * axisYx + axisZx * axisZx
                        if (!(var84 * var84 + axisYx * axisYx + axisZx * axisZx < 1.0E-9)) {
                           val invLen: Double = 1.0 / Math.sqrt(lenSq)
                           val nx: Double = var84 * invLen
                           val ny: Double = axisYx * invLen
                           val nz: Double = axisZx * invLen
                           val centerDistx: Double = dX * nx + dY * ny + dZ * (axisZx * invLen)
                           var obbRadius: Double = 0.0

                           repeat(2) { aabbRadius ->
                              obbRadius += Math.abs(obbAxesArr[aabbRadius].x * nx + obbAxesArr[aabbRadius].y * ny + obbAxesArr[aabbRadius].z * nz)
                                 * var70[aabbRadius]
                              }

                           val overlapx: Double = obbRadius
                              + (Math.abs(nx) * aabbHalfX + Math.abs(ny) * aabbHalfY + Math.abs(nz) * aabbHalfZ)
                              - Math.abs(centerDistx)
                              if (overlapx < 0.0) {
                              return null
                           }

                           if (overlapx < minOverlap) {
                              minOverlap = overlapx
                              mtvAxisX = nx
                              mtvAxisY = ny
                              mtvAxisZ = nz
                              pushNegative = centerDistx < 0.0
                           }
                        }
                     }
                  }

                  return Vector3d(
                     mtvAxisX * (if (pushNegative) -1.0 else 1.0) * minOverlap,
                     mtvAxisY * (if (pushNegative) -1.0 else 1.0) * minOverlap,
                     mtvAxisZ * (if (pushNegative) -1.0 else 1.0) * minOverlap
                  )
               }
            }
         }
      }

      public fun computeObbAabbMtv(obb: OBB, aabb: AABB): Vector3d? {
         return this.computeObbAabbMtv(obb.center, obb.getAxes(), obb.extents, aabb)
      }

      public fun getTranslatedWorldAABB(obb: OBB, axes: Array<Vector3d>, translation: Vec3): AABB {
         val ext: Vector3d = obb.extents
         val halfX: Double = Math.abs(axes[0].x) * ext.x + Math.abs(axes[1].x) * ext.y + Math.abs(axes[2].x) * ext.z
         val halfY: Double = Math.abs(axes[0].y) * ext.x + Math.abs(axes[1].y) * ext.y + Math.abs(axes[2].y) * ext.z
         val halfZ: Double = Math.abs(axes[0].z) * ext.x + Math.abs(axes[1].z) * ext.y + Math.abs(axes[2].z) * ext.z
         return AABB(
            obb.center.x + translation.x - halfX,
            obb.center.y + translation.y - halfY,
            obb.center.z + translation.z - halfZ,
            obb.center.x + translation.x + halfX,
            obb.center.y + translation.y + halfY,
            obb.center.z + translation.z + halfZ
         )
      }

      public fun getWorldAABB(obb: OBB): AABB {
         val axes: Array<Vector3d> = OBB.AXES_A.get()
         obb.getAxesInto(axes)
         val c: Vector3d = obb.center
         val e: Vector3d = obb.extents
         val halfX: Double = Math.abs(axes[0].x) * e.x + Math.abs(axes[1].x) * e.y + Math.abs(axes[2].x) * e.z
         val halfY: Double = Math.abs(axes[0].y) * e.x + Math.abs(axes[1].y) * e.y + Math.abs(axes[2].y) * e.z
         val halfZ: Double = Math.abs(axes[0].z) * e.x + Math.abs(axes[1].z) * e.y + Math.abs(axes[2].z) * e.z
         return AABB(c.x - halfX, c.y - halfY, c.z - halfZ, c.x + halfX, c.y + halfY, c.z + halfZ)
      }

      public fun getClosestPointOBB(point: Vector3d, obb: OBB): Vector3d {
         val axes: Array<Vector3d> = OBB.AXES_A.get()
         obb.getAxesInto(axes)
         val nearP: Vector3d = Vector3d(obb.center as Vector3dc)
         val dist: Vector3d = point.sub(nearP as Vector3dc, Vector3d())
         val extents: DoubleArray = doubleArrayOf(obb.extents.x, obb.extents.y, obb.extents.z)

         repeat(2) { var10 ->
            val var11: Double = Math.clamp(dist.dot(axes[var10] as Vector3dc), -extents[var10], extents[var10])
            nearP.x = nearP.x + var11 * axes[var10].x
            nearP.y = nearP.y + var11 * axes[var10].y
            nearP.z = nearP.z + var11 * axes[var10].z
         }

         return nearP
      }

      public fun getLookingObb(player: Player, range: Double): OBB? {
         val lookingEntity: Entity = TraceTool.findLookingEntity(player as Entity, range)
         if (lookingEntity is OBBEntity && !(lookingEntity as OBBEntity).enableAABB()) {
            val eyePos: Vec3 = player.getEyePosition(1.0F)
            val lookEnd: Vec3 = eyePos.add(player.getViewVector(1.0F).scale(range))
            var closestOBB: OBB = null
            var minDistanceSq: Double = java.lang.Double.MAX_VALUE

            for (obb in (lookingEntity as OBBEntity).getOBBs()) {
               if (obb.part != OBB.Part.COLLISION) {
                  val var10000: Vec3 = this.rayIntersect(obb, eyePos, lookEnd)
                  if (var10000 != null) {
                     val distanceSq: Double = eyePos.distanceToSqr(var10000)
                     if (distanceSq < minDistanceSq) {
                        minDistanceSq = distanceSq
                        closestOBB = obb
                     }
                  }
               }
            }

            return closestOBB
         } else {
            return null
         }
      }

      public fun rayIntersect(obb: OBB, start: Vec3, end: Vec3): Vec3? {
         val center: Vec3 = this.vector3dToVec3(obb.center)
         val extents: Vec3 = this.vector3dToVec3(obb.extents)
         val localStart: Vector3d = this.toLocal(obb, start)
         val localEnd: Vector3d = this.toLocal(obb, end)
         val result: Vector2d = Vector2d()
         if (!Intersectiond.intersectRayAab(
            localStart.x,
            localStart.y,
            localStart.z,
            localEnd.x - localStart.x,
            localEnd.y - localStart.y,
            localEnd.z - localStart.z,
            -extents.x,
            -extents.y,
            -extents.z,
            extents.x,
            extents.y,
            extents.z,
            result
         )) {
            return null
         } else {
            val clampedT: Double = Math.max(0.0, Math.min(1.0, result.x))
            val localHit: Vector3d = Vector3d(
               localStart.x + clampedT * (localEnd.x - localStart.x),
               localStart.y + clampedT * (localEnd.y - localStart.y),
               localStart.z + clampedT * (localEnd.z - localStart.z)
            )
            obb.rotation.transform(localHit)
            return Vec3(localHit.x + center.x, localHit.y + center.y, localHit.z + center.z)
         }
      }

      private fun toLocal(obb: OBB, worldPoint: Vec3): Vector3d {
         val center: Vec3 = this.vector3dToVec3(obb.center)
         val inverse: Quaterniond = Quaterniond(obb.rotation as Quaterniondc).conjugate()
         val relative: Vector3d = Vector3d(worldPoint.x - center.x, worldPoint.y - center.y, worldPoint.z - center.z)
         inverse.transform(relative)
         return relative
      }

      public fun vec3ToVector3d(vec3: Vec3): Vector3d {
         return Vector3d(vec3.x, vec3.y, vec3.z)
      }

      public fun vector3dToVec3(vector3d: Vector3d): Vec3 {
         return Vec3(vector3d.x, vector3d.y, vector3d.z)
      }
   }

   @Serializable
   public enum class Part {
      @SerializedName("Empty")
      @SerialName("Empty")
      EMPTY,
      @SerializedName("WheelLeft")
      @SerialName("WheelLeft")
      WHEEL_LEFT,
      @SerializedName("WheelRight")
      @SerialName("WheelRight")
      WHEEL_RIGHT,
      @SerializedName("Turret")
      @SerialName("Turret")
      TURRET,
      @SerializedName("MainEngine")
      @SerialName("MainEngine")
      MAIN_ENGINE,
      @SerializedName("SubEngine")
      @SerialName("SubEngine")
      SUB_ENGINE,
      @SerializedName("Body")
      @SerialName("Body")
      BODY,
      @SerializedName("Interactive")
      @SerialName("Interactive")
      INTERACTIVE,
      @SerializedName("Collision")
      @SerialName("Collision")
      COLLISION;

      @JvmStatic
      private Lazy<KSerializer<Object>> $cachedSerializer$delegate = LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, Part##Lambda_0_162());

      @JvmStatic
      fun getEntries(): EnumEntries<OBB.Part> {
         $ENTRIES
      }

      public companion object {
         public fun serializer(): KSerializer<com.atsuishio.superbwarfare.tools.OBB.Part> {
            return this.get$cachedSerializer()
         }
      }
   }
}

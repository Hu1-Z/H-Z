package com.atsuishio.superbwarfare.client.model.entity

import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BoneState
import java.util.ArrayList
import java.util.HashMap
import java.util.Locale
import java.util.regex.Matcher
import java.util.regex.Pattern
import kotlin.jvm.internal.ArrayIteratorKt

public data class VehicleModelBoneGroups(leftWheels: List<BoneState>,
   rightWheels: List<BoneState>,
   leftWheelsTurn: List<BoneState>,
   rightWheelsTurn: List<BoneState>,
   leftTrackMove: List<BoneState>,
   leftTrackRot: List<BoneState>,
   rightTrackMove: List<BoneState>,
   rightTrackRot: List<BoneState>,
   shell: List<BoneState>,
   flareBones: List<BoneState>,
   laserBones: List<BoneState>,
   dogTagBones: List<BoneState>
) {
   public final val leftWheels: List<BoneState>
   public final val rightWheels: List<BoneState>
   public final val leftWheelsTurn: List<BoneState>
   public final val rightWheelsTurn: List<BoneState>
   public final val leftTrackMove: List<BoneState>
   public final val leftTrackRot: List<BoneState>
   public final val rightTrackMove: List<BoneState>
   public final val rightTrackRot: List<BoneState>
   public final val shell: List<BoneState>
   public final val flareBones: List<BoneState>
   public final val laserBones: List<BoneState>
   public final val dogTagBones: List<BoneState>

   init {
      this.leftWheels = leftWheels
      this.rightWheels = rightWheels
      this.leftWheelsTurn = leftWheelsTurn
      this.rightWheelsTurn = rightWheelsTurn
      this.leftTrackMove = leftTrackMove
      this.leftTrackRot = leftTrackRot
      this.rightTrackMove = rightTrackMove
      this.rightTrackRot = rightTrackRot
      this.shell = shell
      this.flareBones = flareBones
      this.laserBones = laserBones
      this.dogTagBones = dogTagBones
   }

   public operator fun component1(): List<BoneState> {
      return this.leftWheels
   }

   public operator fun component2(): List<BoneState> {
      return this.rightWheels
   }

   public operator fun component3(): List<BoneState> {
      return this.leftWheelsTurn
   }

   public operator fun component4(): List<BoneState> {
      return this.rightWheelsTurn
   }

   public operator fun component5(): List<BoneState> {
      return this.leftTrackMove
   }

   public operator fun component6(): List<BoneState> {
      return this.leftTrackRot
   }

   public operator fun component7(): List<BoneState> {
      return this.rightTrackMove
   }

   public operator fun component8(): List<BoneState> {
      return this.rightTrackRot
   }

   public operator fun component9(): List<BoneState> {
      return this.shell
   }

   public operator fun component10(): List<BoneState> {
      return this.flareBones
   }

   public operator fun component11(): List<BoneState> {
      return this.laserBones
   }

   public operator fun component12(): List<BoneState> {
      return this.dogTagBones
   }

   public fun copy(
      leftWheels: List<BoneState> = this.leftWheels,
      rightWheels: List<BoneState> = this.rightWheels,
      leftWheelsTurn: List<BoneState> = this.leftWheelsTurn,
      rightWheelsTurn: List<BoneState> = this.rightWheelsTurn,
      leftTrackMove: List<BoneState> = this.leftTrackMove,
      leftTrackRot: List<BoneState> = this.leftTrackRot,
      rightTrackMove: List<BoneState> = this.rightTrackMove,
      rightTrackRot: List<BoneState> = this.rightTrackRot,
      shell: List<BoneState> = this.shell,
      flareBones: List<BoneState> = this.flareBones,
      laserBones: List<BoneState> = this.laserBones,
      dogTagBones: List<BoneState> = this.dogTagBones
   ): VehicleModelBoneGroups {
      return VehicleModelBoneGroups(
         leftWheels,
         rightWheels,
         leftWheelsTurn,
         rightWheelsTurn,
         leftTrackMove,
         leftTrackRot,
         rightTrackMove,
         rightTrackRot,
         shell,
         flareBones,
         laserBones,
         dogTagBones
      )
   }

   public override fun toString(): String {
      return "VehicleModelBoneGroups(leftWheels=${this.leftWheels}, rightWheels=${this.rightWheels}, leftWheelsTurn=${this.leftWheelsTurn}, rightWheelsTurn=${this.rightWheelsTurn}, leftTrackMove=${this.leftTrackMove}, leftTrackRot=${this.leftTrackRot}, rightTrackMove=${this.rightTrackMove}, rightTrackRot=${this.rightTrackRot}, shell=${this.shell}, flareBones=${this.flareBones}, laserBones=${this.laserBones}, dogTagBones=${this.dogTagBones})"
   }

   public override fun hashCode(): Int {
      return (
               (
                        (
                                 (
                                          (
                                                   (
                                                            (
                                                                     (
                                                                              (
                                                                                       (this.leftWheels.hashCode() * 31 + this.rightWheels.hashCode()) * 31
                                                                                          + this.leftWheelsTurn.hashCode()
                                                                                    )
                                                                                    * 31
                                                                                 + this.rightWheelsTurn.hashCode()
                                                                           )
                                                                           * 31
                                                                        + this.leftTrackMove.hashCode()
                                                                  )
                                                                  * 31
                                                               + this.leftTrackRot.hashCode()
                                                         )
                                                         * 31
                                                      + this.rightTrackMove.hashCode()
                                                )
                                                * 31
                                             + this.rightTrackRot.hashCode()
                                       )
                                       * 31
                                    + this.shell.hashCode()
                              )
                              * 31
                           + this.flareBones.hashCode()
                     )
                     * 31
                  + this.laserBones.hashCode()
            )
            * 31
         + this.dogTagBones.hashCode()
      }

   public override operator fun equals(other: Any?): Boolean {
      label88@
      if (this === other) {
         return true
      } else {
         return other is VehicleModelBoneGroups
            && this.leftWheels == (other as VehicleModelBoneGroups).leftWheels
            && this.rightWheels == (other as VehicleModelBoneGroups).rightWheels
            && this.leftWheelsTurn == (other as VehicleModelBoneGroups).leftWheelsTurn
            && this.rightWheelsTurn == (other as VehicleModelBoneGroups).rightWheelsTurn
            && this.leftTrackMove == (other as VehicleModelBoneGroups).leftTrackMove
            && this.leftTrackRot == (other as VehicleModelBoneGroups).leftTrackRot
            && this.rightTrackMove == (other as VehicleModelBoneGroups).rightTrackMove
            && this.rightTrackRot == (other as VehicleModelBoneGroups).rightTrackRot
            && this.shell == (other as VehicleModelBoneGroups).shell
            && this.flareBones == (other as VehicleModelBoneGroups).flareBones
            && this.laserBones == (other as VehicleModelBoneGroups).laserBones
            && this.dogTagBones == (other as VehicleModelBoneGroups).dogTagBones
         }
   }

   @JvmStatic
   fun {
      var var10000: Pattern = Pattern.compile("^wheel(?<direction>[LR]).*$")
      WHEEL_PATTERN = var10000
      var10000 = Pattern.compile("^w_(?<direction>[lLrR]).*$")
      W_PATTERN = var10000
      var10000 = Pattern.compile("^shell(?<id>\\d+)$")
      SHELL_PATTERN = var10000
      var10000 = Pattern.compile("^track(?<type>Mov|Rot)(?<direction>[LR])(?<id>\\d+)$")
      TRACK_PATTERN = var10000
      var10000 = Pattern.compile("^flare.*")
      FLARE_PATTERN = var10000
      var10000 = Pattern.compile("^laser.*")
      LASER_PATTERN = var10000
      var10000 = Pattern.compile("^.*_dogTag_(?<w>\\d+)x(?<h>\\d+)$")
      DOG_TAG_PATTERN = var10000
   }

   public companion object {
      public final val WHEEL_PATTERN: Pattern
      public final val W_PATTERN: Pattern
      public final val SHELL_PATTERN: Pattern
      public final val TRACK_PATTERN: Pattern
      public final val FLARE_PATTERN: Pattern
      public final val LASER_PATTERN: Pattern
      public final val DOG_TAG_PATTERN: Pattern

      public fun parseDogTagSize(boneName: String): Pair<Float, Float>? {
         val matcher: Matcher = this.DOG_TAG_PATTERN.matcher(boneName)
         if (!matcher.matches()) {
            return null
         } else {
            var var10000: java.lang.String = matcher.group("w")
            if (var10000 != null) {
               val var5: java.lang.Float = StringsKt.toFloatOrNull(var10000)
               if (var5 != null) {
                  val w: Float = var5
                  var10000 = matcher.group("h")
                  if (var10000 != null) {
                     val var7: java.lang.Float = StringsKt.toFloatOrNull(var10000)
                     if (var7 != null) {
                        return Pair(w / 16.0F, var7 / 16.0F)
                     }
                  }

                  return null
               }
            }

            return null
         }
      }

      public fun compute(instance: BakedModelInstance): VehicleModelBoneGroups {
         val leftWheels: java.util.List = ArrayList()
         val rightWheels: java.util.List = ArrayList()
         val leftWheelsTurn: java.util.List = ArrayList()
         val rightWheelsTurn: java.util.List = ArrayList()
         val tempShell: HashMap = HashMap()
         val leftTrackMove: HashMap = HashMap()
         val leftTrackRot: HashMap = HashMap()
         val rightTrackMove: HashMap = HashMap()
         val rightTrackRot: HashMap = HashMap()
         val flareBones: java.util.List = ArrayList()
         val laserBones: java.util.List = ArrayList()
         val dogTagBones: java.util.List = ArrayList()
         val var14: java.util.Iterator = ArrayIteratorKt.iterator(instance.getBoneIndexes())

         while (var14.hasNext()) {
            val bone: BoneState = var14.next() as BoneState
            val name: java.lang.String = bone.name()
            val wheelMatcher: Matcher = this.WHEEL_PATTERN.matcher(name)
            if (wheelMatcher.matches()) {
               val wMatcher: Boolean = wheelMatcher.group("direction") == "L"
               val shellMatcher: Boolean = StringsKt.endsWith$default(name, "Turn", false, 2, null)
               if (wMatcher) {
                  if (shellMatcher) {
                     leftWheelsTurn.add(bone)
                  } else {
                     leftWheels.add(bone)
                  }
               } else if (shellMatcher) {
                  rightWheelsTurn.add(bone)
               } else {
                  rightWheels.add(bone)
               }
            }

            val var25: Matcher = this.W_PATTERN.matcher(name)
            if (var25.matches()) {
               var var10000: java.lang.String = var25.group("direction")
               var10000 = var10000.toLowerCase(Locale.ROOT)
               val var26: Boolean = var10000 == "l"
               val trackMatcher: Boolean = StringsKt.endsWith$default(name, "Turn", false, 2, null)
               if (var26) {
                  if (trackMatcher) {
                     leftWheelsTurn.add(bone)
                  } else {
                     leftWheels.add(bone)
                  }
               } else if (trackMatcher) {
                  rightWheelsTurn.add(bone)
               } else {
                  rightWheels.add(bone)
               }
            }

            val var27: Matcher = this.SHELL_PATTERN.matcher(name)
            if (var27.matches()) {
               val var38: java.lang.String = var27.group("id")
               tempShell.put(Integer.parseInt(var38), bone)
            }

            val var29: Matcher = this.TRACK_PATTERN.matcher(name)
            if (var29.matches()) {
               val flareMatcher: Boolean = var29.group("type") == "Rot"
               val var31: Boolean = var29.group("direction") == "L"
               val var39: java.lang.String = var29.group("id")
               val dogTagMatcher: Int = Integer.parseInt(var39)
               if (flareMatcher) {
                  if (var31) {
                     leftTrackRot.put(dogTagMatcher, bone)
                  } else {
                     rightTrackRot.put(dogTagMatcher, bone)
                  }
               } else if (var31) {
                  leftTrackMove.put(dogTagMatcher, bone)
               } else {
                  rightTrackMove.put(dogTagMatcher, bone)
               }
            }

            if (this.FLARE_PATTERN.matcher(name).matches()) {
               flareBones.add(bone)
            }

            if (this.LASER_PATTERN.matcher(name).matches()) {
               laserBones.add(bone)
            }

            if (this.DOG_TAG_PATTERN.matcher(name).matches()) {
               dogTagBones.add(bone)
            }
         }

         var var10006: java.util.List = MapsKt.toSortedMap(leftTrackMove).values()
         var10006 = CollectionsKt.toMutableList(var10006)
         var var10007: java.util.List = MapsKt.toSortedMap(leftTrackRot).values()
         var10007 = CollectionsKt.toMutableList(var10007)
         var var10008: java.util.List = MapsKt.toSortedMap(rightTrackMove).values()
         var10008 = CollectionsKt.toMutableList(var10008)
         var var10009: java.util.List = MapsKt.toSortedMap(rightTrackRot).values()
         var10009 = CollectionsKt.toMutableList(var10009)
         val var10010: java.util.Collection = MapsKt.toSortedMap(tempShell).values()
         return VehicleModelBoneGroups(
            leftWheels,
            rightWheels,
            leftWheelsTurn,
            rightWheelsTurn,
            var10006,
            var10007,
            var10008,
            var10009,
            CollectionsKt.toMutableList(var10010),
            flareBones,
            laserBones,
            dogTagBones
         )
      }
   }
}

package com.atsuishio.superbwarfare.compat.ponder

import com.mojang.logging.LogUtils
import java.io.BufferedInputStream
import java.io.Closeable
import java.io.DataInputStream
import java.io.InputStream
import java.util.ArrayList
import java.util.Comparator
import java.util.HashMap
import java.util.HashSet
import java.util.Locale
import java.util.Optional
import java.util.zip.GZIPInputStream
import kotlin.jvm.functions.Function1
import kotlin.jvm.internal.SourceDebugExtension
import net.createmod.catnip.animation.LerpedFloat
import net.createmod.catnip.math.Pointing
import net.createmod.ponder.api.PonderPalette
import net.createmod.ponder.api.element.ElementLink
import net.createmod.ponder.api.element.EntityElement
import net.createmod.ponder.api.element.InputElementBuilder
import net.createmod.ponder.api.element.TextElementBuilder
import net.createmod.ponder.api.element.WorldSectionElement
import net.createmod.ponder.api.scene.SceneBuilder
import net.createmod.ponder.api.scene.Selection
import net.createmod.ponder.api.scene.WorldInstructions
import net.createmod.ponder.foundation.PonderScene
import net.createmod.ponder.foundation.instruction.DisplayWorldSectionInstruction
import net.createmod.ponder.foundation.instruction.FadeOutOfSceneInstruction
import net.createmod.ponder.foundation.instruction.PonderInstruction
import net.createmod.ponder.foundation.instruction.TickingInstruction
import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.ListTag
import net.minecraft.nbt.NbtAccounter
import net.minecraft.nbt.NbtIo
import net.minecraft.nbt.TagParser
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.resources.Resource
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.Rotation
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.Property
import net.minecraft.world.phys.Vec3
import org.slf4j.Logger

@SourceDebugExtension(["SMAP\nGeneratedPonderSupport.kt\nKotlin\n*S Kotlin\n*F\n+ 1 GeneratedPonderSupport.kt\ncom/atsuishio/superbwarfare/compat/ponder/GeneratedPonderSupport\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n+ 3 Maps.kt\nkotlin/collections/MapsKt__MapsKt\n+ 4 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,3105:1\n1#2:3106\n382#3,7:3107\n865#4,2:3114\n*S KotlinDebug\n*F\n+ 1 GeneratedPonderSupport.kt\ncom/atsuishio/superbwarfare/compat/ponder/GeneratedPonderSupport\n*L\n1274#1:3107,7\n1917#1:3114,2\n*E\n"])
public object GeneratedPonderSupport {
   private final val LOGGER: Logger
   private final val EXTRA_SKIPPED_BLOCKS: Set<String> =
      SetsKt.setOf(arrayOf("minecraft:air", "minecraft:cave_air", "minecraft:void_air", "minecraft:structure_void"))
      private final val EXTRA_POS_NBT_KEYS: Set<String> = SetsKt.setOf(arrayOf("x", "y", "z"))

   @JvmStatic
   public fun showStructure(
      scene: SceneBuilder,
      context: com.atsuishio.superbwarfare.compat.ponder.GeneratedPonderSupport.Context,
      pos1: BlockPos?,
      pos2: BlockPos?,
      scale: Float?,
      rotation: Float?
   ) {
      val var9: Selection
      val var10: Boolean
      if (pos1 != null) {
         val rotationOffset: Selection = if (pos2 == null)
            scene.getScene().getSceneBuildingUtil().select().position(pos1)
            else
            scene.getScene().getSceneBuildingUtil().select().fromTo(pos1, pos2)
            var9 = rotationOffset
         var10 = false
      } else {
         val var10000: Selection = scene.getScene().getSceneBuildingUtil().select().everywhere()
         var9 = var10000
         var10 = true
      }

      scene.world().showSection(var9, Direction.UP)
      if (var10) {
         context.allBlocksVisible = true
         context.visibleBlockKeys.clear()
         context.hiddenBlockKeys.clear()
      } else {
         INSTANCE.updateVisibleRange(context, pos1, pos2, true)
      }

      if (scale != null) {
         scene.scaleSceneView(scale)
      }

      val var11: Float = rotation ?: 0.0F
      if (var11 != 0.0F) {
         scene.addInstruction({ ps: PonderScene ->
            val yRotation: LerpedFloat = ps.getTransform().yRotation
            yRotation.startWithValue((double)(yRotation.getChaseTarget() + `$rotationOffset`))
         })
      }
   }

   @JvmStatic
   public fun showText(scene: SceneBuilder, text: String?, point: Vec3?, duration: Int, color: String?, placeNearTarget: Boolean) {
      var var10000: TextElementBuilder = scene.overlay().showText(duration)
      var var10001: java.lang.String = text
      if (text == null) {
         var10001 = ""
      }

      var10000 = var10000.text(var10001)
      if (point != null) {
         var10000.pointAt(point)
      }

      val var12: PonderPalette = INSTANCE.parsePalette(color)
      if (var12 != null) {
         var10000.colored(var12)
      }

      if (placeNearTarget) {
         var10000.placeNearTarget()
      }
   }

   @JvmStatic
   public fun createEntity(scene: SceneBuilder, entityId: String?, pos: Vec3, lookAt: Vec3?, yaw: Float?, pitch: Float?, nbt: String?) {
      createEntity(scene, null, entityId, pos, lookAt, yaw, pitch, nbt, null, null, null, null)
   }

   @JvmStatic
   public fun createEntity(
      scene: SceneBuilder,
      context: com.atsuishio.superbwarfare.compat.ponder.GeneratedPonderSupport.Context?,
      entityId: String?,
      pos: Vec3,
      lookAt: Vec3?,
      yaw: Float?,
      pitch: Float?,
      nbt: String?,
      linkId: String?
   ) {
      createEntity(scene, context, entityId, pos, lookAt, yaw, pitch, nbt, linkId, null, null, null)
   }

   @JvmStatic
   public fun createEntity(
      scene: SceneBuilder,
      context: com.atsuishio.superbwarfare.compat.ponder.GeneratedPonderSupport.Context?,
      entityId: String?,
      pos: Vec3,
      lookAt: Vec3?,
      yaw: Float?,
      pitch: Float?,
      nbt: String?,
      linkId: String?,
      entranceAnimation: String?,
      entranceDuration: Int?
   ) {
      createEntity(scene, context, entityId, pos, lookAt, yaw, pitch, nbt, linkId, entranceAnimation, entranceDuration, null)
   }

   @JvmStatic
   public fun createEntity(
      scene: SceneBuilder,
      context: com.atsuishio.superbwarfare.compat.ponder.GeneratedPonderSupport.Context?,
      entityId: String?,
      pos: Vec3,
      lookAt: Vec3?,
      yaw: Float?,
      pitch: Float?,
      nbt: String?,
      linkId: String?,
      entranceAnimation: String?,
      entranceDuration: Int?,
      direction: String?
   ) {
      if (entityId != null) {
         val var10000: ResourceLocation = ResourceLocation.tryParse(entityId)
         if (var10000 != null) {
            val entranceOffset: Vec3 = INSTANCE.entityEntranceOffset(entranceAnimation, direction)
            val resolvedEntranceDuration: Int = RangesKt.coerceAtLeast(entranceDuration ?: 20, 0)
            val var18: Boolean = entranceOffset != null && resolvedEntranceDuration > 0
            val entityLink: ElementLink = scene.world()
               .createEntity(
                  lambda_4@{ level: Level ->
                     val var10000: EntityType = BuiltInRegistries.ENTITY_TYPE.getOptional(`$loc`).orElse(null) as EntityType
                     if (var10000 == null) {
                        return@lambda_4 null
                     } else {
                        val var19: Entity = var10000.create(level)
                        if (var19 == null) {
                           return@lambda_4 null
                        } else {
                           val entity: Entity = var19
                           var19.setPosRaw(`$spawnPos`.x, `$spawnPos`.y, `$spawnPos`.z)
                           var19.setOldPosAndRot()
                           var var20: Vec3 = `$lookAt`
                           if (`$lookAt` == null) {
                              var20 = `$pos`.add(0.0, 0.0, -1.0)
                           }

                           var19.lookAt(Anchor.FEET, var20)
                           if (`$yaw` != null) {
                              var19.setYRot(`$yaw`)
                              var19.setYHeadRot(`$yaw`)
                              var19.setYBodyRot(`$yaw`)
                           }

                           if (`$pitch` != null) {
                              var19.setXRot(`$pitch`)
                           }

                           if (var19 is Mob) {
                              (var19 as Mob).setNoAi(true)
                           }

                           var19.setNoGravity(true)
                           var19.setDeltaMovement(Vec3.ZERO)
                           INSTANCE.stopWalkAnimation(var19)
                           if (`$nbt` != null && !StringsKt.isBlank(`$nbt`)) {
                              val var17: GeneratedPonderSupport = INSTANCE

                              try {
                                 val patch: CompoundTag = TagParser.parseTag(`$nbt`)
                                 val data: CompoundTag = CompoundTag()
                                 entity.saveWithoutId(data)
                                 data.merge(patch)
                                 entity.load(data)
                                 val var18: Any = Result.constructor_impl/* $VF was: constructor-impl */(Unit.INSTANCE)
                              } catch (var16: java.lang.Throwable) {
                                 val `$this$createEntity_u24lambda_u244_u24lambda_u243`: Any = Result.constructor_impl/* $VF was: constructor-impl */(
                                    ResultKt.createFailure(var16)
                                 )
                              }
                           }

                           return@lambda_4 var19
                        }
                     }
                  }
               )
               val var20: GeneratedPonderSupport = INSTANCE
            var20.registerEntityLink(context, linkId, entityLink)
            if (entranceOffset != null && var18) {
               scene.addInstruction(
                  GeneratedPonderSupport.EntityEntranceInstruction(entityLink, pos, entranceOffset, resolvedEntranceDuration) as PonderInstruction
               )
            }

            return
         }
      }
   }

   @JvmStatic
   public fun createItemEntity(scene: SceneBuilder, itemId: String?, count: Int, pos: Vec3, motion: Vec3, nbt: String?) {
      createItemEntity(scene, null, itemId, count, pos, motion, nbt, null)
   }

   @JvmStatic
   public fun createItemEntity(
      scene: SceneBuilder,
      context: com.atsuishio.superbwarfare.compat.ponder.GeneratedPonderSupport.Context?,
      itemId: String?,
      count: Int,
      pos: Vec3,
      motion: Vec3,
      nbt: String?,
      linkId: String?
   ) {
      val var10000: ResourceLocation = if (itemId != null) ResourceLocation.tryParse(itemId) else null
      val var22: Item = if (var10000 != null) BuiltInRegistries.ITEM.getOptional(var10000).orElse(null) as Item else null
      if (var22 != null) {
         val var23: CompoundTag
         if (nbt != null && !StringsKt.isBlank(nbt)) {
            val var18: GeneratedPonderSupport = INSTANCE

            var var21: Any
            try {
               var21 = Result.constructor_impl/* $VF was: constructor-impl */(TagParser.parseTag(nbt))
            } catch (var14: java.lang.Throwable) {
               var21 = Result.constructor_impl/* $VF was: constructor-impl */(ResultKt.createFailure(var14))
            }

            var23 = (if (Result.isFailure_impl/* $VF was: isFailure-impl */(var21)) null else var21) as CompoundTag
         } else {
            var23 = null
         }

         val var20: ElementLink = scene.world().createEntity({ level: Level ->
            var stack: ItemStack = ItemStack(`$item` as ItemLike, Math.max(1, `$count`))
            if (`$patch` != null) {
               stack = INSTANCE.applyPatchToItemStack(stack, `$patch`)
            }

            val entity: ItemEntity = ItemEntity(level, `$pos`.x, `$pos`.y, `$pos`.z, stack)
            entity.setDeltaMovement(`$motion`)
            if (`$patch` != null && INSTANCE.isLikelyEntityPatch(`$patch`)) {
               INSTANCE.mergeEntityNbt(entity as Entity, `$patch`)
            }

            entity as Entity
         })
         val var24: GeneratedPonderSupport = INSTANCE
         var24.registerEntityLink(context, linkId, var20)
      }
   }

   @JvmStatic
   public fun rotateCameraY(scene: SceneBuilder, degrees: Float, degreesX: Float, duration: Int) {
      scene.addInstruction({ ponderScene: PonderScene ->
         val yRotation: LerpedFloat = ponderScene.getTransform().yRotation
         val target: Double = yRotation.getChaseTarget() + `$degrees`
         if (`$duration` == 0) {
            yRotation.startWithValue(target)
         } else {
            yRotation.chaseTimed(target, `$duration`)
         }

         if (`$degreesX` != 0.0F) {
            val xRotation: LerpedFloat = ponderScene.getTransform().xRotation
            val targetX: Double = xRotation.getChaseTarget() + `$degreesX`
            if (`$duration` == 0) {
               xRotation.startWithValue(targetX)
            } else {
               xRotation.chaseTimed(targetX, `$duration`)
            }
         }
      })
      if (duration > 0) {
         scene.idle(duration)
      }
   }

   @JvmStatic
   public fun rotateCameraY(scene: SceneBuilder, degrees: Float, duration: Int) {
      rotateCameraY(scene, degrees, 0.0F, duration)
   }

   @JvmStatic
   public fun highlightSection(scene: SceneBuilder, color: String?, pos1: BlockPos, pos2: BlockPos?, duration: Int) {
      var var10000: BlockPos = pos2
      if (pos2 == null) {
         var10000 = pos1
      }

      var var8: PonderPalette = INSTANCE.parsePalette(color)
      if (var8 == null) {
         var8 = PonderPalette.BLUE
      }

      scene.overlay().showOutline(var8, Any(), scene.getScene().getSceneBuildingUtil().select().fromTo(pos1, var10000), duration)
   }

   @JvmStatic
   public fun showControls(
      scene: SceneBuilder,
      point: Vec3,
      direction: String?,
      duration: Int,
      action: String?,
      itemSpec: String?,
      nbt: String?,
      whileSneaking: Boolean,
      whileCtrl: Boolean
   ) {
      val var10000: InputElementBuilder = scene.overlay().showControls(point, INSTANCE.parsePointing(direction), duration)
      var var15: java.lang.String = action
      if (action == null) {
         var15 = ""
      }

      val var16: Locale = Locale.ROOT
val var17: java.lang.String = var15.toLowerCase(var16)
      when (var17.hashCode()) {
         -907680051 -> {
            if (var17.equals("scroll")) {
               var10000.scroll()
            }
         }
         3317767 -> {
            if (var17.equals("left")) {
               var10000.leftClick()
            }
         }
         108511772 -> {
            if (var17.equals("right")) {
               var10000.rightClick()
            }
         }
         else -> {}
      }

      if (itemSpec != null && !StringsKt.isBlank(itemSpec)) {
         val var18: ItemStack = INSTANCE.parseItemStackSpec(itemSpec, nbt)
         if (var18 != null) {
            var10000.withItem(var18)
         }
      }

      if (whileSneaking) {
         var10000.whileSneaking()
      }

      if (whileCtrl) {
         var10000.whileCTRL()
      }
   }

   @JvmStatic
   public fun encapsulateBounds(scene: SceneBuilder, size: BlockPos) {
      scene.addInstruction({ ps: PonderScene ->
         ps.getWorld().getBounds().encapsulate(`$size`)
      })
   }

   @JvmStatic
   public fun preScanBounds(scene: SceneBuilder, minCorner: BlockPos?, maxCorner: BlockPos?) {
      if (minCorner != null && maxCorner != null) {
         scene.addInstruction({ ps: PonderScene ->
            ps.getWorld().getBounds().encapsulate(`$minCorner`)
            ps.getWorld().getBounds().encapsulate(`$maxCorner`)
         })
      }
   }

   @JvmStatic
   public fun playSound(scene: SceneBuilder, soundId: String?, volume: Float, pitch: Float, source: String?) {
      val var10000: ResourceLocation = if (soundId != null) ResourceLocation.tryParse(soundId) else null
      val var12: SoundEvent = if (var10000 != null) BuiltInRegistries.SOUND_EVENT.getOptional(var10000).orElse(null) as SoundEvent else null
      if (var12 != null) {
         scene.addInstruction(
            { it: PonderScene ->
               // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
               // java.lang.NullPointerException: Cannot invoke "java.util.List.stream()" because the return value of "org.jetbrains.java.decompiler.modules.decompiler.stats.Statement.getExprents()" is null
               //   at org.vineflower.kotlin.expr.KNewExprent.lambda$toJava$0(KNewExprent.java:128)
               //   at java.base/java.util.stream.ReferencePipeline$7$1.accept(ReferencePipeline.java:273)
               //   at java.base/java.util.ArrayList$ArrayListSpliterator.forEachRemaining(ArrayList.java:1708)
               //   at java.base/java.util.stream.AbstractPipeline.copyInto(AbstractPipeline.java:509)
               //   at java.base/java.util.stream.AbstractPipeline.wrapAndCopyInto(AbstractPipeline.java:499)
               //   at java.base/java.util.stream.AbstractPipeline.evaluate(AbstractPipeline.java:575)
               //   at java.base/java.util.stream.AbstractPipeline.evaluateToArrayNode(AbstractPipeline.java:260)
               //   at java.base/java.util.stream.ReferencePipeline.toArray(ReferencePipeline.java:616)
               //   at java.base/java.util.stream.ReferencePipeline.toArray(ReferencePipeline.java:622)
               //   at java.base/java.util.stream.ReferencePipeline.toList(ReferencePipeline.java:627)
               //   at org.vineflower.kotlin.expr.KNewExprent.toJava(KNewExprent.java:131)
               //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.getCastedExprent(ExprProcessor.java:1054)
               //   at org.jetbrains.java.decompiler.modules.decompiler.exps.InvocationExprent.appendParamList(InvocationExprent.java:1151)
               //   at org.jetbrains.java.decompiler.modules.decompiler.exps.InvocationExprent.toJava(InvocationExprent.java:921)
            }
         )
      }
   }

   @JvmStatic
   public fun setBlock(
      scene: SceneBuilder,
      context: com.atsuishio.superbwarfare.compat.ponder.GeneratedPonderSupport.Context,
      blockId: String?,
      blockProperties: Map<String, String>?,
      pos1: BlockPos?,
      pos2: BlockPos?,
      nbt: String?,
      immediateDisplay: Boolean?,
      spawnParticles: Boolean?,
      entranceAnimation: String?,
      entranceDuration: Int?,
      entranceInterval: Int?,
      smartDisplay: Boolean?,
      linkId: String?,
      direction: String?
   ) {
      val var10000: ResourceLocation = if (blockId != null) ResourceLocation.tryParse(blockId) else null
      val var28: Block = if (var10000 != null) BuiltInRegistries.BLOCK.getOptional(var10000).orElse(null) as Block else null
      if (var28 != null && pos1 != null) {
         val var29: GeneratedPonderSupport = INSTANCE
         val var10001: BlockState = var28.defaultBlockState()
         val var24: BlockState = var29.applyBlockProperties(var10001, blockProperties)
         var var30: BlockPos = pos2
         if (pos2 == null) {
            var30 = pos1
         }

         val var27: Boolean = !(immediateDisplay == false)
         val isAir: Boolean = var24.isAir()
         val particles: Boolean = var27 && !isAir && !(spawnParticles == false)
         val normalizedAnimation: java.lang.String = INSTANCE.normalizeEntranceAnimation(entranceAnimation)
         if (!isAir && normalizedAnimation != null && !(normalizedAnimation == "none")) {
            INSTANCE.applyAnimatedSetBlock(
               scene, context, var24, pos1, var30, nbt, normalizedAnimation, entranceDuration, entranceInterval, smartDisplay, linkId, direction
            )
         } else {
            INSTANCE.ensureSceneCanShowRange(scene, pos1, var30, var27 && !isAir)
            INSTANCE.updateVisibleRange(context, pos1, var30, var27 && !isAir)
            if (!(pos1 == var30)) {
               val selection: Selection = scene.getScene().getSceneBuildingUtil().select().fromTo(pos1, var30)
               scene.world().setBlocks(selection, var24, particles)
               val var31: GeneratedPonderSupport = INSTANCE
               var31.applySetBlockNbtPatch(scene, nbt, selection)
            } else {
               scene.world().setBlock(pos1, var24, particles)
               val var32: GeneratedPonderSupport = INSTANCE
               val var10003: Selection = scene.getScene().getSceneBuildingUtil().select().position(pos1)
               var32.applySetBlockNbtPatch(scene, nbt, var10003)
            }
         }
      }
   }

   @JvmStatic
   public fun destroyBlock(
      scene: SceneBuilder,
      context: com.atsuishio.superbwarfare.compat.ponder.GeneratedPonderSupport.Context,
      pos1: BlockPos?,
      pos2: BlockPos?,
      destroyParticles: Boolean?
   ) {
      if (pos1 != null) {
         var var10000: BlockPos = pos2
         if (pos2 == null) {
            var10000 = pos1
         }

         val particles: Boolean = !(destroyParticles == false)
         if (pos1 == var10000) {
            if (particles) {
               scene.world().destroyBlock(pos1)
            } else {
               scene.world().setBlock(pos1, Blocks.AIR.defaultBlockState(), false)
            }
         } else {
            for (cursor in BlockPos.betweenClosed(pos1, var10000)) {
               val target: BlockPos = cursor.immutable()
               if (particles) {
                  scene.world().destroyBlock(target)
               } else {
                  scene.world().setBlock(target, Blocks.AIR.defaultBlockState(), false)
               }
            }
         }

         INSTANCE.updateVisibleRange(context, pos1, var10000, false)
      }
   }

   @JvmStatic
   public fun destroyBlock(
      scene: SceneBuilder,
      context: com.atsuishio.superbwarfare.compat.ponder.GeneratedPonderSupport.Context,
      pos: BlockPos?,
      destroyParticles: Boolean?
   ) {
      destroyBlock(scene, context, pos, null, destroyParticles)
   }

   @JvmStatic
   public fun replaceBlocks(
      scene: SceneBuilder,
      context: com.atsuishio.superbwarfare.compat.ponder.GeneratedPonderSupport.Context,
      blockId: String?,
      blockProperties: Map<String, String>?,
      pos1: BlockPos?,
      pos2: BlockPos?,
      spawnParticles: Boolean?
   ) {
      val var10000: ResourceLocation = if (blockId != null) ResourceLocation.tryParse(blockId) else null
      val var15: Block = if (var10000 != null) BuiltInRegistries.BLOCK.getOptional(var10000).orElse(null) as Block else null
      if (var15 != null && pos1 != null) {
         var var16: BlockPos = pos2
         if (pos2 == null) {
            var16 = pos1
         }

         INSTANCE.ensureSceneCanShowRange(scene, pos1, var16, true)
         val var14: Selection = scene.getScene().getSceneBuildingUtil().select().fromTo(pos1, var16)
         val var17: WorldInstructions = scene.world()
         val var10002: GeneratedPonderSupport = INSTANCE
         val var10003: BlockState = var15.defaultBlockState()
         var17.replaceBlocks(var14, var10002.applyBlockProperties(var10003, blockProperties), !(spawnParticles == false))
         INSTANCE.updateVisibleRange(context, pos1, var16, true)
      }
   }

   @JvmStatic
   public fun hideSection(
      scene: SceneBuilder,
      context: com.atsuishio.superbwarfare.compat.ponder.GeneratedPonderSupport.Context,
      pos1: BlockPos?,
      pos2: BlockPos?,
      duration: Int,
      directionRaw: String?
   ) {
      if (pos1 != null) {
         var var10000: BlockPos = pos2
         if (pos2 == null) {
            var10000 = pos1
         }

         val selection: Selection = scene.getScene().getSceneBuildingUtil().select().fromTo(pos1, var10000)
         INSTANCE.updateVisibleRange(context, pos1, var10000, false)
         scene.addInstruction({ ps: PonderScene ->
            if (ps.getBaseWorldSection().isEmpty()) {
               ps.getBaseWorldSection().set(ps.getSceneBuildingUtil().select().everywhere())
               ps.getBaseWorldSection().setVisible(true)
               ps.getBaseWorldSection().setFade(1.0F)
               ps.getBaseWorldSection().queueRedraw()
            }

            val var10000: java.util.Iterator = `$existingSectionLinks`.iterator()
            val var6: java.util.Iterator = var10000

            while (var6.hasNext()) {
               val var7: WorldSectionElement = ps.resolve(var6.next() as ElementLink) as WorldSectionElement
               if (var7 != null) {
                  var7.erase(`$selection`)
               }
            }
         })
         val direction: Direction = INSTANCE.parseDirection(directionRaw)
         val link: ElementLink = scene.world().makeSectionIndependent(selection)
         if (duration <= 0) {
            scene.addInstruction({ ps: PonderScene ->
               val element: WorldSectionElement = ps.resolve(`$link`) as WorldSectionElement
               if (element != null) {
                  element.setVisible(false)
                  element.setFade(0.0F)
               }
            })
         } else if (duration == 15) {
            scene.world().hideIndependentSection(link, direction)
         } else {
            scene.addInstruction(FadeOutOfSceneInstruction(duration, direction, link) as PonderInstruction)
         }
      }
   }

   @JvmStatic
   public fun showSectionAndMerge(
      scene: SceneBuilder,
      context: com.atsuishio.superbwarfare.compat.ponder.GeneratedPonderSupport.Context,
      pos1: BlockPos?,
      pos2: BlockPos?,
      linkId: String?,
      duration: Int,
      directionRaw: String?,
      entranceAnimation: String?,
      entranceDuration: Int?,
      entranceInterval: Int?,
      smartDisplay: Boolean?
   ) {
      if (pos1 != null) {
         var var10000: BlockPos = pos2
         if (pos2 == null) {
            var10000 = pos1
         }

         var selection: Selection
         run label87@{
            selection = scene.getScene().getSceneBuildingUtil().select().fromTo(pos1, var10000)
            if (linkId != null) {
               var23 = StringsKt.trim(linkId).toString()
               if (var23 != null) {
                  return@label87
               }
            }

            var23 = ""
         }

         var key: java.lang.String = var23
         if (var23.length() == 0) {
            key = INSTANCE.autoLinkId(context)
         }

         val direction: Direction = INSTANCE.parseDirection(directionRaw)
         val existing: ElementLink = context.sectionLinks.get(key)
         val normalizedAnimation: java.lang.String = INSTANCE.normalizeEntranceAnimation(entranceAnimation)
         var resolvedDuration: Int = duration
         if (normalizedAnimation == "none") {
            resolvedDuration = 0
         }

         if (normalizedAnimation != null && !(normalizedAnimation == "none")) {
            INSTANCE.applyAnimatedShowSectionAndMerge(
               scene,
               context,
               key,
               existing,
               pos1,
               var10000,
               normalizedAnimation,
               direction,
               RangesKt.coerceAtLeast(entranceDuration ?: 20, 0),
               RangesKt.coerceAtLeast(entranceInterval ?: 1, 0),
               !(smartDisplay == false)
            )
            INSTANCE.updateVisibleRange(context, pos1, var10000, true)
         } else {
            val var24: GeneratedPonderSupport = INSTANCE
            var24.eraseSelectionFromOtherSections(scene, context, existing, selection)
            if (existing == null) {
               val var20: ElementLink
               if (resolvedDuration <= 0) {
                  val var25: ElementLink = scene.world().showIndependentSectionImmediately(selection)
                  var20 = var25
               } else if (resolvedDuration == 15) {
                  val var26: ElementLink = scene.world().showIndependentSection(selection, direction)
                  var20 = var26
               } else {
                  val instruction: DisplayWorldSectionInstruction = DisplayWorldSectionInstruction(resolvedDuration, direction, selection, null)
                  scene.addInstruction(instruction as PonderInstruction)
                  val var27: ElementLink = instruction.createLink(scene.getScene())
                  var20 = var27
               }

               context.sectionLinks.put(key, var20)
               INSTANCE.updateVisibleRange(context, pos1, var10000, true)
            } else if (resolvedDuration <= 0) {
               scene.addInstruction({ ps: PonderScene ->
                  val element: WorldSectionElement = ps.resolve(`$existing`) as WorldSectionElement
                  if (element != null) {
                     element.add(`$selection`)
                     element.queueRedraw()
                  }
               })
               INSTANCE.updateVisibleRange(context, pos1, var10000, true)
            } else if (resolvedDuration == 15) {
               scene.world().showSectionAndMerge(selection, direction, existing)
               INSTANCE.updateVisibleRange(context, pos1, var10000, true)
            } else {
               scene.addInstruction(DisplayWorldSectionInstruction(resolvedDuration, direction, selection, { 
                  `$scene`.getScene().resolve(`$existing`) as WorldSectionElement
               }) as PonderInstruction)
               INSTANCE.updateVisibleRange(context, pos1, var10000, true)
            }
         }
      }
   }

   @JvmStatic
   public fun rotateSection(
      scene: SceneBuilder,
      context: com.atsuishio.superbwarfare.compat.ponder.GeneratedPonderSupport.Context,
      linkId: String?,
      pos1: BlockPos?,
      pos2: BlockPos?,
      rotX: Double,
      rotY: Double,
      rotZ: Double,
      duration: Int
   ) {
      val link: ElementLink = INSTANCE.resolveSectionLink(scene, context, linkId, pos1, pos2)
      if (link != null) {
         scene.world().rotateSection(link, rotX, rotY, rotZ, duration)
      }
   }

   @JvmStatic
   public fun moveSection(
      scene: SceneBuilder,
      context: com.atsuishio.superbwarfare.compat.ponder.GeneratedPonderSupport.Context,
      linkId: String?,
      pos1: BlockPos?,
      pos2: BlockPos?,
      offset: Vec3,
      duration: Int
   ) {
      val link: ElementLink = INSTANCE.resolveSectionLink(scene, context, linkId, pos1, pos2)
      if (link != null) {
         scene.world().moveSection(link, offset, duration)
      }
   }

   @JvmStatic
   public fun toggleRedstonePower(scene: SceneBuilder, pos1: BlockPos?, pos2: BlockPos?) {
      if (pos1 != null) {
         var var10000: BlockPos = pos2
         if (pos2 == null) {
            var10000 = pos1
         }

         scene.world().toggleRedstonePower(scene.getScene().getSceneBuildingUtil().select().fromTo(pos1, var10000))
      }
   }

   @JvmStatic
   public fun modifyBlockEntity(scene: SceneBuilder, blockProperties: Map<String, String>?, nbt: String?, redraw: Boolean?, pos1: BlockPos?, pos2: BlockPos?) {
      if (pos1 != null) {
         val hasProps: Boolean = blockProperties != null && !blockProperties.isEmpty()
         val var16: Boolean = nbt != null && !StringsKt.isBlank(nbt)
         if (hasProps || var16) {
            var var10000: BlockPos = pos2
            if (pos2 == null) {
               var10000 = pos1
            }

            val selection: Selection = scene.getScene().getSceneBuildingUtil().select().fromTo(pos1, var10000)
            var var22: java.util.Map = blockProperties
            if (blockProperties == null) {
               var22 = MapsKt.emptyMap()
            }

            val props: java.util.Map = var22
            if (hasProps) {
               for (`$this$modifyBlockEntity_u24lambda_u2426` in BlockPos.betweenClosed(pos1, var10000)) {
                  scene.world().modifyBlock(`$this$modifyBlockEntity_u24lambda_u2426`.immutable(), { state: BlockState ->
                     val var10000: GeneratedPonderSupport = INSTANCE
                     var10000.applyBlockProperties(state, `$props`)
                  }, false)
               }
            }

            if (var16) {
               val var18: GeneratedPonderSupport = INSTANCE

               try {
                  scene.world().modifyBlockEntityNBT(selection, BlockEntity::class.java, { it: CompoundTag ->
                     it.merge(`$patch`.copy())
                  }, redraw == true)
                  val var20: Any = Result.constructor_impl/* $VF was: constructor-impl */(Unit.INSTANCE)
               } catch (var15: java.lang.Throwable) {
                  val var19: Any = Result.constructor_impl/* $VF was: constructor-impl */(ResultKt.createFailure(var15))
               }
            }
         }
      }
   }

   @JvmStatic
   public fun indicateRedstone(scene: SceneBuilder, pos: BlockPos?) {
      if (pos != null) {
         scene.effects().indicateRedstone(pos)
      }
   }

   @JvmStatic
   public fun indicateSuccess(scene: SceneBuilder, pos: BlockPos?) {
      if (pos != null) {
         scene.effects().indicateSuccess(pos)
      }
   }

   @JvmStatic
   public fun clearEntities(scene: SceneBuilder, fullScene: Boolean, entityId: String?, pos1: BlockPos?, pos2: BlockPos?) {
      clearEntities(scene, null, fullScene, entityId, null, pos1, pos2, null, null, null)
   }

   @JvmStatic
   public fun clearEntities(
      scene: SceneBuilder,
      context: com.atsuishio.superbwarfare.compat.ponder.GeneratedPonderSupport.Context?,
      fullScene: Boolean,
      entityId: String?,
      linkId: String?,
      pos1: BlockPos?,
      pos2: BlockPos?
   ) {
      clearEntities(scene, context, fullScene, entityId, linkId, pos1, pos2, null, null, null)
   }

   @JvmStatic
   public fun clearEntities(
      scene: SceneBuilder,
      context: com.atsuishio.superbwarfare.compat.ponder.GeneratedPonderSupport.Context?,
      fullScene: Boolean,
      entityId: String?,
      linkId: String?,
      pos1: BlockPos?,
      pos2: BlockPos?,
      exitAnimation: String?,
      exitDuration: Int?,
      direction: String?
   ) {
      val filter: ResourceLocation = INSTANCE.tryParseEntityFilter(entityId)
      val selection: Selection = INSTANCE.selectionFromBounds(scene, pos1, pos2)
      val normalizedLinkId: java.lang.String = INSTANCE.normalizeEntityLinkId(linkId)
      if (normalizedLinkId != null) {
         INSTANCE.scheduleEntityClear(scene, INSTANCE.linkedEntityTargets(context, normalizedLinkId), selection, filter, exitAnimation, exitDuration, direction)
      } else if (fullScene) {
         INSTANCE.scheduleEntityClear(scene, null, null, filter, exitAnimation, exitDuration, direction)
      } else if (selection != null) {
         INSTANCE.scheduleEntityClear(scene, null, selection, filter, exitAnimation, exitDuration, direction)
      }
   }

   @JvmStatic
   public fun clearItemEntities(scene: SceneBuilder, fullScene: Boolean, itemId: String?, pos1: BlockPos?, pos2: BlockPos?) {
      clearItemEntities(scene, null, fullScene, itemId, null, pos1, pos2)
   }

   @JvmStatic
   public fun clearItemEntities(
      scene: SceneBuilder,
      context: com.atsuishio.superbwarfare.compat.ponder.GeneratedPonderSupport.Context?,
      fullScene: Boolean,
      itemId: String?,
      linkId: String?,
      pos1: BlockPos?,
      pos2: BlockPos?
   ) {
      val filter: ResourceLocation = INSTANCE.tryParseEntityFilter(itemId)
      val selection: Selection = INSTANCE.selectionFromBounds(scene, pos1, pos2)
      val normalizedLinkId: java.lang.String = INSTANCE.normalizeEntityLinkId(linkId)
      if (normalizedLinkId != null) {
         INSTANCE.applyToLinkedEntities(scene, INSTANCE.linkedEntityTargets(context, normalizedLinkId), selection, { it: Entity ->
            INSTANCE.matchesItemEntity(it, `$filter`)
         }, <unrepresentable>.INSTANCE)
      } else if (fullScene) {
         scene.world().modifyEntities(ItemEntity::class.java, { entity: ItemEntity ->
            val var10000: GeneratedPonderSupport = INSTANCE
            if (var10000.matchesItemEntity(entity as Entity, `$filter`)) {
               entity.discard()
            }
         })
      } else if (selection != null) {
         scene.world().modifyEntitiesInside(ItemEntity::class.java, selection, { entity: ItemEntity ->
            val var10000: GeneratedPonderSupport = INSTANCE
            if (var10000.matchesItemEntity(entity as Entity, `$filter`)) {
               entity.discard()
            }
         })
      }
   }

   @JvmStatic
   public fun modifyEntitiesNbt(scene: SceneBuilder, fullScene: Boolean, entityId: String?, nbt: String?, pos1: BlockPos?, pos2: BlockPos?) {
      modifyEntitiesNbt(scene, null, fullScene, entityId, null, nbt, pos1, pos2, null, null, null)
   }

   @JvmStatic
   public fun modifyEntitiesNbt(
      scene: SceneBuilder,
      context: com.atsuishio.superbwarfare.compat.ponder.GeneratedPonderSupport.Context?,
      fullScene: Boolean,
      entityId: String?,
      linkId: String?,
      nbt: String?,
      pos1: BlockPos?,
      pos2: BlockPos?,
      move: Vec3?,
      moveDuration: Int?,
      walkAnimation: Boolean?
   ) {
      val patch: CompoundTag = INSTANCE.parseEntityPatch(nbt)
      if (patch != null || move != null && move.lengthSqr() > 0.0) {
         val filter: ResourceLocation = INSTANCE.tryParseEntityFilter(entityId)
         val selection: Selection = INSTANCE.selectionFromBounds(scene, pos1, pos2)
         val normalizedLinkId: java.lang.String = INSTANCE.normalizeEntityLinkId(linkId)
         if (normalizedLinkId != null) {
            val links: java.util.List = INSTANCE.linkedEntityTargets(context, normalizedLinkId)
            if (patch != null) {
               INSTANCE.applyToLinkedEntities(scene, links, selection, { it: Entity ->
                  INSTANCE.matchesNonItemEntity(it, `$filter`)
               }, { it: Entity ->
                  INSTANCE.mergeEntityNbt(it, `$patch`)
                  Unit.INSTANCE
               })
            }

            INSTANCE.scheduleEntityMove(scene, links, selection, filter, move, moveDuration, walkAnimation)
         } else if (fullScene) {
            if (patch != null) {
               scene.world().modifyEntities(Entity::class.java, { entity: Entity ->
                  val var10000: GeneratedPonderSupport = INSTANCE
                  if (var10000.matchesNonItemEntity(entity, `$filter`)) {
                     INSTANCE.mergeEntityNbt(entity, `$patch`)
                  }
               })
            }

            INSTANCE.scheduleEntityMove(scene, null, null, filter, move, moveDuration, walkAnimation)
         } else if (selection != null) {
            if (patch != null) {
               scene.world().modifyEntitiesInside(Entity::class.java, selection, { entity: Entity ->
                  val var10000: GeneratedPonderSupport = INSTANCE
                  if (var10000.matchesNonItemEntity(entity, `$filter`)) {
                     INSTANCE.mergeEntityNbt(entity, `$patch`)
                  }
               })
            }

            INSTANCE.scheduleEntityMove(scene, null, selection, filter, move, moveDuration, walkAnimation)
         }
      }
   }

   @JvmStatic
   public fun modifyItemEntitiesNbt(scene: SceneBuilder, fullScene: Boolean, itemId: String?, nbt: String?, pos1: BlockPos?, pos2: BlockPos?) {
      modifyItemEntitiesNbt(scene, null, fullScene, itemId, null, nbt, pos1, pos2)
   }

   @JvmStatic
   public fun modifyItemEntitiesNbt(
      scene: SceneBuilder,
      context: com.atsuishio.superbwarfare.compat.ponder.GeneratedPonderSupport.Context?,
      fullScene: Boolean,
      itemId: String?,
      linkId: String?,
      nbt: String?,
      pos1: BlockPos?,
      pos2: BlockPos?
   ) {
      val var10000: CompoundTag = INSTANCE.parseEntityPatch(nbt)
      if (var10000 != null) {
         val filter: ResourceLocation = INSTANCE.tryParseEntityFilter(itemId)
         val selection: Selection = INSTANCE.selectionFromBounds(scene, pos1, pos2)
         val normalizedLinkId: java.lang.String = INSTANCE.normalizeEntityLinkId(linkId)
         val itemPatchAction: Function1 = { entity: Entity ->
            val itemEntity: ItemEntity = entity as ItemEntity
            val var10001: GeneratedPonderSupport = INSTANCE
            val var10002: ItemStack = itemEntity.getItem()
            itemEntity.setItem(var10001.applyPatchToItemStack(var10002, `$patch`))
            if (INSTANCE.isLikelyEntityPatch(`$patch`)) {
               INSTANCE.mergeEntityNbt(itemEntity as Entity, `$patch`)
            }

            Unit.INSTANCE
         }
         if (normalizedLinkId != null) {
            INSTANCE.applyToLinkedEntities(scene, INSTANCE.linkedEntityTargets(context, normalizedLinkId), selection, { it: Entity ->
               INSTANCE.matchesItemEntity(it, `$filter`)
            }, itemPatchAction)
         } else if (fullScene) {
            scene.world().modifyEntities(ItemEntity::class.java, { entity: ItemEntity ->
               val var10000: GeneratedPonderSupport = INSTANCE
               if (var10000.matchesItemEntity(entity as Entity, `$filter`)) {
                  val var10001: GeneratedPonderSupport = INSTANCE
                  val var10002: ItemStack = entity.getItem()
                  entity.setItem(var10001.applyPatchToItemStack(var10002, `$patch`))
                  if (INSTANCE.isLikelyEntityPatch(`$patch`)) {
                     INSTANCE.mergeEntityNbt(entity as Entity, `$patch`)
                  }
               }
            })
         } else if (selection != null) {
            scene.world().modifyEntitiesInside(ItemEntity::class.java, selection, { entity: ItemEntity ->
               val var10000: GeneratedPonderSupport = INSTANCE
               if (var10000.matchesItemEntity(entity as Entity, `$filter`)) {
                  val var10001: GeneratedPonderSupport = INSTANCE
                  val var10002: ItemStack = entity.getItem()
                  entity.setItem(var10001.applyPatchToItemStack(var10002, `$patch`))
                  if (INSTANCE.isLikelyEntityPatch(`$patch`)) {
                     INSTANCE.mergeEntityNbt(entity as Entity, `$patch`)
                  }
               }
            })
         }
      }
   }

   private fun tryParseEntityFilter(raw: String?): ResourceLocation? {
      return if (raw as java.lang.CharSequence == null || StringsKt.isBlank(raw)) null else ResourceLocation.tryParse(raw)
   }

   private fun normalizeEntityLinkId(rawLinkId: String?): String? {
      if (rawLinkId == null) {
         return null
      } else {
         val var3: java.lang.CharSequence = StringsKt.trim(rawLinkId).toString()
         return (if (var3.length() == 0) null else var3) as java.lang.String
      }
   }

   private fun registerEntityLink(
      context: com.atsuishio.superbwarfare.compat.ponder.GeneratedPonderSupport.Context?,
      rawLinkId: String?,
      link: ElementLink<EntityElement>
   ) {
      if (context != null) {
         val var10000: java.lang.String = this.normalizeEntityLinkId(rawLinkId)
         if (var10000 != null) {
            val `$this$getOrPut$iv`: java.util.Map = context.entityLinks
            val `value$iv`: Any = `$this$getOrPut$iv`.get(var10000)
            val var10: Any
            if (`value$iv` == null) {
               val var9: Any = ArrayList()
               `$this$getOrPut$iv`.put(var10000, var9)
               var10 = var9
            } else {
               var10 = `value$iv`
            }

            (var10 as java.util.List).add(link)
         }
      }
   }

   private fun linkedEntityTargets(context: com.atsuishio.superbwarfare.compat.ponder.GeneratedPonderSupport.Context?, linkId: String?): List<
         ElementLink<EntityElement>
      > {
      if (context == null) {
         return CollectionsKt.emptyList()
      } else {
         var var10000: java.util.List = context.entityLinks.get(linkId)
         if (var10000 != null) {
            var10000 = CollectionsKt.toList(var10000)
            if (var10000 != null) {
               return var10000
            }
         }

         return CollectionsKt.emptyList()
      }
   }

   private fun applyToLinkedEntities(
      scene: SceneBuilder,
      links: List<ElementLink<EntityElement>>,
      selection: Selection?,
      filter: (Entity) -> Boolean,
      action: (Entity) -> Unit
   ) {
      if (!links.isEmpty()) {
         scene.addInstruction(
            { ponderScene: PonderScene ->
               for (link in `$captured`) {
                  val var10000: EntityElement = ponderScene.resolve(link) as EntityElement
                  if (var10000 != null) {
                     var10000.ifPresent(
                        { entity: Entity ->
                           if (entity != null
                              && entity.isAlive()
                              && (`$selection` == null || `$selection`.test(entity.blockPosition()))
                              && `$filter`(entity) as java.lang.Boolean) {
                              `$action`(entity)
                           }
                        }
                     )
                  }
               }
            }
         )
      }
   }

   private fun matchesNonItemEntity(entity: Entity, filterLoc: ResourceLocation?): Boolean {
      return entity !is ItemEntity && this.matchesEntityType(entity, filterLoc)
   }

   private fun matchesEntityType(entity: Entity, filterLoc: ResourceLocation?): Boolean {
      return filterLoc == null || EntityType.getKey(entity.getType()) == filterLoc
   }

   private fun matchesItemEntity(entity: Entity, filterLoc: ResourceLocation?): Boolean {
      return (entity as? ItemEntity) != null && (filterLoc == null || BuiltInRegistries.ITEM.getKey((entity as? ItemEntity).getItem().getItem()) == filterLoc)
   }

   private fun selectionFromBounds(scene: SceneBuilder, pos1: BlockPos?, pos2: BlockPos?): Selection? {
      if (pos1 == null) {
         return null
      } else {
         var var10000: BlockPos = pos2
         if (pos2 == null) {
            var10000 = pos1
         }

         return scene.getScene().getSceneBuildingUtil().select().fromTo(pos1, var10000)
      }
   }

   private fun scheduleEntityMove(
      scene: SceneBuilder,
      linkedTargets: List<ElementLink<EntityElement>>?,
      selection: Selection?,
      filterLoc: ResourceLocation?,
      offset: Vec3?,
      duration: Int?,
      walkAnimation: Boolean?
   ) {
      if (offset != null && offset.lengthSqr() != 0.0) {
         val moveDuration: Int = RangesKt.coerceAtLeast(duration ?: 20, 0)
         if (moveDuration <= 0) {
            this.applyInstantEntityMove(scene, linkedTargets, selection, filterLoc, offset)
         } else {
            scene.addInstruction(
               GeneratedPonderSupport.EntityMoveInstruction(linkedTargets, selection, filterLoc, offset, walkAnimation == true, moveDuration) as PonderInstruction
            )
         }
      }
   }

   private fun applyInstantEntityMove(
      scene: SceneBuilder,
      linkedTargets: List<ElementLink<EntityElement>>?,
      selection: Selection?,
      filterLoc: ResourceLocation?,
      offset: Vec3
   ) {
      if (linkedTargets != null) {
         this.applyToLinkedEntities(scene, linkedTargets, selection, { it: Entity ->
            INSTANCE.matchesNonItemEntity(it, `$filterLoc`)
         }, { it: Entity ->
            INSTANCE.moveEntityInstant(it, `$offset`)
            Unit.INSTANCE
         })
      } else {
         scene.addInstruction(
            { ponderScene: PonderScene ->
               ponderScene.forEachWorldEntity(
                  Entity::class.java,
                  { entity: Entity ->
                     // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
                     // java.lang.NullPointerException: Cannot invoke "java.util.List.stream()" because the return value of "org.jetbrains.java.decompiler.modules.decompiler.stats.Statement.getExprents()" is null
                     //   at org.vineflower.kotlin.expr.KNewExprent.lambda$toJava$0(KNewExprent.java:128)
                     //   at java.base/java.util.stream.ReferencePipeline$7$1.accept(ReferencePipeline.java:273)
                     //   at java.base/java.util.ArrayList$ArrayListSpliterator.forEachRemaining(ArrayList.java:1708)
                     //   at java.base/java.util.stream.AbstractPipeline.copyInto(AbstractPipeline.java:509)
                     //   at java.base/java.util.stream.AbstractPipeline.wrapAndCopyInto(AbstractPipeline.java:499)
                     //   at java.base/java.util.stream.AbstractPipeline.evaluate(AbstractPipeline.java:575)
                     //   at java.base/java.util.stream.AbstractPipeline.evaluateToArrayNode(AbstractPipeline.java:260)
                     //   at java.base/java.util.stream.ReferencePipeline.toArray(ReferencePipeline.java:616)
                     //   at java.base/java.util.stream.ReferencePipeline.toArray(ReferencePipeline.java:622)
                     //   at java.base/java.util.stream.ReferencePipeline.toList(ReferencePipeline.java:627)
                     //   at org.vineflower.kotlin.expr.KNewExprent.toJava(KNewExprent.java:131)
                     //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.getCastedExprent(ExprProcessor.java:1054)
                     //   at org.jetbrains.java.decompiler.modules.decompiler.exps.InvocationExprent.appendParamList(InvocationExprent.java:1151)
                     //   at org.jetbrains.java.decompiler.modules.decompiler.exps.InvocationExprent.toJava(InvocationExprent.java:921)
                  }
               )
            }
         )
      }
   }

   private fun moveEntityInstant(entity: Entity, offset: Vec3) {
      if (entity.isAlive()) {
         val targetPos: Vec3 = entity.position().add(offset)
         entity.setPos(targetPos.x, targetPos.y, targetPos.z)
         entity.setDeltaMovement(Vec3.ZERO)
         entity.setOldPosAndRot()
         this.stopWalkAnimation(entity)
      }
   }

   private fun scheduleEntityClear(
      scene: SceneBuilder,
      linkedTargets: List<ElementLink<EntityElement>>?,
      selection: Selection?,
      filterLoc: ResourceLocation?,
      exitAnimation: String?,
      exitDuration: Int?,
      direction: String?
   ) {
      val exitOffset: Vec3 = this.entityExitOffset(exitAnimation, direction)
      val resolvedDuration: Int = RangesKt.coerceAtLeast(exitDuration ?: 20, 0)
      if (exitOffset != null && resolvedDuration > 0) {
         scene.addInstruction(
            GeneratedPonderSupport.EntityExitInstruction(linkedTargets, selection, filterLoc, exitOffset, resolvedDuration) as PonderInstruction
         )
      } else {
         this.applyInstantEntityClear(scene, linkedTargets, selection, filterLoc)
      }
   }

   private fun applyInstantEntityClear(
      scene: SceneBuilder,
      linkedTargets: List<ElementLink<EntityElement>>?,
      selection: Selection?,
      filterLoc: ResourceLocation?
   ) {
      if (linkedTargets != null) {
         this.applyToLinkedEntities(scene, linkedTargets, selection, { it: Entity ->
            INSTANCE.matchesNonItemEntity(it, `$filterLoc`)
         }, <unrepresentable>.INSTANCE)
      } else if (selection == null) {
         scene.world().modifyEntities(Entity::class.java, { entity: Entity ->
            val var10000: GeneratedPonderSupport = INSTANCE
            if (var10000.matchesNonItemEntity(entity, `$filterLoc`)) {
               entity.discard()
            }
         })
      } else {
         scene.world().modifyEntitiesInside(Entity::class.java, selection, { entity: Entity ->
            val var10000: GeneratedPonderSupport = INSTANCE
            if (var10000.matchesNonItemEntity(entity, `$filterLoc`)) {
               entity.discard()
            }
         })
      }
   }

   private fun entityEntranceOffset(entranceAnimationRaw: String?, directionRaw: String?): Vec3? {
      val animation: java.lang.String = this.normalizeEntranceAnimation(entranceAnimationRaw)
      return if (animation != null && !(animation == "none"))
         Vec3.atLowerCornerOf((if (animation == "simultaneous") this.parseDirection(directionRaw) else this.parseDirection(animation)).getNormal()).scale(-0.5)
         else
         null
      }

   private fun entityExitOffset(exitAnimationRaw: String?, directionRaw: String?): Vec3? {
      val animation: java.lang.String = this.normalizeEntranceAnimation(exitAnimationRaw)
      return if (animation != null && !(animation == "none"))
         Vec3.atLowerCornerOf((if (animation == "simultaneous") this.parseDirection(directionRaw) else this.parseDirection(animation)).getNormal()).scale(0.5)
         else
         null
      }

   private fun computeWalkAnimationSpeed(totalOffset: Vec3, durationTicks: Int): Float {
      return if (durationTicks <= 0) 0.0F else (float)Math.min(1.0, totalOffset.length() / ((double)durationTicks / 20.0) / 5.0)
   }

   private fun applyWalkAnimation(entity: Entity, speed: Float) {
      val var10000: LivingEntity = entity as? LivingEntity
      if ((entity as? LivingEntity) != null) {
         var10000.walkAnimation.update(RangesKt.coerceIn(speed, 0.0F, 1.0F), 0.4F)
      }
   }

   private fun stopWalkAnimation(entity: Entity) {
      val var10000: LivingEntity = entity as? LivingEntity
      if ((entity as? LivingEntity) != null) {
         var10000.walkAnimation.update(0.0F, 1.0F)
         if (var10000 is Mob) {
            (var10000 as Mob).setXxa(0.0F)
            (var10000 as Mob).setYya(0.0F)
            (var10000 as Mob).setZza(0.0F)
         }
      }
   }

   private fun parseEntityPatch(nbt: String?): CompoundTag? {
      if (nbt == null || StringsKt.isBlank(nbt)) {
         return null
      } else {
         val var6: GeneratedPonderSupport = this

         var `$this$parseEntityPatch_u24lambda_u2449`: GeneratedPonderSupport
         try {
            `$this$parseEntityPatch_u24lambda_u2449` = var6
            `$this$parseEntityPatch_u24lambda_u2449` = (GeneratedPonderSupport)Result.constructor_impl/* $VF was: constructor-impl */(TagParser.parseTag(nbt))
         } catch (var5: java.lang.Throwable) {
            `$this$parseEntityPatch_u24lambda_u2449` = (GeneratedPonderSupport)Result.constructor_impl/* $VF was: constructor-impl */(
               ResultKt.createFailure(var5)
            )
         }

         return (
            if (Result.isFailure_impl/* $VF was: isFailure-impl */(`$this$parseEntityPatch_u24lambda_u2449`))
               null
               else
               `$this$parseEntityPatch_u24lambda_u2449`
         ) as CompoundTag
      }
   }

   private fun applyAnimatedSetBlock(
      scene: SceneBuilder,
      context: com.atsuishio.superbwarfare.compat.ponder.GeneratedPonderSupport.Context,
      state: BlockState,
      pos1: BlockPos,
      pos2: BlockPos,
      nbt: String?,
      entranceAnimation: String,
      entranceDuration: Int?,
      entranceInterval: Int?,
      smartDisplay: Boolean?,
      linkId: String?,
      direction: String?
   ) {
      var var10000: java.lang.String
      run label44@{
         this.ensureSceneCanShowRange(scene, pos1, pos2, false)
         val selection: Selection = scene.getScene().getSceneBuildingUtil().select().fromTo(pos1, pos2)
         scene.world().setBlocks(selection, state, false)
         this.applySetBlockNbtPatch(scene, nbt, selection)
         if (linkId != null) {
            var10000 = StringsKt.trim(linkId).toString()
            if (var10000 != null) {
               return@label44
            }
         }

         var10000 = ""
      }

      var key: java.lang.String = var10000
      if (var10000.length() == 0) {
         key = this.autoLinkId(context)
      }

      this.applyAnimatedShowSectionAndMerge(
         scene,
         context,
         key,
         context.sectionLinks.get(key),
         pos1,
         pos2,
         entranceAnimation,
         this.parseDirection(direction),
         RangesKt.coerceAtLeast(entranceDuration ?: 20, 0),
         RangesKt.coerceAtLeast(entranceInterval ?: 1, 0),
         !(smartDisplay == false)
      )
      this.updateVisibleRange(context, pos1, pos2, true)
   }

   private fun applySetBlockNbtPatch(scene: SceneBuilder, nbt: String?, selection: Selection) {
      if (nbt != null && !StringsKt.isBlank(nbt)) {
         val var9: GeneratedPonderSupport = this

         try {
            var var10: GeneratedPonderSupport = var9
            scene.world().modifyBlockEntityNBT(selection, BlockEntity::class.java, { it: CompoundTag ->
               it.merge(`$patch`.copy())
            }, true)
            var10 = (GeneratedPonderSupport)Result.constructor_impl/* $VF was: constructor-impl */(Unit.INSTANCE)
         } catch (var8: java.lang.Throwable) {
            val `$this$applySetBlockNbtPatch_u24lambda_u2451`: Any = Result.constructor_impl/* $VF was: constructor-impl */(ResultKt.createFailure(var8))
         }
      }
   }

   private fun ensureSceneCanShowRange(scene: SceneBuilder, pos1: BlockPos, pos2: BlockPos, forceVisibleNow: Boolean) {
      scene.addInstruction({ ps: PonderScene ->
         ps.getWorld().getBounds().encapsulate(`$minPos`)
         ps.getWorld().getBounds().encapsulate(`$maxPos`)
         if (!`$forceVisibleNow`) {
            if (!ps.getBaseWorldSection().isEmpty()) {
               ps.getBaseWorldSection().erase(`$selection`)
               ps.getBaseWorldSection().queueRedraw()
            }
         } else {
            if (ps.getBaseWorldSection().isEmpty()) {
               ps.getBaseWorldSection().set(ps.getSceneBuildingUtil().select().everywhere())
               ps.getBaseWorldSection().setVisible(true)
               ps.getBaseWorldSection().setFade(1.0F)
            } else {
               ps.getBaseWorldSection().add(`$selection`)
            }

            ps.getBaseWorldSection().queueRedraw()
         }
      })
   }

   private fun resolveSectionLink(
      scene: SceneBuilder,
      context: com.atsuishio.superbwarfare.compat.ponder.GeneratedPonderSupport.Context,
      linkId: String?,
      pos1: BlockPos?,
      pos2: BlockPos?
   ): ElementLink<WorldSectionElement>? {
      var var10000: java.lang.String
      run label49@{
         if (linkId != null) {
            var10000 = StringsKt.trim(linkId).toString()
            if (var10000 != null) {
               return@label49
            }
         }

         var10000 = ""
      }

      if (var10000.length() > 0) {
         val targetPos2: ElementLink = context.sectionLinks.get(var10000)
         if (targetPos2 != null) {
            return targetPos2
         }
      }

      if (pos1 == null) {
         return null
      } else {
         var var14: BlockPos = pos2
         if (pos2 == null) {
            var14 = pos1
         }

         val created: ElementLink = scene.world().showIndependentSectionImmediately(scene.getScene().getSceneBuildingUtil().select().fromTo(pos1, var14))
         context.sectionLinks.put((if (var10000.length() == 0) INSTANCE.autoLinkId(context) else var10000) as java.lang.String, created)
         this.updateVisibleRange(context, pos1, var14, true)
         return created
      }
   }

   private fun applyAnimatedShowSectionAndMerge(
      scene: SceneBuilder,
      context: com.atsuishio.superbwarfare.compat.ponder.GeneratedPonderSupport.Context,
      linkId: String,
      existing: ElementLink<WorldSectionElement>?,
      pos1: BlockPos,
      pos2: BlockPos,
      entranceAnimation: String,
      entryDirection: Direction,
      rowDuration: Int,
      rowInterval: Int,
      smartDisplay: Boolean
   ) {
      var groups: java.util.List = this.orderedLayerGroups(pos1, pos2, entranceAnimation)
      if (smartDisplay) {
         groups = this.filterVisibleGroups(groups, context)
      }

      if (!groups.isEmpty()) {
         val groupSelections: java.util.List = this.prepareAnimatedRevealSelections(scene, existing, groups, this.snapshotOtherSectionLinks(context, existing))
         if (!groupSelections.isEmpty()) {
            var working: ElementLink = existing

            for (groupSelection in groupSelections) {
               if (working == null) {
                  val target: DisplayWorldSectionInstruction = DisplayWorldSectionInstruction(rowDuration, entryDirection, groupSelection, null)
                  scene.addInstruction(target as PonderInstruction)
                  working = target.createLink(scene.getScene())
                  context.sectionLinks.put(linkId, working)
               } else {
                  scene.addInstruction(DisplayWorldSectionInstruction(rowDuration, entryDirection, groupSelection, { 
                     `$scene`.getScene().resolve(`$target`) as WorldSectionElement
                  }) as PonderInstruction)
               }

               scene.idle(rowInterval)
            }
         }
      }
   }

   private fun prepareAnimatedRevealSelections(
      scene: SceneBuilder,
      existing: ElementLink<WorldSectionElement>?,
      groups: List<List<BlockPos>>,
      otherSectionLinks: List<ElementLink<WorldSectionElement>>
   ): List<Selection> {
      val selections: ArrayList = ArrayList()
      var minX: Int = Integer.MAX_VALUE
      var minY: Int = Integer.MAX_VALUE
      var minZ: Int = Integer.MAX_VALUE
      var maxX: Int = Integer.MIN_VALUE
      var maxY: Int = Integer.MIN_VALUE
      var maxZ: Int = Integer.MIN_VALUE

      for (maxPos in groups) {
         if (!maxPos.isEmpty()) {
            selections.add(this.selectionForGroup(scene, maxPos))

            for (priorSections in maxPos) {
               minX = Math.min(minX, priorSections.getX())
               minY = Math.min(minY, priorSections.getY())
               minZ = Math.min(minZ, priorSections.getZ())
               maxX = Math.max(maxX, priorSections.getX())
               maxY = Math.max(maxY, priorSections.getY())
               maxZ = Math.max(maxZ, priorSections.getZ())
            }
         }
      }

      if (selections.isEmpty()) {
         return selections
      } else {
         scene.addInstruction({ ps: PonderScene ->
            ps.getWorld().getBounds().encapsulate(`$minPos`)
            ps.getWorld().getBounds().encapsulate(`$maxPos`)
            if (!ps.getBaseWorldSection().isEmpty()) {
               for (link in `$revealSelections`) {
                  ps.getBaseWorldSection().erase(link)
               }

               ps.getBaseWorldSection().queueRedraw()
            }

            if (`$existing` != null) {
               val var11: WorldSectionElement = ps.resolve(`$existing`) as WorldSectionElement
               if (var11 != null) {
                  for (element in `$revealSelections`) {
                     var11.erase(element)
                  }

                  var11.queueRedraw()
               }
            }

            for (var14 in `$priorSections`) {
               val var10000: WorldSectionElement = ps.resolve(var14) as WorldSectionElement
               if (var10000 != null) {
                  val var15: WorldSectionElement = var10000

                  for (revealSelection in `$revealSelections`) {
                     var15.erase(revealSelection)
                  }

                  var15.queueRedraw()
               }
            }
         })
         return selections
      }
   }

   private fun selectionForGroup(scene: SceneBuilder, group: List<BlockPos>): Selection {
      var selection: Selection = scene.getScene().getSceneBuildingUtil().select().position(group.get(0) as BlockPos)
      var i: Int = 1

      for (var5 in group.size()..i) {
         selection = selection.add(scene.getScene().getSceneBuildingUtil().select().position(group.get(i) as BlockPos))
      }

      return selection
   }

   private fun orderedLayerGroups(pos1: BlockPos, pos2: BlockPos, entranceAnimation: String?): List<List<BlockPos>> {
      val minX: Int = Math.min(pos1.getX(), pos2.getX())
      val minY: Int = Math.min(pos1.getY(), pos2.getY())
      val minZ: Int = Math.min(pos1.getZ(), pos2.getZ())
      val maxX: Int = Math.max(pos1.getX(), pos2.getX())
      val maxY: Int = Math.max(pos1.getY(), pos2.getY())
      val maxZ: Int = Math.max(pos1.getZ(), pos2.getZ())
      val positions: ArrayList = ArrayList()
      var tieBreaker: Int = minY
      if (minY <= maxY) {
         while (true) {
            var comparator: Int = minZ
            if (minZ <= maxZ) {
               while (true) {
                  var layerKey: Int = minX
                  if (minX <= maxX) {
                     while (true) {
                        positions.add(BlockPos(layerKey, tieBreaker, comparator))
                        if (layerKey == maxX) {
                           break
                        }

                        layerKey++
                     }
                  }

                  if (comparator == maxZ) {
                     break
                  }

                  comparator++
               }
            }

            if (tieBreaker == maxY) {
               break
            }

            tieBreaker++
         }
      }

      var var10000: Comparator
      run label145@{
         val var20: Comparator = Comparator.comparingInt({ p0: Any ->
            (`$tmp0`(p0) as java.lang.Number).intValue()
         }).thenComparingInt({ p0: Any ->
            (`$tmp0`(p0) as java.lang.Number).intValue()
         }).thenComparingInt({ p0: Any ->
            (`$tmp0`(p0) as java.lang.Number).intValue()
         })
         if (entranceAnimation != null) {
            when (entranceAnimation.hashCode()) {
               3739 -> {
                  if (entranceAnimation.equals("up")) {
                     var10000 = Comparator.comparingInt({ p0: Any ->
                        (`$tmp0`(p0) as java.lang.Number).intValue()
                     }).thenComparing(var20)
                     return@label145
                  }
               }
               3089570 -> {
                  if (entranceAnimation.equals("down")) {
                     var10000 = Comparator.comparingInt({ p0: Any ->
                        (`$tmp0`(p0) as java.lang.Number).intValue()
                     }).reversed().thenComparing(var20)
                     return@label145
                  }
               }
               3105789 -> {
                  if (entranceAnimation.equals("east")) {
                     var10000 = Comparator.comparingInt({ p0: Any ->
                        (`$tmp0`(p0) as java.lang.Number).intValue()
                     }).thenComparing(var20)
                     return@label145
                  }
               }
               3645871 -> {
                  if (entranceAnimation.equals("west")) {
                     var10000 = Comparator.comparingInt({ p0: Any ->
                        (`$tmp0`(p0) as java.lang.Number).intValue()
                     }).reversed().thenComparing(var20)
                     return@label145
                  }
               }
               105007365 -> {
                  if (entranceAnimation.equals("north")) {
                     var10000 = Comparator.comparingInt({ p0: Any ->
                        (`$tmp0`(p0) as java.lang.Number).intValue()
                     }).reversed().thenComparing(var20)
                     return@label145
                  }
               }
               109627853 -> {
                  if (entranceAnimation.equals("south")) {
                     var10000 = Comparator.comparingInt({ p0: Any ->
                        (`$tmp0`(p0) as java.lang.Number).intValue()
                     }).thenComparing(var20)
                     return@label145
                  }
               }
               else -> {}
            }
         }

         var10000 = var20
      }

      run label155@{
         run label154@{
            run label153@{
               CollectionsKt.sortWith(positions, var10000)
               if (entranceAnimation != null) {
                  when (entranceAnimation.hashCode()) {
                     -1002697093 -> {
                        if (entranceAnimation.equals("simultaneous")) {
                           var10000 = { var0: BlockPos ->
                              0
                           }
                           return@label155
                        }
                     }
                     3105789 -> {
                        if (entranceAnimation.equals("east")) {
                           return@label153
                        }
                     }
                     3645871 -> {
                        if (entranceAnimation.equals("west")) {
                           return@label153
                        }
                     }
                     105007365 -> {
                        if (entranceAnimation.equals("north")) {
                           return@label154
                        }
                     }
                     109627853 -> {
                        if (entranceAnimation.equals("south")) {
                           return@label154
                        }
                     }
                     else -> {}
                  }
               }

               var10000 = { pos: BlockPos ->
                  pos.getY()
               }
               return@label155
            }

            var10000 = { pos: BlockPos ->
               pos.getX()
            }
            return@label155
         }

         var10000 = { pos: BlockPos ->
            pos.getZ()
         }
      }

      val var23: Function1 = var10000
      val var24: ArrayList = ArrayList()
      var currentGroup: java.util.List = null
      var currentKey: Int = Integer.MIN_VALUE
      val var26: java.util.Iterator = positions.iterator()
      val var17: java.util.Iterator = var26

      while (var17.hasNext()) {
         var10000 = (Comparator)var17.next()
         val pos: BlockPos = var10000 as BlockPos
         val key: Int = (var23(var10000 as BlockPos) as java.lang.Number).intValue()
         if (currentGroup == null || key != currentKey) {
            currentGroup = ArrayList()
            var24.add(currentGroup)
            currentKey = key
         }

         currentGroup.add(pos)
      }

      return var24
   }

   private fun filterVisibleGroups(groups: List<List<BlockPos>>, context: com.atsuishio.superbwarfare.compat.ponder.GeneratedPonderSupport.Context): List<
         List<BlockPos>
      > {
      val filtered: ArrayList = ArrayList()

      for (group in groups) {
         val pending: ArrayList = ArrayList()

         for (pos in group) {
            if (!this.isBlockVisible(context, pos.asLong())) {
               pending.add(pos)
            }
         }

         if (!pending.isEmpty()) {
            filtered.add(pending)
         }
      }

      return filtered
   }

   private fun updateVisibleRange(
      context: com.atsuishio.superbwarfare.compat.ponder.GeneratedPonderSupport.Context,
      pos1: BlockPos?,
      pos2: BlockPos?,
      visible: Boolean
   ) {
      if (pos1 != null) {
         var var10000: BlockPos = pos2
         if (pos2 == null) {
            var10000 = pos1
         }

         val minX: Int = Math.min(pos1.getX(), var10000.getX())
         val minY: Int = Math.min(pos1.getY(), var10000.getY())
         val minZ: Int = Math.min(pos1.getZ(), var10000.getZ())
         val maxX: Int = Math.max(pos1.getX(), var10000.getX())
         val maxY: Int = Math.max(pos1.getY(), var10000.getY())
         val maxZ: Int = Math.max(pos1.getZ(), var10000.getZ())
         var y: Int = minY
         if (minY <= maxY) {
            while (true) {
               var z: Int = minZ
               if (minZ <= maxZ) {
                  while (true) {
                     var x: Int = minX
                     if (minX <= maxX) {
                        while (true) {
                           val key: Long = BlockPos.asLong(x, y, z)
                           if (context.allBlocksVisible) {
                              if (visible) {
                                 context.hiddenBlockKeys.remove(key)
                              } else {
                                 context.hiddenBlockKeys.add(key)
                              }
                           } else if (visible) {
                              context.visibleBlockKeys.add(key)
                           } else {
                              context.visibleBlockKeys.remove(key)
                           }

                           if (x == maxX) {
                              break
                           }

                           x++
                        }
                     }

                     if (z == maxZ) {
                        break
                     }

                     z++
                  }
               }

               if (y == maxY) {
                  break
               }

               y++
            }
         }
      }
   }

   private fun isBlockVisible(context: com.atsuishio.superbwarfare.compat.ponder.GeneratedPonderSupport.Context, key: Long): Boolean {
      return if (context.allBlocksVisible) !context.hiddenBlockKeys.contains(key) else context.visibleBlockKeys.contains(key)
   }

   private fun autoLinkId(context: com.atsuishio.superbwarfare.compat.ponder.GeneratedPonderSupport.Context): String {
      return "section_${context.sectionLinks.size() + 1}"
   }

   private fun snapshotOtherSectionLinks(
      context: com.atsuishio.superbwarfare.compat.ponder.GeneratedPonderSupport.Context,
      exclude: ElementLink<WorldSectionElement>?
   ): List<ElementLink<WorldSectionElement>> {
      val var10000: java.util.Collection = context.sectionLinks.values()
      val `$this$filterTo$iv`: java.lang.Iterable = var10000
      val `destination$iv`: java.util.Collection = ArrayList()

      for (`element$iv` in `$this$filterTo$iv`) {
         if (`element$iv` as ElementLink != exclude) {
            `destination$iv`.add(`element$iv`)
         }
      }

      return `destination$iv` as MutableList<ElementLink<WorldSectionElement>>
   }

   private fun eraseSelectionFromOtherSections(
      scene: SceneBuilder,
      context: com.atsuishio.superbwarfare.compat.ponder.GeneratedPonderSupport.Context,
      exclude: ElementLink<WorldSectionElement>?,
      selection: Selection
   ) {
      val others: java.util.List = this.snapshotOtherSectionLinks(context, exclude)
      if (!others.isEmpty()) {
         scene.addInstruction({ ps: PonderScene ->
            for (link in `$snap`) {
               val var10000: WorldSectionElement = ps.resolve(link) as WorldSectionElement
               if (var10000 != null) {
                  var10000.erase(`$selection`)
                  var10000.queueRedraw()
               }
            }
         })
      }
   }

   private fun normalizeEntranceAnimation(raw: String?): String? {
      if (raw == null || StringsKt.isBlank(raw)) {
         return null
      } else {
         val var3: java.lang.String = StringsKt.trim(raw).toString()
val var10000: Locale = Locale.ROOT
val var5: java.lang.String = var3.toLowerCase(var10000)
         when (var5.hashCode()) {
            -2054878031 -> {
               if (var5.equals("west_to_east")) {
                  return "east"
               }
            }
            -1855428227 -> {
               if (var5.equals("bottom-up")) {
                  return "up"
               }
            }
            -1484988751 -> {
               if (var5.equals("east_to_west")) {
                  return "west"
               }
            }
            -1118360059 -> {
               if (var5.equals("top_to_bottom")) {
                  return "down"
               }
            }
            -1085344219 -> {
               if (var5.equals("bottom_to_top")) {
                  return "up"
               }
            }
            -1012657638 -> {
               if (var5.equals("top-down")) {
                  return "down"
               }
            }
            -1002697093 -> {
               if (var5.equals("simultaneous")) {
                  return "simultaneous"
               }
            }
            -893857677 -> {
               if (var5.equals("south_to_north")) {
                  return "north"
               }
            }
            -814117115 -> {
               if (var5.equals("north-south")) {
                  return "south"
               }
            }
            3739 -> {
               if (var5.equals("up")) {
                  return "up"
               }
            }
            26080 -> {
               if (var5.equals("无")) {
                  return "none"
               }
            }
            693098 -> {
               if (var5.equals("同时")) {
                  return "simultaneous"
               }
            }
            846961 -> {
               if (var5.equals("(无)")) {
                  return "none"
               }
            }
            3089570 -> {
               if (var5.equals("down")) {
                  return "down"
               }
            }
            3105789 -> {
               if (var5.equals("east")) {
                  return "east"
               }
            }
            3387192 -> {
               if (var5.equals("none")) {
                  return "none"
               }
            }
            3645871 -> {
               if (var5.equals("west")) {
                  return "west"
               }
            }
            19871077 -> {
               if (var5.equals("上到下")) {
                  return "down"
               }
            }
            19872037 -> {
               if (var5.equals("下到上")) {
                  return "up"
               }
            }
            19903595 -> {
               if (var5.equals("东到西")) {
                  return "west"
               }
            }
            21115006 -> {
               if (var5.equals("北到南")) {
                  return "south"
               }
            }
            21176446 -> {
               if (var5.equals("南到北")) {
                  return "north"
               }
            }
            34498475 -> {
               if (var5.equals("西到东")) {
                  return "east"
               }
            }
            105007365 -> {
               if (var5.equals("north")) {
                  return "north"
               }
            }
            109627853 -> {
               if (var5.equals("south")) {
                  return "south"
               }
            }
            620874711 -> {
               if (var5.equals("从上到下")) {
                  return "down"
               }
            }
            620875671 -> {
               if (var5.equals("从下到上")) {
                  return "up"
               }
            }
            620907229 -> {
               if (var5.equals("从东到西")) {
                  return "west"
               }
            }
            622118640 -> {
               if (var5.equals("从北到南")) {
                  return "south"
               }
            }
            622180080 -> {
               if (var5.equals("从南到北")) {
                  return "north"
               }
            }
            635502109 -> {
               if (var5.equals("从西到东")) {
                  return "east"
               }
            }
            1251307779 -> {
               if (var5.equals("north_to_south")) {
                  return "south"
               }
            }
            1734497663 -> {
               if (var5.equals("east-west")) {
                  return "west"
               }
            }
            1940822363 -> {
               if (var5.equals("west-east")) {
                  return "east"
               }
            }
            1954011397 -> {
               if (var5.equals("south-north")) {
                  return "north"
               }
            }
            else -> {}
         }

         return null
      }
   }

   private fun parseDirection(raw: String?): Direction {
      if (raw == null || StringsKt.isBlank(raw)) {
         return Direction.DOWN
      } else {
         val var10000: Locale = Locale.ROOT
val var5: java.lang.String = raw.toLowerCase(var10000)
         when (var5.hashCode()) {
            3739 -> {
               if (var5.equals("up")) {
                  return Direction.UP
               }
            }
            3105789 -> {
               if (var5.equals("east")) {
                  return Direction.EAST
               }
            }
            3645871 -> {
               if (var5.equals("west")) {
                  return Direction.WEST
               }
            }
            105007365 -> {
               if (var5.equals("north")) {
                  return Direction.NORTH
               }
            }
            109627853 -> {
               if (var5.equals("south")) {
                  return Direction.SOUTH
               }
            }
            else -> {}
         }

         return Direction.DOWN
      }
   }

   private fun parsePointing(raw: String?): Pointing {
      if (raw == null || StringsKt.isBlank(raw)) {
         return Pointing.DOWN
      } else {
         val var10000: Locale = Locale.ROOT
val var5: java.lang.String = raw.toLowerCase(var10000)
         when (var5.hashCode()) {
            3739 -> {
               if (var5.equals("up")) {
                  return Pointing.UP
               }
            }
            3317767 -> {
               if (var5.equals("left")) {
                  return Pointing.LEFT
               }
            }
            108511772 -> {
               if (var5.equals("right")) {
                  return Pointing.RIGHT
               }
            }
            else -> {}
         }

         return Pointing.DOWN
      }
   }

   private fun parseSoundSource(raw: String?): SoundSource {
      if (raw == null || StringsKt.isBlank(raw)) {
         return SoundSource.MASTER
      } else {
         val var7: GeneratedPonderSupport = this

         var `$this$parseSoundSource_u24lambda_u2480`: GeneratedPonderSupport
         try {
            `$this$parseSoundSource_u24lambda_u2480` = var7
            val var10000: Locale = Locale.ROOT
            val var11: java.lang.String = raw.toUpperCase(var10000)
            `$this$parseSoundSource_u24lambda_u2480` = (GeneratedPonderSupport)Result.constructor_impl/* $VF was: constructor-impl */(
               SoundSource.valueOf(var11)
            )
         } catch (var6: java.lang.Throwable) {
            `$this$parseSoundSource_u24lambda_u2480` = (GeneratedPonderSupport)Result.constructor_impl/* $VF was: constructor-impl */(
               ResultKt.createFailure(var6)
            )
         }

         val var10: SoundSource = SoundSource.MASTER
         return (
            if (Result.isFailure_impl/* $VF was: isFailure-impl */(`$this$parseSoundSource_u24lambda_u2480`))
               var10
               else
               `$this$parseSoundSource_u24lambda_u2480`
         ) as SoundSource
      }
   }

   private fun parsePalette(raw: String?): PonderPalette? {
      if (raw == null || StringsKt.isBlank(raw)) {
         return null
      } else {
         val var3: java.lang.String = StringsKt.trim(raw).toString()
val var10000: Locale = Locale.ROOT
val var5: java.lang.String = var3.toLowerCase(var10000)
         when (var5.hashCode()) {
            -1078030475 -> {
               if (var5.equals("medium")) {
                  return PonderPalette.MEDIUM
               }
            }
            -1005512447 -> {
               if (var5.equals("output")) {
                  return PonderPalette.OUTPUT
               }
            }
            112785 -> {
               if (var5.equals("red")) {
                  return PonderPalette.RED
               }
            }
            3027034 -> {
               if (var5.equals("blue")) {
                  return PonderPalette.BLUE
               }
            }
            3135580 -> {
               if (var5.equals("fast")) {
                  return PonderPalette.FAST
               }
            }
            3533313 -> {
               if (var5.equals("slow")) {
                  return PonderPalette.SLOW
               }
            }
            93818879 -> {
               if (var5.equals("black")) {
                  return PonderPalette.BLACK
               }
            }
            98619139 -> {
               if (var5.equals("green")) {
                  return PonderPalette.GREEN
               }
            }
            100358090 -> {
               if (var5.equals("input")) {
                  return PonderPalette.INPUT
               }
            }
            113101865 -> {
               if (var5.equals("white")) {
                  return PonderPalette.WHITE
               }
            }
            else -> {}
         }

         return null
      }
   }

   private fun applyBlockProperties(state: BlockState, blockProperties: Map<String, String>?): BlockState {
      if (blockProperties == null || blockProperties.isEmpty()) {
         return state
      } else {
         val var11: StateDefinition = state.getBlock().getStateDefinition()
         var result: BlockState = state

         for (var6 in blockProperties.entrySet()) {
            val value: java.lang.String = var6.getValue() as java.lang.String
            val property: Property = var11.getProperty(var6.getKey() as java.lang.String)
            if (property != null) {
               result = this.setPropertyValue(result, property, value)
            }
         }

         return result
      }
   }

   private fun <T : Comparable<T>> setPropertyValue(state: BlockState, property: Property<T>, value: String): BlockState {
      val var4: Any = property.getValue(value).map({ p0: Any ->
         `$tmp0`(p0) as BlockState
      }).orElseGet({ 
         `$state`
      })
      return var4 as BlockState
   }

   private fun parseItemStackSpec(raw: String?, nbtOverride: String?): ItemStack? {
      if (raw == null || StringsKt.isBlank(raw)) {
         return null
      } else {
         val var16: java.lang.String = StringsKt.trim(raw).toString()
         var itemIdPart: java.lang.String = var16
         var nbtPart: java.lang.String = null
         val brace: Int = StringsKt.indexOf$default(var16, '{', 0, false, 6, null)
         if (brace >= 0) {
            var var10000: java.lang.String = var16.substring(0, brace)
            itemIdPart = StringsKt.trim(var10000).toString()
            var10000 = var16.substring(brace)
            nbtPart = StringsKt.trim(var10000).toString()
         }

         val itemLoc: ResourceLocation = ResourceLocation.tryParse(itemIdPart)
         val var24: Item = if (itemLoc != null) BuiltInRegistries.ITEM.getOptional(itemLoc).orElse(null) as Item else null
         if (var24 == null) {
            return null
         } else {
            val stack: ItemStack = ItemStack(var24 as ItemLike)
            val var17: java.lang.String = if (nbtOverride as java.lang.CharSequence == null || StringsKt.isBlank(nbtOverride))
               nbtPart
               else
               StringsKt.trim(nbtOverride).toString()
               if (var17 != null && !StringsKt.isBlank(var17) && !(var17 == "{}")) {
               val var20: GeneratedPonderSupport = this

               try {
                  var var21: GeneratedPonderSupport = var20
                  val tag: CompoundTag = TagParser.parseTag(var17)
                  if (!tag.isEmpty()) {
                     tag = stack
                  }

                  var21 = (GeneratedPonderSupport)Result.constructor_impl/* $VF was: constructor-impl */(Unit.INSTANCE)
               } catch (var15: java.lang.Throwable) {
                  val `$this$parseItemStackSpec_u24lambda_u2485`: Any = Result.constructor_impl/* $VF was: constructor-impl */(ResultKt.createFailure(var15))
               }
            }

            return stack
         }
      }
   }

   private fun applyPatchToItemStack(base: ItemStack, patch: CompoundTag): ItemStack {
      val copy: ItemStack = base.copy()
      var itemPatch: CompoundTag = patch
      if (patch.contains("Item", 10)) {
         val tag: CompoundTag = patch.getCompound("Item")
         val var10000: CompoundTag
         if (tag.contains("tag", 10)) {
            val var6: CompoundTag = tag.getCompound("tag")
            var10000 = var6
         } else {
            var10000 = CompoundTag()
         }

         itemPatch = var10000
      }

      if (!itemPatch.isEmpty()) {
         val var7: CompoundTag = tag
         if (var7 != null) {
            var7.merge(itemPatch.copy())
         }

         tag = copy
      }

      return copy
   }

   private fun isLikelyEntityPatch(patch: CompoundTag): Boolean {
      return patch.contains("Item", 10)
         || patch.contains("Age")
         || patch.contains("PickupDelay")
         || patch.contains("Health")
         || patch.contains("Motion")
         || patch.contains("Pos")
         || patch.contains("Rotation")
         || patch.contains("NoGravity")
         || patch.contains("Glowing")
         || patch.contains("Invulnerable")
         || patch.contains("UUID")
         || patch.contains("Tags")
      }

   private fun mergeEntityNbt(entity: Entity, patch: CompoundTag) {
      val data: CompoundTag = CompoundTag()
      entity.saveWithoutId(data)
      data.merge(patch.copy())
      entity.load(data)
   }

   @JvmStatic
   public fun showExtraStructure(
      scene: SceneBuilder,
      context: com.atsuishio.superbwarfare.compat.ponder.GeneratedPonderSupport.Context,
      structureAssetId: ResourceLocation?,
      base: BlockPos?,
      rotationDegrees: Int,
      replaceAir: Boolean,
      immediateDisplayFlag: Boolean?,
      spawnParticlesFlag: Boolean?,
      entranceAnimation: String?,
      entranceDuration: Int?,
      entranceInterval: Int?,
      smartDisplayFlag: Boolean?,
      linkIdRaw: String?,
      directionRaw: String?
   ) {
      if (structureAssetId != null && base != null) {
         var var47: CompoundTag
         try {
            val placed: Optional = mc.getResourceManager().getResource(structureAssetId)
            if (placed.isEmpty()) {
               LOGGER.warn("show_extra_structure resource not found: {}", structureAssetId)
               return
            }

            val minY: Closeable = (placed.get() as Resource).open()
            var minZ: java.lang.Throwable = null

            var var51: CompoundTag
            try {
               var51 = NbtIo.read(DataInputStream(BufferedInputStream(GZIPInputStream(minY as InputStream))), NbtAccounter.create(536870912L))
            } catch (var44: java.lang.Throwable) {
               minZ = var44
               throw var44
            } finally {
               CloseableKt.closeFinally(minY, minZ)
            }

            var47 = var51
         } catch (var46: Exception) {
            LOGGER.warn("show_extra_structure failed to read {}: {}", structureAssetId, var46.getMessage())
            return
         }

         val var48: java.util.List = INSTANCE.planExtraStructure(var47, base, rotationDegrees, !replaceAir)
         if (!var48.isEmpty()) {
            var minX: Int = Integer.MAX_VALUE
            var var49: Int = Integer.MAX_VALUE
            var var50: Int = Integer.MAX_VALUE
            var var52: Int = Integer.MIN_VALUE
            var var53: Int = Integer.MIN_VALUE
            var maxZ: Int = Integer.MIN_VALUE

            for (maxCorner in var48) {
               minX = Math.min(minX, maxCorner.pos.getX())
               var49 = Math.min(var49, maxCorner.pos.getY())
               var50 = Math.min(var50, maxCorner.pos.getZ())
               var52 = Math.max(var52, maxCorner.pos.getX())
               var53 = Math.max(var53, maxCorner.pos.getY())
               maxZ = Math.max(maxZ, maxCorner.pos.getZ())
            }

            val var54: BlockPos = BlockPos(minX, var49, var50)
            val var55: BlockPos = BlockPos(var52, var53, maxZ)
            val anim: java.lang.String = INSTANCE.normalizeEntranceAnimation(entranceAnimation)
            val simultaneous: Boolean = anim == "simultaneous"
            val animatedReveal: Boolean = simultaneous || anim != null && !(anim == "none") && !simultaneous
            val placeVisible: Boolean = !animatedReveal && !(immediateDisplayFlag == false)
            val particles: Boolean = placeVisible && !(spawnParticlesFlag == false)
            val placedStrips: java.util.List = INSTANCE.segmentExtraForAnimation(var48, "up")
            var revealGroups: java.util.List = placedStrips
            var revealInterval: Int = 0
            var linkId: java.lang.String = ""
            var direction: Direction = Direction.DOWN
            var rowDuration: Int = 20
            if (animatedReveal) {
               var var10000: java.lang.String
               run label298@{
                  if (linkIdRaw != null) {
                     var10000 = StringsKt.trim(linkIdRaw).toString()
                     if (var10000 != null) {
                        return@label298
                     }
                  }

                  var10000 = ""
               }

               linkId = var10000
               if (var10000.length() == 0) {
                  linkId = INSTANCE.autoLinkId(context)
               }

               direction = INSTANCE.parseDirection(directionRaw)
               rowDuration = RangesKt.coerceAtLeast(entranceDuration ?: 20, 0)
               val working: Int = RangesKt.coerceAtLeast(entranceInterval ?: 1, 0)
               val b: Boolean = !(smartDisplayFlag == false)
               if (simultaneous) {
                  revealGroups = placedStrips
                  revealInterval = 0
               } else {
                  revealGroups = INSTANCE.segmentExtraForAnimation(var48, anim)
                  revealInterval = working
               }

               if (b) {
                  revealGroups = INSTANCE.filterVisibleGroups(revealGroups, context)
               }

               INSTANCE.ensureSceneCanShowExtra(scene, var54, var55, revealGroups, false)
            } else {
               INSTANCE.ensureSceneCanShowExtra(scene, var54, var55, placedStrips, placeVisible)
            }

            for (var58 in var48) {
               scene.world().setBlock(var58.pos, var58.state, particles)
               if (var58.nbt != null && !var58.nbt.isEmpty()) {
                  scene.world()
                     .modifyBlockEntityNBT(scene.getScene().getSceneBuildingUtil().select().position(var58.pos), BlockEntity::class.java, { it: CompoundTag ->
                        it.merge(`$patch`.copy())
                     }, true)
                  }
            }

            if (!animatedReveal) {
               INSTANCE.applyExtraPlacedVisibility(context, var48, placeVisible)
            } else if (revealGroups.isEmpty()) {
               INSTANCE.applyExtraPlacedVisibility(context, var48, true)
            } else {
               var var57: ElementLink = context.sectionLinks.get(linkId)

               for (var60 in revealGroups) {
                  if (!var60.isEmpty()) {
                     val var61: Selection = INSTANCE.selectionForGroup(scene, var60)
                     if (var57 == null) {
                        val target: DisplayWorldSectionInstruction = DisplayWorldSectionInstruction(rowDuration, direction, var61, null)
                        scene.addInstruction(target as PonderInstruction)
                        var57 = target.createLink(scene.getScene())
                        context.sectionLinks.put(linkId, var57)
                     } else {
                        scene.addInstruction(DisplayWorldSectionInstruction(rowDuration, direction, var61, { 
                           `$scene`.getScene().resolve(`$target`) as WorldSectionElement
                        }) as PonderInstruction)
                     }

                     if (revealInterval > 0) {
                        scene.idle(revealInterval)
                     }
                  }
               }

               INSTANCE.applyExtraPlacedVisibility(context, var48, true)
            }
         }
      }
   }

   private fun ensureSceneCanShowExtra(
      scene: SceneBuilder,
      minCorner: BlockPos,
      maxCorner: BlockPos,
      placedGroups: List<List<BlockPos>>,
      forceVisibleNow: Boolean
   ) {
      val groupSelections: ArrayList = ArrayList(placedGroups.size())

      for (group in placedGroups) {
         if (!group.isEmpty()) {
            groupSelections.add(this.selectionForGroup(scene, group))
         }
      }

      scene.addInstruction({ ps: PonderScene ->
         ps.getWorld().getBounds().encapsulate(`$minCorner`)
         ps.getWorld().getBounds().encapsulate(`$maxCorner`)
         if (!`$forceVisibleNow`) {
            if (!ps.getBaseWorldSection().isEmpty()) {
               for (var9 in `$capturedSelections`) {
                  ps.getBaseWorldSection().erase(var9)
               }

               ps.getBaseWorldSection().queueRedraw()
            }
         } else {
            if (ps.getBaseWorldSection().isEmpty()) {
               ps.getBaseWorldSection().set(ps.getSceneBuildingUtil().select().everywhere())
               ps.getBaseWorldSection().setVisible(true)
               ps.getBaseWorldSection().setFade(1.0F)
            } else {
               for (selection in `$capturedSelections`) {
                  ps.getBaseWorldSection().add(selection)
               }
            }

            ps.getBaseWorldSection().queueRedraw()
         }
      })
   }

   private fun applyExtraPlacedVisibility(
      context: com.atsuishio.superbwarfare.compat.ponder.GeneratedPonderSupport.Context,
      placed: List<com.atsuishio.superbwarfare.compat.ponder.GeneratedPonderSupport.PlacedBlock>,
      visible: Boolean
   ) {
      for (b in placed) {
         val key: Long = b.pos.asLong()
         val effective: Boolean = visible && !b.state.isAir()
         if (context.allBlocksVisible) {
            if (effective) {
               context.hiddenBlockKeys.remove(key)
            } else {
               context.hiddenBlockKeys.add(key)
            }
         } else if (effective) {
            context.visibleBlockKeys.add(key)
         } else {
            context.visibleBlockKeys.remove(key)
         }
      }
   }

   private fun toExtraRotation(degrees: Int): Rotation {
      var var10000: Rotation
      when ((degrees % 360 + 360) % 360) {
         90 -> var10000 = Rotation.CLOCKWISE_90
         180 -> var10000 = Rotation.CLOCKWISE_180
         270 -> var10000 = Rotation.COUNTERCLOCKWISE_90
         else -> var10000 = Rotation.NONE
      }

      return var10000
   }

   private fun planExtraStructure(root: CompoundTag, base: BlockPos, rotationDegrees: Int, skipAir: Boolean): List<
         com.atsuishio.superbwarfare.compat.ponder.GeneratedPonderSupport.PlacedBlock
      > {
      val rotation: Rotation = this.toExtraRotation(rotationDegrees)
      val paletteTag: ListTag = root.getList("palette", 10)
      val palette: Array<BlockState> = arrayOfNulls(paletteTag.size())
      var blocks: Int = 0

      for (rotatedPositions in (paletteTag as java.util.Collection).size()..blocks) {
         val var10003: CompoundTag = paletteTag.getCompound(blocks)
         palette[blocks] = this.parsePaletteEntry(var10003)
      }

      val var26: ListTag = root.getList("blocks", 10)
      val var27: ArrayList = ArrayList()
      val rotatedStates: ArrayList = ArrayList()
      val blockNbts: ArrayList = ArrayList()
      if (skipAir) {
         var ix: Int = 0

         for (minY in (var26 as java.util.Collection).size()..ix) {
            val minZ: CompoundTag = var26.getCompound(ix)
            val var10000: BlockPos = this.readExtraEntryPos(minZ)
            if (var10000 != null) {
               val offsetY: BlockState = this.resolveExtraEntryState(minZ, palette)
               if (offsetY != null && !this.isExtraSkippedBlock(offsetY)) {
                  var27.add(var10000.rotate(rotation))
                  rotatedStates.add(offsetY.rotate(rotation))
                  blockNbts.add(this.readExtraBlockEntityPatch(minZ))
               }
            }
         }
      } else {
         val var28: ListTag = root.getList("size", 3)
         if (var28.size() < 3) {
            return CollectionsKt.emptyList()
         }

         val var30: Int = var28.getInt(0)
         val var32: Int = var28.getInt(1)
         val var34: Int = var28.getInt(2)
         val var37: HashMap = HashMap(var26.size())
         var ix: Int = 0

         for (result in (var26 as java.util.Collection).size()..ix) {
            val i: CompoundTag = var26.getCompound(ix)
            val var50: BlockPos = this.readExtraEntryPos(i)
            if (var50 != null) {
               var37.put(var50.asLong(), i)
            }
         }

         val var40: BlockState = Blocks.AIR.defaultBlockState()

         repeat(var30) { var42 ->
            repeat(var32) { var44 ->
               repeat(var34) { var46 ->
                  val rp: BlockPos = BlockPos(var42, var44, var46)
                  val entry: CompoundTag = var37.get(rp.asLong()) as CompoundTag
                  var patch: CompoundTag = null
                  val var49: BlockState
                  if (entry == null) {
                     var49 = var40
                  } else {
                     val resolved: BlockState = this.resolveExtraEntryState(entry, palette)
                     if (resolved != null && !this.isExtraSkippedBlock(resolved)) {
                        var49 = resolved
                        patch = this.readExtraBlockEntityPatch(entry)
                     } else {
                        var49 = var40
                     }
                  }

                  var27.add(rp.rotate(rotation))
                  rotatedStates.add(var49.rotate(rotation))
                  blockNbts.add(patch)
               }
            }
         }
      }

      if (var27.isEmpty()) {
         return CollectionsKt.emptyList()
      } else {
         var var29: Int = Integer.MAX_VALUE
         var var31: Int = Integer.MAX_VALUE
         var var33: Int = Integer.MAX_VALUE
         var var51: BlockPos = var27.iterator()
         val var35: java.util.Iterator = var51

         while (var35.hasNext()) {
            var51 = (BlockPos)var35.next()
            val var38: BlockPos = var51
            var29 = Math.min(var29, var51.getX())
            var31 = Math.min(var31, var51.getY())
            var33 = Math.min(var33, var38.getZ())
         }

         val var36: Int = base.getX() - var29
         val var39: Int = base.getY() - var31
         val var41: Int = base.getZ() - var33
         val var43: ArrayList = ArrayList(var27.size())
         var ix: Int = 0

         for (var47 in var27.size()..ix) {
            var51 = (BlockPos)var27.get(ix)
            val var54: BlockPos = BlockPos(var51.getX() + var36, var51.getY() + var39, var51.getZ() + var41)
            val var10004: Any = rotatedStates.get(ix)
            var43.add(GeneratedPonderSupport.PlacedBlock(var54, var10004 as BlockState, blockNbts.get(ix) as CompoundTag))
         }

         return var43
      }
   }

   private fun readExtraEntryPos(entry: CompoundTag): BlockPos? {
      val pos: ListTag = entry.getList("pos", 3)
      return if (pos.size() < 3) null else BlockPos(pos.getInt(0), pos.getInt(1), pos.getInt(2))
   }

   private fun resolveExtraEntryState(entry: CompoundTag, palette: Array<BlockState?>): BlockState? {
      val stateIdx: Int = entry.getInt("state")
      return if (stateIdx >= 0 && stateIdx < palette.length) palette[stateIdx] else null
   }

   private fun isExtraSkippedBlock(state: BlockState): Boolean {
      val var10000: ResourceLocation = BuiltInRegistries.BLOCK.getKey(state.getBlock())
      return EXTRA_SKIPPED_BLOCKS.contains(var10000.toString())
   }

   private fun readExtraBlockEntityPatch(entry: CompoundTag): CompoundTag? {
      if (!entry.contains("nbt", 10)) {
         return null
      } else {
         val raw: CompoundTag = entry.getCompound("nbt").copy()

         for (it in EXTRA_POS_NBT_KEYS) {
            raw.remove(it)
         }

         return if (!raw.isEmpty()) raw else null
      }
   }

   private fun parsePaletteEntry(entry: CompoundTag): BlockState? {
      val id: ResourceLocation = ResourceLocation.tryParse(entry.getString("Name"))
      val var10000: Block = if (id != null) BuiltInRegistries.BLOCK.getOptional(id).orElse(null) as Block else null
      if (var10000 == null) {
         return null
      } else {
         var state: BlockState = var10000.defaultBlockState()
         if (entry.contains("Properties", 10)) {
            val var12: CompoundTag = entry.getCompound("Properties")
            val var13: StateDefinition = var10000.getStateDefinition()

            for (key in var12.getAllKeys()) {
               val prop: Property = var13.getProperty(key)
               if (prop != null) {
                  val var10003: java.lang.String = var12.getString(key)
                  state = this.applyExtraProperty(state, prop, var10003)
               }
            }
         }

         return state
      }
   }

   private fun applyExtraProperty(state: BlockState, prop: Property<*>, value: String): BlockState {
      val var5: Any = prop.getValue(value).map({ p0: Any ->
         `$tmp0`(p0) as BlockState
      }).orElseGet({ 
         `$state`
      })
      return var5 as BlockState
   }

   private fun segmentExtraForAnimation(blocks: List<com.atsuishio.superbwarfare.compat.ponder.GeneratedPonderSupport.PlacedBlock>, anim: String?): List<
         List<BlockPos>
      > {
      if (blocks.isEmpty()) {
         return CollectionsKt.emptyList()
      } else {
         var var10000: java.lang.String = anim
         if (anim == null) {
            var10000 = ""
         }

         var var21: Function1
         var var22: Function1
         var var23: Function1
         var var24: Boolean
         run label102@{
            when (var10000.hashCode()) {
               -1002697093 -> {
                  if (var10000.equals("simultaneous")) {
                     var21 = { it: BlockPos ->
                        0
                     }
                     var22 = { it: BlockPos ->
                        it.getY()
                     }
                     var23 = { it: BlockPos ->
                        it.getX()
                     }
                     var24 = false
                     return@label102
                  }
               }
               3739 -> {
                  if (var10000.equals("up")) {
                     var21 = { it: BlockPos ->
                        it.getY()
                     }
                     var22 = { it: BlockPos ->
                        it.getZ()
                     }
                     var23 = { it: BlockPos ->
                        it.getX()
                     }
                     var24 = false
                     return@label102
                  }
               }
               3089570 -> {
                  if (var10000.equals("down")) {
                     var21 = { it: BlockPos ->
                        it.getY()
                     }
                     var22 = { it: BlockPos ->
                        it.getZ()
                     }
                     var23 = { it: BlockPos ->
                        it.getX()
                     }
                     var24 = true
                     return@label102
                  }
               }
               3105789 -> {
                  if (var10000.equals("east")) {
                     var21 = { it: BlockPos ->
                        it.getX()
                     }
                     var22 = { it: BlockPos ->
                        it.getY()
                     }
                     var23 = { it: BlockPos ->
                        it.getZ()
                     }
                     var24 = false
                     return@label102
                  }
               }
               3645871 -> {
                  if (var10000.equals("west")) {
                     var21 = { it: BlockPos ->
                        it.getX()
                     }
                     var22 = { it: BlockPos ->
                        it.getY()
                     }
                     var23 = { it: BlockPos ->
                        it.getZ()
                     }
                     var24 = true
                     return@label102
                  }
               }
               105007365 -> {
                  if (var10000.equals("north")) {
                     var21 = { it: BlockPos ->
                        it.getZ()
                     }
                     var22 = { it: BlockPos ->
                        it.getY()
                     }
                     var23 = { it: BlockPos ->
                        it.getX()
                     }
                     var24 = true
                     return@label102
                  }
               }
               109627853 -> {
                  if (var10000.equals("south")) {
                     var21 = { it: BlockPos ->
                        it.getZ()
                     }
                     var22 = { it: BlockPos ->
                        it.getY()
                     }
                     var23 = { it: BlockPos ->
                        it.getX()
                     }
                     var24 = false
                     return@label102
                  }
               }
               else -> {}
            }

            var21 = { it: BlockPos ->
               it.getY()
            }
            var22 = { it: BlockPos ->
               it.getZ()
            }
            var23 = { it: BlockPos ->
               it.getX()
            }
            var24 = false
         }

         val var25: ArrayList = ArrayList(blocks.size())

         for (groups in blocks) {
            var25.add(groups.pos)
         }

         val var30: Comparator
         if (var24) {
            val var27: Comparator = Comparator.comparingInt({ p0: Any ->
               (`$tmp0`(p0) as java.lang.Number).intValue()
            }).reversed().thenComparingInt({ p0: Any ->
               (`$tmp0`(p0) as java.lang.Number).intValue()
            }).thenComparingInt({ p0: Any ->
               (`$tmp0`(p0) as java.lang.Number).intValue()
            })
            var30 = var27
         } else {
            val var28: Comparator = Comparator.comparingInt({ p0: Any ->
               (`$tmp0`(p0) as java.lang.Number).intValue()
            }).thenComparingInt({ p0: Any ->
               (`$tmp0`(p0) as java.lang.Number).intValue()
            }).thenComparingInt({ p0: Any ->
               (`$tmp0`(p0) as java.lang.Number).intValue()
            })
            var30 = var28
         }

         CollectionsKt.sortWith(var25, var30)
         val var29: ArrayList = ArrayList()
         var currentStrip: java.util.List = null
         var curLayer: Int = Integer.MIN_VALUE
         var curRow: Int = Integer.MIN_VALUE
         var curStrip: Int = Integer.MIN_VALUE
         val var31: java.util.Iterator = var25.iterator()
         val var15: java.util.Iterator = var31

         while (var15.hasNext()) {
            val var32: Any = var15.next()
            val p: BlockPos = var32 as BlockPos
            val lk: Int = (var21(var32 as BlockPos) as java.lang.Number).intValue()
            val rk: Int = (var22(var32 as BlockPos) as java.lang.Number).intValue()
            val sk: Int = (var23(p) as java.lang.Number).intValue()
            if (currentStrip == null || lk != curLayer || rk != curRow || sk != curStrip + 1) {
               currentStrip = ArrayList()
               var29.add(currentStrip)
               curLayer = lk
               curRow = rk
            }

            currentStrip.add(p)
            curStrip = sk
         }

         return var29
      }
   }

   @JvmStatic
   fun {
      val var10000: Logger = LogUtils.getLogger()
      LOGGER = var10000
   }

   public class Context {
      internal final val sectionLinks: HashMap<String, ElementLink<WorldSectionElement>> = HashMap()
      internal final val entityLinks: HashMap<String, MutableList<ElementLink<EntityElement>>> = HashMap()
      internal final val visibleBlockKeys: HashSet<Long> = HashSet()
      internal final val hiddenBlockKeys: HashSet<Long> = HashSet()
      internal final var allBlocksVisible: Boolean
   }

   private class EntityEntranceInstruction(entityLink: ElementLink<EntityElement>, targetPos: Vec3, entranceOffset: Vec3, duration: Int) : TickingInstruction(
         false, duration
      ) {
      private final val entityLink: ElementLink<EntityElement>
      private final val targetPos: Vec3
      private final val entranceOffset: Vec3

      init {
         this.entityLink = entityLink
         this.targetPos = targetPos
         this.entranceOffset = entranceOffset
      }

      protected open fun firstTick(scene: PonderScene) {
         super.firstTick(scene)
         val var10002: Vec3 = this.targetPos.add(this.entranceOffset)
         this.positionEntity(scene, var10002, true)
      }

      public open fun tick(scene: PonderScene) {
         super.tick(scene)
         val var10002: Vec3 = this.targetPos
            .add(
               this.entranceOffset
                  .scale(
                     (if (this.totalTicks <= 0) 0.0 else (double)this.remainingTicks / (double)this.totalTicks)
                        * (if (this.totalTicks <= 0) 0.0 else (double)this.remainingTicks / (double)this.totalTicks)
                  )
            )
            this.positionEntity(scene, var10002, false)
      }

      private fun positionEntity(scene: PonderScene, pos: Vec3, snapOld: Boolean) {
         val var10000: EntityElement = scene.resolve(this.entityLink) as EntityElement
         if (var10000 != null) {
            var10000.ifPresent({ entity: Entity ->
               if (entity != null && entity.isAlive()) {
                  if (!`$snapOld`) {
                     entity.setOldPosAndRot()
                  }

                  entity.setPos(`$pos`.x, `$pos`.y, `$pos`.z)
                  entity.setDeltaMovement(Vec3.ZERO)
                  if (`$snapOld`) {
                     entity.setOldPosAndRot()
                  }

                  GeneratedPonderSupport.INSTANCE.stopWalkAnimation(entity)
               }
            })
         }
      }
   }

   private class EntityExitInstruction(linkedTargets: List<ElementLink<EntityElement>>?,
      selection: Selection?,
      entityFilter: ResourceLocation?,
      exitOffset: Vec3,
      duration: Int
   ) : TickingInstruction(false, duration) {
      private final val selection: Selection?
      private final val entityFilter: ResourceLocation?
      private final val exitOffset: Vec3
      private final val linkedTargets: List<ElementLink<EntityElement>>?
      private final val targets: ArrayList<com.atsuishio.superbwarfare.compat.ponder.GeneratedPonderSupport.EntityMoveTarget>

      init {
         this.selection = selection
         this.entityFilter = entityFilter
         this.exitOffset = exitOffset
         this.linkedTargets = if (linkedTargets != null) CollectionsKt.toList(linkedTargets) else null
         this.targets = ArrayList<>()
      }

      protected open fun firstTick(scene: PonderScene) {
         super.firstTick(scene)
         if (this.linkedTargets != null) {
            for (link in this.linkedTargets) {
               val var10000: EntityElement = scene.resolve(link) as EntityElement
               if (var10000 != null) {
                  var10000.ifPresent({ entity: Entity ->
                     if (entity != null && entity.isAlive()) {
                        `this$0`.collectTarget(entity)
                     }
                  })
               }
            }
         } else {
            scene.forEachWorldEntity(Entity::class.java, { entity: Entity ->
               `this$0`.collectTarget(entity)
            })
         }
      }

      public open fun tick(scene: PonderScene) {
         super.tick(scene)
         if (!this.targets.isEmpty()) {
            val progress: Double = Math.min(1.0, (double)(this.totalTicks - this.remainingTicks) / (double)this.totalTicks)
            val finished: Boolean = this.remainingTicks == 0
            var var10000: GeneratedPonderSupport.EntityMoveTarget = this.targets.iterator()
            val var5: java.util.Iterator = var10000

            while (var5.hasNext()) {
               var10000 = (GeneratedPonderSupport.EntityMoveTarget)var5.next()
               val target: GeneratedPonderSupport.EntityMoveTarget = var10000
               val entity: Entity = (var10000 as GeneratedPonderSupport.EntityMoveTarget).entity
               if (entity.isAlive()) {
                  val targetPos: Vec3 = target.startPos.add(this.exitOffset.scale(progress * progress))
                  entity.setOldPosAndRot()
                  entity.setPos(targetPos.x, targetPos.y, targetPos.z)
                  entity.setDeltaMovement(Vec3.ZERO)
                  GeneratedPonderSupport.INSTANCE.stopWalkAnimation(entity)
                  if (finished) {
                     entity.discard()
                  }
               }
            }
         }
      }

      private fun collectTarget(entity: Entity) {
         if (entity.isAlive() && entity !is ItemEntity) {
            if (this.selection == null || this.selection.test(entity.blockPosition())) {
               if (GeneratedPonderSupport.INSTANCE.matchesEntityType(entity, this.entityFilter)) {
                  val var10000: ArrayList = this.targets
                  val var10004: Vec3 = entity.position()
                  var10000.add(GeneratedPonderSupport.EntityMoveTarget(entity, var10004))
               }
            }
         }
      }
   }

   private class EntityMoveInstruction(linkedTargets: List<ElementLink<EntityElement>>?,
      selection: Selection?,
      entityFilter: ResourceLocation?,
      totalOffset: Vec3,
      walkAnimation: Boolean,
      duration: Int
   ) : TickingInstruction(false, duration) {
      private final val selection: Selection?
      private final val entityFilter: ResourceLocation?
      private final val totalOffset: Vec3
      private final val walkAnimation: Boolean
      private final val linkedTargets: List<ElementLink<EntityElement>>?
      private final val walkAnimationSpeed: Float
      private final val targets: ArrayList<com.atsuishio.superbwarfare.compat.ponder.GeneratedPonderSupport.EntityMoveTarget>

      init {
         this.selection = selection
         this.entityFilter = entityFilter
         this.totalOffset = totalOffset
         this.walkAnimation = walkAnimation
         this.linkedTargets = if (linkedTargets != null) CollectionsKt.toList(linkedTargets) else null
         this.walkAnimationSpeed = GeneratedPonderSupport.INSTANCE.computeWalkAnimationSpeed(this.totalOffset, duration)
         this.targets = ArrayList<>()
      }

      protected open fun firstTick(scene: PonderScene) {
         super.firstTick(scene)
         if (this.linkedTargets != null) {
            for (link in this.linkedTargets) {
               val var10000: EntityElement = scene.resolve(link) as EntityElement
               if (var10000 != null) {
                  var10000.ifPresent({ entity: Entity ->
                     if (entity != null && entity.isAlive()) {
                        `this$0`.collectTarget(entity)
                     }
                  })
               }
            }
         } else {
            scene.forEachWorldEntity(Entity::class.java, { entity: Entity ->
               `this$0`.collectTarget(entity)
            })
         }
      }

      public open fun tick(scene: PonderScene) {
         super.tick(scene)
         if (!this.targets.isEmpty()) {
            val progress: Double = Math.min(1.0, (double)(this.totalTicks - this.remainingTicks) / (double)this.totalTicks)
            var var10000: GeneratedPonderSupport.EntityMoveTarget = this.targets.iterator()
            val var5: java.util.Iterator = var10000

            while (var5.hasNext()) {
               var10000 = (GeneratedPonderSupport.EntityMoveTarget)var5.next()
               val target: GeneratedPonderSupport.EntityMoveTarget = var10000
               val entity: Entity = (var10000 as GeneratedPonderSupport.EntityMoveTarget).entity
               if (entity.isAlive()) {
                  val targetPos: Vec3 = target.startPos.add(this.totalOffset.scale(progress))
                  entity.setOldPosAndRot()
                  entity.setPos(targetPos.x, targetPos.y, targetPos.z)
                  entity.setDeltaMovement(Vec3.ZERO)
                  if (this.walkAnimation && progress < 1.0) {
                     GeneratedPonderSupport.INSTANCE.applyWalkAnimation(entity, this.walkAnimationSpeed)
                  } else {
                     GeneratedPonderSupport.INSTANCE.stopWalkAnimation(entity)
                  }
               }
            }
         }
      }

      private fun collectTarget(entity: Entity) {
         if (entity.isAlive() && entity !is ItemEntity) {
            if (this.selection == null || this.selection.test(entity.blockPosition())) {
               if (GeneratedPonderSupport.INSTANCE.matchesEntityType(entity, this.entityFilter)) {
                  val var10000: ArrayList = this.targets
                  val var10004: Vec3 = entity.position()
                  var10000.add(GeneratedPonderSupport.EntityMoveTarget(entity, var10004))
               }
            }
         }
      }
   }

   private class EntityMoveTarget(entity: Entity, startPos: Vec3) {
      public final val entity: Entity
      public final val startPos: Vec3

      init {
         this.entity = entity
         this.startPos = startPos
      }
   }

   private data class PlacedBlock(pos: BlockPos, state: BlockState, nbt: CompoundTag?) {
      public final val pos: BlockPos
      public final val state: BlockState
      public final val nbt: CompoundTag?

      init {
         this.pos = pos
         this.state = state
         this.nbt = nbt
      }

      public operator fun component1(): BlockPos {
         return this.pos
      }

      public operator fun component2(): BlockState {
         return this.state
      }

      public operator fun component3(): CompoundTag? {
         return this.nbt
      }

      public fun copy(pos: BlockPos = this.pos, state: BlockState = this.state, nbt: CompoundTag? = this.nbt): com.atsuishio.superbwarfare.compat.ponder.GeneratedPonderSupport.PlacedBlock {
         return GeneratedPonderSupport.PlacedBlock(pos, state, nbt)
      }

      public override fun toString(): String {
         return "PlacedBlock(pos=${this.pos}, state=${this.state}, nbt=${this.nbt})"
      }

      public override fun hashCode(): Int {
         return (this.pos.hashCode() * 31 + this.state.hashCode()) * 31 + (if (this.nbt == null) 0 else this.nbt.hashCode())
      }

      public override operator fun equals(other: Any?): Boolean {
         label34@
         if (this === other) {
            return true
         } else {
            return other is GeneratedPonderSupport.PlacedBlock
               && this.pos == (other as GeneratedPonderSupport.PlacedBlock).pos
               && this.state == (other as GeneratedPonderSupport.PlacedBlock).state
               && this.nbt == (other as GeneratedPonderSupport.PlacedBlock).nbt
            }
      }
   }
}

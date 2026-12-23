package com.atsuishio.superbwarfare.compat.ponder.scene

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.entity.living.TargetEntity
import com.atsuishio.superbwarfare.init.ModEntities
import net.createmod.catnip.math.Pointing
import net.createmod.ponder.api.element.ElementLink
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper
import net.createmod.ponder.api.scene.SceneBuilder
import net.createmod.ponder.api.scene.SceneBuildingUtil
import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor
import net.minecraft.core.Direction
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.item.Items
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3

public object TargetDeployerPonderScene {
   public fun register(helper: PonderSceneRegistrationHelper<ResourceLocation>) {
      helper.forComponents(arrayOf(Mod.Companion.loc("target_deployer")))
         .addStoryBoard("basic_5x5", INSTANCE.com/atsuishio/superbwarfare/compat/ponder/scene/TargetDeployerPonderScene##Lambda_0_65(INSTANCE))
         .addStoryBoard("basic_5x5", INSTANCE.com/atsuishio/superbwarfare/compat/ponder/scene/TargetDeployerPonderScene##Lambda_1_65(INSTANCE))
      }

   private fun introScene(scene: SceneBuilder, util: SceneBuildingUtil) {
      scene.configureBasePlate(0, 0, 5)
      scene.title("target_deployer_intro", "Target Introduction")
      scene.showBasePlate()
      scene.world().showSection(util.select().everywhere(), Direction.UP)
      val entity: ElementLink = scene.world().createEntity(lambda_2_lambda_0@{ it: Level ->
         val var10000: TargetEntity = (ModEntities.TARGET.get() as EntityType).create(it) as TargetEntity
         if (var10000 == null) {
            return@lambda_2_lambda_0 null
         } else {
            var10000.setPosRaw(`$pos`.x, `$pos`.y, `$pos`.z)
            var10000.lookAt(Anchor.EYES, Vec3(`$pos`.x, `$pos`.y, `$pos`.z - (double)1))
            var10000.setXRot(0.0F)
            var10000.xRotO = 0.0F
            return@lambda_2_lambda_0 var10000 as Entity
         }
      })
      scene.idle(20)
      scene.overlay().showText(40).pointAt(Vec3(3.5, 1.0, 3.5)).placeNearTarget().text("The Target is the first item in Superb Warfare")
      scene.idle(40)
      scene.idle(20)
      scene.addKeyframe()
      scene.overlay()
         .showText(40)
         .pointAt(Vec3(3.5, 1.0, 4.5))
         .placeNearTarget()
         .text("Attacking the Target with a weapon will display the damage dealt by that attack")
         scene.idle(20)
      scene.overlay().showControls(Vec3(2.5, 2.0, 2.5), Pointing.RIGHT, 40).withItem(Items.DIAMOND_SWORD.getDefaultInstance()).leftClick()
      scene.idle(25)
      scene.world()
         .modifyEntity(
            entity,
            { it: Entity ->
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
         scene.overlay()
         .showText(40)
         .pointAt(Vec3(3.5, 1.0, 4.5))
         .placeNearTarget()
         .text("The Target will fall down after taking enough damage, and will recover after a short time")
         scene.idle(55)
      scene.markAsFinished()
   }

   private fun interactScene(scene: SceneBuilder, util: SceneBuildingUtil) {
      scene.configureBasePlate(0, 0, 5)
      scene.title("target_deployer_interact", "Target Interaction")
      scene.showBasePlate()
      scene.world().showSection(util.select().everywhere(), Direction.UP)
      val pos: Vec3 = util.vector().topOf(util.grid().at(2, 0, 2))
      val entity: ElementLink = scene.world().createEntity(lambda_5_lambda_3@{ it: Level ->
         val var10000: TargetEntity = (ModEntities.TARGET.get() as EntityType).create(it) as TargetEntity
         if (var10000 == null) {
            return@lambda_5_lambda_3 null
         } else {
            var10000.setPosRaw(`$pos`.x, `$pos`.y, `$pos`.z)
            var10000.lookAt(Anchor.EYES, Vec3(`$pos`.x - (double)1, `$pos`.y, `$pos`.z))
            var10000.setXRot(0.0F)
            var10000.xRotO = 0.0F
            return@lambda_5_lambda_3 var10000 as Entity
         }
      })
      scene.idle(20)
      scene.overlay().showText(40).pointAt(Vec3(2.5, 1.0, 2.5)).placeNearTarget().text("Right-click with an empty hand to make the Target face you")
      scene.idle(20)
      scene.overlay().showControls(Vec3(2.5, 2.0, 2.5), Pointing.RIGHT, 20).rightClick()
      scene.idle(20)
      scene.world().modifyEntity(entity, { it: Entity ->
         it.lookAt(Anchor.EYES, Vec3(`$pos`.x, `$pos`.y, `$pos`.z - (double)1))
         it.setXRot(0.0F)
         it.xRotO = 0.0F
      })
      scene.idle(10)
      scene.idle(20)
      scene.addKeyframe()
      scene.overlay().showText(40).pointAt(Vec3(2.5, 2.0, 2.5)).placeNearTarget().text("Sneak + right-click with an empty hand to dismantle the Target")
      scene.idle(20)
      scene.overlay().showControls(Vec3(2.5, 2.0, 2.5), Pointing.RIGHT, 30).rightClick().whileSneaking()
      scene.idle(10)
      scene.world().modifyEntity(entity, com/atsuishio/superbwarfare/compat/ponder/scene/TargetDeployerPonderScene##Lambda_6_251())
      scene.idle(30)
      scene.markAsFinished()
   }
}

package com.atsuishio.superbwarfare.compat.ponder.scene

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.compat.ponder.GeneratedPonderSupport
import com.atsuishio.superbwarfare.entity.living.DPSGeneratorEntity
import com.atsuishio.superbwarfare.init.ModEntities
import net.createmod.ponder.api.element.ElementLink
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper
import net.createmod.ponder.api.scene.SceneBuilder
import net.createmod.ponder.api.scene.SceneBuildingUtil
import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor
import net.minecraft.core.BlockPos
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3

public object DpsGeneratorDeployerPonderScene {
   public fun register(helper: PonderSceneRegistrationHelper<ResourceLocation>) {
      helper.forComponents(arrayOf(Mod.Companion.loc("dps_generator_deployer")))
         .addStoryBoard("basic_5x5", INSTANCE.com/atsuishio/superbwarfare/compat/ponder/scene/DpsGeneratorDeployerPonderScene##Lambda_0_65(INSTANCE))
         .addStoryBoard("basic_5x5", INSTANCE.com/atsuishio/superbwarfare/compat/ponder/scene/DpsGeneratorDeployerPonderScene##Lambda_1_65(INSTANCE))
      }

   private fun introScene(scene: SceneBuilder, util: SceneBuildingUtil) {
      scene.title("dps_generator_deployer_intro", "DPS Generator Introduction")
      val context: GeneratedPonderSupport.Context = GeneratedPonderSupport.Context()
      scene.addKeyframe()
      GeneratedPonderSupport.showStructure(scene, context, null, null, null, null)
      val entity: ElementLink = scene.world().createEntity(lambda_0@{ it: Level ->
         val var10000: DPSGeneratorEntity = (ModEntities.DPS_GENERATOR.get() as EntityType).create(it) as DPSGeneratorEntity
         if (var10000 == null) {
            return@lambda_0 null
         } else {
            var10000.setPosRaw(`$pos`.x, `$pos`.y, `$pos`.z)
            var10000.lookAt(Anchor.EYES, Vec3(`$pos`.x, `$pos`.y, `$pos`.z - (double)1))
            var10000.setXRot(0.0F)
            var10000.xRotO = 0.0F
            return@lambda_0 var10000 as Entity
         }
      })
      scene.idle(20)
      scene.addKeyframe()
      GeneratedPonderSupport.showText(
         scene, "The DPS Generator is a target that generates and stores FE energy when damaged", Vec3(2.5, 2.0, 2.5), 60, null, true
      )
      scene.addKeyframe()
      scene.idle(80)
      scene.addKeyframe()
      GeneratedPonderSupport.showText(scene, "Attacking the target lets it store FE energy", Vec3(2.5, 2.0, 2.5), 60, null, true)
      scene.idle(80)
      GeneratedPonderSupport.showControls(scene, Vec3(2.5, 2.0, 2.5), "right", 60, "left", "superbwarfare:beast", null, false, false)
      scene.idle(20)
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
         scene.idle(40)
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
         scene.idle(20)
      scene.addKeyframe()
      GeneratedPonderSupport.showText(
         scene,
         "It regenerates quickly. If the player knocks it down before it recovers, its generator level increases by one, up to level 7",
         Vec3(2.5, 2.0, 2.5),
         60,
         null,
         true
      )
      scene.idle(20)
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
         scene.idle(20)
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
         scene.idle(60)
   }

   private fun exportEnergyScene(scene: SceneBuilder, util: SceneBuildingUtil) {
      scene.title("dps_generator_deployer_export_energy", "Exporting FE Energy")
      val context: GeneratedPonderSupport.Context = GeneratedPonderSupport.Context()
      GeneratedPonderSupport.preScanBounds(scene, BlockPos(2, 1, 2), BlockPos(2, 1, 2))
      GeneratedPonderSupport.showStructure(scene, context, null, null, null, null)
      scene.idle(20)
      GeneratedPonderSupport.createEntity(
         scene,
         context,
         "superbwarfare:dps_generator",
         Vec3(2.5, 2.0, 2.5),
         Vec3(2.5, 0.0, 0.5),
         null,
         null,
         "{AbsorptionAmount:0.0f,Attributes:[{Base:0.0d,Name:\"forge:step_height_addition\"},{Base:0.08d,Name:\"forge:entity_gravity\"},{Base:0.0d,Name:\"minecraft:generic.movement_speed\"}],Brain:{memories:{}},CanUpdate:1b,Energy:0,FallFlying:0b,ForgeCaps:{\"curios:inventory\":{Curios:[]},\"superbwarfare:phosphorus_fire_capability\":{SbwPhosphorusFire:0b}},Health:40.0f,HurtByTimestamp:0,Invulnerable:0b,Level:0,NoGravity:1b}",
         null,
         "simultaneous",
         null,
         "down"
      )
      GeneratedPonderSupport.setBlock(
         scene,
         context,
         "superbwarfare:charging_station",
         MapsKt.mapOf(TuplesKt.to("show_range", "false")),
         BlockPos(2, 1, 2),
         null,
         "{Energy:0,FuelTick:0,Items:[],MaxFuelTick:1600,ShowRange:0b}",
         false,
         false,
         "down",
         20,
         1,
         false,
         null,
         "down"
      )
      scene.idle(20)
      scene.addKeyframe()
      GeneratedPonderSupport.showText(
         scene, "Place any block with FE storage directly below the DPS Generator to export energy", Vec3(2.5, 3.0, 2.5), 60, null, true
      )
      scene.idle(80)
      scene.addKeyframe()
      GeneratedPonderSupport.showText(scene, "This example uses the Charging Station from this mod", Vec3(2.5, 1.5, 2.0), 60, null, true)
      scene.idle(70)
   }
}

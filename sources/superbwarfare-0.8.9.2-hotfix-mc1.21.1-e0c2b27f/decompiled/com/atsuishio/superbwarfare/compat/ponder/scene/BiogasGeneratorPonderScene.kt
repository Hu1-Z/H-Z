package com.atsuishio.superbwarfare.compat.ponder.scene

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.compat.ponder.GeneratedPonderSupport
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper
import net.createmod.ponder.api.scene.SceneBuilder
import net.createmod.ponder.api.scene.SceneBuildingUtil
import net.minecraft.core.BlockPos
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.phys.Vec3

public object BiogasGeneratorPonderScene {
   public fun register(helper: PonderSceneRegistrationHelper<ResourceLocation>) {
      helper.forComponents(arrayOf(Mod.Companion.loc("biogas_generator")))
         .addStoryBoard("basic_7x7", INSTANCE.com/atsuishio/superbwarfare/compat/ponder/scene/BiogasGeneratorPonderScene##Lambda_0_65(INSTANCE))
      }

   private fun introScene(scene: SceneBuilder, util: SceneBuildingUtil) {
      scene.title("biogas_generator_intro", "Biogas Generator Introduction")
      val context: GeneratedPonderSupport.Context = GeneratedPonderSupport.Context()
      GeneratedPonderSupport.preScanBounds(scene, BlockPos(1, 1, 3), BlockPos(3, 2, 4))
      scene.addKeyframe()
      GeneratedPonderSupport.showStructure(scene, context, null, null, null, null)
      scene.idle(20)
      GeneratedPonderSupport.setBlock(
         scene, context, "superbwarfare:biogas_generator", null, BlockPos(3, 1, 3), null, "{Power:0.0f}", false, false, "down", 20, 1, false, null, "down"
      )
      scene.idle(20)
      scene.addKeyframe()
      GeneratedPonderSupport.showText(scene, "This is a very distinctive power-generating device", Vec3(3.5, 1.0, 3.5), 60, null, true)
      scene.idle(80)
      GeneratedPonderSupport.setBlock(
         scene,
         context,
         "minecraft:composter",
         MapsKt.mapOf(TuplesKt.to("level", "0")),
         BlockPos(3, 2, 3),
         null,
         null,
         false,
         false,
         "down",
         20,
         1,
         false,
         null,
         "down"
      )
      scene.addKeyframe()
      GeneratedPonderSupport.showText(
         scene,
         "It detects the number of specific entities inside the composter placed above it. More entities increase power generation efficiency",
         Vec3(3.5, 1.0, 3.5),
         60,
         null,
         true
      )
      scene.idle(80)
      GeneratedPonderSupport.setBlock(
         scene,
         context,
         "superbwarfare:charging_station",
         MapsKt.mapOf(arrayOf(TuplesKt.to("show_range", "false"), TuplesKt.to("facing", "south"))),
         BlockPos(3, 1, 4),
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
      GeneratedPonderSupport.setBlock(
         scene,
         context,
         "minecraft:comparator",
         MapsKt.mapOf(arrayOf(TuplesKt.to("mode", "compare"), TuplesKt.to("facing", "east"))),
         BlockPos(2, 1, 4),
         null,
         "{OutputSignal:11}",
         false,
         false,
         "down",
         20,
         1,
         false,
         null,
         "down"
      )
      GeneratedPonderSupport.setBlock(
         scene, context, "minecraft:redstone_lamp", null, BlockPos(1, 1, 4), null, null, false, false, "down", 20, 1, false, null, "down"
      )
      scene.addKeyframe()
      GeneratedPonderSupport.showText(scene, "This is the simplest detection setup", Vec3(2.0, 1.5, 4.5), 60, null, true)
      scene.idle(80)
      GeneratedPonderSupport.createEntity(
         scene,
         context,
         "superbwarfare:senpai",
         Vec3(3.5, 2.0, 3.5),
         null,
         null,
         null,
         "{AbsorptionAmount:0.0f,ArmorDropChances:[0.085f,0.085f,0.085f,0.085f],ArmorItems:[{},{},{},{}],Attributes:[{Base:0.08d,Name:\"forge:entity_gravity\"},{Base:0.0d,Name:\"forge:step_height_addition\"},{Base:0.23d,Name:\"minecraft:generic.movement_speed\"}],Brain:{memories:{}},CanPickUpLoot:0b,CanUpdate:1b,FallFlying:0b,ForgeCaps:{\"curios:inventory\":{Curios:[]},\"superbwarfare:phosphorus_fire_capability\":{SbwPhosphorusFire:0b}},ForgeData:{},HandDropChances:[0.085f,0.085f],HandItems:[{},{}],Health:24.0f,HurtByTimestamp:0,Invulnerable:0b,LeftHanded:1b,PersistenceRequired:0b,Runner:0b}",
         null,
         "simultaneous",
         null,
         "down"
      )
      scene.addKeyframe()
      GeneratedPonderSupport.showText(scene, "Place an entity to generate power", Vec3(3.5, 2.0, 3.5), 60, null, true)
      GeneratedPonderSupport.modifyBlockEntity(
         scene,
         MapsKt.mapOf(TuplesKt.to("show_range", "false")),
         "{Energy:4000000,FuelTick:0,Items:[],MaxFuelTick:1600,ShowRange:0b}",
         true,
         BlockPos(3, 1, 4),
         null
      )
      GeneratedPonderSupport.modifyBlockEntity(
         scene,
         MapsKt.mapOf(arrayOf(TuplesKt.to("mode", "compare"), TuplesKt.to("powered", "true"), TuplesKt.to("facing", "east"))),
         "{OutputSignal:14}",
         true,
         BlockPos(2, 1, 4),
         null
      )
      GeneratedPonderSupport.modifyBlockEntity(scene, MapsKt.mapOf(TuplesKt.to("lit", "true")), null, true, BlockPos(1, 1, 4), null)
      scene.idle(80)
   }
}

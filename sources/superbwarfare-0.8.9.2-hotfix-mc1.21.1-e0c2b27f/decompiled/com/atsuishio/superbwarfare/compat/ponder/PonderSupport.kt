package com.atsuishio.superbwarfare.compat.ponder

import com.atsuishio.superbwarfare.compat.ponder.GeneratedPonderSupport.Context
import net.createmod.ponder.api.scene.EffectInstructions
import net.createmod.ponder.api.scene.OverlayInstructions
import net.createmod.ponder.api.scene.PositionUtil
import net.createmod.ponder.api.scene.SceneBuilder
import net.createmod.ponder.api.scene.SelectionUtil
import net.createmod.ponder.api.scene.VectorUtil
import net.createmod.ponder.api.scene.WorldInstructions
import net.minecraft.core.BlockPos
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.phys.Vec3

public class PonderSupport(scene: SceneBuilder, context: Context = GeneratedPonderSupport.Context()) {
   public final val scene: SceneBuilder
   public final val context: Context

   init {
      this.scene = scene
      this.context = context
   }

   public fun idle(ticks: Int) {
      this.scene.idle(ticks)
   }

   public fun addKeyframe() {
      this.scene.addKeyframe()
   }

   public fun markAsFinished() {
      this.scene.markAsFinished()
   }

   public fun title(component: String, subtitle: String) {
      this.scene.title(component, subtitle)
   }

   public fun world(): WorldInstructions {
      val var10000: WorldInstructions = this.scene.world()
      return var10000
   }

   public fun overlay(): OverlayInstructions {
      val var10000: OverlayInstructions = this.scene.overlay()
      return var10000
   }

   public fun effects(): EffectInstructions {
      val var10000: EffectInstructions = this.scene.effects()
      return var10000
   }

   public fun select(): SelectionUtil {
      val var10000: SelectionUtil = this.scene.getScene().getSceneBuildingUtil().select()
      return var10000
   }

   public fun grid(): PositionUtil {
      val var10000: PositionUtil = this.scene.getScene().getSceneBuildingUtil().grid()
      return var10000
   }

   public fun vector(): VectorUtil {
      val var10000: VectorUtil = this.scene.getScene().getSceneBuildingUtil().vector()
      return var10000
   }

   public fun configureBasePlate(x: Int, y: Int, size: Int) {
      this.scene.configureBasePlate(x, y, size)
   }

   public fun showBasePlate() {
      this.scene.showBasePlate()
   }

   public fun preScanBounds(minCorner: BlockPos?, maxCorner: BlockPos?) {
      GeneratedPonderSupport.preScanBounds(this.scene, minCorner, maxCorner)
   }

   public fun showStructure(pos1: BlockPos? = null, pos2: BlockPos? = null, scale: Float? = null, rotation: Float? = null) {
      GeneratedPonderSupport.showStructure(this.scene, this.context, pos1, pos2, scale, rotation)
   }

   public fun showText(text: String?, point: Vec3?, duration: Int = 40, color: String? = null, placeNearTarget: Boolean = true) {
      GeneratedPonderSupport.showText(this.scene, text, point, duration, color, placeNearTarget)
   }

   public fun highlightSection(color: String?, pos1: BlockPos, pos2: BlockPos? = null, duration: Int = 20) {
      GeneratedPonderSupport.highlightSection(this.scene, color, pos1, pos2, duration)
   }

   public fun showControls(
      point: Vec3,
      direction: String? = "down",
      duration: Int = 30,
      action: String? = null,
      itemSpec: String? = null,
      nbt: String? = null,
      whileSneaking: Boolean = false,
      whileCtrl: Boolean = false
   ) {
      GeneratedPonderSupport.showControls(this.scene, point, direction, duration, action, itemSpec, nbt, whileSneaking, whileCtrl)
   }

   public fun encapsulateBounds(size: BlockPos) {
      GeneratedPonderSupport.encapsulateBounds(this.scene, size)
   }

   public fun playSound(soundId: String?, volume: Float = 1.0F, pitch: Float = 1.0F, source: String? = null) {
      GeneratedPonderSupport.playSound(this.scene, soundId, volume, pitch, source)
   }

   public fun setBlock(
      blockId: String,
      pos1: BlockPos,
      pos2: BlockPos? = null,
      blockProperties: Map<String, String>? = null,
      nbt: String? = null,
      immediateDisplay: Boolean? = null,
      spawnParticles: Boolean? = null,
      entranceAnimation: String? = null,
      entranceDuration: Int? = null,
      entranceInterval: Int? = null,
      smartDisplay: Boolean? = null,
      linkId: String? = null,
      direction: String? = null
   ) {
      GeneratedPonderSupport.setBlock(
         this.scene,
         this.context,
         blockId,
         blockProperties,
         pos1,
         pos2,
         nbt,
         immediateDisplay,
         spawnParticles,
         entranceAnimation,
         entranceDuration,
         entranceInterval,
         smartDisplay,
         linkId,
         direction
      )
   }

   public fun replaceBlocks(
      blockId: String,
      pos1: BlockPos,
      pos2: BlockPos? = null,
      blockProperties: Map<String, String>? = null,
      spawnParticles: Boolean? = null
   ) {
      GeneratedPonderSupport.replaceBlocks(this.scene, this.context, blockId, blockProperties, pos1, pos2, spawnParticles)
   }

   public fun destroyBlock(pos1: BlockPos, pos2: BlockPos? = null, destroyParticles: Boolean? = null) {
      GeneratedPonderSupport.destroyBlock(this.scene, this.context, pos1, pos2, destroyParticles)
   }

   public fun hideSection(pos1: BlockPos, pos2: BlockPos? = null, duration: Int = 15, directionRaw: String? = null) {
      GeneratedPonderSupport.hideSection(this.scene, this.context, pos1, pos2, duration, directionRaw)
   }

   public fun createEntity(
      entityId: String,
      pos: Vec3,
      lookAt: Vec3? = null,
      yaw: Float? = null,
      pitch: Float? = null,
      nbt: String? = null,
      linkId: String? = null,
      entranceAnimation: String? = null,
      entranceDuration: Int? = null,
      direction: String? = null
   ) {
      GeneratedPonderSupport.createEntity(
         this.scene, this.context, entityId, pos, lookAt, yaw, pitch, nbt, linkId, entranceAnimation, entranceDuration, direction
      )
   }

   public fun createItemEntity(itemId: String, pos: Vec3, count: Int = 1, motion: Vec3 = Vec3.ZERO, nbt: String? = null, linkId: String? = null) {
      GeneratedPonderSupport.createItemEntity(this.scene, this.context, itemId, count, pos, motion, nbt, linkId)
   }

   public fun showSectionAndMerge(
      pos1: BlockPos,
      pos2: BlockPos? = null,
      linkId: String? = null,
      duration: Int = 15,
      directionRaw: String? = null,
      entranceAnimation: String? = null,
      entranceDuration: Int? = null,
      entranceInterval: Int? = null,
      smartDisplay: Boolean? = null
   ) {
      GeneratedPonderSupport.showSectionAndMerge(
         this.scene, this.context, pos1, pos2, linkId, duration, directionRaw, entranceAnimation, entranceDuration, entranceInterval, smartDisplay
      )
   }

   public fun rotateSection(linkId: String, rotX: Double, rotY: Double, rotZ: Double, pos1: BlockPos? = null, pos2: BlockPos? = null, duration: Int = 15) {
      GeneratedPonderSupport.rotateSection(this.scene, this.context, linkId, pos1, pos2, rotX, rotY, rotZ, duration)
   }

   public fun moveSection(linkId: String, offset: Vec3, pos1: BlockPos? = null, pos2: BlockPos? = null, duration: Int = 15) {
      GeneratedPonderSupport.moveSection(this.scene, this.context, linkId, pos1, pos2, offset, duration)
   }

   public fun toggleRedstonePower(pos1: BlockPos, pos2: BlockPos? = null) {
      GeneratedPonderSupport.toggleRedstonePower(this.scene, pos1, pos2)
   }

   public fun modifyBlockEntity(
      pos1: BlockPos,
      pos2: BlockPos? = null,
      blockProperties: Map<String, String>? = null,
      nbt: String? = null,
      redraw: Boolean? = null
   ) {
      GeneratedPonderSupport.modifyBlockEntity(this.scene, blockProperties, nbt, redraw, pos1, pos2)
   }

   public fun indicateRedstone(pos: BlockPos) {
      GeneratedPonderSupport.indicateRedstone(this.scene, pos)
   }

   public fun indicateSuccess(pos: BlockPos) {
      GeneratedPonderSupport.indicateSuccess(this.scene, pos)
   }

   public fun clearEntities(
      fullScene: Boolean = false,
      entityId: String? = null,
      pos1: BlockPos? = null,
      pos2: BlockPos? = null,
      linkId: String? = null,
      exitAnimation: String? = null,
      exitDuration: Int? = null,
      direction: String? = null
   ) {
      GeneratedPonderSupport.clearEntities(this.scene, this.context, fullScene, entityId, linkId, pos1, pos2, exitAnimation, exitDuration, direction)
   }

   public fun clearItemEntities(fullScene: Boolean = false, itemId: String? = null, pos1: BlockPos? = null, pos2: BlockPos? = null, linkId: String? = null) {
      GeneratedPonderSupport.clearItemEntities(this.scene, this.context, fullScene, itemId, linkId, pos1, pos2)
   }

   public fun modifyEntitiesNbt(
      fullScene: Boolean = false,
      entityId: String? = null,
      nbt: String? = null,
      pos1: BlockPos? = null,
      pos2: BlockPos? = null,
      linkId: String? = null,
      move: Vec3? = null,
      moveDuration: Int? = null,
      walkAnimation: Boolean? = null
   ) {
      GeneratedPonderSupport.modifyEntitiesNbt(this.scene, this.context, fullScene, entityId, linkId, nbt, pos1, pos2, move, moveDuration, walkAnimation)
   }

   public fun modifyItemEntitiesNbt(
      fullScene: Boolean = false,
      itemId: String? = null,
      nbt: String? = null,
      pos1: BlockPos? = null,
      pos2: BlockPos? = null,
      linkId: String? = null
   ) {
      GeneratedPonderSupport.modifyItemEntitiesNbt(this.scene, this.context, fullScene, itemId, linkId, nbt, pos1, pos2)
   }

   public fun showExtraStructure(
      structureAssetId: ResourceLocation,
      base: BlockPos,
      rotationDegrees: Int = 0,
      replaceAir: Boolean = false,
      immediateDisplayFlag: Boolean? = null,
      spawnParticlesFlag: Boolean? = null,
      entranceAnimation: String? = null,
      entranceDuration: Int? = null,
      entranceInterval: Int? = null,
      smartDisplayFlag: Boolean? = null,
      linkIdRaw: String? = null,
      directionRaw: String? = null
   ) {
      GeneratedPonderSupport.showExtraStructure(
         this.scene,
         this.context,
         structureAssetId,
         base,
         rotationDegrees,
         replaceAir,
         immediateDisplayFlag,
         spawnParticlesFlag,
         entranceAnimation,
         entranceDuration,
         entranceInterval,
         smartDisplayFlag,
         linkIdRaw,
         directionRaw
      )
   }

   public fun rotateCameraY(degrees: Float, duration: Int, degreesX: Float = 0.0F) {
      GeneratedPonderSupport.rotateCameraY(this.scene, degrees, degreesX, duration)
   }
}

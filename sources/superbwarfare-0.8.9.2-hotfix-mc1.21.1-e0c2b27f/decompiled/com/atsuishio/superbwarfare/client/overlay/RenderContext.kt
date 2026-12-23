package com.atsuishio.superbwarfare.client.overlay

import kotlin.jvm.internal.PropertyReference0
import kotlin.jvm.internal.PropertyReference0Impl
import kotlin.jvm.internal.Reflection
import net.minecraft.client.Camera
import net.minecraft.client.DeltaTracker
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.player.LocalPlayer
import net.minecraft.world.phys.Vec3
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public class RenderContext(guiGraphics: GuiGraphics, deltaTracker: DeltaTracker) {
   public final var guiGraphics: GuiGraphics
      internal set

   public final var deltaTracker: DeltaTracker
      internal set

   init {
      this.guiGraphics = guiGraphics
      this.deltaTracker = deltaTracker
   }

   public final val screenWidth: Int
      public final get() {
         return this.guiGraphics.guiWidth()
      }


   public final val screenHeight: Int
      public final get() {
         return this.guiGraphics.guiHeight()
      }


   public final val w: Int
      public final get() {
         return this.screenWidth
      }


   @JvmStatic
   fun `getW$delegate`(var0: RenderContext) {
      Reflection.property0(PropertyReference0Impl(var0, RenderContext.class, "screenWidth", "getScreenWidth()I", 0) as PropertyReference0)
   }

   public final val h: Int
      public final get() {
         return this.screenHeight
      }


   @JvmStatic
   fun `getH$delegate`(var0: RenderContext) {
      Reflection.property0(PropertyReference0Impl(var0, RenderContext.class, "screenHeight", "getScreenHeight()I", 0) as PropertyReference0)
   }

   public final val player: LocalPlayer
      public final get() {
         val var10000: LocalPlayer = localPlayer
         return var10000
      }


   public final val mc: Minecraft
      public final get() {
         return mc
      }


   public final val camera: Camera
      public final get() {
         val var10000: Camera = this.mc.gameRenderer.getMainCamera()
         return var10000
      }


   public final val cameraPos: Vec3
      public final get() {
         val var10000: Vec3 = this.camera.getPosition()
         return var10000
      }


   public final val isFirstPerson: Boolean
      public final get() {
         return options.getCameraType().isFirstPerson()
      }


   public final val partialTick: Float
      public final get() {
         return this.deltaTracker.getGameTimeDeltaPartialTick(true)
      }


   public final val deltaFrame: Float
      public final get() {
         return this.partialTick
      }


   @JvmStatic
   fun `getDeltaFrame$delegate`(var0: RenderContext) {
      Reflection.property0(PropertyReference0Impl(var0, RenderContext.class, "partialTick", "getPartialTick()F", 0) as PropertyReference0)
   }
}

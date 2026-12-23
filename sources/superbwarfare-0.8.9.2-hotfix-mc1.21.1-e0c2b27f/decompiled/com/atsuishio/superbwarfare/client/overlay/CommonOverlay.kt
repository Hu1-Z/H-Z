package com.atsuishio.superbwarfare.client.overlay

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.client.overlay.components.BaseComponent
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import java.util.ArrayList
import kotlin.jvm.internal.Intrinsics
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.client.DeltaTracker
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.LayeredDraw.Layer
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.player.Player
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
@SourceDebugExtension(["SMAP\nCommonOverlay.kt\nKotlin\n*S Kotlin\n*F\n+ 1 CommonOverlay.kt\ncom/atsuishio/superbwarfare/client/overlay/CommonOverlay\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 3 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,80:1\n1869#2:81\n1870#2:83\n1#3:82\n*S KotlinDebug\n*F\n+ 1 CommonOverlay.kt\ncom/atsuishio/superbwarfare/client/overlay/CommonOverlay\n*L\n51#1:81\n51#1:83\n*E\n"])
public abstract class CommonOverlay : Layer {
   public final val ID: ResourceLocation
   public final val components: MutableList<BaseComponent>
   private final lateinit var context: RenderContext

   open fun CommonOverlay(id: java.lang.String) {
      this.ID = Mod.Companion.loc(id)
      this.components = ArrayList<>()
   }

   public fun registerComponents(vararg components: BaseComponent) {
      CollectionsKt.addAll(this.components, components)
   }

   public open fun RenderContext.preRender() {
   }

   public open fun RenderContext.render() {
      for (`element$iv` in this.components) {
         val it: BaseComponent = `element$iv` as BaseComponent
         if ((`element$iv` as BaseComponent).shouldRender()) {
            it.renderComponent(`$this$render`)
         }
      }
   }

   public open fun shouldRender(): Boolean {
      return !options.hideGui && !MinecraftUtil.isNullOrSpector(localPlayer as Player)
   }

   public open fun render(guiGraphics: GuiGraphics, deltaTracker: DeltaTracker) {
      if (this.shouldRender()) {
         if (this.context == null) {
            this.context = RenderContext(guiGraphics, deltaTracker)
         } else {
            var var10000: RenderContext = this.context
            if (this.context == null) {
               Intrinsics.throwUninitializedPropertyAccessException("context")
               var10000 = null
            }

            var10000.guiGraphics = guiGraphics
            var10000 = this.context
            if (this.context == null) {
               Intrinsics.throwUninitializedPropertyAccessException("context")
               var10000 = null
            }

            var10000.deltaTracker = deltaTracker
         }

         var var6: RenderContext = this.context
         if (this.context == null) {
            Intrinsics.throwUninitializedPropertyAccessException("context")
            var6 = null
         }

         this.preRender(var6)
         this.render(var6)
      }
   }
}

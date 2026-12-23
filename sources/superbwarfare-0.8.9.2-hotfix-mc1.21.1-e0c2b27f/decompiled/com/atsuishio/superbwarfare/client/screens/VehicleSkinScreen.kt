package com.atsuishio.superbwarfare.client.screens

import com.atsuishio.superbwarfare.client.RenderHelper
import com.atsuishio.superbwarfare.data.vehicle_skin.SkinInfo
import com.atsuishio.superbwarfare.data.vehicle_skin.VehicleSkin
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.network.message.send.SetVehicleSkinMessage
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.atsuishio.superbwarfare.tools.RenderDistanceHelper
import com.mojang.blaze3d.platform.Lighting
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import java.util.ArrayList
import java.util.LinkedHashMap
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.AbstractButton
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.client.gui.narration.NarrationElementOutput
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.entity.EntityRenderDispatcher
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.Level
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
@SourceDebugExtension(["SMAP\nVehicleSkinScreen.kt\nKotlin\n*S Kotlin\n*F\n+ 1 VehicleSkinScreen.kt\ncom/atsuishio/superbwarfare/client/screens/VehicleSkinScreen\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,289:1\n774#2:290\n865#2,2:291\n1563#2:293\n1634#2,3:294\n1869#2,2:297\n*S KotlinDebug\n*F\n+ 1 VehicleSkinScreen.kt\ncom/atsuishio/superbwarfare/client/screens/VehicleSkinScreen\n*L\n67#1:290\n67#1:291,2\n68#1:293\n68#1:294,3\n135#1:297,2\n*E\n"])
public class VehicleSkinScreen(entity: Entity) : Screen(Component.empty() as Component) {
   private final val entity: Entity
   private final val previewEntities: MutableMap<String, VehicleEntity>

   public final var currentPage: Int
      internal set

   public final var maxPage: Int
      internal set

   init {
      this.entity = entity
      this.previewEntities = LinkedHashMap<>()
   }

   public open fun isPauseScreen(): Boolean {
      return false
   }

   protected open fun init() {
      super.init()
      this.clearWidgets()
      this.previewEntities.clear()
      this.registerButtons()
   }

   public fun registerButtons() {
      val vehicleType: Entity = this.entity
      var var10000: VehicleEntity = this.entity as? VehicleEntity
      if ((this.entity as? VehicleEntity) != null) {
         val currentSkinId: java.lang.String = var10000.skinId
         val var24: EntityType = var10000.getType()
         val skinEntries: java.util.List = ArrayList()
         skinEntries.add(TuplesKt.to("", null))
         val var51: VehicleSkin.Companion = VehicleSkin.Companion
         var clientLevel: java.lang.Iterable = var51.getSkins(var24).skins
         var j: java.util.Collection = ArrayList()

         for (`item$iv$iv` in clientLevel) {
            if (!((`item$iv$iv` as SkinInfo).id == "vanilla")) {
               j.add(`item$iv$iv`)
            }
         }

         clientLevel = j as java.util.List
         j = ArrayList(CollectionsKt.collectionSizeOrDefault(j as java.util.List, 10))

         for (var40 in clientLevel) {
            j.add(TuplesKt.to((var40 as SkinInfo).id, var40 as SkinInfo))
         }

         skinEntries.addAll(j as java.util.List)
         val var52: ClientLevel = mc.level
         if (var52 != null) {
            val var26: ClientLevel = var52
            val var28: java.util.Iterator = skinEntries.iterator()

            while (var28.hasNext()) {
               val var33: java.lang.String = (var28.next() as Pair).component1() as java.lang.String
               val var41: Entity = var24.create(var26 as Level)
               var10000 = var41 as? VehicleEntity
               if ((var41 as? VehicleEntity) != null) {
                  var10000.skinId = var33
                  this.previewEntities.put(var33, var10000)
               }
            }

            val var29: Int = (skinEntries.size() + 4 - 1) / 4
            this.maxPage = if (var29 > 0) var29 - 1 else 0
            val var31: Int = (this.width - 320) / 2
            val var34: Int = (this.height - 200) / 2
            val var37: Int = var31 + 4
            val var39: Int = var34 + 4
            val var42: java.util.Iterator = skinEntries.iterator()
            var var44: Int = 0

            while (var42.hasNext()) {
               val var46: Int = var44++
               val entry: Pair = var42.next() as Pair
               if (this.currentPage * 4 <= var46 + 1 && var46 + 1 <= this.currentPage * 4 + 4) {
                  val var47: java.lang.String = entry.component1() as java.lang.String
                  this.addRenderableWidget(
                     VehicleSkinScreen.SkinSlotButton(
                        var37 + 144 * (var46 % 4 % 2),
                        var39 + 96 * (var46 % 4 / 2),
                        var47,
                        entry.component2() as SkinInfo,
                        this.previewEntities.get(var47),
                        (this.entity as VehicleEntity).getId(),
                        if (StringsKt.isBlank(var47)) StringsKt.isBlank(currentSkinId) else currentSkinId == var47
                     ) as GuiEventListener
                  )
               }
            }

            this.addRenderableWidget(VehicleSkinScreen.PageButton(var31 + 296, var34 + 4, true) as GuiEventListener)
            this.addRenderableWidget(VehicleSkinScreen.PageButton(var31 + 296, var34 + 102, false) as GuiEventListener)
         }
      }
   }

   public open fun render(pGuiGraphics: GuiGraphics, pMouseX: Int, pMouseY: Int, pPartialTick: Float) {
      this.renderBackground(pGuiGraphics, pMouseX, pMouseY, pPartialTick)
      super.render(pGuiGraphics, pMouseX, pMouseY, pPartialTick)
   }

   public open fun renderBackground(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
      super.renderBackground(guiGraphics, mouseX, mouseY, partialTick)
      guiGraphics.blit(TEXTURE, (this.width - 320) / 2, (this.height - 200) / 2, 0.0F, 0.0F, 320, 200, 328, 328)
   }

   public open fun removed() {
      super.removed()

      for (`element$iv` in this.previewEntities.values()) {
         (`element$iv` as VehicleEntity).discard()
      }

      this.previewEntities.clear()
   }

   public open fun keyPressed(pKeyCode: Int, pScanCode: Int, pModifiers: Int): Boolean {
      if (pKeyCode == options.keyInventory.getKey().getValue()) {
         this.onClose()
         return true
      } else {
         return super.keyPressed(pKeyCode, pScanCode, pModifiers)
      }
   }

   public fun onPageChanged() {
      this.clearWidgets()
      this.registerButtons()
   }

   public companion object {
      private final val TEXTURE: ResourceLocation
      private final val BUTTON: ResourceLocation
      public const val BUTTON_WIDTH: Int = 142
      public const val BUTTON_HEIGHT: Int = 94
      public const val BUTTON_SIZE: Int = 256
      public const val IMAGE_WIDTH: Int = 320
      public const val IMAGE_HEIGHT: Int = 200
      public const val IMAGE_SIZE: Int = 328
      public const val PAGE_SIZE: Int = 4
   }

   @OnlyIn(Dist.CLIENT)
   private inner class PageButton(x: Int, y: Int, forward: Boolean) : AbstractButton(x, y, 20, 94, Component.empty() as Component) {
      public final val forward: Boolean

      init {
         this.forward = forward
      }

      public open fun onPress() {
         val page: Int = VehicleSkinScreen.this.currentPage
         val maxPage: Int = VehicleSkinScreen.this.maxPage
         if (this.forward) {
            VehicleSkinScreen.this.currentPage = RangesKt.coerceIn(page - 1, 0, maxPage)
         } else {
            VehicleSkinScreen.this.currentPage = RangesKt.coerceIn(page + 1, 0, maxPage)
         }

         VehicleSkinScreen.this.onPageChanged()
      }

      protected open fun updateWidgetNarration(pNarrationElementOutput: NarrationElementOutput) {
      }

      protected open fun renderWidget(pGuiGraphics: GuiGraphics, pMouseX: Int, pMouseY: Int, pPartialTick: Float) {
         val uOffset: Float = if (this.forward) 143.0F else 164.0F
         val vOffset: Float = if (this.isHovered) 0.0F else 95.0F
         pGuiGraphics.blit(VehicleSkinScreen.BUTTON, this.getX(), this.getY(), uOffset, vOffset, 20, 94, 256, 256)
      }
   }

   @OnlyIn(Dist.CLIENT)
   @SourceDebugExtension(["SMAP\nVehicleSkinScreen.kt\nKotlin\n*S Kotlin\n*F\n+ 1 VehicleSkinScreen.kt\ncom/atsuishio/superbwarfare/client/screens/VehicleSkinScreen$SkinSlotButton\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,289:1\n1#2:290\n*E\n"])
   private inner class SkinSlotButton(x: Int,
      y: Int,
      skinId: String,
      skinInfo: SkinInfo?,
      previewEntity: VehicleEntity?,
      vehicleEntityId: Int,
      isSelected: Boolean
   ) : AbstractButton(x, y, 142, 94, Component.empty() as Component) {
      private final val skinId: String
      private final val skinInfo: SkinInfo?
      private final val previewEntity: VehicleEntity?
      private final val vehicleEntityId: Int
      private final val isSelected: Boolean

      init {
         this.skinId = skinId
         this.skinInfo = skinInfo
         this.previewEntity = previewEntity
         this.vehicleEntityId = vehicleEntityId
         this.isSelected = isSelected
      }

      protected open fun renderWidget(graphics: GuiGraphics, pMouseX: Int, pMouseY: Int, pPartialTick: Float) {
         val pose: PoseStack = graphics.pose()
         if (!this.isHovered && !this.isSelected) {
            graphics.blit(VehicleSkinScreen.BUTTON, this.getX(), this.getY(), 0.0F, 95.0F, this.width, this.height, 256, 256)
         } else {
            graphics.blit(VehicleSkinScreen.BUTTON, this.getX(), this.getY(), 0.0F, 0.0F, this.width, this.height, 256, 256)
         }

         if (this.previewEntity != null) {
            RenderDistanceHelper.markGuiRenderTimestamp()
            pose.pushPose()
            pose.translate((double)this.getX() + (double)this.width / 2.0, (double)(this.getY() + this.height) - 20.0, 80.0)
            val textColor: Float = this.width * 0.3F / Math.max((float)this.previewEntity.getBoundingBox().getSize(), 1.0F)
            pose.scale(textColor, textColor, -textColor)
            pose.mulPose(Axis.XP.rotationDegrees(195.0F))
            pose.mulPose(Axis.YP.rotationDegrees(30.0F))
            Lighting.setupForEntityInInventory()
            val nameText: EntityRenderDispatcher = mc.getEntityRenderDispatcher()
            nameText.setRenderShadow(false)
            nameText.render(this.previewEntity, 0.0, 0.0, 0.0, 0.0F, 1.0F, pose, graphics.bufferSource() as MultiBufferSource, 15728880)
            graphics.flush()
            nameText.setRenderShadow(true)
            Lighting.setupFor3DItems()
            pose.popPose()
         }

         var var15: Int
         var var10000: java.lang.String
         run label68@{
            var15 = this.getY() + this.height - 35
            if (this.skinInfo != null) {
               var10000 = this.skinInfo.name
               if (var10000 != null) {
                  return@label68
               }
            }

            var10000 = "Vanilla"
         }

         var var16: java.lang.String
         run label71@{
            val description: java.lang.CharSequence = this.skinId
            var16 = (if (StringsKt.isBlank(this.skinId)) "vanilla" else description) as java.lang.String
            if (this.skinInfo != null) {
               var10000 = this.skinInfo.description
               if (var10000 != null) {
                  return@label71
               }
            }

            var10000 = ""
         }

         val var19: Font = VehicleSkinScreen.this.font
         val var20: Int = if (this.isSelected) 16766720 else 16777215
         val var21: java.lang.String = var19.plainSubstrByWidth(var10000, this.width - 4)
         val idText: java.lang.String = var19.plainSubstrByWidth(var16, this.width - 4)
         pose.pushPose()
         pose.translate(0.0, 0.0, 200.0)
         RenderHelper.renderCenteredScrollingString(
            graphics,
            var19,
            Component.literal(var21) as Component,
            1.0F,
            this.getX() + 1,
            this.getY() + 2,
            this.getX() + this.width - 1,
            this.getY() + 13,
            var20
         )
         RenderHelper.renderCenteredScrollingString(
            graphics, var19, Component.literal(idText) as Component, 1.0F, this.getX() + 1, var15 + 12, this.getX() + this.width - 1, var15 + 23, 11184810
         )
         if (!StringsKt.isBlank(var10000)) {
            RenderHelper.renderCenteredScrollingString(
               graphics,
               var19,
               (
                  if (StringsKt.startsWith$default(var10000, "Component#", false, 2, null))
                     Component.translatable(StringsKt.substringAfter$default(var10000, "Component#", null, 2, null))
                     else
                     Component.literal(var10000)
               ) as Component,
               1.0F,
               this.getX() + 1,
               var15 + 23,
               this.getX() + this.width - 1,
               var15 + 34,
               8947848
            )
         }

         pose.popPose()
      }

      public open fun onPress() {
         if (this.isActive()) {
            MinecraftUtil.sendPacketToServer(SetVehicleSkinMessage(this.vehicleEntityId, this.skinId))
            VehicleSkinScreen.this.onClose()
         }
      }

      protected open fun updateWidgetNarration(pNarrationElementOutput: NarrationElementOutput) {
      }
   }
}

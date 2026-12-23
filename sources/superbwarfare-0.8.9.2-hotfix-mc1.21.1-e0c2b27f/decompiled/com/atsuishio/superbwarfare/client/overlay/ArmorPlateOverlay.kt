package com.atsuishio.superbwarfare.client.overlay

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.config.client.DisplayConfig
import com.atsuishio.superbwarfare.config.server.MiscConfig
import com.atsuishio.superbwarfare.init.ModTags
import com.atsuishio.superbwarfare.tools.NBTTool
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.item.ItemStack
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public object ArmorPlateOverlay : CommonOverlay("armor_plate") {
   private final val ICON: ResourceLocation = Mod.Companion.loc("textures/overlay/armor_plate/icon.png")
   private final val BAR_1: ResourceLocation = Mod.Companion.loc("textures/overlay/armor_plate/bar_1.png")
   private final val BAR_2: ResourceLocation = Mod.Companion.loc("textures/overlay/armor_plate/bar_2.png")
   private final val BAR_3: ResourceLocation = Mod.Companion.loc("textures/overlay/armor_plate/bar_3.png")
   private final val BAR_FRAME_1: ResourceLocation = Mod.Companion.loc("textures/overlay/armor_plate/bar_frame_1.png")
   private final val BAR_FRAME_2: ResourceLocation = Mod.Companion.loc("textures/overlay/armor_plate/bar_frame_2.png")
   private final val BAR_FRAME_3: ResourceLocation = Mod.Companion.loc("textures/overlay/armor_plate/bar_frame_3.png")

   public override fun shouldRender(): Boolean {
      return super.shouldRender() && DisplayConfig.ARMOR_PLATE_HUD.get() as java.lang.Boolean
   }

   public override fun RenderContext.render() {
      val stack: ItemStack = `$this$render`.player.getItemBySlot(EquipmentSlot.CHEST)
      if (!(stack == ItemStack.EMPTY)) {
         if (NBTTool.getTag(stack).contains("ArmorPlate")) {
            var armorLevel: Int = MiscConfig.DEFAULT_ARMOR_LEVEL.get() as Int
            if (stack.is(ModTags.Items.MILITARY_ARMOR)) {
               armorLevel = MiscConfig.MILITARY_ARMOR_LEVEL.get() as Int
            } else if (stack.is(ModTags.Items.MILITARY_ARMOR_HEAVY)) {
               armorLevel = MiscConfig.HEAVY_MILITARY_ARMOR_LEVEL.get() as Int
            }

            val var10000: Int = armorLevel
            val var10001: Any = MiscConfig.ARMOR_POINT_PER_LEVEL.get()
            val amount: Double = 60 * (NBTTool.getTag(stack).getDouble("ArmorPlate") / (var10000 * (var10001 as java.lang.Number).intValue()))
            val var16: ResourceLocation = if (armorLevel != null && armorLevel == 2) BAR_2 else (if (armorLevel != null && armorLevel == 3) BAR_3 else BAR_1)
            val var17: ResourceLocation = if (armorLevel != null && armorLevel == 2)
               BAR_FRAME_2
               else
               (if (armorLevel != null && armorLevel == 3) BAR_FRAME_3 else BAR_FRAME_1)
               `$this$render`.guiGraphics.pose().pushPose()
            `$this$render`.guiGraphics.blit(ICON, 10, `$this$render`.h - 13, 0.0F, 0.0F, 8, 8, 8, 8)
            `$this$render`.guiGraphics.blit(var17, 20, `$this$render`.h - 12, 0.0F, 0.0F, 60, 6, 60, 6)
            `$this$render`.guiGraphics.blit(var16, 20, `$this$render`.h - 12, 0.0F, 0.0F, (int)amount, 6, 60, 6)
            `$this$render`.guiGraphics.pose().popPose()
         }
      }
   }
}

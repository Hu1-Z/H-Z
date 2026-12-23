package com.atsuishio.superbwarfare.item.armor

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.init.ModAttributes
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.resource.model.ArmorModelReloadListener
import com.atsuishio.superbwarfare.tiers.ModArmorMaterial
import com.github.mcmodderanchor.simplebedrockmodel.v2.client.renderer.GeoArmorRendererV2
import java.util.ArrayList
import net.minecraft.client.model.HumanoidModel
import net.minecraft.core.Holder
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.EquipmentSlotGroup
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.attributes.AttributeModifier
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation
import net.minecraft.world.item.ArmorItem
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.ArmorItem.Type
import net.minecraft.world.item.Item.Properties
import net.minecraft.world.item.component.ItemAttributeModifiers
import net.minecraft.world.item.component.ItemAttributeModifiers.Entry
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent

public class UsChestIotvItem : ArmorItem(
      ModArmorMaterial.CEMENTED_CARBIDE as Holder, Type.CHESTPLATE, Properties().durability(Type.CHESTPLATE.getDurability(50))
   ) {
   public open fun getDefaultAttributeModifiers(stack: ItemStack): ItemAttributeModifiers {
      val list: ArrayList = ArrayList(super.getDefaultAttributeModifiers(stack).modifiers())
      list.add(
         Entry(
            ModAttributes.BULLET_RESISTANCE as Holder,
            AttributeModifier(
               Mod.ATTRIBUTE_MODIFIER, 0.5 * Math.max(0.0, (double)1 - (double)stack.getDamageValue() / (double)stack.getMaxDamage()), Operation.ADD_VALUE
            ),
            EquipmentSlotGroup.bySlot(this.type.getSlot())
         )
      )
      return ItemAttributeModifiers(list, true)
   }

   @EventBusSubscriber
   public companion object {
      public final val TEXTURE: ResourceLocation
      public final val MODEL: ResourceLocation

      @SubscribeEvent
      public fun registerRender(event: RegisterClientExtensionsEvent) {
         event.registerItem(
            object : IClientItemExtensions {
               private final var renderer: GeoArmorRendererV2?

               public open fun getHumanoidArmorModel(livingEntity: LivingEntity, itemStack: ItemStack, equipmentSlot: EquipmentSlot, original: HumanoidModel<*>): HumanoidModel<
                     *
                  > {
                  if (this.renderer == null) {
                     this.renderer = GeoArmorRendererV2(
                        ArmorModelReloadListener.INSTANCE.getModel(UsChestIotvItem.Companion.MODEL), equipmentSlot, UsChestIotvItem.Companion.TEXTURE
                     )
                  }

                  var var10000: GeoArmorRendererV2 = this.renderer
                  var10000.preparePose(livingEntity, itemStack, equipmentSlot, original)
                  var10000 = this.renderer
                  return var10000 as HumanoidModel<*>
               }
            },
            arrayOf(ModItems.US_CHEST_IOTV)
         )
      }
   }
}

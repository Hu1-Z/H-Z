package ru.liko.warbornrenewed.content.armorset;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent.Post;
import net.neoforged.neoforge.registries.DeferredItem;
import ru.liko.warbornrenewed.Warbornrenewed;

@EventBusSubscriber(modid = "warbornrenewed")
public final class ArmorMovementHandler {
   private static final ResourceLocation ARMOR_SPEED_ID = Warbornrenewed.id("armor_movement_speed");

   private ArmorMovementHandler() {
   }

   @SubscribeEvent
   public static void onEntityTick(Post event) {
      if (event.getEntity() instanceof LivingEntity entity) {
         if (!entity.level().isClientSide) {
            double totalSpeedModifier = 0.0;

            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
               ItemStack stack = entity.getItemBySlot(slot);
               if (!stack.isEmpty() && stack.getItem() instanceof WarbornArmorItem armorItem) {
                  for (WarbornArmorSet armorSet : WarbornArmorRegistry.registeredSets()) {
                     for (DeferredItem<WarbornArmorItem> deferred : armorSet.pieces()) {
                        if (deferred.get() == armorItem) {
                           break;
                        }
                     }
                  }
               }
            }

            AttributeInstance movement = entity.getAttribute(Attributes.MOVEMENT_SPEED);
            if (movement != null) {
               AttributeModifier existing = movement.getModifier(ARMOR_SPEED_ID);
               if (existing != null) {
                  movement.removeModifier(ARMOR_SPEED_ID);
               }

               if (Math.abs(totalSpeedModifier) > 1.0E-6) {
                  AttributeModifier applied = new AttributeModifier(ARMOR_SPEED_ID, totalSpeedModifier, Operation.ADD_MULTIPLIED_BASE);
                  movement.addPermanentModifier(applied);
               }
            }
         }
      }
   }
}

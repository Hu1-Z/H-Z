package net.mcreator.createstuffadditions.procedures;

import net.mcreator.createstuffadditions.init.CreateSaModItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

public class IncreaseReachOnKeyPressedProcedure {
   public static void execute(Entity entity) {
      if (entity != null) {
         if ((entity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY).getItem() == CreateSaModItems.DRONE_CONTROLLER.get()) {
            if (((CustomData)(entity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY)
                     .getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY))
                  .copyTag()
                  .getDouble("tagReach")
               < 28.0) {
               String _tagName = "tagReach";
               double _tagValue = ((CustomData)(entity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY)
                        .getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY))
                     .copyTag()
                     .getDouble("tagReach")
                  + 1.0;
               CustomData.update(
                  DataComponents.CUSTOM_DATA,
                  entity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY,
                  tag -> tag.putDouble("tagReach", _tagValue)
               );
            }
         } else if ((entity instanceof LivingEntity _livEnt ? _livEnt.getOffhandItem() : ItemStack.EMPTY).getItem() == CreateSaModItems.DRONE_CONTROLLER.get()
            && ((CustomData)(entity instanceof LivingEntity _livEnt ? _livEnt.getOffhandItem() : ItemStack.EMPTY)
                     .getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY))
                  .copyTag()
                  .getDouble("tagReach")
               < 28.0) {
            String _tagName = "tagReach";
            double _tagValue = ((CustomData)(entity instanceof LivingEntity _livEnt ? _livEnt.getOffhandItem() : ItemStack.EMPTY)
                     .getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY))
                  .copyTag()
                  .getDouble("tagReach")
               + 1.0;
            CustomData.update(
               DataComponents.CUSTOM_DATA,
               entity instanceof LivingEntity _livEnt ? _livEnt.getOffhandItem() : ItemStack.EMPTY,
               tag -> tag.putDouble("tagReach", _tagValue)
            );
         }
      }
   }
}

package net.mcreator.createstuffadditions.procedures;

import net.mcreator.createstuffadditions.CreateSaMod;
import net.mcreator.createstuffadditions.item.CustomFluidHandlerItemStack;
import net.mcreator.createstuffadditions.network.CreateSaModVariables;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities.FluidHandler;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

public class GrapplinWhiskItemInHandTickProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity, ItemStack itemstack) {
      if (entity != null) {
         double distance = 0.0;
         double hookPosX = 0.0;
         double hookPosY = 0.0;
         double hookPosZ = 0.0;
         if (((IFluidHandlerItem)itemstack.getCapability(FluidHandler.ITEM)).getFluidInTank(0).getAmount() > 0) {
            if (((CustomData)itemstack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag().getBoolean("tagHooked")) {
               if (!world.isEmptyBlock(
                  BlockPos.containing(
                     ((CustomData)itemstack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag().getDouble("xPostion"),
                     ((CustomData)itemstack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag().getDouble("yPostion"),
                     ((CustomData)itemstack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag().getDouble("zPostion")
                  )
               )) {
                  distance = Math.sqrt(
                     (((CustomData)itemstack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag().getDouble("xPostion") - entity.getX())
                           * (
                              ((CustomData)itemstack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag().getDouble("xPostion")
                                 - entity.getX()
                           )
                        + (((CustomData)itemstack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag().getDouble("yPostion") - entity.getY())
                           * (
                              ((CustomData)itemstack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag().getDouble("yPostion")
                                 - entity.getY()
                           )
                        + (((CustomData)itemstack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag().getDouble("zPostion") - entity.getZ())
                           * (
                              ((CustomData)itemstack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag().getDouble("zPostion")
                                 - entity.getZ()
                           )
                  );
                  entity.setDeltaMovement(
                     new Vec3(
                        entity.getDeltaMovement().x()
                           + (
                                 ((CustomData)itemstack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag().getDouble("xPostion")
                                    + 0.5
                                    - entity.getX()
                              )
                              / distance
                              * CreateSaModVariables.MapVariables.get(world).grapplinWhiskSpeed,
                        entity.getDeltaMovement().y()
                           + (
                                 ((CustomData)itemstack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag().getDouble("yPostion")
                                    + 0.5
                                    - entity.getY()
                              )
                              / distance
                              * CreateSaModVariables.MapVariables.get(world).grapplinWhiskSpeed,
                        entity.getDeltaMovement().z()
                           + (
                                 ((CustomData)itemstack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag().getDouble("zPostion")
                                    + 0.5
                                    - entity.getZ()
                              )
                              / distance
                              * CreateSaModVariables.MapVariables.get(world).grapplinWhiskSpeed
                     )
                  );
                  if (entity.getDeltaMovement().y() >= -0.2) {
                     entity.fallDistance = 0.0F;
                  }

                  if (!world.isClientSide() && world instanceof Level _level) {
                     if (!_level.isClientSide()) {
                        _level.playSound(
                           null,
                           BlockPos.containing(entity.getX(), entity.getY(), entity.getZ()),
                           (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("item.armor.equip_chain")),
                           SoundSource.NEUTRAL,
                           0.25F,
                           0.5F
                        );
                     } else {
                        _level.playLocalSound(
                           entity.getX(),
                           entity.getY(),
                           entity.getZ(),
                           (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("item.armor.equip_chain")),
                           SoundSource.NEUTRAL,
                           0.25F,
                           0.5F,
                           false
                        );
                     }
                  }

                  if (((CustomData)itemstack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag().getDouble("tagCooldown") >= 5.0) {
                     CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.LAVA, 10), false);
                     String _tagName = "tagCooldown";
                     double _tagValue = 0.0;
                     CustomData.update(DataComponents.CUSTOM_DATA, itemstack, tag -> tag.putDouble("tagCooldown", 0.0));
                  } else {
                     String _tagName = "tagCooldown";
                     double _tagValue = ((CustomData)itemstack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag().getDouble("tagCooldown")
                        + 1.0;
                     CustomData.update(DataComponents.CUSTOM_DATA, itemstack, tag -> tag.putDouble("tagCooldown", _tagValue));
                  }
               } else {
                  String _tagName = "tagHooked";
                  boolean _tagValue = false;
                  CustomData.update(DataComponents.CUSTOM_DATA, itemstack, tag -> tag.putBoolean("tagHooked", false));
               }

               CreateSaMod.queueServerWork(
                  2,
                  () -> {
                     if ((entity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY).getItem() != itemstack.getItem()
                        || (entity instanceof LivingEntity _livEnt ? _livEnt.getOffhandItem() : ItemStack.EMPTY).getItem() == itemstack.getItem()) {
                        String _tagNamex = "tagHooked";
                        boolean _tagValuex = false;
                        CustomData.update(DataComponents.CUSTOM_DATA, itemstack, tag -> tag.putBoolean("tagHooked", false));
                     }
                  }
               );
            }
         } else {
            String _tagName = "tagHooked";
            boolean _tagValue = false;
            CustomData.update(DataComponents.CUSTOM_DATA, itemstack, tag -> tag.putBoolean("tagHooked", false));
         }
      }
   }
}

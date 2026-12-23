package net.mcreator.createstuffadditions.procedures;

import net.mcreator.createstuffadditions.item.CustomFluidHandlerItemStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities.FluidHandler;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

public class CreativeFillingTankItemInInventoryTickProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         boolean isFillable = false;
         ItemStack _stack = ItemStack.EMPTY;
         if ((entity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY)
            .is(ItemTags.create(ResourceLocation.parse("create_sa:fuelable")))) {
            _stack = entity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY;
            if (_stack.getCapability(FluidHandler.ITEM) != null) {
               IFluidHandlerItem handler = (IFluidHandlerItem)_stack.getCapability(FluidHandler.ITEM);
               isFillable = handler.getFluidInTank(0).getAmount() < handler.getTankCapacity(0);
            }

            if (isFillable) {
               int filled = CustomFluidHandlerItemStack.fillTank(_stack, new FluidStack(Fluids.LAVA, 500), false);
               if (world instanceof Level _level) {
                  if (!_level.isClientSide()) {
                     _level.playSound(
                        null,
                        BlockPos.containing(x, y, z),
                        (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("item.bucket.empty")),
                        SoundSource.NEUTRAL,
                        0.01F,
                        2.0F
                     );
                  } else {
                     _level.playLocalSound(
                        x,
                        y,
                        z,
                        (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("item.bucket.empty")),
                        SoundSource.NEUTRAL,
                        0.01F,
                        2.0F,
                        false
                     );
                  }
               }
            }
         }

         if ((entity instanceof LivingEntity _livEnt ? _livEnt.getOffhandItem() : ItemStack.EMPTY)
            .is(ItemTags.create(ResourceLocation.parse("create_sa:fuelable")))) {
            _stack = entity instanceof LivingEntity _livEnt ? _livEnt.getOffhandItem() : ItemStack.EMPTY;
            if (_stack.getCapability(FluidHandler.ITEM) != null) {
               IFluidHandlerItem handler = (IFluidHandlerItem)_stack.getCapability(FluidHandler.ITEM);
               isFillable = handler.getFluidInTank(0).getAmount() < handler.getTankCapacity(0);
            }

            if (isFillable) {
               int filled = CustomFluidHandlerItemStack.fillTank(_stack, new FluidStack(Fluids.LAVA, 500), false);
               if (world instanceof Level _level) {
                  if (!_level.isClientSide()) {
                     _level.playSound(
                        null,
                        BlockPos.containing(x, y, z),
                        (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("item.bucket.empty")),
                        SoundSource.NEUTRAL,
                        0.01F,
                        2.0F
                     );
                  } else {
                     _level.playLocalSound(
                        x,
                        y,
                        z,
                        (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("item.bucket.empty")),
                        SoundSource.NEUTRAL,
                        0.01F,
                        2.0F,
                        false
                     );
                  }
               }
            }
         }

         if ((entity instanceof LivingEntity _entGetArmor ? _entGetArmor.getItemBySlot(EquipmentSlot.CHEST) : ItemStack.EMPTY)
            .is(ItemTags.create(ResourceLocation.parse("create_sa:fuelable")))) {
            _stack = entity instanceof LivingEntity _livEnt ? _livEnt.getItemBySlot(EquipmentSlot.CHEST) : ItemStack.EMPTY;
            if (_stack.getCapability(FluidHandler.ITEM) != null) {
               IFluidHandlerItem handler = (IFluidHandlerItem)_stack.getCapability(FluidHandler.ITEM);
               isFillable = handler.getFluidInTank(0).getAmount() < handler.getTankCapacity(0);
            }

            if (isFillable) {
               int filled = CustomFluidHandlerItemStack.fillTank(_stack, new FluidStack(Fluids.LAVA, 500), false);
               if (world instanceof Level _level) {
                  if (!_level.isClientSide()) {
                     _level.playSound(
                        null,
                        BlockPos.containing(x, y, z),
                        (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("item.bucket.empty")),
                        SoundSource.NEUTRAL,
                        0.01F,
                        2.0F
                     );
                  } else {
                     _level.playLocalSound(
                        x,
                        y,
                        z,
                        (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("item.bucket.empty")),
                        SoundSource.NEUTRAL,
                        0.01F,
                        2.0F,
                        false
                     );
                  }
               }
            }
         }

         if ((entity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY)
            .is(ItemTags.create(ResourceLocation.parse("create_sa:fillable")))) {
            _stack = entity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY;
            if (_stack.getCapability(FluidHandler.ITEM) != null) {
               IFluidHandlerItem handler = (IFluidHandlerItem)_stack.getCapability(FluidHandler.ITEM);
               if (_stack.is(ItemTags.create(ResourceLocation.parse("create_sa:fuelable")))) {
                  isFillable = handler.getFluidInTank(1).getAmount() < handler.getTankCapacity(1);
               } else {
                  isFillable = handler.getFluidInTank(0).getAmount() < handler.getTankCapacity(0);
               }
            }

            if (isFillable) {
               int filled = CustomFluidHandlerItemStack.fillTank(_stack, new FluidStack(Fluids.WATER, 500), false);
               if (world instanceof Level _level) {
                  if (!_level.isClientSide()) {
                     _level.playSound(
                        null,
                        BlockPos.containing(x, y, z),
                        (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("item.bucket.empty")),
                        SoundSource.NEUTRAL,
                        0.01F,
                        2.0F
                     );
                  } else {
                     _level.playLocalSound(
                        x,
                        y,
                        z,
                        (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("item.bucket.empty")),
                        SoundSource.NEUTRAL,
                        0.01F,
                        2.0F,
                        false
                     );
                  }
               }
            }
         }

         if ((entity instanceof LivingEntity _livEnt ? _livEnt.getOffhandItem() : ItemStack.EMPTY)
            .is(ItemTags.create(ResourceLocation.parse("create_sa:fillable")))) {
            _stack = entity instanceof LivingEntity _livEnt ? _livEnt.getOffhandItem() : ItemStack.EMPTY;
            if (_stack.getCapability(FluidHandler.ITEM) != null) {
               IFluidHandlerItem handler = (IFluidHandlerItem)_stack.getCapability(FluidHandler.ITEM);
               if (_stack.is(ItemTags.create(ResourceLocation.parse("create_sa:fuelable")))) {
                  isFillable = handler.getFluidInTank(1).getAmount() < handler.getTankCapacity(1);
               } else {
                  isFillable = handler.getFluidInTank(0).getAmount() < handler.getTankCapacity(0);
               }
            }

            if (isFillable) {
               int filled = CustomFluidHandlerItemStack.fillTank(_stack, new FluidStack(Fluids.WATER, 500), false);
               if (world instanceof Level _level) {
                  if (!_level.isClientSide()) {
                     _level.playSound(
                        null,
                        BlockPos.containing(x, y, z),
                        (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("item.bucket.empty")),
                        SoundSource.NEUTRAL,
                        0.01F,
                        2.0F
                     );
                  } else {
                     _level.playLocalSound(
                        x,
                        y,
                        z,
                        (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("item.bucket.empty")),
                        SoundSource.NEUTRAL,
                        0.01F,
                        2.0F,
                        false
                     );
                  }
               }
            }
         }

         if ((entity instanceof LivingEntity _entGetArmor ? _entGetArmor.getItemBySlot(EquipmentSlot.CHEST) : ItemStack.EMPTY)
            .is(ItemTags.create(ResourceLocation.parse("create_sa:fillable")))) {
            _stack = entity instanceof LivingEntity _livEnt ? _livEnt.getItemBySlot(EquipmentSlot.CHEST) : ItemStack.EMPTY;
            if (_stack.getCapability(FluidHandler.ITEM) != null) {
               IFluidHandlerItem handler = (IFluidHandlerItem)_stack.getCapability(FluidHandler.ITEM);
               if (_stack.is(ItemTags.create(ResourceLocation.parse("create_sa:fuelable")))) {
                  isFillable = handler.getFluidInTank(1).getAmount() < handler.getTankCapacity(1);
               } else {
                  isFillable = handler.getFluidInTank(0).getAmount() < handler.getTankCapacity(0);
               }
            }

            if (isFillable) {
               int filled = CustomFluidHandlerItemStack.fillTank(_stack, new FluidStack(Fluids.WATER, 500), false);
               if (world instanceof Level _level) {
                  if (!_level.isClientSide()) {
                     _level.playSound(
                        null,
                        BlockPos.containing(x, y, z),
                        (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("item.bucket.empty")),
                        SoundSource.NEUTRAL,
                        0.01F,
                        2.0F
                     );
                  } else {
                     _level.playLocalSound(
                        x,
                        y,
                        z,
                        (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("item.bucket.empty")),
                        SoundSource.NEUTRAL,
                        0.01F,
                        2.0F,
                        false
                     );
                  }
               }
            }
         }
      }
   }
}

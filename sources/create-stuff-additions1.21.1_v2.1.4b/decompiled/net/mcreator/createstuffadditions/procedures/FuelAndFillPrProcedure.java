package net.mcreator.createstuffadditions.procedures;

import javax.annotation.Nullable;
import net.mcreator.createstuffadditions.init.CreateSaModParticleTypes;
import net.mcreator.createstuffadditions.item.CustomFluidHandlerItemStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities.FluidHandler;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.items.ItemHandlerHelper;

@EventBusSubscriber
public class FuelAndFillPrProcedure {
   @SubscribeEvent
   public static void onGemDropped(ItemTossEvent event) {
      execute(
         event,
         event.getPlayer().level(),
         event.getPlayer().getX(),
         event.getPlayer().getY(),
         event.getPlayer().getZ(),
         event.getPlayer(),
         event.getEntity().getItem()
      );
   }

   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity, ItemStack itemstack) {
      execute(null, world, x, y, z, entity, itemstack);
   }

   private static void execute(@Nullable Event event, LevelAccessor world, double x, double y, double z, Entity entity, ItemStack itemstack) {
      if (entity != null) {
         ItemStack _stack = ItemStack.EMPTY;
         boolean isFillable = false;
         if ((entity instanceof LivingEntity _livEnt ? _livEnt.getOffhandItem() : ItemStack.EMPTY)
            .is(ItemTags.create(ResourceLocation.parse("create_sa:fillable")))) {
            _stack = entity instanceof LivingEntity _livEnt ? _livEnt.getOffhandItem() : ItemStack.EMPTY;
            if (_stack.getCapability(FluidHandler.ITEM) != null
               && (itemstack.getItem() == Items.WATER_BUCKET || itemstack.getItem() == Items.POTION || itemstack.getItem() == Blocks.WET_SPONGE.asItem())) {
               IFluidHandlerItem handler = (IFluidHandlerItem)_stack.getCapability(FluidHandler.ITEM);
               if (_stack.is(ItemTags.create(ResourceLocation.parse("create_sa:fuelable")))) {
                  isFillable = handler.getFluidInTank(1).getAmount() < handler.getTankCapacity(1);
               } else {
                  isFillable = handler.getFluidInTank(0).getAmount() < handler.getTankCapacity(0);
               }

               if (isFillable) {
                  if (itemstack.getItem() == Items.WATER_BUCKET) {
                     if (entity instanceof Player _player) {
                        ItemStack _setstack = new ItemStack(Items.BUCKET).copy();
                        _setstack.setCount(itemstack.getCount());
                        ItemHandlerHelper.giveItemToPlayer(_player, _setstack);
                     }

                     int var24 = CustomFluidHandlerItemStack.fillTank(_stack, new FluidStack(Fluids.WATER, 1000), false);
                  } else if (itemstack.getItem() == Items.POTION) {
                     if (entity instanceof Player _player) {
                        ItemStack _setstack = new ItemStack(Items.GLASS_BOTTLE).copy();
                        _setstack.setCount(itemstack.getCount());
                        ItemHandlerHelper.giveItemToPlayer(_player, _setstack);
                     }

                     int var26 = CustomFluidHandlerItemStack.fillTank(_stack, new FluidStack(Fluids.WATER, 250), false);
                  } else if (itemstack.getItem() == Blocks.WET_SPONGE.asItem()) {
                     if (entity instanceof Player _player) {
                        ItemStack _setstack = new ItemStack(Blocks.SPONGE).copy();
                        _setstack.setCount(itemstack.getCount());
                        ItemHandlerHelper.giveItemToPlayer(_player, _setstack);
                     }

                     int var28 = CustomFluidHandlerItemStack.fillTank(_stack, new FluidStack(Fluids.WATER, 500), false);
                  }

                  if (event instanceof ICancellableEvent _cancellable) {
                     _cancellable.setCanceled(true);
                  }

                  if (world instanceof ServerLevel _level) {
                     _level.sendParticles((SimpleParticleType)CreateSaModParticleTypes.WATER_CLOUD.get(), x, y + 1.45, z, 2, 0.2, 0.2, 0.2, 0.0);
                  }

                  if (world instanceof Level _level) {
                     if (!_level.isClientSide()) {
                        _level.playSound(
                           null,
                           BlockPos.containing(x, y, z),
                           (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("item.bucket.empty")),
                           SoundSource.NEUTRAL,
                           1.0F,
                           0.5F
                        );
                     } else {
                        _level.playLocalSound(
                           x,
                           y,
                           z,
                           (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("item.bucket.empty")),
                           SoundSource.NEUTRAL,
                           1.0F,
                           0.5F,
                           false
                        );
                     }
                  }
               }
            }
         }

         if ((entity instanceof LivingEntity _livEnt ? _livEnt.getOffhandItem() : ItemStack.EMPTY)
            .is(ItemTags.create(ResourceLocation.parse("create_sa:fuelable")))) {
            _stack = entity instanceof LivingEntity _livEnt ? _livEnt.getOffhandItem() : ItemStack.EMPTY;
            if (_stack.getCapability(FluidHandler.ITEM) != null && itemstack.getBurnTime(null) > 1) {
               IFluidHandlerItem handler = (IFluidHandlerItem)_stack.getCapability(FluidHandler.ITEM);
               isFillable = handler.getFluidInTank(0).getAmount() < handler.getTankCapacity(0);
               if (isFillable) {
                  if (itemstack.getItem() == Items.LAVA_BUCKET && entity instanceof Player _player) {
                     ItemStack _setstack = new ItemStack(Items.BUCKET).copy();
                     _setstack.setCount(itemstack.getCount());
                     ItemHandlerHelper.giveItemToPlayer(_player, _setstack);
                  }

                  if (event instanceof ICancellableEvent _cancellable) {
                     _cancellable.setCanceled(true);
                  }

                  int filled = CustomFluidHandlerItemStack.fillTank(
                     _stack, new FluidStack(Fluids.LAVA, (int)(10L * Math.round(itemstack.getBurnTime(null) * 0.005) * itemstack.getCount())), false
                  );
                  if (world instanceof ServerLevel _level) {
                     _level.sendParticles(ParticleTypes.LARGE_SMOKE, x, y + 1.45, z, 2, 0.2, 0.2, 0.2, 0.0);
                  }

                  if (world instanceof Level _level) {
                     if (!_level.isClientSide()) {
                        _level.playSound(
                           null,
                           BlockPos.containing(x, y, z),
                           (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("block.fire.extinguish")),
                           SoundSource.NEUTRAL,
                           1.0F,
                           0.5F
                        );
                     } else {
                        _level.playLocalSound(
                           x,
                           y,
                           z,
                           (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("block.fire.extinguish")),
                           SoundSource.NEUTRAL,
                           1.0F,
                           0.5F,
                           false
                        );
                     }
                  }
               }
            }
         }
      }
   }
}

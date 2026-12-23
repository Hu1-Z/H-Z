package net.mcreator.createstuffadditions.procedures;

import net.mcreator.createstuffadditions.item.CustomFluidHandlerItemStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities.FluidHandler;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

public class AndesiteExoskeletonBodyTickEventProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity, ItemStack itemstack) {
      if (entity != null) {
         if (((IFluidHandlerItem)itemstack.getCapability(FluidHandler.ITEM)).getFluidInTank(0).getAmount() > 0) {
            if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide()) {
               _entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 18, 0, false, false));
            }

            if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide()) {
               _entity.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 19, 1, false, false));
            }

            if (((CustomData)itemstack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag().getDouble("tagCooldown") >= 40.0) {
               if (world instanceof Level _level) {
                  if (!_level.isClientSide()) {
                     _level.playSound(
                        null,
                        BlockPos.containing(x, y, z),
                        (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("entity.generic.extinguish_fire")),
                        SoundSource.PLAYERS,
                        0.02F,
                        -4.0F
                     );
                  } else {
                     _level.playLocalSound(
                        x,
                        y,
                        z,
                        (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("entity.generic.extinguish_fire")),
                        SoundSource.PLAYERS,
                        0.02F,
                        -4.0F,
                        false
                     );
                  }
               }

               CustomFluidHandlerItemStack.drainTank(itemstack, new FluidStack(Fluids.LAVA, 10), false);
               String _tagName = "tagCooldown";
               double _tagValue = 0.0;
               CustomData.update(DataComponents.CUSTOM_DATA, itemstack, tag -> tag.putDouble("tagCooldown", 0.0));
            } else {
               String _tagName = "tagCooldown";
               double _tagValue = ((CustomData)itemstack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag().getDouble("tagCooldown") + 1.0;
               CustomData.update(DataComponents.CUSTOM_DATA, itemstack, tag -> tag.putDouble("tagCooldown", _tagValue));
            }

            if (((CustomData)itemstack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag().getDouble("tagRotate") == 8.0) {
               String _tagName = "tagRotate";
               double _tagValue = 0.0;
               CustomData.update(DataComponents.CUSTOM_DATA, itemstack, tag -> tag.putDouble("tagRotate", 0.0));
            } else {
               String _tagName = "tagRotate";
               double _tagValue = ((CustomData)itemstack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag().getDouble("tagRotate") + 1.0;
               CustomData.update(DataComponents.CUSTOM_DATA, itemstack, tag -> tag.putDouble("tagRotate", _tagValue));
            }

            if (Math.random() < 0.05 && world instanceof ServerLevel _level) {
               _level.sendParticles(ParticleTypes.SMOKE, x, y + 1.45, z, 1, 0.15, 0.15, 0.15, 0.0);
            }
         }
      }
   }
}

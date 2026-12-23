package net.mcreator.createstuffadditions.procedures;

import java.util.Optional;
import net.mcreator.createstuffadditions.CreateSaMod;
import net.mcreator.createstuffadditions.entity.LiftedBlockEntity;
import net.mcreator.createstuffadditions.init.CreateSaModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.capabilities.Capabilities.FluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

public class BlockPickerRightclickedOnBlockProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, ItemStack itemstack) {
      if (world instanceof Level _level) {
         if (!_level.isClientSide()) {
            _level.playSound(
               null,
               BlockPos.containing(x, y, z),
               (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("block.beacon.activate")),
               SoundSource.NEUTRAL,
               0.1F,
               -4.0F
            );
         } else {
            _level.playLocalSound(
               x, y, z, (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("block.beacon.activate")), SoundSource.NEUTRAL, 0.1F, -4.0F, false
            );
         }
      }

      if (((IFluidHandlerItem)itemstack.getCapability(FluidHandler.ITEM)).getFluidInTank(0).getAmount() > 0
         && world.getBlockState(BlockPos.containing(x, y, z)).getDestroySpeed(world, BlockPos.containing(x, y, z)) >= 0.0F
         && world.getBlockState(BlockPos.containing(x, y, z)).getDestroySpeed(world, BlockPos.containing(x, y, z)) < 50.0F
         && world.getBlockState(BlockPos.containing(x, y, z)).getBlock() != Blocks.SPAWNER
         && !world.isEmptyBlock(BlockPos.containing(x, y, z))
         && world.isEmptyBlock(BlockPos.containing(x, y + 1.0, z))
         && !world.isClientSide()) {
         if (world instanceof ServerLevel _level) {
            Entity entityToSpawn = ((EntityType)CreateSaModEntities.LIFTED_BLOCK.get()).spawn(_level, BlockPos.containing(x, y, z), MobSpawnType.MOB_SUMMONED);
            if (entityToSpawn != null) {
               entityToSpawn.setDeltaMovement(0.0, 0.0, 0.0);
               entityToSpawn.setYBodyRot(0.0F);
               if (entityToSpawn instanceof LiftedBlockEntity _datEntSetI) {
                  _datEntSetI.getEntityData().set(LiftedBlockEntity.DATA_BLOCK, Optional.of(world.getBlockState(BlockPos.containing(x, y, z))));
               }
            }
         }

         world.setBlock(BlockPos.containing(x, y, z), Blocks.AIR.defaultBlockState(), 3);
         if (world instanceof Level _level) {
            _level.updateNeighborsAt(BlockPos.containing(x, y, z), _level.getBlockState(BlockPos.containing(x, y, z)).getBlock());
         }
      }

      CreateSaMod.queueServerWork(1, () -> {
         String _tagName = "tagAction";
         boolean _tagValue = true;
         CustomData.update(DataComponents.CUSTOM_DATA, itemstack, tag -> tag.putBoolean("tagAction", true));
      });
   }
}

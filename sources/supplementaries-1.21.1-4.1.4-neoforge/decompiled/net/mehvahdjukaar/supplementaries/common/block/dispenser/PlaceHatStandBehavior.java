package net.mehvahdjukaar.supplementaries.common.block.dispenser;

import java.util.function.Consumer;
import net.mehvahdjukaar.moonlight.api.util.DispenserHelper.AdditionalDispenserBehavior;
import net.mehvahdjukaar.supplementaries.common.entities.HatStandEntity;
import net.mehvahdjukaar.supplementaries.reg.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;

public class PlaceHatStandBehavior extends AdditionalDispenserBehavior {
   public PlaceHatStandBehavior(Item item) {
      super(item);
   }

   protected InteractionResultHolder<ItemStack> customBehavior(BlockSource blockSource, ItemStack itemStack) {
      Direction direction = (Direction)blockSource.state().getValue(DispenserBlock.FACING);
      BlockPos blockPos = blockSource.pos().relative(direction);
      ServerLevel serverLevel = blockSource.level();
      Consumer<HatStandEntity> consumer = EntityType.appendDefaultStackConfig(
         armorStandx -> armorStandx.setYRot(direction.toYRot()), serverLevel, itemStack, null
      );
      HatStandEntity armorStand = (HatStandEntity)ModEntities.HAT_STAND.get().spawn(serverLevel, consumer, blockPos, MobSpawnType.DISPENSER, false, false);
      if (armorStand != null) {
         itemStack.shrink(1);
      }

      return InteractionResultHolder.success(itemStack);
   }
}

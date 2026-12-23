package net.geforcemods.securitycraft.items.properties;

import net.geforcemods.securitycraft.api.IDisguisable;
import net.geforcemods.securitycraft.api.IOwnable;
import net.geforcemods.securitycraft.components.GlobalPositionComponent;
import net.geforcemods.securitycraft.util.IBlockMine;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;

public record BlockLinked(DataComponentType<?> positionComponent, HitCheck hitCheck) {
   public static final float NO_POSITIONS = 0.0F;
   public static final float UNKNOWN = 0.25F;
   public static final float NOT_LINKED = 0.5F;
   public static final float LINKED = 0.75F;

   public float get(ItemStack stack, ClientLevel level, LivingEntity entity, int seed) {
      if (!(stack.get(this.positionComponent) instanceof GlobalPositionComponent positions)) {
         return 0.0F;
      } else {
         if (level != null && entity instanceof Player player) {
            BlockHitResult hitResult = HitCheck.getHitResult(level, player);
            if (hitResult != null) {
               BlockPos pos = hitResult.getBlockPos();
               BlockEntity be = level.getBlockEntity(pos);
               if (!(be instanceof IOwnable ownable && ownable.isOwnedBy(player))
                  && (be == null || be.getBlockState().getBlock() instanceof IBlockMine || IDisguisable.getDisguisedBlockState(be).isPresent())) {
                  return this.returnBasedOnComponent(positions);
               }

               if (this.hitCheck.isValidHitResult(level, hitResult)) {
                  GlobalPos globalPos = new GlobalPos(level.dimension(), pos);
                  return positions.isPositionAdded(globalPos) ? 0.75F : 0.5F;
               }
            }
         }

         return this.returnBasedOnComponent(positions);
      }
   }

   private final float returnBasedOnComponent(GlobalPositionComponent positions) {
      return positions.isEmpty() ? 0.0F : 0.25F;
   }
}

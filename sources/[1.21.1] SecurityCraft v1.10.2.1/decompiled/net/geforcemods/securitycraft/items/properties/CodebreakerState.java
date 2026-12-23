package net.geforcemods.securitycraft.items.properties;

import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.IDisguisable;
import net.geforcemods.securitycraft.api.IOwnable;
import net.geforcemods.securitycraft.components.CodebreakerData;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;

public record CodebreakerState(HitCheck hitCheck) {
   public static final float DEFAULT = 0.0F;
   public static final float DECODING = 0.25F;
   public static final float FAILURE = 0.5F;
   public static final float SUCCESS = 0.75F;

   public float get(ItemStack stack, ClientLevel level, LivingEntity entity, int seed) {
      CodebreakerData codebreakerData = (CodebreakerData)stack.getOrDefault(SCContent.CODEBREAKER_DATA, CodebreakerData.DEFAULT);
      boolean isPlayer = entity instanceof Player;
      if ((!isPlayer || !((Player)entity).isCreative() && !((Player)entity).isSpectator()) && codebreakerData.wasRecentlyUsed()) {
         return codebreakerData.wasSuccessful() ? 0.75F : 0.5F;
      }

      if (level != null && isPlayer) {
         Player player = (Player)entity;
         BlockHitResult hitResult = HitCheck.getHitResult(level, player);
         if (hitResult != null) {
            BlockPos pos = hitResult.getBlockPos();
            BlockEntity be = level.getBlockEntity(pos);
            if (!(be instanceof IOwnable ownable && ownable.isOwnedBy(player)) && IDisguisable.getDisguisedBlockState(be).isPresent()) {
               return 0.0F;
            }

            if (this.hitCheck.isValidHitResult(level, hitResult)) {
               return 0.25F;
            }
         }
      }

      return 0.0F;
   }
}

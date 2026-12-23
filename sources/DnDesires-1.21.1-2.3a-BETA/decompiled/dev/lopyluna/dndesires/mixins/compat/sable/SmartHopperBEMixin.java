package dev.lopyluna.dndesires.mixins.compat.sable;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import dev.lopyluna.dndesires.content.blocks.logistics.smart_hopper.SmartHopperBE;
import dev.lopyluna.dndesires.content.blocks.logistics.smart_hopper.SmartHopperBlock;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.companion.math.BoundingBox3d;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SmartHopperBE.class)
public abstract class SmartHopperBEMixin extends SmartBlockEntity {
   @Shadow
   protected abstract boolean cantAcceptItem(ItemStack var1, BlockState var2);

   @Shadow
   public abstract ItemStack handleExtracting(ItemStack var1, BlockState var2);

   protected SmartHopperBEMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
   }

   @Unique
   private SubLevel DnDesires$getSubLevel() {
      return Sable.HELPER.getContaining(this);
   }

   @Inject(method = "suckInItems", at = @At("HEAD"), cancellable = true)
   private void DnDesires$suckInItems(BlockState state, Level level, CallbackInfo ci) {
      SubLevel subLevel = this.DnDesires$getSubLevel();
      if (subLevel != null) {
         BlockPos blockPosAbove = this.worldPosition.above();
         BlockState blockStateAbove = level.getBlockState(blockPosAbove);
         boolean canSuck = !blockStateAbove.isCollisionShapeFullBlock(level, blockPosAbove) || blockStateAbove.is(BlockTags.DOES_NOT_BLOCK_HOPPERS);
         if (canSuck) {
            Vec3 localCenter = Vec3.atCenterOf(this.worldPosition);
            Vec3 worldCenter = Sable.HELPER.projectOutOfSubLevel(level, localCenter);
            AABB worldSearchBox = SmartHopperBlock.SUCK_AABB.move(worldCenter.x - 0.5, worldCenter.y - 0.5, worldCenter.z - 0.5);

            for (ItemEntity entity : level.getEntitiesOfClass(ItemEntity.class, worldSearchBox, EntitySelector.ENTITY_STILL_ALIVE)) {
               ItemStack stack = entity.getItem().copy();
               if (!stack.isEmpty()) {
                  AABB localEntityBox = new BoundingBox3d(entity.getBoundingBox()).transformInverse(subLevel.logicalPose(), new BoundingBox3d()).toMojang();
                  if (localEntityBox.move(-this.worldPosition.getX(), -this.worldPosition.getY(), -this.worldPosition.getZ())
                        .intersects(SmartHopperBlock.SUCK_AABB)
                     && !this.cantAcceptItem(stack, state)) {
                     entity.setItem(this.handleExtracting(stack, state));
                  }
               }
            }
         }

         ci.cancel();
      }
   }
}

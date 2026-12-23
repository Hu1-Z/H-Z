package frontline.combat.fcp.entity.vehicle.JohnDeere;

import frontline.combat.fcp.entity.vehicle.Trailers.AbstractTrailerEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEvent.Context;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.ItemAbilities;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.util.GeckoLibUtil;

public class CultivatorEntity extends AbstractTrailerEntity {
   private static final double ROW_HALF_WIDTH = 4.5;
   private static final double ROW_SPACING = 1.0;
   private static final double ROW_LOCAL_Z = 0.0;
   private static final int SEARCH_DEPTH = 3;
   private static final int SEARCH_UP = 2;
   private static final double TILL_STEP = 0.5;
   private static final int MAX_STEPS = 8;
   private static final double TELEPORT_DISTANCE = 12.0;
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private double lastTillX = Double.NaN;
   private double lastTillZ = Double.NaN;

   public CultivatorEntity(EntityType<CultivatorEntity> type, Level world) {
      super(type, world);
   }

   @Override
   protected double renderCullPadding() {
      return 10.0;
   }

   public void registerControllers(ControllerRegistrar reg) {
      reg.add(new AnimationController(this, "base", 0, state -> PlayState.STOP));
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   @Override
   public void baseTick() {
      super.baseTick();
      if (!this.level().isClientSide()) {
         if (!this.towedForWork()) {
            this.lastTillX = Double.NaN;
            this.lastTillZ = Double.NaN;
         } else if (Double.isNaN(this.lastTillX)) {
            this.lastTillX = this.getX();
            this.lastTillZ = this.getZ();
         } else {
            double dx = this.getX() - this.lastTillX;
            double dz = this.getZ() - this.lastTillZ;
            double dist = Math.sqrt(dx * dx + dz * dz);
            if (dist > 12.0) {
               this.lastTillX = this.getX();
               this.lastTillZ = this.getZ();
            } else if (!(dist < 0.5)) {
               int steps = (int)Math.min(8.0, Math.ceil(dist / 0.5));

               for (int s = 1; s <= steps; s++) {
                  double t = (double)s / steps;
                  this.tillRow(this.lastTillX + dx * t, this.lastTillZ + dz * t);
               }

               this.lastTillX = this.getX();
               this.lastTillZ = this.getZ();
            }
         }
      }
   }

   private void tillRow(double cx, double cz) {
      int count = (int)Math.floor(9.0) + 1;

      for (int i = 0; i < count; i++) {
         double lx = -4.5 + i * 1.0;
         Vec3 off = this.rotateBodyLocal(lx, 0.0, 0.0);
         this.tillAt(cx + off.x, this.getY() + off.y, cz + off.z);
      }
   }

   private void tillAt(double wx, double wy, double wz) {
      Level level = this.level();
      BlockPos base = BlockPos.containing(wx, wy, wz);
      if (level.hasChunkAt(base)) {
         for (int dy = 2; dy >= -3; dy--) {
            BlockPos pos = base.offset(0, dy, 0);
            BlockState state = level.getBlockState(pos);
            if (!state.isAir()) {
               BlockState tilled = this.tilledState(state, pos);
               if (tilled == null) {
                  return;
               }

               level.setBlock(pos, tilled, 3);
               level.gameEvent(GameEvent.BLOCK_CHANGE, pos, Context.of(this, tilled));
               level.playSound(null, pos, SoundEvents.HOE_TILL, SoundSource.BLOCKS, 0.5F, 1.0F);
               return;
            }
         }
      }
   }

   private BlockState tilledState(BlockState state, BlockPos pos) {
      UseOnContext context = new CultivatorEntity.TillContext(
         this.level(), new ItemStack(Items.DIAMOND_HOE), new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false)
      );
      return state.getToolModifiedState(context, ItemAbilities.HOE_TILL, false);
   }

   private static class TillContext extends UseOnContext {
      TillContext(Level level, ItemStack tool, BlockHitResult hit) {
         super(level, (Player)null, InteractionHand.MAIN_HAND, tool, hit);
      }
   }
}

package dev.lopyluna.dndesires.content.items.handheld_drill;

import com.simibubi.create.content.equipment.armor.BacktankUtil;
import com.simibubi.create.foundation.item.CustomArmPoseItem;
import com.simibubi.create.foundation.item.render.SimpleCustomRenderer;
import com.simibubi.create.foundation.utility.AbstractBlockBreakQueue;
import com.simibubi.create.foundation.utility.BlockHelper;
import com.simibubi.create.infrastructure.config.AllConfigs;
import dev.lopyluna.dndesires.content.items.IOnBlockBreak;
import dev.lopyluna.dndesires.register.DesiresItems;
import dev.lopyluna.dndesires.register.DesiresTags;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import javax.annotation.Nonnull;
import javax.annotation.ParametersAreNonnullByDefault;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.client.model.HumanoidModel.ArmPose;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.EventHooks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@ParametersAreNonnullByDefault
public class HandheldDrillItem extends DiggerItem implements CustomArmPoseItem, IOnBlockBreak {
   private static boolean mining = false;

   public HandheldDrillItem(Tier tier, Properties properties) {
      super(tier, DesiresTags.BlockTags.MINEABLE_WITH_DRILL.tag, properties);
   }

   @Override
   public void onBlockBreak(ItemStack pStack, LevelAccessor pAccessor, BlockPos pPos, BlockState pState, Player pBreaker) {
      if (DesiresItems.HANDHELD_DRILL.isIn(pStack) && pAccessor instanceof Level pLevel) {
         if (!mining && this.isValidMine(pState)) {
            boolean flag = !(pBreaker instanceof FakePlayer);
            boolean playerHeldKey;
            if (flag) {
               playerHeldKey = !pBreaker.getPersistentData().getBoolean("HandheldDrillKey");
            } else {
               playerHeldKey = false;
            }

            if (!playerHeldKey) {
               boolean veins = pState.is(DesiresTags.BlockTags.EXCAVATION_DRILL_VEIN_VALID.tag);
               Vec3 vec = pBreaker.getLookAngle();
               mining = true;
               if (veins) {
                  HandheldDrillItem.VeinMining.findVein(
                        pLevel,
                        pPos,
                        DesiresTags.BlockTags.EXCAVATION_DRILL_VEIN_VALID.tag,
                        pState.is(DesiresTags.BlockTags.EXCAVATION_DRILL_VEIN_LARGE.tag) ? 32 : 12
                     )
                     .destroyBlocks(pLevel, pBreaker, (dropPos, item) -> dropItemFromExcavatedVein(pLevel, pPos, vec, dropPos, item));
               } else if (pBreaker instanceof ServerPlayer pSPlayer) {
                  HandheldDrillItem.BoreMining.findBore(1, pPos, pSPlayer)
                     .destroyBlocks(pLevel, pBreaker, (dropPos, item) -> dropItemFromExcavatedVein(pLevel, pPos, vec, dropPos, item));
               }

               mining = false;
            }
         }
      }
   }

   public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
      if (!BacktankUtil.canAbsorbDamage(attacker, maxUses() * 2)) {
         stack.hurtAndBreak(2, attacker, EquipmentSlot.MAINHAND);
      }
   }

   public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miningEntity) {
      Tool tool = (Tool)stack.get(DataComponents.TOOL);
      if (tool != null) {
         if (!BacktankUtil.canAbsorbDamage(miningEntity, maxUses() * 2)
            && !level.isClientSide
            && state.getDestroySpeed(level, pos) != 0.0F
            && tool.damagePerBlock() > 0) {
            stack.hurtAndBreak(tool.damagePerBlock(), miningEntity, EquipmentSlot.MAINHAND);
         }

         return true;
      } else {
         return false;
      }
   }

   public boolean canAttackBlock(BlockState state, Level level, BlockPos pos, Player player) {
      return state.is(DesiresTags.BlockTags.MINEABLE_WITH_DRILL.tag) || !state.requiresCorrectToolForDrops() || state.canBeReplaced();
   }

   public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
      return slotChanged || newStack.getItem() != oldStack.getItem();
   }

   public boolean isBarVisible(ItemStack stack) {
      return BacktankUtil.isBarVisible(stack, maxUses());
   }

   public int getBarWidth(ItemStack stack) {
      return BacktankUtil.getBarWidth(stack, maxUses());
   }

   public int getBarColor(ItemStack stack) {
      return BacktankUtil.getBarColor(stack, maxUses());
   }

   private static int maxUses() {
      return (Integer)AllConfigs.server().equipment.maxPotatoCannonShots.get();
   }

   public boolean onEntitySwing(ItemStack stack, LivingEntity entity, InteractionHand hand) {
      return true;
   }

   @NotNull
   public UseAnim getUseAnimation(ItemStack stack) {
      return UseAnim.NONE;
   }

   public @Nullable ArmPose getArmPose(ItemStack stack, AbstractClientPlayer player, InteractionHand hand) {
      return !player.swinging ? ArmPose.CROSSBOW_HOLD : null;
   }

   @OnlyIn(Dist.CLIENT)
   public void initializeClient(Consumer<IClientItemExtensions> consumer) {
      consumer.accept(SimpleCustomRenderer.create(this, new HandheldDrillRenderer()));
   }

   public boolean isValidMine(BlockState pState) {
      return pState.is(DesiresTags.BlockTags.EXCAVATION_DRILL_VEIN_VALID.tag) || pState.is(BlockTags.MINEABLE_WITH_PICKAXE);
   }

   public static void dropItemFromExcavatedVein(Level world, BlockPos breakingPos, Vec3 fallDirection, BlockPos pos, ItemStack stack) {
      float distance = (float)Math.sqrt(pos.distSqr(breakingPos));
      Vec3 dropPos = VecHelper.getCenterOf(pos);
      ItemEntity entity = new ItemEntity(world, dropPos.x, dropPos.y, dropPos.z, stack);
      entity.setDeltaMovement(fallDirection.scale(distance / 16.0F));
      world.addFreshEntity(entity);
   }

   public static class BoreMining {
      public static HandheldDrillItem.VeinMining.Vein findBore(int range, BlockPos initalBlockPos, ServerPlayer player) {
         List<BlockPos> positions = new ArrayList<>();
         Level level = player.level();
         BlockHitResult traceResult = level.clip(
            new ClipContext(
               player.getEyePosition(1.0F),
               player.getEyePosition(1.0F).add(player.getViewVector(1.0F).scale(6.0)),
               net.minecraft.world.level.ClipContext.Block.COLLIDER,
               Fluid.NONE,
               player
            )
         );
         if (traceResult.getType() == Type.MISS) {
            return HandheldDrillItem.VeinMining.NO_VEIN;
         }

         Axis axis = traceResult.getDirection().getAxis();

         for (int x = -range; x <= range; x++) {
            for (int y = -range; y <= range; y++) {
               BlockPos pos = expandPos(x, y, axis, initalBlockPos);
               if (level.getWorldBorder().isWithinBounds(pos)) {
                  positions.add(pos);
               }
            }
         }

         return new HandheldDrillItem.VeinMining.Vein(positions.stream().filter(posx -> {
            if (posx != initalBlockPos && level.isLoaded(posx)) {
               BlockState state = level.getBlockState(posx);
               return !state.isAir() && state.getDestroySpeed(level, posx) != -1.0F;
            } else {
               return false;
            }
         }).toList());
      }

      public static BlockPos expandPos(int x, int y, Axis axis, BlockPos initalBlockPos) {
         return switch (axis) {
            case X -> new BlockPos(initalBlockPos.getX(), initalBlockPos.getY() + y, initalBlockPos.getZ() + x);
            case Y -> new BlockPos(initalBlockPos.getX() + x, initalBlockPos.getY(), initalBlockPos.getZ() + y);
            case Z -> new BlockPos(initalBlockPos.getX() + x, initalBlockPos.getY() + y, initalBlockPos.getZ());
            default -> throw new MatchException(null, null);
         };
      }
   }

   public static class VeinMining {
      public static final HandheldDrillItem.VeinMining.Vein NO_VEIN = new HandheldDrillItem.VeinMining.Vein(Collections.emptyList());

      @Nonnull
      public static HandheldDrillItem.VeinMining.Vein findVein(@Nullable BlockGetter reader, BlockPos startPos, TagKey<Block> filterTag, int maxBlocks) {
         if (reader == null) {
            return NO_VEIN;
         }

         List<BlockPos> matchingBlocks = new ArrayList<>();
         Set<BlockPos> visited = new HashSet<>();
         Queue<BlockPos> frontier = new LinkedList<>();
         frontier.add(startPos);
         visited.add(startPos);

         while (!frontier.isEmpty() && matchingBlocks.size() < maxBlocks) {
            BlockPos currentPos = frontier.poll();
            if (currentPos != null) {
               BlockState currentState = reader.getBlockState(currentPos);
               if (currentState.is(filterTag) && ((Level)reader).getWorldBorder().isWithinBounds(currentPos)) {
                  matchingBlocks.add(currentPos);

                  for (int dx = -1; dx <= 1; dx++) {
                     for (int dy = -1; dy <= 1; dy++) {
                        for (int dz = -1; dz <= 1; dz++) {
                           if (dx != 0 || dy != 0 || dz != 0) {
                              BlockPos adjacentPos = currentPos.offset(dx, dy, dz);
                              if (!visited.contains(adjacentPos)) {
                                 BlockState adjacentState = reader.getBlockState(adjacentPos);
                                 if (adjacentState.is(filterTag)) {
                                    visited.add(adjacentPos);
                                    frontier.add(adjacentPos);
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }

         return new HandheldDrillItem.VeinMining.Vein(matchingBlocks);
      }

      public static class Vein extends AbstractBlockBreakQueue {
         private final List<BlockPos> ores;

         public Vein(List<BlockPos> ores) {
            this.ores = ores;
         }

         public void destroyBlocks(Level world, ItemStack tool, @Nullable Player player, BiConsumer<BlockPos, ItemStack> dropConsumer) {
            if (player != null) {
               this.ores.forEach(this.makeCallbackFor(world, 0.5F, tool, player, dropConsumer));
               player.causeFoodExhaustion(this.ores.size() * 0.5F);
            }
         }

         protected Consumer<BlockPos> makeCallbackFor(
            Level level, float effectChance, ItemStack toDamage, @Nullable Player player, BiConsumer<BlockPos, ItemStack> drop
         ) {
            return pos -> {
               ItemStack usedTool = toDamage.copy();
               BlockHelper.destroyBlockAs(level, pos, player, toDamage, effectChance, stack -> drop.accept(pos, stack));
               if (player != null && toDamage.isEmpty() && !usedTool.isEmpty()) {
                  EventHooks.onPlayerDestroyItem(player, usedTool, InteractionHand.MAIN_HAND);
               }
            };
         }
      }
   }
}

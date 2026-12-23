package com.railwayteam.railways.content.palettes.painting;

import com.railwayteam.railways.content.palettes.PalettesColor;
import com.railwayteam.railways.registry.CRItems;
import com.railwayteam.railways.registry.CRTags;
import com.railwayteam.railways.util.ItemUtils;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

@ParametersAreNonnullByDefault
public class PaintPitcherItem extends Item {
   public static final int MAX_LEVELS = 32;
   public static final long FLUID_PER_LEVEL = 125L;
   public static final int LEVELS_PER_CANNON_SHOT = 8;
   @Nullable
   protected final PalettesColor color;

   public PaintPitcherItem(Properties properties, @Nullable PalettesColor color) {
      super(properties);
      this.color = color;
   }

   public static PaintPitcherItem create(Properties properties, @Nullable PalettesColor color) {
      return new PaintPitcherItem(properties, color);
   }

   public boolean isBarVisible(ItemStack stack) {
      return true;
   }

   public int getBarColor(ItemStack stack) {
      return this.color == null ? 16776651 : this.color.getDiffuseColor();
   }

   public int getBarWidth(ItemStack stack) {
      return Math.round(this.getLevels(stack) * 13.0F / 32.0F);
   }

   @Nullable
   public PalettesColor getColor() {
      return this.color;
   }

   public static void usePaint(Player player, InteractionHand hand) {
      if (!player.level().isClientSide) {
         if (!player.getAbilities().instabuild) {
            ItemStack stack = player.getItemInHand(hand);
            if (stack.getItem() instanceof PaintPitcherItem item) {
               if (!ItemUtils.isUnbreakable(stack)) {
                  int levels = item.getLevels(stack) - 1;
                  if (levels <= 0) {
                     player.setItemInHand(hand, item.copyAsFilledStack(stack, 0));
                  } else {
                     item.setFillInPlace(stack, levels);
                  }
               }
            }
         }
      }
   }

   private static void setLevels(ItemStack stack, int levels) {
      if (stack.getItem() instanceof PaintPitcherItem) {
         if (levels <= 0) {
            throw new IllegalArgumentException("Levels must be between 1 and 32");
         }

         CustomData data = (CustomData)stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
         CompoundTag tag = data.copyTag();
         tag.putInt("FillLevel", levels);
         stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
      }
   }

   public int getLevels(ItemStack stack) {
      if (!(stack.getItem() instanceof PaintPitcherItem)) {
         return 0;
      }

      CustomData data = (CustomData)stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
      CompoundTag tag = data.getUnsafe();
      return tag != null && tag.contains("FillLevel", 3) ? tag.getInt("FillLevel") : 32;
   }

   public long getFluidAmount(ItemStack stack) {
      return this.getLevels(stack) * 125L;
   }

   public ItemStack copyAsFilledStack(ItemStack base, int levels) {
      levels = Math.max(levels, 0);
      if (levels == 0) {
         ItemStack stack = new ItemStack((ItemLike)CRItems.EMPTY_PAINT_PITCHER.get());
         ItemUtils.copyStackData(base, stack);
         stack.remove(DataComponents.CUSTOM_DATA);
         return stack;
      } else {
         ItemStack stack = new ItemStack(this);
         ItemUtils.copyStackData(base, stack);
         setLevels(stack, levels);
         return stack;
      }
   }

   public void setFillInPlace(ItemStack stack, int levels) {
      if (levels > 0) {
         setLevels(stack, levels);
      } else {
         stack.remove(DataComponents.CUSTOM_DATA);
      }
   }

   public int getUseDuration(ItemStack stack, LivingEntity entity) {
      return 42;
   }

   public UseAnim getUseAnimation(ItemStack stack) {
      return UseAnim.DRINK;
   }

   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
      if (CRTags.AllItemTags.PAINT_DRINK_BLOCKERS.matches(player.getItemInHand(ItemUtils.oppositeHand(usedHand)))) {
         return InteractionResultHolder.pass(player.getItemInHand(usedHand));
      }

      player.startUsingItem(usedHand);
      return InteractionResultHolder.consume(player.getItemInHand(usedHand));
   }

   public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity) {
      if (livingEntity instanceof ServerPlayer serverPlayer) {
         CriteriaTriggers.CONSUME_ITEM.trigger(serverPlayer, stack);
      }

      if (!level.isClientSide && this.color != null) {
         int levels = this.getLevels(stack);
         livingEntity.addEffect(new MobEffectInstance(MobEffects.POISON, levels * 20, 0, false, true, true));
      }

      return livingEntity instanceof Player player && player.getAbilities().instabuild ? stack : this.copyAsFilledStack(stack, 0);
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
      int levels = this.getLevels(stack);
      tooltip.add(Component.translatable("item.railways.paint_pitcher.paint_level", new Object[]{levels, 32}));
   }

   public void projectilePaint(ItemStack stack, Level level, BlockHitResult hit) {
      PalettesColor color = this.color == null ? PalettesColor.NETHERITE : this.color;
      if (stack.getItem() == this) {
         if (!level.isClientSide()) {
            int levels = this.getLevels(stack);
            if (levels > 0) {
               BlockPos hitPos = hit.getBlockPos();
               BlockState hitState = level.getBlockState(hitPos);
               RepaintingTarget hitTarget = RepaintingTarget.get(level, hitPos, hitState);
               PalettesColor hitColor = hitTarget == null ? null : hitTarget.getColor();
               if (hitColor == color) {
                  hitColor = null;
               }

               if (hitColor != null && hitTarget.repaint(color)) {
                  if (--levels <= 0) {
                     return;
                  }
               }

               BlockPos splashSource = hitPos.relative(hit.getDirection());
               Vec3 splashSourceVec = splashSource.getCenter();
               List<RepaintingTarget> paintTargets = new ArrayList<>();
               int r = 16;
               int rActual = 5;

               for (int x0 = -16; x0 <= 16; x0++) {
                  for (int y0 = -16; y0 <= 16; y0++) {
                     for (int z0 = -16; z0 <= 16; z0++) {
                        if (x0 == -16 || x0 == 16 || y0 == -16 || y0 == 16 || z0 == -16 || z0 == 16) {
                           float dist = Mth.sqrt(x0 * x0 + y0 * y0 + z0 * z0);
                           float dx = 5 * x0 / dist;
                           float dy = 5 * y0 / dist;
                           float dz = 5 * z0 / dist;
                           BlockPos paintTargetPos = (BlockPos)BlockGetter.traverseBlocks(
                              splashSourceVec,
                              splashSourceVec.add(dx, dy, dz),
                              level,
                              (lvl, pos) -> !lvl.getBlockState(pos).canBeReplaced() ? pos : null,
                              $ -> null
                           );
                           if (paintTargetPos != null) {
                              BlockState state = level.getBlockState(paintTargetPos);
                              RepaintingTarget paintTarget = RepaintingTarget.get(level, paintTargetPos, state);
                              if (paintTarget != null && paintTarget.getColor() != color && (hitColor == null || hitColor == paintTarget.getColor())) {
                                 paintTargets.add(paintTarget);
                              }
                           }
                        }
                     }
                  }
               }

               paintTargets.sort((a, b) -> {
                  double distA = a.getPos().distSqr(hitPos);
                  double distB = b.getPos().distSqr(hitPos);
                  int cmp = Double.compare(distA, distB);
                  return cmp != 0 ? cmp : Integer.compare(a.hashCode(), b.hashCode());
               });

               for (int i = 0; i < paintTargets.size() && levels > 0; i++) {
                  if (paintTargets.get(i).repaint(color)) {
                     levels--;
                  }
               }
            }
         }
      }
   }
}

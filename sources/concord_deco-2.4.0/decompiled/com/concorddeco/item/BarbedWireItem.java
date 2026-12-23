package com.concorddeco.item;

import com.concorddeco.block.WirePostBlock;
import com.concorddeco.platform.ItemData;
import com.concorddeco.platform.Nbt;
import com.concorddeco.wire.Wire;
import java.util.List;
import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class BarbedWireItem extends Item {
   public static final int LENGTH = 64;
   private static final String ANCHOR = "Anchor";
   private static final String PATTERN = "Pattern";

   public BarbedWireItem(Properties properties) {
      super(properties);
   }

   @Nullable
   public static BarbedWireItem.Anchor anchor(ItemStack stack) {
      CompoundTag tag = ItemData.read(stack);
      if (tag != null && tag.contains("Anchor")) {
         CompoundTag anchor = tag.getCompound("Anchor");
         return new BarbedWireItem.Anchor(Nbt.readPos(anchor, "Pos"), anchor.getFloat("Height"), anchor.getString("Dimension"));
      } else {
         return null;
      }
   }

   @Nullable
   public static BarbedWireItem.Anchor anchorIn(ItemStack stack, Level level) {
      BarbedWireItem.Anchor anchor = anchor(stack);
      return anchor != null && anchor.dimension().equals(level.dimension().location().toString()) ? anchor : null;
   }

   private static void setAnchor(ItemStack stack, Level level, BlockPos pos, float tie) {
      CompoundTag anchor = new CompoundTag();
      anchor.put("Pos", NbtUtils.writeBlockPos(pos));
      anchor.putFloat("Height", tie);
      anchor.putString("Dimension", level.dimension().location().toString());
      ItemData.edit(stack, stored -> stored.put("Anchor", anchor));
   }

   private static void clearAnchor(ItemStack stack) {
      if (ItemData.read(stack) != null) {
         ItemData.edit(stack, stored -> stored.remove("Anchor"));
      }
   }

   public static int pattern(ItemStack stack) {
      return ItemData.read(stack) == null ? 0 : Math.floorMod(ItemData.read(stack).getInt("Pattern"), 5);
   }

   public static Component patternName(int pattern) {
      return Component.translatable("pattern.concord_deco.barbed_wire." + pattern);
   }

   public static int remaining(ItemStack stack) {
      return stack.getMaxDamage() - stack.getDamageValue();
   }

   public InteractionResult useOn(UseOnContext context) {
      Level level = context.getLevel();
      BlockPos pos = context.getClickedPos();
      Player player = context.getPlayer();
      ItemStack stack = context.getItemInHand();
      BlockState state = level.getBlockState(pos);
      if (!(state.getBlock() instanceof WirePostBlock post && player != null)) {
         return InteractionResult.PASS;
      } else {
         if (level.isClientSide) {
            return InteractionResult.SUCCESS;
         }

         float tie = post.tieAt(state, context.getClickLocation().subtract(Vec3.atLowerCornerOf(pos)));
         BarbedWireItem.Anchor anchor = anchorIn(stack, level);
         if (anchor == null || Wire.post(level, anchor.pos()) == null) {
            setAnchor(stack, level, pos, tie);
            level.playSound(null, pos, SoundEvents.TRIPWIRE_ATTACH, SoundSource.BLOCKS, 1.0F, 0.8F);
            tell(player, "tied");
            return InteractionResult.CONSUME;
         }

         if (anchor.pos().equals(pos)) {
            setAnchor(stack, level, pos, tie);
            tell(player, "tied");
            return InteractionResult.CONSUME;
         }

         String problem = Wire.problem(level, anchor.pos(), anchor.tie(), pos, tie);
         if (problem != null) {
            tell(player, problem);
            return InteractionResult.FAIL;
         }

         int cost = Mth.ceil(anchor.point(level).distanceTo(Wire.anchor(level, pos, tie)));
         if (!player.getAbilities().instabuild && remaining(stack) < cost) {
            tell(player, "not_enough");
            return InteractionResult.FAIL;
         }

         Wire.connect(level, anchor.pos(), anchor.tie(), pos, tie, pattern(stack));
         setAnchor(stack, level, pos, tie);
         if (!player.getAbilities().instabuild) {
            stack.setDamageValue(Math.min(stack.getMaxDamage(), stack.getDamageValue() + cost));
         }

         return InteractionResult.CONSUME;
      }
   }

   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      if (player.isShiftKeyDown()) {
         if (!level.isClientSide) {
            int next = (pattern(stack) + 1) % 5;
            ItemData.edit(stack, stored -> stored.putInt("Pattern", next));
            player.displayClientMessage(Component.translatable("message.concord_deco.barbed_wire.pattern", new Object[]{patternName(next)}), true);
            level.playSound(null, player.blockPosition(), SoundEvents.CHAIN_STEP, SoundSource.PLAYERS, 1.0F, 1.4F);
         }

         return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
      } else if (anchor(stack) != null) {
         if (!level.isClientSide) {
            clearAnchor(stack);
            tell(player, "released");
         }

         return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
      } else {
         return InteractionResultHolder.pass(stack);
      }
   }

   private static void tell(Player player, String key) {
      player.displayClientMessage(
         Component.translatable("message.concord_deco.barbed_wire." + key, new Object[]{String.format(Locale.ROOT, "%.0f", 5.0)}), true
      );
   }

   public void appendHoverText(ItemStack stack, TooltipContext level, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.translatable("item.concord_deco.barbed_wire.tooltip").withStyle(ChatFormatting.GRAY));
      tooltip.add(
         Component.translatable("item.concord_deco.barbed_wire.pattern", new Object[]{patternName(pattern(stack))}).withStyle(ChatFormatting.DARK_AQUA)
      );
      tooltip.add(Component.translatable("item.concord_deco.barbed_wire.remaining", new Object[]{remaining(stack)}).withStyle(ChatFormatting.DARK_GRAY));
      if (anchor(stack) != null) {
         tooltip.add(Component.translatable("item.concord_deco.barbed_wire.tied").withStyle(ChatFormatting.YELLOW));
      }
   }

   public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
      return slotChanged || oldStack.getItem() != newStack.getItem();
   }

   public record Anchor(BlockPos pos, float tie, String dimension) {
      public Vec3 point(BlockGetter level) {
         return Wire.anchor(level, this.pos, this.tie);
      }
   }
}

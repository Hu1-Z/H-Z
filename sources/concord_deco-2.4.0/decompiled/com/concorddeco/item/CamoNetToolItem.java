package com.concorddeco.item;

import com.concorddeco.camonet.CamoNetData;
import com.concorddeco.camonet.DrapedNet;
import com.concorddeco.camonet.NetDraper;
import com.concorddeco.platform.ItemData;
import com.concorddeco.platform.Nbt;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class CamoNetToolItem extends Item {
   private static final String CORNER = "Corner";
   private static final String KIND = "Kind";
   private final boolean taut;

   public CamoNetToolItem(Properties properties, boolean taut) {
      super(properties);
      this.taut = taut;
   }

   @Nullable
   public static CamoNetToolItem.Corner corner(ItemStack stack) {
      CompoundTag tag = ItemData.read(stack);
      if (tag != null && tag.contains("Corner")) {
         CompoundTag corner = tag.getCompound("Corner");
         return new CamoNetToolItem.Corner(Nbt.readPos(corner, "Pos"), Direction.from3DDataValue(corner.getInt("Face")), corner.getString("Dimension"));
      } else {
         return null;
      }
   }

   @Nullable
   public static CamoNetToolItem.Corner cornerIn(ItemStack stack, Level level) {
      CamoNetToolItem.Corner corner = corner(stack);
      return corner != null && corner.dimension().equals(level.dimension().location().toString()) ? corner : null;
   }

   public static int kind(ItemStack stack) {
      return ItemData.read(stack) == null ? 0 : Math.floorMod(ItemData.read(stack).getInt("Kind"), DrapedNet.KINDS.length);
   }

   public static Component kindName(int kind) {
      return Component.translatable("item.concord_deco.camo_net_tool.kind." + DrapedNet.KINDS[kind]);
   }

   public InteractionResult useOn(UseOnContext context) {
      Level level = context.getLevel();
      Player player = context.getPlayer();
      ItemStack stack = context.getItemInHand();
      BlockPos pos = context.getClickedPos();
      if (!level.isClientSide && player != null) {
         ServerLevel server = (ServerLevel)level;
         if (player.isSecondaryUseActive()) {
            DrapedNet removed = CamoNetData.get(server).removeAt(pos, context.getClickLocation());
            player.displayClientMessage(
               Component.translatable(removed != null ? "message.concord_deco.camo_net_tool.removed" : "message.concord_deco.camo_net_tool.none"), true
            );
            if (removed != null) {
               level.playSound(null, pos, SoundEvents.WOOL_BREAK, SoundSource.BLOCKS, 1.0F, 0.8F);
            }

            return InteractionResult.SUCCESS;
         } else {
            CamoNetToolItem.Corner first = cornerIn(stack, level);
            if (first == null) {
               CompoundTag corner = new CompoundTag();
               corner.put("Pos", NbtUtils.writeBlockPos(pos));
               corner.putInt("Face", context.getClickedFace().get3DDataValue());
               corner.putDouble("HitX", context.getClickLocation().x);
               corner.putDouble("HitY", context.getClickLocation().y);
               corner.putDouble("HitZ", context.getClickLocation().z);
               corner.putString("Dimension", level.dimension().location().toString());
               ItemData.edit(stack, stored -> stored.put("Corner", corner));
               player.displayClientMessage(Component.translatable("message.concord_deco.camo_net_tool.corner"), true);
               return InteractionResult.SUCCESS;
            }

            Direction face = first.face();
            Axis u = DrapedNet.u(face);
            Axis v = DrapedNet.v(face);
            Axis n = face.getAxis();
            int u0 = Math.min(first.pos().get(u), pos.get(u));
            int v0 = Math.min(first.pos().get(v), pos.get(v));
            int width = Math.abs(first.pos().get(u) - pos.get(u)) + 1;
            int depth = Math.abs(first.pos().get(v) - pos.get(v)) + 1;
            if (width <= 32 && depth <= 32) {
               boolean positive = face.getAxisDirection() == AxisDirection.POSITIVE;
               int high = Math.max(first.pos().get(n), pos.get(n));
               int low = Math.min(first.pos().get(n), pos.get(n));
               CamoNetData data = CamoNetData.get(server);
               float[] heights;
               if (this.taut) {
                  CompoundTag corner = ItemData.read(stack).getCompound("Corner");
                  Vec3 a = new Vec3(corner.getDouble("HitX"), corner.getDouble("HitY"), corner.getDouble("HitZ"));
                  Vec3 b = context.getClickLocation();
                  heights = NetDraper.stretch(
                     face,
                     u0,
                     v0,
                     width,
                     depth,
                     a.get(u),
                     a.get(v),
                     a.get(n) + 0.05 * face.getAxisDirection().getStep(),
                     b.get(u),
                     b.get(v),
                     b.get(n) + 0.05 * face.getAxisDirection().getStep()
                  );
               } else {
                  heights = NetDraper.drape(level, face, u0, v0, width, depth, positive ? high + 1 : low - 1, positive ? low : high, data.nets());
               }

               data.add(new DrapedNet(level.random.nextLong(), kind(stack), face, u0, v0, width, depth, heights, level.random.nextLong()));
               ItemData.edit(stack, stored -> stored.remove("Corner"));
               level.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 1.0F, 0.8F);
               player.displayClientMessage(Component.translatable("message.concord_deco.camo_net_tool.laid", new Object[]{width, depth}), true);
               return InteractionResult.SUCCESS;
            } else {
               player.displayClientMessage(Component.translatable("message.concord_deco.camo_net_tool.too_big", new Object[]{32}), true);
               return InteractionResult.SUCCESS;
            }
         }
      } else {
         return InteractionResult.SUCCESS;
      }
   }

   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      if (!level.isClientSide) {
         if (player.isSecondaryUseActive()) {
            int kind = (kind(stack) + 1) % DrapedNet.KINDS.length;
            ItemData.edit(stack, stored -> stored.putInt("Kind", kind));
            player.displayClientMessage(Component.translatable("message.concord_deco.camo_net_tool.kind", new Object[]{kindName(kind)}), true);
         } else if (ItemData.read(stack) != null && ItemData.read(stack).contains("Corner")) {
            ItemData.edit(stack, stored -> stored.remove("Corner"));
            player.displayClientMessage(Component.translatable("message.concord_deco.camo_net_tool.cancelled"), true);
         }
      }

      return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
   }

   public void appendHoverText(ItemStack stack, TooltipContext level, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.translatable("item.concord_deco.camo_net_tool.current", new Object[]{kindName(kind(stack))}).withStyle(ChatFormatting.GRAY));
   }

   public record Corner(BlockPos pos, Direction face, String dimension) {
   }
}

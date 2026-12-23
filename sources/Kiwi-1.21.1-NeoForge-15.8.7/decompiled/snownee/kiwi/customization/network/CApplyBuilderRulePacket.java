package snownee.kiwi.customization.network;

import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.ByIdMap.OutOfBoundsStrategy;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import snownee.kiwi.Kiwi;
import snownee.kiwi.customization.builder.BuilderRule;
import snownee.kiwi.customization.builder.BuilderRules;
import snownee.kiwi.network.KiwiPacket;
import snownee.kiwi.network.PayloadContext;
import snownee.kiwi.network.PlayPacketHandler;
import snownee.kiwi.util.KHolder;

@KiwiPacket
public record CApplyBuilderRulePacket(InteractionHand hand, BlockPos clickPos, ResourceLocation key, List<BlockPos> positions) implements CustomPacketPayload {
   public static final Type<CApplyBuilderRulePacket> TYPE = new Type(Kiwi.id("apply_builder_rule"));

   public CApplyBuilderRulePacket(UseOnContext context, KHolder<BuilderRule> holder, List<BlockPos> positions) {
      this(context.getHand(), context.getClickedPos(), holder.key(), positions);
   }

   public Type<CApplyBuilderRulePacket> type() {
      return TYPE;
   }

   public static class Handler implements PlayPacketHandler<CApplyBuilderRulePacket> {
      public static final StreamCodec<ByteBuf, InteractionHand> HAND_STREAM_CODEC = ByteBufCodecs.idMapper(
         ByIdMap.continuous(Enum::ordinal, InteractionHand.values(), OutOfBoundsStrategy.WRAP), Enum::ordinal
      );
      public static final StreamCodec<RegistryFriendlyByteBuf, CApplyBuilderRulePacket> STREAM_CODEC = StreamCodec.composite(
         HAND_STREAM_CODEC,
         CApplyBuilderRulePacket::hand,
         BlockPos.STREAM_CODEC,
         CApplyBuilderRulePacket::clickPos,
         ResourceLocation.STREAM_CODEC,
         CApplyBuilderRulePacket::key,
         ByteBufCodecs.collection(ArrayList::new, BlockPos.STREAM_CODEC),
         CApplyBuilderRulePacket::positions,
         CApplyBuilderRulePacket::new
      );

      public void handle(CApplyBuilderRulePacket packet, PayloadContext context) {
         ServerPlayer player = context.serverPlayer();
         InteractionHand hand = packet.hand;
         BlockPos pos = packet.clickPos;
         ResourceLocation ruleId = packet.key;
         List<BlockPos> positions = packet.positions;
         if (!Stream.concat(Stream.of(pos), positions.stream()).anyMatch($ -> !player.level().isLoaded($))) {
            context.execute(() -> {
               BuilderRule rule = BuilderRules.get(ruleId);
               if (rule != null) {
                  if (player.pick(10.0, 1.0F, false) instanceof BlockHitResult blockHitResult && blockHitResult.getBlockPos().equals(pos)) {
                     BlockState blockState = player.level().getBlockState(pos);
                     Block block = blockState.getBlock();
                     if (!rule.relatedBlocks().noneMatch(block::equals)) {
                        UseOnContext useOnContext = new UseOnContext(player, hand, blockHitResult);
                        if (rule.matches(player, useOnContext.getItemInHand(), blockState)) {
                           rule.apply(useOnContext, positions);
                        }
                     }
                  }
               }
            });
         }
      }

      @Override
      public StreamCodec<RegistryFriendlyByteBuf, CApplyBuilderRulePacket> streamCodec() {
         return STREAM_CODEC;
      }
   }
}

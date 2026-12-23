package net.luckystudio.cozyhome.block.custom.water_holding_blocks.sink;

import java.util.List;
import net.luckystudio.cozyhome.block.custom.water_holding_blocks.AbstractWaterHoldingBlockEntity;
import net.luckystudio.cozyhome.block.util.ModBlockEntityTypes;
import net.luckystudio.cozyhome.block.util.ModLiquidCompat;
import net.luckystudio.cozyhome.block.util.ModProperties;
import net.luckystudio.cozyhome.block.util.enums.ContainsBlock;
import net.luckystudio.cozyhome.block.util.interfaces.WaterHoldingBlock;
import net.luckystudio.cozyhome.util.ModScreenTexts;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;

public abstract class AbstractSinkBlock extends BaseEntityBlock implements WaterHoldingBlock {
   public static final BooleanProperty TRIGGERED = BlockStateProperties.TRIGGERED;
   public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
   public static final EnumProperty<ContainsBlock> CONTAINS = ModProperties.CONTAINS;
   public static final IntegerProperty LEVEL = ModProperties.FILLED_LEVEL_0_3;

   public AbstractSinkBlock(Properties settings) {
      super(settings);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(TRIGGERED, false))
                  .setValue(FACING, Direction.NORTH))
               .setValue(CONTAINS, ContainsBlock.NONE))
            .setValue(LEVEL, 0)
      );
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder.add(new Property[]{TRIGGERED, FACING, CONTAINS, LEVEL}));
   }

   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit
   ) {
      Item item = stack.getItem();
      ContainsBlock contents = (ContainsBlock)state.getValue(CONTAINS);
      int level = (Integer)state.getValue(LEVEL);
      if (WaterHoldingBlock.trySoup(item, world, pos, player, hand, contents)) {
         return ItemInteractionResult.SUCCESS;
      }

      if (item == Items.BUCKET && level == 3 && contents != ContainsBlock.NONE) {
         ItemStack filledBucket = ModLiquidCompat.getFilledBucket(contents);
         if (filledBucket.isEmpty()) {
            return WaterHoldingBlock.toggleSwitch(state, world, pos, player);
         }

         SoundEvent soundEvent = ModLiquidCompat.getBucketFillSound(contents);
         player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, filledBucket));
         player.awardStat(Stats.USE_CAULDRON);
         player.awardStat(Stats.ITEM_USED.get(item));
         world.playSound(null, pos, soundEvent, SoundSource.BLOCKS, 1.0F, 1.0F);
         world.setBlock(pos, (BlockState)((BlockState)state.setValue(LEVEL, 0)).setValue(CONTAINS, ContainsBlock.NONE), 3);
         world.gameEvent(null, GameEvent.FLUID_PICKUP, pos);
         return ItemInteractionResult.SUCCESS;
      } else {
         ContainsBlock bucketContents = ModLiquidCompat.getLiquidFromBucket(item);
         if (bucketContents != ContainsBlock.NONE && level < 3) {
            ContainsBlock newContents = bucketContents;
            SoundEvent soundEvent = ModLiquidCompat.getBucketEmptySound(newContents);
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
            player.awardStat(Stats.FILL_CAULDRON);
            player.awardStat(Stats.ITEM_USED.get(item));
            world.setBlock(pos, (BlockState)((BlockState)state.setValue(LEVEL, 3)).setValue(CONTAINS, newContents), 3);
            world.playSound(null, pos, soundEvent, SoundSource.BLOCKS, 1.0F, 1.0F);
            world.gameEvent(null, GameEvent.FLUID_PLACE, pos);
            return ItemInteractionResult.SUCCESS;
         }

         if (item != Items.POTION || (contents != ContainsBlock.WATER || level >= 3) && contents != ContainsBlock.NONE) {
            if (item == Items.GLASS_BOTTLE && contents == ContainsBlock.WATER && level > 0) {
               int newLevel = level - 1;
               ContainsBlock newContents = newLevel == 0 ? ContainsBlock.NONE : contents;
               player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, PotionContents.createItemStack(Items.POTION, Potions.WATER)));
               player.awardStat(Stats.USE_CAULDRON);
               player.awardStat(Stats.ITEM_USED.get(item));
               world.setBlock(pos, (BlockState)((BlockState)state.setValue(LEVEL, level - 1)).setValue(CONTAINS, newContents), 3);
               world.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
               world.gameEvent(null, GameEvent.FLUID_PICKUP, pos);
               return ItemInteractionResult.SUCCESS;
            } else {
               return WaterHoldingBlock.toggleSwitch(state, world, pos, player);
            }
         } else {
            PotionContents potionContentsComponent = (PotionContents)stack.get(DataComponents.POTION_CONTENTS);
            if (potionContentsComponent != null && potionContentsComponent.is(Potions.WATER)) {
               player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.GLASS_BOTTLE)));
               player.awardStat(Stats.USE_CAULDRON);
               player.awardStat(Stats.ITEM_USED.get(item));
               world.setBlock(pos, (BlockState)((BlockState)state.setValue(LEVEL, level + 1)).setValue(CONTAINS, ContainsBlock.WATER), 3);
               world.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
               world.gameEvent(null, GameEvent.FLUID_PLACE, pos);
               return ItemInteractionResult.SUCCESS;
            } else {
               return WaterHoldingBlock.toggleSwitch(state, world, pos, player);
            }
         }
      }
   }

   @Nullable
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level world, BlockState state, BlockEntityType<T> type) {
      return createTickerHelper(type, ModBlockEntityTypes.SINK_BLOCK_ENTITY, AbstractWaterHoldingBlockEntity::tick);
   }

   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      return (BlockState)((BlockState)((BlockState)this.defaultBlockState().setValue(CONTAINS, ContainsBlock.NONE))
            .setValue(FACING, ctx.getHorizontalDirection()))
         .setValue(TRIGGERED, false);
   }

   protected BlockState rotate(BlockState state, Rotation rotation) {
      return (BlockState)state.setValue(FACING, rotation.rotate((Direction)state.getValue(FACING)));
   }

   protected BlockState mirror(BlockState state, Mirror mirror) {
      return state.rotate(mirror.getRotation((Direction)state.getValue(FACING)));
   }

   @Override
   public float getLiquidLevelHeight(BlockState state) {
      int level = (Integer)state.getValue(LEVEL);

      return switch (level) {
         case 1 -> 0.438F;
         case 2 -> 0.688F;
         case 3 -> 0.938F;
         default -> 0.125F;
      };
   }

   @Override
   public boolean isFull(BlockState state) {
      return (Integer)state.getValue(LEVEL) == 3;
   }

   @Override
   public void addLiquid(BlockState state, Level world, BlockPos pos, BlockState pullState, BlockPos pullPos) {
      int level = (Integer)state.getValue(LEVEL);
      int newLevel = Math.min(3, level + 1);
      ContainsBlock contains = ModLiquidCompat.getLiquidFromSource(pullState);
      if (contains != ContainsBlock.NONE && ModLiquidCompat.isValidLiquidSource(pullState, world)) {
         if (pullState.getBlock() == Blocks.WATER_CAULDRON) {
            LayeredCauldronBlock.lowerFillLevel(pullState, world, pullPos);
         } else if (pullState.getBlock() == Blocks.LAVA_CAULDRON) {
            world.setBlock(pullPos, Blocks.CAULDRON.defaultBlockState(), 3);
         } else if (ModLiquidCompat.shouldConsumeSourceBlock(contains)) {
            world.setBlock(pullPos, Blocks.AIR.defaultBlockState(), 3);
         }

         int targetLevel = ModLiquidCompat.fillsSinkImmediately(contains) ? 3 : newLevel;
         world.setBlock(pos, (BlockState)((BlockState)state.setValue(LEVEL, targetLevel)).setValue(CONTAINS, contains), 3);
      }
   }

   @Override
   public void removeLiquid(BlockState state, Level world, BlockPos pos) {
      int level = (Integer)state.getValue(LEVEL);
      int newLevel = Math.max(0, level - 1);
      ContainsBlock contains = newLevel == 0 ? ContainsBlock.NONE : (ContainsBlock)state.getValue(CONTAINS);
      world.setBlock(pos, (BlockState)((BlockState)state.setValue(LEVEL, newLevel)).setValue(CONTAINS, contains), 3);
   }

   @Override
   public List<Direction> getDirectionsToPull(BlockState state) {
      Direction behind = (Direction)state.getValue(FACING);
      return List.of(behind);
   }

   @Override
   public List<BlockPos> getPositionsToPull(BlockState state, Level world, BlockPos pos) {
      Direction behind = (Direction)state.getValue(FACING);
      return List.of(pos.relative(behind), pos.relative(behind, 2), pos.below(), pos.below(2));
   }

   public void stepOn(Level world, BlockPos pos, BlockState state, Entity entity) {
      ContainsBlock fillState = (ContainsBlock)state.getValue(CONTAINS);
      if (fillState == ContainsBlock.LAVA && entity instanceof LivingEntity) {
         entity.hurt(world.damageSources().hotFloor(), 4.0F);
         entity.igniteForSeconds(3.0F);
      }

      super.stepOn(world, pos, state, entity);
   }

   public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource random) {
      super.animateTick(state, world, pos, random);
      if (world.getBlockEntity(pos) instanceof AbstractWaterHoldingBlockEntity blockEntity && world.isClientSide && blockEntity.soupTime > 0) {
         Minecraft client = Minecraft.getInstance();
         ParticleEngine particleManager = client.particleEngine;
         ResourceLocation id = ResourceLocation.fromNamespaceAndPath("supplementaries", "suds");
         ParticleType<?> type = (ParticleType<?>)BuiltInRegistries.PARTICLE_TYPE.get(id);
         if (type != null) {
            double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.3;
            double y = pos.getY() + this.getLiquidLevelHeight(state);
            double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.3;
            particleManager.createParticle((ParticleOptions)type, x, y, z, 0.0, 0.01, 0.0);
         }
      }
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag type) {
      super.appendHoverText(stack, context, tooltip, type);
      tooltip.add(CommonComponents.EMPTY);
      tooltip.add(Component.translatable("tooltip.cozyhome.interact_with_hand_while_sneaking").withStyle(ChatFormatting.GRAY));
      tooltip.add(ModScreenTexts.entry().append(Component.translatable("tooltip.cozyhome.toggle_switch")));
      if (ModList.get().isLoaded("supplementaries")) {
         tooltip.add(Component.translatable("tooltip.cozyhome.interact_with_soup").withStyle(ChatFormatting.GRAY));
         tooltip.add(ModScreenTexts.entry().append(Component.translatable("tooltip.cozyhome.add_bubbles")));
      }
   }
}

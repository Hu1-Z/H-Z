package com.ordana.immersive_weathering.events;

import com.mojang.datafixers.util.Pair;
import com.ordana.immersive_weathering.blocks.ModBlockProperties;
import com.ordana.immersive_weathering.blocks.charred.CharredBlock;
import com.ordana.immersive_weathering.blocks.cracked.Crackable;
import com.ordana.immersive_weathering.blocks.mossy.Mossable;
import com.ordana.immersive_weathering.blocks.rusty.Rustable;
import com.ordana.immersive_weathering.blocks.sandy.Sandy;
import com.ordana.immersive_weathering.blocks.snowy.Snowy;
import com.ordana.immersive_weathering.configs.CommonConfigs;
import com.ordana.immersive_weathering.data.block_growths.BlockGrowthHandler;
import com.ordana.immersive_weathering.data.block_growths.TickSource;
import com.ordana.immersive_weathering.reg.ModBlocks;
import com.ordana.immersive_weathering.reg.ModItems;
import com.ordana.immersive_weathering.reg.ModParticles;
import com.ordana.immersive_weathering.reg.ModTags;
import com.ordana.immersive_weathering.reg.ModWaxables;
import com.ordana.immersive_weathering.util.Weatherable;
import com.ordana.immersive_weathering.util.WeatheringHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import net.mehvahdjukaar.moonlight.api.client.util.ParticleUtil;
import net.mehvahdjukaar.moonlight.api.events.IFireConsumeBlockEvent;
import net.mehvahdjukaar.moonlight.api.events.ILightningStruckBlockEvent;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.ParticleUtils;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;

public class ModEvents {
   private static final List<ModEvents.InteractionEvent> EVENTS = new ArrayList<>();

   public static InteractionResult onBlockCLicked(ItemStack stack, Player player, Level level, InteractionHand hand, BlockHitResult hitResult) {
      if (stack.isEmpty()) {
         return InteractionResult.PASS;
      }

      Item i = stack.getItem();
      BlockPos pos = hitResult.getBlockPos();
      BlockState state = level.getBlockState(pos);

      for (ModEvents.InteractionEvent event : EVENTS) {
         InteractionResult result = event.run(i, stack, pos, state, player, level, hand, hitResult);
         if (result != InteractionResult.PASS) {
            return result;
         }
      }

      return InteractionResult.PASS;
   }

   private static InteractionResult rustSponging(
      Item item, ItemStack stack, BlockPos pos, BlockState state, Player player, Level level, InteractionHand hand, BlockHitResult hitResult
   ) {
      if (item == Items.WET_SPONGE && CommonConfigs.SPONGE_RUSTING.get() && state.getBlock() instanceof Rustable rustable) {
         Optional<BlockState> rusted = rustable.getNext(state);
         if (rusted.isPresent()) {
            level.playSound(player, pos, SoundEvents.AMBIENT_UNDERWATER_ENTER, SoundSource.BLOCKS, 1.0F, 1.0F);
            ParticleUtils.spawnParticlesOnBlockFaces(level, pos, (ParticleOptions)ModParticles.SCRAPE_RUST.get(), UniformInt.of(3, 5));
            ParticleUtils.spawnParticlesOnBlockFaces(level, pos, ParticleTypes.SPLASH, UniformInt.of(3, 5));
            if (player instanceof ServerPlayer serverPlayer) {
               if (CommonConfigs.SPONGE_RUST_DRYING.get()) {
                  ItemStack itemStack2 = ItemUtils.createFilledResult(stack, player, Items.SPONGE.getDefaultInstance());
                  player.setItemInHand(hand, itemStack2);
               }

               CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(serverPlayer, pos, stack);
               level.setBlockAndUpdate(pos, rusted.get());
            }

            return InteractionResult.sidedSuccess(level.isClientSide);
         }
      }

      return InteractionResult.PASS;
   }

   private static InteractionResult rustScraping(
      Item item, ItemStack stack, BlockPos pos, BlockState state, Player player, Level level, InteractionHand hand, BlockHitResult hitResult
   ) {
      if (CommonConfigs.AXE_SCRAPING.get()) {
         if (item instanceof AxeItem && state.getBlock() instanceof Rustable rustable && !state.is(ModTags.WAXED_BLOCKS)) {
            Rustable.RustLevel rustLevel = (Rustable.RustLevel)rustable.getAge();
            if (!rustLevel.canScrape()) {
               level.playSound(player, pos, SoundEvents.AXE_SCRAPE, SoundSource.BLOCKS, 1.0F, 1.0F);
               level.playSound(player, pos, SoundEvents.SHIELD_BREAK, SoundSource.BLOCKS, 1.0F, 1.0F);
               ParticleUtils.spawnParticlesOnBlockFaces(level, pos, (ParticleOptions)ModParticles.SCRAPE_RUST.get(), UniformInt.of(3, 5));
               if (level.isClientSide()) {
                  ParticleUtil.spawnParticlesOnBlockFaces(level, pos, ParticleTypes.SMOKE, UniformInt.of(3, 5), -0.05F, 0.05F, false);
               }

               if (player instanceof ServerPlayer serverPlayer) {
                  stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
                  player.awardStat(Stats.ITEM_USED.get(item));
                  CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(serverPlayer, pos, stack);
               }

               return InteractionResult.sidedSuccess(level.isClientSide);
            }

            if (rustLevel != Rustable.RustLevel.UNAFFECTED) {
               ParticleUtils.spawnParticlesOnBlockFaces(level, pos, (ParticleOptions)ModParticles.SCRAPE_RUST.get(), UniformInt.of(3, 5));
               level.playSound(player, pos, SoundEvents.AXE_SCRAPE, SoundSource.BLOCKS, 1.0F, 1.0F);
               if (player instanceof ServerPlayer serverPlayer) {
                  stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
                  player.awardStat(Stats.ITEM_USED.get(item));
                  level.setBlockAndUpdate(pos, rustable.getPrevious(state).get());
                  CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(serverPlayer, pos, stack);
               }

               return InteractionResult.sidedSuccess(level.isClientSide);
            }
         } else if (item == ModItems.STEEL_WOOL.get()) {
            if (state.getBlock() instanceof Rustable rustable && !state.is(ModTags.WAXED_BLOCKS)) {
               Rustable.RustLevel rustLevel = (Rustable.RustLevel)rustable.getAge();
               if (rustLevel != Rustable.RustLevel.UNAFFECTED) {
                  level.playSound(player, pos, SoundEvents.AXE_SCRAPE, SoundSource.BLOCKS, 1.0F, 1.0F);
                  ParticleUtils.spawnParticlesOnBlockFaces(level, pos, (ParticleOptions)ModParticles.SCRAPE_RUST.get(), UniformInt.of(3, 5));
                  if (player instanceof ServerPlayer serverPlayer) {
                     stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
                     CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(serverPlayer, pos, stack);
                     player.awardStat(Stats.ITEM_USED.get(item));
                     level.setBlockAndUpdate(pos, rustable.getPrevious(state).get());
                  }

                  return InteractionResult.sidedSuccess(level.isClientSide);
               }
            }

            if (state.is(ModTags.WAXED_BLOCKS)) {
               level.playSound(player, pos, SoundEvents.AXE_WAX_OFF, SoundSource.BLOCKS, 1.0F, 1.0F);
               ParticleUtils.spawnParticlesOnBlockFaces(level, pos, ParticleTypes.WAX_OFF, UniformInt.of(3, 5));
               if (player instanceof ServerPlayer serverPlayer) {
                  stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
                  CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(serverPlayer, pos, stack);
                  player.awardStat(Stats.ITEM_USED.get(item));
                  level.setBlockAndUpdate(pos, Objects.requireNonNull(ModWaxables.getUnWaxed(state).orElse(null)));
               }

               return InteractionResult.sidedSuccess(level.isClientSide);
            }

            if (state.is(ModTags.COPPER)) {
               level.playSound(player, pos, SoundEvents.AXE_SCRAPE, SoundSource.BLOCKS, 1.0F, 1.0F);
               ParticleUtils.spawnParticlesOnBlockFaces(level, pos, ParticleTypes.SCRAPE, UniformInt.of(3, 5));
               if (player instanceof ServerPlayer serverPlayer) {
                  stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
                  CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(serverPlayer, pos, stack);
                  player.awardStat(Stats.ITEM_USED.get(item));
                  WeatheringCopper.getPrevious(state).ifPresent(o -> level.setBlockAndUpdate(pos, o));
               }

               return InteractionResult.sidedSuccess(level.isClientSide);
            }
         }
      }

      return InteractionResult.PASS;
   }

   private static InteractionResult shearShearing(
      Item item, ItemStack stack, BlockPos pos, BlockState state, Player player, Level level, InteractionHand hand, BlockHitResult hitResult
   ) {
      if (item instanceof ShearsItem) {
         BlockState newState = null;
         if (CommonConfigs.AZALEA_SHEARING.get()) {
            newState = WeatheringHelper.getAzaleaSheared(state).orElse(null);
            if (newState != null) {
               if (level.isClientSide) {
                  ParticleUtils.spawnParticlesOnBlockFaces(level, pos, (ParticleOptions)ModParticles.GRAVITY_AZALEA_FLOWER.get(), UniformInt.of(4, 6));
               } else {
                  CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger((ServerPlayer)player, pos, stack);
                  if (!player.isCreative() || CommonConfigs.CREATIVE_DROP.get()) {
                     Block.popResourceFromFace(level, pos, hitResult.getDirection(), new ItemStack((ItemLike)ModItems.AZALEA_FLOWERS.get()));
                  }
               }
            }
         }

         if (newState == null && CommonConfigs.MOSS_SHEARING.get()) {
            newState = Mossable.getUnaffectedMossBlock(state);
            if (newState != state) {
               if (level.isClientSide) {
                  ParticleUtils.spawnParticlesOnBlockFaces(level, pos, (ParticleOptions)ModParticles.MOSS.get(), UniformInt.of(3, 5));
               } else {
                  CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger((ServerPlayer)player, pos, stack);
                  if (!player.isCreative() || CommonConfigs.CREATIVE_DROP.get()) {
                     Block.popResourceFromFace(level, pos, hitResult.getDirection(), new ItemStack((ItemLike)ModItems.MOSS_CLUMP.get()));
                  }
               }
            } else {
               newState = null;
            }
         }

         if (newState != null) {
            level.playSound(player, pos, SoundEvents.GROWING_PLANT_CROP, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.setBlockAndUpdate(pos, newState);
            stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
            if (player instanceof ServerPlayer serverPlayer) {
               CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(serverPlayer, pos, stack);
               level.gameEvent(player, GameEvent.SHEAR, pos);
               player.awardStat(Stats.ITEM_USED.get(item));
            }

            return InteractionResult.sidedSuccess(level.isClientSide);
         }
      }

      return InteractionResult.PASS;
   }

   private static InteractionResult burnMoss(
      Item item, ItemStack stack, BlockPos pos, BlockState state, Player player, Level level, InteractionHand hand, BlockHitResult hitResult
   ) {
      if (item instanceof FlintAndSteelItem && CommonConfigs.MOSS_BURNING.get()) {
         BlockState newBlock = Mossable.getUnaffectedMossBlock(state);
         if (newBlock != state) {
            newBlock = Weatherable.setStable(newBlock);
            if (level.isClientSide) {
               ParticleUtil.spawnParticlesOnBlockFaces(level, pos, ParticleTypes.FLAME, UniformInt.of(3, 5), -0.05F, 0.05F, false);
               level.playSound(player, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
            } else {
               CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger((ServerPlayer)player, pos, stack);
               stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
               player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
               level.setBlockAndUpdate(pos, newBlock);
            }

            return InteractionResult.sidedSuccess(level.isClientSide);
         }
      }

      return InteractionResult.PASS;
   }

   private static InteractionResult pickaxeCracking(
      Item item, ItemStack stack, BlockPos pos, BlockState state, Player player, Level level, InteractionHand hand, BlockHitResult hitResult
   ) {
      if (item instanceof PickaxeItem && CommonConfigs.PICKAXE_CRACKING.get()) {
         if (!player.isSecondaryUseActive() && CommonConfigs.PICKAXE_CRACKING_SHIFT.get()) {
            return InteractionResult.PASS;
         }

         BlockState newBlock = Crackable.getCrackedBlock(state);
         if (newBlock != state) {
            if (level.isClientSide) {
               ParticleUtils.spawnParticlesOnBlockFaces(level, pos, new BlockParticleOption(ParticleTypes.BLOCK, state), UniformInt.of(3, 5));
               level.playSound(player, pos, newBlock.getSoundType().getHitSound(), SoundSource.BLOCKS, 1.0F, 1.0F);
            } else {
               CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger((ServerPlayer)player, pos, stack);
               if (state.getBlock() instanceof Crackable crackable) {
                  stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
                  player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
                  level.setBlockAndUpdate(pos, newBlock);
                  if ((!player.isCreative() || CommonConfigs.CREATIVE_DROP.get()) && CommonConfigs.CRACKING_DROPS_BRICK.get()) {
                     Block.popResourceFromFace(level, pos, hitResult.getDirection(), crackable.getRepairItem(state).getDefaultInstance());
                  }
               }
            }

            return InteractionResult.sidedSuccess(level.isClientSide);
         }
      }

      return InteractionResult.PASS;
   }

   private static InteractionResult brickRepair(
      Item item, ItemStack stack, BlockPos pos, BlockState state, Player player, Level level, InteractionHand hand, BlockHitResult hitResult
   ) {
      if (state.getBlock() instanceof Crackable crackable
         && state.is(ModTags.CRACKED)
         && (crackable.getRepairItem(state) == item || item.getDefaultInstance().is(ModItems.MORTAR.get()))) {
         BlockState newBlock = Crackable.getUncrackedCrackBlock(state);
         if (newBlock != null) {
            newBlock = Weatherable.setStable(newBlock);
            if (level.isClientSide) {
               level.playSound(player, pos, newBlock.getSoundType().getPlaceSound(), SoundSource.BLOCKS, 1.0F, 1.0F);
            } else {
               CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger((ServerPlayer)player, pos, stack);
               player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
               level.setBlockAndUpdate(pos, newBlock);
               if (!player.getAbilities().instabuild) {
                  stack.shrink(1);
               }
            }

            return InteractionResult.sidedSuccess(level.isClientSide);
         }
      }

      return InteractionResult.PASS;
   }

   private static InteractionResult axeStripping(
      Item item, ItemStack stack, BlockPos pos, BlockState state, Player player, Level level, InteractionHand hand, BlockHitResult hitResult
   ) {
      if (item instanceof AxeItem && CommonConfigs.AXE_STRIPPING.get()) {
         Item bark = WeatheringHelper.getBarkToStrip(state);
         if (bark != null) {
            if (level.isClientSide) {
               level.playSound(player, pos, SoundEvents.AXE_STRIP, SoundSource.BLOCKS, 1.0F, 1.0F);
               BlockParticleOption barkParticle = new BlockParticleOption(ParticleTypes.BLOCK, state);
               ParticleUtils.spawnParticlesOnBlockFaces(level, pos, barkParticle, UniformInt.of(3, 5));
            } else {
               CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger((ServerPlayer)player, pos, stack);
               stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
               player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
               if (!player.isCreative() || CommonConfigs.CREATIVE_DROP.get()) {
                  Block.popResourceFromFace(level, pos, hitResult.getDirection(), bark.getDefaultInstance());
               }
            }
         }
      }

      return InteractionResult.PASS;
   }

   private static InteractionResult barkRepairing(
      Item item, ItemStack stack, BlockPos pos, BlockState state, Player player, Level level, InteractionHand hand, BlockHitResult hitResult
   ) {
      if (stack.is(ModTags.BARK)) {
         Pair<Item, Block> fixedLog = WeatheringHelper.getBarkForStrippedLog(state).orElse(null);
         Pair<Item, Block> woodFromLog = WeatheringHelper.getWoodFromLog(state).orElse(null);
         if (fixedLog != null && stack.getItem() == fixedLog.getFirst()) {
            BlockState newBlock = ((Block)fixedLog.getSecond()).withPropertiesOf(state);
            if (level.isClientSide) {
               level.playSound(player, pos, newBlock.getSoundType().getPlaceSound(), SoundSource.BLOCKS, 1.0F, 1.0F);
            } else {
               if (!player.getAbilities().instabuild) {
                  stack.shrink(1);
               }

               CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger((ServerPlayer)player, pos, stack);
               player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
               level.setBlockAndUpdate(pos, newBlock);
            }

            return InteractionResult.sidedSuccess(level.isClientSide);
         }

         if (woodFromLog != null
            && stack.getItem() == woodFromLog.getFirst()
            && hitResult.getDirection().getAxis() == state.getValue(BlockStateProperties.AXIS)) {
            BlockState newBlock = ((Block)woodFromLog.getSecond()).withPropertiesOf(state);
            if (level.isClientSide) {
               level.playSound(player, pos, newBlock.getSoundType().getPlaceSound(), SoundSource.BLOCKS, 1.0F, 1.0F);
            } else {
               if (!player.getAbilities().instabuild) {
                  stack.shrink(1);
               }

               CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger((ServerPlayer)player, pos, stack);
               player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
               level.setBlockAndUpdate(pos, newBlock);
            }

            return InteractionResult.sidedSuccess(level.isClientSide);
         }
      }

      return InteractionResult.PASS;
   }

   private static InteractionResult blockSanding(
      Item item, ItemStack stack, BlockPos pos, BlockState state, Player player, Level level, InteractionHand hand, BlockHitResult hitResult
   ) {
      Optional<BlockState> sandy = Sandy.getSandy(state);
      if (stack.is(ModBlocks.SAND_LAYER_BLOCK.get().asItem())
         && (sandy.isPresent() || state.getBlock() instanceof Sandy && (Integer)state.getValue(ModBlockProperties.SANDINESS) == 0)) {
         level.playSound(player, pos, SoundEvents.SAND_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
         ParticleUtils.spawnParticlesOnBlockFaces(
            level, pos, new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SAND.defaultBlockState()), UniformInt.of(3, 5)
         );
         stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
         if (player instanceof ServerPlayer serverPlayer) {
            if (!player.getAbilities().instabuild) {
               stack.shrink(1);
            }

            CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(serverPlayer, pos, stack);
            if (sandy.isPresent()) {
               level.setBlockAndUpdate(pos, sandy.get());
            } else {
               level.setBlockAndUpdate(pos, (BlockState)state.setValue(ModBlockProperties.SANDINESS, 1));
            }

            player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
         }

         return InteractionResult.sidedSuccess(level.isClientSide);
      } else {
         return InteractionResult.PASS;
      }
   }

   private static InteractionResult blockSnowing(
      Item item, ItemStack stack, BlockPos pos, BlockState state, Player player, Level level, InteractionHand hand, BlockHitResult hitResult
   ) {
      Optional<BlockState> snowy = Snowy.getSnowy(state);
      if (stack.is(Items.SNOWBALL) && snowy.isPresent()) {
         level.playSound(player, pos, SoundEvents.SNOW_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
         ParticleUtils.spawnParticlesOnBlockFaces(
            level, pos, new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SNOW_BLOCK.defaultBlockState()), UniformInt.of(3, 5)
         );
         stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
         if (player instanceof ServerPlayer serverPlayer) {
            CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(serverPlayer, pos, stack);
            if (!player.getAbilities().instabuild) {
               stack.shrink(1);
            }

            level.setBlockAndUpdate(pos, snowy.get());
            player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
         }

         return InteractionResult.sidedSuccess(level.isClientSide);
      } else {
         return InteractionResult.PASS;
      }
   }

   private static InteractionResult hangingRootsWallPlacement(
      Item item, ItemStack stack, BlockPos pos, BlockState state, Player player, Level level, InteractionHand hand, BlockHitResult hitResult
   ) {
      if (item != Items.HANGING_ROOTS) {
         return InteractionResult.PASS;
      }

      BlockPlaceContext context = new BlockPlaceContext(player, hand, stack, hitResult);
      if (!context.canPlace()) {
         return InteractionResult.PASS;
      }

      Block wallBlock = ModBlocks.HANGING_ROOTS_WALL.get();
      BlockState wallState = wallBlock.getStateForPlacement(context);
      BlockPos placePos = context.getClickedPos();
      BlockState chosen = null;

      for (Direction direction : context.getNearestLookingDirections()) {
         if (direction != Direction.DOWN) {
            if (direction == Direction.UP) {
               return InteractionResult.PASS;
            }

            if (wallState != null && wallState.canSurvive(level, placePos)) {
               chosen = wallState;
               break;
            }
         }
      }

      if (chosen == null) {
         return InteractionResult.PASS;
      }

      if (!level.isUnobstructed(chosen, placePos, CollisionContext.empty())) {
         return InteractionResult.PASS;
      }

      if (!level.isClientSide) {
         level.setBlock(placePos, chosen, 11);
         SoundType soundType = chosen.getSoundType();
         level.playSound(null, placePos, soundType.getPlaceSound(), SoundSource.BLOCKS, (soundType.getVolume() + 1.0F) / 2.0F, soundType.getPitch() * 0.8F);
         level.gameEvent(player, GameEvent.BLOCK_PLACE, placePos);
         if (player instanceof ServerPlayer serverPlayer) {
            CriteriaTriggers.PLACED_BLOCK.trigger(serverPlayer, placePos, stack);
            player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
         }

         if (!player.getAbilities().instabuild) {
            stack.shrink(1);
         }
      }

      return InteractionResult.sidedSuccess(level.isClientSide);
   }

   public static void onLightningHit(ILightningStruckBlockEvent event) {
      BlockPos blockPos = event.getPos();
      LevelAccessor level = event.getLevel();
      BlockState blockState = level.getBlockState(blockPos);
      BlockGrowthHandler.tickBlock(TickSource.LIGHTNING, blockState, (ServerLevel)level, blockPos);
   }

   public static void onFireConsume(IFireConsumeBlockEvent event) {
      if (event.getLevel() instanceof ServerLevel serverLevel) {
         BlockState state = event.getState();
         double charChance = CommonConfigs.FIRE_CHARS_WOOD_CHANCE.get();
         BlockState charred = WeatheringHelper.getCharredState(state);
         if (charChance == 0.0 || charred == null) {
            return;
         }

         if (serverLevel.random.nextFloat() < charChance) {
            event.setFinalState((BlockState)charred.setValue(CharredBlock.SMOLDERING, serverLevel.random.nextBoolean()));
         }
      }
   }

   static {
      EVENTS.add(ModEvents::pickaxeCracking);
      EVENTS.add(ModEvents::brickRepair);
      EVENTS.add(ModEvents::burnMoss);
      EVENTS.add(ModEvents::shearShearing);
      EVENTS.add(ModEvents::axeStripping);
      EVENTS.add(ModEvents::barkRepairing);
      EVENTS.add(ModEvents::rustScraping);
      EVENTS.add(ModEvents::rustSponging);
      EVENTS.add(ModEvents::blockSanding);
      EVENTS.add(ModEvents::blockSnowing);
      EVENTS.add(ModEvents::hangingRootsWallPlacement);
   }

   @FunctionalInterface
   public interface InteractionEvent {
      InteractionResult run(Item var1, ItemStack var2, BlockPos var3, BlockState var4, Player var5, Level var6, InteractionHand var7, BlockHitResult var8);
   }
}

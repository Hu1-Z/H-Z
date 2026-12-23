package com.tryken.trydeas_meleez.event;

import com.tryken.trydeas_meleez.block.ModBlocks;
import com.tryken.trydeas_meleez.block.PriedIronDoorBlock;
import com.tryken.trydeas_meleez.config.ModConfig;
import com.tryken.trydeas_meleez.effect.BleedingEffect;
import com.tryken.trydeas_meleez.effect.ModEffects;
import com.tryken.trydeas_meleez.particle.BloodParticleType;
import com.tryken.trydeas_meleez.util.ModTags;
import com.tryken.trydeas_meleez.util.WeaponRarityHelper;
import com.tryken.trydeas_meleez.weapon.SawItem;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.event.LootTableLoadEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Post;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent.Remove;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock;

@EventBusSubscriber(modid = "trydeas_meleez", bus = Bus.GAME)
public class ModEvents {
   @SubscribeEvent
   public static void onRightClickBlock(RightClickBlock event) {
      ItemStack stack = event.getItemStack();
      if (stack.is(ModTags.PRY_TOOLS)) {
         Level level = event.getLevel();
         BlockPos pos = event.getPos();
         BlockState state = level.getBlockState(pos);
         Player player = event.getEntity();
         if (state.is(Blocks.IRON_DOOR) && state.getBlock() instanceof DoorBlock) {
            if (!level.isClientSide) {
               DoubleBlockHalf half = (DoubleBlockHalf)state.getValue(DoorBlock.HALF);
               BlockPos lowerPos = half == DoubleBlockHalf.LOWER ? pos : pos.below();
               BlockPos upperPos = lowerPos.above();
               BlockState lowerOld = level.getBlockState(lowerPos);
               BlockState upperOld = level.getBlockState(upperPos);
               if (lowerOld.is(Blocks.IRON_DOOR) && upperOld.is(Blocks.IRON_DOOR)) {
                  Block priedDoor = (Block)ModBlocks.PRIED_IRON_DOOR.get();
                  BlockState lowerNew = (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)priedDoor.defaultBlockState()
                                 .setValue(DoorBlock.FACING, (Direction)lowerOld.getValue(DoorBlock.FACING)))
                              .setValue(DoorBlock.HINGE, (DoorHingeSide)lowerOld.getValue(DoorBlock.HINGE)))
                           .setValue(DoorBlock.POWERED, false))
                        .setValue(DoorBlock.OPEN, true))
                     .setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER);
                  BlockState upperNew = (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)priedDoor.defaultBlockState()
                                 .setValue(DoorBlock.FACING, (Direction)upperOld.getValue(DoorBlock.FACING)))
                              .setValue(DoorBlock.HINGE, (DoorHingeSide)upperOld.getValue(DoorBlock.HINGE)))
                           .setValue(DoorBlock.POWERED, false))
                        .setValue(DoorBlock.OPEN, true))
                     .setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER);
                  int flags = 18;
                  level.setBlock(lowerPos, lowerNew, flags);
                  level.setBlock(upperPos, upperNew, flags);
                  level.updateNeighborsAt(lowerPos, priedDoor);
                  level.updateNeighborsAt(upperPos, priedDoor);
                  level.playSound(null, pos, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 0.6F, 1.6F + level.getRandom().nextFloat() * 0.2F);
                  level.playSound(null, pos, SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 1.0F, 0.8F + level.getRandom().nextFloat() * 0.1F);
                  level.gameEvent(player, GameEvent.BLOCK_OPEN, pos);
                  if (player != null) {
                     EquipmentSlot slot = event.getHand() == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
                     stack.hurtAndBreak(20, player, slot);
                  }
               }
            }

            event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
            event.setCanceled(true);
         } else if (state.getBlock() instanceof DoorBlock doorBlock && !(doorBlock instanceof PriedIronDoorBlock) && !doorBlock.type().canOpenByHand()) {
            boolean newOpen = !(Boolean)state.getValue(DoorBlock.OPEN);
            doorBlock.setOpen(player, level, state, pos, newOpen);
            if (player != null && !level.isClientSide) {
               level.playSound(null, pos, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 0.6F, 1.6F + level.getRandom().nextFloat() * 0.2F);
               EquipmentSlot slot = event.getHand() == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
               stack.hurtAndBreak(20, player, slot);
            }

            event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
            event.setCanceled(true);
         } else {
            if (state.is(Blocks.IRON_TRAPDOOR) && state.getBlock() instanceof TrapDoorBlock) {
               if (!level.isClientSide) {
                  Block priedTrapdoor = (Block)ModBlocks.PRIED_IRON_TRAPDOOR.get();
                  boolean waterlogged = (Boolean)state.getValue(TrapDoorBlock.WATERLOGGED);
                  BlockState newState = (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)priedTrapdoor.defaultBlockState()
                                 .setValue(TrapDoorBlock.FACING, (Direction)state.getValue(TrapDoorBlock.FACING)))
                              .setValue(TrapDoorBlock.HALF, (Half)state.getValue(TrapDoorBlock.HALF)))
                           .setValue(TrapDoorBlock.POWERED, false))
                        .setValue(TrapDoorBlock.OPEN, true))
                     .setValue(TrapDoorBlock.WATERLOGGED, waterlogged);
                  level.setBlock(pos, newState, 3);
                  if (waterlogged) {
                     level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
                  }

                  level.playSound(null, pos, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 0.6F, 1.6F + level.getRandom().nextFloat() * 0.2F);
                  level.playSound(null, pos, SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS, 1.0F, 0.8F + level.getRandom().nextFloat() * 0.1F);
                  level.gameEvent(player, GameEvent.BLOCK_OPEN, pos);
                  if (player != null) {
                     EquipmentSlot slot = event.getHand() == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
                     stack.hurtAndBreak(20, player, slot);
                  }
               }

               event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
               event.setCanceled(true);
            }
         }
      }
   }

   @SubscribeEvent
   public static void onItemTooltip(ItemTooltipEvent event) {
      ItemStack stack = event.getItemStack();
      if (!stack.isEmpty()) {
         if (WeaponRarityHelper.isCustomRarity(stack) && !event.getToolTip().isEmpty()) {
            Component originalName = (Component)event.getToolTip().get(0);
            MutableComponent formatted = WeaponRarityHelper.formatName(stack, originalName);
            event.getToolTip().set(0, formatted);
         }

         if (stack.is(ModTags.PRY_TOOLS)) {
            event.getToolTip().add(1, Component.translatable("tooltip.trydeas_meleez.crowbar").withStyle(ChatFormatting.GRAY));
         }
      }
   }

   @SubscribeEvent
   public static void onLootTableLoad(LootTableLoadEvent event) {
      ResourceLocation name = event.getName();
      String injectPath = null;
      if (name.equals(BuiltInLootTables.SIMPLE_DUNGEON.location())) {
         injectPath = "inject/simple_dungeon";
      } else if (name.equals(BuiltInLootTables.PILLAGER_OUTPOST.location())) {
         injectPath = "inject/pillager_outpost";
      } else if (name.equals(BuiltInLootTables.ANCIENT_CITY.location())) {
         injectPath = "inject/ancient_city";
      } else if (name.equals(BuiltInLootTables.VILLAGE_WEAPONSMITH.location())) {
         injectPath = "inject/village_weaponsmith";
      } else if (name.equals(BuiltInLootTables.VILLAGE_TOOLSMITH.location())) {
         injectPath = "inject/village_toolsmith";
      } else if (name.equals(BuiltInLootTables.VILLAGE_ARMORER.location())) {
         injectPath = "inject/village_armorer";
      }

      if (injectPath != null) {
         ResourceKey<LootTable> injectKey = ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath("trydeas_meleez", injectPath));
         LootPool pool = LootPool.lootPool().add(NestedLootTable.lootTableReference(injectKey)).name("trydeas_meleez_injected_pool").build();
         event.getTable().addPool(pool);
      }
   }

   public static boolean isImmuneToBleeding(LivingEntity entity) {
      ResourceLocation entityId = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
      if (entityId != null) {
         List<? extends String> immuneEntities = (List<? extends String>)ModConfig.BLEED_IMMUNE_ENTITIES.get();
         return immuneEntities.contains(entityId.toString());
      } else {
         return false;
      }
   }

   @SubscribeEvent
   public static void onLivingHurt(Post event) {
      if (event.getSource().getEntity() instanceof LivingEntity attacker) {
         ItemStack heldItem = attacker.getMainHandItem();
         if (heldItem.getItem() instanceof SawItem) {
            LivingEntity target = event.getEntity();
            if (!(event.getNewDamage() <= 0.0F)) {
               if (!isImmuneToBleeding(target)) {
                  double armor = target.getAttributeValue(Attributes.ARMOR);
                  if (!(armor >= 10.0)) {
                     int bleedAmplifier = armor == 0.0 ? 1 : 0;
                     int sharpnessLevel = 0;
                     if (target.level() instanceof ServerLevel serverLevel) {
                        sharpnessLevel = EnchantmentHelper.getItemEnchantmentLevel(
                           serverLevel.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SHARPNESS), heldItem
                        );
                     }

                     int bleedDuration = 60 + sharpnessLevel * 20;
                     BleedingEffect.storeAttacker(target, attacker);
                     target.addEffect(new MobEffectInstance(ModEffects.BLEEDING, bleedDuration, bleedAmplifier, false, false));
                     if (!target.level().isClientSide() && target.level() instanceof ServerLevel serverLevel) {
                        for (int i = 0; i < 12; i++) {
                           serverLevel.sendParticles(
                              BloodParticleType.BloodParticleData.INSTANCE,
                              target.getX() + (target.level().random.nextDouble() - 0.5) * 0.5,
                              target.getY() + target.getBbHeight() / 2.0F,
                              target.getZ() + (target.level().random.nextDouble() - 0.5) * 0.5,
                              1,
                              0.05,
                              -0.2,
                              0.05,
                              0.0
                           );
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void onLivingTick(net.neoforged.neoforge.event.tick.EntityTickEvent.Post event) {
      if (event.getEntity() instanceof LivingEntity entity) {
         if (!entity.level().isClientSide()) {
            AABB checkBox = entity.getBoundingBox().inflate(0.02, 0.0, 0.02);
            BlockPos minPos = new BlockPos(Mth.floor(checkBox.minX), Mth.floor(checkBox.minY), Mth.floor(checkBox.minZ));
            BlockPos maxPos = new BlockPos(Mth.floor(checkBox.maxX), Mth.floor(checkBox.maxY), Mth.floor(checkBox.maxZ));

            for (BlockPos pos : BlockPos.betweenClosed(minPos, maxPos)) {
               BlockState state = entity.level().getBlockState(pos);
               if (state.getBlock() instanceof PriedIronDoorBlock priedDoor && !(Boolean)state.getValue(DoorBlock.OPEN)) {
                  AABB doorBounds = state.getCollisionShape(entity.level(), pos).bounds().move(pos);
                  if (doorBounds.intersects(checkBox)) {
                     priedDoor.setOpen(entity, entity.level(), state, pos, true);
                  }
               }
            }

            if (isImmuneToBleeding(entity)) {
               if (entity.hasEffect(ModEffects.BLEEDING)) {
                  entity.removeEffect(ModEffects.BLEEDING);
               }
            } else if (entity.hasEffect(ModEffects.BLEEDING)) {
               if (entity.tickCount % 5 == 0) {
                  ServerLevel serverLevel = (ServerLevel)entity.level();

                  for (int i = 0; i < 3; i++) {
                     serverLevel.sendParticles(
                        BloodParticleType.BloodParticleData.INSTANCE,
                        entity.getX() + (serverLevel.random.nextDouble() - 0.5) * 0.3,
                        entity.getY() + entity.getBbHeight() / 2.0F,
                        entity.getZ() + (serverLevel.random.nextDouble() - 0.5) * 0.3,
                        1,
                        0.02,
                        -0.1,
                        0.02,
                        0.0
                     );
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void onEffectRemove(Remove event) {
      if (event.getEffect().value() == ModEffects.BLEEDING.get()) {
         Item usingItem = event.getEntity().getUseItem().getItem();
         if (usingItem == Items.MILK_BUCKET) {
            event.setCanceled(true);
         }
      }
   }
}

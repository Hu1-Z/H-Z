package net.mcreator.realmrpgskeletons.procedures;

import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.LevelAccessor;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent.BreakEvent;

@EventBusSubscriber
public class ModCompatProcedure {
   @SubscribeEvent
   public static void onBlockBreak(BreakEvent event) {
      execute(event, event.getLevel(), event.getPos().getX(), event.getPos().getY(), event.getPos().getZ(), event.getPlayer());
   }

   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      execute(null, world, x, y, z, entity);
   }

   private static void execute(@Nullable Event event, LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         if ((entity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY)
                  .getEnchantmentLevel(world.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH))
               == 0
            && !(new Object() {
                  public boolean checkGamemode(Entity _ent) {
                     if (_ent instanceof ServerPlayer _serverPlayer) {
                        return _serverPlayer.gameMode.getGameModeForPlayer() == GameType.CREATIVE;
                     } else {
                        return _ent.level().isClientSide() && _ent instanceof Player _player
                           ? Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()) != null
                              && Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()).getGameMode() == GameType.CREATIVE
                           : false;
                     }
                  }
               })
               .checkGamemode(entity)) {
            if (world.getBlockState(BlockPos.containing(x, y, z)).is(BlockTags.create(ResourceLocation.parse("realmrpg_skeletons:drops_twilight_loot")))
               && world.getBiome(BlockPos.containing(x, y, z))
                  .is(TagKey.create(Registries.BIOME, ResourceLocation.parse("realmrpg_skeletons:has_extra_twilight_loot")))) {
               if (Math.random() < 0.5) {
                  if (world instanceof ServerLevel _level) {
                     ItemEntity entityToSpawn = new ItemEntity(
                        _level,
                        x + 0.5,
                        y + 0.1,
                        z + 0.5,
                        new ItemStack(
                           (ItemLike)BuiltInRegistries.ITEM
                              .getOrCreateTag(ItemTags.create(ResourceLocation.parse("realmrpg_skeletons:twilight_skeleton_drops")))
                              .getRandomElement(RandomSource.create())
                              .orElseGet(() -> BuiltInRegistries.ITEM.wrapAsHolder(Items.AIR))
                              .value()
                        )
                     );
                     entityToSpawn.setPickUpDelay(10);
                     _level.addFreshEntity(entityToSpawn);
                  }
               } else if (Math.random() < 0.1 && world instanceof ServerLevel _level) {
                  ItemEntity entityToSpawn = new ItemEntity(
                     _level,
                     x + 0.5,
                     y + 0.1,
                     z + 0.5,
                     new ItemStack(
                        (ItemLike)BuiltInRegistries.ITEM
                           .getOrCreateTag(ItemTags.create(ResourceLocation.parse("realmrpg_skeletons:twilight_skeleton_rare_drops")))
                           .getRandomElement(RandomSource.create())
                           .orElseGet(() -> BuiltInRegistries.ITEM.wrapAsHolder(Items.AIR))
                           .value()
                     )
                  );
                  entityToSpawn.setPickUpDelay(10);
                  _level.addFreshEntity(entityToSpawn);
               }
            }

            if (world.getBlockState(BlockPos.containing(x, y, z)).is(BlockTags.create(ResourceLocation.parse("realmrpg_skeletons:drops_aether_loot")))
               && world.getBiome(BlockPos.containing(x, y, z))
                  .is(TagKey.create(Registries.BIOME, ResourceLocation.parse("realmrpg_skeletons:has_extra_aether_loot")))) {
               if (Math.random() < 0.5) {
                  if (world instanceof ServerLevel _level) {
                     ItemEntity entityToSpawn = new ItemEntity(
                        _level,
                        x + 0.5,
                        y + 0.1,
                        z + 0.5,
                        new ItemStack(
                           (ItemLike)BuiltInRegistries.ITEM
                              .getOrCreateTag(ItemTags.create(ResourceLocation.parse("realmrpg_skeletons:aether_skeleton_drops")))
                              .getRandomElement(RandomSource.create())
                              .orElseGet(() -> BuiltInRegistries.ITEM.wrapAsHolder(Items.AIR))
                              .value()
                        )
                     );
                     entityToSpawn.setPickUpDelay(10);
                     _level.addFreshEntity(entityToSpawn);
                  }
               } else if (Math.random() < 0.1 && world instanceof ServerLevel _level) {
                  ItemEntity entityToSpawn = new ItemEntity(
                     _level,
                     x + 0.5,
                     y + 0.1,
                     z + 0.5,
                     new ItemStack(
                        (ItemLike)BuiltInRegistries.ITEM
                           .getOrCreateTag(ItemTags.create(ResourceLocation.parse("realmrpg_skeletons:aether_skeleton_rare_drops")))
                           .getRandomElement(RandomSource.create())
                           .orElseGet(() -> BuiltInRegistries.ITEM.wrapAsHolder(Items.AIR))
                           .value()
                     )
                  );
                  entityToSpawn.setPickUpDelay(10);
                  _level.addFreshEntity(entityToSpawn);
               }
            }

            if (world.getBlockState(BlockPos.containing(x, y, z)).is(BlockTags.create(ResourceLocation.parse("realmrpg_skeletons:drops_undergarden_loot")))
               && world.getBiome(BlockPos.containing(x, y, z))
                  .is(TagKey.create(Registries.BIOME, ResourceLocation.parse("realmrpg_skeletons:has_extra_undergarden_loot")))) {
               if (Math.random() < 0.5) {
                  if (world instanceof ServerLevel _level) {
                     ItemEntity entityToSpawn = new ItemEntity(
                        _level,
                        x + 0.5,
                        y + 0.1,
                        z + 0.5,
                        new ItemStack(
                           (ItemLike)BuiltInRegistries.ITEM
                              .getOrCreateTag(ItemTags.create(ResourceLocation.parse("realmrpg_skeletons:undergarden_skeleton_drops")))
                              .getRandomElement(RandomSource.create())
                              .orElseGet(() -> BuiltInRegistries.ITEM.wrapAsHolder(Items.AIR))
                              .value()
                        )
                     );
                     entityToSpawn.setPickUpDelay(10);
                     _level.addFreshEntity(entityToSpawn);
                  }
               } else if (Math.random() < 0.1 && world instanceof ServerLevel _level) {
                  ItemEntity entityToSpawn = new ItemEntity(
                     _level,
                     x + 0.5,
                     y + 0.1,
                     z + 0.5,
                     new ItemStack(
                        (ItemLike)BuiltInRegistries.ITEM
                           .getOrCreateTag(ItemTags.create(ResourceLocation.parse("realmrpg_skeletons:undergarden_skeleton_rare_drops")))
                           .getRandomElement(RandomSource.create())
                           .orElseGet(() -> BuiltInRegistries.ITEM.wrapAsHolder(Items.AIR))
                           .value()
                     )
                  );
                  entityToSpawn.setPickUpDelay(10);
                  _level.addFreshEntity(entityToSpawn);
               }
            }
         }
      }
   }
}

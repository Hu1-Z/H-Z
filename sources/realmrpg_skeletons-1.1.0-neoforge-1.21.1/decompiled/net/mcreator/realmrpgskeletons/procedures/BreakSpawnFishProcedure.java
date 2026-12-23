package net.mcreator.realmrpgskeletons.procedures;

import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

public class BreakSpawnFishProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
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
               .checkGamemode(entity)
            && Math.random() < 0.33) {
            if (world instanceof ServerLevel _level) {
               _level.sendParticles(ParticleTypes.POOF, x + 0.5, y + 0.2, z + 0.5, 5, 0.3, 0.5, 0.3, 0.0);
            }

            if (!world.isClientSide() && world instanceof Level _level) {
               if (!_level.isClientSide()) {
                  _level.playSound(
                     null,
                     BlockPos.containing(x + 0.5, y + 0.1, z + 0.5),
                     (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("entity.cod.hurt")),
                     SoundSource.NEUTRAL,
                     1.0F,
                     1.0F
                  );
               } else {
                  _level.playLocalSound(
                     x + 0.5,
                     y + 0.1,
                     z + 0.5,
                     (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("entity.cod.hurt")),
                     SoundSource.NEUTRAL,
                     1.0F,
                     1.0F,
                     false
                  );
               }
            }

            if (!world.getBiome(BlockPos.containing(x, y, z))
               .is(TagKey.create(Registries.BIOME, ResourceLocation.parse("realmrpg_skeletons:has_undergarden_fish_instead")))) {
               if (Math.random() < 0.5) {
                  if (Math.random() < 0.5) {
                     if (world instanceof ServerLevel _level) {
                        Entity entityToSpawn = EntityType.COD.spawn(_level, BlockPos.containing(x + 0.5, y + 0.01, z + 0.5), MobSpawnType.MOB_SUMMONED);
                        if (entityToSpawn != null) {
                           entityToSpawn.setDeltaMovement(0.0, 0.3, 0.0);
                        }
                     }
                  } else if (world instanceof ServerLevel _level) {
                     Entity entityToSpawn = EntityType.SALMON.spawn(_level, BlockPos.containing(x + 0.5, y + 0.01, z + 0.5), MobSpawnType.MOB_SUMMONED);
                     if (entityToSpawn != null) {
                        entityToSpawn.setDeltaMovement(0.0, 0.3, 0.0);
                     }
                  }
               } else if (Math.random() < 0.5) {
                  if (world instanceof ServerLevel _level) {
                     Entity entityToSpawn = EntityType.TROPICAL_FISH.spawn(_level, BlockPos.containing(x + 0.5, y + 0.01, z + 0.5), MobSpawnType.MOB_SUMMONED);
                     if (entityToSpawn != null) {
                        entityToSpawn.setDeltaMovement(0.0, 0.3, 0.0);
                     }
                  }
               } else if (world instanceof ServerLevel _level) {
                  Entity entityToSpawn = EntityType.PUFFERFISH.spawn(_level, BlockPos.containing(x + 0.5, y + 0.01, z + 0.5), MobSpawnType.MOB_SUMMONED);
                  if (entityToSpawn != null) {
                     entityToSpawn.setDeltaMovement(0.0, 0.3, 0.0);
                  }
               }
            } else if (world instanceof ServerLevel _level) {
               _level.getServer()
                  .getCommands()
                  .performPrefixedCommand(
                     new CommandSourceStack(
                           CommandSource.NULL, new Vec3(x + 0.5, y + 0.01, z + 0.5), Vec2.ZERO, _level, 4, "", Component.literal(""), _level.getServer(), null
                        )
                        .withSuppressedOutput(),
                     "summon undergarden:gwibling ~ ~ ~"
                  );
            }
         }
      }
   }
}

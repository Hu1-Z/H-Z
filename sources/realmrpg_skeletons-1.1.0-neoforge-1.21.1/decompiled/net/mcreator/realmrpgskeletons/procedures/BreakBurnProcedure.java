package net.mcreator.realmrpgskeletons.procedures;

import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelAccessor;

public class BreakBurnProcedure {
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
            && Math.random() < 0.5) {
            if (Math.random() < 0.5) {
               entity.igniteForSeconds(5.0F);
            } else {
               entity.igniteForSeconds(10.0F);
            }

            if (world instanceof ServerLevel _level) {
               _level.sendParticles(ParticleTypes.FLAME, x + 0.5, y + 0.2, z + 0.5, 5, 0.3, 0.5, 0.3, 0.0);
            }

            if (world instanceof ServerLevel _level) {
               _level.sendParticles(ParticleTypes.LAVA, x + 0.5, y + 0.2, z + 0.5, 2, 0.3, 0.5, 0.3, 0.0);
            }
         }
      }
   }
}

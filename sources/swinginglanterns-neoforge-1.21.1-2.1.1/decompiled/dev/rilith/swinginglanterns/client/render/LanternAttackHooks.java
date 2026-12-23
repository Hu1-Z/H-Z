package dev.rilith.swinginglanterns.client.render;

import dev.rilith.swinginglanterns.SwingingLanterns;
import dev.rilith.swinginglanterns.client.addon.AddonBodies;
import dev.rilith.swinginglanterns.client.compat.aurora.AuroraWallLanterns;
import dev.rilith.swinginglanterns.client.util.ClientWallLanterns;
import dev.rilith.swinginglanterns.config.LanternConfig;
import dev.rilith.swinginglanterns.physics.LanternHandHitQueue;
import dev.rilith.swinginglanterns.physics.LanternRemoteSwingCooldown;
import dev.rilith.swinginglanterns.util.LanternChainHelper;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public final class LanternAttackHooks {
   private static final int SWING_MAIN_HAND = 0;

   private LanternAttackHooks() {
   }

   public static void onLocalAttack(BlockPos pos) {
      if (pos != null && isPhysicsEnabled()) {
         Minecraft client = Minecraft.getInstance();
         if (client != null && client.player != null && client.level != null) {
            if (client.hitResult instanceof BlockHitResult blockHit && blockHit.getBlockPos().equals(pos) && isLanternAssembly(client.level, pos)) {
               Vec3 hit = blockHit.getLocation();
               if (hit != null) {
                  Player player = client.player;
                  LanternHandHitQueue.offer(
                     pos.getX(),
                     pos.getY(),
                     pos.getZ(),
                     hit.x,
                     hit.y,
                     hit.z,
                     player.getX(),
                     player.getEyeY(),
                     player.getZ(),
                     LanternHitEnchantments.knockbackLevel(player),
                     Util.getMillis(),
                     true
                  );
               }
            }
         }
      }
   }

   public static void onRemoteSwing(ClientLevel world, int entityId, int action) {
      if (world != null && action == 0) {
         if (isPhysicsEnabled() && remoteHitsEnabled()) {
            Minecraft client = Minecraft.getInstance();
            if (client != null) {
               if (world.getEntity(entityId) instanceof Player player && !player.isSpectator()) {
                  if (player != client.player) {
                     double reach = player.blockInteractionRange();
                     if (Double.isFinite(reach) && !(reach <= 0.0)) {
                        if (player.pick(reach, 0.0F, false) instanceof BlockHitResult blockHit && blockHit.getType() == Type.BLOCK) {
                           Vec3 hit = blockHit.getLocation();
                           Vec3 eye = player.getEyePosition();
                           if (hit != null && eye != null && !(hit.distanceTo(eye) > reach)) {
                              BlockPos pos = blockHit.getBlockPos();
                              if (isLanternAssembly(world, pos)) {
                                 PlayerInfo listEntry = client.getConnection() == null ? null : client.getConnection().getPlayerInfo(player.getUUID());
                                 GameType mode = listEntry != null && listEntry.getGameMode() != null ? listEntry.getGameMode() : GameType.SURVIVAL;
                                 if (!player.blockActionRestricted(world, pos, mode)) {
                                    long nowMs = Util.getMillis();
                                    if (LanternRemoteSwingCooldown.allow(entityId, pos.getX(), pos.getY(), pos.getZ(), nowMs)) {
                                       LanternHandHitQueue.offer(
                                          pos.getX(),
                                          pos.getY(),
                                          pos.getZ(),
                                          hit.x,
                                          hit.y,
                                          hit.z,
                                          player.getX(),
                                          player.getEyeY(),
                                          player.getZ(),
                                          LanternHitEnchantments.knockbackLevel(player),
                                          nowMs
                                       );
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static boolean isLanternAssembly(Level world, BlockPos pos) {
      BlockState state = world.getBlockState(pos);
      return LanternChainHelper.isSupportedHangingLantern(state)
         || LanternChainHelper.isChain(state)
         || AuroraWallLanterns.isDriven(state)
         || ClientWallLanterns.isDriven(state)
         || AddonBodies.isDriven(state);
   }

   private static boolean isPhysicsEnabled() {
      LanternConfig cfg = SwingingLanterns.CONFIG;
      return cfg == null || cfg.physicsEnabled;
   }

   private static boolean remoteHitsEnabled() {
      LanternConfig cfg = SwingingLanterns.CONFIG;
      return cfg == null || cfg.physicsRemotePlayerHits;
   }
}

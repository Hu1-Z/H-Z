package com.concorddeco.wire;

import com.concorddeco.block.entity.WirePostBlockEntity;
import com.concorddeco.item.WireCuttersItem;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent.Post;

@EventBusSubscriber(modid = "concord_deco")
public final class WireCutting {
   private static final Map<UUID, WireCutting.Cut> CUTS = new HashMap<>();
   public static final int CREATIVE_CUT_TICKS = 10;
   private static final double AIM = 0.35;

   private WireCutting() {
   }

   public static int duration(Player player) {
      if (player.isCreative()) {
         return 10;
      } else {
         return WireCuttersItem.holds(player) ? 20 : 160;
      }
   }

   public static void start(ServerPlayer player, BlockPos post, int id) {
      WireCutting.Cut current = CUTS.get(player.getUUID());
      if (current == null || !current.post.equals(post) || current.id != id) {
         if (strand(player, post, id) != null) {
            CUTS.put(player.getUUID(), new WireCutting.Cut(post, id));
         }
      }
   }

   public static void stop(ServerPlayer player) {
      CUTS.remove(player.getUUID());
   }

   @Nullable
   private static WireLink strand(Player player, BlockPos post, int id) {
      WirePostBlockEntity owner = Wire.post(player.level(), post);
      WireLink link = owner == null ? null : owner.link(id);
      if (link == null) {
         return null;
      }

      Vec3 eye = player.getEyePosition();
      double reach = player.blockInteractionRange() + 1.0;
      Vec3 end = eye.add(player.getViewVector(1.0F).scale(reach));
      double along = Wire.clip(eye, end, Wire.anchor(player.level(), post, link.here()), Wire.anchor(player.level(), link.other(), link.there()), 0.35);
      return along >= 0.0 ? link : null;
   }

   @SubscribeEvent
   public static void onPlayerTick(Post event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         WireCutting.Cut cut = CUTS.get(player.getUUID());
         if (cut != null) {
            WireLink link = strand(player, cut.post, cut.id);
            if (link != null && player.isAlive() && !player.isSpectator()) {
               boolean cutters = WireCuttersItem.holds(player);
               if (!cutters) {
                  Wire.prickHands(player, cut.ticks);
               }

               Vec3 at = Wire.nearest(
                  player.getEyePosition(), Wire.anchor(player.level(), cut.post, link.here()), Wire.anchor(player.level(), link.other(), link.there())
               );
               if (cut.ticks % 8 == 0) {
                  player.level().playSound(null, at.x, at.y, at.z, SoundEvents.CHAIN_HIT, SoundSource.PLAYERS, 0.6F, cutters ? 1.4F : 0.9F);
               }

               cut.ticks++;
               if (cut.ticks >= duration(player)) {
                  CUTS.remove(player.getUUID());
                  Wire.cut(player.level(), cut.post, link);
                  player.level().playSound(null, at.x, at.y, at.z, SoundEvents.SHEEP_SHEAR, SoundSource.PLAYERS, 1.0F, 0.8F);
                  player.level().playSound(null, at.x, at.y, at.z, SoundEvents.CHAIN_BREAK, SoundSource.PLAYERS, 0.8F, 1.0F);
                  if (cutters && !player.isCreative()) {
                     WireCuttersItem.wear(player);
                  }
               }
            } else {
               CUTS.remove(player.getUUID());
            }
         }
      }
   }

   @SubscribeEvent
   public static void onLogout(PlayerLoggedOutEvent event) {
      CUTS.remove(event.getEntity().getUUID());
   }

   private static final class Cut {
      final BlockPos post;
      final int id;
      int ticks;

      Cut(BlockPos post, int id) {
         this.post = post;
         this.id = id;
      }
   }
}

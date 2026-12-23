package com.raiiiden.fracturepoint.client.compat;

import com.raiiiden.fracturepoint.gear.ShieldGuard;
import com.raiiiden.fracturepoint.item.FsbShieldItem;
import com.raiiiden.lambent.api.Beam;
import com.raiiiden.lambent.api.Glow;
import com.raiiiden.lambent.api.Lens;
import com.raiiiden.lambent.api.LightFrame;
import com.raiiiden.lambent.client.LambentClient;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public final class LambentShieldLights {
   private static final float DEG = (float) (Math.PI / 180.0);
   private static final Vector3f WHITE = new Vector3f(1.0F, 0.97F, 0.9F);
   private static final Beam BEAM = new Beam(50.0F, 0.83775806F, 0.0F, 3.0F, 0.27925268F, 0.55850536F, 0.2F, 0.03F, 5.0F);
   private static final float DAY = 0.08F;
   private static final float FADE_IN = 0.05F;
   private static final float LENS = 0.04F;
   private static final float LENS_GLOW = 1.0F;
   private static final float LENS_DAY = 0.2F;
   private static final float STREAK = 0.6F;
   private static final float PITCH = 0.35F;
   private static final int OTHERS = 3;
   private static final double REACH = 48.0;
   private static final List<Player> NEAR = new ArrayList<>();

   private LambentShieldLights() {
   }

   public static void register() {
      LambentClient.register(26, LambentShieldLights::collect);
   }

   private static boolean lit(Player player) {
      ItemStack shield = FsbShieldItem.carried(player);
      return !shield.isEmpty() && FsbShieldItem.lightOn(shield);
   }

   private static void collect(LightFrame frame) {
      Minecraft minecraft = frame.minecraft();
      ClientLevel level = frame.level();
      LocalPlayer self = minecraft.player;
      if (level != null && self != null) {
         boolean firstPerson = minecraft.getCameraEntity() == self && minecraft.options.getCameraType().isFirstPerson();
         if (!self.isSpectator() && lit(self)) {
            beam(frame, self, firstPerson, true);
         }

         Vec3 eye = frame.eye();

         for (Player player : level.players()) {
            if (player != self && !player.isSpectator() && player.distanceToSqr(eye) < 2304.0 && lit(player)) {
               NEAR.add(player);
            }
         }

         if (!NEAR.isEmpty()) {
            NEAR.sort(Comparator.comparingDouble(playerx -> playerx.distanceToSqr(eye)));
            int room = 3;

            for (Player player : NEAR) {
               if (room == 0) {
                  break;
               }

               if (beam(frame, player, false, false)) {
                  room--;
               }
            }

            NEAR.clear();
         }
      }
   }

   private static void aim(Player player, float pt, Vec3 eye, Vector3f at, Vector3f dir) {
      float yaw = Mth.rotLerp(pt, player.yHeadRotO, player.yHeadRot);
      Vec3 forward = Vec3.directionFromRotation(0.0F, yaw);
      Vec3 left = ShieldGuard.left(forward);
      Vec3 lamp = player.getPosition(pt)
         .add(forward.scale(0.6395F))
         .add(left.scale(ShieldGuard.aside(player)))
         .add(0.0, ShieldGuard.base(player) + 1.1700001F, 0.0);
      at.set((float)(lamp.x - eye.x), (float)(lamp.y - eye.y), (float)(lamp.z - eye.z));
      Vec3 look = Vec3.directionFromRotation(Mth.lerp(pt, player.xRotO, player.getXRot()) * 0.35F, yaw);
      dir.set((float)look.x, (float)look.y, (float)look.z);
   }

   private static boolean beam(LightFrame frame, Player player, boolean firstPerson, boolean own) {
      float pt = frame.partialTick();
      Vec3 eye = frame.eye();
      Vector3f at = new Vector3f();
      Vector3f dir = new Vector3f();
      aim(player, pt, eye, at, dir);
      BlockPos in = BlockPos.containing(eye.x + at.x, eye.y + at.y, eye.z + at.z);
      if (frame.level().getBlockState(in).isSolidRender(frame.level(), in)) {
         Vec3 from = player.getEyePosition(pt);
         at.set((float)(from.x - eye.x), (float)(from.y - eye.y), (float)(from.z - eye.z));
      }

      Vector3f here = frame.ambient(new Vec3(eye.x + at.x, eye.y + at.y, eye.z + at.z));
      float dark = Math.max(LightFrame.darkness(here), frame.weather());
      int key = -1073741824 + player.getId();
      float fade = frame.fade(key, 0.05F);
      if (!firstPerson && dir.dot(at) < 0.0F && frame.mayShow(at.x, at.y, at.z, 0.5F)) {
         flare(frame, at, dir, new Vector3f(WHITE).mul(1.0F * Math.max(dark, 0.2F) * fade));
      }

      if (!own && dark < 0.02F) {
         return false;
      }

      float reach = BEAM.range() * 0.5F;
      return !own && !frame.mayShow(at.x + dir.x * reach, at.y + dir.y * reach, at.z + dir.z * reach, reach * 1.2F)
         ? false
         : frame.spot(
            key, BEAM, player, at, dir, 1.0F, new Vector3f(WHITE).mul(BEAM.intensity() * Math.max(0.08F, dark) * fade), here, firstPerson ? 0.0F : 1.0F, true
         );
   }

   private static void flare(LightFrame frame, Vector3f at, Vector3f dir, Vector3f color) {
      if (frame.lensRoom()) {
         Vector3f up = Math.abs(dir.y) > 0.99F ? new Vector3f(1.0F, 0.0F, 0.0F) : new Vector3f(0.0F, 1.0F, 0.0F);
         Vector3f right = new Vector3f(dir).cross(up).normalize();
         Vector3f top = new Vector3f(right).cross(dir).normalize();
         Vector3f[] corners = new Vector3f[8];

         for (int i = 0; i < 8; i++) {
            corners[i] = new Vector3f(at)
               .add(new Vector3f(right).mul((i & 1) == 0 ? -0.072F : 0.072F))
               .add(new Vector3f(top).mul((i & 2) == 0 ? -0.02F : 0.02F))
               .add(new Vector3f(dir).mul((i & 4) == 0 ? -0.02F : 0.0F));
         }

         frame.lens(new Lens(corners, new Vector3f(color)));
      }

      if (frame.glowRoom()) {
         frame.glow(new Glow(new Vector3f(at), new Vector3f(dir), new Vector3f(color).mul(0.6F), 0.04F, 0.6F, 0.0F));
      }
   }
}

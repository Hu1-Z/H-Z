package tailorworks.betterbloodoverlay_1_20_1;

import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

final class BloodCleaningClient {
   private static final Random RNG = new Random();

   private BloodCleaningClient() {
   }

   static void apply(CleanPacket m) {
      ClientLevel level = Minecraft.getInstance().level;
      if (level != null) {
         Vec3 o = new Vec3(m.x, m.y, m.z);
         Vec3 d = new Vec3(m.dx, m.dy, m.dz);
         if (m.mode != 1) {
            Vec3 side = Math.abs(d.y) < 0.95 ? d.cross(new Vec3(0.0, 1.0, 0.0)).normalize() : new Vec3(1.0, 0.0, 0.0);
            Vec3 up = side.cross(d).normalize();
            LocalPlayer self = Minecraft.getInstance().player;

            for (int k = 0; k < 44; k++) {
               double a = RNG.nextDouble() * Math.PI * 2.0;
               double s = Math.sqrt(RNG.nextDouble()) * 0.38;
               Vec3 dir = d.add(side.scale(Math.cos(a) * s)).add(up.scale(Math.sin(a) * s)).normalize();
               Vec3 end = o.add(dir.scale(4.5));
               BlockHitResult hit = level.clip(new ClipContext(o, end, Block.COLLIDER, Fluid.NONE, self));
               Vec3 at = hit.getType() == Type.BLOCK ? hit.getLocation() : end;
               if (hit.getType() == Type.BLOCK) {
                  BloodSurfaces.clean(level, at, 0.42, 0.75F, 0.3F);
                  BloodDecalManager.cleanWorldDecals(at, 0.42);
               }

               double t = 0.3 + RNG.nextDouble() * 0.7;
               Vec3 p = o.add(at.subtract(o).scale(t));
               level.addParticle(ParticleTypes.SPLASH, p.x, p.y, p.z, dir.x * 0.2, dir.y * 0.2, dir.z * 0.2);
               if (k % 3 == 0) {
                  level.addParticle(ParticleTypes.FALLING_WATER, at.x, at.y, at.z, 0.0, 0.0, 0.0);
               }
            }

            if (self != null && d.y < -0.85 && o.distanceTo(self.getEyePosition()) < 0.5) {
               WoundStore.clearSmears(self.getUUID());
            }
         } else {
            BloodSurfaces.clean(level, o, 0.85, 1.0F, 1.0F);
            BloodDecalManager.cleanWorldDecals(o, 0.85);

            for (int i = 0; i < 6; i++) {
               level.addParticle(
                  ParticleTypes.SPLASH, o.x + (RNG.nextDouble() - 0.5) * 0.6, o.y + d.y * 0.05, o.z + (RNG.nextDouble() - 0.5) * 0.6, 0.0, 0.05, 0.0
               );
            }
         }
      }
   }
}

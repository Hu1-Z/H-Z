package pigcart.particlerain.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.joml.AxisAngle4d;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import pigcart.particlerain.TextureUtil;
import pigcart.particlerain.VersionUtil;
import pigcart.particlerain.config.ConfigManager;
import pigcart.particlerain.config.Whitelist;

public class StreakParticle extends WeatherParticle {
   private final Direction direction;
   private final Whitelist.BlockList blockList;

   public StreakParticle(ClientLevel level, double x, double y, double z, Direction direction, Whitelist.BlockList blockList) {
      super(level, x, y, z, VersionUtil.getSprite(VersionUtil.getId("streak")));
      if (ConfigManager.getConfig().compat.waterTint) {
         TextureUtil.copyRainTint(this, level, this.pos);
      } else {
         this.setColor(0.2F, 0.3F, 1.0F);
      }

      this.alpha = ConfigManager.getConfig().streak.opacity;
      this.quadSize = ConfigManager.getConfig().streak.size;
      this.setSize(0.01F, 0.01F);
      this.hasPhysics = true;
      this.yd = -0.1;
      this.roll = direction.get2DDataValue() * (float) (Math.PI / 2);
      this.direction = direction;
      this.blockList = blockList;
   }

   @Override
   public void tick() {
      super.tick();
      if (this.onGround) {
         this.doCollisionAnim = true;
      }

      if (this.age % 10 == 0) {
         if (this.random.nextBoolean()) {
            this.gravity = this.random.nextFloat() / 10.0F;
         } else {
            this.gravity = 0.0F;
         }
      }

      Vec3 start = new Vec3(this.x, this.y, this.z);
      Vec3 end = start.relative(this.direction.getOpposite(), 0.06F);
      BlockHitResult hit = this.level.clip(VersionUtil.getClipContext(start, end));
      BlockState stateBehind = this.level.getBlockState(hit.getBlockPos());
      FluidState fluidState = this.level.getFluidState(this.pos);
      if (hit.getType().equals(Type.MISS)) {
         if (!this.doCollisionAnim) {
            double var10003 = this.y - 0.05;
            Minecraft.getInstance().particleEngine.createParticle(ParticleTypes.DRIPPING_WATER, this.x, var10003, this.z, 0.0, 0.0, 0.0);
            this.doCollisionAnim = true;
         }
      } else if (!this.blockList.contains(stateBehind.getBlockHolder()) || !fluidState.isEmpty()) {
         this.doCollisionAnim = true;
      }
   }

   @Override
   public void tickCollisionAnim() {
      this.gravity = 0.0F;
      this.yd = 0.0;
      this.alpha -= 0.1F;
      if (this.alpha <= 0.0F) {
         this.remove();
      }
   }

   public void render(VertexConsumer h, Camera camera, float f) {
      Vec3 camPos = VersionUtil.camPos(camera);
      float x = (float)(Mth.lerp(f, this.xo, this.x) - camPos.x());
      float y = (float)(Mth.lerp(f, this.yo, this.y) - camPos.y());
      float z = (float)(Mth.lerp(f, this.zo, this.z) - camPos.z());
      Quaternionf quaternion = new Quaternionf(new AxisAngle4d(this.roll, 0.0, 1.0, 0.0));
      this.turnBackfaceFlipways(quaternion, new Vector3f(x, y, z));
      this.renderRotatedQuad(h, quaternion, x, y + this.quadSize, z, f);
   }

   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet provider;

      public Provider(SpriteSet provider) {
         this.provider = provider;
      }

      public Particle createParticle(
         SimpleParticleType parameters, ClientLevel level, double x, double y, double z, double velocityX, double velocityY, double velocityZ
      ) {
         return new StreakParticle(level, x, y, z, Direction.getRandom(level.getRandom()), new Whitelist.BlockList());
      }
   }
}

package pigcart.particlerain.particle;

import com.mojang.math.Axis;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import pigcart.particlerain.ParticleSpawner;
import pigcart.particlerain.config.ConfigManager;
import pigcart.particlerain.config.ParticleData;

public abstract class WeatherParticle extends TextureSheetParticle {
   protected MutableBlockPos pos;
   protected MutableBlockPos oPos;
   boolean doCollisionAnim = false;
   float oQuadSize;

   protected WeatherParticle(ClientLevel level, double x, double y, double z, TextureAtlasSprite sprite) {
      super(level, x, y, z);
      this.setSprite(sprite);
      this.hasPhysics = false;
      this.setSize(this.quadSize, this.quadSize);
      this.lifetime = ConfigManager.getConfig().perf.particleDistance * 100;
      this.pos = new MutableBlockPos(x, y, z);
      this.oPos = new MutableBlockPos(x, y, z);
      ParticleSpawner.particleCount++;
   }

   public void remove() {
      if (this.isAlive()) {
         ParticleSpawner.particleCount--;
      }

      super.remove();
   }

   public ParticleRenderType getRenderType() {
      return ParticleData.RenderType.TRANSLUCENT.get();
   }

   public void tick() {
      super.tick();
      this.oQuadSize = this.quadSize;
      this.pos.set(this.x, this.y, this.z);
      if (this.doCollisionAnim) {
         this.tickCollisionAnim();
      }
   }

   public void move(double x, double y, double z) {
      this.setPos(this.x + this.xd, this.y + this.yd, this.z + this.zd);
   }

   public float getQuadSize(float scaleFactor) {
      return Mth.lerp(scaleFactor, this.oQuadSize, this.quadSize);
   }

   public abstract void tickCollisionAnim();

   public Quaternionf turnBackfaceFlipways(Quaternionf quaternion, Vector3f cameraOffset) {
      Vector3f normal = new Vector3f(0.0F, 0.0F, 1.0F);
      normal.rotate(quaternion).normalize();
      float dot = normal.dot(cameraOffset);
      return dot > 0.0F ? quaternion.mul(Axis.YP.rotation((float) Math.PI)) : quaternion;
   }
}

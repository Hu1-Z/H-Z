package com.tacz.guns.client.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.client.resource.GunDisplayInstance;
import com.tacz.guns.compat.sable.SableCompat;
import com.tacz.guns.config.client.RenderConfig;
import com.tacz.guns.init.ModBlocks;
import com.tacz.guns.particles.BulletHoleOption;
import java.util.Optional;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class BulletHoleParticle extends TextureSheetParticle {
   private final Direction direction;
   private final BlockPos pos;
   private final SableCompat.BulletHoleAttachment subLevelAttachment;
   private final float surfaceOffset;
   private int uOffset;
   private int vOffset;
   private float textureDensity;
   private boolean validAttachment = true;

   public BulletHoleParticle(
      ClientLevel world, double x, double y, double z, Direction direction, BlockPos pos, String ammoId, String gunId, String gunDisplayId, boolean incendiary
   ) {
      super(world, x, y, z);
      this.setSprite(this.getSprite(pos));
      this.direction = direction;
      this.pos = pos;
      this.subLevelAttachment = SableCompat.attachBulletHole(world, pos, new Vec3(x, y, z));
      if (this.subLevelAttachment != null) {
         Vec3 worldPosition = this.subLevelAttachment.worldPosition();
         this.setPos(worldPosition.x, worldPosition.y, worldPosition.z);
         this.xo = this.x;
         this.yo = this.y;
         this.zo = this.z;
      }

      this.lifetime = this.getLifetimeFromConfig(world);
      this.hasPhysics = false;
      this.gravity = 0.0F;
      this.quadSize = 0.05F;
      BlockState state = world.getBlockState(pos);
      if (state.is((Block)ModBlocks.TARGET.get()) || this.shouldRemove() || !isBulletHoleEnabled(ammoId, gunId, gunDisplayId)) {
         this.validAttachment = false;
         this.lifetime = 1;
         this.alpha = 0.0F;
      }

      TimelessAPI.getGunDisplay(ResourceLocation.parse(gunDisplayId), ResourceLocation.parse(gunId)).ifPresent(gunIndex -> {
         float[] gunTracerColor = gunIndex.getTracerColor();
         if (gunTracerColor != null) {
            this.rCol = gunTracerColor[0];
            this.gCol = gunTracerColor[1];
            this.bCol = gunTracerColor[2];
         } else {
            TimelessAPI.getClientAmmoIndex(ResourceLocation.parse(ammoId)).ifPresent(ammoIndex -> {
               float[] ammoTracerColor = ammoIndex.getTracerColor();
               this.rCol = ammoTracerColor[0];
               this.gCol = ammoTracerColor[1];
               this.bCol = ammoTracerColor[2];
            });
         }
      });
      this.alpha = 0.9F;
      this.surfaceOffset = this.random.nextFloat() * 0.005F + 0.005F;
   }

   public static boolean isBulletHoleEnabled(String ammoId, String gunId, String gunDisplayId) {
      try {
         Optional<GunDisplayInstance> gunDisplay = TimelessAPI.getGunDisplay(ResourceLocation.parse(gunDisplayId), ResourceLocation.parse(gunId));
         return gunDisplay.isPresent() && gunDisplay.get().getBulletHoleEnabled() != null
            ? gunDisplay.get().getBulletHoleEnabled()
            : TimelessAPI.getClientAmmoIndex(ResourceLocation.parse(ammoId)).map(ammoIndex -> ammoIndex.isBulletHoleEnabled()).orElse(true);
      } catch (Exception ignored) {
         return true;
      }
   }

   private int getLifetimeFromConfig(ClientLevel world) {
      int configLife = (Integer)RenderConfig.BULLET_HOLE_PARTICLE_LIFE.get();
      return configLife <= 1 ? configLife : configLife + world.random.nextInt(configLife / 2);
   }

   protected void setSprite(TextureAtlasSprite sprite) {
      super.setSprite(sprite);
      this.uOffset = this.random.nextInt(16);
      this.vOffset = this.random.nextInt(16);
      this.textureDensity = (sprite.getU1() - sprite.getU0()) / 16.0F;
   }

   private TextureAtlasSprite getSprite(BlockPos pos) {
      Minecraft minecraft = Minecraft.getInstance();
      Level world = minecraft.level;
      if (world != null) {
         BlockState state = world.getBlockState(pos);
         return Minecraft.getInstance().getBlockRenderer().getBlockModelShaper().getTexture(state, world, pos);
      } else {
         return (TextureAtlasSprite)Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(MissingTextureAtlasSprite.getLocation());
      }
   }

   protected float getU0() {
      return this.sprite.getU0() + this.uOffset * this.textureDensity;
   }

   protected float getV0() {
      return this.sprite.getV0() + this.vOffset * this.textureDensity;
   }

   protected float getU1() {
      return this.getU0() + this.textureDensity;
   }

   protected float getV1() {
      return this.getV0() + this.textureDensity;
   }

   public void tick() {
      super.tick();
      if (!this.validAttachment) {
         this.remove();
      } else if (this.shouldRemove()) {
         this.remove();
      } else {
         if (this.subLevelAttachment != null) {
            Vec3 position = this.subLevelAttachment.worldPosition();
            this.setPos(position.x, position.y, position.z);
         }
      }
   }

   public void render(VertexConsumer buffer, Camera renderInfo, float partialTicks) {
      if (this.validAttachment && (this.subLevelAttachment == null || !this.subLevelAttachment.isRemoved())) {
         Vec3 view = renderInfo.getPosition();
         SableCompat.BulletHolePose attachmentPose = this.subLevelAttachment == null ? null : this.subLevelAttachment.renderPose(this.direction, partialTicks);
         Vec3 position = attachmentPose == null
            ? new Vec3(Mth.lerp(partialTicks, this.xo, this.x), Mth.lerp(partialTicks, this.yo, this.y), Mth.lerp(partialTicks, this.zo, this.z))
            : attachmentPose.position();
         Quaternionf quaternion = attachmentPose == null ? this.direction.getRotation() : attachmentPose.rotation();
         Vector3f offset = new Vector3f(0.0F, this.surfaceOffset, 0.0F).rotate(quaternion);
         float particleX = (float)(position.x - view.x()) + offset.x;
         float particleY = (float)(position.y - view.y()) + offset.y;
         float particleZ = (float)(position.z - view.z()) + offset.z;
         Vector3f[] points = new Vector3f[]{
            new Vector3f(-1.0F, 0.0F, -1.0F), new Vector3f(-1.0F, 0.0F, 1.0F), new Vector3f(1.0F, 0.0F, 1.0F), new Vector3f(1.0F, 0.0F, -1.0F)
         };
         float scale = this.getQuadSize(partialTicks);

         for (int i = 0; i < 4; i++) {
            Vector3f vector3f = points[i];
            vector3f.rotate(quaternion);
            vector3f.mul(scale);
            vector3f.add(particleX, particleY, particleZ);
         }

         float u0 = this.getU0();
         float u1 = this.getU1();
         float v0 = this.getV0();
         float v1 = this.getV1();
         int light = Math.max(15 - this.age / 2, 0);
         int lightColor = LightTexture.pack(light, light);
         float colorPercent = light / 15.0F;
         float red = this.rCol * colorPercent;
         float green = this.gCol * colorPercent;
         float blue = this.bCol * colorPercent;
         double threshold = (Double)RenderConfig.BULLET_HOLE_PARTICLE_FADE_THRESHOLD.get() * this.lifetime;
         float fade = 1.0F - (float)(Math.max(this.age - threshold, 0.0) / (this.lifetime - threshold));
         float alphaFade = this.alpha * fade;
         buffer.addVertex(points[0].x(), points[0].y(), points[0].z()).setUv(u1, v1).setColor(red, green, blue, alphaFade).setLight(lightColor);
         buffer.addVertex(points[1].x(), points[1].y(), points[1].z()).setUv(u1, v0).setColor(red, green, blue, alphaFade).setLight(lightColor);
         buffer.addVertex(points[2].x(), points[2].y(), points[2].z()).setUv(u0, v0).setColor(red, green, blue, alphaFade).setLight(lightColor);
         buffer.addVertex(points[3].x(), points[3].y(), points[3].z()).setUv(u0, v1).setColor(red, green, blue, alphaFade).setLight(lightColor);
      }
   }

   public ParticleRenderType getRenderType() {
      return ParticleRenderType.TERRAIN_SHEET;
   }

   private boolean shouldRemove() {
      if (this.subLevelAttachment != null && this.subLevelAttachment.isRemoved()) {
         return true;
      }

      BlockState blockState = this.level.getBlockState(this.pos);
      if (blockState.isAir()) {
         return true;
      }

      VoxelShape shape = blockState.getCollisionShape(this.level, this.pos);
      if (shape.isEmpty()) {
         return true;
      }

      AABB baseBlockBoundingBox = shape.bounds();
      AABB blockBoundingBox = baseBlockBoundingBox.move(this.pos);
      Vec3 position = this.subLevelAttachment == null ? new Vec3(this.x, this.y, this.z) : this.subLevelAttachment.localPosition();
      boolean intersects = blockBoundingBox.intersects(
         position.x - 0.1, position.y - 0.1, position.z - 0.1, position.x + 0.1, position.y + 0.1, position.z + 0.1
      );
      return !intersects;
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<BulletHoleOption> {
      public BulletHoleParticle createParticle(
         @NotNull BulletHoleOption option, @NotNull ClientLevel world, double x, double y, double z, double pXSpeed, double pYSpeed, double pZSpeed
      ) {
         return new BulletHoleParticle(
            world, x, y, z, option.getDirection(), option.getPos(), option.getAmmoId(), option.getGunId(), option.getGunDisplayId(), option.isIncendiary()
         );
      }
   }
}

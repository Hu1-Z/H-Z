package com.atsuishio.superbwarfare.item.gun.launcher;

import com.atsuishio.superbwarfare.client.renderer.gun.JavelinItemRenderer;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.data.gun.ShootParameters;
import com.atsuishio.superbwarfare.entity.projectile.JavelinMissileEntity;
import com.atsuishio.superbwarfare.init.ModRarities;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.item.gun.GunGeoItem;
import com.atsuishio.superbwarfare.network.message.receive.ShootClientMessage;
import com.atsuishio.superbwarfare.perk.Perk;
import com.atsuishio.superbwarfare.perk.PerkInstance;
import com.atsuishio.superbwarfare.tools.EntityFindUtil;
import com.atsuishio.superbwarfare.tools.ParticleTool;
import com.atsuishio.superbwarfare.tools.SoundTool;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3d;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class JavelinItem extends GunGeoItem {
   public JavelinItem() {
      super(new Properties().rarity(ModRarities.LEGENDARY));
   }

   @Override
   public Supplier<? extends GeoItemRenderer<? extends Item>> getRenderer() {
      return JavelinItemRenderer::new;
   }

   @Override
   public boolean useSpecialFireProcedure(@NotNull GunData data) {
      return true;
   }

   @Override
   public void shoot(@NotNull ShootParameters parameters) {
      GunData data = parameters.data;
      Entity shooter = parameters.shooter;
      UUID targetUUID = parameters.targetEntityUUID;
      Vec3 targetPos = parameters.targetPos;
      boolean zoom = parameters.zoom;
      if (shooter != null) {
         if (zoom && data.hasEnoughAmmoToShoot(shooter)) {
            Level level = shooter.level();
            float yRot = shooter.getYRot() + 360.0F;
            yRot = (yRot + 90.0F) % 360.0F;
            Vector3d firePos = new Vector3d(0.0, -0.2, 0.15);
            firePos.rotateZ(-shooter.getXRot() * (float) (Math.PI / 180.0));
            firePos.rotateY(-yRot * (float) (Math.PI / 180.0));
            if (shooter.level() instanceof ServerLevel serverLevel) {
               Entity targetEntity = EntityFindUtil.findEntity(serverLevel, String.valueOf(targetUUID));
               int guideType = targetEntity == null ? 1 : 0;
               JavelinMissileEntity missileEntity = new JavelinMissileEntity(
                  shooter,
                  level,
                  data.get(GunProp.DAMAGE).floatValue(),
                  data.get(GunProp.EXPLOSION_DAMAGE).floatValue(),
                  data.get(GunProp.EXPLOSION_RADIUS).floatValue(),
                  guideType,
                  targetPos
               );

               for (Perk.Type type : Perk.Type.getEntries()) {
                  List<PerkInstance> instance = data.perk.getInstances(type);
                  instance.forEach(perk -> perk.perk().modifyProjectile(data, perk, missileEntity));
               }

               missileEntity.setPos(shooter.getX() + firePos.x, shooter.getEyeY() + firePos.y, shooter.getZ() + firePos.z);
               missileEntity.shoot(shooter.getLookAngle().x, shooter.getLookAngle().y + 0.3, shooter.getLookAngle().z, 3.0F, 1.0F);
               if (targetEntity != null) {
                  missileEntity.setTargetUuid(targetEntity.getStringUUID());
               }

               missileEntity.setAttackMode(data.selectedFireModeInfo().name.equals("Top"));
               level.addFreshEntity(missileEntity);
               ParticleTool.sendParticle(
                  serverLevel,
                  ParticleTypes.CLOUD,
                  shooter.getX() + 1.8 * shooter.getLookAngle().x,
                  shooter.getY() + shooter.getBbHeight() - 0.1 + 1.8 * shooter.getLookAngle().y,
                  shooter.getZ() + 1.8 * shooter.getLookAngle().z,
                  30,
                  0.4,
                  0.4,
                  0.4,
                  0.005,
                  true
               );
               if (shooter instanceof ServerPlayer serverPlayer) {
                  SoundTool.playLocalSound(serverPlayer, (SoundEvent)ModSounds.JAVELIN_FIRE_1P.get(), 2.0F, 1.0F);
                  PacketDistributor.sendToPlayer(serverPlayer, ShootClientMessage.INSTANCE, new CustomPacketPayload[0]);
               }

               SoundTool.playDistantSound(serverLevel, (SoundEvent)ModSounds.JAVELIN_FIRE_3P.get(), shooter.position(), 4.0F, 1.0F, shooter);
               SoundTool.playDistantSound(serverLevel, (SoundEvent)ModSounds.JAVELIN_FAR.get(), shooter.position(), 10.0F, 1.0F, shooter);
            }

            data.ammo.set(data.ammo.get() - data.get(GunProp.AMMO_COST_PER_SHOOT));
            data.nbtVersion.invalidateStructural();
            data.save();
         }
      }
   }
}

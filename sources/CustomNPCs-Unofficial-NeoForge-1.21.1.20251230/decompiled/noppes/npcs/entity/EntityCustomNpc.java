package noppes.npcs.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import noppes.npcs.ModelData;
import noppes.npcs.ModelEyeData;
import noppes.npcs.client.EntityUtil;
import noppes.npcs.client.parts.MpmPartData;
import noppes.npcs.constants.EnumParts;
import noppes.npcs.mixin.EntityIMixin;

public class EntityCustomNpc extends EntityNPCFlying {
   public ModelData modelData = new ModelData(this);

   public EntityCustomNpc(EntityType<? extends PathfinderMob> type, Level world) {
      super(type, world);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag compound) {
      if (compound.contains("NpcModelData")) {
         this.modelData.load(compound.getCompound("NpcModelData"));
      }

      super.readAdditionalSaveData(compound);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.put("NpcModelData", this.modelData.save());
   }

   public boolean saveAsPassenger(CompoundTag compound) {
      boolean bo = super.saveAsPassenger(compound);
      if (bo) {
         String s = this.getEncodeId();
         if (s.equals("minecraft:customnpcs.customnpc")) {
            compound.putString("id", "customnpcs:customnpc");
         }
      }

      return bo;
   }

   @Override
   public void tick() {
      super.tick();
      if (this.isClientSide()) {
         LivingEntity entity = this.modelData.getEntity(this);
         if (entity != null) {
            try {
               entity.tick();
            } catch (Exception var3) {
            }

            EntityUtil.Copy(this, entity);
         }
      }

      for (MpmPartData pd : this.modelData.mpmParts) {
         if (pd instanceof ModelEyeData) {
            ((ModelEyeData)pd).update(this);
         }
      }
   }

   public boolean startRiding(Entity par1Entity, boolean force) {
      boolean b = super.startRiding(par1Entity, force);
      this.refreshDimensions();
      return b;
   }

   public void refreshDimensions() {
      Entity entity = this.modelData.getEntity(this);
      if (entity != null) {
         entity.refreshDimensions();
      }

      super.refreshDimensions();
   }

   @Override
   public EntityDimensions getDimensions(Pose pos) {
      Entity entity = this.modelData.getEntity(this);
      if (entity == null) {
         float height = 1.9F - this.modelData.getBodyY() + (this.modelData.getPartConfig(EnumParts.HEAD).scaleY - 1.0F) / 2.0F;
         if (this.baseSize.height() != height) {
            this.baseSize = EntityDimensions.scalable(this.baseSize.width(), height);
         }

         return super.getDimensions(pos);
      } else {
         EntityDimensions size = entity.getDimensions(pos);
         if (entity instanceof EntityNPCInterface) {
            return (this.display.getSize() <= 5 || ((EntityNPCInterface)entity).display.getSize() != 5)
                  && !(entity instanceof EntityNpcDragon)
                  && !(entity instanceof EntityNPCGolem)
               ? size
               : size.scale(this.display.getSize() * 0.2F);
         }

         float width = size.width() / 5.0F * this.display.getSize();
         float height = size.height() / 5.0F * this.display.getSize();
         if (width < 0.1F) {
            width = 0.1F;
         }

         if (height < 0.1F) {
            height = 0.1F;
         }

         if (this.display.getHitboxState() == 1 || this.isKilled() && this.stats.hideKilledBody) {
            width = 1.0E-5F;
         }

         return EntityDimensions.scalable(width, height);
      }
   }

   public Vec3 getPassengerAttachmentPoint(Entity e, EntityDimensions dimensions, float partialTick) {
      Entity entity = this.modelData.getEntity(this);
      return entity != null
         ? ((EntityIMixin)entity).invokeGetPassengerAttachmentPoint(e, dimensions, partialTick).scale(0.2).scale(this.display.getSize())
         : super.getPassengerAttachmentPoint(e, dimensions, partialTick);
   }
}

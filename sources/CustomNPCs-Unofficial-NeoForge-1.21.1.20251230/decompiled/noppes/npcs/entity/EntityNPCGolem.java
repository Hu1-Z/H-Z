package noppes.npcs.entity;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.Level;
import noppes.npcs.CustomEntities;
import noppes.npcs.ModelData;

public class EntityNPCGolem extends EntityNPCInterface {
   public EntityNPCGolem(EntityType<? extends EntityNPCInterface> type, Level world) {
      super(type, world);
      this.display.setSkinTexture("customnpcs:textures/entity/golem/irongolem.png");
      this.baseSize = EntityDimensions.scalable(1.4F, 2.5F);
   }

   @Override
   public EntityDimensions getDimensions(Pose pos) {
      this.currentAnimation = (Integer)this.entityData.get(Animation);
      if (this.currentAnimation == 2) {
         return EntityDimensions.scalable(0.5F, 0.5F);
      } else {
         return this.currentAnimation == 1 ? EntityDimensions.scalable(1.4F, 2.0F) : EntityDimensions.scalable(1.4F, 2.5F);
      }
   }

   @Override
   public void tick() {
      this.discard();
      this.setNoAi(true);
      if (!this.level().isClientSide) {
         CompoundTag compound = new CompoundTag();
         this.addAdditionalSaveData(compound);
         EntityCustomNpc npc = new EntityCustomNpc(CustomEntities.entityCustomNpc, this.level());
         npc.readAdditionalSaveData(compound);
         ModelData data = npc.modelData;
         data.setEntity(BuiltInRegistries.ENTITY_TYPE.getKey(CustomEntities.entityNPCGolem));
         this.level().addFreshEntity(npc);
      }

      super.tick();
   }
}

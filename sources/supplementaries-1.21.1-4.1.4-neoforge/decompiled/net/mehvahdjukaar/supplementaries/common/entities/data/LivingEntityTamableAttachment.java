package net.mehvahdjukaar.supplementaries.common.entities.data;

import com.mojang.serialization.Codec;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import org.jetbrains.annotations.Nullable;

public class LivingEntityTamableAttachment {
   public static final Codec<LivingEntityTamableAttachment> CODEC = UUIDUtil.CODEC
      .optionalFieldOf("owner")
      .xmap(u -> new LivingEntityTamableAttachment((UUID)u.orElse(null)), lo -> Optional.ofNullable(lo.owner))
      .codec();
   @Nullable
   private UUID owner = null;

   public LivingEntityTamableAttachment(@Nullable UUID owner) {
      this.owner = owner;
   }

   public LivingEntityTamableAttachment() {
   }

   public void setOwner(LivingEntity entity) {
      this.owner = entity.getUUID();
   }

   public boolean unableToMoveToOwner(Mob myEntity) {
      LivingEntity owner = this.getOwner(myEntity);
      return owner != null && myEntity.distanceToSqr(owner) >= 144.0;
   }

   @Nullable
   public LivingEntity getOwner(Mob myEntity) {
      if (this.owner == null) {
         return null;
      } else {
         Entity e = ((ServerLevel)myEntity.level()).getEntity(this.owner);
         if (e == null) {
            return null;
         } else if (!(e instanceof LivingEntity le && le.isAlive()) || myEntity instanceof TamableAnimal t && t.getOwner() != null) {
            this.owner = null;
            return null;
         } else {
            return le;
         }
      }
   }
}

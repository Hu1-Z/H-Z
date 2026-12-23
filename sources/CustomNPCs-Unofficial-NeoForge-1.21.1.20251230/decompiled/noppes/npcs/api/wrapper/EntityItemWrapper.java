package noppes.npcs.api.wrapper;

import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import noppes.npcs.api.NpcAPI;
import noppes.npcs.api.entity.IEntityItem;
import noppes.npcs.api.item.IItemStack;
import noppes.npcs.mixin.ItemEntityMixin;

public class EntityItemWrapper<T extends ItemEntity> extends EntityWrapper<T> implements IEntityItem {
   public EntityItemWrapper(T entity) {
      super(entity);
   }

   @Override
   public String getOwner() {
      return this.entity.getOwner() == null ? null : this.entity.getOwner().toString();
   }

   @Override
   public void setOwner(String name) {
      if (this.entity.level() instanceof ServerLevel serverlevel) {
         Entity entity1 = serverlevel.getEntity(UUID.fromString(name));
         if (entity1 != null) {
            this.entity.setThrower(entity1);
         }
      }
   }

   @Override
   public int getPickupDelay() {
      return ((ItemEntityMixin)this.entity).pickupDelay();
   }

   @Override
   public void setPickupDelay(int delay) {
      this.entity.setPickUpDelay(delay);
   }

   @Override
   public int getType() {
      return 6;
   }

   @Override
   public long getAge() {
      return this.entity.getAge();
   }

   @Override
   public void setAge(long age) {
      age = Math.max(Math.min(age, 2147483647L), -2147483648L);
      ((ItemEntityMixin)this.entity).age((int)age);
   }

   @Override
   public IItemStack getItem() {
      return NpcAPI.Instance().getIItemStack(this.entity.getItem());
   }

   @Override
   public void setItem(IItemStack item) {
      ItemStack stack = item == null ? ItemStack.EMPTY : item.getMCItemStack();
      this.entity.setItem(stack);
   }
}

package bincnpc.gun.compat.lr;

import bincnpc.gun.common.combat.CombatService;
import bincnpc.gun.throwing.ThrowAdapter;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import me.xjqsh.lrtactical.api.LrTacticalAPI;
import me.xjqsh.lrtactical.api.item.IThrowable;
import me.xjqsh.lrtactical.entity.GrenadeEntity;
import me.xjqsh.lrtactical.entity.ThrowableItemEntity;
import me.xjqsh.lrtactical.item.index.ThrowableIndex;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import noppes.npcs.entity.EntityNPCInterface;

public final class LrThrowAdapter implements ThrowAdapter {
   @Override
   public boolean matches(ItemStack item) {
      return item != null
         && !item.isEmpty()
         && item.getItem() instanceof IThrowable throwable
         && throwable.getThrowableIndex(item)
            .filter(
               index -> index.getData() != null
                  && index.getData().getEntityData() != null
                  && index.getType() != null
                  && index.getType().factory() != null
                  && index.getId() != null
            )
            .isPresent();
   }

   @Override
   public List<ItemStack> catalogue() {
      Collection<ThrowableIndex<?, ?>> indexes = LrTacticalAPI.getThrowableIndexes();
      return indexes == null
         ? List.of()
         : indexes.stream()
            .filter(index -> index != null && index.getId() != null && index.getData() != null && index.getBaseItem() != null)
            .limit(4096L)
            .sorted(Comparator.comparing(index -> index.getId().toString()))
            .map(index -> index.createItemStack())
            .filter(this::matches)
            .<ItemStack>map(ItemStack::copy)
            .toList();
   }

   @Override
   public Projectile create(ServerLevel level, EntityNPCInterface owner, ItemStack item) {
      if (level != null && owner != null && owner.level() == level && CombatService.serverThread(owner) && CombatService.validNpc(owner) && this.matches(item)) {
         ThrowableIndex<?, ?> index = (ThrowableIndex<?, ?>)((IThrowable)item.getItem()).getThrowableIndex(item).orElse(null);
         return index == null ? null : index.createEntity(item.copyWithCount(1), owner);
      } else {
         return null;
      }
   }

   @Override
   public ThrowAdapter.Profile profile(Projectile projectile) {
      if (projectile instanceof ThrowableItemEntity item && this.matches(item.getItem())) {
         ThrowableIndex<?, ?> index = (ThrowableIndex<?, ?>)((IThrowable)item.getItem().getItem()).getThrowableIndex(item.getItem()).orElse(null);
         if (index != null && index.getData() != null) {
            double speed = index.getData().getInitialSpeed();
            return new ThrowAdapter.Profile(
               speed,
               item.getGravity(),
               0.99,
               Math.min(2.0, item.getBbWidth() * 0.5),
               item instanceof GrenadeEntity grenade ? Math.max(0.0F, grenade.getRadius()) : 4.5,
               item.getLife() >= 0 ? Math.max(1, Math.min(1200, item.getLife())) : 600,
               false
            );
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   @Override
   public void detonate(Projectile projectile) {
      if (projectile instanceof ThrowableItemEntity item && !item.isRemoved() && item.level() instanceof ServerLevel level && level.getServer().isSameThread()) {
         item.onDeath(null);
      }
   }
}

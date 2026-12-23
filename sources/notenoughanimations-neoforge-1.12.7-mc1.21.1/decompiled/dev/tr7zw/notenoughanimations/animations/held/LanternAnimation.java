package dev.tr7zw.notenoughanimations.animations.held;

import dev.tr7zw.notenoughanimations.api.HeldAnimation;
import dev.tr7zw.notenoughanimations.util.AnimationUtil;
import dev.tr7zw.notenoughanimations.versionless.NEABaseMod;
import dev.tr7zw.notenoughanimations.versionless.animations.DataHolder;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.Vec3;

public class LanternAnimation implements DataHolder<LanternAnimation.HeldItemState>, HeldAnimation {
   private Set<Item> lanternItems = new HashSet<>();

   @Override
   public void onLoad() {
      this.lanternItems.clear();
      this.lanternItems.addAll(AnimationUtil.parseItemList(NEABaseMod.config.lanternItems));
   }

   @Override
   public boolean applyAnimation(HeldAnimation.HeldAnimationData data) {
      return false;
   }

   public static class HeldItemState {
      public int lanternLastTick = 0;
      public Vec3 lanternPos;
      public Vec3 lanternVelocity = Vec3.ZERO;
      public Vec3 lastLanternVelocity = Vec3.ZERO;

      public HeldItemState(LivingEntity entity) {
         this.lanternLastTick = entity.tickCount;
         this.lanternPos = new Vec3(entity.getX(), entity.getY(), entity.getZ());
      }
   }
}

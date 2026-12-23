package com.raiiiden.packengine.event;

import com.raiiiden.packengine.runtime.BoneFollow;
import com.raiiiden.packengine.runtime.Hitboxes;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public record HitboxEvent(
   float damage,
   double length,
   double width,
   double height,
   double offset,
   float sweep,
   int maxTargets,
   float knockback,
   List<AnimationEvent> onHit,
   List<AnimationEvent> onMiss,
   int duration,
   BoneFollow follow,
   boolean vanillaDamage,
   ResourceLocation damageType,
   HitboxEvent.TargetFilter targets,
   boolean hitPlayers,
   ResourceLocation particle,
   int particleCount,
   float[] cameraKick
) implements UseAction {
   @Override
   public void execute(Player user, LivingEntity ignored, ItemStack stack) {
      Hitboxes.start(user, this, stack, EventRunner.activeAnimation(), EventRunner.activeElapsed());
   }

   public double radius() {
      return Math.max(this.width, this.height) / 2.0;
   }

   public record TargetFilter(
      List<ResourceLocation> includeIds, List<TagKey<EntityType<?>>> includeTags, List<ResourceLocation> excludeIds, List<TagKey<EntityType<?>>> excludeTags
   ) {
      public static final HitboxEvent.TargetFilter ANY = new HitboxEvent.TargetFilter(List.of(), List.of(), List.of(), List.of());

      public boolean allows(Entity entity) {
         return matches(entity, this.excludeIds, this.excludeTags)
            ? false
            : this.includeIds.isEmpty() && this.includeTags.isEmpty() || matches(entity, this.includeIds, this.includeTags);
      }

      private static boolean matches(Entity entity, List<ResourceLocation> ids, List<TagKey<EntityType<?>>> tags) {
         if (!ids.isEmpty() && ids.contains(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()))) {
            return true;
         }

         for (TagKey<EntityType<?>> tag : tags) {
            if (entity.getType().is(tag)) {
               return true;
            }
         }

         return false;
      }
   }
}

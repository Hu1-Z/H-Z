package com.raiiiden.packengine.client.armor;

import com.mojang.blaze3d.Blaze3D;
import com.raiiiden.packengine.api.PackEngineArmorClientApi;
import com.raiiiden.packengine.client.geo.GeoAssets;
import com.raiiiden.packengine.common.armor.PackEngineArmorItem;
import com.raiiiden.packengine.engine.anim.AnimController;
import com.raiiiden.packengine.engine.anim.AnimInstance;
import com.raiiiden.packengine.engine.anim.AnimSequence;
import com.raiiiden.packengine.engine.geo.GeoModel;
import com.raiiiden.packengine.pack.definition.ArmorDefinition;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public final class ArmorAnimations {
   private static final int PRUNE_INTERVAL_TICKS = 100;
   private static final Map<ArmorAnimations.Key, ArmorAnimations.Entry> ENTRIES = new HashMap<>();
   private static int ticksToPrune = 100;

   private ArmorAnimations() {
   }

   @Nullable
   static AnimInstance animate(PackEngineArmorItem item, ItemStack stack, LivingEntity entity, GeoModel model) {
      ArmorDefinition definition = item.definition();
      if (definition.animation() == null) {
         return null;
      }

      ArmorAnimations.Entry entry = ENTRIES.computeIfAbsent(new ArmorAnimations.Key(item, entity.getId()), key -> new ArmorAnimations.Entry(item));
      entry.stack = stack;
      entry.entity = entity;
      Minecraft mc = Minecraft.getInstance();
      entry.instance
         .animate(
            model, GeoAssets.animations(definition.animation())::get, Blaze3D.getTime() * 20.0, mc.getTimer().getGameTimeDeltaPartialTick(true), mc.isPaused()
         );
      return entry.instance;
   }

   public static void tick() {
      if (--ticksToPrune <= 0) {
         ticksToPrune = 100;
         ClientLevel level = Minecraft.getInstance().level;
         if (level != null) {
            Iterator<ArmorAnimations.Key> it = ENTRIES.keySet().iterator();

            while (it.hasNext()) {
               ArmorAnimations.Entry entry = ENTRIES.get(it.next());
               if (entry.entity == null || entry.entity.isRemoved() || level.getEntity(entry.entity.getId()) != entry.entity) {
                  it.remove();
               }
            }
         }
      }
   }

   public static void clear() {
      ENTRIES.clear();
   }

   private static final class Entry {
      private final ArmorDefinition definition;
      private final AnimInstance instance;
      private final Map<String, AnimSequence> held = new HashMap<>();
      private final AnimSequence idle;
      private ItemStack stack = ItemStack.EMPTY;
      @Nullable
      private LivingEntity entity;

      private Entry(PackEngineArmorItem item) {
         this.definition = item.definition();
         this.idle = this.definition.idleAnimation().isBlank() ? null : AnimSequence.begin().thenLoop(this.definition.idleAnimation());
         this.instance = new AnimInstance(new AnimController(0, this::pick));
      }

      private boolean pick(AnimController controller) {
         for (ArmorRenderHook hook : PackEngineArmorClientApi.renderHooks()) {
            String name = hook.heldAnimation(this.definition, this.stack, this.entity);
            if (name != null && !name.isBlank()) {
               controller.setAnimation(this.held.computeIfAbsent(name, n -> AnimSequence.begin().thenPlayAndHold(n)));
               return true;
            }
         }

         if (this.idle == null) {
            return false;
         }

         controller.setAnimation(this.idle);
         return true;
      }
   }

   private record Key(PackEngineArmorItem item, int holder) {
   }
}

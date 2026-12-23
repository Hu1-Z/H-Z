package com.raiiiden.packengine.client.anim;

import com.mojang.blaze3d.Blaze3D;
import com.raiiiden.packengine.client.MeleeFeedback;
import com.raiiiden.packengine.client.geo.GeoAssets;
import com.raiiiden.packengine.common.item.PackEngineItem;
import com.raiiiden.packengine.engine.anim.AnimController;
import com.raiiiden.packengine.engine.anim.AnimInstance;
import com.raiiiden.packengine.engine.anim.AnimationClip;
import com.raiiiden.packengine.engine.geo.GeoModel;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.jetbrains.annotations.Nullable;

public final class ItemAnimations {
   public static final String RIG_TAG = "PackEngineRig";
   private static final int PRUNE_INTERVAL_TICKS = 100;
   private static final Map<ItemAnimations.Key, ItemAnimations.Entry> ENTRIES = new HashMap<>();
   private static int ticksToPrune = 100;

   private ItemAnimations() {
   }

   public static ItemAnimations.Entry forRender(PackEngineItem item, ItemStack stack) {
      String rig = rigKey(stack);
      if (rig != null) {
         return rig(item, rig);
      }

      int holder = RenderHolder.current();
      if (holder == Integer.MIN_VALUE) {
         holder = localPlayerId();
      }

      return holder(item, holder);
   }

   public static ItemAnimations.Entry holder(PackEngineItem item, int entityId) {
      return ENTRIES.computeIfAbsent(new ItemAnimations.Key(item, entityId, null), key -> new ItemAnimations.Entry(item, entityId));
   }

   public static ItemAnimations.Entry rig(PackEngineItem item, String rig) {
      return ENTRIES.computeIfAbsent(new ItemAnimations.Key(item, Integer.MIN_VALUE, rig), key -> new ItemAnimations.Entry(item, Integer.MIN_VALUE));
   }

   public static void forgetRig(PackEngineItem item, String rig) {
      ENTRIES.remove(new ItemAnimations.Key(item, Integer.MIN_VALUE, rig));
   }

   public static void trigger(int entityId, PackEngineItem item, String triggerKey) {
      holder(item, entityId).controller().tryTriggerAnimation(triggerKey);
   }

   public static void stop(int entityId, PackEngineItem item, String triggerKey) {
      ItemAnimations.Entry entry = ENTRIES.get(new ItemAnimations.Key(item, entityId, null));
      if (entry != null) {
         entry.controller().stopTriggeredAnimation(triggerKey);
      }
   }

   @Nullable
   public static String rigKey(ItemStack stack) {
      CustomData data = (CustomData)stack.get(DataComponents.CUSTOM_DATA);
      if (data == null) {
         return null;
      }

      CompoundTag tag = data.getUnsafe();
      return tag.contains("PackEngineRig", 8) ? tag.getString("PackEngineRig") : null;
   }

   public static int localPlayerId() {
      Minecraft mc = Minecraft.getInstance();
      return mc.player == null ? Integer.MIN_VALUE : mc.player.getId();
   }

   public static void tick() {
      if (--ticksToPrune <= 0) {
         ticksToPrune = 100;
         ClientLevel level = Minecraft.getInstance().level;
         if (level != null) {
            int local = localPlayerId();
            Iterator<ItemAnimations.Key> it = ENTRIES.keySet().iterator();

            while (it.hasNext()) {
               ItemAnimations.Key key = it.next();
               if (key.rig() == null && key.holder() != local && level.getEntity(key.holder()) == null) {
                  it.remove();
               }
            }

            ThirdPersonAnimations.prune(level);
            ThirdPersonArms.prune(level);
         }
      }
   }

   public static void clear() {
      ENTRIES.clear();
      ThirdPersonAnimations.clear();
      ThirdPersonArms.clear();
      RenderHolder.clear();
   }

   public static final class Entry {
      private final PackEngineItem item;
      private final AnimInstance instance;
      private final int holder;
      private ItemStack stack = ItemStack.EMPTY;

      private Entry(PackEngineItem item, int holder) {
         this.item = item;
         this.holder = holder;
         this.instance = new AnimInstance(item.createController(() -> this.stack));
      }

      public AnimInstance instance() {
         return this.instance;
      }

      public AnimController controller() {
         return this.instance.controller();
      }

      @Nullable
      public AnimInstance animate(ItemStack stack) {
         GeoModel model = GeoAssets.model(this.item.getDefinition().model());
         if (model == null) {
            return null;
         }

         this.stack = stack;
         Map<String, AnimationClip> clips = GeoAssets.animations(this.item.getDefinition().animation());
         Minecraft mc = Minecraft.getInstance();
         double now = Blaze3D.getTime() * 20.0;
         if (this.holder != Integer.MIN_VALUE && mc.player != null && this.holder == mc.player.getId()) {
            now = MeleeFeedback.animationClock(now);
         }

         this.instance.animate(model, clips::get, now, mc.getTimer().getGameTimeDeltaPartialTick(true), mc.isPaused());
         return this.instance;
      }
   }

   private record Key(PackEngineItem item, int holder, @Nullable String rig) {
   }
}

package com.raiiiden.fracturepoint.client.hand;

import com.raiiiden.fracturepoint.client.gui.VisionFade;
import com.raiiiden.fracturepoint.client.render.WornGoggleFlip;
import com.raiiiden.fracturepoint.gear.GoggleMount;
import com.raiiiden.fracturepoint.gear.Visor;
import com.raiiiden.fracturepoint.pack.ArmorDefinition;
import com.raiiiden.fracturepoint.pack.GoggleDefinition;
import com.raiiiden.packengine.client.anim.ThirdPersonAnimations;
import com.raiiiden.packengine.common.item.PackEngineItem;
import com.raiiiden.packengine.pack.definition.ExtraAnimation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public final class VisorAnimations {
   private VisorAnimations() {
   }

   public static void start(int entityId, boolean open, int toggleTick) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.level != null) {
         if (minecraft.level.getEntity(entityId) instanceof LivingEntity wearer) {
            ItemStack helmet = wearer.getItemBySlot(EquipmentSlot.HEAD);
            ArmorDefinition.Toggle toggle = Visor.toggle(helmet);
            if (toggle != null) {
               LocalPlayer player = minecraft.player;
               boolean local = player != null && player.getId() == entityId;
               GoggleDefinition goggles = GoggleMount.hasGoggles(helmet) ? GoggleMount.gogglesDefinition(helmet) : null;
               ResourceLocation handId = goggles != null && goggles.handItem() != null && toggle.handItem() != null ? goggles.handItem() : toggle.handItem();
               if (handId != null && BuiltInRegistries.ITEM.get(handId) instanceof PackEngineItem hand) {
                  String clip = open ? toggle.handOpenAnimation() : toggle.handCloseAnimation();
                  ThirdPersonAnimations.play(entityId, hand, clip);
                  if (goggles != null && handId.equals(goggles.handItem())) {
                     WornGoggleFlip.start(entityId, clip);
                  }

                  ExtraAnimation extra = hand.getDefinition().extraAnimation(clip);
                  if (local && extra != null) {
                     PhantomHand.start(new ItemStack(hand), clip, extra.duration());
                  }
               }

               if (local && GoggleMount.hasGoggles(helmet)) {
                  VisionFade.schedule(toggleTick);
               }
            }
         }
      }
   }
}

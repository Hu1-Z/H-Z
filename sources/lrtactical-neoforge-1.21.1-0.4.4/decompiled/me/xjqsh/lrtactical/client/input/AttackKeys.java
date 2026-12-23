package me.xjqsh.lrtactical.client.input;

import com.mojang.blaze3d.platform.InputConstants.Type;
import com.tacz.guns.client.renderer.item.AnimateGeoItemRenderer;
import me.xjqsh.lrtactical.api.melee.MeleeAction;
import me.xjqsh.lrtactical.capability.CombatProperties;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent.Pre;
import net.neoforged.neoforge.client.event.InputEvent.MouseButton.Post;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyModifier;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(Dist.CLIENT)
public class AttackKeys {
   public static final KeyMapping NORMAL_ATTACK = new KeyMapping(
      "key.lrtactical.normal_attack.desc", KeyConflictContext.IN_GAME, KeyModifier.NONE, Type.MOUSE, 0, "key.category.lrtactical"
   );
   public static final KeyMapping SPECIAL_ATTACK = new KeyMapping(
      "key.lrtactical.sp_attack.desc", KeyConflictContext.IN_GAME, KeyModifier.NONE, Type.MOUSE, 1, "key.category.lrtactical"
   );

   @SubscribeEvent
   public static void tick(Pre event) {
      Minecraft mc = Minecraft.getInstance();
      LocalPlayer player = mc.player;
      if (player != null && !player.isSpectator() && mc.gameMode != null) {
         ItemStack stack = player.getMainHandItem();
         if (NORMAL_ATTACK.isDown()) {
            CombatProperties.get(player).ifPresent(combatProperties -> {
               if (combatProperties.getCoolDownTick() <= 0) {
                  if (combatProperties.preAttack(MeleeAction.LEFT, player.getEyePosition(), player.getLookAngle())) {
                     mc.gameMode.ensureHasSentCarriedItem();
                     if (IClientItemExtensions.of(stack).getCustomRenderer() instanceof AnimateGeoItemRenderer<?, ?> renderer) {
                        renderer.triggerAnimation(stack, "attack_left");
                        player.swing(InteractionHand.MAIN_HAND);
                     }
                  }
               }
            });
         }
      }
   }

   @SubscribeEvent
   public static void onNormalAttack(Post event) {
      Minecraft mc = Minecraft.getInstance();
      LocalPlayer player = mc.player;
      if (player != null && !player.isSpectator() && mc.gameMode != null) {
         ItemStack stack = player.getMainHandItem();

         while (NORMAL_ATTACK.consumeClick()) {
            CombatProperties.get(player).ifPresent(combatProperties -> {
               if (combatProperties.preAttack(MeleeAction.LEFT, player.getEyePosition(), player.getLookAngle())) {
                  mc.gameMode.ensureHasSentCarriedItem();
                  if (IClientItemExtensions.of(stack).getCustomRenderer() instanceof AnimateGeoItemRenderer<?, ?> renderer) {
                     renderer.triggerAnimation(stack, "attack_left");
                     player.swing(InteractionHand.MAIN_HAND);
                  }
               }
            });
         }
      }
   }

   @SubscribeEvent
   public static void onSpAttack(Post event) {
      Minecraft mc = Minecraft.getInstance();
      LocalPlayer player = mc.player;
      if (player != null && !player.isSpectator() && mc.gameMode != null) {
         ItemStack stack = player.getMainHandItem();

         while (SPECIAL_ATTACK.consumeClick()) {
            if (!LrInteractKey.handlesBinding(mc, SPECIAL_ATTACK)) {
               CombatProperties.get(player).ifPresent(combatProperties -> {
                  if (combatProperties.preAttack(MeleeAction.RIGHT, player.getEyePosition(), player.getLookAngle())) {
                     mc.gameMode.ensureHasSentCarriedItem();
                     if (IClientItemExtensions.of(stack).getCustomRenderer() instanceof AnimateGeoItemRenderer<?, ?> renderer) {
                        renderer.triggerAnimation(stack, "attack_right");
                        player.swing(InteractionHand.MAIN_HAND);
                     }
                  }
               });
            }
         }
      }
   }
}

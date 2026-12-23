package com.raiiiden.packengine.common.item;

import com.raiiiden.packengine.engine.anim.AnimController;
import com.raiiiden.packengine.engine.anim.AnimSequence;
import com.raiiiden.packengine.pack.definition.ExtraAnimation;
import com.raiiiden.packengine.pack.definition.ItemDefinition;
import com.raiiiden.packengine.runtime.ItemAnimationSync;
import com.raiiiden.packengine.runtime.PackEngineSounds;
import com.raiiiden.packengine.runtime.SoundGroup;
import com.raiiiden.packengine.runtime.UseTracker;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class PackEngineItem extends Item {
   public static final String CONTROLLER_NAME = "controller";
   private final ItemDefinition definition;

   public PackEngineItem(ItemDefinition definition) {
      super(buildProperties(definition));
      this.definition = definition;
   }

   private static Properties buildProperties(ItemDefinition definition) {
      Properties props = new Properties();
      if (definition.useMode() == UseMode.MULTIPLE && definition.uses() > 1) {
         props.durability(definition.uses());
      } else if (definition.melee() != null && definition.melee().durability() > 0) {
         props.durability(definition.melee().durability());
      } else {
         props.stacksTo(Math.max(1, definition.stackSize()));
      }

      return props;
   }

   public AnimController createController(Supplier<ItemStack> renderedStack) {
      boolean restLoops = !this.definition.idleAnimations().isEmpty();
      List<String> restNames = restLoops ? this.definition.idleAnimations() : this.definition.equipAnimations();
      List<AnimSequence> restStages = new ArrayList<>(restNames.size());

      for (String name : restNames) {
         restStages.add(restLoops ? AnimSequence.begin().thenLoop(name) : AnimSequence.begin().thenPlay(name));
      }

      AnimController controller = new AnimController(0, c -> {
         if (!restStages.isEmpty()) {
            int stage = this.definition.stageIndexIn(restStages, renderedStack.get().getDamageValue());
            c.setAnimation(restStages.get(stage));
         }

         return true;
      });
      boolean returnToEquip = this.definition.useReturnsToEquip() && !this.definition.equipAnimations().isEmpty();
      List<String> useAnimations = this.definition.useAnimations();

      for (int i = 0; i < useAnimations.size(); i++) {
         String anim = useAnimations.get(i);
         if (anim != null && !anim.isBlank()) {
            AnimSequence useChain = AnimSequence.begin().thenPlay(anim);
            if (returnToEquip) {
               useChain = useChain.thenPlay(clampedStage(this.definition.equipAnimations(), i));
            }

            controller.triggerable(triggerKey("use", i), useChain);
         }
      }

      registerStageTriggers(controller, "equip", this.definition.equipAnimations());
      registerStageTriggers(controller, "unequip", this.definition.unequipAnimations());

      for (ExtraAnimation extra : this.definition.extraAnimations().values()) {
         controller.triggerable(extraTriggerKey(extra.name()), AnimSequence.begin().thenPlay(extra.animation()));
      }

      return controller;
   }

   private static void registerStageTriggers(AnimController controller, String base, List<String> animations) {
      for (int i = 0; i < animations.size(); i++) {
         String anim = animations.get(i);
         if (anim != null && !anim.isBlank()) {
            controller.triggerable(triggerKey(base, i), AnimSequence.begin().thenPlay(anim));
         }
      }
   }

   private static String clampedStage(List<String> animations, int index) {
      return animations.get(Math.min(index, animations.size() - 1));
   }

   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      return this.startUse(level, player, hand, null);
   }

   private InteractionResultHolder<ItemStack> startUse(Level level, Player player, InteractionHand hand, LivingEntity interactedTarget) {
      ItemStack stack = player.getItemInHand(hand);
      if (this.definition.type() != ItemType.CONSUMABLE && this.definition.type() != ItemType.DEVICE) {
         return super.use(level, player, hand);
      }

      if (!this.definition.requirements().test(player)) {
         Component failure = this.definition.requirements().failureComponent();
         if (!level.isClientSide && failure != null) {
            player.displayClientMessage(failure, true);
         }

         return InteractionResultHolder.fail(stack);
      } else {
         if (!level.isClientSide && !UseTracker.canStart(player, this)) {
            return InteractionResultHolder.fail(stack);
         }

         if (!level.isClientSide) {
            int animIndex = this.selectUseAnimationIndex(stack);
            String triggerName = null;
            String animationName = "";
            if (animIndex >= 0) {
               triggerName = triggerKey("use", animIndex);
               animationName = this.definition.useAnimations().get(animIndex);

               for (int i = 0; i < this.definition.useAnimationCount(); i++) {
                  ItemAnimationSync.stop(player, this, triggerKey("use", i));
               }

               ItemAnimationSync.trigger(player, this, triggerName);
               PackEngineSounds.stop(player, SoundGroup.USE);
               PackEngineSounds.play(player, this.definition.sound("use"), SoundGroup.USE);
            }

            UseTracker.schedule(player, hand, this, this.definition.durationFor(animIndex), triggerName, animationName, interactedTarget);
         }

         return InteractionResultHolder.consume(stack);
      }
   }

   public InteractionResult useOn(UseOnContext context) {
      return this.definition.alwaysUse() && context.getPlayer() != null
         ? this.use(context.getLevel(), context.getPlayer(), context.getHand()).getResult()
         : super.useOn(context);
   }

   public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
      return !this.definition.alwaysUse()
         ? super.interactLivingEntity(stack, player, target, hand)
         : this.startUse(player.level(), player, hand, target).getResult();
   }

   private int selectUseAnimationIndex(ItemStack stack) {
      int count = this.definition.useAnimationCount();
      if (count <= 1) {
         return count - 1;
      } else {
         return this.definition.useOrder() == UseOrder.RANDOM
            ? ThreadLocalRandom.current().nextInt(count)
            : this.definition.animationIndexFor(stack.getDamageValue(), count);
      }
   }

   private static String triggerKey(String base, int index) {
      return index == 0 ? base : base + "_" + (index + 1);
   }

   public static String extraTriggerKey(String name) {
      return "extra_" + name;
   }

   public String equipTriggerKey(ItemStack stack) {
      return this.stageTriggerKey("equip", this.definition.equipAnimations(), stack);
   }

   public String unequipTriggerKey(ItemStack stack) {
      return this.stageTriggerKey("unequip", this.definition.unequipAnimations(), stack);
   }

   private String stageTriggerKey(String base, List<String> animations, ItemStack stack) {
      int index = this.definition.stageIndexIn(animations, stack.getDamageValue());
      return index < 0 ? null : triggerKey(base, index);
   }

   public Component getName(ItemStack stack) {
      return this.definition.translationKey().isBlank()
         ? Component.literal(this.definition.displayName())
         : Component.translatable(this.definition.translationKey());
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
      super.appendHoverText(stack, context, tooltip, flag);

      for (String line : this.definition.lore()) {
         tooltip.add(Component.literal(line).withStyle(ChatFormatting.GRAY));
      }

      for (String key : this.definition.loreTranslationKeys()) {
         tooltip.add(Component.translatable(key).withStyle(ChatFormatting.GRAY));
      }
   }

   public ItemDefinition getDefinition() {
      return this.definition;
   }
}

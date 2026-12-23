package net.mehvahdjukaar.supplementaries.common.items;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.mehvahdjukaar.moonlight.api.item.IFirstPersonAnimationProvider;
import net.mehvahdjukaar.moonlight.api.item.IThirdPersonAnimationProvider;
import net.mehvahdjukaar.moonlight.api.util.math.MthUtils;
import net.mehvahdjukaar.supplementaries.common.utils.VibeChecker;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.mehvahdjukaar.supplementaries.integration.FlanCompat;
import net.mehvahdjukaar.supplementaries.reg.ModComponents;
import net.mehvahdjukaar.supplementaries.reg.ModEnchantments;
import net.mehvahdjukaar.supplementaries.reg.ModParticles;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.mehvahdjukaar.supplementaries.reg.ModSounds;
import net.minecraft.client.model.AnimationUtils;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class BubbleBlowerItem extends Item implements IThirdPersonAnimationProvider, IFirstPersonAnimationProvider {
   public BubbleBlowerItem(Properties properties) {
      super(properties);
   }

   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      VibeChecker.assertSameLevel(level, player);
      ItemStack itemstack = player.getItemInHand(hand);
      int charges = this.getCharges(itemstack);
      if (charges > 0) {
         if (EnchantmentHelper.has(itemstack, ModEnchantments.SPAWN_BUBBLE_BLOCK.get())) {
            return this.deployBubbleBlock(itemstack, level, player, hand);
         }

         player.startUsingItem(hand);
         return InteractionResultHolder.consume(itemstack);
      } else {
         return InteractionResultHolder.fail(itemstack);
      }
   }

   private InteractionResultHolder<ItemStack> deployBubbleBlock(ItemStack stack, Level level, Player player, InteractionHand hand) {
      double reachDistance = player.getAttributeBaseValue(Attributes.BLOCK_INTERACTION_RANGE);
      if (!player.isCreative()) {
         reachDistance = Math.min(2.0, reachDistance);
      }

      if (player.pick(reachDistance, 1.0F, true) instanceof BlockHitResult hitResult) {
         BlockPos pos = hitResult.getBlockPos();
         BlockState first = level.getBlockState(pos);
         if (!first.canBeReplaced()) {
            pos = pos.relative(hitResult.getDirection());
         }

         first = level.getBlockState(pos);
         if (first.canBeReplaced()) {
            if (level.mayInteract(player, pos) && player.mayUseItemAt(pos, hitResult.getDirection(), stack)) {
               if (CompatHandler.FLAN && !FlanCompat.canPlace(player, pos)) {
                  return InteractionResultHolder.fail(stack);
               }

               BlockState bubble = ModRegistry.BUBBLE_BLOCK.get().defaultBlockState();
               level.setBlockAndUpdate(pos, bubble);
               SoundType soundtype = bubble.getSoundType();
               level.playSound(player, pos, soundtype.getPlaceSound(), SoundSource.BLOCKS, (soundtype.getVolume() + 1.0F) / 2.0F, soundtype.getPitch() * 0.8F);
               if (!player.getAbilities().instabuild) {
                  int charges = this.getCharges(stack);
                  stack.set(ModComponents.CHARGES.get(), Math.clamp(charges - CommonConfigs.Tools.BUBBLE_BLOWER_COST.get(), 0, this.getMaxCharges(stack)));
               }

               return InteractionResultHolder.success(stack);
            }

            return InteractionResultHolder.fail(stack);
         }
      }

      return InteractionResultHolder.pass(stack);
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
      super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
      int charges = this.getCharges(stack);
      if (charges != 0) {
         tooltipComponents.add(Component.translatable("message.supplementaries.bubble_blower_tooltip", new Object[]{charges, this.getMaxCharges(stack)}));
      }
   }

   public int getUseDuration(ItemStack itemStack, LivingEntity livingEntity) {
      return 72000;
   }

   public boolean isBarVisible(ItemStack stack) {
      return this.getCharges(stack) > 0;
   }

   private int getCharges(ItemStack stack) {
      return (Integer)stack.getOrDefault(ModComponents.CHARGES.get(), 0);
   }

   private int getMaxCharges(ItemStack stack) {
      return (Integer)stack.getOrDefault(ModComponents.MAX_CHARGES.get(), 0);
   }

   public int getEnchantmentValue() {
      return 0;
   }

   public boolean isEnchantable(ItemStack stack) {
      return true;
   }

   public int getBarColor(ItemStack stack) {
      return 15246564;
   }

   public int getBarWidth(ItemStack stack) {
      int charges = this.getCharges(stack);
      return Mth.clamp(Math.round(charges * 13.0F / this.getMaxCharges(stack)), 0, 13);
   }

   public boolean canApplyAtEnchantingTable(ItemStack stack, Enchantment enchantment) {
      return false;
   }

   public boolean allowComponentsUpdateAnimation(Player player, InteractionHand hand, ItemStack oldStack, ItemStack newStack) {
      int oldCharges = this.getCharges(oldStack);
      int newCharges = this.getCharges(newStack);
      return oldCharges == newCharges;
   }

   public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
      if (slotChanged) {
         return true;
      }

      int oldCharges = this.getCharges(oldStack);
      int newCharges = this.getCharges(newStack);
      return oldCharges != newCharges ? false : !oldStack.equals(newStack);
   }

   public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingUseDuration) {
      int charges = this.getCharges(stack);
      int newCharges = charges - 1;
      if (newCharges < 0) {
         entity.stopUsingItem();
      } else {
         if (!(entity instanceof Player player && player.getAbilities().instabuild)) {
            stack.set(ModComponents.CHARGES.get(), newCharges);
         }

         int soundLength = 4;
         if (remainingUseDuration % soundLength == 0) {
            Player p = entity instanceof Player pl ? pl : null;
            level.playSound(p, entity, ModSounds.BUBBLE_BLOW.get(), entity.getSoundSource(), 1.0F, MthUtils.nextWeighted(level.random, 0.2F) + 0.95F);
         }

         if (level.isClientSide) {
            Vec3 v = entity.getViewVector(0.0F).normalize();
            double x = entity.getX() + v.x;
            double y = entity.getEyeY() + v.y - 0.12;
            double z = entity.getZ() + v.z;
            RandomSource r = entity.getRandom();
            v = v.scale(0.1 + r.nextFloat() * 0.1F);
            double dx = v.x + (0.5 - r.nextFloat()) * 0.08;
            double dy = v.y + (0.5 - r.nextFloat()) * 0.04;
            double dz = v.z + (0.5 - r.nextFloat()) * 0.08;
            level.addParticle((ParticleOptions)ModParticles.SUDS_PARTICLE.get(), x, y, z, dx, dy, dz);
         } else if (remainingUseDuration % 10 == 0) {
            level.gameEvent(entity, GameEvent.INSTRUMENT_PLAY, entity.position());
         }
      }
   }

   public UseAnim getUseAnimation(ItemStack stack) {
      return UseAnim.NONE;
   }

   public <T extends LivingEntity> boolean poseLeftArm(ItemStack stack, HumanoidModel<T> model, T entity, HumanoidArm mainHand) {
      if (entity.getUseItemRemainingTicks() > 0 && entity.getUseItem().getItem() == this) {
         this.animateHands(model, entity, true);
         return true;
      } else {
         return false;
      }
   }

   public <T extends LivingEntity> boolean poseRightArm(ItemStack stack, HumanoidModel<T> model, T entity, HumanoidArm mainHand) {
      if (entity.getUseItemRemainingTicks() > 0 && entity.getUseItem().getItem() == this) {
         this.animateHands(model, entity, false);
         return true;
      } else {
         return false;
      }
   }

   public <T extends LivingEntity> void animateHands(HumanoidModel<T> model, T entity, boolean leftHand) {
      ModelPart mainHand = leftHand ? model.leftArm : model.rightArm;
      int dir = leftHand ? -1 : 1;
      float cr = entity.isCrouching() ? 0.3F : 0.0F;
      float headXRot = MthUtils.wrapRad(model.head.xRot);
      float headYRot = MthUtils.wrapRad(model.head.yRot);
      float pitch = Mth.clamp(headXRot, -1.6F, 0.8F) + 0.55F;
      mainHand.xRot = (float)(pitch - cr - (Math.PI / 2)) - dir * 0.3F * headYRot;
      float yaw = 0.7F * dir;
      mainHand.yRot = Mth.clamp(-yaw * Mth.cos(pitch) + headYRot, -1.1F, 1.1F);
      mainHand.zRot = -yaw * Mth.sin(pitch);
      AnimationUtils.bobModelPart(mainHand, entity.tickCount, -dir);
   }

   public void animateItemFirstPerson(
      Player player, ItemStack stack, InteractionHand hand, HumanoidArm humanoidArm, PoseStack poseStack, float partialTicks, float v1, float v2, float v3
   ) {
      if (player.isUsingItem() && player.getUseItemRemainingTicks() > 0 && player.getUsedItemHand() == hand) {
         float timeLeft = stack.getUseDuration(player) - (player.getUseItemRemainingTicks() - partialTicks + 1.0F);
         float f12 = 1.0F;
         if (f12 > 0.1F) {
            float f15 = Mth.sin((timeLeft - 0.1F) * 1.3F);
            float f18 = f12 - 0.1F;
            float f20 = f15 * f18;
            poseStack.translate(0.0F, f20 * 0.004F, 0.0F);
         }

         poseStack.translate(0.0F, 0.0F, f12 * 0.04F);
         poseStack.scale(1.0F, 1.0F, 1.0F + f12 * 0.2F);
      }
   }
}

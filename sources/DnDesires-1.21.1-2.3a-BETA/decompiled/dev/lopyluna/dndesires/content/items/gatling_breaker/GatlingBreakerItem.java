package dev.lopyluna.dndesires.content.items.gatling_breaker;

import com.simibubi.create.content.equipment.zapper.ShootableGadgetItemMethods;
import com.simibubi.create.content.equipment.zapper.ZapperBeamPacket;
import com.simibubi.create.foundation.item.CustomArmPoseItem;
import com.simibubi.create.foundation.item.render.SimpleCustomRenderer;
import java.util.List;
import java.util.function.Consumer;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.client.model.HumanoidModel.ArmPose;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.RegistryLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.component.Tool.Rule;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.common.util.FakePlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@ParametersAreNonnullByDefault
public class GatlingBreakerItem extends Item implements CustomArmPoseItem {
   RegistryLookup<Enchantment> enchantmentLookup = null;
   boolean shooting = false;
   int shotSpeed = 20;
   int tick = 0;
   int reloadTick = 0;

   public GatlingBreakerItem(Properties properties) {
      super(properties.durability(2000).component(DataComponents.TOOL, new Tool(List.of(Rule.deniesDrops(BlockTags.INCORRECT_FOR_NETHERITE_TOOL)), 1.0F, 1)));
   }

   @OnlyIn(Dist.CLIENT)
   public void initializeClient(Consumer<IClientItemExtensions> consumer) {
      consumer.accept(SimpleCustomRenderer.create(this, new GatlingBreakerRenderer()));
   }

   public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
      return repair.is(Items.NETHERITE_SCRAP) || super.isValidRepairItem(toRepair, repair);
   }

   @NotNull
   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
      if (!player.getCooldowns().isOnCooldown(this)) {
         player.startUsingItem(usedHand);
         if (player instanceof ServerPlayer serverPlayer) {
            this.breakBlock(level, serverPlayer, player.getItemInHand(usedHand), usedHand, usedHand == InteractionHand.MAIN_HAND);
         }
      }

      return super.use(level, player, usedHand);
   }

   public void onUseTick(Level level, LivingEntity livingEntity, ItemStack stack, int remainingUseDuration) {
      super.onUseTick(level, livingEntity, stack, remainingUseDuration);
      if (!level.isClientSide) {
         if (livingEntity instanceof ServerPlayer player && !(player instanceof FakePlayer)) {
            int speedEff = this.enchantmentLookup == null ? 1 : this.getSpeedEfficiency(stack) + 1;
            int max = 8 - speedEff;
            InteractionHand hand = livingEntity.getUsedItemHand();
            boolean isMain = hand == InteractionHand.MAIN_HAND;
            if (!this.shooting) {
               this.shooting = true;
               this.reloadTick = 0;
            }

            if (this.tick >= this.shotSpeed) {
               this.breakBlock(level, player, stack, hand, isMain);
               if (this.shotSpeed > max) {
                  this.shotSpeed -= speedEff;
               }

               if (this.shotSpeed < max) {
                  this.shotSpeed = max;
               }

               this.tick = 0;
            }

            this.tick++;
         }
      }
   }

   public int getSpeedEfficiency(ItemStack stack) {
      return stack.getEnchantmentLevel(this.enchantmentLookup.getOrThrow(Enchantments.EFFICIENCY));
   }

   public void breakBlock(Level level, ServerPlayer player, ItemStack stack, InteractionHand hand, boolean isMain) {
      Vec3 start = player.position().add(0.0, player.getEyeHeight(), 0.0);
      Vec3 range = player.getLookAngle().scale(this.getDefaultRange());
      BlockHitResult raytrace = level.clip(new ClipContext(start, start.add(range), Block.OUTLINE, Fluid.NONE, player));
      Vec3 barrelPos = ShootableGadgetItemMethods.getGunBarrelVec(player, isMain, new Vec3(0.35F, -0.1F, 1.0));
      ShootableGadgetItemMethods.sendPackets(player, b -> new ZapperBeamPacket(barrelPos, hand, b, raytrace.getLocation()));
      stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
      BlockPos pos = raytrace.getBlockPos();
      BlockState stateReplaced = level.getBlockState(pos);
      float hardness = stateReplaced.getDestroySpeed(level, pos);
      if (!stateReplaced.isAir() && level.isInWorldBounds(pos) && hardness != -1.0F && !(hardness > 50.0F)) {
         level.destroyBlock(pos, false);
         if (!stateReplaced.requiresCorrectToolForDrops() || !stateReplaced.is(BlockTags.INCORRECT_FOR_NETHERITE_TOOL)) {
            net.minecraft.world.level.block.Block.dropResources(stateReplaced, level, player.blockPosition(), level.getBlockEntity(pos), player, stack);
         }
      }
   }

   public void releaseUsing(ItemStack stack, Level level, LivingEntity livingEntity, int timeCharged) {
      super.releaseUsing(stack, level, livingEntity, timeCharged);
      if (livingEntity instanceof Player player) {
         player.getCooldowns().addCooldown(this, 20);
      }

      this.tick = 0;
      this.shooting = false;
   }

   public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
      super.inventoryTick(stack, level, entity, slotId, isSelected);
      if (!level.isClientSide) {
         if (this.enchantmentLookup == null) {
            this.enchantmentLookup = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
         }

         if (entity instanceof ServerPlayer player && !(player instanceof FakePlayer) && !this.shooting && 20 > this.shotSpeed) {
            if (this.reloadTick >= this.shotSpeed) {
               this.shotSpeed++;
               this.reloadTick = 0;
            }

            this.reloadTick++;
         }
      }
   }

   public int getUseDuration(ItemStack stack, LivingEntity entity) {
      return 72000;
   }

   @NotNull
   public UseAnim getUseAnimation(ItemStack stack) {
      return UseAnim.NONE;
   }

   @Nullable
   public ArmPose getArmPose(ItemStack stack, AbstractClientPlayer player, InteractionHand hand) {
      return !player.swinging ? ArmPose.CROSSBOW_HOLD : null;
   }

   public int getDefaultRange() {
      return 15;
   }

   public boolean canAttackBlock(BlockState state, Level world, BlockPos pos, Player player) {
      return false;
   }

   public int getEnchantmentValue(ItemStack stack) {
      return 15;
   }
}

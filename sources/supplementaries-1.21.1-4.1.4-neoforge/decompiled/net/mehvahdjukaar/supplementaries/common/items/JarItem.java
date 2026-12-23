package net.mehvahdjukaar.supplementaries.common.items;

import java.util.List;
import net.mehvahdjukaar.moonlight.api.fluids.FoodProvider;
import net.mehvahdjukaar.moonlight.api.fluids.SoftFluidTank;
import net.mehvahdjukaar.supplementaries.common.items.components.SoftFluidTankView;
import net.mehvahdjukaar.supplementaries.common.misc.mob_container.BucketHelper;
import net.mehvahdjukaar.supplementaries.common.utils.ItemsUtil;
import net.mehvahdjukaar.supplementaries.common.utils.MiscUtils;
import net.mehvahdjukaar.supplementaries.common.utils.VibeChecker;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.mehvahdjukaar.supplementaries.integration.QuarkCompat;
import net.mehvahdjukaar.supplementaries.reg.ModComponents;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.mehvahdjukaar.supplementaries.reg.ModSounds;
import net.mehvahdjukaar.supplementaries.reg.ModTags;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;

public class JarItem extends AbstractMobContainerItem {
   protected final MutableComponent HINT = Component.translatable("message.supplementaries.jar")
      .withStyle(ChatFormatting.ITALIC)
      .withStyle(ChatFormatting.GRAY);

   public JarItem(Block blockIn, Properties properties) {
      super(blockIn, properties, 0.625F, 0.875F, true);
   }

   @Override
   public boolean canItemCatch(Entity e) {
      EntityType<?> type = e.getType();
      return CommonConfigs.Functional.JAR_AUTO_DETECT.get() && this.canFitEntity(e) && !(e instanceof Monster)
         ? true
         : type.is(ModTags.JAR_CATCHABLE)
            || type.is(ModTags.JAR_BABY_CATCHABLE) && e instanceof LivingEntity le && le.isBaby()
            || this.isBoat(e)
            || BucketHelper.isModdedFish(e);
   }

   @Override
   public void playReleaseSound(Level world, Vec3 v) {
      world.playSound(null, v.x(), v.y(), v.z(), SoundEvents.CHICKEN_EGG, SoundSource.PLAYERS, 1.0F, 0.05F);
   }

   @Override
   public void playCatchSound(Player player) {
      player.playSound(ModSounds.JAR_PLACE.get(), 1.0F, 1.0F);
   }

   @Override
   public ItemStack saveEntityInItem(Entity entity, ItemStack currentStack, ItemStack bucket) {
      return this.isBoat(entity) ? new ItemStack((ItemLike)ModRegistry.JAR_BOAT.get()) : super.saveEntityInItem(entity, currentStack, bucket);
   }

   public boolean isBoat(Entity e) {
      return e instanceof Boat;
   }

   @Override
   public InteractionResult doInteract(ItemStack stack, Player player, Entity entity, InteractionHand hand) {
      return !this.captureEnabled() ? InteractionResult.PASS : super.doInteract(stack, player, entity, hand);
   }

   private Boolean captureEnabled() {
      return CommonConfigs.Functional.JAR_CAPTURE.get();
   }

   @Override
   public boolean blocksPlacement() {
      return this.captureEnabled();
   }

   @Override
   public void addPlacementTooltip(List<Component> tooltip) {
      if (this.captureEnabled()) {
         super.addPlacementTooltip(tooltip);
      }
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
      super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
      int len = tooltipComponents.size();
      ItemsUtil.addShulkerLikeTooltips(stack, tooltipComponents);
      SoftFluidTankView tank = (SoftFluidTankView)stack.get(ModComponents.SOFT_FLUID_CONTENT.get());
      if (tank != null) {
         tank.addToTooltip(context, tooltipComponents::add, tooltipFlag);
      }

      if (len == tooltipComponents.size() && !stack.has(DataComponents.BLOCK_ENTITY_DATA) && MiscUtils.showsHints(tooltipFlag)) {
         tooltipComponents.add(this.HINT);
      }
   }

   public ItemStack finishUsingItem(ItemStack stack, Level world, LivingEntity entity) {
      if (entity instanceof Player player) {
         SoftFluidTankView view = (SoftFluidTankView)stack.get(ModComponents.SOFT_FLUID_CONTENT.get());
         if (view != null) {
            SoftFluidTank ft = view.toMutable();
            if (ft.containsFood() && ft.tryDrinkUpFluid(player, world)) {
               stack.set(ModComponents.SOFT_FLUID_CONTENT.get(), SoftFluidTankView.of(ft));
               return stack;
            }
         }
      }

      return stack;
   }

   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      VibeChecker.assertSameLevel(level, player);
      return this.getUseDuration(player.getItemInHand(hand), player) != 0 ? ItemUtils.startUsingInstantly(level, player, hand) : super.use(level, player, hand);
   }

   public int getUseDuration(ItemStack itemStack, LivingEntity livingEntity) {
      if (CommonConfigs.Functional.JAR_ITEM_DRINK.get()) {
         SoftFluidTankView tankView = (SoftFluidTankView)itemStack.get(ModComponents.SOFT_FLUID_CONTENT.get());
         if (tankView != null) {
            FoodProvider provider = tankView.getFluid().getFoodProvider();
            Item food = provider.getFoodItem();
            return food.getUseDuration(food.getDefaultInstance(), livingEntity) / provider.getDivider();
         }
      }

      return 0;
   }

   public UseAnim getUseAnimation(ItemStack stack) {
      return CommonConfigs.Functional.JAR_ITEM_DRINK.get() ? UseAnim.DRINK : UseAnim.NONE;
   }

   @Override
   public InteractionResult useOn(UseOnContext context) {
      if (CompatHandler.QUARK && this == ModRegistry.JAR_ITEM.get()) {
         InteractionResult r = QuarkCompat.tryCaptureTater(this, context);
         if (r.consumesAction()) {
            return r;
         }
      }

      return super.useOn(context);
   }
}

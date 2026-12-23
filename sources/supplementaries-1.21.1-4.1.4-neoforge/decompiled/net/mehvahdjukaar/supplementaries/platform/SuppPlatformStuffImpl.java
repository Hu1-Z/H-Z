package net.mehvahdjukaar.supplementaries.platform;

import io.netty.buffer.ByteBuf;
import java.util.function.Predicate;
import net.mehvahdjukaar.moonlight.api.platform.RegHelper;
import net.mehvahdjukaar.moonlight.api.util.FakePlayerManager;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.api.platform.RegisterFireBehaviorsEvent;
import net.mehvahdjukaar.supplementaries.common.block.fire_behaviors.IFireItemBehaviorRegistry;
import net.mehvahdjukaar.supplementaries.common.utils.SlotReference;
import net.mehvahdjukaar.supplementaries.integration.CompatObjects;
import net.mehvahdjukaar.supplementaries.mixins.neoforge.FireBlockAccessor;
import net.mehvahdjukaar.supplementaries.mixins.neoforge.ItemStackAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DispensibleContainerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.CreativeModeTab.Builder;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.BaseCapability;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.EntityCapability;
import net.neoforged.neoforge.capabilities.Capabilities.ItemHandler;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SuppPlatformStuffImpl {
   @Nullable
   public static <T> T getForgeCap(Entity entity, Class<T> capClass) {
      BaseCapability<?, ?> t = CapabilityHandler.getToken(capClass);
      return (T)(t != null ? entity.getCapability((EntityCapability)t) : null);
   }

   @Nullable
   public static <T> T getForgeCap(Level level, BlockPos pos, Class<T> capClass) {
      BaseCapability<?, ?> t = CapabilityHandler.getToken(capClass);
      return (T)(t != null ? level.getCapability((BlockCapability)t, pos) : null);
   }

   @Nullable
   public static <T> T getForgeCap(BlockEntity object, Class<T> capClass) {
      BaseCapability<?, ?> t = CapabilityHandler.getToken(capClass);
      return (T)(t != null ? object.getLevel().getCapability((BlockCapability)t, object.getBlockPos(), object.getBlockState(), object) : null);
   }

   @Nullable
   public static BlockState getUnoxidised(Level level, BlockPos pos, BlockState state) {
      Player fp = FakePlayerManager.getDefault(level);
      fp.setItemInHand(InteractionHand.MAIN_HAND, Items.IRON_AXE.getDefaultInstance());
      Block b = state.getBlock();
      UseOnContext context = new UseOnContext(fp, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
      BlockState modified = state;
      modified = b.getToolModifiedState(modified, context, ItemAbilities.AXE_WAX_OFF, false);
      if (modified == null) {
         modified = state;
      }

      while (true) {
         BlockState newMod = b.getToolModifiedState(modified, context, ItemAbilities.AXE_SCRAPE, false);
         if (newMod == null || newMod == modified) {
            return modified == state ? null : modified;
         }

         modified = newMod;
      }
   }

   public static boolean isEndermanMask(@NotNull EnderMan enderMan, Player player, ItemStack itemstack) {
      try {
         if (itemstack.isEnderMask(player, enderMan)) {
            return true;
         }

         Level level = player.level();
         if (CompatObjects.END_VEIL.isPresent(level.registryAccess())) {
            ItemEnchantments ench = (ItemEnchantments)itemstack.get(DataComponents.ENCHANTMENTS);
            return ench != null && ench.getLevel(CompatObjects.END_VEIL.getHolder(level)) > 0;
         }
      } catch (Exception var5) {
      }

      return false;
   }

   public static int getItemLifeSpawn(ItemEntity itemEntity) {
      return itemEntity.lifespan;
   }

   public static void fireItemPickupPost(Player player, ItemEntity itemEntity, ItemStack copy) {
      EventHooks.fireItemPickupPost(itemEntity, player, copy);
   }

   public static Builder searchBar(Builder c) {
      return c.withSearchBar();
   }

   public static float getDownfall(Biome biome) {
      return biome.getModifiedClimateSettings().downfall();
   }

   public static boolean canStickTo(BlockState movedState, BlockState blockState) {
      return movedState.canStickTo(blockState);
   }

   public static boolean isSticky(BlockState state) {
      return state.isStickyBlock();
   }

   public static boolean canStickToEachOther(BlockState a, BlockState b) {
      return a.canStickTo(b) && b.canStickTo(a);
   }

   public static SlotReference getFirstInInventory(LivingEntity entity, Predicate<ItemStack> predicate) {
      IItemHandler cap = (IItemHandler)entity.getCapability(ItemHandler.ENTITY);
      if (cap != null) {
         for (int i = 0; i < cap.getSlots(); i++) {
            ItemStack itemInSlot = cap.getStackInSlot(i);
            if (predicate.test(itemInSlot)) {
               return new SuppPlatformStuffImpl.CapSlotReference(i);
            }
         }
      }

      return SlotReference.EMPTY;
   }

   public static FoodProperties getFoodProperties(ItemStack selected, LivingEntity entity) {
      return selected.getFoodProperties(entity);
   }

   public static SoundType getSoundType(BlockState blockState, BlockPos pos, Level level, Entity entity) {
      return blockState.getSoundType(level, pos, entity);
   }

   public static void setParticlePos(BlockParticleOption blockParticleOption, BlockPos pos) {
      blockParticleOption.setPos(pos);
   }

   public static boolean canCatchFire(Level level, BlockPos below, Direction direction) {
      return ((FireBlock)Blocks.FIRE).canCatchFire(level, below, direction);
   }

   public static void tryBurningByFire(ServerLevel level, BlockPos pos, int chance, RandomSource random, int age, Direction direction) {
      ((FireBlockAccessor)Blocks.FIRE).invokeTryCatchFire(level, pos, chance, random, age, direction);
   }

   public static InteractionResultHolder<ItemStack> fireItemRightClickEvent(Player player, InteractionHand hand) {
      InteractionResult r = CommonHooks.onItemRightClick(player, hand);
      if (r == null) {
         r = InteractionResult.PASS;
      }

      return new InteractionResultHolder(r, player.getItemInHand(hand));
   }

   public static void dispenseContent(DispensibleContainerItem dc, ItemStack stack, BlockHitResult hit, Level level, @Nullable Player player) {
      dc.emptyContents(player, level, hit.getBlockPos(), hit, stack);
   }

   public static void releaseUsingItem(ItemStack stack, LivingEntity entity) {
      if (!EventHooks.onUseItemStop(entity, stack, entity.getUseItemRemainingTicks())) {
         ItemStack copy = entity instanceof Player ? stack.copy() : null;
         stack.releaseUsing(entity.level(), entity, entity.getUseItemRemainingTicks());
         if (copy != null && stack.isEmpty()) {
            EventHooks.onPlayerDestroyItem((Player)entity, copy, entity.getUsedItemHand());
         }
      }

      stack.onStopUsing(entity, entity.getUseItemRemainingTicks());
   }

   public static ItemStack finishUsingItem(ItemStack item, Level level, LivingEntity entity) {
      return EventHooks.onItemUseFinish(entity, item.copy(), entity.getUseItemRemainingTicks(), item.finishUsingItem(level, entity));
   }

   public static float getGrowthSpeed(BlockState state, ServerLevel level, BlockPos pos) {
      return SuppPlatformStuffImpl.CropAccessor.callGetGrowthSpeed(state, level, pos);
   }

   public static InteractionResult placeBlockItem(BlockItem bi, BlockPlaceContext context) {
      ItemStack stack = context.getItemInHand();
      return !context.getLevel().isClientSide
         ? CommonHooks.onPlaceItemIntoWorld(context)
         : ((ItemStackAccessor)stack).invokeOnItemUse(context, c -> bi.place(context));
   }

   public static void init() {
      RegHelper.register(Supplementaries.res("mod_cap"), () -> SuppPlatformStuffImpl.CapSlotReference.CODEC, SlotReference.TYPE_REGISTRY_KEY);
   }

   public static void registerFireBehaviors(RegistryAccess registry, IFireItemBehaviorRegistry event) {
      NeoForge.EVENT_BUS.post(new RegisterFireBehaviorsEvent(registry, event));
   }

   public static void onDestroyedByPushReaction(BlockState state, Level level, BlockPos pos, Direction pushDir) {
      state.onDestroyedByPushReaction(level, pos, pushDir, level.getFluidState(pos));
   }

   public record CapSlotReference(int slot) implements SlotReference {
      public static final StreamCodec<ByteBuf, SuppPlatformStuffImpl.CapSlotReference> CODEC = ByteBufCodecs.VAR_INT
         .map(SuppPlatformStuffImpl.CapSlotReference::new, SuppPlatformStuffImpl.CapSlotReference::slot);

      @Override
      public ItemStack get(LivingEntity player) {
         IItemHandler cap = (IItemHandler)player.getCapability(ItemHandler.ENTITY);
         return cap != null ? cap.getStackInSlot(this.slot) : null;
      }

      @Override
      public StreamCodec<? super RegistryFriendlyByteBuf, ? extends SlotReference> getCodec() {
         return CODEC;
      }
   }

   private abstract static class CropAccessor extends CropBlock {
      public CropAccessor(Properties properties) {
         super(properties);
      }

      public static float callGetGrowthSpeed(BlockState state, ServerLevel level, BlockPos pos) {
         return CropBlock.getGrowthSpeed(state, level, pos);
      }
   }
}

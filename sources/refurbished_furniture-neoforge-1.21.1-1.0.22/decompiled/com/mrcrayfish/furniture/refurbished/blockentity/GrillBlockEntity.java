package com.mrcrayfish.furniture.refurbished.blockentity;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableList.Builder;
import com.mrcrayfish.furniture.refurbished.Config;
import com.mrcrayfish.furniture.refurbished.block.RangeHoodBlock;
import com.mrcrayfish.furniture.refurbished.client.audio.AudioManager;
import com.mrcrayfish.furniture.refurbished.core.ModBlockEntities;
import com.mrcrayfish.furniture.refurbished.core.ModParticleTypes;
import com.mrcrayfish.furniture.refurbished.core.ModRecipeTypes;
import com.mrcrayfish.furniture.refurbished.core.ModSounds;
import com.mrcrayfish.furniture.refurbished.crafting.ProcessingRecipe;
import com.mrcrayfish.furniture.refurbished.network.Network;
import com.mrcrayfish.furniture.refurbished.network.message.MessageFlipAnimation;
import com.mrcrayfish.furniture.refurbished.platform.Services;
import com.mrcrayfish.furniture.refurbished.util.BlockEntityHelper;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.IntStream;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.RecipeManager.CachedCheck;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class GrillBlockEntity extends BlockEntity implements WorldlyContainer {
   public static final int[] ALL_SLOTS = new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12};
   public static final int[] GRILL_SLOTS = new int[]{9, 10, 11, 12};
   private final NonNullList<ItemStack> fuel = NonNullList.withSize(9, ItemStack.EMPTY);
   private final NonNullList<ItemStack> cooking = NonNullList.withSize(4, ItemStack.EMPTY);
   private final ImmutableList<GrillBlockEntity.CookingSpace> spaces;
   protected final CachedCheck<SingleRecipeInput, ? extends ProcessingRecipe> recipeCache;
   protected final CachedCheck<SingleRecipeInput, ? extends AbstractCookingRecipe> campfireCookingCache;
   private int remainingFuel;
   private float storedExperience;

   public GrillBlockEntity(BlockPos pos, BlockState state) {
      this((BlockEntityType<?>)ModBlockEntities.GRILL.get(), pos, state, (RecipeType<? extends ProcessingRecipe.Item>)ModRecipeTypes.GRILL_COOKING.get());
   }

   protected GrillBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, RecipeType<? extends ProcessingRecipe.Item> recipeType) {
      super(type, pos, state);
      this.recipeCache = RecipeManager.createCheck(recipeType);
      this.campfireCookingCache = RecipeManager.createCheck(RecipeType.CAMPFIRE_COOKING);
      this.spaces = (ImmutableList<GrillBlockEntity.CookingSpace>)Util.make(() -> {
         Builder<GrillBlockEntity.CookingSpace> builder = ImmutableList.builderWithExpectedSize(this.cooking.size());
         IntStream.range(0, this.cooking.size()).forEach(i -> builder.add(new GrillBlockEntity.CookingSpace(i, this)));
         return builder.build();
      });
   }

   public GrillBlockEntity.CookingSpace getCookingSpace(int position) {
      return (GrillBlockEntity.CookingSpace)this.spaces.get(position);
   }

   public NonNullList<ItemStack> getCookingItems() {
      return this.cooking;
   }

   public NonNullList<ItemStack> getFuelItems() {
      return this.fuel;
   }

   public boolean addCookingItem(ItemStack stack, int position, int rotation) {
      if (((ItemStack)this.cooking.get(position)).isEmpty()) {
         Optional<? extends ProcessingRecipe> optional = this.getRecipe(stack);
         if (optional.isPresent()) {
            ProcessingRecipe recipe = optional.get();
            ItemStack copy = stack.copy();
            copy.setCount(1);
            this.cooking.set(position, copy);
            ((GrillBlockEntity.CookingSpace)this.spaces.get(position)).update(recipe.getTime(), 0.0F, rotation);
            this.syncCookingSpace(position);
            this.playPlaceSound((GrillBlockEntity.CookingSpace)this.spaces.get(position), false, 0.85F);
            this.setChanged();
            return true;
         }
      }

      return false;
   }

   public boolean addFuel(ItemStack stack) {
      if (stack.getItem() == Items.CHARCOAL) {
         for (int i = 0; i < this.fuel.size(); i++) {
            if (((ItemStack)this.fuel.get(i)).isEmpty()) {
               ItemStack fuel = stack.copy();
               fuel.setCount(1);
               this.fuel.set(i, fuel);
               this.syncFuel();
               this.setChanged();
               return true;
            }
         }
      }

      return false;
   }

   public void flipItem(int position) {
      if (position >= 0 && position < this.cooking.size() && !((ItemStack)this.cooking.get(position)).isEmpty()) {
         GrillBlockEntity.CookingSpace space = (GrillBlockEntity.CookingSpace)this.spaces.get(position);
         if (space.isHalfCooked()) {
            space.flip();
            this.sendFlipAnimationToPlayers(position);
            this.syncCookingSpace(position);
            this.setChanged();
         } else if (space.isFullyCooked()) {
            this.removeCookingItem(position);
         }
      }
   }

   private void sendFlipAnimationToPlayers(int position) {
      Level level = Objects.requireNonNull(this.level);
      if (level.getChunkSource() instanceof ServerChunkCache cache) {
         BlockPos pos = this.getBlockPos();
         List<ServerPlayer> players = cache.chunkMap.getPlayers(new ChunkPos(pos), false);
         players.forEach(player -> Network.getPlay().sendToPlayer(() -> player, new MessageFlipAnimation(pos, position)));
      }
   }

   public boolean flipItems() {
      for (int i = 0; i < 4; i++) {
         if (!((ItemStack)this.cooking.get(i)).isEmpty() && ((GrillBlockEntity.CookingSpace)this.spaces.get(i)).isHalfCooked()) {
            this.flipItem(i);
            return true;
         }
      }

      return false;
   }

   public void removeCookingItem(int position) {
      if (position >= 0 && position < this.cooking.size() && !((ItemStack)this.cooking.get(position)).isEmpty()) {
         double posX = this.worldPosition.getX() + 0.3 + 0.4 * (position % 2);
         double posY = this.worldPosition.getY() + 1.0;
         double posZ = this.worldPosition.getZ() + 0.3 + 0.4 * (position / 2);
         ItemEntity entity = new ItemEntity(this.level, posX, posY + 0.1, posZ, ((ItemStack)this.cooking.get(position)).copy());
         this.level.addFreshEntity(entity);
         this.cooking.set(position, ItemStack.EMPTY);
         GrillBlockEntity.CookingSpace space = (GrillBlockEntity.CookingSpace)this.spaces.get(position);
         if (space.isFullyCooked()) {
            this.spawnExperience(posX, posY, posZ, space.getExperience());
         }

         space.update(0, 0.0F, 0);
         BlockEntityHelper.sendCustomUpdate(this, (entity1, access) -> {
            CompoundTag compound = new CompoundTag();
            this.writeCookingItems(compound, access);
            return compound;
         });
         this.setChanged();
      }
   }

   public static void serverTick(Level level, BlockPos pos, BlockState state, GrillBlockEntity grill) {
      boolean canCook = grill.canCook();
      if (grill.remainingFuel == 0 && canCook) {
         for (int i = grill.fuel.size() - 1; i >= 0; i--) {
            ItemStack fuel = (ItemStack)grill.fuel.get(i);
            if (!fuel.isEmpty()) {
               grill.remainingFuel = Services.ITEM.getBurnTime(fuel, RecipeType.SMELTING);
               grill.fuel.set(i, ItemStack.EMPTY);
               grill.setChanged();
               BlockEntityHelper.sendCustomUpdate(grill, (entity, access) -> {
                  CompoundTag compound = new CompoundTag();
                  grill.writeFuel(compound, access);
                  grill.writeRemainingFuel(compound);
                  return compound;
               });
               break;
            }
         }
      }

      if (canCook && grill.remainingFuel > 0) {
         grill.cookItems();
         grill.remainingFuel--;
         grill.setChanged();
         if (grill.remainingFuel == 0) {
            BlockEntityHelper.sendCustomUpdate(grill, (entity, access) -> {
               CompoundTag compound = new CompoundTag();
               grill.writeRemainingFuel(compound);
               return compound;
            });
         }
      }
   }

   public static void clientTick(Level level, BlockPos pos, BlockState state, GrillBlockEntity grill) {
      grill.spawnParticles();
      grill.spaces.forEach(space -> {
         AudioManager.get().playLevelAudio(space);
         FlipAnimation animation = space.getAnimation();
         boolean wasPlaying = animation.isPlaying();
         animation.tick();
         if (wasPlaying && !animation.isPlaying()) {
            grill.playPlaceSound(space, true, 1.0F);
         }
      });
   }

   private boolean canCook() {
      for (int i = 0; i < this.cooking.size(); i++) {
         GrillBlockEntity.CookingSpace space = (GrillBlockEntity.CookingSpace)this.spaces.get(i);
         if (!((ItemStack)this.cooking.get(i)).isEmpty() && space.canCook()) {
            return true;
         }
      }

      return false;
   }

   private void cookItems() {
      boolean changed = false;

      for (int i = 0; i < this.cooking.size(); i++) {
         if (!((ItemStack)this.cooking.get(i)).isEmpty()) {
            GrillBlockEntity.CookingSpace space = (GrillBlockEntity.CookingSpace)this.spaces.get(i);
            if (space.canCook()) {
               space.cook();
               if (space.isCooked()) {
                  if (space.isFlipped()) {
                     Level level = Objects.requireNonNull(this.level);
                     Optional<? extends ProcessingRecipe> optional = this.getRecipe((ItemStack)this.cooking.get(i));
                     if (optional.isPresent()) {
                        this.cooking.set(i, optional.get().getResultItem(level.registryAccess()).copy());
                     }
                  }

                  this.syncCookingSpace(i);
                  changed = true;
               }
            }
         }
      }

      if (changed) {
         BlockEntityHelper.sendCustomUpdate(this, (entity, access) -> {
            CompoundTag compound = new CompoundTag();
            this.writeCookingItems(compound, access);
            return compound;
         });
         this.setChanged();
      }
   }

   private void spawnParticles() {
      Level level = this.getLevel();
      if (level != null) {
         if (this.isCooking()) {
            double posX = this.worldPosition.getX() + 0.2 + 0.6 * level.random.nextDouble();
            double posY = this.worldPosition.getY() + 0.85;
            double posZ = this.worldPosition.getZ() + 0.2 + 0.6 * level.random.nextDouble();
            level.addParticle(ParticleTypes.FLAME, posX, posY, posZ, 0.0, 0.0, 0.0);
         }

         for (int i = 0; i < this.cooking.size(); i++) {
            if (!((ItemStack)this.cooking.get(i)).isEmpty()) {
               if (level.random.nextFloat() < 0.1F) {
                  GrillBlockEntity.CookingSpace space = (GrillBlockEntity.CookingSpace)this.spaces.get(i);
                  if (space.isHalfCooked()) {
                     Vec3 spacePos = space.getWorldPosition();

                     for (int j = 0; j < 4; j++) {
                        level.addParticle(ParticleTypes.SMOKE, spacePos.x, spacePos.y, spacePos.z, 0.0, 0.0, 0.0);
                     }
                  }
               }

               GrillBlockEntity.CookingSpace space = (GrillBlockEntity.CookingSpace)this.spaces.get(i);
               if (this.remainingFuel > 0 && space.canCook() && !space.isCooked() && !space.getAnimation().isPlaying()) {
                  Vec3 spacePos = space.getWorldPosition();
                  spacePos = spacePos.add(0.05 * level.random.nextGaussian(), 0.0, 0.05 * level.random.nextGaussian());
                  this.spawnSteam(level, spacePos.x, spacePos.y, spacePos.z);
               }
            }
         }
      }
   }

   public void spawnSteam(Level level, double x, double y, double z) {
      double ySpeed = 0.01;
      if (this.isRangeHoodPowered(level, this.worldPosition.above(2))) {
         ySpeed = 0.05;
      } else if (this.isRangeHoodPowered(level, this.worldPosition.above(3))) {
         ySpeed = 0.1;
      }

      level.addParticle((ParticleOptions)ModParticleTypes.STEAM.get(), x, y, z, 0.0, ySpeed, 0.0);
   }

   private boolean isRangeHoodPowered(Level level, BlockPos pos) {
      for (BlockPos start = this.worldPosition.above(); start.getY() < pos.getY(); start = start.above()) {
         if (!level.getBlockState(start).isAir()) {
            return false;
         }
      }

      BlockState state = level.getBlockState(pos);
      return state.getBlock() instanceof RangeHoodBlock ? (Boolean)state.getValue(RangeHoodBlock.POWERED) : false;
   }

   private boolean isCooking() {
      for (int i = 0; i < this.cooking.size(); i++) {
         GrillBlockEntity.CookingSpace space = (GrillBlockEntity.CookingSpace)this.spaces.get(i);
         if (!((ItemStack)this.cooking.get(i)).isEmpty() && (space.canCook() || space.isHalfCooked())) {
            return this.remainingFuel > 0;
         }
      }

      return false;
   }

   private Optional<? extends ProcessingRecipe> getRecipe(ItemStack stack) {
      Optional<? extends ProcessingRecipe> optional = this.getRecipeFromCache(this.recipeCache, stack);
      if ((Boolean)Config.SERVER.recipes.inheritCampfireRecipes.get()) {
         optional = optional.isEmpty() ? this.getCookingRecipeFromCache(this.campfireCookingCache, stack) : optional;
      }

      return optional;
   }

   private Optional<? extends ProcessingRecipe> getRecipeFromCache(CachedCheck<SingleRecipeInput, ? extends ProcessingRecipe> cache, ItemStack stack) {
      return cache.getRecipeFor(new SingleRecipeInput(stack), Objects.requireNonNull(this.level)).map(RecipeHolder::value);
   }

   private Optional<? extends ProcessingRecipe> getCookingRecipeFromCache(
      CachedCheck<SingleRecipeInput, ? extends AbstractCookingRecipe> cache, ItemStack stack
   ) {
      return cache.getRecipeFor(new SingleRecipeInput(stack), Objects.requireNonNull(this.level))
         .<AbstractCookingRecipe>map(RecipeHolder::value)
         .map(recipe -> ProcessingRecipe.Item.from(recipe, this.level.registryAccess()));
   }

   public int getContainerSize() {
      return this.fuel.size() + this.cooking.size();
   }

   public boolean isEmpty() {
      for (ItemStack stack : this.fuel) {
         if (!stack.isEmpty()) {
            return false;
         }
      }

      for (ItemStack stack : this.cooking) {
         if (!stack.isEmpty()) {
            return false;
         }
      }

      return true;
   }

   public ItemStack getItem(int index) {
      return index - this.fuel.size() >= 0 ? (ItemStack)this.cooking.get(index - this.fuel.size()) : (ItemStack)this.fuel.get(index);
   }

   public ItemStack removeItem(int index, int count) {
      if (index - this.fuel.size() >= 0) {
         index -= this.fuel.size();
         ItemStack result = ContainerHelper.removeItem(this.cooking, index, count);
         if (!result.isEmpty()) {
            this.setChanged();
         }

         if (((ItemStack)this.cooking.get(index)).isEmpty()) {
            GrillBlockEntity.CookingSpace space = (GrillBlockEntity.CookingSpace)this.spaces.get(index);
            if (space.isFullyCooked()) {
               double posX = this.worldPosition.getX() + 0.3 + 0.4 * (index % 2);
               double posY = this.worldPosition.getY() + 1.0;
               double posZ = this.worldPosition.getZ() + 0.3 + 0.4 * (index / 2);
               this.spawnExperience(posX, posY, posZ, space.getExperience());
            }

            space.update(0, 0.0F, 0);
         }

         BlockEntityHelper.sendCustomUpdate(this, (entity, access) -> {
            CompoundTag compound = new CompoundTag();
            this.writeCookingItems(compound, access);
            this.writeFuel(compound, access);
            return compound;
         });
         return result;
      } else {
         ItemStack result = ContainerHelper.removeItem(this.fuel, index, count);
         if (!result.isEmpty()) {
            this.setChanged();
         }

         this.syncFuel();
         return result;
      }
   }

   public ItemStack removeItemNoUpdate(int index) {
      return index - this.fuel.size() >= 0 ? ContainerHelper.takeItem(this.cooking, index - this.fuel.size()) : ContainerHelper.takeItem(this.fuel, index);
   }

   public void setItem(int index, ItemStack stack) {
      NonNullList<ItemStack> inventory = this.fuel;
      if (index - this.fuel.size() >= 0) {
         index -= this.fuel.size();
         inventory = this.cooking;
         Optional<? extends ProcessingRecipe> optional = this.getRecipe(stack);
         if (optional.isPresent()) {
            ProcessingRecipe recipe = optional.get();
            ((GrillBlockEntity.CookingSpace)this.spaces.get(index)).update(recipe.getTime(), 0.0F, 0);
            this.syncCookingSpace(index);
         }
      }

      inventory.set(index, stack);
      if (stack.getCount() > this.getMaxStackSize()) {
         stack.setCount(this.getMaxStackSize());
      }

      BlockEntityHelper.sendCustomUpdate(this, (entity, access) -> {
         CompoundTag compound = new CompoundTag();
         this.writeCookingItems(compound, access);
         this.writeFuel(compound, access);
         return compound;
      });
      this.setChanged();
   }

   public int getMaxStackSize() {
      return 1;
   }

   public void clearContent() {
      this.fuel.clear();
      this.cooking.clear();
   }

   public void loadAdditional(CompoundTag tag, Provider provider) {
      super.loadAdditional(tag, provider);
      if (tag.contains("Grill", 9)) {
         this.cooking.clear();
         BlockEntityHelper.loadItems("Grill", provider, tag, this.cooking);
      }

      if (tag.contains("Fuel", 9)) {
         this.fuel.clear();
         BlockEntityHelper.loadItems("Fuel", provider, tag, this.fuel);
      }

      if (tag.contains("RemainingFuel", 3)) {
         this.remainingFuel = tag.getInt("RemainingFuel");
      }

      if (tag.contains("StoredExperience", 5)) {
         this.storedExperience = tag.getFloat("StoredExperience");
      }

      this.readCookingSpaces(tag);
   }

   protected void saveAdditional(CompoundTag tag, Provider provider) {
      super.saveAdditional(tag, provider);
      this.writeCookingItems(tag, provider);
      this.writeFuel(tag, provider);
      this.writeRemainingFuel(tag);
      this.writeCookingSpaces(tag);
      tag.putFloat("StoredExperience", this.storedExperience);
   }

   private CompoundTag writeCookingItems(CompoundTag compound, Provider provider) {
      BlockEntityHelper.saveItems("Grill", compound, this.cooking, provider);
      return compound;
   }

   private CompoundTag writeFuel(CompoundTag compound, Provider provider) {
      BlockEntityHelper.saveItems("Fuel", compound, this.fuel, provider);
      return compound;
   }

   private CompoundTag writeRemainingFuel(CompoundTag compound) {
      compound.putInt("RemainingFuel", this.remainingFuel);
      return compound;
   }

   private CompoundTag writeCookingSpaces(CompoundTag compound) {
      this.writeCookingSpaces(compound, -1);
      return compound;
   }

   private CompoundTag writeCookingSpaces(CompoundTag compound, int position) {
      ListTag list = new ListTag();
      if (position >= 0 && position < this.spaces.size()) {
         CompoundTag tag = new CompoundTag();
         ((GrillBlockEntity.CookingSpace)this.spaces.get(position)).writeToTag(tag);
         tag.putInt("Position", position);
         list.add(tag);
      } else if (position == -1) {
         for (int i = 0; i < this.spaces.size(); i++) {
            CompoundTag tag = new CompoundTag();
            ((GrillBlockEntity.CookingSpace)this.spaces.get(i)).writeToTag(tag);
            tag.putInt("Position", i);
            list.add(tag);
         }
      }

      compound.put("CookingSpaces", list);
      return compound;
   }

   private void readCookingSpaces(CompoundTag compound) {
      if (compound.contains("CookingSpaces", 9)) {
         ListTag list = compound.getList("CookingSpaces", 10);
         list.forEach(nbt -> {
            CompoundTag tag = (CompoundTag)nbt;
            if (tag.contains("Position", 3)) {
               int position = tag.getInt("Position");
               if (position >= 0 && position < this.spaces.size()) {
                  ((GrillBlockEntity.CookingSpace)this.spaces.get(position)).readFromTag(tag);
               }
            }
         });
      }
   }

   @Nullable
   public ClientboundBlockEntityDataPacket getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   public CompoundTag getUpdateTag(Provider provider) {
      return this.saveWithoutMetadata(provider);
   }

   public boolean stillValid(Player player) {
      return Container.stillValidBlockEntity(this, player);
   }

   public int[] getSlotsForFace(Direction side) {
      return side == Direction.DOWN ? GRILL_SLOTS : ALL_SLOTS;
   }

   public boolean canPlaceItemThroughFace(int index, ItemStack stack, @Nullable Direction direction) {
      if (!this.getItem(index).isEmpty()) {
         return false;
      } else {
         return index - this.fuel.size() >= 0 ? this.getRecipe(stack).isPresent() : stack.getItem() == Items.COAL || stack.getItem() == Items.CHARCOAL;
      }
   }

   public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
      if (direction == Direction.DOWN && index - this.fuel.size() >= 0) {
         index -= this.fuel.size();
         if (((GrillBlockEntity.CookingSpace)this.spaces.get(index)).isFullyCooked()) {
            return this.getRecipe(stack).isEmpty();
         }
      }

      return false;
   }

   private void playPlaceSound(GrillBlockEntity.CookingSpace space, boolean client, float pitch) {
      Level level = Objects.requireNonNull(this.level);
      Vec3 pos = space.getWorldPosition();
      if (client) {
         level.playLocalSound(pos.x, pos.y, pos.z, (SoundEvent)ModSounds.BLOCK_FRYING_PAN_PLACE_INGREDIENT.get(), SoundSource.PLAYERS, 1.0F, pitch, false);
      } else {
         level.playSound(null, pos.x, pos.y, pos.z, (SoundEvent)ModSounds.BLOCK_FRYING_PAN_PLACE_INGREDIENT.get(), SoundSource.PLAYERS, 1.0F, pitch);
      }
   }

   private void syncCookingSpace(int position) {
      BlockEntityHelper.sendCustomUpdate(this, (entity, access) -> {
         CompoundTag compound = new CompoundTag();
         this.writeCookingItems(compound, access);
         this.writeCookingSpaces(compound, position);
         return compound;
      });
   }

   private void syncFuel() {
      BlockEntityHelper.sendCustomUpdate(this, (entity, access) -> {
         CompoundTag compound = new CompoundTag();
         this.writeFuel(compound, access);
         return compound;
      });
   }

   private void spawnExperience(double x, double y, double z, float exp) {
      this.storedExperience = this.storedExperience + Math.max(exp, 0.0F);
      if (Mth.floor(this.storedExperience) >= 1.0F && this.level instanceof ServerLevel level) {
         int amount = Mth.floor(this.storedExperience);
         ExperienceOrb.award(level, new Vec3(x, y, z), amount);
         this.storedExperience = Math.max(this.storedExperience - amount, 0.0F);
      }
   }

   public void playFlipAnimation(int position) {
      if (Objects.requireNonNull(this.level).isClientSide() && position >= 0 && position < this.spaces.size()) {
         ((GrillBlockEntity.CookingSpace)this.spaces.get(position)).getAnimation().play();
      }
   }

   public static class CookingSpace implements ILevelAudio {
      public static final double MAX_AUDIO_DISTANCE = Mth.square(8);
      private final int index;
      private final GrillBlockEntity grill;
      private int cookingTime = 0;
      private int totalCookingTime = 0;
      private boolean flipped = false;
      private float experience = 0.0F;
      private int rotation = 0;
      private FlipAnimation animation;

      public CookingSpace(int index, GrillBlockEntity grill) {
         this.index = index;
         this.grill = grill;
      }

      public boolean isFlipped() {
         return this.flipped;
      }

      public float getExperience() {
         return this.experience;
      }

      public int getRotation() {
         return this.rotation;
      }

      public void cook() {
         if (this.cookingTime < this.totalCookingTime) {
            this.cookingTime++;
         }
      }

      public boolean isCooked() {
         return this.cookingTime == this.totalCookingTime;
      }

      public boolean isHalfCooked() {
         return !this.flipped && this.cookingTime == this.totalCookingTime;
      }

      public boolean isFullyCooked() {
         return this.flipped && this.cookingTime == this.totalCookingTime;
      }

      public boolean canCook() {
         return this.cookingTime < this.totalCookingTime;
      }

      public void update(int cookTime, float experience, int rotation) {
         this.cookingTime = 0;
         this.totalCookingTime = cookTime / 2;
         this.flipped = false;
         this.experience = experience;
         this.rotation = rotation;
      }

      public void flip() {
         if (!this.flipped) {
            this.flipped = true;
            this.cookingTime = 0;
         }
      }

      public Vec3 getWorldPosition() {
         BlockPos pos = this.grill.worldPosition;
         double x = pos.getX() + 0.3 + 0.4 * (this.index % 2);
         double y = pos.getY() + 1.0;
         double z = pos.getZ() + 0.3 + 0.4 * (this.index / 2);
         return new Vec3(x, y, z);
      }

      public void writeToTag(CompoundTag tag) {
         tag.putInt("CookingTime", this.cookingTime);
         tag.putInt("TotalCookingTime", this.totalCookingTime);
         tag.putBoolean("Flipped", this.flipped);
         tag.putFloat("Experience", this.experience);
         tag.putInt("Rotation", this.rotation);
      }

      public void readFromTag(CompoundTag tag) {
         if (tag.contains("CookingTime", 3)) {
            this.cookingTime = tag.getInt("CookingTime");
         }

         if (tag.contains("TotalCookingTime", 3)) {
            this.totalCookingTime = tag.getInt("TotalCookingTime");
         }

         if (tag.contains("Flipped", 1)) {
            this.flipped = tag.getBoolean("Flipped");
         }

         if (tag.contains("Experience", 5)) {
            this.experience = tag.getFloat("Experience");
         }

         if (tag.contains("Rotation", 3)) {
            this.rotation = tag.getInt("Rotation");
         }
      }

      public FlipAnimation getAnimation() {
         if (this.animation == null) {
            this.animation = new FlipAnimation();
         }

         return this.animation;
      }

      @Override
      public SoundEvent getSound() {
         return (SoundEvent)ModSounds.BLOCK_FRYING_PAN_SIZZLING.get();
      }

      @Override
      public SoundSource getSource() {
         return SoundSource.BLOCKS;
      }

      @Override
      public Vec3 getAudioPosition() {
         return this.getWorldPosition();
      }

      @Override
      public boolean canPlayAudio() {
         return !this.grill.isRemoved()
            && this.grill.remainingFuel > 0
            && !((ItemStack)this.grill.cooking.get(this.index)).isEmpty()
            && (!this.isCooked() || this.isHalfCooked());
      }

      @Override
      public float getAudioVolume() {
         return (this.canCook() && !this.isCooked() || this.isHalfCooked()) && !this.getAnimation().isPlaying() ? 1.0F : 0.0F;
      }

      @Override
      public float getAudioPitch() {
         return this.isHalfCooked() ? 0.8F : 1.0F;
      }

      @Override
      public double getAudioRadiusSqr() {
         return MAX_AUDIO_DISTANCE;
      }

      @Override
      public int getAudioHash() {
         return Objects.hash(this.grill.worldPosition, this.index);
      }

      @Override
      public boolean isAudioEqual(ILevelAudio other) {
         return other == this;
      }
   }
}

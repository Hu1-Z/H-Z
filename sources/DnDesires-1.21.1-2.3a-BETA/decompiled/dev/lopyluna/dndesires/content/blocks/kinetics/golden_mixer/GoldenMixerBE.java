package dev.lopyluna.dndesires.content.blocks.kinetics.golden_mixer;

import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.content.fluids.FluidFX;
import com.simibubi.create.content.fluids.potion.PotionMixingRecipes;
import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.kinetics.mixer.MixingRecipe;
import com.simibubi.create.content.kinetics.press.MechanicalPressBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.ICogWheel;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.content.processing.basin.BasinOperatingBlockEntity;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;
import com.simibubi.create.foundation.advancement.AllAdvancements;
import com.simibubi.create.foundation.advancement.CreateAdvancement;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour.TankSegment;
import com.simibubi.create.foundation.item.SmartInventory;
import com.simibubi.create.infrastructure.config.AllConfigs;
import java.util.List;
import java.util.Optional;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.data.Couple;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.capabilities.Capabilities.ItemHandler;
import net.neoforged.neoforge.items.IItemHandler;

public class GoldenMixerBE extends BasinOperatingBlockEntity {
   private static final Object shapelessOrMixingRecipesKey = new Object();
   public int counter;
   public int runningTicks;
   public int processingTicks;
   public boolean running;

   public GoldenMixerBE(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
   }

   public float getRenderedHeadOffset(float partialTicks) {
      float offset = 0.0F;
      if (this.running) {
         if (this.runningTicks < this.ticksHigh()) {
            int localTick = this.runningTicks;
            float num = (localTick + partialTicks) / 20.0F;
            num = (2.0F - Mth.cos((float)(num * Math.PI))) / 2.0F;
            offset = num - 0.5F;
         } else if (this.runningTicks == this.ticksHigh()) {
            offset = 1.0F;
         } else {
            int localTick = this.ticksHigh() * 2 - this.runningTicks;
            float num = (localTick - partialTicks) / 20.0F;
            num = (2.0F - Mth.cos((float)(num * Math.PI))) / 2.0F;
            offset = num - 0.5F;
         }
      }

      return offset + 0.4375F;
   }

   public float getRenderedHeadRotationSpeed() {
      float speed = this.getSpeed() * this.speedMultiplier();
      if (this.running) {
         if (this.runningTicks < 15) {
            return speed;
         } else {
            return this.runningTicks <= this.ticksHigh() ? speed * 2.0F : speed;
         }
      } else {
         return speed / 2.0F;
      }
   }

   public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
      super.addBehaviours(behaviours);
      this.registerAwardables(behaviours, new CreateAdvancement[]{AllAdvancements.MIXER});
   }

   protected AABB createRenderBoundingBox() {
      return new AABB(this.worldPosition).expandTowards(0.0, -1.5, 0.0);
   }

   protected void read(CompoundTag compound, Provider registries, boolean clientPacket) {
      this.running = compound.getBoolean("Running");
      this.runningTicks = compound.getInt("Ticks");
      super.read(compound, registries, clientPacket);
      if (clientPacket && this.hasLevel()) {
         this.getBasin().ifPresent(bte -> bte.setAreFluidsMoving(this.running && this.runningTicks <= this.ticksHigh()));
      }
   }

   protected void write(CompoundTag compound, Provider registries, boolean clientPacket) {
      compound.putBoolean("Running", this.running);
      compound.putInt("Ticks", this.runningTicks);
      super.write(compound, registries, clientPacket);
   }

   public void tick() {
      super.tick();
      this.counter = ++this.counter % 3;
      if (this.runningTicks >= this.ticksHigh() * 2) {
         this.running = false;
         this.runningTicks = 0;
         this.basinChecker.scheduleUpdate();
      } else {
         float speedSpeed = this.getSpeed();
         float speed = Math.abs(speedSpeed * this.speedMultiplier());
         if (this.running && this.level != null) {
            if (this.level.isClientSide && this.runningTicks == this.ticksHigh()) {
               this.renderParticles();
            }

            if ((!this.level.isClientSide || this.isVirtual()) && this.runningTicks == this.ticksHigh()) {
               if (this.processingTicks < 0) {
                  float recipeSpeed = 1.0F;
                  if (this.currentRecipe instanceof StandardProcessingRecipe<?> recipe) {
                     int t = recipe.getProcessingDuration();
                     if (t != 0) {
                        recipeSpeed = t / 100.0F;
                     }
                  }

                  this.processingTicks = Mth.clamp(Mth.log2((int)(512.0F / speed)) * Mth.ceil(recipeSpeed * 15.0F) + 1, 1, 512);
                  Optional<BasinBlockEntity> basin = this.getBasin();
                  if (basin.isPresent()) {
                     Couple<SmartFluidTankBehaviour> tanks = basin.get().getTanks();
                     int soundChanceBound = Math.max(1, Mth.ceil(Math.abs(speedSpeed)));
                     if ((!((SmartFluidTankBehaviour)tanks.getFirst()).isEmpty() || !((SmartFluidTankBehaviour)tanks.getSecond()).isEmpty())
                        && this.level.random.nextInt(soundChanceBound) <= 32) {
                        this.level
                           .playSound(
                              null, this.worldPosition, SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_AMBIENT, SoundSource.BLOCKS, 0.75F, speed < 65.0F ? 0.75F : 1.5F
                           );
                     }
                  }
               } else {
                  this.processingTicks--;
                  if (this.processingTicks == 0) {
                     this.runningTicks++;
                     this.processingTicks = -1;
                     this.applyBasinRecipe();
                     this.sendData();
                  }
               }
            }

            if (this.runningTicks != this.ticksHigh()) {
               this.runningTicks++;
            }
         }
      }
   }

   public void renderParticles() {
      Optional<BasinBlockEntity> basin = this.getBasin();
      if (!basin.isEmpty() && this.level != null) {
         for (SmartInventory inv : basin.get().getInvs()) {
            for (int slot = 0; slot < inv.getSlots(); slot++) {
               ItemStack stackInSlot = inv.getItem(slot);
               if (!stackInSlot.isEmpty()) {
                  ItemParticleOption data = new ItemParticleOption(ParticleTypes.ITEM, stackInSlot);
                  this.spillParticle(this.level, data);
               }
            }
         }

         for (SmartFluidTankBehaviour behaviour : basin.get().getTanks()) {
            if (behaviour != null) {
               for (TankSegment tankSegment : behaviour.getTanks()) {
                  if (!tankSegment.isEmpty(0.0F)) {
                     this.spillParticle(this.level, FluidFX.getFluidParticle(tankSegment.getRenderedFluid()));
                  }
               }
            }
         }
      }
   }

   protected void spillParticle(Level level, ParticleOptions data) {
      float angle = level.random.nextFloat() * 360.0F;
      Vec3 offset = new Vec3(0.0, 0.0, 0.25);
      offset = VecHelper.rotate(offset, angle, Axis.Y);
      Vec3 target = VecHelper.rotate(offset, this.getSpeed() > 0.0F ? 25.0 : -25.0, Axis.Y).add(0.0, 0.25, 0.0);
      Vec3 center = offset.add(VecHelper.getCenterOf(this.worldPosition));
      target = VecHelper.offsetRandomly(target.subtract(offset), level.random, 0.0078125F);
      level.addParticle(data, center.x, center.y - 1.75, center.z, target.x, target.y, target.z);
   }

   protected List<Recipe<?>> getMatchingRecipes() {
      assert this.level != null;
      List<Recipe<?>> matchingRecipes = super.getMatchingRecipes();
      if (!(Boolean)AllConfigs.server().recipes.allowBrewingInMixer.get()) {
         return matchingRecipes;
      }

      Optional<BasinBlockEntity> basin = this.getBasin();
      if (basin.isEmpty()) {
         return matchingRecipes;
      }

      BasinBlockEntity basinBlockEntity = basin.get();
      if (basin.isEmpty()) {
         return matchingRecipes;
      }

      IItemHandler availableItems = (IItemHandler)this.level.getCapability(ItemHandler.BLOCK, basinBlockEntity.getBlockPos(), null);
      if (availableItems == null) {
         return matchingRecipes;
      }

      for (int i = 0; i < availableItems.getSlots(); i++) {
         ItemStack stack = availableItems.getStackInSlot(i);
         if (!stack.isEmpty()) {
            List<MixingRecipe> list = (List<MixingRecipe>)PotionMixingRecipes.sortRecipesByItem(this.level).get(stack.getItem());
            if (list != null) {
               for (MixingRecipe mixingRecipe : list) {
                  if (this.matchBasinRecipe(mixingRecipe)) {
                     matchingRecipes.add(mixingRecipe);
                  }
               }
            }
         }
      }

      return matchingRecipes;
   }

   protected boolean matchStaticFilters(RecipeHolder<? extends Recipe<?>> recipe) {
      Recipe<?> r = recipe.value();
      return r instanceof CraftingRecipe
            && !(r instanceof ShapedRecipe)
            && (Boolean)AllConfigs.server().recipes.allowShapelessInMixer.get()
            && r.getIngredients().size() > 1
            && !MechanicalPressBlockEntity.canCompress(r)
            && !AllRecipeTypes.shouldIgnoreInAutomation(recipe)
         || r.getType() == AllRecipeTypes.MIXING.getType();
   }

   public void startProcessingBasin() {
      if (!this.running || this.runningTicks > this.ticksHigh()) {
         super.startProcessingBasin();
         this.running = true;
         this.runningTicks = 0;
      }
   }

   public boolean continueWithPreviousRecipe() {
      this.runningTicks = this.ticksHigh();
      return true;
   }

   protected void onBasinRemoved() {
      if (this.running) {
         this.runningTicks = this.ticksHigh() * 2;
         this.running = false;
      }
   }

   public int ticksHigh() {
      return 20;
   }

   public float speedMultiplier() {
      return 2.5F;
   }

   protected Object getRecipeCacheKey() {
      return shapelessOrMixingRecipesKey;
   }

   protected boolean isRunning() {
      return this.running;
   }

   protected Optional<CreateAdvancement> getProcessedRecipeTrigger() {
      return Optional.of(AllAdvancements.MIXER);
   }

   @OnlyIn(Dist.CLIENT)
   public void tickAudio() {
      super.tickAudio();
      boolean slow = Math.abs(this.getSpeed() * this.speedMultiplier()) < 65.0F;
      if (!slow || AnimationTickHolder.getTicks() % 2 != 0) {
         if (this.runningTicks == this.ticksHigh()) {
            AllSoundEvents.MIXING.playAt(this.level, this.worldPosition, 0.75F, 1.0F, true);
         }
      }
   }

   protected boolean canPropagateDiagonally(IRotate block, BlockState state) {
      return state.getBlock() instanceof ICogWheel || block instanceof ICogWheel;
   }

   public List<BlockPos> addPropagationLocations(IRotate block, BlockState state, List<BlockPos> neighbours) {
      for (BlockPos offset : BlockPos.betweenClosed(-1, -1, -1, 1, 1, 1)) {
         if (offset.distSqr(BlockPos.ZERO) == 2.0) {
            neighbours.add(this.worldPosition.offset(offset));
         }
      }

      return neighbours;
   }
}

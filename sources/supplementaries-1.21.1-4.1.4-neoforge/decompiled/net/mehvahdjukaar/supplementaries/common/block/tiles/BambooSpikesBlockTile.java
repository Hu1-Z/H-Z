package net.mehvahdjukaar.supplementaries.common.block.tiles;

import net.mehvahdjukaar.supplementaries.common.items.BambooSpikesTippedItem;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.reg.ModComponents;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentMap.Builder;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.RegistryOps;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity.DataComponentInput;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class BambooSpikesBlockTile extends BlockEntity {
   public static final float POTION_MULTIPLIER = 0.1F;
   public static final int MAX_CHARGES = 16;
   @NotNull
   protected PotionContents potion = PotionContents.EMPTY;
   protected int charges = 0;
   protected long lastTicked = 0L;

   public BambooSpikesBlockTile(BlockPos pos, BlockState state) {
      super(ModRegistry.BAMBOO_SPIKES_TILE.get(), pos, state);
   }

   public int getColor() {
      return this.hasPotion() ? this.potion.getColor() : 16777215;
   }

   public boolean hasPotion() {
      return this.charges != 0 && this.potion != PotionContents.EMPTY;
   }

   public boolean isOnCooldown(Level world) {
      return world.getGameTime() - this.lastTicked < 20L;
   }

   public boolean consumeCharge(Level world) {
      if (CommonConfigs.Functional.ONLY_ALLOW_HARMFUL_INFINITE.get()) {
         for (MobEffectInstance e : this.potion.getAllEffects()) {
            if (!((MobEffect)e.getEffect().value()).isBeneficial()) {
               return false;
            }
         }
      }

      this.lastTicked = world.getGameTime();
      this.charges--;
      this.setChanged();
      if (this.charges <= 0) {
         this.charges = 0;
         this.potion = PotionContents.EMPTY;
         return true;
      } else {
         return false;
      }
   }

   public boolean tryApplyPotion(PotionContents potion) {
      return this.tryApplyPotion(potion, 16);
   }

   public boolean tryApplyPotion(PotionContents newPotion, int charges) {
      if ((!this.hasPotion() || this.potion.equals(newPotion) && this.charges != 16) && BambooSpikesTippedItem.isPotionValid(newPotion) && charges > 0) {
         this.potion = newPotion;
         this.charges = 16;
         this.setChanged();
         this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
         this.charges = Math.clamp(charges, 0, 16);
         return true;
      } else {
         return false;
      }
   }

   public boolean interactWithEntity(LivingEntity le, @NotNull Level world) {
      if (this.hasPotion() && !this.isOnCooldown(world)) {
         boolean used = false;

         for (MobEffectInstance effectInstance : this.potion.getAllEffects()) {
            if (le.canBeAffected(effectInstance) && !le.hasEffect(effectInstance.getEffect())) {
               MobEffect effect = (MobEffect)effectInstance.getEffect().value();
               if (effect.isInstantenous()) {
                  float health = 0.5F;
                  effect.applyInstantenousEffect(null, null, le, effectInstance.getAmplifier(), health);
               } else {
                  le.addEffect(new MobEffectInstance(effectInstance.getEffect(), (int)(effectInstance.getDuration() * 0.1F), effectInstance.getAmplifier()));
               }

               used = true;
            }
         }

         if (used) {
            this.makeParticle(world);
            return this.consumeCharge(world);
         }
      }

      return false;
   }

   public void makeParticle(Level level) {
      int color = this.getColor();
      BlockPos pos = this.getBlockPos();
      level.addParticle(
         ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, color),
         pos.getX() + 0.5 + (level.random.nextFloat() - 0.5) * 0.75,
         pos.getY() + 0.5 + (level.random.nextFloat() - 0.5) * 0.75,
         pos.getZ() + 0.5 + (level.random.nextFloat() - 0.5) * 0.75,
         0.0,
         0.0,
         0.0
      );
   }

   protected void saveAdditional(CompoundTag tag, Provider registries) {
      super.saveAdditional(tag, registries);
      tag.putInt("Charges", this.charges);
      tag.putLong("LastTicked", this.lastTicked);
      if (this.hasPotion()) {
         RegistryOps<Tag> ops = registries.createSerializationContext(NbtOps.INSTANCE);
         tag.put("Potion", (Tag)PotionContents.CODEC.encodeStart(ops, this.potion).getOrThrow());
      }
   }

   protected void loadAdditional(CompoundTag tag, Provider registries) {
      super.loadAdditional(tag, registries);
      this.charges = tag.getInt("Charges");
      this.lastTicked = tag.getLong("LastTicked");
      if (tag.contains("Potion")) {
         RegistryOps<Tag> ops = registries.createSerializationContext(NbtOps.INSTANCE);
         PotionContents.CODEC.decode(ops, tag.get("Potion")).ifSuccess(p -> this.potion = (PotionContents)p.getFirst());
      } else {
         this.potion = PotionContents.EMPTY;
      }
   }

   protected void applyImplicitComponents(DataComponentInput componentInput) {
      super.applyImplicitComponents(componentInput);
      PotionContents potion = (PotionContents)componentInput.get(DataComponents.POTION_CONTENTS);
      if (potion != null) {
         this.potion = potion;
         this.charges = Mth.clamp((Integer)componentInput.getOrDefault(ModComponents.CHARGES.get(), 16), 0, 16);
      }
   }

   protected void collectImplicitComponents(Builder components) {
      super.collectImplicitComponents(components);
      if (this.hasPotion()) {
         components.set(DataComponents.POTION_CONTENTS, this.potion);
         components.set(ModComponents.CHARGES.get(), Mth.clamp(this.charges, 0, 16));
      }
   }

   public void removeComponentsFromTag(CompoundTag tag) {
      super.removeComponentsFromTag(tag);
      tag.remove("Potion");
      tag.remove("Charges");
   }

   public ClientboundBlockEntityDataPacket getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   public CompoundTag getUpdateTag(Provider registries) {
      return this.saveWithoutMetadata(registries);
   }
}

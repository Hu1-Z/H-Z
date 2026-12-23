package net.mehvahdjukaar.supplementaries.common.items;

import net.mehvahdjukaar.moonlight.api.platform.network.NetworkHelper;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.entities.data.SlimedData;
import net.mehvahdjukaar.supplementaries.common.network.ClientBoundParticlePacket;
import net.mehvahdjukaar.supplementaries.common.utils.VibeChecker;
import net.mehvahdjukaar.supplementaries.integration.CavernsAndChasmsCompat;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.mehvahdjukaar.supplementaries.integration.EnvironmentalCompat;
import net.mehvahdjukaar.supplementaries.reg.ModData;
import net.mehvahdjukaar.supplementaries.reg.ModSounds;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.client.multiplayer.ClientAdvancements;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.monster.WitherSkeleton;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.food.FoodProperties.Builder;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;

public class SoapItem extends Item {
   public static final FoodProperties SOAP_FOOD = new Builder()
      .nutrition(0)
      .saturationModifier(0.1F)
      .alwaysEdible()
      .effect(new MobEffectInstance(MobEffects.POISON, 120, 2), 1.0F)
      .build();

   public SoapItem(Properties pProperties) {
      super(pProperties.food(SOAP_FOOD));
   }

   public static boolean hasBeenEatenBefore(Player player, Level level) {
      ResourceLocation res = Supplementaries.res("husbandry/soap");
      if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
         AdvancementHolder a = serverLevel.getServer().getAdvancements().get(res);
         if (a != null) {
            return serverPlayer.getAdvancements().getOrStartProgress(a).isDone();
         }
      } else if (player instanceof LocalPlayer localPlayer) {
         ClientAdvancements advancements = localPlayer.connection.getAdvancements();
         AdvancementHolder a = advancements.get(res);
         return a != null;
      }

      return false;
   }

   public static boolean interactWithEntity(ItemStack stack, Player player, Entity target, InteractionHand hand) {
      Level level = player.level();
      boolean success = false;
      if (target instanceof LivingEntity le && ((SlimedData)ModData.SLIMED_DATA.getOrCreate(le)).isSlimed()) {
         ((SlimedData)ModData.SLIMED_DATA.getOrCreate(le)).clear(le);
         success = true;
      } else if (target instanceof Sheep s && s.getColor() != DyeColor.WHITE) {
         s.setColor(DyeColor.WHITE);
         success = true;
      } else if (target instanceof WitherSkeleton s) {
         Skeleton wither = (Skeleton)s.convertTo(EntityType.SKELETON, true);
         if (wither != null) {
            wither.absRotateTo(target.getYRot(), target.getXRot());
            target = wither;
            success = true;
         }
      } else if (target instanceof Slime s) {
         s.hurt(level.damageSources().playerAttack(player), 2.0F);
         success = true;
      } else if (target instanceof Pig pig && CompatHandler.ENVIRONMENTAL && EnvironmentalCompat.maybeCleanMuddyPig(pig)) {
         success = true;
      } else if (CompatHandler.CAVERNS_AND_CHASMS && CavernsAndChasmsCompat.maybeCleanDirtyRat(target)) {
         success = true;
      } else if (target instanceof TamableAnimal ta && ta.isOwnedBy(player)) {
         if (target instanceof Wolf wolf) {
            wolf.setCollarColor(DyeColor.RED);
            wolf.isWet = true;
         }

         ta.setOrderedToSit(true);
         if (level instanceof ServerLevel serverLevel) {
            SimpleParticleType p = target instanceof Cat ? ParticleTypes.ANGRY_VILLAGER : ParticleTypes.HEART;
            serverLevel.sendParticles(p, target.getX(), target.getEyeY(), target.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
         }

         success = true;
      }

      if (success) {
         playEffectsAndConsume(stack, player, target);
         return true;
      } else {
         return false;
      }
   }

   private static void playEffectsAndConsume(ItemStack stack, Player player, Entity entity) {
      Level level = player.level();
      level.playSound(player, entity, ModSounds.SOAP_WASH.get(), SoundSource.PLAYERS, 1.0F, 0.9F + level.random.nextFloat() * 0.3F);
      if (!level.isClientSide) {
         NetworkHelper.sendToAllClientPlayersTrackingEntityAndSelf(
            entity, new ClientBoundParticlePacket(entity, ClientBoundParticlePacket.Kind.BUBBLE_CLEAN_ENTITY)
         );
      }

      if (!player.getAbilities().instabuild) {
         stack.shrink(1);
      }
   }

   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      VibeChecker.assertSameLevel(level, player);
      ItemStack stack = player.getItemInHand(hand);
      SlimedData slimedData = (SlimedData)ModData.SLIMED_DATA.getOrCreate(player);
      if (slimedData.isSlimed()) {
         slimedData.clear(player);
         playEffectsAndConsume(stack, player, player);
         return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
      }

      if (!hasBeenEatenBefore(player, level)) {
         if (player.canEat(true)) {
            player.startUsingItem(hand);
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
         } else {
            return InteractionResultHolder.fail(stack);
         }
      } else {
         return InteractionResultHolder.pass(stack);
      }
   }

   public ItemStack finishUsingItem(ItemStack pStack, Level pLevel, LivingEntity entity) {
      if (!pLevel.isClientSide) {
         NetworkHelper.sendToAllClientPlayersTrackingEntityAndSelf(
            entity, new ClientBoundParticlePacket(entity, ClientBoundParticlePacket.Kind.BUBBLE_EAT, entity.getViewVector(1.0F))
         );
      }

      return super.finishUsingItem(pStack, pLevel, entity);
   }
}

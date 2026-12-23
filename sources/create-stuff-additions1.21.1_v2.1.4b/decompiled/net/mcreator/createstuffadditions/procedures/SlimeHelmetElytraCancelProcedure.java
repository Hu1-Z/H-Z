package net.mcreator.createstuffadditions.procedures;

import javax.annotation.Nullable;
import net.mcreator.createstuffadditions.init.CreateSaModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

@EventBusSubscriber
public class SlimeHelmetElytraCancelProcedure {
   @SubscribeEvent
   public static void onEntityAttacked(LivingIncomingDamageEvent event) {
      if (event.getEntity() != null) {
         execute(event, event.getEntity().level(), event.getSource(), event.getEntity(), event.getAmount());
      }
   }

   public static void execute(LevelAccessor world, DamageSource damagesource, Entity entity, double amount) {
      execute(null, world, damagesource, entity, amount);
   }

   private static void execute(@Nullable Event event, LevelAccessor world, DamageSource damagesource, Entity entity, double amount) {
      if (damagesource != null && entity != null) {
         if ((entity instanceof LivingEntity _entGetArmor ? _entGetArmor.getItemBySlot(EquipmentSlot.HEAD) : ItemStack.EMPTY).getItem()
               == CreateSaModItems.SLIME_HELMET.get()
            && damagesource.is(DamageTypes.FLY_INTO_WALL)
            && amount > 0.5) {
            if (event instanceof ICancellableEvent _cancellable) {
               _cancellable.setCanceled(true);
            }

            if (world instanceof Level _level) {
               if (!_level.isClientSide()) {
                  _level.playSound(
                     null,
                     BlockPos.containing(entity.getX(), entity.getY(), entity.getZ()),
                     (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("entity.slime.jump")),
                     SoundSource.NEUTRAL,
                     1.0F,
                     4.0F
                  );
               } else {
                  _level.playLocalSound(
                     entity.getX(),
                     entity.getY(),
                     entity.getZ(),
                     (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("entity.slime.jump")),
                     SoundSource.NEUTRAL,
                     1.0F,
                     4.0F,
                     false
                  );
               }
            }

            entity.hurt(new DamageSource(world.holderOrThrow(DamageTypes.FLY_INTO_WALL)), 0.2F);
            entity.setDeltaMovement(
               new Vec3(entity.getLookAngle().x * -0.2 * amount, entity.getLookAngle().y * -0.2 * amount, entity.getLookAngle().z * -0.2 * amount)
            );
            if (world instanceof ServerLevel _level) {
               (entity instanceof LivingEntity _entGetArmor ? _entGetArmor.getItemBySlot(EquipmentSlot.HEAD) : ItemStack.EMPTY)
                  .hurtAndBreak(1, _level, null, _stkprov -> {});
            }
         }
      }
   }
}

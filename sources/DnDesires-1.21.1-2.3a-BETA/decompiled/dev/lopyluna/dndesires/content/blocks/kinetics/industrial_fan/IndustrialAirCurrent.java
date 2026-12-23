package dev.lopyluna.dndesires.content.blocks.kinetics.industrial_fan;

import com.simibubi.create.api.registry.CreateBuiltInRegistries;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour.TransportedResult;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.content.kinetics.fan.AirCurrent;
import com.simibubi.create.content.kinetics.fan.IAirCurrentSource;
import com.simibubi.create.content.kinetics.fan.processing.AllFanProcessingTypes;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessing;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import com.simibubi.create.foundation.advancement.AllAdvancements;
import dev.lopyluna.dndesires.mixins.AirCurrentClientAccessor;
import dev.lopyluna.dndesires.mixins.ServerGamePacketListenerImplAccessor;
import dev.lopyluna.dndesires.register.DesiresConfigs;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.createmod.catnip.math.VecHelper;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.tuple.Pair;

public class IndustrialAirCurrent extends AirCurrent {
   public IndustrialAirCurrent(IAirCurrentSource source) {
      super(source);
   }

   protected void tickAffectedEntities(Level level) {
      Iterator<Entity> iterator = this.caughtEntities.iterator();

      while (iterator.hasNext()) {
         Entity entity = iterator.next();
         if (entity.isAlive() && entity.getBoundingBox().intersects(this.bounds) && !isPlayerCreativeFlying(entity)) {
            Vec3i flow = (this.pushing ? this.direction : this.direction.getOpposite()).getNormal();
            float speed = Math.abs(this.source.getSpeed());
            float sneakModifier = entity.isShiftKeyDown() ? 4096.0F : 512.0F;
            double entityDistance = VecHelper.alignedDistanceToFace(entity.position(), this.source.getAirCurrentPos(), this.direction);
            double entityDistanceOld = entity.position().distanceTo(VecHelper.getCenterOf(this.source.getAirCurrentPos()));
            float acceleration = (float)(speed / sneakModifier / (entityDistanceOld / this.maxDistance));
            Vec3 previousMotion = entity.getDeltaMovement();
            int maxAcceleration = 5;
            double xIn = Mth.clamp(flow.getX() * acceleration - previousMotion.x, -maxAcceleration, maxAcceleration);
            double yIn = Mth.clamp(flow.getY() * acceleration - previousMotion.y, -maxAcceleration, maxAcceleration);
            double zIn = Mth.clamp(flow.getZ() * acceleration - previousMotion.z, -maxAcceleration, maxAcceleration);
            entity.setDeltaMovement(previousMotion.add(new Vec3(xIn, yIn, zIn).scale(0.125)));
            entity.fallDistance = 0.0F;
            if (CatnipServices.PLATFORM.getEnv().isClient()) {
               AirCurrentClientAccessor.enableClientPlayerSound(entity, Mth.clamp(speed / 128.0F * 0.4F, 0.01F, 0.4F));
            }

            if (entity instanceof ServerPlayer serverPlayer) {
               ((ServerGamePacketListenerImplAccessor)serverPlayer.connection).aboveGroundTickCount(0);
            }

            FanProcessingType processingType = this.getTypeAt((float)entityDistance);
            if (processingType != null) {
               if (entity instanceof ItemEntity itemEntity) {
                  if (level != null && level.isClientSide) {
                     processingType.spawnProcessingParticles(level, entity.position());
                  } else if (FanProcessing.canProcess(itemEntity, processingType)
                     && applyProcessing(itemEntity, level, processingType)
                     && this.source instanceof IndustrialFanBE fan) {
                     fan.award(AllAdvancements.FAN_PROCESSING);
                  }
               } else if (level != null) {
                  processingType.affectEntity(entity, level);
               }
            }
         } else {
            iterator.remove();
         }
      }
   }

   public void tickAffectedHandlers() {
      for (Pair<TransportedItemStackHandlerBehaviour, FanProcessingType> pair : this.affectedItemHandlers) {
         TransportedItemStackHandlerBehaviour handler = (TransportedItemStackHandlerBehaviour)pair.getKey();
         Level level = handler.getWorld();
         FanProcessingType processingType = (FanProcessingType)pair.getRight();
         if (processingType != null) {
            handler.handleProcessingOnAllItems(transported -> {
               if (level.isClientSide) {
                  processingType.spawnProcessingParticles(level, handler.getWorldPositionOf(transported));
                  return TransportedResult.doNothing();
               }

               TransportedResult applyProcessing = applyProcessing(transported, level, processingType);
               if (!applyProcessing.doesNothing() && this.source instanceof IndustrialFanBE fan) {
                  fan.award(AllAdvancements.FAN_PROCESSING);
               }

               return applyProcessing;
            });
         }
      }
   }

   public static boolean applyProcessing(ItemEntity entity, Level level, FanProcessingType type) {
      if (decrementProcessingTime(entity, type) != 0) {
         return false;
      }

      List<ItemStack> stacks = type.process(entity.getItem(), level);
      if (stacks == null) {
         return false;
      }

      if (stacks.isEmpty()) {
         entity.discard();
         return false;
      }

      entity.setItem(stacks.removeFirst());

      for (ItemStack additional : stacks) {
         ItemEntity entityIn = new ItemEntity(level, entity.getX(), entity.getY(), entity.getZ(), additional);
         entityIn.setDeltaMovement(entity.getDeltaMovement());
         level.addFreshEntity(entityIn);
      }

      return true;
   }

   public static TransportedResult applyProcessing(TransportedItemStack transported, Level level, FanProcessingType type) {
      TransportedResult ignore = TransportedResult.doNothing();
      if (transported.processedBy != type) {
         transported.processedBy = type;
         int timeModifierForStackSize = (transported.stack.getCount() - 1) / 16 + 1;
         transported.processingTime = (Integer)DesiresConfigs.server().kinetics.fanProcessingTime.get() * timeModifierForStackSize + 1;
         if (!type.canProcess(transported.stack, level)) {
            transported.processingTime = -1;
         }

         return ignore;
      } else {
         if (transported.processingTime == -1) {
            return ignore;
         }

         if (transported.processingTime-- > 0) {
            return ignore;
         }

         List<ItemStack> stacks = type.process(transported.stack, level);
         if (stacks == null) {
            return ignore;
         }

         List<TransportedItemStack> transportedStacks = new ArrayList<>();

         for (ItemStack additional : stacks) {
            TransportedItemStack newTransported = transported.getSimilar();
            newTransported.stack = additional.copy();
            transportedStacks.add(newTransported);
         }

         return TransportedResult.convertTo(transportedStacks);
      }
   }

   private static int decrementProcessingTime(ItemEntity entity, FanProcessingType type) {
      CompoundTag nbt = entity.getPersistentData();
      if (!nbt.contains("CreateData")) {
         nbt.put("CreateData", new CompoundTag());
      }

      CompoundTag createData = nbt.getCompound("CreateData");
      if (!createData.contains("Processing")) {
         createData.put("Processing", new CompoundTag());
      }

      CompoundTag processing = createData.getCompound("Processing");
      if (!processing.contains("Type") || AllFanProcessingTypes.parseLegacy(processing.getString("Type")) != type) {
         ResourceLocation key = CreateBuiltInRegistries.FAN_PROCESSING_TYPE.getKey(type);
         if (key == null) {
            throw new IllegalArgumentException("Could not get id for FanProcessingType " + type + "!");
         }

         processing.putString("Type", key.toString());
         int timeModifierForStackSize = (entity.getItem().getCount() - 1) / 16 + 1;
         int processingTime = (Integer)DesiresConfigs.server().kinetics.fanProcessingTime.get() * timeModifierForStackSize + 1;
         processing.putInt("Time", processingTime);
      }

      int value = processing.getInt("Time") - 1;
      processing.putInt("Time", value);
      return value;
   }
}

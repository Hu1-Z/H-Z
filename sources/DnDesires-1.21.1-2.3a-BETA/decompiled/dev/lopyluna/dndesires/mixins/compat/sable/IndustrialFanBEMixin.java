package dev.lopyluna.dndesires.mixins.compat.sable;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import dev.lopyluna.dndesires.content.blocks.kinetics.industrial_fan.IndustrialFanBE;
import dev.lopyluna.dndesires.content.blocks.kinetics.industrial_fan.IndustrialFanBlock;
import dev.ryanhcode.sable.api.block.propeller.BlockEntityPropeller;
import dev.ryanhcode.sable.api.block.propeller.BlockEntitySubLevelPropellerActor;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(IndustrialFanBE.class)
public abstract class IndustrialFanBEMixin extends KineticBlockEntity implements BlockEntitySubLevelPropellerActor, BlockEntityPropeller {
   @Unique
   private boolean DnDesires$blocked;

   public IndustrialFanBEMixin(BlockEntityType<?> typeIn, BlockPos pos, BlockState state) {
      super(typeIn, pos, state);
   }

   public void sable$tick(ServerSubLevel subLevel) {
      if (this.level != null) {
         BlockPos frontPos = this.worldPosition.relative(this.getBlockDirection());
         this.DnDesires$blocked = !this.level.getBlockState(frontPos).isAir();
      }
   }

   public BlockEntityPropeller getPropeller() {
      return this;
   }

   public Direction getBlockDirection() {
      return (Direction)this.getBlockState().getValue(IndustrialFanBlock.FACING);
   }

   @Unique
   protected float DnDesires$getPropSpeed() {
      float rotationSpeed = convertToAngular(this.getSpeed() * 2.0F);
      return this.getBlockDirection().getAxisDirection().getStep() * rotationSpeed * 3.3333333F;
   }

   public double getAirflow() {
      return 0.1F * this.DnDesires$getPropSpeed();
   }

   public double getThrust() {
      return 0.3F * this.DnDesires$getPropSpeed();
   }

   public boolean isActive() {
      return !this.DnDesires$blocked && Math.abs(this.DnDesires$getPropSpeed()) > 0.01F;
   }
}

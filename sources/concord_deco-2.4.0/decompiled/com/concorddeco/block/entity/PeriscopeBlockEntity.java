package com.concorddeco.block.entity;

import com.concorddeco.block.DecoStructureBlock;
import com.concorddeco.block.Periscope;
import com.concorddeco.init.ModBlockEntities;
import com.concorddeco.network.StereotrubaNetwork;
import com.concorddeco.util.Gunnery;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class PeriscopeBlockEntity extends BlockEntity implements Sight {
   private static final double WINDOW_HEIGHT = 0.34375;
   private static final double WINDOW_FORWARD = 0.09375;
   private static final float MAGNIFICATION = 1.5F;
   private static final float MAX_TURN = 12.0F;
   private static final float SEND_THRESHOLD = 0.5F;
   private static final int SEND_INTERVAL = 2;
   private static final int CHECK_INTERVAL = 10;
   private float turn;
   private float pitch;
   private float viewAzimuth = Float.NaN;
   private float prevViewAzimuth = Float.NaN;
   private float sentTurn;
   private float sentPitch;
   private int sendCooldown;
   private int checkCooldown;

   public PeriscopeBlockEntity(BlockPos pos, BlockState state) {
      super(ModBlockEntities.PERISCOPE.get(), pos, state);
   }

   private Direction facing() {
      return (Direction)this.getBlockState().getValue(DecoStructureBlock.FACING);
   }

   public float restAzimuth() {
      return (float)Gunnery.azimuthOfYaw(this.facing().getOpposite().toYRot());
   }

   public float aimAzimuth() {
      return Mth.positiveModulo(this.restAzimuth() + this.turn, 360.0F);
   }

   public void setAim(float azimuth, float pitch) {
      this.turn = Mth.wrapDegrees(azimuth - this.restAzimuth());
      this.pitch = Mth.clamp(pitch, -90.0F, 90.0F);
      this.changed();
   }

   @Override
   public void aimAt(float azimuth, float pitch) {
      if (this.level != null && Periscope.at(this.level, this.getBlockPos()) != null) {
         this.setAim(azimuth, pitch);
      }
   }

   public void reset() {
      if (this.turn != 0.0F || this.pitch != 0.0F) {
         this.turn = 0.0F;
         this.pitch = 0.0F;
         this.changed();
      }
   }

   private void changed() {
      this.setChanged();
      if (this.level != null && !this.level.isClientSide) {
         this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 2);
      }
   }

   @Override
   public Vec3 sightPosition() {
      Periscope.Assembly assembly = this.level == null ? null : Periscope.at(this.level, this.getBlockPos());
      if (assembly == null) {
         return this.standPosition();
      }

      double bearing = Math.toRadians(this.aimAzimuth());
      BlockPos head = assembly.visor();
      return new Vec3(head.getX() + 0.5 + Math.sin(bearing) * 0.09375, head.getY() + 0.34375, head.getZ() + 0.5 - Math.cos(bearing) * 0.09375);
   }

   @Override
   public Vec3 standPosition() {
      return Vec3.atCenterOf(this.getBlockPos());
   }

   @Override
   public float openingAzimuth() {
      return this.aimAzimuth();
   }

   @Override
   public float openingPitch() {
      return this.pitch;
   }

   @Override
   public boolean binocular() {
      return false;
   }

   @Override
   public float magnification() {
      return 1.5F;
   }

   @Override
   public void lookedAlong(float azimuth, float pitch, boolean last) {
      this.setAim(azimuth, pitch);
      if (this.sendCooldown > 0) {
         this.sendCooldown--;
      }

      boolean moved = Math.abs(Mth.wrapDegrees(this.turn - this.sentTurn)) > 0.5F || Math.abs(this.pitch - this.sentPitch) > 0.5F;
      if (moved && (last || this.sendCooldown == 0)) {
         StereotrubaNetwork.aim(this.getBlockPos(), azimuth, pitch);
         this.sentTurn = this.turn;
         this.sentPitch = this.pitch;
         this.sendCooldown = 2;
      }
   }

   public void tick() {
      if (this.level != null) {
         if (!this.level.isClientSide) {
            if (--this.checkCooldown <= 0) {
               this.checkCooldown = 10;
               if (Periscope.at(this.level, this.getBlockPos()) == null) {
                  this.reset();
               }
            }
         } else {
            float aim = this.aimAzimuth();
            if (Float.isNaN(this.viewAzimuth)) {
               this.viewAzimuth = aim;
               this.sentTurn = this.turn;
               this.sentPitch = this.pitch;
            }

            this.prevViewAzimuth = this.viewAzimuth;
            float left = Mth.wrapDegrees(aim - this.viewAzimuth);
            float step = Math.abs(left) < 0.05F ? left : Mth.clamp(left * 0.35F, -12.0F, 12.0F);
            this.viewAzimuth += step;
         }
      }
   }

   public float viewAzimuth(float partialTick) {
      return Float.isNaN(this.viewAzimuth) ? this.aimAzimuth() : this.prevViewAzimuth + Mth.wrapDegrees(this.viewAzimuth - this.prevViewAzimuth) * partialTick;
   }

   protected void loadAdditional(CompoundTag tag, Provider registries) {
      super.loadAdditional(tag, registries);
      this.turn = tag.getFloat("Turn");
      this.pitch = tag.getFloat("Pitch");
   }

   protected void saveAdditional(CompoundTag tag, Provider registries) {
      super.saveAdditional(tag, registries);
      tag.putFloat("Turn", this.turn);
      tag.putFloat("Pitch", this.pitch);
   }

   public CompoundTag getUpdateTag(Provider registries) {
      return this.saveWithoutMetadata(registries);
   }

   public Packet<ClientGamePacketListener> getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }
}

package com.concorddeco.block.entity;

import com.concorddeco.block.DecoStructureBlock;
import com.concorddeco.client.sight.SightView;
import com.concorddeco.init.DecoBlock;
import com.concorddeco.network.StereotrubaNetwork;
import com.concorddeco.util.Gunnery;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.cache.object.GeoBone;

public class StereotrubaBlockEntity extends AnimatedBlockEntity implements Sight {
   public static final String HEAD = "head";
   private static final double EYE_HEIGHT = 2.5;
   private static final double EYE_FORWARD = 0.15625;
   private static final float MAX_TURN = 12.0F;
   private static final float SEND_THRESHOLD = 0.5F;
   private static final int SEND_INTERVAL = 2;
   private float turn;
   private float pitch;
   private float headAzimuth = Float.NaN;
   private float prevHeadAzimuth = Float.NaN;
   private float sentTurn;
   private float sentPitch;
   private int sendCooldown;

   public StereotrubaBlockEntity(DecoBlock definition, BlockPos pos, BlockState state) {
      super(definition, pos, state);
   }

   private Direction facing() {
      return (Direction)this.getBlockState().getValue(DecoStructureBlock.FACING);
   }

   private float restAzimuth() {
      return (float)Gunnery.azimuthOfYaw(this.facing().getOpposite().toYRot());
   }

   public float aimAzimuth() {
      return Mth.positiveModulo(this.restAzimuth() + this.turn, 360.0F);
   }

   public void setAim(float azimuth, float pitch) {
      this.turn = Mth.wrapDegrees(azimuth - this.restAzimuth());
      this.pitch = Mth.clamp(pitch, -90.0F, 90.0F);
      this.setChanged();
      if (this.level != null && !this.level.isClientSide) {
         this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 2);
      }
   }

   @Override
   public void aimAt(float azimuth, float pitch) {
      this.setAim(azimuth, pitch);
   }

   @Override
   public Vec3 sightPosition() {
      BlockPos pos = this.getBlockPos();
      double back = Math.toRadians(this.aimAzimuth() + 180.0);
      return new Vec3(pos.getX() + 0.5 + Math.sin(back) * 0.15625, pos.getY() + 2.5, pos.getZ() + 0.5 - Math.cos(back) * 0.15625);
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
      return true;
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

   public void clientTick() {
      float aim = this.aimAzimuth();
      if (Float.isNaN(this.headAzimuth)) {
         this.headAzimuth = aim;
         this.sentTurn = this.turn;
         this.sentPitch = this.pitch;
      }

      this.prevHeadAzimuth = this.headAzimuth;
      float left = Mth.wrapDegrees(aim - this.headAzimuth);
      float step = Math.abs(left) < 0.05F ? left : Mth.clamp(left * 0.35F, -12.0F, 12.0F);
      this.headAzimuth += step;
   }

   private float headAzimuth(float partialTick) {
      return Float.isNaN(this.headAzimuth) ? this.aimAzimuth() : this.prevHeadAzimuth + Mth.wrapDegrees(this.headAzimuth - this.prevHeadAzimuth) * partialTick;
   }

   @Override
   public void poseBones(Function<String, GeoBone> bones, float partialTick) {
      GeoBone head = bones.apply("head");
      if (head != null) {
         head.setHidden(this.level != null && SightView.isLookingThrough(this.getBlockPos()));
         float turn = this.level == null ? 0.0F : this.restAzimuth() - this.headAzimuth(partialTick);
         head.setRotY(turn * (float) (Math.PI / 180.0));
      }
   }

   protected void loadAdditional(CompoundTag tag, Provider registries) {
      super.loadAdditional(tag, registries);
      this.turn = tag.getFloat("HeadTurn");
      this.pitch = tag.getFloat("HeadPitch");
   }

   protected void saveAdditional(CompoundTag tag, Provider registries) {
      super.saveAdditional(tag, registries);
      tag.putFloat("HeadTurn", this.turn);
      tag.putFloat("HeadPitch", this.pitch);
   }

   public CompoundTag getUpdateTag(Provider registries) {
      return this.saveWithoutMetadata(registries);
   }

   public Packet<ClientGamePacketListener> getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }
}

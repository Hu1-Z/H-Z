package com.concorddeco.block.entity;

import com.concorddeco.block.DecoStructureBlock;
import com.concorddeco.client.sight.SightView;
import com.concorddeco.init.DecoBlock;
import com.concorddeco.platform.Nbt;
import com.concorddeco.util.Gunnery;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.cache.object.GeoBone;

public class BussolBlockEntity extends AnimatedBlockEntity implements Sight {
   public static final String HEAD = "head";
   private static final double HEAD_HEIGHT = 1.6875;
   private static final float MAX_TURN = 9.0F;
   public static final float MAGNIFICATION = 3.7F;
   @Nullable
   private BlockPos target;
   private float headAzimuth = Float.NaN;
   private float prevHeadAzimuth = Float.NaN;

   public BussolBlockEntity(DecoBlock definition, BlockPos pos, BlockState state) {
      super(definition, pos, state);
   }

   @Nullable
   public BlockPos target() {
      return this.target;
   }

   public void setTarget(@Nullable BlockPos target) {
      this.target = target;
      this.setChanged();
      if (this.level != null) {
         this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 2);
      }
   }

   @Override
   public Vec3 sightPosition() {
      BlockPos pos = this.getBlockPos();
      return new Vec3(pos.getX() + 0.5, pos.getY() + 1.6875, pos.getZ() + 0.5);
   }

   private float modelAzimuth() {
      return ((Direction)this.getBlockState().getValue(DecoStructureBlock.FACING)).toYRot() - 180.0F;
   }

   public float restAzimuth() {
      return this.modelAzimuth() + 180.0F;
   }

   public float aimAzimuth() {
      return this.target == null ? this.restAzimuth() : (float)Gunnery.azimuth(this.sightPosition(), Gunnery.centreOf(this.target));
   }

   public float headAzimuth(float partialTick) {
      return Float.isNaN(this.headAzimuth) ? this.aimAzimuth() : this.prevHeadAzimuth + Mth.wrapDegrees(this.headAzimuth - this.prevHeadAzimuth) * partialTick;
   }

   @Override
   public float openingAzimuth() {
      return this.headAzimuth(1.0F);
   }

   @Override
   public float openingPitch() {
      return this.target == null ? 0.0F : (float)(-Gunnery.elevation(this.sightPosition(), Gunnery.centreOf(this.target)));
   }

   @Override
   public boolean binocular() {
      return false;
   }

   @Override
   public float magnification() {
      return 3.7F;
   }

   public void clientTick() {
      float aim = this.aimAzimuth();
      if (Float.isNaN(this.headAzimuth)) {
         this.headAzimuth = aim;
      }

      this.prevHeadAzimuth = this.headAzimuth;
      float left = Mth.wrapDegrees(aim - this.headAzimuth);
      float turn = Math.abs(left) < 0.05F ? left : Mth.clamp(left * 0.3F, -9.0F, 9.0F);
      this.headAzimuth += turn;
   }

   @Override
   public void poseBones(Function<String, GeoBone> bones, float partialTick) {
      GeoBone head = bones.apply("head");
      if (head != null) {
         head.setHidden(this.level != null && SightView.isLookingThrough(this.getBlockPos()));
         float turn = this.level == null ? 0.0F : this.modelAzimuth() - this.headAzimuth(partialTick);
         head.setRotY(turn * (float) (Math.PI / 180.0));
      }
   }

   protected void loadAdditional(CompoundTag tag, Provider registries) {
      super.loadAdditional(tag, registries);
      this.target = tag.contains("Target", 10) ? Nbt.readPos(tag, "Target") : null;
   }

   protected void saveAdditional(CompoundTag tag, Provider registries) {
      super.saveAdditional(tag, registries);
      if (this.target != null) {
         tag.put("Target", NbtUtils.writeBlockPos(this.target));
      }
   }

   public CompoundTag getUpdateTag(Provider registries) {
      return this.saveWithoutMetadata(registries);
   }

   public Packet<ClientGamePacketListener> getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }
}

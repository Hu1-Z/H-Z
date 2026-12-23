package net.geforcemods.securitycraft.network.client;

import net.geforcemods.securitycraft.ClientHandler;
import net.geforcemods.securitycraft.SecurityCraft;
import net.geforcemods.securitycraft.api.IModuleInventory;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record RefreshDisguisableModel(BlockPos pos, boolean insert, ItemStack stack, boolean toggled) implements CustomPacketPayload {
   public static final Type<RefreshDisguisableModel> TYPE = new Type(SecurityCraft.resLoc("refresh_disguisable_model"));
   public static final StreamCodec<RegistryFriendlyByteBuf, RefreshDisguisableModel> STREAM_CODEC = StreamCodec.composite(
      BlockPos.STREAM_CODEC,
      RefreshDisguisableModel::pos,
      ByteBufCodecs.BOOL,
      RefreshDisguisableModel::insert,
      ItemStack.STREAM_CODEC,
      RefreshDisguisableModel::stack,
      ByteBufCodecs.BOOL,
      RefreshDisguisableModel::toggled,
      RefreshDisguisableModel::new
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public void handle(IPayloadContext ctx) {
      BlockEntity be = ctx.player().level().getBlockEntity(this.pos);
      if (be instanceof IModuleInventory moduleInv) {
         if (this.insert) {
            moduleInv.insertModule(this.stack, this.toggled);
         } else {
            moduleInv.removeModule(ModuleType.DISGUISE, this.toggled);
         }

         ClientHandler.refreshModelData(be);
      }
   }
}

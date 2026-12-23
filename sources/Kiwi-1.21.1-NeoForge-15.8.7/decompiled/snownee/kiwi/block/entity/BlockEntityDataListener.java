package snownee.kiwi.block.entity;

import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.neoforged.neoforge.common.extensions.IBlockEntityExtension;

public interface BlockEntityDataListener extends IBlockEntityExtension {
   void onDataPacket(Connection var1, ClientboundBlockEntityDataPacket var2, Provider var3);
}

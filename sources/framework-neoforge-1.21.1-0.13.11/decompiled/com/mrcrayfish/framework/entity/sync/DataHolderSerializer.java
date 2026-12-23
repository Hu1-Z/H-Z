package com.mrcrayfish.framework.entity.sync;

import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.ListTag;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.attachment.IAttachmentSerializer;

public class DataHolderSerializer implements IAttachmentSerializer<ListTag, DataHolder> {
   public DataHolder read(IAttachmentHolder holder, ListTag list, Provider provider) {
      DataHolder data = new DataHolder();
      data.deserialize(list, provider);
      return data;
   }

   public ListTag write(DataHolder holder, Provider provider) {
      return holder.serialize(provider);
   }
}

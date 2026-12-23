package com.mrcrayfish.framework.client.model;

import com.mrcrayfish.framework.api.serialize.DataObject;
import com.mrcrayfish.framework.platform.ClientServices;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class OpenModelHelper {
   public static DataObject getData(ModelResourceLocation location) {
      return ClientServices.CLIENT.getBakedModel(location) instanceof IOpenModel openModel ? openModel.getData() : DataObject.EMPTY;
   }

   public static DataObject getData(BlockState state) {
      return Minecraft.getInstance().getModelManager().getBlockModelShaper().getBlockModel(state) instanceof IOpenModel openModel
         ? openModel.getData()
         : DataObject.EMPTY;
   }

   public static DataObject getData(Item item) {
      return Minecraft.getInstance().getItemRenderer().getItemModelShaper().getItemModel(item) instanceof IOpenModel openModel
         ? openModel.getData()
         : DataObject.EMPTY;
   }

   public static DataObject getData(ItemStack stack, @Nullable Level level, @Nullable LivingEntity entity, int seed) {
      BakedModel model = Minecraft.getInstance().getItemRenderer().getItemModelShaper().getItemModel(stack.getItem());
      if (model != null) {
         ClientLevel clientLevel = level instanceof ClientLevel ? (ClientLevel)level : null;
         return model.getOverrides().resolve(model, stack, clientLevel, entity, seed) instanceof IOpenModel openModel ? openModel.getData() : DataObject.EMPTY;
      } else {
         return DataObject.EMPTY;
      }
   }
}

package net.geforcemods.securitycraft.renderers;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMap.Builder;
import com.mojang.datafixers.util.Pair;
import net.geforcemods.securitycraft.SecurityCraft;
import net.geforcemods.securitycraft.models.SecuritySeaBoatModel;
import net.geforcemods.securitycraft.models.SecuritySeaRaftModel;
import net.minecraft.client.model.ListModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.BoatRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.vehicle.Boat.Type;
import net.neoforged.fml.common.asm.enumextension.ExtensionInfo;

public class SecuritySeaBoatRenderer extends BoatRenderer {
   public SecuritySeaBoatRenderer(Context ctx) {
      super(ctx, true);
      Builder<Type, Pair<ResourceLocation, ListModel<Boat>>> mapBuilder = ImmutableMap.builder();
      ExtensionInfo extensionInfo = Type.getExtensionInfo();
      int size;
      if (!extensionInfo.extended()) {
         size = Type.values().length;
      } else {
         size = extensionInfo.vanillaCount();
      }

      for (int i = 0; i < size; i++) {
         Type type = Type.values()[i];
         mapBuilder.put(
            type, Pair.of(SecurityCraft.resLoc("textures/entity/security_sea_boat/" + type.getName() + ".png"), this.createBoatModel(ctx, type, true))
         );
      }

      this.boatResources = mapBuilder.build();
   }

   public ListModel<Boat> createBoatModel(Context ctx, Type type, boolean chestBoat) {
      ModelPart modelPart = ctx.bakeLayer(ModelLayers.createChestBoatModelName(type));
      return (ListModel<Boat>)(type == Type.BAMBOO ? new SecuritySeaRaftModel(modelPart) : new SecuritySeaBoatModel(modelPart));
   }
}

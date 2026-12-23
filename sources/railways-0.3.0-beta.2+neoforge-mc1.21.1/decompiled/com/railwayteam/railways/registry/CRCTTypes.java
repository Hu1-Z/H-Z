package com.railwayteam.railways.registry;

import com.railwayteam.railways.Railways;
import com.simibubi.create.foundation.block.connected.CTType;
import com.simibubi.create.foundation.block.connected.CTTypeRegistry;
import com.simibubi.create.foundation.block.connected.ConnectedTextureBehaviour.CTContext;
import com.simibubi.create.foundation.block.connected.ConnectedTextureBehaviour.ContextRequirement;
import net.createmod.catnip.lang.Lang;
import net.minecraft.resources.ResourceLocation;

public enum CRCTTypes implements CTType {
   VERTICAL_PINKMACHINE(2, ContextRequirement.builder().vertical().build()) {
      public int getTextureIndex(CTContext context) {
         return !context.up && !context.down ? 0 : (!context.up ? 3 : (!context.down ? 2 : 1));
      }
   };

   private final ResourceLocation id = Railways.asResource(Lang.asId(this.name()));
   private final int sheetSize;
   private final ContextRequirement contextRequirement;

   CRCTTypes(int sheetSize, ContextRequirement contextRequirement) {
      this.sheetSize = sheetSize;
      this.contextRequirement = contextRequirement;
      CTTypeRegistry.register(this);
   }

   public ResourceLocation getId() {
      return this.id;
   }

   public int getSheetSize() {
      return this.sheetSize;
   }

   public ContextRequirement getContextRequirement() {
      return this.contextRequirement;
   }
}

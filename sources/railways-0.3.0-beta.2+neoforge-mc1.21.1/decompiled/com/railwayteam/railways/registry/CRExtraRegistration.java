package com.railwayteam.railways.registry;

import com.google.common.collect.ImmutableSet.Builder;
import com.railwayteam.railways.Railways;
import com.railwayteam.railways.content.distant_signals.SignalDisplaySource;
import com.railwayteam.railways.mixin.AccessorBlockEntityType;
import com.railwayteam.railways.registry.neoforge.CRExtraRegistrationImpl;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import java.util.Set;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class CRExtraRegistration {
   public static boolean registeredSignalSource = false;
   public static boolean registeredVentAsCopycat = false;

   public static void addVentAsCopycat(BlockEntityType<?> object) {
      if (!registeredVentAsCopycat) {
         Block ventBlock;
         try {
            ventBlock = (Block)CRBlocks.CONDUCTOR_VENT.get();
         } catch (NullPointerException ignored) {
            return;
         }

         Set<Block> validBlocks = ((AccessorBlockEntityType)object).getValidBlocks();
         Set<Block> var4 = new Builder().add(validBlocks.toArray(Block[]::new)).add(ventBlock).build();
         ((AccessorBlockEntityType)object).setValidBlocks(var4);
         registeredVentAsCopycat = true;
      }
   }

   public static void addSignalSource(Block block) {
      if (!registeredSignalSource) {
         SignalDisplaySource source = new SignalDisplaySource();
         Railways.registrate().displaySource("track_signal_source", () -> source).register();
         DisplaySource.BY_BLOCK.add(block, source);
         registeredSignalSource = true;
      }
   }

   public static void platformSpecificRegistration() {
      CRExtraRegistrationImpl.platformSpecificRegistration();
   }
}

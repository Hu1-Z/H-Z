package com.railwayteam.railways.content.bogey_menu.handler;

import com.simibubi.create.AllBogeyStyles;
import com.simibubi.create.content.trains.bogey.BogeySizes;
import com.simibubi.create.content.trains.bogey.BogeyStyle;
import com.simibubi.create.content.trains.bogey.BogeySizes.BogeySize;
import java.util.HashMap;
import java.util.UUID;
import net.createmod.catnip.data.Pair;
import org.jetbrains.annotations.Nullable;

public class BogeyMenuHandlerServer {
   @Nullable
   private static UUID currentPlayer = null;
   private static final HashMap<UUID, Pair<BogeyStyle, @Nullable BogeySize>> selectedStyles = new HashMap<>();

   @Nullable
   public static UUID getCurrentPlayer() {
      return currentPlayer;
   }

   public static void setCurrentPlayer(@Nullable UUID uuid) {
      currentPlayer = uuid;
   }

   public static void addStyle(UUID uuid, Pair<BogeyStyle, @Nullable BogeySize> pair) {
      selectedStyles.put(uuid, pair);
   }

   public static Pair<BogeyStyle, @Nullable BogeySize> getStyle(UUID uuid) {
      return selectedStyles.containsKey(uuid) ? selectedStyles.get(uuid) : Pair.of(AllBogeyStyles.STANDARD, BogeySizes.SMALL);
   }
}

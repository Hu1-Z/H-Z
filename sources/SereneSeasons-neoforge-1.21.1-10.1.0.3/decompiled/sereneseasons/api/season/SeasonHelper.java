package sereneseasons.api.season;

import net.minecraft.core.Holder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

public class SeasonHelper {
   public static SeasonHelper.ISeasonDataProvider dataProvider;

   public static ISeasonState getSeasonState(Level level) {
      ISeasonState data;
      if (!level.isClientSide()) {
         data = dataProvider.getServerSeasonState(level);
      } else {
         data = dataProvider.getClientSeasonState(level);
      }

      return data;
   }

   public static boolean usesTropicalSeasons(Holder<Biome> biome) {
      return dataProvider.usesTropicalSeasons(biome);
   }

   public interface ISeasonDataProvider {
      ISeasonState getServerSeasonState(Level var1);

      ISeasonState getClientSeasonState(Level var1);

      boolean usesTropicalSeasons(Holder<Biome> var1);
   }
}

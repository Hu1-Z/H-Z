package net.mehvahdjukaar.supplementaries.common.block.hourglass;

import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.mehvahdjukaar.moonlight.api.misc.SidedInstance;
import net.mehvahdjukaar.moonlight.api.platform.ForgeHelper;
import net.mehvahdjukaar.moonlight.api.platform.network.NetworkHelper;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.network.ClientBoundSendHourglassDataPacket;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class HourglassTimesManager extends SimpleJsonResourceReloadListener {
   private final Map<Item, HourglassTimeData> dustsMap = new Object2ObjectOpenHashMap();
   private static final SidedInstance<HourglassTimesManager> INSTANCES = SidedInstance.of(HourglassTimesManager::new);
   private final Set<HourglassTimeData> dusts = new HashSet<>();
   private final Provider registryAccess;

   public HourglassTimesManager(Provider registryAccess) {
      super(new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create(), "hourglass_dusts");
      this.registryAccess = registryAccess;
      INSTANCES.set(registryAccess, this);
   }

   public static HourglassTimesManager getInstance(Provider ra) {
      return (HourglassTimesManager)INSTANCES.get(ra);
   }

   public static HourglassTimesManager getInstance(@NotNull Level level) {
      Preconditions.checkNotNull(level);
      return getInstance(level.registryAccess());
   }

   public static void sendDataToClient(ServerPlayer player) {
      HourglassTimesManager instance = getInstance(player.level());
      NetworkHelper.sendToClientPlayer(player, new ClientBoundSendHourglassDataPacket(instance.dusts));
   }

   protected void apply(Map<ResourceLocation, JsonElement> jsonMap, ResourceManager resourceManager, ProfilerFiller profiler) {
      this.dustsMap.clear();
      List<HourglassTimeData> list = new ArrayList<>();
      RegistryOps<JsonElement> ops = ForgeHelper.conditionalOps(JsonOps.INSTANCE, this.registryAccess, this);
      Codec<Optional<HourglassTimeData>> codec = ForgeHelper.conditionalCodec(HourglassTimeData.CODEC);
      jsonMap.forEach((key, json) -> {
         try {
            Optional<HourglassTimeData> result = (Optional<HourglassTimeData>)codec.parse(ops, json).getOrThrow();
            result.ifPresent(list::add);
         } catch (Exception e) {
            Supplementaries.LOGGER.error("Failed to parse JSON object for hourglass data {}", key, e);
         }
      });
      this.setData(list);
   }

   public void setData(List<HourglassTimeData> list) {
      this.dusts.clear();
      this.dusts.addAll(list);
   }

   public HourglassTimeData getData(Item item) {
      if (this.dustsMap.isEmpty()) {
         List<HourglassTimeData> list = new ArrayList<>(this.dusts);
         list.sort(Comparator.comparing(HourglassTimeData::ordering));

         for (HourglassTimeData data : Lists.reverse(list)) {
            this.dusts.add(data);
            data.getItems().forEach(i -> {
               if (i.value() == Items.AIR) {
                  Supplementaries.error();
               } else {
                  this.dustsMap.put((Item)i.value(), data);
               }
            });
         }
      }

      return this.dustsMap.getOrDefault(item, HourglassTimeData.EMPTY);
   }
}

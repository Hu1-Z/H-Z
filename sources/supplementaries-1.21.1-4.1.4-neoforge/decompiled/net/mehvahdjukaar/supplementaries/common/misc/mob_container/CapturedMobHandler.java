package net.mehvahdjukaar.supplementaries.common.misc.mob_container;

import com.google.common.base.Preconditions;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.mehvahdjukaar.moonlight.api.misc.SidedInstance;
import net.mehvahdjukaar.moonlight.api.platform.ForgeHelper;
import net.mehvahdjukaar.moonlight.api.platform.network.NetworkHelper;
import net.mehvahdjukaar.supplementaries.SuppPlatformStuff;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.api.ICatchableMob;
import net.mehvahdjukaar.supplementaries.common.network.ClientBoundSendCapturedMobsPacket;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class CapturedMobHandler extends SimpleJsonResourceReloadListener {
   private final Set<String> commandMobs = new HashSet<>();
   private static final SidedInstance<CapturedMobHandler> INSTANCES = SidedInstance.of(CapturedMobHandler::new);
   private final Map<EntityType<?>, DataDefinedCatchableMob> customMobProperties = new IdentityHashMap<>();
   private final Provider registryAccess;
   private DataDefinedCatchableMob moddedFishProperty;

   public CapturedMobHandler(Provider ra) {
      super(new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create(), "catchable_mobs_properties");
      this.registryAccess = ra;
      INSTANCES.set(ra, this);
   }

   public static CapturedMobHandler getInstance(Provider ra) {
      return (CapturedMobHandler)INSTANCES.get(ra);
   }

   public static CapturedMobHandler getInstance(@NotNull Level level) {
      Preconditions.checkNotNull(level);
      return getInstance(level.registryAccess());
   }

   public static void sendDataToClient(ServerPlayer player) {
      CapturedMobHandler serverInstance = getInstance(player.level());
      Set<DataDefinedCatchableMob> set = new HashSet<>(serverInstance.customMobProperties.values());
      NetworkHelper.sendToClientPlayer(player, new ClientBoundSendCapturedMobsPacket(set, serverInstance.moddedFishProperty));
   }

   protected void apply(Map<ResourceLocation, JsonElement> jsons, ResourceManager resourceManager, ProfilerFiller profiler) {
      this.customMobProperties.clear();
      RegistryOps<JsonElement> ops = ForgeHelper.conditionalOps(JsonOps.INSTANCE, this.registryAccess, this);
      Codec<Optional<DataDefinedCatchableMob>> codec = ForgeHelper.conditionalCodec(DataDefinedCatchableMob.CODEC);
      ArrayList<DataDefinedCatchableMob> list = new ArrayList<>();
      jsons.forEach((key, json) -> {
         Optional<DataDefinedCatchableMob> data = (Optional<DataDefinedCatchableMob>)codec.parse(ops, json).getOrThrow();
         if (data.isPresent()) {
            if (key.getPath().equals("generic_fish")) {
               this.moddedFishProperty = data.get();
            } else {
               list.add(data.get());
            }
         }
      });

      for (DataDefinedCatchableMob c : list) {
         for (ResourceLocation o : c.getOwners()) {
            BuiltInRegistries.ENTITY_TYPE.getOptional(o).ifPresent(e -> this.customMobProperties.put((EntityType<?>)e, c));
         }
      }

      if (this.moddedFishProperty == null) {
         Supplementaries.LOGGER.error("Failed to find json for 'generic_fish'. How? Found jsons were : {}", jsons.keySet());
      }
   }

   public void acceptData(Set<DataDefinedCatchableMob> list, @Nullable DataDefinedCatchableMob defaultFish) {
      if (defaultFish != null) {
         this.moddedFishProperty = defaultFish;
      }

      this.customMobProperties.clear();

      for (DataDefinedCatchableMob c : list) {
         for (ResourceLocation o : c.getOwners()) {
            BuiltInRegistries.ENTITY_TYPE.getOptional(o).ifPresent(e -> this.customMobProperties.put((EntityType<?>)e, c));
         }
      }
   }

   public ICatchableMob getDataCap(EntityType<?> type, boolean isFish) {
      DataDefinedCatchableMob c = this.customMobProperties.get(type);
      return c == null && isFish ? this.moddedFishProperty : c;
   }

   public ICatchableMob getCatchableMobCapOrDefault(Entity entity) {
      if (entity instanceof ICatchableMob cap) {
         return cap;
      } else {
         ICatchableMob forgeCap = SuppPlatformStuff.getForgeCap(entity, ICatchableMob.class);
         if (forgeCap != null) {
            return forgeCap;
         }

         ICatchableMob prop = this.getDataCap(entity.getType(), BucketHelper.isModdedFish(entity));
         return prop != null ? prop : ICatchableMob.DEFAULT;
      }
   }

   public boolean isCommandMob(String entity) {
      return this.commandMobs.contains(entity);
   }

   public void addCommandMob(String name) {
      this.commandMobs.add(name);
   }
}

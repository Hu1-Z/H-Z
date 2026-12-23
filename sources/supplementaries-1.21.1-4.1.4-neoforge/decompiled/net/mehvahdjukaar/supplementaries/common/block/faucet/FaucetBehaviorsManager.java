package net.mehvahdjukaar.supplementaries.common.block.faucet;

import com.google.common.base.Preconditions;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Consumer;
import net.mehvahdjukaar.moonlight.api.fluids.SoftFluid;
import net.mehvahdjukaar.moonlight.api.fluids.SoftFluidTank;
import net.mehvahdjukaar.moonlight.api.misc.SidedInstance;
import net.mehvahdjukaar.moonlight.api.misc.fake_level.FakeLevelManager;
import net.mehvahdjukaar.moonlight.api.platform.ForgeHelper;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.moonlight.api.util.FakePlayerManager;
import net.mehvahdjukaar.moonlight.api.util.Utils;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.utils.fake_level.BlockTestLevel;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class FaucetBehaviorsManager extends SimpleJsonResourceReloadListener {
   public static final Codec<Either<DataItemInteraction, DataFluidInteraction>> CODEC = Codec.either(DataItemInteraction.CODEC, DataFluidInteraction.CODEC);
   private static final Set<Consumer<FaucetBehaviorsManager.IFaucetEvent>> SERVER_LISTENERS = new HashSet<>();
   private static final SidedInstance<FaucetBehaviorsManager> INSTANCES = SidedInstance.of(FaucetBehaviorsManager::new);
   private final List<FaucetSource.BlState> blockInteractions = new ArrayList<>();
   private final List<FaucetSource.Tile> tileInteraction = new ArrayList<>();
   private final List<FaucetSource.Fluid> sourceFluidInteractions = new ArrayList<>();
   private final List<FaucetItemSource> itemInteractions = new ArrayList<>();
   private final List<FaucetTarget.BlState> targetBlockInteractions = new ArrayList<>();
   private final List<FaucetTarget.Tile> targetTileInteractions = new ArrayList<>();
   private final List<FaucetTarget.Fluid> targetFluidInteractions = new ArrayList<>();
   private final Provider registryAccess;

   public static FaucetBehaviorsManager getInstance(Provider ra) {
      return (FaucetBehaviorsManager)INSTANCES.get(ra);
   }

   public FaucetBehaviorsManager(Provider ra) {
      super(new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create(), "faucet_interactions");
      this.registryAccess = ra;
      INSTANCES.set(ra, this);
   }

   public static FaucetBehaviorsManager getInstance(@NotNull Level level) {
      Preconditions.checkNotNull(level);
      return getInstance(level.registryAccess());
   }

   public static synchronized void addRegisterFaucetInteractions(Consumer<FaucetBehaviorsManager.IFaucetEvent> listener) {
      SERVER_LISTENERS.add(listener);
   }

   @Deprecated(forRemoval = true)
   public static void prepareToTransferBottle(SoftFluidTank tempFluidHolder, SoftFluid softFluid, @Nullable CompoundTag tag) {
   }

   public Iterable<FaucetSource.BlState> getBlockInteractions() {
      return this.blockInteractions;
   }

   public Iterable<FaucetSource.Tile> getTileInteractions() {
      return this.tileInteraction;
   }

   public Iterable<FaucetSource.Fluid> getSourceFluidInteractions() {
      return this.sourceFluidInteractions;
   }

   public Iterable<FaucetItemSource> getItemInteractions() {
      return this.itemInteractions;
   }

   public Iterable<FaucetTarget.BlState> getTargetBlockInteractions() {
      return this.targetBlockInteractions;
   }

   public Iterable<FaucetTarget.Tile> getTargetTileInteractions() {
      return this.targetTileInteractions;
   }

   public Iterable<FaucetTarget.Fluid> getTargetFluidInteractions() {
      return this.targetFluidInteractions;
   }

   protected void apply(Map<ResourceLocation, JsonElement> map, ResourceManager resourceManager, ProfilerFiller profiler) {
      this.blockInteractions.clear();
      this.tileInteraction.clear();
      this.sourceFluidInteractions.clear();
      this.itemInteractions.clear();
      this.targetBlockInteractions.clear();
      this.targetTileInteractions.clear();
      this.targetFluidInteractions.clear();
      RegistryOps<JsonElement> ops = ForgeHelper.conditionalOps(JsonOps.INSTANCE, this.registryAccess, this);
      Codec<Optional<Either<DataItemInteraction, DataFluidInteraction>>> codec = ForgeHelper.conditionalCodec(CODEC);
      List<DataItemInteraction> dataInteractions = new ArrayList<>();
      List<DataFluidInteraction> dataFluidInteractions = new ArrayList<>();
      map.forEach(
         (key, json) -> {
            try {
               Either<DataItemInteraction, DataFluidInteraction> either = (Either<DataItemInteraction, DataFluidInteraction>)((Optional)codec.parse(ops, json)
                     .getOrThrow())
                  .orElseThrow();
               if (either.left().isPresent()) {
                  DataItemInteraction interaction = (DataItemInteraction)either.left().get();
                  dataInteractions.add(interaction);
               } else if (either.right().isPresent()) {
                  DataFluidInteraction interaction = (DataFluidInteraction)either.right().get();
                  dataFluidInteractions.add(interaction);
               }
            } catch (Exception e) {
               Supplementaries.LOGGER.error("Failed to parse JSON object for faucet interaction {}", key, e);
            }
         }
      );
      if (!dataFluidInteractions.isEmpty()) {
         Supplementaries.LOGGER.info("Loaded  {} custom faucet interactions", dataFluidInteractions.size() + dataInteractions.size());
      }

      dataInteractions.forEach(this::registerInteraction);
      dataFluidInteractions.forEach(this::registerInteraction);
      this.registerInteraction(new SoftFluidProviderInteraction());
      this.registerInteraction(new WaterCauldronInteraction());
      this.registerInteraction(new FullBucketCauldronInteraction(Blocks.LAVA_CAULDRON.defaultBlockState(), Items.LAVA_BUCKET.getDefaultInstance()));
      this.registerInteraction(new PowderSnowCauldronInteraction());
      this.registerInteraction(new BeehiveInteraction());
      this.registerInteraction(new SoftFluidTankInteraction());
      this.registerInteraction(new APIFluidTankInteraction());
      this.registerInteraction(new BrewingStandInteraction());
      this.registerInteraction(new FiniteFluidInteraction());
      this.registerInteraction(new LiquidBlockInteraction());
      this.registerInteraction(new SpongeInteraction());
      this.registerInteraction(new XPDroppingInteraction());
      this.registerInteraction(new ConcreteInteraction());
      this.registerInteraction(new MudInteraction());
      this.registerInteraction(new ContainerItemInteraction());
      if (CompatHandler.AUTUMNITY) {
         this.registerInteraction(new SappyLogInteraction());
      }

      SERVER_LISTENERS.forEach(l -> l.accept(this::registerInteraction));
      MinecraftServer currentServer = PlatHelper.getCurrentServer();
      if (currentServer != null) {
         ServerLevel overworld = currentServer.overworld();
         this.onLevelLoad(overworld);
      }
   }

   public void onLevelLoad(ServerLevel level) {
      BlockTestLevel testLevel = BlockTestLevel.get(level);

      try {
         Player player = FakePlayerManager.getDefault(testLevel);
         InteractionHand hand = InteractionHand.MAIN_HAND;
         BlockState emptyCauldron = Blocks.CAULDRON.defaultBlockState();

         for (Entry<Item, CauldronInteraction> e : CauldronInteraction.EMPTY.map().entrySet()) {
            Item i = e.getKey();
            CauldronInteraction interaction = e.getValue();
            if (!Utils.getID(i).getNamespace().equals("minecraft")) {
               testLevel.setup();
               ItemStack fullBucket = i.getDefaultInstance();
               ItemStack fullBucketCopy = fullBucket.copy();
               player.setItemInHand(hand, fullBucket);
               interaction.interact(emptyCauldron, testLevel, BlockPos.ZERO, player, hand, fullBucket);
               BlockState fullCauldron = testLevel.blockState;
               if (fullCauldron != null && (!fullCauldron.hasProperty(LayeredCauldronBlock.LEVEL) || !PlatHelper.getPlatform().isForge())) {
                  this.registerInteraction(new FullBucketCauldronInteraction(fullCauldron, fullBucketCopy));
               }
            }
         }
      } finally {
         testLevel.setup();
         testLevel.setup();
         FakeLevelManager.invalidate(testLevel);
      }
   }

   protected void registerInteraction(Object interaction) {
      boolean success = false;
      if (interaction instanceof FaucetSource.BlState bs) {
         this.blockInteractions.add(bs);
         success = true;
      }

      if (interaction instanceof FaucetSource.Tile ts) {
         this.tileInteraction.add(ts);
         success = true;
      }

      if (interaction instanceof FaucetSource.Fluid bs) {
         this.sourceFluidInteractions.add(bs);
         success = true;
      }

      if (interaction instanceof FaucetTarget.BlState tb) {
         this.targetBlockInteractions.add(tb);
         success = true;
      }

      if (interaction instanceof FaucetTarget.Tile tt) {
         this.targetTileInteractions.add(tt);
         success = true;
      }

      if (interaction instanceof FaucetTarget.Fluid tf) {
         this.targetFluidInteractions.add(tf);
         success = true;
      }

      if (interaction instanceof FaucetItemSource is) {
         this.itemInteractions.add(is);
         success = true;
      }

      if (!success) {
         throw new UnsupportedOperationException("Unsupported faucet interaction class: " + interaction.getClass().getSimpleName());
      }
   }

   public interface IFaucetEvent {
      void registerInteraction(Object var1);
   }
}

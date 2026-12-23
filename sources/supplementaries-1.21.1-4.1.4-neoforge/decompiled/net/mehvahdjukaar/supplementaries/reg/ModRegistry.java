package net.mehvahdjukaar.supplementaries.reg;

import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.mehvahdjukaar.moonlight.api.block.ModStairBlock;
import net.mehvahdjukaar.moonlight.api.misc.RegSupplier;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.moonlight.api.platform.RegHelper;
import net.mehvahdjukaar.moonlight.api.platform.RegHelper.VariantType;
import net.mehvahdjukaar.moonlight.api.set.wood.WoodType;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties;
import net.mehvahdjukaar.supplementaries.common.block.blocks.AshLayerBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.AshenBasaltBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.BambooSpikesBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.BarnaclesBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.BellowsBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.BlackboardBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.BlazeRodBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.BlockGeneratorBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.BookPileBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.BookPileHorizontalBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.BreezeRodBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.BubbleBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.CageBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.CannonBallBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.CannonBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.ClockBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.CogBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.ConfettiLitterBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.CrankBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.CrystalDisplayBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.DirectionalSlabBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.DoormatBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.EndLampBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.EndermanSkullBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.EndermanSkullWallBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.FaucetBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.FeatherBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.FirePitBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.FlaxBaleBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.FlaxBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.FlintBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.FlippedBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.FlowerBoxBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.FodderBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.FrameBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.FrameBraceBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.GlobeBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.GobletBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.GoldDoorBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.GoldTrapdoorBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.GravelBricksBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.GrouperBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.GunpowderBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.HourGlassBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.IronGateBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.ItemShelfBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.JarBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.JarBoatBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.LockBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.LunchBoxBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.MovingPulleyBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.MovingSlidyBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.MovingSlidyBlockSource;
import net.mehvahdjukaar.supplementaries.common.block.blocks.NetheriteDoorBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.NetheriteTrapdoorBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.NoticeBoardBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.PancakeBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.PedestalBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.PignataAnchorBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.PlanterBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.PresentBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.PulleyBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.RakedGravelBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.RedstoneIlluminatorBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.RedstoneLanternBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.RelayerBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.RopeBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.RopeBuntingBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.RopeKnotBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.SackBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.SafeBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.SconceBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.SconceLeverBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.SconceWallBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.SignPostBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.SignPostWallBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.SlidyBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.SoapBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.SpeakerBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.SpiderSkullBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.SpiderSkullWallBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.SpringLauncherArmBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.SpringLauncherBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.SpringLauncherHeadBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.StatueBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.StickBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.StructureTempBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.SugarBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.SusGravelBricksBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.TrappedPresentBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.TurnTableBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.UrnBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.WickerFenceBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.WildFlaxBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.WindVaneBlock;
import net.mehvahdjukaar.supplementaries.common.block.tiles.BambooSpikesBlockTile;
import net.mehvahdjukaar.supplementaries.common.block.tiles.BellowsBlockTile;
import net.mehvahdjukaar.supplementaries.common.block.tiles.BlackboardBlockTile;
import net.mehvahdjukaar.supplementaries.common.block.tiles.BlockGeneratorBlockTile;
import net.mehvahdjukaar.supplementaries.common.block.tiles.BookPileBlockTile;
import net.mehvahdjukaar.supplementaries.common.block.tiles.BubbleBlockTile;
import net.mehvahdjukaar.supplementaries.common.block.tiles.BuntingBlockTile;
import net.mehvahdjukaar.supplementaries.common.block.tiles.CageBlockTile;
import net.mehvahdjukaar.supplementaries.common.block.tiles.CannonBlockTile;
import net.mehvahdjukaar.supplementaries.common.block.tiles.ClockBlockTile;
import net.mehvahdjukaar.supplementaries.common.block.tiles.DoormatBlockTile;
import net.mehvahdjukaar.supplementaries.common.block.tiles.EndermanSkullBlockTile;
import net.mehvahdjukaar.supplementaries.common.block.tiles.FaucetBlockTile;
import net.mehvahdjukaar.supplementaries.common.block.tiles.FlagBlockTile;
import net.mehvahdjukaar.supplementaries.common.block.tiles.FlowerBoxBlockTile;
import net.mehvahdjukaar.supplementaries.common.block.tiles.FrameBlockTile;
import net.mehvahdjukaar.supplementaries.common.block.tiles.GlobeBlockTile;
import net.mehvahdjukaar.supplementaries.common.block.tiles.GobletBlockTile;
import net.mehvahdjukaar.supplementaries.common.block.tiles.HourGlassBlockTile;
import net.mehvahdjukaar.supplementaries.common.block.tiles.ItemShelfBlockTile;
import net.mehvahdjukaar.supplementaries.common.block.tiles.JarBlockTile;
import net.mehvahdjukaar.supplementaries.common.block.tiles.JarBoatTile;
import net.mehvahdjukaar.supplementaries.common.block.tiles.KeyLockableTile;
import net.mehvahdjukaar.supplementaries.common.block.tiles.LunchBoxBlockTile;
import net.mehvahdjukaar.supplementaries.common.block.tiles.MovingPulleyBlockEntity;
import net.mehvahdjukaar.supplementaries.common.block.tiles.MovingSlidyBlockEntity;
import net.mehvahdjukaar.supplementaries.common.block.tiles.NoticeBoardBlockTile;
import net.mehvahdjukaar.supplementaries.common.block.tiles.PedestalBlockTile;
import net.mehvahdjukaar.supplementaries.common.block.tiles.PresentBlockTile;
import net.mehvahdjukaar.supplementaries.common.block.tiles.PulleyBlockTile;
import net.mehvahdjukaar.supplementaries.common.block.tiles.RopeKnotBlockTile;
import net.mehvahdjukaar.supplementaries.common.block.tiles.SackBlockTile;
import net.mehvahdjukaar.supplementaries.common.block.tiles.SafeBlockTile;
import net.mehvahdjukaar.supplementaries.common.block.tiles.SignPostBlockTile;
import net.mehvahdjukaar.supplementaries.common.block.tiles.SpeakerBlockTile;
import net.mehvahdjukaar.supplementaries.common.block.tiles.SpiderSkullBlockTile;
import net.mehvahdjukaar.supplementaries.common.block.tiles.SpringLauncherArmBlockTile;
import net.mehvahdjukaar.supplementaries.common.block.tiles.StatueBlockTile;
import net.mehvahdjukaar.supplementaries.common.block.tiles.StructureTempBlockTile;
import net.mehvahdjukaar.supplementaries.common.block.tiles.SusGravelBricksTile;
import net.mehvahdjukaar.supplementaries.common.block.tiles.TrappedPresentBlockTile;
import net.mehvahdjukaar.supplementaries.common.block.tiles.TurnTableBlockTile;
import net.mehvahdjukaar.supplementaries.common.block.tiles.UrnBlockTile;
import net.mehvahdjukaar.supplementaries.common.block.tiles.WindVaneBlockTile;
import net.mehvahdjukaar.supplementaries.common.entities.BombEntity;
import net.mehvahdjukaar.supplementaries.common.items.AltimeterItem;
import net.mehvahdjukaar.supplementaries.common.items.AntiqueInkItem;
import net.mehvahdjukaar.supplementaries.common.items.BambooSpikesTippedItem;
import net.mehvahdjukaar.supplementaries.common.items.BlackboardItem;
import net.mehvahdjukaar.supplementaries.common.items.BombItem;
import net.mehvahdjukaar.supplementaries.common.items.BubbleBlowerItem;
import net.mehvahdjukaar.supplementaries.common.items.CageItem;
import net.mehvahdjukaar.supplementaries.common.items.CandyItem;
import net.mehvahdjukaar.supplementaries.common.items.CannonBallItem;
import net.mehvahdjukaar.supplementaries.common.items.CannonBoatItem;
import net.mehvahdjukaar.supplementaries.common.items.ConfettiPopperItem;
import net.mehvahdjukaar.supplementaries.common.items.DispenserMinecartItem;
import net.mehvahdjukaar.supplementaries.common.items.EmptySliceMapItem;
import net.mehvahdjukaar.supplementaries.common.items.EndermanHeadItem;
import net.mehvahdjukaar.supplementaries.common.items.FluteItem;
import net.mehvahdjukaar.supplementaries.common.items.HatStandItem;
import net.mehvahdjukaar.supplementaries.common.items.JarItem;
import net.mehvahdjukaar.supplementaries.common.items.KeyItem;
import net.mehvahdjukaar.supplementaries.common.items.LunchBoxItem;
import net.mehvahdjukaar.supplementaries.common.items.PancakeItem;
import net.mehvahdjukaar.supplementaries.common.items.PignataItem;
import net.mehvahdjukaar.supplementaries.common.items.PresentItem;
import net.mehvahdjukaar.supplementaries.common.items.QuiverItem;
import net.mehvahdjukaar.supplementaries.common.items.RopeArrowItem;
import net.mehvahdjukaar.supplementaries.common.items.RopeItem;
import net.mehvahdjukaar.supplementaries.common.items.SackItem;
import net.mehvahdjukaar.supplementaries.common.items.SafeItem;
import net.mehvahdjukaar.supplementaries.common.items.SignPostItem;
import net.mehvahdjukaar.supplementaries.common.items.SlingshotItem;
import net.mehvahdjukaar.supplementaries.common.items.SoapItem;
import net.mehvahdjukaar.supplementaries.common.items.SugarCubeItem;
import net.mehvahdjukaar.supplementaries.common.items.TimberFrameItem;
import net.mehvahdjukaar.supplementaries.common.items.TrappedPresentItem;
import net.mehvahdjukaar.supplementaries.common.items.WrenchItem;
import net.mehvahdjukaar.supplementaries.common.items.components.LunchBaskedContent;
import net.mehvahdjukaar.supplementaries.common.items.components.QuiverContent;
import net.mehvahdjukaar.supplementaries.common.items.loot.BlockTagCondition;
import net.mehvahdjukaar.supplementaries.common.items.loot.RandomArrowFunction;
import net.mehvahdjukaar.supplementaries.common.items.loot.RandomEnchantFunction;
import net.mehvahdjukaar.supplementaries.common.items.loot.SetChargesFunction;
import net.mehvahdjukaar.supplementaries.common.misc.effects.FlammableEffect;
import net.mehvahdjukaar.supplementaries.common.misc.effects.OverencumberedEffect;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.mehvahdjukaar.supplementaries.integration.FarmersDelightCompat;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ColorRGBA;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.flag.FeatureFlag;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BannerPatternItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.EitherHolder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.JukeboxPlayable;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SmithingTemplateItem;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.armortrim.TrimPattern;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockBehaviour.OffsetType;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;

public class ModRegistry {
   public static final Supplier<LootItemFunctionType<RandomEnchantFunction>> CURSE_LOOT_FUNCTION = RegHelper.registerLootFunction(
      Supplementaries.res("curse_loot"), RandomEnchantFunction.CODEC
   );
   public static final Supplier<LootItemFunctionType<RandomArrowFunction>> RANDOM_ARROW_FUNCTION = RegHelper.registerLootFunction(
      Supplementaries.res("random_arrows"), RandomArrowFunction.CODEC
   );
   public static final Supplier<LootItemFunctionType<SetChargesFunction>> SET_CHARGES_FUNCTION = RegHelper.registerLootFunction(
      Supplementaries.res("set_charges"), SetChargesFunction.CODEC
   );
   public static final Supplier<LootItemConditionType> BLOCK_TAG_CONDITION = RegHelper.registerLootCondition(
      Supplementaries.res("block_tag"), () -> BlockTagCondition.CODEC
   );
   public static final RegSupplier<MobEffect> OVERENCUMBERED = RegHelper.registerEffect(Supplementaries.res("overencumbered"), OverencumberedEffect::new);
   public static final RegSupplier<MobEffect> FLAMMABLE = RegHelper.registerEffect(Supplementaries.res("flammable"), FlammableEffect::new);
   public static final Supplier<Item> PLUNDERER_SPAWN_EGG_ITEM = RegUtils.regItem(
      "plunderer_spawn_egg", () -> PlatHelper.newSpawnEgg(ModEntities.PLUNDERER, 7034693, 15244900, new Properties())
   );
   public static final Supplier<Item> DISPENSER_MINECART_ITEM = RegUtils.regItem(
      "dispenser_minecart", () -> new DispenserMinecartItem(new Properties().stacksTo(1))
   );
   public static final Supplier<Item> BOMB_ITEM = RegUtils.regItem("bomb", () -> new BombItem(new Properties()));
   public static final Supplier<Item> BOMB_BLUE_ITEM = RegUtils.regItem(
      "bomb_blue", () -> new BombItem(new Properties().rarity(Rarity.RARE), BombEntity.BombType.BLUE, true)
   );
   public static final Supplier<RopeArrowItem> ROPE_ARROW_ITEM = RegUtils.regItem(
      "rope_arrow",
      () -> new RopeArrowItem(
         CommonConfigs.Tools.ROPE_ARROW_CAPACITY.get(),
         new Properties()
            .component(ModComponents.CHARGES.get(), CommonConfigs.Tools.ROPE_ARROW_CAPACITY.get())
            .component(ModComponents.MAX_CHARGES.get(), CommonConfigs.Tools.ROPE_ARROW_CAPACITY.get())
      )
   );
   public static final Supplier<Item> BUBBLE_BLOWER = RegUtils.regItem(
      "bubble_blower",
      () -> new BubbleBlowerItem(
         new Properties()
            .component(ModComponents.CHARGES.get(), 0)
            .component(ModComponents.MAX_CHARGES.get(), CommonConfigs.Tools.BUBBLE_BLOWER_MAX_CHARGES.get())
            .stacksTo(1)
      )
   );
   public static final Supplier<Item> SLINGSHOT_ITEM = RegUtils.regItem("slingshot", () -> new SlingshotItem(new Properties().stacksTo(1).durability(192)));
   public static final Supplier<Block> CONFETTI_LITTER = RegUtils.<Block>regBlock(
      "confetti_litter",
      () -> new ConfettiLitterBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.of()
            .mapColor(MapColor.NONE)
            .sound(SoundType.AZALEA_LEAVES)
            .strength(0.0F, 0.0F)
            .forceSolidOff()
            .noOcclusion()
      )
   );
   public static final Supplier<Item> CONFETTI_POPPER = RegUtils.regItem(
      "confetti_popper", () -> new ConfettiPopperItem(CONFETTI_LITTER.get(), new Properties())
   );
   public static final Supplier<Item> FLUTE_ITEM = RegUtils.regItem("flute", () -> new FluteItem(new Properties().stacksTo(1).durability(64)));
   public static final Supplier<KeyItem> KEY_ITEM = RegUtils.regItem("key", () -> new KeyItem(new Properties()));
   public static final Supplier<Item> CANDY_ITEM = RegUtils.regItem("candy", () -> new CandyItem(new Properties()));
   public static final Supplier<Item> ANTIQUE_INK = RegUtils.regItem("antique_ink", () -> new AntiqueInkItem(new Properties()));
   public static final Supplier<Item> WRENCH = RegUtils.regItem(
      "wrench", () -> new WrenchItem(new Properties().stacksTo(1).attributes(AxeItem.createAttributes(Tiers.WOOD, 2.5F, -2.0F)).durability(200))
   );
   public static final Supplier<QuiverItem> QUIVER_ITEM = RegUtils.regItem(
      "quiver",
      () -> new QuiverItem(
         new Properties()
            .stacksTo(1)
            .component(ModComponents.QUIVER_CONTENT.get(), QuiverContent.empty(CommonConfigs.Tools.QUIVER_SLOTS.get()))
            .rarity(Rarity.RARE)
      )
   );
   public static final Supplier<LunchBoxItem> LUNCH_BASKET_ITEM = RegUtils.regItem(
      "lunch_basket",
      () -> new LunchBoxItem(
         new Properties().component(ModComponents.LUNCH_BASKET_CONTENT.get(), LunchBaskedContent.empty(CommonConfigs.Tools.LUNCH_BOX_SLOTS.get())).stacksTo(1)
      )
   );
   public static final Supplier<Block> LUNCH_BASKET = RegUtils.<Block>regBlock(
      "lunch_basket",
      () -> new LunchBoxBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).sound(SoundType.BAMBOO).instabreak()
      )
   );
   public static final Supplier<BlockEntityType<LunchBoxBlockTile>> LUNCH_BASKET_TILE = RegUtils.regTile(
      "lunch_basket", () -> PlatHelper.newBlockEntityType(LunchBoxBlockTile::new, new Block[]{LUNCH_BASKET.get()})
   );
   public static final Supplier<Item> DRAGON_PATTERN = RegUtils.regItem(
      "dragon_banner_pattern", () -> new BannerPatternItem(ModTags.PATTERN_ITEM_DRAGON, new Properties().stacksTo(1).rarity(Rarity.RARE))
   );
   public static final Supplier<Item> ALTIMETER_ITEM = RegUtils.regItem("altimeter", () -> new AltimeterItem(new Properties()));
   public static final Supplier<Item> SLICE_MAP = RegUtils.regItem("slice_map", () -> new EmptySliceMapItem(new Properties()));
   public static final ResourceKey<TrimPattern> BLAST_TRIM = ResourceKey.create(Registries.TRIM_PATTERN, Supplementaries.res("blast"));
   public static final Supplier<Item> BLAST_TRIM_TEMPLATE = RegUtils.regItem(
      "blast_armor_trim_smithing_template", () -> SmithingTemplateItem.createArmorTrimTemplate(BLAST_TRIM, new FeatureFlag[0])
   );
   public static final Supplier<Block> WAY_SIGN = RegUtils.<Block>regBlock(
      "way_sign",
      () -> {
         net.minecraft.world.level.block.state.BlockBehaviour.Properties p = net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(
               Blocks.OAK_PLANKS
            )
            .noOcclusion();
         return new SignPostBlock(p);
      }
   );
   public static final Supplier<Block> WAY_SIGN_WALL = RegUtils.<Block>regBlock(
      "way_sign_wall",
      () -> {
         net.minecraft.world.level.block.state.BlockBehaviour.Properties p = net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(
            Blocks.OAK_SIGN
         );
         return new SignPostWallBlock(p);
      }
   );
   public static final Supplier<BlockEntityType<SignPostBlockTile>> WAY_SIGN_TILE = RegUtils.regTile(
      "way_sign", () -> PlatHelper.newBlockEntityType(SignPostBlockTile::new, new Block[]{WAY_SIGN.get(), WAY_SIGN_WALL.get()})
   );
   public static final Map<WoodType, SignPostItem> WAY_SIGN_ITEMS = new Object2ObjectLinkedOpenHashMap();
   public static final Map<DyeColor, Supplier<Block>> FLAGS = RegUtils.registerFlags("flag");
   public static final Supplier<BlockEntityType<FlagBlockTile>> FLAG_TILE = RegUtils.regTile(
      "flag", () -> PlatHelper.newBlockEntityType(FlagBlockTile::new, FLAGS.values().stream().map(Supplier::get).toArray(Block[]::new))
   );
   public static final Map<DyeColor, Supplier<Block>> PRESENTS = RegUtils.registerPresents("present", PresentBlock::new, PresentItem::new);
   public static final Supplier<BlockEntityType<PresentBlockTile>> PRESENT_TILE = RegUtils.regTile(
      "present", () -> PlatHelper.newBlockEntityType(PresentBlockTile::new, PRESENTS.values().stream().map(Supplier::get).toArray(Block[]::new))
   );
   public static final Map<DyeColor, Supplier<Block>> TRAPPED_PRESENTS = RegUtils.registerPresents(
      "trapped_present", TrappedPresentBlock::new, TrappedPresentItem::new
   );
   public static final Supplier<BlockEntityType<TrappedPresentBlockTile>> TRAPPED_PRESENT_TILE = RegUtils.regTile(
      "trapped_present",
      () -> PlatHelper.newBlockEntityType(TrappedPresentBlockTile::new, TRAPPED_PRESENTS.values().stream().map(Supplier::get).toArray(Block[]::new))
   );
   public static final Map<DyeColor, Supplier<Block>> AWNINGS = RegUtils.registerAwnings("awning");
   public static final Map<WoodType, CannonBoatItem> CANNON_BOAT_ITEMS = new Object2ObjectLinkedOpenHashMap();
   public static final Supplier<PlanterBlock> PLANTER = RegUtils.regWithItem(
      "planter",
      () -> CompatHandler.FARMERS_DELIGHT
         ? FarmersDelightCompat.makePlanterRich()
         : new PlanterBlock(
            net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.TERRACOTTA)
               .mapColor(MapColor.TERRACOTTA_RED)
               .strength(2.0F, 6.0F)
         )
   );
   public static final Supplier<Block> PEDESTAL = RegUtils.<Block>regWithItem(
      "pedestal", () -> new PedestalBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICKS))
   );
   public static final Supplier<BlockEntityType<PedestalBlockTile>> PEDESTAL_TILE = RegUtils.regTile(
      "pedestal", () -> PlatHelper.newBlockEntityType(PedestalBlockTile::new, new Block[]{PEDESTAL.get()})
   );
   public static final Supplier<Block> NOTICE_BOARD = RegUtils.<Block>regWithItem(
      "notice_board",
      () -> new NoticeBoardBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.BARREL).isRedstoneConductor(RegUtils.NEVER))
   );
   public static final Supplier<BlockEntityType<NoticeBoardBlockTile>> NOTICE_BOARD_TILE = RegUtils.regTile(
      "notice_board", () -> PlatHelper.newBlockEntityType(NoticeBoardBlockTile::new, new Block[]{NOTICE_BOARD.get()})
   );
   public static final Supplier<Block> FINE_WOOD = RegUtils.<Block>regWithItem(
      "fine_wood", () -> new RotatedPillarBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.ACACIA_STAIRS))
   );
   public static final Supplier<Block> FINE_WOOD_STAIRS = RegUtils.<Block>regWithItem(
      "fine_wood_stairs", () -> new ModStairBlock(FINE_WOOD, net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.ACACIA_STAIRS))
   );
   public static final Supplier<Block> FINE_WOOD_SLAB = RegUtils.<Block>regWithItem(
      "fine_wood_slab", () -> new DirectionalSlabBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.ACACIA_STAIRS))
   );
   public static final Supplier<Block> SAFE = RegUtils.<Block>regBlock(
      "safe",
      () -> new SafeBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.NETHERITE_BLOCK).pushReaction(PushReaction.BLOCK))
   );
   public static final Supplier<BlockEntityType<SafeBlockTile>> SAFE_TILE = RegUtils.regTile(
      "safe", () -> PlatHelper.newBlockEntityType(SafeBlockTile::new, new Block[]{SAFE.get()})
   );
   public static final Supplier<Item> SAFE_ITEM = RegUtils.regItem(
      "safe", () -> new SafeItem(SAFE.get(), new Properties().stacksTo(1).component(DataComponents.CONTAINER, ItemContainerContents.EMPTY).fireResistant())
   );
   public static final Supplier<Block> CAGE = RegUtils.<Block>regBlock(
      "cage",
      () -> new CageBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL)
            .pushReaction(PushReaction.DESTROY)
            .strength(3.0F, 6.0F)
            .sound(SoundType.METAL)
            .noOcclusion()
      )
   );
   public static final Supplier<BlockEntityType<CageBlockTile>> CAGE_TILE = RegUtils.regTile(
      "cage", () -> PlatHelper.newBlockEntityType(CageBlockTile::new, new Block[]{CAGE.get()})
   );
   public static final Supplier<Item> CAGE_ITEM = RegUtils.regItem("cage", () -> new CageItem(CAGE.get(), new Properties().stacksTo(16)));
   public static final Supplier<Block> JAR = RegUtils.<Block>regBlock(
      "jar",
      () -> new JarBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS)
            .pushReaction(PushReaction.DESTROY)
            .strength(0.5F, 1.0F)
            .sound(ModSounds.JAR)
      )
   );
   public static final Supplier<BlockEntityType<JarBlockTile>> JAR_TILE = RegUtils.regTile(
      "jar", () -> PlatHelper.newBlockEntityType(JarBlockTile::new, new Block[]{JAR.get()})
   );
   public static final Supplier<Item> JAR_ITEM = RegUtils.regItem("jar", () -> new JarItem(JAR.get(), new Properties().stacksTo(16)));
   public static final Supplier<Block> SACK = RegUtils.<Block>regBlock(
      "sack",
      () -> new SackBlock(
         new ColorRGBA(12226410),
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.WHITE_WOOL)
            .mapColor(MapColor.WOOD)
            .pushReaction(PushReaction.DESTROY)
            .strength(0.8F)
            .sound(ModSounds.SACK)
      )
   );
   public static final Supplier<BlockEntityType<SackBlockTile>> SACK_TILE = RegUtils.regTile(
      "sack", () -> PlatHelper.newBlockEntityType(SackBlockTile::new, new Block[]{SACK.get()})
   );
   public static final Supplier<Item> SACK_ITEM = RegUtils.regItem(
      "sack", () -> new SackItem(SACK.get(), new Properties().stacksTo(1).component(DataComponents.CONTAINER, ItemContainerContents.EMPTY))
   );
   public static final Supplier<Block> BLACKBOARD = RegUtils.<Block>regBlock(
      "blackboard",
      () -> new BlackboardBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(2.0F, 3.0F))
   );
   public static final Supplier<BlockEntityType<BlackboardBlockTile>> BLACKBOARD_TILE = RegUtils.regTile(
      "blackboard", () -> PlatHelper.newBlockEntityType(BlackboardBlockTile::new, new Block[]{BLACKBOARD.get()})
   );
   public static final Supplier<Item> BLACKBOARD_ITEM = RegUtils.regItem("blackboard", () -> new BlackboardItem(BLACKBOARD.get(), new Properties()));
   public static final Supplier<Block> GLOBE = RegUtils.<Block>regBlock(
      "globe",
      () -> new GlobeBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.of()
            .noOcclusion()
            .mapColor(MapColor.TERRACOTTA_ORANGE)
            .sound(SoundType.METAL)
            .strength(2.0F, 4.0F)
      )
   );
   public static final Supplier<Item> GLOBE_ITEM = RegUtils.regItem("globe", () -> new BlockItem(GLOBE.get(), new Properties().rarity(Rarity.RARE)));
   public static final Supplier<Block> GLOBE_SEPIA = RegUtils.<Block>regBlock(
      "globe_sepia", () -> new GlobeBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy((BlockBehaviour)GLOBE.get()))
   );
   public static final Supplier<Item> GLOBE_SEPIA_ITEM = RegUtils.regItem(
      "globe_sepia", () -> new BlockItem(GLOBE_SEPIA.get(), new Properties().rarity(Rarity.RARE))
   );
   public static final Supplier<BlockEntityType<GlobeBlockTile>> GLOBE_TILE = RegUtils.regTile(
      "globe", () -> PlatHelper.newBlockEntityType(GlobeBlockTile::new, new Block[]{GLOBE.get(), GLOBE_SEPIA.get()})
   );
   public static final Supplier<Block> SCONCE = RegUtils.<Block>regBlock(
      "sconce",
      () -> new SconceBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.of()
            .noCollission()
            .noOcclusion()
            .pushReaction(PushReaction.DESTROY)
            .instabreak()
            .sound(SoundType.LANTERN),
         14,
         () -> ParticleTypes.FLAME
      )
   );
   public static final Supplier<Block> SCONCE_WALL = RegUtils.<Block>regBlock(
      "sconce_wall",
      () -> new SconceWallBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy((BlockBehaviour)SCONCE.get()).dropsLike(SCONCE.get()),
         () -> ParticleTypes.FLAME
      )
   );
   public static final Supplier<Item> SCONCE_ITEM = RegUtils.regItem(
      "sconce", () -> new StandingAndWallBlockItem(SCONCE.get(), SCONCE_WALL.get(), new Properties(), Direction.DOWN)
   );
   public static final Supplier<Block> SCONCE_SOUL = RegUtils.<Block>regBlock(
      "sconce_soul",
      () -> new SconceBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy((BlockBehaviour)SCONCE.get()), 10, () -> ParticleTypes.SOUL_FIRE_FLAME
      )
   );
   public static final Supplier<Block> SCONCE_WALL_SOUL = RegUtils.<Block>regBlock(
      "sconce_wall_soul",
      () -> new SconceWallBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy((BlockBehaviour)SCONCE_SOUL.get()).dropsLike(SCONCE_SOUL.get()),
         () -> ParticleTypes.SOUL_FIRE_FLAME
      )
   );
   public static final Supplier<Item> SCONCE_ITEM_SOUL = RegUtils.regItem(
      "sconce_soul", () -> new StandingAndWallBlockItem(SCONCE_SOUL.get(), SCONCE_WALL_SOUL.get(), new Properties(), Direction.DOWN)
   );
   public static final Supplier<Block> SCONCE_GREEN = RegUtils.<Block>regBlock(
      "sconce_green",
      () -> new SconceBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy((BlockBehaviour)SCONCE.get()), 14, ModParticles.GREEN_FLAME
      )
   );
   public static final Supplier<Block> SCONCE_WALL_GREEN = RegUtils.<Block>regBlock(
      "sconce_wall_green",
      () -> new SconceWallBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy((BlockBehaviour)SCONCE.get()).dropsLike(SCONCE_GREEN.get()),
         ModParticles.GREEN_FLAME
      )
   );
   public static final Supplier<Item> SCONCE_ITEM_GREEN = RegUtils.regItem(
      "sconce_green", () -> new StandingAndWallBlockItem(SCONCE_GREEN.get(), SCONCE_WALL_GREEN.get(), new Properties(), Direction.DOWN)
   );
   public static final Supplier<Block> SCONCE_LEVER = RegUtils.<Block>regWithItem(
      "sconce_lever",
      () -> new SconceLeverBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy((BlockBehaviour)SCONCE.get()), () -> ParticleTypes.FLAME
      )
   );
   public static final List<Supplier<Item>> SCONCES = new ArrayList<>(List.of(SCONCE_ITEM, SCONCE_ITEM_SOUL));
   public static final List<Supplier<? extends Block>> ALL_CANDLE_HOLDERS = new ArrayList<>();
   public static final Map<DyeColor, Supplier<Block>> CANDLE_HOLDERS = RegUtils.registerCandleHolders(Supplementaries.res("candle_holder"));
   public static final Supplier<RopeBlock> ROPE = RegUtils.regBlock(
      "rope",
      () -> new RopeBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.BROWN_WOOL)
            .sound(ModSounds.ROPE)
            .strength(0.25F)
            .speedFactor(0.7F)
            .noOcclusion()
      )
   );
   public static final Supplier<Block> ROPE_KNOT = RegUtils.<Block>regBlock(
      "rope_knot", () -> new RopeKnotBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_FENCE).dynamicShape())
   );
   public static final Supplier<Item> ROPE_ITEM = RegUtils.regItem("rope", () -> new RopeItem((Block)ROPE.get(), new Properties()));
   public static final Supplier<BlockEntityType<RopeKnotBlockTile>> ROPE_KNOT_TILE = RegUtils.regTile(
      "rope_knot", () -> PlatHelper.newBlockEntityType(RopeKnotBlockTile::new, new Block[]{ROPE_KNOT.get()})
   );
   public static final Map<DyeColor, Supplier<Block>> BUNTING_WALL_BLOCKS = new Object2ObjectLinkedOpenHashMap();
   public static final Map<DyeColor, Supplier<Item>> BUNTING_ITEMS = new Object2ObjectLinkedOpenHashMap();
   public static final Map<DyeColor, Supplier<Block>> BUNTING_BLOCKS = RegUtils.registerBuntings("bunting");
   public static final Supplier<RopeBuntingBlock> BUNTING_ROPE_BLOCK = RegUtils.regBlock(
      "rope_buntings",
      () -> new RopeBuntingBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy((BlockBehaviour)ROPE.get()).dropsLike((Block)ROPE.get())
      )
   );
   public static final Supplier<BlockEntityType<BuntingBlockTile>> BUNTING_TILE = RegUtils.regTile(
      "rope_buntings", () -> PlatHelper.newBlockEntityType(BuntingBlockTile::new, new Block[]{(Block)BUNTING_ROPE_BLOCK.get()})
   );
   public static final Supplier<Block> WICKER_FENCE = RegUtils.<Block>regWithItem(
      "wicker_fence",
      () -> new WickerFenceBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_FENCE)
            .mapColor(MapColor.WOOD)
            .ignitedByLava()
            .strength(0.5F)
            .sound(SoundType.SCAFFOLDING)
            .noOcclusion()
      )
   );
   public static final Supplier<Block> BAMBOO_SPIKES = RegUtils.<Block>regBlock(
      "bamboo_spikes",
      () -> new BambooSpikesBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.of()
            .pushReaction(PushReaction.NORMAL)
            .mapColor(MapColor.SAND)
            .ignitedByLava()
            .sound(SoundType.SCAFFOLDING)
            .isRedstoneConductor((a, b, c) -> false)
            .strength(2.0F)
            .noOcclusion()
      )
   );
   public static final Supplier<Item> BAMBOO_SPIKES_ITEM = RegUtils.regItem("bamboo_spikes", () -> new BlockItem(BAMBOO_SPIKES.get(), new Properties()));
   public static final Supplier<BlockEntityType<BambooSpikesBlockTile>> BAMBOO_SPIKES_TILE = RegUtils.regTile(
      "bamboo_spikes", () -> PlatHelper.newBlockEntityType(BambooSpikesBlockTile::new, new Block[]{BAMBOO_SPIKES.get()})
   );
   public static final Supplier<Item> BAMBOO_SPIKES_TIPPED_ITEM = RegUtils.regItem(
      "bamboo_spikes_tipped",
      () -> new BambooSpikesTippedItem(
         BAMBOO_SPIKES.get(),
         new Properties().component(DataComponents.POTION_CONTENTS, new PotionContents(Potions.POISON)).component(ModComponents.CHARGES.get(), 16)
      )
   );
   public static final Supplier<Block> GOBLET = RegUtils.<Block>regWithItem(
      "goblet",
      () -> new GobletBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BARS)
            .pushReaction(PushReaction.DESTROY)
            .strength(1.5F, 2.0F)
            .sound(SoundType.METAL)
      )
   );
   public static final Supplier<BlockEntityType<GobletBlockTile>> GOBLET_TILE = RegUtils.regTile(
      "goblet", () -> PlatHelper.newBlockEntityType(GobletBlockTile::new, new Block[]{GOBLET.get()})
   );
   public static final Supplier<Block> HOURGLASS = RegUtils.<Block>regWithItem(
      "hourglass",
      () -> new HourGlassBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.GOLD_BLOCK)
            .sound(SoundType.METAL)
            .strength(2.0F, 4.0F)
            .requiresCorrectToolForDrops()
      )
   );
   public static final Supplier<BlockEntityType<HourGlassBlockTile>> HOURGLASS_TILE = RegUtils.regTile(
      "hourglass", () -> PlatHelper.newBlockEntityType(HourGlassBlockTile::new, new Block[]{HOURGLASS.get()})
   );
   public static final Supplier<Block> ITEM_SHELF = RegUtils.<Block>regWithItem(
      "item_shelf",
      () -> new ItemShelfBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS)
            .sound(SoundType.WOOD)
            .strength(0.75F, 0.1F)
            .noOcclusion()
            .noCollission()
      )
   );
   public static final Supplier<BlockEntityType<ItemShelfBlockTile>> ITEM_SHELF_TILE = RegUtils.regTile(
      "item_shelf", () -> PlatHelper.newBlockEntityType(ItemShelfBlockTile::new, new Block[]{ITEM_SHELF.get()})
   );
   public static final Supplier<Block> DOORMAT = RegUtils.<Block>regWithItem(
      "doormat",
      () -> new DoormatBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.BROWN_CARPET).mapColor(MapColor.WOOD).strength(0.1F).noOcclusion()
      )
   );
   public static final Supplier<BlockEntityType<DoormatBlockTile>> DOORMAT_TILE = RegUtils.regTile(
      "doormat", () -> PlatHelper.newBlockEntityType(DoormatBlockTile::new, new Block[]{DOORMAT.get()})
   );
   public static final Supplier<Block> RAKED_GRAVEL = RegUtils.<Block>regWithItem(
      "raked_gravel",
      () -> new RakedGravelBlock(
         new ColorRGBA(-8356741),
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.GRAVEL)
            .isViewBlocking((w, s, p) -> true)
            .isSuffocating((w, s, p) -> true)
      )
   );
   public static final Supplier<Block> COG_BLOCK = RegUtils.<Block>regWithItem(
      "cog_block",
      () -> new CogBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK)
            .strength(3.0F, 6.0F)
            .sound(SoundType.COPPER)
            .requiresCorrectToolForDrops()
      )
   );
   public static final Supplier<Block> RELAYER = RegUtils.<Block>regWithItem(
      "relayer",
      () -> new RelayerBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.OBSERVER).isRedstoneConductor((s, l, p) -> false)
      )
   );
   public static final Supplier<Block> GROUPER = RegUtils.<Block>regWithItem(
      "grouper",
      () -> new GrouperBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.PRISMARINE)
            .lightLevel(s -> s.getValue(GrouperBlock.MATCH) == ModBlockProperties.GrouperMatch.NONE ? 0 : 5)
      )
   );
   public static final Supplier<Block> SPRING_LAUNCHER = RegUtils.<Block>regWithItem(
      "spring_launcher",
      () -> new SpringLauncherBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK)
            .strength(4.0F, 5.0F)
            .sound(SoundType.METAL)
            .pushReaction(PushReaction.BLOCK)
            .requiresCorrectToolForDrops()
            .isRedstoneConductor((state, reader, pos) -> !(Boolean)state.getValue(SpringLauncherBlock.EXTENDED))
            .isSuffocating((state, reader, pos) -> !(Boolean)state.getValue(SpringLauncherBlock.EXTENDED))
            .isViewBlocking((state, reader, pos) -> !(Boolean)state.getValue(SpringLauncherBlock.EXTENDED))
      )
   );
   public static final Supplier<Block> SPRING_LAUNCHER_HEAD = RegUtils.<Block>regBlock(
      "spring_launcher_head",
      () -> new SpringLauncherHeadBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK)
            .strength(4.0F, 5.0F)
            .pushReaction(PushReaction.BLOCK)
            .sound(SoundType.METAL)
            .requiresCorrectToolForDrops()
            .noLootTable()
            .jumpFactor(1.18F)
      )
   );
   public static final Supplier<Block> SPRING_LAUNCHER_ARM = RegUtils.<Block>regBlock(
      "spring_launcher_arm",
      () -> new SpringLauncherArmBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK)
            .strength(50.0F, 50.0F)
            .sound(SoundType.METAL)
            .noOcclusion()
            .noLootTable()
      )
   );
   public static final Supplier<BlockEntityType<SpringLauncherArmBlockTile>> SPRING_LAUNCHER_ARM_TILE = RegUtils.regTile(
      "spring_launcher_arm", () -> PlatHelper.newBlockEntityType(SpringLauncherArmBlockTile::new, new Block[]{SPRING_LAUNCHER_ARM.get()})
   );
   public static final Supplier<SpeakerBlock> SPEAKER_BLOCK = RegUtils.<SpeakerBlock>regWithItem(
      "speaker_block",
      () -> new SpeakerBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.NOTE_BLOCK).strength(1.0F, 2.0F).sound(SoundType.WOOD)
      )
   );
   public static final Supplier<BlockEntityType<SpeakerBlockTile>> SPEAKER_BLOCK_TILE = RegUtils.regTile(
      "speaker_block", () -> PlatHelper.newBlockEntityType(SpeakerBlockTile::new, new Block[]{SPEAKER_BLOCK.get()})
   );
   public static final Supplier<Block> TURN_TABLE = RegUtils.<Block>regWithItem(
      "turn_table", () -> new TurnTableBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).strength(0.75F, 2.0F))
   );
   public static final Supplier<BlockEntityType<TurnTableBlockTile>> TURN_TABLE_TILE = RegUtils.regTile(
      "turn_table", () -> PlatHelper.newBlockEntityType(TurnTableBlockTile::new, new Block[]{TURN_TABLE.get()})
   );
   public static final Supplier<Block> REDSTONE_ILLUMINATOR = RegUtils.<Block>regWithItem(
      "redstone_illuminator",
      () -> new RedstoneIlluminatorBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.SEA_LANTERN)
            .isRedstoneConductor(RegUtils.NEVER)
            .isValidSpawn((s, w, p, g) -> true)
            .strength(0.3F, 0.3F)
      )
   );
   public static final Supplier<Block> PULLEY_BLOCK = RegUtils.<Block>regWithItem(
      "pulley_block", () -> new PulleyBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.BARREL))
   );
   public static final Supplier<BlockEntityType<PulleyBlockTile>> PULLEY_BLOCK_TILE = RegUtils.regTile(
      "pulley_block", () -> PlatHelper.newBlockEntityType(PulleyBlockTile::new, new Block[]{PULLEY_BLOCK.get()})
   );
   public static final Supplier<Block> LOCK_BLOCK = RegUtils.<Block>regWithItem(
      "lock_block",
      () -> new LockBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK)
            .requiresCorrectToolForDrops()
            .strength(5.0F)
            .isRedstoneConductor((blockState, blockGetter, blockPos) -> false)
            .sound(SoundType.METAL)
      )
   );
   public static final Supplier<Block> BELLOWS = RegUtils.<Block>regWithItem(
      "bellows",
      () -> new BellowsBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS)
            .mapColor(MapColor.COLOR_BROWN)
            .isViewBlocking(RegUtils.NEVER)
            .forceSolidOn()
            .isRedstoneConductor(RegUtils.NEVER)
            .dynamicShape()
            .strength(3.0F, 3.0F)
            .sound(SoundType.WOOD)
            .noOcclusion()
      )
   );
   public static final Supplier<BlockEntityType<BellowsBlockTile>> BELLOWS_TILE = RegUtils.regTile(
      "bellows", () -> PlatHelper.newBlockEntityType(BellowsBlockTile::new, new Block[]{BELLOWS.get()})
   );
   public static final Supplier<Block> CLOCK_BLOCK = RegUtils.<Block>regWithItem(
      "clock_block",
      () -> new ClockBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_PLANKS).strength(3.0F, 6.0F).lightLevel(state -> 1)
      )
   );
   public static final Supplier<BlockEntityType<ClockBlockTile>> CLOCK_BLOCK_TILE = RegUtils.regTile(
      "clock_block", () -> PlatHelper.newBlockEntityType(ClockBlockTile::new, new Block[]{CLOCK_BLOCK.get()})
   );
   public static final Supplier<Block> CRYSTAL_DISPLAY = RegUtils.<Block>regWithItem(
      "crystal_display",
      () -> new CrystalDisplayBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE).sound(SoundType.POLISHED_DEEPSLATE).strength(0.5F, 0.5F)
      )
   );
   public static final Supplier<Block> CRANK = RegUtils.<Block>regWithItem(
      "crank",
      () -> new CrankBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.of()
            .mapColor(MapColor.NONE)
            .pushReaction(PushReaction.DESTROY)
            .strength(0.6F, 0.6F)
            .noCollission()
            .noOcclusion()
      )
   );
   public static final Supplier<Block> WIND_VANE = RegUtils.<Block>regWithItem(
      "wind_vane",
      () -> new WindVaneBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BARS)
            .strength(5.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .noOcclusion()
      )
   );
   public static final Supplier<BlockEntityType<WindVaneBlockTile>> WIND_VANE_TILE = RegUtils.regTile(
      "wind_vane", () -> PlatHelper.newBlockEntityType(WindVaneBlockTile::new, new Block[]{WIND_VANE.get()})
   );
   public static final Supplier<Item> PIGNATA = RegUtils.regItem("pignata", () -> new PignataItem(new Properties().stacksTo(16)));
   public static final Supplier<Block> PIGNATA_ANCHOR = RegUtils.<Block>regBlock(
      "pignata_anchor",
      () -> new PignataAnchorBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.of()
            .noCollission()
            .noOcclusion()
            .instabreak()
            .randomTicks()
            .forceSolidOn()
            .noLootTable()
            .pushReaction(PushReaction.NORMAL)
            .sound(SoundType.WOOL)
      )
   );
   public static final Supplier<Block> FAUCET = RegUtils.<Block>regWithItem(
      "faucet",
      () -> new FaucetBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BARS).strength(3.0F, 4.8F).noOcclusion())
   );
   public static final Supplier<BlockEntityType<FaucetBlockTile>> FAUCET_TILE = RegUtils.regTile(
      "faucet", () -> PlatHelper.newBlockEntityType(FaucetBlockTile::new, new Block[]{FAUCET.get()})
   );
   public static final Supplier<Block> GOLD_DOOR = RegUtils.<Block>regWithItem(
      "gold_door", () -> new GoldDoorBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.GOLD_BLOCK).noOcclusion())
   );
   public static final Supplier<Block> GOLD_TRAPDOOR = RegUtils.<Block>regWithItem(
      "gold_trapdoor",
      () -> new GoldTrapdoorBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy((BlockBehaviour)GOLD_DOOR.get()).isValidSpawn((a, b, c, d) -> false)
      )
   );
   public static final Supplier<Block> NETHERITE_DOOR = RegUtils.<Block>regBlock(
      "netherite_door",
      () -> new NetheriteDoorBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.NETHERITE_BLOCK).noOcclusion())
   );
   public static final Supplier<Item> NETHERITE_DOOR_ITEM = RegUtils.regItem(
      "netherite_door", () -> new BlockItem(NETHERITE_DOOR.get(), new Properties().fireResistant())
   );
   public static final Supplier<Block> NETHERITE_TRAPDOOR = RegUtils.<Block>regBlock(
      "netherite_trapdoor",
      () -> new NetheriteTrapdoorBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy((BlockBehaviour)NETHERITE_DOOR.get())
            .noOcclusion()
            .isValidSpawn((a, b, c, d) -> false)
      )
   );
   public static final Supplier<Item> NETHERITE_TRAPDOOR_ITEM = RegUtils.regItem(
      "netherite_trapdoor", () -> new BlockItem(NETHERITE_TRAPDOOR.get(), new Properties().fireResistant())
   );
   public static final Supplier<BlockEntityType<KeyLockableTile>> KEY_LOCKABLE_TILE = RegUtils.regTile(
      "key_lockable_tile",
      () -> PlatHelper.newBlockEntityType(KeyLockableTile::new, new Block[]{NETHERITE_DOOR.get(), NETHERITE_TRAPDOOR.get(), LOCK_BLOCK.get()})
   );
   public static final Supplier<Block> GOLD_BARS = RegUtils.<Block>regWithItem(
      "gold_bars", () -> new IronBarsBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BARS).sound(SoundType.METAL))
   );
   public static final Supplier<Block> IRON_GATE = RegUtils.<Block>regWithItem(
      "iron_gate", () -> new IronGateBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BARS), false)
   );
   public static final Supplier<Block> GOLD_GATE = RegUtils.<Block>regWithItem(
      "gold_gate", () -> new IronGateBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BARS), true)
   );
   public static final Supplier<Block> CHECKER_BLOCK = RegUtils.<Block>regWithItem(
      "checker_block",
      () -> new Block(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)
            .mapColor(MapColor.QUARTZ)
            .requiresCorrectToolForDrops()
            .strength(1.5F, 6.0F)
      )
   );
   public static final Supplier<Block> CHECKER_SLAB = RegUtils.<Block>regWithItem(
      "checker_slab", () -> new SlabBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy((BlockBehaviour)CHECKER_BLOCK.get()))
   );
   public static final Supplier<Item> PANCAKE_ITEM = RegUtils.regItem(
      "pancake",
      () -> new PancakeItem(
         new Properties().component(DataComponents.JUKEBOX_PLAYABLE, new JukeboxPlayable(new EitherHolder(ModSounds.PANCAKE_MUSIC_JUKEBOX.getKey()), false))
      )
   );
   public static final Supplier<Block> PANCAKE = RegUtils.<Block>regBlock(
      "pancake",
      () -> new PancakeBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.CAKE)
            .mapColor(MapColor.TERRACOTTA_ORANGE)
            .strength(0.5F)
            .sound(SoundType.WOOL)
      )
   );
   public static final Supplier<Item> PIRATE_DISC = RegUtils.regItem(
      "music_disc_heave_ho",
      () -> new Item(
         new Properties()
            .component(DataComponents.JUKEBOX_PLAYABLE, new JukeboxPlayable(new EitherHolder(ModSounds.PIRATE_MUSIC_JUKEBOX.getKey()), true))
            .stacksTo(1)
            .rarity(Rarity.RARE)
      )
   );
   public static final Supplier<Block> FLAX = RegUtils.<Block>regBlock(
      "flax",
      () -> new FlaxBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.WHEAT)
            .noCollission()
            .randomTicks()
            .offsetType(OffsetType.NONE)
            .instabreak()
            .sound(SoundType.CROP)
      )
   );
   public static final Supplier<Item> FLAX_ITEM = RegUtils.regItem("flax", () -> new Item(new Properties()));
   public static final Supplier<Item> FLAX_SEEDS_ITEM = RegUtils.regItem("flax_seeds", () -> new ItemNameBlockItem(FLAX.get(), new Properties()));
   public static final Supplier<Block> FLAX_WILD = RegUtils.<Block>regWithItem(
      "wild_flax",
      () -> new WildFlaxBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.TALL_GRASS).offsetType(OffsetType.NONE))
   );
   public static final Supplier<Block> FLAX_POT = RegUtils.<Block>regBlock(
      "potted_flax",
      () -> PlatHelper.newFlowerPot(
         () -> (FlowerPotBlock)Blocks.FLOWER_POT, FLAX, net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.FLOWER_POT)
      )
   );
   public static final Supplier<Block> FODDER = RegUtils.<Block>regWithItem(
      "fodder",
      () -> new FodderBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.MOSS_BLOCK).pushReaction(PushReaction.NORMAL))
   );
   public static final Supplier<Block> FLAX_BLOCK = RegUtils.<Block>regWithItem(
      "flax_block",
      () -> new FlaxBaleBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.HAY_BLOCK).mapColor(MapColor.TERRACOTTA_LIGHT_GREEN)
      )
   );
   public static final Supplier<Block> JAR_BOAT = RegUtils.<Block>regWithItem(
      "jar_boat",
      () -> new JarBoatBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS).pushReaction(PushReaction.DESTROY))
   );
   public static final Supplier<BlockEntityType<JarBoatTile>> JAR_BOAT_TILE = RegUtils.regTile(
      "jar_boat", () -> PlatHelper.newBlockEntityType(JarBoatTile::new, new Block[]{JAR_BOAT.get()})
   );
   public static final Supplier<Block> STRUCTURE_TEMP = RegUtils.<Block>regBlock(
      "structure_temp",
      () -> new StructureTempBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().strength(0.0F).noLootTable().noCollission().noOcclusion()
      )
   );
   public static final Supplier<BlockEntityType<StructureTempBlockTile>> STRUCTURE_TEMP_TILE = RegUtils.regTile(
      "structure_temp", () -> PlatHelper.newBlockEntityType(StructureTempBlockTile::new, new Block[]{STRUCTURE_TEMP.get()})
   );
   public static final Supplier<Block> BLOCK_GENERATOR = RegUtils.<Block>regBlock(
      "block_generator",
      () -> new BlockGeneratorBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy((BlockBehaviour)STRUCTURE_TEMP.get()).lightLevel(s -> 14)
      )
   );
   public static final Supplier<BlockEntityType<BlockGeneratorBlockTile>> BLOCK_GENERATOR_TILE = RegUtils.regTile(
      "block_generator", () -> PlatHelper.newBlockEntityType(BlockGeneratorBlockTile::new, new Block[]{BLOCK_GENERATOR.get()})
   );
   public static final Supplier<Block> STICK_BLOCK = RegUtils.<Block>regBlock(
      "stick",
      () -> new StickBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.of()
            .ignitedByLava()
            .pushReaction(PushReaction.DESTROY)
            .mapColor(MapColor.NONE)
            .strength(0.25F, 0.0F)
            .sound(SoundType.WOOD)
      )
   );
   public static final Supplier<Block> BLAZE_ROD_BLOCK = RegUtils.<Block>regBlock(
      "blaze_rod",
      () -> new BlazeRodBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_YELLOW)
            .strength(0.25F, 0.0F)
            .lightLevel(state -> 12)
            .emissiveRendering((p, w, s) -> true)
            .sound(SoundType.GILDED_BLACKSTONE)
      )
   );
   public static final Supplier<Block> BREEZE_ROD_BLOCK = RegUtils.<Block>regBlock(
      "breeze_rod",
      () -> new BreezeRodBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).strength(0.25F, 0.0F).sound(SoundType.GLASS)
      )
   );
   public static final RegSupplier<Block> DAUB = RegUtils.regWithItem(
      "daub",
      () -> new Block(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().sound(SoundType.PACKED_MUD).mapColor(DyeColor.WHITE).strength(1.5F, 3.0F)
      )
   );
   public static final RegSupplier<Block> DAUB_FRAME = RegUtils.regWithItem(
      "daub_frame", () -> new Block(net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy((BlockBehaviour)DAUB.get()))
   );
   public static final RegSupplier<Block> DAUB_BRACE = RegUtils.regWithItem(
      "daub_brace", () -> new FlippedBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy((BlockBehaviour)DAUB.get()))
   );
   public static final RegSupplier<Block> DAUB_CROSS_BRACE = RegUtils.regWithItem(
      "daub_cross_brace", () -> new Block(net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy((BlockBehaviour)DAUB.get()))
   );
   public static final RegSupplier<FrameBlock> TIMBER_FRAME = RegUtils.regBlock(
      "timber_frame",
      () -> {
         net.minecraft.world.level.block.state.BlockBehaviour.Properties p = net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(
               Blocks.OAK_PLANKS
            )
            .strength(0.1F, 0.0F)
            .noCollission()
            .instabreak()
            .sound(SoundType.SCAFFOLDING)
            .dynamicShape();
         return new FrameBlock(p);
      }
   );
   public static final Supplier<Item> TIMBER_FRAME_ITEM = RegUtils.regItem(
      "timber_frame", () -> new TimberFrameItem((Block)TIMBER_FRAME.get(), new Properties())
   );
   public static final Supplier<FrameBraceBlock> TIMBER_BRACE = RegUtils.regBlock(
      "timber_brace",
      () -> {
         net.minecraft.world.level.block.state.BlockBehaviour.Properties p = net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(
            (BlockBehaviour)TIMBER_FRAME.get()
         );
         return new FrameBraceBlock(p);
      }
   );
   public static final Supplier<Item> TIMBER_BRACE_ITEM = RegUtils.regItem(
      "timber_brace", () -> new TimberFrameItem((Block)TIMBER_BRACE.get(), new Properties())
   );
   public static final Supplier<FrameBlock> TIMBER_CROSS_BRACE = RegUtils.regBlock(
      "timber_cross_brace",
      () -> {
         net.minecraft.world.level.block.state.BlockBehaviour.Properties p = net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(
            (BlockBehaviour)TIMBER_FRAME.get()
         );
         return new FrameBlock(p);
      }
   );
   public static final Supplier<Item> TIMBER_CROSS_BRACE_ITEM = RegUtils.regItem(
      "timber_cross_brace", () -> new TimberFrameItem((Block)TIMBER_CROSS_BRACE.get(), new Properties())
   );
   public static final Supplier<BlockEntityType<FrameBlockTile>> TIMBER_FRAME_TILE = RegUtils.regTile(
      "timber_frame", () -> PlatHelper.newBlockEntityType(FrameBlockTile::new, FrameBlock.FRAMED_BLOCKS.toArray(Block[]::new))
   );
   public static final Map<VariantType, Supplier<Block>> LAPIS_BRICKS_BLOCKS = RegHelper.registerFullBlockSet(
      Supplementaries.res("lapis_bricks"),
      net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.LAPIS_BLOCK).sound(SoundType.DEEPSLATE_TILES).strength(2.0F, 2.0F)
   );
   public static final Map<VariantType, Supplier<Block>> ASH_BRICKS_BLOCKS = RegHelper.registerFullBlockSet(
      Supplementaries.res("ash_bricks"), Blocks.STONE_BRICKS
   );
   public static final Supplier<Block> GRAVEL_BRICKS = RegUtils.<Block>regWithItem(
      "gravel_bricks",
      () -> new GravelBricksBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.GRAVEL).sound(SoundType.STONE))
   );
   public static final Supplier<Block> SUS_GRAVEL_BRICKS = RegUtils.<Block>regWithItem(
      "suspicious_gravel_bricks",
      () -> new SusGravelBricksBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy((BlockBehaviour)GRAVEL_BRICKS.get()))
   );
   public static final Supplier<BlockEntityType<SusGravelBricksTile>> SUS_GRAVEL_BRICKS_TILE = RegUtils.regTile(
      "suspicious_gravel_bricks", () -> PlatHelper.newBlockEntityType(SusGravelBricksTile::new, new Block[]{SUS_GRAVEL_BRICKS.get()})
   );
   public static final Supplier<Block> SLIDY_BLOCK = RegUtils.<Block>regWithItem(
      "slidy_block", () -> new SlidyBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.TUFF).sound(ModSounds.SLIDY_BLOCK))
   );
   public static final Supplier<Block> MOVING_SLIDY_BLOCK = RegUtils.<Block>regBlock(
      "moving_slidy_block", () -> new MovingSlidyBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.MOVING_PISTON))
   );
   public static final Supplier<BlockEntityType<MovingSlidyBlockEntity>> MOVING_SLIDY_BLOCK_TILE = RegUtils.regTile(
      "moving_slidy_block", () -> PlatHelper.newBlockEntityType(MovingSlidyBlockEntity::new, new Block[]{MOVING_SLIDY_BLOCK.get()})
   );
   public static final Supplier<Block> MOVING_PULLEY_BLOCK = RegUtils.<Block>regBlock(
      "moving_pulley_block", () -> new MovingPulleyBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.MOVING_PISTON))
   );
   public static final Supplier<BlockEntityType<MovingPulleyBlockEntity>> MOVING_PULLEY_BLOCK_TILE = RegUtils.regTile(
      "moving_pulley_block", () -> PlatHelper.newBlockEntityType(MovingPulleyBlockEntity::new, new Block[]{MOVING_PULLEY_BLOCK.get()})
   );
   public static final Supplier<Block> MOVING_SLIDY_BLOCK_SOURCE = RegUtils.<Block>regBlock(
      "moving_slidy_block_source",
      () -> new MovingSlidyBlockSource(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.of()
            .noCollission()
            .noOcclusion()
            .mapColor(MapColor.NONE)
            .noLootTable()
            .pushReaction(PushReaction.BLOCK)
      )
   );
   public static final Map<VariantType, Supplier<Block>> STONE_TILE_BLOCKS = RegHelper.registerFullBlockSet(
      Supplementaries.res("stone_tile"), Blocks.STONE_BRICKS
   );
   public static final Map<VariantType, Supplier<Block>> BLACKSTONE_TILE_BLOCKS = RegHelper.registerFullBlockSet(
      Supplementaries.res("blackstone_tile"), Blocks.BLACKSTONE
   );
   public static final Supplier<Block> STONE_LAMP = RegUtils.<Block>regWithItem(
      "stone_lamp",
      () -> new Block(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)
            .mapColor(MapColor.COLOR_YELLOW)
            .strength(1.5F, 6.0F)
            .lightLevel(s -> 15)
            .sound(SoundType.STONE)
      )
   );
   public static final Supplier<Block> BLACKSTONE_LAMP = RegUtils.<Block>regWithItem(
      "blackstone_lamp",
      () -> new RotatedPillarBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.BLACKSTONE)
            .mapColor(MapColor.COLOR_YELLOW)
            .strength(1.5F, 6.0F)
            .lightLevel(s -> 15)
            .sound(SoundType.STONE)
      )
   );
   public static final Supplier<Block> DEEPSLATE_LAMP = RegUtils.<Block>regWithItem(
      "deepslate_lamp",
      () -> new Block(net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_BRICKS).lightLevel(s -> 15))
   );
   public static final Supplier<Block> END_STONE_LAMP = RegUtils.<Block>regWithItem(
      "end_stone_lamp",
      () -> new EndLampBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.END_STONE).lightLevel(s -> 15))
   );
   public static final Supplier<Block> REDSTONE_LANTERN = RegUtils.<Block>regWithItem(
      "redstone_lantern",
      () -> new RedstoneLanternBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.LANTERN).strength(0.5F))
   );
   public static final Supplier<Block> FLOWER_BOX = RegUtils.<Block>regWithItem(
      "flower_box",
      () -> {
         net.minecraft.world.level.block.state.BlockBehaviour.Properties p = net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(
               Blocks.OAK_PLANKS
            )
            .strength(0.5F);
         return new FlowerBoxBlock(p);
      }
   );
   public static final Supplier<BlockEntityType<FlowerBoxBlockTile>> FLOWER_BOX_TILE = RegUtils.regTile(
      "flower_box", () -> PlatHelper.newBlockEntityType(FlowerBoxBlockTile::new, new Block[]{FLOWER_BOX.get()})
   );
   public static final Supplier<Block> STATUE = RegUtils.<Block>regWithItem(
      "statue", () -> new StatueBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).strength(2.0F))
   );
   public static final Supplier<BlockEntityType<StatueBlockTile>> STATUE_TILE = RegUtils.regTile(
      "statue", () -> PlatHelper.newBlockEntityType(StatueBlockTile::new, new Block[]{STATUE.get()})
   );
   public static final Supplier<Block> FEATHER_BLOCK = RegUtils.<Block>regWithItem(
      "feather_block",
      () -> new FeatherBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.WHITE_WOOL).strength(0.5F).dynamicShape().noCollission()
      )
   );
   public static final Supplier<Block> FLINT_BLOCK = RegUtils.<Block>regWithItem(
      "flint_block", () -> new FlintBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.COAL_BLOCK).strength(2.0F, 7.5F))
   );
   public static final Supplier<Block> SUGAR_CUBE = RegUtils.<Block>regBlock(
      "sugar_cube",
      () -> new SugarBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).strength(0.5F).sound(SoundType.SAND))
   );
   public static final Supplier<Item> SUGAR_CUBE_ITEM = RegUtils.regItem("sugar_cube", () -> new SugarCubeItem(SUGAR_CUBE.get(), new Properties()));
   public static final Supplier<Block> GUNPOWDER_BLOCK = RegUtils.<Block>regBlock(
      "gunpowder",
      () -> new GunpowderBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.REDSTONE_WIRE).sound(SoundType.SAND))
   );
   public static final Supplier<Block> FIRE_PIT = RegUtils.<Block>regWithItem(
      "fire_pit",
      () -> new FirePitBlock(1.0F, net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK).sound(SoundType.COPPER))
   );
   public static final Supplier<Block> BOOK_PILE = RegUtils.<Block>regBlock(
      "book_pile",
      () -> new BookPileBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().noOcclusion().mapColor(MapColor.NONE).strength(0.5F).sound(ModSounds.BOOKS)
      )
   );
   public static final Supplier<Block> BOOK_PILE_H = RegUtils.<Block>regBlock(
      "book_pile_horizontal",
      () -> new BookPileHorizontalBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy((BlockBehaviour)BOOK_PILE.get()))
   );
   public static final Supplier<BlockEntityType<BookPileBlockTile>> BOOK_PILE_TILE = RegUtils.regTile(
      "book_pile", () -> PlatHelper.newBlockEntityType(BookPileBlockTile::new, new Block[]{BOOK_PILE.get(), BOOK_PILE_H.get()})
   );
   public static final Supplier<Block> CANNON = RegUtils.<Block>regWithItem(
      "cannon",
      () -> new CannonBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.ANVIL)
            .isSuffocating(RegUtils.NEVER)
            .forceSolidOn()
            .isRedstoneConductor(RegUtils.NEVER)
            .noOcclusion()
            .pushReaction(PushReaction.NORMAL)
      )
   );
   public static final Supplier<BlockEntityType<CannonBlockTile>> CANNON_TILE = RegUtils.regTile(
      "cannon", () -> PlatHelper.newBlockEntityType(CannonBlockTile::new, new Block[]{CANNON.get()})
   );
   public static final Supplier<Block> CANNONBALL = RegUtils.<Block>regBlock(
      "cannonball",
      () -> new CannonBallBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.ANVIL)
            .strength(5.0F, 6.0F)
            .sound(SoundType.COPPER)
            .isSuffocating(RegUtils.NEVER)
            .isRedstoneConductor(RegUtils.NEVER)
            .isViewBlocking(RegUtils.NEVER)
            .noOcclusion()
      )
   );
   public static final Supplier<Item> CANNONBALL_ITEM = RegUtils.regItem("cannonball", () -> new CannonBallItem(CANNONBALL.get(), new Properties()));
   public static final Supplier<Block> URN = RegUtils.<Block>regWithItem(
      "urn",
      () -> new UrnBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.of()
            .mapColor(MapColor.TERRACOTTA_BROWN)
            .sound(SoundType.DECORATED_POT_CRACKED)
            .strength(0.1F, 0.0F)
      )
   );
   public static final Supplier<BlockEntityType<UrnBlockTile>> URN_TILE = RegUtils.regTile(
      "urn", () -> PlatHelper.newBlockEntityType(UrnBlockTile::new, new Block[]{URN.get()})
   );
   public static final Supplier<Block> ASH_BLOCK = RegUtils.<Block>regWithItem(
      "ash",
      () -> new AshLayerBlock(
         new ColorRGBA(10129552),
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.of()
            .pushReaction(PushReaction.DESTROY)
            .replaceable()
            .mapColor(MapColor.COLOR_GRAY)
            .sound(SoundType.SAND)
            .randomTicks()
            .strength(0.1F)
            .forceSolidOff()
            .isViewBlocking((state, l, p) -> (Integer)state.getValue(AshLayerBlock.LAYERS) >= 8)
            .requiresCorrectToolForDrops()
      )
   );
   public static final Supplier<Item> ASH_BRICK_ITEM = RegUtils.regItem("ash_brick", () -> new Item(new Properties()));
   public static final Supplier<Item> SOAP = RegUtils.regItem("soap", () -> new SoapItem(new Properties()));
   public static final Supplier<Block> SOAP_BLOCK = RegUtils.<Block>regWithItem(
      "soap_block",
      () -> new SoapBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.of()
            .friction(0.94F)
            .instrument(NoteBlockInstrument.DIDGERIDOO)
            .mapColor(DyeColor.PINK)
            .pushReaction(PushReaction.PUSH_ONLY)
            .strength(1.25F, 4.0F)
            .sound(SoundType.CORAL_BLOCK)
      )
   );
   public static final Supplier<BubbleBlock> BUBBLE_BLOCK = RegUtils.<BubbleBlock>regBlock(
      "bubble_block",
      () -> new BubbleBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.of()
            .sound(ModSounds.BUBBLE_BLOCK)
            .mapColor(MapColor.COLOR_PINK)
            .noOcclusion()
            .pushReaction(PushReaction.DESTROY)
            .forceSolidOff()
            .isSuffocating((a, b, c) -> false)
            .isViewBlocking((a, b, c) -> false)
            .isRedstoneConductor((a, b, c) -> false)
            .instabreak()
      )
   );
   public static final Supplier<Item> BUBBLE_BLOCK_ITEM = RegUtils.regItem("bubble_block", () -> new BlockItem(BUBBLE_BLOCK.get(), new Properties()));
   public static final Supplier<BlockEntityType<BubbleBlockTile>> BUBBLE_BLOCK_TILE = RegUtils.regTile(
      "bubble_block", () -> PlatHelper.newBlockEntityType(BubbleBlockTile::new, new Block[]{BUBBLE_BLOCK.get()})
   );
   public static final Supplier<EndermanSkullBlock> ENDERMAN_SKULL_BLOCK = RegUtils.regBlock(
      "enderman_head",
      () -> new EndermanSkullBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.WITHER_SKELETON_SKULL).instrument(NoteBlockInstrument.CUSTOM_HEAD)
      )
   );
   public static final Supplier<EndermanSkullWallBlock> ENDERMAN_SKULL_BLOCK_WALL = RegUtils.regBlock(
      "enderman_wall_head",
      () -> new EndermanSkullWallBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.WITHER_SKELETON_SKULL).instrument(NoteBlockInstrument.CUSTOM_HEAD)
      )
   );
   public static final Supplier<Item> ENDERMAN_SKULL_ITEM = RegUtils.regItem(
      "enderman_head",
      () -> new EndermanHeadItem((Block)ENDERMAN_SKULL_BLOCK.get(), (Block)ENDERMAN_SKULL_BLOCK_WALL.get(), new Properties().rarity(Rarity.UNCOMMON))
   );
   public static final Supplier<BlockEntityType<EndermanSkullBlockTile>> ENDERMAN_SKULL_TILE = RegUtils.regTile(
      "enderman_head",
      () -> PlatHelper.newBlockEntityType(EndermanSkullBlockTile::new, new Block[]{(Block)ENDERMAN_SKULL_BLOCK.get(), (Block)ENDERMAN_SKULL_BLOCK_WALL.get()})
   );
   public static final Supplier<SpiderSkullBlock> SPIDER_SKULL_BLOCK = RegUtils.regBlock(
      "spider_head",
      () -> new SpiderSkullBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.CREEPER_HEAD).instrument(NoteBlockInstrument.CUSTOM_HEAD)
      )
   );
   public static final Supplier<SpiderSkullWallBlock> SPIDER_SKULL_BLOCK_WALL = RegUtils.regBlock(
      "spider_wall_head",
      () -> new SpiderSkullWallBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.CREEPER_HEAD).instrument(NoteBlockInstrument.CUSTOM_HEAD)
      )
   );
   public static final Supplier<Item> SPIDER_SKULL_ITEM = RegUtils.regItem(
      "spider_head",
      () -> new StandingAndWallBlockItem(
         (Block)SPIDER_SKULL_BLOCK.get(), (Block)SPIDER_SKULL_BLOCK_WALL.get(), new Properties().rarity(Rarity.UNCOMMON), Direction.DOWN
      )
   );
   public static final Supplier<BlockEntityType<SpiderSkullBlockTile>> SPIDER_SKULL_TILE = RegUtils.regTile(
      "spider_head",
      () -> PlatHelper.newBlockEntityType(SpiderSkullBlockTile::new, new Block[]{(Block)SPIDER_SKULL_BLOCK.get(), (Block)SPIDER_SKULL_BLOCK_WALL.get()})
   );
   public static final Supplier<Block> BARNACLES = RegUtils.<Block>regWithItem(
      "barnacles",
      () -> new BarnaclesBlock(
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_LIGHT_GRAY)
            .strength(0.4F)
            .sound(SoundType.CORAL_BLOCK)
            .noOcclusion()
            .noCollission()
            .pushReaction(PushReaction.DESTROY)
      )
   );
   public static final Supplier<Block> ASHEN_BASALT = RegUtils.<Block>regBlock(
      "ashen_basalt", () -> new AshenBasaltBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.BASALT))
   );
   public static final Supplier<Item> HAT_STAND = RegUtils.regItem("hat_stand", () -> new HatStandItem(new Properties()));

   public static void init() {
      CompatHandler.initOptionalRegistries();
      RegUtils.initDynamicRegistry();
   }

   private static boolean isDisabled(String name) {
      return !CommonConfigs.isEnabled(name);
   }
}

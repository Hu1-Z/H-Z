package com.concorddeco.init;

import com.concorddeco.block.AlphaContainerBlock;
import com.concorddeco.block.BedDecorationBlock;
import com.concorddeco.block.BrunoSpiralBlock;
import com.concorddeco.block.BussolBlock;
import com.concorddeco.block.CamoNetBlock;
import com.concorddeco.block.DecoStructureBlock;
import com.concorddeco.block.DugoutCandleBlock;
import com.concorddeco.block.FieldKitchenBlock;
import com.concorddeco.block.HandheldDecoItem;
import com.concorddeco.block.KeroseneLampBlock;
import com.concorddeco.block.LeaningWirePostBlock;
import com.concorddeco.block.NakatBlock;
import com.concorddeco.block.PaintWorkbenchBlock;
import com.concorddeco.block.PaintableBlock;
import com.concorddeco.block.PeriscopeHoleBlock;
import com.concorddeco.block.PeriscopePartBlock;
import com.concorddeco.block.ReinforcedDoorBlock;
import com.concorddeco.block.RowBlock;
import com.concorddeco.block.StereotrubaBlock;
import com.concorddeco.block.VerticalSlabBlock;
import com.concorddeco.block.VerticalStairBlock;
import com.concorddeco.block.WeaponBoxBlock;
import com.concorddeco.block.WideHatchBlock;
import com.concorddeco.block.WirePostBlock;
import com.concorddeco.block.WireStakeBlock;
import com.concorddeco.block.WorkbenchBlock;
import com.concorddeco.block.entity.BussolBlockEntity;
import com.concorddeco.block.entity.ReinforcedDoorBlockEntity;
import com.concorddeco.block.entity.StereotrubaBlockEntity;
import com.concorddeco.block.entity.WeaponBoxBlockEntity;
import java.util.List;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.phys.AABB;

public final class ModBlocks {
   public static final DecoBlock US_FLAG = flag("us_flag");
   public static final DecoBlock USSR_FLAG = flag("ussr_flag");
   public static final DecoBlock UKR_FLAG = flag("ukr_flag");
   public static final DecoBlock DNR_FLAG = flag("dnr_flag");
   public static final DecoBlock LNR_FLAG = flag("lnr_flag");
   public static final DecoBlock RU_FLAG = flag("ru_flag");
   public static final DecoBlock RU_F_FLAG = flag("ru_f_flag");
   public static final DecoBlock EMPERO_RU_FLAG = flag("empero_ru_flag");
   public static final DecoBlock SNAKE_FLAG = flag("snake_flag");
   public static final DecoBlock AK_FLAG = flag("ak_flag");
   public static final DecoBlock CUBA_FLAG = flag("cuba_flag");
   public static final DecoBlock KAIZER_FLAG = flag("kaizer_flag");
   public static final DecoBlock FRENCH_FLAG = flag("french_flag");
   public static final DecoBlock BY_FLAG = flag("by_flag");
   public static final DecoBlock CHINA_FLAG = flag("china_flag");
   public static final DecoBlock JP_FLAG = flag("jp_flag");
   public static final DecoBlock UN_FLAG = flag("un_flag");
   public static final DecoBlock GDR_FLAG = flag("gdr_flag");
   public static final DecoBlock FRG_FLAG = flag("frg_flag");
   public static final DecoBlock SIGN_1 = sign("sign_1");
   public static final DecoBlock SIGN_2 = sign("sign_2");
   public static final DecoBlock SIGN_RADIACION = sign("sign_radiacion");
   public static final DecoBlock HAZARD_FLAG = marker("hazard_flag");
   public static final DecoBlock MINEN_FLAG = marker("minen_flag");
   public static final DecoBlock BORDER_STOLB = DecoBlock.builder(Category.SIGNS, "border_stolb")
      .material(Material.WOOD)
      .strength(2.0F, 3.0F)
      .noOcclusion()
      .cutout()
      .build(PaintableBlock::new);
   public static final DecoBlock MINEN_SNAK = DecoBlock.builder(Category.SIGNS, "minen_snak")
      .material(Material.METAL)
      .strength(0.8F, 1.0F)
      .noOcclusion()
      .cutout()
      .handheld(HandheldDecoItem.Kind.SIGN)
      .customItemModel()
      .build(DecoStructureBlock::new);
   public static final DecoBlock BOX_2 = crate("box_2", Material.WOOD, 2.0F, 3.0F, 3).cutout().build(DecoStructureBlock::new);
   public static final DecoBlock BOX_1 = crate("box_1", Material.WOOD, 2.0F, 3.0F, 6)
      .part("box_1_left", 0, 0, 0, 1)
      .part("box_1_right", 0, 0, 1, 1)
      .customItemModel()
      .stackable()
      .build(DecoStructureBlock::new);
   public static final DecoBlock BOX_1_OLD = crate("box_1_old", Material.WOOD, 2.0F, 3.0F, 6)
      .part("box_1_old_left", 0, 0, 0, 1)
      .part("box_1_old_right", 0, 0, 1, 1)
      .customItemModel()
      .stackable()
      .build(DecoStructureBlock::new);
   public static final DecoBlock BOX_3 = crate("box_3", Material.WOOD, 2.0F, 3.0F, 3).build(DecoStructureBlock::new);
   public static final DecoBlock MEDIC_BOX = crate("medic_box", Material.METAL, 2.0F, 3.0F, 3).cutout().stackable().build(DecoStructureBlock::new);
   public static final DecoBlock DANGER_BOX = crate("danger_box", Material.METAL, 2.0F, 3.0F, 3).cutout().build(DecoStructureBlock::new);
   public static final DecoBlock U_CONTAINER = crate("u_container", Material.METAL, 1.5F, 3.0F, 3)
      .noOcclusion()
      .cutout()
      .customItemModel()
      .build(DecoStructureBlock::new);
   public static final DecoBlock ALPHA_CONTAINER = DecoBlock.builder(Category.CRATES, "alpha_container")
      .material(Material.METAL)
      .strength(2.0F, 4.0F)
      .cutout()
      .stackable()
      .build(AlphaContainerBlock::new);
   public static final DecoBlock ENGINER_BOX = DecoBlock.builder(Category.CRATES, "enginer_box")
      .material(Material.METAL)
      .strength(2.0F, 4.0F)
      .noOcclusion()
      .animated(DecoBlock.GeoRender.CUTOUT_NO_CULL)
      .geoItem()
      .build(DecoStructureBlock::new);
   public static final DecoBlock WEAPON_BOX = weaponBox("weapon_box");
   public static final DecoBlock WEAPON_BOX_2 = weaponBox("weapon_box_2");
   public static final DecoBlock WEAPON_BOX_3 = weaponBox("weapon_box_3");
   public static final DecoBlock AMMO_BOX_USSR_SLAB = DecoBlock.builder(Category.AMMO, "ammo_box_ussr_slab")
      .material(Material.METAL)
      .strength(2.0F, 4.0F)
      .noOcclusion()
      .container(3)
      .stackable()
      .build(DecoStructureBlock::new);
   public static final DecoBlock AMMUNITION_BOX_AP = DecoBlock.builder(Category.AMMO, "ammunition_box_ap")
      .material(Material.METAL)
      .strength(2.0F, 4.0F)
      .noOcclusion()
      .animated(DecoBlock.GeoRender.CUTOUT_NO_CULL)
      .geoItem()
      .build(DecoStructureBlock::new);
   public static final DecoBlock AMMUNITION_BOX_HE = DecoBlock.builder(Category.AMMO, "ammunition_box_he")
      .material(Material.METAL)
      .strength(2.0F, 4.0F)
      .noOcclusion()
      .animated(DecoBlock.GeoRender.CUTOUT_NO_CULL)
      .geoItem()
      .build(DecoStructureBlock::new);
   public static final DecoBlock GRENADE_BOX = DecoBlock.builder(Category.AMMO, "grenade_box")
      .material(Material.METAL)
      .strength(2.0F, 3.0F)
      .container(3)
      .cutout()
      .stackable()
      .build(DecoStructureBlock::new);
   public static final DecoBlock SHELLS = DecoBlock.builder(Category.AMMO, "shells")
      .material(Material.METAL)
      .strength(1.0F, 2.0F)
      .noOcclusion()
      .animated(DecoBlock.GeoRender.CUTOUT)
      .geoItem()
      .build(DecoStructureBlock::new);
   public static final DecoBlock ROUNDS_2 = rounds("rounds_2");
   public static final DecoBlock ROUNDS_3 = rounds("rounds_3");
   public static final DecoBlock ROUNDS_REPLACE_GECK = rounds("rounds_replace_geck");
   public static final DecoBlock RATION_BOX = DecoBlock.builder(Category.SUPPLIES, "ration_box")
      .material(Material.WOOD)
      .strength(1.5F, 2.0F)
      .cutout()
      .build(DecoStructureBlock::new);
   public static final DecoBlock VODKA_BOX = DecoBlock.builder(Category.SUPPLIES, "vodka_box")
      .material(Material.WOOD)
      .strength(1.5F, 2.0F)
      .noOcclusion()
      .cutout()
      .build(DecoStructureBlock::new);
   public static final DecoBlock WHISKEY_BOX = DecoBlock.builder(Category.SUPPLIES, "whiskey_box")
      .material(Material.WOOD)
      .strength(1.0F, 2.0F)
      .noOcclusion()
      .translucent()
      .customItemModel()
      .build(DecoStructureBlock::new);
   public static final DecoBlock WHISKEY_BOOTLE = DecoBlock.builder(Category.SUPPLIES, "whiskey_bootle")
      .material(Material.GLASS)
      .strength(0.5F, 0.5F)
      .noOcclusion()
      .translucent()
      .build(DecoStructureBlock::new);
   public static final DecoBlock BOCHKA = DecoBlock.builder(Category.SUPPLIES, "bochka")
      .material(Material.METAL)
      .strength(2.0F, 3.0F)
      .noOcclusion()
      .container(3)
      .cutout()
      .scatter()
      .build(DecoStructureBlock::new);
   public static final DecoBlock CANISTER = DecoBlock.builder(Category.SUPPLIES, "canister")
      .material(Material.METAL)
      .strength(1.0F, 2.0F)
      .noOcclusion()
      .cutout()
      .build(DecoStructureBlock::new);
   public static final DecoBlock FIELD_KITCHEN = DecoBlock.builder(Category.SUPPLIES, "field_kitchen")
      .material(Material.METAL)
      .strength(3.0F, 6.0F)
      .noOcclusion()
      .light(FieldKitchenBlock::light)
      .build(FieldKitchenBlock::new);
   public static final DecoBlock GUN_CABINET_1 = DecoBlock.builder(Category.FURNITURE, "gun_cabinet_1")
      .material(Material.METAL)
      .strength(3.0F, 4.0F)
      .container(6)
      .build(DecoStructureBlock::new);
   public static final DecoBlock KROVAT = DecoBlock.builder(Category.FURNITURE, "krovat")
      .material(Material.WOOD)
      .sound(SoundType.WOOL)
      .strength(0.5F, 1.0F)
      .noOcclusion()
      .cutout()
      .tag(BlockTags.BEDS)
      .customItemModel()
      .build(BedDecorationBlock::new);
   public static final DecoBlock KROVAT_NATO = bed("krovat_nato", Material.METAL);
   public static final DecoBlock NOSILKI = bed("nosilki", Material.CLOTH);
   public static final DecoBlock VRSTK = DecoBlock.builder(Category.FURNITURE, "vrstk")
      .material(Material.WOOD)
      .strength(2.5F, 3.5F)
      .noOcclusion()
      .cutout()
      .customItemModel()
      .build(WorkbenchBlock::new);
   public static final DecoBlock VRSTK_PAINT = DecoBlock.builder(Category.FURNITURE, "vrstk_paint")
      .material(Material.WOOD)
      .strength(2.5F, 3.5F)
      .noOcclusion()
      .cutout()
      .build(PaintWorkbenchBlock::new);
   public static final DecoBlock EZH_1 = DecoBlock.builder(Category.FORTIFICATIONS, "ezh_1")
      .material(Material.METAL)
      .strength(2.0F, 4.0F)
      .noOcclusion()
      .cutout()
      .barrier()
      .customItemModel()
      .build(DecoStructureBlock::new);
   public static final DecoBlock EZH_2_GECK = DecoBlock.builder(Category.FORTIFICATIONS, "ezh_2geck")
      .material(Material.METAL)
      .strength(2.0F, 4.0F)
      .noOcclusion()
      .animated(DecoBlock.GeoRender.CUTOUT)
      .blockEntityId("ezh_2_geck")
      .barrier()
      .geoItem()
      .build(DecoStructureBlock::new);
   public static final DecoBlock LOOPHOLE = DecoBlock.builder(Category.FORTIFICATIONS, "loophole")
      .material(Material.STONE)
      .strength(3.0F, 9.0F)
      .noOcclusion()
      .blastproof()
      .build(RowBlock::new);
   public static final DecoBlock REINFORCED_DOOR = door(
      "reinforced_door", new ReinforcedDoorBlock.Leaf("bone3", "bone11", -87.5F, List.of(new AABB(14.0, 2.0, 10.25, 16.0, 30.0, 20.5)))
   );
   public static final DecoBlock REINFORCED_DOOR_LARGE = door("reinforced_door_large", new ReinforcedDoorBlock.Leaf("bone12", "bone11", -90.0F));
   public static final DecoBlock CAMO_NET_STANDARD = camoNet("camo_net_standard");
   public static final DecoBlock CAMO_NET_TAIGA = camoNet("camo_net_taiga");
   public static final DecoBlock CAMO_NET_TROPICAL = camoNet("camo_net_tropical");
   public static final DecoBlock CAMO_NET_DESERT = camoNet("camo_net_desert");
   public static final DecoBlock CAMO_NET_WINTER = camoNet("camo_net_winter");
   public static final DecoBlock REINFORCED_HATCH = DecoBlock.builder(Category.FORTIFICATIONS, "reinforced_hatch")
      .material(Material.METAL)
      .strength(5.0F, 12.0F)
      .noOcclusion()
      .cutout()
      .blastproof()
      .build(WideHatchBlock::new);
   public static final DecoBlock WOODEN_WIRE_POST = DecoBlock.builder(Category.FORTIFICATIONS, "wooden_wire_post")
      .material(Material.WOOD)
      .strength(2.0F, 3.0F)
      .noOcclusion()
      .customBlockState()
      .build((properties, definition) -> new WirePostBlock(properties, 4.0));
   public static final DecoBlock CONCRETE_WIRE_POST = DecoBlock.builder(Category.FORTIFICATIONS, "concrete_wire_post")
      .material(Material.STONE)
      .strength(4.0F, 12.0F)
      .noOcclusion()
      .blastproof()
      .customBlockState()
      .build((properties, definition) -> new WirePostBlock(properties, 5.0));
   public static final DecoBlock WOODEN_WIRE_POST_LEANING = DecoBlock.builder(Category.FORTIFICATIONS, "wooden_wire_post_leaning")
      .material(Material.WOOD)
      .strength(2.0F, 3.0F)
      .noOcclusion()
      .customBlockState()
      .build((properties, definition) -> new LeaningWirePostBlock(properties, 4.0));
   public static final DecoBlock CONCRETE_WIRE_POST_LEANING = DecoBlock.builder(Category.FORTIFICATIONS, "concrete_wire_post_leaning")
      .material(Material.STONE)
      .strength(4.0F, 12.0F)
      .noOcclusion()
      .blastproof()
      .customBlockState()
      .build((properties, definition) -> new LeaningWirePostBlock(properties, 5.0));
   public static final DecoBlock METAL_WIRE_STAKE = DecoBlock.builder(Category.FORTIFICATIONS, "metal_wire_stake")
      .material(Material.METAL)
      .strength(3.0F, 6.0F)
      .noOcclusion()
      .customBlockState()
      .build((properties, definition) -> new WireStakeBlock(properties, definition.shape()));
   public static final DecoBlock NAKAT = DecoBlock.builder(Category.FORTIFICATIONS, "nakat")
      .material(Material.WOOD)
      .strength(2.0F, 3.0F)
      .cutout()
      .customBlockState()
      .build((properties, definition) -> new NakatBlock(properties));
   public static final DecoBlock BRUNO_SPIRAL = DecoBlock.builder(Category.FORTIFICATIONS, "bruno_spiral")
      .material(Material.METAL)
      .sound(SoundType.CHAIN)
      .strength(1.0F, 6.0F)
      .noOcclusion()
      .cutout()
      .build(BrunoSpiralBlock::new);
   public static final DecoBlock BARBED_WIRE_SPOOL = DecoBlock.builder(Category.FORTIFICATIONS, "barbed_wire_spool")
      .material(Material.METAL)
      .sound(SoundType.CHAIN)
      .strength(2.0F, 6.0F)
      .noOcclusion()
      .cutout()
      .build(DecoStructureBlock::new);
   public static final DecoBlock REINFORCED_CONCRETE = concrete("reinforced_concrete").build((properties, definition) -> new Block(properties));
   public static final DecoBlock REINFORCED_CONCRETE_SLAB = concrete("reinforced_concrete_slab")
      .tag(BlockTags.SLABS)
      .build((properties, definition) -> new SlabBlock(properties));
   public static final DecoBlock REINFORCED_CONCRETE_VERTICAL_SLAB = concrete("reinforced_concrete_vertical_slab")
      .build((properties, definition) -> new VerticalSlabBlock(properties));
   public static final DecoBlock REINFORCED_CONCRETE_STAIRS = concrete("reinforced_concrete_stairs")
      .tag(BlockTags.STAIRS)
      .build((properties, definition) -> new StairBlock(REINFORCED_CONCRETE.get().defaultBlockState(), properties));
   public static final DecoBlock REINFORCED_CONCRETE_VERTICAL_STAIRS = concrete("reinforced_concrete_vertical_stairs")
      .build((properties, definition) -> new VerticalStairBlock(properties));
   public static final DecoBlock PLUSH_CONCORD = DecoBlock.builder(Category.DECOR, "plush_concord")
      .material(Material.CLOTH)
      .strength(0.5F, 0.5F)
      .noOcclusion()
      .cutout()
      .build(DecoStructureBlock::new);
   public static final DecoBlock PLUSH_QVIQ = DecoBlock.builder(Category.DECOR, "plush_qviq")
      .material(Material.CLOTH)
      .strength(0.5F, 0.5F)
      .noOcclusion()
      .animated(DecoBlock.GeoRender.CUTOUT_NO_CULL)
      .geoItem()
      .build(DecoStructureBlock::new);
   public static final DecoBlock KEROSENE_LAMP = DecoBlock.builder(Category.DECOR, "kerosene_lamp")
      .material(Material.METAL)
      .sound(SoundType.LANTERN)
      .strength(0.8F, 1.0F)
      .noOcclusion()
      .light(KeroseneLampBlock::light)
      .cutout()
      .build(KeroseneLampBlock::new);
   public static final DecoBlock DUGOUT_CANDLE = DecoBlock.builder(Category.DECOR, "dugout_candle")
      .material(Material.METAL)
      .sound(SoundType.CANDLE)
      .strength(0.3F, 0.5F)
      .noOcclusion()
      .light(DugoutCandleBlock::light)
      .cutout()
      .build(DugoutCandleBlock::new);
   public static final DecoBlock ART_1 = painting("art_1");
   public static final DecoBlock ART_1_F = painting("art_1_f");
   public static final DecoBlock ART_2 = painting("art_2");
   public static final DecoBlock ART_3 = painting("art_3");
   public static final DecoBlock BUSSOL = DecoBlock.builder(Category.OPTICS, "bussol")
      .material(Material.METAL)
      .strength(1.0F, 2.0F)
      .noOcclusion()
      .animated(DecoBlock.GeoRender.CUTOUT_NO_CULL)
      .entity(BussolBlockEntity::new)
      .geoItem()
      .build(BussolBlock::new);
   public static final DecoBlock STEREOTRUBA = DecoBlock.builder(Category.OPTICS, "stereotruba")
      .material(Material.METAL)
      .strength(1.0F, 2.0F)
      .noOcclusion()
      .headroom(3)
      .animated(DecoBlock.GeoRender.CUTOUT_NO_CULL)
      .entity(StereotrubaBlockEntity::new)
      .geoItem()
      .build(StereotrubaBlock::new);
   public static final DecoBlock PERISCOPE_OCULUS = periscope("periscope_oculus", PeriscopePartBlock.Part.OCULUS);
   public static final DecoBlock PERISCOPE_TUBE = periscope("periscope_tube", PeriscopePartBlock.Part.TUBE);
   public static final DecoBlock PERISCOPE_VISOR = periscope("periscope_visor", PeriscopePartBlock.Part.VISOR);
   public static final DecoBlock REINFORCED_CONCRETE_PERISCOPE_HOLE = DecoBlock.builder(Category.OPTICS, "reinforced_concrete_periscope_hole")
      .material(Material.STONE)
      .strength(4.0F, 12.0F)
      .blastproof()
      .build(PeriscopeHoleBlock::new);
   public static final DecoBlock EXAMPLE_BLOCK = DecoBlock.builder(Category.UTILITY, "example_block")
      .material(Material.STONE)
      .strength(0.0F, 0.0F)
      .build((properties, definition) -> new Block(properties));

   private ModBlocks() {
   }

   private static DecoBlock flag(String name) {
      return DecoBlock.builder(Category.FLAGS, name)
         .material(Material.WOOD)
         .strength(0.8F, 1.0F)
         .noOcclusion()
         .cutout()
         .handheld(HandheldDecoItem.Kind.FLAG)
         .build(DecoStructureBlock::new);
   }

   private static DecoBlock sign(String name) {
      return DecoBlock.builder(Category.SIGNS, name)
         .material(Material.WOOD)
         .strength(2.0F, 3.0F)
         .noOcclusion()
         .cutout()
         .handheld(HandheldDecoItem.Kind.SIGN)
         .build(DecoStructureBlock::new);
   }

   private static DecoBlock marker(String name) {
      return DecoBlock.builder(Category.SIGNS, name)
         .material(Material.WOOD)
         .strength(0.8F, 1.0F)
         .noOcclusion()
         .cutout()
         .handheld(HandheldDecoItem.Kind.SIGN)
         .build(DecoStructureBlock::new);
   }

   private static DecoBlock painting(String name) {
      return DecoBlock.builder(Category.PAINTINGS, name).material(Material.WOOD).strength(0.8F, 1.0F).noOcclusion().cutout().build(DecoStructureBlock::new);
   }

   private static DecoBlock.Builder crate(String name, Material material, float hardness, float resistance, int rows) {
      return DecoBlock.builder(Category.CRATES, name).material(material).strength(hardness, resistance).container(rows);
   }

   private static DecoBlock camoNet(String name) {
      return DecoBlock.builder(Category.FORTIFICATIONS, name)
         .material(Material.CLOTH)
         .strength(0.3F, 0.3F)
         .noOcclusion()
         .cutout()
         .customBlockState()
         .build(CamoNetBlock::new);
   }

   private static DecoBlock weaponBox(String name) {
      return DecoBlock.builder(Category.CRATES, name)
         .material(Material.WOOD)
         .strength(2.0F, 3.0F)
         .noOcclusion()
         .animated(DecoBlock.GeoRender.CUTOUT)
         .entity(WeaponBoxBlockEntity::new)
         .geoItem()
         .build(WeaponBoxBlock::new);
   }

   private static DecoBlock door(String name, ReinforcedDoorBlock.Leaf leaf) {
      return DecoBlock.builder(Category.FORTIFICATIONS, name)
         .material(Material.METAL)
         .sound(SoundType.NETHERITE_BLOCK)
         .strength(8.0F, 12.0F)
         .noOcclusion()
         .blastproof()
         .animated(DecoBlock.GeoRender.CUTOUT)
         .entity(ReinforcedDoorBlockEntity::new)
         .geoItem()
         .build((properties, definition) -> new ReinforcedDoorBlock(properties, definition, leaf));
   }

   private static DecoBlock periscope(String name, PeriscopePartBlock.Part part) {
      return DecoBlock.builder(Category.OPTICS, name)
         .material(Material.METAL)
         .strength(2.0F, 4.0F)
         .noOcclusion()
         .cutout()
         .build((properties, definition) -> new PeriscopePartBlock(properties, definition, part));
   }

   private static DecoBlock rounds(String name) {
      return DecoBlock.builder(Category.AMMO, name)
         .material(Material.METAL)
         .strength(1.0F, 2.0F)
         .noOcclusion()
         .animated(DecoBlock.GeoRender.CUTOUT)
         .geoItem()
         .build(DecoStructureBlock::new);
   }

   private static DecoBlock.Builder concrete(String name) {
      return DecoBlock.builder(Category.BUILDING, name).material(Material.STONE).strength(4.0F, 12.0F).blastproof().buildingTextures("reinforced_concrete");
   }

   private static DecoBlock bed(String name, Material material) {
      return DecoBlock.builder(Category.FURNITURE, name)
         .material(material)
         .sound(SoundType.WOOL)
         .strength(0.5F, 1.0F)
         .noOcclusion()
         .cutout()
         .tag(BlockTags.BEDS)
         .build(BedDecorationBlock::new);
   }

   public static List<DecoBlock> all() {
      return DecoBlock.all();
   }

   public static boolean isModBlockItem(Item item) {
      return DecoBlock.of(item) != null;
   }

   static void bootstrap() {
   }
}

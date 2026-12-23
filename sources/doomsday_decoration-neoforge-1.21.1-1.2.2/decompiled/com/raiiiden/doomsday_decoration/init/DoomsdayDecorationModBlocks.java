package com.raiiiden.doomsday_decoration.init;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.raiiiden.doomsday_decoration.block.AcrateBlock;
import com.raiiiden.doomsday_decoration.block.CornerventilationductBlock;
import com.raiiiden.doomsday_decoration.block.DecoBlock;
import com.raiiiden.doomsday_decoration.block.DecoButtonBlock;
import com.raiiiden.doomsday_decoration.block.DecoDoorBlock;
import com.raiiiden.doomsday_decoration.block.DecoPaneBlock;
import com.raiiiden.doomsday_decoration.block.DecoPressurePlateBlock;
import com.raiiiden.doomsday_decoration.block.DecoStairBlock;
import com.raiiiden.doomsday_decoration.block.DecoTrapDoorBlock;
import com.raiiiden.doomsday_decoration.block.DirectionalWaterDecoBlock;
import com.raiiiden.doomsday_decoration.block.ExhaustfanBlock;
import com.raiiiden.doomsday_decoration.block.FacingDecoBlock;
import com.raiiiden.doomsday_decoration.block.FacingWaterDecoBlock;
import com.raiiiden.doomsday_decoration.block.PartsFacingBlock;
import com.raiiiden.doomsday_decoration.block.PartsVehicleBlock;
import com.raiiiden.doomsday_decoration.block.PartsWaterBlock;
import com.raiiiden.doomsday_decoration.block.PlasticchairBlock;
import com.raiiiden.doomsday_decoration.block.PoleBlock;
import com.raiiiden.doomsday_decoration.block.ShapeProvider;
import com.raiiiden.doomsday_decoration.block.SoundOnUseBlock;
import com.raiiiden.doomsday_decoration.block.TableBlock;
import com.raiiiden.doomsday_decoration.block.VehicleCollisionBlock;
import com.raiiiden.doomsday_decoration.block.VehicleDecoBlock;
import com.raiiiden.doomsday_decoration.block.VentilationductBlock;
import com.raiiiden.doomsday_decoration.block.WaterDecoBlock;
import com.raiiiden.doomsday_decoration.registry.ModRegistry;
import com.raiiiden.doomsday_decoration.registry.RegistryEntry;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class DoomsdayDecorationModBlocks {
   public static final ModRegistry<Block> REGISTRY = new ModRegistry<>(Registries.BLOCK);
   public static final RegistryEntry<Block> VEHICLE_COLLISION = REGISTRY.register(
      "vehicle_collision",
      () -> new VehicleCollisionBlock(Properties.of().replaceable().noOcclusion().dynamicShape().isRedstoneConductor((bs, br, bp) -> false))
   );
   public static final RegistryEntry<Block> ACRATE = REGISTRY.register("acrate", () -> new AcrateBlock());
   public static final RegistryEntry<Block> ACRATE_2 = REGISTRY.register(
      "acrate_2",
      () -> new WaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         null,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> ACRATE_3 = REGISTRY.register(
      "acrate_3",
      () -> new WaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         null,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> ANTICOLLISIONBUCKET = REGISTRY.register(
      "anticollisionbucket",
      () -> new WaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.BAMBOO_WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         single(box(0.0, 0.0, 0.0, 16.0, 24.0, 16.0)),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> ANTICOLLISIONBUCKET_2 = REGISTRY.register(
      "anticollisionbucket_2",
      () -> new WaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.BAMBOO_WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         single(box(0.0, 0.0, 0.0, 16.0, 24.0, 16.0)),
         true,
         15,
         false
      )
   );
   public static final RegistryEntry<Block> BASE = REGISTRY.register(
      "base",
      () -> new WaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         single(box(4.0, 0.0, 4.0, 12.0, 16.0, 12.0)),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BED = REGISTRY.register(
      "bed",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 9.0, 32.0),
            box(-16.0, 0.0, 0.0, 16.0, 9.0, 16.0),
            box(0.0, 0.0, -16.0, 16.0, 9.0, 16.0),
            box(0.0, 0.0, 0.0, 32.0, 9.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BENCH = REGISTRY.register(
      "bench",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 1.0, 16.0, 10.0, 15.0),
            box(1.0, 0.0, 0.0, 15.0, 10.0, 16.0),
            box(0.0, 0.0, 1.0, 16.0, 10.0, 15.0),
            box(1.0, 0.0, 0.0, 15.0, 10.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BLOOD = REGISTRY.register(
      "blood",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.POWDER_SNOW).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BLOOD_2 = REGISTRY.register(
      "blood_2",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.POWDER_SNOW).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 15.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 1.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 1.0),
            box(15.0, 0.0, 0.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BLOOD_3 = REGISTRY.register(
      "blood_3",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.POWDER_SNOW).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 15.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 1.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 1.0),
            box(15.0, 0.0, 0.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BLOOD_4 = REGISTRY.register(
      "blood_4",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.POWDER_SNOW).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BLOOD_5 = REGISTRY.register(
      "blood_5",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.POWDER_SNOW).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BLOOD_6 = REGISTRY.register(
      "blood_6",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.POWDER_SNOW).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BOARD = REGISTRY.register(
      "board",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 14.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 2.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 2.0),
            box(14.0, 0.0, 0.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BROADCAST = REGISTRY.register(
      "broadcast",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(5.0, 0.0, 5.0, 11.0, 16.0, 11.0),
            box(5.0, 0.0, 5.0, 11.0, 16.0, 11.0),
            box(5.0, 0.0, 5.0, 11.0, 16.0, 11.0),
            box(5.0, 0.0, 5.0, 11.0, 16.0, 11.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> CHAIR = REGISTRY.register(
      "chair",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 12.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 12.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 12.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 12.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> WARNINGLINE = REGISTRY.register(
      "warningline",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.BAMBOO_WOOD_HANGING_SIGN)
            .strength(1.0F, 10.0F)
            .noCollission()
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 15.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 1.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 1.0),
            box(15.0, 0.0, 0.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> REMAINS_111 = REGISTRY.register("remains_111", () -> remainsBlock("corpse1.1.1"));
   public static final RegistryEntry<Block> REMAINS_11 = REGISTRY.register("remains_11", () -> remainsBlock("corpse1.1"));
   public static final RegistryEntry<Block> REMAINS_1 = REGISTRY.register("remains_1", () -> remainsBlock("corpse1"));
   public static final RegistryEntry<Block> REMAINS_222 = REGISTRY.register("remains_222", () -> remainsBlock("corpse2.2.2"));
   public static final RegistryEntry<Block> REMAINS_22 = REGISTRY.register("remains_22", () -> remainsBlock("corpse2.2"));
   public static final RegistryEntry<Block> REMAINS_2 = REGISTRY.register("remains_2", () -> remainsBlock("corpse2"));
   public static final RegistryEntry<Block> REMAINS_333 = REGISTRY.register("remains_333", () -> remainsBlock("corpse3.3.3"));
   public static final RegistryEntry<Block> REMAINS_33 = REGISTRY.register("remains_33", () -> remainsBlock("corpse3.3"));
   public static final RegistryEntry<Block> REMAINS_3 = REGISTRY.register("remains_3", () -> remainsBlock("corpse3"));
   public static final RegistryEntry<Block> REMAINS_444 = REGISTRY.register("remains_444", () -> remainsBlock("corpse4.4.4"));
   public static final RegistryEntry<Block> REMAINS_44 = REGISTRY.register("remains_44", () -> remainsBlock("corpse4.4"));
   public static final RegistryEntry<Block> REMAINS_4 = REGISTRY.register("remains_4", () -> remainsBlock("corpse4"));
   public static final RegistryEntry<Block> REMAINS_555 = REGISTRY.register("remains_555", () -> remainsBlock("corpse5.5.5"));
   public static final RegistryEntry<Block> REMAINS_55 = REGISTRY.register("remains_55", () -> remainsBlock("corpse5.5"));
   public static final RegistryEntry<Block> REMAINS_5 = REGISTRY.register("remains_5", () -> remainsBlock("corpse5"));
   public static final RegistryEntry<Block> REMAINS_666 = REGISTRY.register("remains_666", () -> remainsBlock("corpse6.6.6"));
   public static final RegistryEntry<Block> REMAINS_66 = REGISTRY.register("remains_66", () -> remainsBlock("corpse6.6"));
   public static final RegistryEntry<Block> REMAINS_6 = REGISTRY.register("remains_6", () -> remainsBlock("corpse6"));
   public static final RegistryEntry<Block> REMAINS_777 = REGISTRY.register("remains_777", () -> remainsBlock("corpse7.7.7"));
   public static final RegistryEntry<Block> REMAINS_77 = REGISTRY.register("remains_77", () -> remainsBlock("corpse7.7"));
   public static final RegistryEntry<Block> REMAINS_7 = REGISTRY.register("remains_7", () -> remainsBlock("corpse7"));
   public static final RegistryEntry<Block> REMAINS_888 = REGISTRY.register("remains_888", () -> remainsBlock("corpse8.8.8"));
   public static final RegistryEntry<Block> REMAINS_88 = REGISTRY.register("remains_88", () -> remainsBlock("corpse8.8"));
   public static final RegistryEntry<Block> REMAINS_8 = REGISTRY.register("remains_8", () -> remainsBlock("corpse8"));
   public static final RegistryEntry<Block> REMAINS_999 = REGISTRY.register("remains_999", () -> remainsBlock("corpse9.9.9"));
   public static final RegistryEntry<Block> REMAINS_99 = REGISTRY.register("remains_99", () -> remainsBlock("corpse9.9"));
   public static final RegistryEntry<Block> REMAINS_9 = REGISTRY.register("remains_9", () -> remainsBlock("corpse9"));
   public static final RegistryEntry<Block> REMAINS_101010 = REGISTRY.register("remains_101010", () -> remainsBlock("corpse10.10.10"));
   public static final RegistryEntry<Block> REMAINS_1010 = REGISTRY.register("remains_1010", () -> remainsBlock("corpse10.10"));
   public static final RegistryEntry<Block> REMAINS_10 = REGISTRY.register("remains_10", () -> remainsBlock("corpse10"));
   public static final RegistryEntry<Block> CRT = REGISTRY.register(
      "crt",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 2.5, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 13.5, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 13.5),
            box(2.5, 0.0, 0.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> CRT_2 = REGISTRY.register(
      "crt_2",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).lightLevel(s -> 6).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 2.5, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 13.5, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 13.5),
            box(2.5, 0.0, 0.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> CRT_3 = REGISTRY.register(
      "crt_3",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 2.5, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 13.5, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 13.5),
            box(2.5, 0.0, 0.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DOLLY = REGISTRY.register(
      "dolly",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 8.0, 16.0, 28.0, 10.0),
            box(6.0, 0.0, 0.0, 8.0, 28.0, 16.0),
            box(0.0, 0.0, 6.0, 16.0, 28.0, 8.0),
            box(8.0, 0.0, 0.0, 10.0, 28.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> ELECTRICBOX = REGISTRY.register(
      "electricbox",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(4.0, 3.0, 13.0, 12.0, 14.0, 16.0),
            box(0.0, 3.0, 4.0, 3.0, 14.0, 12.0),
            box(4.0, 3.0, 0.0, 12.0, 14.0, 3.0),
            box(13.0, 3.0, 4.0, 16.0, 14.0, 12.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> FIRSTAIDKIT = REGISTRY.register(
      "firstaidkit",
      () -> new FacingWaterDecoBlock(
         Properties.of().ignitedByLava().sound(SoundType.SCAFFOLDING).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(4.25, 0.0, 3.0, 11.75, 2.5, 13.0),
            box(3.0, 0.0, 4.25, 13.0, 2.5, 11.75),
            box(4.25, 0.0, 3.0, 11.75, 2.5, 13.0),
            box(3.0, 0.0, 4.25, 13.0, 2.5, 11.75)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> FLUORESCENTLAMP_1 = REGISTRY.register(
      "fluorescentlamp_1",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .sound(SoundType.METAL)
            .strength(1.0F, 10.0F)
            .lightLevel(s -> 15)
            .noCollission()
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 14.0, 6.0, 16.0, 16.0, 10.0),
            box(6.0, 14.0, 0.0, 10.0, 16.0, 16.0),
            box(0.0, 14.0, 6.0, 16.0, 16.0, 10.0),
            box(6.0, 14.0, 0.0, 10.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> FLUORESCENTLAMP_2 = REGISTRY.register(
      "fluorescentlamp_2",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 14.0, 6.0, 16.0, 16.0, 10.0),
            box(6.0, 14.0, 0.0, 10.0, 16.0, 16.0),
            box(0.0, 14.0, 6.0, 16.0, 16.0, 10.0),
            box(6.0, 14.0, 0.0, 10.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> FORKLIFT = REGISTRY.register(
      "forklift",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, -7.0, 16.0, 3.0, 25.0),
            box(-9.0, 0.0, 0.0, 23.0, 3.0, 16.0),
            box(0.0, 0.0, -9.0, 16.0, 3.0, 23.0),
            box(-7.0, 0.0, 0.0, 25.0, 3.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> HOLLOWBRICK = REGISTRY.register(
      "hollowbrick",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 12.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 12.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 12.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 12.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> HOST = REGISTRY.register(
      "host",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(4.0, 0.0, 0.0, 12.0, 14.0, 14.0),
            box(2.0, 0.0, 4.0, 16.0, 14.0, 12.0),
            box(4.0, 0.0, 2.0, 12.0, 14.0, 16.0),
            box(0.0, 0.0, 4.0, 14.0, 14.0, 12.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> HOST_2 = REGISTRY.register(
      "host_2",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(1.5, 0.0, 0.0, 14.5, 14.0, 16.0),
            box(0.0, 0.0, 1.5, 16.0, 14.0, 14.5),
            box(1.5, 0.0, 0.0, 14.5, 14.0, 16.0),
            box(0.0, 0.0, 1.5, 16.0, 14.0, 14.5)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> IRONROD = REGISTRY.register(
      "ironrod",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> JAR = REGISTRY.register(
      "jar",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.LANTERN).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(4.0, 0.0, 3.0, 14.0, 8.0, 12.0), box(4.0, 0.0, 4.0, 13.0, 8.0, 14.0), box(2.0, 0.0, 4.0, 12.0, 8.0, 13.0), box(3.0, 0.0, 2.0, 12.0, 8.0, 12.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> KNAPSACK = REGISTRY.register(
      "knapsack",
      () -> new FacingWaterDecoBlock(
         Properties.of().ignitedByLava().sound(SoundType.SCAFFOLDING).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 3.5, 16.0, 6.0, 12.5), box(3.5, 0.0, 0.0, 12.5, 6.0, 16.0), box(0.0, 0.0, 3.5, 16.0, 6.0, 12.5), box(3.5, 0.0, 0.0, 12.5, 6.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> MAT = REGISTRY.register(
      "mat",
      () -> new FacingWaterDecoBlock(
         Properties.of().ignitedByLava().sound(SoundType.POWDER_SNOW).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(1.0, 0.0, 1.0, 15.0, 3.0, 31.0),
            box(-15.0, 0.0, 1.0, 15.0, 3.0, 15.0),
            box(1.0, 0.0, -15.0, 15.0, 3.0, 15.0),
            box(1.0, 0.0, 1.0, 31.0, 3.0, 15.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> MICROWAVEOVEN = REGISTRY.register(
      "microwaveoven",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(1.0, 0.0, 4.0, 15.0, 9.0, 12.0), box(4.0, 0.0, 1.0, 12.0, 9.0, 15.0), box(1.0, 0.0, 4.0, 15.0, 9.0, 12.0), box(4.0, 0.0, 1.0, 12.0, 9.0, 15.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> OFFICEDRAWERS_1 = REGISTRY.register(
      "officedrawers_1",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 2.0, 16.0, 26.0, 16.0),
            box(0.0, 0.0, 0.0, 14.0, 26.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 26.0, 14.0),
            box(2.0, 0.0, 0.0, 16.0, 26.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> OFFICEDRAWERS_2 = REGISTRY.register(
      "officedrawers_2",
      () -> new PartsWaterBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 2.0, 16.0, 26.0, 16.0),
            box(0.0, 0.0, 0.0, 14.0, 26.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 26.0, 14.0),
            box(2.0, 0.0, 0.0, 16.0, 26.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> OILDRUM = REGISTRY.register(
      "oildrum",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false), null, true, 0, false
      )
   );
   public static final RegistryEntry<Block> OLDTV = REGISTRY.register(
      "oldtv",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 1.0, 16.0, 17.0, 15.0),
            box(1.0, 0.0, 0.0, 15.0, 17.0, 16.0),
            box(0.0, 0.0, 1.0, 16.0, 17.0, 15.0),
            box(1.0, 0.0, 0.0, 15.0, 17.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> OLDTV_2 = REGISTRY.register(
      "oldtv_2",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).lightLevel(s -> 6).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 1.0, 16.0, 17.0, 15.0),
            box(1.0, 0.0, 0.0, 15.0, 17.0, 16.0),
            box(0.0, 0.0, 1.0, 16.0, 17.0, 15.0),
            box(1.0, 0.0, 0.0, 15.0, 17.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> OLDTV_3 = REGISTRY.register(
      "oldtv_3",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 1.0, 16.0, 17.0, 15.0),
            box(1.0, 0.0, 0.0, 15.0, 17.0, 16.0),
            box(0.0, 0.0, 1.0, 16.0, 17.0, 15.0),
            box(1.0, 0.0, 0.0, 15.0, 17.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> POLE = REGISTRY.register("pole", () -> new PoleBlock());
   public static final RegistryEntry<Block> RECORDINGMACHINE = REGISTRY.register(
      "recordingmachine",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(3.0, 0.0, 0.0, 13.0, 3.0, 16.0), box(0.0, 0.0, 3.0, 16.0, 3.0, 13.0), box(3.0, 0.0, 0.0, 13.0, 3.0, 16.0), box(0.0, 0.0, 3.0, 16.0, 3.0, 13.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> RADIO = REGISTRY.register(
      "radio",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(2.0, 0.0, 6.0, 14.0, 6.0, 10.0), box(6.0, 0.0, 2.0, 10.0, 6.0, 14.0), box(2.0, 0.0, 6.0, 14.0, 6.0, 10.0), box(6.0, 0.0, 2.0, 10.0, 6.0, 14.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> REDBRICK = REGISTRY.register(
      "redbrick",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 4.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 4.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 4.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 4.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> ROBLOXJAR = REGISTRY.register(
      "robloxjar",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.LANTERN).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(6.0, 0.0, 6.0, 10.0, 8.0, 10.0), box(6.0, 0.0, 6.0, 10.0, 8.0, 10.0), box(6.0, 0.0, 6.0, 10.0, 8.0, 10.0), box(6.0, 0.0, 6.0, 10.0, 8.0, 10.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> SPOTLIGHT = REGISTRY.register(
      "spotlight",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).lightLevel(s -> 15).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(7.0, 0.0, 7.0, 9.0, 25.0, 9.0), box(7.0, 0.0, 7.0, 9.0, 25.0, 9.0), box(7.0, 0.0, 7.0, 9.0, 25.0, 9.0), box(7.0, 0.0, 7.0, 9.0, 25.0, 9.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> STEELPIPE = REGISTRY.register(
      "steelpipe",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(6.0, 0.0, 0.0, 10.0, 4.0, 16.0), box(0.0, 0.0, 6.0, 16.0, 4.0, 10.0), box(6.0, 0.0, 0.0, 10.0, 4.0, 16.0), box(0.0, 0.0, 6.0, 16.0, 4.0, 10.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> STREETLAMP_1 = REGISTRY.register(
      "streetlamp_1",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).lightLevel(s -> 15).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(6.0, 0.0, 6.0, 10.0, 16.0, 10.0),
            box(6.0, 0.0, 6.0, 10.0, 16.0, 10.0),
            box(6.0, 0.0, 6.0, 10.0, 16.0, 10.0),
            box(6.0, 0.0, 6.0, 10.0, 16.0, 10.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> STREETLAMP_2 = REGISTRY.register(
      "streetlamp_2",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).lightLevel(s -> 15).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(6.0, 0.0, 6.0, 10.0, 16.0, 10.0),
            box(6.0, 0.0, 6.0, 10.0, 16.0, 10.0),
            box(6.0, 0.0, 6.0, 10.0, 16.0, 10.0),
            box(6.0, 0.0, 6.0, 10.0, 16.0, 10.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> TABLE = REGISTRY.register("table", () -> new TableBlock());
   public static final RegistryEntry<Block> TRAFFICCONE = REGISTRY.register(
      "trafficcone",
      () -> new WaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.BAMBOO_WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         single(box(3.0, 0.0, 3.0, 13.0, 15.0, 13.0)),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> TRASHCAN = REGISTRY.register(
      "trashcan",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(3.0, 0.0, 3.0, 13.0, 15.5, 13.0),
            box(3.0, 0.0, 3.0, 13.0, 15.5, 13.0),
            box(3.0, 0.0, 3.0, 13.0, 15.5, 13.0),
            box(3.0, 0.0, 3.0, 13.0, 15.5, 13.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> TRASHCAN_2 = REGISTRY.register(
      "trashcan_2",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.BAMBOO_WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(2.0, 0.0, 2.0, 14.0, 23.0, 15.0),
            box(1.0, 0.0, 2.0, 14.0, 23.0, 14.0),
            box(2.0, 0.0, 1.0, 14.0, 23.0, 14.0),
            box(2.0, 0.0, 2.0, 15.0, 23.0, 14.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> TRASHCAN_3 = REGISTRY.register(
      "trashcan_3",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.BAMBOO_WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(2.0, 0.0, 2.0, 14.0, 21.0, 16.0),
            box(0.0, 0.0, 2.0, 14.0, 21.0, 14.0),
            box(2.0, 0.0, 0.0, 14.0, 21.0, 14.0),
            box(2.0, 0.0, 2.0, 16.0, 21.0, 14.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> WASTEPAPER_1 = REGISTRY.register(
      "wastepaper_1",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.POWDER_SNOW).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> WASTEPAPER_2 = REGISTRY.register(
      "wastepaper_2",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.POWDER_SNOW).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> WIREMESH = REGISTRY.register(
      "wiremesh",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .sound(SoundType.CHAIN)
            .strength(1.0F, 10.0F)
            .noCollission()
            .friction(0.3F)
            .speedFactor(0.1F)
            .jumpFactor(0.2F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 2.0, 16.0, 12.0, 14.0),
            box(2.0, 0.0, 0.0, 14.0, 12.0, 16.0),
            box(0.0, 0.0, 2.0, 16.0, 12.0, 14.0),
            box(2.0, 0.0, 0.0, 14.0, 12.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> WIRELESS = REGISTRY.register(
      "wireless",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 4.0, 16.0, 11.5, 13.0),
            box(3.0, 0.0, 0.0, 12.0, 11.5, 16.0),
            box(0.0, 0.0, 3.0, 16.0, 11.5, 12.0),
            box(4.0, 0.0, 0.0, 13.0, 11.5, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> ZIPTOPCAN = REGISTRY.register(
      "ziptopcan",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.LANTERN).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(4.0, 0.0, 4.0, 12.0, 10.0, 12.0),
            box(4.0, 0.0, 4.0, 12.0, 10.0, 12.0),
            box(4.0, 0.0, 4.0, 12.0, 10.0, 12.0),
            box(4.0, 0.0, 4.0, 12.0, 10.0, 12.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> TRAFFICCONE_2 = REGISTRY.register(
      "trafficcone_2",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.BAMBOO_WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 6.0, 16.0, 16.0, 10.0),
            box(6.0, 0.0, 0.0, 10.0, 16.0, 16.0),
            box(0.0, 0.0, 6.0, 16.0, 16.0, 10.0),
            box(6.0, 0.0, 0.0, 10.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> TRAFFICCONE_3 = REGISTRY.register(
      "trafficcone_3",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 3.0, 16.0, 15.0, 13.0),
            box(3.0, 0.0, 0.0, 13.0, 15.0, 16.0),
            box(0.0, 0.0, 3.0, 16.0, 15.0, 13.0),
            box(3.0, 0.0, 0.0, 13.0, 15.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> FRIDGE = REGISTRY.register(
      "fridge",
      () -> new PartsWaterBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 32.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 32.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 32.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 32.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> FRIDGE_2 = REGISTRY.register(
      "fridge_2",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).lightLevel(s -> 5).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 32.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 32.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 32.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 32.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BULLETHOLE = REGISTRY.register(
      "bullethole",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .noCollission()
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 15.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 1.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 1.0),
            box(15.0, 0.0, 0.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> CRACK = REGISTRY.register(
      "crack",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .noCollission()
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 15.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 1.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 1.0),
            box(15.0, 0.0, 0.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> CARTON = REGISTRY.register(
      "carton",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.POWDER_SNOW).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(1.0, 0.0, 1.0, 15.0, 12.0, 15.0),
            box(1.0, 0.0, 1.0, 15.0, 12.0, 15.0),
            box(1.0, 0.0, 1.0, 15.0, 12.0, 15.0),
            box(1.0, 0.0, 1.0, 15.0, 12.0, 15.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> CARTON_2 = REGISTRY.register(
      "carton_2",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.POWDER_SNOW).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(1.0, 0.0, 1.0, 15.0, 12.0, 15.0),
            box(1.0, 0.0, 1.0, 15.0, 12.0, 15.0),
            box(1.0, 0.0, 1.0, 15.0, 12.0, 15.0),
            box(1.0, 0.0, 1.0, 15.0, 12.0, 15.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> CARTON_3 = REGISTRY.register(
      "carton_3",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.POWDER_SNOW).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(1.0, 0.0, 3.0, 15.0, 8.0, 13.0), box(3.0, 0.0, 1.0, 13.0, 8.0, 15.0), box(1.0, 0.0, 3.0, 15.0, 8.0, 13.0), box(3.0, 0.0, 1.0, 13.0, 8.0, 15.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> PUBLICTELEPHONE = REGISTRY.register(
      "publictelephone",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(3.0, 0.0, 3.0, 13.0, 32.0, 13.0),
            box(3.0, 0.0, 3.0, 13.0, 32.0, 13.0),
            box(3.0, 0.0, 3.0, 13.0, 32.0, 13.0),
            box(3.0, 0.0, 3.0, 13.0, 32.0, 13.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> PHONE = REGISTRY.register(
      "phone",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(3.0, 0.0, 3.0, 13.0, 2.75, 16.0),
            box(0.0, 0.0, 3.0, 13.0, 2.75, 13.0),
            box(3.0, 0.0, 0.0, 13.0, 2.75, 13.0),
            box(3.0, 0.0, 3.0, 16.0, 2.75, 13.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> MISSINGPERSONNOTICE = REGISTRY.register(
      "missingpersonnotice",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.POWDER_SNOW).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 15.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 1.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 1.0),
            box(15.0, 0.0, 0.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> NEWSPAPER = REGISTRY.register(
      "newspaper",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.POWDER_SNOW).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> NEWSPAPER_2 = REGISTRY.register(
      "newspaper_2",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.POWDER_SNOW).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(4.0, 0.0, 1.0, 13.0, 7.0, 15.0), box(1.0, 0.0, 4.0, 15.0, 7.0, 13.0), box(3.0, 0.0, 1.0, 12.0, 7.0, 15.0), box(1.0, 0.0, 3.0, 15.0, 7.0, 12.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> SANDBAG = REGISTRY.register(
      "sandbag",
      () -> new VehicleDecoBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.SNARE)
            .sound(SoundType.SAND)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.SANDBAG_1,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> SANDBAG_2 = REGISTRY.register(
      "sandbag_2",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.SNARE)
            .sound(SoundType.SAND)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 3.0, 16.0, 16.0, 13.0),
            box(3.0, 0.0, 0.0, 13.0, 16.0, 16.0),
            box(0.0, 0.0, 3.0, 16.0, 16.0, 13.0),
            box(3.0, 0.0, 0.0, 13.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> SANDBAG_3 = REGISTRY.register(
      "sandbag_3",
      () -> new VehicleDecoBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.SNARE)
            .sound(SoundType.SAND)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.SANDBAG_3,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> SANDBAG_4 = REGISTRY.register(
      "sandbag_4",
      () -> new VehicleDecoBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.SNARE)
            .sound(SoundType.SAND)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.SANDBAG_4,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> SOFA = REGISTRY.register(
      "sofa",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 9.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 9.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 9.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 9.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> SOFA_2 = REGISTRY.register(
      "sofa_2",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(-16.0, 0.0, 0.0, 32.0, 9.0, 16.0),
            box(0.0, 0.0, -16.0, 16.0, 9.0, 32.0),
            box(-16.0, 0.0, 0.0, 32.0, 9.0, 16.0),
            box(0.0, 0.0, -16.0, 16.0, 9.0, 32.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> PARKBENCHES = REGISTRY.register(
      "parkbenches",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(-16.0, 0.0, 0.0, 32.0, 9.25, 16.0),
            box(0.0, 0.0, -16.0, 16.0, 9.25, 32.0),
            box(-16.0, 0.0, 0.0, 32.0, 9.25, 16.0),
            box(0.0, 0.0, -16.0, 16.0, 9.25, 32.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> MONITOR = REGISTRY.register(
      "monitor",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(6.25, 1.5, 4.0, 9.75, 10.5, 16.0),
            box(0.0, 1.5, 6.25, 12.0, 10.5, 9.75),
            box(6.25, 1.5, 0.0, 9.75, 10.5, 12.0),
            box(4.0, 1.5, 6.25, 16.0, 10.5, 9.75)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> MONITOR_2 = REGISTRY.register(
      "monitor_2",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(5.0, 11.0, 5.0, 11.0, 16.0, 11.0),
            box(5.0, 11.0, 5.0, 11.0, 16.0, 11.0),
            box(5.0, 11.0, 5.0, 11.0, 16.0, 11.0),
            box(5.0, 11.0, 5.0, 11.0, 16.0, 11.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> MONITOR_3 = REGISTRY.register(
      "monitor_3",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(6.25, 1.5, 9.5, 15.5, 10.5, 16.0),
            box(0.0, 1.5, 6.25, 6.5, 10.5, 15.5),
            box(0.5, 1.5, 0.0, 9.75, 10.5, 6.5),
            box(9.5, 1.5, 0.5, 16.0, 10.5, 9.75)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> MONITOR_4 = REGISTRY.register(
      "monitor_4",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.5, 1.5, 9.5, 9.75, 10.5, 16.0),
            box(0.0, 1.5, 0.5, 6.5, 10.5, 9.75),
            box(6.25, 1.5, 0.0, 15.5, 10.5, 6.5),
            box(9.5, 1.5, 6.25, 16.0, 10.5, 15.5)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> HUZAI = REGISTRY.register(
      "huzai",
      () -> new SoundOnUseBlock(
         Properties.of().ignitedByLava().sound(SoundType.WOOL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(4.0, 0.0, 4.0, 12.0, 12.4375, 12.0),
            box(4.0, 0.0, 4.0, 12.0, 12.4375, 12.0),
            box(4.0, 0.0, 4.0, 12.0, 12.4375, 12.0),
            box(4.0, 0.0, 4.0, 12.0, 12.4375, 12.0)
         ),
         true,
         0,
         false,
         DoomsdayDecorationModSounds.HUZAI
      )
   );
   public static final RegistryEntry<Block> PLASTICBOX = REGISTRY.register(
      "plasticbox",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.BAMBOO_WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 2.0, 16.0, 8.0, 14.0), box(2.0, 0.0, 0.0, 14.0, 8.0, 16.0), box(0.0, 0.0, 2.0, 16.0, 8.0, 14.0), box(2.0, 0.0, 0.0, 14.0, 8.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> PLASTICBOX_2 = REGISTRY.register(
      "plasticbox_2",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.BAMBOO_WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 2.0, 16.0, 8.0, 14.0), box(2.0, 0.0, 0.0, 14.0, 8.0, 16.0), box(0.0, 0.0, 2.0, 16.0, 8.0, 14.0), box(2.0, 0.0, 0.0, 14.0, 8.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> PLASTICBOX_3 = REGISTRY.register(
      "plasticbox_3",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.BAMBOO_WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 2.0, 16.0, 8.0, 14.0), box(2.0, 0.0, 0.0, 14.0, 8.0, 16.0), box(0.0, 0.0, 2.0, 16.0, 8.0, 14.0), box(2.0, 0.0, 0.0, 14.0, 8.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> PLASTICBOX_4 = REGISTRY.register(
      "plasticbox_4",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.BAMBOO_WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 2.0, 16.0, 8.0, 14.0), box(2.0, 0.0, 0.0, 14.0, 8.0, 16.0), box(0.0, 0.0, 2.0, 16.0, 8.0, 14.0), box(2.0, 0.0, 0.0, 14.0, 8.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> MIRROR = REGISTRY.register(
      "mirror",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.HAT)
            .sound(SoundType.GLASS)
            .strength(1.0F, 10.0F)
            .noCollission()
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(2.0, 0.0, 15.0, 14.0, 16.0, 16.0),
            box(0.0, 0.0, 2.0, 1.0, 16.0, 14.0),
            box(2.0, 0.0, 0.0, 14.0, 16.0, 1.0),
            box(15.0, 0.0, 2.0, 16.0, 16.0, 14.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> CLOSESTOOL = REGISTRY.register(
      "closestool",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.BONE_BLOCK).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(4.0, 0.0, 2.0, 12.0, 11.0, 16.0),
            box(0.0, 0.0, 4.0, 14.0, 11.0, 12.0),
            box(4.0, 0.0, 0.0, 12.0, 11.0, 14.0),
            box(2.0, 0.0, 4.0, 16.0, 11.0, 12.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> URINEPOOL = REGISTRY.register(
      "urinepool",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.BONE_BLOCK).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(3.0, 6.0, 13.0, 13.0, 21.0, 16.0),
            box(0.0, 6.0, 3.0, 3.0, 21.0, 13.0),
            box(3.0, 6.0, 0.0, 13.0, 21.0, 3.0),
            box(13.0, 6.0, 3.0, 16.0, 21.0, 13.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> WASHBASIN = REGISTRY.register(
      "washbasin",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.BONE_BLOCK).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(2.5, 0.0, 7.0, 13.5, 16.0, 16.0),
            box(0.0, 0.0, 2.5, 9.0, 16.0, 13.5),
            box(2.5, 0.0, 0.0, 13.5, 16.0, 9.0),
            box(7.0, 0.0, 2.5, 16.0, 16.0, 13.5)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> WC = REGISTRY.register(
      "wc",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.BAMBOO_WOOD).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.WC,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> TABLELAMP = REGISTRY.register(
      "tablelamp",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .lightLevel(s -> 10)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(4.0, 0.0, 4.0, 12.0, 14.0, 12.0),
            box(4.0, 0.0, 4.0, 12.0, 14.0, 12.0),
            box(4.0, 0.0, 4.0, 12.0, 14.0, 12.0),
            box(4.0, 0.0, 4.0, 12.0, 14.0, 12.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> SUBWAYSEATS = REGISTRY.register(
      "subwayseats",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> AIRCRAFTSEAT = REGISTRY.register(
      "aircraftseat",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 12.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 12.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 12.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 12.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> PLASTICCHAIR = REGISTRY.register("plasticchair", () -> new PlasticchairBlock());
   public static final RegistryEntry<Block> FRONTWHITESEDAN = REGISTRY.register(
      "frontwhitesedan",
      () -> new PartsVehicleBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.SEDAN_FRONT,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> REARWHITESEDAN = REGISTRY.register(
      "rearwhitesedan",
      () -> new PartsVehicleBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.SEDAN_REAR,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> FRONTREDSEDAN = REGISTRY.register(
      "frontredsedan",
      () -> new PartsVehicleBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.SEDAN_FRONT,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> REARREDSEDAN = REGISTRY.register(
      "rearredsedan",
      () -> new PartsVehicleBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.SEDAN_REAR,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> FRONTKHAKISEDAN = REGISTRY.register(
      "frontkhakisedan",
      () -> new PartsVehicleBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.SEDAN_FRONT,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> REARKHAKISEDAN = REGISTRY.register(
      "rearkhakisedan",
      () -> new PartsVehicleBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.SEDAN_REAR,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> FRONTBLACKSEDAN = REGISTRY.register(
      "frontblacksedan",
      () -> new PartsVehicleBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.SEDAN_FRONT,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> REARBLACKSEDAN = REGISTRY.register(
      "rearblacksedan",
      () -> new PartsVehicleBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.SEDAN_REAR,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> FRONT_BLUE_SEDAN = REGISTRY.register(
      "front_blue_sedan",
      () -> new PartsVehicleBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.SEDAN_FRONT,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> REAR_BLUE_SEDAN = REGISTRY.register(
      "rear_blue_sedan",
      () -> new PartsVehicleBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.SEDAN_REAR,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> FRONTGREENSEDAN = REGISTRY.register(
      "frontgreensedan",
      () -> new PartsVehicleBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.SEDAN_FRONT,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> REARGREENSEDAN = REGISTRY.register(
      "reargreensedan",
      () -> new PartsVehicleBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.SEDAN_REAR,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> FRONTGRAYSEDAN = REGISTRY.register(
      "frontgraysedan",
      () -> new PartsVehicleBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.SEDAN_FRONT,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> REARGRAYSEDAN = REGISTRY.register(
      "reargraysedan",
      () -> new PartsVehicleBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.SEDAN_REAR,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> WHITESTATIONWAGON = REGISTRY.register(
      "whitestationwagon",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.STATION_WAGON,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> REDSTATIONWAGON = REGISTRY.register(
      "redstationwagon",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.STATION_WAGON,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> KHAKISTATIONWAGON = REGISTRY.register(
      "khakistationwagon",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.STATION_WAGON,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BLUESTATIONWAGON = REGISTRY.register(
      "bluestationwagon",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.STATION_WAGON,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> GREENTRAVELCAR = REGISTRY.register(
      "greentravelcar",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.STATION_WAGON,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> GREYWAGON = REGISTRY.register(
      "greywagon",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.STATION_WAGON,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BLACKSTATIONWAGON = REGISTRY.register(
      "blackstationwagon",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.STATION_WAGON,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> POLICECAR_1 = REGISTRY.register(
      "policecar_1",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.POLICE_1,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> POLICECAR_2 = REGISTRY.register(
      "policecar_2",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.POLICE_2,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> POLICECAR_3 = REGISTRY.register(
      "policecar_3",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.POLICE_3,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> POLICECAR_4 = REGISTRY.register(
      "policecar_4",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.POLICE_4,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> WHITE_JEEP_1 = REGISTRY.register(
      "white_jeep_1",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.JEEP_FRONT,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> WHITE_JEEP_2 = REGISTRY.register(
      "white_jeep_2",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.JEEP_REAR,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> RED_JEEP_1 = REGISTRY.register(
      "red_jeep_1",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.JEEP_FRONT,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> RED_JEEP_2 = REGISTRY.register(
      "red_jeep_2",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.JEEP_REAR,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BROWN_JEEP_1 = REGISTRY.register(
      "brown_jeep_1",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.JEEP_FRONT,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BROWN_JEEP_2 = REGISTRY.register(
      "brown_jeep_2",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.JEEP_REAR,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> GREEN_JEEP_1 = REGISTRY.register(
      "green_jeep_1",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.JEEP_FRONT,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> GREEN_JEEP_2 = REGISTRY.register(
      "green_jeep_2",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.JEEP_REAR,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> GREY_JEEP_1 = REGISTRY.register(
      "grey_jeep_1",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.JEEP_FRONT,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> GREY_JEEP_2 = REGISTRY.register(
      "grey_jeep_2",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.JEEP_REAR,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BLACK_JEEP_1 = REGISTRY.register(
      "black_jeep_1",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.JEEP_FRONT,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BLACK_JEEP_2 = REGISTRY.register(
      "black_jeep_2",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.JEEP_REAR,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BLUE_JEEP_1 = REGISTRY.register(
      "blue_jeep_1",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.JEEP_FRONT,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BLUE_JEEP_2 = REGISTRY.register(
      "blue_jeep_2",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.JEEP_REAR,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> WHITEPICKUPTRUCK = REGISTRY.register(
      "whitepickuptruck",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.PICKUP,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> REDPICKUPTRUCK = REGISTRY.register(
      "redpickuptruck",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.PICKUP,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BROWNPICKUPTRUCK = REGISTRY.register(
      "brownpickuptruck",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.PICKUP,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BLUEPICKUPTRUCK = REGISTRY.register(
      "bluepickuptruck",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.PICKUP,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> GREENPICKUPTRUCK = REGISTRY.register(
      "greenpickuptruck",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.PICKUP,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> GREYPICKUPTRUCK = REGISTRY.register(
      "greypickuptruck",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.PICKUP,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BLACKPICKUPTRUCK = REGISTRY.register(
      "blackpickuptruck",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.PICKUP,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> TAXI_1 = REGISTRY.register(
      "taxi_1",
      () -> new PartsVehicleBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.TAXI_FRONT,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> TAXI_2 = REGISTRY.register(
      "taxi_2",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.TAXI_REAR,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> WHITEVAN_1 = REGISTRY.register(
      "whitevan_1",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.VAN_FRONT,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> WHITEVAN_2 = REGISTRY.register(
      "whitevan_2",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.VAN_REAR,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> REDVAN_1 = REGISTRY.register(
      "redvan_1",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.VAN_FRONT,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> REDVAN_2 = REGISTRY.register(
      "redvan_2",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.VAN_REAR,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> YELLOWVAN_1 = REGISTRY.register(
      "yellowvan_1",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.VAN_FRONT,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> YELLOWVAN_2 = REGISTRY.register(
      "yellowvan_2",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.VAN_REAR,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BLUEVAN_1 = REGISTRY.register(
      "bluevan_1",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.VAN_FRONT,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BLUEVAN_2 = REGISTRY.register(
      "bluevan_2",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.VAN_REAR,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> GREENVAN_1 = REGISTRY.register(
      "greenvan_1",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.VAN_FRONT,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> GREENVAN_2 = REGISTRY.register(
      "greenvan_2",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.VAN_REAR,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> GREYVAN_1 = REGISTRY.register(
      "greyvan_1",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.VAN_FRONT,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> GREYVAN_2 = REGISTRY.register(
      "greyvan_2",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.VAN_REAR,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BLACKVAN_1 = REGISTRY.register(
      "blackvan_1",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.VAN_FRONT,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BLACKVAN_2 = REGISTRY.register(
      "blackvan_2",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.VAN_REAR,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> AMBULANCE_1 = REGISTRY.register(
      "ambulance_1",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.AMBULANCE_FRONT,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> AMBULANCE_2 = REGISTRY.register(
      "ambulance_2",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.AMBULANCE_MIDDLE,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> AMBULANCE_3 = REGISTRY.register(
      "ambulance_3",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.AMBULANCE_REAR,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> FORKLIFTTRUCK = REGISTRY.register(
      "forklifttruck",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.FORKLIFT,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> IRONNETTING = REGISTRY.register(
      "ironnetting",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.CHAIN).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 16.0, 2.0),
            box(14.0, 0.0, 0.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 14.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 2.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> WIREMESH_2 = REGISTRY.register(
      "wiremesh_2",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .sound(SoundType.CHAIN)
            .strength(1.0F, 10.0F)
            .noCollission()
            .friction(0.3F)
            .speedFactor(0.1F)
            .jumpFactor(0.2F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 8.0, 9.0), box(7.0, 0.0, 0.0, 16.0, 8.0, 16.0), box(0.0, 0.0, 7.0, 16.0, 8.0, 16.0), box(0.0, 0.0, 0.0, 9.0, 8.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DRUG = REGISTRY.register(
      "drug",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.BAMBOO_WOOD)
            .strength(1.0F, 10.0F)
            .noCollission()
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 5.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 5.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 5.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 5.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DRAW = REGISTRY.register(
      "draw",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.POWDER_SNOW).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 15.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 1.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 1.0),
            box(15.0, 0.0, 0.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DRAW_2 = REGISTRY.register(
      "draw_2",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.POWDER_SNOW).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 15.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 1.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 1.0),
            box(15.0, 0.0, 0.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DRAW_3 = REGISTRY.register(
      "draw_3",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.POWDER_SNOW).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 15.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 1.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 1.0),
            box(15.0, 0.0, 0.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DRAW_4 = REGISTRY.register(
      "draw_4",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.POWDER_SNOW).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 15.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 1.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 1.0),
            box(15.0, 0.0, 0.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DRAW_5 = REGISTRY.register(
      "draw_5",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.POWDER_SNOW).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 15.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 1.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 1.0),
            box(15.0, 0.0, 0.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> VIDEORECORDER = REGISTRY.register(
      "videorecorder",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(5.0, 0.0, 5.0, 11.0, 23.25, 11.0),
            box(5.0, 0.0, 5.0, 11.0, 23.25, 11.0),
            box(5.0, 0.0, 5.0, 11.0, 23.25, 11.0),
            box(5.0, 0.0, 5.0, 11.0, 23.25, 11.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> GOODSSHELVES = REGISTRY.register(
      "goodsshelves",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 4.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 12.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 12.0),
            box(4.0, 0.0, 0.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> GOODSSHELVES_2 = REGISTRY.register(
      "goodsshelves_2",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 4.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 12.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 12.0),
            box(4.0, 0.0, 0.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> GOODSSHELVES_3 = REGISTRY.register(
      "goodsshelves_3",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 4.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 12.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 12.0),
            box(4.0, 0.0, 0.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> GOODSSHELVES_4 = REGISTRY.register(
      "goodsshelves_4",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 4.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 12.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 12.0),
            box(4.0, 0.0, 0.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> GOODSSHELVES_5 = REGISTRY.register(
      "goodsshelves_5",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 4.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 12.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 12.0),
            box(4.0, 0.0, 0.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> GOODSSHELVES_6 = REGISTRY.register(
      "goodsshelves_6",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 4.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 12.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 12.0),
            box(4.0, 0.0, 0.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> ANTITHEFTINFRARED = REGISTRY.register(
      "antitheftinfrared",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(2.0, 0.0, 7.0, 14.0, 24.0, 9.0), box(7.0, 0.0, 2.0, 9.0, 24.0, 14.0), box(2.0, 0.0, 7.0, 14.0, 24.0, 9.0), box(7.0, 0.0, 2.0, 9.0, 24.0, 14.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> ANTITHEFTINFRARED_2 = REGISTRY.register(
      "antitheftinfrared_2",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(2.0, 0.0, 14.0, 14.0, 24.0, 16.0),
            box(0.0, 0.0, 2.0, 2.0, 24.0, 14.0),
            box(2.0, 0.0, 0.0, 14.0, 24.0, 2.0),
            box(14.0, 0.0, 2.0, 16.0, 24.0, 14.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> VENDINGMACHINE = REGISTRY.register(
      "vendingmachine",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.VENDING_MACHINE,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> VENDINGMACHINE_2 = REGISTRY.register(
      "vendingmachine_2",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.VENDING_MACHINE,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> VENDINGMACHINE_3 = REGISTRY.register(
      "vendingmachine_3",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.VENDING_MACHINE,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> VENDINGMACHINE_4 = REGISTRY.register(
      "vendingmachine_4",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.VENDING_MACHINE,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> CASHREGISTER = REGISTRY.register(
      "cashregister",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(1.0, 0.0, 1.0, 15.0, 8.4375, 16.0),
            box(0.0, 0.0, 1.0, 15.0, 8.4375, 15.0),
            box(1.0, 0.0, 0.0, 15.0, 8.4375, 15.0),
            box(1.0, 0.0, 1.0, 16.0, 8.4375, 15.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> SHOPPING_CART = REGISTRY.register(
      "shopping_cart",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.SHOPPING_CART,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> INSULATIONCABINET = REGISTRY.register(
      "insulationcabinet",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 32.0, 32.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 32.0, 32.0),
            box(-16.0, 0.0, 0.0, 16.0, 32.0, 16.0),
            box(0.0, 0.0, -16.0, 16.0, 32.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> FREEZER = REGISTRY.register(
      "freezer",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 32.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 32.0),
            box(-16.0, 0.0, 0.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, -16.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> INDOORGARBAGEBIN = REGISTRY.register(
      "indoorgarbagebin",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.BAMBOO_WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(2.0, 0.0, 4.0, 14.0, 16.6875, 12.0),
            box(4.0, 0.0, 2.0, 12.0, 16.6875, 14.0),
            box(2.0, 0.0, 4.0, 14.0, 16.6875, 12.0),
            box(4.0, 0.0, 2.0, 12.0, 16.6875, 14.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> WOODENCRATE = REGISTRY.register(
      "woodencrate",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.5, 0.0, 2.0, 15.5, 7.0, 14.0), box(2.0, 0.0, 0.5, 14.0, 7.0, 15.5), box(0.5, 0.0, 2.0, 15.5, 7.0, 14.0), box(2.0, 0.0, 0.5, 14.0, 7.0, 15.5)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> WEAPONBOX = REGISTRY.register(
      "weaponbox",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 2.5, 16.0, 11.0, 13.5),
            box(2.5, 0.0, 0.0, 13.5, 11.0, 16.0),
            box(0.0, 0.0, 2.5, 16.0, 11.0, 13.5),
            box(2.5, 0.0, 0.0, 13.5, 11.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> TOOLBOX = REGISTRY.register(
      "toolbox",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.LANTERN).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 3.0, 16.0, 8.0, 13.0), box(3.0, 0.0, 0.0, 13.0, 8.0, 16.0), box(0.0, 0.0, 3.0, 16.0, 8.0, 13.0), box(3.0, 0.0, 0.0, 13.0, 8.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> MEDICALBOX = REGISTRY.register(
      "medicalbox",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.LANTERN).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(1.0, 0.0, 3.0, 15.0, 5.0, 13.0), box(3.0, 0.0, 1.0, 13.0, 5.0, 15.0), box(1.0, 0.0, 3.0, 15.0, 5.0, 13.0), box(3.0, 0.0, 1.0, 13.0, 5.0, 15.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> SAFE = REGISTRY.register(
      "safe",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 24.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 24.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 24.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 24.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> LUGGAGE = REGISTRY.register(
      "luggage",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.BAMBOO_WOOD_HANGING_SIGN)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(3.0, 0.0, 5.5, 13.0, 15.0, 11.5),
            box(4.5, 0.0, 3.0, 10.5, 15.0, 13.0),
            box(3.0, 0.0, 4.5, 13.0, 15.0, 10.5),
            box(5.5, 0.0, 3.0, 11.5, 15.0, 13.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> REDLUGGAGE = REGISTRY.register(
      "redluggage",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.BAMBOO_WOOD_HANGING_SIGN)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(3.0, 0.0, 5.5, 13.0, 15.0, 11.5),
            box(4.5, 0.0, 3.0, 10.5, 15.0, 13.0),
            box(3.0, 0.0, 4.5, 13.0, 15.0, 10.5),
            box(5.5, 0.0, 3.0, 11.5, 15.0, 13.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> KHAKILUGGAGE = REGISTRY.register(
      "khakiluggage",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.BAMBOO_WOOD_HANGING_SIGN)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(3.0, 0.0, 5.5, 13.0, 15.0, 11.5),
            box(4.5, 0.0, 3.0, 10.5, 15.0, 13.0),
            box(3.0, 0.0, 4.5, 13.0, 15.0, 10.5),
            box(5.5, 0.0, 3.0, 11.5, 15.0, 13.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BLUELUGGAGE = REGISTRY.register(
      "blueluggage",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.BAMBOO_WOOD_HANGING_SIGN)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(3.0, 0.0, 5.5, 13.0, 15.0, 11.5),
            box(4.5, 0.0, 3.0, 10.5, 15.0, 13.0),
            box(3.0, 0.0, 4.5, 13.0, 15.0, 10.5),
            box(5.5, 0.0, 3.0, 11.5, 15.0, 13.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> GREENLUGGAGE = REGISTRY.register(
      "greenluggage",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.BAMBOO_WOOD_HANGING_SIGN)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(3.0, 0.0, 5.5, 13.0, 15.0, 11.5),
            box(4.5, 0.0, 3.0, 10.5, 15.0, 13.0),
            box(3.0, 0.0, 4.5, 13.0, 15.0, 10.5),
            box(5.5, 0.0, 3.0, 11.5, 15.0, 13.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> GREYLUGGAGE = REGISTRY.register(
      "greyluggage",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.BAMBOO_WOOD_HANGING_SIGN)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(3.0, 0.0, 5.5, 13.0, 15.0, 11.5),
            box(4.5, 0.0, 3.0, 10.5, 15.0, 13.0),
            box(3.0, 0.0, 4.5, 13.0, 15.0, 10.5),
            box(5.5, 0.0, 3.0, 11.5, 15.0, 13.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BLACKLUGGAGE = REGISTRY.register(
      "blackluggage",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.BAMBOO_WOOD_HANGING_SIGN)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(3.0, 0.0, 5.5, 13.0, 15.0, 11.5),
            box(4.5, 0.0, 3.0, 10.5, 15.0, 13.0),
            box(3.0, 0.0, 4.5, 13.0, 15.0, 10.5),
            box(5.5, 0.0, 3.0, 11.5, 15.0, 13.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> HESCO = REGISTRY.register(
      "hesco",
      () -> new VehicleDecoBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.MUDDY_MANGROVE_ROOTS)
            .strength(1.0F, 20.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 32.0, 32.0, 32.0),
            box(-16.0, 0.0, 0.0, 16.0, 32.0, 32.0),
            box(-16.0, 0.0, -16.0, 16.0, 32.0, 16.0),
            box(0.0, 0.0, -16.0, 32.0, 32.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> AMMUNITIONBOX = REGISTRY.register(
      "ammunitionbox",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.LANTERN).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(2.0, 0.0, 5.0, 14.0, 8.0, 11.0), box(5.0, 0.0, 2.0, 11.0, 8.0, 14.0), box(2.0, 0.0, 5.0, 14.0, 8.0, 11.0), box(5.0, 0.0, 2.0, 11.0, 8.0, 14.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BROWNING_M_2 = REGISTRY.register(
      "browning_m_2",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(5.0, 0.0, 0.0, 11.0, 16.0, 16.0),
            box(0.0, 0.0, 5.0, 16.0, 16.0, 11.0),
            box(5.0, 0.0, 0.0, 11.0, 16.0, 16.0),
            box(0.0, 0.0, 5.0, 16.0, 16.0, 11.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> THESERVER = REGISTRY.register(
      "theserver",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 32.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 32.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 32.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 32.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BUCKET = REGISTRY.register(
      "bucket",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.LANTERN).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(4.0, 0.0, 4.0, 12.0, 9.0, 12.0), box(4.0, 0.0, 4.0, 12.0, 9.0, 12.0), box(4.0, 0.0, 4.0, 12.0, 9.0, 12.0), box(4.0, 0.0, 4.0, 12.0, 9.0, 12.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> SHIT = REGISTRY.register(
      "shit",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.SNOW).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(4.0, 0.0, 4.0, 12.0, 8.0, 12.0), box(4.0, 0.0, 4.0, 12.0, 8.0, 12.0), box(4.0, 0.0, 4.0, 12.0, 8.0, 12.0), box(4.0, 0.0, 4.0, 12.0, 8.0, 12.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> MAILBOX_1 = REGISTRY.register(
      "mailbox_1",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.LANTERN).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(4.0, 2.0, 11.0, 12.0, 14.0, 16.0),
            box(0.0, 2.0, 4.0, 5.0, 14.0, 12.0),
            box(4.0, 2.0, 0.0, 12.0, 14.0, 5.0),
            box(11.0, 2.0, 4.0, 16.0, 14.0, 12.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> MAILBOX_2 = REGISTRY.register(
      "mailbox_2",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 32.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 32.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 32.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 32.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> TRASHCAN_4 = REGISTRY.register(
      "trashcan_4",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.TRASHCAN_4,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> TRASHBAG = REGISTRY.register(
      "trashbag",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.POWDER_SNOW).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(3.0, 0.0, 3.0, 13.0, 10.0, 13.0),
            box(3.0, 0.0, 3.0, 13.0, 10.0, 13.0),
            box(3.0, 0.0, 3.0, 13.0, 10.0, 13.0),
            box(3.0, 0.0, 3.0, 13.0, 10.0, 13.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> TRASHBAG_2 = REGISTRY.register(
      "trashbag_2",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.POWDER_SNOW).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 10.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 10.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 10.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 10.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> TRASHBAG_3 = REGISTRY.register(
      "trashbag_3",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.POWDER_SNOW).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 10.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 10.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 10.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 10.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> STRETCHER = REGISTRY.register(
      "stretcher",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 16.0, 32.0),
            box(-16.0, 0.0, 0.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, -16.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 32.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BODYBAG = REGISTRY.register(
      "bodybag",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.SNOW).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 4.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 4.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 4.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 4.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> METALCABINET = REGISTRY.register(
      "metalcabinet",
      () -> new PartsFacingBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false), null, true, 0
      )
   );
   public static final RegistryEntry<Block> METALCABINET_2 = REGISTRY.register(
      "metalcabinet_2",
      () -> new FacingDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false), null, true, 0
      )
   );
   public static final RegistryEntry<Block> METALDRAWER = REGISTRY.register(
      "metaldrawer",
      () -> new PartsFacingBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false), null, true, 0
      )
   );
   public static final RegistryEntry<Block> METALDRAWER_2 = REGISTRY.register(
      "metaldrawer_2",
      () -> new FacingDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false), null, true, 0
      )
   );
   public static final RegistryEntry<Block> HANGINGBOTTLEROD = REGISTRY.register(
      "hangingbottlerod",
      () -> new FacingDecoBlock(
         Properties.of().sound(SoundType.HANGING_SIGN).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(7.0, 0.0, 7.0, 9.0, 32.0, 9.0), box(7.0, 0.0, 7.0, 9.0, 32.0, 9.0), box(7.0, 0.0, 7.0, 9.0, 32.0, 9.0), box(7.0, 0.0, 7.0, 9.0, 32.0, 9.0)
         ),
         true,
         0
      )
   );
   public static final RegistryEntry<Block> GASSTATION = REGISTRY.register(
      "gasstation",
      () -> new FacingDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(2.0, 0.0, 3.0, 14.0, 32.0, 13.0),
            box(3.0, 0.0, 2.0, 13.0, 32.0, 14.0),
            box(2.0, 0.0, 3.0, 14.0, 32.0, 13.0),
            box(3.0, 0.0, 2.0, 13.0, 32.0, 14.0)
         ),
         true,
         0
      )
   );
   public static final RegistryEntry<Block> SHELF = REGISTRY.register(
      "shelf",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 32.0, 32.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 32.0, 32.0),
            box(-16.0, 0.0, 0.0, 16.0, 32.0, 16.0),
            box(0.0, 0.0, -16.0, 16.0, 32.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> SHELF_2 = REGISTRY.register(
      "shelf_2",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 32.0, 32.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 32.0, 32.0),
            box(-16.0, 0.0, 0.0, 16.0, 32.0, 16.0),
            box(0.0, 0.0, -16.0, 16.0, 32.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> SHELF_3 = REGISTRY.register(
      "shelf_3",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 32.0, 32.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 32.0, 32.0),
            box(-16.0, 0.0, 0.0, 16.0, 32.0, 16.0),
            box(0.0, 0.0, -16.0, 16.0, 32.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> SHELF_4 = REGISTRY.register(
      "shelf_4",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 32.0, 32.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 32.0, 32.0),
            box(-16.0, 0.0, 0.0, 16.0, 32.0, 16.0),
            box(0.0, 0.0, -16.0, 16.0, 32.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> SANDBAG_5 = REGISTRY.register(
      "sandbag_5",
      () -> new VehicleDecoBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.SNARE)
            .sound(SoundType.SAND)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.SANDBAG_5,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> GRAVESTONE = REGISTRY.register(
      "gravestone",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(1.0, 0.0, 6.0, 15.0, 16.0, 10.0),
            box(6.0, 0.0, 1.0, 10.0, 16.0, 15.0),
            box(1.0, 0.0, 6.0, 15.0, 16.0, 10.0),
            box(6.0, 0.0, 1.0, 10.0, 16.0, 15.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> GASTANK = REGISTRY.register(
      "gastank",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(3.0, 0.0, 3.0, 13.0, 12.0, 13.0),
            box(3.0, 0.0, 3.0, 13.0, 12.0, 13.0),
            box(3.0, 0.0, 3.0, 13.0, 12.0, 13.0),
            box(3.0, 0.0, 3.0, 13.0, 12.0, 13.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> WASHINGMACHINE = REGISTRY.register(
      "washingmachine",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 21.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 21.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 21.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 21.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BOOKPILE = REGISTRY.register(
      "bookpile",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.SNOW).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(4.0, 0.0, 3.0, 12.0, 4.0, 13.0), box(3.0, 0.0, 4.0, 13.0, 4.0, 12.0), box(4.0, 0.0, 3.0, 12.0, 4.0, 13.0), box(3.0, 0.0, 4.0, 13.0, 4.0, 12.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BOOKPILE_2 = REGISTRY.register(
      "bookpile_2",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.SNOW).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(4.0, 0.0, 3.0, 12.0, 6.0, 13.0), box(3.0, 0.0, 4.0, 13.0, 6.0, 12.0), box(4.0, 0.0, 3.0, 12.0, 6.0, 13.0), box(3.0, 0.0, 4.0, 13.0, 6.0, 12.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BOOK = REGISTRY.register(
      "book",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.SNOW).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(5.0, 0.0, 4.0, 11.0, 2.0, 12.0), box(4.0, 0.0, 5.0, 12.0, 2.0, 11.0), box(5.0, 0.0, 4.0, 11.0, 2.0, 12.0), box(4.0, 0.0, 5.0, 12.0, 2.0, 11.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BALLOON = REGISTRY.register(
      "balloon",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.SNOW).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(2.0, 0.0, 2.0, 14.0, 19.0, 14.0),
            box(2.0, 0.0, 2.0, 14.0, 19.0, 14.0),
            box(2.0, 0.0, 2.0, 14.0, 19.0, 14.0),
            box(2.0, 0.0, 2.0, 14.0, 19.0, 14.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> MANHOLECOVER = REGISTRY.register(
      "manholecover",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> SPEAKER = REGISTRY.register(
      "speaker",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(3.0, 0.0, 3.0, 13.0, 16.0, 13.0),
            box(3.0, 0.0, 3.0, 13.0, 16.0, 13.0),
            box(3.0, 0.0, 3.0, 13.0, 16.0, 13.0),
            box(3.0, 0.0, 3.0, 13.0, 16.0, 13.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> CUP = REGISTRY.register(
      "cup",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.BAMBOO_WOOD)
            .strength(1.0F, 10.0F)
            .noCollission()
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 6.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 6.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 6.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 6.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> CUP_2 = REGISTRY.register(
      "cup_2",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.BONE_BLOCK).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 7.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 7.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 7.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 7.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BOTTLE = REGISTRY.register(
      "bottle",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.HAT)
            .sound(SoundType.GLASS)
            .strength(1.0F, 10.0F)
            .noCollission()
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 13.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 13.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 13.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 13.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BOTTLE_2 = REGISTRY.register(
      "bottle_2",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.BAMBOO_WOOD)
            .strength(1.0F, 10.0F)
            .noCollission()
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 14.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 14.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 14.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 14.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> COFFEE = REGISTRY.register(
      "coffee",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.BONE_BLOCK).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(4.0, 0.0, 4.0, 12.0, 5.0, 12.0), box(4.0, 0.0, 4.0, 12.0, 5.0, 12.0), box(4.0, 0.0, 4.0, 12.0, 5.0, 12.0), box(4.0, 0.0, 4.0, 12.0, 5.0, 12.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> COFFEE_MACHINE = REGISTRY.register(
      "coffee_machine",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(3.0, 0.0, 0.0, 13.0, 16.0, 16.0),
            box(0.0, 0.0, 3.0, 16.0, 16.0, 13.0),
            box(3.0, 0.0, 0.0, 13.0, 16.0, 16.0),
            box(0.0, 0.0, 3.0, 16.0, 16.0, 13.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> ELECTRICOVEN = REGISTRY.register(
      "electricoven",
      () -> new FacingDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false), null, true, 0
      )
   );
   public static final RegistryEntry<Block> EXTRACTOR = REGISTRY.register(
      "extractor",
      () -> new FacingDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0)
         ),
         true,
         0
      )
   );
   public static final RegistryEntry<Block> GRILL = REGISTRY.register(
      "grill",
      () -> new FacingDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 2.0, 16.0, 16.0, 14.0),
            box(2.0, 0.0, 0.0, 14.0, 16.0, 16.0),
            box(0.0, 0.0, 2.0, 16.0, 16.0, 14.0),
            box(2.0, 0.0, 0.0, 14.0, 16.0, 16.0)
         ),
         true,
         0
      )
   );
   public static final RegistryEntry<Block> PLATE = REGISTRY.register(
      "plate",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.BONE_BLOCK).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(2.0, 0.0, 2.0, 14.0, 1.0, 14.0), box(2.0, 0.0, 2.0, 14.0, 1.0, 14.0), box(2.0, 0.0, 2.0, 14.0, 1.0, 14.0), box(2.0, 0.0, 2.0, 14.0, 1.0, 14.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> KETTLE = REGISTRY.register(
      "kettle",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.LANTERN).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(4.0, 0.0, 4.0, 12.0, 8.0, 12.0), box(4.0, 0.0, 4.0, 12.0, 8.0, 12.0), box(4.0, 0.0, 4.0, 12.0, 8.0, 12.0), box(4.0, 0.0, 4.0, 12.0, 8.0, 12.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> TEAPOT = REGISTRY.register(
      "teapot",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.BONE_BLOCK).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(4.0, 0.0, 4.0, 12.0, 6.0, 12.0), box(4.0, 0.0, 4.0, 12.0, 6.0, 12.0), box(4.0, 0.0, 4.0, 12.0, 6.0, 12.0), box(4.0, 0.0, 4.0, 12.0, 6.0, 12.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> TROPHY = REGISTRY.register(
      "trophy",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.LANTERN).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(4.0, 0.0, 4.0, 12.0, 13.0, 12.0),
            box(4.0, 0.0, 4.0, 12.0, 13.0, 12.0),
            box(4.0, 0.0, 4.0, 12.0, 13.0, 12.0),
            box(4.0, 0.0, 4.0, 12.0, 13.0, 12.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> WHEELCHAIR = REGISTRY.register(
      "wheelchair",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 10.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 10.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 10.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 10.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> OTTO = REGISTRY.register(
      "otto",
      () -> new SoundOnUseBlock(
         Properties.of().sound(SoundType.SNOW).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.75, 0.0, 5.0, 15.1875, 14.25, 11.0),
            box(5.0, 0.0, 0.75, 11.0, 14.25, 15.1875),
            box(0.8125, 0.0, 5.0, 15.25, 14.25, 11.0),
            box(5.0, 0.0, 0.8125, 11.0, 14.25, 15.25)
         ),
         true,
         0,
         false,
         DoomsdayDecorationModSounds.OTTO
      )
   );
   public static final RegistryEntry<Block> RADIATOR = REGISTRY.register(
      "radiator",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.BONE_BLOCK).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 11.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 5.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 5.0),
            box(11.0, 0.0, 0.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DOOR_1 = REGISTRY.register(
      "door_1",
      () -> new DecoDoorBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.METAL)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false)
            .dynamicShape(),
         BlockSetType.OAK,
         0
      )
   );
   public static final RegistryEntry<Block> DOOR_2 = REGISTRY.register(
      "door_2",
      () -> new DecoDoorBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.METAL)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false)
            .dynamicShape(),
         BlockSetType.OAK,
         0
      )
   );
   public static final RegistryEntry<Block> DOOR_3 = REGISTRY.register(
      "door_3",
      () -> new DecoDoorBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false)
            .dynamicShape(),
         BlockSetType.OAK,
         0
      )
   );
   public static final RegistryEntry<Block> DOOR_4 = REGISTRY.register(
      "door_4",
      () -> new DecoDoorBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.METAL)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false)
            .dynamicShape(),
         BlockSetType.OAK,
         0
      )
   );
   public static final RegistryEntry<Block> DOOR_5 = REGISTRY.register(
      "door_5",
      () -> new DecoDoorBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false)
            .dynamicShape(),
         BlockSetType.OAK,
         0
      )
   );
   public static final RegistryEntry<Block> DOOR_6 = REGISTRY.register(
      "door_6",
      () -> new DecoDoorBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false)
            .dynamicShape(),
         BlockSetType.OAK,
         0
      )
   );
   public static final RegistryEntry<Block> DOOR_7 = REGISTRY.register(
      "door_7",
      () -> new DecoDoorBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.METAL)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false)
            .dynamicShape(),
         BlockSetType.OAK,
         0
      )
   );
   public static final RegistryEntry<Block> DOOR_8 = REGISTRY.register(
      "door_8",
      () -> new DecoDoorBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.METAL)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false)
            .dynamicShape(),
         BlockSetType.OAK,
         0
      )
   );
   public static final RegistryEntry<Block> DOOR_9 = REGISTRY.register(
      "door_9",
      () -> new DecoDoorBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false)
            .dynamicShape(),
         BlockSetType.OAK,
         0
      )
   );
   public static final RegistryEntry<Block> DOOR_10 = REGISTRY.register(
      "door_10",
      () -> new DecoDoorBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.METAL)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false)
            .dynamicShape(),
         BlockSetType.OAK,
         0
      )
   );
   public static final RegistryEntry<Block> DOOR_11 = REGISTRY.register(
      "door_11",
      () -> new DecoDoorBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false)
            .dynamicShape(),
         BlockSetType.OAK,
         0
      )
   );
   public static final RegistryEntry<Block> DOOR_12 = REGISTRY.register(
      "door_12",
      () -> new DecoDoorBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.METAL)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false)
            .dynamicShape(),
         BlockSetType.OAK,
         0
      )
   );
   public static final RegistryEntry<Block> DOOR_13 = REGISTRY.register(
      "door_13",
      () -> new DecoDoorBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.CHAIN)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false)
            .dynamicShape(),
         BlockSetType.OAK,
         0
      )
   );
   public static final RegistryEntry<Block> DOOR_14 = REGISTRY.register(
      "door_14",
      () -> new DecoDoorBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.METAL)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false)
            .dynamicShape(),
         BlockSetType.OAK,
         0
      )
   );
   public static final RegistryEntry<Block> DOOR_15 = REGISTRY.register(
      "door_15",
      () -> new DecoDoorBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.METAL)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false)
            .dynamicShape(),
         BlockSetType.OAK,
         0
      )
   );
   public static final RegistryEntry<Block> DOOR_16 = REGISTRY.register(
      "door_16",
      () -> new DecoDoorBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.GLASS)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false)
            .dynamicShape(),
         BlockSetType.OAK,
         0
      )
   );
   public static final RegistryEntry<Block> DAMAGEDOOR_11 = REGISTRY.register(
      "damagedoor_11",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 3.0, 32.0),
            box(-16.0, 0.0, 0.0, 16.0, 3.0, 16.0),
            box(0.0, 0.0, -16.0, 16.0, 3.0, 16.0),
            box(0.0, 0.0, 0.0, 32.0, 3.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DAMAGEDOOR_12 = REGISTRY.register(
      "damagedoor_12",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DAMAGEDDOOR_21 = REGISTRY.register(
      "damageddoor_21",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 3.0, 32.0),
            box(-16.0, 0.0, 0.0, 16.0, 3.0, 16.0),
            box(0.0, 0.0, -16.0, 16.0, 3.0, 16.0),
            box(0.0, 0.0, 0.0, 32.0, 3.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DAMAGEDDOOR_22 = REGISTRY.register(
      "damageddoor_22",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DAMAGEDDOOR_31 = REGISTRY.register(
      "damageddoor_31",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 3.0, 32.0),
            box(-16.0, 0.0, 0.0, 16.0, 3.0, 16.0),
            box(0.0, 0.0, -16.0, 16.0, 3.0, 16.0),
            box(0.0, 0.0, 0.0, 32.0, 3.0, 16.0)
         ),
         true,
         0,
         true
      )
   );
   public static final RegistryEntry<Block> DAMAGEDDOOR_32 = REGISTRY.register(
      "damageddoor_32",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0)
         ),
         true,
         0,
         true
      )
   );
   public static final RegistryEntry<Block> DAMAGEDDOOR_41 = REGISTRY.register(
      "damageddoor_41",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 3.0, 32.0),
            box(-16.0, 0.0, 0.0, 16.0, 3.0, 16.0),
            box(0.0, 0.0, -16.0, 16.0, 3.0, 16.0),
            box(0.0, 0.0, 0.0, 32.0, 3.0, 16.0)
         ),
         true,
         0,
         true
      )
   );
   public static final RegistryEntry<Block> DAMAGEDDOOR_42 = REGISTRY.register(
      "damageddoor_42",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0)
         ),
         true,
         0,
         true
      )
   );
   public static final RegistryEntry<Block> DAMAGEDDOOR_51 = REGISTRY.register(
      "damageddoor_51",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 3.0, 32.0),
            box(-16.0, 0.0, 0.0, 16.0, 3.0, 16.0),
            box(0.0, 0.0, -16.0, 16.0, 3.0, 16.0),
            box(0.0, 0.0, 0.0, 32.0, 3.0, 16.0)
         ),
         true,
         0,
         true
      )
   );
   public static final RegistryEntry<Block> DAMAGEDDOOR_52 = REGISTRY.register(
      "damageddoor_52",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0)
         ),
         true,
         0,
         true
      )
   );
   public static final RegistryEntry<Block> DAMAGEDDOOR_61 = REGISTRY.register(
      "damageddoor_61",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 3.0, 32.0),
            box(-16.0, 0.0, 0.0, 16.0, 3.0, 16.0),
            box(0.0, 0.0, -16.0, 16.0, 3.0, 16.0),
            box(0.0, 0.0, 0.0, 32.0, 3.0, 16.0)
         ),
         true,
         0,
         true
      )
   );
   public static final RegistryEntry<Block> DAMAGEDDOOR_62 = REGISTRY.register(
      "damageddoor_62",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0)
         ),
         true,
         0,
         true
      )
   );
   public static final RegistryEntry<Block> DAMAGEDDOOR_71 = REGISTRY.register(
      "damageddoor_71",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 3.0, 32.0),
            box(-16.0, 0.0, 0.0, 16.0, 3.0, 16.0),
            box(0.0, 0.0, -16.0, 16.0, 3.0, 16.0),
            box(0.0, 0.0, 0.0, 32.0, 3.0, 16.0)
         ),
         true,
         0,
         true
      )
   );
   public static final RegistryEntry<Block> DAMAGEDDOOR_72 = REGISTRY.register(
      "damageddoor_72",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0)
         ),
         true,
         0,
         true
      )
   );
   public static final RegistryEntry<Block> DAMAGEDDOOR_81 = REGISTRY.register(
      "damageddoor_81",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 3.0, 32.0),
            box(-16.0, 0.0, 0.0, 16.0, 3.0, 16.0),
            box(0.0, 0.0, -16.0, 16.0, 3.0, 16.0),
            box(0.0, 0.0, 0.0, 32.0, 3.0, 16.0)
         ),
         true,
         0,
         true
      )
   );
   public static final RegistryEntry<Block> DAMAGEDDOOR_82 = REGISTRY.register(
      "damageddoor_82",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0)
         ),
         true,
         0,
         true
      )
   );
   public static final RegistryEntry<Block> DAMAGEDDOOR_91 = REGISTRY.register(
      "damageddoor_91",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 3.0, 32.0),
            box(-16.0, 0.0, 0.0, 16.0, 3.0, 16.0),
            box(0.0, 0.0, -16.0, 16.0, 3.0, 16.0),
            box(0.0, 0.0, 0.0, 32.0, 3.0, 16.0)
         ),
         true,
         0,
         true
      )
   );
   public static final RegistryEntry<Block> DAMAGEDDOOR_92 = REGISTRY.register(
      "damageddoor_92",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0)
         ),
         true,
         0,
         true
      )
   );
   public static final RegistryEntry<Block> DAMAGEDDOOR_101 = REGISTRY.register(
      "damageddoor_101",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 3.0, 32.0),
            box(-16.0, 0.0, 0.0, 16.0, 3.0, 16.0),
            box(0.0, 0.0, -16.0, 16.0, 3.0, 16.0),
            box(0.0, 0.0, 0.0, 32.0, 3.0, 16.0)
         ),
         true,
         0,
         true
      )
   );
   public static final RegistryEntry<Block> DAMAGEDDOOR_102 = REGISTRY.register(
      "damageddoor_102",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0)
         ),
         true,
         0,
         true
      )
   );
   public static final RegistryEntry<Block> DAMAGEDDOOR_111 = REGISTRY.register(
      "damageddoor_111",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 3.0, 32.0),
            box(-16.0, 0.0, 0.0, 16.0, 3.0, 16.0),
            box(0.0, 0.0, -16.0, 16.0, 3.0, 16.0),
            box(0.0, 0.0, 0.0, 32.0, 3.0, 16.0)
         ),
         true,
         0,
         true
      )
   );
   public static final RegistryEntry<Block> DAMAGEDDOOR_112 = REGISTRY.register(
      "damageddoor_112",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0)
         ),
         true,
         0,
         true
      )
   );
   public static final RegistryEntry<Block> DAMAGEDDOOR_121 = REGISTRY.register(
      "damageddoor_121",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 3.0, 32.0),
            box(-16.0, 0.0, 0.0, 16.0, 3.0, 16.0),
            box(0.0, 0.0, -16.0, 16.0, 3.0, 16.0),
            box(0.0, 0.0, 0.0, 32.0, 3.0, 16.0)
         ),
         true,
         0,
         true
      )
   );
   public static final RegistryEntry<Block> DAMAGEDDOOR_122 = REGISTRY.register(
      "damageddoor_122",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0)
         ),
         true,
         0,
         true
      )
   );
   public static final RegistryEntry<Block> DAMAGEDDOOR_131 = REGISTRY.register(
      "damageddoor_131",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.CHAIN).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 3.0, 32.0),
            box(-16.0, 0.0, 0.0, 16.0, 3.0, 16.0),
            box(0.0, 0.0, -16.0, 16.0, 3.0, 16.0),
            box(0.0, 0.0, 0.0, 32.0, 3.0, 16.0)
         ),
         true,
         0,
         true
      )
   );
   public static final RegistryEntry<Block> DAMAGEDDOOR_132 = REGISTRY.register(
      "damageddoor_132",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.CHAIN).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0)
         ),
         true,
         0,
         true
      )
   );
   public static final RegistryEntry<Block> DAMAGEDDOOR_141 = REGISTRY.register(
      "damageddoor_141",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 3.0, 32.0),
            box(-16.0, 0.0, 0.0, 16.0, 3.0, 16.0),
            box(0.0, 0.0, -16.0, 16.0, 3.0, 16.0),
            box(0.0, 0.0, 0.0, 32.0, 3.0, 16.0)
         ),
         true,
         0,
         true
      )
   );
   public static final RegistryEntry<Block> DAMAGEDDOOR_142 = REGISTRY.register(
      "damageddoor_142",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0)
         ),
         true,
         0,
         true
      )
   );
   public static final RegistryEntry<Block> DAMAGEDDOOR_151 = REGISTRY.register(
      "damageddoor_151",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 3.0, 32.0),
            box(-16.0, 0.0, 0.0, 16.0, 3.0, 16.0),
            box(0.0, 0.0, -16.0, 16.0, 3.0, 16.0),
            box(0.0, 0.0, 0.0, 32.0, 3.0, 16.0)
         ),
         true,
         0,
         true
      )
   );
   public static final RegistryEntry<Block> DAMAGEDDOOR_152 = REGISTRY.register(
      "damageddoor_152",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0)
         ),
         true,
         0,
         true
      )
   );
   public static final RegistryEntry<Block> DAMAGEDDOOR_161 = REGISTRY.register(
      "damageddoor_161",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.GLASS).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 3.0, 32.0),
            box(-16.0, 0.0, 0.0, 16.0, 3.0, 16.0),
            box(0.0, 0.0, -16.0, 16.0, 3.0, 16.0),
            box(0.0, 0.0, 0.0, 32.0, 3.0, 16.0)
         ),
         true,
         0,
         true
      )
   );
   public static final RegistryEntry<Block> DAMAGEDDOOR_162 = REGISTRY.register(
      "damageddoor_162",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.GLASS).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0)
         ),
         true,
         0,
         true
      )
   );
   public static final RegistryEntry<Block> LADDER_1 = REGISTRY.register(
      "ladder_1",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 13.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 3.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 3.0),
            box(13.0, 0.0, 0.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> LADDER_2 = REGISTRY.register(
      "ladder_2",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 13.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 3.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 3.0),
            box(13.0, 0.0, 0.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> LADDER_3 = REGISTRY.register(
      "ladder_3",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 13.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 3.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 3.0),
            box(13.0, 0.0, 0.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> LADDER_4 = REGISTRY.register(
      "ladder_4",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, -16.0, -12.0, 16.0, 32.0, 28.0),
            box(-12.0, -16.0, 0.0, 28.0, 32.0, 16.0),
            box(0.0, -16.0, -12.0, 16.0, 32.0, 28.0),
            box(-12.0, -16.0, 0.0, 28.0, 32.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> LADDER_5 = REGISTRY.register(
      "ladder_5",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, -16.0, -6.0, 16.0, 31.0, 16.0),
            box(0.0, -16.0, 0.0, 22.0, 31.0, 16.0),
            box(0.0, -16.0, 0.0, 16.0, 31.0, 22.0),
            box(-6.0, -16.0, 0.0, 16.0, 31.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> PAN = REGISTRY.register(
      "pan",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(3.0, 0.0, 3.0, 13.0, 3.0, 13.0), box(3.0, 0.0, 3.0, 13.0, 3.0, 13.0), box(3.0, 0.0, 3.0, 13.0, 3.0, 13.0), box(3.0, 0.0, 3.0, 13.0, 3.0, 13.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> GLASSSHARDS = REGISTRY.register(
      "glassshards",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.HAT)
            .sound(SoundType.GLASS)
            .strength(1.0F, 10.0F)
            .noCollission()
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> GLASSSHARDS_2 = REGISTRY.register(
      "glassshards_2",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.HAT)
            .sound(SoundType.GLASS)
            .strength(1.0F, 10.0F)
            .noCollission()
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> GLASSSHARDS_3 = REGISTRY.register(
      "glassshards_3",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.HAT)
            .sound(SoundType.GLASS)
            .strength(1.0F, 10.0F)
            .noCollission()
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> GUARDRAIL = REGISTRY.register(
      "guardrail",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 16.0, 2.0),
            box(14.0, 0.0, 0.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 14.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 2.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> CORNERGUARDRAIL = REGISTRY.register(
      "cornerguardrail",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            Shapes.or(box(0.0, 0.0, 2.0, 2.0, 16.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 16.0, 2.0)),
            Shapes.or(box(0.0, 0.0, 0.0, 14.0, 16.0, 2.0), box(14.0, 0.0, 0.0, 16.0, 16.0, 16.0)),
            Shapes.or(box(14.0, 0.0, 0.0, 16.0, 16.0, 14.0), box(0.0, 0.0, 14.0, 16.0, 16.0, 16.0)),
            Shapes.or(box(2.0, 0.0, 14.0, 16.0, 16.0, 16.0), box(0.0, 0.0, 0.0, 2.0, 16.0, 16.0))
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> LEFTESCALATOR = REGISTRY.register(
      "leftescalator",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(14.0, 0.0, 0.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 14.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 2.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 2.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> RIGHTESCALATOR = REGISTRY.register(
      "rightescalator",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 2.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 2.0),
            box(14.0, 0.0, 0.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 14.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> ESCALATOR = REGISTRY.register(
      "escalator",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            Shapes.or(box(14.0, 0.0, 0.0, 16.0, 16.0, 16.0), box(0.0, 0.0, 0.0, 2.0, 16.0, 16.0)),
            Shapes.or(box(0.0, 0.0, 14.0, 16.0, 16.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 16.0, 2.0)),
            Shapes.or(box(0.0, 0.0, 0.0, 2.0, 16.0, 16.0), box(14.0, 0.0, 0.0, 16.0, 16.0, 16.0)),
            Shapes.or(box(0.0, 0.0, 0.0, 16.0, 16.0, 2.0), box(0.0, 0.0, 14.0, 16.0, 16.0, 16.0))
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> IRONPLATE_1 = REGISTRY.register(
      "ironplate_1",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 14.0, 0.0, 16.0, 16.0, 16.0),
            box(0.0, 14.0, 0.0, 16.0, 16.0, 16.0),
            box(0.0, 14.0, 0.0, 16.0, 16.0, 16.0),
            box(0.0, 14.0, 0.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> IRONPLATE_2 = REGISTRY.register(
      "ironplate_2",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            Shapes.or(box(0.0, 14.0, 0.0, 16.0, 16.0, 16.0), box(4.0, 0.0, 4.0, 12.0, 14.0, 12.0)),
            Shapes.or(box(0.0, 14.0, 0.0, 16.0, 16.0, 16.0), box(4.0, 0.0, 4.0, 12.0, 14.0, 12.0)),
            Shapes.or(box(0.0, 14.0, 0.0, 16.0, 16.0, 16.0), box(4.0, 0.0, 4.0, 12.0, 14.0, 12.0)),
            Shapes.or(box(0.0, 14.0, 0.0, 16.0, 16.0, 16.0), box(4.0, 0.0, 4.0, 12.0, 14.0, 12.0))
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> IRONPLATE_3 = REGISTRY.register(
      "ironplate_3",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 2.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 2.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 2.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 2.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> IRONSTAIRCASE = REGISTRY.register(
      "ironstaircase",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            Shapes.or(box(0.0, 8.0, 8.0, 16.0, 16.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0)),
            Shapes.or(box(0.0, 8.0, 0.0, 8.0, 16.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0)),
            Shapes.or(box(0.0, 8.0, 0.0, 16.0, 16.0, 8.0), box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0)),
            Shapes.or(box(8.0, 8.0, 0.0, 16.0, 16.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0))
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> CORNERIRONMESH = REGISTRY.register(
      "cornerironmesh",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.CHAIN).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            Shapes.or(box(0.0, 0.0, 2.0, 2.0, 16.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 16.0, 2.0)),
            Shapes.or(box(0.0, 0.0, 0.0, 14.0, 16.0, 2.0), box(14.0, 0.0, 0.0, 16.0, 16.0, 16.0)),
            Shapes.or(box(14.0, 0.0, 0.0, 16.0, 16.0, 14.0), box(0.0, 0.0, 14.0, 16.0, 16.0, 16.0)),
            Shapes.or(box(2.0, 0.0, 14.0, 16.0, 16.0, 16.0), box(0.0, 0.0, 0.0, 2.0, 16.0, 16.0))
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> WIREMESH_3 = REGISTRY.register(
      "wiremesh_3",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .sound(SoundType.CHAIN)
            .strength(1.0F, 10.0F)
            .noCollission()
            .friction(0.3F)
            .speedFactor(0.1F)
            .jumpFactor(0.2F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 8.5, 2.0), box(14.0, 0.0, 0.0, 16.0, 8.5, 16.0), box(0.0, 0.0, 14.0, 16.0, 8.5, 16.0), box(0.0, 0.0, 0.0, 2.0, 8.5, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> CORNERWIREMESH = REGISTRY.register(
      "cornerwiremesh",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .sound(SoundType.CHAIN)
            .strength(1.0F, 10.0F)
            .noCollission()
            .friction(0.3F)
            .speedFactor(0.1F)
            .jumpFactor(0.2F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 8.5, 16.0), box(0.0, 0.0, 0.0, 16.0, 8.5, 16.0), box(0.0, 0.0, 0.0, 16.0, 8.5, 16.0), box(0.0, 0.0, 0.0, 16.0, 8.5, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> ROUNDLAMPS = REGISTRY.register(
      "roundlamps",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .sound(SoundType.METAL)
            .strength(1.0F, 10.0F)
            .lightLevel(s -> 15)
            .noCollission()
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(1.0, 14.0, 1.0, 15.0, 16.0, 15.0),
            box(1.0, 14.0, 1.0, 15.0, 16.0, 15.0),
            box(1.0, 14.0, 1.0, 15.0, 16.0, 15.0),
            box(1.0, 14.0, 1.0, 15.0, 16.0, 15.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> ROUNDLAMPS_2 = REGISTRY.register(
      "roundlamps_2",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(1.0, 14.0, 1.0, 15.0, 16.0, 15.0),
            box(1.0, 14.0, 1.0, 15.0, 16.0, 15.0),
            box(1.0, 14.0, 1.0, 15.0, 16.0, 15.0),
            box(1.0, 14.0, 1.0, 15.0, 16.0, 15.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BATHTUB = REGISTRY.register(
      "bathtub",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.BONE_BLOCK).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 16.0, 32.0),
            box(-16.0, 0.0, 0.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, -16.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 32.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> WATERPIPE_1 = REGISTRY.register(
      "waterpipe_1",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.BAMBOO_WOOD)
            .strength(1.0F, 10.0F)
            .noCollission()
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(6.0, 0.0, 12.0, 10.0, 16.0, 16.0),
            box(0.0, 0.0, 6.0, 4.0, 16.0, 10.0),
            box(6.0, 0.0, 0.0, 10.0, 16.0, 4.0),
            box(12.0, 0.0, 6.0, 16.0, 16.0, 10.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> WATERPIPE_2 = REGISTRY.register(
      "waterpipe_2",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.BAMBOO_WOOD)
            .strength(1.0F, 10.0F)
            .noCollission()
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 6.0, 12.0, 16.0, 10.0, 16.0),
            box(0.0, 6.0, 0.0, 4.0, 10.0, 16.0),
            box(0.0, 6.0, 0.0, 16.0, 10.0, 4.0),
            box(12.0, 6.0, 0.0, 16.0, 10.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> CORNERWATERPIPE_1 = REGISTRY.register(
      "cornerwaterpipe_1",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.BAMBOO_WOOD)
            .strength(1.0F, 10.0F)
            .noCollission()
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 12.0, 10.0, 10.0, 16.0),
            box(0.0, 0.0, 0.0, 4.0, 10.0, 10.0),
            box(6.0, 0.0, 0.0, 16.0, 10.0, 4.0),
            box(12.0, 0.0, 6.0, 16.0, 10.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> CORNERWATERPIPE_2 = REGISTRY.register(
      "cornerwaterpipe_2",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.BAMBOO_WOOD)
            .strength(1.0F, 10.0F)
            .noCollission()
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(6.0, 0.0, 12.0, 16.0, 10.0, 16.0),
            box(0.0, 0.0, 6.0, 4.0, 10.0, 16.0),
            box(0.0, 0.0, 0.0, 10.0, 10.0, 4.0),
            box(12.0, 0.0, 0.0, 16.0, 10.0, 10.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> CORNERWATERPIPE_3 = REGISTRY.register(
      "cornerwaterpipe_3",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.BAMBOO_WOOD)
            .strength(1.0F, 10.0F)
            .noCollission()
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 6.0, 12.0, 10.0, 16.0, 16.0),
            box(0.0, 6.0, 0.0, 4.0, 16.0, 10.0),
            box(6.0, 6.0, 0.0, 16.0, 16.0, 4.0),
            box(12.0, 6.0, 6.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> CORNERWATERPIPE_4 = REGISTRY.register(
      "cornerwaterpipe_4",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.BAMBOO_WOOD)
            .strength(1.0F, 10.0F)
            .noCollission()
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(6.0, 6.0, 12.0, 16.0, 16.0, 16.0),
            box(0.0, 6.0, 6.0, 4.0, 16.0, 16.0),
            box(0.0, 6.0, 0.0, 10.0, 16.0, 4.0),
            box(12.0, 6.0, 0.0, 16.0, 16.0, 10.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> WATERPIPE_3 = REGISTRY.register(
      "waterpipe_3",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.BAMBOO_WOOD)
            .strength(1.0F, 10.0F)
            .noCollission()
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 12.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 4.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 4.0),
            box(12.0, 0.0, 0.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> TWATERPIPE_1 = REGISTRY.register(
      "twaterpipe_1",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.BAMBOO_WOOD)
            .strength(1.0F, 10.0F)
            .noCollission()
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 12.0, 16.0, 10.0, 16.0),
            box(0.0, 0.0, 0.0, 4.0, 10.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 10.0, 4.0),
            box(12.0, 0.0, 0.0, 16.0, 10.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> TWATERPIPE_2 = REGISTRY.register(
      "twaterpipe_2",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.BAMBOO_WOOD)
            .strength(1.0F, 10.0F)
            .noCollission()
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 6.0, 12.0, 16.0, 16.0, 16.0),
            box(0.0, 6.0, 0.0, 4.0, 16.0, 16.0),
            box(0.0, 6.0, 0.0, 16.0, 16.0, 4.0),
            box(12.0, 6.0, 0.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> TWATERPIPE_3 = REGISTRY.register(
      "twaterpipe_3",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.BAMBOO_WOOD)
            .strength(1.0F, 10.0F)
            .noCollission()
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(6.0, 0.0, 12.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 6.0, 4.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 10.0, 16.0, 4.0),
            box(12.0, 0.0, 0.0, 16.0, 16.0, 10.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> TWATERPIPE_4 = REGISTRY.register(
      "twaterpipe_4",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.BAMBOO_WOOD)
            .strength(1.0F, 10.0F)
            .noCollission()
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 12.0, 10.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 4.0, 16.0, 10.0),
            box(6.0, 0.0, 0.0, 16.0, 16.0, 4.0),
            box(12.0, 0.0, 6.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> TEDDYBEAR = REGISTRY.register(
      "teddybear",
      () -> new SoundOnUseBlock(
         Properties.of().ignitedByLava().sound(SoundType.WOOL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(3.0, 0.0, 7.0, 13.0, 14.0, 16.0),
            box(0.0, 0.0, 3.0, 9.0, 14.0, 13.0),
            box(3.0, 0.0, 0.0, 13.0, 14.0, 9.0),
            box(7.0, 0.0, 3.0, 16.0, 14.0, 13.0)
         ),
         true,
         0,
         false,
         DoomsdayDecorationModSounds.HUZAI
      )
   );
   public static final RegistryEntry<Block> STROLLER = REGISTRY.register(
      "stroller",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(2.0, 0.0, 0.0, 14.0, 18.0, 16.0),
            box(0.0, 0.0, 2.0, 16.0, 18.0, 14.0),
            box(2.0, 0.0, 0.0, 14.0, 18.0, 16.0),
            box(0.0, 0.0, 2.0, 16.0, 18.0, 14.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> WEAPON_RACK = REGISTRY.register(
      "weapon_rack",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 8.0, 32.0, 32.0, 16.0),
            box(0.0, 0.0, 0.0, 8.0, 32.0, 32.0),
            box(-16.0, 0.0, 0.0, 16.0, 32.0, 8.0),
            box(8.0, 0.0, -16.0, 16.0, 32.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> WEAPON_RACK_2 = REGISTRY.register(
      "weapon_rack_2",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 8.0, 32.0, 32.0, 16.0),
            box(0.0, 0.0, 0.0, 8.0, 32.0, 32.0),
            box(-16.0, 0.0, 0.0, 16.0, 32.0, 8.0),
            box(8.0, 0.0, -16.0, 16.0, 32.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> WEAPON_RACK_3 = REGISTRY.register(
      "weapon_rack_3",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 8.0, 32.0, 32.0, 16.0),
            box(0.0, 0.0, 0.0, 8.0, 32.0, 32.0),
            box(-16.0, 0.0, 0.0, 16.0, 32.0, 8.0),
            box(8.0, 0.0, -16.0, 16.0, 32.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> WEAPON_RACK_4 = REGISTRY.register(
      "weapon_rack_4",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 8.0, 32.0, 32.0, 16.0),
            box(0.0, 0.0, 0.0, 8.0, 32.0, 32.0),
            box(-16.0, 0.0, 0.0, 16.0, 32.0, 8.0),
            box(8.0, 0.0, -16.0, 16.0, 32.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> MOWER = REGISTRY.register(
      "mower",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 9.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 9.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 9.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 9.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> PRINTER = REGISTRY.register(
      "printer",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 24.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 24.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 24.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 24.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> GLOBE = REGISTRY.register(
      "globe",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(4.5, 0.0, 4.5, 11.5, 12.0, 11.5),
            box(4.5, 0.0, 4.5, 11.5, 12.0, 11.5),
            box(4.5, 0.0, 4.5, 11.5, 12.0, 11.5),
            box(4.5, 0.0, 4.5, 11.5, 12.0, 11.5)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DESK = REGISTRY.register(
      "desk",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(-16.0, 0.0, 0.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, -16.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 32.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 32.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DESK_2 = REGISTRY.register(
      "desk_2",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 32.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 32.0),
            box(-16.0, 0.0, 0.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, -16.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DESK_3 = REGISTRY.register(
      "desk_3",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(-16.0, 0.0, 0.0, 32.0, 16.0, 16.0),
            box(0.0, 0.0, -16.0, 16.0, 16.0, 32.0),
            box(-16.0, 0.0, 0.0, 32.0, 16.0, 16.0),
            box(0.0, 0.0, -16.0, 16.0, 16.0, 32.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> TABLELAMP_2 = REGISTRY.register(
      "tablelamp_2",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.LANTERN).strength(1.0F, 10.0F).lightLevel(s -> 10).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(5.0, 0.0, 5.0, 11.0, 13.0, 11.0),
            box(5.0, 0.0, 5.0, 11.0, 13.0, 11.0),
            box(5.0, 0.0, 5.0, 11.0, 13.0, 11.0),
            box(5.0, 0.0, 5.0, 11.0, 13.0, 11.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> FOLDER_1 = REGISTRY.register(
      "folder_1",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.BAMBOO_WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 4.0, 16.0, 12.0, 12.0),
            box(4.0, 0.0, 0.0, 12.0, 12.0, 16.0),
            box(0.0, 0.0, 4.0, 16.0, 12.0, 12.0),
            box(4.0, 0.0, 0.0, 12.0, 12.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> FOLDER_2 = REGISTRY.register(
      "folder_2",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.BAMBOO_WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(4.0, 0.0, 2.0, 12.0, 12.0, 14.0),
            box(2.0, 0.0, 4.0, 14.0, 12.0, 12.0),
            box(4.0, 0.0, 2.0, 12.0, 12.0, 14.0),
            box(2.0, 0.0, 4.0, 14.0, 12.0, 12.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> OFFICE_CHAIR = REGISTRY.register(
      "office_chair",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 12.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 12.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 12.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 12.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> WATERDISPENSER = REGISTRY.register(
      "waterdispenser",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(2.0, 0.0, 2.0, 14.0, 32.0, 14.0),
            box(2.0, 0.0, 2.0, 14.0, 32.0, 14.0),
            box(2.0, 0.0, 2.0, 14.0, 32.0, 14.0),
            box(2.0, 0.0, 2.0, 14.0, 32.0, 14.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> CLASSROOMDESK = REGISTRY.register(
      "classroomdesk",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 1.0, 16.0, 16.0, 15.0),
            box(1.0, 0.0, 0.0, 15.0, 16.0, 16.0),
            box(0.0, 0.0, 1.0, 16.0, 16.0, 15.0),
            box(1.0, 0.0, 0.0, 15.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> CLASSROOMCHAIRS = REGISTRY.register(
      "classroomchairs",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.LANTERN).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(2.0, 0.0, 2.0, 14.0, 12.0, 13.0),
            box(3.0, 0.0, 2.0, 14.0, 12.0, 14.0),
            box(2.0, 0.0, 3.0, 14.0, 12.0, 14.0),
            box(2.0, 0.0, 2.0, 13.0, 12.0, 14.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> PLATFORM = REGISTRY.register(
      "platform",
      () -> new FacingWaterDecoBlock(
         Properties.of().ignitedByLava().instrument(NoteBlockInstrument.BASS).sound(SoundType.WOOD).strength(1.0F, 10.0F), null, false, 0, false
      )
   );
   public static final RegistryEntry<Block> BLACKBOARD = REGISTRY.register(
      "blackboard",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 13.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 3.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 3.0),
            box(13.0, 0.0, 0.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BLACKBOARD_2 = REGISTRY.register(
      "blackboard_2",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 13.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 3.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 3.0),
            box(13.0, 0.0, 0.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BLACKBOARD_3 = REGISTRY.register(
      "blackboard_3",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 13.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 3.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 3.0),
            box(13.0, 0.0, 0.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BLACKBOARD_4 = REGISTRY.register(
      "blackboard_4",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 13.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 3.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 3.0),
            box(13.0, 0.0, 0.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BLACKBOARD_5 = REGISTRY.register(
      "blackboard_5",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 13.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 3.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 3.0),
            box(13.0, 0.0, 0.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BLACKBOARD_6 = REGISTRY.register(
      "blackboard_6",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 13.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 3.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 3.0),
            box(13.0, 0.0, 0.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BLACKBOARD_7 = REGISTRY.register(
      "blackboard_7",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 13.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 3.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 3.0),
            box(13.0, 0.0, 0.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BLACKBOARD_8 = REGISTRY.register(
      "blackboard_8",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 13.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 3.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 3.0),
            box(13.0, 0.0, 0.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BLACKBOARD_9 = REGISTRY.register(
      "blackboard_9",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 13.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 3.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 3.0),
            box(13.0, 0.0, 0.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BLACKBOARD_10 = REGISTRY.register(
      "blackboard_10",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 13.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 3.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 3.0),
            box(13.0, 0.0, 0.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BROADCASTER = REGISTRY.register(
      "broadcaster",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.LANTERN).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(2.0, 1.0, 11.0, 14.0, 15.0, 16.0),
            box(0.0, 1.0, 2.0, 5.0, 15.0, 14.0),
            box(2.0, 1.0, 0.0, 14.0, 15.0, 5.0),
            box(11.0, 1.0, 2.0, 16.0, 15.0, 14.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> MICROPHONE = REGISTRY.register(
      "microphone",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.LANTERN).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(4.0, 0.0, 4.0, 12.0, 26.0, 12.0),
            box(4.0, 0.0, 4.0, 12.0, 26.0, 12.0),
            box(4.0, 0.0, 4.0, 12.0, 26.0, 12.0),
            box(4.0, 0.0, 4.0, 12.0, 26.0, 12.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> MICROPHONE_2 = REGISTRY.register(
      "microphone_2",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.LANTERN).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(4.0, 0.0, 4.0, 12.0, 10.0, 12.0),
            box(4.0, 0.0, 4.0, 12.0, 10.0, 12.0),
            box(4.0, 0.0, 4.0, 12.0, 10.0, 12.0),
            box(4.0, 0.0, 4.0, 12.0, 10.0, 12.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BASKETBALLHOOP = REGISTRY.register(
      "basketballhoop",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(-16.0, 0.0, 3.0, 32.0, 32.0, 10.0),
            box(6.0, 0.0, -16.0, 13.0, 32.0, 32.0),
            box(-16.0, 0.0, 6.0, 32.0, 32.0, 13.0),
            box(3.0, 0.0, -16.0, 10.0, 32.0, 32.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> PARKSTREETLIGHTS = REGISTRY.register(
      "parkstreetlights",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.LANTERN).strength(1.0F, 10.0F).lightLevel(s -> 10).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(3.0, 0.0, 3.0, 13.0, 11.0, 13.0),
            box(3.0, 0.0, 3.0, 13.0, 11.0, 13.0),
            box(3.0, 0.0, 3.0, 13.0, 11.0, 13.0),
            box(3.0, 0.0, 3.0, 13.0, 11.0, 13.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> CHALK = REGISTRY.register(
      "chalk",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.SNOW).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(4.0, 0.0, 4.5, 12.0, 7.0, 11.5), box(4.5, 0.0, 4.0, 11.5, 7.0, 12.0), box(4.0, 0.0, 4.5, 12.0, 7.0, 11.5), box(4.5, 0.0, 4.0, 11.5, 7.0, 12.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> CALENDAR = REGISTRY.register(
      "calendar",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.SNOW).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(3.0, 0.0, 15.0, 13.0, 16.0, 16.0),
            box(0.0, 0.0, 3.0, 1.0, 16.0, 13.0),
            box(3.0, 0.0, 0.0, 13.0, 16.0, 1.0),
            box(15.0, 0.0, 3.0, 16.0, 16.0, 13.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> CALENDAR_2 = REGISTRY.register(
      "calendar_2",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.BAMBOO_WOOD)
            .strength(1.0F, 10.0F)
            .noCollission()
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(2.0, 0.0, 4.0, 14.0, 10.0, 12.0),
            box(4.0, 0.0, 2.0, 12.0, 10.0, 14.0),
            box(2.0, 0.0, 4.0, 14.0, 10.0, 12.0),
            box(4.0, 0.0, 2.0, 12.0, 10.0, 14.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> ROADSIGNPOLE = REGISTRY.register(
      "roadsignpole",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0), box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0), box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0), box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> STOP = REGISTRY.register(
      "stop",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.LANTERN).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0), box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0), box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0), box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> SPEEDLIMIT = REGISTRY.register(
      "speedlimit",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.LANTERN).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0), box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0), box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0), box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BUS_STOP_BOARD = REGISTRY.register(
      "bus_stop_board",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.LANTERN).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0), box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0), box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0), box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> OILTANK = REGISTRY.register(
      "oiltank",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.BAMBOO_WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(5.5, 0.0, 3.0, 10.5, 13.0, 13.0),
            box(3.0, 0.0, 5.5, 13.0, 13.0, 10.5),
            box(5.5, 0.0, 3.0, 10.5, 13.0, 13.0),
            box(3.0, 0.0, 5.5, 13.0, 13.0, 10.5)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> OILTANK_2 = REGISTRY.register(
      "oiltank_2",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.BAMBOO_WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(2.0, 0.0, 0.0, 15.0, 5.0, 16.0), box(0.0, 0.0, 2.0, 16.0, 5.0, 15.0), box(1.0, 0.0, 0.0, 14.0, 5.0, 16.0), box(0.0, 0.0, 1.0, 16.0, 5.0, 14.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> HIGHWAYGUARDRAIL = REGISTRY.register(
      "highwayguardrail",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.LANTERN).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 13.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 3.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 3.0),
            box(13.0, 0.0, 0.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> PROJECTOR = REGISTRY.register(
      "projector",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(2.0, 0.0, 4.0, 14.0, 4.0, 12.0), box(4.0, 0.0, 2.0, 12.0, 4.0, 14.0), box(2.0, 0.0, 4.0, 14.0, 4.0, 12.0), box(4.0, 0.0, 2.0, 12.0, 4.0, 14.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> PROJECTOR_2 = REGISTRY.register(
      "projector_2",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(2.0, 3.0, 3.0, 14.0, 16.0, 13.0),
            box(3.0, 3.0, 2.0, 13.0, 16.0, 14.0),
            box(2.0, 3.0, 3.0, 14.0, 16.0, 13.0),
            box(3.0, 3.0, 2.0, 13.0, 16.0, 14.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> VENTILATIONDUCT = REGISTRY.register("ventilationduct", () -> new VentilationductBlock());
   public static final RegistryEntry<Block> CORNERVENTILATIONDUCT = REGISTRY.register("cornerventilationduct", () -> new CornerventilationductBlock());
   public static final RegistryEntry<Block> CORNERVENTILATIONDUCT_2 = REGISTRY.register(
      "cornerventilationduct_2",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            Shapes.or(
               box(0.0, 1.0, 0.0, 16.0, 15.0, 1.0),
               new VoxelShape[]{
                  box(0.0, 1.0, 1.0, 1.0, 15.0, 16.0),
                  box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0),
                  box(15.0, 1.0, 15.0, 16.0, 15.0, 16.0),
                  box(0.0, 15.0, 0.0, 16.0, 16.0, 16.0)
               }
            ),
            Shapes.or(
               box(15.0, 1.0, 0.0, 16.0, 15.0, 16.0),
               new VoxelShape[]{
                  box(0.0, 1.0, 0.0, 15.0, 15.0, 1.0),
                  box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0),
                  box(0.0, 1.0, 15.0, 1.0, 15.0, 16.0),
                  box(0.0, 15.0, 0.0, 16.0, 16.0, 16.0)
               }
            ),
            Shapes.or(
               box(0.0, 1.0, 15.0, 16.0, 15.0, 16.0),
               new VoxelShape[]{
                  box(15.0, 1.0, 0.0, 16.0, 15.0, 15.0),
                  box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0),
                  box(0.0, 1.0, 0.0, 1.0, 15.0, 1.0),
                  box(0.0, 15.0, 0.0, 16.0, 16.0, 16.0)
               }
            ),
            Shapes.or(
               box(0.0, 1.0, 0.0, 1.0, 15.0, 16.0),
               new VoxelShape[]{
                  box(1.0, 1.0, 15.0, 16.0, 15.0, 16.0),
                  box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0),
                  box(15.0, 1.0, 0.0, 16.0, 15.0, 1.0),
                  box(0.0, 15.0, 0.0, 16.0, 16.0, 16.0)
               }
            )
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> TVENTILATIONDUCT = REGISTRY.register(
      "tventilationduct",
      () -> new DirectionalWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape6(
            Shapes.or(
               box(0.0, 1.0, 0.0, 16.0, 15.0, 1.0),
               new VoxelShape[]{
                  box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0),
                  box(15.0, 1.0, 15.0, 16.0, 15.0, 16.0),
                  box(0.0, 1.0, 15.0, 1.0, 15.0, 16.0),
                  box(0.0, 15.0, 0.0, 16.0, 16.0, 16.0)
               }
            ),
            Shapes.or(
               box(15.0, 1.0, 0.0, 16.0, 15.0, 16.0),
               new VoxelShape[]{
                  box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0),
                  box(0.0, 1.0, 15.0, 1.0, 15.0, 16.0),
                  box(0.0, 1.0, 0.0, 1.0, 15.0, 1.0),
                  box(0.0, 15.0, 0.0, 16.0, 16.0, 16.0)
               }
            ),
            Shapes.or(
               box(0.0, 1.0, 15.0, 16.0, 15.0, 16.0),
               new VoxelShape[]{
                  box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0),
                  box(0.0, 1.0, 0.0, 1.0, 15.0, 1.0),
                  box(15.0, 1.0, 0.0, 16.0, 15.0, 1.0),
                  box(0.0, 15.0, 0.0, 16.0, 16.0, 16.0)
               }
            ),
            Shapes.or(
               box(0.0, 1.0, 0.0, 1.0, 15.0, 16.0),
               new VoxelShape[]{
                  box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0),
                  box(15.0, 1.0, 0.0, 16.0, 15.0, 1.0),
                  box(15.0, 1.0, 15.0, 16.0, 15.0, 16.0),
                  box(0.0, 15.0, 0.0, 16.0, 16.0, 16.0)
               }
            ),
            Shapes.or(
               box(0.0, 15.0, 1.0, 16.0, 16.0, 15.0),
               new VoxelShape[]{
                  box(0.0, 0.0, 0.0, 16.0, 16.0, 1.0),
                  box(15.0, 0.0, 1.0, 16.0, 1.0, 15.0),
                  box(0.0, 0.0, 1.0, 1.0, 1.0, 15.0),
                  box(0.0, 0.0, 15.0, 16.0, 16.0, 16.0)
               }
            ),
            Shapes.or(
               box(0.0, 0.0, 1.0, 16.0, 1.0, 15.0),
               new VoxelShape[]{
                  box(0.0, 0.0, 15.0, 16.0, 16.0, 16.0),
                  box(15.0, 15.0, 1.0, 16.0, 16.0, 15.0),
                  box(0.0, 15.0, 1.0, 1.0, 16.0, 15.0),
                  box(0.0, 0.0, 0.0, 16.0, 16.0, 1.0)
               }
            )
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> TENVENTILATIONDUCTS = REGISTRY.register(
      "tenventilationducts",
      () -> new DirectionalWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape6(
            Shapes.or(
               box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0),
               new VoxelShape[]{
                  box(15.0, 1.0, 15.0, 16.0, 15.0, 16.0),
                  box(0.0, 1.0, 15.0, 1.0, 15.0, 16.0),
                  box(15.0, 1.0, 0.0, 16.0, 15.0, 1.0),
                  box(0.0, 1.0, 0.0, 1.0, 15.0, 1.0),
                  box(0.0, 15.0, 0.0, 16.0, 16.0, 16.0)
               }
            ),
            Shapes.or(
               box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0),
               new VoxelShape[]{
                  box(0.0, 1.0, 15.0, 1.0, 15.0, 16.0),
                  box(0.0, 1.0, 0.0, 1.0, 15.0, 1.0),
                  box(15.0, 1.0, 15.0, 16.0, 15.0, 16.0),
                  box(15.0, 1.0, 0.0, 16.0, 15.0, 1.0),
                  box(0.0, 15.0, 0.0, 16.0, 16.0, 16.0)
               }
            ),
            Shapes.or(
               box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0),
               new VoxelShape[]{
                  box(0.0, 1.0, 0.0, 1.0, 15.0, 1.0),
                  box(15.0, 1.0, 0.0, 16.0, 15.0, 1.0),
                  box(0.0, 1.0, 15.0, 1.0, 15.0, 16.0),
                  box(15.0, 1.0, 15.0, 16.0, 15.0, 16.0),
                  box(0.0, 15.0, 0.0, 16.0, 16.0, 16.0)
               }
            ),
            Shapes.or(
               box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0),
               new VoxelShape[]{
                  box(15.0, 1.0, 0.0, 16.0, 15.0, 1.0),
                  box(15.0, 1.0, 15.0, 16.0, 15.0, 16.0),
                  box(0.0, 1.0, 0.0, 1.0, 15.0, 1.0),
                  box(0.0, 1.0, 15.0, 1.0, 15.0, 16.0),
                  box(0.0, 15.0, 0.0, 16.0, 16.0, 16.0)
               }
            ),
            Shapes.or(
               box(0.0, 0.0, 0.0, 16.0, 16.0, 1.0),
               new VoxelShape[]{
                  box(15.0, 0.0, 1.0, 16.0, 1.0, 15.0),
                  box(0.0, 0.0, 1.0, 1.0, 1.0, 15.0),
                  box(15.0, 15.0, 1.0, 16.0, 16.0, 15.0),
                  box(0.0, 15.0, 1.0, 1.0, 16.0, 15.0),
                  box(0.0, 0.0, 15.0, 16.0, 16.0, 16.0)
               }
            ),
            Shapes.or(
               box(0.0, 0.0, 15.0, 16.0, 16.0, 16.0),
               new VoxelShape[]{
                  box(15.0, 15.0, 1.0, 16.0, 16.0, 15.0),
                  box(0.0, 15.0, 1.0, 1.0, 16.0, 15.0),
                  box(15.0, 0.0, 1.0, 16.0, 1.0, 15.0),
                  box(0.0, 0.0, 1.0, 1.0, 1.0, 15.0),
                  box(0.0, 0.0, 0.0, 16.0, 16.0, 1.0)
               }
            )
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> TENVENTILATIONDUCTS_2 = REGISTRY.register(
      "tenventilationducts_2",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            Shapes.or(
               box(15.0, 15.0, 1.0, 16.0, 16.0, 15.0),
               new VoxelShape[]{
                  box(15.0, 0.0, 1.0, 16.0, 1.0, 15.0),
                  box(15.0, 0.0, 15.0, 16.0, 16.0, 16.0),
                  box(15.0, 0.0, 0.0, 16.0, 16.0, 1.0),
                  box(0.0, 0.0, 1.0, 1.0, 1.0, 15.0),
                  box(0.0, 0.0, 0.0, 1.0, 16.0, 1.0),
                  box(0.0, 15.0, 1.0, 1.0, 16.0, 15.0),
                  box(1.0, 15.0, 15.0, 15.0, 16.0, 16.0),
                  box(1.0, 0.0, 15.0, 15.0, 1.0, 16.0),
                  box(1.0, 0.0, 0.0, 15.0, 1.0, 1.0),
                  box(1.0, 15.0, 0.0, 15.0, 16.0, 1.0),
                  box(0.0, 0.0, 15.0, 1.0, 16.0, 16.0)
               }
            ),
            Shapes.or(
               box(1.0, 15.0, 15.0, 15.0, 16.0, 16.0),
               new VoxelShape[]{
                  box(1.0, 0.0, 15.0, 15.0, 1.0, 16.0),
                  box(0.0, 0.0, 15.0, 1.0, 16.0, 16.0),
                  box(15.0, 0.0, 15.0, 16.0, 16.0, 16.0),
                  box(1.0, 0.0, 0.0, 15.0, 1.0, 1.0),
                  box(15.0, 0.0, 0.0, 16.0, 16.0, 1.0),
                  box(1.0, 15.0, 0.0, 15.0, 16.0, 1.0),
                  box(0.0, 15.0, 1.0, 1.0, 16.0, 15.0),
                  box(0.0, 0.0, 1.0, 1.0, 1.0, 15.0),
                  box(15.0, 0.0, 1.0, 16.0, 1.0, 15.0),
                  box(15.0, 15.0, 1.0, 16.0, 16.0, 15.0),
                  box(0.0, 0.0, 0.0, 1.0, 16.0, 1.0)
               }
            ),
            Shapes.or(
               box(0.0, 15.0, 1.0, 1.0, 16.0, 15.0),
               new VoxelShape[]{
                  box(0.0, 0.0, 1.0, 1.0, 1.0, 15.0),
                  box(0.0, 0.0, 0.0, 1.0, 16.0, 1.0),
                  box(0.0, 0.0, 15.0, 1.0, 16.0, 16.0),
                  box(15.0, 0.0, 1.0, 16.0, 1.0, 15.0),
                  box(15.0, 0.0, 15.0, 16.0, 16.0, 16.0),
                  box(15.0, 15.0, 1.0, 16.0, 16.0, 15.0),
                  box(1.0, 15.0, 0.0, 15.0, 16.0, 1.0),
                  box(1.0, 0.0, 0.0, 15.0, 1.0, 1.0),
                  box(1.0, 0.0, 15.0, 15.0, 1.0, 16.0),
                  box(1.0, 15.0, 15.0, 15.0, 16.0, 16.0),
                  box(15.0, 0.0, 0.0, 16.0, 16.0, 1.0)
               }
            ),
            Shapes.or(
               box(1.0, 15.0, 0.0, 15.0, 16.0, 1.0),
               new VoxelShape[]{
                  box(1.0, 0.0, 0.0, 15.0, 1.0, 1.0),
                  box(15.0, 0.0, 0.0, 16.0, 16.0, 1.0),
                  box(0.0, 0.0, 0.0, 1.0, 16.0, 1.0),
                  box(1.0, 0.0, 15.0, 15.0, 1.0, 16.0),
                  box(0.0, 0.0, 15.0, 1.0, 16.0, 16.0),
                  box(1.0, 15.0, 15.0, 15.0, 16.0, 16.0),
                  box(15.0, 15.0, 1.0, 16.0, 16.0, 15.0),
                  box(15.0, 0.0, 1.0, 16.0, 1.0, 15.0),
                  box(0.0, 0.0, 1.0, 1.0, 1.0, 15.0),
                  box(0.0, 15.0, 1.0, 1.0, 16.0, 15.0),
                  box(15.0, 0.0, 15.0, 16.0, 16.0, 16.0)
               }
            )
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> VENTILATIONOPENING = REGISTRY.register(
      "ventilationopening",
      () -> new DecoTrapDoorBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false).dynamicShape(),
         BlockSetType.IRON,
         0
      )
   );
   public static final RegistryEntry<Block> POTTEDPLANT = REGISTRY.register(
      "pottedplant",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.BONE_BLOCK).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(2.0, 0.0, 2.0, 14.0, 13.0, 14.0),
            box(2.0, 0.0, 2.0, 14.0, 13.0, 14.0),
            box(2.0, 0.0, 2.0, 14.0, 13.0, 14.0),
            box(2.0, 0.0, 2.0, 14.0, 13.0, 14.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> POTTEDPLANT_2 = REGISTRY.register(
      "pottedplant_2",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.BONE_BLOCK).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(5.0, 0.0, 5.0, 11.0, 7.0, 11.0), box(5.0, 0.0, 5.0, 11.0, 7.0, 11.0), box(5.0, 0.0, 5.0, 11.0, 7.0, 11.0), box(5.0, 0.0, 5.0, 11.0, 7.0, 11.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> EXIT = REGISTRY.register(
      "exit",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.HAT)
            .sound(SoundType.GLASS)
            .strength(1.0F, 10.0F)
            .lightLevel(s -> 5)
            .noCollission()
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(2.0, 2.0, 15.0, 14.0, 8.0, 16.0), box(0.0, 2.0, 2.0, 1.0, 8.0, 14.0), box(2.0, 2.0, 0.0, 14.0, 8.0, 1.0), box(15.0, 2.0, 2.0, 16.0, 8.0, 14.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> EXIT_2 = REGISTRY.register(
      "exit_2",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.HAT)
            .sound(SoundType.GLASS)
            .strength(1.0F, 10.0F)
            .lightLevel(s -> 5)
            .noCollission()
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(2.0, 2.0, 15.0, 14.0, 8.0, 16.0), box(0.0, 2.0, 2.0, 1.0, 8.0, 14.0), box(2.0, 2.0, 0.0, 14.0, 8.0, 1.0), box(15.0, 2.0, 2.0, 16.0, 8.0, 14.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> EXIT_3 = REGISTRY.register(
      "exit_3",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.HAT)
            .sound(SoundType.GLASS)
            .strength(1.0F, 10.0F)
            .lightLevel(s -> 5)
            .noCollission()
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(2.0, 2.0, 15.0, 14.0, 8.0, 16.0), box(0.0, 2.0, 2.0, 1.0, 8.0, 14.0), box(2.0, 2.0, 0.0, 14.0, 8.0, 1.0), box(15.0, 2.0, 2.0, 16.0, 8.0, 14.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> WATCH = REGISTRY.register(
      "watch",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .sound(SoundType.METAL)
            .strength(1.0F, 10.0F)
            .lightLevel(s -> 5)
            .noCollission()
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(3.0, 3.0, 15.0, 13.0, 13.0, 16.0),
            box(0.0, 3.0, 3.0, 1.0, 13.0, 13.0),
            box(3.0, 3.0, 0.0, 13.0, 13.0, 1.0),
            box(15.0, 3.0, 3.0, 16.0, 13.0, 13.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> CART = REGISTRY.register(
      "cart",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.HAND_CART,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> CART_2 = REGISTRY.register(
      "cart_2",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.HAND_CART,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> TABLETOP = REGISTRY.register(
      "tabletop",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            Shapes.or(box(6.0, 0.0, 6.0, 10.0, 14.0, 10.0), box(0.0, 14.0, 0.0, 16.0, 16.0, 16.0)),
            Shapes.or(box(6.0, 0.0, 6.0, 10.0, 14.0, 10.0), box(0.0, 14.0, 0.0, 16.0, 16.0, 16.0)),
            Shapes.or(box(6.0, 0.0, 6.0, 10.0, 14.0, 10.0), box(0.0, 14.0, 0.0, 16.0, 16.0, 16.0)),
            Shapes.or(box(6.0, 0.0, 6.0, 10.0, 14.0, 10.0), box(0.0, 14.0, 0.0, 16.0, 16.0, 16.0))
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> TABLETOP_2 = REGISTRY.register(
      "tabletop_2",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 14.0, 0.0, 16.0, 16.0, 16.0),
            box(0.0, 14.0, 0.0, 16.0, 16.0, 16.0),
            box(0.0, 14.0, 0.0, 16.0, 16.0, 16.0),
            box(0.0, 14.0, 0.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> HANGINGCLOTHES = REGISTRY.register(
      "hangingclothes",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.POWDER_SNOW).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 15.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 1.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 1.0),
            box(15.0, 0.0, 0.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> SIGN = REGISTRY.register(
      "sign",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(2.0, 0.0, 0.0, 14.0, 15.53125, 16.0),
            box(0.0, 0.0, 2.0, 16.0, 15.53125, 14.0),
            box(2.0, 0.0, 0.0, 14.0, 15.53125, 16.0),
            box(0.0, 0.0, 2.0, 16.0, 15.53125, 14.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> WOODENCABINET = REGISTRY.register(
      "woodencabinet",
      () -> new PartsFacingBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         null,
         true,
         0
      )
   );
   public static final RegistryEntry<Block> WOODENCABINET_2 = REGISTRY.register(
      "woodencabinet_2",
      () -> new FacingDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         null,
         true,
         0
      )
   );
   public static final RegistryEntry<Block> WOODENDRAWER = REGISTRY.register(
      "woodendrawer",
      () -> new PartsFacingBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         null,
         true,
         0
      )
   );
   public static final RegistryEntry<Block> WOODENDRAWER_2 = REGISTRY.register(
      "woodendrawer_2",
      () -> new FacingDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         null,
         true,
         0
      )
   );
   public static final RegistryEntry<Block> TOILET_SIGNS = REGISTRY.register(
      "toilet_signs",
      () -> new FacingDecoBlock(
         Properties.of().sound(SoundType.LANTERN).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(7.0, 4.0, 4.0, 9.0, 12.0, 16.0), box(0.0, 4.0, 7.0, 12.0, 12.0, 9.0), box(7.0, 4.0, 0.0, 9.0, 12.0, 12.0), box(4.0, 4.0, 7.0, 16.0, 12.0, 9.0)
         ),
         true,
         0
      )
   );
   public static final RegistryEntry<Block> TOILET_SIGNS_2 = REGISTRY.register(
      "toilet_signs_2",
      () -> new FacingDecoBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.HAT)
            .sound(SoundType.GLASS)
            .strength(1.0F, 10.0F)
            .noCollission()
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(2.0, 4.0, 14.0, 14.0, 12.0, 16.0),
            box(0.0, 4.0, 2.0, 2.0, 12.0, 14.0),
            box(2.0, 4.0, 0.0, 14.0, 12.0, 2.0),
            box(14.0, 4.0, 2.0, 16.0, 12.0, 14.0)
         ),
         true,
         0
      )
   );
   public static final RegistryEntry<Block> MALE_TOILETSIGNS = REGISTRY.register(
      "male_toiletsigns",
      () -> new FacingDecoBlock(
         Properties.of().sound(SoundType.LANTERN).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(7.0, 4.0, 4.0, 9.0, 12.0, 16.0), box(0.0, 4.0, 7.0, 12.0, 12.0, 9.0), box(7.0, 4.0, 0.0, 9.0, 12.0, 12.0), box(4.0, 4.0, 7.0, 16.0, 12.0, 9.0)
         ),
         true,
         0
      )
   );
   public static final RegistryEntry<Block> MALE_TOILETSIGNS_2 = REGISTRY.register(
      "male_toiletsigns_2",
      () -> new FacingDecoBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.HAT)
            .sound(SoundType.GLASS)
            .strength(1.0F, 10.0F)
            .noCollission()
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(2.0, 4.0, 14.0, 14.0, 12.0, 16.0),
            box(0.0, 4.0, 2.0, 2.0, 12.0, 14.0),
            box(2.0, 4.0, 0.0, 14.0, 12.0, 2.0),
            box(14.0, 4.0, 2.0, 16.0, 12.0, 14.0)
         ),
         true,
         0
      )
   );
   public static final RegistryEntry<Block> FEMALE_TOILETSIGNS = REGISTRY.register(
      "female_toiletsigns",
      () -> new FacingDecoBlock(
         Properties.of().sound(SoundType.LANTERN).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(7.0, 4.0, 4.0, 9.0, 12.0, 16.0), box(0.0, 4.0, 7.0, 12.0, 12.0, 9.0), box(7.0, 4.0, 0.0, 9.0, 12.0, 12.0), box(4.0, 4.0, 7.0, 16.0, 12.0, 9.0)
         ),
         true,
         0
      )
   );
   public static final RegistryEntry<Block> FEMALE_TOILETSIGNS_2 = REGISTRY.register(
      "female_toiletsigns_2",
      () -> new FacingDecoBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.HAT)
            .sound(SoundType.GLASS)
            .strength(1.0F, 10.0F)
            .noCollission()
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(2.0, 4.0, 14.0, 14.0, 12.0, 16.0),
            box(0.0, 4.0, 2.0, 2.0, 12.0, 14.0),
            box(2.0, 4.0, 0.0, 14.0, 12.0, 2.0),
            box(14.0, 4.0, 2.0, 16.0, 12.0, 14.0)
         ),
         true,
         0
      )
   );
   public static final RegistryEntry<Block> CAUTION_WET_FLOOR = REGISTRY.register(
      "caution_wet_floor",
      () -> new FacingDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.BAMBOO_WOOD)
            .strength(1.0F, 10.0F)
            .noCollission()
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(4.0, 0.0, 2.125, 12.0, 13.75, 13.875),
            box(2.125, 0.0, 4.0, 13.875, 13.75, 12.0),
            box(4.0, 0.0, 2.125, 12.0, 13.75, 13.875),
            box(2.125, 0.0, 4.0, 13.875, 13.75, 12.0)
         ),
         true,
         0
      )
   );
   public static final RegistryEntry<Block> CORNERLAMPPOST = REGISTRY.register(
      "cornerlamppost",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            Shapes.or(box(6.0, 6.0, 0.0, 10.0, 10.0, 6.0), box(6.0, 0.0, 6.0, 10.0, 16.0, 10.0)),
            Shapes.or(box(10.0, 6.0, 6.0, 16.0, 10.0, 10.0), box(6.0, 0.0, 6.0, 10.0, 16.0, 10.0)),
            Shapes.or(box(6.0, 6.0, 10.0, 10.0, 10.0, 16.0), box(6.0, 0.0, 6.0, 10.0, 16.0, 10.0)),
            Shapes.or(box(0.0, 6.0, 6.0, 6.0, 10.0, 10.0), box(6.0, 0.0, 6.0, 10.0, 16.0, 10.0))
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> TRAFFICLIGHT = REGISTRY.register(
      "trafficlight",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.LANTERN).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(5.0, 0.0, 14.0, 11.0, 16.0, 16.0),
            box(0.0, 0.0, 5.0, 2.0, 16.0, 11.0),
            box(5.0, 0.0, 0.0, 11.0, 16.0, 2.0),
            box(14.0, 0.0, 5.0, 16.0, 16.0, 11.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> TRAFFICLIGHT_2 = REGISTRY.register(
      "trafficlight_2",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.LANTERN).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(5.0, 0.0, 14.0, 11.0, 16.0, 16.0),
            box(0.0, 0.0, 5.0, 2.0, 16.0, 11.0),
            box(5.0, 0.0, 0.0, 11.0, 16.0, 2.0),
            box(14.0, 0.0, 5.0, 16.0, 16.0, 11.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> WHITECURTAINS = REGISTRY.register(
      "whitecurtains",
      () -> new FacingWaterDecoBlock(
         Properties.of().ignitedByLava().sound(SoundType.WOOL).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 15.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 1.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 1.0),
            box(15.0, 0.0, 0.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> REDCURTAINS = REGISTRY.register(
      "redcurtains",
      () -> new FacingWaterDecoBlock(
         Properties.of().ignitedByLava().sound(SoundType.WOOL).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 15.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 1.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 1.0),
            box(15.0, 0.0, 0.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> YELLOWCURTAINS = REGISTRY.register(
      "yellowcurtains",
      () -> new FacingWaterDecoBlock(
         Properties.of().ignitedByLava().sound(SoundType.WOOL).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 15.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 1.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 1.0),
            box(15.0, 0.0, 0.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BLUECURTAINS = REGISTRY.register(
      "bluecurtains",
      () -> new FacingWaterDecoBlock(
         Properties.of().ignitedByLava().sound(SoundType.WOOL).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 15.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 1.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 1.0),
            box(15.0, 0.0, 0.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> GREENCURTAINS = REGISTRY.register(
      "greencurtains",
      () -> new FacingWaterDecoBlock(
         Properties.of().ignitedByLava().sound(SoundType.WOOL).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 15.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 1.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 1.0),
            box(15.0, 0.0, 0.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> GREYCURTAINS = REGISTRY.register(
      "greycurtains",
      () -> new FacingWaterDecoBlock(
         Properties.of().ignitedByLava().sound(SoundType.WOOL).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 15.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 1.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 1.0),
            box(15.0, 0.0, 0.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BLACKCURTAINS = REGISTRY.register(
      "blackcurtains",
      () -> new FacingWaterDecoBlock(
         Properties.of().ignitedByLava().sound(SoundType.WOOL).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 15.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 1.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 1.0),
            box(15.0, 0.0, 0.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DUMMYMODEL = REGISTRY.register(
      "dummymodel",
      () -> new FacingDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.CHISELED_BOOKSHELF)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(3.0, 0.0, 3.0, 13.0, 32.0, 13.0),
            box(3.0, 0.0, 3.0, 13.0, 32.0, 13.0),
            box(3.0, 0.0, 3.0, 13.0, 32.0, 13.0),
            box(3.0, 0.0, 3.0, 13.0, 32.0, 13.0)
         ),
         true,
         0
      )
   );
   public static final RegistryEntry<Block> ARCADEGAME = REGISTRY.register(
      "arcadegame",
      () -> new FacingDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 32.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 32.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 32.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 32.0, 16.0)
         ),
         true,
         0
      )
   );
   public static final RegistryEntry<Block> ARCADEGAME_2 = REGISTRY.register(
      "arcadegame_2",
      () -> new FacingDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 32.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 32.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 32.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 32.0, 16.0)
         ),
         true,
         0
      )
   );
   public static final RegistryEntry<Block> ARCADEGAME_3 = REGISTRY.register(
      "arcadegame_3",
      () -> new FacingDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 32.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 32.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 32.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 32.0, 16.0)
         ),
         true,
         0
      )
   );
   public static final RegistryEntry<Block> ARCADEGAME_4 = REGISTRY.register(
      "arcadegame_4",
      () -> new FacingDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 32.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 32.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 32.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 32.0, 16.0)
         ),
         true,
         0
      )
   );
   public static final RegistryEntry<Block> ARCADEGAME_5 = REGISTRY.register(
      "arcadegame_5",
      () -> new FacingDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 32.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 32.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 32.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 32.0, 16.0)
         ),
         true,
         0
      )
   );
   public static final RegistryEntry<Block> CABINET = REGISTRY.register(
      "cabinet",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 32.0, 32.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 32.0, 32.0),
            box(-16.0, 0.0, 0.0, 16.0, 32.0, 16.0),
            box(0.0, 0.0, -16.0, 16.0, 32.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> CABINET_2 = REGISTRY.register(
      "cabinet_2",
      () -> new PartsVehicleBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 32.0, 32.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 32.0, 32.0),
            box(-16.0, 0.0, 0.0, 16.0, 32.0, 16.0),
            box(0.0, 0.0, -16.0, 16.0, 32.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> CABINET_3 = REGISTRY.register(
      "cabinet_3",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 32.0, 32.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 32.0, 32.0),
            box(-16.0, 0.0, 0.0, 16.0, 32.0, 16.0),
            box(0.0, 0.0, -16.0, 16.0, 32.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BARRIERGATE = REGISTRY.register(
      "barriergate",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(4.0, 0.0, 9.0, 12.0, 16.0, 15.0),
            box(1.0, 0.0, 4.0, 7.0, 16.0, 12.0),
            box(4.0, 0.0, 1.0, 12.0, 16.0, 7.0),
            box(9.0, 0.0, 4.0, 15.0, 16.0, 12.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BARRIERGATEPOLE = REGISTRY.register(
      "barriergatepole",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.BAMBOO_WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 12.0, 7.5, 16.0, 15.0, 8.5),
            box(7.5, 12.0, 0.0, 8.5, 15.0, 16.0),
            box(0.0, 12.0, 7.5, 16.0, 15.0, 8.5),
            box(7.5, 12.0, 0.0, 8.5, 15.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> WARNINGPOST = REGISTRY.register(
      "warningpost",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.LANTERN).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(6.0, 0.0, 6.0, 10.0, 16.0, 10.0),
            box(6.0, 0.0, 6.0, 10.0, 16.0, 10.0),
            box(6.0, 0.0, 6.0, 10.0, 16.0, 10.0),
            box(6.0, 0.0, 6.0, 10.0, 16.0, 10.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> ISOLATIONCOLUMN = REGISTRY.register(
      "isolationcolumn",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.BAMBOO_WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(6.0, 0.0, 6.0, 10.0, 16.0, 10.0),
            box(6.0, 0.0, 6.0, 10.0, 16.0, 10.0),
            box(6.0, 0.0, 6.0, 10.0, 16.0, 10.0),
            box(6.0, 0.0, 6.0, 10.0, 16.0, 10.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> LOCKERS = REGISTRY.register(
      "lockers",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 8.0, 16.0, 32.0, 16.0),
            box(0.0, 0.0, 0.0, 8.0, 32.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 32.0, 8.0),
            box(8.0, 0.0, 0.0, 16.0, 32.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> LOCKERS_2 = REGISTRY.register(
      "lockers_2",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 8.0, 16.0, 32.0, 16.0),
            box(0.0, 0.0, 0.0, 8.0, 32.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 32.0, 8.0),
            box(8.0, 0.0, 0.0, 16.0, 32.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> OFFICEPARTITIONDESK = REGISTRY.register(
      "officepartitiondesk",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            Shapes.or(box(0.0, 0.0, 14.0, 16.0, 32.0, 16.0), box(0.0, 14.0, 0.0, 16.0, 16.0, 14.0)),
            Shapes.or(box(0.0, 0.0, 0.0, 2.0, 32.0, 16.0), box(2.0, 14.0, 0.0, 16.0, 16.0, 16.0)),
            Shapes.or(box(0.0, 0.0, 0.0, 16.0, 32.0, 2.0), box(0.0, 14.0, 2.0, 16.0, 16.0, 16.0)),
            Shapes.or(box(14.0, 0.0, 0.0, 16.0, 32.0, 16.0), box(0.0, 14.0, 0.0, 14.0, 16.0, 16.0))
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> OFFICEPARTITIONDESK_2 = REGISTRY.register(
      "officepartitiondesk_2",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            Shapes.or(box(0.0, 0.0, 14.0, 16.0, 32.0, 16.0), new VoxelShape[]{box(14.0, 0.0, 0.0, 16.0, 32.0, 16.0), box(0.0, 14.0, 0.0, 14.0, 16.0, 14.0)}),
            Shapes.or(box(0.0, 0.0, 0.0, 2.0, 32.0, 16.0), new VoxelShape[]{box(0.0, 0.0, 14.0, 16.0, 32.0, 16.0), box(2.0, 14.0, 0.0, 16.0, 16.0, 14.0)}),
            Shapes.or(box(0.0, 0.0, 0.0, 16.0, 32.0, 2.0), new VoxelShape[]{box(0.0, 0.0, 0.0, 2.0, 32.0, 16.0), box(2.0, 14.0, 2.0, 16.0, 16.0, 16.0)}),
            Shapes.or(box(14.0, 0.0, 0.0, 16.0, 32.0, 16.0), new VoxelShape[]{box(0.0, 0.0, 0.0, 16.0, 32.0, 2.0), box(0.0, 14.0, 2.0, 14.0, 16.0, 16.0)})
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> OFFICEPARTITIONDESK_3 = REGISTRY.register(
      "officepartitiondesk_3",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            Shapes.or(box(0.0, 0.0, 14.0, 16.0, 32.0, 16.0), new VoxelShape[]{box(0.0, 0.0, 0.0, 2.0, 32.0, 16.0), box(2.0, 14.0, 0.0, 16.0, 16.0, 14.0)}),
            Shapes.or(box(0.0, 0.0, 0.0, 2.0, 32.0, 16.0), new VoxelShape[]{box(0.0, 0.0, 0.0, 16.0, 32.0, 2.0), box(2.0, 14.0, 2.0, 16.0, 16.0, 16.0)}),
            Shapes.or(box(0.0, 0.0, 0.0, 16.0, 32.0, 2.0), new VoxelShape[]{box(14.0, 0.0, 0.0, 16.0, 32.0, 16.0), box(0.0, 14.0, 2.0, 14.0, 16.0, 16.0)}),
            Shapes.or(box(14.0, 0.0, 0.0, 16.0, 32.0, 16.0), new VoxelShape[]{box(0.0, 0.0, 14.0, 16.0, 32.0, 16.0), box(0.0, 14.0, 0.0, 14.0, 16.0, 14.0)})
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> OFFICEPARTITIONDESK_4 = REGISTRY.register(
      "officepartitiondesk_4",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            Shapes.or(box(0.0, 0.0, 14.0, 2.0, 32.0, 16.0), box(0.0, 14.0, 0.0, 16.0, 16.0, 16.0)),
            Shapes.or(box(0.0, 0.0, 0.0, 2.0, 32.0, 2.0), box(0.0, 14.0, 0.0, 16.0, 16.0, 16.0)),
            Shapes.or(box(14.0, 0.0, 0.0, 16.0, 32.0, 2.0), box(0.0, 14.0, 0.0, 16.0, 16.0, 16.0)),
            Shapes.or(box(14.0, 0.0, 14.0, 16.0, 32.0, 16.0), box(0.0, 14.0, 0.0, 16.0, 16.0, 16.0))
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> OFFICEPARTITIONDESK_5 = REGISTRY.register(
      "officepartitiondesk_5",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 14.0, 0.0, 16.0, 16.0, 16.0),
            box(0.0, 14.0, 0.0, 16.0, 16.0, 16.0),
            box(0.0, 14.0, 0.0, 16.0, 16.0, 16.0),
            box(0.0, 14.0, 0.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> FLOODLIGHT = REGISTRY.register(
      "floodlight",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.LANTERN).strength(1.0F, 10.0F).lightLevel(s -> 15).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(2.0, 0.0, 3.0, 14.0, 14.0, 13.0),
            box(3.0, 0.0, 2.0, 13.0, 14.0, 14.0),
            box(2.0, 0.0, 3.0, 14.0, 14.0, 13.0),
            box(3.0, 0.0, 2.0, 13.0, 14.0, 14.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> FLOODLIGHT_2 = REGISTRY.register(
      "floodlight_2",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.LANTERN).strength(1.0F, 10.0F).lightLevel(s -> 15).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(2.5, 7.0, 9.5, 13.5, 16.0, 16.0),
            box(0.0, 7.0, 2.5, 6.5, 16.0, 13.5),
            box(2.5, 7.0, 0.0, 13.5, 16.0, 6.5),
            box(9.5, 7.0, 2.5, 16.0, 16.0, 13.5)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> FLOODLIGHT_3 = REGISTRY.register(
      "floodlight_3",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).lightLevel(s -> 15).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 16.0, 32.0),
            box(-16.0, 0.0, 0.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, -16.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 32.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> FIRE_HYDRANT = REGISTRY.register(
      "fire_hydrant",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(4.0, 0.0, 4.0, 12.0, 16.0, 12.0),
            box(4.0, 0.0, 4.0, 12.0, 16.0, 12.0),
            box(4.0, 0.0, 4.0, 12.0, 16.0, 12.0),
            box(4.0, 0.0, 4.0, 12.0, 16.0, 12.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> FIRE_EXTINGUISHER = REGISTRY.register(
      "fire_extinguisher",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.LANTERN).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(5.5, 0.0, 10.5, 10.5, 16.0, 15.5),
            box(0.5, 0.0, 5.5, 5.5, 16.0, 10.5),
            box(5.5, 0.0, 0.5, 10.5, 16.0, 5.5),
            box(10.5, 0.0, 5.5, 15.5, 16.0, 10.5)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> FIREHYDRANT_2 = REGISTRY.register(
      "firehydrant_2",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(2.0, 0.0, 10.0, 14.0, 16.0, 16.0),
            box(0.0, 0.0, 2.0, 6.0, 16.0, 14.0),
            box(2.0, 0.0, 0.0, 14.0, 16.0, 6.0),
            box(10.0, 0.0, 2.0, 16.0, 16.0, 14.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> MEDICAL_BED = REGISTRY.register(
      "medical_bed",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 9.0, 32.0),
            box(-16.0, 0.0, 0.0, 16.0, 9.0, 16.0),
            box(0.0, 0.0, -16.0, 16.0, 9.0, 16.0),
            box(0.0, 0.0, 0.0, 32.0, 9.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> MOTORCYCLE = REGISTRY.register(
      "motorcycle",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.MOTORCYCLE,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> MOTORCYCLE_2 = REGISTRY.register(
      "motorcycle_2",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.MOTORCYCLE,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> MOTORCYCLE_3 = REGISTRY.register(
      "motorcycle_3",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.MOTORCYCLE,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> MOTORCYCLE_4 = REGISTRY.register(
      "motorcycle_4",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.MOTORCYCLE,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> MOTORCYCLE_5 = REGISTRY.register(
      "motorcycle_5",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.MOTORCYCLE,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> MOTORCYCLE_6 = REGISTRY.register(
      "motorcycle_6",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.MOTORCYCLE,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> MOTORCYCLE_7 = REGISTRY.register(
      "motorcycle_7",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.MOTORCYCLE,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> ALIGHTSWITCH = REGISTRY.register(
      "alightswitch",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.LANTERN).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(6.0, 5.0, 15.0, 10.0, 11.0, 16.0),
            box(0.0, 5.0, 6.0, 1.0, 11.0, 10.0),
            box(6.0, 5.0, 0.0, 10.0, 11.0, 1.0),
            box(15.0, 5.0, 6.0, 16.0, 11.0, 10.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> SOCKET = REGISTRY.register(
      "socket",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.LANTERN).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(5.0, 5.0, 15.0, 11.0, 11.0, 16.0),
            box(0.0, 5.0, 5.0, 1.0, 11.0, 11.0),
            box(5.0, 5.0, 0.0, 11.0, 11.0, 1.0),
            box(15.0, 5.0, 5.0, 16.0, 11.0, 11.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> WOODENPALLETS = REGISTRY.register(
      "woodenpallets",
      () -> new VehicleDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.WOODEN_PALLETS,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> ISOLATIONBARRIER_1 = REGISTRY.register(
      "isolationbarrier_1",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 7.5, 16.0, 16.0, 8.5), box(7.5, 0.0, 0.0, 8.5, 16.0, 16.0), box(0.0, 0.0, 7.5, 16.0, 16.0, 8.5), box(7.5, 0.0, 0.0, 8.5, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> ISOLATIONBARRIER_2 = REGISTRY.register(
      "isolationbarrier_2",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 7.5, 16.0, 16.0, 8.5), box(7.5, 0.0, 0.0, 8.5, 16.0, 16.0), box(0.0, 0.0, 7.5, 16.0, 16.0, 8.5), box(7.5, 0.0, 0.0, 8.5, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> ISOLATIONBARRIER_3 = REGISTRY.register(
      "isolationbarrier_3",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 7.5, 16.0, 16.0, 8.5), box(7.5, 0.0, 0.0, 8.5, 16.0, 16.0), box(0.0, 0.0, 7.5, 16.0, 16.0, 8.5), box(7.5, 0.0, 0.0, 8.5, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> GENERATOR = REGISTRY.register(
      "generator",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(2.0, 0.0, 0.0, 14.0, 11.0, 16.0),
            box(0.0, 0.0, 2.0, 16.0, 11.0, 14.0),
            box(2.0, 0.0, 0.0, 14.0, 11.0, 16.0),
            box(0.0, 0.0, 2.0, 16.0, 11.0, 14.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> FIXEDGENERATOR = REGISTRY.register(
      "fixedgenerator",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(-16.0, 0.0, 0.0, 32.0, 32.0, 32.0),
            box(-16.0, 0.0, -16.0, 16.0, 32.0, 32.0),
            box(-16.0, 0.0, -16.0, 32.0, 32.0, 16.0),
            box(0.0, 0.0, -16.0, 32.0, 32.0, 32.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> TRAILERGENERATOR = REGISTRY.register(
      "trailergenerator",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 16.0, 32.0),
            box(-16.0, 0.0, 0.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, -16.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 32.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> FOODSTAND_1 = REGISTRY.register(
      "foodstand_1",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(1.0, 0.0, 0.0, 15.0, 16.0, 24.0),
            box(-8.0, 0.0, 1.0, 16.0, 16.0, 15.0),
            box(1.0, 0.0, -8.0, 15.0, 16.0, 16.0),
            box(0.0, 0.0, 1.0, 24.0, 16.0, 15.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> FOODSTAND_2 = REGISTRY.register(
      "foodstand_2",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.BAMBOO_WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         null,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> FOODSTAND_3 = REGISTRY.register(
      "foodstand_3",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 32.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 32.0),
            box(-16.0, 0.0, 0.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, -16.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> POPCORNPOPPER = REGISTRY.register(
      "popcornpopper",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 32.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 32.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 32.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 32.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> PARASOL_1 = REGISTRY.register(
      "parasol_1",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.LANTERN).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0), box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0), box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0), box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> PARASOL_2 = REGISTRY.register(
      "parasol_2",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.LANTERN).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0), box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0), box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0), box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> PARASOL_3 = REGISTRY.register(
      "parasol_3",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.LANTERN).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0), box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0), box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0), box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> PARASOL_4 = REGISTRY.register(
      "parasol_4",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.LANTERN).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0), box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0), box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0), box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> PARASOL_5 = REGISTRY.register(
      "parasol_5",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.LANTERN).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0), box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0), box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0), box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> PARASOL_6 = REGISTRY.register(
      "parasol_6",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.LANTERN).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0), box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0), box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0), box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> PARASOL_7 = REGISTRY.register(
      "parasol_7",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.LANTERN).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0), box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0), box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0), box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> SHED_1 = REGISTRY.register(
      "shed_1",
      () -> new FacingWaterDecoBlock(
         Properties.of().ignitedByLava().sound(SoundType.WOOL).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> SHED_2 = REGISTRY.register(
      "shed_2",
      () -> new FacingWaterDecoBlock(
         Properties.of().ignitedByLava().sound(SoundType.WOOL).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> SHED_3 = REGISTRY.register(
      "shed_3",
      () -> new FacingWaterDecoBlock(
         Properties.of().ignitedByLava().sound(SoundType.WOOL).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> SHED_4 = REGISTRY.register(
      "shed_4",
      () -> new FacingWaterDecoBlock(
         Properties.of().ignitedByLava().sound(SoundType.WOOL).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> SHED_5 = REGISTRY.register(
      "shed_5",
      () -> new FacingWaterDecoBlock(
         Properties.of().ignitedByLava().sound(SoundType.WOOL).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> SHED_6 = REGISTRY.register(
      "shed_6",
      () -> new FacingWaterDecoBlock(
         Properties.of().ignitedByLava().sound(SoundType.WOOL).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> SHED_7 = REGISTRY.register(
      "shed_7",
      () -> new FacingWaterDecoBlock(
         Properties.of().ignitedByLava().sound(SoundType.WOOL).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> FOLDINGCHAIR = REGISTRY.register(
      "foldingchair",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.BAMBOO_WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 12.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 12.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 12.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 12.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> PICNIC_BENCH = REGISTRY.register(
      "picnic_bench",
      () -> new VehicleDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(-16.0, 0.0, -4.0, 32.0, 16.0, 20.0),
            box(-4.0, 0.0, -16.0, 20.0, 16.0, 32.0),
            box(-16.0, 0.0, -4.0, 32.0, 16.0, 20.0),
            box(-4.0, 0.0, -16.0, 20.0, 16.0, 32.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> ATM = REGISTRY.register(
      "atm",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 32.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 32.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 32.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 32.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> ATM_2 = REGISTRY.register(
      "atm_2",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(1.0, 0.0, 8.0, 15.0, 16.0, 16.0),
            box(0.0, 0.0, 1.0, 8.0, 16.0, 15.0),
            box(1.0, 0.0, 0.0, 15.0, 16.0, 8.0),
            box(8.0, 0.0, 1.0, 16.0, 16.0, 15.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> FAN = REGISTRY.register(
      "fan",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.LANTERN).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(4.0, 0.0, 4.0, 12.0, 16.0, 12.0),
            box(4.0, 0.0, 4.0, 12.0, 16.0, 12.0),
            box(4.0, 0.0, 4.0, 12.0, 16.0, 12.0),
            box(4.0, 0.0, 4.0, 12.0, 16.0, 12.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> FAN_2 = REGISTRY.register(
      "fan_2",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.LANTERN).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(4.0, 0.0, 4.0, 12.0, 32.0, 12.0),
            box(4.0, 0.0, 4.0, 12.0, 32.0, 12.0),
            box(4.0, 0.0, 4.0, 12.0, 32.0, 12.0),
            box(4.0, 0.0, 4.0, 12.0, 32.0, 12.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> CEILINGFAN = REGISTRY.register(
      "ceilingfan",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(5.0, 1.0, 5.0, 11.0, 16.0, 11.0),
            box(5.0, 1.0, 5.0, 11.0, 16.0, 11.0),
            box(5.0, 1.0, 5.0, 11.0, 16.0, 11.0),
            box(5.0, 1.0, 5.0, 11.0, 16.0, 11.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> EXHAUSTFAN = REGISTRY.register("exhaustfan", () -> new ExhaustfanBlock());
   public static final RegistryEntry<Block> CENTRALAIRCONDITIONING = REGISTRY.register(
      "centralairconditioning",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 4.0, 15.0, 16.0, 12.0, 16.0),
            box(0.0, 4.0, 0.0, 1.0, 12.0, 16.0),
            box(0.0, 4.0, 0.0, 16.0, 12.0, 1.0),
            box(15.0, 4.0, 0.0, 16.0, 12.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> CENTRALAIRCONDITIONING_2 = REGISTRY.register(
      "centralairconditioning_2",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 4.0, 15.0, 16.0, 12.0, 16.0),
            box(0.0, 4.0, 0.0, 1.0, 12.0, 16.0),
            box(0.0, 4.0, 0.0, 16.0, 12.0, 1.0),
            box(15.0, 4.0, 0.0, 16.0, 12.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> VENTILATIONOPENING_2 = REGISTRY.register(
      "ventilationopening_2",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 15.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 1.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 1.0),
            box(15.0, 0.0, 0.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> VENTILATIONOPENING_3 = REGISTRY.register(
      "ventilationopening_3",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 15.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 1.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 1.0),
            box(15.0, 0.0, 0.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> AIRCONDITION = REGISTRY.register(
      "aircondition",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 6.0, 32.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 10.0, 16.0, 32.0),
            box(-16.0, 0.0, 0.0, 16.0, 16.0, 10.0),
            box(6.0, 0.0, -16.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> AIRCONDITION_2 = REGISTRY.register(
      "aircondition_2",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, -16.0, 3.0, 16.0, 32.0, 16.0),
            box(0.0, -16.0, 0.0, 13.0, 32.0, 16.0),
            box(0.0, -16.0, 0.0, 16.0, 32.0, 13.0),
            box(3.0, -16.0, 0.0, 16.0, 32.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> AIRCONDITIONING = REGISTRY.register(
      "airconditioning",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(-2.0, 0.0, 6.0, 18.0, 16.0, 16.0),
            box(0.0, 0.0, -2.0, 10.0, 16.0, 18.0),
            box(-2.0, 0.0, 0.0, 18.0, 16.0, 10.0),
            box(6.0, 0.0, -2.0, 16.0, 16.0, 18.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> AIRCONDITIONING_2 = REGISTRY.register(
      "airconditioning_2",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(-2.0, 0.0, 5.0, 18.0, 16.0, 16.0),
            box(0.0, 0.0, -2.0, 11.0, 16.0, 18.0),
            box(-2.0, 0.0, 0.0, 18.0, 16.0, 11.0),
            box(5.0, 0.0, -2.0, 16.0, 16.0, 18.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> AIRDROP = REGISTRY.register(
      "airdrop",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.AIRDROP,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> CHEMICALPROTECTIVECLOTHING = REGISTRY.register(
      "chemicalprotectiveclothing",
      () -> new FacingWaterDecoBlock(
         Properties.of().ignitedByLava().sound(SoundType.WOOL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 5.0, 16.0, 32.0, 16.0),
            box(0.0, 0.0, 0.0, 11.0, 32.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 32.0, 11.0),
            box(5.0, 0.0, 0.0, 16.0, 32.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> CHEMICALPROTECTIVECLOTHING_2 = REGISTRY.register(
      "chemicalprotectiveclothing_2",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 5.0, 14.875, 16.0, 12.0, 16.0),
            box(0.0, 5.0, 0.0, 1.125, 12.0, 16.0),
            box(0.0, 5.0, 0.0, 16.0, 12.0, 1.125),
            box(14.875, 5.0, 0.0, 16.0, 12.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> SHUTTER_1 = REGISTRY.register(
      "shutter_1",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 7.0, 16.0, 16.0, 9.0), box(7.0, 0.0, 0.0, 9.0, 16.0, 16.0), box(0.0, 0.0, 7.0, 16.0, 16.0, 9.0), box(7.0, 0.0, 0.0, 9.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> SHUTTER_2 = REGISTRY.register(
      "shutter_2",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 7.0, 16.0, 16.0, 9.0), box(7.0, 0.0, 0.0, 9.0, 16.0, 16.0), box(0.0, 0.0, 7.0, 16.0, 16.0, 9.0), box(7.0, 0.0, 0.0, 9.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> SHUTTER_3 = REGISTRY.register(
      "shutter_3",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 7.0, 16.0, 16.0, 9.0), box(7.0, 0.0, 0.0, 9.0, 16.0, 16.0), box(0.0, 0.0, 7.0, 16.0, 16.0, 9.0), box(7.0, 0.0, 0.0, 9.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> SHUTTER_4 = REGISTRY.register(
      "shutter_4",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 7.0, 16.0, 16.0, 9.0), box(7.0, 0.0, 0.0, 9.0, 16.0, 16.0), box(0.0, 0.0, 7.0, 16.0, 16.0, 9.0), box(7.0, 0.0, 0.0, 9.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> SHUTTER_5 = REGISTRY.register(
      "shutter_5", () -> new FacingWaterDecoBlock(Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F), null, false, 0, false)
   );
   public static final RegistryEntry<Block> BLACKANDWHITECERAMICTILES = REGISTRY.register(
      "blackandwhiteceramictiles",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> BLACKANDWHITECERAMICTILESTAIRCASE = REGISTRY.register(
      "blackandwhiteceramictilestaircase",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> BLACKANDWHITECERAMICTILESTEPS = REGISTRY.register(
      "blackandwhiteceramictilesteps",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> FLOORTILES = REGISTRY.register(
      "floortiles",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> FLOORTILESTAIRCASE = REGISTRY.register(
      "floortilestaircase",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> FLOORTILESTEPS = REGISTRY.register(
      "floortilesteps",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> POOLCERAMICTILES = REGISTRY.register(
      "poolceramictiles",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.BONE_BLOCK).strength(1.0F, 10.0F).requiresCorrectToolForDrops(),
         null,
         false,
         15
      )
   );
   public static final RegistryEntry<Block> POOLTILESTAIRCASE = REGISTRY.register(
      "pooltilestaircase",
      () -> new DecoStairBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.BONE_BLOCK)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
      )
   );
   public static final RegistryEntry<Block> POOLTILESTEPS = REGISTRY.register(
      "pooltilesteps",
      () -> new SlabBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.BONE_BLOCK)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
      )
   );
   public static final RegistryEntry<Block> POOLTILEWALL = REGISTRY.register(
      "pooltilewall",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.BONE_BLOCK)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> WALLPAPER = REGISTRY.register(
      "wallpaper",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> WALLPAPERSTAIRCASE = REGISTRY.register(
      "wallpaperstaircase",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> WALLPAPER_STEPS = REGISTRY.register(
      "wallpaper_steps",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> WALLPAPER_WALL = REGISTRY.register(
      "wallpaper_wall",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> WALLPAPER_2 = REGISTRY.register(
      "wallpaper_2",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> BRICKWALL = REGISTRY.register(
      "brickwall",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> BRICKWALLSTAIRCASE = REGISTRY.register(
      "brickwallstaircase",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> BRICKWALLSTEPS = REGISTRY.register(
      "brickwallsteps",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> BRICKWALLWALL = REGISTRY.register(
      "brickwallwall",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> NOMAP = REGISTRY.register(
      "nomap",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> NOMAPSTAIRCASE = REGISTRY.register(
      "nomapstaircase",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> NOMAPSTEP = REGISTRY.register(
      "nomapstep",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> NOMAPWALL = REGISTRY.register(
      "nomapwall",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> NOMAPFENCE = REGISTRY.register(
      "nomapfence",
      () -> new FenceBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> NOMAP_TRAP_DOOR = REGISTRY.register(
      "nomap_trap_door",
      () -> new DecoTrapDoorBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape(),
         BlockSetType.STONE,
         -1
      )
   );
   public static final RegistryEntry<Block> NOMAP_PANE = REGISTRY.register(
      "nomap_pane",
      () -> new DecoPaneBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops()
      )
   );
   public static final RegistryEntry<Block> NOMAPDOOR = REGISTRY.register(
      "nomapdoor",
      () -> new DecoDoorBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape(),
         BlockSetType.STONE,
         -1
      )
   );
   public static final RegistryEntry<Block> NOMAPFENCEGATE = REGISTRY.register(
      "nomapfencegate",
      () -> new FenceGateBlock(
         WoodType.OAK,
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> NOMAP_PRESSUREPLATE = REGISTRY.register(
      "nomap_pressureplate",
      () -> new DecoPressurePlateBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> NOMAPBUTTON = REGISTRY.register(
      "nomapbutton",
      () -> new DecoButtonBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> NOMAP_CARPET = REGISTRY.register(
      "nomap_carpet",
      () -> new WaterDecoBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         single(box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0)),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> NOMAP_2 = REGISTRY.register(
      "nomap_2",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> NOMAP_STAIRCASE_2 = REGISTRY.register(
      "nomap_staircase_2",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> NOMAP_STEP_2 = REGISTRY.register(
      "nomap_step_2",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> NOMAPWALL_2 = REGISTRY.register(
      "nomapwall_2",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> NOMAPFENCE_2 = REGISTRY.register(
      "nomapfence_2",
      () -> new FenceBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> NOMAP_TRAP_DOOR_2 = REGISTRY.register(
      "nomap_trap_door_2",
      () -> new DecoTrapDoorBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape(),
         BlockSetType.STONE,
         -1
      )
   );
   public static final RegistryEntry<Block> NOMAP_PANE_2 = REGISTRY.register(
      "nomap_pane_2",
      () -> new DecoPaneBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops()
      )
   );
   public static final RegistryEntry<Block> NOMAPDOOR_2 = REGISTRY.register(
      "nomapdoor_2",
      () -> new DecoDoorBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape(),
         BlockSetType.STONE,
         -1
      )
   );
   public static final RegistryEntry<Block> NOMAPFENCEGATE_2 = REGISTRY.register(
      "nomapfencegate_2",
      () -> new FenceGateBlock(
         WoodType.OAK,
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> NOMAP_PRESSUREPLATE_2 = REGISTRY.register(
      "nomap_pressureplate_2",
      () -> new DecoPressurePlateBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> NOMAPBUTTON_2 = REGISTRY.register(
      "nomapbutton_2",
      () -> new DecoButtonBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> NOMAPCARPET_2 = REGISTRY.register(
      "nomapcarpet_2",
      () -> new WaterDecoBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         single(box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0)),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> CEILING = REGISTRY.register(
      "ceiling",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> CEILINGSTAIRCASE = REGISTRY.register(
      "ceilingstaircase",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> CEILING_STEPS = REGISTRY.register(
      "ceiling_steps",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> LAMP = REGISTRY.register(
      "lamp",
      () -> new DecoBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.HAT)
            .sound(SoundType.GLASS)
            .strength(1.0F, 10.0F)
            .lightLevel(s -> 15)
            .requiresCorrectToolForDrops()
            .hasPostProcess((bs, br, bp) -> true)
            .emissiveRendering((bs, br, bp) -> true),
         null,
         false,
         15
      )
   );
   public static final RegistryEntry<Block> LAMPSTAIRCASE = REGISTRY.register(
      "lampstaircase",
      () -> new DecoStairBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .lightLevel(s -> 15)
            .requiresCorrectToolForDrops()
            .hasPostProcess((bs, br, bp) -> true)
            .emissiveRendering((bs, br, bp) -> true)
            .dynamicShape()
      )
   );
   public static final RegistryEntry<Block> LAMP_STEPS = REGISTRY.register(
      "lamp_steps",
      () -> new SlabBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .lightLevel(s -> 15)
            .requiresCorrectToolForDrops()
            .hasPostProcess((bs, br, bp) -> true)
            .emissiveRendering((bs, br, bp) -> true)
            .dynamicShape()
      )
   );
   public static final RegistryEntry<Block> FLOOR = REGISTRY.register(
      "floor",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> FLOORSTAIRS = REGISTRY.register(
      "floorstairs",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> FLOORSTEPS = REGISTRY.register(
      "floorsteps",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> WALLPAPERWALL_2 = REGISTRY.register(
      "wallpaperwall_2",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> WHITE = REGISTRY.register(
      "white",
      () -> new DecoBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .lightLevel(s -> 15)
            .requiresCorrectToolForDrops(),
         null,
         false,
         15
      )
   );
   public static final RegistryEntry<Block> WHITESTAIRCASE = REGISTRY.register(
      "whitestaircase",
      () -> new DecoStairBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .lightLevel(s -> 15)
            .requiresCorrectToolForDrops()
            .dynamicShape()
      )
   );
   public static final RegistryEntry<Block> WHITE_STEPS = REGISTRY.register(
      "white_steps",
      () -> new SlabBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .lightLevel(s -> 15)
            .requiresCorrectToolForDrops()
            .dynamicShape()
      )
   );
   public static final RegistryEntry<Block> WHITEWALL = REGISTRY.register(
      "whitewall",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .lightLevel(s -> 15)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> BLACK = REGISTRY.register(
      "black",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> BLACKSTAIRCASE = REGISTRY.register(
      "blackstaircase",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> BLACKSTEPS = REGISTRY.register(
      "blacksteps",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> BLACKWALL = REGISTRY.register(
      "blackwall",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> GREENSCREEN = REGISTRY.register(
      "greenscreen",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> GREENSCREENSTAIRCASE = REGISTRY.register(
      "greenscreenstaircase",
      () -> new DecoStairBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .lightLevel(s -> 15)
            .requiresCorrectToolForDrops()
            .dynamicShape()
      )
   );
   public static final RegistryEntry<Block> GREEN_SCREEN_STEPS = REGISTRY.register(
      "green_screen_steps",
      () -> new SlabBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .lightLevel(s -> 15)
            .requiresCorrectToolForDrops()
            .dynamicShape()
      )
   );
   public static final RegistryEntry<Block> GREENWALL = REGISTRY.register(
      "greenwall",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .lightLevel(s -> 15)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> POOLTILES = REGISTRY.register(
      "pooltiles",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.BONE_BLOCK).strength(1.0F, 10.0F).requiresCorrectToolForDrops(),
         null,
         false,
         15
      )
   );
   public static final RegistryEntry<Block> POOLTILESSTAIRCASE = REGISTRY.register(
      "pooltilesstaircase",
      () -> new DecoStairBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.BONE_BLOCK)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
      )
   );
   public static final RegistryEntry<Block> POOLTILESSTEPS = REGISTRY.register(
      "pooltilessteps",
      () -> new SlabBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.BONE_BLOCK)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
      )
   );
   public static final RegistryEntry<Block> POOLTILESWALL = REGISTRY.register(
      "pooltileswall",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.BONE_BLOCK)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> BLUEPOOLTILES = REGISTRY.register(
      "bluepooltiles",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.BONE_BLOCK).strength(1.0F, 10.0F).requiresCorrectToolForDrops(),
         null,
         false,
         15
      )
   );
   public static final RegistryEntry<Block> BLUEPOOLTILESTAIRCASE = REGISTRY.register(
      "bluepooltilestaircase",
      () -> new DecoStairBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.BONE_BLOCK)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
      )
   );
   public static final RegistryEntry<Block> BLUEPOOLTILESTEPS = REGISTRY.register(
      "bluepooltilesteps",
      () -> new SlabBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.BONE_BLOCK)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
      )
   );
   public static final RegistryEntry<Block> BLUEPOOLTILEWALL = REGISTRY.register(
      "bluepooltilewall",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.BONE_BLOCK)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> APECUBE = REGISTRY.register(
      "apecube",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> SCULPTURE = REGISTRY.register(
      "sculpture",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, -16.0, 0.0, 16.0, 32.0, 16.0),
            box(0.0, -16.0, 0.0, 16.0, 32.0, 16.0),
            box(0.0, -16.0, 0.0, 16.0, 32.0, 16.0),
            box(0.0, -16.0, 0.0, 16.0, 32.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> ALERT_BLOCK = REGISTRY.register(
      "alert_block",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> ALERTSTAIRCASE = REGISTRY.register(
      "alertstaircase",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> WARNING_STEPS = REGISTRY.register(
      "warning_steps",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> WARNINGWALL = REGISTRY.register(
      "warningwall",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> MARBLE = REGISTRY.register(
      "marble",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> MARBLESTAIRCASE = REGISTRY.register(
      "marblestaircase",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> MARBLESTEPS = REGISTRY.register(
      "marblesteps",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> MARBLEWALL = REGISTRY.register(
      "marblewall",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> BLACKANDWHITEPORCELAINBRICKWALL = REGISTRY.register(
      "blackandwhiteporcelainbrickwall",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> PORCELAINBRICKWALL = REGISTRY.register(
      "porcelainbrickwall",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> MARBLE_2 = REGISTRY.register(
      "marble_2",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> MARBLESTAIRCASE_2 = REGISTRY.register(
      "marblestaircase_2",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> MARBLESTEPS_2 = REGISTRY.register(
      "marblesteps_2",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> MARBLEWALL_2 = REGISTRY.register(
      "marblewall_2",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> MARBLE_3 = REGISTRY.register(
      "marble_3",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> MARBLESTAIRCASE_3 = REGISTRY.register(
      "marblestaircase_3",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> MARBLESTEPS_3 = REGISTRY.register(
      "marblesteps_3",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> MARBLEWALL_3 = REGISTRY.register(
      "marblewall_3",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> MARBLE_4 = REGISTRY.register(
      "marble_4",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> MARBLESTAIRCASE_4 = REGISTRY.register(
      "marblestaircase_4",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> MARBLESTEPS_4 = REGISTRY.register(
      "marblesteps_4",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> MARBLEWALL_4 = REGISTRY.register(
      "marblewall_4",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> MARBLE_5 = REGISTRY.register(
      "marble_5",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> MARBLESTAIRCASE_5 = REGISTRY.register(
      "marblestaircase_5",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> MARBLESTEPS_5 = REGISTRY.register(
      "marblesteps_5",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> MARBLEWALL_5 = REGISTRY.register(
      "marblewall_5",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> MICROSCOPE = REGISTRY.register(
      "microscope",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(5.0, 0.0, 3.0, 11.0, 15.0, 13.0),
            box(3.0, 0.0, 5.0, 13.0, 15.0, 11.0),
            box(5.0, 0.0, 3.0, 11.0, 15.0, 13.0),
            box(3.0, 0.0, 5.0, 13.0, 15.0, 11.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BEAKER = REGISTRY.register(
      "beaker",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.HAT)
            .sound(SoundType.GLASS)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(5.5, 0.0, 5.5, 10.5, 7.0, 10.5), box(5.5, 0.0, 5.5, 10.5, 7.0, 10.5), box(5.5, 0.0, 5.5, 10.5, 7.0, 10.5), box(5.5, 0.0, 5.5, 10.5, 7.0, 10.5)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> FLASK = REGISTRY.register(
      "flask",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.HAT)
            .sound(SoundType.GLASS)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(6.0, 0.0, 6.0, 10.0, 9.0, 10.0), box(6.0, 0.0, 6.0, 10.0, 9.0, 10.0), box(6.0, 0.0, 6.0, 10.0, 9.0, 10.0), box(6.0, 0.0, 6.0, 10.0, 9.0, 10.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> MEASURINGBOTTLE = REGISTRY.register(
      "measuringbottle",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.HAT)
            .sound(SoundType.GLASS)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(7.0, 0.0, 7.0, 9.0, 12.0, 9.0), box(7.0, 0.0, 7.0, 9.0, 12.0, 9.0), box(7.0, 0.0, 7.0, 9.0, 12.0, 9.0), box(7.0, 0.0, 7.0, 9.0, 12.0, 9.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> GLASSWARE = REGISTRY.register(
      "glassware",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.HAT)
            .sound(SoundType.GLASS)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 12.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 12.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 12.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 12.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> EMPTYTESTTUBERACK = REGISTRY.register(
      "emptytesttuberack",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.BAMBOO_WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 6.0, 16.0, 7.0, 10.0), box(6.0, 0.0, 0.0, 10.0, 7.0, 16.0), box(0.0, 0.0, 6.0, 16.0, 7.0, 10.0), box(6.0, 0.0, 0.0, 10.0, 7.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> TESTTUBERACK = REGISTRY.register(
      "testtuberack",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.BAMBOO_WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 6.0, 16.0, 7.0, 10.0), box(6.0, 0.0, 0.0, 10.0, 7.0, 16.0), box(0.0, 0.0, 6.0, 16.0, 7.0, 10.0), box(6.0, 0.0, 0.0, 10.0, 7.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> TESTTUBERACK_2 = REGISTRY.register(
      "testtuberack_2",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.BAMBOO_WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 6.0, 16.0, 7.0, 10.0), box(6.0, 0.0, 0.0, 10.0, 7.0, 16.0), box(0.0, 0.0, 6.0, 16.0, 7.0, 10.0), box(6.0, 0.0, 0.0, 10.0, 7.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> TESTTUBERACK_3 = REGISTRY.register(
      "testtuberack_3",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.BAMBOO_WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 6.0, 16.0, 7.0, 10.0), box(6.0, 0.0, 0.0, 10.0, 7.0, 16.0), box(0.0, 0.0, 6.0, 16.0, 7.0, 10.0), box(6.0, 0.0, 0.0, 10.0, 7.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> TESTTUBERACK_4 = REGISTRY.register(
      "testtuberack_4",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.BAMBOO_WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 6.0, 16.0, 7.0, 10.0), box(6.0, 0.0, 0.0, 10.0, 7.0, 16.0), box(0.0, 0.0, 6.0, 16.0, 7.0, 10.0), box(6.0, 0.0, 0.0, 10.0, 7.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> TESTTUBERACK_5 = REGISTRY.register(
      "testtuberack_5",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.BAMBOO_WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 6.0, 16.0, 7.0, 10.0), box(6.0, 0.0, 0.0, 10.0, 7.0, 16.0), box(0.0, 0.0, 6.0, 16.0, 7.0, 10.0), box(6.0, 0.0, 0.0, 10.0, 7.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> TESTTUBE = REGISTRY.register(
      "testtube",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.HAT)
            .sound(SoundType.GLASS)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(4.0, 0.0, 4.0, 12.0, 2.0, 12.0), box(4.0, 0.0, 4.0, 12.0, 2.0, 12.0), box(4.0, 0.0, 4.0, 12.0, 2.0, 12.0), box(4.0, 0.0, 4.0, 12.0, 2.0, 12.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> PETRIDISH = REGISTRY.register(
      "petridish",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.HAT)
            .sound(SoundType.GLASS)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(6.0, 0.0, 6.0, 10.0, 1.0, 10.0), box(6.0, 0.0, 6.0, 10.0, 1.0, 10.0), box(6.0, 0.0, 6.0, 10.0, 1.0, 10.0), box(6.0, 0.0, 6.0, 10.0, 1.0, 10.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> LABORATORYREPORT = REGISTRY.register(
      "laboratoryreport",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(4.0, 0.0, 2.5, 12.0, 0.75, 13.5),
            box(2.5, 0.0, 4.0, 13.5, 0.75, 12.0),
            box(4.0, 0.0, 2.5, 12.0, 0.75, 13.5),
            box(2.5, 0.0, 4.0, 13.5, 0.75, 12.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> CORKBOARD = REGISTRY.register(
      "corkboard",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 14.5, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 1.5, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 16.0, 16.0, 1.5),
            box(14.5, 0.0, 0.0, 16.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> P_HMETER = REGISTRY.register(
      "p_hmeter",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(2.0, 0.0, 3.0, 14.0, 10.0, 13.0),
            box(3.0, 0.0, 2.0, 13.0, 10.0, 14.0),
            box(2.0, 0.0, 3.0, 14.0, 10.0, 13.0),
            box(3.0, 0.0, 2.0, 13.0, 10.0, 14.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> SCALE = REGISTRY.register(
      "scale",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(3.0, 0.0, 0.0, 13.0, 4.0, 16.0), box(0.0, 0.0, 3.0, 16.0, 4.0, 13.0), box(3.0, 0.0, 0.0, 13.0, 4.0, 16.0), box(0.0, 0.0, 3.0, 16.0, 4.0, 13.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> SPECTROPHOTOMETER = REGISTRY.register(
      "spectrophotometer",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(2.0, 0.0, 4.0, 14.0, 9.0, 12.0), box(4.0, 0.0, 2.0, 12.0, 9.0, 14.0), box(2.0, 0.0, 4.0, 14.0, 9.0, 12.0), box(4.0, 0.0, 2.0, 12.0, 9.0, 14.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> CENTRIFUGE = REGISTRY.register(
      "centrifuge",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(3.0, 0.0, 1.0, 13.0, 8.0, 15.0), box(1.0, 0.0, 3.0, 15.0, 8.0, 13.0), box(3.0, 0.0, 1.0, 13.0, 8.0, 15.0), box(1.0, 0.0, 3.0, 15.0, 8.0, 13.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> CONSTANTTEMPERATUREINCUBATOR = REGISTRY.register(
      "constanttemperatureincubator",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(2.0, 0.0, 2.0, 14.0, 16.0, 14.0),
            box(2.0, 0.0, 2.0, 14.0, 16.0, 14.0),
            box(2.0, 0.0, 2.0, 14.0, 16.0, 14.0),
            box(2.0, 0.0, 2.0, 14.0, 16.0, 14.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> THEBALLOFDOMINATION = REGISTRY.register(
      "theballofdomination",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.HAT)
            .sound(SoundType.GLASS)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(5.70313, 0.07813, 5.70313, 10.29688, 4.67188, 10.29688),
            box(5.70312, 0.07813, 5.70313, 10.29687, 4.67188, 10.29688),
            box(5.70312, 0.07813, 5.70312, 10.29687, 4.67188, 10.29687),
            box(5.70313, 0.07813, 5.70312, 10.29688, 4.67188, 10.29687)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> COMPANION_BLOCK = REGISTRY.register(
      "companion_block",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false), null, true, 0, false
      )
   );
   public static final RegistryEntry<Block> CEMENT = REGISTRY.register(
      "cement",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> CEMENTSTAIRCASE = REGISTRY.register(
      "cementstaircase",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> CEMENTSTEPS = REGISTRY.register(
      "cementsteps",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> CEMENTWALL = REGISTRY.register(
      "cementwall",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> FLUORESCENTLAMP_3 = REGISTRY.register(
      "fluorescentlamp_3",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 14.0, 6.0, 16.0, 16.0, 10.0),
            box(6.0, 14.0, 0.0, 10.0, 16.0, 16.0),
            box(0.0, 14.0, 6.0, 16.0, 16.0, 10.0),
            box(6.0, 14.0, 0.0, 10.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> SPOTLIGHT_2 = REGISTRY.register(
      "spotlight_2",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(7.0, 0.0, 7.0, 9.0, 25.0, 9.0), box(7.0, 0.0, 7.0, 9.0, 25.0, 9.0), box(7.0, 0.0, 7.0, 9.0, 25.0, 9.0), box(7.0, 0.0, 7.0, 9.0, 25.0, 9.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> STREETLAMP_3 = REGISTRY.register(
      "streetlamp_3",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(6.0, 0.0, 6.0, 10.0, 16.0, 10.0),
            box(6.0, 0.0, 6.0, 10.0, 16.0, 10.0),
            box(6.0, 0.0, 6.0, 10.0, 16.0, 10.0),
            box(6.0, 0.0, 6.0, 10.0, 16.0, 10.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> STREETLAMP_4 = REGISTRY.register(
      "streetlamp_4",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(6.0, 0.0, 6.0, 10.0, 16.0, 10.0),
            box(6.0, 0.0, 6.0, 10.0, 16.0, 10.0),
            box(6.0, 0.0, 6.0, 10.0, 16.0, 10.0),
            box(6.0, 0.0, 6.0, 10.0, 16.0, 10.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> TABLELAMP_3 = REGISTRY.register(
      "tablelamp_3",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(4.0, 0.0, 4.0, 12.0, 14.0, 12.0),
            box(4.0, 0.0, 4.0, 12.0, 14.0, 12.0),
            box(4.0, 0.0, 4.0, 12.0, 14.0, 12.0),
            box(4.0, 0.0, 4.0, 12.0, 14.0, 12.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> ROUNDLAMPS_3 = REGISTRY.register(
      "roundlamps_3",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(1.0, 14.0, 1.0, 15.0, 16.0, 15.0),
            box(1.0, 14.0, 1.0, 15.0, 16.0, 15.0),
            box(1.0, 14.0, 1.0, 15.0, 16.0, 15.0),
            box(1.0, 14.0, 1.0, 15.0, 16.0, 15.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> TABLELAMP_4 = REGISTRY.register(
      "tablelamp_4",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.LANTERN).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(5.0, 0.0, 5.0, 11.0, 13.0, 11.0),
            box(5.0, 0.0, 5.0, 11.0, 13.0, 11.0),
            box(5.0, 0.0, 5.0, 11.0, 13.0, 11.0),
            box(5.0, 0.0, 5.0, 11.0, 13.0, 11.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> PARKSTREETLIGHTS_2 = REGISTRY.register(
      "parkstreetlights_2",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.LANTERN).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(3.0, 0.0, 3.0, 13.0, 11.0, 13.0),
            box(3.0, 0.0, 3.0, 13.0, 11.0, 13.0),
            box(3.0, 0.0, 3.0, 13.0, 11.0, 13.0),
            box(3.0, 0.0, 3.0, 13.0, 11.0, 13.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> FLOODLIGHT_4 = REGISTRY.register(
      "floodlight_4",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.LANTERN).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(2.0, 0.0, 3.0, 14.0, 14.0, 13.0),
            box(3.0, 0.0, 2.0, 13.0, 14.0, 14.0),
            box(2.0, 0.0, 3.0, 14.0, 14.0, 13.0),
            box(3.0, 0.0, 2.0, 13.0, 14.0, 14.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> FLOODLIGHT_5 = REGISTRY.register(
      "floodlight_5",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.LANTERN).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(2.5, 7.0, 9.5, 13.5, 16.0, 16.0),
            box(0.0, 7.0, 2.5, 6.5, 16.0, 13.5),
            box(2.5, 7.0, 0.0, 13.5, 16.0, 6.5),
            box(9.5, 7.0, 2.5, 16.0, 16.0, 13.5)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> FLOODLIGHT_6 = REGISTRY.register(
      "floodlight_6",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 16.0, 32.0),
            box(-16.0, 0.0, 0.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, -16.0, 16.0, 16.0, 16.0),
            box(0.0, 0.0, 0.0, 32.0, 16.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> LAMP_2 = REGISTRY.register(
      "lamp_2",
      () -> new DecoBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.HAT)
            .sound(SoundType.GLASS)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .hasPostProcess((bs, br, bp) -> true)
            .emissiveRendering((bs, br, bp) -> true),
         null,
         false,
         15
      )
   );
   public static final RegistryEntry<Block> LAMPSTAIRCASE_2 = REGISTRY.register(
      "lampstaircase_2",
      () -> new DecoStairBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .hasPostProcess((bs, br, bp) -> true)
            .emissiveRendering((bs, br, bp) -> true)
            .dynamicShape()
      )
   );
   public static final RegistryEntry<Block> LAMP_STEPS_2 = REGISTRY.register(
      "lamp_steps_2",
      () -> new SlabBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .hasPostProcess((bs, br, bp) -> true)
            .emissiveRendering((bs, br, bp) -> true)
            .dynamicShape()
      )
   );
   public static final RegistryEntry<Block> CEMENT_2 = REGISTRY.register(
      "cement_2",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> CEMENTSTAIRCASE_2 = REGISTRY.register(
      "cementstaircase_2",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> CEMENTSTEPS_2 = REGISTRY.register(
      "cementsteps_2",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> CEMENTWALL_2 = REGISTRY.register(
      "cementwall_2",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> VERTICALTILE = REGISTRY.register(
      "verticaltile",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.BONE_BLOCK).strength(1.0F, 10.0F).requiresCorrectToolForDrops(),
         null,
         false,
         15
      )
   );
   public static final RegistryEntry<Block> VERTICALTILESTAIRCASE = REGISTRY.register(
      "verticaltilestaircase",
      () -> new DecoStairBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.BONE_BLOCK)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
      )
   );
   public static final RegistryEntry<Block> VERTICALTILESTEPS = REGISTRY.register(
      "verticaltilesteps",
      () -> new SlabBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.BONE_BLOCK)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
      )
   );
   public static final RegistryEntry<Block> VERTICALTILEWALL = REGISTRY.register(
      "verticaltilewall",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.BONE_BLOCK)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> PEBBLE = REGISTRY.register(
      "pebble",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> PEBBLESTAIRCASE = REGISTRY.register(
      "pebblestaircase",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> PEBBLESTEPS = REGISTRY.register(
      "pebblesteps",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> PEBBLEWALL = REGISTRY.register(
      "pebblewall",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICK = REGISTRY.register(
      "squarebrick",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTAIRCASE = REGISTRY.register(
      "squarebrickstaircase",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTEPS = REGISTRY.register(
      "squarebricksteps",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKWALL = REGISTRY.register(
      "squarebrickwall",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICK_2 = REGISTRY.register(
      "squarebrick_2",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTAIRCASE_2 = REGISTRY.register(
      "squarebrickstaircase_2",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTEPS_2 = REGISTRY.register(
      "squarebricksteps_2",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKWALL_2 = REGISTRY.register(
      "squarebrickwall_2",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICK_3 = REGISTRY.register(
      "squarebrick_3",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTAIRCASE_3 = REGISTRY.register(
      "squarebrickstaircase_3",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTEPS_3 = REGISTRY.register(
      "squarebricksteps_3",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKWALL_3 = REGISTRY.register(
      "squarebrickwall_3",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> GRAVEL = REGISTRY.register(
      "gravel",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> GRAVELSTAIRCASE = REGISTRY.register(
      "gravelstaircase",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> GRAVELSTEPS = REGISTRY.register(
      "gravelsteps",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> GRAVELWALL = REGISTRY.register(
      "gravelwall",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> CARVEDWOODENBOARD = REGISTRY.register(
      "carvedwoodenboard",
      () -> new DecoBlock(
         Properties.of().ignitedByLava().instrument(NoteBlockInstrument.BASS).sound(SoundType.WOOD).strength(1.0F, 10.0F).requiresCorrectToolForDrops(),
         null,
         false,
         15
      )
   );
   public static final RegistryEntry<Block> CARVEDWOODENBOARDSTAIRCASE = REGISTRY.register(
      "carvedwoodenboardstaircase",
      () -> new DecoStairBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
      )
   );
   public static final RegistryEntry<Block> CARVEDWOODENBOARDSTEPS = REGISTRY.register(
      "carvedwoodenboardsteps",
      () -> new SlabBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
      )
   );
   public static final RegistryEntry<Block> CARVEDWOODENBOARDWALL = REGISTRY.register(
      "carvedwoodenboardwall",
      () -> new WallBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICK_4 = REGISTRY.register(
      "squarebrick_4",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTAIRCASE_4 = REGISTRY.register(
      "squarebrickstaircase_4",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTEPS_4 = REGISTRY.register(
      "squarebricksteps_4",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKWALL_4 = REGISTRY.register(
      "squarebrickwall_4",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICK_5 = REGISTRY.register(
      "squarebrick_5",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTAIRCASE_5 = REGISTRY.register(
      "squarebrickstaircase_5",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTEPS_5 = REGISTRY.register(
      "squarebricksteps_5",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKWALL_5 = REGISTRY.register(
      "squarebrickwall_5",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> ROUNDBRICK = REGISTRY.register(
      "roundbrick",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> ROUNDBRICKSTAIRCASE = REGISTRY.register(
      "roundbrickstaircase",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> ROUNDBRICKSTEPS = REGISTRY.register(
      "roundbricksteps",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> ROUNDBRICKWALL = REGISTRY.register(
      "roundbrickwall",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> XSHAPEDBRICK = REGISTRY.register(
      "xshapedbrick",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> XSHAPEDBRICKSTAIRCASE = REGISTRY.register(
      "xshapedbrickstaircase",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> XSHAPEDBRICKSTEPS = REGISTRY.register(
      "xshapedbricksteps",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> XSHAPEDBRICKWALL = REGISTRY.register(
      "xshapedbrickwall",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> XSHAPEDCERAMICTILE = REGISTRY.register(
      "xshapedceramictile",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.BONE_BLOCK).strength(1.0F, 10.0F).requiresCorrectToolForDrops(),
         null,
         false,
         15
      )
   );
   public static final RegistryEntry<Block> XSHAPEDCERAMICTILESTAIRCASE = REGISTRY.register(
      "xshapedceramictilestaircase",
      () -> new DecoStairBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.BONE_BLOCK)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
      )
   );
   public static final RegistryEntry<Block> XSHAPEDCERAMICTILESTEPS = REGISTRY.register(
      "xshapedceramictilesteps",
      () -> new SlabBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.BONE_BLOCK)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
      )
   );
   public static final RegistryEntry<Block> XSHAPEDCERAMICTILEWALL = REGISTRY.register(
      "xshapedceramictilewall",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.BONE_BLOCK)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> STONEPARTICLES = REGISTRY.register(
      "stoneparticles",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> STONEPARTICLESSTAIRCASE = REGISTRY.register(
      "stoneparticlesstaircase",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> STONEPARTICLESSTEPS = REGISTRY.register(
      "stoneparticlessteps",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> STONEPARTICLESWALL = REGISTRY.register(
      "stoneparticleswall",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICK_6 = REGISTRY.register(
      "squarebrick_6",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTAIRCASE_6 = REGISTRY.register(
      "squarebrickstaircase_6",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTEPS_6 = REGISTRY.register(
      "squarebricksteps_6",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKWALL_6 = REGISTRY.register(
      "squarebrickwall_6",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> BLACKANDREDCERAMICTILES = REGISTRY.register(
      "blackandredceramictiles",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> BLACKANDREDCERAMICTILESSTAIRCASE = REGISTRY.register(
      "blackandredceramictilesstaircase",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> BLACKANDREDCERAMICTILESSTEPS = REGISTRY.register(
      "blackandredceramictilessteps",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> BLACKANDREDCERAMICTILESWALL = REGISTRY.register(
      "blackandredceramictileswall",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> BLACKANDBLUECERAMICTILES = REGISTRY.register(
      "blackandblueceramictiles",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> BLACKANDBLUECERAMICTILESSTAIRCASE = REGISTRY.register(
      "blackandblueceramictilesstaircase",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> BLACKANDBLUECERAMICTILESSTEPS = REGISTRY.register(
      "blackandblueceramictilessteps",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> BLACKANDBLUECERAMICTILESWALL = REGISTRY.register(
      "blackandblueceramictileswall",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> BLACKANDGREYCERAMICTILES = REGISTRY.register(
      "blackandgreyceramictiles",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> BLACKANDGREYCERAMICTILESSTAIRCASE = REGISTRY.register(
      "blackandgreyceramictilesstaircase",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> BLACKANDGREYCERAMICTILESSTEPS = REGISTRY.register(
      "blackandgreyceramictilessteps",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> BLACKANDGREYCERAMICTILESWALL = REGISTRY.register(
      "blackandgreyceramictileswall",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> BLACKANDBROWNCERAMICTILES = REGISTRY.register(
      "blackandbrownceramictiles",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> BLACKANDBROWNCERAMICTILESSTAIRCASE = REGISTRY.register(
      "blackandbrownceramictilesstaircase",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> BLACKANDBROWNCERAMICTILESSTEPS = REGISTRY.register(
      "blackandbrownceramictilessteps",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> BLACKANDBROWNCERAMICTILESWALL = REGISTRY.register(
      "blackandbrownceramictileswall",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> BLUEANDBLUECERAMICTILES = REGISTRY.register(
      "blueandblueceramictiles",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> BLUEANDBLUECERAMICTILESSTAIRCASE = REGISTRY.register(
      "blueandblueceramictilesstaircase",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> BLUEANDBLUECERAMICTILESSTEPS = REGISTRY.register(
      "blueandblueceramictilessteps",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> BLUEANDBLUECERAMICTILESWALL = REGISTRY.register(
      "blueandblueceramictileswall",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> WHITEANDGREENCERAMICTILES = REGISTRY.register(
      "whiteandgreenceramictiles",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> WHITEANDGREENCERAMICTILESSTAIRCASE = REGISTRY.register(
      "whiteandgreenceramictilesstaircase",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> WHITEANDGREENCERAMICTILESSTEPS = REGISTRY.register(
      "whiteandgreenceramictilessteps",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> WHITEANDGREENCERAMICTILESWALL = REGISTRY.register(
      "whiteandgreenceramictileswall",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> PURPLEANDBLUECERAMICTILES = REGISTRY.register(
      "purpleandblueceramictiles",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> PURPLEANDBLUECERAMICTILESSTAIRCASE = REGISTRY.register(
      "purpleandblueceramictilesstaircase",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> PURPLEANDBLUECERAMICTILESSTEPS = REGISTRY.register(
      "purpleandblueceramictilessteps",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> PURPLEANDBLUECERAMICTILESWALL = REGISTRY.register(
      "purpleandblueceramictileswall",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> GREYANDBLUECERAMICTILES = REGISTRY.register(
      "greyandblueceramictiles",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> GREYANDBLUECERAMICTILESSTAIRCASE = REGISTRY.register(
      "greyandblueceramictilesstaircase",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> GREYANDBLUECERAMICTILESSTEPS = REGISTRY.register(
      "greyandblueceramictilessteps",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> GREYANDBLUECERAMICTILESWALL = REGISTRY.register(
      "greyandblueceramictileswall",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> YELLOWANDGREENCERAMICTILES = REGISTRY.register(
      "yellowandgreenceramictiles",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> YELLOWANDGREENCERAMICTILESSTAIRCASE = REGISTRY.register(
      "yellowandgreenceramictilesstaircase",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> YELLOWANDGREENCERAMICTILESSTEPS = REGISTRY.register(
      "yellowandgreenceramictilessteps",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> YELLOWANDGREENCERAMICTILESWALL = REGISTRY.register(
      "yellowandgreenceramictileswall",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> PINKCERAMICTILES = REGISTRY.register(
      "pinkceramictiles",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> PINKCERAMICTILESSTAIRCASE = REGISTRY.register(
      "pinkceramictilesstaircase",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> PINKCERAMICTILESSTEPS = REGISTRY.register(
      "pinkceramictilessteps",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> PINKCERAMICTILESWALL = REGISTRY.register(
      "pinkceramictileswall",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> ORANGEANDBLUECERAMICTILES = REGISTRY.register(
      "orangeandblueceramictiles",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> ORANGEANDBLUECERAMICTILESSTAIRCASE = REGISTRY.register(
      "orangeandblueceramictilesstaircase",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> ORANGEANDBLUECERAMICTILESSTEPS = REGISTRY.register(
      "orangeandblueceramictilessteps",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> ORANGEANDBLUECERAMICTILESWALL = REGISTRY.register(
      "orangeandblueceramictileswall",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> PINKANDWHITECERAMICTILES = REGISTRY.register(
      "pinkandwhiteceramictiles",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> PINKANDWHITECERAMICTILESSTAIRCASE = REGISTRY.register(
      "pinkandwhiteceramictilesstaircase",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> PINKANDWHITECERAMICTILESSTEPS = REGISTRY.register(
      "pinkandwhiteceramictilessteps",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> PINKANDWHITECERAMICTILESWALL = REGISTRY.register(
      "pinkandwhiteceramictileswall",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> BLACKANDPURPLECERAMICTILES = REGISTRY.register(
      "blackandpurpleceramictiles",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> BLACKANDPURPLECERAMICTILESSTAIRCASE = REGISTRY.register(
      "blackandpurpleceramictilesstaircase",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> BLACKANDPURPLECERAMICTILESSTEPS = REGISTRY.register(
      "blackandpurpleceramictilessteps",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> BLACKANDPURPLECERAMICTILESWALL = REGISTRY.register(
      "blackandpurpleceramictileswall",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> PINKANDREDCERAMICTILES = REGISTRY.register(
      "pinkandredceramictiles",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> PINKANDREDCERAMICTILESSTAIRCASE = REGISTRY.register(
      "pinkandredceramictilesstaircase",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> PINKANDREDCERAMICTILESSTEPS = REGISTRY.register(
      "pinkandredceramictilessteps",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> PINKANDREDCERAMICTILESWALL = REGISTRY.register(
      "pinkandredceramictileswall",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> YELLOWANDWHITECERAMICTILES = REGISTRY.register(
      "yellowandwhiteceramictiles",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> YELLOWANDWHITECERAMICTILESSTAIRCASE = REGISTRY.register(
      "yellowandwhiteceramictilesstaircase",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> YELLOWANDWHITECERAMICTILESSTEPS = REGISTRY.register(
      "yellowandwhiteceramictilessteps",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> YELLOWANDWHITECERAMICTILESWALL = REGISTRY.register(
      "yellowandwhiteceramictileswall",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> BROWNANDYELLOWCERAMICTILES = REGISTRY.register(
      "brownandyellowceramictiles",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> BROWNANDYELLOWCERAMICTILESSTAIRCASE = REGISTRY.register(
      "brownandyellowceramictilesstaircase",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> BROWNANDYELLOWCERAMICTILESSTEPS = REGISTRY.register(
      "brownandyellowceramictilessteps",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> BROWNANDYELLOWCERAMICTILESWALL = REGISTRY.register(
      "brownandyellowceramictileswall",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> SPEEDBUMP = REGISTRY.register(
      "speedbump",
      () -> new FacingWaterDecoBlock(
         Properties.of()
            .ignitedByLava()
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.BAMBOO_WOOD_HANGING_SIGN)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 2.0, 16.0, 1.75, 14.0),
            box(2.0, 0.0, 0.0, 14.0, 1.75, 16.0),
            box(0.0, 0.0, 2.0, 16.0, 1.75, 14.0),
            box(2.0, 0.0, 0.0, 14.0, 1.75, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICK_7 = REGISTRY.register(
      "squarebrick_7",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTAIRCASE_7 = REGISTRY.register(
      "squarebrickstaircase_7",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTEPS_7 = REGISTRY.register(
      "squarebricksteps_7",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKWALL_7 = REGISTRY.register(
      "squarebrickwall_7",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> BLINDSIDEWALK = REGISTRY.register(
      "blindsidewalk",
      () -> new FacingDecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> BLINDSIDEWALKSTAIRCASE = REGISTRY.register(
      "blindsidewalkstaircase",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> BLINDSIDEWALKSTEPS = REGISTRY.register(
      "blindsidewalksteps",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> BLINDSIDEWALKWALL = REGISTRY.register(
      "blindsidewalkwall",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> BLINDSIDEWALK_2 = REGISTRY.register(
      "blindsidewalk_2",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> BLINDSIDEWALKSTAIRCASE_2 = REGISTRY.register(
      "blindsidewalkstaircase_2",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> BLINDSIDEWALKSTEPS_2 = REGISTRY.register(
      "blindsidewalksteps_2",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> BLINDSIDEWALKWALL_2 = REGISTRY.register(
      "blindsidewalkwall_2",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICK_8 = REGISTRY.register(
      "squarebrick_8",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTAIRCASE_8 = REGISTRY.register(
      "squarebrickstaircase_8",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTEPS_8 = REGISTRY.register(
      "squarebricksteps_8",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKWALL_8 = REGISTRY.register(
      "squarebrickwall_8",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICK_9 = REGISTRY.register(
      "squarebrick_9",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTAIRCASE_9 = REGISTRY.register(
      "squarebrickstaircase_9",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTEPS_9 = REGISTRY.register(
      "squarebricksteps_9",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKWALL_9 = REGISTRY.register(
      "squarebrickwall_9",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICK_10 = REGISTRY.register(
      "squarebrick_10",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTAIRCASE_10 = REGISTRY.register(
      "squarebrickstaircase_10",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTEPS_10 = REGISTRY.register(
      "squarebricksteps_10",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKWALL_10 = REGISTRY.register(
      "squarebrickwall_10",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICK_11 = REGISTRY.register(
      "squarebrick_11",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTAIRCASE_11 = REGISTRY.register(
      "squarebrickstaircase_11",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTEPS_11 = REGISTRY.register(
      "squarebricksteps_11",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKWALL_11 = REGISTRY.register(
      "squarebrickwall_11",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICK_12 = REGISTRY.register(
      "squarebrick_12",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTAIRCASE_12 = REGISTRY.register(
      "squarebrickstaircase_12",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTEPS_12 = REGISTRY.register(
      "squarebricksteps_12",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKWALL_12 = REGISTRY.register(
      "squarebrickwall_12",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICK_13 = REGISTRY.register(
      "squarebrick_13",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTAIRCASE_13 = REGISTRY.register(
      "squarebrickstaircase_13",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTEPS_13 = REGISTRY.register(
      "squarebricksteps_13",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKWALL_13 = REGISTRY.register(
      "squarebrickwall_13",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICK_14 = REGISTRY.register(
      "squarebrick_14",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTAIRCASE_14 = REGISTRY.register(
      "squarebrickstaircase_14",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTEPS_14 = REGISTRY.register(
      "squarebricksteps_14",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKWALL_14 = REGISTRY.register(
      "squarebrickwall_14",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICK_15 = REGISTRY.register(
      "squarebrick_15",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTAIRCASE_15 = REGISTRY.register(
      "squarebrickstaircase_15",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTEPS_15 = REGISTRY.register(
      "squarebricksteps_15",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKWALL_15 = REGISTRY.register(
      "squarebrickwall_15",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICK_16 = REGISTRY.register(
      "squarebrick_16",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTAIRCASE_16 = REGISTRY.register(
      "squarebrickstaircase_16",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTEPS_16 = REGISTRY.register(
      "squarebricksteps_16",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKWALL_16 = REGISTRY.register(
      "squarebrickwall_16",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICK_17 = REGISTRY.register(
      "squarebrick_17",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTAIRCASE_17 = REGISTRY.register(
      "squarebrickstaircase_17",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTEPS_17 = REGISTRY.register(
      "squarebricksteps_17",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKWALL_17 = REGISTRY.register(
      "squarebrickwall_17",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICK_18 = REGISTRY.register(
      "squarebrick_18",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTAIRCASE_18 = REGISTRY.register(
      "squarebrickstaircase_18",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTEPS_18 = REGISTRY.register(
      "squarebricksteps_18",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKWALL_18 = REGISTRY.register(
      "squarebrickwall_18",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICK_19 = REGISTRY.register(
      "squarebrick_19",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTAIRCASE_19 = REGISTRY.register(
      "squarebrickstaircase_19",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTEPS_19 = REGISTRY.register(
      "squarebricksteps_19",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKWALL_19 = REGISTRY.register(
      "squarebrickwall_19",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> IRONSHEET_1 = REGISTRY.register(
      "ironsheet_1", () -> new DecoBlock(Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15)
   );
   public static final RegistryEntry<Block> IRONSHEETSTAIRCASE_1 = REGISTRY.register(
      "ironsheetstaircase_1",
      () -> new DecoStairBlock(Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape())
   );
   public static final RegistryEntry<Block> IRONSHEETSTEPS_1 = REGISTRY.register(
      "ironsheetsteps_1", () -> new SlabBlock(Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape())
   );
   public static final RegistryEntry<Block> IRONSHEETWALL_1 = REGISTRY.register(
      "ironsheetwall_1",
      () -> new WallBlock(Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape().forceSolidOn())
   );
   public static final RegistryEntry<Block> IRONSHEET_2 = REGISTRY.register(
      "ironsheet_2", () -> new DecoBlock(Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15)
   );
   public static final RegistryEntry<Block> IRONSHEETSTAIRCASE_2 = REGISTRY.register(
      "ironsheetstaircase_2",
      () -> new DecoStairBlock(Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape())
   );
   public static final RegistryEntry<Block> IRONSHEETSTEPS_2 = REGISTRY.register(
      "ironsheetsteps_2", () -> new SlabBlock(Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape())
   );
   public static final RegistryEntry<Block> IRONSHEETWALL_2 = REGISTRY.register(
      "ironsheetwall_2",
      () -> new WallBlock(Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape().forceSolidOn())
   );
   public static final RegistryEntry<Block> IRONSHEET_3 = REGISTRY.register(
      "ironsheet_3", () -> new DecoBlock(Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15)
   );
   public static final RegistryEntry<Block> IRONSHEETSTAIRCASE_3 = REGISTRY.register(
      "ironsheetstaircase_3",
      () -> new DecoStairBlock(Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape())
   );
   public static final RegistryEntry<Block> IRONSHEETSTEPS_3 = REGISTRY.register(
      "ironsheetsteps_3", () -> new SlabBlock(Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape())
   );
   public static final RegistryEntry<Block> IRONSHEETWALL_3 = REGISTRY.register(
      "ironsheetwall_3",
      () -> new WallBlock(Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape().forceSolidOn())
   );
   public static final RegistryEntry<Block> IRONSHEET_4 = REGISTRY.register(
      "ironsheet_4", () -> new DecoBlock(Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15)
   );
   public static final RegistryEntry<Block> IRONSHEETSTAIRCASE_4 = REGISTRY.register(
      "ironsheetstaircase_4",
      () -> new DecoStairBlock(Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape())
   );
   public static final RegistryEntry<Block> IRONSHEETSTEPS_4 = REGISTRY.register(
      "ironsheetsteps_4", () -> new SlabBlock(Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape())
   );
   public static final RegistryEntry<Block> IRONSHEETWALL_4 = REGISTRY.register(
      "ironsheetwall_4",
      () -> new WallBlock(Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape().forceSolidOn())
   );
   public static final RegistryEntry<Block> SQUAREBRICK_20 = REGISTRY.register(
      "squarebrick_20",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTAIRCASE_20 = REGISTRY.register(
      "squarebrickstaircase_20",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTEPS_20 = REGISTRY.register(
      "squarebricksteps_20",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKWALL_20 = REGISTRY.register(
      "squarebrickwall_20",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICK_21 = REGISTRY.register(
      "squarebrick_21",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTAIRCASE_21 = REGISTRY.register(
      "squarebrickstaircase_21",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTEPS_21 = REGISTRY.register(
      "squarebricksteps_21",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKWALL_21 = REGISTRY.register(
      "squarebrickwall_21",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICK_22 = REGISTRY.register(
      "squarebrick_22",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTAIRCASE_22 = REGISTRY.register(
      "squarebrickstaircase_22",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTEPS_22 = REGISTRY.register(
      "squarebricksteps_22",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKWALL_22 = REGISTRY.register(
      "squarebrickwall_22",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICK_23 = REGISTRY.register(
      "squarebrick_23",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTAIRCASE_23 = REGISTRY.register(
      "squarebrickstaircase_23",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTEPS_23 = REGISTRY.register(
      "squarebricksteps_23",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKWALL_23 = REGISTRY.register(
      "squarebrickwall_23",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICK_24 = REGISTRY.register(
      "squarebrick_24",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTAIRCASE_24 = REGISTRY.register(
      "squarebrickstaircase_24",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTEPS_24 = REGISTRY.register(
      "squarebricksteps_24",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKWALL_24 = REGISTRY.register(
      "squarebrickwall_24",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> WALLPAPER_3 = REGISTRY.register(
      "wallpaper_3",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> WALLPAPERSTAIRCASE_3 = REGISTRY.register(
      "wallpaperstaircase_3",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> WALLPAPERSTEPS_3 = REGISTRY.register(
      "wallpapersteps_3",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> WALLPAPERWALL_3 = REGISTRY.register(
      "wallpaperwall_3",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> WALLPAPER_4 = REGISTRY.register(
      "wallpaper_4",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> WALLPAPERSTAIRCASE_4 = REGISTRY.register(
      "wallpaperstaircase_4",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> WALLPAPERSTEPS_4 = REGISTRY.register(
      "wallpapersteps_4",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> WALLPAPERWALL_4 = REGISTRY.register(
      "wallpaperwall_4",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> ERROR = REGISTRY.register(
      "error",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(-1.0F, 3600000.0F).requiresCorrectToolForDrops(),
         null,
         false,
         15
      )
   );
   public static final RegistryEntry<Block> ERRORSTAIRCASE = REGISTRY.register(
      "errorstaircase",
      () -> new DecoStairBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(-1.0F, 3600000.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
      )
   );
   public static final RegistryEntry<Block> ERRORSTEPS = REGISTRY.register(
      "errorsteps",
      () -> new SlabBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(-1.0F, 3600000.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
      )
   );
   public static final RegistryEntry<Block> ERRORWALL = REGISTRY.register(
      "errorwall",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(-1.0F, 3600000.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> ERRORFENCE = REGISTRY.register(
      "errorfence",
      () -> new FenceBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(-1.0F, 3600000.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> ERROR_TRAP_DOOR = REGISTRY.register(
      "error_trap_door",
      () -> new DecoTrapDoorBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(-1.0F, 3600000.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape(),
         BlockSetType.STONE,
         -1
      )
   );
   public static final RegistryEntry<Block> ERROR_PANE = REGISTRY.register(
      "error_pane",
      () -> new DecoPaneBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(-1.0F, 3600000.0F).requiresCorrectToolForDrops()
      )
   );
   public static final RegistryEntry<Block> ERRORDOOR = REGISTRY.register(
      "errordoor",
      () -> new DecoDoorBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(-1.0F, 3600000.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape(),
         BlockSetType.STONE,
         -1
      )
   );
   public static final RegistryEntry<Block> ERRORFENCEGATE = REGISTRY.register(
      "errorfencegate",
      () -> new FenceGateBlock(
         WoodType.OAK,
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(-1.0F, 3600000.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> ERRORPRESSUREPLATE = REGISTRY.register(
      "errorpressureplate",
      () -> new DecoPressurePlateBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(-1.0F, 3600000.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> ERRORBUTTON = REGISTRY.register(
      "errorbutton",
      () -> new DecoButtonBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(-1.0F, 3600000.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
      )
   );
   public static final RegistryEntry<Block> ERROR_CARPET = REGISTRY.register(
      "error_carpet",
      () -> new WaterDecoBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(-1.0F, 3600000.0F)
            .requiresCorrectToolForDrops()
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false),
         single(box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0)),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> WALLPAPER_5 = REGISTRY.register(
      "wallpaper_5",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> WALLPAPERSTAIRCASE_5 = REGISTRY.register(
      "wallpaperstaircase_5",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> WALLPAPERSTEPS_5 = REGISTRY.register(
      "wallpapersteps_5",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> WALLPAPERWALL_5 = REGISTRY.register(
      "wallpaperwall_5",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICK_25 = REGISTRY.register(
      "squarebrick_25",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTAIRCASE_25 = REGISTRY.register(
      "squarebrickstaircase_25",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTEPS_25 = REGISTRY.register(
      "squarebricksteps_25",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKWALL_25 = REGISTRY.register(
      "squarebrickwall_25",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICK_26 = REGISTRY.register(
      "squarebrick_26",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTAIRCASE_26 = REGISTRY.register(
      "squarebrickstaircase_26",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTEPS_26 = REGISTRY.register(
      "squarebricksteps_26",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKWALL_26 = REGISTRY.register(
      "squarebrickwall_26",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICK_27 = REGISTRY.register(
      "squarebrick_27",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTAIRCASE_27 = REGISTRY.register(
      "squarebrickstaircase_27",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTEPS_27 = REGISTRY.register(
      "squarebricksteps_27",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKWALL_27 = REGISTRY.register(
      "squarebrickwall_27",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICK_28 = REGISTRY.register(
      "squarebrick_28",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTAIRCASE_28 = REGISTRY.register(
      "squarebrickstaircase_28",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTEPS_28 = REGISTRY.register(
      "squarebricksteps_28",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKWALL_28 = REGISTRY.register(
      "squarebrickwall_28",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICK_29 = REGISTRY.register(
      "squarebrick_29",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTAIRCASE_29 = REGISTRY.register(
      "squarebrickstaircase_29",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTEPS_29 = REGISTRY.register(
      "squarebricksteps_29",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKWALL_29 = REGISTRY.register(
      "squarebrickwall_29",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICK_30 = REGISTRY.register(
      "squarebrick_30",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTAIRCASE_30 = REGISTRY.register(
      "squarebrickstaircase_30",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTEPS_30 = REGISTRY.register(
      "squarebricksteps_30",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKWALL_30 = REGISTRY.register(
      "squarebrickwall_30",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> BLUEPOOLTILES_2 = REGISTRY.register(
      "bluepooltiles_2",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.BONE_BLOCK).strength(1.0F, 10.0F).requiresCorrectToolForDrops(),
         null,
         false,
         15
      )
   );
   public static final RegistryEntry<Block> BLUEPOOLTILESSTAIRCASE_2 = REGISTRY.register(
      "bluepooltilesstaircase_2",
      () -> new DecoStairBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.BONE_BLOCK)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
      )
   );
   public static final RegistryEntry<Block> BLUEPOOLTILESSTEPS_2 = REGISTRY.register(
      "bluepooltilessteps_2",
      () -> new SlabBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.BONE_BLOCK)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
      )
   );
   public static final RegistryEntry<Block> BLUEPOOLTILESWALL_2 = REGISTRY.register(
      "bluepooltileswall_2",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.BONE_BLOCK)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICK_31 = REGISTRY.register(
      "squarebrick_31",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTAIRCASE_31 = REGISTRY.register(
      "squarebrickstaircase_31",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTEPS_31 = REGISTRY.register(
      "squarebricksteps_31",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKWALL_31 = REGISTRY.register(
      "squarebrickwall_31",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICK_32 = REGISTRY.register(
      "squarebrick_32",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTAIRCASE_32 = REGISTRY.register(
      "squarebrickstaircase_32",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTEPS_32 = REGISTRY.register(
      "squarebricksteps_32",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKWALL_32 = REGISTRY.register(
      "squarebrickwall_32",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICK_33 = REGISTRY.register(
      "squarebrick_33",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTAIRCASE_33 = REGISTRY.register(
      "squarebrickstaircase_33",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTEPS_33 = REGISTRY.register(
      "squarebricksteps_33",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKWALL_33 = REGISTRY.register(
      "squarebrickwall_33",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICK_34 = REGISTRY.register(
      "squarebrick_34",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTAIRCASE_34 = REGISTRY.register(
      "squarebrickstaircase_34",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTEPS_34 = REGISTRY.register(
      "squarebricksteps_34",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKWALL_34 = REGISTRY.register(
      "squarebrickwall_34",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICK_35 = REGISTRY.register(
      "squarebrick_35",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTAIRCASE_35 = REGISTRY.register(
      "squarebrickstaircase_35",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTEPS_35 = REGISTRY.register(
      "squarebricksteps_35",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKWALL_35 = REGISTRY.register(
      "squarebrickwall_35",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICK_36 = REGISTRY.register(
      "squarebrick_36",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTAIRCASE_36 = REGISTRY.register(
      "squarebrickstaircase_36",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTEPS_36 = REGISTRY.register(
      "squarebricksteps_36",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKWALL_36 = REGISTRY.register(
      "squarebrickwall_36",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICK_37 = REGISTRY.register(
      "squarebrick_37",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTAIRCASE_37 = REGISTRY.register(
      "squarebrickstaircase_37",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTEPS_37 = REGISTRY.register(
      "squarebricksteps_37",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKWALL_37 = REGISTRY.register(
      "squarebrickwall_37",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICK_38 = REGISTRY.register(
      "squarebrick_38",
      () -> new DecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTAIRCASE_38 = REGISTRY.register(
      "squarebrickstaircase_38",
      () -> new DecoStairBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKSTEPS_38 = REGISTRY.register(
      "squarebricksteps_38",
      () -> new SlabBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops().dynamicShape()
      )
   );
   public static final RegistryEntry<Block> SQUAREBRICKWALL_38 = REGISTRY.register(
      "squarebrickwall_38",
      () -> new WallBlock(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(1.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .dynamicShape()
            .forceSolidOn()
      )
   );
   public static final RegistryEntry<Block> WHITE_HUMMER_1 = REGISTRY.register(
      "white_hummer_1",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.HUMMER_1,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> WHITE_HUMMER_2 = REGISTRY.register(
      "white_hummer_2",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.HUMMER_2,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> WHITE_HUMMER_3 = REGISTRY.register(
      "white_hummer_3",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.HUMMER_3,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> WHITE_HUMMER_4 = REGISTRY.register(
      "white_hummer_4",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.HUMMER_4,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> VEHICLEMOUNTEDMACHINEGUN_1 = REGISTRY.register(
      "vehiclemountedmachinegun_1",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.MOUNTED_GUN,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> BARREL = REGISTRY.register(
      "barrel",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(7.25, 18.0, -7.25, 8.75, 19.5, 16.0),
            box(0.0, 18.0, 7.25, 23.25, 19.5, 8.75),
            box(7.25, 18.0, 0.0, 8.75, 19.5, 23.25),
            box(-7.25, 18.0, 7.25, 16.0, 19.5, 8.75)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> WHITE_HUMMER_5 = REGISTRY.register(
      "white_hummer_5",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.HUMMER_5,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> WHITE_HUMMER_6 = REGISTRY.register(
      "white_hummer_6",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.HUMMER_6,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> WHITE_HUMMER_7 = REGISTRY.register(
      "white_hummer_7",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.HUMMER_7,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> WHITE_HUMME_8 = REGISTRY.register(
      "white_humme_8",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.HUMMER_8,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> WHITE_HUMMER_9 = REGISTRY.register(
      "white_hummer_9",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.HUMMER_9,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> KHAKI_HUMMER_1 = REGISTRY.register(
      "khaki_hummer_1",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.HUMMER_1,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> KHAKI_HUMMER_2 = REGISTRY.register(
      "khaki_hummer_2",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.HUMMER_2,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> KHAKI_HUMMER_3 = REGISTRY.register(
      "khaki_hummer_3",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.HUMMER_3,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> KHAKI_HUMMER_4 = REGISTRY.register(
      "khaki_hummer_4",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.HUMMER_4,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> VEHICLEMOUNTEDMACHINEGUN_2 = REGISTRY.register(
      "vehiclemountedmachinegun_2",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.MOUNTED_GUN,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> KHAKI_HUMMER_5 = REGISTRY.register(
      "khaki_hummer_5",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.HUMMER_5,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> KHAKI_HUMMER_6 = REGISTRY.register(
      "khaki_hummer_6",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.HUMMER_6,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> KHAKI_HUMMER_7 = REGISTRY.register(
      "khaki_hummer_7",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.HUMMER_7,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> KHAKI_HUMMER_8 = REGISTRY.register(
      "khaki_hummer_8",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.HUMMER_8,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> KHAKI_HUMMER_9 = REGISTRY.register(
      "khaki_hummer_9",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.HUMMER_9,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> GREEN_HUMMER_1 = REGISTRY.register(
      "green_hummer_1",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.HUMMER_1,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> GREEN_HUMMER_2 = REGISTRY.register(
      "green_hummer_2",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.HUMMER_2,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> GREEN_HUMMER_3 = REGISTRY.register(
      "green_hummer_3",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.HUMMER_3,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> GREEN_HUMMER_4 = REGISTRY.register(
      "green_hummer_4",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.HUMMER_4,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> VEHICLEMOUNTEDMACHINEGUN_3 = REGISTRY.register(
      "vehiclemountedmachinegun_3",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.MOUNTED_GUN,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> GREEN_HUMMER_5 = REGISTRY.register(
      "green_hummer_5",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.HUMMER_5,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> GREEN_HUMMER_6 = REGISTRY.register(
      "green_hummer_6",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.HUMMER_6,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> GREEN_HUMMER_7 = REGISTRY.register(
      "green_hummer_7",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.HUMMER_7,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> GREEN_HUMMER_8 = REGISTRY.register(
      "green_hummer_8",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.HUMMER_8,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> GREEN_HUMMER_9 = REGISTRY.register(
      "green_hummer_9",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.HUMMER_9,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> MORTAR = REGISTRY.register(
      "mortar",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0), box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> MORTARMISSILE = REGISTRY.register(
      "mortarmissile",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(4.75, 0.0, 3.0, 11.25, 6.0, 13.0),
            box(3.0, 0.0, 4.75, 13.0, 6.0, 11.25),
            box(4.75, 0.0, 3.0, 11.25, 6.0, 13.0),
            box(3.0, 0.0, 4.75, 13.0, 6.0, 11.25)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDWHITECAR_1 = REGISTRY.register(
      "discardwhitecar_1",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.SEDAN_FRONT,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDWHITECAR_2 = REGISTRY.register(
      "discardwhitecar_2",
      () -> new PartsVehicleBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.SEDAN_REAR,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDREDCAR_1 = REGISTRY.register(
      "discardredcar_1",
      () -> new PartsVehicleBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.SEDAN_FRONT,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDREDCAR_2 = REGISTRY.register(
      "discardredcar_2",
      () -> new PartsVehicleBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.SEDAN_REAR,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDBLUECAR_1 = REGISTRY.register(
      "discardbluecar_1",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.SEDAN_FRONT,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDBLUECAR_2 = REGISTRY.register(
      "discardbluecar_2",
      () -> new PartsVehicleBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.SEDAN_REAR,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDGREENCAR_1 = REGISTRY.register(
      "discardgreencar_1",
      () -> new PartsVehicleBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.SEDAN_FRONT,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDGREENCAR_2 = REGISTRY.register(
      "discardgreencar_2",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.SEDAN_REAR,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDGREYCAR_1 = REGISTRY.register(
      "discardgreycar_1",
      () -> new PartsVehicleBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.SEDAN_FRONT,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDGREYCAR_2 = REGISTRY.register(
      "discardgreycar_2",
      () -> new PartsVehicleBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.SEDAN_REAR,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDBLACKCAR_1 = REGISTRY.register(
      "discardblackcar_1",
      () -> new PartsVehicleBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.SEDAN_FRONT,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDBLACKCAR_2 = REGISTRY.register(
      "discardblackcar_2",
      () -> new PartsVehicleBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.SEDAN_REAR,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDKHAKICAR_1 = REGISTRY.register(
      "discardkhakicar_1",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.SEDAN_FRONT,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDKHAKICAR_2 = REGISTRY.register(
      "discardkhakicar_2",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.SEDAN_REAR,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDWHITESTATIONWAGON = REGISTRY.register(
      "discardwhitestationwagon",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.STATION_WAGON,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDREDSTATIONWAGON = REGISTRY.register(
      "discardredstationwagon",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.STATION_WAGON,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDBLUESTATIONWAGON = REGISTRY.register(
      "discardbluestationwagon",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.STATION_WAGON,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDGREENSTATIONWAGON = REGISTRY.register(
      "discardgreenstationwagon",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.STATION_WAGON,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDGREYSTATIONWAGON = REGISTRY.register(
      "discardgreystationwagon",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.STATION_WAGON,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDBLACKSTATIONWAGON = REGISTRY.register(
      "discardblackstationwagon",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.STATION_WAGON,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDKHAKISTATIONWAGON = REGISTRY.register(
      "discardkhakistationwagon",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.STATION_WAGON,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDPOLICECAR_1 = REGISTRY.register(
      "discardpolicecar_1",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.POLICE_1,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDPOLICECAR_2 = REGISTRY.register(
      "discardpolicecar_2",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.POLICE_2,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDPOLICECAR_3 = REGISTRY.register(
      "discardpolicecar_3",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.POLICE_3,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDPOLICECAR_4 = REGISTRY.register(
      "discardpolicecar_4",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.POLICE_4,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARD_WHITE_JEEP_1 = REGISTRY.register(
      "discard_white_jeep_1",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.JEEP_FRONT,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARD_WHITE_JEEP_2 = REGISTRY.register(
      "discard_white_jeep_2",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.JEEP_REAR,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDREDJEEP_1 = REGISTRY.register(
      "discardredjeep_1",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.JEEP_FRONT,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDREDJEEP_2 = REGISTRY.register(
      "discardredjeep_2",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.JEEP_REAR,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDBLUEJEEP_1 = REGISTRY.register(
      "discardbluejeep_1",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.JEEP_FRONT,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDBLUEJEEP_2 = REGISTRY.register(
      "discardbluejeep_2",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.JEEP_REAR,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDGREENJEEP_1 = REGISTRY.register(
      "discardgreenjeep_1",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.JEEP_FRONT,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDGREENJEEP_2 = REGISTRY.register(
      "discardgreenjeep_2",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.JEEP_REAR,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDGREYJEEP_1 = REGISTRY.register(
      "discardgreyjeep_1",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.JEEP_FRONT,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDGREYJEEP_2 = REGISTRY.register(
      "discardgreyjeep_2",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.JEEP_REAR,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDBLACKJEEP_1 = REGISTRY.register(
      "discardblackjeep_1",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.JEEP_FRONT,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDBLACKJEEP_2 = REGISTRY.register(
      "discardblackjeep_2",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.JEEP_REAR,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDBROWNJEEP_1 = REGISTRY.register(
      "discardbrownjeep_1",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.JEEP_FRONT,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDBROWNJEEP_2 = REGISTRY.register(
      "discardbrownjeep_2",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.JEEP_REAR,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDWHITEPICKUPTRUCK = REGISTRY.register(
      "discardwhitepickuptruck",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.PICKUP,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDREDPICKUPTRUCK = REGISTRY.register(
      "discardredpickuptruck",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.PICKUP,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> ACCESSORYBOX_1 = REGISTRY.register(
      "accessorybox_1",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.LANTERN).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(0.0, 0.0, 2.0, 16.0, 6.0, 14.0), box(2.0, 0.0, 0.0, 14.0, 6.0, 16.0), box(0.0, 0.0, 2.0, 16.0, 6.0, 14.0), box(2.0, 0.0, 0.0, 14.0, 6.0, 16.0)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> ACCESSORYBOX_2 = REGISTRY.register(
      "accessorybox_2",
      () -> new FacingWaterDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(-9.5, 0.0, 1.5, 25.5, 7.0, 14.5),
            box(1.5, 0.0, -9.5, 14.5, 7.0, 25.5),
            box(-9.5, 0.0, 1.5, 25.5, 7.0, 14.5),
            box(1.5, 0.0, -9.5, 14.5, 7.0, 25.5)
         ),
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDBLUEPICKUPTRUCK = REGISTRY.register(
      "discardbluepickuptruck",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.PICKUP,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDGREENPICKUPTRUCK = REGISTRY.register(
      "discardgreenpickuptruck",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.PICKUP,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDGREYPICKUPTRUCK = REGISTRY.register(
      "discardgreypickuptruck",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.PICKUP,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDBLACKPICKUPTRUCK = REGISTRY.register(
      "discardblackpickuptruck",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.PICKUP,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDBROWNPICKUPTRUCK = REGISTRY.register(
      "discardbrownpickuptruck",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.PICKUP,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDWHITEVAN_1 = REGISTRY.register(
      "discardwhitevan_1",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.VAN_FRONT,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDWHITEVAN_2 = REGISTRY.register(
      "discardwhitevan_2",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.VAN_REAR,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> PLANKING_0 = REGISTRY.register(
      "planking_0",
      () -> new DecoBlock(
         Properties.of().ignitedByLava().instrument(NoteBlockInstrument.BASS).sound(SoundType.WOOD).strength(1.0F, 10.0F).requiresCorrectToolForDrops(),
         null,
         false,
         15
      )
   );
   public static final RegistryEntry<Block> PLANKING_02 = REGISTRY.register(
      "planking_02",
      () -> new FacingDecoBlock(
         Properties.of().ignitedByLava().instrument(NoteBlockInstrument.BASS).sound(SoundType.WOOD).strength(1.0F, 10.0F).requiresCorrectToolForDrops(),
         null,
         false,
         15
      )
   );
   public static final RegistryEntry<Block> PLANKING_1 = REGISTRY.register(
      "planking_1",
      () -> new DecoBlock(
         Properties.of().ignitedByLava().instrument(NoteBlockInstrument.BASS).sound(SoundType.WOOD).strength(1.0F, 10.0F).requiresCorrectToolForDrops(),
         null,
         false,
         15
      )
   );
   public static final RegistryEntry<Block> PLANKING_12 = REGISTRY.register(
      "planking_12",
      () -> new FacingDecoBlock(
         Properties.of().ignitedByLava().instrument(NoteBlockInstrument.BASS).sound(SoundType.WOOD).strength(1.0F, 10.0F).requiresCorrectToolForDrops(),
         null,
         false,
         15
      )
   );
   public static final RegistryEntry<Block> PLANKING_2 = REGISTRY.register(
      "planking_2",
      () -> new DecoBlock(
         Properties.of().ignitedByLava().instrument(NoteBlockInstrument.BASS).sound(SoundType.WOOD).strength(1.0F, 10.0F).requiresCorrectToolForDrops(),
         null,
         false,
         15
      )
   );
   public static final RegistryEntry<Block> PLANKING_22 = REGISTRY.register(
      "planking_22",
      () -> new FacingDecoBlock(
         Properties.of().ignitedByLava().instrument(NoteBlockInstrument.BASS).sound(SoundType.WOOD).strength(1.0F, 10.0F).requiresCorrectToolForDrops(),
         null,
         false,
         15
      )
   );
   public static final RegistryEntry<Block> PLANKING_3 = REGISTRY.register(
      "planking_3",
      () -> new DecoBlock(
         Properties.of().ignitedByLava().instrument(NoteBlockInstrument.BASS).sound(SoundType.WOOD).strength(1.0F, 10.0F).requiresCorrectToolForDrops(),
         null,
         false,
         15
      )
   );
   public static final RegistryEntry<Block> PLANKING_32 = REGISTRY.register(
      "planking_32",
      () -> new FacingDecoBlock(
         Properties.of().ignitedByLava().instrument(NoteBlockInstrument.BASS).sound(SoundType.WOOD).strength(1.0F, 10.0F).requiresCorrectToolForDrops(),
         null,
         false,
         15
      )
   );
   public static final RegistryEntry<Block> PLANKING_4 = REGISTRY.register(
      "planking_4",
      () -> new DecoBlock(
         Properties.of().ignitedByLava().instrument(NoteBlockInstrument.BASS).sound(SoundType.WOOD).strength(1.0F, 10.0F).requiresCorrectToolForDrops(),
         null,
         false,
         15
      )
   );
   public static final RegistryEntry<Block> PLANKING_42 = REGISTRY.register(
      "planking_42",
      () -> new FacingDecoBlock(
         Properties.of().ignitedByLava().instrument(NoteBlockInstrument.BASS).sound(SoundType.WOOD).strength(1.0F, 10.0F).requiresCorrectToolForDrops(),
         null,
         false,
         15
      )
   );
   public static final RegistryEntry<Block> PLANKING_5 = REGISTRY.register(
      "planking_5",
      () -> new DecoBlock(
         Properties.of().ignitedByLava().instrument(NoteBlockInstrument.BASS).sound(SoundType.WOOD).strength(1.0F, 10.0F).requiresCorrectToolForDrops(),
         null,
         false,
         15
      )
   );
   public static final RegistryEntry<Block> PLANKING_52 = REGISTRY.register(
      "planking_52",
      () -> new FacingDecoBlock(
         Properties.of().ignitedByLava().instrument(NoteBlockInstrument.BASS).sound(SoundType.WOOD).strength(1.0F, 10.0F).requiresCorrectToolForDrops(),
         null,
         false,
         15
      )
   );
   public static final RegistryEntry<Block> PLANKING_6 = REGISTRY.register(
      "planking_6",
      () -> new DecoBlock(
         Properties.of().ignitedByLava().instrument(NoteBlockInstrument.BASS).sound(SoundType.WOOD).strength(1.0F, 10.0F).requiresCorrectToolForDrops(),
         null,
         false,
         15
      )
   );
   public static final RegistryEntry<Block> PLANKING_62 = REGISTRY.register(
      "planking_62",
      () -> new FacingDecoBlock(
         Properties.of().ignitedByLava().instrument(NoteBlockInstrument.BASS).sound(SoundType.WOOD).strength(1.0F, 10.0F).requiresCorrectToolForDrops(),
         null,
         false,
         15
      )
   );
   public static final RegistryEntry<Block> PLANKING_0_A = REGISTRY.register(
      "planking_0_a",
      () -> new FacingDecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> PLANKING_0_B = REGISTRY.register(
      "planking_0_b",
      () -> new FacingDecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> PLANKING_0_C = REGISTRY.register(
      "planking_0_c",
      () -> new FacingDecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> PLANKING_0_D = REGISTRY.register(
      "planking_0_d",
      () -> new FacingDecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> PLANKING_0_E = REGISTRY.register(
      "planking_0_e",
      () -> new FacingDecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> PLANKING_0_F = REGISTRY.register(
      "planking_0_f",
      () -> new FacingDecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> PLANKING_0_G = REGISTRY.register(
      "planking_0_g",
      () -> new FacingDecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> PLANKING_1_A = REGISTRY.register(
      "planking_1_a",
      () -> new FacingDecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> PLANKING_1_B = REGISTRY.register(
      "planking_1_b",
      () -> new FacingDecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> PLANKING_1_C = REGISTRY.register(
      "planking_1_c",
      () -> new FacingDecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> PLANKING_1_D = REGISTRY.register(
      "planking_1_d",
      () -> new FacingDecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> PLANKING_1_E = REGISTRY.register(
      "planking_1_e",
      () -> new FacingDecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> PLANKING_1_F = REGISTRY.register(
      "planking_1_f",
      () -> new FacingDecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> PLANKING_G = REGISTRY.register(
      "planking_g",
      () -> new FacingDecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> PLANKING_2_A = REGISTRY.register(
      "planking_2_a",
      () -> new FacingDecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> PLANKING_2_B = REGISTRY.register(
      "planking_2_b",
      () -> new FacingDecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> PLANKING_2_C = REGISTRY.register(
      "planking_2_c",
      () -> new FacingDecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> PLANKING_2_D = REGISTRY.register(
      "planking_2_d",
      () -> new FacingDecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> PLANKING_2_E = REGISTRY.register(
      "planking_2_e",
      () -> new FacingDecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> PLANKING_2_F = REGISTRY.register(
      "planking_2_f",
      () -> new FacingDecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> PLANKING_2_G = REGISTRY.register(
      "planking_2_g",
      () -> new FacingDecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> PLANKING_3_A = REGISTRY.register(
      "planking_3_a",
      () -> new FacingDecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> PLANKING_3_B = REGISTRY.register(
      "planking_3_b",
      () -> new FacingDecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> PLANKING_3_C = REGISTRY.register(
      "planking_3_c",
      () -> new FacingDecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> PLANKING_3_D = REGISTRY.register(
      "planking_3_d",
      () -> new FacingDecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> PLANKING_3_E = REGISTRY.register(
      "planking_3_e",
      () -> new FacingDecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> PLANKING_3_F = REGISTRY.register(
      "planking_3_f",
      () -> new FacingDecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> PLANKING_3_G = REGISTRY.register(
      "planking_3_g",
      () -> new FacingDecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> ALPHA_BEAR = REGISTRY.register(
      "alpha_bear",
      () -> new SoundOnUseBlock(
         Properties.of().ignitedByLava().sound(SoundType.WOOL).strength(1.0F, 10.0F).noCollission().noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         dirShape(
            box(3.0, 0.0, 3.0, 13.0, 11.0, 9.0),
            box(7.0, 0.0, 3.0, 13.0, 11.0, 13.0),
            box(3.0, 0.0, 7.0, 13.0, 11.0, 13.0),
            box(3.0, 0.0, 3.0, 9.0, 11.0, 13.0)
         ),
         true,
         0,
         false,
         DoomsdayDecorationModSounds.ROBLOX
      )
   );
   public static final RegistryEntry<Block> PLANKING_4_A = REGISTRY.register(
      "planking_4_a",
      () -> new FacingDecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> PLANKING_4_B = REGISTRY.register(
      "planking_4_b",
      () -> new FacingDecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> PLANKING_4_C = REGISTRY.register(
      "planking_4_c",
      () -> new FacingDecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> PLANKING_4_D = REGISTRY.register(
      "planking_4_d",
      () -> new FacingDecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> PLANKING_4_E = REGISTRY.register(
      "planking_4_e",
      () -> new FacingDecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> PLANKING_4_F = REGISTRY.register(
      "planking_4_f",
      () -> new FacingDecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> PLANKING_4_G = REGISTRY.register(
      "planking_4_g",
      () -> new FacingDecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> PLANKING_5_A = REGISTRY.register(
      "planking_5_a",
      () -> new FacingDecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> PLANKING_5_B = REGISTRY.register(
      "planking_5_b",
      () -> new FacingDecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> PLANKING_5_C = REGISTRY.register(
      "planking_5_c",
      () -> new FacingDecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> PLANKING_5_D = REGISTRY.register(
      "planking_5_d",
      () -> new FacingDecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> PLANKING_5_E = REGISTRY.register(
      "planking_5_e",
      () -> new FacingDecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> PLANKING_5_F = REGISTRY.register(
      "planking_5_f",
      () -> new FacingDecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> PLANKING_5_G = REGISTRY.register(
      "planking_5_g",
      () -> new FacingDecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> PLANKING_6_A = REGISTRY.register(
      "planking_6_a",
      () -> new FacingDecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> PLANKING_6_B = REGISTRY.register(
      "planking_6_b",
      () -> new FacingDecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> PLANKING_6_C = REGISTRY.register(
      "planking_6_c",
      () -> new FacingDecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> PLANKING_6_D = REGISTRY.register(
      "planking_6_d",
      () -> new FacingDecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> PLANKING_6_E = REGISTRY.register(
      "planking_6_e",
      () -> new FacingDecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> PLANKING_6_F = REGISTRY.register(
      "planking_6_f",
      () -> new FacingDecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> PLANKING_6_G = REGISTRY.register(
      "planking_6_g",
      () -> new FacingDecoBlock(
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops(), null, false, 15
      )
   );
   public static final RegistryEntry<Block> DISCARD_REDVAN_1 = REGISTRY.register(
      "discard_redvan_1",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.VAN_FRONT,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARD_REDVAN_2 = REGISTRY.register(
      "discard_redvan_2",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.VAN_REAR,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARD_BLUEVAN_1 = REGISTRY.register(
      "discard_bluevan_1",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.VAN_FRONT,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARD_BLUEVAN_2 = REGISTRY.register(
      "discard_bluevan_2",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.VAN_REAR,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDGREENVAN_1 = REGISTRY.register(
      "discardgreenvan_1",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.VAN_FRONT,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDGREENVAN_2 = REGISTRY.register(
      "discardgreenvan_2",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.VAN_REAR,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDGREYVAN_1 = REGISTRY.register(
      "discardgreyvan_1",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.VAN_FRONT,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDGREYVAN_2 = REGISTRY.register(
      "discardgreyvan_2",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.VAN_REAR,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDBLACKVAN_1 = REGISTRY.register(
      "discardblackvan_1",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.VAN_FRONT,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDBLACKVAN_2 = REGISTRY.register(
      "discardblackvan_2",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.VAN_REAR,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDYELLOWVAN_1 = REGISTRY.register(
      "discardyellowvan_1",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.VAN_FRONT,
         true,
         0,
         false
      )
   );
   public static final RegistryEntry<Block> DISCARDYELLOWVAN_2 = REGISTRY.register(
      "discardyellowvan_2",
      () -> new VehicleDecoBlock(
         Properties.of().sound(SoundType.METAL).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false),
         DoomsdayDecorationModBlocks.VehicleProfiles.VAN_REAR,
         true,
         0,
         false
      )
   );

   private static VoxelShape box(double x1, double y1, double z1, double x2, double y2, double z2) {
      return Shapes.box(x1 / 16.0, y1 / 16.0, z1 / 16.0, x2 / 16.0, y2 / 16.0, z2 / 16.0);
   }

   private static ShapeProvider dirShape(VoxelShape north, VoxelShape east, VoxelShape south, VoxelShape west) {
      return facing -> {
         return switch (facing) {
            case EAST -> east;
            case SOUTH -> south;
            case WEST -> west;
            default -> north;
         };
      };
   }

   private static ShapeProvider dirShape6(VoxelShape north, VoxelShape east, VoxelShape south, VoxelShape west, VoxelShape up, VoxelShape down) {
      return facing -> {
         return switch (facing) {
            case EAST -> east;
            case SOUTH -> south;
            case WEST -> west;
            case UP -> up;
            case DOWN -> down;
            default -> north;
         };
      };
   }

   private static ShapeProvider single(VoxelShape shape) {
      return facing -> shape;
   }

   private static VehicleDecoBlock remainsBlock(String modelName) {
      return new VehicleDecoBlock(
         Properties.of().sound(SoundType.SNOW).strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((state, reader, pos) -> false),
         simplifiedModelElementsShape(modelName, 3),
         true,
         0,
         false
      );
   }

   private static ShapeProvider frontModelShape(double[]... boxes) {
      double[][] split = new double[boxes.length * 2][];
      int count = 0;

      for (double[] b : boxes) {
         if (b[1] < 16.0) {
            split[count++] = new double[]{b[0], b[1], b[2], b[3], Math.min(b[4], 16.0), b[5]};
         }

         if (b[4] > 16.0) {
            double z1 = Math.max(b[2], 16.0);
            double z2 = Math.min(b[5], 32.0);
            if (z1 < z2) {
               split[count++] = new double[]{b[0], Math.max(b[1], 16.0), z1, b[3], b[4], z2};
            }
         }
      }

      return modelShape(Arrays.copyOf(split, count));
   }

   private static ShapeProvider pickupModelShape() {
      return modelShape(
         new double[]{-12.54, 0.0, 1.1, 28.54, 6.0, 16.94},
         new double[]{-13.0, 6.0, 0.0, 29.0, 7.0, 32.0},
         new double[]{-13.0, 7.0, -16.0, 29.0, 12.0, 0.0},
         new double[]{-4.0, 7.0, 0.0, 20.0, 12.0, 18.0},
         new double[]{-13.0, 7.0, 18.0, 29.0, 12.0, 32.0},
         new double[]{-11.0, 12.0, -14.0, 27.0, 12.25, 27.93},
         new double[]{-13.0, 12.0, -14.0, -11.0, 20.0, 27.93},
         new double[]{27.0, 12.0, -14.0, 29.0, 20.0, 27.93},
         new double[]{-11.0, 12.0, -14.0, 27.0, 20.0, -12.0},
         new double[]{-11.0, 12.0, -4.0, -3.0, 17.0, 22.0},
         new double[]{19.0, 12.0, -4.0, 27.0, 17.0, 22.0},
         new double[]{-11.0, 12.0, 27.93, 27.0, 32.0, 32.0}
      );
   }

   private static ShapeProvider simplifiedModelElementsShape(String modelName, int maximumBoxes) {
      String path = "/assets/doomsday_decoration/models/custom/" + modelName + ".json";

      try (InputStream stream = DoomsdayDecorationModBlocks.class.getResourceAsStream(path)) {
         if (stream == null) {
            throw new IllegalArgumentException("Missing decoration model resource " + path);
         }

         JsonObject root = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
         JsonArray elements = root.getAsJsonArray("elements");
         List<double[]> boxes = new ArrayList<>(elements.size());

         for (int i = 0; i < elements.size(); i++) {
            JsonObject element = elements.get(i).getAsJsonObject();
            double[] from = vector(element.getAsJsonArray("from"));
            double[] to = vector(element.getAsJsonArray("to"));
            if (!(Math.abs(to[0] - from[0]) < 1.0E-6) && !(Math.abs(to[1] - from[1]) < 1.0E-6) && !(Math.abs(to[2] - from[2]) < 1.0E-6)) {
               double[] bounds = element.has("rotation")
                  ? rotatedElementBounds(from, to, element.getAsJsonObject("rotation"))
                  : new double[]{from[0], from[1], from[2], to[0], to[1], to[2]};
               ensureCollisionThickness(bounds, 0.125);
               boxes.add(bounds);
            }
         }

         if (boxes.isEmpty()) {
            return modelShape(new double[]{0.0, 0.0, 0.0, 16.0, 16.0, 16.0});
         }

         while (boxes.size() > maximumBoxes) {
            int bestLeft = 0;
            int bestRight = 1;
            double bestCost = Double.POSITIVE_INFINITY;

            for (int left = 0; left < boxes.size() - 1; left++) {
               for (int right = left + 1; right < boxes.size(); right++) {
                  double[] merged = mergedBounds(boxes.get(left), boxes.get(right));
                  double cost = boxVolume(merged) - boxVolume(boxes.get(left)) - boxVolume(boxes.get(right));
                  if (cost < bestCost) {
                     bestCost = cost;
                     bestLeft = left;
                     bestRight = right;
                  }
               }
            }

            boxes.set(bestLeft, mergedBounds(boxes.get(bestLeft), boxes.get(bestRight)));
            boxes.remove(bestRight);
         }

         return modelShape(boxes.toArray(double[][]::new));
      } catch (IOException exception) {
         throw new IllegalStateException("Unable to read decoration model " + path, exception);
      }
   }

   private static double[] mergedBounds(double[] left, double[] right) {
      return new double[]{
         Math.min(left[0], right[0]),
         Math.min(left[1], right[1]),
         Math.min(left[2], right[2]),
         Math.max(left[3], right[3]),
         Math.max(left[4], right[4]),
         Math.max(left[5], right[5])
      };
   }

   private static ShapeProvider modelElementsShape(String modelName) {
      return modelElementsShape(modelName, 12, 0.0);
   }

   private static ShapeProvider modelElementsShape(String modelName, int maximumBoxes) {
      return modelElementsShape(modelName, maximumBoxes, 0.0);
   }

   private static ShapeProvider modelElementsShape(String modelName, int maximumBoxes, double yOffset) {
      String path = "/assets/doomsday_decoration/models/custom/" + modelName + ".json";

      try (InputStream stream = DoomsdayDecorationModBlocks.class.getResourceAsStream(path)) {
         if (stream == null) {
            throw new IllegalArgumentException("Missing vehicle model resource " + path);
         }

         JsonObject root = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
         JsonArray elements = root.getAsJsonArray("elements");
         List<double[]> boxes = new ArrayList<>(elements.size());

         for (int i = 0; i < elements.size(); i++) {
            JsonObject element = elements.get(i).getAsJsonObject();
            double[] from = vector(element.getAsJsonArray("from"));
            double[] to = vector(element.getAsJsonArray("to"));
            double[] bounds = element.has("rotation")
               ? rotatedElementBounds(from, to, element.getAsJsonObject("rotation"))
               : new double[]{from[0], from[1], from[2], to[0], to[1], to[2]};
            bounds[1] += yOffset;
            bounds[4] += yOffset;
            ensureCollisionThickness(bounds, 0.125);
            boxes.add(bounds);
         }

         if (boxes.size() > maximumBoxes) {
            boxes.sort((left, right) -> Double.compare(boxVolume(right), boxVolume(left)));
            boxes = new ArrayList<>(boxes.subList(0, maximumBoxes));
         }

         return modelShape(boxes.toArray(double[][]::new));
      } catch (IOException exception) {
         throw new IllegalStateException("Unable to read vehicle model " + path, exception);
      }
   }

   private static double boxVolume(double[] box) {
      return Math.max(0.0, box[3] - box[0]) * Math.max(0.0, box[4] - box[1]) * Math.max(0.0, box[5] - box[2]);
   }

   private static double[] vector(JsonArray array) {
      return new double[]{array.get(0).getAsDouble(), array.get(1).getAsDouble(), array.get(2).getAsDouble()};
   }

   private static double[] rotatedElementBounds(double[] from, double[] to, JsonObject rotation) {
      double angle = Math.toRadians(rotation.get("angle").getAsDouble());
      if (Math.abs(angle) < 1.0E-9) {
         return new double[]{from[0], from[1], from[2], to[0], to[1], to[2]};
      }

      double[] origin = vector(rotation.getAsJsonArray("origin"));
      char axis = rotation.get("axis").getAsString().charAt(0);
      double rescale = rotation.has("rescale") && rotation.get("rescale").getAsBoolean() ? 1.0 / Math.cos(Math.abs(angle)) : 1.0;
      double[] result = new double[]{
         Double.POSITIVE_INFINITY,
         Double.POSITIVE_INFINITY,
         Double.POSITIVE_INFINITY,
         Double.NEGATIVE_INFINITY,
         Double.NEGATIVE_INFINITY,
         Double.NEGATIVE_INFINITY
      };

      for (int corner = 0; corner < 8; corner++) {
         double x = ((corner & 1) == 0 ? from[0] : to[0]) - origin[0];
         double y = ((corner & 2) == 0 ? from[1] : to[1]) - origin[1];
         double z = ((corner & 4) == 0 ? from[2] : to[2]) - origin[2];
         double cos = Math.cos(angle);
         double sin = Math.sin(angle);
         double rx = x;
         double ry = y;
         double rz = z;
         switch (axis) {
            case 'x':
               ry = y * cos - z * sin;
               rz = y * sin + z * cos;
               ry *= rescale;
               rz *= rescale;
               break;
            case 'y':
               rx = x * cos + z * sin;
               rz = -x * sin + z * cos;
               rx *= rescale;
               rz *= rescale;
               break;
            case 'z':
               rx = x * cos - y * sin;
               ry = x * sin + y * cos;
               rx *= rescale;
               ry *= rescale;
               break;
            default:
               throw new IllegalArgumentException("Unknown model rotation axis " + axis);
         }

         rx += origin[0];
         ry += origin[1];
         rz += origin[2];
         result[0] = Math.min(result[0], rx);
         result[1] = Math.min(result[1], ry);
         result[2] = Math.min(result[2], rz);
         result[3] = Math.max(result[3], rx);
         result[4] = Math.max(result[4], ry);
         result[5] = Math.max(result[5], rz);
      }

      return result;
   }

   private static void ensureCollisionThickness(double[] bounds, double minimum) {
      for (int axis = 0; axis < 3; axis++) {
         double size = bounds[axis + 3] - bounds[axis];
         if (size < minimum) {
            double expansion = (minimum - size) / 2.0;
            bounds[axis] -= expansion;
            bounds[axis + 3] = bounds[axis + 3] + expansion;
         }
      }
   }

   private static ShapeProvider modelShape(double[]... boxes) {
      VoxelShape[] dirs = new VoxelShape[4];

      for (int q = 0; q < 4; q++) {
         VoxelShape sh = Shapes.empty();

         for (double[] b : boxes) {
            double x1 = b[0];
            double y1 = b[1];
            double z1 = b[2];
            double x2 = b[3];
            double y2 = b[4];
            double z2 = b[5];

            for (int r = 0; r < q; r++) {
               double nx1 = 16.0 - z1;
               double nz1 = x1;
               double nx2 = 16.0 - z2;
               double nz2 = x2;
               x1 = nx1;
               z1 = nz1;
               x2 = nx2;
               z2 = nz2;
            }

            sh = Shapes.or(sh, box(Math.min(x1, x2), y1, Math.min(z1, z2), Math.max(x1, x2), y2, Math.max(z1, z2)));
         }

         dirs[q] = sh;
      }

      return dirShape(dirs[0], dirs[1], dirs[2], dirs[3]);
   }

   private static final class VehicleProfiles {
      private static final ShapeProvider SEDAN_FRONT = DoomsdayDecorationModBlocks.frontModelShape(
         new double[]{-12.04, 0.0, -4.08, 28.04, 4.0, 18.32},
         new double[]{-13.0, 4.0, -6.0, 29.0, 5.0, 32.0},
         new double[]{-13.0, 5.0, -16.0, 29.0, 17.0, 32.0},
         new double[]{-11.0, 17.0, -2.75, 27.0, 30.0, 32.0}
      );
      private static final ShapeProvider SEDAN_REAR = DoomsdayDecorationModBlocks.modelShape(
         new double[]{-12.04, 0.0, -4.08, 28.04, 4.0, 18.32},
         new double[]{-13.0, 4.0, -6.0, 29.0, 5.0, 32.0},
         new double[]{-13.0, 5.0, -16.0, 29.0, 17.0, 32.0},
         new double[]{-11.0, 17.0, -2.75, 27.0, 30.0, 32.0}
      );
      private static final ShapeProvider STATION_WAGON = DoomsdayDecorationModBlocks.modelShape(
         new double[]{-12.04, 0.0, 3.92, 28.04, 4.0, 18.32},
         new double[]{-13.0, 4.0, -16.0, 29.0, 8.0, 32.0},
         new double[]{-13.0, 8.0, -13.0, 29.0, 30.0, 32.0}
      );
      private static final ShapeProvider POLICE_1 = DoomsdayDecorationModBlocks.modelElementsShape("police_car1");
      private static final ShapeProvider POLICE_2 = DoomsdayDecorationModBlocks.modelElementsShape("police_car2");
      private static final ShapeProvider POLICE_3 = DoomsdayDecorationModBlocks.modelElementsShape("police_car3");
      private static final ShapeProvider POLICE_4 = DoomsdayDecorationModBlocks.modelElementsShape("police_car4");
      private static final ShapeProvider JEEP_FRONT = DoomsdayDecorationModBlocks.frontModelShape(
         new double[]{-12.54, 0.0, -6.89, 28.54, 6.0, 20.9},
         new double[]{-13.0, 6.0, -8.0, 29.0, 7.0, 32.0},
         new double[]{-13.0, 7.0, -16.0, 29.0, 11.0, 32.0},
         new double[]{-13.0, 11.0, -13.0, 29.0, 12.91, 32.0},
         new double[]{-13.0, 12.91, -15.35, 29.0, 32.0, 32.0}
      );
      private static final ShapeProvider JEEP_REAR = DoomsdayDecorationModBlocks.modelElementsShape("white_jeep2");
      private static final ShapeProvider PICKUP = DoomsdayDecorationModBlocks.pickupModelShape();
      private static final ShapeProvider TAXI_FRONT = DoomsdayDecorationModBlocks.frontModelShape(
         new double[]{-12.04, 0.0, -4.08, 28.04, 4.0, 18.32},
         new double[]{-13.0, 4.0, -6.0, 29.0, 5.0, 32.0},
         new double[]{-13.0, 5.0, -16.0, 29.0, 17.0, 32.0},
         new double[]{-11.0, 17.0, -2.75, 27.0, 30.0, 33.33},
         new double[]{1.0, 30.0, 26.19, 15.0, 33.04, 33.33}
      );
      private static final ShapeProvider TAXI_REAR = DoomsdayDecorationModBlocks.modelShape(
         new double[]{-12.04, 0.0, -4.08, 28.04, 4.0, 18.32},
         new double[]{-13.0, 4.0, -6.0, 29.0, 5.0, 32.0},
         new double[]{-13.0, 5.0, -16.0, 29.0, 17.0, 32.0},
         new double[]{-11.0, 17.0, -2.75, 27.0, 30.0, 33.33},
         new double[]{1.0, 30.0, 26.19, 15.0, 33.04, 33.33}
      );
      private static final ShapeProvider VAN_FRONT = DoomsdayDecorationModBlocks.modelElementsShape("white_van1");
      private static final ShapeProvider VAN_REAR = DoomsdayDecorationModBlocks.modelShape(
         new double[]{-11.85, 0.0, -9.08, 27.85, 4.0, 14.32},
         new double[]{-13.0, 4.0, -10.0, 29.0, 5.0, 32.0},
         new double[]{-13.0, 5.0, -16.0, 29.0, 20.0, 32.0},
         new double[]{-11.0, 20.0, -13.98, 27.0, 32.0, 32.0}
      );
      private static final ShapeProvider AMBULANCE_FRONT = DoomsdayDecorationModBlocks.modelElementsShape("ambulance1");
      private static final ShapeProvider AMBULANCE_MIDDLE = DoomsdayDecorationModBlocks.modelElementsShape("ambulance2", 12);
      private static final ShapeProvider AMBULANCE_REAR = DoomsdayDecorationModBlocks.modelElementsShape("ambulance3", 12);
      private static final ShapeProvider FORKLIFT = DoomsdayDecorationModBlocks.modelShape(
         new double[]{-2.82, 0.0, -2.16, 18.82, 2.0, 30.33},
         new double[]{2.0, 2.0, -16.0, 14.0, 3.0, -2.0},
         new double[]{-2.82, 3.0, -2.16, 18.82, 4.0, 30.33},
         new double[]{-3.0, 4.0, 1.0, 19.0, 10.0, 32.0},
         new double[]{-3.0, 10.0, -3.0, 19.0, 12.0, 32.0},
         new double[]{-3.0, 12.0, 3.0, 19.0, 15.0, 32.0},
         new double[]{-1.0, 15.0, 3.0, 17.0, 16.0, 24.0},
         new double[]{-1.0, 16.0, 3.0, 17.0, 18.49, 7.0},
         new double[]{-2.0, 18.49, -1.0, 18.0, 30.0, 26.0},
         new double[]{0.0, 30.0, 9.0, 16.0, 31.0, 26.0},
         new double[]{0.0, 31.0, -1.0, 16.0, 32.0, 26.0}
      );
      private static final ShapeProvider SHOPPING_CART = DoomsdayDecorationModBlocks.modelShape(
         new double[]{0.75, 0.0, -4.5, 15.25, 3.5, 13.63},
         new double[]{0.75, 3.5, -6.0, 15.25, 4.56, 16.0},
         new double[]{1.0, 4.56, 5.35, 15.0, 8.66, 16.0},
         new double[]{0.0, 19.33, 16.36, 16.0, 20.33, 17.36}
      );
      private static final ShapeProvider HAND_CART = DoomsdayDecorationModBlocks.modelShape(
         new double[]{0.0, 0.0, -3.0, 16.0, 3.0, 19.0},
         new double[]{-2.0, 4.0, -6.0, 18.0, 5.0, 22.0},
         new double[]{-1.0, 5.0, -2.75, 17.0, 15.0, 21.0},
         new double[]{0.0, 15.0, -3.0, 16.0, 16.0, 17.0},
         new double[]{-1.0, 16.0, 17.0, 17.0, 18.0, 22.45},
         new double[]{0.0, 18.0, 21.0, 16.0, 20.0, 23.0}
      );
      private static final ShapeProvider MOTORCYCLE = DoomsdayDecorationModBlocks.modelShape(
         new double[]{3.0, 0.0, -12.1, 13.0, 13.0, -3.5},
         new double[]{3.0, 0.0, 17.0, 13.0, 13.0, 26.6},
         new double[]{5.0, 4.5, -3.5, 11.0, 12.0, 17.0},
         new double[]{4.5, 11.0, 1.5, 11.5, 16.5, 16.0},
         new double[]{5.0, 16.5, 14.0, 11.0, 19.0, 20.0},
         new double[]{3.0, 9.0, -7.5, 13.0, 15.5, 1.5}
      );
      private static final ShapeProvider HUMMER_1 = DoomsdayDecorationModBlocks.modelElementsShape("hummer_collision_box1", 12);
      private static final ShapeProvider HUMMER_2 = DoomsdayDecorationModBlocks.modelElementsShape("hummer_collision_box2", 12);
      private static final ShapeProvider HUMMER_3 = DoomsdayDecorationModBlocks.modelElementsShape("hummer_collision_box3", 12);
      private static final ShapeProvider HUMMER_4 = DoomsdayDecorationModBlocks.modelShape(
         new double[]{-16.0, -7.0, -16.0, 32.0, 24.0, 22.0}, new double[]{-16.0, 3.0, 22.0, 32.0, 20.25, 32.0}, new double[]{-2.0, -5.0, 18.0, 18.0, 3.0, 32.0}
      );
      private static final ShapeProvider HUMMER_5 = DoomsdayDecorationModBlocks.modelShape(
         new double[]{-16.0, -4.0, -1.6, 32.0, 20.4, 19.5},
         new double[]{-16.0, -16.0, -10.7, -7.0, 2.3, 7.4},
         new double[]{23.0, -16.0, -10.7, 32.0, 2.3, 7.4},
         new double[]{3.0, 1.0, 18.0, 13.0, 19.3, 26.3}
      );
      private static final ShapeProvider HUMMER_6 = DoomsdayDecorationModBlocks.modelElementsShape("hummer_collision_box6", 12);
      private static final ShapeProvider HUMMER_7 = DoomsdayDecorationModBlocks.modelElementsShape("hummer_collision_box7", 12);
      private static final ShapeProvider HUMMER_8 = DoomsdayDecorationModBlocks.modelElementsShape("hummer_collision_box8", 12);
      private static final ShapeProvider HUMMER_9 = DoomsdayDecorationModBlocks.modelElementsShape("hummer_collision_box9", 12);
      private static final ShapeProvider AIRDROP = DoomsdayDecorationModBlocks.modelElementsShape("airdrop", 12);
      private static final ShapeProvider WOODEN_PALLETS = DoomsdayDecorationModBlocks.modelShape(new double[]{-5.0, 0.0, -4.0, 21.0, 16.0, 20.0});
      private static final ShapeProvider SANDBAG_1 = DoomsdayDecorationModBlocks.modelElementsShape("sandbag");
      private static final ShapeProvider SANDBAG_3 = DoomsdayDecorationModBlocks.modelElementsShape("sandbag3");
      private static final ShapeProvider SANDBAG_4 = DoomsdayDecorationModBlocks.modelElementsShape("sandbag4");
      private static final ShapeProvider SANDBAG_5 = DoomsdayDecorationModBlocks.modelElementsShape("sandbag5");
      private static final ShapeProvider VENDING_MACHINE = DoomsdayDecorationModBlocks.modelShape(new double[]{-4.0, -16.0, 0.0, 20.0, 24.0, 16.0});
      private static final ShapeProvider WC = DoomsdayDecorationModBlocks.modelElementsShape("wc");
      private static final ShapeProvider TRASHCAN_4 = DoomsdayDecorationModBlocks.modelShape(
         new double[]{2.0, 0.0, 0.0, 30.0, 16.0, 16.0}, new double[]{2.0, 12.5, -1.375, 30.0, 23.0, 16.375}
      );
      private static final ShapeProvider MOUNTED_GUN = DoomsdayDecorationModBlocks.modelShape(
         new double[]{6.65, 9.5, 4.15, 9.35, 11.0, 6.85},
         new double[]{6.4, 11.0, 1.22, 9.6, 14.3, 12.94},
         new double[]{-2.36, 14.3, 1.22, 9.8, 17.65, 18.4},
         new double[]{-2.36, 17.65, 0.4, 9.8, 18.79, 18.4},
         new double[]{-2.36, 18.79, 0.4, 12.05, 20.9, 18.4}
      );
   }
}

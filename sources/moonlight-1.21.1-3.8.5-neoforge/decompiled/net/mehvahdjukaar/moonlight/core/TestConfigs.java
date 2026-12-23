package net.mehvahdjukaar.moonlight.core;

import com.google.gson.JsonObject;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.time.LocalTime;
import java.time.MonthDay;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;
import net.mehvahdjukaar.codecui.Schema;
import net.mehvahdjukaar.codecui.SchemaCodec;
import net.mehvahdjukaar.codecui.SchemaCodecs;
import net.mehvahdjukaar.codecui.SchemaMapCodec;
import net.mehvahdjukaar.codecui.SchemaRecord;
import net.mehvahdjukaar.codecui.Schema.DispatchedMapOf;
import net.mehvahdjukaar.codecui.Schema.Ref;
import net.mehvahdjukaar.codecui.Schema.Str;
import net.mehvahdjukaar.moonlight.api.platform.configs.ConfigBuilder;
import net.mehvahdjukaar.moonlight.api.platform.configs.ConfigType;
import net.mehvahdjukaar.moonlight.api.util.math.ColorUtils;
import net.mehvahdjukaar.moonlight.api.util.math.Range;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

public class TestConfigs {
   private static final SchemaCodec<TestConfigs.Nested> NESTED_SCHEMA = SchemaRecord.create(
      TestConfigs.Nested.class,
      i -> i.group(
            i.field("x", SchemaCodecs.intRange(-16, 16), TestConfigs.Nested::x),
            i.field("weight", SchemaCodecs.doubleRange(0.0, 1.0), TestConfigs.Nested::weight),
            i.field("speed", SchemaCodecs.floatRange(0.0F, 10.0F), TestConfigs.Nested::speed)
         )
         .apply(i, TestConfigs.Nested::new)
   );
   private static final SchemaCodec<TestConfigs.Circle> CIRCLE_SCHEMA = SchemaRecord.create(
      TestConfigs.Circle.class,
      i -> i.group(i.field("radius", SchemaCodecs.doubleRange(0.0, 64.0), TestConfigs.Circle::radius)).apply(i, TestConfigs.Circle::new)
   );
   private static final SchemaCodec<TestConfigs.Box> BOX_SCHEMA = SchemaRecord.create(
      TestConfigs.Box.class,
      i -> i.group(
            i.field("width", SchemaCodecs.intRange(1, 64), TestConfigs.Box::width), i.field("height", SchemaCodecs.intRange(1, 64), TestConfigs.Box::height)
         )
         .apply(i, TestConfigs.Box::new)
   );
   private static final SchemaCodec<TestConfigs.Shape> SHAPE_SCHEMA = SchemaCodecs.dispatch(
      "type",
      TestConfigs.Shape::type,
      Map.of(
         "circle",
         SchemaMapCodec.of(MapCodec.assumeMapUnsafe(CIRCLE_SCHEMA), CIRCLE_SCHEMA.schema()),
         "box",
         SchemaMapCodec.of(MapCodec.assumeMapUnsafe(BOX_SCHEMA), BOX_SCHEMA.schema())
      )
   );
   private static final SchemaCodec<String> SLUG_SCHEMA = SchemaCodec.of(Codec.STRING, new Str(1, 12, Pattern.compile("[a-z_]+")));
   private static final SchemaCodec<Map<String, Object>> VALUE_BY_KEY_SCHEMA = SchemaCodec.of(
      Codec.dispatchedMap(Codec.STRING, key -> key.equals("count") ? Codec.INT : Codec.STRING),
      new DispatchedMapOf(Schema.str(), key -> (Schema)(key.equals("count") ? Schema.intRange(0, 64) : Schema.str()))
   );
   private static final Ref<TestConfigs.Tree> TREE_REF = new Ref();
   private static final SchemaCodec<TestConfigs.Tree> TREE_SCHEMA = SchemaCodec.of(
      Codec.recursive(
         "tree",
         self -> {
            SchemaCodec<TestConfigs.Tree> tree = SchemaRecord.create(
               TestConfigs.Tree.class,
               i -> i.group(
                     i.field("name", SchemaCodecs.STRING, TestConfigs.Tree::name),
                     i.field("children", SchemaCodecs.list(SchemaCodec.of(self, TREE_REF)), TestConfigs.Tree::children)
                  )
                  .apply(i, TestConfigs.Tree::new)
            );
            TREE_REF.bind(tree.schema());
            return tree;
         }
      ),
      TREE_REF
   );
   private static final SchemaCodec<TestConfigs.SchemaTest> SCHEMA_TEST = SchemaRecord.create(
      TestConfigs.SchemaTest.class,
      i -> i.group(
            i.field("slug", SLUG_SCHEMA, TestConfigs.SchemaTest::slug),
            i.field("enabled", SchemaCodecs.BOOL, TestConfigs.SchemaTest::enabled),
            i.field("level", SchemaCodecs.intRange(0, 100), TestConfigs.SchemaTest::level),
            i.field("ticks", SchemaCodecs.LONG, TestConfigs.SchemaTest::ticks),
            i.field(
               "facing", SchemaCodecs.enumeration(Direction.CODEC, List.of(Direction.values()), Direction::getSerializedName), TestConfigs.SchemaTest::facing
            ),
            i.field("color", SchemaCodecs.colorArgb(Codec.INT), TestConfigs.SchemaTest::color),
            i.field("tint", ColorUtils.RGB_CODEC, TestConfigs.SchemaTest::tint),
            i.field("item", SchemaCodecs.registryEntry(Registries.ITEM, BuiltInRegistries.ITEM.byNameCodec()), TestConfigs.SchemaTest::item),
            i.field("tag", SchemaCodecs.tag(Registries.ITEM), TestConfigs.SchemaTest::tag),
            i.optional("note", SchemaCodecs.STRING, "", TestConfigs.SchemaTest::note),
            i.optional("bonus", NESTED_SCHEMA, TestConfigs.SchemaTest::bonus),
            i.field("few_tags", SchemaCodecs.list(SchemaCodecs.STRING, 1, 4), TestConfigs.SchemaTest::fewTags),
            i.field("entries", SchemaCodecs.list(NESTED_SCHEMA), TestConfigs.SchemaTest::entries),
            i.field("by_name", SchemaCodecs.map(SchemaCodecs.STRING, NESTED_SCHEMA), TestConfigs.SchemaTest::byName),
            i.field("value_by_key", VALUE_BY_KEY_SCHEMA, TestConfigs.SchemaTest::valueByKey),
            i.field("pair", SchemaCodecs.pair(NESTED_SCHEMA, CIRCLE_SCHEMA), TestConfigs.SchemaTest::pair),
            i.field("shape", SHAPE_SCHEMA, TestConfigs.SchemaTest::shape),
            i.field("int_or_text", SchemaCodecs.either(SchemaCodecs.INT, SchemaCodecs.STRING), TestConfigs.SchemaTest::intOrText),
            i.field("tree", TREE_SCHEMA, TestConfigs.SchemaTest::tree),
            i.field("offset", Vec3.CODEC, TestConfigs.SchemaTest::offset)
         )
         .apply(i, TestConfigs.SchemaTest::new)
   );

   public static void init() {
      ConfigBuilder builder = ConfigBuilder.create(Moonlight.res("test"), ConfigType.COMMON);
      builder.push("test_category");
      builder.comment("dev only");
      builder.icon("minecraft:lever").image("minecraft:textures/gui/title/background/panorama_0.png").comment("feature toggle").feature("test_bool", true);
      builder.comment("plain bool, world reload").worldReload().define("test_plain_bool", true);
      builder.comment("int, game restart").gameRestart().define("test_int", 5, 0, 100);
      builder.comment("int slider").defineSlider("test_int_slider", 50, 0, 100);
      builder.comment("double").define("test_double", 2.0, 0.0, 22.0);
      builder.comment("double slider").defineSlider("test_double_slider", 0.5, 0.0, 1.0);
      builder.comment("percent").definePercentage("test_percent", 0.5);
      builder.comment("item").defineItem("test_item", ResourceLocation.parse("minecraft:diamond"));
      builder.comment("range").defineRange("test_range", Range.of(2.0, 8.0), 0.0, 10.0);
      builder.comment("vec3").defineVec3("test_vec3", new Vec3(0.5, 1.0, -0.5), -10.0, 10.0);
      builder.comment("vec3i").defineVec3i("test_vec3i", new Vec3i(1, 2, 3), -16, 16);
      builder.comment("date").defineDate("test_date", MonthDay.of(12, 25));
      builder.comment("time").defineTime("test_time", LocalTime.of(18, 30));
      builder.comment("enum").define("test_enum", Direction.NORTH);
      builder.comment("dropdown")
         .defineDropdown("test_dropdown", "medium", List.of("potato", "low", "medium", "high", "ultra", "extreme", "overkill", "ludicrous", "maximum"));
      builder.comment("string").define("test_string", "hello");
      builder.comment("regex").defineRegex("test_regex", "\\d+(foo|bar)?");
      builder.comment("color").defineColor("test_color", -43691);
      builder.define("test_after_comment", false);
      builder.comment("comment after define");
      builder.comment("string list").define("test_list", List.of("a", "b", "c"));
      builder.comment("item list")
         .defineItemList("test_item_list", List.of(ResourceLocation.parse("minecraft:diamond"), ResourceLocation.parse("minecraft:emerald")));
      JsonObject json = new JsonObject();
      json.addProperty("example", 42);
      json.addProperty("enabled", true);
      builder.comment("raw json").defineJson("test_json", json);
      builder.comment("bean").defineBean("test_bean", new TestConfigs.TestBean());
      builder.comment("schema form")
         .defineObject(
            "test_schema",
            () -> new TestConfigs.SchemaTest(
               "oak_log",
               true,
               5,
               72000L,
               Direction.NORTH,
               -43691,
               2783210,
               Items.DIAMOND,
               ItemTags.LOGS,
               "",
               Optional.empty(),
               List.of("alpha"),
               List.of(new TestConfigs.Nested(2, 0.25, 2.0F), new TestConfigs.Nested(3, 0.75, 4.0F)),
               Map.of("small", new TestConfigs.Nested(1, 0.1, 1.0F)),
               Map.of("count", 4, "label", "four"),
               Pair.of(new TestConfigs.Nested(1, 0.5, 1.0F), new TestConfigs.Circle(2.5)),
               new TestConfigs.Box(2, 3),
               Either.left(3),
               new TestConfigs.Tree("root", List.of(new TestConfigs.Tree("leaf", List.of()))),
               new Vec3(0.0, 1.0, 0.0)
            ),
            SCHEMA_TEST
         );
      builder.comment("schema list").defineObjectList("test_schema_list", () -> List.of(new TestConfigs.Nested(4, 0.5, 1.0F)), NESTED_SCHEMA);
      builder.icon("minecraft:oak_log").push("nested");
      builder.comment("nested float").define("nested_float", 0.5F, 0.0F, 1.0F);
      builder.pop();
      builder.icon("minecraft:redstone").pushFeature("test_feature", true);
      builder.comment("greys out with the feature").define("feature_speed", 1.0, 0.0, 10.0);
      builder.pushFeature("test_sub_feature", true);
      builder.comment("off when the parent is off").define("sub_power", 3, 0, 9);
      builder.pop();
      builder.pop();
      builder.pop();
      builder.build().forceLoad();
   }

   public record Box(int width, int height) implements TestConfigs.Shape {
      @Override
      public String type() {
         return "box";
      }
   }

   public record Circle(double radius) implements TestConfigs.Shape {
      @Override
      public String type() {
         return "circle";
      }
   }

   public record Nested(int x, double weight, float speed) {
   }

   public record SchemaTest(
      String slug,
      boolean enabled,
      int level,
      long ticks,
      Direction facing,
      int color,
      int tint,
      Item item,
      TagKey<Item> tag,
      String note,
      Optional<TestConfigs.Nested> bonus,
      List<String> fewTags,
      List<TestConfigs.Nested> entries,
      Map<String, TestConfigs.Nested> byName,
      Map<String, Object> valueByKey,
      Pair<TestConfigs.Nested, TestConfigs.Circle> pair,
      TestConfigs.Shape shape,
      Either<Integer, String> intOrText,
      TestConfigs.Tree tree,
      Vec3 offset
   ) {
   }

   public sealed interface Shape permits TestConfigs.Circle, TestConfigs.Box {
      String type();
   }

   public static class TestBean {
      public String name = "hello";
      public int count = 3;
      public boolean flag = true;
   }

   public record Tree(String name, List<TestConfigs.Tree> children) {
   }
}

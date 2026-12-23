package dev.rilith.swinginglanterns.client.ui.schema;

import dev.rilith.swinginglanterns.config.option.ConfigField;
import dev.rilith.swinginglanterns.config.option.ConfigFields;
import dev.rilith.swinginglanterns.config.preset.PresetFamily;
import dev.rilith.swinginglanterns.config.preset.Presets;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class SettingsSchema {
   public static final String ESSENTIALS = "essentials";
   public static final String MOVEMENT = "movement";
   public static final String PLAYERS = "players";
   public static final String SWING_ADVANCED = "advanced";
   public static final String WEATHER_AND_NIGHT = "weather";
   public static final String INDOORS = "indoors";
   public static final String FADES = "fades";
   public static final String PHYSICS = "physics";
   public static final String HITS = "hits";
   public static final String EXPLOSIONS = "physics_explosions";
   public static final String PENDULUM = "physics_pendulum";
   public static final String HITS_IN_DETAIL = "physics_hand";
   public static final String PHYSICS_TIMING = "physics_timing";
   public static final String SKY_CHECK = "sky_check";
   public static final String DIAGNOSTICS = "diagnostics";
   public static final String TIP = "tip";
   public static final String ADDON_STRIP = "addon_strip";
   public static final String ADDON_CARDS = "cards";
   public static final String KEY_TIP_PERFORMANCE = "gui.swinginglanterns.tip.performance";
   public static final List<String> FILE_ONLY_FIELDS = ConfigFields.FILE_ONLY_FIELD_NAMES;
   private static volatile SettingsSchema standard;
   private final SettingsSchema.Features features;
   private final List<OptionSpec> declared;
   private final Map<String, OptionSpec> byId;
   private final List<PageId> pages;
   private final Map<PageId, List<SectionSpec>> sections;
   private final List<OptionSpec> options;
   private final Map<PageId, List<OptionSpec>> homeOptions;
   private final Map<PageId, Integer> advancedCounts;
   private final EnableRule physicsRule;

   private SettingsSchema(SettingsSchema.Features features) {
      this.features = features;
      SettingsSchema.Rows rows = new SettingsSchema.Rows(features);
      this.declared = rows.all;
      Map<String, OptionSpec> ids = new LinkedHashMap<>();

      for (OptionSpec option : this.declared) {
         if (ids.put(option.id(), option) != null) {
            throw new IllegalStateException("Two rows share the id " + option.id());
         }
      }

      this.byId = Map.copyOf(ids);
      this.physicsRule = rows.physicsOn;
      Map<PageId, List<SectionSpec>> layout = new EnumMap<>(PageId.class);
      layout.put(PageId.QUICK, this.quickSetup(rows));
      layout.put(PageId.SWING, this.swing(rows));
      layout.put(PageId.WEATHER, this.weather(rows));
      if (features.physics()) {
         layout.put(PageId.PHYSICS, this.physics(rows));
      }

      layout.put(PageId.PERFORMANCE, this.performance(rows));
      layout.put(PageId.ADDONS, List.of(SectionSpec.block(PageId.ADDONS, "cards", SectionSpec.Kind.ADDON_CARDS)));
      this.pages = List.copyOf(layout.keySet());
      this.sections = Map.copyOf(layout);
      Set<OptionSpec> inOrder = new LinkedHashSet<>();
      Map<PageId, List<OptionSpec>> homes = new EnumMap<>(PageId.class);
      Map<PageId, Integer> advanced = new EnumMap<>(PageId.class);

      for (PageId page : this.pages) {
         List<OptionSpec> home = new ArrayList<>();
         int advancedCount = 0;

         for (SectionSpec section : layout.get(page)) {
            for (OptionSpec option : section.options()) {
               if (option.page() == page) {
                  inOrder.add(option);
                  home.add(option);
               }

               if (section.advanced()) {
                  advancedCount++;
               }
            }
         }

         homes.put(page, List.copyOf(home));
         advanced.put(page, advancedCount);
      }

      this.options = List.copyOf(inOrder);
      this.homeOptions = Map.copyOf(homes);
      this.advancedCounts = Map.copyOf(advanced);
   }

   public static SettingsSchema standard() {
      SettingsSchema schema = standard;
      if (schema == null) {
         synchronized (SettingsSchema.class) {
            schema = standard;
            if (schema == null) {
               schema = new SettingsSchema(SettingsSchema.Features.BUILD);
               standard = schema;
            }
         }
      }

      return schema;
   }

   public static SettingsSchema build(SettingsSchema.Features features) {
      return new SettingsSchema(features);
   }

   public SettingsSchema.Features features() {
      return this.features;
   }

   public List<PageId> pages() {
      return this.pages;
   }

   public boolean shows(PageId page) {
      return this.sections.containsKey(page);
   }

   public List<SectionSpec> sections(PageId page) {
      List<SectionSpec> list = this.sections.get(page);
      return list != null ? list : List.of();
   }

   public SectionSpec section(PageId page, String sectionId) {
      for (SectionSpec section : this.sections(page)) {
         if (section.id().equals(sectionId)) {
            return section;
         }
      }

      return null;
   }

   public SectionSpec homeSection(OptionSpec option) {
      return this.section(option.page(), option.sectionId());
   }

   public List<OptionSpec> options() {
      return this.options;
   }

   public List<OptionSpec> declaredOptions() {
      return this.declared;
   }

   public OptionSpec option(String id) {
      return this.byId.get(id);
   }

   public OptionSpec option(ConfigField field) {
      return this.byId.get(field.id());
   }

   public boolean shows(OptionSpec option) {
      return this.options.contains(option);
   }

   public List<OptionSpec> homeOptions(PageId page) {
      List<OptionSpec> list = this.homeOptions.get(page);
      return list != null ? list : List.of();
   }

   public List<OptionSpec> resetOptions(PageId page) {
      if (page == PageId.QUICK) {
         SectionSpec essentials = this.section(PageId.QUICK, "essentials");
         return essentials != null ? essentials.options() : List.of();
      } else {
         return this.homeOptions(page);
      }
   }

   public List<PresetFamily> resetFamilies(PageId page) {
      if (page != PageId.QUICK) {
         return List.of();
      }

      List<PresetFamily> families = new ArrayList<>();

      for (SectionSpec section : this.sections(PageId.QUICK)) {
         if (section.kind() == SectionSpec.Kind.PRESETS) {
            families.add(section.family());
         }
      }

      return List.copyOf(families);
   }

   public int advancedCount(PageId page) {
      Integer count = this.advancedCounts.get(page);
      return count != null ? count : 0;
   }

   public EnableRule physicsRule() {
      return this.physicsRule;
   }

   public Set<String> langKeys() {
      Set<String> keys = new LinkedHashSet<>();

      for (PageId page : this.pages) {
         keys.add(page.titleKey());
         keys.add(page.descKey());

         for (SectionSpec section : this.sections(page)) {
            if (section.titleKey() != null) {
               keys.add(section.titleKey());
            }

            if (section.textKey() != null) {
               keys.add(section.textKey());
            }

            addReasonKeys(keys, section.enableRule());
         }
      }

      for (OptionSpec option : this.options) {
         addOptionKeys(keys, option);
      }

      return keys;
   }

   static void addOptionKeys(Set<String> keys, OptionSpec option) {
      keys.add(option.labelKey());
      keys.add(option.descKey());
      if (option.helpKey() != null) {
         keys.add(option.helpKey());
      }

      keys.addAll(option.choiceKeys());
      addReasonKeys(keys, option.enableRule());
   }

   private static void addReasonKeys(Set<String> keys, EnableRule rule) {
      for (EnableRule.Reason reason : rule.reasons()) {
         keys.add(reason.key());
         keys.addAll(reason.argKeys());
         if (reason.showOptionId() != null) {
            keys.add("gui.swinginglanterns.needs.show");
         }
      }
   }

   private List<SectionSpec> quickSetup(SettingsSchema.Rows r) {
      List<SectionSpec> list = new ArrayList<>();
      list.add(SectionSpec.presets(PageId.QUICK, Presets.WIND, EnableRule.ALWAYS));
      if (this.features.physics()) {
         list.add(SectionSpec.presets(PageId.QUICK, Presets.WEIGHT, r.physicsOn));
      }

      list.add(SectionSpec.presets(PageId.QUICK, Presets.PERFORMANCE, EnableRule.ALWAYS));
      this.addOptions(list, PageId.QUICK, "essentials", false, true, r.weatherEffect, r.moveIndoors, r.swingChains, r.physicsEnabled, r.passThrough);
      if (this.features.addonsUi()) {
         list.add(SectionSpec.block(PageId.QUICK, "addon_strip", SectionSpec.Kind.ADDON_STRIP));
      }

      return List.copyOf(list);
   }

   private List<SectionSpec> swing(SettingsSchema.Rows r) {
      List<SectionSpec> list = new ArrayList<>();
      list.add(SectionSpec.presets(PageId.SWING, Presets.WIND, EnableRule.ALWAYS));
      this.addOptions(list, PageId.SWING, "movement", false, true, r.speed, r.amplitudeX, r.amplitudeZ, r.yaw, r.spin, r.swingChains);
      if (!this.features.physics()) {
         this.addOptions(list, PageId.SWING, "players", false, true, r.passThrough);
      }

      this.addOptions(list, PageId.SWING, "advanced", true, false, r.rotation);
      return List.copyOf(list);
   }

   private List<SectionSpec> weather(SettingsSchema.Rows r) {
      List<SectionSpec> list = new ArrayList<>();
      this.addOptions(list, PageId.WEATHER, "weather", false, true, r.weatherEffect, r.lean, r.snowBoost, r.nightBoost);
      this.addOptions(list, PageId.WEATHER, "indoors", false, true, r.moveIndoors, r.indoorIntensity, r.indoorSpeed, r.weatherIndoors);
      this.addOptions(list, PageId.WEATHER, "fades", true, true, r.weatherFade, r.exposureFade);
      return List.copyOf(list);
   }

   private List<SectionSpec> physics(SettingsSchema.Rows r) {
      List<SectionSpec> list = new ArrayList<>();
      PageId page = PageId.PHYSICS;
      list.add(SectionSpec.presets(page, Presets.WEIGHT, r.physicsOn));
      this.addOptions(list, page, "physics", false, true, r.physicsEnabled);
      this.addOptions(list, page, "hits", false, true, r.hitStrength, r.remoteHits);
      this.addOptions(list, page, "players", false, true, r.passThrough);
      this.addOptions(list, page, "physics_explosions", false, true, r.blastEnabled, r.blastForce, r.blastRadius);
      this.addOptions(list, page, "physics_pendulum", true, true, r.gravity, r.damping, r.lag, r.lanternDamping);
      this.addOptions(list, page, "physics_hand", true, true, r.punchForce, r.knockback, r.punchWobble, r.punchChainDamping, r.punchLanternDamping);
      return List.copyOf(list);
   }

   private List<SectionSpec> performance(SettingsSchema.Rows r) {
      List<SectionSpec> list = new ArrayList<>();
      list.add(SectionSpec.presets(PageId.PERFORMANCE, Presets.PERFORMANCE, EnableRule.ALWAYS));
      this.addOptions(list, PageId.PERFORMANCE, "physics", false, true, r.physicsEnabled, r.simulationDistance);
      if (this.features.physics()) {
         list.add(SectionSpec.tip(PageId.PERFORMANCE, "tip", "gui.swinginglanterns.tip.performance"));
      }

      this.addOptions(list, PageId.PERFORMANCE, "physics_timing", true, true, r.wakeTime);
      this.addOptions(list, PageId.PERFORMANCE, "sky_check", true, true, r.sampleRate, r.skylightCheck, r.raycastLength);
      this.addOptions(list, PageId.PERFORMANCE, "diagnostics", true, true, r.debugKey);
      return List.copyOf(list);
   }

   private void addOptions(List<SectionSpec> list, PageId page, String id, boolean advanced, boolean titled, OptionSpec... rows) {
      List<OptionSpec> shown = new ArrayList<>();

      for (OptionSpec row : rows) {
         if (this.features.has(row.gate())) {
            shown.add(row);
         }
      }

      if (!shown.isEmpty()) {
         list.add(SectionSpec.options(page, id, advanced, titled, shown));
      }
   }

   public record Features(boolean physics, boolean playerPassThrough, boolean debugOverlay, boolean addonsUi) {
      public static final SettingsSchema.Features BUILD = new SettingsSchema.Features(true, true, false, false);

      public Features(boolean physics, boolean playerPassThrough, boolean debugOverlay) {
         this(physics, playerPassThrough, debugOverlay, true);
      }

      public SettingsSchema.Features withAddonsUi(boolean shown) {
         return new SettingsSchema.Features(this.physics, this.playerPassThrough, this.debugOverlay, shown);
      }

      public boolean has(ConfigField.Gate gate) {
         return switch (gate) {
            case NONE -> true;
            case PHYSICS -> this.physics;
            case PASS_THROUGH -> this.playerPassThrough;
            case DEBUG_OVERLAY -> this.debugOverlay;
         };
      }
   }

   private static final class Rows {
      final List<OptionSpec> all = new ArrayList<>();
      final EnableRule physicsOn;
      final OptionSpec speed;
      final OptionSpec amplitudeX;
      final OptionSpec amplitudeZ;
      final OptionSpec yaw;
      final OptionSpec spin;
      final OptionSpec swingChains;
      final OptionSpec rotation;
      final OptionSpec weatherEffect;
      final OptionSpec lean;
      final OptionSpec snowBoost;
      final OptionSpec nightBoost;
      final OptionSpec moveIndoors;
      final OptionSpec indoorIntensity;
      final OptionSpec indoorSpeed;
      final OptionSpec weatherIndoors;
      final OptionSpec weatherFade;
      final OptionSpec exposureFade;
      final OptionSpec physicsEnabled;
      final OptionSpec hitStrength;
      final OptionSpec remoteHits;
      final OptionSpec passThrough;
      final OptionSpec blastEnabled;
      final OptionSpec blastForce;
      final OptionSpec blastRadius;
      final OptionSpec gravity;
      final OptionSpec damping;
      final OptionSpec lag;
      final OptionSpec lanternDamping;
      final OptionSpec punchForce;
      final OptionSpec knockback;
      final OptionSpec punchWobble;
      final OptionSpec punchChainDamping;
      final OptionSpec punchLanternDamping;
      final OptionSpec simulationDistance;
      final OptionSpec wakeTime;
      final OptionSpec sampleRate;
      final OptionSpec skylightCheck;
      final OptionSpec raycastLength;
      final OptionSpec debugKey;

      Rows(SettingsSchema.Features features) {
         Binding weatherOn = bind(ConfigFields.WEATHER_EFFECT_MODE);
         Binding indoorsOn = bind(ConfigFields.WIND_MOVE_INDOORS);
         Binding nightOn = bind(ConfigFields.WIND_NIGHT_BOOST);
         Binding physicsSwitch = bind(ConfigFields.PHYSICS_ENABLED);
         Binding blastsOn = bind(ConfigFields.PHYSICS_EXPLOSION_BURST_ENABLED);
         EnableRule needsWeather = EnableRule.needs(weatherOn);
         EnableRule needsIndoors = EnableRule.needs(indoorsOn);
         this.physicsOn = EnableRule.needs(physicsSwitch);
         EnableRule needsBlasts = this.physicsOn.andNeeds(blastsOn);
         this.speed = this.add(
            OptionSpec.slider(bind(ConfigFields.SPEED), ValueFormat.MULTIPLIER)
               .range(0.1F, 3.0F)
               .step(0.05F)
               .at(PageId.SWING, "movement")
               .keywords("swing speed")
         );
         this.amplitudeX = this.add(
            OptionSpec.slider(bind(ConfigFields.AMPLITUDE_X), ValueFormat.DEGREES)
               .range(0.0F, 10.0F)
               .step(0.1F)
               .at(PageId.SWING, "movement")
               .keywords("tilt forward/back", "amplitude", "pitch")
         );
         this.amplitudeZ = this.add(
            OptionSpec.slider(bind(ConfigFields.AMPLITUDE_Z), ValueFormat.DEGREES)
               .range(0.0F, 10.0F)
               .step(0.1F)
               .at(PageId.SWING, "movement")
               .keywords("tilt left/right", "amplitude", "roll")
         );
         this.yaw = this.add(
            OptionSpec.slider(bind(ConfigFields.YAW_AMPLITUDE), ValueFormat.DEGREES)
               .range(0.0F, 5.0F)
               .step(0.1F)
               .at(PageId.SWING, "movement")
               .keywords("yaw rotation", "yaw")
         );
         this.spin = this.add(
            OptionSpec.slider(bind(ConfigFields.SPIN_AMPLITUDE), ValueFormat.DEGREES)
               .range(0.0F, 5.0F)
               .step(0.1F)
               .at(PageId.SWING, "movement")
               .keywords("extra spin")
         );
         this.swingChains = this.add(
            OptionSpec.toggle(bind(ConfigFields.WIND_SWING_CHAINS))
               .at(PageId.SWING, "movement")
               .mirror(PageId.QUICK)
               .effect(OptionSpec.Effect.REBUILD_CHUNKS)
               .keywords("swing chains", "chain")
         );
         EnableRule anyTurning = EnableRule.when(
            () -> !ConfigFields.YAW_AMPLITUDE.matches(ConfigBinding.config(), 0.0F) || !ConfigFields.SPIN_AMPLITUDE.matches(ConfigBinding.config(), 0.0F),
            new EnableRule.Reason("gui.swinginglanterns.reason.no_turning", List.of(), ConfigFields.YAW_AMPLITUDE.id())
         );
         this.rotation = this.add(
            OptionSpec.slider(bind(ConfigFields.WIND_ROTATION_MULTIPLIER), ValueFormat.PERCENT)
               .range(0.0F, 2.0F)
               .step(0.05F)
               .at(PageId.SWING, "advanced")
               .advanced()
               .enabledWhen(anyTurning)
               .keywords("rotation strength (yaw/spin)", "yaw", "spin")
         );
         this.weatherEffect = this.add(
            OptionSpec.toggle(weatherOn).at(PageId.WEATHER, "weather").mirror(PageId.QUICK).keywords("weather boost", "rain", "thunder", "storm")
         );
         this.lean = this.add(
            OptionSpec.slider(bind(ConfigFields.WIND_DIRECTIONAL_LEAN), ValueFormat.PERCENT)
               .range(0.0F, 2.0F)
               .step(0.05F)
               .at(PageId.WEATHER, "weather")
               .enabledWhen(needsWeather)
               .keywords("directional lean", "rain")
         );
         this.snowBoost = this.add(
            OptionSpec.slider(bind(ConfigFields.WIND_SNOW_BOOST), ValueFormat.PERCENT_PLUS)
               .range(0.0F, 0.6F)
               .step(0.01F)
               .at(PageId.WEATHER, "weather")
               .enabledWhen(needsWeather)
               .keywords("snow wind boost", "snow boost")
         );
         this.nightBoost = this.add(OptionSpec.toggle(nightOn).at(PageId.WEATHER, "weather").keywords("night wind boost", "night"));
         this.moveIndoors = this.add(OptionSpec.toggle(indoorsOn).at(PageId.WEATHER, "indoors").mirror(PageId.QUICK).keywords("allow indoors swinging", "roof"));
         this.indoorIntensity = this.add(
            OptionSpec.slider(bind(ConfigFields.WIND_INDOOR_INTENSITY), ValueFormat.PERCENT)
               .range(0.0F, 2.0F)
               .step(0.05F)
               .at(PageId.WEATHER, "indoors")
               .enabledWhen(needsIndoors)
               .keywords("indoor swing intensity", "amplitude")
         );
         this.indoorSpeed = this.add(
            OptionSpec.slider(bind(ConfigFields.WIND_INDOOR_SPEED), ValueFormat.PERCENT)
               .range(0.0F, 2.0F)
               .step(0.05F)
               .at(PageId.WEATHER, "indoors")
               .enabledWhen(needsIndoors)
               .keywords("indoor swing speed")
         );
         this.weatherIndoors = this.add(
            OptionSpec.toggle(bind(ConfigFields.WIND_WEATHER_BOOST_INDOORS))
               .at(PageId.WEATHER, "indoors")
               .enabledWhen(needsIndoors.andNeeds(weatherOn))
               .keywords("weather boost indoors")
         );
         this.weatherFade = this.add(
            OptionSpec.stopSlider(bind(ConfigFields.WIND_SMOOTHING), ValueFormat.WEATHER_FADE, OptionSpec.Stops.WEATHER_FADE)
               .at(PageId.WEATHER, "fades")
               .advanced()
               .enabledWhen(EnableRule.needsEither(weatherOn, nightOn))
               .help()
               .keywords("transition smoothing", "smoothing", "lerp")
         );
         this.exposureFade = this.add(
            OptionSpec.slider(bind(ConfigFields.WIND_EXPOSURE_TRANSITION_SECONDS), ValueFormat.SECONDS)
               .range(0.0F, 10.0F)
               .step(0.5F)
               .at(PageId.WEATHER, "fades")
               .advanced()
               .preview(OptionSpec.Preview.ROOF)
               .keywords("exposure transition", "transition", "lerp", "roof")
         );
         this.physicsEnabled = this.add(
            OptionSpec.toggle(physicsSwitch)
               .at(PageId.PHYSICS, "physics")
               .mirror(PageId.QUICK, PageId.PERFORMANCE)
               .keywords("enable physics (collisions/hits)", "collision")
         );
         this.hitStrength = this.add(
            OptionSpec.slider(bind(ConfigFields.HIT_SWING_FORCE_MULTIPLIER), ValueFormat.PERCENT_OR_OFF)
               .range(0.0F, 2.0F)
               .step(0.05F)
               .at(PageId.PHYSICS, "hits")
               .enabledWhen(this.physicsOn)
               .preview(OptionSpec.Preview.PUSH)
               .help()
               .keywords("hit swing force", "punch")
         );
         this.remoteHits = this.add(
            OptionSpec.toggle(bind(ConfigFields.PHYSICS_REMOTE_PLAYER_HITS))
               .at(PageId.PHYSICS, "hits")
               .enabledWhen(this.physicsOn)
               .preview(OptionSpec.Preview.NONE)
               .help()
               .keywords("hits by other players", "multiplayer")
         );
         this.passThrough = this.add(
            OptionSpec.toggle(bind(ConfigFields.PLAYER_PASS_THROUGH_LANTERN_COLLIDERS))
               .at(features.physics() ? PageId.PHYSICS : PageId.SWING, "players")
               .mirror(PageId.QUICK)
               .preview(OptionSpec.Preview.NONE)
               .badge(OptionSpec.StatusBadge.LANTERN_SERVER)
               .help()
               .keywords("player pass-through (lantern/chain)", "collision", "collider")
         );
         this.blastEnabled = this.add(
            OptionSpec.toggle(blastsOn)
               .at(PageId.PHYSICS, "physics_explosions")
               .enabledWhen(this.physicsOn)
               .preview(OptionSpec.Preview.BLAST)
               .keywords("explosion shockwaves", "tnt", "creeper")
         );
         this.blastForce = this.add(
            OptionSpec.slider(bind(ConfigFields.PHYSICS_EXPLOSION_BURST_FORCE), ValueFormat.PERCENT)
               .range(0.0F, 3.0F)
               .step(0.05F)
               .at(PageId.PHYSICS, "physics_explosions")
               .enabledWhen(needsBlasts)
               .preview(OptionSpec.Preview.BLAST)
               .keywords("shockwave force")
         );
         this.blastRadius = this.add(
            OptionSpec.slider(bind(ConfigFields.PHYSICS_EXPLOSION_BURST_RADIUS), ValueFormat.PERCENT)
               .range(0.0F, 3.0F)
               .step(0.05F)
               .at(PageId.PHYSICS, "physics_explosions")
               .enabledWhen(needsBlasts)
               .preview(OptionSpec.Preview.BLAST)
               .help()
               .keywords("shockwave reach", "radius")
         );
         this.gravity = this.add(
            OptionSpec.slider(bind(ConfigFields.PHYSICS_PENDULUM_GRAVITY), ValueFormat.plain(2))
               .range(0.3F, 3.0F)
               .step(0.01F)
               .at(PageId.PHYSICS, "physics_pendulum")
               .advanced()
               .enabledWhen(this.physicsOn)
               .keywords("pendulum gravity", "gravity")
         );
         this.damping = this.add(
            OptionSpec.slider(bind(ConfigFields.PHYSICS_PENDULUM_DAMPING), ValueFormat.plain(3))
               .range(0.01F, 0.25F)
               .step(0.001F)
               .at(PageId.PHYSICS, "physics_pendulum")
               .advanced()
               .enabledWhen(this.physicsOn)
               .keywords("pendulum damping", "damping")
         );
         this.lag = this.add(
            OptionSpec.slider(bind(ConfigFields.PHYSICS_CHAIN_VELOCITY_TO_RELATIVE_LAG), ValueFormat.plain(3))
               .range(0.0F, 0.15F)
               .step(0.001F)
               .at(PageId.PHYSICS, "physics_pendulum")
               .advanced()
               .enabledWhen(this.physicsOn)
               .keywords("chain to lantern lag", "lag")
         );
         this.lanternDamping = this.add(
            OptionSpec.slider(bind(ConfigFields.PHYSICS_LANTERN_RELATIVE_DAMPING_MULTIPLIER), ValueFormat.MULTIPLIER)
               .range(0.25F, 1.5F)
               .step(0.01F)
               .at(PageId.PHYSICS, "physics_pendulum")
               .advanced()
               .enabledWhen(this.physicsOn)
               .keywords("lantern relative damping", "damping")
         );
         this.punchForce = this.add(
            OptionSpec.slider(bind(ConfigFields.PHYSICS_BLOCK_HIT_IMPULSE), ValueFormat.plain(2))
               .range(0.5F, 9.0F)
               .step(0.05F)
               .at(PageId.PHYSICS, "physics_hand")
               .advanced()
               .enabledWhen(this.physicsOn)
               .preview(OptionSpec.Preview.PUSH)
               .keywords("hit impulse base", "impulse", "punch")
         );
         this.knockback = this.add(
            OptionSpec.slider(bind(ConfigFields.PHYSICS_HIT_KNOCKBACK_PER_LEVEL), ValueFormat.PERCENT_PER_LEVEL)
               .range(0.0F, 5.0F)
               .step(0.25F)
               .at(PageId.PHYSICS, "physics_hand")
               .advanced()
               .enabledWhen(this.physicsOn)
               .preview(OptionSpec.Preview.NONE)
               .keywords("knockback bonus per level", "knockback", "enchantment")
         );
         this.punchWobble = this.add(
            OptionSpec.slider(bind(ConfigFields.PHYSICS_HAND_HIT_OSCILLATION_DECAY_PER_TICK), ValueFormat.PER_TICK)
               .range(0.001F, 0.04F)
               .step(5.0E-4F)
               .at(PageId.PHYSICS, "physics_hand")
               .advanced()
               .enabledWhen(this.physicsOn)
               .preview(OptionSpec.Preview.NONE)
               .keywords("hand-hit decay per tick", "decay", "tick")
         );
         this.punchChainDamping = this.add(
            OptionSpec.slider(bind(ConfigFields.PHYSICS_HAND_HIT_DAMPING_MIN_SCALE), ValueFormat.PERCENT)
               .range(0.1F, 1.0F)
               .step(0.01F)
               .at(PageId.PHYSICS, "physics_hand")
               .advanced()
               .enabledWhen(this.physicsOn)
               .preview(OptionSpec.Preview.NONE)
               .keywords("hand-hit chain damping floor", "damping")
         );
         this.punchLanternDamping = this.add(
            OptionSpec.slider(bind(ConfigFields.PHYSICS_HAND_HIT_RELATIVE_DAMPING_MIN_SCALE), ValueFormat.PERCENT)
               .range(0.1F, 1.0F)
               .step(0.01F)
               .at(PageId.PHYSICS, "physics_hand")
               .advanced()
               .enabledWhen(this.physicsOn)
               .preview(OptionSpec.Preview.NONE)
               .keywords("hand-hit lantern damping floor", "damping")
         );
         this.simulationDistance = this.add(
            OptionSpec.slider(bind(ConfigFields.PHYSICS_SIMULATION_DISTANCE), ValueFormat.BLOCKS)
               .range(16.0F, 256.0F)
               .step(8.0F)
               .at(PageId.PERFORMANCE, "physics")
               .enabledWhen(this.physicsOn)
               .preview(OptionSpec.Preview.NONE)
               .help()
               .keywords("simulation distance", "distance")
         );
         this.wakeTime = this.add(
            OptionSpec.slider(bind(ConfigFields.PHYSICS_WAKE_TICKS), ValueFormat.TICKS_AS_SECONDS)
               .range(20.0F, 400.0F)
               .step(10.0F)
               .at(PageId.PERFORMANCE, "physics_timing")
               .advanced()
               .enabledWhen(this.physicsOn)
               .preview(OptionSpec.Preview.NONE)
               .help()
               .keywords("physics awake ticks", "tick", "wake", "sleep")
         );
         this.sampleRate = this.add(
            OptionSpec.segmented(bind(ConfigFields.WIND_SAMPLE_RATE))
               .at(PageId.PERFORMANCE, "sky_check")
               .advanced()
               .preview(OptionSpec.Preview.NONE)
               .keywords("raycast update rate", "raycast", "sample rate")
         );
         this.skylightCheck = this.add(
            OptionSpec.toggle(bind(ConfigFields.WIND_SKYLIGHT_CHECK))
               .at(PageId.PERFORMANCE, "sky_check")
               .advanced()
               .preview(OptionSpec.Preview.NONE)
               .keywords("skylight pre-check", "skylight", "raycast")
         );
         this.raycastLength = this.add(
            OptionSpec.slider(bind(ConfigFields.WIND_RAYCAST_LENGTH), ValueFormat.BLOCKS)
               .range(4.0F, 40.0F)
               .step(1.0F)
               .at(PageId.PERFORMANCE, "sky_check")
               .advanced()
               .preview(OptionSpec.Preview.NONE)
               .keywords("outdoor raycast length", "raycast")
         );
         this.debugKey = this.add(
            OptionSpec.toggle(bind(ConfigFields.DEBUG_OVERLAY_KEYBIND_ENABLED))
               .at(PageId.PERFORMANCE, "diagnostics")
               .advanced()
               .preview(OptionSpec.Preview.NONE)
               .badge(OptionSpec.StatusBadge.RESTART)
               .keywords("debug overlay", "debug", "f9")
         );
      }

      private OptionSpec add(OptionSpec.Builder builder) {
         OptionSpec option = builder.build();
         this.all.add(option);
         return option;
      }

      private static Binding bind(ConfigField field) {
         return ConfigBinding.of(field);
      }
   }
}

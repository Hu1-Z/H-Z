package tailorworks.betterbloodoverlay_1_20_1;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;
import java.util.function.DoubleSupplier;
import javax.annotation.Nonnull;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue;
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue;

@OnlyIn(Dist.CLIENT)
public class BloodSettingsScreen extends Screen {
   private static final String[] TABS = new String[]{"Presets", "Effects", "Tuning", "Physics", "Limbs", "Textures", "World"};
   private static final int ROW_H = 21;
   private final Screen parent;
   private int activeTab = 0;
   private Component status = Component.empty();
   private final List<BloodSettingsScreen.IconMark> effectIcons = new ArrayList<>();
   private EditBox holeTexBox;

   public BloodSettingsScreen(Screen parent) {
      this(parent, 0);
   }

   public BloodSettingsScreen(Screen parent, int tab) {
      super(Component.literal("BetterBloodOverlay — Setup"));
      this.parent = parent;
      this.activeTab = Math.max(0, Math.min(TABS.length - 1, tab));
   }

   protected void init() {
      if (!(Boolean)BloodConfig.CLIENT.setupDone.get()) {
         BloodConfig.CLIENT.setupDone.set(true);
         BloodConfig.CLIENT_SPEC.save();
      }

      int gap = 2;
      int tabW = Math.max(44, Math.min(84, (this.width - 16) / TABS.length - gap));
      int total = TABS.length * tabW + (TABS.length - 1) * gap;
      int startX = this.width / 2 - total / 2;

      for (int i = 0; i < TABS.length; i++) {
         int idx = i;
         Component label = i == this.activeTab ? Component.literal("▶ " + TABS[i]).withStyle(ChatFormatting.YELLOW) : Component.literal(TABS[i]);
         this.addRenderableWidget(Button.builder(label, b -> this.switchTab(idx)).bounds(startX + i * (tabW + gap), 28, tabW, 20).build());
      }

      switch (this.activeTab) {
         case 0:
            this.buildPresets();
            break;
         case 1:
            this.buildEffects();
            break;
         case 2:
            this.buildTuning();
            break;
         case 3:
            this.buildPhysics();
            break;
         case 4:
            this.buildLimbs();
            break;
         case 5:
            this.buildTextures();
            break;
         case 6:
            this.buildWorld();
      }

      this.addRenderableWidget(Button.builder(Component.literal("Done"), b -> this.onClose()).bounds(this.width / 2 - 75, this.height - 27, 150, 20).build());
   }

   private void switchTab(int idx) {
      this.save();
      this.activeTab = idx;
      this.status = Component.empty();
      this.rebuildWidgets();
   }

   private void buildPresets() {
      String[] names = new String[]{"Realistic", "RPG", "Cinematic", "Soft", "Minimal"};
      BloodPreset[] presets = new BloodPreset[]{BloodPreset.REALISTIC, BloodPreset.RPG, BloodPreset.CINEMATIC, BloodPreset.SOFT, BloodPreset.MINIMAL};
      int x = this.width / 2 - 155;
      int y = 60;

      for (int i = 0; i < names.length; i++) {
         BloodPreset p = presets[i];
         String n = names[i];
         this.addRenderableWidget(Button.builder(Component.literal(n), b -> {
            p.applyToConfig();
            this.save();
            this.status = Component.literal("Applied preset: " + n).withStyle(ChatFormatting.GREEN);
         }).bounds(x, y + i * 22, 150, 20).build());
      }

      int rx = this.width / 2 + 5;
      EditBox codeBox = new EditBox(this.font, rx, 60, 150, 18, Component.literal("Preset code"));
      codeBox.setMaxLength(48);
      this.addRenderableWidget(codeBox);
      this.addRenderableWidget(Button.builder(Component.literal("Import"), b -> {
         BloodPreset p = BloodPreset.decode(codeBox.getValue());
         if (p == null) {
            this.status = Component.literal("Invalid code (e.g. BBO1:127:45:100:55)").withStyle(ChatFormatting.RED);
         } else {
            p.applyToConfig();
            this.save();
            this.status = Component.literal("Preset imported & applied").withStyle(ChatFormatting.GREEN);
         }
      }).bounds(rx, 82, 73, 20).build());
      this.addRenderableWidget(Button.builder(Component.literal("Copy mine"), b -> {
         String code = BloodPreset.fromConfig().encode();
         this.minecraft.keyboardHandler.setClipboard(code);
         codeBox.setValue(code);
         this.status = Component.literal("Copied \"" + code + "\"").withStyle(ChatFormatting.GREEN);
      }).bounds(rx + 77, 82, 73, 20).build());
   }

   private void buildEffects() {
      BloodConfig.Client C = BloodConfig.CLIENT;
      BloodSettingsScreen.Toggle[] toggles = new BloodSettingsScreen.Toggle[]{
         new BloodSettingsScreen.Toggle("Drip particles", () -> (Boolean)C.dripParticles.get(), C.dripParticles::set),
         new BloodSettingsScreen.Toggle("Damage vignette", () -> (Boolean)C.vignette.get(), C.vignette::set),
         new BloodSettingsScreen.Toggle("Hit screen splats", () -> (Boolean)C.screenSplats.get(), C.screenSplats::set),
         new BloodSettingsScreen.Toggle("Blood on screen", () -> (Boolean)C.bloodScreen.get(), C.bloodScreen::set),
         new BloodSettingsScreen.Toggle("Blood writing", () -> (Boolean)C.bloodWriting.get(), C.bloodWriting::set),
         new BloodSettingsScreen.Toggle("Ground pools", () -> (Boolean)C.groundPools.get(), C.groundPools::set),
         new BloodSettingsScreen.Toggle("Wall splatter", () -> (Boolean)C.wallSplats.get(), C.wallSplats::set),
         new BloodSettingsScreen.Toggle("Bloody weapons", () -> (Boolean)C.bloodyWeapons.get(), C.bloodyWeapons::set),
         new BloodSettingsScreen.Toggle("Blood on skin overlay", () -> (Boolean)C.overlayLayerBlood.get(), C.overlayLayerBlood::set),
         new BloodSettingsScreen.Toggle("Blood trails", () -> (Boolean)C.bloodTrails.get(), C.bloodTrails::set),
         new BloodSettingsScreen.Toggle("Bullet holes", () -> (Boolean)C.bulletHoles.get(), C.bulletHoles::set),
         new BloodSettingsScreen.Toggle("Heal mist", () -> (Boolean)C.healSmoke.get(), C.healSmoke::set),
         new BloodSettingsScreen.Toggle("Epic Fight wounds", () -> (Boolean)C.epicFightWounds.get(), C.epicFightWounds::set)
      };
      int leftX = this.width / 2 - 155;
      int rightX = this.width / 2 + 5;
      int perCol = (toggles.length + 1) / 2;
      this.effectIcons.clear();

      for (int i = 0; i < toggles.length; i++) {
         BloodSettingsScreen.Toggle t = toggles[i];
         int col = i / perCol;
         int row = i % perCol;
         int x = col == 0 ? leftX : rightX;
         int y = 60 + row * 21;
         this.addRenderableWidget(this.ConfigCheckbox(x + 22, y, 128, 20, Component.literal(t.label()), t.get().getAsBoolean(), t.set()));
         ResourceLocation icon = iconFor(t.label());
         if (icon != null) {
            this.effectIcons.add(new BloodSettingsScreen.IconMark(icon, x, y, t.get()));
         }
      }
   }

   private static ResourceLocation iconFor(String label) {
      return switch (label) {
         case "Drip particles" -> PresetIcons.get(0);
         case "Damage vignette" -> PresetIcons.get(1);
         case "Hit screen splats" -> PresetIcons.get(2);
         case "Ground pools" -> PresetIcons.get(3);
         case "Wall splatter" -> PresetIcons.get(4);
         case "Bloody weapons" -> PresetIcons.get(5);
         case "Blood on skin overlay" -> PresetIcons.get(6);
         case "Blood trails" -> PresetIcons.get(7);
         case "Blood on screen" -> PresetIcons.getExtra(0);
         case "Blood writing" -> PresetIcons.getExtra(1);
         case "Bullet holes" -> PresetIcons.getExtra(2);
         case "Heal mist" -> PresetIcons.getExtra(3);
         case "Melee kill feedback" -> PresetIcons.getExtra(4);
         case "Epic Fight wounds" -> PresetIcons.getExtra(5);
         default -> null;
      };
   }

   private Checkbox ConfigCheckbox(int x, int y, int w, int h, Component msg, boolean sel, Consumer<Boolean> onChange) {
      return Checkbox.builder(msg, this.font).pos(x, y).maxWidth(w).selected(sel).onValueChange((cb, v) -> onChange.accept(v)).build();
   }

   private static DoubleFunction<String> pct() {
      return v -> Math.round(v * 100.0) + "%";
   }

   private static DoubleFunction<String> ints(String suffix) {
      return v -> Math.round(v) + suffix;
   }

   private void buildTuning() {
      BloodConfig.Client C = BloodConfig.CLIENT;
      BloodSettingsScreen.SliderDef[] defs = new BloodSettingsScreen.SliderDef[]{
         new BloodSettingsScreen.SliderDef("Blood amount", 0.0, 3.0, () -> (Double)C.bloodAmount.get(), C.bloodAmount::set, pct()),
         new BloodSettingsScreen.SliderDef("Blood lifetime", 0.1, 4.0, () -> (Double)C.bloodLifetime.get(), C.bloodLifetime::set, pct()),
         new BloodSettingsScreen.SliderDef("Wound intensity", 0.1, 2.0, () -> (Double)C.bloodIntensity.get(), C.bloodIntensity::set, pct()),
         new BloodSettingsScreen.SliderDef("Vignette max", 0.0, 1.0, () -> (Double)C.vignetteMaxAlpha.get(), C.vignetteMaxAlpha::set, pct()),
         new BloodSettingsScreen.SliderDef(
            "Render distance",
            8.0,
            64.0,
            () -> ((Integer)C.woundRenderDistance.get()).intValue(),
            v -> C.woundRenderDistance.set((int)Math.round(v)),
            ints(" blk")
         ),
         new BloodSettingsScreen.SliderDef(
            "Max bullet holes", 0.0, 1024.0, () -> ((Integer)C.maxWallSplats.get()).intValue(), v -> C.maxWallSplats.set((int)Math.round(v)), ints("")
         )
      };
      int x = this.width / 2 - 100;

      for (int i = 0; i < defs.length; i++) {
         this.addRenderableWidget(new BloodSettingsScreen.ConfigSlider(x, 60 + i * 22, 200, 20, defs[i]));
      }
   }

   private static DoubleFunction<String> secs() {
      return v -> v >= 120.0 ? Math.round(v / 60.0) + " min" : Math.round(v) + " s";
   }

   private void buildPhysics() {
      BloodConfig.Client C = BloodConfig.CLIENT;
      BloodSettingsScreen.SliderDef[] left = new BloodSettingsScreen.SliderDef[]{
         new BloodSettingsScreen.SliderDef("Clotting", 3.0, 900.0, () -> (Double)C.clotSeconds.get(), C.clotSeconds::set, secs()),
         new BloodSettingsScreen.SliderDef("Oxidation", 10.0, 7200.0, () -> (Double)C.oxidizeSeconds.get(), C.oxidizeSeconds::set, secs()),
         new BloodSettingsScreen.SliderDef("Lifetime", 30.0, 36000.0, () -> (Double)C.stainLifetimeSeconds.get(), C.stainLifetimeSeconds::set, secs()),
         new BloodSettingsScreen.SliderDef("Viscosity", 0.2, 5.0, () -> (Double)C.viscosity.get(), C.viscosity::set, vx -> String.format("%.1f×", vx)),
         new BloodSettingsScreen.SliderDef(
            "Stained faces", 64.0, 4096.0, () -> ((Integer)C.maxStainedFaces.get()).intValue(), vx -> C.maxStainedFaces.set((int)Math.round(vx)), ints("")
         )
      };
      BloodSettingsScreen.SliderDef[] right = new BloodSettingsScreen.SliderDef[]{
         new BloodSettingsScreen.SliderDef("Spatter speed", 0.2, 3.0, () -> (Double)C.spatterVelocity.get(), C.spatterVelocity::set, pct()),
         new BloodSettingsScreen.SliderDef("Droplets", 0.1, 4.0, () -> (Double)C.dropletCount.get(), C.dropletCount::set, pct()),
         new BloodSettingsScreen.SliderDef("Gravity", 0.2, 3.0, () -> (Double)C.gravity.get(), C.gravity::set, pct()),
         new BloodSettingsScreen.SliderDef(
            "Flying drops", 50.0, 4000.0, () -> ((Integer)C.maxFlyingDrops.get()).intValue(), vx -> C.maxFlyingDrops.set((int)Math.round(vx)), ints("")
         )
      };
      int cw = Math.min(140, (this.width - 24) / 3 - 4);
      int x0 = this.width / 2 - (cw * 3 + 8) / 2;
      int x1 = x0 + cw + 4;
      int x2 = x1 + cw + 4;

      for (int i = 0; i < left.length; i++) {
         this.addRenderableWidget(new BloodSettingsScreen.ConfigSlider(x0, 58 + i * 22, cw, 20, left[i]));
      }

      for (int i = 0; i < right.length; i++) {
         this.addRenderableWidget(new BloodSettingsScreen.ConfigSlider(x1, 58 + i * 22, cw, 20, right[i]));
      }

      Object[][] toggles = new Object[][]{
         {"Surface flow", C.surfaceFlow},
         {"Arterial spurts", C.arterialSpurts},
         {"Cast-off arcs", C.castOff},
         {"Blood loss/shock", C.shockEffects},
         {"Blood hits view", C.selfSpatter}
      };

      for (int i = 0; i < toggles.length; i++) {
         BooleanValue v = (BooleanValue)toggles[i][1];
         this.addRenderableWidget(this.ConfigCheckbox(x2, 58 + i * 22, cw, 20, Component.literal((String)toggles[i][0]), (Boolean)v.get(), v::set));
      }

      int lx = x0;
      this.addRenderableWidget(Button.builder(Component.literal("Reset to defaults"), b -> {
         C.clotSeconds.set((Double)C.clotSeconds.getDefault());
         C.oxidizeSeconds.set((Double)C.oxidizeSeconds.getDefault());
         C.stainLifetimeSeconds.set((Double)C.stainLifetimeSeconds.getDefault());
         C.viscosity.set((Double)C.viscosity.getDefault());
         C.spatterVelocity.set((Double)C.spatterVelocity.getDefault());
         C.dropletCount.set((Double)C.dropletCount.getDefault());
         C.gravity.set((Double)C.gravity.getDefault());
         C.maxStainedFaces.set((Integer)C.maxStainedFaces.getDefault());
         C.maxFlyingDrops.set((Integer)C.maxFlyingDrops.getDefault());
         C.surfaceFlow.set((Boolean)C.surfaceFlow.getDefault());
         C.arterialSpurts.set((Boolean)C.arterialSpurts.getDefault());
         C.castOff.set((Boolean)C.castOff.getDefault());
         C.shockEffects.set((Boolean)C.shockEffects.getDefault());
         C.selfSpatter.set((Boolean)C.selfSpatter.getDefault());
         this.save();
         this.rebuildWidgets();
         this.status = Component.literal("Physics reset to realistic defaults").withStyle(ChatFormatting.GREEN);
      }).bounds(lx, 58 + left.length * 22, cw, 20).build());
   }

   private void buildLimbs() {
      BloodConfig.Client C = BloodConfig.CLIENT;
      BloodSettingsScreen.SliderDef[] defs = new BloodSettingsScreen.SliderDef[]{
         new BloodSettingsScreen.SliderDef("Head", 0.0, 100.0, () -> (Double)C.limbHead.get(), C.limbHead::set, ints("%")),
         new BloodSettingsScreen.SliderDef("Torso", 0.0, 100.0, () -> (Double)C.limbTorso.get(), C.limbTorso::set, ints("%")),
         new BloodSettingsScreen.SliderDef("Left arm", 0.0, 100.0, () -> (Double)C.limbLeftArm.get(), C.limbLeftArm::set, ints("%")),
         new BloodSettingsScreen.SliderDef("Right arm", 0.0, 100.0, () -> (Double)C.limbRightArm.get(), C.limbRightArm::set, ints("%")),
         new BloodSettingsScreen.SliderDef("Left leg", 0.0, 100.0, () -> (Double)C.limbLeftLeg.get(), C.limbLeftLeg::set, ints("%")),
         new BloodSettingsScreen.SliderDef("Right leg", 0.0, 100.0, () -> (Double)C.limbRightLeg.get(), C.limbRightLeg::set, ints("%"))
      };
      int x = this.width / 2 - 100;

      for (int i = 0; i < defs.length; i++) {
         this.addRenderableWidget(new BloodSettingsScreen.ConfigSlider(x, 60 + i * 22, 200, 20, defs[i]));
      }
   }

   private void buildWorld() {
      if (this.minecraft != null && this.minecraft.hasSingleplayerServer() && BloodConfig.SERVER_SPEC.isLoaded()) {
         BloodConfig.Server S = BloodConfig.SERVER;
         BloodSettingsScreen.SliderDef[] left = new BloodSettingsScreen.SliderDef[]{
            new BloodSettingsScreen.SliderDef(
               "Wounds/player", 1.0, 200.0, () -> ((Integer)S.maxWoundsPlayer.get()).intValue(), vx -> S.maxWoundsPlayer.set((int)Math.round(vx)), ints("")
            ),
            new BloodSettingsScreen.SliderDef(
               "Wounds/mob", 1.0, 100.0, () -> ((Integer)S.maxWoundsMob.get()).intValue(), vx -> S.maxWoundsMob.set((int)Math.round(vx)), ints("")
            ),
            new BloodSettingsScreen.SliderDef(
               "Skin dries", 1.0, 600.0, () -> ((Integer)S.dryTimeSeconds.get()).intValue(), vx -> S.dryTimeSeconds.set((int)Math.round(vx)), secs()
            )
         };
         BloodSettingsScreen.SliderDef[] mid = new BloodSettingsScreen.SliderDef[]{
            new BloodSettingsScreen.SliderDef(
               "Scab after", 30.0, 3600.0, () -> ((Integer)S.naturalDrySeconds.get()).intValue(), vx -> S.naturalDrySeconds.set((int)Math.round(vx)), secs()
            ),
            new BloodSettingsScreen.SliderDef(
               "Bruise ageing", 1.0, 1200.0, () -> ((Integer)S.bruiseAgeSeconds.get()).intValue(), vx -> S.bruiseAgeSeconds.set((int)Math.round(vx)), secs()
            ),
            new BloodSettingsScreen.SliderDef(
               "Burn marks",
               5.0,
               400.0,
               () -> ((Integer)S.fireBurnIntervalTicks.get()).intValue(),
               vx -> S.fireBurnIntervalTicks.set((int)Math.round(vx)),
               vx -> String.format("every %.1f s", vx / 20.0)
            )
         };
         int cw = Math.min(140, (this.width - 24) / 3 - 4);
         int x0 = this.width / 2 - (cw * 3 + 8) / 2;
         int x1 = x0 + cw + 4;
         int x2 = x1 + cw + 4;

         for (int i = 0; i < left.length; i++) {
            this.addRenderableWidget(new BloodSettingsScreen.ConfigSlider(x0, 58 + i * 22, cw, 20, left[i]));
         }

         for (int i = 0; i < mid.length; i++) {
            this.addRenderableWidget(new BloodSettingsScreen.ConfigSlider(x1, 58 + i * 22, cw, 20, mid[i]));
         }

         Object[][] toggles = new Object[][]{
            {"Mob wounds", S.mobWounds},
            {"All mobs bleed", S.universalMobBlood},
            {"Bruises", S.bruises},
            {"Death blood", S.deathBlood},
            {"Weapon shapes", S.weaponSpecificWounds}
         };

         for (int i = 0; i < toggles.length; i++) {
            BooleanValue v = (BooleanValue)toggles[i][1];
            this.addRenderableWidget(this.ConfigCheckbox(x2, 58 + i * 22, cw, 20, Component.literal((String)toggles[i][0]), (Boolean)v.get(), v::set));
         }

         this.addRenderableWidget(
            Button.builder(
                  Component.literal("Reset to defaults"),
                  b -> {
                     for (ConfigValue<?> vx : new ConfigValue[]{
                        S.maxWoundsPlayer,
                        S.maxWoundsMob,
                        S.dryTimeSeconds,
                        S.naturalDrySeconds,
                        S.bruiseAgeSeconds,
                        S.fireBurnIntervalTicks,
                        S.mobWounds,
                        S.universalMobBlood,
                        S.bruises,
                        S.deathBlood,
                        S.weaponSpecificWounds
                     }) {
                        resetValue(vx);
                     }

                     this.save();
                     this.rebuildWidgets();
                     this.status = Component.literal("World rules reset to defaults").withStyle(ChatFormatting.GREEN);
                  }
               )
               .bounds(x0, 58 + left.length * 22, cw, 20)
               .build()
         );
      }
   }

   private static <T> void resetValue(ConfigValue<T> v) {
      v.set(v.getDefault());
   }

   private void buildTextures() {
      int x = this.width / 2 - 150;
      this.holeTexBox = new EditBox(this.font, x, 78, 300, 18, Component.literal("Bullet hole texture"));
      this.holeTexBox.setMaxLength(256);
      this.holeTexBox.setValue((String)BloodConfig.CLIENT.bulletHoleTexture.get());
      this.holeTexBox.setResponder(s -> BloodConfig.CLIENT.bulletHoleTexture.set(s.trim()));
      this.addRenderableWidget(this.holeTexBox);
      this.addRenderableWidget(Button.builder(Component.literal("Reset to built-in"), b -> {
         BloodConfig.CLIENT.bulletHoleTexture.set("");
         this.holeTexBox.setValue("");
         this.save();
         this.status = Component.literal("Using the built-in bullet-hole texture").withStyle(ChatFormatting.GREEN);
      }).bounds(x, 104, 150, 20).build());
   }

   public void onFilesDrop(@Nonnull List<Path> files) {
      if (this.activeTab != 5) {
         this.switchTab(5);
      }

      for (Path p : files) {
         if (p.getFileName().toString().toLowerCase().endsWith(".png")) {
            String size = BulletHoleTextures.importFromFile(p);
            if (size != null) {
               if (this.holeTexBox != null) {
                  this.holeTexBox.setValue((String)BloodConfig.CLIENT.bulletHoleTexture.get());
               }

               this.save();
               this.status = Component.literal("Imported bullet-hole texture (" + size + ")").withStyle(ChatFormatting.GREEN);
            } else {
               this.status = Component.literal("Could not read that file as a PNG").withStyle(ChatFormatting.RED);
            }

            return;
         }
      }

      this.status = Component.literal("Drop a .png image file").withStyle(ChatFormatting.RED);
   }

   public void tick() {
   }

   public void render(@Nonnull GuiGraphics g, int mouseX, int mouseY, float partialTick) {
      g.drawCenteredString(this.font, this.title, this.width / 2, 12, 16777215);
      if (this.activeTab == 1) {
         for (BloodSettingsScreen.IconMark m : this.effectIcons) {
            if (!m.on().getAsBoolean()) {
               g.setColor(0.35F, 0.35F, 0.35F, 0.55F);
            }

            g.blit(m.icon(), m.x(), m.y() + 1, 18, 18, 0.0F, 0.0F, 32, 32, 32, 32);
            g.setColor(1.0F, 1.0F, 1.0F, 1.0F);
         }
      }

      if (this.activeTab == 5) {
         g.drawString(
            this.font,
            Component.literal("Bullet hole texture (resource id, e.g. mypack:textures/misc/hole.png):").withStyle(ChatFormatting.GRAY),
            this.width / 2 - 150,
            66,
            11184810
         );
         g.drawString(
            this.font, Component.literal("Leave empty for the built-in look.").withStyle(ChatFormatting.DARK_GRAY), this.width / 2 - 150, 130, 8947848
         );
         g.drawString(
            this.font,
            Component.literal("Or drag a .png file onto this window to import it directly.").withStyle(ChatFormatting.AQUA),
            this.width / 2 - 150,
            146,
            6737151
         );
      } else if (this.activeTab == 6) {
         boolean sp = this.minecraft != null && this.minecraft.hasSingleplayerServer() && BloodConfig.SERVER_SPEC.isLoaded();
         if (!sp) {
            g.drawCenteredString(this.font, Component.literal("World rules belong to the server.").withStyle(ChatFormatting.GRAY), this.width / 2, 80, 11184810);
            g.drawCenteredString(
               this.font,
               Component.literal("Open a singleplayer world to edit them here, or ask the").withStyle(ChatFormatting.DARK_GRAY),
               this.width / 2,
               96,
               8947848
            );
            g.drawCenteredString(
               this.font,
               Component.literal("server admin (serverconfig/betterbloodoverlay_1_20_1-server.toml).").withStyle(ChatFormatting.DARK_GRAY),
               this.width / 2,
               108,
               8947848
            );
         } else {
            g.drawCenteredString(
               this.font, Component.literal("Rules of this world (saved with it).").withStyle(ChatFormatting.DARK_GRAY), this.width / 2, 174, 8947848
            );
            g.drawCenteredString(
               this.font,
               Component.literal("Mob lists (blacklist / extra mobs): serverconfig file.").withStyle(ChatFormatting.DARK_GRAY),
               this.width / 2,
               186,
               8947848
            );
         }
      } else if (this.activeTab == 0) {
         g.drawString(this.font, Component.literal("Presets").withStyle(ChatFormatting.BOLD), this.width / 2 - 155, 48, 16766935);
         g.drawString(this.font, Component.literal("Share & import").withStyle(ChatFormatting.BOLD), this.width / 2 + 5, 48, 16766935);
      }

      super.render(g, mouseX, mouseY, partialTick);
      if (this.status != Component.empty()) {
         g.drawCenteredString(this.font, this.status, this.width / 2, this.height - 42, 16777215);
      }
   }

   private void save() {
      try {
         BloodConfig.CLIENT_SPEC.save();
         if (this.minecraft != null && this.minecraft.hasSingleplayerServer() && BloodConfig.SERVER_SPEC.isLoaded()) {
            BloodConfig.SERVER_SPEC.save();
         }
      } catch (Exception var2) {
      }
   }

   public void onClose() {
      this.save();
      this.minecraft.setScreen(this.parent);
   }

   private static class ConfigSlider extends AbstractSliderButton {
      private final String label;
      private final double min;
      private final double max;
      private final DoubleConsumer set;
      private final DoubleFunction<String> fmt;

      ConfigSlider(int x, int y, int w, int h, BloodSettingsScreen.SliderDef d) {
         super(x, y, w, h, Component.empty(), Math.max(0.0, Math.min(1.0, (d.get().getAsDouble() - d.min()) / (d.max() - d.min()))));
         this.label = d.label();
         this.min = d.min();
         this.max = d.max();
         this.set = d.set();
         this.fmt = d.fmt();
         this.updateMessage();
      }

      private double real() {
         return this.min + this.value * (this.max - this.min);
      }

      protected void updateMessage() {
         this.setMessage(Component.literal(this.label + ": " + this.fmt.apply(this.real())));
      }

      protected void applyValue() {
         this.set.accept(this.real());
      }
   }

   private record IconMark(ResourceLocation icon, int x, int y, BooleanSupplier on) {
   }

   private record SliderDef(String label, double min, double max, DoubleSupplier get, DoubleConsumer set, DoubleFunction<String> fmt) {
   }

   private record Toggle(String label, BooleanSupplier get, Consumer<Boolean> set) {
   }
}

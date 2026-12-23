package com.moulberry.axiom.tools.noise_painter;

import com.moulberry.axiom.VersionUtilsNbt;
import com.moulberry.axiom.block_maps.BlockColourMap;
import com.moulberry.axiom.block_maps.FamilyMap;
import com.moulberry.axiom.custom_blocks.CustomBlockState;
import com.moulberry.axiom.custom_blocks.ServerCustomBlocks;
import com.moulberry.axiom.editor.ImGuiHelper;
import com.moulberry.axiom.editor.widgets.SelectBlockWidget;
import com.moulberry.axiom.exceptions.FaultyImplementationError;
import com.moulberry.axiom.i18n.AxiomI18n;
import com.moulberry.axiom.noise.FBMNoise;
import com.moulberry.axiom.noise.MetaballNoise;
import com.moulberry.axiom.noise.NoiseInterface;
import com.moulberry.axiom.noise.SimplexNoise;
import com.moulberry.axiom.noise.SplatterNoise;
import com.moulberry.axiom.noise.VoronoiEdgesNoise;
import com.moulberry.axiom.noise.WhiteNoise;
import com.moulberry.axiom.noise.WorleyNoise;
import com.moulberry.axiom.utils.AutoCleaningDynamicTexture;
import com.moulberry.axiom.utils.BlockWithFloat;
import com.moulberry.axiom.utils.ColourUtils;
import com.moulberry.axiom.utils.NbtHelper;
import com.moulberry.axiom.utils.OkLabColourUtils;
import imgui.moulberry92.ImGui;
import imgui.moulberry92.type.ImString;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.ForkJoinTask;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.class_1011;
import net.minecraft.class_2246;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_2499;
import net.minecraft.class_2520;
import net.minecraft.class_2769;
import org.jetbrains.annotations.NotNull;

public class NoiseState {
   private NoiseInterface currentNoise = null;
   private AutoCleaningDynamicTexture previewTexture = null;
   private AutoCleaningDynamicTexture cumulativeDistributionTexture = null;
   private AutoCleaningDynamicTexture probabilityDensityTexture = null;
   private final int[] frequencyCounts = new int[64];
   private int frequencyIterations = 0;
   private int maxFrequency = 0;
   private boolean previewDirty = false;
   private boolean threeDimensionalMode = true;
   private boolean maskSurface = true;
   private boolean anisotropic = false;
   private boolean copyProperties = false;
   private boolean typeReplace = false;
   private final int[] noiseScaleX = new int[]{8};
   private final int[] noiseScaleY = new int[]{8};
   private final int[] noiseScaleZ = new int[]{8};
   private final int[] noiseType = new int[]{0};
   private final ImString noiseSeed = new ImString();
   private final int[] octaves = new int[]{1};
   private final float[] lacunarity = new float[]{2.0F};
   private final float[] gain = new float[]{0.5F};
   private final float[] jitter = new float[]{1.0F};
   private final float[] worleyFirstFactor = new float[]{-1.0F};
   private final float[] worleySecondFactor = new float[]{0.7F};
   private final float[] worleyThirdFactor = new float[]{0.3F};
   private final float[] metaballRange = new float[]{1.0F};
   private final int[] blockMode = new int[]{0};
   private final List<BlockWithFloat> blockThresholds = new ArrayList<>();
   private final SelectBlockWidget selectBlockWidget = new SelectBlockWidget(false);
   private static final int DEFAULT_RANDOM_VALUE = ThreadLocalRandom.current().nextInt();

   public NoiseState() {
      this.blockThresholds.add(new BlockWithFloat((CustomBlockState)class_2246.field_10340.method_9564(), new float[]{50.0F}, null));
      this.noiseSeed.set(String.valueOf(DEFAULT_RANDOM_VALUE), false);
   }

   public NoiseInterface createScaledNoiseInterface() {
      if (this.currentNoise == null) {
         Arrays.fill(this.frequencyCounts, 0);
         this.frequencyIterations = 0;
         this.maxFrequency = 0;
      }

      this.updateNoise();
      final NoiseInterface noiseInterface = this.currentNoise;
      final boolean threeDimensionalMode = this.threeDimensionalMode;
      final int scaleX = this.noiseType[0] == 4 ? 1 : this.noiseScaleX[0];
      final int scaleY = this.noiseType[0] == 4 ? 1 : (this.anisotropic ? this.noiseScaleY[0] : this.noiseScaleX[0]);
      final int scaleZ = this.noiseType[0] == 4 ? 1 : (this.anisotropic ? this.noiseScaleZ[0] : this.noiseScaleX[0]);
      return new NoiseInterface() {
         @Override
         public float evaluate(double x, double y) {
            return this.evaluate(x, y, 0.0);
         }

         @Override
         public float evaluate(double x, double y, double z) {
            return threeDimensionalMode ? noiseInterface.evaluate(x / scaleX, y / scaleY, z / scaleZ) : noiseInterface.evaluate(x / scaleX, z / scaleY);
         }
      };
   }

   public boolean isMaskSurface() {
      return this.maskSurface;
   }

   public boolean isCopyProperties() {
      return this.canCopyProperties() && this.copyProperties;
   }

   public boolean isTypeReplace() {
      return this.canTypeReplace() && this.typeReplace;
   }

   private boolean canCopyProperties() {
      for (BlockWithFloat blockThreshold : this.blockThresholds) {
         if (!blockThreshold.blockState().getProperties().isEmpty()) {
            return true;
         }
      }

      return false;
   }

   private boolean canTypeReplace() {
      for (BlockWithFloat blockThreshold : this.blockThresholds) {
         if (FamilyMap.getFamilyForBase(blockThreshold.blockState().getVanillaState().method_26204()) == null) {
            return false;
         }
      }

      return true;
   }

   private void updateFrequenciesWithSampling() {
      if (this.currentNoise == null) {
         this.updateNoise();
      }

      int scaleX = this.noiseType[0] == 4 ? 1 : this.noiseScaleX[0];
      int scaleY = this.noiseType[0] == 4 ? 1 : (this.anisotropic ? this.noiseScaleY[0] : this.noiseScaleX[0]);
      int scaleZ = this.noiseType[0] == 4 ? 1 : (this.anisotropic ? this.noiseScaleZ[0] : this.noiseScaleX[0]);
      this.updateFrequenciesWithSamplingForArray(this.frequencyCounts, scaleX, scaleY, scaleZ, this.threeDimensionalMode);

      for (int frequencyCount : this.frequencyCounts) {
         if (frequencyCount > this.maxFrequency) {
            this.maxFrequency = frequencyCount;
         }
      }

      this.frequencyIterations++;
   }

   private void updateFrequenciesWithSamplingForArray(int[] frequencyCounts, int scaleX, int scaleY, int scaleZ, boolean threeDimensionalMode) {
      if (this.currentNoise == null) {
         throw new FaultyImplementationError();
      }

      Random random = ThreadLocalRandom.current();

      for (int i = 0; i < 8192; i++) {
         int x = random.nextInt() & -1073741825;
         int y = random.nextInt() & -1073741825;
         float noise;
         if (threeDimensionalMode) {
            int z = random.nextInt() & -1073741825;
            noise = this.currentNoise.evaluate((x + 0.5) / scaleX, (y + 0.5) / scaleY, (z + 0.5) / scaleZ);
         } else {
            noise = this.currentNoise.evaluate((x + 0.5) / scaleX, (y + 0.5) / scaleY);
         }

         int index = Math.round(noise * (frequencyCounts.length - 1));
         frequencyCounts[index]++;
      }
   }

   private void updateNoise() {
      int octaves = this.octaves[0];
      String seedStr = ImGuiHelper.getString(this.noiseSeed).trim();
      int seed;
      if (seedStr.isEmpty()) {
         seed = DEFAULT_RANDOM_VALUE;
      } else {
         try {
            seed = Integer.parseInt(seedStr);
         } catch (NumberFormatException numberFormatException) {
            seed = 0;

            for (char c : seedStr.toCharArray()) {
               seed = 31 * seed + c;
            }
         }
      }
      this.currentNoise = switch (this.noiseType[0]) {
         case 0 -> {
            if (octaves <= 1) {
               yield new SimplexNoise(seed);
            } else {
               NoiseInterface[] noises = new NoiseInterface[octaves];

               for (int i = 0; i < octaves; i++) {
                  noises[i] = new SimplexNoise(seed + i);
               }

               yield new FBMNoise(this.lacunarity[0], this.gain[0], noises);
            }
         }
         case 1 -> {
            float jitter = this.jitter[0];
            if (octaves <= 1) {
               yield new VoronoiEdgesNoise(seed, jitter);
            } else {
               NoiseInterface[] noises = new NoiseInterface[octaves];

               for (int i = 0; i < octaves; i++) {
                  noises[i] = new VoronoiEdgesNoise(seed + 10L * i, jitter);
               }

               yield new FBMNoise(this.lacunarity[0], this.gain[0], noises);
            }
         }
         case 2 -> {
            float jitter = this.jitter[0];
            float firstFactor = this.worleyFirstFactor[0];
            float secondFactor = this.worleySecondFactor[0];
            float thirdFactor = this.worleyThirdFactor[0];
            if (octaves <= 1) {
               yield new WorleyNoise(seed, jitter, firstFactor, secondFactor, thirdFactor);
            } else {
               NoiseInterface[] noises = new NoiseInterface[octaves];

               for (int i = 0; i < octaves; i++) {
                  noises[i] = new WorleyNoise(seed + i, jitter, firstFactor, secondFactor, thirdFactor);
               }

               yield new FBMNoise(this.lacunarity[0], this.gain[0], noises);
            }
         }
         case 3 -> {
            float jitter = this.jitter[0];
            if (octaves <= 1) {
               yield new MetaballNoise(seed, jitter, this.metaballRange[0]);
            } else {
               NoiseInterface[] noises = new NoiseInterface[octaves];

               for (int i = 0; i < octaves; i++) {
                  noises[i] = new MetaballNoise(seed + i, jitter, this.metaballRange[0]);
               }

               yield new FBMNoise(this.lacunarity[0], this.gain[0], noises);
            }
         }
         case 4 -> new WhiteNoise(seed);
         case 5 -> {
            int scaleX = this.noiseScaleX[0];
            int scaleY = this.anisotropic ? this.noiseScaleY[0] : this.noiseScaleX[0];
            int scaleZ = this.anisotropic ? this.noiseScaleZ[0] : this.noiseScaleX[0];
            yield new SplatterNoise(seed, scaleX, scaleY, scaleZ);
         }
         default -> throw new FaultyImplementationError();
      };
   }

   public void fullySampleFrequencies() {
      int scaleX = this.noiseType[0] == 4 ? 1 : this.noiseScaleX[0];
      int scaleY = this.noiseType[0] == 4 ? 1 : (this.anisotropic ? this.noiseScaleY[0] : this.noiseScaleX[0]);
      int scaleZ = this.noiseType[0] == 4 ? 1 : (this.anisotropic ? this.noiseScaleZ[0] : this.noiseScaleX[0]);
      if (this.blockMode[0] == 0 && this.noiseType[0] != 4 && this.frequencyIterations < 128) {
         if (Runtime.getRuntime().availableProcessors() <= 1) {
            while (this.frequencyIterations < 128) {
               this.updateFrequenciesWithSampling();
            }
         } else {
            ForkJoinPool forkJoinPool = new ForkJoinPool();

            try {
               List<ForkJoinTask<int[]>> futures = new ArrayList<>();
               boolean threeDimensionalMode = this.threeDimensionalMode;
               int frequencyLength = this.frequencyCounts.length;
               int count = 128 - this.frequencyIterations;

               for (int i = 0; i < count; i++) {
                  ForkJoinTask<int[]> future = forkJoinPool.submit(() -> {
                     int[] samplesx = new int[frequencyLength];
                     this.updateFrequenciesWithSamplingForArray(samplesx, scaleX, scaleY, scaleZ, threeDimensionalMode);
                     return samplesx;
                  });
                  futures.add(future);
               }

               for (ForkJoinTask<int[]> future : futures) {
                  int[] samples = future.join();

                  for (int i = 0; i < samples.length; i++) {
                     this.frequencyCounts[i] = this.frequencyCounts[i] + samples[i];
                  }
               }

               for (int frequencyCount : this.frequencyCounts) {
                  if (frequencyCount > this.maxFrequency) {
                     this.maxFrequency = frequencyCount;
                  }
               }

               this.frequencyIterations = 128;
            } finally {
               forkJoinPool.shutdown();
            }
         }

         this.previewDirty = true;
      }
   }

   @NotNull
   public List<NoiseState.CalculatedBlockThreshold> calculateBlockThresholds() {
      List<NoiseState.CalculatedBlockThreshold> thresholdInformation = new ArrayList<>();
      List<BlockWithFloat> nonZeroBlockThresholds = new ArrayList<>();

      for (BlockWithFloat blockWithFloat : this.blockThresholds) {
         if (blockWithFloat.percentage()[0] > 1.0E-5) {
            nonZeroBlockThresholds.add(blockWithFloat);
         }
      }

      if (nonZeroBlockThresholds.isEmpty()) {
         return List.of();
      }

      if (this.blockMode[0] != 1 && this.noiseType[0] != 4) {
         float thresholdTotal = 0.0F;

         for (BlockWithFloat blockThreshold : nonZeroBlockThresholds) {
            thresholdTotal += blockThreshold.percentage()[0] / 100.0F;
         }

         if (thresholdTotal < 1.0F) {
            thresholdTotal = 1.0F;
         }

         float totalSamples = this.frequencyIterations * 8192;
         int thresholdIndex = 0;
         float thresholdAmount = nonZeroBlockThresholds.get(0).percentage()[0] / 100.0F / thresholdTotal;
         float currentAmount = 0.0F;
         float totalThreshold = thresholdAmount;

         label72:
         for (int frequencyIndex = 0; frequencyIndex < this.frequencyCounts.length; frequencyIndex++) {
            float oldCurrentAmount = currentAmount;

            for (currentAmount += this.frequencyCounts[frequencyIndex] / totalSamples; currentAmount >= thresholdAmount; totalThreshold += thresholdAmount) {
               float partialDistance = (thresholdAmount - oldCurrentAmount) / (currentAmount - oldCurrentAmount);
               float thresholdSum = (frequencyIndex - 1 + partialDistance) / 63.0F;
               if (totalThreshold > 0.995F && thresholdIndex == nonZeroBlockThresholds.size() - 1) {
                  thresholdSum = 1.0F;
               }

               int distanceFromEnd = nonZeroBlockThresholds.size() - 1 - thresholdIndex;
               float thresholdSumMax = 1.0F - 0.001F * distanceFromEnd;
               if (thresholdSum > thresholdSumMax) {
                  thresholdSum = thresholdSumMax;
               }

               int colour = Math.round(255.0F - 255.0F * thresholdIndex / nonZeroBlockThresholds.size());
               BlockWithFloat blockWithFloat = nonZeroBlockThresholds.get(thresholdIndex);
               thresholdInformation.add(
                  new NoiseState.CalculatedBlockThreshold(
                     thresholdSum, 0xFF000000 | colour * 65793, blockWithFloat.blockState(), blockWithFloat.randomProperties()
                  )
               );
               thresholdIndex++;
               currentAmount -= thresholdAmount;
               if (thresholdIndex >= nonZeroBlockThresholds.size()) {
                  break label72;
               }

               thresholdAmount = nonZeroBlockThresholds.get(thresholdIndex).percentage()[0] / 100.0F / thresholdTotal;
            }
         }

         if (thresholdIndex < nonZeroBlockThresholds.size()) {
            int colour = Math.round(255.0F - 255.0F * thresholdIndex / nonZeroBlockThresholds.size());
            BlockWithFloat blockWithFloat = nonZeroBlockThresholds.get(thresholdIndex);
            thresholdInformation.add(
               new NoiseState.CalculatedBlockThreshold(1.0F, 0xFF000000 | colour * 65793, blockWithFloat.blockState(), blockWithFloat.randomProperties())
            );
         }
      } else {
         float thresholdTotal = 0.0F;

         for (BlockWithFloat blockThreshold : nonZeroBlockThresholds) {
            thresholdTotal += blockThreshold.percentage()[0] / 100.0F;
         }

         if (thresholdTotal < 1.0F) {
            thresholdTotal = 1.0F;
         }

         float thresholdSum = 0.0F;

         for (int i = 0; i < nonZeroBlockThresholds.size(); i++) {
            BlockWithFloat blockThreshold = nonZeroBlockThresholds.get(i);
            thresholdSum += blockThreshold.percentage()[0] / 100.0F / thresholdTotal;
            if (thresholdSum > 0.99F && i == nonZeroBlockThresholds.size() - 1) {
               thresholdSum = 1.0F;
            }

            int colour = Math.round(255.0F - 255.0F * i / nonZeroBlockThresholds.size());
            thresholdInformation.add(
               new NoiseState.CalculatedBlockThreshold(
                  thresholdSum, 0xFF000000 | colour * 65793, blockThreshold.blockState(), blockThreshold.randomProperties()
               )
            );
         }
      }

      return thresholdInformation;
   }

   public boolean displayImguiOptions() {
      if (this.previewTexture == null) {
         this.previewTexture = new AutoCleaningDynamicTexture(64, 64, true);
         this.cumulativeDistributionTexture = new AutoCleaningDynamicTexture(256, 64, true);
         this.probabilityDensityTexture = new AutoCleaningDynamicTexture(256, 64, true);
      }

      boolean settingsChanged = false;
      boolean frequencyChanged = false;
      if (this.noiseType[0] != 4) {
         if (!this.anisotropic) {
            frequencyChanged |= ImGui.sliderScalar(AxiomI18n.get("axiom.tool.noise_painter.scale"), this.noiseScaleX, 1, 64, "%d");
         } else {
            frequencyChanged |= ImGui.sliderScalar(AxiomI18n.get("axiom.tool.noise_painter.scale") + " X", this.noiseScaleX, 1, 64, "%d");
            frequencyChanged |= ImGui.sliderScalar(AxiomI18n.get("axiom.tool.noise_painter.scale") + " Y", this.noiseScaleY, 1, 64, "%d");
            if (this.threeDimensionalMode) {
               frequencyChanged |= ImGui.sliderScalar(AxiomI18n.get("axiom.tool.noise_painter.scale") + " Z", this.noiseScaleZ, 1, 64, "%d");
            }
         }
      }

      if (ImGui.checkbox(AxiomI18n.get("axiom.tool.noise_painter.3d_mode"), this.threeDimensionalMode)) {
         this.threeDimensionalMode = !this.threeDimensionalMode;
         frequencyChanged = true;
      }

      ImGui.sameLine();
      if (ImGui.checkbox(AxiomI18n.get("axiom.tool.generic.mask_surface_short"), this.maskSurface)) {
         this.maskSurface = !this.maskSurface;
         settingsChanged = true;
      }

      if (this.noiseType[0] != 4) {
         ImGui.sameLine();
         if (ImGui.checkbox(AxiomI18n.get("axiom.tool.noise_painter.anisotropic"), this.anisotropic)) {
            this.anisotropic = !this.anisotropic;
            frequencyChanged = true;
         }
      }

      ImGuiHelper.separatorWithText(AxiomI18n.get("axiom.tool.generic.noise"));
      frequencyChanged |= ImGuiHelper.combo(
         "##NoiseCombo",
         this.noiseType,
         new String[]{
            AxiomI18n.get("axiom.tool.noise_painter.simplex_noise"),
            AxiomI18n.get("axiom.tool.noise_painter.voronoi_edges"),
            AxiomI18n.get("axiom.tool.noise_painter.worley_noise"),
            AxiomI18n.get("axiom.tool.noise_painter.metaball_noise"),
            AxiomI18n.get("axiom.tool.noise_painter.white_noise"),
            AxiomI18n.get("axiom.tool.noise_painter.splatter_noise")
         }
      );
      switch (this.noiseType[0]) {
         case 1:
            frequencyChanged |= ImGui.sliderFloat(AxiomI18n.get("axiom.tool.noise_painter.jitter"), this.jitter, 0.0F, 1.0F, "%.2f");
            break;
         case 2:
            frequencyChanged |= ImGui.sliderFloat(AxiomI18n.get("axiom.tool.noise_painter.jitter"), this.jitter, 0.0F, 1.0F, "%.2f");
            frequencyChanged |= ImGui.sliderFloat("W1", this.worleyFirstFactor, -1.0F, 1.0F, "%.2f");
            frequencyChanged |= ImGui.sliderFloat("W2", this.worleySecondFactor, -1.0F, 1.0F, "%.2f");
            frequencyChanged |= ImGui.sliderFloat("W3", this.worleyThirdFactor, -1.0F, 1.0F, "%.2f");
            break;
         case 3:
            frequencyChanged |= ImGui.sliderFloat(AxiomI18n.get("axiom.tool.noise_painter.jitter"), this.jitter, 0.0F, 1.0F, "%.2f");
            frequencyChanged |= ImGui.sliderFloat(AxiomI18n.get("axiom.tool.noise_painter.metaball_range"), this.metaballRange, 0.0F, 1.5F, "%.2f");
      }

      if (this.noiseType[0] != 4 && this.noiseType[0] != 5) {
         frequencyChanged |= ImGui.sliderInt(AxiomI18n.get("axiom.tool.noise_painter.octaves"), this.octaves, 1, 8);
         if (this.octaves[0] > 1) {
            frequencyChanged |= ImGui.sliderFloat(AxiomI18n.get("axiom.tool.noise_painter.lacunarity"), this.lacunarity, 1.0F, 3.0F);
            frequencyChanged |= ImGui.sliderFloat(AxiomI18n.get("axiom.tool.noise_painter.gain"), this.gain, 0.0F, 1.0F);
         }
      }

      settingsChanged |= ImGui.inputText(AxiomI18n.get("axiom.tool.generic.noise_seed"), this.noiseSeed);
      if (ImGui.button(AxiomI18n.get("axiom.tool.generic.noise_seed_do_randomize"))) {
         settingsChanged = true;
         this.noiseSeed.set(String.valueOf(ThreadLocalRandom.current().nextInt()), false);
      }

      ImGuiHelper.separatorWithText(AxiomI18n.get("axiom.tool.noise_painter.blocks"));
      settingsChanged |= ImGuiHelper.combo(
         AxiomI18n.get("axiom.tool.noise_painter.block_mode") + "##BlockMode",
         this.blockMode,
         new String[]{AxiomI18n.get("axiom.tool.noise_painter.block_mode_count"), AxiomI18n.get("axiom.tool.noise_painter.block_mode_threshold")}
      );
      BlockWithFloat.ExtraRenderType extraRenderType = this.blockMode[0] == 0
         ? BlockWithFloat.ExtraRenderType.PERCENTAGE
         : BlockWithFloat.ExtraRenderType.FLOAT;
      if (BlockWithFloat.renderList(this.blockThresholds, this.selectBlockWidget, extraRenderType, 1, true)) {
         settingsChanged = true;
      }

      if (this.canCopyProperties() && ImGui.checkbox(AxiomI18n.get("axiom.editorui.window.replace.copy_properties"), this.copyProperties)) {
         this.copyProperties = !this.copyProperties;
      }

      if (this.canTypeReplace() && ImGui.checkbox(AxiomI18n.get("axiom.contextmenu.type_replace"), this.typeReplace)) {
         this.typeReplace = !this.typeReplace;
      }

      settingsChanged |= frequencyChanged;
      if (frequencyChanged || this.currentNoise == null) {
         Arrays.fill(this.frequencyCounts, 0);
         this.frequencyIterations = 0;
         this.maxFrequency = 0;
         this.previewDirty = true;
      }

      if (settingsChanged || this.currentNoise == null) {
         this.updateNoise();
         this.previewDirty = true;
      }

      if (this.frequencyIterations < 128) {
         this.updateFrequenciesWithSampling();
         this.previewDirty = true;
      }

      if (this.previewDirty) {
         this.previewDirty = false;
         class_1011 pixels = this.previewTexture.method_4525();
         List<NoiseState.CalculatedBlockThreshold> colourInformation = this.calculateBlockThresholds();
         int scaleX = this.noiseType[0] == 4 ? 1 : this.noiseScaleX[0];
         int scaleY = this.noiseType[0] == 4 ? 1 : (this.anisotropic ? this.noiseScaleY[0] : this.noiseScaleX[0]);

         for (int x = 0; x < 64; x++) {
            for (int y = 0; y < 64; y++) {
               float noise;
               if (this.threeDimensionalMode) {
                  noise = this.currentNoise.evaluate((x + 0.5) / scaleX, (y + 0.5) / scaleY, 0.5);
               } else {
                  noise = this.currentNoise.evaluate((x + 0.5) / scaleX, (y + 0.5) / scaleY);
               }

               int argb = 0;

               for (NoiseState.CalculatedBlockThreshold information : colourInformation) {
                  if (noise <= information.threshold) {
                     class_243 lab = BlockColourMap.getLab(information.blockState.getVanillaState().method_26204());
                     if (lab == null) {
                        argb = information.argb;
                     } else {
                        argb = 0xFF000000 | OkLabColourUtils.lab2rgb(lab.field_1352, lab.field_1351, lab.field_1350);
                     }
                     break;
                  }
               }

               pixels.method_4305(x, y, ColourUtils.argbToAbgr(argb));
            }
         }

         this.previewTexture.method_4524();
         class_1011 cumulativePixels = this.cumulativeDistributionTexture.method_4525();
         class_1011 densityPixels = this.probabilityDensityTexture.method_4525();
         List<BlockWithFloat> nonZeroBlockThresholds = new ArrayList<>();

         for (BlockWithFloat blockWithFloat : this.blockThresholds) {
            if (blockWithFloat.percentage()[0] > 1.0E-5) {
               nonZeroBlockThresholds.add(blockWithFloat);
            }
         }

         boolean[] thresholdMarkers = new boolean[256];
         if (!nonZeroBlockThresholds.isEmpty()) {
            if (this.blockMode[0] != 1 && this.noiseType[0] != 4) {
               float thresholdTotal = 0.0F;

               for (BlockWithFloat blockThreshold : nonZeroBlockThresholds) {
                  thresholdTotal += blockThreshold.percentage()[0] / 100.0F;
               }

               if (thresholdTotal < 1.0F) {
                  thresholdTotal = 1.0F;
               }

               float totalSamples = this.frequencyIterations * 8192;
               int thresholdIndex = 0;
               float thresholdAmount = nonZeroBlockThresholds.get(0).percentage()[0] / 100.0F / thresholdTotal;
               float currentAmount = 0.0F;
               float totalThreshold = thresholdAmount;

               for (int frequencyIndex = 0; frequencyIndex < this.frequencyCounts.length; frequencyIndex++) {
                  float oldCurrentAmount = currentAmount;
                  currentAmount += this.frequencyCounts[frequencyIndex] / totalSamples;
                  if (currentAmount >= thresholdAmount) {
                     float partialDistance = (thresholdAmount - oldCurrentAmount) / (currentAmount - oldCurrentAmount);
                     float thresholdSum = (frequencyIndex - 1 + partialDistance) / 63.0F;
                     if (totalThreshold > 0.995F && thresholdIndex == nonZeroBlockThresholds.size() - 1) {
                        thresholdSum = 1.0F;
                     }

                     int lowerThreshold = Math.round(thresholdSum * 255.0F - 1.0F);
                     int upperThreshold = Math.round(thresholdSum * 255.0F + 1.0F);
                     if (lowerThreshold < 0) {
                        lowerThreshold = 0;
                     }

                     if (upperThreshold > 255) {
                        upperThreshold = 255;
                     }

                     for (int j = lowerThreshold; j <= upperThreshold; j++) {
                        thresholdMarkers[j] = true;
                     }

                     thresholdIndex++;
                     currentAmount -= thresholdAmount;
                     if (thresholdIndex >= nonZeroBlockThresholds.size()) {
                        break;
                     }

                     thresholdAmount = nonZeroBlockThresholds.get(thresholdIndex).percentage()[0] / 100.0F / thresholdTotal;
                     totalThreshold += thresholdAmount;
                  }
               }

               if (thresholdIndex < nonZeroBlockThresholds.size()) {
                  thresholdMarkers[254] = true;
                  thresholdMarkers[255] = true;
               }
            } else {
               float thresholdTotal = 0.0F;

               for (BlockWithFloat blockThreshold : nonZeroBlockThresholds) {
                  thresholdTotal += blockThreshold.percentage()[0] / 100.0F;
               }

               if (thresholdTotal < 1.0F) {
                  thresholdTotal = 1.0F;
               }

               float thresholdSum = 0.0F;

               for (int i = 0; i < nonZeroBlockThresholds.size(); i++) {
                  BlockWithFloat blockThreshold = nonZeroBlockThresholds.get(i);
                  thresholdSum += blockThreshold.percentage()[0] / 100.0F / thresholdTotal;
                  if (thresholdSum > 0.99F && i == nonZeroBlockThresholds.size() - 1) {
                     thresholdSum = 1.0F;
                  }

                  if (thresholdSum > 1.0F) {
                     thresholdSum = 1.0F;
                  }

                  int lowerThreshold = Math.round(thresholdSum * 255.0F - 1.0F);
                  int upperThreshold = Math.round(thresholdSum * 255.0F + 1.0F);
                  if (lowerThreshold < 0) {
                     lowerThreshold = 0;
                  }

                  if (upperThreshold > 255) {
                     upperThreshold = 255;
                  }

                  for (int j = lowerThreshold; j <= upperThreshold; j++) {
                     thresholdMarkers[j] = true;
                  }
               }
            }
         }

         int minSize = 0;
         if (this.noiseType[0] == 3 && this.metaballRange[0] > 0.0F) {
            minSize = 1;
         }

         float sum = 0.0F;
         float[] cumulative = new float[256];

         for (int x = 0; x < 256; x++) {
            float indexF = x / 255.0F * 63.0F;
            int indexLower = (int)Math.floor(indexF);
            int indexUpper = (int)Math.ceil(indexF);
            float frac = indexF - indexLower;
            float frequencyCountLower = this.frequencyCounts[indexLower];
            float frequencyCountUpper = this.frequencyCounts[indexUpper];
            float count = frequencyCountLower * (1.0F - frac) + frequencyCountUpper * frac;
            sum += count;
            cumulative[x] = sum;
            int size = (int)Math.floor(count / this.maxFrequency * 64.0F);
            if (size > 64) {
               size = 64;
            }

            if (size < minSize) {
               size = minSize;
            }

            int set = -1;
            int unset = -16777216;
            if (thresholdMarkers[x]) {
               set = -65536;
               unset = -8388608;
            }

            for (int y = 0; y < size; y++) {
               densityPixels.method_4305(x, y, ColourUtils.argbToAbgr(set));
            }

            for (int y = size; y < 64; y++) {
               densityPixels.method_4305(x, y, ColourUtils.argbToAbgr(unset));
            }
         }

         for (int x = 0; x < 256; x++) {
            int size = (int)Math.floor(cumulative[x] / sum * 64.0F);
            if (size > 64) {
               size = 64;
            }

            if (size < minSize) {
               size = minSize;
            }

            int set = -1;
            int unset = -16777216;
            if (thresholdMarkers[x]) {
               set = -65536;
               unset = -8388608;
            }

            for (int y = 0; y < size; y++) {
               cumulativePixels.method_4305(x, y, ColourUtils.argbToAbgr(set));
            }

            for (int y = size; y < 64; y++) {
               cumulativePixels.method_4305(x, y, ColourUtils.argbToAbgr(unset));
            }
         }

         this.cumulativeDistributionTexture.method_4524();
         this.probabilityDensityTexture.method_4524();
      }

      return settingsChanged;
   }

   public void displayNoisePreviews() {
      ImGuiHelper.separatorWithText(AxiomI18n.get("axiom.tool.noise_painter.noise_preview"));
      ImGui.image(ImGuiHelper.textureId(this.previewTexture), 256.0F, 256.0F, 0.0F, 1.0F, 1.0F, 0.0F);
      ImGuiHelper.separatorWithText(AxiomI18n.get("axiom.tool.noise_painter.cumulative_distribution"));
      ImGui.image(ImGuiHelper.textureId(this.cumulativeDistributionTexture), 256.0F, 64.0F, 0.0F, 1.0F, 1.0F, 0.0F);
      ImGuiHelper.separatorWithText(AxiomI18n.get("axiom.tool.noise_painter.probability_density"));
      ImGui.image(ImGuiHelper.textureId(this.probabilityDensityTexture), 256.0F, 64.0F, 0.0F, 1.0F, 1.0F, 0.0F);
   }

   public void writeSettings(class_2487 tag) {
      tag.method_10556("ThreeDimensional", this.threeDimensionalMode);
      tag.method_10556("MaskSurface", this.maskSurface);
      tag.method_10556("Anisotropic", this.anisotropic);
      tag.method_10569("NoiseScaleX", this.noiseScaleX[0]);
      tag.method_10569("NoiseScaleY", this.noiseScaleY[0]);
      tag.method_10569("NoiseScaleZ", this.noiseScaleZ[0]);
      tag.method_10569("NoiseType", this.noiseType[0]);
      tag.method_10582("NoiseSeed", ImGuiHelper.getString(this.noiseSeed));
      tag.method_10569("Octaves", this.octaves[0]);
      tag.method_10548("Lacunarity", this.lacunarity[0]);
      tag.method_10548("Gain", this.gain[0]);
      tag.method_10548("Jitter", this.jitter[0]);
      tag.method_10548("W1", this.worleyFirstFactor[0]);
      tag.method_10548("W2", this.worleySecondFactor[0]);
      tag.method_10548("W3", this.worleyThirdFactor[0]);
      tag.method_10548("MetaballRange", this.metaballRange[0]);
      tag.method_10569("BlockMode", this.blockMode[0]);
      class_2499 blockThresholds = new class_2499();

      for (BlockWithFloat blockWithFloat : this.blockThresholds) {
         class_2487 blockWithFloatTag = new class_2487();
         blockWithFloatTag.method_10582("Block", ServerCustomBlocks.serialize(blockWithFloat.blockState()));
         blockWithFloatTag.method_10548("Percentage", blockWithFloat.percentage()[0]);
         blockThresholds.add(blockWithFloatTag);
      }

      tag.method_10566("BlockThresholds", blockThresholds);
   }

   public void loadSettings(class_2487 tag) {
      this.threeDimensionalMode = VersionUtilsNbt.helperCompoundTagGetBooleanOr(tag, "ThreeDimensional", true);
      this.maskSurface = VersionUtilsNbt.helperCompoundTagGetBooleanOr(tag, "MaskSurface", true);
      this.anisotropic = VersionUtilsNbt.helperCompoundTagGetBooleanOr(tag, "Anisotropic", false);
      this.noiseScaleX[0] = VersionUtilsNbt.helperCompoundTagGetIntOr(tag, "NoiseScaleX", 8);
      this.noiseScaleY[0] = VersionUtilsNbt.helperCompoundTagGetIntOr(tag, "NoiseScaleY", 8);
      this.noiseScaleZ[0] = VersionUtilsNbt.helperCompoundTagGetIntOr(tag, "NoiseScaleZ", 8);
      this.noiseType[0] = VersionUtilsNbt.helperCompoundTagGetIntOr(tag, "NoiseType", 0);
      this.noiseSeed.set(VersionUtilsNbt.helperCompoundTagGetStringOr(tag, "NoiseSeed", String.valueOf(DEFAULT_RANDOM_VALUE)), false);
      this.octaves[0] = VersionUtilsNbt.helperCompoundTagGetIntOr(tag, "Octaves", 1);
      this.lacunarity[0] = VersionUtilsNbt.helperCompoundTagGetFloatOr(tag, "Lacunarity", 2.0F);
      this.gain[0] = VersionUtilsNbt.helperCompoundTagGetFloatOr(tag, "Gain", 0.5F);
      this.jitter[0] = VersionUtilsNbt.helperCompoundTagGetFloatOr(tag, "Jitter", 1.0F);
      this.worleyFirstFactor[0] = VersionUtilsNbt.helperCompoundTagGetFloatOr(tag, "W1", -1.0F);
      this.worleySecondFactor[0] = VersionUtilsNbt.helperCompoundTagGetFloatOr(tag, "W2", 0.7F);
      this.worleyThirdFactor[0] = VersionUtilsNbt.helperCompoundTagGetFloatOr(tag, "W3", 0.3F);
      this.metaballRange[0] = VersionUtilsNbt.helperCompoundTagGetFloatOr(tag, "MetaballRange", 1.0F);
      this.blockMode[0] = VersionUtilsNbt.helperCompoundTagGetIntOr(tag, "BlockMode", 0);
      this.blockThresholds.clear();

      for (class_2520 blockPercentageTag : NbtHelper.getList(tag, "BlockThresholds", 10)) {
         class_2487 blockPercentage = (class_2487)blockPercentageTag;
         String block = VersionUtilsNbt.helperCompoundTagGetString(blockPercentage, "Block").get();
         float percentage = VersionUtilsNbt.helperCompoundTagGetFloat(blockPercentage, "Percentage").get();
         this.blockThresholds
            .add(
               new BlockWithFloat(
                  Objects.requireNonNullElse(ServerCustomBlocks.deserialize(block), (CustomBlockState)class_2246.field_10340.method_9564()),
                  new float[]{percentage},
                  null
               )
            );
      }

      if (this.blockThresholds.isEmpty()) {
         this.blockThresholds.add(new BlockWithFloat((CustomBlockState)class_2246.field_10340.method_9564(), new float[]{50.0F}, null));
      }

      this.currentNoise = null;
   }

   public record CalculatedBlockThreshold(float threshold, int argb, CustomBlockState blockState, Set<class_2769<?>> randomizedProperties) {
   }
}

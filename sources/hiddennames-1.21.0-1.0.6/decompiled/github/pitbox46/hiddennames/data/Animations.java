package github.pitbox46.hiddennames.data;

import github.pitbox46.hiddennames.HiddenNames;
import java.util.Random;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.IntStream;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.FastColor.ARGB32;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.apache.commons.lang3.RandomStringUtils;

public class Animations {
   public static final DeferredRegister<Animation> ANIMATIONS = DeferredRegister.create(HiddenNames.ANIMATION_REGISTRY, "hiddennames");
   public static final Supplier<Animation> NO_ANIMATION = register("null", input -> new Animation.Return(input.displayName(), true));
   public static final Supplier<Animation> HIDDEN = register("hidden", input -> new Animation.Return(input.ogName(), false));
   public static final Supplier<Animation> BREATHE = register(
      "breathe",
      input -> {
         int amp = 60;
         int cycle = 180;
         Component displayName = input.displayName();
         TextColor color = displayName.getStyle().getColor();
         if (color == null) {
            color = TextColor.fromLegacyFormat(ChatFormatting.WHITE);
         }

         int primaryColor = color.getValue();
         int red = ARGB32.red(primaryColor);
         int green = ARGB32.green(primaryColor);
         int blue = ARGB32.blue(primaryColor);
         double sin = Math.sin(input.tick() % 360L * 2L * Math.PI / cycle);
         double newRed = red + amp * sin;
         double newGreen = green + amp * sin;
         double newBlue = blue + amp * sin;
         MutableComponent newName = displayName.copy();
         newName.setStyle(
            displayName.getStyle().withColor(TextColor.fromRgb(ARGB32.color(255, roundToByte(newRed), roundToByte(newGreen), roundToByte(newBlue))))
         );
         return new Animation.Return(newName, true);
      }
   );
   public static final Supplier<Animation> RAINBOW = register(
      "rainbow",
      input -> {
         Component displayName = input.displayName();
         MutableComponent newName = Component.literal("");
         int i = 0;

         for (char c : displayName.getString().toCharArray()) {
            newName.append(
               Component.literal(String.valueOf(c))
                  .setStyle(Style.EMPTY.withColor(TextColor.fromRgb(Mth.hsvToRgb((float)((input.tick() + 3 * i) % 180L) / 180.0F, 1.0F, 1.0F))))
            );
            i++;
         }

         return new Animation.Return(newName, true);
      }
   );
   public static final Supplier<Animation> CYCLE = register("cycle", input -> {
      Component displayName = input.displayName();
      int toNext = 80;
      Random rng = new Random(input.player().getId());
      IntStream stream = rng.ints();
      TextColor color1 = TextColor.fromRgb(stream.skip(input.tick() / toNext).findFirst().orElseThrow());
      TextColor color2 = TextColor.fromRgb(rng.nextInt());
      MutableComponent newName = displayName.copy();
      newName.setStyle(newName.getStyle().withColor(blendColors(color1, color2, (float)(toNext - input.tick() % toNext) / toNext)));
      return new Animation.Return(newName, true);
   });
   public static final Supplier<Animation> RANDOM = register("random", input -> {
      int toNext = 15;
      Random rng = new Random(input.player().getId() * (input.tick() / toNext));
      String name = RandomStringUtils.random(rng.nextInt(3, 10), 32, 127, false, false, null, rng);
      MutableComponent newName = Component.literal("");

      for (char c : name.toCharArray()) {
         newName.append(Component.literal(String.valueOf(c)).setStyle(Style.EMPTY.withColor(TextColor.fromRgb(rng.nextInt()))));
      }

      return new Animation.Return(newName, true);
   });

   public static Supplier<Animation> register(String name, Function<Animation.Input, Animation.Return> renderer) {
      return ANIMATIONS.register(name, () -> new Animation(ResourceLocation.fromNamespaceAndPath("hiddennames", name), renderer));
   }

   private static int roundToByte(double number) {
      if (number < 0.0) {
         return 0;
      } else {
         return number > 255.0 ? 255 : (int)Math.round(number);
      }
   }

   private static TextColor blendColors(TextColor primary, TextColor secondary, float percent) {
      if (percent > 1.0F) {
         percent = 1.0F;
      }

      if (percent < 0.0F) {
         percent = 0.0F;
      }

      int red = (int)(ARGB32.red(primary.getValue()) * percent + ARGB32.red(secondary.getValue()) * (1.0F - percent));
      int green = (int)(ARGB32.green(primary.getValue()) * percent + ARGB32.green(secondary.getValue()) * (1.0F - percent));
      int blue = (int)(ARGB32.blue(primary.getValue()) * percent + ARGB32.blue(secondary.getValue()) * (1.0F - percent));
      return TextColor.fromRgb(ARGB32.color(255, red, green, blue));
   }
}

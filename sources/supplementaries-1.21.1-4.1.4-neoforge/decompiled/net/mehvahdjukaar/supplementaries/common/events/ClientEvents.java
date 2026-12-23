package net.mehvahdjukaar.supplementaries.common.events;

import com.mojang.blaze3d.platform.NativeImage;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;
import net.mehvahdjukaar.moonlight.api.client.texture_renderer.DynamicTextureRenderer;
import net.mehvahdjukaar.moonlight.api.client.texture_renderer.RenderableDynamicTexture;
import net.mehvahdjukaar.moonlight.api.item.additional_placements.AdditionalItemPlacementsAPI;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.moonlight.api.platform.network.NetworkHelper;
import net.mehvahdjukaar.supplementaries.client.MobHeadShadersManager;
import net.mehvahdjukaar.supplementaries.client.cannon.CannonController;
import net.mehvahdjukaar.supplementaries.client.hud.SelectableContainerItemHud;
import net.mehvahdjukaar.supplementaries.client.renderers.CapturedMobCache;
import net.mehvahdjukaar.supplementaries.client.renderers.entities.funny.PickleData;
import net.mehvahdjukaar.supplementaries.client.screens.ConfigButton;
import net.mehvahdjukaar.supplementaries.client.screens.WelcomeMessageScreen;
import net.mehvahdjukaar.supplementaries.common.block.blocks.AbstractRopeBlock;
import net.mehvahdjukaar.supplementaries.common.block.tiles.CannonBlockTile;
import net.mehvahdjukaar.supplementaries.common.entities.IPartyCreeper;
import net.mehvahdjukaar.supplementaries.common.entities.IQuiverEntity;
import net.mehvahdjukaar.supplementaries.common.events.overrides.InteractEventsHandler;
import net.mehvahdjukaar.supplementaries.common.events.overrides.SuppAdditionalPlacement;
import net.mehvahdjukaar.supplementaries.common.misc.map_data.MapTintColorsClient;
import net.mehvahdjukaar.supplementaries.common.misc.map_data.MapTintColorsHandler;
import net.mehvahdjukaar.supplementaries.common.network.SyncEquippedQuiverPacket;
import net.mehvahdjukaar.supplementaries.common.network.SyncPartyCreeperPacket;
import net.mehvahdjukaar.supplementaries.configs.ClientConfigs;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class ClientEvents {
   protected static final MutableComponent PLACEABLE_TOOLTIP = Component.translatable("message.supplementaries.placeable")
      .withStyle(ChatFormatting.DARK_GRAY)
      .withStyle(ChatFormatting.ITALIC);
   private static boolean isOnRope;
   private static double wobble;
   private static boolean preventShiftTillNextKeyUp = false;

   public static void onItemTooltip(ItemStack itemStack, TooltipContext tooltipContext, TooltipFlag tooltipFlag, List<Component> components) {
      if (ClientConfigs.General.TOOLTIP_HINTS.get()) {
         InteractEventsHandler.addOverrideTooltips(itemStack, tooltipFlag, components);
      }

      if (ClientConfigs.General.PLACEABLE_TOOLTIP.get() && AdditionalItemPlacementsAPI.getBehavior(itemStack.getItem()) instanceof SuppAdditionalPlacement) {
         components.add(PLACEABLE_TOOLTIP);
      }
   }

   public static void addConfigButton(
      Screen screen, List<? extends GuiEventListener> listeners, Consumer<AbstractWidget> adder, Consumer<AbstractWidget> remover
   ) {
      if (ClientConfigs.General.CONFIG_BUTTON.get()) {
         ConfigButton.setupConfigButton(screen, listeners, adder, remover);
      }
   }

   public static void onFirstScreen(Screen screen) {
      Screen newScreen = screen;
      if (CompatHandler.OPTIFINE) {
         boolean disabled = ClientConfigs.General.NO_OPTIFINE_WARN.get();
         if (new Random().nextFloat() < 0.05F) {
            disabled = !disabled;
         }

         if (!disabled) {
            newScreen = WelcomeMessageScreen.createOptifine(newScreen);
         }
      }

      newScreen = WelcomeMessageScreen.setup(newScreen);
      if (!ClientConfigs.General.NO_INCOMPATIBLE_MODS.get() && WelcomeMessageScreen.hasIncompat() && !PlatHelper.isDev()) {
         newScreen = WelcomeMessageScreen.createIncompatibleMods(newScreen);
      }

      if (newScreen != screen) {
         Minecraft.getInstance().setScreen(newScreen);
      }
   }

   public static boolean onMouseScrolled(double dy) {
      return SelectableContainerItemHud.getInstance().onMouseScrolled(dy) ? true : CannonController.onMouseScrolled(dy);
   }

   public static RenderableDynamicTexture requestFlatItemTexture(
      ResourceLocation id, Item item, int size, @Nullable Consumer<NativeImage> postProcessing, boolean updateEachFrame
   ) {
      return DynamicTextureRenderer.requestTexture(id, size, t -> {
         DynamicTextureRenderer.drawAsInGUI(t, g -> {
            g.pose().translate(8.0F, 8.0F, 0.0F);
            g.pose().scale(0.8888889F, 0.8888889F, 1.0F);
            g.pose().translate(-8.0F, -8.0F, 0.0F);
            g.renderFakeItem(item.getDefaultInstance(), 0, 0);
         });
         if (postProcessing != null) {
            t.download();
            NativeImage img = t.getPixels();
            postProcessing.accept(img);
            t.upload();
         }
      }, updateEachFrame);
   }

   public static void onClientTick(Minecraft minecraft) {
      if (!minecraft.isPaused() && minecraft.level != null) {
         CapturedMobCache.tickCrystal();
         Player p = minecraft.player;
         if (p != null) {
            checkIfOnRope(p);
            MobHeadShadersManager.INSTANCE.applyMobHeadShaders(p, minecraft);
            CannonController.onClientTick(minecraft);
         }
      }
   }

   public static void onDisconnect() {
      PickleData.onPlayerLogOff();
      CapturedMobCache.clear();
      MapTintColorsClient.clearColorCache();
      MapTintColorsHandler.clearIdCache();
   }

   public static double getRopeWobble(double partialTicks) {
      Player p = Minecraft.getInstance().player;
      if (p != null && !Minecraft.getInstance().isPaused() && !p.isSpectator() && (isOnRope || wobble != 0.0)) {
         double period = ClientConfigs.Blocks.ROPE_WOBBLE_PERIOD.get();
         double newWobble = (p.tickCount + partialTicks) / period % 1.0;
         if (!isOnRope && newWobble < wobble) {
            wobble = 0.0;
         } else {
            wobble = newWobble;
         }

         return Mth.sin((float)(wobble * 2.0 * Math.PI)) * ClientConfigs.Blocks.ROPE_WOBBLE_AMPLITUDE.get();
      } else {
         return 0.0;
      }
   }

   private static void checkIfOnRope(Player p) {
      BlockState state = p.getBlockStateOn();
      isOnRope = (p.getX() != p.xOld || p.getZ() != p.zOld)
         && state.getBlock() instanceof AbstractRopeBlock rb
         && !rb.hasConnection(Direction.UP, state)
         && (p.getY() + 500.0) % 1.0 >= AbstractRopeBlock.COLLISION_SHAPE.max(Axis.Y);
   }

   public static void onEntityLoad(Entity entity, Level clientLevel) {
      if (entity instanceof AbstractSkeleton && entity instanceof IQuiverEntity q) {
         NetworkHelper.sendToServer(new SyncEquippedQuiverPacket(entity, q));
      }

      if (entity instanceof IPartyCreeper && entity instanceof Creeper c) {
         NetworkHelper.sendToServer(new SyncPartyCreeperPacket(c));
      }
   }

   public static void onExplosion(Explosion explosion) {
   }

   public static boolean cancelKeyPress(int key, int scancode, int action, int modifiers) {
      return Minecraft.getInstance().level == null
         ? false
         : SelectableContainerItemHud.getInstance().onKeyPressed(key, action, modifiers) || CannonController.onEarlyKeyPress(key, scancode, action, modifiers);
   }

   public static void modifyInputUpdate(Input instance, LocalPlayer player) {
      if (CannonController.isActive()) {
         CannonController.onInputUpdate(instance);
         preventShiftTillNextKeyUp = true;
      } else if (CannonBlockTile.riddenBy(player) != null) {
         instance.up = false;
         instance.down = false;
         instance.left = false;
         instance.right = false;
         instance.forwardImpulse = 0.0F;
         instance.leftImpulse = 0.0F;
         instance.jumping = false;
         instance.shiftKeyDown = false;
         preventShiftTillNextKeyUp = true;
      } else if (preventShiftTillNextKeyUp) {
         if (!instance.shiftKeyDown) {
            preventShiftTillNextKeyUp = false;
         } else {
            instance.shiftKeyDown = false;
         }
      }
   }
}

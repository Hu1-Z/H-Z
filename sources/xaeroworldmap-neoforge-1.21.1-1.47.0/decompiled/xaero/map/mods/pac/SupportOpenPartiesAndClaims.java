package xaero.map.mods.pac;

import com.mojang.blaze3d.platform.InputConstants.Type;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import xaero.lib.client.controls.util.KeyMappingUtils;
import xaero.map.MapProcessor;
import xaero.map.WorldMap;
import xaero.map.controls.ControlsRegister;
import xaero.map.gui.GuiMap;
import xaero.map.gui.MapTileSelection;
import xaero.map.gui.dropdown.rightclick.RightClickOption;
import xaero.map.highlight.HighlighterRegistry;
import xaero.map.mods.SupportMods;
import xaero.map.mods.pac.gui.claim.ClaimResultElementManager;
import xaero.map.mods.pac.gui.claim.element.ClaimResultElementRenderer;
import xaero.map.mods.pac.gui.claim.result.ClientClaimResultListener;
import xaero.map.mods.pac.highlight.ClaimsHighlighter;
import xaero.map.mods.pac.party.OPACPlayerTrackerSystem;
import xaero.map.radar.tracker.PlayerTrackerMapElement;
import xaero.pac.client.api.OpenPACClientAPI;
import xaero.pac.client.claims.api.IClientClaimsManagerAPI;
import xaero.pac.client.parties.party.api.IClientPartyAPI;
import xaero.pac.client.parties.party.api.IClientPartyStorageAPI;
import xaero.pac.client.player.config.api.IPlayerConfigClientStorageManagerAPI;
import xaero.pac.client.world.api.IClientWorldDataAPI;
import xaero.pac.client.world.capability.api.ClientWorldCapabilityTypes;
import xaero.pac.client.world.capability.api.ClientWorldMainCapabilityAPI;
import xaero.pac.common.claims.player.api.IPlayerChunkClaimAPI;
import xaero.pac.common.claims.player.api.IPlayerClaimInfoAPI;
import xaero.pac.common.claims.player.api.IPlayerDimensionClaimsAPI;
import xaero.pac.common.parties.party.api.IPartyMemberDynamicInfoSyncableAPI;

public class SupportOpenPartiesAndClaims {
   public static final Component CLAIMS_MESSAGE_SOURCE = Component.literal("Claims");
   private final OpenPACClientAPI api = OpenPACClientAPI.get();
   private final IClientClaimsManagerAPI claimsManager = this.api.getClaimsManager();
   private final IClientPartyStorageAPI partyStorage = this.api.getClientPartyStorage();
   private final IPlayerConfigClientStorageManagerAPI playerConfigs = this.api.getPlayerConfigClientStorageManager();
   private final ClaimResultElementManager claimResultElementManager = ClaimResultElementManager.Builder.begin().setPac(this).build();
   private final ClaimResultElementRenderer claimResultElementRenderer = ClaimResultElementRenderer.Builder.begin()
      .setManager(this.claimResultElementManager)
      .build();
   private boolean serverModDetected;

   public void register() {
      this.claimsManager.getTracker().register(new ClientClaimChangeListener());
      this.claimsManager.getClaimResultTracker().register(new ClientClaimResultListener());
      WorldMap.playerTrackerSystemManager.register("openpartiesandclaims", new OPACPlayerTrackerSystem(this));
   }

   public IPlayerChunkClaimAPI claimAt(ResourceLocation dimension, int chunkX, int chunkZ) {
      return this.claimsManager.get(dimension, chunkX, chunkZ);
   }

   public void onMapRender(
      Minecraft mc,
      PoseStack matrixStack,
      int scaledMouseX,
      int scaledMouseY,
      float partialTicks,
      ResourceLocation dimension,
      int highlightChunkX,
      int highlightChunkZ
   ) {
   }

   public boolean isFromParty(UUID playerId) {
      IClientPartyAPI party = this.partyStorage.getParty();
      return party == null ? false : this.partyStorage.getParty().getMemberInfo(playerId) != null;
   }

   public void openPlayerConfigScreen(Screen escape, Screen parent, PlayerTrackerMapElement<?> player) {
      if (player.getPlayerId().equals(Minecraft.getInstance().player.getUUID())) {
         this.playerConfigs.openMyPlayerConfigScreen(escape, parent);
      } else {
         PlayerInfo info = Minecraft.getInstance().getConnection().getPlayerInfo(player.getPlayerId());
         if (info != null) {
            this.playerConfigs.openOtherPlayerConfigScreen(escape, parent, info.getProfile().getName());
         }
      }
   }

   public boolean onMapKeyPressed(Type type, int code, GuiMap screen) {
      if (KeyMappingUtils.inputMatches(type, code, this.getPacClaimsKeyBinding(), 0)) {
         screen.onClaimsButton(null);
         return true;
      } else if (KeyMappingUtils.inputMatches(type, code, this.api.getKeyBindings().getOpenModMenuKeyBinding(), 0)) {
         this.api.openMainMenuScreen(screen, screen);
         return true;
      } else {
         return false;
      }
   }

   public String getControlsTooltip() {
      return I18n.get("gui.xaero_box_controls_pac", new Object[]{KeyMappingUtils.getKeyName(this.api.getKeyBindings().getOpenModMenuKeyBinding())});
   }

   public void registerHighlighters(HighlighterRegistry highlightRegistry) {
      highlightRegistry.register(new ClaimsHighlighter(this.claimsManager));
   }

   public int getClaimDistance() {
      return this.claimsManager.getMaxClaimDistance();
   }

   public ClaimResultElementManager getClaimResultElementManager() {
      return this.claimResultElementManager;
   }

   public ClaimResultElementRenderer getCaimResultElementRenderer() {
      return this.claimResultElementRenderer;
   }

   public void onMapChange(boolean changedDimension) {
      if (changedDimension) {
         this.claimResultElementManager.clear();
      }
   }

   public void addRightClickOptions(
      GuiMap screen, ArrayList<RightClickOption> options, ResourceKey<Level> rightClickDim, MapTileSelection mapTileSelection, final MapProcessor mapProcessor
   ) {
      if (mapTileSelection != null) {
         if (rightClickDim == null) {
            return;
         }

         final Minecraft mc = Minecraft.getInstance();
         if (!this.claimsManager.isAdminMode() && rightClickDim != mc.level.dimension()) {
            options.add(new RightClickOption("gui.xaero_pac_claim_selection_out_of_dimension", options.size(), screen) {
               @Override
               public void onAction(Screen screen) {
               }
            });
            return;
         }

         final ResourceLocation dim = rightClickDim.location();
         boolean canClaim = false;
         boolean canUnclaim = false;
         boolean canUnforceload = false;
         boolean canForceload = false;
         boolean canAnchor = false;
         boolean canUnanchor = false;
         int fromX = mc.player.chunkPosition().x;
         int fromZ = mc.player.chunkPosition().z;
         int left = mapTileSelection.getLeft();
         int top = mapTileSelection.getTop();
         int right = mapTileSelection.getRight();
         int bottom = mapTileSelection.getBottom();
         if (!this.claimsManager.isAdminMode()) {
            int maxClaimDistance = this.claimsManager.getMaxClaimDistance();
            if (left < fromX - maxClaimDistance) {
               left = fromX - maxClaimDistance;
            }

            if (top < fromZ - maxClaimDistance) {
               top = fromZ - maxClaimDistance;
            }

            if (right > fromX + maxClaimDistance) {
               right = fromX + maxClaimDistance;
            }

            if (bottom > fromZ + maxClaimDistance) {
               bottom = fromZ + maxClaimDistance;
            }
         }

         int width = right - left + 1;
         int height = bottom - top + 1;
         int areaSize = width * height;
         final boolean largeArea = width > 0 && height > 0 && areaSize >= 512;
         if (width > 0 && height > 0 && areaSize >= 1089) {
            canClaim = true;
            canUnclaim = true;
            canUnforceload = true;
            canForceload = true;
         } else {
            IPlayerChunkClaimAPI potentialClaimState = this.claimsManager.getPotentialClaimStateReflection();
            if (this.claimsManager.usingAnchorBasedClaiming() && areaSize == 1) {
               IPlayerChunkClaimAPI claim = this.claimsManager.get(dim, left, top);
               if (claim == null) {
                  canAnchor = true;
               } else {
                  IPlayerClaimInfoAPI playerClaimInfoAPI = this.claimsManager.getPlayerInfo(claim.getPlayerId());
                  IPlayerDimensionClaimsAPI playerDimensionClaimsAPI = playerClaimInfoAPI.ensureDimension(dim);
                  boolean anchor = playerDimensionClaimsAPI.getAnchors().contains(new ChunkPos(left, top));
                  if (anchor) {
                     canUnanchor = true;
                  }

                  if (!anchor || potentialClaimState == null || !potentialClaimState.getPlayerId().equals(claim.getPlayerId())) {
                     canAnchor = true;
                  }
               }
            }

            label131:
            for (int x = left; x <= right; x++) {
               for (int z = top; z <= bottom; z++) {
                  IPlayerChunkClaimAPI claim = this.claimsManager.get(dim, x, z);
                  if (claim == null || potentialClaimState == null || !potentialClaimState.isSameClaimType(claim)) {
                     canClaim = true;
                  }

                  if (claim != null) {
                     canUnclaim = true;
                     if (claim.isForceloadable()) {
                        canUnforceload = true;
                     } else {
                        canForceload = true;
                     }
                  }

                  if (canClaim && canUnclaim && canUnforceload && canForceload) {
                     break label131;
                  }
               }
            }
         }

         final int reqLeft = left;
         final int reqTop = top;
         final int reqRight = right;
         final int reqBottom = bottom;
         final Component interruptOptionName = Component.translatable("gui.xaero_pac_interrupt_claiming").withStyle(ChatFormatting.GOLD);
         if (canClaim) {
            options.add(
               new RightClickOption("gui.xaero_pac_claim_chunks", options.size(), screen) {
                  @Override
                  public void onAction(Screen screen) {
                     if (largeArea) {
                        mapProcessor.getMessageBox()
                           .addMessageWithSource(
                              SupportOpenPartiesAndClaims.CLAIMS_MESSAGE_SOURCE,
                              Component.translatable("gui.xaero_pac_requested_large_claim", new Object[]{interruptOptionName})
                           );
                     }

                     SupportOpenPartiesAndClaims.this.claimsManager.requestAreaClaim(dim, reqLeft, reqTop, reqRight, reqBottom, null);
                  }
               }
            );
         }

         if (canUnclaim) {
            options.add(
               new RightClickOption("gui.xaero_pac_unclaim_chunks", options.size(), screen) {
                  @Override
                  public void onAction(Screen screen) {
                     if (largeArea) {
                        mapProcessor.getMessageBox()
                           .addMessageWithSource(
                              SupportOpenPartiesAndClaims.CLAIMS_MESSAGE_SOURCE,
                              Component.translatable("gui.xaero_pac_requested_large_unclaim", new Object[]{interruptOptionName})
                           );
                     }

                     SupportOpenPartiesAndClaims.this.claimsManager.requestAreaUnclaim(dim, reqLeft, reqTop, reqRight, reqBottom, null);
                  }
               }
            );
         }

         if (canForceload) {
            options.add(
               new RightClickOption("gui.xaero_pac_forceload_chunks", options.size(), screen) {
                  @Override
                  public void onAction(Screen screen) {
                     if (largeArea) {
                        mapProcessor.getMessageBox()
                           .addMessageWithSource(
                              SupportOpenPartiesAndClaims.CLAIMS_MESSAGE_SOURCE,
                              Component.translatable("gui.xaero_pac_requested_large_forceload", new Object[]{interruptOptionName})
                           );
                     }

                     SupportOpenPartiesAndClaims.this.claimsManager.requestAreaForceload(dim, reqLeft, reqTop, reqRight, reqBottom, true, null);
                  }
               }
            );
         }

         if (canUnforceload) {
            options.add(
               new RightClickOption("gui.xaero_pac_unforceload_chunks", options.size(), screen) {
                  @Override
                  public void onAction(Screen screen) {
                     if (largeArea) {
                        mapProcessor.getMessageBox()
                           .addMessageWithSource(
                              SupportOpenPartiesAndClaims.CLAIMS_MESSAGE_SOURCE,
                              Component.translatable("gui.xaero_pac_requested_large_unforceload", new Object[]{interruptOptionName})
                           );
                     }

                     SupportOpenPartiesAndClaims.this.claimsManager.requestAreaForceload(dim, reqLeft, reqTop, reqRight, reqBottom, false, null);
                  }
               }
            );
         }

         if (canAnchor) {
            options.add(new RightClickOption("gui.xaero_pac_add_claiming_anchor", options.size(), screen) {
               @Override
               public void onAction(Screen screen) {
                  SupportOpenPartiesAndClaims.this.claimsManager.requestToAddAnchor(dim, reqLeft, reqTop, null);
               }
            });
         }

         if (canUnanchor) {
            options.add(
               new RightClickOption("gui.xaero_pac_remove_claiming_anchor", Style.EMPTY.withColor(ChatFormatting.RED), options.size(), screen) {
                  @Override
                  public void onAction(Screen screen) {
                     Component chunkPosComponent = Component.literal("(" + reqLeft + ", " + reqTop + ")").withStyle(ChatFormatting.RED);
                     mc.setScreen(
                        new ConfirmScreen(
                           result -> {
                              if (result) {
                                 SupportOpenPartiesAndClaims.this.claimsManager.requestToRemoveAnchor(dim, reqLeft, reqTop, null);
                              }

                              mc.setScreen(screen);
                           },
                           Component.translatable("gui.xaero_pac_remove_claiming_anchor_confirm_line1"),
                           Component.translatable("gui.xaero_pac_remove_claiming_anchor_confirm_line2", new Object[]{chunkPosComponent})
                        )
                     );
                  }
               }
            );
         }

         if (!canClaim && !canUnclaim && !canForceload && !canUnforceload) {
            options.add(new RightClickOption("gui.xaero_pac_claim_selection_out_of_range", options.size(), screen) {
               @Override
               public void onAction(Screen screen) {
               }
            });
         }

         options.add(new RightClickOption("gui.xaero_pac_interrupt_claiming", Style.EMPTY.withColor(ChatFormatting.GOLD), options.size(), screen) {
            @Override
            public void onAction(Screen screen) {
               mc.setScreen(null);
               String interruptCommand = "oclaims interrupt";
               if (!mc.player.connection.sendUnsignedCommand(interruptCommand)) {
                  mc.player.connection.sendCommand(interruptCommand);
               }
            }
         });
      }
   }

   public KeyMapping getPacClaimsKeyBinding() {
      return SupportMods.minimap() ? SupportMods.xaeroMinimap.getToggleClaimsKey() : ControlsRegister.keyTogglePacChunkClaims;
   }

   public void resetDetection() {
      this.serverModDetected = false;
   }

   private void detectStuff() {
      if (!this.serverModDetected) {
         ClientWorldMainCapabilityAPI capability = (ClientWorldMainCapabilityAPI)this.api
            .getCapabilityHelper()
            .getCapability(Minecraft.getInstance().level, ClientWorldCapabilityTypes.MAIN_CAP);
         if (capability != null) {
            IClientWorldDataAPI worldData = capability.getClientWorldData();
            this.serverModDetected = worldData.serverHasMod();
         }
      }
   }

   public boolean serverHasMod() {
      this.detectStuff();
      return this.serverModDetected;
   }

   public Iterator<IPartyMemberDynamicInfoSyncableAPI> getAllyIterator() {
      return this.partyStorage.getPartyMemberDynamicInfoSyncableStorage().getAllStream().iterator();
   }
}

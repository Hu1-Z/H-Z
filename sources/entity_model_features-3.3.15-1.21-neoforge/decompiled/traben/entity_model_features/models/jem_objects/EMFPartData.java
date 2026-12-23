package traben.entity_model_features.models.jem_objects;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Map.Entry;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import traben.entity_model_features.EMF;
import traben.entity_model_features.config.EMFConfig;
import traben.entity_model_features.models.animation.EMFAttachment;
import traben.entity_model_features.utils.EMFUtils;

public class EMFPartData {
   public String texture = "";
   public int[] textureSize = null;
   public String invertAxis = "";
   public float[] translate = null;
   public float[] rotate = null;
   public String mirrorTexture = "";
   public EMFBoxData[] boxes = new EMFBoxData[0];
   public EMFPartData submodel = null;
   public LinkedList<EMFPartData> submodels = new LinkedList<>();
   public String baseId = "";
   public String model = "";
   public String id = "";
   public String part = null;
   public boolean attach = false;
   public float scale = 1.0F;
   @Nullable
   transient String originalPart = null;
   public HashMap<String, float[]> attachments = new HashMap<>();
   public LinkedList<LinkedHashMap<String, String>> animations = null;
   private transient ResourceLocation customTexture = null;

   public ResourceLocation getCustomTexture() {
      return this.customTexture;
   }

   @Override
   public boolean equals(Object o) {
      if (this == o) {
         return true;
      } else if (o != null && this.getClass() == o.getClass()) {
         EMFPartData partData = (EMFPartData)o;
         return this.attach == partData.attach
            && Float.compare(partData.scale, this.scale) == 0
            && Objects.equals(this.texture, partData.texture)
            && Arrays.equals(this.textureSize, partData.textureSize)
            && Objects.equals(this.invertAxis, partData.invertAxis)
            && Arrays.equals(this.translate, partData.translate)
            && Arrays.equals(this.rotate, partData.rotate)
            && Objects.equals(this.mirrorTexture, partData.mirrorTexture)
            && Arrays.equals(this.boxes, partData.boxes)
            && Objects.equals(this.submodel, partData.submodel)
            && Objects.equals(this.submodels, partData.submodels)
            && Objects.equals(this.baseId, partData.baseId)
            && Objects.equals(this.model, partData.model)
            && Objects.equals(this.id, partData.id)
            && Objects.equals(this.part, partData.part)
            && Objects.equals(this.animations, partData.animations)
            && Objects.equals(this.customTexture, partData.customTexture);
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      int result = Objects.hash(
         this.texture,
         this.invertAxis,
         this.mirrorTexture,
         this.submodel,
         this.submodels,
         this.baseId,
         this.model,
         this.id,
         this.part,
         this.attach,
         this.scale,
         this.customTexture,
         this.animations
      );
      result = 31 * result + Arrays.hashCode(this.textureSize);
      result = 31 * result + Arrays.hashCode(this.translate);
      result = 31 * result + Arrays.hashCode(this.rotate);
      return 31 * result + Arrays.hashCode(this.boxes);
   }

   private void copyFrom(EMFPartData jpmModel) {
      if (((EMFConfig)EMF.config().getConfig()).logModelCreationData) {
         EMFUtils.log(">> copying from jpm into part: " + this.id);
      }

      if (this.submodels.isEmpty()) {
         this.submodels = jpmModel.submodels;
      }

      if (this.submodel == null) {
         this.submodel = jpmModel.submodel;
      }

      if (this.textureSize == null) {
         this.textureSize = jpmModel.textureSize;
      }

      if (this.texture.isBlank()) {
         this.texture = jpmModel.texture;
      }

      if (this.invertAxis.isBlank()) {
         this.invertAxis = jpmModel.invertAxis;
      }

      if (this.translate == null) {
         this.translate = jpmModel.translate;
      }

      if (this.rotate == null) {
         this.rotate = jpmModel.rotate;
      }

      if (this.mirrorTexture.isBlank()) {
         this.mirrorTexture = jpmModel.mirrorTexture;
      }

      if (this.boxes.length == 0) {
         this.boxes = jpmModel.boxes;
      }

      if (this.scale == 1.0F) {
         this.scale = jpmModel.scale;
      }

      if (this.animations == null || this.animations.isEmpty()) {
         this.animations = jpmModel.animations;
      }

      if (this.baseId.isBlank()) {
         this.baseId = jpmModel.baseId;
      }
   }

   public List<EMFAttachment> getAttachments() {
      ArrayList<EMFAttachment> list = new ArrayList<>();
      boolean invX = this.invertAxis.contains("x");
      boolean invY = this.invertAxis.contains("y");
      boolean invZ = this.invertAxis.contains("z");

      for (Entry<String, float[]> entry : this.attachments.entrySet()) {
         String s = entry.getKey();
         float[] floats = entry.getValue();
         if (floats != null && floats.length == 3) {
            try {
               EMFAttachment.Type type = EMFAttachment.Type.of(s);
               if (type == null) {
                  throw new IllegalArgumentException("Unknown attachment point: " + s);
               }

               list.add(new EMFAttachment(floats[0] * (invX ? -1 : 1), floats[1] * (invY ? -1 : 1), floats[2] * (invZ ? -1 : 1), type));
            } catch (IllegalArgumentException e) {
               EMFUtils.log("Unknown attachment point: " + s);
            }
         }
      }

      return list;
   }

   public void prepare(int[] textureSize, EMFJemData jem) {
      try {
         this.id = "EMF_" + (this.id.isBlank() ? this.hashCode() : this.id);
         boolean print = ((EMFConfig)EMF.config().getConfig()).logModelCreationData;
         if (!this.model.isEmpty()) {
            if (print) {
               EMFUtils.log("Loading model part from jpm: " + this.model + " into part: " + this.id);
            }

            ResourceLocation res = jem.validateResourcePathAndExists(this.model, "jpm");
            if (print) {
               EMFUtils.log(">> resolved to: " + res);
            }

            if (res != null) {
               Optional.ofNullable(EMFUtils.readModelPart(res)).ifPresent(this::copyFrom);
            }
         }

         if (!this.attachments.isEmpty()) {
            for (String attachment : this.attachments.keySet()) {
               EMFAttachment.Type type = EMFAttachment.Type.of(attachment);
               if (type == null) {
                  if (print) {
                     EMFUtils.logWarn("Unknown attachment point: " + attachment);
                  }
               } else if (type == EMFAttachment.Type.LEFT_HAND) {
                  jem.hasAttachmentsLeft = true;
               } else if (type == EMFAttachment.Type.RIGHT_HAND) {
                  jem.hasAttachmentsRight = true;
               } else {
                  jem.hasAttachmentsOther = true;
                  if (type == EMFAttachment.Type.SULFUR_CUBE) {
                     jem.hasAttachmentsSulfur = true;
                  }

                  if (type == EMFAttachment.Type.PARROT_RIGHT || type == EMFAttachment.Type.PARROT_LEFT) {
                     jem.hasAttachmentsParrot = true;
                  }
               }
            }
         }

         if (this.translate == null) {
            this.translate = new float[]{0.0F, 0.0F, 0.0F};
         }

         if (this.rotate == null) {
            this.rotate = new float[]{0.0F, 0.0F, 0.0F};
         }

         if (this.textureSize == null || this.textureSize.length != 2) {
            this.textureSize = textureSize;
         }

         this.customTexture = jem.validateJemTexture(this.texture);
         boolean invX = this.invertAxis.contains("x");
         boolean invY = this.invertAxis.contains("y");
         boolean invZ = this.invertAxis.contains("z");
         this.translate[0] = invX ? -this.translate[0] : this.translate[0];
         this.translate[1] = invY ? -this.translate[1] : this.translate[1];
         this.translate[2] = invZ ? -this.translate[2] : this.translate[2];
         this.rotate[0] = (invX ? -this.rotate[0] : this.rotate[0]) * (float) (Math.PI / 180.0);
         this.rotate[1] = (invY ? -this.rotate[1] : this.rotate[1]) * (float) (Math.PI / 180.0);
         this.rotate[2] = (invZ ? -this.rotate[2] : this.rotate[2]) * (float) (Math.PI / 180.0);

         for (EMFBoxData box : this.boxes) {
            box.prepare(invX, invY, invZ);
         }

         if (this.submodel != null) {
            this.submodel.prepare(this.textureSize, jem);
            if (!this.submodels.contains(this.submodel)) {
               this.submodels.add(this.submodel);
               this.submodel = null;
            }
         }

         for (EMFPartData model : this.submodels) {
            model.prepare(this.textureSize, jem);
         }
      } catch (Exception e) {
         throw new IllegalArgumentException("Error preparing part data, for part [" + this.id + "]: " + e.getMessage(), e);
      }
   }

   @Override
   public String toString() {
      return "modelData{ id='"
         + this.id
         + "', part='"
         + this.part
         + "', rawpart='"
         + this.originalPart
         + "', submodels="
         + this.submodels.size()
         + "', anims="
         + (this.animations == null ? "0" : this.animations.size())
         + "}";
   }
}

package frontline.combat.fcp.datagen;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class GeoOBBDataProvider implements DataProvider {
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private final PackOutput output;
   private final ExistingFileHelper existingFileHelper;

   public GeoOBBDataProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
      this.output = output;
      this.existingFileHelper = existingFileHelper;
   }

   public CompletableFuture<?> run(CachedOutput pOutput) {
      return CompletableFuture.runAsync(() -> {
         try {
            String workingDir = System.getProperty("user.dir").replace("\\run-data", "").replace("/run-data", "");
            Path inputPath = Path.of(workingDir).resolve("src/main/resources/assets/fcp/geo");
            Path fcpOutputPath = Path.of(workingDir).resolve("src/main/resources/data/fcp/sbw/vehicles");
            Path superbwarfareOutputPath = Path.of(workingDir).resolve("src/main/resources/assets/fcp/sbw/vehicles");
            if (Files.exists(inputPath)) {
               try (DirectoryStream<Path> stream = Files.newDirectoryStream(inputPath, "*.geo.json")) {
                  for (Path geoFile : stream) {
                     this.processGeoFile(geoFile, fcpOutputPath, superbwarfareOutputPath);
                  }
               }
            }
         } catch (Exception e) {
            throw new RuntimeException("Failed to process geo files", e);
         }
      });
   }

   private void processGeoFile(Path geoFile, Path fcpOutputPath, Path superbwarfareOutputPath) {
      try {
         String content = Files.readString(geoFile);
         JsonObject geoJson = JsonParser.parseString(content).getAsJsonObject();
         boolean hasSeatsPos1 = this.checkSeatsPos1(geoJson);
         JsonArray turretPos = hasSeatsPos1 ? this.extractTurretPos(geoJson) : null;
         double turretPivotY = turretPos != null ? turretPos.get(1).getAsDouble() * 16.0 : 0.0;
         JsonArray barrelPos = hasSeatsPos1 ? this.extractBarrelPos(geoJson) : null;
         double barrelPosY = barrelPos != null ? barrelPos.get(1).getAsDouble() : 0.0;
         double barrelPivotY = barrelPosY * 16.0;
         JsonArray obbList = this.extractOBBList(geoJson, turretPivotY);
         Map<String, JsonArray> weaponPositions = this.extractWeaponPositions(geoJson, barrelPivotY, turretPivotY);
         Map<Integer, JsonArray> seatsPositions = this.extractSeatsPositions(geoJson);
         Map<Integer, JsonArray> seatsCameraPositions = this.extractSeatsCameraPositions(geoJson);
         List<JsonArray> terrainCompatPositions = this.extractTerrainCompatPositions(geoJson);
         String baseName = geoFile.getFileName().toString().replace(".geo.json", "");
         Path vehicleFile = fcpOutputPath.resolve(baseName + ".json");
         if (Files.exists(vehicleFile)) {
            try {
               String vehicleContent = Files.readString(vehicleFile);
               JsonObject existingVehicleJson = JsonParser.parseString(vehicleContent).getAsJsonObject();
               if (existingVehicleJson.has("VehicleIcon")) {
                  String iconPath = "fcp:textures/vehicle_icon/" + baseName + "_icon.png";
                  existingVehicleJson.addProperty("VehicleIcon", iconPath);
                  Files.writeString(vehicleFile, GSON.toJson(existingVehicleJson));
               }
            } catch (Exception var41) {
            }
         }

         boolean hasExtractableData = !obbList.isEmpty()
            || turretPos != null
            || barrelPos != null
            || !weaponPositions.isEmpty()
            || !seatsPositions.isEmpty()
            || !seatsCameraPositions.isEmpty()
            || !terrainCompatPositions.isEmpty();
         if (hasExtractableData) {
            JsonObject vehicleJson;
            if (Files.exists(vehicleFile)) {
               String vehicleContent = Files.readString(vehicleFile);
               vehicleJson = JsonParser.parseString(vehicleContent).getAsJsonObject();
            } else {
               vehicleJson = new JsonObject();
               vehicleJson.addProperty("ID", "fcp:" + baseName);
            }

            if (!obbList.isEmpty()) {
               vehicleJson.add("OBB", obbList);
            }

            if (hasSeatsPos1 && turretPos != null) {
               vehicleJson.add("TurretPos", turretPos);
            }

            if (hasSeatsPos1 && barrelPos != null) {
               vehicleJson.add("BarrelPos", barrelPos);
            }

            if (!weaponPositions.isEmpty() && vehicleJson.has("Weapons")) {
               JsonObject weapons = vehicleJson.getAsJsonObject("Weapons");

               for (Entry<String, JsonArray> entry : weaponPositions.entrySet()) {
                  String weaponName = entry.getKey();
                  JsonArray positions = entry.getValue();
                  if (weapons.has(weaponName)) {
                     JsonObject weapon = weapons.getAsJsonObject(weaponName);
                     JsonObject shootPos;
                     if (weapon.has("ShootPos")) {
                        shootPos = weapon.getAsJsonObject("ShootPos");
                     } else {
                        shootPos = new JsonObject();
                        weapon.add("ShootPos", shootPos);
                     }

                     String transform = shootPos.has("Transform") ? shootPos.get("Transform").getAsString() : "";
                     JsonArray adjustedPositions = new JsonArray();

                     for (JsonElement posElement : positions) {
                        JsonArray pos = posElement.getAsJsonArray();
                        JsonArray adjustedPos = new JsonArray();
                        adjustedPos.add(pos.get(0));
                        adjustedPos.add(pos.get(1));
                        adjustedPos.add(pos.get(2));
                        adjustedPositions.add(adjustedPos);
                     }

                     if (hasSeatsPos1) {
                        if ("Barrel".equals(transform) && barrelPos != null && turretPos != null) {
                           double barrelY = barrelPos.get(1).getAsDouble();
                           double turretY = turretPos.get(1).getAsDouble();

                           for (int i = 0; i < adjustedPositions.size(); i++) {
                              JsonArray pos = adjustedPositions.get(i).getAsJsonArray();
                              double y = pos.get(1).getAsDouble();
                              y = y - barrelY - turretY;
                              pos.set(1, new JsonPrimitive(this.round(y, 3)));
                           }
                        } else if ("Turret".equals(transform) && turretPos != null) {
                           double turretY = turretPos.get(1).getAsDouble();

                           for (int i = 0; i < adjustedPositions.size(); i++) {
                              JsonArray pos = adjustedPositions.get(i).getAsJsonArray();
                              double y = pos.get(1).getAsDouble();
                              y -= turretY;
                              pos.set(1, new JsonPrimitive(this.round(y, 3)));
                           }
                        }
                     }

                     shootPos.add("Positions", adjustedPositions);
                  }
               }
            }

            if (hasSeatsPos1 && !seatsPositions.isEmpty() && vehicleJson.has("Seats")) {
               JsonArray seats = vehicleJson.getAsJsonArray("Seats");

               for (int i = 0; i < seats.size(); i++) {
                  JsonObject seat = seats.get(i).getAsJsonObject();
                  int index = i + 1;
                  if (seatsPositions.containsKey(index)) {
                     JsonArray pos = seatsPositions.get(index);
                     String seatTransform = seat.has("Transform") ? seat.get("Transform").getAsString() : "";
                     if (("Turret".equals(seatTransform) || "WeaponStation".equals(seatTransform)) && turretPos != null) {
                        JsonArray adjustedPos = new JsonArray();
                        adjustedPos.add(this.round(pos.get(0).getAsDouble() - turretPos.get(0).getAsDouble(), 3));
                        adjustedPos.add(this.round(pos.get(1).getAsDouble() - turretPos.get(1).getAsDouble(), 3));
                        adjustedPos.add(this.round(pos.get(2).getAsDouble() - turretPos.get(2).getAsDouble(), 3));
                        seat.add("Position", adjustedPos);
                     } else {
                        seat.add("Position", pos);
                     }
                  }

                  if (seatsCameraPositions.containsKey(index) && seat.has("CameraPos")) {
                     JsonObject cameraPos = seat.getAsJsonObject("CameraPos");
                     cameraPos.add("Position", (JsonElement)seatsCameraPositions.get(index));
                  }
               }
            }

            if (!terrainCompatPositions.isEmpty()) {
               JsonArray terrainCompatArray = new JsonArray();

               for (JsonArray pos : terrainCompatPositions) {
                  terrainCompatArray.add(pos);
               }

               vehicleJson.add("TerrainCompat", terrainCompatArray);
            }

            Files.createDirectories(vehicleFile.getParent());
            Files.writeString(vehicleFile, GSON.toJson(vehicleJson));
         }

         this.generateSuperbwarfareVehicleConfig(superbwarfareOutputPath, baseName);
      } catch (Exception e) {
         throw new RuntimeException("Failed to process: " + geoFile.getFileName(), e);
      }
   }

   private void generateSuperbwarfareVehicleConfig(Path outputPath, String baseName) throws Exception {
      Path vehicleFile = outputPath.resolve(baseName + ".json");
      JsonObject vehicleJson;
      if (Files.exists(vehicleFile)) {
         String vehicleContent = Files.readString(vehicleFile);
         vehicleJson = JsonParser.parseString(vehicleContent).getAsJsonObject();
      } else {
         vehicleJson = new JsonObject();
         vehicleJson.addProperty("ID", "fcp:" + baseName);
         JsonObject model = new JsonObject();
         model.addProperty("Model", "fcp:geo/" + baseName + ".geo.json");
         model.addProperty("Texture", "fcp:textures/entity/" + baseName + ".png");
         vehicleJson.add("Model", model);
      }

      if (!vehicleJson.has("Model")) {
         JsonObject model = new JsonObject();
         model.addProperty("Model", "fcp:geo/" + baseName + ".geo.json");
         model.addProperty("Texture", "fcp:textures/entity/" + baseName + ".png");
         vehicleJson.add("Model", model);
      } else {
         JsonObject model = vehicleJson.getAsJsonObject("Model");
         if (!model.has("Model")) {
            model.addProperty("Model", "fcp:geo/" + baseName + ".geo.json");
         }

         if (!model.has("Texture")) {
            model.addProperty("Texture", "fcp:textures/entity/" + baseName + ".png");
         }
      }

      Files.createDirectories(vehicleFile.getParent());
      Files.writeString(vehicleFile, GSON.toJson(vehicleJson));
   }

   private JsonArray extractOBBList(JsonObject geoJson, double turretPivotY) {
      JsonArray obbList = new JsonArray();
      if (!geoJson.has("minecraft:geometry")) {
         return obbList;
      }

      for (JsonElement geomElement : geoJson.getAsJsonArray("minecraft:geometry")) {
         JsonObject geometry = geomElement.getAsJsonObject();
         if (geometry.has("bones")) {
            for (JsonElement boneElement : geometry.getAsJsonArray("bones")) {
               JsonObject bone = boneElement.getAsJsonObject();
               String boneName = bone.get("name").getAsString();
               if (boneName.toLowerCase().contains("obb") && !boneName.equals("Obb")) {
                  JsonObject obbEntry = new JsonObject();
                  obbEntry.add("Size", this.extractSize(bone));
                  obbEntry.add("Position", this.extractOBBPosition(bone, turretPivotY, boneName));
                  if (boneName.equals("MainEngineObb")) {
                     obbEntry.addProperty("Part", "MainEngine");
                  } else if (boneName.equals("WheelRightObb")) {
                     obbEntry.addProperty("Part", "WheelRight");
                  } else if (boneName.equals("WheelLeftObb")) {
                     obbEntry.addProperty("Part", "WheelLeft");
                  } else if (boneName.startsWith("TurretObb")) {
                     obbEntry.addProperty("Part", "Turret");
                     if (!boneName.equals("TurretObb")) {
                        obbEntry.addProperty("Transform", "Turret");
                        obbEntry.addProperty("Rotation", "Turret");
                     }
                  }

                  obbList.add(obbEntry);
               }
            }
         }
      }

      return obbList;
   }

   private JsonArray extractOBBPosition(JsonObject bone, double turretPivotY, String boneName) {
      JsonArray position = new JsonArray();
      if (bone.has("pivot")) {
         JsonArray pivot = bone.getAsJsonArray("pivot");
         double yValue = pivot.get(1).getAsDouble();
         if (boneName.startsWith("TurretObb") && !boneName.equals("TurretObb")) {
            yValue -= turretPivotY;
         }

         position.add(this.round(pivot.get(0).getAsDouble() / 16.0, 3));
         position.add(this.round(yValue / 16.0, 3));
         position.add(this.round(-pivot.get(2).getAsDouble() / 16.0, 3));
      }

      return position;
   }

   private JsonArray extractTurretPos(JsonObject geoJson) {
      if (!geoJson.has("minecraft:geometry")) {
         return null;
      }

      for (JsonElement geomElement : geoJson.getAsJsonArray("minecraft:geometry")) {
         JsonObject geometry = geomElement.getAsJsonObject();
         if (geometry.has("bones")) {
            for (JsonElement boneElement : geometry.getAsJsonArray("bones")) {
               JsonObject bone = boneElement.getAsJsonObject();
               String boneName = bone.get("name").getAsString();
               if (boneName.equalsIgnoreCase("turret") && bone.has("pivot")) {
                  JsonArray pivot = bone.getAsJsonArray("pivot");
                  JsonArray position = new JsonArray();
                  position.add(this.round(pivot.get(0).getAsDouble() / 16.0, 3));
                  position.add(this.round(pivot.get(1).getAsDouble() / 16.0, 3));
                  position.add(this.round(-pivot.get(2).getAsDouble() / 16.0, 3));
                  return position;
               }
            }
         }
      }

      return null;
   }

   private JsonArray extractBarrelPos(JsonObject geoJson) {
      if (!geoJson.has("minecraft:geometry")) {
         return null;
      }

      for (JsonElement geomElement : geoJson.getAsJsonArray("minecraft:geometry")) {
         JsonObject geometry = geomElement.getAsJsonObject();
         if (geometry.has("bones")) {
            for (JsonElement boneElement : geometry.getAsJsonArray("bones")) {
               JsonObject bone = boneElement.getAsJsonObject();
               String boneName = bone.get("name").getAsString();
               if (boneName.equalsIgnoreCase("barrel") && bone.has("pivot")) {
                  JsonArray pivot = bone.getAsJsonArray("pivot");
                  JsonArray position = new JsonArray();
                  position.add(this.round(pivot.get(0).getAsDouble() / 16.0, 3));
                  position.add(this.round(pivot.get(1).getAsDouble() / 16.0, 3));
                  position.add(this.round(-pivot.get(2).getAsDouble() / 16.0, 3));
                  return position;
               }
            }
         }
      }

      return null;
   }

   private Map<String, JsonArray> extractWeaponPositions(JsonObject geoJson, double barrelY, double turretY) {
      Map<String, JsonArray> weaponPositions = new HashMap<>();
      if (!geoJson.has("minecraft:geometry")) {
         return weaponPositions;
      }

      for (JsonElement geomElement : geoJson.getAsJsonArray("minecraft:geometry")) {
         JsonObject geometry = geomElement.getAsJsonObject();
         if (geometry.has("bones")) {
            for (JsonElement boneElement : geometry.getAsJsonArray("bones")) {
               JsonObject bone = boneElement.getAsJsonObject();
               String boneName = bone.get("name").getAsString();
               if (boneName.startsWith("CannonPos") && bone.has("pivot")) {
                  this.addWeaponPosition(weaponPositions, "Cannon", boneName, "CannonPos", bone, barrelY, turretY);
               } else if (boneName.startsWith("MachineGunPos") && bone.has("pivot")) {
                  this.addWeaponPosition(weaponPositions, "MachineGun", boneName, "MachineGunPos", bone, barrelY, turretY);
               } else if (boneName.startsWith("MissilePos") && bone.has("pivot")) {
                  this.addWeaponPosition(weaponPositions, "Missile", boneName, "MissilePos", bone, barrelY, turretY);
               }
            }
         }
      }

      return weaponPositions;
   }

   private boolean checkSeatsPos1(JsonObject geoJson) {
      if (!geoJson.has("minecraft:geometry")) {
         return false;
      }

      for (JsonElement geomElement : geoJson.getAsJsonArray("minecraft:geometry")) {
         JsonObject geometry = geomElement.getAsJsonObject();
         if (geometry.has("bones")) {
            for (JsonElement boneElement : geometry.getAsJsonArray("bones")) {
               JsonObject bone = boneElement.getAsJsonObject();
               String boneName = bone.get("name").getAsString();
               if (boneName.equals("SeatsPos1")) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   private Map<Integer, JsonArray> extractSeatsPositions(JsonObject geoJson) {
      Map<Integer, JsonArray> seatsPositions = new HashMap<>();
      if (!geoJson.has("minecraft:geometry")) {
         return seatsPositions;
      }

      for (JsonElement geomElement : geoJson.getAsJsonArray("minecraft:geometry")) {
         JsonObject geometry = geomElement.getAsJsonObject();
         if (geometry.has("bones")) {
            for (JsonElement boneElement : geometry.getAsJsonArray("bones")) {
               JsonObject bone = boneElement.getAsJsonObject();
               String boneName = bone.get("name").getAsString();
               if (boneName.startsWith("SeatsPos") && bone.has("pivot")) {
                  int index = this.extractIndex(boneName, "SeatsPos");
                  if (index > 0) {
                     JsonArray pivot = bone.getAsJsonArray("pivot");
                     JsonArray position = new JsonArray();
                     position.add(this.round(pivot.get(0).getAsDouble() / 16.0, 3));
                     position.add(this.round(pivot.get(1).getAsDouble() / 16.0 - 1.61, 3));
                     position.add(this.round(-pivot.get(2).getAsDouble() / 16.0, 3));
                     seatsPositions.put(index, position);
                  }
               }
            }
         }
      }

      return seatsPositions;
   }

   private Map<Integer, JsonArray> extractSeatsCameraPositions(JsonObject geoJson) {
      Map<Integer, JsonArray> seatsCameraPositions = new HashMap<>();
      if (!geoJson.has("minecraft:geometry")) {
         return seatsCameraPositions;
      }

      for (JsonElement geomElement : geoJson.getAsJsonArray("minecraft:geometry")) {
         JsonObject geometry = geomElement.getAsJsonObject();
         if (geometry.has("bones")) {
            for (JsonElement boneElement : geometry.getAsJsonArray("bones")) {
               JsonObject bone = boneElement.getAsJsonObject();
               String boneName = bone.get("name").getAsString();
               if (boneName.startsWith("SeatsCameraPos") && bone.has("pivot")) {
                  int index = this.extractIndex(boneName, "SeatsCameraPos");
                  if (index > 0) {
                     JsonArray pivot = bone.getAsJsonArray("pivot");
                     JsonArray position = new JsonArray();
                     position.add(this.round(pivot.get(0).getAsDouble() / 16.0, 3));
                     position.add(this.round(pivot.get(1).getAsDouble() / 16.0 - 1.61, 3));
                     position.add(this.round(-pivot.get(2).getAsDouble() / 16.0, 3));
                     seatsCameraPositions.put(index, position);
                  }
               }
            }
         }
      }

      return seatsCameraPositions;
   }

   private List<JsonArray> extractTerrainCompatPositions(JsonObject geoJson) {
      Map<Integer, JsonArray> tempMap = new HashMap<>();
      if (!geoJson.has("minecraft:geometry")) {
         return new ArrayList<>();
      }

      for (JsonElement geomElement : geoJson.getAsJsonArray("minecraft:geometry")) {
         JsonObject geometry = geomElement.getAsJsonObject();
         if (geometry.has("bones")) {
            for (JsonElement boneElement : geometry.getAsJsonArray("bones")) {
               JsonObject bone = boneElement.getAsJsonObject();
               String boneName = bone.get("name").getAsString();
               if (boneName.startsWith("TerrainCompatPos") && bone.has("pivot")) {
                  int index = this.extractIndex(boneName, "TerrainCompatPos");
                  if (index > 0) {
                     JsonArray pivot = bone.getAsJsonArray("pivot");
                     JsonArray position = new JsonArray();
                     position.add(this.round(pivot.get(0).getAsDouble() / 16.0, 3));
                     position.add(this.round(pivot.get(1).getAsDouble() / 16.0, 3));
                     position.add(this.round(-pivot.get(2).getAsDouble() / 16.0, 3));
                     tempMap.put(index, position);
                  }
               }
            }
         }
      }

      List<JsonArray> terrainCompatPositions = new ArrayList<>();
      int maxIndex = tempMap.keySet().stream().max(Integer::compareTo).orElse(0);

      for (int i = 1; i <= maxIndex; i++) {
         if (tempMap.containsKey(i)) {
            terrainCompatPositions.add(tempMap.get(i));
         }
      }

      return terrainCompatPositions;
   }

   private int extractIndex(String boneName, String prefix) {
      try {
         String numberPart = boneName.substring(prefix.length());
         return Integer.parseInt(numberPart);
      } catch (NumberFormatException e) {
         return -1;
      }
   }

   private void addWeaponPosition(
      Map<String, JsonArray> weaponPositions, String weaponName, String boneName, String prefix, JsonObject bone, double barrelY, double turretY
   ) {
      JsonArray positions;
      if (weaponPositions.containsKey(weaponName)) {
         positions = weaponPositions.get(weaponName);
      } else {
         positions = new JsonArray();
         weaponPositions.put(weaponName, positions);
      }

      JsonArray pivot = bone.getAsJsonArray("pivot");
      JsonArray pos = new JsonArray();
      pos.add(this.round(pivot.get(0).getAsDouble() / 16.0, 3));
      pos.add(this.round(pivot.get(1).getAsDouble() / 16.0, 3));
      pos.add(this.round(-pivot.get(2).getAsDouble() / 16.0, 3));
      positions.add(pos);
   }

   private JsonArray extractSize(JsonObject bone) {
      JsonArray size = new JsonArray();
      if (bone.has("cubes") && bone.getAsJsonArray("cubes").size() > 0) {
         JsonObject cube = bone.getAsJsonArray("cubes").get(0).getAsJsonObject();
         if (cube.has("size")) {
            for (JsonElement element : cube.getAsJsonArray("size")) {
               size.add(this.round(element.getAsDouble() / 32.0, 3));
            }
         }
      }

      return size;
   }

   private JsonArray extractPosition(JsonObject bone) {
      JsonArray position = new JsonArray();
      if (bone.has("pivot")) {
         JsonArray pivot = bone.getAsJsonArray("pivot");
         position.add(this.round(pivot.get(0).getAsDouble() / 16.0, 3));
         position.add(this.round(pivot.get(1).getAsDouble() / 16.0, 3));
         position.add(this.round(-pivot.get(2).getAsDouble() / 16.0, 3));
      }

      return position;
   }

   private double round(double value, int places) {
      double scale = Math.pow(10.0, places);
      return Math.round(value * scale) / scale;
   }

   public String getName() {
      return "Geo OBB Data Provider";
   }
}

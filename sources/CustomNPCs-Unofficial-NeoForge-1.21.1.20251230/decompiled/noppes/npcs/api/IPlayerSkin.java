package noppes.npcs.api;

import java.util.List;

public interface IPlayerSkin {
   boolean isMale();

   IPlayerSkin setMale(boolean var1);

   int getBodyType();

   IPlayerSkin setBodyType(int var1);

   int getBodyColor();

   IPlayerSkin setBodyColor(int var1);

   int getHairType();

   IPlayerSkin setHairType(int var1);

   int getHairColor();

   IPlayerSkin setHairColor(int var1);

   int getFaceType();

   IPlayerSkin setFaceType(int var1);

   int getEyesColor();

   IPlayerSkin setEyesColor(int var1);

   int getPantsType();

   IPlayerSkin setPantsType(int var1);

   int getJacketType();

   IPlayerSkin setJacketType(int var1);

   int getShoesType();

   IPlayerSkin setShoesType(int var1);

   List<Integer> getPeculiarities();

   IPlayerSkin setPeculiarities(List<Integer> var1);
}

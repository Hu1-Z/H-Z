package dev.hz.cloth;

import java.util.Set;

final class Catalog {
    private Catalog() {}
    static final Set<String> PANTS=Set.of("jeans","cargo","police_pants","tactical_pants","hunting_pants");
    static final Set<String> SHOES=Set.of("sneakers","boots","combat_boots","dress_shoes");
    static int capacity(String id) {return switch(id){
        case "shirt" -> 2;
        case "hoodie" -> 2;
        case "leather_jacket" -> 4;
        case "windbreaker" -> 4;
        case "puffer" -> 4;
        case "parka" -> 6;
        case "jeans" -> 2;
        case "cargo" -> 6;
        case "police_top" -> 4;
        case "police_pants" -> 4;
        case "tactical_top" -> 6;
        case "tactical_pants" -> 6;
        case "hunting_vest" -> 6;
        case "police_rig" -> 9;
        case "police_armor" -> 9;
        case "school_backpack" -> 9;
        case "hunting_backpack" -> 18;
        case "hunting_top" -> 6;
        case "hunting_pants" -> 6;
        default -> 0;
    };}
}

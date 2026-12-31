package dev.fieldmed;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
final class Alpha43ArmorTest {
    @Test void headProtectionUsesArmorTier(){
        assertEquals(1f,ArmorLoad.headDamageMultiplier(0),0.00001f);
        assertEquals(.7f,ArmorLoad.headDamageMultiplier(ArmorLoad.classify("HELMET","ratnik_crew_helmet").tier()),0.00001f);
        assertEquals(.5f,ArmorLoad.headDamageMultiplier(ArmorLoad.classify("HELMET","ordinary_helmet").tier()),0.00001f);
        assertEquals(.3f,ArmorLoad.headDamageMultiplier(ArmorLoad.classify("HELMET","killa_helmet").tier()),0.00001f);
    }
}

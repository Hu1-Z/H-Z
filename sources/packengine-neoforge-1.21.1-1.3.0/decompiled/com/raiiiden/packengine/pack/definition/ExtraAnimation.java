package com.raiiiden.packengine.pack.definition;

import com.raiiiden.packengine.event.AnimationEvent;
import java.util.List;

public record ExtraAnimation(String name, String animation, int duration, List<AnimationEvent> events) {
}

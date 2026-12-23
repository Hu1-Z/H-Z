package de.articdive.jnoise.core.api.noisegen;

import de.articdive.jnoise.core.api.pipeline.ExplicitNoiseSource;

public interface ExplicitNoiseGenerator<NR extends NoiseResult> extends ExplicitNoiseSource<NR>, NoiseGenerator {
}

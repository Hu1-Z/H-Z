package hz.performance.thread;

import java.util.Arrays;

public record TimingSummary(double meanMicros, double p95Micros, double maxMicros) {
    /** Input is an owned, nonempty array; sorting mutates only that array. */
    public static TimingSummary calculate(long[] samples) {
        if (samples.length == 0) throw new IllegalArgumentException("No samples");
        double sum = 0;
        for (long n : samples) sum += n;
        Arrays.sort(samples);
        int p95 = (int) Math.ceil(samples.length * 0.95) - 1;
        return new TimingSummary(sum / samples.length / 1000.0,
            samples[p95] / 1000.0, samples[samples.length - 1] / 1000.0);
    }
}

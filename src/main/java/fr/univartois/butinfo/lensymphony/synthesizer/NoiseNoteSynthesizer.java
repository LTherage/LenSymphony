package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;
import java.util.Random;

/**
 * A NoteSynthesizer decorator that adds random noise to simulate air flow or string friction.
 * Formula:
 *     s'(t) = s(t) + random(-b, b)
 * where b controls noise intensity.
 *
 * This can emulate instruments such as flute, saxophone or strings.
 */
public class NoiseNoteSynthesizer implements NoteSynthesizer {

    /** The decorated synthesizer. */
    private final NoteSynthesizer baseSynthesizer;

    /** The maximum amplitude of noise (e.g., 0.01). */
    private final double noiseLevel;

    /** Random generator for noise samples. */
    private final Random random = new Random();

    public NoiseNoteSynthesizer(NoteSynthesizer baseSynthesizer, double noiseLevel) {
        if (baseSynthesizer == null)
            throw new IllegalArgumentException("Base synthesizer must not be null");
        if (noiseLevel < 0.0 || noiseLevel > 1.0)
            throw new IllegalArgumentException("Noise level must be between 0.0 and 1.0");

        this.baseSynthesizer = baseSynthesizer;
        this.noiseLevel = noiseLevel;
    }

    @Override
    public double[] synthesize(Note note, int tempo, double volume) {
        double[] baseSamples = baseSynthesizer.synthesize(note, tempo, volume);
        double[] result = new double[baseSamples.length];

        for (int i = 0; i < baseSamples.length; i++) {
            double noise = (random.nextDouble() * 2.0 - 1.0) * noiseLevel;
            result[i] = baseSamples[i] + noise;
        }

        double max = 0.0;
        for (double s : result) max = Math.max(max, Math.abs(s));
        if (max > 1.0) {
            for (int i = 0; i < result.length; i++) result[i] /= max;
        }

        return result;
    }
}

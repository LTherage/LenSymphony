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

    /**
     * Creates a new NoiseNoteSynthesizer.
     * @param baseSynthesizer
     * @param noiseLevel
     */
    public NoiseNoteSynthesizer(NoteSynthesizer baseSynthesizer, double noiseLevel) {
        if (baseSynthesizer == null)
            throw new IllegalArgumentException("Base synthesizer must not be null");
        if (noiseLevel < 0.0 || noiseLevel > 1.0)
            throw new IllegalArgumentException("Noise level must be between 0.0 and 1.0");

        this.baseSynthesizer = baseSynthesizer;
        this.noiseLevel = noiseLevel;
    }

    /**
     *  Synthesizes a note with added noise.
     * @param note The note to synthesize.
     * @param tempo The tempo in beats per minute (BPM).
     * @param volume The volume level for the note (0.0 to 1.0).
     *
     * @return
     */
    @Override
    public double[] synthesize(Note note, int tempo, double volume) {
        // Récupère signal du synthétiseur decoré
        double[] result = baseSynthesizer.synthesize(note, tempo, volume);
        int sampleCount = result.length;

        // ajoute un bruit random sur / échantillon
        for (int i = 0; i < sampleCount; i++) {
            double noise = random.nextDouble(-noiseLevel,noiseLevel); // bruit entre -b et b
            result[i] += noise;
        }

        // Normalise si nécessaire
        double max = 0.0;
        for (double s : result) max = Math.max(max, Math.abs(s));
        if (max > 1.0) {
            for (int i = 0; i < sampleCount; i++) result[i] /= max;
        }

        return result;
    }
}

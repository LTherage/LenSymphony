package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;
import java.util.Random;

/**
 * The {@code CaisseClaireSynthesizer} class implements the {@link NoteSynthesizer}
 * interface to simulate the sound of a snare drum (caisse claire) using
 * white noise and an exponential decay envelope.
 *
 * <p>The sound is defined by the formula:</p>
 * <pre>
 *     s(t) = V · e(t) · random(-1, 1)
 * </pre>
 *
 * where {@code e(t)} is the envelope of the sound:
 * <ul>
 *     <li>Attack phase: {@code e(t) = t / a} for {@code t < a}</li>
 *     <li>Decay phase: {@code e(t) = exp(15 * (a - t))} for {@code t ≥ a}</li>
 * </ul>
 *
 * <p>The generated sound is atonal (no specific frequency) and percussive.</p>
 *
 * @author Samuel
 * @version 1.0.0
 */
public class SnareSynthesizer implements NoteSynthesizer {

    /**
     * Singleton instance of this synthesizer.
     */
    private static SnareSynthesizer instance;

    /**
     * Random generator used to produce white noise.
     */
    private final Random random = new Random();

    /**
     * Private constructor to enforce singleton pattern.
     */
    private SnareSynthesizer() {
        // Nothing to initialize
    }

    /**
     * Returns the single instance of {@code CaisseClaireSynthesizer}.
     *
     * @return The singleton instance.
     */
    public static synchronized SnareSynthesizer getInstance() {
        if (instance == null) {
            instance = new SnareSynthesizer();
        }
        return instance;
    }

    /**
     * Synthesizes a snare drum (caisse claire) sound using a white noise signal
     * modulated by an exponential amplitude envelope.
     *
     * @param note   The note to synthesize (its duration is used, not its frequency).
     * @param tempo  The tempo in beats per minute (BPM).
     * @param volume The volume level for the note (0.0 to 1.0).
     *
     * @return An array of audio samples representing the synthesized snare drum sound.
     */

    @Override
    public double[] synthesize(Note note, int tempo, double volume) {
        double duration = note.getDuration(tempo) / 1000.0;
        int n = (int) (SAMPLE_RATE * duration);
        double[] samples = new double[n];
        double a = Math.min(0.01, duration);
        if(note.getFrequency() == 0){
            return samples;
        }
        for (int i = 0; i < n; i++) {
            double t = i / (double) SAMPLE_RATE;
            double e = (t < a) ? t / a : Math.exp(18 * ((a - t)*1.68));
            samples[i] = 8*volume * e * random.nextDouble(-0.2,0.8);
        }
        return samples;
    }
}

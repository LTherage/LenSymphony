package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;
import java.util.Random;

/**
 * Synthesizer for cymbal sounds.
 * Generates high-frequency noisy sounds with an exponential envelope.
 *
 * Formula:
 * s(t) = V * e(t) * random(-1, 1) * sin(4000πt)
 * where:
 *  - e(t) = t/a      if t < a
 *  - e(t) = exp((a - t)/d) if t ≥ a
 *
 * @author Ludovic
 * @version 1.0
 */
public final class CymbalSynthesizer implements NoteSynthesizer {
    /**
     * The singleton instance of this synthesizer.
     */

    private static final CymbalSynthesizer INSTANCE = new CymbalSynthesizer();

    /**
     * The sample rate of the synthesizer.
     */
    private static final Random RANDOM = new Random();

    /**
     * The sample rate of the synthesizer.
     */
    private CymbalSynthesizer() {}

    /**
     * Returns the single instance of {@code CymbalSynthesizer}.
     * @return The singleton instance.
     */
    public static CymbalSynthesizer getInstance() {
        return INSTANCE;
    }

    /**
     * Synthesizes a cymbal sound using a white noise signal modulated by an exponential amplitude envelope.
     * @param note The note to synthesize.
     * @param tempo The tempo in beats per minute (BPM).
     * @param volume The volume level for the note (0.0 to 1.0).
     *
     * @return An array of audio samples representing the synthesized cymbal sound.
     */
    @Override
    public double[] synthesize(Note note, int tempo, double volume) {

        if (note.getPitch() == null) {
            return new double[0];
        }

        double duration = note.getDuration(tempo) / 1000.0;
        int length = (int) (SAMPLE_RATE * duration);
        double[] samples = new double[length];

        double a = 0.02;
        double d = 0.3;

        if(note.getFrequency() == 0){
            return samples;
        }

        for (int i = 0; i < length; i++) {
            double t = i / (double) SAMPLE_RATE;

            double e = (t < a) ? (t / a) : Math.exp((a - t) / d);

            int noise = RANDOM.nextInt(-1, 1);

            samples[i] = volume * e * noise * Math.sin(4000 * Math.PI * t);
        }

        return samples;
    }
}

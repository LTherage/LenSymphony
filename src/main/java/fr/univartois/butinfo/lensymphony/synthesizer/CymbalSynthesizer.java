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

    private static final CymbalSynthesizer INSTANCE = new CymbalSynthesizer();

    private static final Random RANDOM = new Random();

    private CymbalSynthesizer() {}

    public static CymbalSynthesizer getInstance() {
        return INSTANCE;
    }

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

        for (int i = 0; i < length; i++) {
            double t = i / (double) SAMPLE_RATE;


            double e = (t < a) ? (t / a) : Math.exp((a - t) / d);


            int noise = RANDOM.nextInt(-1, 1);


            samples[i] = volume * e * noise * Math.sin(4000 * Math.PI * t);
        }

        return samples;
    }
}

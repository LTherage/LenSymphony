package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;

/**
 * A NoteSynthesizer that generates a triangle-like inharmonic sound.
 *
 * The sound is created by summing several sine waves with different
 * frequencies and exponentially decreasing amplitudes.
 *
 * Formula:
 * s(t) = Σ exp(−5·(0.5+0.3·i)) · sin(4π·(2000+800·i)·t)
 *
 * This produces a metallic, triangle-like timbre.
 *
 * @author Flavio Cappello
 * @version 0.1.0
 */
public final class TriangleSynthesizer implements NoteSynthesizer {
    private static TriangleSynthesizer instance;

    public static synchronized TriangleSynthesizer getInstance() {
        if (instance == null) {
            instance = new TriangleSynthesizer();
        }
        return instance;
    }

    @Override
    public double[] synthesize(Note note, int tempo, double volume) {
        double duration = note.getDuration(tempo) / 1000.0;
        int length = (int) (SAMPLE_RATE * duration);
        double[] samples = new double[length];

        double frequency = note.getFrequency() * 4;
        int harmonics = 18;
        double decayFactor = 0.75;

        for (int i = 0; i < length; i++) {
            double t = i / (double) SAMPLE_RATE;
            double sum = 0.0;

            for (int n = 1; n <= harmonics; n += 2) {
                sum += Math.pow(-1, (n - 1) / 2) * Math.sin(2 * Math.PI * n * frequency * t) / n;
            }

            double envelope = Math.exp(-decayFactor * t / duration);
            samples[i] = volume * sum * envelope*0.5;
        }
        return samples;
    }
}







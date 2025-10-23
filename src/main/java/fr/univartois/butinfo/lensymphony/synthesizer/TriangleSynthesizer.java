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
        double duration = note.getDuration(tempo) / 1000.0; // durée en secondes
        int length = (int) (SAMPLE_RATE * duration);
        double[] samples = new double[length];

        for (int i = 0; i < length; i++) {
            double t = i / (double) SAMPLE_RATE;
            double sum = 0.0;

            // Formule donnée : s(t) = Σ exp(−5·(0.5+0.3·i)) · sin(4π·(2000+800·i)·t)
            for (int j = 0; j < 5; j++) { // nombre d'harmoniques arbitraire, ajustable
                sum += Math.exp(-5 * (0.5 + 0.3 * j)) * Math.sin(4 * Math.PI * (2000 + 800 * j) * t);
            }

            samples[i] = volume * sum;
        }

        return samples;
    }
}







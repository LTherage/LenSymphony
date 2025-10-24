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
    /**
     * Singleton instance of this synthesizer.
     */
    private static TriangleSynthesizer instance;

    /**
     * Private constructor to prevent instantiation.
     * @return TriangleSynthesizer instance
     */
    public static synchronized TriangleSynthesizer getInstance() {
        if (instance == null) {
            instance = new TriangleSynthesizer();
        }
        return instance;
    }

    /**
     * Synthesizes a triangle-like inharmonic sound.
     * @param note The note to synthesize.
     * @param tempo The tempo in beats per minute (BPM).
     * @param volume The volume level for the note (0.0 to 1.0).
     *
     * @return
     */
    @Override
    public double[] synthesize(Note note, int tempo, double volume) {
        double duration = note.getDuration(tempo) / 1000.0;
        int length = (int) (SAMPLE_RATE * duration);
        double[] samples = new double[length];


        double frequency = note.getFrequency() * 4;
        int harmonics = 25;
        double decayFactor = 3.0;


        for (int i = 0; i < length; i++) {
            double t = i / (double) SAMPLE_RATE;
            double sum = 0.0;


            for (int n = 1; n <= harmonics; n += 2) {
                sum += Math.pow(-1, (n - 1) / 2) * Math.sin(2 * Math.PI * n * frequency * t) / n;
            }


            double envelope = Math.exp(-decayFactor * t / duration);
            samples[i] = volume * sum * envelope*0.33;
        }


        return samples;
    }

}







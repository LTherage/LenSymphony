package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;

/**
 * Synthétiseur simulant le son d'une timbale.
 * Le son est basé sur un balayage de fréquence dépendant de la note jouée.
 */
public class TimbaleSynthesizer implements NoteSynthesizer {
    /**
     * Sample rate of the synthesizer.
     */
    private static TimbaleSynthesizer instance;

    /**
     * Private constructor to prevent instantiation.
     */
    private TimbaleSynthesizer() {
    }

    /**
     * Returns the single instance of {@code TimbaleSynthesizer}.
     * @return The singleton instance.
     */
    public static synchronized TimbaleSynthesizer getInstance() {
        if (instance == null) {
            instance = new TimbaleSynthesizer();
        }
        return instance;
    }

    /**
     * Synthesizes a note.
     * @param note The note to synthesize.
     * @param tempo The tempo in beats per minute (BPM).
     * @param volume The volume level for the note (0.0 to 1.0).
     *
     * @return An array of audio samples representing the synthesized note.
     */
    @Override
    public double[] synthesize(Note note, int tempo, double volume) {
        double duration = note.getDuration(tempo) / 1000.0;
        int nSamples = (int) (SAMPLE_RATE * duration);
        double[] samples = new double[nSamples];

        double f = note.getFrequency();
        int nHarmonics = Math.max(1, note.getNumHarmonics());

        for (int j = 0; j < nSamples; j++) {
            double t = j / (double) SAMPLE_RATE;

            // Accentuation des graves : fréquence descend plus doucement
            double currentFreq = f + t * (0.6 * f - f) / duration;

            double env = Math.exp(-5 * t);
            double sum = 0;

            // Poids plus élevé pour les basses harmoniques
            for (int i = 1; i <= nHarmonics; i++) {
                double weight = 1.0 / i; // diminue avec l'harmonique
                sum += weight * Math.sin(2 * Math.PI * i * currentFreq * t) * Math.exp(-i);
            }

            samples[j] = volume * env * sum / nHarmonics;
        }

        return samples;
    }
}

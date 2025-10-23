package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;

/**
 * Singleton synthesizer that simulates the sound of a xylophone.
 *
 * <p>The sound is composed of multiple harmonics with an exponential decay envelope.
 * The number of harmonics is determined by the note's settings (minimum 1).</p>
 *
 * <p>Example usage:</p>
 * <pre>
 * XylophoneSynthesizer synth = XylophoneSynthesizer.getInstance();
 * double[] samples = synth.synthesize(note, tempo, volume);
 * </pre>
 *
 * Author: Samuel Bonnet
 * Version: 0.1.0
 */
public class XylophoneSynthesizer implements NoteSynthesizer {
    /** The singleton instance of the xylophone synthesizer */

    private static XylophoneSynthesizer instance;

    /** Private constructor to enforce singleton pattern */

    private XylophoneSynthesizer() {}

    /**
     * Returns the unique instance of the xylophone synthesizer.
     *
     * @return the singleton instance
     */

    public static synchronized XylophoneSynthesizer getInstance() {
        if (instance == null) {
            instance = new XylophoneSynthesizer();
        }
        return instance;
    }

    /**
     * Synthesizes audio samples for the given note, applying multiple harmonics
     * and an exponential decay envelope.
     *
     * @param note The musical note to synthesize
     * @param tempo The tempo in beats per minute (BPM)
     * @param volume The volume level (0.0 to 1.0)
     * @return an array of audio samples representing the xylophone sound
     */

    @Override
    public double[] synthesize(Note note, int tempo, double volume) {
        double duration = note.getDuration(tempo)  / 1000.0;
        int nSamples = (int) (SAMPLE_RATE * duration);
        double[] samples = new double[nSamples];

        double f = note.getFrequency();
        int nHarmonics = Math.max(1, note.getNumHarmonics()); // au moins 1 harmonique

        for (int j = 0; j < nSamples; j++) {
            double t = j / (double) SAMPLE_RATE;
            double env = Math.exp(-3 * t); // enveloppe exponentielle
            double sum = 0;

            for (int i = 1; i <= nHarmonics; i++) {
                sum += Math.sin(2 * Math.PI * 2 * i * f * t) * Math.exp(-(2 * i + 1));
            }

            samples[j] = volume * env * sum / nHarmonics;
        }

        return samples;
    }
}

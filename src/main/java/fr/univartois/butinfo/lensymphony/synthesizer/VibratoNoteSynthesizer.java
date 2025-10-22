package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;

/**
 * A decorator that adds a vibrato effect to a NoteSynthesizer.
 * The vibrato is simulated by adding a small periodic modulation
 * to the frequency of the generated sound.
 *
 * Vibrato formula:
 * ∇(t) = p * sin(2π * v * t)
 * s'(t) = s(t) + ∇(t)
 *
 * where:
 * p = vibrato depth (amplitude of modulation)
 * v = vibrato rate (frequency of modulation in Hz)
 *
 * Default parameters: p = 0.01, v = 6 Hz
 *
 * Example usage:
 * NoteSynthesizer piano = new BasicNoteSynthesizer();
 * NoteSynthesizer violin = new VibratoNoteSynthesizer(piano);
 *
 * @author ...
 * @version 0.1.0
 */
public final class VibratoNoteSynthesizer implements NoteSynthesizer {

    /**
     * The base synthesizer (decorated).
     */
    private final NoteSynthesizer baseSynthesizer;

    /**
     * The vibrato depth (in amplitude).
     */
    private final double depth;

    /**
     * The vibrato rate (in Hz).
     */
    private final double rate;

    /**
     * Creates a VibratoNoteSynthesizer with default parameters (depth = 0.01, rate = 6Hz).
     *
     * @param baseSynthesizer The synthesizer to decorate.
     */
    public VibratoNoteSynthesizer(NoteSynthesizer baseSynthesizer) {
        this(baseSynthesizer, 0.01, 6.0);
    }

    /**
     * Creates a VibratoNoteSynthesizer with custom parameters.
     *
     * @param baseSynthesizer The synthesizer to decorate.
     * @param depth The vibrato depth.
     * @param rate The vibrato rate (in Hz).
     */
    public VibratoNoteSynthesizer(NoteSynthesizer baseSynthesizer, double depth, double rate) {
        if (baseSynthesizer == null) {
            throw new IllegalArgumentException("Base synthesizer cannot be null.");
        }
        this.baseSynthesizer = baseSynthesizer;
        this.depth = depth;
        this.rate = rate;
    }

    /**
     * Synthesizes a note with a vibrato effect.
     *
     * @param note The note to synthesize.
     * @param tempo The tempo in beats per minute.
     * @param volume The volume (0.0 to 1.0).
     * @return An array of audio samples with vibrato applied.
     */
    @Override
    public double[] synthesize(Note note, int tempo, double volume) {
        double[] baseSamples = baseSynthesizer.synthesize(note, tempo, volume);
        double[] vibratoSamples = new double[baseSamples.length];

        for (int i = 0; i < baseSamples.length; i++) {
            double t = i / (double) SAMPLE_RATE;
            double modulation = depth * Math.sin(2 * Math.PI * rate * t);
            vibratoSamples[i] = baseSamples[i] + modulation;
        }

        return vibratoSamples;
    }
}

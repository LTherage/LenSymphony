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
 * Default parameters: depth = 0.01, rate = 6 Hz
 */
public final class VibratoNoteSynthesizer extends NoteSynthesizerDecorator {
    /**
     * The depth of the vibrato effect (e.g., 0.01).
     */
    private final double depth;
    /**
     * The vibrato rate (e.g., 6 Hz).
     */
    private final double rate;

    /**
     * Creates a new VibratoNoteSynthesizer.
     * @param baseSynthesizer
     */
    public VibratoNoteSynthesizer(NoteSynthesizer baseSynthesizer) {
        this(baseSynthesizer, 0.01, 6.0);
    }

    /**
     * Creates a new VibratoNoteSynthesizer.
     * @param baseSynthesizer
     * @param depth
     * @param rate
     */
    public VibratoNoteSynthesizer(NoteSynthesizer baseSynthesizer, double depth, double rate) {
        super(baseSynthesizer);
        this.depth = depth;
        this.rate = rate;
    }

    /**
     * function synthesize()
     * @param note The note to synthesize.
     * @param tempo The tempo in beats per minute (BPM).
     * @param volume The volume level for the note (0.0 to 1.0).
     *
     * @return
     */
    @Override
    public double[] synthesize(Note note, int tempo, double volume) {
        double[] baseSamples = super.synthesize(note, tempo, volume);
        double[] vibratoSamples = new double[baseSamples.length];

        for (int i = 0; i < baseSamples.length; i++) {
            double t = i / (double) SAMPLE_RATE;
            double modulation = depth * Math.sin(2 * Math.PI * rate * t);
            vibratoSamples[i] = baseSamples[i] + modulation;
        }

        return vibratoSamples;
    }
}

package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;

/**
 * BassDrumSynthesizer is a singleton class that synthesizes bass drum (kick drum) sounds.
 * It implements the NoteSynthesizer interface and generates a low-frequency sound
 * with exponential decay and a linearly decreasing frequency.
 *
 * Example usage:
 * <pre>
 * BassDrumSynthesizer synth = BassDrumSynthesizer.getInstance();
 * double[] samples = synth.synthesize(note, tempo, volume);
 * </pre>
 *
 * The default frequency range is 60 Hz (start) to 40 Hz (end).
 *
 * @author Ludovic Thérage
 * @version 0.1.0
 */

public class BassDrumSynthesizer implements NoteSynthesizer {

    /** The single instance of the BassDrumSynthesizer. */

    private static BassDrumSynthesizer instance;
    /** Starting frequency of the bass drum (Hz). */

    private final double fStart;

    /** Ending frequency of the bass drum (Hz). */

    private final double fEnd;


    /**
     * Private constructor to prevent direct instantiation.
     *
     * @param fStart Starting frequency (Hz)
     * @param fEnd Ending frequency (Hz)
     */

    private BassDrumSynthesizer(double fStart, double fEnd) {
        this.fStart = fStart;
        this.fEnd = fEnd;
    }

    /**
     * Returns the unique instance of BassDrumSynthesizer.
     * If it does not exist yet, it is created with default frequencies
     * (60 Hz start to 40 Hz end).
     *
     * @return the singleton instance of BassDrumSynthesizer
     */

    public static BassDrumSynthesizer getInstance() {
        if (instance == null) {
            instance = new BassDrumSynthesizer(60, 40);
        }
        return instance;
    }

    /**
     * Synthesizes audio samples for the given note, using exponential decay
     * and a linearly decreasing frequency from fStart to fEnd over the note's duration.
     *
     * @param note The musical note to synthesize
     * @param tempo The tempo in beats per minute (BPM)
     * @param volume The volume level (0.0 to 1.0)
     * @return an array of audio samples representing the synthesized bass drum
     */

    @Override
    public double[] synthesize(Note note, int tempo, double volume) {
        double duration = note.getDuration(tempo) / 1000.0;
        int sampleCount = (int) (SAMPLE_RATE * duration);
        double[] samples = new double[sampleCount];

        if(note.getFrequency() == 0){
            return samples;
        }

        for (int i = 0; i < sampleCount; i++) {
            double t = i / (double) SAMPLE_RATE;
            double f = fStart + t * (fEnd - fStart) / duration;
            double amplitude = volume * Math.exp(-5 * t);
            samples[i] = amplitude * Math.sin(2 * Math.PI * f * t);
        }

        return samples;
    }
}

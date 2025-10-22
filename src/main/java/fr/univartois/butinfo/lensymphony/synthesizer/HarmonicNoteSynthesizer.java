package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;

import java.util.Arrays;

/**
 * A NoteSynthesizer decorator that adds harmonics to the base sound.
 * Each harmonic is a sinusoidal component at a multiple of the base frequency.
 * <p>
 * Formula:
 * s(t) = (1/n) * Σ_{i=1..n} sin(2π * i * f * t) / √i
 * <p>
 * The result is a richer sound similar to real instruments.
 *
 * @author ...
 * @version 1.0
 */
public class HarmonicNoteSynthesizer implements NoteSynthesizer {

    /**
     * The decorated synthesizer (base instrument).
     */
    private final NoteSynthesizer baseSynthesizer;

    /**
     * The number of harmonics to add.
     */
    private final int numHarmonics;

    /**
     * Creates a new harmonic decorator.
     *
     * @param baseSynthesizer The underlying synthesizer.
     * @param numHarmonics    The number of harmonics to add (>= 1).
     */
    public HarmonicNoteSynthesizer(NoteSynthesizer baseSynthesizer, int numHarmonics) {
        if (baseSynthesizer == null)
            throw new IllegalArgumentException("Base synthesizer must not be null");
        if (numHarmonics < 1)
            throw new IllegalArgumentException("Number of harmonics must be >= 1");

        this.baseSynthesizer = baseSynthesizer;
        this.numHarmonics = numHarmonics;
    }

    /**
     * Synthesizes a note with added harmonics.
     * @param note The note to synthesize.
     * @param tempo The tempo in beats per minute (BPM).
     * @param volume The volume level for the note (0.0 to 1.0).
     *
     * @return
     */
    @Override
    public double[] synthesize(Note note, int tempo, double volume) {
        double[] baseSamples = baseSynthesizer.synthesize(note, tempo, volume);

        if (numHarmonics <= 1 || note.getPitch() == null) {
            return baseSamples;
        }

        int sampleCount = baseSamples.length;
        double fundamentalFreq = note.getFrequency();

        double[] result = Arrays.copyOf(baseSamples, sampleCount);

        for (int i = 2; i <= numHarmonics; i++) {
            double harmonicFreq = fundamentalFreq * i;
            double amplitude = volume / numHarmonics * (1.0 / Math.sqrt(i));

            for (int t = 0; t < sampleCount; t++) {
                double time = (double) t / SAMPLE_RATE;
                result[t] += amplitude * Math.sin(2 * Math.PI * harmonicFreq * time);
            }
        }
        return result;
    }
}
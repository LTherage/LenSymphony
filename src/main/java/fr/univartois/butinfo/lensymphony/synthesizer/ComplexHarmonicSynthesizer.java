package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;
import java.util.function.BiFunction;
import java.util.function.IntToDoubleFunction;

/**
 * The {@code ComplexHarmonicSynthesizer} class is a decorator for a {@link NoteSynthesizer}
 * that adds multiple harmonic components (overtones) to the synthesized sound.
 *
 * <p>This class allows generating richer and more complex timbres by superimposing harmonics
 * on a base note produced by another {@link NoteSynthesizer}.</p>
 *
 * <h2>Overview</h2>
 * <ul>
 *   <li>Uses a base synthesizer to generate the primary note signal.</li>
 *   <li>Adds a configurable number of harmonics, each with its own frequency ratio and amplitude envelope.</li>
 *   <li>Normalizes the resulting signal to prevent clipping.</li>
 * </ul>
 *
 * <h2>Constructor</h2>
 * <p>
 * <strong>Parameters:</strong>
 * <ul>
 *   <li>{@code baseSynthesizer}: the base {@link NoteSynthesizer} to decorate.</li>
 *   <li>{@code numHarmonics}: the number of harmonic components to generate.</li>
 *   <li>{@code harmonicFunction}: a function defining the frequency ratio for each harmonic.
 *       For example, {@code i -> i} produces integer multiples (standard harmonics).</li>
 *   <li>{@code amplitudeFunction}: a function defining the amplitude of each harmonic over time,
 *       allowing dynamic shaping of the harmonic envelope.</li>
 * </ul>
 * </p>
 *
 * <h2>Methods</h2>
 *
 * <h3>{@link #synthesize(Note, int, double)}</h3>
 * <p>
 * Generates the audio samples for a given note with added harmonics.
 * <ul>
 *   <li>{@code note}: the musical note to synthesize.</li>
 *   <li>{@code tempo}: tempo in beats per minute.</li>
 *   <li>{@code volume}: overall playback volume (0.0 to 1.0).</li>
 * </ul>
 *
 * <p>The method works by:</p>
 * <ol>
 *   <li> Obtaining the base samples from the decorated synthesizer.</li>
 *   <li>Iterating through each harmonic (1 to {@code numHarmonics}):</li>
 *   <ul>
 *       <li>Computing the harmonic frequency using {@code harmonicFunction}.</li>
 *       <li>Applying the amplitude envelope using {@code amplitudeFunction}.</li>
 *       <li>Adding the harmonic sine wave to the result array.</li>
 *   </ul>
 *   <li>Normalizing the final result by averaging the sum of the base signal and all harmonics.</li>
 * </ol>
 *
 * @see NoteSynthesizer
 * @see fr.univartois.butinfo.lensymphony.notes.Note
 * @see VibratoNoteSynthesizer
 *
 * @author Samuel Bonnet
 * @version 0.1.0
 */

public class ComplexHarmonicSynthesizer implements NoteSynthesizer {
    /**
     * The decorated synthesizer (base instrument).
     */
    private final NoteSynthesizer baseSynthesizer;
    /**
     * The number of harmonics to add.
     */
    private final int numHarmonics;
    /**
     * The harmonic function.
     */
    private final IntToDoubleFunction harmonicFunction;
    /**
     * Creates an amplitude envelope function.
     */
    private final BiFunction<Integer, Double, Double> amplitudeFunction;

    /**
     * Constructor for the {@code ComplexHarmonicSynthesizer} class.
     * @param baseSynthesizer
     * @param numHarmonics
     * @param harmonicFunction
     * @param amplitudeFunction
     */
    public ComplexHarmonicSynthesizer(NoteSynthesizer baseSynthesizer, int numHarmonics, IntToDoubleFunction harmonicFunction, BiFunction<Integer, Double, Double> amplitudeFunction) {
        if (baseSynthesizer == null) {
            throw new IllegalArgumentException("Base synthesizer must not be null");
        }
        this.baseSynthesizer = baseSynthesizer;
        this.numHarmonics = numHarmonics;
        this.harmonicFunction = harmonicFunction;
        this.amplitudeFunction = amplitudeFunction;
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
        // collect signal du synthe de base
        double[] result = baseSynthesizer.synthesize(note, tempo, volume);
        int sampleCount = result.length;
        double freq = note.getFrequency();

        // Ajout harmoniques au signal
        for (int i = 2; i <= numHarmonics; i++) {
            double harmonicRatio = harmonicFunction.applyAsDouble(i);

            for (int t = 0; t < sampleCount; t++) {
                double time = t / (double) SAMPLE_RATE;
                double amp = amplitudeFunction.apply(i, time) * volume;
                result[t] += amp * Math.sin(2 * Math.PI * freq * harmonicRatio * time)/ numHarmonics;
            }
        }
        return result;
    }
}

package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;
import java.util.function.BiFunction;
import java.util.function.IntToDoubleFunction;

/**
 * Decorator NoteSynthesizer that adds complex harmonics to an existing synthesizer.
 */
public class ComplexHarmonicSynthesizer implements NoteSynthesizer {

    private final NoteSynthesizer baseSynthesizer;
    private final int numHarmonics;
    private final IntToDoubleFunction harmonicFunction;
    private final BiFunction<Integer, Double, Double> amplitudeFunction;

    public ComplexHarmonicSynthesizer(NoteSynthesizer baseSynthesizer, int numHarmonics, IntToDoubleFunction harmonicFunction, BiFunction<Integer, Double, Double> amplitudeFunction) {
        if (baseSynthesizer == null) {
            throw new IllegalArgumentException("Base synthesizer must not be null");
        }
        this.baseSynthesizer = baseSynthesizer;
        this.numHarmonics = numHarmonics;
        this.harmonicFunction = harmonicFunction;
        this.amplitudeFunction = amplitudeFunction;
    }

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

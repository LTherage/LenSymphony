package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;
import fr.univartois.butinfo.lensymphony.synthesizer.NoteSynthesizer;

public class ComplexHarmonicSynthesizer implements NoteSynthesizer {

    private final NoteSynthesizer baseSynthesizer;
    private final int numHarmonics;
    private final java.util.function.IntToDoubleFunction harmonicFunction;
    private final java.util.function.BiFunction<Integer, Double, Double> amplitudeFunction;

    public ComplexHarmonicSynthesizer(NoteSynthesizer baseSynthesizer, int numHarmonics,
                                      java.util.function.IntToDoubleFunction harmonicFunction,
                                      java.util.function.BiFunction<Integer, Double, Double> amplitudeFunction) {
        this.baseSynthesizer = baseSynthesizer;
        this.numHarmonics = numHarmonics;
        this.harmonicFunction = harmonicFunction;
        this.amplitudeFunction = amplitudeFunction;
    }

    @Override
    public double[] synthesize(Note note, int tempo, double volume) {
        double[] base = baseSynthesizer.synthesize(note, tempo, volume);
        int sampleCount = base.length;
        double[] result = new double[sampleCount];
        double freq = note.getFrequency();
        for (int i = 1; i <= numHarmonics; i++) {
            double harmonicRatio = harmonicFunction.applyAsDouble(i);
            for (int t = 0; t < sampleCount; t++) {
                double time = t / (double) SAMPLE_RATE;
                double amp = amplitudeFunction.apply(i, time) * volume;
                result[t] += amp * Math.sin(2 * Math.PI * freq * harmonicRatio * time);
            }
        }
        for (int i = 0; i < sampleCount; i++) {
            result[i] = (result[i] + base[i]) / (numHarmonics + 1);
        }
        return result;
    }
}

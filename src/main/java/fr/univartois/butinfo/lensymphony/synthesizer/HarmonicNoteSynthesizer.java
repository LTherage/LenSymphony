package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;

/**
 * A NoteSynthesizer decorator that adds harmonics to the base sound.
 * Each harmonic is a sinusoidal component at a multiple of the base frequency.
 *
 * Formula:
 *   s(t) = (1/n) * Σ_{i=1..n} sin(2π * i * f * t) / √i
 *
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

    @Override
    public double[] synthesize(Note note, int tempo, double volume) {
        double[] baseSamples = baseSynthesizer.synthesize(note, tempo, volume);

        // Si pas d'harmoniques supplémentaires ou si c'est un silence (pas de pitch), on retourne le son de base
        if (numHarmonics <= 1 || note.getPitch() == null) {
            return baseSamples;
        }

        // Calcul de la durée et de la fréquence fondamentale
        double durationSeconds = note.getDuration(tempo) / 1000.0;
        double fundamentalFreq = note.getFrequency();

        int sampleCount = baseSamples.length;
        double[] harmonicSamples = new double[sampleCount];

        // Calcul des harmoniques (on commence à i=2 pour éviter la duplication du fondamental)
        for (int i = 2; i <= numHarmonics; i++) {
            double harmonicFreq = fundamentalFreq * i;
            double amplitude = volume / (numHarmonics - 1) * (1.0 / Math.sqrt(i));

            for (int t = 0; t < sampleCount; t++) {
                double time = t / SAMPLE_RATE;
                harmonicSamples[t] += amplitude * Math.sin(2 * Math.PI * harmonicFreq * time);
            }
        }

        // Combinaison du son de base et des harmoniques
        double[] result = new double[sampleCount];
        for (int i = 0; i < sampleCount; i++) {
            result[i] = baseSamples[i] + harmonicSamples[i];
        }

        return result;
    }
}
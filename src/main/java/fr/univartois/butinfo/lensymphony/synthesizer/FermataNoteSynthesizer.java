package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;

/**
 * Un décorateur de NoteSynthesizer qui ajoute un "point d’orgue" (fermata)
 * à une note, en allongeant sa durée.
 */
public class FermataNoteSynthesizer implements NoteSynthesizer {

    private final NoteSynthesizer baseSynthesizer;
    private final double extraDurationFactor;

    /**
     * Crée un décorateur Fermata qui allonge la durée des notes.
     *
     * @param baseSynthesizer Le synthétiseur de base à décorer.
     * @param extraDurationFactor Le facteur d’allongement (0.5 = +50% de durée).
     */
    public FermataNoteSynthesizer(NoteSynthesizer baseSynthesizer, double extraDurationFactor) {
        this.baseSynthesizer = baseSynthesizer;
        this.extraDurationFactor = extraDurationFactor;
    }

    @Override
    public double[] synthesize(Note note, int tempo, double volume) {
        double[] samples = baseSynthesizer.synthesize(note, tempo, volume);

        double noteBeats = note.getDuration(tempo);

        double baseDurationSeconds = (60.0 / tempo) * noteBeats;

        double extendedDurationSeconds = baseDurationSeconds * (1 + extraDurationFactor);

        int baseSamples = (int) (SAMPLE_RATE * baseDurationSeconds);

        int extendedSamplesCount = (int) (SAMPLE_RATE * extendedDurationSeconds);

        double[] extendedSamples = new double[extendedSamplesCount];


        System.arraycopy(samples, 0, extendedSamples, 0, Math.min(samples.length, extendedSamplesCount));

        double sustainValue = samples[samples.length - 1];

        for (int i = samples.length; i < extendedSamples.length; i++) {
            extendedSamples[i] = sustainValue;
        }

        return extendedSamples;
    }
}

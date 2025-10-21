package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;

/**
 * A decorator for {@link NoteSynthesizer} that adds a "fermata" effect to a note,
 * extending its duration beyond the original length.
 */
public class FermataNoteSynthesizer implements NoteSynthesizer {

    private final NoteSynthesizer baseSynthesizer;
    private final double extraDurationFactor;

    /**
     * Creates a Fermata decorator that lengthens the duration of notes.
     *
     * @param baseSynthesizer The base synthesizer to decorate.
     * @param extraDurationFactor The duration extension factor (e.g., 0.5 = +50% duration).
     */
    public FermataNoteSynthesizer(NoteSynthesizer baseSynthesizer, double extraDurationFactor) {
        this.baseSynthesizer = baseSynthesizer;
        this.extraDurationFactor = extraDurationFactor;
    }
    /**
     * Synthesizes a note with an added fermata effect, producing audio samples with an extended duration.
     *
     * @param note The note to synthesize.
     * @param tempo The tempo in beats per minute.
     * @param volume The playback volume.
     * @return An array of audio samples representing the extended note.
     */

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

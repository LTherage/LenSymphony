package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;

/**
 * A synthesizer that generates a square wave for a given note, volume,
 * and tempo on a specific channel.
 * <p>
 * The square wave is synthesized using its harmonic series:
 * square(t) = (4/π) * Σ (sin(2π * n * f * t) / n), for n odd.
 */
public class SquareNoteSynthesizer implements NoteSynthesizer {

    private final int channel;

    /**
     * Creates a SquareNoteSynthesizer for a specific channel.
     *
     * @param channel The audio output channel.
     */
    public SquareNoteSynthesizer(int channel) {
        this.channel = channel;
    }

    @Override
    public double[] synthesize(Note note, int tempo, double volume) {
        int sampleRate = 44100;
        double durationSeconds = (double) note.getDuration(tempo) / 1000;
        int length = (int) (sampleRate * durationSeconds);
        double[] samples = new double[length];

        double freq = note.getFrequency();
        int harmonics = 15;

        for (int i = 0; i < length; i++) {
            double t = i / (double) sampleRate;
            double sum = 0.0;

            for (int n = 1; n <= harmonics; n += 2) {
                sum += Math.sin(2 * Math.PI * n * freq * t) / n;
            }

            samples[i] = (4 / Math.PI) * sum * volume;
        }

        return samples;
    }
}

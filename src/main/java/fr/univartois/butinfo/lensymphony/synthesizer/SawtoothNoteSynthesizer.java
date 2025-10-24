package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;

/**
 * A synthesizer that generates a sawtooth wave for a given note, volume,
 * and tempo on a specific channel.
 *
 * The sawtooth wave is synthesized using its harmonic series:
 *   saw(t) = Σ (sin(2π * n * f * t) / n) for n = 1..N
 *
 * More harmonics = richer/brighter sound but higher CPU cost.
 */
public class SawtoothNoteSynthesizer implements NoteSynthesizer {

    private final int channel;

    /**
     * Creates a SawtoothNoteSynthesizer for a specific channel.
     *
     * @param channel The audio output channel.
     */
    public SawtoothNoteSynthesizer(int channel) {
        this.channel = channel;
    }

    @Override
    public double[] synthesize(Note note, int tempo, double volume) {
        int sampleRate = 44100;
        double durationSeconds = (double) note.getDuration(tempo) / 1000;
        int length = (int) (sampleRate * durationSeconds);
        double[] samples = new double[length];

        double freq = note.getFrequency();
        int harmonics = 25;

        for (int i = 0; i < length; i++) {
            double t = i / (double) sampleRate;
            double sum = 0.0;

            for (int n = 1; n <= harmonics; n++) {
                sum += Math.sin(2 * Math.PI * n * freq * t) / n;
            }

            samples[i] = (sum / 2.0) * volume * 8.5;
        }
        return samples;
    }
}
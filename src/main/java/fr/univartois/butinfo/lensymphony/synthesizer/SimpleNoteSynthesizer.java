package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;
/**
 * A simple implementation of {@link NoteSynthesizer} that generates a sine wave
 * for a given note, volume, and tempo on a specific channel.
 */

public class SimpleNoteSynthesizer implements NoteSynthesizer {

    private final int channel;
    /**
     * Creates a SimpleNoteSynthesizer for a specific channel.
     *
     * @param channel The audio channel this synthesizer outputs to.
     */

    public SimpleNoteSynthesizer(int channel) {
        this.channel = channel;
    }
    /**
     * Synthesizes a note by generating a sine wave corresponding to its frequency
     * and duration, scaled by the specified volume.
     *
     * @param note The note to synthesize.
     * @param tempo The tempo in beats per minute.
     * @param volume The playback volume (0.0 = silent, 1.0 = maximum).
     * @return An array of audio samples representing the synthesized note.
     */

    @Override
    public double[] synthesize(Note note, int tempo, double volume) {
        int sampleRate = 44100;
        double durationSeconds = (double) note.getDuration(tempo) / 1000;
        int length = (int)(sampleRate * durationSeconds);
        double[] samples = new double[length];
        double freq = note.getFrequency();
        for (int i = 0; i < length; i++) {
            samples[i] = Math.sin(2 * Math.PI * freq * i / sampleRate) * volume;
        }
        return samples;
    }

}

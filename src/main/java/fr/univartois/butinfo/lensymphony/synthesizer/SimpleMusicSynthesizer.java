package fr.univartois.butinfo.lensymphony.synthesizer;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import fr.univartois.butinfo.lensymphony.notes.Note;

/**
 * SimpleMusicSynthesizer - synthesizes a sequence of notes into audio.
 * Mono-voice: notes are played one after another.
 *
 * <p>This class uses a {@link NoteSynthesizer} to generate the audio samples
 * for each note in a sequence, and concatenates them into a single audio array.</p>
 *
 * <p>Default volume for each note is {@value #DEFAULT_VOLUME}.</p>
 *
 * @author ...
 */
public final class SimpleMusicSynthesizer implements MusicSynthesizer {

    private static final double DEFAULT_VOLUME = 0.5;

    /** Tempo in BPM */
    private int tempo;

    /** List of notes to play */
    private List<Note> notes;

    /** Note synthesizer used to generate audio */
    private final NoteSynthesizer synthesizer;

    /** Generated audio samples */
    private double[] samples;

    /**
     * Creates a new SimpleMusicSynthesizer with a list of notes.
     *
     * @param tempo the tempo in beats per minute
     * @param notes the list of notes to synthesize
     * @param synthesizer the note synthesizer to use
     */

    public SimpleMusicSynthesizer(int tempo, List<Note> notes, NoteSynthesizer synthesizer) {
        this.tempo = tempo;
        this.notes = notes != null ? notes : new ArrayList<>();
        this.synthesizer = synthesizer;
        this.samples = new double[0];
    }

    /**
     * Creates a new SimpleMusicSynthesizer with an empty note list.
     *
     * @param tempo the tempo in beats per minute
     * @param synthesizer the note synthesizer to use
     */

    public SimpleMusicSynthesizer(int tempo, NoteSynthesizer synthesizer) {
        this.tempo = tempo;
        this.notes = new ArrayList<>();
        this.synthesizer = synthesizer;
        this.samples = new double[0];
    }

    /**
     * Synthesizes all notes in the sequence and stores the resulting audio samples.
     */

    @Override
    public void synthesize() {
        for (Note note : notes) {
            double[] noteSamples = synthesizer.synthesize(note, tempo, DEFAULT_VOLUME);

            int prevLength = samples.length;
            samples = Arrays.copyOf(samples, samples.length + noteSamples.length);
            System.arraycopy(noteSamples, 0, samples, prevLength, noteSamples.length);
        }
    }

    /**
     * Returns the concatenated audio samples for all synthesized notes.
     *
     * @return the audio samples
     */

    @Override
    public double[] getSamples() {
        return samples;
    }

    /**
     * Returns the {@link NoteSynthesizer} used by this music synthesizer.
     *
     * @return the note synthesizer
     */

    public NoteSynthesizer getSynthesizer() {
        return synthesizer;
    }
}

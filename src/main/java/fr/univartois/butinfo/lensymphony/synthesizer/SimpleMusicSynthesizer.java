package fr.univartois.butinfo.lensymphony.synthesizer;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import fr.univartois.butinfo.lensymphony.notes.Note;

/**
 * SimpleMusicSynthesizer - synthétise une séquence de notes en audio.
 * Mono-voix : les notes sont jouées les unes après les autres.
 *
 * @author ...
 */
public final class SimpleMusicSynthesizer implements MusicSynthesizer {

    private static final double DEFAULT_VOLUME = 0.5;

    /** Tempo en BPM */
    private int tempo;

    /** Liste des notes à jouer */
    private List<Note> notes;

    /** Synthétiseur de notes */
    private final NoteSynthesizer synthesizer;

    /** Échantillons audio générés */
    private double[] samples;

    public SimpleMusicSynthesizer(int tempo, List<Note> notes, NoteSynthesizer synthesizer) {
        this.tempo = tempo;
        this.notes = notes != null ? notes : new ArrayList<>();
        this.synthesizer = synthesizer;
        this.samples = new double[0];
    }

    public SimpleMusicSynthesizer(int tempo, NoteSynthesizer synthesizer) {
        this.tempo = tempo;
        this.notes = new ArrayList<>();
        this.synthesizer = synthesizer;
        this.samples = new double[0];
    }

    @Override
    public void synthesize() {
        for (Note note : notes) {
            double[] noteSamples = synthesizer.synthesize(note, tempo, DEFAULT_VOLUME);

            int prevLength = samples.length;
            samples = Arrays.copyOf(samples, samples.length + noteSamples.length);
            System.arraycopy(noteSamples, 0, samples, prevLength, noteSamples.length);
        }
    }

    @Override
    public double[] getSamples() {
        return samples;
    }

    public NoteSynthesizer getSynthesizer() {
        return synthesizer;
    }
}

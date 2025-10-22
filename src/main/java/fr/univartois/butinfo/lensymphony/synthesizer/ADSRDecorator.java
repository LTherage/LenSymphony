package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;

/**
 * Decorator that applies an ADSR envelope (Attack, Decay, Sustain, Release)
 * to the sound produced by a {@link NoteSynthesizer}.
 */

public class ADSRDecorator extends NoteSynthesizerDecorator {

    private final double attack;
    private final double decay;
    private final double sustain;
    private final double release;

    public ADSRDecorator(NoteSynthesizer decorated, double attack, double decay, double sustain, double release) {
        super(decorated);
        this.attack = attack;
        this.decay = decay;
        this.sustain = sustain;
        this.release = release;
    }

    @Override
    public double[] synthesize(Note note, int tempo, double volume) {
        double[] samples = super.synthesize(note, tempo, volume);
        double totalTime = note.getDuration(tempo) / 1000.0;

        double[] result = new double[samples.length];
        for (int i = 0; i < samples.length; i++) {
            double t = i / (double) SAMPLE_RATE;
            double V = getEnvelopeValue(t, totalTime);
            result[i] = samples[i] * V;
        }
        return result;
    }

    private double getEnvelopeValue(double t, double T) {
        if (t < 0 || t > T) return 0;
        if (t < attack)
            return t / attack;
        else if (t < attack + decay)
            return 1 - ((t - attack) / decay) * (1 - sustain);
        else if (t < T - release)
            return sustain;
        else
            return sustain * (1 - ((t - (T - release)) / release));
    }
}

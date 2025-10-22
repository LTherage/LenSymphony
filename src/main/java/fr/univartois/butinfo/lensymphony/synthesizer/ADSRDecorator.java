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

    /**
     * Constructs an ADSRDecorator that applies the given ADSR envelope
     * to the specified {@link NoteSynthesizer}.
     *
     * @param decorated the NoteSynthesizer to decorate
     * @param attack the attack duration in seconds
     * @param decay the decay duration in seconds
     * @param sustain the sustain level (0.0 to 1.0)
     * @param release the release duration in seconds
     */

    public ADSRDecorator(NoteSynthesizer decorated, double attack, double decay, double sustain, double release) {
        super(decorated);
        this.attack = attack;
        this.decay = decay;
        this.sustain = sustain;
        this.release = release;
    }

    /**
     * Synthesizes the sound of the given {@link Note} applying the ADSR envelope.
     *
     * @param note the note to synthesize
     * @param tempo the tempo in beats per minute (used to calculate note duration)
     * @param volume the volume multiplier (0.0 to 1.0)
     * @return an array of audio samples representing the synthesized note
     */

    @Override
    public double[] synthesize(Note note, int tempo, double volume) {
        double[] samples = super.synthesize(note, tempo, volume);
        double totalTime = note.getDuration(tempo) / 1000.0;

        double[] result = new double[samples.length];
        for (int i = 0; i < samples.length; i++) {
            double t = i / (double) SAMPLE_RATE;
            double v = getEnvelopeValue(t, totalTime);
            result[i] = samples[i] * v;
        }
        return result;
    }

    /**
     * Computes the envelope multiplier at a specific time based on the ADSR parameters.
     *
     * @param t the current time in seconds
     * @param T the total duration of the note in seconds
     * @return the amplitude multiplier (0.0 to 1.0) for the current time
     */

    private double getEnvelopeValue(double t, double T) {
        if (t < 0 || t > T){
            return 0;
        }
        if (t < attack){
            return t / attack;
        }
        else if (t < attack + decay) {
            return 1 - ((t - attack) / decay) * (1 - sustain);
        }
        else if (t < T - release) {
            return sustain;
        }
        else {
            return sustain * (1 - ((t - (T - release)) / release));
        }
    }
}

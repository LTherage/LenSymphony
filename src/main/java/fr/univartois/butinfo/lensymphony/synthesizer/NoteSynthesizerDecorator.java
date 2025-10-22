package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;

/**
 * Base abstract class for {@link NoteSynthesizer} decorators.
 * It delegates calls to a decorated synthesizer.
 */

public abstract class NoteSynthesizerDecorator implements NoteSynthesizer {

    /**
     * The decorated synthesizer.
     */
    protected final NoteSynthesizer decorated;

    /**
     * Creates a new {@code NoteSynthesizer} decorator.
     *
     * @param decorated the synthesizer to decorate.
     */
    protected NoteSynthesizerDecorator(NoteSynthesizer decorated) {
        this.decorated = decorated;
    }

    @Override
    public double[] synthesize(Note note, int tempo, double volume) {
        return decorated.synthesize(note, tempo, volume);
    }
}

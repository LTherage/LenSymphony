package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;

/**
 * Classe abstraite de base pour les décorateurs de NoteSynthesizer.
 * Elle délègue l'appel à un synthétiseur décoré.
 */
public abstract class NoteSynthesizerDecorator implements NoteSynthesizer {

    /**
     * Le synthétiseur décoré.
     */
    protected final NoteSynthesizer decorated;

    /**
     * Crée un nouveau décorateur de NoteSynthesizer.
     *
     * @param decorated Le synthétiseur à décorer.
     */
    protected NoteSynthesizerDecorator(NoteSynthesizer decorated) {
        this.decorated = decorated;
    }

    @Override
    public double[] synthesize(Note note, int tempo, double volume) {
        return decorated.synthesize(note, tempo, volume);
    }
}

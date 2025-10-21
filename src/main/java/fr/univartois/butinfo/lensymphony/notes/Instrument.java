package fr.univartois.butinfo.lensymphony.notes;

import fr.univartois.butinfo.lensymphony.synthesizer.HarmonicNoteSynthesizer;
import fr.univartois.butinfo.lensymphony.synthesizer.NoteSynthesizer;
import fr.univartois.butinfo.lensymphony.synthesizer.SimpleNoteSynthesizer;

/**
 * Représente les instruments disponibles dans LenSymphony.
 * Chaque instrument est associé à un {@link NoteSynthesizer} spécifique
 * permettant de générer les sons correspondants.
 *
 * @author ...
 * @version 0.2.0
 */
public enum Instrument {

    /**
     * Instrument par défaut : un piano simple.
     * Le canal MIDI 0 est utilisé pour cet instrument.
     */
    PIANO(new SimpleNoteSynthesizer(0)),

    HARMONIC_PIANO(new HarmonicNoteSynthesizer(new SimpleNoteSynthesizer(5), 18));

    /**
     * Le synthétiseur associé à cet instrument.
     */
    private final NoteSynthesizer synthesizer;

    Instrument(NoteSynthesizer synthesizer) {
        if (synthesizer == null) {
            throw new IllegalArgumentException("Synthesizer must not be null");
        }
        this.synthesizer = synthesizer;
    }

    public NoteSynthesizer getSynthesizer() {
        return synthesizer;
    }

    @Override
    public String toString() {
        String name = name().toLowerCase();
        return name.substring(0, 1).toUpperCase() + name.substring(1);
    }
}

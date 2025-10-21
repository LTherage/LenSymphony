package fr.univartois.butinfo.lensymphony.notes;

import fr.univartois.butinfo.lensymphony.synthesizer.HarmonicNoteSynthesizer;
import fr.univartois.butinfo.lensymphony.synthesizer.NoteSynthesizer;
import fr.univartois.butinfo.lensymphony.synthesizer.SimpleNoteSynthesizer;

/**
 * Represents the instruments available in LenSymphony.
 * <p>
 * Each instrument is associated with a specific {@link NoteSynthesizer}
 * that generates the corresponding sounds.
 */
public enum Instrument {

    /**
     * The {@link NoteSynthesizer} associated with this instrument.
     */
    PIANO(new SimpleNoteSynthesizer(0)),

    HARMONIC_PIANO(new HarmonicNoteSynthesizer(new SimpleNoteSynthesizer(5), 18));

    /**
     * Le synthétiseur associé à cet instrument.
     */
    private final NoteSynthesizer synthesizer;
    /**
     * Constructs an instrument with the given synthesizer.
     *
     * @param synthesizer The synthesizer to associate with this instrument.
     * @throws IllegalArgumentException if the synthesizer is null.
     */
    Instrument(NoteSynthesizer synthesizer) {
        if (synthesizer == null) {
            throw new IllegalArgumentException("Synthesizer must not be null");
        }
        this.synthesizer = synthesizer;
    }
    /**
     * Returns the synthesizer associated with this instrument.
     *
     * @return The {@link NoteSynthesizer} of this instrument.
     */
    public NoteSynthesizer getSynthesizer() {
        return synthesizer;
    }
    /**
     * Returns the instrument name as a capitalized string.
     *
     * @return The display name of the instrument.
     */
    @Override
    public String toString() {
        String name = name().toLowerCase();
        return name.substring(0, 1).toUpperCase() + name.substring(1);
    }
}

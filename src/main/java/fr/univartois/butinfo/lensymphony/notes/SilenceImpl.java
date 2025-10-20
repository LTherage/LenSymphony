/**
 * LenSymphony - A simple music synthesizer library developed in Lens, France.
 * Copyright (c) 2025 Romain Wallon - Université d'Artois.
 *
 * Licensed under the MIT License.
 */

package fr.univartois.butinfo.lensymphony.notes;

/**
 * The SilenceImpl class represents a musical rest (pause).
 * It has a duration but no pitch or frequency.
 *
 * @author Romain
 * @version 0.1.0
 */
public class SilenceImpl implements Note {

    /**
     * The rhythmic value of this silence.
     */
    private final NoteValue value;

    /**
     * Creates a new SilenceImpl.
     *
     * @param value The rhythmic value of the silence.
     */
    public SilenceImpl(NoteValue value) {
        if (value == null)
            throw new IllegalArgumentException("Value must not be null");
        this.value = value;
    }

    @Override
    public NotePitch getPitch() {
        return null;
    }

    @Override
    public NoteValue getValue() {
        return value;
    }

    @Override
    public double getFrequency() {
        return 0.0; // Silence has no frequency
    }

    @Override
    public int getDuration(int tempo) {
        return value.duration(tempo);
    }

    @Override
    public String toString() {
        return String.format("Silence (%s)", value.name());
    }
}

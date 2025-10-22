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

    private double startTime = 0.0;

    @Override
    public void setStartTime(double seconds) {
        this.startTime = seconds;
    }

    @Override
    public double getStartTime(int tempo) {
        return startTime;
    }

    /**
     * Whether this note has a fermata (extended duration).
     */
    private boolean fermata = false;

    /**
     * The number of harmonics to apply (0 = none).
     */
    private int numHarmonics = 0;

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

    /**
     * Returns the rhythmic value of this rest.
     *
     * @return the NoteValue of the rest
     */

    @Override
    public NoteValue getValue() {
        return value;
    }


    /**
     * Returns the frequency of this rest.
     *
     * @return 0.0 because a rest has no frequency
     */

    @Override
    public double getFrequency() {
        return 0.0; // Silence has no frequency
    }

    /**
     * Returns the duration of this rest in milliseconds, based on the given tempo.
     *
     * @param tempo the tempo in beats per minute (BPM)
     * @return the duration of the rest in milliseconds
     */

    @Override
    public int getDuration(int tempo) {
        return value.duration(tempo);
    }


    /**
     * Sets whether this rest has a fermata.
     *
     * @param fermata true to apply a fermata, false otherwise
     */

    @Override
    public void setFermata(boolean fermata) {
        this.fermata = fermata;
    }

    /**
     * Returns whether this rest has a fermata.
     *
     * @return true if the rest has a fermata, false otherwise
     */

    @Override
    public boolean hasFermata() {
        return fermata;
    }

    /**
     * Sets the number of harmonics to apply to this rest.
     * <p>
     * Harmonicas have no audible effect on a rest.
     * </p>
     *
     * @param n the number of harmonics (0 = none)
     */

    @Override
    public void setNumHarmonics(int n) {
        this.numHarmonics = Math.max(0, n);
    }

    /**
     * Returns the number of harmonics applied to this rest.
     *
     * @return the number of harmonics
     */

    @Override
    public int getNumHarmonics() {
        return numHarmonics;
    }

    /**
     * Returns a string representation of this rest.
     *
     * @return a string describing the rest and its rhythmic value
     */

    @Override
    public String toString() {
        return String.format("Silence (%s)", value.name());
    }
}

/**
 * LenSymphony - A simple music synthesizer library developed in Lens, France.
 * Copyright (c) 2025 Romain Wallon - Université d'Artois.
 *
 * Licensed under the MIT License.
 */

package fr.univartois.butinfo.lensymphony.notes;

/**
 * The NoteImpl class represents a real musical note (not a silence).
 * It combines a pitch (NotePitch), a value (NoteValue) and a volume.
 *
 * @author Romain
 * @version 0.1.0
 */
public class NoteImpl implements Note {

    /**
     * The start time of this note in seconds.
     */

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
     * The pitch of this note.
     */
    private final NotePitch pitch;

    /**
     * The rhythmic value of this note.
     */
    private final NoteValue value;

    /**
     * The playback volume of this note (0.0 to 1.0).
     */
    private final double volume;

    /**
     * Whether this note has a fermata (extended duration).
     */
    private boolean fermata = false;

    /**
     * The number of harmonics to apply (0 = none).
     */
    private int numHarmonics = 0;

    /**
     * Creates a new musical note.
     *
     * @param pitch  The pitch of the note.
     * @param value  The rhythmic value of the note.
     * @param volume The playback volume (0.0 to 1.0).
     */
    public NoteImpl(NotePitch pitch, NoteValue value, double volume) {
        if (pitch == null || value == null)
            throw new IllegalArgumentException("Pitch and value must not be null");
        if (volume < 0.0 || volume > 1.0)
            throw new IllegalArgumentException("Volume must be between 0.0 and 1.0");

        this.pitch = pitch;
        this.value = value;
        this.volume = volume;
    }
    /**
     * Returns the pitch of this note.
     *
     * @return The pitch of the note
     */

    @Override
    public NotePitch getPitch() {
        return pitch;
    }


    /**
     * Returns the rhythmic value of this note.
     *
     * @return The value of the note
     */

    @Override
    public NoteValue getValue() {
        return value;
    }

    /**
     * Returns the frequency of this note in Hertz (Hz).
     *
     * @return The frequency of the note
     */

    @Override
    public double getFrequency() {
        return pitch.frequency();
    }

    /**
     * Returns the duration of this note in milliseconds, based on the given tempo.
     *
     * @param tempo the tempo in beats per minute (BPM)
     * @return the duration of the note in milliseconds
     */

    @Override
    public int getDuration(int tempo) {
        return value.duration(tempo);
    }

    /**
     * Sets whether this note has a fermata (extended duration).
     *
     * @param fermata true to apply a fermata, false otherwise
     */

    @Override
    public void setFermata(boolean fermata) {
        this.fermata = fermata;
    }

    /**
     * Returns whether this note has a fermata.
     *
     * @return true if the note has a fermata, false otherwise
     */

    @Override
    public boolean hasFermata() {
        return fermata;
    }


    /**
     * Sets the number of harmonics to apply to this note.
     *
     * @param n the number of harmonics (0 = none)
     */

    @Override
    public void setNumHarmonics(int n) {
        this.numHarmonics = Math.max(0, n);
    }

    /**
     * Returns the number of harmonics applied to this note.
     *
     * @return the number of harmonics
     */

    @Override
    public int getNumHarmonics() {
        return numHarmonics;
    }

    /**
     * Returns the playback volume for this note.
     *
     * @return The volume (0.0–1.0).
     */
    public double getVolume() {
        return volume;
    }

    @Override
    public String toString() {
        return String.format("%s (octave %d, %s, vol=%.2f)",
                pitch.toString(),
                pitch.getOctave(),
                value.name(),
                volume);
    }
}

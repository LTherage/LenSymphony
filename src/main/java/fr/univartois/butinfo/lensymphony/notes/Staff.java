package fr.univartois.butinfo.lensymphony.notes;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

/**
 * Represents a musical staff containing a sequence of {@link Note} objects
 * played by a given {@link Instrument}.
 * <p>
 * Implements {@link Iterable} to allow iteration over the notes in the staff.
 */
public class Staff implements Iterable<Note> {

    /**
     * The current playback time in seconds.
     */

    private double currentTime = 0.0; // en secondes

    /**
     * The instrument associated with this staff.
     */
    private final Instrument instrument;

    /**
     * The list of notes contained in this staff.
     */
    private final List<Note> notes = new ArrayList<>();

    /**
     * Creates a new staff for the specified instrument.
     *
     * @param instrument The instrument associated with this staff (must not be null).
     * @throws IllegalArgumentException if the instrument is null.
     */
    public Staff(Instrument instrument) {
        if (instrument == null)
            throw new IllegalArgumentException("Instrument must not be null");
        this.instrument = instrument;
    }

    /**
     * Adds a note to the staff.
     *
     * @param note The {@link Note} to add (must not be null).
     * @throws IllegalArgumentException if the note is null.
     */
    public void addNote(Note note) {
        if (note == null)
            throw new IllegalArgumentException("Note must not be null");
        notes.add(note);
    }

    /**
     * Returns the instrument associated with this staff.
     *
     * @return The {@link Instrument} of this staff.
     */
    public Instrument getInstrument() {
        return instrument;
    }

    /**
     * Returns an unmodifiable copy of the list of notes in the staff.
     *
     * @return A list of {@link Note} objects.
     */
    public List<Note> getNotes() {
        return List.copyOf(notes);
    }

    /**
     * Returns the number of notes contained in the staff.
     *
     * @return The number of notes.
     */
    public int size() {
        return notes.size();
    }

    /**
     * Returns an iterator over the notes in the staff.
     *
     * @return An {@link Iterator} of {@link Note} objects.
     */
    @Override
    public Iterator<Note> iterator() {
        return notes.iterator();
    }

    /**
     * Returns a string representation of the staff, including the instrument
     * and the number of notes.
     *
     * @return A string representation of the staff.
     */
    @Override
    public String toString() {
        return "Staff[" + instrument + ", " + notes.size() + " notes]";
    }

    /**
     * Compares this staff to another object for equality.
     *
     * @param o The object to compare with.
     * @return true if the other object is a Staff with the same instrument and notes.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Staff)) return false;
        Staff staff = (Staff) o;
        return instrument == staff.instrument && Objects.equals(notes, staff.notes);
    }


    /**
     * Returns a hash code value for the staff.
     *
     * @return The hash code based on the instrument and notes.
     */
    @Override
    public int hashCode() {
        return Objects.hash(instrument, notes);
    }
}

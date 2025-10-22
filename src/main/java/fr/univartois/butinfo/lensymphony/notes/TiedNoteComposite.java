package fr.univartois.butinfo.lensymphony.notes;

import java.util.ArrayList;
import java.util.List;

public class TiedNoteComposite implements Note {

    /**
     * The start time of this composite in seconds.
     */
    private double startTime = 0.0;

    /**
     * Sets the start time of this composite in seconds.
     * @param seconds the start time in seconds
     */
    @Override
    public void setStartTime(double seconds) {
        this.startTime = seconds;
    }

    /**
     * Returns the start time of this composite in seconds.
     * @param tempo the tempo in beats per minute (BPM)
     * @return
     */
    @Override
    public double getStartTime(int tempo) {
        return startTime;
    }


    /**
     * The list of tied notes composing this composite.
     */

    private List<Note> tiedNotes = new ArrayList<>();

    /**
     * Adds a note to the tie group.
     *
     * @param note The note to add (cannot be null).
     */

    public void add(Note note) {
        tiedNotes.add(note);
    }

    /**
     * Returns the pitch of the tied notes.
     * All tied notes should have the same pitch.
     *
     * @return The pitch of the first note, or null if the list is empty.
     */

    public void setFermata(boolean fermata){

    };

    public boolean hasFermata(){
        return false;
    };

    public void setNumHarmonics(int n){

    };

    public int getNumHarmonics(){
        return 0;
    };

    @Override
    public NotePitch getPitch() {
        if (tiedNotes.isEmpty()) {
            return null;
        }
        return tiedNotes.getFirst().getPitch();
    }

    /**
     * Returns the value (type de durée) of the tied notes.
     * Typically, we return the value of the first one.
     *
     * @return The value of the first note, or null if empty.
     */

    @Override
    public NoteValue getValue() {
        if (tiedNotes.isEmpty()) {
            return null;
        }
        return tiedNotes.getFirst().getValue();
    }
    /**
     * Returns the frequency of the tied notes.
     * All tied notes have the same pitch and frequency.
     *
     * @return The frequency of the first note, or 0 if empty.
     */

    @Override
    public double getFrequency() {
        if (tiedNotes.isEmpty()) {
            return 0;
        }
        return tiedNotes.getFirst().getFrequency();
    }

    /**
     * Returns the total duration of the tied notes.
     * This is the sum of all the individual durations.
     *
     * @param tempo The tempo in BPM.
     * @return The total duration in milliseconds.
     */

    @Override
    public int getDuration(int tempo) {
        int total = 0;
        for (Note note : tiedNotes) {
            total += note.getDuration(tempo);
        }
        return total;
    }

    /**
     * Returns the number of tied notes in this composite.
     * (Useful for testing or debugging.)
     */

    public int size() {
        return tiedNotes.size();
    }
}

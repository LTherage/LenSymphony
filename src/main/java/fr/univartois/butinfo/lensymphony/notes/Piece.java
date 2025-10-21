package fr.univartois.butinfo.lensymphony.notes;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Piece implements Iterable<Staff> {
    /**
     * Represents a musical piece composed of multiple {@link Staff} objects.
     * <p>
     * A piece has a tempo (in BPM) and a collection of staves. It implements
     * {@link Iterable} to allow iteration over its staves.
     */
    private List<Staff> staves;
    /**
     * Creates a new Piece with the specified tempo.
     *
     * @param tempo The tempo of the piece in beats per minute (BPM).
     */
    private int tempo; // BPM
    /**
     * Returns the tempo of the piece in beats per minute.
     *
     * @return The tempo of the piece.
     */
    public Piece(int tempo) {
        this.tempo = tempo;
        this.staves = new ArrayList<>();
    }

    /**
     * Adds a staff to the piece.
     *
     * @param staff The {@link Staff} to add.
     */

    public void addStaff(Staff staff) {
        staves.add(staff);
    }

    /**
     * Returns the tempo of the piece in beats per minute.
     *
     * @return The tempo of the piece.
     */

    public int getTempo() {
        return tempo;
    }
    /**
     * Sets the tempo of the piece in beats per minute.
     *
     * @param tempo The new tempo to set.
     */

    public void setTempo(int tempo) {
        this.tempo = tempo;
    }

    /**
     * Returns an iterator over the staves of the piece.
     *
     * @return An {@link Iterator} over {@link Staff} objects.
     */
    @Override
    public Iterator<Staff> iterator() {
        return staves.iterator();
    }

    /**
     * Returns the number of staves in the piece.
     *
     * @return The number of staves.
     */
    public int numberOfStaves() {
        return staves.size();
    }
}

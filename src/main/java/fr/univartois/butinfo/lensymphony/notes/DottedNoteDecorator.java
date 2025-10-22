package fr.univartois.butinfo.lensymphony.notes;

/**
 * A DottedNoteDecorator is a decorator that adds half the duration of the original note
 * to its total duration.
 *
 * Example: a dotted quarter note = quarter + eighth = 1.5 × base duration.
 */
public class DottedNoteDecorator extends NoteDecorator {


    /**
     * The start time of the note in seconds.
     */

    private double startTime = 0.0;


    /**
     * Sets the start time of the note in seconds.
     *
     * @param seconds the start time in seconds
     */

    @Override
    public void setStartTime(double seconds) {
        this.startTime = seconds;
    }

    /**
     * Returns the start time of the note in seconds.
     *
     * @param tempo the tempo in beats per minute (unused in this method)
     * @return the start time in seconds
     */

    @Override
    public double getStartTime(int tempo) {
        return startTime;
    }

    /**
     * Sets whether the note has a fermata.
     * <p>
     * This method is currently a placeholder and does not modify the note.
     * </p>
     *
     * @param fermata true if the note should have a fermata, false otherwise
     */

    public void setFermata(boolean fermata){
    }

    /**
     * Checks whether the note has a fermata.
     * <p>
     * Currently always returns false.
     * </p>
     *
     * @return true if the note has a fermata, false otherwise
     */

    public boolean hasFermata(){
        return false;
    }
    /**
     * Sets the number of harmonics to apply to this note.
     * <p>
     * Currently a placeholder with no effect.
     * </p>
     *
     * @param n the number of harmonics
     */

    public void setNumHarmonics(int n){

    }

    /**
     * Returns the number of harmonics applied to this note.
     * <p>
     * Currently always returns 0.
     * </p>
     *
     * @return the number of harmonics
     */

    public int getNumHarmonics(){
        return 0;
    }

    /**
     * Creates a new dotted note that decorates an existing note.
     *
     * @param decoratedNote The note to decorate (cannot be null).
     */

    /**
     * Creates a new dotted note that decorates an existing note.
     * @param decoratedNote
     */
    public DottedNoteDecorator(Note decoratedNote) {
        super(decoratedNote);
    }

    /**
     * Returns the pitch of the decorated note.
     * @return The pitch of the decorated note.
     */
    @Override
    public NotePitch getPitch() {
        return decoratedNote.getPitch();
    }

    /**
     * Returns the value of the decorated note.
     * @return The value of the decorated note.
     */
    @Override
    public NoteValue getValue() {
        return decoratedNote.getValue();
    }

    /**
     * Returns the frequency of the decorated note.
     * @return The frequency of the decorated note.
     */
    @Override
    public double getFrequency() {
        return decoratedNote.getFrequency();
    }

    /**
     * Returns the duration of the decorated note in beats.
     * @param tempo The tempo in beats per minute (BPM).
     *
     * @return The duration of the decorated note in milliseconds.
     */
    @Override
    public int getDuration(int tempo) {
        int baseDuration = decoratedNote.getDuration(tempo);
        return (int) Math.round(baseDuration * 1.5);
    }
}

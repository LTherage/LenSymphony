package fr.univartois.butinfo.lensymphony.notes;

/**
 * A DottedNoteDecorator is a decorator that adds half the duration of the original note
 * to its total duration.
 *
 * Example: a dotted quarter note = quarter + eighth = 1.5 × base duration.
 */
public class DottedNoteDecorator extends NoteDecorator {

    private double startTime = 0.0;

    @Override
    public void setStartTime(double seconds) {
        this.startTime = seconds;
    }

    @Override
    public double getStartTime(int tempo) {
        return startTime;
    }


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

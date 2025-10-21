package fr.univartois.butinfo.lensymphony.notes;

/**
 * A DottedNoteDecorator is a decorator that adds half the duration of the original note
 * to its total duration.
 *
 * Example: a dotted quarter note = quarter + eighth = 1.5 × base duration.
 */
public class DottedNoteDecorator extends NoteDecorator {
    /**
     * Creates a new dotted note that decorates an existing note.
     *
     * @param decoratedNote The note to decorate (cannot be null).
     */

    public DottedNoteDecorator(Note decoratedNote) {
        super(decoratedNote);
    }

    @Override
    public NotePitch getPitch() {
        return decoratedNote.getPitch();
    }

    @Override
    public NoteValue getValue() {
        return decoratedNote.getValue();
    }

    @Override
    public double getFrequency() {
        return decoratedNote.getFrequency();
    }

    @Override
    public int getDuration(int tempo) {
        int baseDuration = decoratedNote.getDuration(tempo);
        return (int) Math.round(baseDuration * 1.5);
    }
}

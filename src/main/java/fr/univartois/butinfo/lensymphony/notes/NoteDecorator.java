package fr.univartois.butinfo.lensymphony.notes;

public abstract class NoteDecorator implements Note {
    /**
     * The decorated note.
     */
    protected Note decoratedNote;

    /**
     * Creates a new NoteDecorator.
     * @param decoratedNote The note to decorate (cannot be null).
     */
    public NoteDecorator(Note decoratedNote) {
        this.decoratedNote = decoratedNote;
    }
}


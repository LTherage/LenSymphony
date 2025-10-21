package fr.univartois.butinfo.lensymphony.notes;

public abstract class NoteDecorator implements Note {
    protected Note decoratedNote;

    public NoteDecorator(Note decoratedNote) {
        this.decoratedNote = decoratedNote;
    }
}


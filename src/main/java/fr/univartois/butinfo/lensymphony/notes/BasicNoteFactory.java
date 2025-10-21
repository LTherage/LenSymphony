package fr.univartois.butinfo.lensymphony.notes;

import fr.univartois.butinfo.lensymphony.synthesizer.FermataNoteSynthesizer;
import fr.univartois.butinfo.lensymphony.synthesizer.SimpleNoteSynthesizer;

import java.util.List;

/**
 * An improved implementation of AbstractNoteFactory that can build
 * all kinds of notes, including decorated ones.
 */
public final class BasicNoteFactory implements AbstractNoteFactory {

    private static BasicNoteFactory instance;

    private BasicNoteFactory() {
        // Nothing to initialize.
    }

    public static BasicNoteFactory getInstance() {
        if (instance == null) {
            instance = new BasicNoteFactory();
        }
        return instance;
    }

    @Override
    public Note createRest(NoteValue value) {
        return new SilenceImpl(value);
    }

    @Override
    public Note createNote(NotePitch pitch, NoteValue value) {
        if (pitch == null || value == null)
            throw new IllegalArgumentException("Pitch and value must not be null");
        return new NoteImpl(pitch, value, 0.8);
    }

    @Override
    public Note createDottedNote(Note note) {
        if (note == null)
            throw new IllegalArgumentException("Note must not be null");
        return new DottedNoteDecorator(note);
    }

    @Override
    public Note createFermataOn(Note note) {
        if (note == null)
            throw new IllegalArgumentException("Note must not be null");
        // On applique un décorateur de fermata (prolonge la durée)
        note.setFermata(true);
        return note;
    }

    @Override
    public Note createTiedNotes(List<Note> notes) {
        if (notes == null || notes.isEmpty())
            throw new IllegalArgumentException("List of notes must not be empty");

        TiedNoteComposite composite = new TiedNoteComposite();
        for (Note n : notes) {
            composite.add(n);
        }
        return composite;
    }

    /**
     * Helper to create a note with optional decorations.
     *
     * @param pitch The pitch.
     * @param value The rhythmic value.
     * @param withDot Whether the note should be dotted.
     * @param withFermata Whether the note should have a fermata.
     * @param numHarmonics Number of harmonics to apply (0 = none).
     * @return The decorated Note instance.
     */
    public Note createNote(NotePitch pitch, NoteValue value,
                           boolean withDot,
                           boolean withFermata,
                           int numHarmonics) {
        Note note = createNote(pitch, value);

        if (withDot) {
            note = new DottedNoteDecorator(note);
        }
        if (withFermata) {
            note.setFermata(true);
        }
        if (numHarmonics > 0) {
            note.setNumHarmonics(numHarmonics);
        }
        return note;
    }
}

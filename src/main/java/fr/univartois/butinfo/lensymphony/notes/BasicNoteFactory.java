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

    /**
     * Private constructor to enforce singleton pattern.
     */

    private BasicNoteFactory() {
        // Nothing to initialize.
    }

    /**
     * Returns the singleton instance of this factory.
     *
     * @return the unique instance of BasicNoteFactory
     */

    public static BasicNoteFactory getInstance() {
        if (instance == null) {
            instance = new BasicNoteFactory();
        }
        return instance;
    }

    /**
     * Creates a rest (silence) note of the specified rhythmic value.
     *
     * @param value the rhythmic value of the rest
     * @return a new SilenceImpl instance representing the rest
     */

    @Override
    public Note createRest(NoteValue value) {
        return new SilenceImpl(value);
    }

    /**
     * Creates a standard note with the specified pitch and rhythmic value.
     *
     * @param pitch the pitch of the note
     * @param value the rhythmic value of the note
     * @return a new NoteImpl instance with a default amplitude
     * @throws IllegalArgumentException if pitch or value is null
     */

    @Override
    public Note createNote(NotePitch pitch, NoteValue value) {
        if (pitch == null || value == null)
            throw new IllegalArgumentException("Pitch and value must not be null");
        return new NoteImpl(pitch, value, 0.8);
    }

    /**
     * Creates a dotted note from an existing note.
     * <p>
     * The duration of the note is increased by half of its original value.
     * </p>
     *
     * @param note the original note to dot
     * @return a new DottedNoteDecorator wrapping the original note
     * @throws IllegalArgumentException if the note is null
     */

    @Override
    public Note createDottedNote(Note note) {
        if (note == null)
            throw new IllegalArgumentException("Note must not be null");
        return new DottedNoteDecorator(note);
    }

    /**
     * Applies a fermata to the given note.
     * <p>
     * A fermata prolongs the duration of the note.
     * </p>
     *
     * @param note the note to decorate with a fermata
     * @return the same note with the fermata applied
     * @throws IllegalArgumentException if the note is null
     */

    @Override
    public Note createFermataOn(Note note) {
        if (note == null)
            throw new IllegalArgumentException("Note must not be null");
        // On applique un décorateur de fermata (prolonge la durée)
        note.setFermata(true);
        return note;
    }

    /**
     * Creates a composite note that ties multiple notes together.
     * <p>
     * The resulting composite note represents the sum of the durations
     * of all contained notes.
     * </p>
     *
     * @param notes the list of notes to tie
     * @return a TiedNoteComposite containing all given notes
     * @throws IllegalArgumentException if the list is null or empty
     */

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

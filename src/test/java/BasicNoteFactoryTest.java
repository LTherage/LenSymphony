import fr.univartois.butinfo.lensymphony.notes.*;


import static org.junit.jupiter.api.Assertions.*;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;


import java.util.List;
import java.util.stream.Stream;


/**
 * Unit tests for the {@link BasicNoteFactory} class.
 * <p>
 * These tests cover the singleton pattern, creation of rests, regular notes,
 * dotted notes, fermata notes, and tied notes. They also validate that
 * appropriate exceptions are thrown when invalid or null parameters are provided.
 */
class BasicNoteFactoryTest {


    private BasicNoteFactory factory;


    @BeforeEach
    void setUp() {
        factory = BasicNoteFactory.getInstance();
    }


    /**
     * Sets up a new BasicNoteFactory instance before each test.
     */
    @Test
    void testGetInstanceNotNull() {
        assertNotNull(factory);
    }


    /**
     * Tests that the singleton instance returned by getInstance() is not null.
     */
    @Test
    void testGetInstanceSameInstance() {
        BasicNoteFactory anotherInstance = BasicNoteFactory.getInstance();
        assertSame(factory, anotherInstance);
    }


    /**
     * Tests that getInstance() always returns the same singleton instance.
     */

    /**
     * Parameterized test that verifies creation of rests with different {@link NoteValue}s.
     *
     * @param value The note value for the rest.
     */
    @ParameterizedTest
    @EnumSource(NoteValue.class)
    void testCreateRest(NoteValue value) {
        Note rest = factory.createRest(value);


        assertNotNull(rest);
        assertTrue(rest instanceof SilenceImpl);
        assertEquals(value, rest.getValue());
    }


    /**
     * Parameterized test that verifies creation of regular notes with valid {@link NotePitch} values.
     *
     * @param pitch The pitch for the note.
     */
    @ParameterizedTest
    @MethodSource("provideNotePitches")
    void testCreateNoteValid(NotePitch pitch) {
        NoteValue value = NoteValue.QUARTER;
        Note note = factory.createNote(pitch, value);


        assertNotNull(note);
        assertTrue(note instanceof NoteImpl);
        assertEquals(pitch, note.getPitch());
        assertEquals(value, note.getValue());
    }


    /**
     * Provides a stream of valid note pitches for parameterized tests.
     *
     * @return A stream of {@link NotePitch} instances.
     */
    static Stream<NotePitch> provideNotePitches() {
        return Stream.of(
                NotePitch.of(PitchClass.C, 4),
                NotePitch.of(PitchClass.D, 4),
                NotePitch.of(PitchClass.E, 4),
                NotePitch.of(PitchClass.F, 5),
                NotePitch.of(PitchClass.A, 3)
        );
    }


    /**
     * Tests that createNote() throws an IllegalArgumentException when the pitch is null.
     */
    @Test
    void testCreateNoteNullPitch() {
        Exception exception = assertThrows(IllegalArgumentException.class,
                () -> factory.createNote(null, NoteValue.QUARTER));


        assertEquals("Pitch and value must not be null", exception.getMessage());
    }



    /**
     * Tests that createNote() throws an IllegalArgumentException when both pitch and value are null.
     */
    @Test
    void testCreateNoteNullValue() {
        Exception exception = assertThrows(IllegalArgumentException.class,
                () -> factory.createNote(NotePitch.of(PitchClass.C, 4), null));


        assertEquals("Pitch and value must not be null", exception.getMessage());
    }


    /**
     * Test que createNote lève une exception quand les deux paramètres sont null.
     */
    @Test
    void testCreateNoteBothNull() {
        Exception exception = assertThrows(IllegalArgumentException.class,
                () -> factory.createNote(null, null));


        assertEquals("Pitch and value must not be null", exception.getMessage());
    }


    /**
     * Tests that createDottedNote() correctly creates a dotted note with 1.5× the base duration.
     */
    @Test
    void testCreateDottedNote() {
        Note baseNote = factory.createNote(NotePitch.of(PitchClass.C, 4), NoteValue.QUARTER);

        Note dottedNote = factory.createDottedNote(baseNote);

        assertNotNull(dottedNote, "La note pointée ne doit pas être nulle.");
        assertTrue(dottedNote instanceof DottedNoteDecorator,
                "La note doit être une instance de DottedNoteDecorator.");

        int baseDuration = baseNote.getDuration(120);
        int dottedDuration = dottedNote.getDuration(120);

        assertEquals(baseDuration * 1.5, dottedDuration, 1.0,
                "La durée d'une note pointée doit être 1,5× la durée de base.");
    }

    /**
     * Tests that createFermataOn() correctly creates a composite containing the note with fermata.
     */
    @Test
    void testCreateFermataOn() {
        Note baseNote = factory.createNote(NotePitch.of(PitchClass.C, 4), NoteValue.HALF);

        Note fermataNote = factory.createFermataOn(baseNote);

        assertNotNull(fermataNote, "La note avec fermata ne doit pas être nulle.");
        assertTrue(fermataNote instanceof TiedNoteComposite,
                "La note doit être une instance de TiedNoteComposite.");

        TiedNoteComposite composite = (TiedNoteComposite) fermataNote;
        assertEquals(1, composite.size(),
                "Le composite doit contenir exactement une note.");

        assertEquals(baseNote.getDuration(100), fermataNote.getDuration(100),
                "La durée doit être identique à celle de la note de base.");
    }


    /**
     * Test que createTiedNotes retourne null (non implémenté dans ce sprint).
     */
    @Test
    void testCreateTiedNotes() {
        Note note1 = factory.createNote(NotePitch.of(PitchClass.C, 4), NoteValue.QUARTER);
        Note note2 = factory.createNote(NotePitch.of(PitchClass.D, 4), NoteValue.QUARTER);
        Note tiedNote = factory.createTiedNotes(List.of(note1, note2));
        assertNotNull(tiedNote);
    }


    /**
     * Tests that createTiedNotes() returns a non-null tied note (implementation placeholder).
     */

    @Test
    void testCreateTiedNotesWithNullList() {
        Note tiedNote = factory.createTiedNotes((List<Note>) null);
        assertNull(tiedNote);
    }

    /**
     * Tests that createTiedNotes() with a null list returns null without throwing an exception.
     */
    @Test
    void testCreateDottedNoteValid() {
        Note baseNote = factory.createNote(NotePitch.of(PitchClass.C, 4), NoteValue.QUARTER);
        Note dottedNote = factory.createDottedNote(baseNote);


        assertNotNull(dottedNote, "La note pointée ne doit pas être nulle.");
        assertTrue(dottedNote instanceof DottedNoteDecorator, "La note doit être une instance du décorateur DottedNoteDecorator.");


        int baseDuration = baseNote.getDuration(120);
        int dottedDuration = dottedNote.getDuration(120);


        assertEquals(baseDuration * 1.5, dottedDuration, 1.0, "La durée d'une note pointée doit être 1,5x la durée de base.");
    }

    /**
     * Tests createDottedNote() with a valid base note.
     */

    @Test
    void testCreateDottedNoteWithNullNoteThrowsException() {
        Exception exception = assertThrows(IllegalArgumentException.class,
                () -> factory.createDottedNote(null));
        assertEquals("Note must not be null", exception.getMessage());
    }

    /**
     * Tests that createDottedNote() throws an exception when given a null note.
     */
    @Test
    void testCreateFermataOnValid() {
        Note baseNote = factory.createNote(NotePitch.of(PitchClass.C, 4), NoteValue.HALF);
        Note fermataNote = factory.createFermataOn(baseNote);


        assertNotNull(fermataNote, "La note avec fermata ne doit pas être nulle.");
        assertTrue(fermataNote instanceof TiedNoteComposite, "La note doit être une instance de TiedNoteComposite.");


        TiedNoteComposite composite = (TiedNoteComposite) fermataNote;
        assertEquals(1, composite.size(), "Le composite doit contenir une seule note.");


        assertEquals(baseNote.getDuration(100), fermataNote.getDuration(100),
                "La durée doit être identique à celle de la note de base (pour l'instant).");
    }

    /**
     * Tests createFermataOn() with a valid base note.
     */
    @Test
    void testCreateFermataOnWithNullNoteThrowsException() {
        Exception exception = assertThrows(IllegalArgumentException.class,
                () -> factory.createFermataOn(null));
        assertEquals("Note must not be null", exception.getMessage());
    }

    /**
     * Tests that createFermataOn() throws an exception when given a null note.
     */
    @Test
    void testCreateTiedNotesValid() {
        Note note1 = factory.createNote(NotePitch.of(PitchClass.C, 4), NoteValue.EIGHTH);
        Note note2 = factory.createNote(NotePitch.of(PitchClass.C, 4), NoteValue.QUARTER);
        Note tied = factory.createTiedNotes(List.of(note1, note2));
        assertNotNull(tied);
        assertTrue(tied instanceof TiedNoteComposite);


        int expectedDuration = note1.getDuration(120) + note2.getDuration(120);
        assertEquals(expectedDuration, tied.getDuration(120));
    }

    /**
     * Tests createTiedNotes() with a valid list of notes, ensuring proper composite duration.
     */
    @Test
    void testCreateTiedNotesWithEmptyListThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> factory.createTiedNotes(List.of()));
    }
}

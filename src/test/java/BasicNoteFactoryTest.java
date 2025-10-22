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
 * These tests validate the behavior of the BasicNoteFactory singleton, including:
 * <ul>
 *     <li>Singleton instance retrieval</li>
 *     <li>Creation of rests with different note values</li>
 *     <li>Creation of regular notes with valid and invalid parameters</li>
 *     <li>Creation of dotted notes</li>
 *     <li>Creation of fermata notes</li>
 *     <li>Creation of tied notes</li>
 *     <li>Exception handling for invalid or null inputs</li>
 * </ul>
 */
class BasicNoteFactoryTest {
    /**
     * The BasicNoteFactory singleton instance.
     */
    private BasicNoteFactory factory;

    /**
     * Initializes the BasicNoteFactory singleton before each test.
     */
    @BeforeEach
    void setUp() {
        factory = BasicNoteFactory.getInstance();
    }

    /**
     * Tests that the singleton instance is not null.
     */
    @Test
    void testGetInstanceNotNull() {
        assertNotNull(factory);
    }

    /**
     * Tests that multiple calls to getInstance() return the same object.
     */
    @Test
    void testGetInstanceSameInstance() {
        BasicNoteFactory anotherInstance = BasicNoteFactory.getInstance();
        assertSame(factory, anotherInstance);
    }

    /**
     * Parameterized test for creating rests with all possible {@link NoteValue} values.
     *
     * @param value the note value for the rest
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
     * Parameterized test for creating regular notes with valid {@link NotePitch} values.
     *
     * @param pitch the pitch for the note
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
     * @return a stream of {@link NotePitch} objects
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
     * Tests that creating a note with a null pitch throws an exception.
     */
    @Test
    void testCreateNoteNullPitch() {
        Exception exception = assertThrows(IllegalArgumentException.class,
                () -> factory.createNote(null, NoteValue.QUARTER));
        assertEquals("Pitch and value must not be null", exception.getMessage());
    }

    /**
     * Tests that creating a note with a null value throws an exception.
     */
    @Test
    void testCreateNoteNullValue() {
        Exception exception = assertThrows(IllegalArgumentException.class,
                () -> factory.createNote(NotePitch.of(PitchClass.C, 4), null));
        assertEquals("Pitch and value must not be null", exception.getMessage());
    }

    /**
     * Tests that creating a note with both parameters null throws an exception.
     */
    @Test
    void testCreateNoteBothNull() {
        Exception exception = assertThrows(IllegalArgumentException.class,
                () -> factory.createNote(null, null));
        assertEquals("Pitch and value must not be null", exception.getMessage());
    }

    /**
     * Tests that creating a dotted note increases the duration by 50%.
     */
    @Test
    void testCreateDottedNote() {
        Note baseNote = factory.createNote(NotePitch.of(PitchClass.C, 4), NoteValue.QUARTER);
        Note dottedNote = factory.createDottedNote(baseNote);
        assertNotNull(dottedNote);
        assertTrue(dottedNote instanceof DottedNoteDecorator);
        int baseDuration = baseNote.getDuration(120);
        int dottedDuration = dottedNote.getDuration(120);
        assertEquals(baseDuration * 1.5, dottedDuration, 1.0);
    }

    /**
     * Tests that creating a dotted note with null throws an exception.
     */
    @Test
    void testCreateDottedNoteWithNullNoteThrowsException() {
        Exception exception = assertThrows(IllegalArgumentException.class,
                () -> factory.createDottedNote(null));
        assertEquals("Note must not be null", exception.getMessage());
    }

    /**
     * Tests that creating a fermata note returns a note with the same duration.
     */
    @Test
    void testCreateFermataOn() {
        Note baseNote = factory.createNote(NotePitch.of(PitchClass.C, 4), NoteValue.HALF);
        Note fermataNote = factory.createFermataOn(baseNote);
        assertNotNull(fermataNote);
        assertEquals(baseNote.getDuration(100), fermataNote.getDuration(100));
    }

    /**
     * Tests that creating a fermata note with null throws an exception.
     */
    @Test
    void testCreateFermataOnWithNullNoteThrowsException() {
        Exception exception = assertThrows(IllegalArgumentException.class,
                () -> factory.createFermataOn(null));
        assertEquals("Note must not be null", exception.getMessage());
    }

    /**
     * Tests that creating tied notes with an empty list throws an exception.
     */
    @Test
    void testCreateTiedNotesWithEmptyListThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> factory.createTiedNotes(List.of()));
    }

    /**
     * Tests that creating tied notes with valid notes returns a composite note.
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
     * Tests that creating tied notes with a null list throws an exception.
     */
    @Test
    void testCreateTiedNotesWithNullListThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> factory.createTiedNotes((List<Note>) null));
    }
}

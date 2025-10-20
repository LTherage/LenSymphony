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
 * Tests unitaires pour la classe BasicNoteFactory.
 *
 * @author ...
 * @version 0.1.0
 */
class BasicNoteFactoryTest {

    private BasicNoteFactory factory;

    @BeforeEach
    void setUp() {
        factory = BasicNoteFactory.getInstance();
    }

    /**
     * Test du pattern Singleton - l'instance ne doit pas être nulle.
     */
    @Test
    void testGetInstanceNotNull() {
        assertNotNull(factory);
    }

    /**
     * Test du pattern Singleton - la même instance doit être retournée à chaque appel.
     */
    @Test
    void testGetInstanceSameInstance() {
        BasicNoteFactory anotherInstance = BasicNoteFactory.getInstance();
        assertSame(factory, anotherInstance);
    }

    /**
     * Test de création d'un silence avec différentes valeurs de note.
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
     * Test de création d'une note avec différents paramètres valides.
     */
    @ParameterizedTest
    @MethodSource("provideNotePitches")
    void testCreateNoteValid(NotePitch pitch) {
        NoteValue value = NoteValue.QUARTER; // Valeur arbitraire pour le test
        Note note = factory.createNote(pitch, value);

        assertNotNull(note);
        assertTrue(note instanceof NoteImpl);
        assertEquals(pitch, note.getPitch());
        assertEquals(value, note.getValue());
    }

    /**
     * Fournit quelques notes valides pour le test paramétré.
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
     * Test que createNote lève une exception quand le pitch est null.
     */
    @Test
    void testCreateNoteNullPitch() {
        Exception exception = assertThrows(IllegalArgumentException.class,
                () -> factory.createNote(null, NoteValue.QUARTER));

        assertEquals("Pitch and value must not be null", exception.getMessage());
    }

    /**
     * Test que createNote lève une exception quand la valeur est null.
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
     * Test que createDottedNote retourne null (non implémenté dans ce sprint).
     */
    @Test
    void testCreateDottedNote() {
        Note baseNote = factory.createNote(NotePitch.of(PitchClass.C, 4), NoteValue.QUARTER);
        Note dottedNote = factory.createDottedNote(baseNote);

        assertNull(dottedNote);
    }

    /**
     * Test que createFermataOn retourne null (non implémenté dans ce sprint).
     */
    @Test
    void testCreateFermataOn() {
        Note baseNote = factory.createNote(NotePitch.of(PitchClass.C, 4), NoteValue.QUARTER);
        Note fermataNote = factory.createFermataOn(baseNote);

        assertNull(fermataNote);
    }

    /**
     * Test que createTiedNotes retourne null (non implémenté dans ce sprint).
     */
    @Test
    void testCreateTiedNotes() {
        Note note1 = factory.createNote(NotePitch.of(PitchClass.C, 4), NoteValue.QUARTER);
        Note note2 = factory.createNote(NotePitch.of(PitchClass.D, 4), NoteValue.QUARTER);

        Note tiedNote = factory.createTiedNotes(List.of(note1, note2));

        assertNull(tiedNote);
    }

    /**
     * Test que createTiedNotes avec une liste nulle ne provoque pas d'erreur.
     */
    @Test
    void testCreateTiedNotesWithNullList() {
        Note tiedNote = factory.createTiedNotes((List<Note>) null);
        assertNull(tiedNote);
    }
}
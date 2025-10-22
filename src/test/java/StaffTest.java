import fr.univartois.butinfo.lensymphony.notes.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Iterator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires simples pour la classe {@link Staff}.
 * Ces tests se concentrent uniquement sur le comportement de Staff.
 */
class StaffTest {
    /**
     * staff
     */
    private Staff staff;
    /**
     * instrument
     */
    private Instrument instrument;
    /**
     * note1
     */
    private NoteImpl note1;
    /**
     * note2
     */
    private Note note2;

    /**
     * Sets up the test environment.
     */
    @BeforeEach
    void setUp() {
        instrument = Instrument.FLUTE;

        // On crée deux notes simples avec des valeurs par défaut
        note1 = new NoteImpl(NotePitch.of(PitchClass.C, 4), NoteValue.QUARTER, 0.8);
        note2 = new NoteImpl(NotePitch.of(PitchClass.E, 4), NoteValue.HALF, 0.6);

        staff = new Staff(instrument);
    }

    /**
     * test exception if is null
     */
    @Test
    void testConstructor_ShouldThrowExceptionIfInstrumentIsNull() {
        assertThrows(IllegalArgumentException.class, () -> new Staff(null));
    }

    /**
     * test get instrument
     */
    @Test
    void testGetInstrument_ShouldReturnSameInstrument() {
        assertEquals(instrument, staff.getInstrument());
    }

    /**
     * test add note
     */
    @Test
    void testAddNote_ShouldAddNoteToList() {
        staff.addNote(note1);
        assertEquals(1, staff.size());
        assertTrue(staff.getNotes().contains(note1));
    }

    /**
     * test exception if is null
     */
    @Test
    void testAddNote_ShouldThrowExceptionIfNull() {
        assertThrows(IllegalArgumentException.class, () -> staff.addNote(null));
    }

    /**
     * test get notes
     */
    @Test
    void testGetNotes_ShouldReturnUnmodifiableList() {
        staff.addNote(note1);
        List<Note> notes = staff.getNotes();
        assertThrows(UnsupportedOperationException.class, () -> notes.add(note2));
    }

    /**
     * test iterator
     */
    @Test
    void testIterator_ShouldIterateOverAllNotes() {
        staff.addNote(note1);
        staff.addNote(note2);
        Iterator<Note> iterator = staff.iterator();

        assertTrue(iterator.hasNext());
        assertEquals(note1, iterator.next());
        assertTrue(iterator.hasNext());
        assertEquals(note2, iterator.next());
        assertFalse(iterator.hasNext());
    }

    /**
     * test size
     */
    @Test
    void testSize_ShouldReturnCorrectCount() {
        assertEquals(0, staff.size());
        staff.addNote(note1);
        assertEquals(1, staff.size());
    }

    /**
     * test to string
     */
    @Test
    void testToString_ShouldContainInstrumentAndNoteCount() {
        staff.addNote(note1);
        String result = staff.toString();
        assertTrue(result.contains("Staff"));
        assertTrue(result.contains("1 notes"));
    }

    /**
     * test equals
     */
    @Test
    void testEquals_ShouldBeTrueForSameObject() {
        assertEquals(staff, staff);
    }

    /**
     * test equals
     */
    @Test
    void testEquals_ShouldBeFalseForDifferentClass() {
        assertNotEquals(staff, "string");
    }

    /**
     * test equals
     */
    @Test
    void testEquals_ShouldBeTrueForTwoEmptyStaffsWithSameInstrument() {
        Staff other = new Staff(instrument);
        assertEquals(staff, other);
        assertEquals(staff.hashCode(), other.hashCode());
    }

    /**
     * test equals
     */
    @Test
    void testEquals_ShouldBeFalseIfNotesDiffer() {
        Staff other = new Staff(instrument);
        staff.addNote(note1);
        assertNotEquals(staff, other);
    }

    /**
     * test equals
     */
    @Test
    void testEquals_ShouldBeFalseIfInstrumentsDiffer() {
        Staff other = new Staff(Instrument.PIANO);
        assertNotEquals(staff, other);
    }
}

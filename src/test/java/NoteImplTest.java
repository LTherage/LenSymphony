import fr.univartois.butinfo.lensymphony.notes.*;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
/**
 * Unit tests for the {@link NoteImpl} class.
 * <p>
 * These tests verify correct frequency calculation for standard pitches,
 * correct duration calculation based on tempo and note value,
 * enforcement of valid volume ranges, and proper string representation.
 */
class NoteImplTest {

    /**
     * Tests that the frequency of a standard pitch is correctly calculated.
     */
    @Test
    void testFrequencyA4() {
        NotePitch pitch = NotePitch.of(PitchClass.A, 4);
        NoteImpl note = new NoteImpl(pitch, NoteValue.QUARTER, 0.8);
        assertEquals(440.0, note.getFrequency(), 0.1, "La fréquence de A4 doit être 440 Hz");
    }

    /**
     * tests that the frequency of a standard pitch is correctly calculated.
     */
    @Test
    void testFrequencyC5() {
        NotePitch pitch = NotePitch.of(PitchClass.C, 5);
        NoteImpl note = new NoteImpl(pitch, NoteValue.QUARTER, 0.8);
        assertEquals(523.25, note.getFrequency(), 0.5, "La fréquence de C5 doit être environ 523.25 Hz");
    }

    /**
     * test that the duration of a note is calculated correctly based on tempo and note value.
     */
    @Test
    void testDurationQuarterAt120BPM() {
        NoteImpl note = new NoteImpl(NotePitch.of(PitchClass.C, 4), NoteValue.QUARTER, 1.0);
        assertEquals(500, note.getDuration(120), 10, "À 120 BPM, une noire dure environ 500 ms");
    }

    /**
     * test that the duration of a note is calculated correctly based on tempo and note value.
     */
    @Test
    void testDurationWholeAt60BPM() {
        NoteImpl note = new NoteImpl(NotePitch.of(PitchClass.D, 4), NoteValue.WHOLE, 1.0);
        assertEquals(4000, note.getDuration(60), 20, "À 60 BPM, une ronde dure environ 4000 ms");
    }

    /**
     * test that the duration of a note is calculated correctly based on tempo and note value.
     */
    @Test
    void testVolumeRange() {
        assertThrows(IllegalArgumentException.class,
                () -> new NoteImpl(NotePitch.of(PitchClass.E, 4), NoteValue.HALF, -0.2));
        assertThrows(IllegalArgumentException.class,
                () -> new NoteImpl(NotePitch.of(PitchClass.E, 4), NoteValue.HALF, 2.0));
    }

    /**
     * test that the string representation of a note is not null.
     */
    @Test
    void testToStringNotNull() {
        NoteImpl note = new NoteImpl(NotePitch.of(PitchClass.F, 3), NoteValue.EIGHTH, 0.5);
        assertNotNull(note.toString());
    }
}

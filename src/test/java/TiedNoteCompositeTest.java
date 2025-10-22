import fr.univartois.butinfo.lensymphony.notes.*;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the TiedNoteComposite class.
 */
class TiedNoteCompositeTest {

    /**
     * test that the composite duration is the sum of its tied notes' durations.
     */
    @Test
    void testGetDurationShouldSumDurations() {
        Note n1 = new NoteImpl(NotePitch.of(PitchClass.A, 4), NoteValue.QUARTER, 0.7);
        Note n2 = new NoteImpl(NotePitch.of(PitchClass.A, 4), NoteValue.EIGHTH, 0.6);
        Note n3 = new NoteImpl(NotePitch.of(PitchClass.A, 4), NoteValue.SIXTEENTH, 0.5);

        TiedNoteComposite composite = new TiedNoteComposite();
        composite.add(n1);
        composite.add(n2);
        composite.add(n3);

        int total = n1.getDuration(120) + n2.getDuration(120) + n3.getDuration(120);
        assertEquals(total, composite.getDuration(120),
                "The composite duration should equal the sum of its tied notes.");
    }

    /**
     * test that the composite pitch and frequency are the same as the first note.
     */
    @Test
    void testGetPitchAndFrequencyFromFirstNote() {
        Note n1 = new NoteImpl(NotePitch.of(PitchClass.C, 4), NoteValue.QUARTER, 0.9);
        Note n2 = new NoteImpl(NotePitch.of(PitchClass.C, 4), NoteValue.HALF, 1.0);

        TiedNoteComposite composite = new TiedNoteComposite();
        composite.add(n1);
        composite.add(n2);

        assertEquals(n1.getPitch(), composite.getPitch(),
                "The composite should use the pitch of the first note.");
        assertEquals(n1.getFrequency(), composite.getFrequency(), 0.0001,
                "The composite should use the frequency of the first note.");
    }

    /**
     * test that the composite returns default values when empty.
     */
    @Test
    void testEmptyCompositeReturnsDefaults() {
        TiedNoteComposite composite = new TiedNoteComposite();
        assertNull(composite.getPitch(), "Empty composite should return null pitch.");
        assertNull(composite.getValue(), "Empty composite should return null value.");
        assertEquals(0, composite.getFrequency(), "Empty composite should return frequency 0.");
        assertEquals(0, composite.getDuration(120), "Empty composite should return duration 0.");
        assertEquals(0, composite.size(), "Empty composite should have size 0.");
    }
}

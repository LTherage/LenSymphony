import fr.univartois.butinfo.lensymphony.notes.*;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the DottedNoteDecorator class.
 */
class DottedNoteDecoratorTest {

    /**
     * test Duration
     */
    @Test
    void testGetDurationAddsHalf() {
        Note baseNote = new NoteImpl(NotePitch.of(PitchClass.A, 4), NoteValue.QUARTER, 0.8);
        Note dotted = new DottedNoteDecorator(baseNote);

        int expected = (int) Math.round(baseNote.getDuration(120) * 1.5);
        assertEquals(expected, dotted.getDuration(120),
                "A dotted note should last 1.5× the base note's duration.");
    }

    /**
     * test Pitch and Frequency
     */
    @Test
    void testDelegatesPitchAndFrequency() {
        Note baseNote = new NoteImpl(NotePitch.of(PitchClass.C, 5), NoteValue.HALF, 0.6);
        Note dotted = new DottedNoteDecorator(baseNote);

        assertEquals(baseNote.getPitch(), dotted.getPitch(),
                "Pitch should be delegated to the decorated note.");
        assertEquals(baseNote.getFrequency(), dotted.getFrequency(), 0.0001,
                "Frequency should be delegated to the decorated note.");
        assertEquals(baseNote.getValue(), dotted.getValue(),
                "Value should be delegated to the decorated note.");
    }

    /**
     * test Multiple decorations
     */
    @Test
    void testMultipleDottedDecorations() {
        Note baseNote = new NoteImpl(NotePitch.of(PitchClass.F, 4), NoteValue.EIGHTH, 0.9);
        Note dottedOnce = new DottedNoteDecorator(baseNote);
        Note dottedTwice = new DottedNoteDecorator(dottedOnce);

        int once = (int) Math.round(baseNote.getDuration(100) * 1.5);
        int twice = (int) Math.round(once * 1.5);

        assertEquals(once, dottedOnce.getDuration(100),
                "First dotted note should be 1.5× the base duration.");
        assertEquals(twice, dottedTwice.getDuration(100),
                "Double dotted note should be 1.5× the previous dotted duration.");
    }
}

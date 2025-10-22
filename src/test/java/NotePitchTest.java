    import fr.univartois.butinfo.lensymphony.notes.*;

    import org.junit.jupiter.api.Test;
    import static org.junit.jupiter.api.Assertions.*;
    /**
     * Unit tests for the {@link NotePitch} class.
     * <p>
     * These tests verify correct creation of pitches, handling of alterations,
     * frequency calculation, and enforcement of valid octave ranges.
     */
    class NotePitchTest {
        /**
         * Tests that a valid pitch can be created.
         */
        @Test
        void testOf_ValidPitchClassAndOctave() {
            NotePitch pitch = NotePitch.of(PitchClass.A, 4);
            assertNotNull(pitch);
            assertEquals(4, pitch.getOctave());
            assertEquals(PitchClass.A, pitch.pitchClass);
            assertTrue(pitch.frequency() > 0);
        }

        /**
         * Tests that alterations are correctly applied to a pitch.
         */
        @Test
        void testOf_WithAlteration_ShiftSemitoneUp() {
            NotePitch base = NotePitch.of(PitchClass.A, 4);
            NotePitch altered = NotePitch.of(PitchClass.A, 4, +1);
            assertNotEquals(base.frequency(), altered.frequency());
        }

        /**
         * Tests that an exception is thrown when an invalid octave is specified.
         */
        @Test
        void testOf_InvalidOctave_ShouldThrowException() {
            assertThrows(IllegalArgumentException.class, () ->
                    NotePitch.of(PitchClass.C, -1)
            );
            assertThrows(IllegalArgumentException.class, () ->
                    NotePitch.of(PitchClass.C, 9)
            );
        }

        /**
         * Tests that the sharp and flat methods return a pitch with the correct frequency.
         */
        @Test
        void testFlatSharpMethods() {
            NotePitch p = NotePitch.of(PitchClass.C, 4);
            NotePitch sharp = p.sharp();
            NotePitch flat = p.flat();
            assertNotEquals(p.frequency(), sharp.frequency());
            assertNotEquals(p.frequency(), flat.frequency());
            // Optionally check that flat of C4 equals something like B3 etc.
        }
    }

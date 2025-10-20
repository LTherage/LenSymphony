import fr.univartois.butinfo.lensymphony.notes.*;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the SilenceImpl class.
 *
 * These tests validate that silences behave correctly:
 * - They have no frequency (0 Hz)
 * - Their duration is computed properly according to tempo
 * - They handle invalid parameters
 * - Their string representation is informative
 */
class SilenceImplTest {

    @Test
    void testSilenceHasZeroFrequency() {
        SilenceImpl silence = new SilenceImpl(NoteValue.QUARTER);
        assertEquals(0.0, silence.getFrequency(), "Un silence doit avoir une fréquence nulle (0 Hz)");
    }

    @Test
    void testSilenceDurationAt100BPM() {
        SilenceImpl silence = new SilenceImpl(NoteValue.HALF);
        int duration = silence.getDuration(100);
        assertTrue(duration > 1000 && duration < 1500, "Une blanche à 100 BPM doit durer ~1200 ms");
    }

    @Test
    void testSilenceDurationAt60BPM() {
        SilenceImpl silence = new SilenceImpl(NoteValue.WHOLE);
        int duration = silence.getDuration(60);
        assertEquals(4000, duration, 10, "À 60 BPM, une ronde doit durer 4 secondes");
    }

    @Test
    void testSilenceDurationAtFastTempo() {
        SilenceImpl silence = new SilenceImpl(NoteValue.QUARTER);
        int duration = silence.getDuration(240);
        assertTrue(duration < 300, "À 240 BPM, une noire doit être très courte (<300 ms)");
    }

    @Test
    void testSilenceDurationAtSlowTempo() {
        SilenceImpl silence = new SilenceImpl(NoteValue.EIGHTH);
        int duration = silence.getDuration(30);
        assertTrue(duration > 800, "À 30 BPM, une croche doit durer plus de 800 ms");
    }

    @Test
    void testNullValueThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> new SilenceImpl(null),
                "Un silence sans valeur rythmique doit lancer une exception");
    }

    @Test
    void testSilenceIsNotNull() {
        SilenceImpl silence = new SilenceImpl(NoteValue.SIXTEENTH);
        assertNotNull(silence, "L'objet SilenceImpl doit être créé correctement");
    }

    @Test
    void testGetPitchIsNull() {
        SilenceImpl silence = new SilenceImpl(NoteValue.QUARTER);
        assertNull(silence.getPitch(), "Un silence ne doit pas avoir de hauteur (pitch)");
    }

    @Test
    void testToStringContainsSilence() {
        SilenceImpl silence = new SilenceImpl(NoteValue.EIGHTH);
        String text = silence.toString().toLowerCase();
        assertTrue(text.contains("silence"), "Le toString() doit contenir le mot 'silence'");
    }


    @Test
    void testDurationConsistencyAcrossTempos() {
        SilenceImpl slow = new SilenceImpl(NoteValue.QUARTER);
        SilenceImpl fast = new SilenceImpl(NoteValue.QUARTER);
        int slowDuration = slow.getDuration(60);
        int fastDuration = fast.getDuration(180);
        assertTrue(slowDuration > fastDuration, "Un même silence doit être plus long à tempo lent");
    }

    @Test
    void testMultipleNoteValuesDifferentDurations() {
        SilenceImpl quarter = new SilenceImpl(NoteValue.QUARTER);
        SilenceImpl eighth = new SilenceImpl(NoteValue.EIGHTH);
        assertTrue(quarter.getDuration(120) > eighth.getDuration(120),
                "Une noire doit être plus longue qu'une croche au même tempo");
    }

    @Test
    void testSilenceEqualityByDuration() {
        SilenceImpl s1 = new SilenceImpl(NoteValue.QUARTER);
        SilenceImpl s2 = new SilenceImpl(NoteValue.QUARTER);
        assertEquals(s1.getDuration(100), s2.getDuration(100),
                "Deux silences identiques doivent avoir la même durée");
    }

    @Test
    void testExtremeTempoValues() {
        SilenceImpl silence = new SilenceImpl(NoteValue.QUARTER);
        assertDoesNotThrow(() -> silence.getDuration(10), "Ne doit pas planter à 10 BPM");
        assertDoesNotThrow(() -> silence.getDuration(600), "Ne doit pas planter à 600 BPM");
    }
}

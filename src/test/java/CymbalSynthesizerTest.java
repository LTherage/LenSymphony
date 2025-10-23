import fr.univartois.butinfo.lensymphony.notes.PitchClass;
import fr.univartois.butinfo.lensymphony.synthesizer.CymbalSynthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;
import fr.univartois.butinfo.lensymphony.notes.NotePitch;
import fr.univartois.butinfo.lensymphony.notes.NoteValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Basic tests for the CymbalSynthesizer class.
 *
 * @author Ludovic
 */
class CymbalSynthesizerTest {

    /**
     *  Simple implementation of the Note interface for testing purposes.
     */
    private static class SimpleNote implements Note {

        private final NotePitch pitch;
        private final int durationMs;

        SimpleNote(NotePitch pitch, int durationMs) {
            this.pitch = pitch;
            this.durationMs = durationMs;
        }

        @Override
        public NotePitch getPitch() {
            return pitch;
        }

        @Override
        public int getDuration(int tempo) {
            return durationMs;
        }

        @Override public double getFrequency() { return 440; }
        @Override public NoteValue getValue() { return null; }
        @Override public int getNumHarmonics() { return 0; }
        @Override public void setNumHarmonics(int n) {}
        @Override public void setStartTime(double seconds) {}
        @Override public double getStartTime(int tempo) { return 0; }
        @Override public void setFermata(boolean fermata) {}
        @Override public boolean hasFermata() { return false; }
    }

    /**
     * Tests that the CymbalSynthesizer is a singleton.
     */
    @Test
    void testSingleton() {
        CymbalSynthesizer s1 = CymbalSynthesizer.getInstance();
        CymbalSynthesizer s2 = CymbalSynthesizer.getInstance();
        assertSame(s1, s2, "CymbalSynthesizer doit être un singleton");
    }

    /**
     * test Silence returns empty array.
     */
    @Test
    void testSilenceReturnsEmptyArray() {
        Note silentNote = new SimpleNote(null, 500);
        double[] result = CymbalSynthesizer.getInstance().synthesize(silentNote, 120, 0.8);
        assertEquals(0, result.length, "Une note sans pitch doit retourner un tableau vide");
    }

    /**
     * test that the synthesize method returns non-null samples.
     */
    @Test
    void testGenerateSamples() {
        Note normalNote = new SimpleNote(NotePitch.of(PitchClass.C, 2), 500);
        double[] result = CymbalSynthesizer.getInstance().synthesize(normalNote, 120, 0.5);

        assertNotNull(result, "Le tableau de sortie ne doit pas être nul");
        assertTrue(result.length > 0, "Le tableau doit contenir des échantillons");

        boolean containsNonZero = false;
        for (double v : result) {
            if (v != 0.0) {
                containsNonZero = true;
                break;
            }
        }
        assertTrue(containsNonZero, "Le signal doit contenir au moins une valeur non nulle");
    }

    /**
     * test that the sample amplitude is within the boundaries.
     */
    @Test
    void testSampleAmplitude() {
        Note normalNote = new SimpleNote(NotePitch.of(PitchClass.A, 4), 300);
        double[] result = CymbalSynthesizer.getInstance().synthesize(normalNote, 100, 1.0);

        for (double v : result) {
            assertTrue(v <= 1.0 && v >= -1.0,
                    "Chaque échantillon doit être dans la plage [-1, 1]");
        }
    }
}

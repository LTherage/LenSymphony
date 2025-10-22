import fr.univartois.butinfo.lensymphony.synthesizer.*;

import fr.univartois.butinfo.lensymphony.notes.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for NoiseNoteSynthesizer.
 */
public class NoiseNoteSynthesizerTest {

    private final NoteSynthesizer base = new BasicNoteSynthesizer();
    private final Note note = BasicNoteFactory.getInstance()
            .createNote(NotePitch.of(PitchClass.A, 4), NoteValue.QUARTER);

    @Test
    void testNoiseIsAdded() {
        NoiseNoteSynthesizer synth = new NoiseNoteSynthesizer(base, 0.05);
        double[] clean = base.synthesize(note, 120, 0.8);
        double[] noisy = synth.synthesize(note, 120, 0.8);

        assertEquals(clean.length, noisy.length, "Le signal bruité doit avoir la même longueur.");
        boolean different = false;
        for (int i = 0; i < clean.length; i++) {
            if (Math.abs(clean[i] - noisy[i]) > 1e-4) {
                different = true;
                break;
            }
        }
        assertTrue(different, "Le signal bruité doit être différent du signal de base.");
    }

    @Test
    void testNoiseLevelBoundaries() {
        assertThrows(IllegalArgumentException.class, () -> new NoiseNoteSynthesizer(base, -0.1));
        assertThrows(IllegalArgumentException.class, () -> new NoiseNoteSynthesizer(base, 2.0));
    }

    @Test
    void testSignalWithinBounds() {
        NoiseNoteSynthesizer synth = new NoiseNoteSynthesizer(base, 0.1);
        double[] noisy = synth.synthesize(note, 100, 1.0);
        for (double s : noisy) {
            assertTrue(s >= -1.0 && s <= 1.0, "Le signal doit rester dans [-1,1]");
        }
    }
}

import fr.univartois.butinfo.lensymphony.synthesizer.*;

import fr.univartois.butinfo.lensymphony.notes.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for BassDrumSynthesizer.
 *
 * This class tests the singleton behavior and basic synthesis functionality
 * of the BassDrumSynthesizer class.
 *
 * Run with a JUnit 5 test runner (e.g., in an IDE or via Maven/Gradle).
 *
 * Example usage:
 * <pre>
 * mvn test
 * </pre>
 *
 * @author Ludovic Thérage
 * @version 0.1.0
 */
public class BassDrumSynthesizerTest {

    /**
     * test for singleton behavior.
     */
    @Test
    public void testSingleton() {
        BassDrumSynthesizer synth1 = BassDrumSynthesizer.getInstance();
        BassDrumSynthesizer synth2 = BassDrumSynthesizer.getInstance();

        assertSame(synth1, synth2, "Both instances should be the same (singleton).");
    }

    /**
     * test synthesis.
     */
    @Test
    public void testSynthesize() {
        NoteImpl note = new NoteImpl(NotePitch.of(PitchClass.C, 4), NoteValue.QUARTER, 1.0);
        int tempo = 120; // BPM
        double volume = 0.8;

        BassDrumSynthesizer synth = BassDrumSynthesizer.getInstance();
        double[] samples = synth.synthesize(note, tempo, volume);

        assertNotNull(samples, "Synthesized samples should not be null.");
        assertTrue(samples.length > 0, "Synthesized samples array should not be empty.");

        double maxSample = 0;
        for (double sample : samples) {
            maxSample = Math.max(maxSample, Math.abs(sample));
        }

        assertTrue(maxSample < 5 * volume, "Sample values are unexpectedly high.");
    }

}

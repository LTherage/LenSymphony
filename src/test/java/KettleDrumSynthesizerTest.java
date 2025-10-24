import fr.univartois.butinfo.lensymphony.synthesizer.*;

import fr.univartois.butinfo.lensymphony.notes.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;

/**
 * Unit tests for the {@link KettleDrumSynthesizer} class.
 *
 * <p>This class tests basic functionality of the KettleDrumSynthesizer,
 * including sample generation, amplitude response to volume,
 * signal variation, and behavior at different tempos.</p>
 *
 * <p>Note: This uses JUnit 5. Run the tests with a JUnit 5 test runner.</p>
 *
 * Example usage:
 * <pre>
 * mvn test
 * </pre>
 *
 * @author Ludovic
 * @version 0.1.0
 */
class KettleDrumSynthesizerTest {

    private KettleDrumSynthesizer synth;
    private Note testNote;

    @BeforeEach
    void setUp() {
        synth = KettleDrumSynthesizer.getInstance();
        testNote = new NoteImpl(NotePitch.of(PitchClass.C, 4), NoteValue.QUARTER, 1.0);
    }

    /**
     * Tests that the synthesized sample array is not null and contains elements.
     */
    @Test
    void testSynthesizeNotNull() {
        double[] samples = synth.synthesize(testNote, 120, 1.0);
        Assertions.assertNotNull(samples, "Synthesized samples should not be null.");
        Assertions.assertTrue(samples.length > 0, "Sample array should contain elements.");
    }

    /**
     * Tests that the synthesized signal contains variation and is not a flat line.
     */
    @Test
    void testSignalContainsVariation() {
        double[] samples = synth.synthesize(testNote, 120, 1.0);

        double max = Double.NEGATIVE_INFINITY;
        double min = Double.POSITIVE_INFINITY;
        for (double s : samples) {
            if (s > max) max = s;
            if (s < min) min = s;
        }

        Assertions.assertTrue(max > 0.001 || min < -0.001,
                "Signal should contain variations (non-zero values).");
    }

    /**
     * Tests that higher volume produces a larger amplitude in the synthesized samples.
     */
    @Test
    void testVolumeAffectsAmplitude() {
        double[] lowVolume = synth.synthesize(testNote, 120, 0.2);
        double[] highVolume = synth.synthesize(testNote, 120, 1.0);

        double lowMax = 0, highMax = 0;
        for (int i = 0; i < lowVolume.length; i++) {
            lowMax = Math.max(lowMax, Math.abs(lowVolume[i]));
            highMax = Math.max(highMax, Math.abs(highVolume[i]));
        }

        Assertions.assertTrue(highMax > lowMax,
                "Higher volume should produce larger amplitude in the samples.");
    }

    /**
     * Tests that a slower tempo produces a longer sample array than a faster tempo.
     */
    @Test
    void testDifferentTempoProducesDifferentLength() {
        double[] slow = synth.synthesize(testNote, 60, 1.0);
        double[] fast = synth.synthesize(testNote, 180, 1.0);

        Assertions.assertTrue(slow.length > fast.length,
                "Slower tempo should produce a longer sample array.");
    }
}

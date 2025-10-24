import fr.univartois.butinfo.lensymphony.notes.*;
import fr.univartois.butinfo.lensymphony.synthesizer.KettleDrumSynthesizer;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * The type Kettle drum synthesizer test.
 */
class KettleDrumSynthesizerTest {

    private KettleDrumSynthesizer synth;
    private Note testNote;

    /**
     * Sets up.
     */
    @BeforeEach
    void setUp() {
        synth = KettleDrumSynthesizer.getInstance();

        testNote = new NoteImpl(NotePitch.of(PitchClass.C, 4), NoteValue.QUARTER, 1.0);
    }

    /**
     * Test synthesize not null.
     */
    @Test
    void testSynthesizeNotNull() {
        double[] samples = synth.synthesize(testNote, 120, 1.0);
        Assertions.assertNotNull(samples, "Les échantillons ne doivent pas être nuls.");
        Assertions.assertTrue(samples.length > 0, "Le tableau doit contenir des échantillons.");
    }

    /**
     * Test signal contains variation.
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

        Assertions.assertTrue(max > 0.001 || min < -0.001, "Le signal doit contenir des variations.");
    }

    /**
     * Test volume affects amplitude.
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

        Assertions.assertTrue(highMax > lowMax, "Un volume plus fort doit produire une amplitude plus grande.");
    }

    /**
     * Test different tempo produces different length.
     */
    @Test
    void testDifferentTempoProducesDifferentLength() {
        double[] slow = synth.synthesize(testNote, 60, 1.0);
        double[] fast = synth.synthesize(testNote, 180, 1.0);

        Assertions.assertTrue(slow.length > fast.length, "Un tempo plus lent doit produire un tableau plus long.");
    }
}

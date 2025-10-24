import  fr.univartois.butinfo.lensymphony.synthesizer.*;

import fr.univartois.butinfo.lensymphony.notes.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The type Sawtooth note synthesizer test.
 */
class SawtoothNoteSynthesizerTest {

    private SawtoothNoteSynthesizer synth;
    private Note testNote;

    /**
     * Sets up.
     */
    @BeforeEach
    void setUp() {
        synth = new SawtoothNoteSynthesizer(0);
        testNote = BasicNoteFactory.getInstance().createNote(
                NotePitch.of(PitchClass.C, 4), NoteValue.QUARTER);
    }

    /**
     * Test synthesize not null.
     */
    @Test
    void testSynthesizeNotNull() {
        double[] samples = synth.synthesize(testNote, 120, 1.0);
        assertNotNull(samples);
    }

    /**
     * Test synthesize correct length.
     */
    @Test
    void testSynthesizeCorrectLength() {
        int tempo = 120;
        // Durée attendue en ms
        int durationMs = testNote.getDuration(tempo);
        // Durée prévue en échantillons
        int expectedLength = (int) (44100 * (durationMs / 1000.0));

        double[] samples = synth.synthesize(testNote, tempo, 1.0);
        assertEquals(expectedLength, samples.length);
    }

    /**
     * Test samples are not all zero.
     */
    @Test
    void testSamplesAreNotAllZero() {
        double[] samples = synth.synthesize(testNote, 120, 1.0);

        boolean nonZeroFound = false;
        for (double s : samples) {
            if (Math.abs(s) > 1e-10) {
                nonZeroFound = true;
                break;
            }
        }

        assertTrue(nonZeroFound, "L’onde ne devrait pas être totalement silencieuse.");
    }

    /**
     * Test no na n or infinity.
     */
    @Test
    void testNoNaNOrInfinity() {
        double[] samples = synth.synthesize(testNote, 120, 1.0);

        for (double s : samples) {
            assertFalse(Double.isNaN(s), "Un échantillon est NaN");
            assertFalse(Double.isInfinite(s), "Un échantillon est Infini");
        }
    }

    /**
     * Test volume affects amplitude.
     */
    @Test
    void testVolumeAffectsAmplitude() {
        double[] samplesLow = synth.synthesize(testNote, 120, 0.1);
        double[] samplesHigh = synth.synthesize(testNote, 120, 1.0);

        // On compare le pic absolu
        double maxLow = 0.0, maxHigh = 0.0;
        for (int i = 0; i < samplesLow.length; i++) {
            maxLow = Math.max(maxLow, Math.abs(samplesLow[i]));
            maxHigh = Math.max(maxHigh, Math.abs(samplesHigh[i]));
        }

        assertTrue(maxHigh > maxLow, "L’amplitude devrait augmenter avec le volume.");
    }
}

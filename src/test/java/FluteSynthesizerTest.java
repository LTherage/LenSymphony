import fr.univartois.butinfo.lensymphony.synthesizer.*;

import fr.univartois.butinfo.lensymphony.notes.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The type Flute synthesizer test.
 */
class FluteSynthesizerTest {

    private FluteSynthesizer fluteSynth;
    private Note testNote;

    /**
     * Sets up.
     */
    @BeforeEach
    void setUp() {
        fluteSynth = new FluteSynthesizer();
        testNote = BasicNoteFactory.getInstance().createNote(
                NotePitch.of(PitchClass.C, 4), NoteValue.QUARTER);
    }

    /**
     * Test synthesize not null.
     */
    @Test
    void testSynthesizeNotNull() {
        double[] samples = fluteSynth.synthesize(testNote, 120, 1.0);
        assertNotNull(samples);
    }

    /**
     * Test synthesize correct length.
     */
    @Test
    void testSynthesizeCorrectLength() {
        int tempo = 120;
        int durationMs = testNote.getDuration(tempo);
        int expectedLength = (int) (44100 * (durationMs / 1000.0));

        double[] samples = fluteSynth.synthesize(testNote, tempo, 1.0);
        assertEquals(expectedLength, samples.length);
    }

    /**
     * Test samples are not all zero.
     */
    @Test
    void testSamplesAreNotAllZero() {
        double[] samples = fluteSynth.synthesize(testNote, 120, 1.0);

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
        double[] samples = fluteSynth.synthesize(testNote, 120, 1.0);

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
        double[] samplesLow = fluteSynth.synthesize(testNote, 120, 0.1);
        double[] samplesHigh = fluteSynth.synthesize(testNote, 120, 1.0);

        double maxLow = 0.0, maxHigh = 0.0;
        for (int i = 0; i < samplesLow.length; i++) {
            maxLow = Math.max(maxLow, Math.abs(samplesLow[i]));
            maxHigh = Math.max(maxHigh, Math.abs(samplesHigh[i]));
        }

        assertTrue(maxHigh > maxLow, "L’amplitude devrait augmenter avec le volume.");
    }

    /**
     * Test samples variation.
     */
    @Test
    void testSamplesVariation() {
        double[] samples = fluteSynth.synthesize(testNote, 120, 1.0);

        boolean varied = false;
        for (int i = 1; i < samples.length; i++) {
            if (Math.abs(samples[i] - samples[i-1]) > 1e-6) {
                varied = true;
                break;
            }
        }

        assertTrue(varied, "Les échantillons doivent varier pour simuler un vrai son.");
    }

    /**
     * Test custom parameters.
     */
    @Test
    void testCustomParameters() {
        FluteSynthesizer customFlute = new FluteSynthesizer(
                0.002, 6.0, 0.03, 0.8, 0.02, 0.08, 0.85, 0.15, 2600
        );

        double[] samplesDefault = fluteSynth.synthesize(testNote, 120, 1.0);
        double[] samplesCustom = customFlute.synthesize(testNote, 120, 1.0);

        // Les sons doivent différer
        boolean different = false;
        for (int i = 0; i < Math.min(samplesDefault.length, samplesCustom.length); i++) {
            if (Math.abs(samplesDefault[i] - samplesCustom[i]) > 1e-6) {
                different = true;
                break;
            }
        }

        assertTrue(different, "La modification des paramètres doit changer le son.");
    }
}

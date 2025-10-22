import fr.univartois.butinfo.lensymphony.synthesizer.*;
import fr.univartois.butinfo.lensymphony.notes.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.function.BiFunction;
import java.util.function.IntToDoubleFunction;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the {@link ComplexHarmonicSynthesizer} class.
 *
 * These tests verify:
 * - the consistency of the generated samples
 * - signal non-saturation
 * - duration consistency
 * - compatibility with different harmonic profiles
 *
 * @author Samuel Bonnet
 */

public class ComplexHarmonicSynthesizerTest {
    /**
     * The note used for testing.
     */
    private Note testNote;
    /**
     * The note synthesizer used to synthesize notes.
     */
    private NoteSynthesizer baseSynth;

    /**
     * Sets up the test environment.
     */
    @BeforeEach
    void setUp() {
        var factory = BasicNoteFactory.getInstance();
        testNote = factory.createNote(NotePitch.of(PitchClass.C, 4), NoteValue.QUARTER);
        baseSynth = new BasicNoteSynthesizer();
    }

    /**
     * test basic harmonics synthesis.
     */
    @Test
    void testSynthesizeBasicHarmonics() {
        ComplexHarmonicSynthesizer synth = new ComplexHarmonicSynthesizer(
                baseSynth,
                5,
                i -> i,
                (i, t) -> 1.0 / Math.sqrt(i)
        );

        double[] samples = synth.synthesize(testNote, 120, 0.8);

        assertNotNull(samples, "Les échantillons ne doivent pas être nuls.");
        assertTrue(samples.length > 0, "Le signal doit contenir des données.");

        double max = 0.0;
        for (double s : samples) max = Math.max(max, Math.abs(s));
        assertTrue(max <= 1.0, "Le signal ne doit pas saturer (max ≤ 1).");
    }

    /**
     * test inharmonic overtones synthesis.
     */
    @Test
    void testInharmonicOvertones() {
        ComplexHarmonicSynthesizer synth = new ComplexHarmonicSynthesizer(
                baseSynth,
                8,
                i -> i + 0.25 * (i % 2),
                (i, t) -> 1.0 / (i * Math.exp(t))
        );

        double[] samples = synth.synthesize(testNote, 90, 0.6);

        assertNotNull(samples);
        assertTrue(samples.length > 0);

        double avg = 0.0;
        for (double s : samples) avg += s;
        avg /= samples.length;

        assertTrue(Math.abs(avg) < 0.2, "La moyenne du signal doit être proche de 0 (onde centrée).");
    }

    /**
     * test amplitude and frequency functions.
     */
    @Test
    void testAmplitudeAndFrequencyFunctions() {
        IntToDoubleFunction harmonicFunc = i -> i * 1.1;
        BiFunction<Integer, Double, Double> ampFunc = (i, t) -> 0.8 / (i + 0.5);

        ComplexHarmonicSynthesizer synth = new ComplexHarmonicSynthesizer(
                baseSynth, 6, harmonicFunc, ampFunc
        );

        double[] samples = synth.synthesize(testNote, 100, 1.0);
        assertNotNull(samples);
        assertEquals((int) (NoteSynthesizer.SAMPLE_RATE * testNote.getDuration(100) / 1000.0),
                samples.length, 50,
                "La durée synthétisée doit correspondre à la durée de la note.");
    }

    /**
     * test multiple harmonics without error.
     */
    @Test
    void testMultipleHarmonicsNoError() {
        for (int n = 1; n <= 15; n++) {
            ComplexHarmonicSynthesizer synth = new ComplexHarmonicSynthesizer(
                    baseSynth,
                    n,
                    i -> i,
                    (i, t) -> 1.0 / (1 + Math.pow(i, 1.2))
            );
            assertDoesNotThrow(() -> synth.synthesize(testNote, 110, 0.7),
                    "La synthèse ne doit jamais lever d’exception pour " + n + " harmoniques.");
        }
    }

    /**
     * test signal within bounds.
     */
    @Test
    void testSignalWithinBounds() {
        ComplexHarmonicSynthesizer synth = new ComplexHarmonicSynthesizer(
                baseSynth,
                10,
                i -> i,
                (i, t) -> 1.0 / Math.sqrt(i)
        );

        double[] samples = synth.synthesize(testNote, 100, 0.8);
        for (double s : samples) {
            assertTrue(s <= 1.0 && s >= -1.0, "Les échantillons doivent rester dans [-1, 1]");
        }
    }
}

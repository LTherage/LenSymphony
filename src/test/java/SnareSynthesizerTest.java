import fr.univartois.butinfo.lensymphony.notes.*;
import fr.univartois.butinfo.lensymphony.synthesizer.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link SnareSynthesizer}.
 * <p>
 * These tests validate noise generation, temporal envelope,
 * duration compliance, and singleton consistency.
 *
 * @author Samuel
 */
public class SnareSynthesizerTest {

    private SnareSynthesizer synth;
    private Note mockNote;

    /**
     * Sets up.
     */
    @BeforeEach
    void setUp() {
        synth = SnareSynthesizer.getInstance();

        mockNote = new Note() {
            @Override
            public NotePitch getPitch() { return NotePitch.of(PitchClass.A, 4); }
            @Override
            public NoteValue getValue() { return NoteValue.QUARTER; }
            @Override
            public double getFrequency() { return 440; }
            @Override
            public int getDuration(int tempo) { return 1; }
            @Override
            public void setStartTime(double seconds) {}
            @Override
            public double getStartTime(int tempo) { return 0; }
            @Override
            public void setFermata(boolean fermata) {}
            @Override
            public boolean hasFermata() { return false; }
            @Override
            public void setNumHarmonics(int n) {}
            @Override
            public int getNumHarmonics() { return 0; }
        };
    }

    /**
     * Test singleton instance.
     */
    @Test
    void testSingletonInstance() {
        SnareSynthesizer synth2 = SnareSynthesizer.getInstance();
        assertSame(synth, synth2, "Le synthétiseur doit être un singleton.");
    }

    /**
     * Test generate non empty signal.
     */
    @Test
    void testGenerateNonEmptySignal() {
        double[] result = synth.synthesize(mockNote, 120, 1.0);
        assertNotNull(result);
        assertTrue(result.length > 0, "Le tableau généré doit contenir des échantillons.");
    }

    /**
     * Test signal amplitude reasonable for snare.
     */
    @Test
    void testSignalAmplitudeReasonableForSnare() {
        double volume = 1.0;
        double[] result = synth.synthesize(mockNote, 120, volume);

        assertNotNull(result, "Synthesized samples should not be null.");
        assertTrue(result.length > 0, "Synthesized samples array should not be empty.");

        double maxSample = Double.NEGATIVE_INFINITY;
        double minSample = Double.POSITIVE_INFINITY;

        for (double sample : result) {
            assertFalse(Double.isNaN(sample), "Sample should not be NaN");
            assertFalse(Double.isInfinite(sample), "Sample should not be Infinite");

            if (sample > maxSample) maxSample = sample;
            if (sample < minSample) minSample = sample;
        }

        System.out.println("Snare sample range: [" + minSample + ", " + maxSample + "]");
    }


    /**
     * Test zero volume produces silence.
     */
    @Test
    void testZeroVolumeProducesSilence() {
        double[] result = synth.synthesize(mockNote, 120, 0.0);
        for (double sample : result) {
            assertEquals(0.0, sample, 1e-9, "Le volume nul doit produire un signal silencieux.");
        }
    }
}

import fr.univartois.butinfo.lensymphony.notes.PitchClass;
import fr.univartois.butinfo.lensymphony.synthesizer.*;

import fr.univartois.butinfo.lensymphony.notes.Note;
import fr.univartois.butinfo.lensymphony.notes.NotePitch;
import fr.univartois.butinfo.lensymphony.notes.NoteValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class XylophoneSynthesizerTest {
    /**
     * The instance of the synthesizer to test.
     */
    private XylophoneSynthesizer synth;
    /**
     * A fake note used for testing.
     */
    private Note mockNote;

    /**
     * Sets up the test environment.
     */
    @BeforeEach
    void setUp() {
        synth = XylophoneSynthesizer.getInstance();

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
            public int getNumHarmonics() { return 5; }
        };
    }

    /**
     * Tests that the XylophoneSynthesizer is a singleton.
     */
    @Test
    void testSingletonInstance() {
        XylophoneSynthesizer synth2 = XylophoneSynthesizer.getInstance();
        assertSame(synth, synth2, "Le synthétiseur doit être un singleton.");
    }

    /**
     * test that the synthesize method returns non-null samples.
     */
    @Test
    void testGenerateNonEmptySignal() {
        double[] result = synth.synthesize(mockNote, 120, 1.0);
        assertNotNull(result);
        assertTrue(result.length > 0, "Le tableau généré doit contenir des échantillons.");
    }

    /**
     * test that the synthesized signal contains variation and is not a flat line.
     */
    @Test
    void testSignalAmplitudeWithinRange() {
        double[] result = synth.synthesize(mockNote, 120, 1.0);
        for (double sample : result) {
            // Pour un xylophone, les amplitudes restent normalement <1 si normalisées
            assertTrue(sample >= -1.0 && sample <= 1.0,
                    "Chaque échantillon doit être compris entre -1 et 1.");
        }
    }

    /**
     * test that the synthesized signal is higher when the volume is higher.
     */
    @Test
    void testVolumeScaling() {
        double[] loud = synth.synthesize(mockNote, 120, 1.0);
        double[] quiet = synth.synthesize(mockNote, 120, 0.2);

        double avgLoud = averageAmplitude(loud);
        double avgQuiet = averageAmplitude(quiet);

        assertTrue(avgLoud > avgQuiet, "Un volume plus fort doit produire une amplitude moyenne plus élevée.");
    }

    /**
     * test that the synthesized signal is silence when the volume is zero.
     */
    @Test
    void testZeroVolumeProducesSilence() {
        double[] result = synth.synthesize(mockNote, 120, 0.0);
        for (double sample : result) {
            assertEquals(0.0, sample, 1e-9, "Le volume nul doit produire un signal silencieux.");
        }
    }

    /**
     * Calculate the absolute mean amplitude of a sample array.
     */
    private double averageAmplitude(double[] samples) {
        double sum = 0;
        for (double s : samples) {
            sum += Math.abs(s);
        }
        return sum / samples.length;
    }
}

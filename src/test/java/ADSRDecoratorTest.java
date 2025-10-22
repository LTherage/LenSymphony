import fr.univartois.butinfo.lensymphony.synthesizer.NoteSynthesizer;
import fr.univartois.butinfo.lensymphony.synthesizer.ADSRDecorator;

import fr.univartois.butinfo.lensymphony.notes.Note;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires pour la classe {@link ADSRDecorator}.
 */
class ADSRDecoratorTest {

    private NoteSynthesizer baseSynth;
    private Note fakeNote;

    @BeforeEach
    void setUp() {

        baseSynth = (note, tempo, volume) -> {
            int sampleCount = (int) (note.getDuration(tempo) / 1000.0 * NoteSynthesizer.SAMPLE_RATE);
            double[] samples = new double[sampleCount];
            for (int i = 0; i < samples.length; i++) {
                samples[i] = 1.0; // onde constante
            }
            return samples;
        };


        fakeNote = new Note() {
            @Override public void setStartTime(double seconds) {}
            @Override public double getStartTime(int tempo) { return 0; }
            @Override public void setFermata(boolean fermata) {}
            @Override public boolean hasFermata() { return false; }
            @Override public void setNumHarmonics(int n) {}
            @Override public int getNumHarmonics() { return 0; }
            @Override public fr.univartois.butinfo.lensymphony.notes.NotePitch getPitch() { return null; }
            @Override public fr.univartois.butinfo.lensymphony.notes.NoteValue getValue() { return null; }
            @Override public double getFrequency() { return 440; }
            @Override public int getDuration(int tempo) { return 1000; } // 1s
        };
    }

    @Test
    void testAttackPhaseIncreasesLinearly() {
        ADSRDecorator adsr = new ADSRDecorator(baseSynth, 0.1, 0.1, 0.5, 0.2);
        double[] samples = adsr.synthesize(fakeNote, 120, 1.0);

        int attackSamples = (int) (0.1 * NoteSynthesizer.SAMPLE_RATE);
        assertTrue(samples[0] < samples[attackSamples / 2]);
        assertTrue(samples[attackSamples / 2] < samples[attackSamples - 1]);
    }

    @Test
    void testSustainPhaseIsConstant() {
        ADSRDecorator adsr = new ADSRDecorator(baseSynth, 0.1, 0.1, 0.5, 0.2);
        double[] samples = adsr.synthesize(fakeNote, 120, 1.0);

        int startSustain = (int) ((0.1 + 0.1) * NoteSynthesizer.SAMPLE_RATE);
        int endSustain = (int) ((1.0 - 0.2) * NoteSynthesizer.SAMPLE_RATE);

        double first = samples[startSustain];
        double middle = samples[(startSustain + endSustain) / 2];
        double last = samples[endSustain - 1];

        assertEquals(first, middle, 0.01);
        assertEquals(first, last, 0.01);
    }

    @Test
    void testReleasePhaseDecreasesToZero() {
        ADSRDecorator adsr = new ADSRDecorator(baseSynth, 0.1, 0.1, 0.5, 0.2);
        double[] samples = adsr.synthesize(fakeNote, 120, 1.0);

        int startRelease = (int) ((1.0 - 0.2) * NoteSynthesizer.SAMPLE_RATE);
        double startValue = samples[startRelease];
        double endValue = samples[samples.length - 1];

        assertTrue(startValue > endValue);
        assertTrue(endValue < 0.05, "Le son doit presque s’éteindre à la fin");
    }

    @Test
    void testDurationRespected() {
        ADSRDecorator adsr = new ADSRDecorator(baseSynth, 0.1, 0.1, 0.5, 0.2);
        double[] samples = adsr.synthesize(fakeNote, 120, 1.0);

        int expectedLength = (int) (NoteSynthesizer.SAMPLE_RATE * 1.0);
        assertEquals(expectedLength, samples.length);
    }
}

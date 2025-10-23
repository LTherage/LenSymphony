import fr.univartois.butinfo.lensymphony.notes.*;
import fr.univartois.butinfo.lensymphony.synthesizer.NoteSynthesizer;
import fr.univartois.butinfo.lensymphony.synthesizer.TriangleSynthesizer;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the {@link TriangleSynthesizer} class.
 *
 * <p>These tests verify that the TriangleSynthesizer generates
 * proper audio samples for given notes and tempos.</p>
 */
public class TriangleSynthesizerTest {

    private NoteSynthesizer triangleSynth;
    private Note testNote;

    /**
     * Simple implementation of Note for testing purposes.
     */
    private static class NoteImpl implements Note {
        private final NotePitch pitch;
        private final NoteValue value;
        private final double volume;

        NoteImpl(NotePitch pitch, NoteValue value, double volume) {
            this.pitch = pitch;
            this.value = value;
            this.volume = volume;
        }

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

        @Override
        public NotePitch getPitch() { return pitch; }

        @Override
        public NoteValue getValue() { return value; }

        @Override
        public double getFrequency() { return pitch.frequency(); }

        @Override
        public int getDuration(int tempo) {
            return value.duration(tempo); // <- utilise directement la méthode duration de NoteValue
        }
    }


    @BeforeEach
    void setUp() {
        triangleSynth = new TriangleSynthesizer();
        // Exemple : C4 noire (quarter note) avec volume 0.8
        testNote = new NoteImpl(NotePitch.of(PitchClass.C, 4), NoteValue.QUARTER, 0.8);
    }

    @Test
    void testTriangleSynthesizerGeneratesSamples() {
        double[] samples = triangleSynth.synthesize(testNote, 120, 1.0);

        Assertions.assertNotNull(samples, "Samples should not be null");
        Assertions.assertTrue(samples.length > 0, "Samples array should contain data");

        // Vérifie qu'il y a une variation dans le signal
        double max = Double.NEGATIVE_INFINITY;
        double min = Double.POSITIVE_INFINITY;
        for (double s : samples) {
            if (s > max) max = s;
            if (s < min) min = s;
        }

        Assertions.assertTrue(max > 0.001 || min < -0.001, "Signal should contain variation");
    }

    @Test
    void testVolumeAffectsAmplitude() {
        double[] lowVolume = triangleSynth.synthesize(testNote, 120, 0.2);
        double[] highVolume = triangleSynth.synthesize(testNote, 120, 1.0);

        double lowMax = 0, highMax = 0;
        for (int i = 0; i < lowVolume.length; i++) {
            lowMax = Math.max(lowMax, Math.abs(lowVolume[i]));
            highMax = Math.max(highMax, Math.abs(highVolume[i]));
        }

        Assertions.assertTrue(highMax > lowMax, "Higher volume should produce stronger amplitude");
    }

    @Test
    void testDifferentTempoProducesDifferentLength() {
        double[] slow = triangleSynth.synthesize(testNote, 60, 1.0);
        double[] fast = triangleSynth.synthesize(testNote, 180, 1.0);

        Assertions.assertTrue(slow.length > fast.length,
                "Slower tempo should result in longer sample array");
    }
}

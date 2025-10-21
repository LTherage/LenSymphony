import fr.univartois.butinfo.lensymphony.notes.*;
import fr.univartois.butinfo.lensymphony.synthesizer.HarmonicNoteSynthesizer;
import fr.univartois.butinfo.lensymphony.synthesizer.SimpleNoteSynthesizer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
/**
 * Unit tests for the {@link HarmonicNoteSynthesizer} class.
 * <p>
 * These tests verify that the harmonic synthesizer correctly adds harmonic overtones
 * to a base note, handles rests properly, preserves the base sound when only a single
 * harmonic is used, and ensures the amplitude of the resulting waveform remains within bounds.
 */

class HarmonicNoteSynthesizerTest {

    @Test
    void testHarmonicSynthesizerAddsHarmonics() {
        // Arrange
        SimpleNoteSynthesizer baseSynthesizer = new SimpleNoteSynthesizer(5);
        HarmonicNoteSynthesizer harmonicSynthesizer = new HarmonicNoteSynthesizer(baseSynthesizer, 3);
        Note note = new NoteImpl(NotePitch.of(PitchClass.C,4), NoteValue.QUARTER, 0.8);
        int tempo = 120;
        double volume = 0.5;

        // Act
        double[] baseSamples = baseSynthesizer.synthesize(note, tempo, volume);
        double[] harmonicSamples = harmonicSynthesizer.synthesize(note, tempo, volume);

        // Assert - le son harmonique devrait être différent du son de base
        assertNotEquals(baseSamples.length, 0);
        assertNotEquals(harmonicSamples.length, 0);

        // Vérifier que les tableaux ont la même longueur
        assertEquals(baseSamples.length, harmonicSamples.length);

        // Vérifier que le son harmonique a une énergie différente (RMS)
        double baseRms = calculateRMS(baseSamples);
        double harmonicRms = calculateRMS(harmonicSamples);
        assertTrue(harmonicRms > baseRms, "Le son harmonique devrait avoir plus d'énergie");
    }

    @Test
    void testNoHarmonicsForRest() {
        // Arrange
        SimpleNoteSynthesizer baseSynthesizer = new SimpleNoteSynthesizer(5);
        HarmonicNoteSynthesizer harmonicSynthesizer = new HarmonicNoteSynthesizer(baseSynthesizer, 5);
        Note rest = new SilenceImpl(NoteValue.QUARTER);
        int tempo = 120;
        double volume = 0.5;

        // Act
        double[] baseSamples = baseSynthesizer.synthesize(rest, tempo, volume);
        double[] harmonicSamples = harmonicSynthesizer.synthesize(rest, tempo, volume);

        // Assert - pour un silence, les deux doivent être identiques
        assertArrayEquals(baseSamples, harmonicSamples, 1e-9);
    }

    @Test
    void testSingleHarmonicReturnsBaseSound() {
        // Arrange
        SimpleNoteSynthesizer baseSynthesizer = new SimpleNoteSynthesizer(5);
        HarmonicNoteSynthesizer harmonicSynthesizer = new HarmonicNoteSynthesizer(baseSynthesizer, 1);
        Note note = new NoteImpl(NotePitch.of(PitchClass.C,4), NoteValue.QUARTER, 0.8);
        int tempo = 120;
        double volume = 0.5;

        // Act
        double[] baseSamples = baseSynthesizer.synthesize(note, tempo, volume);
        double[] harmonicSamples = harmonicSynthesizer.synthesize(note, tempo, volume);

        // Assert - avec 1 harmonique, on devrait avoir le son de base
        assertArrayEquals(baseSamples, harmonicSamples, 1e-9);
    }

    @Test
    void testHarmonicAmplitudeDecreases() {
        // Arrange
        SimpleNoteSynthesizer baseSynthesizer = new SimpleNoteSynthesizer(5);
        HarmonicNoteSynthesizer harmonicSynthesizer = new HarmonicNoteSynthesizer(baseSynthesizer, 4);
        Note note = new NoteImpl(NotePitch.of(PitchClass.A,4), NoteValue.WHOLE, 0.8); // Note longue pour bonne analyse
        int tempo = 60;
        double volume = 1.0;

        // Act
        double[] harmonicSamples = harmonicSynthesizer.synthesize(note, tempo, volume);

        // Assert - vérifier que l'amplitude est normalisée et ne sature pas
        double maxAmplitude = findMaxAbsoluteValue(harmonicSamples);
        assertTrue(maxAmplitude <= 1.0, "L'amplitude ne doit pas saturer (max=" + maxAmplitude + ")");
        assertTrue(maxAmplitude > 0.1, "L'amplitude doit être audible");
    }

    // Méthodes utilitaires pour les tests
    private double calculateRMS(double[] samples) {
        double sum = 0;
        for (double sample : samples) {
            sum += sample * sample;
        }
        return Math.sqrt(sum / samples.length);
    }

    private double findMaxAbsoluteValue(double[] samples) {
        double max = 0;
        for (double sample : samples) {
            double abs = Math.abs(sample);
            if (abs > max) {
                max = abs;
            }
        }
        return max;
    }
}
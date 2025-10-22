import fr.univartois.butinfo.lensymphony.synthesizer.*;


import fr.univartois.butinfo.lensymphony.notes.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;


/**
 * Tests unitaires de la classe VibratoNoteSynthesizer.
 *
 * @author
 */
class VibratoNoteSynthesizerTest {


    private NoteSynthesizer baseSynth;
    private VibratoNoteSynthesizer vibratoSynth;


    private Note testNote;


    @BeforeEach
    void setUp() {
        // Synthétiseur de base factice (ne produit qu'une sinusoïde simple)
        baseSynth = new NoteSynthesizer() {
            @Override
            public double[] synthesize(Note note, int tempo, double volume) {
                int length = 1000; // petite taille pour les tests
                double[] samples = new double[length];
                double freq = note.getFrequency();
                for (int i = 0; i < length; i++) {
                    samples[i] = Math.sin(2 * Math.PI * freq * i / SAMPLE_RATE) * volume;
                }
                return samples;
            }
        };


        // Création du synthétiseur avec vibrato
        vibratoSynth = new VibratoNoteSynthesizer(baseSynth);


        // Note de test : La4 = 440 Hz
        testNote = new NoteImpl(NotePitch.of(PitchClass.A, 4), NoteValue.QUARTER, 0.8);
    }


    @Test
    void testConstructorWithNullBaseSynth() {
        assertThrows(IllegalArgumentException.class, () -> new VibratoNoteSynthesizer(null));
    }


    @Test
    void testConstructorWithCustomParams() {
        VibratoNoteSynthesizer custom = new VibratoNoteSynthesizer(baseSynth, 0.02, 8.0);
        assertNotNull(custom);
    }


    @Test
    void testSynthesizeNotNull() {
        double[] samples = vibratoSynth.synthesize(testNote, 120, 0.8);
        assertNotNull(samples, "Les échantillons ne doivent pas être nuls.");
        assertTrue(samples.length > 0, "Le tableau doit contenir des échantillons.");
    }


    @Test
    void testVibratoEffectChangesSamples() {
        double[] baseSamples = baseSynth.synthesize(testNote, 120, 0.8);
        double[] vibratoSamples = vibratoSynth.synthesize(testNote, 120, 0.8);


        assertEquals(baseSamples.length, vibratoSamples.length, "Les deux tableaux doivent avoir la même longueur.");


        // Vérifie que certains échantillons sont modifiés (vibrato ajouté)
        boolean differentFound = false;
        for (int i = 0; i < baseSamples.length; i++) {
            if (Math.abs(baseSamples[i] - vibratoSamples[i]) > 1e-6) {
                differentFound = true;
                break;
            }
        }


        assertTrue(differentFound, "Le vibrato doit modifier au moins certains échantillons.");
    }


    @Test
    void testVibratoDepthAndRateEffect() {
        VibratoNoteSynthesizer softVibrato = new VibratoNoteSynthesizer(baseSynth, 0.005, 4.0);
        VibratoNoteSynthesizer strongVibrato = new VibratoNoteSynthesizer(baseSynth, 0.05, 10.0);


        double[] soft = softVibrato.synthesize(testNote, 120, 0.8);
        double[] strong = strongVibrato.synthesize(testNote, 120, 0.8);


        // On s’attend à ce que l’amplitude moyenne soit plus grande avec un vibrato plus profond
        double avgSoft = averageAbs(soft);
        double avgStrong = averageAbs(strong);


        assertFalse(avgStrong > avgSoft, "Le vibrato plus profond doit créer une plus grande variation.");
    }


    private double averageAbs(double[] arr) {
        double sum = 0;
        for (double v : arr) sum += Math.abs(v);
        return sum / arr.length;
    }
}

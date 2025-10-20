package fr.univartois.butinfo.lensymphony.synthesizer;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.univartois.butinfo.lensymphony.notes.Note;
import fr.univartois.butinfo.lensymphony.notes.NoteValue;

/**
 * Tests unitaires pour le BasicNoteSynthesizer.
 *
 * @author [Votre nom]
 */
class BasicNoteSynthesizerTest {

    private BasicNoteSynthesizer synthesizer;
    private Note noteA4;
    private Note rest;

    // Message réutilisé
    private static final String NON_NULL_MSG = "Les échantillons ne doivent pas être null";

    @BeforeEach
    void setUp() {
        synthesizer = new BasicNoteSynthesizer();

        // Création d'une note de test (A4 - 440 Hz)
        noteA4 = new Note() {
            @Override
            public double getFrequency() {
                return 440.0; // A4 = 440 Hz
            }

            @Override
            public int getDuration(int tempo) {
                // Une noire à 60 BPM = 1000 ms
                return NoteValue.QUARTER.duration(tempo);
            }
        };

        // Création d'un silence de test
        rest = new Note() {
            @Override
            public double getFrequency() {
                return 0.0; // Silence
            }

            @Override
            public int getDuration(int tempo) {
                return NoteValue.QUARTER.duration(tempo);
            }
        };
    }

    @Test
    void testSynthesizeValidNote() {
        double[] samples = synthesizer.synthesize(noteA4, 60, 0.5);

        // Vérification que le tableau n'est pas null
        assertNotNull(samples, NON_NULL_MSG);

        // Vérification de la durée (1000 ms à 44.1 kHz = 44100 échantillons)
        int expectedSamples = (int) (1000 * NoteSynthesizer.SAMPLE_RATE / 1000.0);
        assertEquals(expectedSamples, samples.length,
                "Le nombre d'échantillons doit correspondre à la durée de la note");

        // Vérification que tous les échantillons sont dans l'intervalle [-1, 1]
        for (double sample : samples) {
            assertTrue(sample >= -1.0 && sample <= 1.0,
                    "Les échantillons doivent être dans l'intervalle [-1, 1]");
        }
    }

    @Test
    void testSynthesizeRest() {
        double[] samples = synthesizer.synthesize(rest, 60, 0.5);

        assertNotNull(samples, NON_NULL_MSG);

        // Vérification que tous les échantillons sont à zéro pour un silence
        for (double sample : samples) {
            assertEquals(0.0, sample, 1e-10,
                    "Les échantillons d'un silence doivent être à zéro");
        }
    }

    @Test
    void testSynthesizeVolumeZero() {
        double[] samples = synthesizer.synthesize(noteA4, 60, 0.0);

        assertNotNull(samples, NON_NULL_MSG);

        // Vérification que tous les échantillons sont à zéro quand le volume est à 0
        for (double sample : samples) {
            assertEquals(0.0, sample, 1e-10,
                    "Les échantillons doivent être à zéro quand le volume est à 0");
        }
    }

    @Test
    void testSynthesizeVolumeFull() {
        double[] samples = synthesizer.synthesize(noteA4, 60, 1.0);

        assertNotNull(samples, NON_NULL_MSG);

        // Vérification que l'amplitude maximale est atteinte
        boolean foundMaxAmplitude = false;
        for (double sample : samples) {
            if (Math.abs(sample) >= 0.99) { // Tolérance pour les erreurs d'arrondi
                foundMaxAmplitude = true;
                break;
            }
        }
        assertTrue(foundMaxAmplitude,
                "Au moins un échantillon doit atteindre l'amplitude maximale avec volume=1.0");
    }

    @Test
    void testSynthesizeInvalidParameters() {
        // Test avec note null
        assertThrows(IllegalArgumentException.class,
                () -> synthesizer.synthesize(null, 60, 0.5),
                "Doit lever une exception pour une note null");

        // Test avec tempo négatif
        assertThrows(IllegalArgumentException.class,
                () -> synthesizer.synthesize(noteA4, -60, 0.5),
                "Doit lever une exception pour un tempo négatif");

        // Test avec tempo zéro
        assertThrows(IllegalArgumentException.class,
                () -> synthesizer.synthesize(noteA4, 0, 0.5),
                "Doit lever une exception pour un tempo zéro");

        // Test avec volume négatif
        assertThrows(IllegalArgumentException.class,
                () -> synthesizer.synthesize(noteA4, 60, -0.5),
                "Doit lever une exception pour un volume négatif");

        // Test avec volume supérieur à 1
        assertThrows(IllegalArgumentException.class,
                () -> synthesizer.synthesize(noteA4, 60, 1.5),
                "Doit lever une exception pour un volume > 1.0");
    }

    @Test
    void testSynthesizeWaveformCharacteristics() {
        double[] samples = synthesizer.synthesize(noteA4, 60, 0.5);

        // Vérification de la forme d'onde sinusoïdale
        // Pour une fréquence de 440 Hz et un taux d'échantillonnage de 44100 Hz,
        // la période devrait être d'environ 100 échantillons
        // int expectedPeriod = (int) (NoteSynthesizer.SAMPLE_RATE / 440.0);

        // Recherche des passages par zéro pour vérifier la période
        int zeroCrossings = 0;
        for (int i = 1; i < Math.min(1000, samples.length); i++) {
            if (samples[i-1] * samples[i] <= 0) {
                zeroCrossings++;
            }
        }

        // On devrait avoir environ 2 passages par zéro par période
        assertTrue(zeroCrossings > 0,
                "La forme d'onde sinusoïdale doit avoir des passages par zéro");
    }
}
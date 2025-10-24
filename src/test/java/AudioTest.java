import fr.univartois.butinfo.lensymphony.synthesizer.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.File;
import java.io.FileWriter;
import static org.junit.jupiter.api.Assertions.*;


/**
 * Unit tests for the Audio class.
 */

class AudioTest {

    private Audio audio;
    private NoteSynthesizer synthesizer;
    private final String testXmlPath = "examples/mystere-1.xml";

    /**
     * Initializes the Audio object and NoteSynthesizer before each test.
     */

    @BeforeEach
    void setUp() throws Exception {
        synthesizer = new SimpleNoteSynthesizer(0);
        audio = new Audio(testXmlPath, synthesizer);
    }

    /**
     * Tests that the Audio object is properly initialized.
     */

    @Test
    void testAudioInitialization() {
        assertNotNull(audio, "L'objet Audio doit être initialisé");
        assertTrue(audio.tempo > 0, "Le tempo doit être supérieur à 0");
    }

    /**
     * Tests setting the volume within valid bounds.
     */

    @Test
    void testSetVolumeWithinBounds() {
        audio.setVolume(0.5);
        assertEquals(0.5, audio.volume, 1e-6, "Le volume doit être défini correctement");

        audio.setVolume(-1);
        assertEquals(0.0, audio.volume, 1e-6, "Le volume ne doit pas descendre en dessous de 0");

        audio.setVolume(2);
        assertEquals(1.0, audio.volume, 1e-6, "Le volume ne doit pas dépasser 1");
    }

    /**
     * Tests setting the waveform type.
     */

    @Test
    void testSetWaveform() {
        audio.setWaveform("triangle");
        assertEquals("triangle", audio.waveform, "La forme d'onde doit être correctement définie");
    }

    /**
     * Tests that synthesizing generates audio samples.
     */

    @Test
    void testSynthesizeGeneratesSamples() {
        audio.synthesize();
        double[] samples = audio.getSamples();
        assertNotNull(samples, "Les samples ne doivent pas être null après synthèse");
        assertTrue(samples.length > 0, "Les samples doivent contenir des données si des notes sont présentes");
    }

    /**
     * Tests that getSamples returns an empty array before synthesis.
     */

    @Test
    void testGetSamplesBeforeSynthesis() throws Exception {
        Audio newAudio = new Audio(testXmlPath, synthesizer);
        double[] samples = newAudio.getSamples();
        assertNotNull(samples, "getSamples() doit toujours retourner un tableau non null");
        assertEquals(0, samples.length, "Avant synthèse, le tableau de samples doit être vide");
    }

    /**
     * Tests behavior with a minimal valid MusicXML file containing no notes.
     */

    @Test
    void testEmptyNotesFile() throws Exception {

        File emptyXml = File.createTempFile("empty", ".xml");
        emptyXml.deleteOnExit();
        try (FileWriter writer = new FileWriter(emptyXml)) {
            writer.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?><score-partwise version=\"3.1\"></score-partwise>");
        }

        Audio emptyAudio = new Audio(emptyXml.getAbsolutePath(), synthesizer);
        emptyAudio.synthesize();
        assertNotNull(emptyAudio.getSamples(), "Les samples doivent être non null même si le fichier est vide");
        assertEquals(0, emptyAudio.getSamples().length, "Si aucune note, le tableau de samples doit être vide");
    }
}

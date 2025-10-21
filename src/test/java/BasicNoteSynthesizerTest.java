import fr.univartois.butinfo.lensymphony.notes.*;
import fr.univartois.butinfo.lensymphony.synthesizer.BasicNoteSynthesizer;
import fr.univartois.butinfo.lensymphony.synthesizer.NoteSynthesizer;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


import static org.junit.jupiter.api.Assertions.*;


/**
 * Unit tests for the {@link BasicNoteSynthesizer} class.
 * <p>
 * These tests cover both normal and error cases for the synthesize() method,
 * including handling of null notes, invalid tempo, invalid volume,
 * silence notes, and proper sine wave generation for regular notes.
 */
class BasicNoteSynthesizerTest {
    /**
     * Sets up a new BasicNoteSynthesizer instance before each test.
     */
    private BasicNoteSynthesizer synthesizer;
    /**
     * Tests that synthesize() throws an IllegalArgumentException when the note is null.
     */
    @BeforeEach
    void setUp() {
        synthesizer = new BasicNoteSynthesizer();
    }


    /**
     * Tests that synthesize() throws an IllegalArgumentException when the note is null.
     */
    // --- Cas d'erreurs ---
    @Test
    void testSynthesize_NullNote_ShouldThrowException() {
        assertThrows(IllegalArgumentException.class, () ->
                synthesizer.synthesize(null, 120, 0.5)
        );
    }


    /**
     * Tests that synthesize() throws an IllegalArgumentException when the tempo is invalid (<= 0).
     */
    @Test
    void testSynthesize_InvalidTempo_ShouldThrowException() {
        Note note = new NoteImpl(NotePitch.of(PitchClass.A, 4), NoteValue.QUARTER, 0.8);
        assertThrows(IllegalArgumentException.class, () ->
                synthesizer.synthesize(note, 0, 0.5)
        );
    }
    /**
     * Tests that synthesize() throws an IllegalArgumentException when the volume is out of the range [0.0, 1.0].
     */
    @Test
    void testSynthesize_InvalidVolume_ShouldThrowException() {
        Note note = new NoteImpl(NotePitch.of(PitchClass.A, 4), NoteValue.QUARTER, 0.8);


        assertThrows(IllegalArgumentException.class, () ->
                synthesizer.synthesize(note, 120, -0.1)
        );


        assertThrows(IllegalArgumentException.class, () ->
                synthesizer.synthesize(note, 120, 1.5)
        );
    }
    /**
     * Tests that synthesizing a silence note (frequency 0.0) returns an array of zeros.
     */
    // --- Cas normaux ---
    @Test
    void testSynthesize_Silence_ShouldReturnZeros() {
        // On crée une "note" avec une fréquence 0 (silence simulé)
        Note silence = new Note() {
            @Override public void setStartTime(double seconds){


            }


            @Override public double getStartTime(int tempo){
                return 0;
            }


            @Override
            public void setFermata(boolean fermata) {
            }


            @Override
            public boolean hasFermata() {
                return false;
            }


            @Override
            public void setNumHarmonics(int n) {


            }


            @Override
            public int getNumHarmonics() {
                return 0;
            }


            @Override public NotePitch getPitch() { return null; }
            @Override public NoteValue getValue() { return NoteValue.QUARTER; }
            @Override public double getFrequency() { return 0.0; }
            @Override public int getDuration(int tempo) { return NoteValue.QUARTER.duration(tempo); }
        };


        double[] samples = synthesizer.synthesize(silence, 120, 0.5);


        assertEquals((int) (silence.getDuration(120) * NoteSynthesizer.SAMPLE_RATE / 1000.0), samples.length);
        assertTrue(allZeros(samples), "All samples should be zero for a silence");
    }
    /**
     * Tests that synthesizing a regular note generates a sine wave with the correct length
     * and sample values within the expected range [-1, 1].
     */
    @Test
    void testSynthesize_Note_ShouldGenerateSineWave() {
        Note note = new NoteImpl(NotePitch.of(PitchClass.A, 4), NoteValue.QUARTER, 0.8);


        double[] samples = synthesizer.synthesize(note, 120, 1.0);


        int expectedLength = (int) (note.getDuration(120) * NoteSynthesizer.SAMPLE_RATE / 1000.0);
        assertEquals(expectedLength, samples.length, "Sample length should match duration");


        assertFalse(allZeros(samples), "Generated samples should not all be zero");
        assertTrue(samples[0] >= -1.0 && samples[0] <= 1.0, "Samples should be within [-1, 1]");
    }
    /**
     * Utility method to check if all elements of a double array are effectively zero.
     *
     * @param array The array to check.
     * @return true if all elements are approximately zero, false otherwise.
     */
    // --- Méthode utilitaire ---
    private boolean allZeros(double[] array) {
        for (double v : array) {
            if (Math.abs(v) > 1e-9) {
                return false;
            }
        }
        return true;
    }
}

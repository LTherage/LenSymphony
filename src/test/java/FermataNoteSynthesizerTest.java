import fr.univartois.butinfo.lensymphony.synthesizer.*;

import fr.univartois.butinfo.lensymphony.notes.PitchClass;
import fr.univartois.butinfo.lensymphony.notes.NoteImpl;
import fr.univartois.butinfo.lensymphony.notes.NotePitch;
import fr.univartois.butinfo.lensymphony.notes.NoteValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
/**
 * Unit tests for the {@link FermataNoteSynthesizer} class.
 * <p>
 * These tests verify that the fermata decorator correctly extends the duration
 * of a note and sustains the last sample value for the extended portion.
 */
public class FermataNoteSynthesizerTest {

    /**
     * Tests that the fermata decorator correctly extends the duration of a note
     */
    @Test
    void testFermataExtendsNoteDuration() {
        SimpleNoteSynthesizer baseSynth = new SimpleNoteSynthesizer(3);
        FermataNoteSynthesizer fermataSynth = new FermataNoteSynthesizer(baseSynth, 0.5);

        NotePitch testPitch = NotePitch.of(PitchClass.C, 4);
        NoteValue testValue = NoteValue.QUARTER;
        double volume = 0.8;
        NoteImpl note = new NoteImpl(testPitch, testValue, volume);

        double[] samples = fermataSynth.synthesize(note, 120, volume);

        double baseDurationSeconds = 60.0 / 120 * note.getDuration(120);
        double extendedDurationSeconds = baseDurationSeconds * 1.5; // +50%
        int expectedLength = (int) (SimpleNoteSynthesizer.SAMPLE_RATE * extendedDurationSeconds);


        assertEquals(expectedLength, samples.length, "Erreur : longueur des échantillons incorrecte");


        double lastOriginalSample = baseSynth.synthesize(note, 120, volume)[baseSynth.synthesize(note, 120, volume).length - 1];

        for (int i = baseSynth.synthesize(note, 120, volume).length; i < samples.length; i++) {
            assertEquals(lastOriginalSample, samples[i], 1e-9, "Erreur : sustain incorrect à l'indice " + i);
        }
    }
}

import fr.univartois.butinfo.lensymphony.synthesizer.BasicNoteSynthesizer;
import fr.univartois.butinfo.lensymphony.synthesizer.NoteSynthesizer;
import fr.univartois.butinfo.lensymphony.synthesizer.SimpleMusicSynthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;
import fr.univartois.butinfo.lensymphony.notes.NoteImpl;
import fr.univartois.butinfo.lensymphony.notes.NotePitch;
import fr.univartois.butinfo.lensymphony.notes.NoteValue;
import fr.univartois.butinfo.lensymphony.notes.PitchClass;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.List;
/**
 * Unit tests for the {@link SimpleMusicSynthesizer} class.
 * <p>
 * These tests verify that the synthesizer correctly processes a sequence
 * of multiple notes, synthesizes them into a single audio sample array,
 * and produces an array of the expected length.
 */

class SimpleMusicSynthesizerTest {

    /**
     * Tests that synthesize() correctly generates a sample array for a sequence of notes.
     */
    @Test
    void testSynthesize_MultipleNotes() {
        NoteImpl note1 = new NoteImpl(NotePitch.of(PitchClass.A, 4), NoteValue.QUARTER, 0.8);
        NoteImpl note2 = new NoteImpl(NotePitch.of(PitchClass.C, 5), NoteValue.QUARTER, 0.8);

        List<Note> notes = Arrays.asList(note1, note2);
        SimpleMusicSynthesizer musicSynth = new SimpleMusicSynthesizer(120, notes, new BasicNoteSynthesizer());

        musicSynth.synthesize();
        double[] samples = musicSynth.getSamples();

        assertNotNull(samples);
        assertTrue(samples.length > 0);

        int expectedLength = (int)(note1.getDuration(120)* NoteSynthesizer.SAMPLE_RATE/1000.0)
                + (int)(note2.getDuration(120)*NoteSynthesizer.SAMPLE_RATE/1000.0);
        assertEquals(expectedLength, samples.length);
    }
}

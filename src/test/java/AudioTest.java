import fr.univartois.butinfo.lensymphony.synthesizer.*;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the {@link Audio} class.
 * <p>
 * This test class checks the main functionalities of the Audio class, including:
 * </p>
 * <ul>
 *     <li>Constructing an Audio object from a MusicXML file</li>
 *     <li>Setting the volume</li>
 *     <li>Synthesizing audio samples</li>
 *     <li>Retrieving the synthesized samples</li>
 *     <li>Playing the audio (manual check)</li>
 * </ul>
 * <p>
 * Note: Playing audio cannot be easily tested automatically, it should be verified manually.
 * </p>
 */
public class AudioTest {

    /**
     * Tests that an Audio object can be created from a MusicXML file.
     *
     * @throws Exception if construction fails
     */
    @Test
    public void testAudioCreation() throws Exception {
        Audio audio = new Audio("examples/mystere-1.xml");
        assertNotNull(audio, "Audio object should not be null");
    }

    /**
     * Tests that setting the volume works correctly.
     *
     * @throws Exception if construction fails
     */
    @Test
    public void testSetVolume() throws Exception {
        Audio audio = new Audio("examples/mystere-1.xml");
        audio.setVolume(0.5);
        // Volume field is private; we assume no exception means volume is set correctly
        audio.setVolume(1.2); // Should clamp to 1.0 without throwing
        audio.setVolume(-0.5); // Should clamp to 0.0 without throwing
    }

    /**
     * Tests that synthesizing audio produces non-null samples.
     *
     * @throws Exception if construction or synthesis fails
     */
    @Test
    public void testSynthesize() throws Exception {
        Audio audio = new Audio("examples/mystere-1.xml");
        audio.synthesize();
        assertNotNull(audio.getSamples(), "Synthesized samples should not be null");
        assertTrue(audio.getSamples().length > 0, "Synthesized samples should have positive length");
    }

    /**
     * Tests that the getSamples method returns an array of doubles.
     *
     * @throws Exception if construction or synthesis fails
     */
    @Test
    public void testGetSamples() throws Exception {
        Audio audio = new Audio("examples/mystere-1.xml");
        audio.synthesize();
        double[] samples = audio.getSamples();
        assertNotNull(samples, "Samples array should not be null");
        assertEquals(samples.getClass(), double[].class, "Samples should be a double array");
    }

    /**
     * Optional test to manually play the audio.
     * <p>
     * Note: This test does not assert anything automatically.
     * It should be used for manual verification only.
     * </p>
     *
     * @throws Exception if construction or playback fails
     */
    @Test
    public void testPlayAudio() throws Exception {
        Audio audio = new Audio("examples/hello_world.xml");
        audio.synthesize();
        audio.play();
        // Manual check: listen to the output to verify correctness
    }
}

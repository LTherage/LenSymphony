import  fr.univartois.butinfo.lensymphony.synthesizer.*;


import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;


/**
 * Simple unit tests for the {@link CompositeMusicSynthesizer} class.
 * <p>
 * These tests verify that the composite synthesizer correctly combines samples
 * from multiple child synthesizers, handles different sample lengths,
 * and returns an empty array when no synthesizers are present.
 */

public class CompositeMusicSynthesizerTest {


    @Test
    void testGetSamplesWithTwoSynthesizers() {
        CompositeMusicSynthesizer composite = new CompositeMusicSynthesizer();




        MusicSynthesizer synth1 = new MusicSynthesizer() {
            @Override
            public void synthesize() { }


            @Override
            public double[] getSamples() {
                return new double[]{1.0, 1.0, 1.0};
            }
        };


        MusicSynthesizer synth2 = new MusicSynthesizer() {
            @Override
            public void synthesize() { }


            @Override
            public double[] getSamples() {
                return new double[]{3.0, 3.0, 3.0};
            }
        };


        composite.addSynthesizer(synth1);
        composite.addSynthesizer(synth2);


        double[] mixed = composite.getSamples();


        assertEquals(3, mixed.length);
        assertArrayEquals(new double[]{2.0, 2.0, 2.0}, mixed, 1e-9);
    }


    @Test
    void testHandlesDifferentSampleLengths() {
        CompositeMusicSynthesizer composite = new CompositeMusicSynthesizer();


        MusicSynthesizer synth1 = new MusicSynthesizer() {
            @Override
            public void synthesize() { }


            @Override
            public double[] getSamples() {
                return new double[]{1.0, 1.0};
            }
        };


        MusicSynthesizer synth2 = new MusicSynthesizer() {
            @Override
            public void synthesize() { }


            @Override
            public double[] getSamples() {
                return new double[]{2.0, 2.0, 2.0, 2.0};
            }
        };


        composite.addSynthesizer(synth1);
        composite.addSynthesizer(synth2);


        double[] mixed = composite.getSamples();


        assertEquals(4, mixed.length);
        assertEquals(1.5, mixed[0], 1e-9);
        assertEquals(1.5, mixed[1], 1e-9);
        assertEquals(1.0, mixed[2], 1e-9);
        assertEquals(1.0, mixed[3], 1e-9);
    }


    @Test
    void testEmptyCompositeReturnsEmptyArray() {
        CompositeMusicSynthesizer composite = new CompositeMusicSynthesizer();
        double[] samples = composite.getSamples();
        assertNotNull(samples);
        assertEquals(0, samples.length);
    }
}

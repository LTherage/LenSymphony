package fr.univartois.butinfo.lensymphony.notes;

import fr.univartois.butinfo.lensymphony.synthesizer.*;

/**
 * Available instruments in LenSymphony with decorators for realistic sound.
 * <p>
 * Each instrument combines various synthesis decorators such as ADSR envelopes,
 * vibrato, harmonics, and noise to emulate realistic timbres.
 */
public enum Instrument {

    PIANO(
            new ADSRDecorator(
                    new HarmonicNoteSynthesizer(
                            new SimpleNoteSynthesizer(2),
                            20
                    ),
                    0.05, 0.04, 0.85, 0.25
            )
    ),

    FLUTE(
            new NoiseNoteSynthesizer(
                    new VibratoNoteSynthesizer(
                            new ADSRDecorator(
                                    new SimpleNoteSynthesizer(0),
                                    0.03, 0.2, 0.85, 0.4
                            ),
                            0.003, 5.5
                    ),
                    0.00052
            )
    ),

    SAXOPHONE(
            new NoiseNoteSynthesizer(
                    new VibratoNoteSynthesizer(
                            new ADSRDecorator(
                                    new SimpleNoteSynthesizer(0),
                                    0.02, 0.25, 0.85, 0.4
                            ),
                            0.006, 6.0
                    ),
                    0.0003
            )
    ),

    VIOLIN(
            new NoiseNoteSynthesizer(
                    new VibratoNoteSynthesizer(
                            new ADSRDecorator(
                                    new ComplexHarmonicSynthesizer(
                                            new SimpleNoteSynthesizer(0),
                                            20,
                                            i -> i * 0.98,
                                            (i, t) -> Math.pow(1.0 / i, 0.6) * Math.exp(-t * 2.0)
                                    ),
                                    0.02, 0.23, 0.85, 0.29
                            ),
                            0.008, 6.0
                    ),
                    0.003
            )
    ),

    GUITAR(
            new ADSRDecorator(
                    new HarmonicNoteSynthesizer(
                            new SimpleNoteSynthesizer(0),
                            18
                    ),
                    0.003, 0.05, 0.7, 0.25
            )
    ),

    TRUMPET(
            new ADSRDecorator(
                    new HarmonicNoteSynthesizer(
                            new SimpleNoteSynthesizer(0),
                            15
                    ),
                    0.015, 0.08, 0.82, 0.12
            )
    ),

    CLARINETTE(
            new NoiseNoteSynthesizer(
                    new VibratoNoteSynthesizer(
                            new ADSRDecorator(
                                    new HarmonicNoteSynthesizer(
                                            new SimpleNoteSynthesizer(0),
                                            20
                                    ),
                                    0.01, 0.12, 0.85, 0.2
                            ),
                            0.004, 5.0
                    ),
                    0.008
            )
    ),

    CELLO(
            new NoiseNoteSynthesizer(
                    new VibratoNoteSynthesizer(
                            new ADSRDecorator(
                                    new ComplexHarmonicSynthesizer(
                                            new SimpleNoteSynthesizer(0),
                                            20,
                                            i -> i * 1.08,
                                            (i, t) -> Math.pow(1.0 / i, 0.6) * Math.exp(-t * 2.5)
                                    ),
                                    0.02, 0.1, 0.88, 0.35
                            ),
                            0.002, 3.5
                    ),
                    0.002
            )
    ),

    DRUM_BASS(
            BassDrumSynthesizer.getInstance()
    ),

    CYMBAL(
            CymbalSynthesizer.getInstance()
    ),

    SNARE(
            SnareSynthesizer.getInstance()
    ),

    KETTLE_DRUM(
            KettleDrumSynthesizer.getInstance()
    ),

    TRIANGLE(
            TriangleSynthesizer.getInstance()
    ),

    XYLOPHONE(
            XylophoneSynthesizer.getInstance()
    );

    /** The synthesizer used by this instrument */
    private final NoteSynthesizer synthesizer;

    Instrument(NoteSynthesizer synthesizer) {
        if (synthesizer == null)
            throw new IllegalArgumentException("Synthesizer must not be null");
        this.synthesizer = synthesizer;
    }

    /**
     * Returns the synthesizer associated with this instrument.
     *
     * @return NoteSynthesizer for this instrument
     */
    public NoteSynthesizer getSynthesizer() {
        return synthesizer;
    }

    @Override
    public String toString() {
        String name = name().toLowerCase();
        return name.substring(0, 1).toUpperCase() + name.substring(1);
    }

    public static Instrument fromName(String name) {
        if (name == null) return PIANO;

        return switch (name.toLowerCase()) {
            case "violin", "vln" -> VIOLIN;
            case "viola", "vla" -> VIOLIN;
            case "violoncello", "cello", "vc" -> CELLO;
            case "contrabass", "double bass", "bass" -> CELLO;
            case "flute" -> FLUTE;
            case "piano" -> PIANO;
            case "guitar" -> GUITAR;
            case "trumpet" -> TRUMPET;
            case "saxophone" -> SAXOPHONE;
            case "clarinet" -> CLARINETTE;
            default -> PIANO;
        };
    }
}

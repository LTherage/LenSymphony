package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.synthesizer.NoteSynthesizer;
import fr.univartois.butinfo.lensymphony.notes.Note;

/**
 * An advanced synthesizer that produces a realistic transverse flute sound.
 * It implements precise acoustic characteristics including formants, expressive vibrato,
 * spectral air noise, and realistic frequency response.
 * <p>
 * This synthesizer models:
 * - Harmonic profiles based on real acoustic measurements
 * - Expressive vibrato and micro-variations in sustain
 * - Spectral air noise for breathiness
 * - Advanced ADSR envelope with Bezier curves
 * - Soft compression to prevent distortion
 * - Final fade-out for natural note endings
 *
 * @author Romain
 * @version 1.0.0
 */
public class FluteSynthesizer implements NoteSynthesizer {

    private final FluteParameters parameters;

    /**
     * Creates a new FluteSynthesizer instance with default parameters.
     */
    public FluteSynthesizer() {
        this.parameters = new FluteParameters();
    }

    /**
     * Creates a new FluteSynthesizer instance with custom parameters.
     *
     * @param vibratoDepth     Depth of vibrato modulation
     * @param vibratoRate      Vibrato rate in Hz
     * @param airNoiseFactor   Strength of air noise component
     * @param brightness       Brightness factor of the sound
     * @param attackTime       Attack duration in seconds
     * @param decayTime        Decay duration in seconds
     * @param sustainLevel     Sustain amplitude level (0-1)
     * @param releaseTime      Release duration in seconds
     * @param formantFrequency Main formant frequency for flute timbre
     */
    public FluteSynthesizer(double vibratoDepth, double vibratoRate, double airNoiseFactor,
                            double brightness, double attackTime, double decayTime,
                            double sustainLevel, double releaseTime, double formantFrequency) {
        this.parameters = new FluteParameters(vibratoDepth, vibratoRate, airNoiseFactor,
                brightness, attackTime, decayTime, sustainLevel,
                releaseTime, formantFrequency);
    }

    @Override
    public double[] synthesize(Note note, int tempo, double volume) {
        double frequency = note.getFrequency();
        double duration = note.getDuration(tempo) / 1000.0;

        int numSamples = (int) (duration * SAMPLE_RATE);
        double[] samples = new double[numSamples];

        HarmonicProfile profile = new HarmonicProfile(frequency);

        AirNoiseGenerator airNoise = new AirNoiseGenerator(parameters.airNoiseFactor);

        ExpressionController expression = new ExpressionController(parameters, duration);

        for (int i = 0; i < numSamples; i++) {
            double time = (double) i / SAMPLE_RATE;
            double sample = 0.0;

            ExpressionController.ExpressionData exprData = expression.calculate(time, frequency);

            for (int harmonic = 0; harmonic < profile.getHarmonicCount(); harmonic++) {
                HarmonicProfile.HarmonicData harmonicData = profile.getHarmonicData(harmonic);

                double harmonicFreq = harmonicData.frequency * (1 + exprData.vibrato);

                double harmonicAmp = harmonicData.amplitude *
                        exprData.harmonicEnvelope[harmonic] *
                        calculateFormantResponse(harmonicData.frequency);

                double waveRatio = calculateWaveRatio(harmonic, frequency);
                double harmonicValue = generateComplexWave(harmonicFreq, time, waveRatio);

                sample += harmonicAmp * harmonicValue;
            }

            double envelope = calculateAdvancedEnvelope(time, duration, exprData);

            double spectralNoise = airNoise.generate(time, frequency) * envelope;

            samples[i] = applySoftCompression((sample * envelope + spectralNoise) * 3*volume * exprData.overallAmplitude);

            if (i > 1) {
                samples[i] = 0.7 * samples[i] + 0.2 * samples[i-1] + 0.1 * samples[i-2];
            }
        }

        applyFinalFadeOut(samples, duration);

        return samples;
    }


    private double calculateFormantResponse(double frequency) {
        // Formant principal autour de 2000-3000 Hz caractéristique des flûtes
        double formant1 = gaussianResponse(frequency, parameters.formantFrequency, 300);
        // Formant secondaire autour de 5000 Hz pour la brillance
        double formant2 = gaussianResponse(frequency, 5000, 500);

        return Math.max(formant1, formant2 * 0.3);
    }

    private double gaussianResponse(double freq, double center, double width) {
        double x = (freq - center) / width;
        return Math.exp(-x * x);
    }


    private double calculateWaveRatio(int harmonic, double fundamentalFreq) {
        // Les harmoniques basses sont plus sinusoïdales, les hautes plus riches
        double baseRatio = 0.7 - (harmonic * 0.05);
        // Ajustement selon la hauteur de note
        double pitchAdjust = (fundamentalFreq > 1000) ? 0.1 : 0.0;
        return Math.max(0.3, Math.min(0.9, baseRatio + pitchAdjust));
    }


    private double generateComplexWave(double frequency, double time, double sinRatio) {
        double phase = 2 * Math.PI * frequency * time;

        double sinWave = Math.sin(phase);
        double triWave = triangleWave(phase);
        double sawWave = sawtoothWave(phase) * 0.2; // Composante mineure

        return sinWave * sinRatio + triWave * (0.8 - sinRatio) + sawWave * 0.2;
    }


    private double calculateAdvancedEnvelope(double time, double duration,
                                             ExpressionController.ExpressionData exprData) {
        double attackTime = parameters.attackTime;
        double decayTime = parameters.decayTime;
        double sustainLevel = parameters.sustainLevel;
        double releaseTime = parameters.releaseTime;

        if (time < attackTime) {
            return bezierCurve(time / attackTime, 0.0, 0.8, 1.0, 1.0);
        } else if (time < attackTime + decayTime) {
            double decayProgress = (time - attackTime) / decayTime;
            return bezierCurve(decayProgress, 1.0, sustainLevel + 0.2, sustainLevel, sustainLevel);
        } else if (time < duration - releaseTime) {
            return sustainLevel * exprData.sustainVariation;
        } else {
            double releaseProgress = (time - (duration - releaseTime)) / releaseTime;
            double releaseCurve = bezierCurve(releaseProgress, sustainLevel, sustainLevel * 0.5, 0.0, 0.0);
            return releaseCurve * exprData.sustainVariation;
        }
    }

    private double bezierCurve(double t, double p0, double p1, double p2, double p3) {
        double u = 1 - t;
        return u*u*u*p0 + 3*u*u*t*p1 + 3*u*t*t*p2 + t*t*t*p3;
    }

    private double applySoftCompression(double sample) {
        double threshold = 0.8;
        if (Math.abs(sample) > threshold) {
            double over = Math.abs(sample) - threshold;
            return Math.signum(sample) * (threshold + over * 0.5);
        }
        return sample;
    }

    private void applyFinalFadeOut(double[] samples, double duration) {
        int fadeSamples = (int) (SAMPLE_RATE * 0.01);
        int startFade = samples.length - fadeSamples;

        for (int i = Math.max(0, startFade); i < samples.length; i++) {
            double fade = 1.0 - (double)(i - startFade) / fadeSamples;
            samples[i] *= fade * fade;
        }
    }

    private double triangleWave(double phase) {
        return 2 * Math.abs(2 * (phase / (2 * Math.PI) - Math.floor(phase / (2 * Math.PI) + 0.5))) - 1;
    }

    private double sawtoothWave(double phase) {
        return 2 * (phase / (2 * Math.PI) - Math.floor(phase / (2 * Math.PI) + 0.5));
    }

    /**
     * The type Flute parameters.
     */
    public static class FluteParameters {
        /**
         * The Vibrato depth.
         */
        public final double vibratoDepth;
        /**
         * The Vibrato rate.
         */
        public final double vibratoRate;
        /**
         * The Air noise factor.
         */
        public final double airNoiseFactor;
        /**
         * The Brightness.
         */
        public final double brightness;
        /**
         * The Attack time.
         */
        public final double attackTime;
        /**
         * The Decay time.
         */
        public final double decayTime;
        /**
         * The Sustain level.
         */
        public final double sustainLevel;
        /**
         * The Release time.
         */
        public final double releaseTime;
        /**
         * The Formant frequency.
         */
        public final double formantFrequency;

        /**
         * Instantiates a new Flute parameters.
         */
        public FluteParameters() {
            this(0.0015, 5.0, 0.025, 0.7, 0.03, 0.1, 0.82, 0.18, 2500);
        }

        /**
         * Instantiates a new Flute parameters.
         *
         * @param vibratoDepth     the vibrato depth
         * @param vibratoRate      the vibrato rate
         * @param airNoiseFactor   the air noise factor
         * @param brightness       the brightness
         * @param attackTime       the attack time
         * @param decayTime        the decay time
         * @param sustainLevel     the sustain level
         * @param releaseTime      the release time
         * @param formantFrequency the formant frequency
         */
        public FluteParameters(double vibratoDepth, double vibratoRate, double airNoiseFactor,
                               double brightness, double attackTime, double decayTime,
                               double sustainLevel, double releaseTime, double formantFrequency) {
            this.vibratoDepth = vibratoDepth;
            this.vibratoRate = vibratoRate;
            this.airNoiseFactor = airNoiseFactor;
            this.brightness = brightness;
            this.attackTime = attackTime;
            this.decayTime = decayTime;
            this.sustainLevel = sustainLevel;
            this.releaseTime = releaseTime;
            this.formantFrequency = formantFrequency;
        }
    }

    private static class HarmonicProfile {
        private final HarmonicData[] harmonics;

        /**
         * Instantiates a new Harmonic profile.
         *
         * @param fundamentalFreq the fundamental freq
         */
        public HarmonicProfile(double fundamentalFreq) {
            this.harmonics = createRealisticHarmonics(fundamentalFreq);
        }

        /**
         * Gets harmonic count.
         *
         * @return the harmonic count
         */
        public int getHarmonicCount() {
            return harmonics.length;
        }

        /**
         * Gets harmonic data.
         *
         * @param index the index
         * @return the harmonic data
         */
        public HarmonicData getHarmonicData(int index) {
            return harmonics[index];
        }

        private HarmonicData[] createRealisticHarmonics(double fundamental) {
            int harmonicCount = Math.min(12, (int)(20000 / fundamental)); // Limite à 20kHz

            HarmonicData[] result = new HarmonicData[harmonicCount];
            for (int i = 0; i < harmonicCount; i++) {
                double freq = fundamental * (i + 1);
                double amplitude = calculateRealisticAmplitude(i, fundamental);
                result[i] = new HarmonicData(freq, amplitude);
            }
            return result;
        }

        private double calculateRealisticAmplitude(int harmonicIndex, double fundamental) {
            double[] baseAmplitudes = {1.0, 0.9, 0.8, 0.7, 0.6, 0.5, 0.4, 0.3, 0.25, 0.2, 0.15, 0.1};
            double amp = (harmonicIndex < baseAmplitudes.length) ?
                    baseAmplitudes[harmonicIndex] :
                    1.0 / (harmonicIndex + 1);

            if (fundamental > 800) {
                amp *= Math.pow(0.95, harmonicIndex);
            }

            return amp;
        }

        /**
         * The type Harmonic data.
         */
        public static class HarmonicData {
            /**
             * The Frequency.
             */
            public final double frequency;
            /**
             * The Amplitude.
             */
            public final double amplitude;

            /**
             * Instantiates a new Harmonic data.
             *
             * @param frequency the frequency
             * @param amplitude the amplitude
             */
            public HarmonicData(double frequency, double amplitude) {
                this.frequency = frequency;
                this.amplitude = amplitude;
            }
        }
    }

    private static class AirNoiseGenerator {
        private final double noiseFactor;
        private double phase;

        /**
         * Instantiates a new Air noise generator.
         *
         * @param noiseFactor the noise factor
         */
        public AirNoiseGenerator(double noiseFactor) {
            this.noiseFactor = noiseFactor;
            this.phase = Math.random() * 2 * Math.PI;
        }

        /**
         * Generate double.
         *
         * @param time      the time
         * @param frequency the frequency
         * @return the double
         */
        public double generate(double time, double frequency) {
            double noise = (Math.random() * 2 - 1) * 0.5;

            phase += 2 * Math.PI * 80 * (1.0 / SAMPLE_RATE);
            double breath = Math.sin(phase) * 0.3;

            return (noise + breath) * noiseFactor * (0.3 + 0.7 * (frequency / 1000));
        }
    }

    private static class ExpressionController {
        private final FluteParameters params;
        private final double duration;
        private double vibratoPhase;

        /**
         * Instantiates a new Expression controller.
         *
         * @param params   the params
         * @param duration the duration
         */
        public ExpressionController(FluteParameters params, double duration) {
            this.params = params;
            this.duration = duration;
            this.vibratoPhase = Math.random() * 2 * Math.PI;
        }

        /**
         * Calculate expression data.
         *
         * @param time      the time
         * @param frequency the frequency
         * @return the expression data
         */
        public ExpressionData calculate(double time, double frequency) {
            ExpressionData data = new ExpressionData();

            data.vibrato = calculateExpressiveVibrato(time, frequency);

            data.harmonicEnvelope = calculateHarmonicEnvelope(time);

            data.sustainVariation = calculateSustainVariation(time);

            data.overallAmplitude = calculateOverallAmplitude(time, frequency);

            return data;
        }

        private double calculateExpressiveVibrato(double time, double frequency) {
            double vibratoStart = 0.15;
            if (time < vibratoStart) return 0.0;

            double intensity = Math.min(1.0, (time - vibratoStart) / 0.4);

            double actualVibratoRate = params.vibratoRate * (0.9 + 0.2 * Math.sin(time * 0.3));

            vibratoPhase += 2 * Math.PI * actualVibratoRate / SAMPLE_RATE;
            return Math.sin(vibratoPhase) * params.vibratoDepth * intensity;
        }

        private double[] calculateHarmonicEnvelope(double time) {
            double[] envelope = new double[12];
            for (int i = 0; i < envelope.length; i++) {
                double harmonicDevelopment = 1.0 - Math.exp(-time * (i + 1) * 2);
                envelope[i] = harmonicDevelopment;
            }
            return envelope;
        }

        private double calculateSustainVariation(double time) {
            double variation = 0.95 + 0.1 * Math.sin(time * 8) * Math.sin(time * 3.7);
            return Math.max(0.9, Math.min(1.1, variation));
        }

        private double calculateOverallAmplitude(double time, double frequency) {
            double expression = 0.98 + 0.04 * Math.sin(time * 2.5);
            return expression;
        }

        /**
         * The type Expression data.
         */
        public static class ExpressionData {
            /**
             * The Vibrato.
             */
            public double vibrato;
            /**
             * The Harmonic envelope.
             */
            public double[] harmonicEnvelope;
            /**
             * The Sustain variation.
             */
            public double sustainVariation;
            /**
             * The Overall amplitude.
             */
            public double overallAmplitude;
        }
    }
}
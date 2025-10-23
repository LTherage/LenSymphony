package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;

/**
 * Synthétiseur simulant le son d'un xylophone.
 * Le son est composé de plusieurs harmoniques avec une enveloppe exponentielle.
 */
public class XylophoneSynthesizer implements NoteSynthesizer {

    private static XylophoneSynthesizer instance;

    private XylophoneSynthesizer() {}

    public static synchronized XylophoneSynthesizer getInstance() {
        if (instance == null) {
            instance = new XylophoneSynthesizer();
        }
        return instance;
    }

    @Override
    public double[] synthesize(Note note, int tempo, double volume) {
        double duration = note.getDuration(tempo)  / 1000.0;
        int nSamples = (int) (SAMPLE_RATE * duration);
        double[] samples = new double[nSamples];

        double f = note.getFrequency();
        int nHarmonics = Math.max(1, note.getNumHarmonics()); // au moins 1 harmonique

        for (int j = 0; j < nSamples; j++) {
            double t = j / (double) SAMPLE_RATE;
            double env = Math.exp(-3 * t); // enveloppe exponentielle
            double sum = 0;

            for (int i = 1; i <= nHarmonics; i++) {
                sum += Math.sin(2 * Math.PI * 2 * i * f * t) * Math.exp(-(2 * i + 1));
            }

            samples[j] = volume * env * sum / nHarmonics;
        }

        return samples;
    }
}

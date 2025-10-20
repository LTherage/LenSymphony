package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;

/**
 * Implémentation basique d'un synthétiseur de notes utilisant des ondes sinusoïdales.
 */
public final class BasicNoteSynthesizer implements NoteSynthesizer {

    @Override
    public double[] synthesize(Note note, int tempo, double volume) {
        // Validation des paramètres d'entrée
        if (note == null) {
            throw new IllegalArgumentException("Note cannot be null");
        }
        if (tempo <= 0) {
            throw new IllegalArgumentException("Tempo must be positive");
        }
        if (volume < 0.0 || volume > 1.0) {
            throw new IllegalArgumentException("Volume must be between 0.0 and 1.0");
        }

        // Calcul de la durée de la note en millisecondes
        int durationMs = note.getDuration(tempo);

        // Conversion de la durée en nombre d'échantillons
        int numSamples = (int) (durationMs * SAMPLE_RATE / 1000.0);

        // Récupération de la fréquence de la note
        double frequency = note.getFrequency();

        // Si c'est un silence (fréquence 0), on retourne des échantillons à zéro
        if (frequency == 0.0) {
            return new double[numSamples];
        }

        // Génération des échantillons sinusoïdaux
        double[] samples = new double[numSamples];

        for (int i = 0; i < numSamples; i++) {
            // Calcul du temps en secondes
            double time = i / (double) SAMPLE_RATE;

            // Génération de l'onde sinusoïdale : s(t) = V * sin(2π * f * t)
            samples[i] = volume * Math.sin(2.0 * Math.PI * frequency * time);
        }

        return samples;
    }
}
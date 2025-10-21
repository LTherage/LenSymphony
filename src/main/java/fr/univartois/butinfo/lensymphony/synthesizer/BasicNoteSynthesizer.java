package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;

/**
 * Basic implementation of a {@link NoteSynthesizer} using sine waves
 * to generate audio samples for musical notes.
 */

public final class BasicNoteSynthesizer implements NoteSynthesizer {

    /**
     * Synthesizes a note by generating a sine wave corresponding to its frequency
     * and duration, taking into account the specified tempo and volume.
     *
     * @param note The note to synthesize.
     * @param tempo The tempo in beats per minute.
     * @param volume The playback volume (0.0 = silent, 1.0 = maximum).
     * @return An array of audio samples representing the synthesized note.
     * @throws IllegalArgumentException If the note is null, tempo is non-positive,
     *                                  or volume is outside the range [0.0, 1.0].
     */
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
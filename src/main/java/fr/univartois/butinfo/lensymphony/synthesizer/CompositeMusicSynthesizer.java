package fr.univartois.butinfo.lensymphony.synthesizer;

import java.util.ArrayList;
import java.util.List;

/**
 * CompositeMusicSynthesizer allows combining multiple {@link MusicSynthesizer} instances
 * in parallel. It mixes the audio samples from each child synthesizer by calculating their average.
 */
public final class CompositeMusicSynthesizer implements MusicSynthesizer {

    /**
     * La liste des synthétiseurs enfants.
     */
    private final List<MusicSynthesizer> synthesizers;

    private double[] samples;

    /**
     * Creates new CompositeMusicSynthesizer with an empty list of synthesizers.
     */
    public CompositeMusicSynthesizer() {
        this.synthesizers = new ArrayList<>();
        this.samples = new double[0];
    }


    /**
     * Creates a new CompositeMusicSynthesizer with the specified list of synthesizers.
     *
     * @param synthesizers The list of synthesizers to combine.
     */
    public CompositeMusicSynthesizer(List<MusicSynthesizer> synthesizers) {
        this.synthesizers = new ArrayList<>(synthesizers);
        this.samples = new double[0];
    }

    /**
     * Adds a synthesizer to the composition.
     *
     * @param synthesizer The synthesizer to add.
     */
    public void addSynthesizer(MusicSynthesizer synthesizer) {
        if (synthesizer != null) {
            synthesizers.add(synthesizer);
        }
    }

    /**
     * Removes a synthesizer from the composition.
     *
     * @param synthesizer The synthesizer to remove.
     */
    public void removeSynthesizer(MusicSynthesizer synthesizer) {
        synthesizers.remove(synthesizer);
    }

    /**
     * {@inheritDoc}
     * Calls the synthesize() method on each child synthesizer and combines their samples.
     */
    @Override
    public void synthesize() {
        // Synthétise chaque synthétiseur enfant
        for (MusicSynthesizer synthesizer : synthesizers) {
            synthesizer.synthesize();
        }

        // Combine les échantillons de tous les synthétiseurs
        combineSamples();
    }

    /**
     * Combines the audio samples of all child synthesizers by calculating their average.
     */
    private void combineSamples() {
        if (synthesizers.isEmpty()) {
            samples = new double[0];
            return;
        }

        // Trouve la longueur maximale parmi tous les synthétiseurs
        int maxLength = 0;
        for (MusicSynthesizer synthesizer : synthesizers) {
            double[] childSamples = synthesizer.getSamples();
            if (childSamples.length > maxLength) {
                maxLength = childSamples.length;
            }
        }

        // Initialise le tableau résultat
        samples = new double[maxLength];

        // Si un seul synthétiseur, on copie simplement ses échantillons
        if (synthesizers.size() == 1) {
            double[] childSamples = synthesizers.get(0).getSamples();
            System.arraycopy(childSamples, 0, samples, 0, childSamples.length);
            return;
        }

        // Combine les échantillons de tous les synthétiseurs
        for (int i = 0; i < maxLength; i++) {
            double sum = 0.0;
            int count = 0;

            // Additionne les échantillons à la position i de chaque synthétiseur
            for (MusicSynthesizer synthesizer : synthesizers) {
                double[] childSamples = synthesizer.getSamples();
                if (i < childSamples.length) {
                    sum += childSamples[i];
                    count++;
                }
            }

            // Calcule la moyenne (évite la division par zéro)
            if (count > 0) {
                samples[i] = sum / count;
            } else {
                samples[i] = 0.0;
            }
        }
    }

    /**
     * {@inheritDoc}
     * Returns the combined samples of all child synthesizers.
     *
     * @return A copy of the combined audio samples.
     */
    @Override
    public double[] getSamples() {
        return samples.clone(); // Retourne une copie pour éviter la modification externe
    }


    /**
     * Returns the number of child synthesizers in the composition.
     *
     * @return The number of child synthesizers.
     */
    public int getSynthesizerCount() {
        return synthesizers.size();
    }

    /**
     * Clears the list of child synthesizers and resets the samples.
     */
    public void clearSynthesizers() {
        synthesizers.clear();
        samples = new double[0];
    }
}
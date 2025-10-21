package fr.univartois.butinfo.lensymphony.synthesizer;

import java.util.ArrayList;
import java.util.List;

/**
 * CompositeMusicSynthesizer permet de combiner plusieurs synthétiseurs en parallèle.
 * Il mélange les échantillons audio de chaque synthétiseur enfant en calculant leur moyenne.
 *
 * @author ...
 * @version 0.1.0
 */
public final class CompositeMusicSynthesizer implements MusicSynthesizer {

    /**
     * La liste des synthétiseurs enfants.
     */
    private final List<MusicSynthesizer> synthesizers;

    /**
     * Les échantillons audio synthétisés.
     */
    private double[] samples;

    /**
     * Crée un nouveau CompositeMusicSynthesizer avec une liste vide de synthétiseurs.
     */
    public CompositeMusicSynthesizer() {
        this.synthesizers = new ArrayList<>();
        this.samples = new double[0];
    }

    /**
     * Crée un nouveau CompositeMusicSynthesizer avec les synthétiseurs spécifiés.
     *
     * @param synthesizers La liste des synthétiseurs à combiner.
     */
    public CompositeMusicSynthesizer(List<MusicSynthesizer> synthesizers) {
        this.synthesizers = new ArrayList<>(synthesizers);
        this.samples = new double[0];
    }

    /**
     * Ajoute un synthétiseur à la composition.
     *
     * @param synthesizer Le synthétiseur à ajouter.
     */
    public void addSynthesizer(MusicSynthesizer synthesizer) {
        if (synthesizer != null) {
            synthesizers.add(synthesizer);
        }
    }

    /**
     * Retire un synthétiseur de la composition.
     *
     * @param synthesizer Le synthétiseur à retirer.
     */
    public void removeSynthesizer(MusicSynthesizer synthesizer) {
        synthesizers.remove(synthesizer);
    }

    /**
     * {@inheritDoc}
     * Appelle la méthode synthesize() sur chaque synthétiseur enfant.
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
     * Combine les échantillons de tous les synthétiseurs enfants en calculant leur moyenne.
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
     * Retourne les échantillons combinés de tous les synthétiseurs enfants.
     */
    @Override
    public double[] getSamples() {
        return samples.clone(); // Retourne une copie pour éviter la modification externe
    }

    /**
     * Retourne le nombre de synthétiseurs enfants.
     *
     * @return Le nombre de synthétiseurs enfants.
     */
    public int getSynthesizerCount() {
        return synthesizers.size();
    }

    /**
     * Vide la liste des synthétiseurs enfants.
     */
    public void clearSynthesizers() {
        synthesizers.clear();
        samples = new double[0];
    }
}
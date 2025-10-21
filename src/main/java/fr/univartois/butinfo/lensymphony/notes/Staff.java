package fr.univartois.butinfo.lensymphony.notes;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

/**
 * Représente une portée musicale (Staff) contenant une séquence de notes
 * jouées par un instrument donné.
 *
 * Implémente Iterable<Note> pour permettre de parcourir les notes.
 *
 * @author ...
 * @version 0.1.0
 */
public class Staff implements Iterable<Note> {

    private double currentTime = 0.0; // en secondes

    /**
     * L'instrument associé à cette portée.
     */
    private final Instrument instrument;

    /**
     * La liste des notes contenues dans la portée.
     */
    private final List<Note> notes = new ArrayList<>();

    /**
     * Crée une nouvelle portée pour un instrument donné.
     *
     * @param instrument L’instrument associé (ne peut pas être null).
     */
    public Staff(Instrument instrument) {
        if (instrument == null)
            throw new IllegalArgumentException("Instrument must not be null");
        this.instrument = instrument;
    }

    /**
     * Ajoute une note à la portée.
     *
     * @param note La note à ajouter (ne peut pas être null).
     */
    public void addNote(Note note) {
        if (note == null)
            throw new IllegalArgumentException("Note must not be null");
        notes.add(note);
    }

    /**
     * Retourne l'instrument associé à la portée.
     */
    public Instrument getInstrument() {
        return instrument;
    }

    /**
     * Retourne la liste (non modifiable) des notes.
     */
    public List<Note> getNotes() {
        return List.copyOf(notes);
    }

    /**
     * Retourne le nombre de notes contenues.
     */
    public int size() {
        return notes.size();
    }

    /**
     * Implémente l’itération sur les notes.
     */
    @Override
    public Iterator<Note> iterator() {
        return notes.iterator();
    }

    @Override
    public String toString() {
        return "Staff[" + instrument + ", " + notes.size() + " notes]";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Staff)) return false;
        Staff staff = (Staff) o;
        return instrument == staff.instrument && Objects.equals(notes, staff.notes);
    }

    @Override
    public int hashCode() {
        return Objects.hash(instrument, notes);
    }
}

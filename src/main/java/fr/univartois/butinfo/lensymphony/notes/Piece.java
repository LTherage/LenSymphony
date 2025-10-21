package fr.univartois.butinfo.lensymphony.notes;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Piece implements Iterable<Staff> {

    private List<Staff> staves;
    private int tempo; // BPM

    public Piece(int tempo) {
        this.tempo = tempo;
        this.staves = new ArrayList<>();
    }

    public void addStaff(Staff staff) {
        staves.add(staff);
    }

    public int getTempo() {
        return tempo;
    }

    public void setTempo(int tempo) {
        this.tempo = tempo;
    }

    public List<Staff> getStaves() {
        return staves;
    }

    @Override
    public Iterator<Staff> iterator() {
        return staves.iterator();
    }

    public int numberOfStaves() {
        return staves.size();
    }
}

package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.*;
import fr.univartois.butinfo.lensymphony.musicxml.MusicXMLSaxParser;

import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import java.io.File;
import java.util.List;
import java.util.Map;


/**
 * Audio class for synthesizing music from a MusicXML file.
 * <p>
 * This class parses a MusicXML file using SAX, assigns a synthesizer to each part,
 * and combines all parts using a CompositeMusicSynthesizer. It provides methods
 * for synthesizing, retrieving samples, and playing the resulting audio.
 * </p>
 */

public class Audio implements MusicSynthesizer {
    private static final AbstractNoteFactory noteFactory = BasicNoteFactory.getInstance();
    private CompositeMusicSynthesizer compositeSynthesizer;
    private double volume = 0.8;

    /**
     * Constructs an Audio object from a MusicXML file.
     *
     * @param xmlPath the path to the MusicXML file
     * @throws Exception if an error occurs during parsing or synthesizer creation
     */

    public Audio(String xmlPath) throws Exception {
        // Création du parser SAX
        SAXParser saxParser = SAXParserFactory.newInstance().newSAXParser();
        MusicXMLSaxParser handler = new MusicXMLSaxParser(noteFactory);
        saxParser.parse(new File(xmlPath), handler);

        // Création du composite synthesizer
        compositeSynthesizer = new CompositeMusicSynthesizer();

        Map<String, List<Note>> parts = handler.getParts();
        Map<String, String> xmlInstruments = handler.getPartInstruments();
        int tempo = handler.getTempo();

        System.out.println("=== LOADING FILE ===");
        System.out.println("Tempo: " + tempo + " BPM");
        System.out.println("Nombre de pistes: " + parts.size());

        // Instruments par défaut
        Instrument[] defaultInstruments = {
                Instrument.TRUMPET,
                Instrument.CLARINETTE,
                Instrument.SAXOPHONE,
                Instrument.PIANO,
                Instrument.GUITAR,
                Instrument.CLARINETTE,
                Instrument.SAXOPHONE,
                Instrument.TRUMPET
        };

        int instrumentIndex = 0;
        for (Map.Entry<String, List<Note>> entry : parts.entrySet()) {
            String partId = entry.getKey();
            List<Note> notes = entry.getValue();

            Instrument instr = xmlInstruments.containsKey(partId)
                    ? Instrument.fromName(xmlInstruments.get(partId))
                    : defaultInstruments[instrumentIndex % defaultInstruments.length];

            NoteSynthesizer synth = instr.getSynthesizer();
            SimpleMusicSynthesizer partSynth = new SimpleMusicSynthesizer(tempo, notes, synth);
            compositeSynthesizer.addSynthesizer(partSynth);

            System.out.println("Part " + partId + " -> " + instr);
            instrumentIndex++;
        }
    }

    /**
     * Sets the global volume for playback.
     *
     * @param volume volume level between 0.0 (silent) and 1.0 (maximum)
     */

    public void setVolume(double volume) {
        this.volume = Math.min(Math.max(volume, 0.0), 1.0);
    }

    /**
     * Synthesizes the audio from all parts.
     */

    @Override
    public void synthesize() {
        compositeSynthesizer.synthesize();
    }

    /**
     * Returns the synthesized audio samples.
     *
     * @return an array of audio samples
     */

    @Override
    public double[] getSamples() {
        return compositeSynthesizer.getSamples();
    }


    /**
     * Main method to demonstrate Audio usage.
     *
     * @param args command line arguments (expects a MusicXML file path)
     * @throws Exception if an error occurs during parsing or playback
     */

    public static void main(String[] args) throws Exception {
        Audio audio = new Audio("examples/mystere-1.xml");
        audio.setVolume(0.9);
        audio.synthesize();
        audio.play();
    }
}

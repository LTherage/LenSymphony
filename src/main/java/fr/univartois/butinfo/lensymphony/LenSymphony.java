package fr.univartois.butinfo.lensymphony;

import java.io.File;
import java.util.List;
import java.util.Map;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;

import fr.univartois.butinfo.lensymphony.musicxml.MusicXMLSaxParser;
import fr.univartois.butinfo.lensymphony.notes.Instrument;
import fr.univartois.butinfo.lensymphony.notes.Note;
import fr.univartois.butinfo.lensymphony.notes.AbstractNoteFactory;
import fr.univartois.butinfo.lensymphony.notes.BasicNoteFactory;
import fr.univartois.butinfo.lensymphony.synthesizer.*;

/**
 * LenSymphony - Simple application to synthesize and play music from a MusicXML file.
 * <p>
 * This program parses a MusicXML file, converts each part into a sequence of notes,
 * assigns an instrument to each part, and plays the music using a composite synthesizer.
 */
public final class LenSymphony {

    /** Factory for creating notes */
    private static AbstractNoteFactory noteFactory = BasicNoteFactory.getInstance();

    /** Private constructor to prevent instantiation */
    private LenSymphony() {
        throw new AssertionError("No LenSymphony instances allowed!");
    }

    /**
     * Main executable.
     *
     * @param args Command line arguments, expects a single MusicXML file path.
     * @throws Exception If parsing or playback fails.
     */
    public static void main(String[] args) throws Exception {
        if (args.length != 1) {
            throw new IllegalArgumentException("A single MusicXML file path is required as argument.");
        }

        // Create SAX parser
        SAXParserFactory factory = SAXParserFactory.newInstance();
        SAXParser saxParser = factory.newSAXParser();

        // Parse the MusicXML file
        MusicXMLSaxParser handler = new MusicXMLSaxParser(noteFactory);
        saxParser.parse(new File(args[0]), handler);

        // Create a composite synthesizer for all parts
        CompositeMusicSynthesizer compositeSynthesizer = new CompositeMusicSynthesizer();

        // Retrieve the parts from the MusicXML
        Map<String, List<Note>> parts = handler.getParts();
        System.out.println("=== LOADING FILE ===");
        System.out.println("Tempo: " + handler.getTempo() + " BPM");
        System.out.println("Number of parts: " + parts.size());

        // Available instruments
        Instrument[] instruments = {
                Instrument.PIANO,
                Instrument.FLUTE,
                Instrument.VIOLIN,
                Instrument.CELLO,
                Instrument.GUITAR,
                Instrument.CLARINETTE,
                Instrument.SAXOPHONE,
                Instrument.TRUMPET
        };

        Map<String, String> xmlInstruments = handler.getPartInstruments();

        int instrumentIndex = 0;
        for (Map.Entry<String, List<Note>> partEntry : parts.entrySet()) {
            String partId = partEntry.getKey();
            List<Note> partNotes = partEntry.getValue();

            // Plus simple : instrument du XML OU par défaut dans l'ordre
            Instrument selectedInstrument = xmlInstruments.containsKey(partId)
                    ? Instrument.fromName(xmlInstruments.get(partId))
                    : instruments[instrumentIndex % instruments.length];

            NoteSynthesizer noteSynthesizer = selectedInstrument.getSynthesizer();
            MusicSynthesizer partSynthesizer = new SimpleMusicSynthesizer(handler.getTempo(), partNotes, noteSynthesizer);
            compositeSynthesizer.addSynthesizer(partSynthesizer);

            System.out.println("Part " + partId + " -> " + selectedInstrument);
            instrumentIndex++;
        }
        System.out.println("=== SYNTHESIZING ===");
        compositeSynthesizer.synthesize();
        System.out.println("Synthesis completed!");

        System.out.println("=== PLAYING ===");
        compositeSynthesizer.play();
        System.out.println("Playback completed!");
    }
}

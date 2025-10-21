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
 * LenSymphony - Application simple pour synthétiser et jouer de la musique depuis
 * un fichier MusicXML.
 */
public final class LenSymphony {

    /** Factory pour créer les notes */
    private static AbstractNoteFactory noteFactory = BasicNoteFactory.getInstance();

    /** Synthétiseur de notes */

    private LenSymphony() {
        throw new AssertionError("No LenSymphony instances!");
    }

    public static void main(String[] args) throws Exception {
        if (args.length != 1) {
            throw new IllegalArgumentException("Un fichier MusicXML est requis comme argument unique.");
        }

        // Création du parser SAX
        SAXParserFactory factory = SAXParserFactory.newInstance();
        SAXParser saxParser = factory.newSAXParser();

        // Parsing du fichier MusicXML
        MusicXMLSaxParser handler = new MusicXMLSaxParser(noteFactory);
        saxParser.parse(new File(args[0]), handler);

        CompositeMusicSynthesizer compositeSynthesizer = new CompositeMusicSynthesizer();

        // Récupération des notes

        Map<String, List<Note>> parts = handler.getParts();
        System.out.println("=== CHARGEMENT DU FICHIER ===");
        System.out.println("Tempo: " + handler.getTempo() + " BPM");
        System.out.println("Nombre de parties: " + parts.size());

        for (Map.Entry<String, List<Note>> partEntry : parts.entrySet()) {
            String partId = partEntry.getKey();
            List<Note> partNotes = partEntry.getValue();
            System.out.println(" - Partie '" + partId + "': " + partNotes.size() + " notes");

            NoteSynthesizer noteSynthesizer = Instrument.HARMONIC_PIANO.getSynthesizer();
            MusicSynthesizer partSynthesizer = new SimpleMusicSynthesizer(handler.getTempo(), partNotes, noteSynthesizer);
            compositeSynthesizer.addSynthesizer(partSynthesizer);
        }

        System.out.println("=== SYNTHÉTISATION ===");
        compositeSynthesizer.synthesize();
        System.out.println("=== LECTURE ===");
        compositeSynthesizer.play();
    }
}

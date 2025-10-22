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
 *
 * <p>This application uses a SAX parser to read a MusicXML file, creates {@link Note}
 * objects using a {@link AbstractNoteFactory}, and generates audio using various
 * {@link fr.univartois.butinfo.lensymphony.synthesizer.NoteSynthesizer} implementations.</p>
 *
 * <p>The main steps performed by the application:</p>
 * <ol>
 *   <li>Parse the MusicXML file using {@link MusicXMLSaxParser}.</li>
 *   <li>Create a {@link CompositeMusicSynthesizer} to handle multiple parts.</li>
 *   <li>For each part, create a {@link SimpleMusicSynthesizer} with a chosen instrument synthesizer.</li>
 *   <li>Synthesize all parts and play the resulting audio.</li>
 * </ol>
 *
 * <p>Example usage from command line:</p>
 * <pre>{@code
 * java fr.univartois.butinfo.lensymphony.LenSymphony path/to/file.musicxml
 * }</pre>
 *
 * <p>Note: Only one MusicXML file should be provided as a command-line argument.</p>
 *
 * @author ...
 * @version 0.1.0
 */

public final class LenSymphony {

    /** Factory used to create notes */
    private static AbstractNoteFactory noteFactory = BasicNoteFactory.getInstance();

    /** Private constructor to prevent instantiation */

    private LenSymphony() {
        throw new AssertionError("No LenSymphony instances!");
    }

    /**
     * Main entry point of the application.
     *
     * @param args command-line arguments; expects exactly one argument: the path to a MusicXML file
     * @throws Exception if parsing or synthesis fails
     */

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

package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.BasicNoteFactory;
import fr.univartois.butinfo.lensymphony.notes.Note;
import fr.univartois.butinfo.lensymphony.musicxml.MusicXMLSaxParser;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Audio class compatible with Picoli / Lensymphony.
 * <p>
 * This class uses MusicXMLSaxParser to parse MusicXML files and NoteSynthesizer
 * to generate audio samples from musical notes. It allows setting the volume,
 * waveform type, and tempo, and provides methods to synthesize and retrieve
 * audio samples.
 * </p>
 */

public class Audio implements MusicSynthesizer {

    private final List<Note> notes = new ArrayList<>();
    private final NoteSynthesizer synthesizer;
    private double[] samples;
    private double volume = 0.8;
    private String waveform = "sine";
    private int tempo = 60;

    /**
     * Constructs an Audio object from a MusicXML file.
     *
     * @param xmlPath     the path to the MusicXML file
     * @param synthesizer the NoteSynthesizer used to generate audio samples
     * @throws Exception if an error occurs while parsing the XML file
     */

    public Audio(String xmlPath, NoteSynthesizer synthesizer) throws Exception {
        this.synthesizer = synthesizer;


        MusicXMLSaxParser parser = new MusicXMLSaxParser(BasicNoteFactory.getInstance());
        SAXParser saxParser = SAXParserFactory.newInstance().newSAXParser();
        saxParser.parse(new File(xmlPath), parser);


        parser.getParts().values().forEach(notes::addAll);


        if (!notes.isEmpty()) {
            this.tempo = parser.getTempo();
        }
    }


    /**
     * Sets the audio volume.
     *
     * @param volume the volume level, between 0.0 (silent) and 1.0 (maximum)
     */

    public void setVolume(double volume) {
        this.volume = Math.min(Math.max(volume, 0.0), 1.0);
    }

    /**
     * Sets the waveform type for synthesis.
     *
     * @param waveform the waveform type (e.g., "sine", "square", "triangle")
     */

    public void setWaveform(String waveform) {
        this.waveform = waveform.toLowerCase();
    }

    /**
     * Synthesizes audio samples from the parsed notes.
     * <p>
     * This method generates the complete audio sample array for all notes
     * according to the set tempo, volume, and waveform.
     * </p>
     */

    @Override
    public void synthesize() {
        if (notes.isEmpty()) {
            samples = new double[0];
            return;
        }

        int totalSamples = notes.stream()
                .mapToInt(n -> (int) (n.getDuration(tempo) * NoteSynthesizer.SAMPLE_RATE / 1000.0))
                .sum();
        samples = new double[totalSamples];

        int index = 0;
        for (Note n : notes) {
            double[] noteSamples = synthesizer.synthesize(n, tempo, volume);
            System.arraycopy(noteSamples, 0, samples, index, noteSamples.length);
            index += noteSamples.length;
        }
    }

    /**
     * Returns the synthesized audio samples.
     *
     * @return an array of audio samples, or an empty array if not synthesized yet
     */

    @Override
    public double[] getSamples() {
        return samples != null ? samples : new double[0];
    }

    /**
     * Example main method to demonstrate Audio usage.
     *
     * @param args command-line arguments (not used)
     * @throws Exception if an error occurs while loading or synthesizing the MusicXML
     */

    public static void main(String[] args) throws Exception {
        NoteSynthesizer synth = new SimpleNoteSynthesizer(0);
        Audio audio = new Audio("examples/mystere-1.xml", synth);
        audio.setWaveform("square");
        audio.setVolume(0.9);
        audio.synthesize();
        audio.play();
    }
}

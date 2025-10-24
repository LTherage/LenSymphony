package fr.univartois.butinfo.lensymphony;
import java.util.Scanner;
import fr.univartois.butinfo.lensymphony.synthesizer.Audio;
import fr.univartois.butinfo.lensymphony.synthesizer.NoteSynthesizer;
import fr.univartois.butinfo.lensymphony.synthesizer.SimpleNoteSynthesizer;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import java.io.File;

/**
 * Command-line application for synthesizing and playing music from an input file.
 * <p>
 * This application uses Picocli to handle command-line arguments. It supports
 * real-time playback, saving to a WAV file, and configuration of waveform and volume.
 * Users can select from predefined MusicXML files or specify an input file.
 * </p>
 */

@Command(
        name = "synth",
        mixinStandardHelpOptions = true,
        version = "SynthApp 1.0",
        description = "Synthétise et joue un morceau à partir d’un fichier d’entrée."
)

public class SynthApp implements Runnable {

    /** Scanner for user input in interactive mode. */
    Scanner in = new Scanner(System.in);

    /** Input file containing the MusicXML data (required). */
    @Option(names = {"-i", "--input"}, required = true, description = "Fichier d'entrée (obligatoire).")
    private File inputFile;

    @Option(names = {"-o", "--output"}, description = "Fichier de sortie (optionnel).")
    private File outputFile;

    /** Optional output file to save the synthesized audio. */
    @Option(names = {"-p", "--play"}, description = "Joue le morceau en temps réel.")
    private boolean play;

    /** Flag indicating whether to play the piece in real-time. */
    @Option(names = {"-v", "--voice"}, description = "Associe une voix à un instrument : <id>:<instrument>")
    private String voiceConfig;

    /** Voice-to-instrument mapping in the format <id>:<instrument>. */
    @Option(names = {"--volume"}, description = "Volume global (0.0 à 1.0).")
    private double volume = 0.8;

    /** Global volume for playback, from 0.0 (silent) to 1.0 (maximum). */
    @Option(names = {"--waveform"}, description = "Forme d'onde : sine, square, saw, triangle.")
    private String waveform = "sine";

    /**
     * Executes the main application logic.
     * <p>
     * This method prints the current configuration, allows the user to select a MusicXML
     * file interactively, creates a synthesizer based on the waveform, synthesizes
     * the audio, and optionally plays or saves the output.
     * </p>
     */

    // In order to execute the command you need to put in the terminal : cd ~/Documents/BUT2_Info/SAE && find build/classes -name "*.class" -delete && javac -cp ".:lib/picocli-4.7.6.jar" -d build/classes src/main/java/fr/univartois/butinfo/lensymphony/*.java src/main/java/fr/univartois/butinfo/lensymphony/synthesizer/*.java src/main/java/fr/univartois/butinfo/lensymphony/musicxml/*.java src/main/java/fr/univartois/butinfo/lensymphony/notes/*.java && java -cp "build/classes:lib/picocli-4.7.6.jar" fr.univartois.butinfo.lensymphony.SynthApp -i examples/mystere-1.xml -p --volume 0.9 --waveform square
    @Override
    public void run() {
        System.out.println("=== Configuration Synthétiseur ===");
        System.out.println("Fichier d'entrée : " + inputFile);
        System.out.println("Fichier de sortie : " + (outputFile != null ? outputFile : "aucun"));
        System.out.println("Lecture en temps réel : " + play);
        System.out.println("Voix/instrument : " + voiceConfig);
        System.out.println("Volume : " + volume);
        System.out.println("Forme d'onde : " + waveform);

        try {

            System.out.println("Choisissez un fichier :");
            System.out.println("1 : mystere-1.xml");
            System.out.println("2 : mystere-2.xml");
            System.out.println("3 : mystere-3.xml");
            System.out.println("4 : mystere-4.xml");
            System.out.println("5 : mystere-5.xml");
            System.out.println("6 : mystere-6.xml");
            System.out.println("7 : scooby-doo.xml");
            System.out.println("8 : the-simpsons.xml");
            System.out.println("9 : uefa.xml");

            System.out.print("Votre choix (numéro) : ");
            int file = in.nextInt();
            in.nextLine();

            switch (file) {
                case 1:
                    inputFile = new File("examples/mystere-1.xml");
                    break;

                case 2:
                    inputFile = new File("examples/mystere-2.xml");
                    break;
                case 3:
                    inputFile =  new File("examples/mystere-3.xml");
                    break;
                case 4:
                    inputFile = new File("examples/mystere-4.xml");
                    break;
                case 5:
                    inputFile =  new File("examples/mystere-5.xml");
                    break;
                case 6:
                    inputFile =  new File("examples/mystere-6.xml");
                    break;
                case 7:
                    inputFile =  new File("examples/scooby-doo.xml");
                    break;
                case 8:
                    inputFile = new File("examples/the-simpsons.xml");
                    break;
                case 9:
                    inputFile =  new File("examples/uefa.xml");
                    break;

            }

            NoteSynthesizer synthesizer = createSynthesizer(waveform);

            Audio audio = new Audio(inputFile.getAbsolutePath());
            audio.setVolume(volume);

            audio.synthesize();



            System.out.println(" 1 : Jouer 2 : Save 3 : Save et Jouer");

            int choix = in.nextInt();

            switch (choix){
                case 1 :
                    audio.play();
                    break;
                case 2 :
                    audio.save(inputFile.getAbsolutePath() + ".wav");
                    break;
                case 3 :
                    audio.play();
                    audio.save(inputFile.getAbsolutePath() + ".wav");
                    break;
            }

        } catch (Exception e) {
            System.err.println("Erreur lors de la synthèse : " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Creates a SimpleNoteSynthesizer based on the selected waveform type.
     *
     * @param waveform the waveform type as a string ("sine", "square", "saw", "triangle")
     * @return a configured SimpleNoteSynthesizer
     */

    private NoteSynthesizer createSynthesizer(String waveform) {
        int waveType;
        switch (waveform.toLowerCase()) {
            case "sine":
                waveType = 0;
                break;
            case "square":
                waveType = 1;
                break;
            case "saw":
                waveType = 2;
                break;
            case "triangle":
                waveType = 3;
                break;
            default:
                waveType = 0;
                System.out.println("Forme d'onde non reconnue, utilisation de sine par défaut.");
        }
        return new SimpleNoteSynthesizer(waveType);
    }


    /**
     * Main method for launching the SynthApp.
     *
     * @param args command-line arguments
     */

    public static void main(String[] args) {
        int exitCode = new CommandLine(new SynthApp()).execute(args);
        System.exit(exitCode);
    }
}

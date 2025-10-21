package fr.univartois.butinfo.lensymphony.synthesizer;


import fr.univartois.butinfo.lensymphony.notes.Note;


public class SimpleNoteSynthesizer implements NoteSynthesizer {


    private final int channel;


    public SimpleNoteSynthesizer(int channel) {
        this.channel = channel;
    }


    @Override
    public double[] synthesize(Note note, int tempo, double volume) {
        int sampleRate = 44100;
        double durationSeconds = note.getDuration(tempo) * 60.0 / tempo;
        int length = (int)(sampleRate * durationSeconds);
        double[] samples = new double[length];
        double freq = note.getFrequency();
        for (int i = 0; i < length; i++) {
            samples[i] = Math.sin(2 * Math.PI * freq * i / sampleRate) * volume;
        }
        return samples;
    }


}

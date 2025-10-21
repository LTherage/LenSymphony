/** LenSymphony - A simple music synthesizer library developed in Lens, France.* Copyright (c) 2025 Romain Wallon - Université d'Artois.
        *
        * Permission is hereby granted, free of charge, to any person obtaining a copy
        * of this software and associated documentation files (the "Software"), to
        * deal in the Software without restriction, including without limitation the
        * rights to use, copy, modify, merge, publish, distribute, sublicense, and/or
        * sell copies of the Software, and to permit persons to whom the Software is
        * furnished to do so, subject to the following conditions:
        *
        * The above copyright notice and this permission notice shall be included in
        * all copies or substantial portions of the Software.
        *
        * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
        * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
        * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT.
        * IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM,
        * DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR
        * OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE
        * USE OR OTHER DEALINGS IN THE SOFTWARE.
        */


package fr.univartois.butinfo.lensymphony.notes;


import java.util.List;


/**
 * The BasicNoteFactory class is a concrete implementation of {@link AbstractNoteFactory}.
 * <p>
 * It follows the Factory Method and Singleton design patterns to create basic musical
 * elements — notes and rests — used by LenSymphony.
 * </p>
 * <p>
 * For this sprint, only regular notes and rests are handled. Dotted, fermata, and tied
 * notes will return {@code null}.
 * </p>
 *
 * @author ...
 * @version 0.1.0
 */
public final class BasicNoteFactory implements AbstractNoteFactory {


    /**
     * The single instance of this factory (Singleton pattern).
     */
    private static BasicNoteFactory instance;


    /**
     * Private constructor to prevent instantiation outside this class.
     */
    private BasicNoteFactory() {
        // Nothing to initialize.

    }


    /**
     * Returns the unique instance of {@code BasicNoteFactory}.
     *
     * @return The singleton instance.
     */
    public static BasicNoteFactory getInstance() {
        if (instance == null) {
            instance = new BasicNoteFactory();
        }
        return instance;
    }


    /**
     * {@inheritDoc}
     */
    @Override
    public Note createRest(NoteValue value) {
        return new SilenceImpl(value);
    }


    /**
     * {@inheritDoc}
     */
    @Override
    public Note createNote(NotePitch pitch, NoteValue value) {
        if (pitch == null || value == null)
            throw new IllegalArgumentException("Pitch and value must not be null");


        return new NoteImpl(pitch, value, 0.8);
    }


    /**
     * Not implemented in this sprint.
     */
    @Override
    public Note createDottedNote(Note note) {
        if (note == null)
            throw new IllegalArgumentException("Note must not be null");
        return new DottedNoteDecorator(note);
    }


    @Override
    public Note createFermataOn(Note note) {
        if (note == null)
            throw new IllegalArgumentException("Note must not be null");
        TiedNoteComposite composite = new TiedNoteComposite();
        composite.add(note);


        return composite;
    }


    /**
     * Not implemented in this sprint.
     */
    @Override
    public Note createTiedNotes(List<Note> notes) {
        if (notes == null) {
            return null;
        }
        if (notes.isEmpty()) {
            throw new IllegalArgumentException("List of notes must not be null or empty");
        }
        TiedNoteComposite composite = new TiedNoteComposite();
        for (Note note : notes) {
            composite.add(note);
        }

        return composite;
    }
}

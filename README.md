# LenSymphony - A simple music synthesizer library developed in Lens


This project provides a *Java* library for representing and synthesizing
musical pieces.
It allows users to define musical notes, silences, and staffs, and to
synthesize the sound of a complete musical piece using virtual instruments.


## Overview

```plantuml
@startuml
' -------------------- '
' Note representations '
' -------------------- '

enum NoteValue {
+ {static} WHOLE
+ {static} HALF
+ {static} QUARTER
+ {static} EIGHTH
+ {static} SIXTEENTH
+ {static} THIRTY_SECOND
+ {static} SIXTY_FOURTH
+ {static} ONE_HUNDRED_TWENTY_EIGHTH
+ {static} TWO_HUNDRED_FIFTY_SIXTH
- fractionOfWhole
- type

~ NoteValue(fractionOfWhole: double, type: String)
+ duration(tempo: int): int
+ {static} fromString(type: String): NoteValue
  }

enum PitchClass {
+ {static} C
+ {static} C_SHARP_D_FLAT
+ {static} D
+ {static} D_SHARP_E_FLAT
+ {static} E
+ {static} F
+ {static} F_SHARP_G_FLAT
+ {static} G
+ {static} G_SHARP_A_FLAT
+ {static} A
+ {static} A_SHARP_B_FLAT
+ {static} B

+ {static} fromName(name: String): PitchClass
  }

class NotePitch {
- {static} NB_OCTAVES: int
- {static} NOTE_PITCHES: Map<PitchClass, NotePitch[]>
- pitchClass: PitchClass
- octave: int
- frequency: double

- NotePitch(pitchClass: PitchClass, octave: int, frequency: double)
+ {static} of(pitchClass: PitchClass, octave: int): NotePitch
+ {static} of(pitchClass: PitchClass, octave: int, alteration: int): NotePitch
+ alter(alteration: int): NotePitch
+ flat(): NotePitch
+ sharp(): NotePitch
+ frequency(): double
  }

interface Note {
+ setStartTime(seconds: double): void
+ getStartTime(tempo: int): double
+ setFermata(fermata: boolean): void
+ hasFermata(): boolean
+ setNumHarmonics(n: int): void
+ getNumHarmonics(): int
+ getPitch(): NotePitch
+ getValue(): NoteValue
+ getFrequency(): double
+ getDuration(tempo: int): int
  }

class NoteImpl implements Note {
- pitch: NotePitch
- value: NoteValue
- volume: double

+ NoteImpl(pitch: NotePitch, value: NoteValue, volume: double)
+ getPitch(): NotePitch
+ getValue(): NoteValue
+ getFrequency(): double
+ getDuration(tempo: int): int
+ getVolume(): double
  }

class SilenceImpl implements Note {
- value: NoteValue

+ SilenceImpl(value: NoteValue)
+ getPitch(): NotePitch
+ getValue(): NoteValue
+ getFrequency(): double
+ getDuration(tempo: int): int
  }

class DottedNoteDecorator implements Note {
- decoratedNote: Note

+ DottedNoteDecorator(decoratedNote: Note)
+ getPitch(): NotePitch
+ getValue(): NoteValue
+ getFrequency(): double
+ getDuration(tempo: int): int
  }

class TiedNoteComposite implements Note {
- tiedNotes: List<Note>

+ add(note: Note): void
+ size(): int
+ getPitch(): NotePitch
+ getValue(): NoteValue
+ getFrequency(): double
+ getDuration(tempo: int): int
  }

NoteImpl o-- NotePitch
NoteImpl o-- NoteValue
SilenceImpl o-- NoteValue
DottedNoteDecorator o-- Note
TiedNoteComposite o-- "*" Note
NotePitch o-- PitchClass

interface AbstractNoteFactory {
+ createRest(value: NoteValue): Note
+ createNote(pitch: NotePitch, value: NoteValue): Note
+ createDottedNote(note: Note): Note
+ createFermataOn(note: Note): Note
+ createTiedNotes(notes: List<Note>): Note
  }

AbstractNoteFactory --> Note : << creates >>

class BasicNoteFactory implements AbstractNoteFactory {
- {static} instance: BasicNoteFactory
- BasicNoteFactory()
+ {static} getInstance(): BasicNoteFactory
+ createRest(value: NoteValue): Note
+ createNote(pitch: NotePitch, value: NoteValue): Note
+ createDottedNote(note: Note): Note
+ createFermataOn(note: Note): Note
+ createTiedNotes(notes: List<Note>): Note
+ createNote(pitch: NotePitch, value: NoteValue, withDot: boolean, withFermata: boolean, numHarmonics: int): Note
  }

AbstractNoteFactory <|.. BasicNoteFactory
BasicNoteFactory --> NoteImpl : << creates >>
BasicNoteFactory --> SilenceImpl : << creates >>
BasicNoteFactory --> DottedNoteDecorator : << creates >>
BasicNoteFactory --> TiedNoteComposite : << creates >>

' -------------------- '
' Instrument & Staff   '
' -------------------- '

enum Instrument {
+ {static} PIANO
+ {static} HARMONIC_PIANO
+ {static} FLUTE
+ {static} SAXOPHONE
+ {static} TRUMPET
+ {static} CLARINETTE
+ {static} GUITAR
+ {static} BASS_DRUM
+ {static} CYMBAL
- synthesizer: NoteSynthesizer

+ getSynthesizer(): NoteSynthesizer
+ {static} fromName(name: String): Instrument
+ toString(): String
  }

class Staff {
- instrument: Instrument
- notes: List<Note>
- currentTime: double

+ Staff(instrument: Instrument)
+ addNote(note: Note): void
+ getInstrument(): Instrument
+ getNotes(): List<Note>
+ size(): int
+ iterator(): Iterator<Note>
  }

class Piece {
- staves: List<Staff>
- tempo: int

+ Piece(tempo: int)
+ addStaff(staff: Staff): void
+ getTempo(): int
+ setTempo(tempo: int): void
+ getStaves(): List<Staff>
+ numberOfStaves(): int
+ iterator(): Iterator<Staff>
  }

Staff o-- "*" Note
Staff o-- "1" Instrument
Piece o-- "*" Staff

' ------- '
' Parsing '
' ------- '

class MusicXMLSaxParser {
- noteFactory: AbstractNoteFactory
- tempo: int
- parts: Map<String,List<Note>>
- partInstruments: Map<String,String>

+ MusicXMLSaxParser(noteFactory: AbstractNoteFactory)
+ getTempo(): int
+ getParts(): Map<String,List<Note>>
+ getPartInstruments(): Map<String,String>
+ getNotes(partId: String): List<Note>
  }

MusicXMLSaxParser --> AbstractNoteFactory : << uses >>

' --------------- '
' Sound synthesis '
' --------------- '

interface NoteSynthesizer {
+ {static} SAMPLE_RATE: int
+ synthesize(note: Note, tempo: int, volume: double): double[]
  }

class BasicNoteSynthesizer implements NoteSynthesizer {
+ synthesize(note: Note, tempo: int, volume: double): double[]
  }

class SimpleNoteSynthesizer implements NoteSynthesizer {
- waveType: int

+ SimpleNoteSynthesizer(waveType: int)
+ synthesize(note: Note, tempo: int, volume: double): double[]
  }

class SquareNoteSynthesizer implements NoteSynthesizer {
- channel: int

+ SquareNoteSynthesizer(channel: int)
+ synthesize(note: Note, tempo: int, volume: double): double[]
  }

class SawtoothNoteSynthesizer implements NoteSynthesizer {
- channel: int

+ SawtoothNoteSynthesizer(channel: int)
+ synthesize(note: Note, tempo: int, volume: double): double[]
  }

class FluteSynthesizer implements NoteSynthesizer {
- parameters: FluteParameters

+ FluteSynthesizer()
+ FluteSynthesizer(vibratoDepth: double, vibratoRate: double, airNoiseFactor: double, brightness: double, attackTime: double, decayTime: double, sustainLevel: double, releaseTime: double, formantFrequency: double)
+ synthesize(note: Note, tempo: int, volume: double): double[]
  }

class BassDrumSynthesizer implements NoteSynthesizer {
- {static} instance: BassDrumSynthesizer
- fStart: double
- fEnd: double

- BassDrumSynthesizer(fStart: double, fEnd: double)
+ {static} getInstance(): BassDrumSynthesizer
+ synthesize(note: Note, tempo: int, volume: double): double[]
  }

class CymbalSynthesizer implements NoteSynthesizer {
- {static} INSTANCE: CymbalSynthesizer
- {static} RANDOM: Random

- CymbalSynthesizer()
+ {static} getInstance(): CymbalSynthesizer
+ synthesize(note: Note, tempo: int, volume: double): double[]
  }

class HarmonicNoteSynthesizer implements NoteSynthesizer {
- baseSynthesizer: NoteSynthesizer
- numHarmonics: int

+ HarmonicNoteSynthesizer(baseSynthesizer: NoteSynthesizer, numHarmonics: int)
+ synthesize(note: Note, tempo: int, volume: double): double[]
  }

class FermataNoteSynthesizer implements NoteSynthesizer {
- baseSynthesizer: NoteSynthesizer
- extraDurationFactor: double

+ FermataNoteSynthesizer(baseSynthesizer: NoteSynthesizer, extraDurationFactor: double)
+ synthesize(note: Note, tempo: int, volume: double): double[]
  }

' ----- Decorators ----- '

abstract class NoteSynthesizerDecorator implements NoteSynthesizer {
- decorated: NoteSynthesizer
+ NoteSynthesizerDecorator(decorated: NoteSynthesizer)
+ synthesize(note: Note, tempo: int, volume: double): double[]
  }

class ADSRDecorator extends NoteSynthesizerDecorator {
- attack: double
- decay: double
- sustain: double
- release: double

+ ADSRDecorator(decorated: NoteSynthesizer, attack: double, decay: double, sustain: double, release: double)
+ synthesize(note: Note, tempo: int, volume: double): double[]
  }

class VibratoNoteSynthesizer extends NoteSynthesizerDecorator {
- depth: double
- rate: double

+ VibratoNoteSynthesizer(baseSynthesizer: NoteSynthesizer)
+ VibratoNoteSynthesizer(baseSynthesizer: NoteSynthesizer, depth: double, rate: double)
+ synthesize(note: Note, tempo: int, volume: double): double[]
  }

class NoiseNoteSynthesizer implements NoteSynthesizer {
- baseSynthesizer: NoteSynthesizer
- noiseLevel: double
- random: Random

+ NoiseNoteSynthesizer(baseSynthesizer: NoteSynthesizer, noiseLevel: double)
+ synthesize(note: Note, tempo: int, volume: double): double[]
  }

class ComplexHarmonicSynthesizer implements NoteSynthesizer {
- baseSynthesizer: NoteSynthesizer
- numHarmonics: int
- harmonicFunction: IntToDoubleFunction
- amplitudeFunction: BiFunction<Integer, Double, Double>

+ ComplexHarmonicSynthesizer(baseSynthesizer: NoteSynthesizer, numHarmonics: int, harmonicFunction: IntToDoubleFunction, amplitudeFunction: BiFunction<Integer, Double, Double>)
+ synthesize(note: Note, tempo: int, volume: double): double[]
  }

' ----- FluteSynthesizer Internal Classes ----- '

class FluteParameters {
+ vibratoDepth: double
+ vibratoRate: double
+ airNoiseFactor: double
+ brightness: double
+ attackTime: double
+ decayTime: double
+ sustainLevel: double
+ releaseTime: double
+ formantFrequency: double

+ FluteParameters()
+ FluteParameters(vibratoDepth: double, vibratoRate: double, airNoiseFactor: double, brightness: double, attackTime: double, decayTime: double, sustainLevel: double, releaseTime: double, formantFrequency: double)
  }

NoteSynthesizer <|.. BasicNoteSynthesizer
NoteSynthesizer <|.. SimpleNoteSynthesizer
NoteSynthesizer <|.. SquareNoteSynthesizer
NoteSynthesizer <|.. SawtoothNoteSynthesizer
NoteSynthesizer <|.. FluteSynthesizer
NoteSynthesizer <|.. BassDrumSynthesizer
NoteSynthesizer <|.. CymbalSynthesizer
NoteSynthesizer <|.. HarmonicNoteSynthesizer
NoteSynthesizer <|.. FermataNoteSynthesizer
NoteSynthesizer <|.. NoteSynthesizerDecorator
NoteSynthesizer <|.. ADSRDecorator
NoteSynthesizer <|.. VibratoNoteSynthesizer
NoteSynthesizer <|.. NoiseNoteSynthesizer
NoteSynthesizer <|.. ComplexHarmonicSynthesizer

HarmonicNoteSynthesizer o-- "1" NoteSynthesizer
FermataNoteSynthesizer o-- "1" NoteSynthesizer
ADSRDecorator o-- "1" NoteSynthesizer
VibratoNoteSynthesizer o-- "1" NoteSynthesizer
NoiseNoteSynthesizer o-- "1" NoteSynthesizer
ComplexHarmonicSynthesizer o-- "1" NoteSynthesizer

interface MusicSynthesizer {
+ synthesize(): void
+ getSamples(): double[]
+ getAudioData(): byte[]
+ play(): void
+ save(filename: String): void
  }

class SimpleMusicSynthesizer implements MusicSynthesizer {
- {static} DEFAULT_VOLUME: double
- notes: List<Note>
- synthesizer: NoteSynthesizer
- tempo: int
- samples: double[]

+ SimpleMusicSynthesizer(tempo: int, notes: List<Note>, synthesizer: NoteSynthesizer)
+ SimpleMusicSynthesizer(tempo: int, synthesizer: NoteSynthesizer)
+ synthesize(): void
+ getSamples(): double[]
+ getSynthesizer(): NoteSynthesizer
  }

class CompositeMusicSynthesizer implements MusicSynthesizer {
- synthesizers: List<MusicSynthesizer>
- samples: double[]

+ CompositeMusicSynthesizer()
+ CompositeMusicSynthesizer(synthesizers: List<MusicSynthesizer>)
+ addSynthesizer(synthesizer: MusicSynthesizer): void
+ removeSynthesizer(synthesizer: MusicSynthesizer): void
+ synthesize(): void
+ getSamples(): double[]
+ getSynthesizerCount(): int
+ clearSynthesizers(): void
  }

class Audio implements MusicSynthesizer {
- {static} noteFactory: AbstractNoteFactory
- compositeSynthesizer: CompositeMusicSynthesizer
- volume: double

+ Audio(xmlPath: String)
+ setVolume(volume: double): void
+ synthesize(): void
+ getSamples(): double[]
+ getAudioData(): byte[]
+ play(): void
+ save(filename: String): void
+ main(args: String[]): void
  }

MusicSynthesizer <|.. SimpleMusicSynthesizer
MusicSynthesizer <|.. CompositeMusicSynthesizer
MusicSynthesizer <|.. Audio
SimpleMusicSynthesizer o-- "*" Note
SimpleMusicSynthesizer o-- "1" NoteSynthesizer
CompositeMusicSynthesizer o-- "*" MusicSynthesizer
Audio o-- CompositeMusicSynthesizer
Audio --> AbstractNoteFactory
Audio --> MusicXMLSaxParser

' ------------ '
' Main classes '
' ------------ '

class LenSymphony {
- {static} noteFactory: AbstractNoteFactory
+ {static} main(args: String[]): void
  }

class SynthApp implements Runnable {
- in: Scanner
- inputFile: File
- outputFile: File
- play: boolean
- voiceConfig: String
- volume: double
- waveform: String

+ run(): void
+ main(args: String[]): void
- createSynthesizer(waveform: String): NoteSynthesizer
  }

LenSymphony --> AbstractNoteFactory : << uses >>
LenSymphony --> MusicXMLSaxParser : << uses >>
LenSymphony --> CompositeMusicSynthesizer : << uses >>
LenSymphony --> Instrument : << uses >>
SynthApp --> Audio : << uses >>
SynthApp --> SimpleNoteSynthesizer : << uses >>

' ----- Relations d'instanciation ----- '
Instrument --> NoteSynthesizer : << creates >>
Instrument --> FluteSynthesizer
Instrument --> BassDrumSynthesizer
Instrument --> CymbalSynthesizer
Instrument --> SquareNoteSynthesizer
Instrument --> SawtoothNoteSynthesizer
Instrument --> SimpleNoteSynthesizer
Instrument --> ADSRDecorator
Instrument --> HarmonicNoteSynthesizer
Instrument --> VibratoNoteSynthesizer
Instrument --> NoiseNoteSynthesizer

@enduml
```

## Feature list


| Features                                               | Design Pattern(s)                                                                 | Author(s) |
|--------------------------------------------------------|-----------------------------------------------------------------------------------|-----------|
| Representation of a note's pitch (name + octave)       | Value Object, Flyweight                                                           | Ludovic   |
| Representation of a note/silence value                 | Enum, Value Object                                                                | Ludovic   |
| Representation of a musical note                       | Interface + Concrete Implementation, Composite                                     | Ludovic   |
| Representation of a silence                            | Concrete Product (implementation of Note)                                         | Ludovic   |
| Representation of a point on a note                    | Decorator (e.g., DottedNote decorates Note)                                       | Samuel    |
| Representation of a tie between notes                  | Composite (TiedNotes combining multiple Note objects)                             | Samuel    |
| Representation of a staff                              | Composite (aggregation of Note and Silence objects)                                | Samuel    |
| Traversal of notes/silences in a staff                 | Iterator                                                                          | Samuel    |
| Representation of a musical piece                      | Composite (multiple Staffs)                                                       | Flavio    |
| Creation of musical elements (notes, silences)         | Abstract Factory, Factory Method                                                  | Ludovic   |
| Generation of the "pure" sound for a note              | Strategy (NoteSynthesizer implementations)                                        | Flavio    |
| Addition of harmonics to the sound of a note           | Decorator (layered sound enhancement)                                             | Flavio    |
| Application of an ADSR envelope to the sound of a note | Decorator or Strategy (applied to synthesizer output)                             | Ludovic   |
| Application of a vibrato to the sound of a note        | Decorator (signal modulation)                                                     | Flavio    |
| Addition of random noise to the sound of a note        | Decorator (noise layer)                                                           | Samuel    |
| Synthesis of the bass drum sound                       | Strategy, Concrete Synthesizer                                                    | Ludovic   |
| Synthesis of the snare drum sound                      | Strategy, Concrete Synthesizer                                                    | Samuel    |
| Synthesis of the cymbal sound                          | Strategy, Concrete Synthesizer                                                    | Ludovic   |
| Synthesis of the triangle sound                        | Strategy, Concrete Synthesizer                                                    | Flavio    |
| Synthesis of the timpani sound                         | Strategy, Concrete Synthesizer                                                    | Flavio    |
| Synthesis of the xylophone sound                       | Strategy, Concrete Synthesizer                                                    | Samuel    |
| Definition of virtual instruments                      | Strategy, Factory (each instrument defines its own synthesis method)              | Samuel    |
| Synthesis of the ensemble piece sound                  | Composite, Facade (SimpleMusicSynthesizer coordinating multiple parts)            | Flavio    |
| Command line management                                | Facade, Command                                                                   | Ludovic   |


## Team


This project has been developed by:


- Ludovic Thérage
- Flavio Capello
- Samuel Bonnet

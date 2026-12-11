package com.raintegration.feature.music.policy

import com.raintegration.feature.music.model.Chord
import com.raintegration.feature.music.model.ChordType
import com.raintegration.feature.music.model.ChordShape
import com.raintegration.feature.music.model.Instrument
import com.raintegration.feature.music.model.Lesson
import com.raintegration.feature.music.model.MusicStyle
import com.raintegration.feature.music.model.QuizQuestion
import com.raintegration.feature.music.model.QuizVisual
import com.raintegration.feature.music.model.ScaleKind
import kotlin.random.Random

internal object QuizPolicy {
    private val naturals = listOf(0, 2, 4, 5, 7, 9, 11)
    private val keys = listOf(0, 2, 4, 5, 7, 9)
    private val flats = mapOf(1 to "D♭", 3 to "E♭", 6 to "G♭", 8 to "A♭", 10 to "B♭")
    private val firstChords = listOf(Chord(4, ChordType.MINOR), Chord(9, ChordType.MINOR), Chord(4, ChordType.MAJOR), Chord(9, ChordType.MAJOR))
    private val openChords = listOf(Chord(0, ChordType.MAJOR), Chord(7, ChordType.MAJOR), Chord(2, ChordType.MAJOR), Chord(2, ChordType.MINOR))
    private val sevenChords = listOf(
        Chord(4, ChordType.DOM7),
        Chord(9, ChordType.DOM7),
        Chord(2, ChordType.DOM7),
        Chord(11, ChordType.DOM7),
        Chord(9, ChordType.MIN7),
        Chord(4, ChordType.MIN7),
    )
    private val intervals = listOf(
        2 to "2ª maior",
        3 to "3ª menor",
        4 to "3ª maior",
        5 to "4ª justa",
        7 to "5ª justa",
        12 to "Oitava",
    )
    private val intervalHints = mapOf(
        2 to "2ª maior: um passo, como subir de Dó para Ré.",
        3 to "3ª menor: o som que deixa um acorde triste.",
        4 to "3ª maior: o som que deixa um acorde alegre.",
        5 to "4ª justa: soa aberto, como um chamado.",
        7 to "5ª justa: forte e estável, a base do power chord.",
        12 to "Oitava: a mesma nota, mais aguda.",
    )

    fun questions(lesson: Lesson, random: Random, count: Int = LessonPolicy.size(lesson)): List<QuizQuestion> {
        if (lesson == Lesson.PLAY_PROGRESSION) return playProgression(random, count)
        val made = mutableListOf<QuizQuestion>()
        var tries = 0
        while (made.size < count && tries < count * 20) {
            tries++
            val next = question(lesson, random)
            if (made.none { it.prompt == next.prompt && it.visual == next.visual } || tries > count * 10) made += next
        }
        return made
    }

    fun question(lesson: Lesson, random: Random): QuizQuestion = when (lesson) {
        Lesson.NOTE_NAMES -> noteNames(random)
        Lesson.SHARPS -> sharps(random)
        Lesson.OPEN_STRINGS -> openStrings(random)
        Lesson.FRETBOARD -> fretboard(random)
        Lesson.TUNE_UP -> tuneUp(random)
        Lesson.FIRST_CHORDS -> playChord(random, firstChords)
        Lesson.OPEN_CHORDS -> if (random.nextInt(3) == 0) diagramOf(random, openChords) else playChord(random, openChords)
        Lesson.SING_BACK -> singBack(random)
        Lesson.FIGURES -> figures(random)
        Lesson.METER -> meter(random)
        Lesson.TEMPO -> tempo(random)
        Lesson.PLAY_SEVENTHS -> playChord(random, sevenChords)
        Lesson.INTERVALS -> intervalEar(random)
        Lesson.QUALITY -> quality(random)
        Lesson.TRIADS -> triads(random)
        Lesson.SEVENTHS -> sevenths(random)
        Lesson.DIAGRAMS -> diagrams(random)
        Lesson.MAJOR_SCALE -> majorScale(random)
        Lesson.STEPS -> steps(random)
        Lesson.PENTATONIC -> pentatonic(random)
        Lesson.MODE_DEGREES -> modeDegrees(random)
        Lesson.MODE_COLOR -> modeColor(random)
        Lesson.MODE_MOOD -> modeMood(random)
        Lesson.CAGED_SHAPES -> cagedShapes(random)
        Lesson.CAGED_ORDER -> cagedOrder(random)
        Lesson.CAGED_MOVE -> cagedMove(random)
        Lesson.FIELD -> field(random)
        Lesson.PROGRESSIONS -> progressions(random)
        Lesson.PLAY_PROGRESSION -> playProgression(random, 1).first()
    }

    fun build(
        prompt: String,
        answer: String,
        pool: List<String>,
        explain: String,
        random: Random,
        visual: QuizVisual = QuizVisual.None,
        size: Int = 4,
    ): QuizQuestion {
        val others = pool.filter { it != answer }.distinct().shuffled(random).take(size - 1)
        val options = (others + answer).shuffled(random)
        return QuizQuestion(prompt, options, options.indexOf(answer), explain, visual)
    }

    fun spoken(chord: Chord): String = "${NotePolicy.solfege(chord.root)} ${chord.type.label.lowercase()}"

    fun openShape(chord: Chord): ChordShape? =
        ChordShapePolicy.shapes(Instrument.GUITAR.strings, chord).minByOrNull { it.highest * 10 + it.lowest }

    private fun name(pc: Int) = TheoryPolicy.noteName(pc)

    private fun play(chord: Chord, prompt: String, explain: String): QuizQuestion? {
        val shape = openShape(chord) ?: return null
        return QuizQuestion(
            prompt,
            listOf(TheoryPolicy.chordName(chord)),
            0,
            explain,
            QuizVisual.Play(chord, shape, Instrument.GUITAR.strings),
        )
    }

    private fun playChord(random: Random, pool: List<Chord>): QuizQuestion {
        val chord = pool.random(random)
        return play(
            chord,
            "Toque ${TheoryPolicy.chordName(chord)} (${spoken(chord)})",
            "${TheoryPolicy.chordName(chord)} = ${notes(chord)}. Deixe todas as cordas soarem limpas.",
        ) ?: diagramOf(random, pool)
    }

    private fun diagramOf(random: Random, pool: List<Chord>): QuizQuestion {
        val strings = Instrument.GUITAR.strings
        val chord = pool.random(random)
        val shape = openShape(chord) ?: return triads(random)
        return build(
            "Que acorde é este?",
            TheoryPolicy.chordName(chord),
            pool.map { TheoryPolicy.chordName(it) } + TheoryPolicy.chordName(Chord(chord.root + 2, chord.type)),
            "${TheoryPolicy.chordName(chord)} (${spoken(chord)}): ${notes(chord)}.",
            random,
            QuizVisual.Diagram(shape, strings, chord.root),
        )
    }

    private fun playProgression(random: Random, count: Int): List<QuizQuestion> {
        val key = listOf(0, 7, 2).random(random)
        val chords = TheoryPolicy.progression(key, MusicStyle.POP)
        val line = chords.joinToString(" – ") { TheoryPolicy.chordName(it) }
        return chords.take(count).mapIndexedNotNull { index, chord ->
            play(
                chord,
                "Pop em ${name(key)}: $line. Toque o ${index + 1}º acorde: ${TheoryPolicy.chordName(chord)}",
                "${MusicStyle.POP.formula}: a progressão de centenas de músicas. ${TheoryPolicy.chordName(chord)} é o grau ${MusicStyle.POP.formula.split(" – ")[index]}.",
            )
        }
    }

    private fun openStrings(random: Random): QuizQuestion {
        val strings = Instrument.GUITAR.strings
        val string = random.nextInt(strings.size)
        val label = CagedPolicy.stringLabel(string)
        val note = "${name(strings[string])} (${NotePolicy.solfege(strings[string])})"
        val explain = "De cima para baixo: Mi Lá Ré Sol Si Mi. Frase para lembrar: Meu Lindo Rei Sabe Sim Muito."
        return if (random.nextBoolean()) {
            build(
                "Qual é a nota da $label solta?",
                note,
                strings.map { "${name(it)} (${NotePolicy.solfege(it)})" },
                explain,
                random,
                QuizVisual.Spot(strings, string, 0),
            )
        } else {
            val unique = strings.indices.filter { index -> strings.count { TheoryPolicy.pc(it) == TheoryPolicy.pc(strings[index]) } == 1 }
            val pick = unique.random(random)
            build(
                "Qual corda solta é ${NotePolicy.solfege(strings[pick])} (${name(strings[pick])})?",
                CagedPolicy.stringLabel(pick),
                strings.indices.map { CagedPolicy.stringLabel(it) },
                explain,
                random,
            )
        }
    }

    private fun tuneUp(random: Random): QuizQuestion {
        val strings = Instrument.GUITAR.strings
        val string = random.nextInt(strings.size)
        val midi = strings[string]
        return QuizQuestion(
            "Toque a ${CagedPolicy.stringLabel(string)} solta: ${name(midi)} (${NotePolicy.solfege(midi)})",
            listOf(name(midi)),
            0,
            "Corda solta é a corda tocada sem apertar nenhuma casa. Se o app demorar, afine a corda na aba Afinador.",
            QuizVisual.PlayNote(midi, strings, string, sing = false),
        )
    }

    private fun singBack(random: Random): QuizQuestion {
        val midi = random.nextInt(52, 65)
        return QuizQuestion(
            "Ouça a nota e cante (ou toque) a mesma nota",
            listOf(name(midi)),
            0,
            "Era ${name(midi)} (${NotePolicy.solfege(midi)}). Vale qualquer oitava: voz grave ou aguda.",
            QuizVisual.PlayNote(midi, Instrument.GUITAR.strings, null, sing = true),
        )
    }

    private fun figures(random: Random): QuizQuestion {
        val values = listOf("Semibreve" to "4", "Mínima" to "2", "Semínima" to "1", "Colcheia" to "½", "Semicolcheia" to "¼")
        val explain = "Em 4/4: semibreve 4 tempos, mínima 2, semínima 1, colcheia ½, semicolcheia ¼. Cada figura vale metade da anterior."
        return when (random.nextInt(3)) {
            0 -> {
                val (figure, beats) = values.random(random)
                build("Em 4/4, quantos tempos vale a $figure?", beats, values.map { it.second }, explain, random)
            }
            1 -> {
                val (figure, beats) = values.random(random)
                build("Qual figura vale $beats ${if (beats in listOf("2", "4")) "tempos" else "tempo"} em 4/4?", figure, values.map { it.first }, explain, random)
            }
            else -> {
                val pairs = listOf(
                    Triple("colcheias", "semínima", "2"),
                    Triple("semínimas", "mínima", "2"),
                    Triple("semínimas", "semibreve", "4"),
                    Triple("semicolcheias", "semínima", "4"),
                    Triple("colcheias", "mínima", "4"),
                    Triple("colcheias", "semibreve", "8"),
                )
                val (small, big, count) = pairs.random(random)
                build("Quantas $small cabem em uma $big?", count, listOf("2", "3", "4", "6", "8"), explain, random)
            }
        }
    }

    private fun meter(random: Random): QuizQuestion {
        val facts = listOf(
            Triple("Em 3/4, quantos tempos tem cada compasso?", "3", listOf("2", "3", "4", "6")),
            Triple("Em 2/4, quantos tempos tem cada compasso?", "2", listOf("2", "3", "4", "6")),
            Triple("Em 4/4, quantos tempos tem cada compasso?", "4", listOf("2", "3", "4", "8")),
            Triple("A valsa é escrita em qual compasso?", "3/4", listOf("2/4", "3/4", "4/4", "6/8")),
            Triple("O samba costuma ser escrito em…", "2/4", listOf("2/4", "3/4", "4/4", "6/8")),
            Triple("Rock e pop quase sempre usam…", "4/4", listOf("2/4", "3/4", "4/4", "6/8")),
            Triple("No 3/4, o número de cima diz…", "Quantos tempos tem o compasso", listOf("Quantos tempos tem o compasso", "Qual figura vale um tempo", "A velocidade da música", "Quantas notas tocar")),
            Triple("No 3/4, o número de baixo diz…", "Qual figura vale um tempo", listOf("Quantos tempos tem o compasso", "Qual figura vale um tempo", "A velocidade da música", "Quantas notas tocar")),
            Triple("Em 4/4, qual figura preenche o compasso inteiro?", "Semibreve", listOf("Semibreve", "Mínima", "Semínima", "Colcheia")),
            Triple("Qual tempo é o mais forte do compasso?", "O primeiro", listOf("O primeiro", "O segundo", "O último", "Todos iguais")),
        )
        val (prompt, answer, pool) = facts.random(random)
        return build(
            prompt,
            answer,
            pool,
            "Compasso agrupa os tempos: 2/4 (samba, marcha), 3/4 (valsa), 4/4 (pop, rock). O 1º tempo é o forte.",
            random,
        )
    }

    private fun tempo(random: Random): QuizQuestion {
        val bpm = listOf(60, 80, 90, 100, 120, 140, 150).random(random)
        return when (random.nextInt(3)) {
            0 -> build(
                "A $bpm BPM, quantas batidas cabem em 30 segundos?",
                "${bpm / 2}",
                listOf("${bpm / 2}", "$bpm", "${bpm / 4}", "${bpm * 2}", "${bpm / 2 + 10}"),
                "BPM = batidas por minuto. Em meio minuto cabe metade: $bpm ÷ 2 = ${bpm / 2}.",
                random,
            )
            1 -> build(
                "Qual andamento é o mais rápido?",
                "Presto",
                listOf("Largo", "Adagio", "Andante", "Allegro", "Presto"),
                "Do lento ao rápido: Largo, Adagio, Andante, Allegro, Presto.",
                random,
            )
            else -> build(
                "A 60 BPM, cada batida dura…",
                "1 segundo",
                listOf("1 segundo", "½ segundo", "2 segundos", "¼ de segundo"),
                "60 batidas por minuto = 1 por segundo. A 120 BPM, cada batida dura ½ segundo.",
                random,
            )
        }
    }

    private fun notes(chord: Chord) = TheoryPolicy.chordNotes(chord).joinToString(" – ") { name(it) }

    private fun noteNames(random: Random): QuizQuestion {
        val pc = naturals.random(random)
        return if (random.nextBoolean()) {
            build(
                "Como se escreve ${NotePolicy.solfege(pc)} na cifra?",
                name(pc),
                naturals.map { name(it) },
                "${NotePolicy.solfege(pc)} = ${name(pc)}. A cifra vai de A (Lá) até G (Sol).",
                random,
            )
        } else {
            build(
                "A letra ${name(pc)} é qual nota?",
                NotePolicy.solfege(pc),
                naturals.map { NotePolicy.solfege(it) },
                "${name(pc)} = ${NotePolicy.solfege(pc)}. C D E F G A B = Dó Ré Mi Fá Sol Lá Si.",
                random,
            )
        }
    }

    private fun sharps(random: Random): QuizQuestion {
        val pc = random.nextInt(12)
        return when (random.nextInt(3)) {
            0 -> build(
                "Meio tom acima de ${name(pc)} é…",
                name(pc + 1),
                listOf(name(pc + 2), name(pc - 1), name(pc + 3), name(pc)),
                "Meio tom é a menor distância: uma casa no violão. ${name(pc)} → ${name(pc + 1)}.",
                random,
            )
            1 -> build(
                "Meio tom abaixo de ${name(pc)} é…",
                name(pc - 1),
                listOf(name(pc - 2), name(pc + 1), name(pc - 3), name(pc)),
                "Uma casa para trás: ${name(pc)} → ${name(pc - 1)}.",
                random,
            )
            else -> {
                val black = flats.keys.random(random)
                build(
                    "${name(black)} é a mesma nota que…",
                    flats.getValue(black),
                    flats.values.toList() + listOf("${name(black + 1)}♯"),
                    "${name(black)} e ${flats.getValue(black)} são o mesmo som com nomes diferentes.",
                    random,
                )
            }
        }
    }

    private fun fretboard(random: Random): QuizQuestion {
        val strings = Instrument.GUITAR.strings
        val string = random.nextInt(strings.size)
        val fret = random.nextInt(0, 8)
        val pc = strings[string] + fret
        return build(
            "Na ${CagedPolicy.stringLabel(string)} (${name(strings[string])}), casa $fret, que nota soa?",
            name(pc),
            listOf(name(pc + 1), name(pc - 1), name(pc + 2), name(pc - 2), name(pc + 5)),
            "Corda ${name(strings[string])} solta + $fret casas = ${name(pc)}.",
            random,
            QuizVisual.Spot(strings, string, fret),
        )
    }

    private fun intervalEar(random: Random): QuizQuestion {
        val (semitones, label) = intervals.random(random)
        val base = random.nextInt(55, 65)
        return build(
            "Que intervalo você ouviu?",
            label,
            intervals.map { it.second },
            intervalHints.getValue(semitones),
            random,
            QuizVisual.Sound(listOf(base, base + semitones), together = false),
        )
    }

    private fun quality(random: Random): QuizQuestion {
        val type = if (random.nextInt(10) < 7) listOf(ChordType.MAJOR, ChordType.MINOR).random(random) else listOf(ChordType.DIM, ChordType.AUG).random(random)
        val chord = Chord(random.nextInt(12), type)
        return build(
            "Ouça o acorde. Ele é…",
            type.label,
            listOf(ChordType.MAJOR, ChordType.MINOR, ChordType.DIM, ChordType.AUG).map { it.label },
            "Era ${TheoryPolicy.chordName(chord)} (${type.label.lowercase()}): ${notes(chord)}.",
            random,
            QuizVisual.Sound(TheoryPolicy.voiced(chord), together = true),
        )
    }

    private fun triads(random: Random): QuizQuestion {
        val chord = Chord(keys.random(random), listOf(ChordType.MAJOR, ChordType.MINOR).random(random))
        val pool = listOf(ChordType.MAJOR, ChordType.MINOR, ChordType.DIM, ChordType.AUG, ChordType.SUS4).map { notes(Chord(chord.root, it)) } +
            notes(Chord(chord.root + 2, chord.type))
        val third = if (chord.type == ChordType.MAJOR) "3ª maior" else "3ª menor"
        return build(
            "Quais notas formam ${TheoryPolicy.chordName(chord)}?",
            notes(chord),
            pool,
            "${TheoryPolicy.chordName(chord)} = tônica + $third + 5ª justa.",
            random,
        )
    }

    private fun sevenths(random: Random): QuizQuestion {
        val types = listOf(ChordType.MAJ7, ChordType.DOM7, ChordType.MIN7, ChordType.MIN7B5)
        val chord = Chord(keys.random(random), types.random(random))
        return build(
            "Que acorde tem as notas ${notes(chord)}?",
            TheoryPolicy.chordName(chord),
            (types + ChordType.MAJOR + ChordType.MIN6).map { TheoryPolicy.chordName(Chord(chord.root, it)) },
            "${TheoryPolicy.chordName(chord)} = ${chord.type.label.lowercase()}.",
            random,
        )
    }

    private fun diagrams(random: Random): QuizQuestion {
        val strings = Instrument.GUITAR.strings
        val chord = Chord(keys.random(random), listOf(ChordType.MAJOR, ChordType.MINOR, ChordType.DOM7).random(random))
        val shape = ChordShapePolicy.shapes(strings, chord, 1).firstOrNull() ?: return triads(random)
        val pool = listOf(ChordType.MAJOR, ChordType.MINOR, ChordType.DOM7).map { TheoryPolicy.chordName(Chord(chord.root, it)) } +
            keys.filter { it != chord.root }.map { TheoryPolicy.chordName(Chord(it, chord.type)) }
        return build(
            "Que acorde é este?",
            TheoryPolicy.chordName(chord),
            pool,
            "A bolinha amarela é a tônica ${name(chord.root)}. Notas: ${notes(chord)}.",
            random,
            QuizVisual.Diagram(shape, strings, chord.root),
        )
    }

    private fun outsider(root: Int, scale: ScaleKind, title: String, random: Random): QuizQuestion {
        val inside = TheoryPolicy.scaleNotes(root, scale)
        val outside = (0 until 12).filter { it !in inside }
        val odd = outside.random(random)
        val pool = inside.drop(1).shuffled(random).take(3).map { name(it) }
        return build(
            "Qual destas notas NÃO está em $title?",
            name(odd),
            pool,
            "$title: ${inside.joinToString(" ") { name(it) }}.",
            random,
        )
    }

    private fun majorScale(random: Random): QuizQuestion {
        val root = (keys + 10).random(random)
        return outsider(root, ScaleKind.IONIAN, "${name(root)} maior", random)
    }

    private fun steps(random: Random): QuizQuestion {
        if (random.nextInt(3) == 0) {
            val formula = { kind: ScaleKind -> TheoryPolicy.steps(kind).joinToString(" ") }
            return build(
                "Qual é a fórmula da escala maior?",
                formula(ScaleKind.IONIAN),
                listOf(ScaleKind.DORIAN, ScaleKind.AEOLIAN, ScaleKind.MIXOLYDIAN, ScaleKind.LYDIAN).map(formula),
                "T T st T T T st: os semitons ficam entre a 3ª–4ª e a 7ª–8ª notas.",
                random,
            )
        }
        val from = naturals.indices.random(random)
        val a = naturals[from]
        val b = naturals[(from + 1) % naturals.size]
        val gap = TheoryPolicy.pc(b - a)
        val answer = if (gap == 1) "Semitom" else "Tom"
        return build(
            "De ${name(a)} para ${name(b)}: tom ou semitom?",
            answer,
            listOf("Tom", "Semitom", "Tom e meio"),
            "Só E–F e B–C são semitons entre notas naturais. O resto é tom.",
            random,
            size = 3,
        )
    }

    private fun pentatonic(random: Random): QuizQuestion {
        val scale = listOf(ScaleKind.MINOR_PENTATONIC, ScaleKind.MAJOR_PENTATONIC).random(random)
        val root = keys.random(random)
        val inside = TheoryPolicy.scaleNotes(root, scale)
        val pick = inside.drop(1).random(random)
        val title = "${scale.label.lowercase()} de ${name(root)}"
        return build(
            "Qual destas notas está na $title?",
            name(pick),
            (0 until 12).filter { it !in inside }.map { name(it) },
            "${scale.label} de ${name(root)}: ${inside.joinToString(" ") { name(it) }}.",
            random,
        )
    }

    private fun modeDegrees(random: Random): QuizQuestion {
        val index = TheoryPolicy.MODES.indices.random(random)
        val mode = TheoryPolicy.MODES[index]
        return if (random.nextBoolean()) {
            build(
                "Tocando a escala maior a partir do grau ${TheoryPolicy.roman(index)}, você ouve o modo…",
                mode.label,
                TheoryPolicy.MODES.map { it.label },
                "Grau ${TheoryPolicy.roman(index)} → ${mode.label}. Mesmas notas, outro centro.",
                random,
            )
        } else {
            val major = naturals.random(random)
            val root = TheoryPolicy.pc(major + ScaleKind.IONIAN.intervals[index])
            build(
                "${name(root)} ${mode.label} usa as mesmas notas de qual escala maior?",
                "${name(major)} maior",
                naturals.map { "${name(it)} maior" },
                "${mode.label} começa no grau ${TheoryPolicy.roman(index)}: ${name(root)} é o grau ${TheoryPolicy.roman(index)} de ${name(major)} maior.",
                random,
            )
        }
    }

    private fun modeColor(random: Random): QuizQuestion {
        val mode = TheoryPolicy.MODES.random(random)
        return if (random.nextBoolean()) {
            build(
                "Qual é a nota característica do ${mode.label}?",
                TheoryPolicy.modeColor(mode),
                TheoryPolicy.MODES.map { TheoryPolicy.modeColor(it) },
                mode.mood,
                random,
            )
        } else {
            build(
                "Que modo tem ${TheoryPolicy.modeColor(mode)} como nota característica?",
                mode.label,
                TheoryPolicy.MODES.map { it.label },
                mode.mood,
                random,
            )
        }
    }

    private fun modeMood(random: Random): QuizQuestion {
        val mode = TheoryPolicy.MODES.random(random)
        val start = TheoryPolicy.ROOT_OCTAVE_MIDI + 12 + 2
        val up = mode.intervals.map { start + it } + (start + 12)
        return build(
            "Ouça o modo em Ré e escolha qual é.",
            mode.label,
            TheoryPolicy.MODES.map { it.label },
            "${mode.label}: ${mode.mood}",
            random,
            QuizVisual.Sound(up, together = false),
        )
    }

    private fun cagedShapes(random: Random): QuizQuestion {
        val letter = CagedPolicy.ORDER.random(random)
        val root = keys.random(random)
        val caged = CagedPolicy.shape(root, letter)
        return build(
            "Este ${name(root)} usa qual forma do CAGED?",
            "Forma de $letter",
            CagedPolicy.ORDER.map { "Forma de $it" },
            "Forma de $letter: tônica na ${CagedPolicy.stringLabel(caged.rootString)}, casa ${caged.rootFret}.",
            random,
            QuizVisual.Diagram(caged.shape, Instrument.GUITAR.strings, root),
        )
    }

    private fun cagedOrder(random: Random): QuizQuestion {
        val letter = CagedPolicy.ORDER.random(random)
        return build(
            "Subindo o braço, depois da forma de $letter vem a forma de…",
            CagedPolicy.next(letter),
            CagedPolicy.ORDER,
            "A ordem é C → A → G → E → D e volta para C. Por isso o nome CAGED.",
            random,
        )
    }

    private fun cagedMove(random: Random): QuizQuestion {
        val letter = listOf("E", "A", "E", "A", "D").random(random)
        val root = random.nextInt(12)
        val caged = CagedPolicy.shape(root, letter)
        return build(
            "Forma de $letter com a tônica na ${CagedPolicy.stringLabel(caged.rootString)}, casa ${caged.rootFret}. Que acorde soa?",
            name(root),
            listOf(name(root + 1), name(root - 1), name(root + 2), name(root - 2), name(root + 5)),
            "${name(Instrument.GUITAR.strings[caged.rootString])} solta + ${caged.rootFret} casas = ${name(root)}.",
            random,
            QuizVisual.Diagram(caged.shape, Instrument.GUITAR.strings, root),
        )
    }

    private fun field(random: Random): QuizQuestion {
        val key = keys.random(random)
        val chords = TheoryPolicy.harmonicField(key, ScaleKind.IONIAN)
        val index = random.nextInt(1, 7)
        val names = chords.map { TheoryPolicy.chordName(it) }
        return build(
            "No campo harmônico de ${name(key)} maior, qual é o grau ${TheoryPolicy.roman(index)}?",
            names[index],
            names,
            names.mapIndexed { i, it -> "${TheoryPolicy.roman(i)} $it" }.joinToString(" · "),
            random,
        )
    }

    private fun progressions(random: Random): QuizQuestion {
        val style = MusicStyle.entries.random(random)
        val key = keys.random(random)
        val line = { root: Int -> TheoryPolicy.progression(root, style).joinToString(" – ") { TheoryPolicy.chordName(it) } }
        return build(
            "${style.label} (${style.formula}) no tom de ${name(key)}:",
            line(key),
            keys.filter { it != key }.map(line),
            "${style.formula} em ${name(key)} = ${line(key)}.",
            random,
        )
    }
}

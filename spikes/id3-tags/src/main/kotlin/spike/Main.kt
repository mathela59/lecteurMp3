package spike

import com.mpatric.mp3agic.ID3v24Tag as MID3v24Tag
import com.mpatric.mp3agic.Mp3File
import org.jaudiotagger.audio.AudioFileIO
import org.jaudiotagger.audio.mp3.MP3File
import org.jaudiotagger.tag.id3.ID3v23Tag
import org.jaudiotagger.tag.id3.ID3v24Tag
import org.jaudiotagger.tag.FieldKey
import org.jaudiotagger.tag.TagOptionSingleton
import org.jaudiotagger.tag.id3.valuepair.ImageFormats
import org.jaudiotagger.tag.images.AndroidArtwork
import org.jaudiotagger.tag.reference.ID3V2Version
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.security.MessageDigest
import java.util.logging.Level
import java.util.logging.Logger
import kotlin.system.measureNanoTime

// ---------------------------------------------------------------------------
// Petit harnais de résultats
// ---------------------------------------------------------------------------
data class Check(val lib: String, val name: String, val ok: Boolean, val detail: String)

val results = mutableListOf<Check>()

fun check(lib: String, name: String, block: () -> String) {
    val r = try {
        Check(lib, name, true, block())
    } catch (e: Throwable) {
        Check(lib, name, false, "${e::class.simpleName}: ${e.message}")
    }
    results += r
    println("[${if (r.ok) "OK" else "KO"}] $lib · $name — ${r.detail}")
}

fun require(cond: Boolean, msg: () -> String) {
    if (!cond) throw AssertionError(msg())
}

// ---------------------------------------------------------------------------
// Outils sur les fichiers MP3 (indépendants des deux bibliothèques)
// ---------------------------------------------------------------------------
fun id3v2Version(f: File): String {
    val h = f.inputStream().use { it.readNBytes(4) }
    return if (h.size == 4 && String(h, 0, 3, Charsets.ISO_8859_1) == "ID3") "2.${h[3]}" else "aucun"
}

/** Octets audio : sans le tag ID3v2 de tête ni le tag ID3v1 de fin. */
fun audioPayload(f: File): ByteArray {
    val b = f.readBytes()
    var start = 0
    if (b.size > 10 && String(b, 0, 3, Charsets.ISO_8859_1) == "ID3") {
        val size = ((b[6].toInt() and 0x7f) shl 21) or ((b[7].toInt() and 0x7f) shl 14) or
            ((b[8].toInt() and 0x7f) shl 7) or (b[9].toInt() and 0x7f)
        val footer = if (b[5].toInt() and 0x10 != 0) 10 else 0
        start = 10 + size + footer
    }
    // jaudiotagger ajoute parfois du padding (zéros) avant la première trame
    while (start < b.size && b[start] == 0.toByte()) start++
    var end = b.size
    if (end - 128 >= start && String(b, end - 128, 3, Charsets.ISO_8859_1) == "TAG") end -= 128
    return b.copyOfRange(start, end)
}

fun sha(bytes: ByteArray): String =
    MessageDigest.getInstance("SHA-256").digest(bytes).take(6).joinToString("") { "%02x".format(it) }

/** L'en-tête Xing/Info (LAME) est-il toujours dans la première trame audio ? */
fun hasXingHeader(f: File): Boolean {
    val p = audioPayload(f)
    val head = String(p, 0, minOf(p.size, 400), Charsets.ISO_8859_1)
    return head.contains("Xing") || head.contains("Info")
}

val WEIRD_TITLE = "Œuvre « été » — 日本語 ✓"

// ---------------------------------------------------------------------------
fun main(args: Array<String>) {
    val fixtures = File(args.getOrElse(0) { "fixtures" })
    val work = File("build/work").apply { deleteRecursively(); mkdirs() }
    Logger.getLogger("org.jaudiotagger").level = Level.OFF
    // Mode Android : jaudiotagger n'utilise plus ImageIO/AWT pour les pochettes
    TagOptionSingleton.getInstance().isAndroid = true
    val cover = File(fixtures, "cover.png").readBytes()

    fun copy(name: String, to: String): File =
        File(work, to).also { File(fixtures, name).copyTo(it, overwrite = true) }

    jaudiotagger(::copy, cover, work)
    mp3agic(::copy, cover)

    println()
    println("=== Synthèse ===")
    results.groupBy { it.lib }.forEach { (lib, rs) ->
        println("$lib : ${rs.count { it.ok }}/${rs.size} OK")
        rs.filter { !it.ok }.forEach { println("   KO ${it.name} — ${it.detail}") }
    }
    File("build/results.tsv").writeText(
        results.joinToString("\n") { "${it.lib}\t${it.name}\t${if (it.ok) "OK" else "KO"}\t${it.detail}" }
    )
}

// ---------------------------------------------------------------------------
// jaudiotagger
// ---------------------------------------------------------------------------
fun jaudiotagger(copy: (String, String) -> File, cover: ByteArray, work: File) {
    val L = "jaudiotagger"

    check(L, "Lecture tags lame (v2.3, accents, pochette)") {
        val tag = AudioFileIO.read(copy("f_v23.mp3", "j_read.mp3")).tag
        val title = tag.getFirst(FieldKey.TITLE)
        val genre = tag.getFirst(FieldKey.GENRE)
        val art = tag.firstArtwork
        require(title == "Marées lentes") { "titre lu : $title" }
        require(tag.getFirst(FieldKey.TRACK) == "2" && tag.getFirst(FieldKey.TRACK_TOTAL) == "10") {
            "piste : ${tag.getFirst(FieldKey.TRACK)}/${tag.getFirst(FieldKey.TRACK_TOTAL)}"
        }
        require(art != null && art.binaryData.contentEquals(cover)) { "pochette absente ou différente" }
        "titre=$title, genre=$genre, pochette ${art!!.mimeType} ${art.binaryData.size} o"
    }

    fun writeAll(src: String, dst: String, v24: Boolean): File {
        TagOptionSingleton.getInstance().iD3V2Version = if (v24) ID3V2Version.ID3_V24 else ID3V2Version.ID3_V23
        val f = copy(src, dst)
        val af = AudioFileIO.read(f)
        // Un tag existant garde sa version : iD3V2Version ne vaut que pour les tags créés.
        // Pour forcer la version, il faut convertir explicitement.
        if (af is MP3File && af.hasID3v2Tag()) {
            val cur = af.iD3v2Tag
            if (v24 && cur !is ID3v24Tag) af.iD3v2Tag = ID3v24Tag(cur)
            if (!v24 && cur !is ID3v23Tag) af.iD3v2Tag = ID3v23Tag(cur)
        }
        val tag = af.tagOrCreateAndSetDefault
        tag.setField(FieldKey.TITLE, WEIRD_TITLE)
        tag.setField(FieldKey.ARTIST, "Anouk Vales")
        tag.setField(FieldKey.ALBUM, "Sept rivières")
        tag.setField(FieldKey.ALBUM_ARTIST, "Anouk Vales")
        tag.setField(FieldKey.TRACK, "3")
        tag.setField(FieldKey.TRACK_TOTAL, "12")
        tag.setField(FieldKey.DISC_NO, "1")
        tag.setField(FieldKey.YEAR, "2019")
        tag.setField(FieldKey.GENRE, "Chanson française")
        tag.setField(FieldKey.COMPOSER, "Inès Moreau")
        tag.setField(FieldKey.COMMENT, "Commentaire avec accents : àéèùç")
        tag.deleteArtworkField()
        val art = AndroidArtwork().apply {
            binaryData = cover
            mimeType = ImageFormats.MIME_TYPE_PNG
            pictureType = 3 // couverture avant
            description = ""
        }
        tag.setField(art)
        af.commit()
        return f
    }

    fun verifyRewrite(src: String, f: File, expectVersion: String): String {
        val before = sha(audioPayload(File("fixtures", src)))
        val after = sha(audioPayload(f))
        val v = id3v2Version(f)
        val t = AudioFileIO.read(f).tag
        require(v == expectVersion) { "version écrite $v, attendue $expectVersion" }
        require(t.getFirst(FieldKey.TITLE) == WEIRD_TITLE) { "titre relu : ${t.getFirst(FieldKey.TITLE)}" }
        require(t.getFirst(FieldKey.COMPOSER) == "Inès Moreau") { "compositeur relu : ${t.getFirst(FieldKey.COMPOSER)}" }
        require(t.firstArtwork?.binaryData?.contentEquals(cover) == true) { "pochette relue différente" }
        require(before == after) { "audio modifié : $before → $after" }
        // relecture croisée par mp3agic
        val m = Mp3File(f.path).id3v2Tag
        require(m.title == WEIRD_TITLE) { "mp3agic relit le titre : ${m.title}" }
        require(m.albumImage?.contentEquals(cover) == true) { "mp3agic ne relit pas la pochette" }
        return "ID3v$v, audio intact ($after), relu par mp3agic"
    }

    check(L, "Écriture complète ID3v2.4 (Unicode, pochette)") {
        verifyRewrite("f_v23.mp3", writeAll("f_v23.mp3", "j_w24.mp3", v24 = true), "2.4")
    }
    check(L, "Écriture complète ID3v2.3 (Unicode, pochette)") {
        verifyRewrite("f_v23.mp3", writeAll("f_v23.mp3", "j_w23.mp3", v24 = false), "2.3")
    }
    check(L, "Création de tag sur un fichier sans tag") {
        verifyRewrite("f_notag.mp3", writeAll("f_notag.mp3", "j_notag.mp3", v24 = true), "2.4")
    }
    check(L, "Fichier ID3v1 seul : lecture puis ajout v2.4") {
        val f = copy("f_v1only.mp3", "j_v1.mp3")
        val t1 = AudioFileIO.read(f).tag.getFirst(FieldKey.TITLE)
        require(t1 == "Titre v1") { "titre v1 lu : $t1" }
        verifyRewrite("f_v1only.mp3", writeAll("f_v1only.mp3", "j_v1.mp3", v24 = true), "2.4") + ", v1 lu : $t1"
    }
    check(L, "VBR : en-tête Xing/LAME conservé (gapless)") {
        val f = writeAll("f_vbr.mp3", "j_vbr.mp3", v24 = true)
        require(hasXingHeader(File("fixtures/f_vbr.mp3"))) { "fixture sans Xing" }
        require(hasXingHeader(f)) { "en-tête Xing perdu" }
        verifyRewrite("f_vbr.mp3", f, "2.4") + ", Xing présent"
    }
    check(L, "Suppression de la pochette") {
        TagOptionSingleton.getInstance().iD3V2Version = ID3V2Version.ID3_V24
        val f = copy("f_v23.mp3", "j_noart.mp3")
        val af = AudioFileIO.read(f)
        af.tag.deleteArtworkField()
        af.commit()
        require(AudioFileIO.read(f).tag.firstArtwork == null) { "pochette toujours là" }
        "pochette retirée"
    }
    check(L, "Écriture sûre : copie temporaire .mp3 puis remplacement atomique") {
        val target = copy("f_v23.mp3", "j_atomic.mp3")
        val tmp = File(work, ".j_atomic.tmp.mp3") // l'extension .mp3 est requise par jaudiotagger
        target.copyTo(tmp, overwrite = true)
        val af = AudioFileIO.read(tmp)
        af.tag.setField(FieldKey.TITLE, "Titre atomique")
        af.commit()
        Files.move(tmp.toPath(), target.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
        val t = AudioFileIO.read(target).tag.getFirst(FieldKey.TITLE)
        require(t == "Titre atomique" && !tmp.exists()) { "titre $t, tmp restant ${tmp.exists()}" }
        "OK (piège : le fichier temporaire doit garder l'extension .mp3)"
    }
    check(L, "Performances (200 fichiers)") {
        val files = (1..200).map { copy("f_v23.mp3", "perf_j_$it.mp3") }
        val readNs = measureNanoTime { files.forEach { AudioFileIO.read(it).tag.getFirst(FieldKey.TITLE) } }
        val writeNs = measureNanoTime {
            files.forEach { val af = AudioFileIO.read(it); af.tag.setField(FieldKey.TITLE, "x"); af.commit() }
        }
        "lecture %.1f ms/fichier, écriture %.1f ms/fichier (JVM poste de dev)".format(
            readNs / 1e6 / files.size, writeNs / 1e6 / files.size
        )
    }
}

// ---------------------------------------------------------------------------
// mp3agic
// ---------------------------------------------------------------------------
fun mp3agic(copy: (String, String) -> File, cover: ByteArray) {
    val L = "mp3agic"

    check(L, "Lecture tags lame (v2.3, accents, pochette)") {
        val t = Mp3File(copy("f_v23.mp3", "m_read.mp3").path).id3v2Tag
        require(t.title == "Marées lentes") { "titre lu : ${t.title}" }
        require(t.albumImage?.contentEquals(cover) == true) { "pochette absente ou différente" }
        "titre=${t.title}, piste=${t.track}, genre=${t.genreDescription}, pochette ${t.albumImageMimeType}"
    }

    fun writeAll(src: String, dst: String): File {
        val inFile = copy(src, "in_$dst")
        val mp3 = Mp3File(inFile.path)
        val tag = MID3v24Tag()
        tag.title = WEIRD_TITLE
        tag.artist = "Anouk Vales"
        tag.album = "Sept rivières"
        tag.albumArtist = "Anouk Vales"
        tag.track = "3/12"
        tag.partOfSet = "1"
        tag.year = "2019"
        tag.genreDescription = "Chanson française"
        tag.composer = "Inès Moreau"
        tag.setAlbumImage(cover, "image/png")
        mp3.removeId3v1Tag()
        mp3.id3v2Tag = tag
        val out = File(inFile.parentFile, dst)
        mp3.save(out.path) // mp3agic écrit toujours un NOUVEAU fichier
        return out
    }

    fun verify(src: String, f: File): String {
        val before = sha(audioPayload(File("fixtures", src)))
        val after = sha(audioPayload(f))
        val t = Mp3File(f.path).id3v2Tag
        require(t.title == WEIRD_TITLE) { "titre relu : ${t.title}" }
        require(t.composer == "Inès Moreau") { "compositeur relu : ${t.composer}" }
        require(before == after) { "audio modifié : $before → $after" }
        val j = AudioFileIO.read(f).tag
        require(j.getFirst(FieldKey.TITLE) == WEIRD_TITLE) { "jaudiotagger relit le titre : ${j.getFirst(FieldKey.TITLE)}" }
        return "ID3v${id3v2Version(f)}, audio intact, relu par jaudiotagger"
    }

    check(L, "Écriture complète ID3v2.4 (Unicode, pochette)") { verify("f_v23.mp3", writeAll("f_v23.mp3", "m_w24.mp3")) }
    check(L, "Création de tag sur un fichier sans tag") { verify("f_notag.mp3", writeAll("f_notag.mp3", "m_notag.mp3")) }
    check(L, "VBR : en-tête Xing/LAME conservé (gapless)") {
        val f = writeAll("f_vbr.mp3", "m_vbr.mp3")
        require(hasXingHeader(f)) { "en-tête Xing perdu" }
        verify("f_vbr.mp3", f) + ", Xing présent"
    }
    check(L, "Performances (200 fichiers)") {
        val files = (1..200).map { copy("f_v23.mp3", "perf_m_$it.mp3") }
        val readNs = measureNanoTime { files.forEach { Mp3File(it.path).id3v2Tag.title } }
        val writeNs = measureNanoTime {
            files.forEach {
                val m = Mp3File(it.path); m.id3v2Tag.title = "x"; m.save(it.path + ".new.mp3")
            }
        }
        "lecture %.1f ms/fichier, écriture %.1f ms/fichier (JVM poste de dev)".format(
            readNs / 1e6 / files.size, writeNs / 1e6 / files.size
        )
    }
}

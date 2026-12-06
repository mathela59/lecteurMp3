package spike.id3

import android.app.Activity
import android.media.MediaMetadataRetriever
import android.media.MediaScannerConnection
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.widget.TextView
import org.jaudiotagger.audio.AudioFileIO
import org.jaudiotagger.audio.mp3.MP3File
import org.jaudiotagger.tag.FieldKey
import org.jaudiotagger.tag.TagOptionSingleton
import org.jaudiotagger.tag.id3.ID3v24Tag
import org.jaudiotagger.tag.id3.valuepair.ImageFormats
import org.jaudiotagger.tag.id3.valuepair.TextEncoding
import org.jaudiotagger.tag.images.AndroidArtwork
import org.jaudiotagger.tag.reference.ID3V2Version
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.security.MessageDigest
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.logging.Level
import java.util.logging.Logger
import kotlin.system.measureNanoTime

/**
 * Phase 2 du spike GIRA-217 : rejoue les tests jaudiotagger sous ART, en build release minifié par R8,
 * puis vérifie que le MediaStore relit les tags modifiés.
 *
 * Les fixtures sont poussées dans /sdcard/Music/spike/src/ ; les copies de travail vont dans /sdcard/Music/spike/work/.
 * Résultats : logcat (tag SPIKE) et /sdcard/Music/spike/results.tsv.
 */
class MainActivity : Activity() {

    private val root = File(Environment.getExternalStorageDirectory(), "Music/spike")
    private val src = File(root, "src")
    private val work = File(root, "work")
    private val lines = mutableListOf<String>()
    private lateinit var view: TextView

    private val weirdTitle = "Œuvre « été » — 日本語 ✓"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        view = TextView(this).apply { setPadding(32, 96, 32, 32); textSize = 12f }
        setContentView(view)
        Thread { runAll() }.start()
    }

    // --- harnais ------------------------------------------------------------
    private fun check(name: String, block: () -> String) {
        val (ok, detail) = try {
            true to block()
        } catch (e: Throwable) {
            false to "${e::class.java.name}: ${e.message}"
        }
        val line = "${if (ok) "OK" else "KO"}\t$name\t$detail"
        lines += line
        Log.i("SPIKE", line)
        runOnUiThread { view.text = lines.joinToString("\n\n") }
    }

    private fun require(cond: Boolean, msg: () -> String) {
        if (!cond) throw AssertionError(msg())
    }

    private fun copy(name: String, to: String): File =
        File(work, to).also { File(src, name).copyTo(it, overwrite = true) }

    private fun id3v2Version(f: File): String {
        val h = f.inputStream().use { it.readNBytes(4) }
        return if (h.size == 4 && String(h, 0, 3, Charsets.ISO_8859_1) == "ID3") "2.${h[3]}" else "aucun"
    }

    private fun audioPayload(f: File): ByteArray {
        val b = f.readBytes()
        var start = 0
        if (b.size > 10 && String(b, 0, 3, Charsets.ISO_8859_1) == "ID3") {
            val size = ((b[6].toInt() and 0x7f) shl 21) or ((b[7].toInt() and 0x7f) shl 14) or
                ((b[8].toInt() and 0x7f) shl 7) or (b[9].toInt() and 0x7f)
            start = 10 + size + if (b[5].toInt() and 0x10 != 0) 10 else 0
        }
        while (start < b.size && b[start] == 0.toByte()) start++
        var end = b.size
        if (end - 128 >= start && String(b, end - 128, 3, Charsets.ISO_8859_1) == "TAG") end -= 128
        return b.copyOfRange(start, end)
    }

    private fun sha(b: ByteArray) =
        MessageDigest.getInstance("SHA-256").digest(b).take(6).joinToString("") { "%02x".format(it) }

    private fun hasXing(f: File): Boolean {
        val p = audioPayload(f)
        val head = String(p, 0, minOf(p.size, 400), Charsets.ISO_8859_1)
        return head.contains("Xing") || head.contains("Info")
    }

    // --- tests --------------------------------------------------------------
    private fun runAll() {
        Logger.getLogger("org.jaudiotagger").level = Level.OFF
        TagOptionSingleton.getInstance().isAndroid = true
        TagOptionSingleton.getInstance().iD3V2Version = ID3V2Version.ID3_V23 // politique : v2.3 pour les nouveaux tags
        val unicode = intent.getBooleanExtra("unicode", false)
        if (unicode) {
            // Toujours écrire en Unicode : sinon jaudiotagger écrit en ISO-8859-1 dès que c'est possible
            TagOptionSingleton.getInstance().id3v23DefaultTextEncoding = TextEncoding.UTF_16
            TagOptionSingleton.getInstance().id3v24DefaultTextEncoding = TextEncoding.UTF_8
            TagOptionSingleton.getInstance().isResetTextEncodingForExistingFrames = true
        }
        Log.i("SPIKE", "MODE unicode=$unicode")
        work.deleteRecursively(); work.mkdirs()
        val cover = File(src, "cover.png").readBytes()

        check("Environnement") {
            require(Environment.isExternalStorageManager()) { "accès à tous les fichiers non accordé" }
            "Android ${android.os.Build.VERSION.RELEASE} (API ${android.os.Build.VERSION.SDK_INT}), " +
                "minifié=${!BuildConfigProbe.isClassNamePreserved()}"
        }

        check("Lecture tags lame (v2.3, accents, pochette)") {
            val tag = AudioFileIO.read(copy("f_v23.mp3", "a_read.mp3")).tag
            require(tag.getFirst(FieldKey.TITLE) == "Marées lentes") { "titre : ${tag.getFirst(FieldKey.TITLE)}" }
            require(tag.firstArtwork?.binaryData?.contentEquals(cover) == true) { "pochette différente" }
            "titre=${tag.getFirst(FieldKey.TITLE)}, genre=${tag.getFirst(FieldKey.GENRE)}"
        }

        fun writeAll(srcName: String, dst: String, forceV24: Boolean = false): File {
            val f = copy(srcName, dst)
            val af = AudioFileIO.read(f)
            if (forceV24 && af is MP3File && af.hasID3v2Tag() && af.iD3v2Tag !is ID3v24Tag) {
                af.iD3v2Tag = ID3v24Tag(af.iD3v2Tag)
            }
            val tag = af.tagOrCreateAndSetDefault
            tag.setField(FieldKey.TITLE, weirdTitle)
            tag.setField(FieldKey.ARTIST, "Anouk Vales")
            tag.setField(FieldKey.ALBUM, "Sept rivières")
            tag.setField(FieldKey.ALBUM_ARTIST, "Anouk Vales")
            tag.setField(FieldKey.TRACK, "3")
            tag.setField(FieldKey.YEAR, "2019")
            tag.setField(FieldKey.GENRE, "Chanson française")
            tag.setField(FieldKey.COMPOSER, "Inès Moreau")
            tag.deleteArtworkField()
            tag.setField(AndroidArtwork().apply {
                binaryData = cover; mimeType = ImageFormats.MIME_TYPE_PNG; pictureType = 3; description = ""
            })
            af.commit()
            return f
        }

        fun verify(srcName: String, f: File, version: String): String {
            val t = AudioFileIO.read(f).tag
            require(id3v2Version(f) == version) { "version ${id3v2Version(f)}, attendue $version" }
            require(t.getFirst(FieldKey.TITLE) == weirdTitle) { "titre relu : ${t.getFirst(FieldKey.TITLE)}" }
            require(t.firstArtwork?.binaryData?.contentEquals(cover) == true) { "pochette relue différente" }
            val before = sha(audioPayload(File(src, srcName))); val after = sha(audioPayload(f))
            require(before == after) { "audio modifié $before → $after" }
            return "ID3v$version, audio intact"
        }

        check("Modification en gardant la version existante (v2.3)") {
            verify("f_v23.mp3", writeAll("f_v23.mp3", "a_keep23.mp3"), "2.3")
        }
        check("Conversion explicite en v2.4") {
            verify("f_v23.mp3", writeAll("f_v23.mp3", "a_conv24.mp3", forceV24 = true), "2.4")
        }
        check("Fichier sans tag : création en v2.3") {
            verify("f_notag.mp3", writeAll("f_notag.mp3", "a_notag.mp3"), "2.3")
        }
        check("Fichier ID3v1 seul : ajout d'un v2.3") {
            verify("f_v1only.mp3", writeAll("f_v1only.mp3", "a_v1.mp3"), "2.3")
        }
        check("VBR : en-tête Xing/LAME conservé") {
            val f = writeAll("f_vbr.mp3", "a_vbr.mp3")
            require(hasXing(f)) { "Xing perdu" }
            verify("f_vbr.mp3", f, "2.3") + ", Xing présent"
        }
        check("Suppression de la pochette") {
            val f = copy("f_v23.mp3", "a_noart.mp3")
            val af = AudioFileIO.read(f); af.tag.deleteArtworkField(); af.commit()
            require(AudioFileIO.read(f).tag.firstArtwork == null) { "pochette toujours là" }
            "pochette retirée"
        }
        check("Écriture sûre : temporaire .mp3 puis Files.move atomique (stockage partagé)") {
            val target = copy("f_v23.mp3", "a_atomic.mp3")
            val tmp = File(work, ".a_atomic.tmp.mp3")
            target.copyTo(tmp, overwrite = true)
            val af = AudioFileIO.read(tmp); af.tag.setField(FieldKey.TITLE, "Titre atomique"); af.commit()
            Files.move(tmp.toPath(), target.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
            require(AudioFileIO.read(target).tag.getFirst(FieldKey.TITLE) == "Titre atomique" && !tmp.exists()) { "échec" }
            "OK sur /sdcard (FUSE)"
        }
        check("Performances (50 fichiers sur /sdcard)") {
            val files = (1..50).map { copy("f_v23.mp3", "perf_$it.mp3") }
            val r = measureNanoTime { files.forEach { AudioFileIO.read(it).tag.getFirst(FieldKey.TITLE) } }
            val w = measureNanoTime {
                files.forEach { val af = AudioFileIO.read(it); af.tag.setField(FieldKey.TITLE, "x"); af.commit() }
            }
            "lecture %.1f ms, écriture %.1f ms par fichier".format(r / 1e6 / files.size, w / 1e6 / files.size)
        }

        // --- MediaStore ---------------------------------------------------------
        val lameRef = copy("f_v23.mp3", "a_lame_ref.mp3")
        val scanned = listOf("a_keep23.mp3", "a_conv24.mp3", "a_notag.mp3").map { File(work, it) } + lameRef
        check("Rescan MediaStore (MediaScannerConnection.scanFile)") {
            val latch = CountDownLatch(scanned.size)
            MediaScannerConnection.scanFile(this, scanned.map { it.path }.toTypedArray(), null) { _, _ -> latch.countDown() }
            require(latch.await(30, TimeUnit.SECONDS)) { "scan non terminé en 30 s" }
            "${scanned.size} fichiers rescannés"
        }
        check("MediaStore relit le fichier lame d'origine (référence)") {
            contentResolver.query(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                arrayOf(MediaStore.Audio.Media.TITLE, MediaStore.Audio.Media.GENRE),
                "${MediaStore.Audio.Media.DATA} = ?", arrayOf(lameRef.path), null)!!.use { c ->
                require(c.moveToFirst()) { "absent" }
                require(c.getString(0) == "Marées lentes") { "TITLE=[${c.getString(0)}]" }
                "TITLE=${c.getString(0)}, GENRE=${c.getString(1)}"
            }
        }
        scanned.filter { it != lameRef }.forEach { f ->
            check("MediaStore relit ${f.name}") {
                // Chaque champ écrit, comparé à ce que relisent le MediaStore et MediaMetadataRetriever
                val expected = linkedMapOf(
                    MediaStore.Audio.Media.TITLE to weirdTitle,
                    MediaStore.Audio.Media.ARTIST to "Anouk Vales",
                    MediaStore.Audio.Media.ALBUM to "Sept rivières",
                    MediaStore.Audio.Media.ALBUM_ARTIST to "Anouk Vales",
                    MediaStore.Audio.Media.GENRE to "Chanson française",
                    MediaStore.Audio.Media.COMPOSER to "Inès Moreau",
                )
                val bad = mutableListOf<String>()
                contentResolver.query(
                    MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, expected.keys.toTypedArray(),
                    "${MediaStore.Audio.Media.DATA} = ?", arrayOf(f.path), null,
                )!!.use { c ->
                    require(c.moveToFirst()) { "absent du MediaStore" }
                    expected.entries.forEachIndexed { i, (k, v) -> if (c.getString(i) != v) bad += "MediaStore.$k=[${c.getString(i)}]" }
                }
                val mmr = MediaMetadataRetriever().apply { setDataSource(f.path) }
                val mmrComposer = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_COMPOSER)
                val mmrAlbum = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)
                val pic = mmr.embeddedPicture; mmr.release()
                if (mmrComposer != "Inès Moreau") bad += "MMR.composer=[$mmrComposer]"
                if (mmrAlbum != "Sept rivières") bad += "MMR.album=[$mmrAlbum]"
                if (pic?.contentEquals(cover) != true) bad += "MMR.pochette différente"
                require(bad.isEmpty()) { bad.joinToString(", ") }
                "6 champs MediaStore + MMR corrects, pochette OK"
            }
        }

        File(root, "results.tsv").writeText(lines.joinToString("\n"))
        Log.i("SPIKE", "DONE ${lines.count { it.startsWith("OK") }}/${lines.size}")
    }
}

/** Indique si R8 a renommé les classes (preuve que le build testé est bien minifié). */
object BuildConfigProbe {
    fun isClassNamePreserved(): Boolean = BuildConfigProbe::class.java.name == "spike.id3.BuildConfigProbe"
}

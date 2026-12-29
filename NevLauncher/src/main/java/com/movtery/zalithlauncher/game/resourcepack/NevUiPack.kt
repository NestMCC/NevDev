/*
 * Nev Launcher — paket tekstur tampilan game yang mengikuti warna dan gaya launcher.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.movtery.zalithlauncher.game.resourcepack

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import androidx.core.graphics.ColorUtils
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.movtery.zalithlauncher.game.launch.MCOptions
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.ui.theme.DesignStyleType
import com.movtery.zalithlauncher.utils.logging.Logger
import com.movtery.zalithlauncher.game.version.installed.utils.isLowerVer
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream
import kotlin.math.max
import kotlin.math.min

private const val TAG = "NevUiPack"
private const val FILE_NAME = "nev-ui.zip"

/** Naikkan bila cara menggambar berubah agar paket lama dibuat ulang. */
private const val DRAW_VERSION = 2

private const val GUI = "assets/minecraft/textures/gui/"

/**
 * Membuat `resourcepacks/nev-ui.zip` dari tekstur GUI milik game itu sendiri (diwarnai ulang)
 * ditambah tombol bergaya sesuai gaya desain launcher, lalu mengaktifkannya di options.txt.
 * Harus dipanggil setelah [MCOptions.setup].
 */
object NevUiPack {

    fun apply(version: Version, clientJar: File) {
        runCatching {
            val mc = version.getVersionInfo()?.minecraftVersion ?: return
            val legacy = mc.isLowerVer("1.13")
            val entry = if (legacy) FILE_NAME else "file/$FILE_NAME"
            val gameDir = version.getGameDir()
            val pack = File(gameDir, "resourcepacks/$FILE_NAME")
            val signatureFile = File(gameDir, "config/nev-ui.sig")

            if (!AllSettings.gameUiTheme.getValue() || !clientJar.isFile) {
                if (pack.exists()) pack.delete()
                signatureFile.delete()
                setEnabled(entry, false)
                return
            }

            val style = AllSettings.launcherDesignStyle.getValue()
            val accent = AllSettings.gameUiAccent.getValue()
            val panel = AllSettings.gameUiPanel.getValue()
            val signature = "$DRAW_VERSION:${clientJar.length()}:$style:$accent:$panel"
            val upToDate = pack.exists() && signatureFile.takeIf { it.exists() }?.readText() == signature
            if (!upToDate) {
                build(clientJar, pack, mc, style, accent, panel)
                signatureFile.parentFile?.mkdirs()
                signatureFile.writeText(signature)
            }
            setEnabled(entry, true)
        }.onFailure {
            Logger.warning(TAG, "Failed to prepare the themed UI pack", it)
        }
    }

    private fun setEnabled(entry: String, enabled: Boolean) {
        val current = MCOptions.getAsList("resourcePacks")
            .map { it.removeSurrounding("\"") }
        if (!enabled && entry !in current) return

        val list = current.filter { it != entry }.toMutableList()
        if (enabled) {
            if (list.isEmpty() && entry.startsWith("file/")) list.add("vanilla")
            //di bawah paket pilihan pemain, agar paket mereka tetap menang
            val index = list.indexOfFirst { it.startsWith("file/") || it.endsWith(".zip") }
            if (index >= 0) list.add(index, entry) else list.add(entry)
        }
        MCOptions.set("resourcePacks", list)
        MCOptions.save()
    }

    private fun build(
        clientJar: File,
        target: File,
        mc: String,
        style: DesignStyleType,
        accent: Int,
        panel: Int
    ) {
        target.parentFile?.mkdirs()
        val temp = File(target.parentFile, "$FILE_NAME.tmp")
        ZipFile(clientJar).use { jar ->
            ZipOutputStream(temp.outputStream().buffered()).use { out ->
                out.put("pack.mcmeta", packMeta(jar, mc).toByteArray())

                val widgets = if (jar.getEntry("${GUI}sprites/widget/button.png") != null) {
                    widgetSprites(style, accent, panel)
                } else emptyList()
                val drawn = widgets.map { "${GUI}sprites/widget/${it.name}.png" }.toSet()

                jar.entries().asSequence()
                    .filter { e ->
                        val n = e.name
                        n.startsWith(GUI) && n.endsWith(".png") && n !in drawn &&
                                !n.startsWith("${GUI}title/") && !n.contains("crosshair")
                    }
                    .forEach { e ->
                        val bytes = jar.getInputStream(e).use { it.readBytes() }
                        val tinted = tint(bytes, accent) ?: return@forEach
                        out.put(e.name, tinted)
                        //pertahankan aturan penskalaan (nine-slice) asli
                        jar.getEntry("${e.name}.mcmeta")?.let { meta ->
                            out.put(meta.name, jar.getInputStream(meta).use { it.readBytes() })
                        }
                    }

                widgets.forEach { sprite ->
                    val path = "${GUI}sprites/widget/${sprite.name}.png"
                    out.put(path, sprite.bitmap.toPng())
                    out.put("$path.mcmeta", sprite.meta().toByteArray())
                    sprite.bitmap.recycle()
                }
            }
        }
        if (target.exists()) target.delete()
        if (!temp.renameTo(target)) error("Cannot move the UI pack into place")
    }

    private fun ZipOutputStream.put(name: String, data: ByteArray) {
        putNextEntry(ZipEntry(name))
        write(data)
        closeEntry()
    }

    private fun packMeta(jar: ZipFile, mc: String): String {
        val declared = jar.getEntry("version.json")?.let { entry ->
            runCatching {
                val json = jar.getInputStream(entry).use { JsonParser.parseString(it.reader().readText()) }
                val value = json.asJsonObject.get("pack_version")
                if (value.isJsonPrimitive) value.asInt
                else value.asJsonObject.let { (it.get("resource_major") ?: it.get("resource")).asInt }
            }.getOrNull()
        }
        val format = declared ?: when {
            mc.isLowerVer("1.9") -> 1
            mc.isLowerVer("1.11") -> 2
            mc.isLowerVer("1.13") -> 3
            mc.isLowerVer("1.15") -> 4
            else -> 5
        }
        val body = JsonObject().apply {
            addProperty("description", "Nev Launcher UI")
            //1.21.9+ (format 65) memakai rentang min/max
            if (format >= 65) {
                addProperty("min_format", format)
                addProperty("max_format", format)
            } else addProperty("pack_format", format)
        }
        return JsonObject().apply { add("pack", body) }.toString()
    }

    /**
     * Bagian abu-abu diberi rona warna tema dengan kecerahan yang sama (teks gelap di inventaris
     * tetap terbaca); bagian yang sudah berwarna (ikon, panah, hati) dibiarkan.
     */
    private fun tint(png: ByteArray, accent: Int): ByteArray? {
        val source = BitmapFactory.decodeByteArray(png, 0, png.size) ?: return null
        val width = source.width
        val height = source.height
        val pixels = IntArray(width * height)
        source.getPixels(pixels, 0, width, 0, 0, width, height)
        source.recycle()

        val hsl = FloatArray(3)
        ColorUtils.colorToHSL(accent, hsl)
        val hue = hsl[0]
        val saturation = min(hsl[1], 0.65f)
        val ramp = IntArray(256) { level ->
            val light = level / 255f
            val strength = if (light > 0.55f) 0.55f else 0.85f
            ColorUtils.HSLToColor(floatArrayOf(hue, saturation * strength, light))
        }

        for (i in pixels.indices) {
            val c = pixels[i]
            val a = Color.alpha(c)
            if (a == 0) continue
            val r = Color.red(c)
            val g = Color.green(c)
            val b = Color.blue(c)
            if (max(r, max(g, b)) - min(r, min(g, b)) > 40) continue
            val lum = (r * 299 + g * 587 + b * 114) / 1000
            if (lum > 245) continue
            pixels[i] = (ramp[lum] and 0x00FFFFFF) or (a shl 24)
        }
        val result = Bitmap.createBitmap(pixels, width, height, Bitmap.Config.ARGB_8888)
        return result.toPng().also { result.recycle() }
    }

    private fun Bitmap.toPng(): ByteArray = java.io.ByteArrayOutputStream().use {
        compress(Bitmap.CompressFormat.PNG, 100, it)
        it.toByteArray()
    }

    private class Sprite(val name: String, val bitmap: Bitmap, val border: Int) {
        fun meta(): String =
            """{"gui":{"scaling":{"type":"nine_slice","width":${bitmap.width},"height":${bitmap.height},"border":$border}}}"""
    }

    private enum class Corner { SQUARE, ROUND, ROUNDER, CUT }

    private fun widgetSprites(style: DesignStyleType, accent: Int, panel: Int): List<Sprite> {
        val corner = when (style) {
            DesignStyleType.HERO -> Corner.SQUARE
            DesignStyleType.CYBER -> Corner.CUT
            DesignStyleType.CRYOGENIC -> Corner.ROUNDER
            else -> Corner.ROUND
        }
        val black = Color.BLACK
        val white = Color.WHITE
        fun mix(a: Int, b: Int, t: Float) = ColorUtils.blendARGB(a, b, t) or black

        //teks tombol game berwarna putih: isi tidak boleh terlalu terang
        fun dim(color: Int): Int {
            var c = color or black
            while (ColorUtils.calculateLuminance(c) > 0.22) c = mix(c, black, 0.08f)
            return c
        }

        val hsl = FloatArray(3)
        ColorUtils.colorToHSL(accent, hsl)
        val hue = hsl[0]
        //warna netral (hitam putih) tetap netral, warna lain dibuat hidup
        val sat = if (hsl[1] < 0.15f) hsl[1] else hsl[1].coerceIn(0.65f, 0.80f)
        fun tone(saturation: Float, light: Float) =
            ColorUtils.HSLToColor(floatArrayOf(hue, saturation.coerceIn(0f, 1f), light.coerceIn(0f, 1f))) or black

        val base = dim(panel)
        val shine = mix(accent, white, 0.45f)
        val edge = mix(base, accent, if (style == DesignStyleType.CYBER || style == DesignStyleType.CRYOGENIC) 0.85f else 0.50f)

        /** Satu set warna tombol timbul: kilau atas, badan bergradasi, dan alas tebal */
        class Face(val line: Int, val shine: Int, val top: Int, val bottom: Int, val lip: Int, val lipDark: Int)

        fun face(boost: Float, line: Int) = Face(
            line = line,
            shine = tone(sat + 0.12f, 0.72f + boost),
            top = dim(tone(sat, 0.50f + boost)),
            bottom = dim(tone(sat, 0.36f + boost)),
            lip = dim(tone(sat, 0.23f + boost)),
            lipDark = tone(sat - 0.08f, 0.16f)
        )

        //garis tepi mengikuti gaya launcher: Cyber neon, Futuristik bingkai terang, lainnya gelap
        val line = when (style) {
            DesignStyleType.CYBER -> tone(sat, 0.62f)
            DesignStyleType.CRYOGENIC -> tone(sat, 0.74f)
            else -> tone(sat - 0.15f, 0.09f)
        }
        val normal = face(0f, line)
        val hover = face(0.06f, white)
        val gray = mix(base, Color.GRAY, 0.30f)
        val disabled = Face(
            line = mix(gray, black, 0.65f),
            shine = mix(gray, white, 0.18f),
            top = gray,
            bottom = mix(gray, black, 0.20f),
            lip = mix(gray, black, 0.40f),
            lipDark = mix(gray, black, 0.52f)
        )
        //gaya Hero kotak dan beralas lebih tebal
        val lipHeight = if (style == DesignStyleType.HERO) 4 else 3

        fun shape(w: Int, h: Int, paint: (x: Int, y: Int, inside: (Int, Int) -> Boolean) -> Int): Bitmap {
            val cut = when (corner) {
                Corner.SQUARE -> 0
                Corner.ROUND -> 3
                Corner.ROUNDER -> 5
                Corner.CUT -> 5
            }.coerceAtMost(min(w, h) / 2 - 1)

            fun inside(x: Int, y: Int): Boolean {
                if (x < 0 || y < 0 || x >= w || y >= h) return false
                val dx = min(x, w - 1 - x)
                val dy = min(y, h - 1 - y)
                return when (corner) {
                    Corner.SQUARE -> true
                    //hanya kiri atas dan kanan bawah yang terpotong
                    Corner.CUT -> !((x + y < cut) || ((w - 1 - x) + (h - 1 - y) < cut))
                    else -> dx >= cut || dy >= cut ||
                            (cut - dx - 0.5f).let { it * it } + (cut - dy - 0.5f).let { it * it } <= (cut * cut).toFloat()
                }
            }

            val pixels = IntArray(w * h)
            for (y in 0 until h) {
                for (x in 0 until w) {
                    if (inside(x, y)) pixels[y * w + x] = paint(x, y, ::inside)
                }
            }
            return Bitmap.createBitmap(pixels, w, h, Bitmap.Config.ARGB_8888)
        }

        fun isEdge(x: Int, y: Int, inside: (Int, Int) -> Boolean) =
            !inside(x - 1, y) || !inside(x + 1, y) || !inside(x, y - 1) || !inside(x, y + 1)

        /** Tombol timbul 3D */
        fun raised(w: Int, h: Int, f: Face): Bitmap = shape(w, h) { x, y, inside ->
            when {
                isEdge(x, y, inside) -> f.line
                y >= h - 1 - lipHeight -> if (y < h - 2) f.lip else f.lipDark
                y == 1 || !inside(x, y - 2) -> f.shine
                y == 2 -> mix(f.top, f.shine, 0.40f)
                y == h - 2 - lipHeight -> mix(f.bottom, black, 0.12f)
                else -> {
                    val t = ((y - 3) / (h - 7f - lipHeight)).coerceIn(0f, 1f)
                    var color = mix(f.top, f.bottom, t)
                    //sisi kiri terang, sisi kanan gelap
                    if (x == 1) color = mix(color, white, 0.18f)
                    if (x == w - 2) color = mix(color, black, 0.22f)
                    color
                }
            }
        }

        /** Cekung (rel slider dan kolom isian): bayangan di tepi atas */
        fun sunken(w: Int, h: Int, fill: Int, outline: Int, shadow: Int): Bitmap = shape(w, h) { x, y, inside ->
            when {
                isEdge(x, y, inside) -> outline
                !inside(x, y - 3) -> shadow
                y == h - 2 -> mix(fill, white, 0.10f)
                else -> fill
            }
        }

        val border = 6
        val track = mix(base, black, 0.40f)
        val field = mix(base, black, 0.55f)
        return listOf(
            Sprite("button", raised(200, 20, normal), border),
            Sprite("button_highlighted", raised(200, 20, hover), border),
            Sprite("button_disabled", raised(200, 20, disabled), border),
            Sprite("slider", sunken(200, 20, track, edge, mix(track, black, 0.35f)), border),
            Sprite("slider_highlighted", sunken(200, 20, track, shine, mix(track, black, 0.35f)), border),
            Sprite("slider_handle", raised(8, 20, normal), 3),
            Sprite("slider_handle_highlighted", raised(8, 20, hover), 3),
            Sprite("text_field", sunken(200, 20, field, edge, mix(base, black, 0.65f)), border),
            Sprite("text_field_highlighted", sunken(200, 20, field, shine, mix(base, black, 0.65f)), border)
        )
    }
}

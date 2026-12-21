package com.movtery.zalithlauncher.game.account.wardrobe

import com.google.gson.JsonObject
import com.movtery.zalithlauncher.utils.GSON
import com.movtery.zalithlauncher.utils.network.fetchStringFromUrl
import com.movtery.zalithlauncher.utils.string.decodeBase64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit

/** Data skin untuk ditampilkan/disalin di Lemari Pakaian. */
data class SkinInfo(
    val directLink: String,
    val skinValue: String,
    val skinSignature: String,
    val textureUrl: String
)

object SkinInfoFetcher {
    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private const val MINESKIN = "https://api.mineskin.org"
    private const val USER_AGENT = "NevLauncher/1.0"

    /** Akun Microsoft: ambil properti textures bertanda tangan asli dari server sesi Mojang. */
    @Throws(Exception::class)
    suspend fun fromMojang(profileId: String): SkinInfo {
        val id = profileId.replace("-", "")
        val json = fetchStringFromUrl("https://sessionserver.mojang.com/session/minecraft/profile/$id?unsigned=false")
        val root = GSON.fromJson(json, JsonObject::class.java)
        val prop = root.getAsJsonArray("properties")
            ?.map { it.asJsonObject }
            ?.firstOrNull { it.get("name")?.asString == "textures" }
            ?: throw IOException("Profil tidak memiliki properti textures")
        val value = prop.get("value").asString
        val signature = prop.get("signature")?.asString ?: ""
        val textureUrl = textureUrlFromValue(value)
        return SkinInfo(directLink = textureUrl, skinValue = value, skinSignature = signature, textureUrl = textureUrl)
    }

    /**
     * Akun offline: unggah skin akun ke MineSkin (butuh API key milik pengguna) agar
     * mendapat Skin Value + Signature bertanda tangan Mojang, Texture URL, dan tautan minesk.in.
     */
    @Throws(Exception::class)
    suspend fun fromMineSkin(skinFile: File, slim: Boolean, apiKey: String): SkinInfo = withContext(Dispatchers.IO) {
        val body = MultipartBody.Builder().setType(MultipartBody.FORM)
            .addFormDataPart("file", "skin.png", skinFile.asRequestBody("image/png".toMediaType()))
            .addFormDataPart("variant", if (slim) "slim" else "classic")
            .addFormDataPart("visibility", "unlisted")
            .build()
        val request = Request.Builder()
            .url("$MINESKIN/v2/generate")
            .header("Authorization", "Bearer ${apiKey.trim()}")
            .header("User-Agent", USER_AGENT)
            .post(body)
            .build()
        var root = execute(request)

        //bila API mengembalikan pekerjaan antrean, tunggu sampai selesai
        val job = root.getAsJsonObject("job")
        if (root.getAsJsonObject("skin") == null && job != null) {
            val jobId = job.get("id")?.asString ?: throw IOException("Respons MineSkin tanpa id pekerjaan")
            var tries = 0
            while (true) {
                delay(2000)
                val poll = Request.Builder()
                    .url("$MINESKIN/v2/queue/$jobId")
                    .header("Authorization", "Bearer ${apiKey.trim()}")
                    .header("User-Agent", USER_AGENT)
                    .build()
                root = execute(poll)
                val status = root.getAsJsonObject("job")?.get("status")?.asString
                if (root.getAsJsonObject("skin") != null || status == "completed") break
                if (status == "failed" || ++tries > 30) throw IOException("MineSkin gagal/kehabisan waktu (status: $status)")
            }
        }

        var skin = root.getAsJsonObject("skin")
        if (skin == null) {
            val skinUuid = root.getAsJsonObject("job")?.get("result")?.asString
                ?: throw IOException("Respons MineSkin tidak berisi skin: ${root.toString().take(200)}")
            skin = execute(
                Request.Builder().url("$MINESKIN/v2/skins/$skinUuid")
                    .header("Authorization", "Bearer ${apiKey.trim()}")
                    .header("User-Agent", USER_AGENT).build()
            ).getAsJsonObject("skin") ?: throw IOException("Skin MineSkin tidak ditemukan")
        }

        val texture = skin.getAsJsonObject("texture") ?: throw IOException("Respons MineSkin tanpa texture")
        val data = texture.getAsJsonObject("data")
        val value = data?.get("value")?.asString ?: throw IOException("Respons MineSkin tanpa value")
        val signature = data.get("signature")?.asString ?: ""
        val textureUrl = texture.getAsJsonObject("url")?.get("skin")?.asString ?: textureUrlFromValue(value)
        val uuid = skin.get("uuid")?.asString?.replace("-", "")
        val direct = if (uuid != null) "https://minesk.in/$uuid" else textureUrl
        SkinInfo(directLink = direct, skinValue = value, skinSignature = signature, textureUrl = textureUrl)
    }

    private fun execute(request: Request): JsonObject {
        client.newCall(request).execute().use { response ->
            val text = response.body.string()
            if (!response.isSuccessful) {
                throw IOException("MineSkin HTTP ${response.code}: ${text.take(200)}")
            }
            return GSON.fromJson(text, JsonObject::class.java)
        }
    }

    private fun textureUrlFromValue(value: String): String {
        val root = GSON.fromJson(decodeBase64(value), JsonObject::class.java)
        return root.getAsJsonObject("textures")?.getAsJsonObject("SKIN")?.get("url")?.asString
            ?: throw IOException("Value tidak berisi tekstur SKIN")
    }
}

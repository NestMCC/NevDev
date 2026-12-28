/*
 * Nev Launcher
 */

package com.movtery.zalithlauncher.ui.screens.content

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.path.GLOBAL_CLIENT
import com.movtery.zalithlauncher.path.URL_SUPPORTERS
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.ui.components.NevAlertDialog
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive

private fun parseNames(text: String): List<String> =
    Json.parseToJsonElement(text).jsonArray
        .map { it.jsonPrimitive.content.trim() }
        .filter { it.isNotEmpty() }

/** Daftar pendukung. Berkas belum ada = daftar kosong; null = gagal (mis. offline). */
internal suspend fun fetchSupporters(): List<String>? = try {
    parseNames(GLOBAL_CLIENT.get(URL_SUPPORTERS).bodyAsText())
} catch (e: CancellationException) {
    throw e
} catch (e: ClientRequestException) {
    if (e.response.status == HttpStatusCode.NotFound) emptyList() else null
} catch (e: Exception) {
    null
}

/** Pop up di beranda bila ada nama pendukung yang belum pernah dilihat. */
@Composable
internal fun SupporterPopup(
    isVisible: Boolean,
    toDonateScreen: () -> Unit
) {
    var newNames by remember { mutableStateOf(emptyList<String>()) }

    LaunchedEffect(isVisible) {
        if (!isVisible) return@LaunchedEffect
        val names = fetchSupporters() ?: return@LaunchedEffect
        val saved = AllSettings.seenSupporters.getValue()
        val seen = runCatching { parseNames(saved) }.getOrDefault(emptyList())
        //pemeriksaan pertama hanya mencatat, agar nama lama tidak dianggap baru
        if (saved.isNotEmpty()) newNames = names.filterNot { it in seen }
        AllSettings.seenSupporters.save(
            JsonArray((seen + names).distinct().map { JsonPrimitive(it) }).toString()
        )
    }

    if (isVisible && newNames.isNotEmpty()) {
        val who = if (newNames.size > 3) {
            stringResource(R.string.donate_new_more, newNames.take(3).joinToString(), newNames.size - 3)
        } else {
            newNames.joinToString()
        }
        NevAlertDialog(
            title = stringResource(R.string.donate_new_title),
            onDismissRequest = { newNames = emptyList() },
            confirmText = stringResource(R.string.donate_new_see),
            onConfirm = {
                newNames = emptyList()
                toDonateScreen()
            },
            dismissText = stringResource(R.string.donate_new_close),
            onDismiss = { newNames = emptyList() }
        ) {
            Text(
                text = stringResource(R.string.donate_new_message, who),
                textAlign = TextAlign.Center
            )
        }
    }
}

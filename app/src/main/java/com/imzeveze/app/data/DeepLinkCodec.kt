package com.imzeveze.app.data

import android.net.Uri
import android.util.Base64
import com.google.gson.Gson
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream

object DeepLinkCodec {
    private val gson = Gson()

    fun encode(payload: DeepLinkPayload): String {
        val json = gson.toJson(payload)
        val bos = ByteArrayOutputStream()
        GZIPOutputStream(bos).use { it.write(json.toByteArray(Charsets.UTF_8)) }
        val encoded = Base64.encodeToString(
            bos.toByteArray(),
            Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING
        )
        return "imzeveze://delivery?pkg=$encoded"
    }

    fun decode(uri: Uri?): DeepLinkPayload? {
        val pkg = uri?.getQueryParameter("pkg") ?: return null
        return runCatching {
            val bytes = Base64.decode(pkg, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
            val json = GZIPInputStream(ByteArrayInputStream(bytes)).bufferedReader(Charsets.UTF_8).use { it.readText() }
            gson.fromJson(json, DeepLinkPayload::class.java)
        }.getOrNull()
    }
}

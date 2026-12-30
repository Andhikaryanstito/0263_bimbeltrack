package com.example.a0263_bimbeltrack.data.remote

import com.example.a0263_bimbeltrack.data.model.ErrorResponse
import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.doubleOrNull

// Konfigurasi bersama Kotlinx Serialization (selaras dengan praktikum PAM)
val appJson: Json = Json {
    ignoreUnknownKeys = true
    coerceInputValues = true
    isLenient = true
    encodeDefaults = true
}

// Serializer fleksibel untuk NUMERIC PostgreSQL yang bisa dikirim sebagai angka (750000) atau string ("750000.00")
object FlexibleDoubleSerializer : KSerializer<Double> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("FlexibleDouble", PrimitiveKind.DOUBLE)

    override fun deserialize(decoder: Decoder): Double {
        return if (decoder is JsonDecoder) {
            val element = decoder.decodeJsonElement()
            if (element is JsonPrimitive) {
                element.doubleOrNull ?: element.content.toDoubleOrNull() ?: 0.0
            } else {
                0.0
            }
        } else {
            decoder.decodeDouble()
        }
    }

    override fun serialize(encoder: Encoder, value: Double) {
        encoder.encodeDouble(value)
    }
}

// Helper bersama untuk membaca pesan error JSON dari backend Express
fun parseApiErrorMessage(rawBody: String?, fallback: String): String {
    if (rawBody.isNullOrBlank()) return fallback
    return try {
        appJson.decodeFromString<ErrorResponse>(rawBody)
            .message
            ?.takeIf { it.isNotBlank() }
            ?: fallback
    } catch (_: Exception) {
        fallback
    }
}

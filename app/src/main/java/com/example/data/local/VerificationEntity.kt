package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.ClaimAssessment
import com.example.model.ClaimStatus
import com.example.model.FactCheckReport
import com.example.model.ManipulationMarker
import com.example.model.VerdictLevel
import com.squareup.moshi.JsonReader
import com.squareup.moshi.JsonWriter
import okio.Buffer

@Entity(tableName = "verifications")
data class VerificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val headline: String,
    val contentPreview: String,
    val fullContent: String,
    val source: String,
    val imageUri: String?,
    val verdictName: String,
    val credibilityScore: Int,
    val sensationalismScore: Int,
    val sourceReliability: String,
    val summary: String,
    val manipulationMarkersJson: String,
    val claimsJson: String,
    val verificationStepsJson: String,
    val isDemoPlaceholder: Boolean,
    val createdAtMillis: Long
)

fun FactCheckReport.toEntity(): VerificationEntity {
    val markersBuffer = Buffer()
    JsonWriter.of(markersBuffer).use { writer ->
        writer.beginArray()
        manipulationMarkers.forEach { marker ->
            writer.beginObject()
            writer.name("technique").value(marker.technique)
            writer.name("severity").value(marker.severity)
            writer.name("detail").value(marker.detail)
            writer.endObject()
        }
        writer.endArray()
    }

    val claimsBuffer = Buffer()
    JsonWriter.of(claimsBuffer).use { writer ->
        writer.beginArray()
        claims.forEach { item ->
            writer.beginObject()
            writer.name("claim").value(item.claim)
            writer.name("status").value(item.status.name)
            writer.name("explanation").value(item.explanation)
            writer.endObject()
        }
        writer.endArray()
    }

    val stepsBuffer = Buffer()
    JsonWriter.of(stepsBuffer).use { writer ->
        writer.beginArray()
        verificationSteps.forEach { step ->
            writer.value(step)
        }
        writer.endArray()
    }

    return VerificationEntity(
        id = id,
        headline = headline,
        contentPreview = contentPreview,
        fullContent = fullContent,
        source = source,
        imageUri = imageUri,
        verdictName = verdict.name,
        credibilityScore = credibilityScore,
        sensationalismScore = sensationalismScore,
        sourceReliability = sourceReliability,
        summary = summary,
        manipulationMarkersJson = markersBuffer.readUtf8(),
        claimsJson = claimsBuffer.readUtf8(),
        verificationStepsJson = stepsBuffer.readUtf8(),
        isDemoPlaceholder = isDemoPlaceholder,
        createdAtMillis = createdAtMillis
    )
}

fun VerificationEntity.toDomain(): FactCheckReport {
    val verdict = VerdictLevel.entries.firstOrNull { it.name == verdictName }
        ?: VerdictLevel.QUESTIONABLE

    val markers = mutableListOf<ManipulationMarker>()
    runCatching {
        val reader = JsonReader.of(Buffer().writeUtf8(manipulationMarkersJson))
        reader.beginArray()
        while (reader.hasNext()) {
            var technique = ""
            var severity = ""
            var detail = ""
            reader.beginObject()
            while (reader.hasNext()) {
                when (reader.nextName()) {
                    "technique" -> technique = reader.nextString()
                    "severity" -> severity = reader.nextString()
                    "detail" -> detail = reader.nextString()
                    else -> reader.skipValue()
                }
            }
            reader.endObject()
            markers.add(ManipulationMarker(technique, severity, detail))
        }
        reader.endArray()
    }

    val parsedClaims = mutableListOf<ClaimAssessment>()
    runCatching {
        val reader = JsonReader.of(Buffer().writeUtf8(claimsJson))
        reader.beginArray()
        while (reader.hasNext()) {
            var claim = ""
            var statusName = ""
            var explanation = ""
            reader.beginObject()
            while (reader.hasNext()) {
                when (reader.nextName()) {
                    "claim" -> claim = reader.nextString()
                    "status" -> statusName = reader.nextString()
                    "explanation" -> explanation = reader.nextString()
                    else -> reader.skipValue()
                }
            }
            reader.endObject()
            val status = ClaimStatus.entries.firstOrNull { it.name == statusName }
                ?: ClaimStatus.DISPUTED
            parsedClaims.add(ClaimAssessment(claim, status, explanation))
        }
        reader.endArray()
    }

    val steps = mutableListOf<String>()
    runCatching {
        val reader = JsonReader.of(Buffer().writeUtf8(verificationStepsJson))
        reader.beginArray()
        while (reader.hasNext()) {
            steps.add(reader.nextString())
        }
        reader.endArray()
    }

    return FactCheckReport(
        id = id,
        headline = headline,
        contentPreview = contentPreview,
        fullContent = fullContent,
        source = source,
        imageUri = imageUri,
        verdict = verdict,
        credibilityScore = credibilityScore,
        sensationalismScore = sensationalismScore,
        sourceReliability = sourceReliability,
        summary = summary,
        manipulationMarkers = markers,
        claims = parsedClaims,
        verificationSteps = steps,
        isDemoPlaceholder = isDemoPlaceholder,
        createdAtMillis = createdAtMillis
    )
}

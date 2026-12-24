package com.nexrhythm.app.audio

import android.content.res.Resources
import com.nexrhythm.app.R

internal class SampleBank(
    resources: Resources
) {
    val beatClick =
        loadPcm16MonoWav(
            resources,
            R.raw.beat_click
        )

    val beatAccent =
        loadPcm16MonoWav(
            resources,
            R.raw.beat_accent
        )

    val guideWood =
        loadPcm16MonoWav(
            resources,
            R.raw.guide_wood
        )

    val guideSnare =
        loadPcm16MonoWav(
            resources,
            R.raw.guide_snare
        )

    val polyMetronomeClick =
        loadPcm16MonoWav(
            resources,
            R.raw.poly_metronome_click
        )

    val polyMetronomeAccent =
        loadPcm16MonoWav(
            resources,
            R.raw.poly_metronome_accent
        )

    val polyLayerAWood =
        loadPcm16MonoWav(
            resources,
            R.raw.poly_layer_a_wood
        )

    val polyLayerBBlock =
        loadPcm16MonoWav(
            resources,
            R.raw.poly_layer_b_block
        )

    val counts = listOf(
        R.raw.count_01,
        R.raw.count_02,
        R.raw.count_03,
        R.raw.count_04,
        R.raw.count_05,
        R.raw.count_06,
        R.raw.count_07,
        R.raw.count_08,
        R.raw.count_09,
        R.raw.count_10,
        R.raw.count_11,
        R.raw.count_12,
        R.raw.count_13,
        R.raw.count_14,
        R.raw.count_15,
        R.raw.count_16
    ).map { resourceId ->
        loadPcm16MonoWav(
            resources,
            resourceId
        )
    }

    val syllables = mapOf(
        "TA" to loadPcm16MonoWav(
            resources,
            R.raw.syllable_ta
        ),
        "KA" to loadPcm16MonoWav(
            resources,
            R.raw.syllable_ka
        ),
        "KI" to loadPcm16MonoWav(
            resources,
            R.raw.syllable_ki
        ),
        "DI" to loadPcm16MonoWav(
            resources,
            R.raw.syllable_di
        ),
        "MI" to loadPcm16MonoWav(
            resources,
            R.raw.syllable_mi
        ),
        "JU" to loadPcm16MonoWav(
            resources,
            R.raw.syllable_ju
        ),
        "NU" to loadPcm16MonoWav(
            resources,
            R.raw.syllable_nu
        )
    )

    val maxSampleFrames: Int =
        buildList {
            add(beatClick)
            add(beatAccent)
            add(guideWood)
            add(guideSnare)
            add(polyMetronomeClick)
            add(polyMetronomeAccent)
            add(polyLayerAWood)
            add(polyLayerBBlock)
            addAll(counts)
            addAll(syllables.values)
        }.maxOf { sample ->
            sample.size
        }
}

private fun loadPcm16MonoWav(
    resources: Resources,
    resourceId: Int
): ShortArray {
    val bytes = resources
        .openRawResource(resourceId)
        .use { input ->
            input.readBytes()
        }

    require(
        bytes.size >= 12 &&
                ascii(bytes, 0) == "RIFF" &&
                ascii(bytes, 8) == "WAVE"
    ) {
        "Unsupported WAV resource: $resourceId"
    }

    var offset = 12

    var audioFormat = -1
    var channels = -1
    var sampleRate = -1
    var bitsPerSample = -1

    var dataOffset = -1
    var dataSize = -1

    while (offset + 8 <= bytes.size) {
        val chunkId = ascii(
            bytes,
            offset
        )

        val chunkSize = readIntLe(
            bytes,
            offset + 4
        )

        val chunkDataOffset = offset + 8

        require(
            chunkSize >= 0 &&
                    chunkDataOffset + chunkSize <= bytes.size
        ) {
            "Invalid WAV chunk in resource: $resourceId"
        }

        when (chunkId) {
            "fmt " -> {
                require(chunkSize >= 16)

                audioFormat = readShortLe(
                    bytes,
                    chunkDataOffset
                )

                channels = readShortLe(
                    bytes,
                    chunkDataOffset + 2
                )

                sampleRate = readIntLe(
                    bytes,
                    chunkDataOffset + 4
                )

                bitsPerSample = readShortLe(
                    bytes,
                    chunkDataOffset + 14
                )
            }

            "data" -> {
                dataOffset = chunkDataOffset
                dataSize = chunkSize
            }
        }

        offset =
            chunkDataOffset +
                    chunkSize +
                    (chunkSize and 1)
    }

    require(audioFormat == 1) {
        "WAV must use PCM encoding"
    }

    require(channels == 1) {
        "WAV must be mono"
    }

    require(
        sampleRate == RhythmAudioTiming.SAMPLE_RATE
    ) {
        "WAV must be 48000 Hz"
    }

    require(bitsPerSample == 16) {
        "WAV must be PCM 16-bit"
    }

    require(
        dataOffset >= 0 &&
                dataSize > 0 &&
                dataSize % 2 == 0
    ) {
        "WAV data chunk is missing or invalid"
    }

    val samples = ShortArray(
        dataSize / 2
    )

    var byteOffset = dataOffset

    for (index in samples.indices) {
        val low =
            bytes[byteOffset].toInt() and 0xFF

        val high =
            bytes[byteOffset + 1].toInt()

        samples[index] =
            ((high shl 8) or low).toShort()

        byteOffset += 2
    }

    return samples
}

private fun ascii(
    bytes: ByteArray,
    offset: Int
): String {
    return String(
        bytes,
        offset,
        4,
        Charsets.US_ASCII
    )
}

private fun readShortLe(
    bytes: ByteArray,
    offset: Int
): Int {
    return (
            (bytes[offset].toInt() and 0xFF) or
                    (
                            (bytes[offset + 1].toInt() and 0xFF)
                                    shl 8
                            )
            )
}

private fun readIntLe(
    bytes: ByteArray,
    offset: Int
): Int {
    return (
            (bytes[offset].toInt() and 0xFF) or
                    (
                            (bytes[offset + 1].toInt() and 0xFF)
                                    shl 8
                            ) or
                    (
                            (bytes[offset + 2].toInt() and 0xFF)
                                    shl 16
                            ) or
                    (
                            (bytes[offset + 3].toInt() and 0xFF)
                                    shl 24
                            )
            )
}

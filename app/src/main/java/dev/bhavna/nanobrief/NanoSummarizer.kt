package dev.bhavna.nanobrief

import android.content.Context
import com.google.mlkit.genai.common.FeatureStatus
import com.google.mlkit.genai.summarization.Summarization
import com.google.mlkit.genai.summarization.SummarizationRequest
import com.google.mlkit.genai.summarization.SummarizerOptions
import kotlinx.coroutines.guava.await

enum class Availability { READY, DOWNLOADABLE, DOWNLOADING, UNAVAILABLE }

class NanoSummarizer(context: Context) : AutoCloseable {
    private val client = Summarization.getClient(
        SummarizerOptions.builder(context.applicationContext)
            .setInputType(SummarizerOptions.InputType.ARTICLE)
            .setLanguage(SummarizerOptions.Language.ENGLISH)
            .setOutputType(SummarizerOptions.OutputType.ONE_BULLET)
            .build()
    )
    suspend fun availability(): Availability = when (client.checkFeatureStatus().await()) {
        FeatureStatus.AVAILABLE -> Availability.READY
        FeatureStatus.DOWNLOADABLE -> Availability.DOWNLOADABLE
        FeatureStatus.DOWNLOADING -> Availability.DOWNLOADING
        else -> Availability.UNAVAILABLE
    }
    suspend fun summarize(text: String): String {
        require(text.length in 401..4000) { "Enter 401–4000 characters of English article text." }
        check(availability() != Availability.UNAVAILABLE) { "On-device model is not available." }
        // ML Kit automatically initiates or waits for model download on the first inference.
        return client.runInference(SummarizationRequest.builder(text).build()).await().summary
    }
    override fun close() = client.close()
}

package dev.bhavna.nanobrief

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class NanoState(val availability: Availability? = null, val busy: Boolean = false, val result: String? = null, val error: String? = null)
class NanoViewModel(app: Application) : AndroidViewModel(app) {
    private var engine: NanoSummarizer? = null
    private fun engine(): NanoSummarizer = engine ?: NanoSummarizer(getApplication()).also { engine = it }
    private val mutable = MutableStateFlow(NanoState())
    val state = mutable.asStateFlow()
    init { check() }
    fun check() = perform { mutable.value = mutable.value.copy(availability = engine().availability()) }
    fun summarize(text: String) = perform {
        val availability = engine().availability()
        mutable.value = mutable.value.copy(availability = availability)
        if (availability == Availability.UNAVAILABLE) {
            mutable.value = mutable.value.copy(error = "Gemini Nano is not available on this device.")
        } else {
            val summary = engine().summarize(text.trim())
            mutable.value = mutable.value.copy(result = summary, availability = engine().availability())
        }
    }
    private fun perform(block: suspend () -> Unit) {
        if (mutable.value.busy) return
        mutable.value = mutable.value.copy(busy = true, error = null, result = null)
        viewModelScope.launch {
            try { block() }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) { mutable.value = mutable.value.copy(error = "On-device AI unavailable or request failed. Check AICore and try again.") }
            finally { mutable.value = mutable.value.copy(busy = false) }
        }
    }
    override fun onCleared() { engine?.close(); super.onCleared() }
}

package dev.bhavna.nanobrief
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                val vm: NanoViewModel = viewModel()
                val state by vm.state.collectAsStateWithLifecycle()
                var article by remember { mutableStateOf("") }
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("NanoBrief", style = MaterialTheme.typography.headlineMedium)
                    Text("On-device article summarization")
                    Text("Model: " + (state.availability?.name ?: "Not checked"))
                    OutlinedButton(onClick = vm::check, enabled = !state.busy) { Text("Check device") }
                    OutlinedTextField(value = article, onValueChange = { if (it.length <= 4000) article = it }, label = { Text("English article text") }, modifier = Modifier.fillMaxWidth(), minLines = 6)
                    Text("${article.length}/4000 characters (minimum 401)")
                    if (state.availability == Availability.DOWNLOADABLE || state.availability == Availability.DOWNLOADING) Text("The first request may download the model. Internet may be required for setup.")
                    Button(onClick = { vm.summarize(article) }, enabled = !state.busy && article.trim().length > 400 && state.availability != null && state.availability != Availability.UNAVAILABLE) { Text("Summarize") }
                    if (state.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
                    state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    state.result?.let { Text("Summary", style = MaterialTheme.typography.titleLarge); Text(it) }
                }
            }
        }
    }
}

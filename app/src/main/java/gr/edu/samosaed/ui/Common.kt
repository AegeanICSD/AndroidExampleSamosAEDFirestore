package gr.edu.samosaed.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import gr.edu.samosaed.R

@Composable
fun TrainingNotice() {
    Text(stringResource(R.string.training_notice),
        Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.primaryContainer).padding(12.dp),
        color = MaterialTheme.colorScheme.onPrimaryContainer, style = MaterialTheme.typography.labelMedium)
}

@Composable
fun SetupScreen() {
    Surface(Modifier.fillMaxSize()) {
        Column(Modifier.statusBarsPadding().padding(24.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium)
            TrainingNotice()
            Text(stringResource(R.string.firebase_setup_title), style = MaterialTheme.typography.titleLarge)
            Text(stringResource(R.string.firebase_setup_body))
        }
    }
}

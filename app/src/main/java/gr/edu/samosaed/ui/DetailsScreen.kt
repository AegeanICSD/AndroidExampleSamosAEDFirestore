package gr.edu.samosaed.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import gr.edu.samosaed.R
import gr.edu.samosaed.data.AedPoint

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailsScreen(point: AedPoint, onBack: () -> Unit) {
    Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.details_title)) },
        navigationIcon = { TextButton(onClick = onBack) { Text(stringResource(R.string.back)) } }) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            TrainingNotice()
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(stringResource(R.string.training_details))
                DetailField(stringResource(R.string.field_id), point.id)
                DetailField(stringResource(R.string.field_name), point.name)
                DetailField(stringResource(R.string.field_area), stringResource(areaLabelRes(point.area)))
                DetailField(stringResource(R.string.field_address), point.address)
                DetailField(stringResource(R.string.field_access), point.accessInfo)
                DetailField(stringResource(R.string.field_latitude), point.latitude.toString())
                DetailField(stringResource(R.string.field_longitude), point.longitude.toString())
            }
        }
    }
}

@Composable
private fun DetailField(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}

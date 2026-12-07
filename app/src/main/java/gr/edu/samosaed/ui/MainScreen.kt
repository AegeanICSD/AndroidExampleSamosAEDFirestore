package gr.edu.samosaed.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import gr.edu.samosaed.R
import gr.edu.samosaed.data.AedPoint
import gr.edu.samosaed.data.Area

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(points: List<AedPoint>, loading: Boolean, error: String, mapConfigured: Boolean,
               appliedArea: String, onApplyArea: (String) -> Unit,
               onShowDetails: (AedPoint) -> Unit, onEnableNotifications: () -> Unit, onCopyToken: () -> Unit) {
    var pendingArea by rememberSaveable { mutableStateOf(appliedArea) }
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    var menuExpanded by remember { mutableStateOf(false) }
    var showNotifications by remember { mutableStateOf(false) }
    // Η λίστα περιέχει ήδη τα αποτελέσματα του Firestore query.
    val selectedPoint = points.find { it.id == selectedId }

    if (showNotifications) AlertDialog(onDismissRequest = { showNotifications = false },
        title = { Text(stringResource(R.string.notifications)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.simple_notifications_help))
                Button(onClick = onEnableNotifications) { Text(stringResource(R.string.allow_notifications)) }
                OutlinedButton(onClick = onCopyToken) { Text(stringResource(R.string.copy_token)) }
            }
        }, confirmButton = { TextButton(onClick = { showNotifications = false }) { Text(stringResource(R.string.close)) } })
    Scaffold(topBar = {
        TopAppBar(title = { Text(stringResource(R.string.app_name)) }, actions = {
            TextButton(onClick = { showNotifications = true }) { Text(stringResource(R.string.notifications)) }
        })
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            TrainingNotice()
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.weight(1f)) {
                    OutlinedButton(onClick = { menuExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(Area.valueOf(pendingArea).labelRes))
                    }
                    DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                        Area.entries.forEach { area ->
                            DropdownMenuItem(text = { Text(stringResource(area.labelRes)) }, onClick = {
                                pendingArea = area.name; menuExpanded = false
                            })
                        }
                    }
                }
                Button(onClick = { selectedId = null; onApplyArea(pendingArea) }) {
                    Text(stringResource(R.string.show_points))
                }
            }
            if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
            if (error.isNotEmpty()) Text(error, Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.error)
            Box(Modifier.fillMaxWidth().weight(1f)) {
                if (mapConfigured) AedMap(points, appliedArea, loading,
                    onSelect = { selectedId = it.id }, onShowDetails = onShowDetails)
                else Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.secondaryContainer).padding(24.dp),
                    contentAlignment = Alignment.Center) { Text(stringResource(R.string.map_not_configured)) }
            }
            if (selectedPoint != null) Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Text(selectedPoint.name, Modifier.weight(1f))
                TextButton(onClick = { onShowDetails(selectedPoint) }) { Text(stringResource(R.string.details)) }
            }
            Text(stringResource(R.string.point_count, points.size), Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                style = MaterialTheme.typography.titleSmall)
            LazyColumn(Modifier.fillMaxWidth().weight(1f)) {
                if (!loading && points.isEmpty() && error.isEmpty()) item {
                    Text(stringResource(R.string.empty_results), Modifier.padding(16.dp))
                }
                items(points, key = { it.id }) { point ->
                    ListItem(headlineContent = { Text(point.name) },
                        supportingContent = { Text("${point.id} · ${stringResource(areaLabelRes(point.area))}") },
                        trailingContent = { Text(stringResource(R.string.details)) },
                        modifier = Modifier.clickable { onShowDetails(point) })
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
private fun AedMap(points: List<AedPoint>, areaKey: String, loading: Boolean,
                   onSelect: (AedPoint) -> Unit, onShowDetails: (AedPoint) -> Unit) {
    val samos = LatLng(37.75, 26.82)
    val camera = rememberCameraPositionState { position = CameraPosition.fromLatLngZoom(samos, 10f) }
    var mapLoaded by remember { mutableStateOf(false) }
    var focusedArea by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(areaKey, points, loading, mapLoaded) {
        if (mapLoaded && !loading && focusedArea != areaKey) {
            val first = points.firstOrNull()
            val target = if (areaKey != Area.ALL.name && first != null) LatLng(first.latitude, first.longitude) else samos
            camera.position = CameraPosition.fromLatLngZoom(target, if (target == samos) 10f else 14f)
            if (areaKey == Area.ALL.name || first != null) focusedArea = areaKey
        }
    }
    Box(Modifier.fillMaxSize()) {
        GoogleMap(modifier = Modifier.fillMaxSize(), cameraPositionState = camera,
            uiSettings = MapUiSettings(mapToolbarEnabled = false), onMapLoaded = { mapLoaded = true }) {
            points.forEach { point ->
                key(point.id) {
                    val markerState = remember { MarkerState(position = LatLng(point.latitude, point.longitude)) }
                    LaunchedEffect(point.latitude, point.longitude) {
                        markerState.position = LatLng(point.latitude, point.longitude)
                    }
                    Marker(state = markerState, title = point.name, snippet = stringResource(areaLabelRes(point.area)),
                        onClick = { onSelect(point); camera.move(CameraUpdateFactory.newLatLng(it.position)); false },
                        onInfoWindowClick = { onShowDetails(point) })
                }
            }
        }
        if (!mapLoaded) Surface(Modifier.align(Alignment.TopCenter).padding(8.dp)) {
            Text(stringResource(R.string.map_loading), Modifier.padding(12.dp))
        }
    }
}

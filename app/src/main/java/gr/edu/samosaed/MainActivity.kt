package gr.edu.samosaed

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.messaging.FirebaseMessaging
import gr.edu.samosaed.data.AedPoint
import gr.edu.samosaed.data.Area
import gr.edu.samosaed.ui.MainScreen
import gr.edu.samosaed.ui.SamosAedTheme
import gr.edu.samosaed.ui.SetupScreen

class MainActivity : ComponentActivity() {
    private var points by mutableStateOf<List<AedPoint>>(emptyList())
    private var loading by mutableStateOf(true)
    private var error by mutableStateOf("")
    private var appliedArea by mutableStateOf(Area.ALL.name)
    private var registration: ListenerRegistration? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        appliedArea = savedInstanceState?.getString("appliedArea") ?: Area.ALL.name
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel("aed_updates", getString(R.string.channel_name), NotificationManager.IMPORTANCE_DEFAULT)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
        setContent {
            SamosAedTheme {
                if (BuildConfig.FIREBASE_CONFIGURED) {
                    MainScreen(points, loading, error, BuildConfig.MAPS_CONFIGURED,
                        appliedArea = appliedArea,
                        onApplyArea = ::loadPoints,
                        onShowDetails = ::openDetails,
                        onEnableNotifications = ::enableNotifications,
                        onCopyToken = ::copyToken)
                } else SetupScreen()
            }
        }
    }

    override fun onStart() {
        super.onStart()
        loadPoints(appliedArea)
    }

    private fun loadPoints(area: String) {
        if (!BuildConfig.FIREBASE_CONFIGURED) return
        // Αφαιρούμε τον προηγούμενο listener πριν συνδεθούμε στο νέο query.
        registration?.remove()
        appliedArea = area
        points = emptyList()
        loading = true
        error = ""
        var query: Query = FirebaseFirestore.getInstance().collection("aedPoints")
        if (area != Area.ALL.name) {
            query = query.whereEqualTo("area", area)
        }

        // Ένας listener παρακολουθεί τα αποτελέσματα του τρέχοντος query.
        registration = query.addSnapshotListener { snapshot, exception ->
            loading = false
            if (exception != null) {
                error = getString(R.string.error_other)
            } else if (snapshot != null) {
                try {
                    points = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(AedPoint::class.java)?.copy(id = doc.id)
                    }.sortedBy { it.name } // Η ταξινόμηση παραμένει στην εφαρμογή.
                    error = ""
                } catch (_: RuntimeException) {
                    error = getString(R.string.error_invalid)
                }
            }
        }
    }

    override fun onStop() {
        registration?.remove()
        registration = null
        super.onStop()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString("appliedArea", appliedArea)
        super.onSaveInstanceState(outState)
    }

    private fun openDetails(point: AedPoint) {
        val intent = Intent(this, AedDetailsActivity::class.java).apply {
            putExtra("id", point.id)
            putExtra("name", point.name)
            putExtra("area", point.area)
            putExtra("address", point.address)
            putExtra("accessInfo", point.accessInfo)
            putExtra("latitude", point.latitude)
            putExtra("longitude", point.longitude)
        }
        startActivity(intent)
    }

    private fun enableNotifications() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 101)
        } else Toast.makeText(this, R.string.notifications_system_settings, Toast.LENGTH_LONG).show()
    }

    private fun copyToken() {
        FirebaseMessaging.getInstance().token
            .addOnSuccessListener { token ->
                getSystemService(ClipboardManager::class.java)
                    .setPrimaryClip(ClipData.newPlainText("FCM token", token))
                Toast.makeText(this, R.string.token_copied, Toast.LENGTH_LONG).show()
            }
            .addOnFailureListener {
                Toast.makeText(this, R.string.token_error, Toast.LENGTH_LONG).show()
            }
    }
}

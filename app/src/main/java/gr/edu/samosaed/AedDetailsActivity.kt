package gr.edu.samosaed

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.firebase.firestore.FirebaseFirestore
import android.widget.Toast
import gr.edu.samosaed.data.AedPoint
import gr.edu.samosaed.ui.DetailsScreen
import gr.edu.samosaed.ui.SamosAedTheme

class AedDetailsActivity : ComponentActivity() {
    private var point by mutableStateOf(AedPoint())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Αρχική εμφάνιση των τιμών που μας έστειλε η MainActivity.
        point = AedPoint(
            id = intent.getStringExtra("id").orEmpty(),
            name = intent.getStringExtra("name").orEmpty(),
            area = intent.getStringExtra("area").orEmpty(),
            address = intent.getStringExtra("address").orEmpty(),
            accessInfo = intent.getStringExtra("accessInfo").orEmpty(),
            latitude = intent.getDoubleExtra("latitude", 0.0),
            longitude = intent.getDoubleExtra("longitude", 0.0)
        )
        setContent { SamosAedTheme { DetailsScreen(point, onBack = { finish() }) } }
    }
    override fun onStart() {
        super.onStart()
        val pointId = intent.getStringExtra("id") ?: return

        // Παρακολουθούμε μόνο το επιλεγμένο έγγραφο.
        // Το this συνδέει τον listener με την Activity: αφαιρείται στο onStop.
        FirebaseFirestore.getInstance()
            .collection("aedPoints")
            .document(pointId)
            .addSnapshotListener(this) { snapshot, error ->

                if (error != null || snapshot == null) {
                    Toast.makeText(
                        this,
                        R.string.error_other,
                        Toast.LENGTH_LONG
                    ).show()
                    return@addSnapshotListener
                }

                val updatedPoint = snapshot.toObject(AedPoint::class.java)

                if (updatedPoint == null) {
                    // Το έγγραφο διαγράφηκε ή δεν υπάρχει.
                    Toast.makeText(
                        this,
                        R.string.point_deleted,
                        Toast.LENGTH_LONG
                    ).show()
                    finish()
                } else {
                    // Η αλλαγή του state ανανεώνει το DetailsScreen.
                    point = updatedPoint.copy(id = snapshot.id)
                }
            }
    }
}

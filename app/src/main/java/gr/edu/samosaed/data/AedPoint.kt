package gr.edu.samosaed.data

// Το ALL χρησιμοποιείται μόνο στο φίλτρο της οθόνης.
enum class Area { ALL, VATHY, KARLOVASI, PYTHAGOREIO, MARATHOKAMPOS }

// Οι προεπιλεγμένες τιμές επιτρέπουν τη μετατροπή εγγράφου με toObject().
data class AedPoint(
    val id: String = "",
    val name: String = "",
    val area: String = "",
    val address: String = "",
    val accessInfo: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0
)

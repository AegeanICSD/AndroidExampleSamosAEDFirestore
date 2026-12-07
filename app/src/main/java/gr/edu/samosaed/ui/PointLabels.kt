package gr.edu.samosaed.ui

import androidx.annotation.StringRes
import gr.edu.samosaed.R
import gr.edu.samosaed.data.Area

@get:StringRes
val Area.labelRes: Int
    get() = when (this) {
        Area.ALL -> R.string.area_all
        Area.VATHY -> R.string.area_vathy
        Area.KARLOVASI -> R.string.area_karlovasi
        Area.PYTHAGOREIO -> R.string.area_pythagoreio
        Area.MARATHOKAMPOS -> R.string.area_marathokampos
    }

@StringRes
fun areaLabelRes(area: String): Int = when (area) {
    "VATHY" -> R.string.area_vathy
    "KARLOVASI" -> R.string.area_karlovasi
    "PYTHAGOREIO" -> R.string.area_pythagoreio
    "MARATHOKAMPOS" -> R.string.area_marathokampos
    else -> R.string.area_unknown
}

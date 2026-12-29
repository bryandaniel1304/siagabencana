package app.siagabencana.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Sos
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.ui.graphics.vector.ImageVector

data class EmergencyNumber(
    val number: String,
    val title: String,
    val description: String,
    val icon: ImageVector,
    val featured: Boolean = false,
)

val emergencyNumbers: List<EmergencyNumber> = listOf(
    EmergencyNumber(
        number = "112",
        title = "Darurat Nasional",
        description = "Satu nomor untuk semua keadaan darurat. Gratis, 24 jam, bisa dari HP tanpa pulsa.",
        icon = Icons.Rounded.Sos,
        featured = true,
    ),
    EmergencyNumber(
        number = "119",
        title = "Ambulans & Medis",
        description = "Gawat darurat medis, kecelakaan, atau butuh ambulans.",
        icon = Icons.Rounded.LocalHospital,
    ),
    EmergencyNumber(
        number = "113",
        title = "Pemadam Kebakaran",
        description = "Kebakaran bangunan, lahan, dan penyelamatan.",
        icon = Icons.Rounded.LocalFireDepartment,
    ),
    EmergencyNumber(
        number = "115",
        title = "Basarnas (SAR)",
        description = "Pencarian dan pertolongan di darat, laut, dan udara.",
        icon = Icons.Rounded.VolunteerActivism,
    ),
    EmergencyNumber(
        number = "110",
        title = "Polisi",
        description = "Kejahatan, kecelakaan lalu lintas, atau gangguan keamanan.",
        icon = Icons.Rounded.Shield,
    ),
)

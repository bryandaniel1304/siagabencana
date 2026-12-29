package app.siagabencana.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.ui.graphics.vector.ImageVector

data class KitItem(
    val id: String,
    val name: String,
    val hint: String,
)

data class KitCategory(
    val id: String,
    val title: String,
    val icon: ImageVector,
    val items: List<KitItem>,
)

val kitCategories: List<KitCategory> = listOf(
    KitCategory(
        id = "dokumen",
        title = "Dokumen & Uang",
        icon = Icons.Rounded.Description,
        items = listOf(
            KitItem("dokumen_ktp", "Fotokopi KTP & KK", "Simpan dalam plastik kedap air"),
            KitItem("dokumen_uang", "Uang tunai secukupnya", "Pecahan kecil, simpan terpisah"),
            KitItem("dokumen_kontak", "Kontak penting tertulis", "Ditulis di kertas, bukan hanya di HP"),
        ),
    ),
    KitCategory(
        id = "air",
        title = "Air & Makanan",
        icon = Icons.Rounded.LocalDrink,
        items = listOf(
            KitItem("air_minum", "Air minum untuk 3 hari", "Sekitar 2 liter per orang per hari"),
            KitItem("air_makanan", "Makanan tahan lama", "Biskuit, roti kering, atau makanan kaleng"),
            KitItem("air_pembuka", "Pembuka kaleng / alat makan", "Untuk makanan siap saji"),
        ),
    ),
    KitCategory(
        id = "obat",
        title = "Obat & P3K",
        icon = Icons.Rounded.MedicalServices,
        items = listOf(
            KitItem("obat_p3k", "Kotak P3K", "Perban, plester, antiseptik, sarung tangan"),
            KitItem("obat_pribadi", "Obat pribadi rutin", "Cukup untuk minimal 3 hari"),
            KitItem("obat_masker", "Masker & kacamata pelindung", "Lindungi dari asap dan abu"),
        ),
    ),
    KitCategory(
        id = "alat",
        title = "Peralatan",
        icon = Icons.Rounded.FlashlightOn,
        items = listOf(
            KitItem("alat_senter", "Senter & baterai cadangan", "Periksa berkala agar tetap berfungsi"),
            KitItem("alat_powerbank", "Power bank terisi penuh", "Untuk mengisi ulang HP"),
            KitItem("alat_radio", "Radio baterai", "Sumber informasi saat listrik padam"),
            KitItem("alat_peluit", "Peluit", "Isyarat minta tolong bila terjebak"),
        ),
    ),
    KitCategory(
        id = "sandang",
        title = "Sandang & Kebersihan",
        icon = Icons.Rounded.Checkroom,
        items = listOf(
            KitItem("sandang_baju", "Baju ganti & selimut", "Bahan hangat, lipat rapat"),
            KitItem("sandang_sepatu", "Alas kaki tertutup", "Melindungi dari puing dan kaca"),
            KitItem("sandang_kebersihan", "Perlengkapan kebersihan", "Sabun, tisu, pembalut, hand sanitizer"),
        ),
    ),
)

val kitItems: List<KitItem> = kitCategories.flatMap { it.items }
val KIT_TOTAL: Int = kitItems.size

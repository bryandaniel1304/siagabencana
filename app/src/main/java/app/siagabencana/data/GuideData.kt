package app.siagabencana.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cyclone
import androidx.compose.material.icons.rounded.Flood
import androidx.compose.material.icons.rounded.Landslide
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Tsunami
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.Volcano
import androidx.compose.ui.graphics.vector.ImageVector

enum class GuideAccent { BLUE, TEAL, AMBER, RED }

data class GuideStep(val title: String, val detail: String)

data class Guide(
    val id: String,
    val title: String,
    val tagline: String,
    val icon: ImageVector,
    val accent: GuideAccent,
    val intro: String,
    val during: List<GuideStep>,
    val donts: List<String>,
    val before: List<String>,
    val after: List<String>,
    val hotline: String?,
)

val guides: List<Guide> = listOf(
    Guide(
        id = "gempa",
        title = "Gempa Bumi",
        tagline = "Merunduk, lindungi kepala, berpegangan.",
        icon = Icons.Rounded.Vibration,
        accent = GuideAccent.BLUE,
        intro = "Indonesia berada di Cincin Api Pasifik, sehingga gempa bisa datang tanpa peringatan. Yang menyelamatkan adalah refleks yang terlatih dan persiapan.",
        during = listOf(
            GuideStep("Merunduk", "Jatuhkan diri ke lantai dan bertumpu pada tangan serta lutut. Jangan berlari keluar saat guncangan masih berlangsung."),
            GuideStep("Lindungi kepala", "Masuk ke bawah meja kokoh, lindungi kepala dan leher dengan tangan atau tas. Jauhilah jendela, lemari, dan benda gantung."),
            GuideStep("Berpegangan", "Pegang kaki meja sampai guncangan berhenti. Jika tidak ada meja, berlindung di sudut ruangan dan tutupi kepala."),
            GuideStep("Keluar dengan tenang", "Setelah guncangan reda, evakuasi lewat tangga darurat menuju titik kumpul. Jangan gunakan lift."),
            GuideStep("Waspadai gempa susulan", "Tetap di area terbuka, jauh dari bangunan, tiang listrik, dan pohon besar. Ikuti arahan BMKG dan petugas."),
        ),
        donts = listOf(
            "Jangan berlari ke luar saat guncangan masih terjadi",
            "Jangan menggunakan lift atau eskalator",
            "Jangan menyalakan api atau korek setelah gempa",
            "Jangan menyebarkan informasi yang belum terverifikasi",
        ),
        before = listOf(
            "Tentukan titik kumpul keluarga dan rutin berlatih",
            "Ikat lemari, rak, dan TV agar tidak jatuh",
            "Siapkan tas siaga di tempat yang mudah dijangkau",
            "Hafalkan rute evakuasi di rumah, kantor, dan sekolah",
        ),
        after = listOf(
            "Periksa luka dan beri pertolongan pertama bila aman",
            "Periksa kebocoran gas, listrik, dan pipa air",
            "Jangan masuk bangunan yang retak atau miring",
            "Dengarkan informasi resmi BMKG/BNPB sebelum kembali ke rumah",
        ),
        hotline = "112 atau 115 (Basarnas)",
    ),
    Guide(
        id = "tsunami",
        title = "Tsunami",
        tagline = "Kenali tanda awal, segera ke tempat tinggi.",
        icon = Icons.Rounded.Tsunami,
        accent = GuideAccent.TEAL,
        intro = "Tsunami bisa tiba dalam hitungan menit setelah gempa besar di laut. Jangan menunggu sirine — kenali tanda alaminya dan bergeraklah segera.",
        during = listOf(
            GuideStep("Kenali tandanya", "Gempa kuat yang terasa lama, air laut tiba-tiba surut, atau terdengar suara gemuruh dari arah pantai."),
            GuideStep("Segera menjauh dari pantai", "Berlari atau naik kendaraan ke tempat tinggi, minimal 30 meter di atas permukaan laut atau 2 km dari garis pantai."),
            GuideStep("Jauhi sungai dan muara", "Air tsunami bisa naik lewat sungai. Menjauhlah dari aliran sungai yang bermuara ke laut."),
            GuideStep("Tetap di tempat tinggi", "Gelombang pertama bukan yang terbesar. Tunggu sampai BMKG mencabut peringatan tsunami."),
            GuideStep("Bantu orang lain", "Ajak anak-anak, lansia, dan penyandang disabilitas di sekitarmu menuju lokasi aman."),
        ),
        donts = listOf(
            "Jangan kembali ke pantai untuk melihat atau mengambil barang",
            "Jangan menunggu sirine jika melihat tanda alami tsunami",
            "Jangan berhenti di jalan atau jembatan dekat pantai",
        ),
        before = listOf(
            "Hafalkan rute menuju bukit atau bangunan evakuasi terdekat",
            "Kenali tanda sirine tsunami di daerahmu",
            "Siapkan tas siaga berisi dokumen dan air minum",
            "Ikut latihan evakuasi tsunami yang diadakan desa atau sekolah",
        ),
        after = listOf(
            "Tetap di tempat aman sampai dinyatakan kondusif",
            "Hindari pantai dan muara karena gelombang susulan",
            "Waspadai air keruh dan puing di jalan",
            "Ikuti informasi resmi BMKG dan BPBD",
        ),
        hotline = "112 atau BMKG",
    ),
    Guide(
        id = "banjir",
        title = "Banjir",
        tagline = "Selamatkan diri dulu, barang belakangan.",
        icon = Icons.Rounded.Flood,
        accent = GuideAccent.BLUE,
        intro = "Banjir dapat datang cepat, terutama saat hujan lebat berkepanjangan. Keselamatan jiwa selalu lebih penting daripada harta benda.",
        during = listOf(
            GuideStep("Selamatkan diri lebih dulu", "Segera pindah ke tempat lebih tinggi atau lantai atas. Bawa tas siaga dan dokumen penting."),
            GuideStep("Matikan listrik dan gas", "Jika air mulai masuk dan masih aman dijangkau, putus aliran listrik dari meteran dan tutup katup gas."),
            GuideStep("Jangan menerobos air deras", "Air setinggi 30 cm dapat menjatuhkan orang dewasa dan menyeret mobil. Hindari jembatan dan jalan yang terendam."),
            GuideStep("Waspadai arus listrik", "Jauhi tiang listrik, kabel terkelupas, dan genangan di sekitar stopkontak."),
            GuideStep("Ikuti arahan evakuasi", "Jika petugas meminta mengungsi, segera lakukan. Gendong anak kecil dan bantu lansia."),
        ),
        donts = listOf(
            "Jangan bermain atau berenang di air banjir",
            "Jangan menerobos genangan dengan kendaraan",
            "Jangan menyalakan listrik sebelum kering dan dinyatakan aman",
            "Jangan kembali sebelum petugas menyatakan aman",
        ),
        before = listOf(
            "Bersihkan saluran air dan jangan membuang sampah ke sungai",
            "Ketahui jalur evakuasi dan titik pengungsian terdekat",
            "Simpan dokumen penting dalam plastik kedap air",
            "Siapkan stok air bersih dan makanan tahan lama",
        ),
        after = listOf(
            "Bersihkan rumah dengan sarung tangan dan sepatu bot",
            "Rebus air minum sebelum dikonsumsi",
            "Waspadai diare, leptospirosis, dan demam berdarah",
            "Laporkan kerusakan ke RT/RW atau BPBD setempat",
        ),
        hotline = "112 atau BPBD setempat",
    ),
    Guide(
        id = "longsor",
        title = "Tanah Longsor",
        tagline = "Lari ke samping, jauh dari lereng.",
        icon = Icons.Rounded.Landslide,
        accent = GuideAccent.AMBER,
        intro = "Tanah longsor sering dipicu hujan lebat dan lereng yang tidak stabil. Mengenali tanda awalnya dapat memberimu waktu untuk menyelamatkan diri.",
        during = listOf(
            GuideStep("Segera menjauh", "Lari ke area terbuka yang jauh dari tebing dan lembah, ke arah samping dari jalur longsor."),
            GuideStep("Lindungi kepala", "Jaga kepala dengan tas atau tangan dari batu dan puing yang jatuh."),
            GuideStep("Perhatikan tanda awal", "Suara gemuruh, tanah retak, air keruh, atau pohon dan tiang yang mulai miring."),
            GuideStep("Jangan melintasi area longsor", "Jauhi jalan yang tertimbun. Longsor susulan sering terjadi."),
            GuideStep("Laporkan segera", "Hubungi 112 atau BPBD jika melihat tanda longsor baru."),
        ),
        donts = listOf(
            "Jangan berada di dasar lembah atau dekat tebing saat longsor",
            "Jangan menggali timbunan tanpa alat dan petugas",
            "Jangan memarkir kendaraan di kaki tebing saat hujan",
        ),
        before = listOf(
            "Waspadai retakan tanah dan air yang mendadak keruh",
            "Tanam pohon berakar kuat di lereng",
            "Buat saluran pembuangan air hujan di atas lereng",
            "Kenali jalur evakuasi ke arah samping lereng",
        ),
        after = listOf(
            "Jauhi lokasi hingga petugas menyatakan aman",
            "Periksa retakan baru di sekitar rumah",
            "Ikuti arahan BPBD untuk evakuasi susulan",
        ),
        hotline = "112 atau BPBD setempat",
    ),
    Guide(
        id = "kebakaran",
        title = "Kebakaran",
        tagline = "Asap naik — merangkak dan keluar.",
        icon = Icons.Rounded.LocalFireDepartment,
        accent = GuideAccent.RED,
        intro = "Asap adalah bahaya terbesar saat kebakaran, bukan hanya apinya. Bergeraklah rendah, keluar dengan cepat, dan jangan kembali untuk barang.",
        during = listOf(
            GuideStep("Bunyikan alarm", "Teriakkan \"Kebakaran!\" untuk membangunkan penghuni lain, lalu segera keluar lewat jalur terdekat."),
            GuideStep("Merangkak di bawah asap", "Tutup hidung dan mulut dengan kain basah, lalu merangkak atau menunduk menuju pintu keluar."),
            GuideStep("Jangan gunakan lift", "Gunakan tangga darurat. Tutup pintu di belakangmu untuk memperlambat rambatan api."),
            GuideStep("Jika pakaian terbakar", "Berhenti, jatuhkan diri ke lantai, lalu berguling untuk memadamkan api."),
            GuideStep("Telepon 113 setelah aman", "Sebutkan lokasi, jenis kebakaran, dan apakah masih ada orang di dalam."),
        ),
        donts = listOf(
            "Jangan kembali ke dalam gedung yang terbakar",
            "Jangan membuka pintu atau jendela lebar-lebar — udara memperbesar api",
            "Jangan menyiram kebakaran listrik dengan air",
            "Jangan menghalangi akses mobil pemadam kebakaran",
        ),
        before = listOf(
            "Siapkan APAR dan pelajari cara memakainya",
            "Periksa instalasi listrik dan gas secara rutin",
            "Jangan menumpuk banyak perangkat di satu stopkontak",
            "Latih anak menghubungi 113 dan berkumpul di titik aman",
        ),
        after = listOf(
            "Pastikan api benar-benar padam",
            "Jangan masuk sebelum petugas menyatakan aman",
            "Hubungi asuransi dan catat kerugian",
        ),
        hotline = "113 (Damkar) atau 112",
    ),
    Guide(
        id = "angin",
        title = "Angin Kencang",
        tagline = "Puting beliung: berlindung di ruang kokoh.",
        icon = Icons.Rounded.Cyclone,
        accent = GuideAccent.TEAL,
        intro = "Puting beliung dapat terjadi tiba-tiba saat cuaca tidak stabil. Ruangan paling dalam dengan dinding kokoh adalah tempat teraman.",
        during = listOf(
            GuideStep("Masuk ke dalam bangunan", "Tutup semua pintu dan jendela. Jauhi kaca, pintu luar, dan benda yang bisa terbang."),
            GuideStep("Lindungi diri", "Berlindung di ruangan paling dalam dengan dinding kokoh. Tutupi kepala dengan kasur atau selimut tebal."),
            GuideStep("Jika di luar ruangan", "Berbaring di parit atau tempat rendah, jauh dari pohon, tiang listrik, dan papan reklame."),
            GuideStep("Jika di dalam mobil", "Menepilah jauh dari pohon besar dan tetap di dalam mobil dengan sabuk terpasang."),
            GuideStep("Tunggu sampai reda", "Waspadai angin susulan dan kabel listrik yang jatuh ke tanah."),
        ),
        donts = listOf(
            "Jangan mendekati kabel listrik yang jatuh",
            "Jangan berada di dekat papan reklame, pohon tinggi, atau atap seng",
            "Jangan keluar untuk menyelamatkan barang saat angin kencang",
        ),
        before = listOf(
            "Potong dahan pohon yang rapat di dekat rumah",
            "Pastikan atap dan antena terpasang kuat",
            "Simpan barang ringan di dalam rumah",
            "Pantau peringatan cuaca BMKG",
        ),
        after = listOf(
            "Waspadai kabel listrik putus dan gas bocor",
            "Periksa kerusakan atap dan struktur rumah",
            "Laporkan pohon tumbang ke BPBD atau 112",
        ),
        hotline = "112",
    ),
    Guide(
        id = "erupsi",
        title = "Erupsi Gunung Api",
        tagline = "Ikuti status resmi, jauhi alur lahar.",
        icon = Icons.Rounded.Volcano,
        accent = GuideAccent.RED,
        intro = "Erupsi gunung api dapat disertai abu, guguran batu, dan lahar. Informasi resmi PVMBG/BPPTKG adalah acuan utama untuk menjauh.",
        during = listOf(
            GuideStep("Ikuti arahan resmi", "Pantau informasi PVMBG/BPPTKG dan BPBD. Segera mengungsi jika diminta."),
            GuideStep("Hindari radius bahaya", "Jauhi kawasan dalam radius yang ditetapkan, terutama alur sungai yang berhulu di puncak."),
            GuideStep("Lindungi pernapasan", "Gunakan masker, kain basah, atau kacamata untuk melindungi dari abu vulkanik."),
            GuideStep("Hindari berkendara saat hujan abu", "Abu vulkanik licin dan mengurangi jarak pandang. Berkendaralah hanya jika mendesak."),
            GuideStep("Waspadai lahar", "Jika hujan turun setelah erupsi, segera jauhi aliran sungai di lereng gunung."),
        ),
        donts = listOf(
            "Jangan mendaki atau mendekati kawah",
            "Jangan mempercayai informasi palsu di media sosial",
            "Jangan mengonsumsi air yang tercemar abu",
        ),
        before = listOf(
            "Kenali gunung api terdekat dan statusnya",
            "Siapkan masker dan kacamata pelindung",
            "Kenali titik pengungsian resmi",
            "Simpan dokumen dan obat pribadi di tas siaga",
        ),
        after = listOf(
            "Bersihkan atap dari abu agar tidak roboh",
            "Gunakan masker saat membersihkan abu",
            "Konsumsi air kemasan hingga sumber air dinyatakan aman",
        ),
        hotline = "112 atau BPBD setempat",
    ),
)

fun findGuide(id: String?): Guide? = guides.firstOrNull { it.id == id }

val safetyTips: List<String> = listOf(
    "Saat gempa: merunduk, lindungi kepala, dan berpegangan pada meja kokoh.",
    "Jika air laut tiba-tiba surut setelah gempa, segera menjauh dari pantai — tsunami bisa datang dalam hitungan menit.",
    "Simpan salinan dokumen penting dalam plastik kedap air di tas siaga.",
    "Nomor 112 gratis dan berfungsi di semua operator seluler, bahkan tanpa pulsa.",
    "Jangan gunakan lift saat gempa atau kebakaran — selalu gunakan tangga darurat.",
    "Tentukan satu titik kumpul keluarga agar mudah saling menemukan setelah bencana.",
    "Kabel listrik yang jatuh setelah angin kencang bisa mematikan. Jangan mendekat.",
)

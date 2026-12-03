package com.duadunia.app.config

enum class RelationshipStage(val labelId: String) {
    STRANGER("Kenalan"),
    FRIEND("Teman"),
    CLOSE("Dekat"),
    SWEETHEART("Kasih"),
    PARTNER("Pasangan")
}

enum class PartnerMood(val labelId: String) {
    HAPPY("Bahagia"),
    NEUTRAL("Netral"),
    UPSET("Kecewa")
}

enum class RelationshipRole(val labelId: String, val benefitSummary: String) {
    HEALER("Tabib", "Pemulihan HP lebih efektif (+% HP pulih, berskala Tier)"),
    MERCHANT("Pedagang", "Harga jual barang & jarahan lebih tinggi (+% Jual, berskala Tier)"),
    KNIGHT("Ksatria", "Tambahan Pertahanan tempur (+DEF, berskala Tier)"),
    MAGE("Penyihir", "Tambahan perolehan XP misi (+% XP, berskala Tier)"),
    COOK("Koki", "Buff masakan lebih kuat (+Win% & +Serap HP, berskala Tier)")
}

data class DateActivityDefinition(
    val id: String,
    val name: String,
    val subtitle: String,
    val icon: String,
    val energyCost: Int,
    val moneyCost: Long,
    val baseAffection: Int,
    val likedBonusAffection: Int,
    val sceneTemplate: String
)

data class RelationshipChapterDefinition(
    val chapter: Int,
    val title: String,
    val requiredStage: RelationshipStage,
    val questTitle: String,
    val questEnergyCost: Int,
    val storyText: String
)

data class RelationshipCharacterDefinition(
    val id: String,
    val name: String,
    val age: Int,
    val gender: String,
    val world: String,
    val occupation: String,
    val avatarEmoji: String,
    val role: RelationshipRole,
    val personality: String,
    val personalGoal: String,
    val likedGiftTypes: List<String>,
    val dislikedGiftTypes: List<String>,
    val likedDateIds: List<String>,
    val dislikedDateIds: List<String>,
    val synergizesWith: List<String>,
    val clashesWith: List<String>,
    val greetings: Map<RelationshipStage, String>,
    val confessionAcceptLine: String,
    val confessionDeclineLine: String,
    val breakupLine: String,
    val chapters: List<RelationshipChapterDefinition>
)

private data class CharacterSeedSpec(
    val id: String,
    val name: String,
    val age: Int,
    val gender: String,
    val world: String,
    val occupation: String,
    val avatarEmoji: String,
    val role: RelationshipRole,
    val personality: String,
    val personalGoal: String,
    val likedGiftTypes: List<String>,
    val dislikedGiftTypes: List<String>,
    val likedDateIds: List<String>,
    val dislikedDateIds: List<String>,
    val synergizesWith: List<String>,
    val clashesWith: List<String>,
    val chapterTitles: List<String>,
    val questTitles: List<String>,
    val chapterTexts: List<String>,
    val greetings: Map<RelationshipStage, String>,
    val confessionAcceptLine: String,
    val confessionDeclineLine: String,
    val breakupLine: String
)

object RelationshipCatalog {
    val DATE_ACTIVITIES: List<DateActivityDefinition> = listOf(
        DateActivityDefinition(
            id = "picnic",
            name = "Piknik Santai",
            subtitle = "Menikmati bekal dan udara segar di taman atau padang rumput",
            icon = "🧺",
            energyCost = 14,
            moneyCost = 25_000L,
            baseAffection = 10,
            likedBonusAffection = 6,
            sceneTemplate = "Kalian menggelar tikar di bawah pohon rindang, bertukar cerita ringan sambil menikmati camilan hangat."
        ),
        DateActivityDefinition(
            id = "festival",
            name = "Kunjungi Festival",
            subtitle = "Berjalan di antara lentera, musik akustik, dan stan kerajinan",
            icon = "🏮",
            energyCost = 16,
            moneyCost = 45_000L,
            baseAffection = 11,
            likedBonusAffection = 7,
            sceneTemplate = "Lampu lentera menerangi jalanan ramai saat kalian mencicipi jajanan festival dan tertawa bersama."
        ),
        DateActivityDefinition(
            id = "training",
            name = "Latihan Bersama",
            subtitle = "Berlatih kebugaran, ketangkasan, dan saling menyemangati",
            icon = "🏋️",
            energyCost = 18,
            moneyCost = 15_000L,
            baseAffection = 10,
            likedBonusAffection = 7,
            sceneTemplate = "Kalian berlatih bersama dengan ritme yang kompak, menutup sesi dengan segelas air dingin dan senyum puas."
        ),
        DateActivityDefinition(
            id = "shopping",
            name = "Jalan & Belanja",
            subtitle = "Menelusuri pasar, toko buku, atau kios pernak-pernik unik",
            icon = "🛍️",
            energyCost = 12,
            moneyCost = 50_000L,
            baseAffection = 9,
            likedBonusAffection = 7,
            sceneTemplate = "Kalian berkeliling memilih pernak-pernik kecil dan berdiskusi tentang rencana hari-hari mendatang."
        )
    )

    private val CHARACTER_SEEDS: List<CharacterSeedSpec> = listOf(
        CharacterSeedSpec(
            id = "real_neighbor",
            name = "Sari Kusuma",
            age = 24,
            gender = "Wanita",
            world = "REAL",
            occupation = "Tetangga & Perawat Tanaman",
            avatarEmoji = "🌻",
            role = RelationshipRole.COOK,
            personality = "Hangat, perhatian, suka berbagi masakan rumahan",
            personalGoal = "Membangun kebun komunitas yang asri untuk warga sekitar.",
            likedGiftTypes = listOf("food", "material"),
            dislikedGiftTypes = listOf("weapon"),
            likedDateIds = listOf("picnic", "shopping"),
            dislikedDateIds = listOf("training"),
            synergizesWith = listOf("real_barista", "fan_tavern", "fan_healer"),
            clashesWith = listOf("real_coworker"),
            chapterTitles = listOf("Sapaan Pagi di Teras", "Bibit Pertama Kebun Warga", "Resep Hangat Keluarga", "Malam Lentera di Taman", "Janji Tumbuh Bersama"),
            questTitles = listOf("Bantu Angkat Pot Tanaman", "Cari Bahan Kompos Segar", "Cicipi Menu Masakan Baru", "Rapikan Gazebo Kebun", "Rayakan Panen Perdana"),
            chapterTexts = listOf(
                "Sari tersenyum ramah sambil menyodorkan sekotak kue bolu buatan sendiri untuk menyambut pagimu.",
                "Kalian menanam bibit bunga matahari bersama; Sari cerita betapa ia ingin lingkungan ini lebih hangat.",
                "Di dapur kecilnya, Sari membagikan resep kaldu rahasia yang membuatmu selalu bersemangat.",
                "Kebun komunitas akhirnya bersinar indah. Sari bilang kehadiranmu membuat hari-harinya terasa ringan.",
                "Bersama Sari, setiap pulang ke rumah terasa penuh ketenangan dan dukungan tulus."
            ),
            greetings = mapOf(
                RelationshipStage.STRANGER to "Selamat pagi! Senang akhirnya bisa menyapa tetangga baru di sebelah.",
                RelationshipStage.FRIEND to "Hei, kebetulan lewat! Aku baru saja memanggang roti, mau coba?",
                RelationshipStage.CLOSE to "Senang melihatmu lagi hari ini. Bagaimana kabar dua duniamu?",
                RelationshipStage.SWEETHEART to "Aku selalu menantikan obrolan santai kita seperti ini.",
                RelationshipStage.PARTNER to "Pulanglah dengan selamat setiap hari ya—ada teh hangat menunggumu di sini."
            ),
            confessionAcceptLine = "Aku juga merasakan hal yang sama sejak lama. Ayo kita jaga langkah ini bersama dengan saling menghargai.",
            confessionDeclineLine = "Terima kasih sudah jujur padaku. Aku menghargaimu, tapi beri aku waktu agar kita semakin dekat dulu ya.",
            breakupLine = "Kita tetap bisa saling menyapa sebagai tetangga yang baik. Terima kasih untuk kenangan hangatnya."
        ),
        CharacterSeedSpec(
            id = "real_barista",
            name = "Raka Pratama",
            age = 25,
            gender = "Pria",
            world = "REAL",
            occupation = "Barista Kafe Sudut Kota",
            avatarEmoji = "☕",
            role = RelationshipRole.HEALER,
            personality = "Tenang, artistik, pendengar yang baik",
            personalGoal = "Meracik menu minuman herbal Nusantara yang menenangkan jiwa.",
            likedGiftTypes = listOf("food", "potion"),
            dislikedGiftTypes = listOf("armor"),
            likedDateIds = listOf("festival", "picnic"),
            dislikedDateIds = listOf("training"),
            synergizesWith = listOf("real_neighbor", "real_librarian", "fan_mage"),
            clashesWith = listOf("real_trainer"),
            chapterTitles = listOf("Aroma Kopi Senja", "Eksperimen Teh Rempah", "Catatan Lagu Akustik", "Meja Pojok Favorit", "Racikan untuk Berdua"),
            questTitles = listOf("Uji Cita Rasa Seduhan", "Beli Rempah Jahe Segar", "Bantu Tata Panggung Kafe", "Rancang Menu Akhir Pekan", "Tutup Kafe dengan Tenang"),
            chapterTexts = listOf(
                "Raka menyeduh kopi dengan telaten dan mendengarkan ceritamu tanpa menghakimi.",
                "Eksperimen teh jahe madu miliknya berhasil! Raka menamai minuman percobaan itu dengan inisialmu.",
                "Saat kafe sepi, Raka memetik gitar pelan dan berbagi mimpi membuka kedai ramah pembaca.",
                "Raka selalu menyiapkan cangkir hangat khusus untukmu begitu melihatmu melangkah masuk.",
                "Di sela kesibukan dunia, kalian berdua selalu tahu cara memperlambat waktu dan saling menenangkan."
            ),
            greetings = mapOf(
                RelationshipStage.STRANGER to "Selamat datang di kafe! Mau pesan kopi susu atau teh hangat hari ini?",
                RelationshipStage.FRIEND to "Duduklah dulu, kebetulan aku baru menyeduh satu teko ekstra.",
                RelationshipStage.CLOSE to "Wajahmu kelihatan agak lelah—biar kubuatkan racikan pemulih spesial.",
                RelationshipStage.SWEETHEART to "Setiap kali kamu datang, suasana kafe langsung terasa jauh lebih cerah.",
                RelationshipStage.PARTNER to "Apa pun yang kamu hadapi hari ini, cangkir dan telingaku selalu tersedia untukmu."
            ),
            confessionAcceptLine = "Aku menunggu momen ini, sungguh. Ayo jalani hubungan ini dengan jujur, santai, dan saling mendukung.",
            confessionDeclineLine = "Kamu orang yang hebat, tapi kurasa kita perlu mengenal ritme masing-masing lebih baik sebelum melangkah lebih jauh.",
            breakupLine = "Pintu kafe tetap terbuka kalau kamu butuh kopi atau teman mengobrol yang tulus."
        ),
        CharacterSeedSpec(
            id = "real_coworker",
            name = "Nadia Putri",
            age = 26,
            gender = "Wanita",
            world = "REAL",
            occupation = "Analis Proyek Kota",
            avatarEmoji = "💼",
            role = RelationshipRole.MERCHANT,
            personality = "Cerdas, terstruktur, sangat menghargai kejujuran",
            personalGoal = "Memimpin tim riset yang efisien tanpa mengorbankan keseimbangan hidup.",
            likedGiftTypes = listOf("scroll", "accessory"),
            dislikedGiftTypes = listOf("loot"),
            likedDateIds = listOf("shopping", "festival"),
            dislikedDateIds = listOf("picnic"),
            synergizesWith = listOf("real_vendor", "fan_merchant", "fan_knight"),
            clashesWith = listOf("real_neighbor", "fan_archer"),
            chapterTitles = listOf("Rekan Satu Meja", "Lembur yang Teratur", "Strategi Presentasi Besar", "Istirahat dari Target", "Mitra Seimbang"),
            questTitles = listOf("Bantu Rapikan Berkas Audit", "Siapkan Bahan Presentasi", "Negosiasi Jadwal Vendor", "Ajak Keluar Saat Jam Makan", "Rayakan Proyek Sukses"),
            chapterTexts = listOf(
                "Nadia terlihat tegas saat rapat, namun diam-diam menyelipkan catatan kecil berisi tips hemat waktu untukmu.",
                "Kalian menyelesaikan laporan dua jam lebih cepat dari perkiraan dan tertawa lega di lobi kantor.",
                "Nadia mengakui bahwa ia kagum dengan ketekunanmu menjaga tanggung jawab di dua tempat sekaligus.",
                "Untuk pertama kalinya, Nadia menutup laptop tepat waktu demi berjalan santai bersamamu.",
                "Kalian membangun kesepakatan dewasa: saling mendukung ambisi, sekaligus saling mengingatkan untuk beristirahat."
            ),
            greetings = mapOf(
                RelationshipStage.STRANGER to "Halo, tolong pastikan laporan bagianmu rapi sebelum jam tiga ya.",
                RelationshipStage.FRIEND to "Kerjamu belakangan rapi sekali. Ada waktu lima menit untuk minum air?",
                RelationshipStage.CLOSE to "Jujur, bekerja di dekatmu bikin tekanan kantor jauh lebih mudah diatasi.",
                RelationshipStage.SWEETHEART to "Jadwalku padat, tapi aku selalu menyisihkan waktu khusus untuk kita berdua.",
                RelationshipStage.PARTNER to "Partner terbaikku—baik di perencanaan hidup maupun di hari-hari biasa."
            ),
            confessionAcceptLine = "Biasanya aku menghitung segala risiko, tapi bersamamu aku yakin seratus persen. Aku mau menjadi pasanganmu.",
            confessionDeclineLine = "Aku menghargai keberanianmu, namun aku belum siap berkomitmen sebelum kita lebih selaras.",
            breakupLine = "Profesionalitas dan rasa hormatku padamu tidak berubah. Semoga tujuanmu tetap tercapai."
        ),
        CharacterSeedSpec(
            id = "real_librarian",
            name = "Bima Santoso",
            age = 27,
            gender = "Pria",
            world = "REAL",
            occupation = "Pustakawan Kota",
            avatarEmoji = "📚",
            role = RelationshipRole.MAGE,
            personality = "Tenang, jenaka secara halus, haus ilmu",
            personalGoal = "Mendigitalkan arsip dongeng dan manuskrip kuno kota agar tak hilang.",
            likedGiftTypes = listOf("scroll", "loot"),
            dislikedGiftTypes = listOf("weapon"),
            likedDateIds = listOf("picnic", "festival"),
            dislikedDateIds = listOf("training"),
            synergizesWith = listOf("real_barista", "fan_mage", "fan_healer"),
            clashesWith = listOf("real_vendor"),
            chapterTitles = listOf("Rak Buku Sejarah", "Manuskrip yang Tertinggal", "Klub Baca Sore", "Peta Bintang di Kertas Tua", "Babak Baru Tanpa Akhir"),
            questTitles = listOf("Bantu Katalog Buku Lama", "Terjemahkan Fragmen Catatan", "Adakan Kelas Literasi Anak", "Pamerkan Arsip Bersejarah", "Tulis Catatan Masa Depan"),
            chapterTexts = listOf(
                "Bima merekomendasikan buku petualangan tipis yang ternyata sangat relevan dengan dunia sebelah.",
                "Di ruang arsip, Bima menemukan kemiripan simbol kuno dengan reruntuhan fantasi dan berdiskusi antusias denganmu.",
                "Suaranya yang tenang saat bercerita membuat sore di perpustakaan berlalu tanpa terasa.",
                "Bima menyelipkan pembatas buku bertuliskan kutipan hangat khusus untuk menemani perjalananmu.",
                "Baginya, kisah paling menarik bukan lagi di buku tua, melainkan bab yang kalian tulis bersama."
            ),
            greetings = mapOf(
                RelationshipStage.STRANGER to "Selamat datang di perpustakaan. Beri tahu kalau butuh referensi bacaan.",
                RelationshipStage.FRIEND to "Oh, halo! Aku baru menemukan buku baru yang mungkin kamu suka.",
                RelationshipStage.CLOSE to "Selalu ada topik seru tiap kamu mampir. Sudah sempat baca hari ini?",
                RelationshipStage.SWEETHEART to "Meja pojok dekat jendela selalu kusisakan untukmu.",
                RelationshipStage.PARTNER to "Setiap perjalananmu di dunia mana pun selalu menjadi cerita favoritku."
            ),
            confessionAcceptLine = "Seperti menemukan halaman terakhir yang hilang—aku senang sekali bisa berjalan berdampingan denganmu.",
            confessionDeclineLine = "Maafkan aku, rasanya aku masih perlu lebih banyak percakapan hangat bersamamu sebelum mengambil langkah itu.",
            breakupLine = "Kau tetap teman diskusi yang sangat berharga bagiku. Jaga dirimu baik-baik."
        ),
        CharacterSeedSpec(
            id = "real_trainer",
            name = "Dina Wijaya",
            age = 25,
            gender = "Wanita",
            world = "REAL",
            occupation = "Pelatih Kebugaran",
            avatarEmoji = "🏃",
            role = RelationshipRole.KNIGHT,
            personality = "Energik, suportif, disiplin namun penuh tawa",
            personalGoal = "Membuat kelas kebugaran komunitas gratis bagi pekerja dan pelajar.",
            likedGiftTypes = listOf("food", "armor"),
            dislikedGiftTypes = listOf("scroll"),
            likedDateIds = listOf("training", "picnic"),
            dislikedDateIds = listOf("shopping"),
            synergizesWith = listOf("fan_knight", "fan_archer", "real_vendor"),
            clashesWith = listOf("real_barista", "fan_mage"),
            chapterTitles = listOf("Pemanasan Pagi", "Lari Mengitari Taman", "Tantangan Stamina", "Istirahat Usai Latihan", "Garis Finis Bersama"),
            questTitles = listOf("Ikuti Sesi Peregangan", "Bantu Siapkan Kelas Lari", "Uji Ketangkasan Ringan", "Antar Peralatan Komunitas", "Lari Maraton Amal Kota"),
            chapterTexts = listOf(
                "Dina mengoreksi posturmu dengan ramah agar kamu tak mudah cedera saat membawa beban berat.",
                "Joging pagi bersama membuat napasmu lebih teratur dan pikiran jauh lebih jernih.",
                "Saat kamu hampir menyerah pada set terakhir, sorakan semangat Dina membuatmu berhasil menyelesaikannya.",
                "Usai sesi, Dina mengakui ia sering cemas memikirkan keselamatanmu di luar sana.",
                "Kalian sepakat saling menjaga kebugaran dan semangat—dua pilar yang tak tergoyahkan."
            ),
            greetings = mapOf(
                RelationshipStage.STRANGER to "Pagi! Jangan lupa pemanasan sebelum mengangkat barang berat ya.",
                RelationshipStage.FRIEND to "Staminamu makin mantap! Siap untuk latihan ringan hari ini?",
                RelationshipStage.CLOSE to "Senang lihat kamu selalu menyempatkan diri menjaga kesehatan.",
                RelationshipStage.SWEETHEART to "Latihan sendirian terasa biasa saja kalau kamu nggak ikut.",
                RelationshipStage.PARTNER to "Ayo hadapi tantangan hari ini bareng-bareng—aku ada di belakangmu!"
            ),
            confessionAcceptLine = "Yes! Nggak ada pasangan lari yang lebih cocok selain kamu. Ayo kita jalani dengan sportif dan tulus!",
            confessionDeclineLine = "Wah, jujur itu keren! Tapi beri aku waktu lagi biar kita lebih kompak sebagai teman dekat dulu ya.",
            breakupLine = "Tetap jaga kesehatanmu ya! Kita tetap tim yang baik sebagai teman."
        ),
        CharacterSeedSpec(
            id = "real_vendor",
            name = "Arif Budiman",
            age = 28,
            gender = "Pria",
            world = "REAL",
            occupation = "Pedagang Pasar Lokal",
            avatarEmoji = "🧺",
            role = RelationshipRole.MERCHANT,
            personality = "Ramah, humoris, paham nilai kerja keras",
            personalGoal = "Membangun koperasi petani dan pengrajin lokal yang adil.",
            likedGiftTypes = listOf("material", "loot", "accessory"),
            dislikedGiftTypes = listOf("potion"),
            likedDateIds = listOf("shopping", "festival"),
            dislikedDateIds = listOf("training"),
            synergizesWith = listOf("real_coworker", "fan_merchant", "real_trainer"),
            clashesWith = listOf("real_librarian"),
            chapterTitles = listOf("Lapak Pagi Hari", "Pemasok Buah Segar", "Tawar-Menawar Cerdas", "Pasar Malam Merdu", "Keuntungan yang Dibagi"),
            questTitles = listOf("Bantu Tata Keranjang Pasar", "Jemput Pasokan Sayur", "Promosikan Koperasi Lokal", "Hitung Pembukuan Mingguan", "Resmikan Kios Koperasi"),
            chapterTexts = listOf(
                "Arif selalu menyisihkan buah terbaik dan memberi diskon tetangga sambil melontarkan pantun lucu.",
                "Membantunya mengangkut peti membuat Arif melihat kegigihanmu di balik sikap kalemmu.",
                "Arif mengajarimu membaca peluang harga tanpa mengorbankan kejujuran pada pembeli.",
                "Di pasar malam, ia bercerita tentang impiannya memastikan pedagang kecil tidak merugi.",
                "Bersama Arif, rezeki selalu terasa lebih bermakna ketika dibagikan dengan hati lapang."
            ),
            greetings = mapOf(
                RelationshipStage.STRANGER to "Mari mampir! Barang segar baru turun pagi ini.",
                RelationshipStage.FRIEND to "Halo sobat! Ada cerita menarik apa dari perjalananmu hari ini?",
                RelationshipStage.CLOSE to "Kalau kamu yang datang, selalu ada waktu mengobrol walau lapak lagi ramai.",
                RelationshipStage.SWEETHEART to "Hari pasar terasa dua kali lebih menyenangkan saat melihat senyummu.",
                RelationshipStage.PARTNER to "Apa pun yang kamu bawa atau butuhkan, koperasi hati ini selalu berpihak padamu!"
            ),
            confessionAcceptLine = "Haha, deal terbaik seumur hidupku! Aku berjanji menjagamu dengan setia dan terbuka.",
            confessionDeclineLine = "Aduh, tersanjung rasanya! Tapi ayo bangun kepercayaan kita pelan-pelan lebih dalam dulu ya.",
            breakupLine = "Jangan sungkan mampir ke lapak kapan saja—aku tetap mendoakan yang terbaik untukmu."
        ),
        CharacterSeedSpec(
            id = "fan_healer",
            name = "Elira Cahaya",
            age = 24,
            gender = "Wanita",
            world = "FANTASY",
            occupation = "Tabib Kuil Desa",
            avatarEmoji = "🌿",
            role = RelationshipRole.HEALER,
            personality = "Lembut, penyabar, berhati emas",
            personalGoal = "Meracik obat penawar kabut beracun untuk warga desa perbatasan.",
            likedGiftTypes = listOf("potion", "material"),
            dislikedGiftTypes = listOf("weapon"),
            likedDateIds = listOf("picnic", "festival"),
            dislikedDateIds = listOf("training"),
            synergizesWith = listOf("real_neighbor", "real_librarian", "fan_tavern"),
            clashesWith = listOf("fan_merchant"),
            chapterTitles = listOf("Cahaya di Pos Medis", "Herba Embun Pagi", "Doa untuk Para Penjaga", "Malam Tanpa Luka", "Lentera Penyembuh Abadi"),
            questTitles = listOf("Kumpulkan Herba Pembersih", "Rawat Penjelajah Terluka", "Uji Ramuan Penawar Kabut", "Antar Obat ke Pos Jauh", "Lindungi Taman Tabib"),
            chapterTexts = listOf(
                "Elira membalut lukamu dengan kain bersih sambil mengingatkan agar tak bertarung melampaui batas.",
                "Bersama di ladang herba, Elira menunjukkan tanaman langka yang hanya mekar saat pagi cerah.",
                "Ia bercerita bagaimana setiap warga desa bergantung pada ketenangan tabib saat badai monster datang.",
                "Elira menggenggam tanganmu sejenak dengan sinar penyembuhan lembut, berharap kamu selalu kembali utuh.",
                "Bersama Elira, luka terberat pun selalu menemukan tempat untuk pulih."
            ),
            greetings = mapOf(
                RelationshipStage.STRANGER to "Selamat datang di pondok tabib. Apakah ada luka yang perlu kurawat?",
                RelationshipStage.FRIEND to "Syukurlah kamu kembali dengan selamat. Istirahatlah sebentar di sini.",
                RelationshipStage.CLOSE to "Hatiku selalu lega setiap kali melihatmu pulang tanpa luka parah.",
                RelationshipStage.SWEETHEART to "Keselamatanmu sangat berarti bagiku—jangan lupa bawa ramuan ya.",
                RelationshipStage.PARTNER to "Cahaya penyembuhanku akan selalu menyertai setiap langkahmu, pahlawanku."
            ),
            confessionAcceptLine = "Dari semua doa kesembuhan yang kupanjatkan, memilikimu di sisiku adalah jawaban paling indah.",
            confessionDeclineLine = "Perasaanmu sangat lembut dan tulus, namun izinkan kita memperdalam kepercayaan ini terlebih dahulu.",
            breakupLine = "Semoga berkah pemulihan dan keselamatan selalu menyertai perjalananmu."
        ),
        CharacterSeedSpec(
            id = "fan_archer",
            name = "Kaelen Rimba",
            age = 26,
            gender = "Pria",
            world = "FANTASY",
            occupation = "Pemanah Pengintai Rimba",
            avatarEmoji = "🏹",
            role = RelationshipRole.MAGE,
            personality = "Tenang, jeli, setia melindungi dari kejauhan",
            personalGoal = "Memetakan seluruh jalur aman bagi kafilah di hutan berkabut.",
            likedGiftTypes = listOf("weapon", "material"),
            dislikedGiftTypes = listOf("accessory"),
            likedDateIds = listOf("training", "picnic"),
            dislikedDateIds = listOf("shopping"),
            synergizesWith = listOf("real_trainer", "fan_knight", "fan_tavern"),
            clashesWith = listOf("real_coworker", "fan_merchant"),
            chapterTitles = listOf("Jejak di Atas Dahan", "Panah Penunjuk Arah", "Api Unggun Sunyi", "Peta Hutan Kabut", "Penjaga Horison"),
            questTitles = listOf("Amati Jejak Monster", "Raut Anak Panah Kayu", "Jaga Menara Pengawas", "Tandai Jalan Aman Kafilah", "Tuntaskan Peta Rimba"),
            chapterTexts = listOf(
                "Kaelen jarang banyak bicara, tetapi ia langsung menandai jebakan monster di sepanjang jalurmu.",
                "Ia mengajarimu membaca arah angin dan jejak langkah di lumut lembap dengan sangat sabar.",
                "Di depan api unggun kecil, Kaelen bercerita tentang masa kecilnya belajar memanah untuk menjaga desa.",
                "Kaelen menyerahkan kompas ukirannya padamu agar kamu tak pernah tersesat dalam kabut.",
                "Kini setiap ekspedisi terasa punya arah yang pasti, karena kalian saling mengawasi punggung satu sama lain."
            ),
            greetings = mapOf(
                RelationshipStage.STRANGER to "Hati-hati melangkah. Jalur depan dipenuhi kabut dan jejak binatang liar.",
                RelationshipStage.FRIEND to "Instingmu makin tajam belakangan ini. Butuh informasi jalur aman?",
                RelationshipStage.CLOSE to "Kalau kau berniat masuk hutan dalam, beritahu aku—biar kupantau dari bukit.",
                RelationshipStage.SWEETHEART to "Di tengah sunyi hutan, bayanganmu yang paling sering kuingat.",
                RelationshipStage.PARTNER to "Selama aku memegang busur ini, tak ada bahaya yang luput di dekatmu."
            ),
            confessionAcceptLine = "Aku bukan orang yang pandai merangkai kata, tapi kesetiaanku padamu tak pernah meleset dari sasaran.",
            confessionDeclineLine = "Aku menghormati kejujuranmu, tapi aku masih belajar membuka hati lebih jauh lagi.",
            breakupLine = "Jaga langkahmu di rimba. Sebagai sahabat pengintai, aku tetap menghormatimu."
        ),
        CharacterSeedSpec(
            id = "fan_mage",
            name = "Lyra Astral",
            age = 25,
            gender = "Wanita",
            world = "FANTASY",
            occupation = "Penyihir Menara Bintang",
            avatarEmoji = "✨",
            role = RelationshipRole.MAGE,
            personality = "Puitis, ingin tahu, bersemangat soal ilmu sihir",
            personalGoal = "Menyelaraskan aliran mana antara dua dunia tanpa merusak alam.",
            likedGiftTypes = listOf("scroll", "potion", "loot"),
            dislikedGiftTypes = listOf("armor"),
            likedDateIds = listOf("festival", "picnic"),
            dislikedDateIds = listOf("training"),
            synergizesWith = listOf("real_librarian", "real_barista", "fan_healer"),
            clashesWith = listOf("real_trainer"),
            chapterTitles = listOf("Percikan Mana Pertama", "Teleskop Menara Tua", "Mantra Cahaya Damai", "Langit Beribu Bintang", "Harmoni Dua Dunia"),
            questTitles = listOf("Catat Aliran Kristal Mana", "Stabilkan Rune Penjaga", "Uji Lentera Sihir Malam", "Amati Gerhana Bintang", "Sempurnakan Lingkar Damai"),
            chapterTexts = listOf(
                "Lyra kagum mendengar bahwa kamu menyeberang antar dunia dan langsung mencatat pengamatanmu di jurnal bercahaya.",
                "Lewat teropong menara, ia menunjukkan konstelasi yang konon bersinar di atas kedua dunia secara bersamaan.",
                "Mantra kembang api kecil buatannya gagal sedikit, membuat kalian berdua tertawa di beranda menara.",
                "Lyra mengakui bahwa penelitiannya jauh lebih bermakna sejak kamu hadir sebagai rekan diskusi terbaiknya.",
                "Bersama Lyra, ilmu dan rasa ingin tahu berpadu menjadi ikatan yang penuh keajaiban."
            ),
            greetings = mapOf(
                RelationshipStage.STRANGER to "Oh, seorang pengelana dua dunia! Aura energi di sekitarmu unik sekali.",
                RelationshipStage.FRIEND to "Selamat datang di menara! Aku baru menemukan teori menarik soal aliran XP!",
                RelationshipStage.CLOSE to "Kehadiranmu selalu membuat ruang belajarku terasa hidup dan hangat.",
                RelationshipStage.SWEETHEART to "Bintang-bintang malam ini pun tidak secerah saat kita mengobrol berdua.",
                RelationshipStage.PARTNER to "Dua dunia boleh terpisah jarak, tapi ikatan kita selaras di setiap langit."
            ),
            confessionAcceptLine = "Bintang pun setuju dengan keputusan ini! Aku bahagia sekali menerimamu sebagai pasanganku.",
            confessionDeclineLine = "Sungguh manis mendengar pengakuanmu, tapi beri kita waktu mempererat persahabatan ini lebih dulu ya.",
            breakupLine = "Semoga bintang penuntun selalu menerangi jalanmu di kedua dunia."
        ),
        CharacterSeedSpec(
            id = "fan_merchant",
            name = "Darian Emas",
            age = 29,
            gender = "Pria",
            world = "FANTASY",
            occupation = "Saudagar Karavan Lintas Wilayah",
            avatarEmoji = "⚖️",
            role = RelationshipRole.MERCHANT,
            personality = "Elegan, berpengalaman, jujur dalam transaksi",
            personalGoal = "Membangun jalur perdagangan aman bebas bandit lintas lima wilayah.",
            likedGiftTypes = listOf("accessory", "loot", "scroll"),
            dislikedGiftTypes = listOf("food"),
            likedDateIds = listOf("shopping", "festival"),
            dislikedDateIds = listOf("training"),
            synergizesWith = listOf("real_coworker", "real_vendor", "fan_knight"),
            clashesWith = listOf("fan_healer", "fan_archer"),
            chapterTitles = listOf("Kafilah di Gerbang Kota", "Batu Permata Tak Bernilai", "Perjanjian Para Saudagar", "Jamuan Teh Karavan", "Kemitraan Sejati"),
            questTitles = listOf("Taksir Barang Karavan", "Amankan Surat Izin Dagang", "Cari Mitra Pemasok Relik", "Kawalan Rute Dagang Aman", "Buka Balai Dagang Baru"),
            chapterTexts = listOf(
                "Darian menaksir barang temuanmu dengan adil dan memuji matamu yang jeli melihat kualitas.",
                "Di tengah perjalanan karavan, ia menunjukkan cara membedakan artefak asli dari barang tiruan.",
                "Meski tampak berhitung, Darian diam-diam menyumbangkan setengah labanya untuk desa yang tertimpa bencana.",
                "Dalam jamuan teh karavan, Darian berkata bahwa kepercayaanmu adalah investasi yang tak ternilai.",
                "Bersama Darian, setiap hasil jerih payahmu selalu dihargai setinggi-tingginya."
            ),
            greetings = mapOf(
                RelationshipStage.STRANGER to "Salam hormat, pengelana! Mari lihat koleksi karavan terbaik kami.",
                RelationshipStage.FRIEND to "Ah, sahabat yang membawa keberuntungan! Ada relik menarik hari ini?",
                RelationshipStage.CLOSE to "Untukmu, aku selalu terbuka berbagi informasi harga terbaik sebelum pasar dibuka.",
                RelationshipStage.SWEETHEART to "Emas berkilau di peti, namun kehadiranmulah harta yang paling kunantikan.",
                RelationshipStage.PARTNER to "Kafilah ini dan seluruh jaringan dagangku siap mendukung perjuanganmu!"
            ),
            confessionAcceptLine = "Tak ada perjanjian yang lebih membahagiakan selain berjalan bersamamu dengan setia.",
            confessionDeclineLine = "Aku sangat menghargaimu, namun hubungan butuh fondasi kedekatan yang lebih matang sebelum melangkah ke sana.",
            breakupLine = "Pintu karavanku tetap menyambutmu dengan hormat sebagai mitra dan sahabat."
        ),
        CharacterSeedSpec(
            id = "fan_knight",
            name = "Seraphina Besi",
            age = 27,
            gender = "Wanita",
            world = "FANTASY",
            occupation = "Komandan Ksatria Penjaga",
            avatarEmoji = "🛡️",
            role = RelationshipRole.KNIGHT,
            personality = "Tegas, berwibawa, sangat setia pada keadilan",
            personalGoal = "Melatih generasi penjaga muda yang berani dan penuh belas kasih.",
            likedGiftTypes = listOf("weapon", "armor"),
            dislikedGiftTypes = listOf("loot"),
            likedDateIds = listOf("training", "festival"),
            dislikedDateIds = listOf("shopping"),
            synergizesWith = listOf("real_trainer", "fan_archer", "real_coworker"),
            clashesWith = listOf("fan_tavern"),
            chapterTitles = listOf("Sumpah di Gerbang Besi", "Baja yang Ditempa", "Barisan Para Rekrutan", "Malam Penjaga Menara", "Perisai Tak Terpecahkan"),
            questTitles = listOf("Periksa Kesiapan Perisai", "Bantu Latih Penjaga Muda", "Patroli Batas Wilayah", "Tegakkan Panji Kehormatan", "Upacara Penjaga Utama"),
            chapterTexts = listOf(
                "Seraphina menguji kuda-kudamu dan langsung menghargai disiplinmu yang jarang dimiliki pemula.",
                "Di lapangan latihan, ia berbagi filosofi bahwa perisai diciptakan untuk melindungi, bukan pamer kekuatan.",
                "Saat rekrutan gugup menghadapi badai monster, ketenangan kalian berdua membangkitkan semangat seluruh barisan.",
                "Melepas zirah berat di sore hari, Seraphina tersenyum lembut—sisi manusiawi yang jarang ia perlihatkan.",
                "Kalian berdiri sejajar sebagai pelindung yang saling menguatkan di masa damai maupun genting."
            ),
            greetings = mapOf(
                RelationshipStage.STRANGER to "Tegakkan badanmu, petualang. Gerbang kota terjaga selama para ksatria berdiri.",
                RelationshipStage.FRIEND to "Ketangguhanmu patut dipuji. Mau berlatih teknik bertahan bersama?",
                RelationshipStage.CLOSE to "Aku percaya penuh padamu di garis depan—maupun di saat tenang.",
                RelationshipStage.SWEETHEART to "Di balik baju zirah ini, hatiku selalu merasa damai bersamamu.",
                RelationshipStage.PARTNER to "Selama perisaiku berdiri, aku akan memastikan kita melangkah selamat bersama."
            ),
            confessionAcceptLine = "Dengan penuh kehormatan dan ketulusan hati—aku bersedia berjalan sebagai pasanganmu.",
            confessionDeclineLine = "Keberanianmu menyatakan perasaan patut dihormati, tetapi biarkan kita mempererat ikatan ini dulu.",
            breakupLine = "Kehormatanku padamu tetap terjaga selamanya. Teruslah berjuang dengan mulia."
        ),
        CharacterSeedSpec(
            id = "fan_tavern",
            name = "Bram Bara",
            age = 30,
            gender = "Pria",
            world = "FANTASY",
            occupation = "Pemilik Kedai & Juru Masak",
            avatarEmoji = "🍲",
            role = RelationshipRole.COOK,
            personality = "Hangat, ceria, penggerak semangat para petualang",
            personalGoal = "Mengadakan festival panen dan hidangan gratis tahunan bagi warga desa.",
            likedGiftTypes = listOf("food", "material"),
            dislikedGiftTypes = listOf("scroll"),
            likedDateIds = listOf("festival", "picnic"),
            dislikedDateIds = listOf("shopping"),
            synergizesWith = listOf("real_neighbor", "fan_healer", "fan_archer"),
            clashesWith = listOf("fan_knight"),
            chapterTitles = listOf("Tungku Kedai Hangat", "Sup Perintis Pertama", "Kisah di Balik Meja Kayu", "Malam Musik Desa", "Pesta Panen Penuh Tawa"),
            questTitles = listOf("Kumpulkan Bahan Sup Hangat", "Layani Meja Petualang", "Cicipi Menu Festival", "Siapkan Panggangan Alun-Alun", "Pimpin Festival Panen Desa"),
            chapterTexts = listOf(
                "Bram menyuguhkan semangkuk sup panas ekstra besar begitu tahu kamu baru saja kembali dari hutan.",
                "Dapur kedainya selalu riuh penuh tawa saat Bram mengajakmu mencicipi bumbu rahasia rimba.",
                "Ia mengenang para petualang yang pernah singgah dan berkata kamu memiliki hati paling tulus.",
                "Saat kedai tutup, Bram menyeduh cokelat hangat dan mendengarkan segala keluh kesahmu.",
                "Bersama Bram, meja makan selalu menjadi tempat terbaik untuk merayakan kemenangan hidup."
            ),
            greetings = mapOf(
                RelationshipStage.STRANGER to "Masuk, masuk! Tungku selalu menyala dan sup selalu hangat di kedai Bram!",
                RelationshipStage.FRIEND to "Haha, pahlawan kita datang! Duduklah, ada porsi istimewa buatmu!",
                RelationshipStage.CLOSE to "Kedai serasa sepi kalau seharian kamu belum mampir menyapa!",
                RelationshipStage.SWEETHEART to "Semua resepku terasa lebih enak setiap kali kubuat memikirkan senyummu.",
                RelationshipStage.PARTNER to "Pulang dari misi apa pun, meja terbaik dan pelukan hangat di kedai ini selalu milikmu!"
            ),
            confessionAcceptLine = "Wah, hatiku rasanya mekar seperti roti panggang! Ayo kita bangun hidup hangat bersama-sama!",
            confessionDeclineLine = "Haha, terima kasih banyak atas ketulusanmu! Ayo bersenang-senang sebagai teman dekat lebih lama dulu ya.",
            breakupLine = "Meja kedai tetap terbuka lebar buatmu kapan saja, kawan baikku!"
        )
    )

    val CHARACTERS: List<RelationshipCharacterDefinition> = CHARACTER_SEEDS.map { spec ->
        val stages = listOf(
            RelationshipStage.STRANGER,
            RelationshipStage.FRIEND,
            RelationshipStage.CLOSE,
            RelationshipStage.SWEETHEART,
            RelationshipStage.PARTNER
        )
        val chapters = (0 until 5).map { idx ->
            RelationshipChapterDefinition(
                chapter = idx + 1,
                title = spec.chapterTitles[idx],
                requiredStage = stages[idx],
                questTitle = spec.questTitles[idx],
                questEnergyCost = 12 + idx * 3,
                storyText = spec.chapterTexts[idx]
            )
        }
        RelationshipCharacterDefinition(
            id = spec.id,
            name = spec.name,
            age = maxOf(RelationshipConfig.MIN_CHARACTER_AGE, spec.age),
            gender = spec.gender,
            world = spec.world,
            occupation = spec.occupation,
            avatarEmoji = spec.avatarEmoji,
            role = spec.role,
            personality = spec.personality,
            personalGoal = spec.personalGoal,
            likedGiftTypes = spec.likedGiftTypes,
            dislikedGiftTypes = spec.dislikedGiftTypes,
            likedDateIds = spec.likedDateIds,
            dislikedDateIds = spec.dislikedDateIds,
            synergizesWith = spec.synergizesWith,
            clashesWith = spec.clashesWith,
            greetings = spec.greetings,
            confessionAcceptLine = spec.confessionAcceptLine,
            confessionDeclineLine = spec.confessionDeclineLine,
            breakupLine = spec.breakupLine,
            chapters = chapters
        )
    }

    val CHARACTER_MAP: Map<String, RelationshipCharacterDefinition> = CHARACTERS.associateBy { it.id }
    val DATE_MAP: Map<String, DateActivityDefinition> = DATE_ACTIVITIES.associateBy { it.id }

    fun stageFor(affection: Int, isPartner: Boolean): RelationshipStage {
        if (isPartner) return RelationshipStage.PARTNER
        return when {
            affection >= RelationshipConfig.STAGE_SWEETHEART_MIN -> RelationshipStage.SWEETHEART
            affection >= RelationshipConfig.STAGE_CLOSE_MIN -> RelationshipStage.CLOSE
            affection >= RelationshipConfig.STAGE_FRIEND_MIN -> RelationshipStage.FRIEND
            else -> RelationshipStage.STRANGER
        }
    }

    fun minAffectionForStage(stage: RelationshipStage): Int = when (stage) {
        RelationshipStage.STRANGER -> 0
        RelationshipStage.FRIEND -> RelationshipConfig.STAGE_FRIEND_MIN
        RelationshipStage.CLOSE -> RelationshipConfig.STAGE_CLOSE_MIN
        RelationshipStage.SWEETHEART -> RelationshipConfig.STAGE_SWEETHEART_MIN
        RelationshipStage.PARTNER -> RelationshipConfig.STAGE_PARTNER_AFFECTION_MIN
    }

    fun itemTypeLabel(type: String): String = when (type) {
        "weapon" -> "Senjata"
        "armor" -> "Zirah"
        "accessory" -> "Aksesori"
        "potion" -> "Ramuan"
        "scroll" -> "Gulungan"
        "food" -> "Makanan"
        "material" -> "Bahan"
        "loot" -> "Relik/Jarahan"
        else -> type
    }

    fun homeMaxPartnerSlots(tier: String?): Int = when (tier) {
        "manor" -> 5
        "house" -> 3
        "cottage" -> 2
        "tent" -> 1
        else -> 0
    }
}

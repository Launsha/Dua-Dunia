import { RelationshipConfig, getHeroTier } from './scaling';
import type {
  BusinessId,
  DateActivityDefinition,
  DateActivityId,
  HomeTierId,
  ItemType,
  PartnerMood,
  PlayerState,
  RelationshipBenefitsSummary,
  RelationshipChapterDefinition,
  RelationshipCharacterDefinition,
  RelationshipProgressState,
  RelationshipRole,
  RelationshipStage,
  WorldType,
} from './types';

export const DATE_ACTIVITIES: DateActivityDefinition[] = [
  {
    id: 'picnic',
    name: 'Piknik Santai',
    subtitle: 'Menikmati bekal dan udara segar di taman atau padang rumput',
    icon: '🧺',
    energyCost: 14,
    moneyCost: 25_000,
    baseAffection: 10,
    likedBonusAffection: 6,
    sceneTemplate: 'Kalian menggelar tikar di bawah pohon rindang, bertukar cerita ringan sambil menikmati camilan hangat.',
  },
  {
    id: 'festival',
    name: 'Kunjungi Festival',
    subtitle: 'Berjalan di antara lentera, musik akustik, dan stan kerajinan',
    icon: '🏮',
    energyCost: 16,
    moneyCost: 45_000,
    baseAffection: 11,
    likedBonusAffection: 7,
    sceneTemplate: 'Lampu lentera menerangi jalanan ramai saat kalian mencicipi jajanan festival dan tertawa bersama.',
  },
  {
    id: 'training',
    name: 'Latihan Bersama',
    subtitle: 'Berlatih kebugaran, ketangkasan, dan saling menyemangati',
    icon: '🏋️',
    energyCost: 18,
    moneyCost: 15_000,
    baseAffection: 10,
    likedBonusAffection: 7,
    sceneTemplate: 'Kalian berlatih bersama dengan ritme yang kompak, menutup sesi dengan segelas air dingin dan senyum puas.',
  },
  {
    id: 'shopping',
    name: 'Jalan & Belanja',
    subtitle: 'Menelusuri pasar, toko buku, atau kios pernak-pernik unik',
    icon: '🛍️',
    energyCost: 12,
    moneyCost: 50_000,
    baseAffection: 9,
    likedBonusAffection: 7,
    sceneTemplate: 'Kalian berkeliling memilih pernak-pernik kecil dan berdiskusi tentang rencana hari-hari mendatang.',
  },
];

interface CharacterTemplateSpec {
  id: string;
  name: string;
  age: number;
  gender: 'Pria' | 'Wanita';
  world: WorldType;
  occupation: string;
  avatarEmoji: string;
  role: RelationshipRole;
  personality: string;
  personalGoal: string;
  likedGiftTypes: ItemType[];
  dislikedGiftTypes: ItemType[];
  likedDateIds: DateActivityId[];
  dislikedDateIds: DateActivityId[];
  synergizesWith: string[];
  clashesWith: string[];
  chapterTitles: [string, string, string, string, string];
  questTitles: [string, string, string, string, string];
  chapterTexts: [string, string, string, string, string];
  greetings: Record<RelationshipStage, string>;
  confessionAcceptLine: string;
  confessionDeclineLine: string;
  breakupLine: string;
}

const ROLE_BENEFIT_LABELS: Record<RelationshipRole, string> = {
  HEALER: 'Pemulihan HP lebih efektif (+% HP pulih, berskala Tier)',
  MERCHANT: 'Harga jual barang & jarahan lebih tinggi (+% Jual, berskala Tier)',
  KNIGHT: 'Tambahan Pertahanan tempur (+DEF, berskala Tier)',
  MAGE: 'Tambahan perolehan XP misi (+% XP, berskala Tier)',
  COOK: 'Buff masakan lebih kuat (+Win% & +Serap HP, berskala Tier)',
};

function buildCharacterFromConfig(spec: CharacterTemplateSpec): RelationshipCharacterDefinition {
  const stages: RelationshipStage[] = ['STRANGER', 'FRIEND', 'CLOSE', 'SWEETHEART', 'PARTNER'];
  const chapters: RelationshipChapterDefinition[] = [0, 1, 2, 3, 4].map((idx) => ({
    chapter: idx + 1,
    title: spec.chapterTitles[idx],
    requiredStage: stages[idx],
    questTitle: spec.questTitles[idx],
    questEnergyCost: 12 + idx * 3,
    storyText: spec.chapterTexts[idx],
  }));
  return {
    id: spec.id,
    name: spec.name,
    age: Math.max(RelationshipConfig.MIN_CHARACTER_AGE, spec.age),
    gender: spec.gender,
    world: spec.world,
    occupation: spec.occupation,
    avatarEmoji: spec.avatarEmoji,
    role: spec.role,
    roleBenefitLabel: ROLE_BENEFIT_LABELS[spec.role],
    personality: spec.personality,
    personalGoal: spec.personalGoal,
    likedGiftTypes: spec.likedGiftTypes,
    dislikedGiftTypes: spec.dislikedGiftTypes,
    likedDateIds: spec.likedDateIds,
    dislikedDateIds: spec.dislikedDateIds,
    synergizesWith: spec.synergizesWith,
    clashesWith: spec.clashesWith,
    greetings: spec.greetings,
    confessionAcceptLine: spec.confessionAcceptLine,
    confessionDeclineLine: spec.confessionDeclineLine,
    breakupLine: spec.breakupLine,
    chapters,
  };
}

const RELATIONSHIP_CHARACTER_SPECS: CharacterTemplateSpec[] = [
  {
    id: 'real_neighbor',
    name: 'Sari Kusuma',
    age: 24,
    gender: 'Wanita',
    world: 'REAL',
    occupation: 'Tetangga & Perawat Tanaman',
    avatarEmoji: '🌻',
    role: 'COOK',
    personality: 'Hangat, perhatian, suka berbagi masakan rumahan',
    personalGoal: 'Membangun kebun komunitas yang asri untuk warga sekitar.',
    likedGiftTypes: ['food', 'material'],
    dislikedGiftTypes: ['weapon'],
    likedDateIds: ['picnic', 'shopping'],
    dislikedDateIds: ['training'],
    synergizesWith: ['real_barista', 'fan_tavern', 'fan_healer'],
    clashesWith: ['real_coworker'],
    chapterTitles: [
      'Sapaan Pagi di Teras',
      'Bibit Pertama Kebun Warga',
      'Resep Hangat Keluarga',
      'Malam Lentera di Taman',
      'Janji Tumbuh Bersama',
    ],
    questTitles: [
      'Bantu Angkat Pot Tanaman',
      'Cari Bahan Kompos Segar',
      'Cicipi Menu Masakan Baru',
      'Rapikan Gazebo Kebun',
      'Rayakan Panen Perdana',
    ],
    chapterTexts: [
      'Sari tersenyum ramah sambil menyodorkan sekotak kue bolu buatan sendiri untuk menyambut pagimu.',
      'Kalian menanam bibit bunga matahari bersama; Sari cerita betapa ia ingin lingkungan ini lebih hangat.',
      'Di dapur kecilnya, Sari membagikan resep kaldu rahasia yang membuatmu selalu bersemangat.',
      'Kebun komunitas akhirnya bersinar indah. Sari bilang kehadiranmu membuat hari-harinya terasa ringan.',
      'Bersama Sari, setiap pulang ke rumah terasa penuh ketenangan dan dukungan tulus.',
    ],
    greetings: {
      STRANGER: 'Selamat pagi! Senang akhirnya bisa menyapa tetangga baru di sebelah.',
      FRIEND: 'Hei, kebetulan lewat! Aku baru saja memanggang roti, mau coba?',
      CLOSE: 'Senang melihatmu lagi hari ini. Bagaimana kabar dua duniamu?',
      SWEETHEART: 'Aku selalu menantikan obrolan santai kita seperti ini.',
      PARTNER: 'Pulanglah dengan selamat setiap hari ya—ada teh hangat menunggumu di sini.',
    },
    confessionAcceptLine: 'Aku juga merasakan hal yang sama sejak lama. Ayo kita jaga langkah ini bersama dengan saling menghargai.',
    confessionDeclineLine: 'Terima kasih sudah jujur padaku. Aku menghargaimu, tapi beri aku waktu agar kita semakin dekat dulu ya.',
    breakupLine: 'Kita tetap bisa saling menyapa sebagai tetangga yang baik. Terima kasih untuk kenangan hangatnya.',
  },
  {
    id: 'real_barista',
    name: 'Raka Pratama',
    age: 25,
    gender: 'Pria',
    world: 'REAL',
    occupation: 'Barista Kafe Sudut Kota',
    avatarEmoji: '☕',
    role: 'HEALER',
    personality: 'Tenang, artistik, pendengar yang baik',
    personalGoal: 'Meracik menu minuman herbal Nusantara yang menenangkan jiwa.',
    likedGiftTypes: ['food', 'potion'],
    dislikedGiftTypes: ['armor'],
    likedDateIds: ['festival', 'picnic'],
    dislikedDateIds: ['training'],
    synergizesWith: ['real_neighbor', 'real_librarian', 'fan_mage'],
    clashesWith: ['real_trainer'],
    chapterTitles: [
      'Aroma Kopi Senja',
      'Eksperimen Teh Rempah',
      'Catatan Lagu Akustik',
      'Meja Pojok Favorit',
      'Racikan untuk Berdua',
    ],
    questTitles: [
      'Uji Cita Rasa Seduhan',
      'Beli Rempah Jahe Segar',
      'Bantu Tata Panggung Kafe',
      'Rancang Menu Akhir Pekan',
      'Tutup Kafe dengan Tenang',
    ],
    chapterTexts: [
      'Raka menyeduh kopi dengan telaten dan mendengarkan ceritamu tanpa menghakimi.',
      'Eksperimen teh jahe madu miliknya berhasil! Raka menamai minuman percobaan itu dengan inisialmu.',
      'Saat kafe sepi, Raka memetik gitar pelan dan berbagi mimpi membuka kedai ramah pembaca.',
      'Raka selalu menyiapkan cangkir hangat khusus untukmu begitu melihatmu melangkah masuk.',
      'Di sela kesibukan dunia, kalian berdua selalu tahu cara memperlambat waktu dan saling menenangkan.',
    ],
    greetings: {
      STRANGER: 'Selamat datang di kafe! Mau pesan kopi susu atau teh hangat hari ini?',
      FRIEND: 'Duduklah dulu, kebetulan aku baru menyeduh satu teko ekstra.',
      CLOSE: 'Wajahmu kelihatan agak lelah—biar kubuatkan racikan pemulih spesial.',
      SWEETHEART: 'Setiap kali kamu datang, suasana kafe langsung terasa jauh lebih cerah.',
      PARTNER: 'Apa pun yang kamu hadapi hari ini, cangkir dan telingaku selalu tersedia untukmu.',
    },
    confessionAcceptLine: 'Aku menunggu momen ini, sungguh. Ayo jalani hubungan ini dengan jujur, santai, dan saling mendukung.',
    confessionDeclineLine: 'Kamu orang yang hebat, tapi kurasa kita perlu mengenal ritme masing-masing lebih baik sebelum melangkah lebih jauh.',
    breakupLine: 'Pintu kafe tetap terbuka kalau kamu butuh kopi atau teman mengobrol yang tulus.',
  },
  {
    id: 'real_coworker',
    name: 'Nadia Putri',
    age: 26,
    gender: 'Wanita',
    world: 'REAL',
    occupation: 'Analis Proyek Kota',
    avatarEmoji: '💼',
    role: 'MERCHANT',
    personality: 'Cerdas, terstruktur, sangat menghargai kejujuran',
    personalGoal: 'Memimpin tim riset yang efisien tanpa mengorbankan keseimbangan hidup.',
    likedGiftTypes: ['scroll', 'accessory'],
    dislikedGiftTypes: ['loot'],
    likedDateIds: ['shopping', 'festival'],
    dislikedDateIds: ['picnic'],
    synergizesWith: ['real_vendor', 'fan_merchant', 'fan_knight'],
    clashesWith: ['real_neighbor', 'fan_archer'],
    chapterTitles: [
      'Rekan Satu Meja',
      'Lembur yang Teratur',
      'Strategi Presentasi Besar',
      'Istirahat dari Target',
      'Mitra Seimbang',
    ],
    questTitles: [
      'Bantu Rapikan Berkas Audit',
      'Siapkan Bahan Presentasi',
      'Negosiasi Jadwal Vendor',
      'Ajak Keluar Saat Jam Makan',
      'Rayakan Proyek Sukses',
    ],
    chapterTexts: [
      'Nadia terlihat tegas saat rapat, namun diam-diam menyelipkan catatan kecil berisi tips hemat waktu untukmu.',
      'Kalian menyelesaikan laporan dua jam lebih cepat dari perkiraan dan tertawa lega di lobi kantor.',
      'Nadia mengakui bahwa ia kagum dengan ketekunanmu menjaga tanggung jawab di dua tempat sekaligus.',
      'Untuk pertama kalinya, Nadia menutup laptop tepat waktu demi berjalan santai bersamamu.',
      'Kalian membangun kesepakatan dewasa: saling mendukung ambisi, sekaligus saling mengingatkan untuk beristirahat.',
    ],
    greetings: {
      STRANGER: 'Halo, tolong pastikan laporan bagianmu rapi sebelum jam tiga ya.',
      FRIEND: 'Kerjamu belakangan rapi sekali. Ada waktu lima menit untuk minum air?',
      CLOSE: 'Jujur, bekerja di dekatmu bikin tekanan kantor jauh lebih mudah diatasi.',
      SWEETHEART: 'Jadwalku padat, tapi aku selalu menyisihkan waktu khusus untuk kita berdua.',
      PARTNER: 'Partner terbaikku—baik di perencanaan hidup maupun di hari-hari biasa.',
    },
    confessionAcceptLine: 'Biasanya aku menghitung segala risiko, tapi bersamamu aku yakin seratus persen. Aku mau menjadi pasanganmu.',
    confessionDeclineLine: 'Aku menghargai keberanianmu, namun aku belum siap berkomitmen sebelum kita lebih selaras.',
    breakupLine: 'Profesionalitas dan rasa hormatku padamu tidak berubah. Semoga tujuanmu tetap tercapai.',
  },
  {
    id: 'real_librarian',
    name: 'Bima Santoso',
    age: 27,
    gender: 'Pria',
    world: 'REAL',
    occupation: 'Pustakawan Kota',
    avatarEmoji: '📚',
    role: 'MAGE',
    personality: 'Tenang, jenaka secara halus, haus ilmu',
    personalGoal: 'Mendigitalkan arsip dongeng dan manuskrip kuno kota agar tak hilang.',
    likedGiftTypes: ['scroll', 'loot'],
    dislikedGiftTypes: ['weapon'],
    likedDateIds: ['picnic', 'festival'],
    dislikedDateIds: ['training'],
    synergizesWith: ['real_barista', 'fan_mage', 'fan_healer'],
    clashesWith: ['real_vendor'],
    chapterTitles: [
      'Rak Buku Sejarah',
      'Manuskrip yang Tertinggal',
      'Klub Baca Sore',
      'Peta Bintang di Kertas Tua',
      'Babak Baru Tanpa Akhir',
    ],
    questTitles: [
      'Bantu Katalog Buku Lama',
      'Terjemahkan Fragmen Catatan',
      'Adakan Kelas Literasi Anak',
      'Pamerkan Arsip Bersejarah',
      'Tulis Catatan Masa Depan',
    ],
    chapterTexts: [
      'Bima merekomendasikan buku petualangan tipis yang ternyata sangat relevan dengan dunia sebelah.',
      'Di ruang arsip, Bima menemukan kemiripan simbol kuno dengan reruntuhan fantasi dan berdiskusi antusias denganmu.',
      'Suaranya yang tenang saat bercerita membuat sore di perpustakaan berlalu tanpa terasa.',
      'Bima menyelipkan pembatas buku bertuliskan kutipan hangat khusus untuk menemani perjalananmu.',
      'Baginya, kisah paling menarik bukan lagi di buku tua, melainkan bab yang kalian tulis bersama.',
    ],
    greetings: {
      STRANGER: 'Selamat datang di perpustakaan. Beri tahu kalau butuh referensi bacaan.',
      FRIEND: 'Oh, halo! Aku baru menemukan buku baru yang mungkin kamu suka.',
      CLOSE: 'Selalu ada topik seru tiap kamu mampir. Sudah sempat baca hari ini?',
      SWEETHEART: 'Meja pojok dekat jendela selalu kusisakan untukmu.',
      PARTNER: 'Setiap perjalananmu di dunia mana pun selalu menjadi cerita favoritku.',
    },
    confessionAcceptLine: 'Seperti menemukan halaman terakhir yang hilang—aku senang sekali bisa berjalan berdampingan denganmu.',
    confessionDeclineLine: 'Maafkan aku, rasanya aku masih perlu lebih banyak percakapan hangat bersamamu sebelum mengambil langkah itu.',
    breakupLine: 'Kau tetap teman diskusi yang sangat berharga bagiku. Jaga dirimu baik-baik.',
  },
  {
    id: 'real_trainer',
    name: 'Dina Wijaya',
    age: 25,
    gender: 'Wanita',
    world: 'REAL',
    occupation: 'Pelatih Kebugaran',
    avatarEmoji: '🏃',
    role: 'KNIGHT',
    personality: 'Energik, suportif, disiplin namun penuh tawa',
    personalGoal: 'Membuat kelas kebugaran komunitas gratis bagi pekerja dan pelajar.',
    likedGiftTypes: ['food', 'armor'],
    dislikedGiftTypes: ['scroll'],
    likedDateIds: ['training', 'picnic'],
    dislikedDateIds: ['shopping'],
    synergizesWith: ['fan_knight', 'fan_archer', 'real_vendor'],
    clashesWith: ['real_barista', 'fan_mage'],
    chapterTitles: [
      'Pemanasan Pagi',
      'Lari Mengitari Taman',
      'Tantangan Stamina',
      'Istirahat Usai Latihan',
      'Garis Finis Bersama',
    ],
    questTitles: [
      'Ikuti Sesi Peregangan',
      'Bantu Siapkan Kelas Lari',
      'Uji Ketangkasan Ringan',
      'Antar Peralatan Komunitas',
      'Lari Maraton Amal Kota',
    ],
    chapterTexts: [
      'Dina mengoreksi posturmu dengan ramah agar kamu tak mudah cedera saat membawa beban berat.',
      'Joging pagi bersama membuat napasmu lebih teratur dan pikiran jauh lebih jernih.',
      'Saat kamu hampir menyerah pada set terakhir, sorakan semangat Dina membuatmu berhasil menyelesaikannya.',
      'Usai sesi, Dina mengakui ia sering cemas memikirkan keselamatanmu di luar sana.',
      'Kalian sepakat saling menjaga kebugaran dan semangat—dua pilar yang tak tergoyahkan.',
    ],
    greetings: {
      STRANGER: 'Pagi! Jangan lupa pemanasan sebelum mengangkat barang berat ya.',
      FRIEND: 'Staminamu makin mantap! Siap untuk latihan ringan hari ini?',
      CLOSE: 'Senang lihat kamu selalu menyempatkan diri menjaga kesehatan.',
      SWEETHEART: 'Latihan sendirian terasa biasa saja kalau kamu nggak ikut.',
      PARTNER: 'Ayo hadapi tantangan hari ini bareng-bareng—aku ada di belakangmu!',
    },
    confessionAcceptLine: 'Yes! Nggak ada pasangan lari yang lebih cocok selain kamu. Ayo kita jalani dengan sportif dan tulus!',
    confessionDeclineLine: 'Wah, jujur itu keren! Tapi beri aku waktu lagi biar kita lebih kompak sebagai teman dekat dulu ya.',
    breakupLine: 'Tetap jaga kesehatanmu ya! Kita tetap tim yang baik sebagai teman.',
  },
  {
    id: 'real_vendor',
    name: 'Arif Budiman',
    age: 28,
    gender: 'Pria',
    world: 'REAL',
    occupation: 'Pedagang Pasar Lokal',
    avatarEmoji: '🧺',
    role: 'MERCHANT',
    personality: 'Ramah, humoris, paham nilai kerja keras',
    personalGoal: 'Membangun koperasi petani dan pengrajin lokal yang adil.',
    likedGiftTypes: ['material', 'loot', 'accessory'],
    dislikedGiftTypes: ['potion'],
    likedDateIds: ['shopping', 'festival'],
    dislikedDateIds: ['training'],
    synergizesWith: ['real_coworker', 'fan_merchant', 'real_trainer'],
    clashesWith: ['real_librarian'],
    chapterTitles: [
      'Lapak Pagi Hari',
      'Pemasok Buah Segar',
      'Tawar-Menawar Cerdas',
      'Pasar Malam Merdu',
      'Keuntungan yang Dibagi',
    ],
    questTitles: [
      'Bantu Tata Keranjang Pasar',
      'Jemput Pasokan Sayur',
      'Promosikan Koperasi Lokal',
      'Hitung Pembukuan Mingguan',
      'Resmikan Kios Koperasi',
    ],
    chapterTexts: [
      'Arif selalu menyisihkan buah terbaik dan memberi diskon tetangga sambil melontarkan pantun lucu.',
      'Membantunya mengangkut peti membuat Arif melihat kegigihanmu di balik sikap kalemmu.',
      'Arif mengajarimu membaca peluang harga tanpa mengorbankan kejujuran pada pembeli.',
      'Di pasar malam, ia bercerita tentang impiannya memastikan pedagang kecil tidak merugi.',
      'Bersama Arif, rezeki selalu terasa lebih bermakna ketika dibagikan dengan hati lapang.',
    ],
    greetings: {
      STRANGER: 'Mari mampir! Barang segar baru turun pagi ini.',
      FRIEND: 'Halo sobat! Ada cerita menarik apa dari perjalananmu hari ini?',
      CLOSE: 'Kalau kamu yang datang, selalu ada waktu mengobrol walau lapak lagi ramai.',
      SWEETHEART: 'Hari pasar terasa dua kali lebih menyenangkan saat melihat senyummu.',
      PARTNER: 'Apa pun yang kamu bawa atau butuhkan, koperasi hati ini selalu berpihak padamu!',
    },
    confessionAcceptLine: 'Haha, deal terbaik seumur hidupku! Aku berjanji menjagamu dengan setia dan terbuka.',
    confessionDeclineLine: 'Aduh, tersanjung rasanya! Tapi ayo bangun kepercayaan kita pelan-pelan lebih dalam dulu ya.',
    breakupLine: 'Jangan sungkan mampir ke lapak kapan saja—aku tetap mendoakan yang terbaik untukmu.',
  },
  {
    id: 'fan_healer',
    name: 'Elira Cahaya',
    age: 24,
    gender: 'Wanita',
    world: 'FANTASY',
    occupation: 'Tabib Kuil Desa',
    avatarEmoji: '🌿',
    role: 'HEALER',
    personality: 'Lembut, penyabar, berhati emas',
    personalGoal: 'Meracik obat penawar kabut beracun untuk warga desa perbatasan.',
    likedGiftTypes: ['potion', 'material'],
    dislikedGiftTypes: ['weapon'],
    likedDateIds: ['picnic', 'festival'],
    dislikedDateIds: ['training'],
    synergizesWith: ['real_neighbor', 'real_librarian', 'fan_tavern'],
    clashesWith: ['fan_merchant'],
    chapterTitles: [
      'Cahaya di Pos Medis',
      'Herba Embun Pagi',
      'Doa untuk Para Penjaga',
      'Malam Tanpa Luka',
      'Lentera Penyembuh Abadi',
    ],
    questTitles: [
      'Kumpulkan Herba Pembersih',
      'Rawat Penjelajah Terluka',
      'Uji Ramuan Penawar Kabut',
      'Antar Obat ke Pos Jauh',
      'Lindungi Taman Tabib',
    ],
    chapterTexts: [
      'Elira membalut lukamu dengan kain bersih sambil mengingatkan agar tak bertarung melampaui batas.',
      'Bersama di ladang herba, Elira menunjukkan tanaman langka yang hanya mekar saat pagi cerah.',
      'Ia bercerita bagaimana setiap warga desa bergantung pada ketenangan tabib saat badai monster datang.',
      'Elira menggenggam tanganmu sejenak dengan sinar penyembuhan lembut, berharap kamu selalu kembali utuh.',
      'Bersama Elira, luka terberat pun selalu menemukan tempat untuk pulih.',
    ],
    greetings: {
      STRANGER: 'Selamat datang di pondok tabib. Apakah ada luka yang perlu kurawat?',
      FRIEND: 'Syukurlah kamu kembali dengan selamat. Istirahatlah sebentar di sini.',
      CLOSE: 'Hatiku selalu lega setiap kali melihatmu pulang tanpa luka parah.',
      SWEETHEART: 'Keselamatanmu sangat berarti bagiku—jangan lupa bawa ramuan ya.',
      PARTNER: 'Cahaya penyembuhanku akan selalu menyertai setiap langkahmu, pahlawanku.',
    },
    confessionAcceptLine: 'Dari semua doa kesembuhan yang kupanjatkan, memilikimu di sisiku adalah jawaban paling indah.',
    confessionDeclineLine: 'Perasaanmu sangat lembut dan tulus, namun izinkan kita memperdalam kepercayaan ini terlebih dahulu.',
    breakupLine: 'Semoga berkah pemulihan dan keselamatan selalu menyertai perjalananmu.',
  },
  {
    id: 'fan_archer',
    name: 'Kaelen Rimba',
    age: 26,
    gender: 'Pria',
    world: 'FANTASY',
    occupation: 'Pemanah Pengintai Rimba',
    avatarEmoji: '🏹',
    role: 'MAGE',
    personality: 'Tenang, jeli, setia melindungi dari kejauhan',
    personalGoal: 'Memetakan seluruh jalur aman bagi kafilah di hutan berkabut.',
    likedGiftTypes: ['weapon', 'material'],
    dislikedGiftTypes: ['accessory'],
    likedDateIds: ['training', 'picnic'],
    dislikedDateIds: ['shopping'],
    synergizesWith: ['real_trainer', 'fan_knight', 'fan_tavern'],
    clashesWith: ['real_coworker', 'fan_merchant'],
    chapterTitles: [
      'Jejak di Atas Dahan',
      'Panah Penunjuk Arah',
      'Api Unggun Sunyi',
      'Peta Hutan Kabut',
      'Penjaga Horison',
    ],
    questTitles: [
      'Amati Jejak Monster',
      'Raut Anak Panah Kayu',
      'Jaga Menara Pengawas',
      'Tandai Jalan Aman Kafilah',
      'Tuntaskan Peta Rimba',
    ],
    chapterTexts: [
      'Kaelen jarang banyak bicara, tetapi ia langsung menandai jebakan monster di sepanjang jalurmu.',
      'Ia mengajarimu membaca arah angin dan jejak langkah di lumut lembap dengan sangat sabar.',
      'Di depan api unggun kecil, Kaelen bercerita tentang masa kecilnya belajar memanah untuk menjaga desa.',
      'Kaelen menyerahkan kompas ukirannya padamu agar kamu tak pernah tersesat dalam kabut.',
      'Kini setiap ekspedisi terasa punya arah yang pasti, karena kalian saling mengawasi punggung satu sama lain.',
    ],
    greetings: {
      STRANGER: 'Hati-hati melangkah. Jalur depan dipenuhi kabut dan jejak binatang liar.',
      FRIEND: 'Instingmu makin tajam belakangan ini. Butuh informasi jalur aman?',
      CLOSE: 'Kalau kau berniat masuk hutan dalam, beritahu aku—biar kupantau dari bukit.',
      SWEETHEART: 'Di tengah sunyi hutan, bayanganmu yang paling sering kuingat.',
      PARTNER: 'Selama aku memegang busur ini, tak ada bahaya yang luput di dekatmu.',
    },
    confessionAcceptLine: 'Aku bukan orang yang pandai merangkai kata, tapi kesetiaanku padamu tak pernah meleset dari sasaran.',
    confessionDeclineLine: 'Aku menghormati kejujuranmu, tapi aku masih belajar membuka hati lebih jauh lagi.',
    breakupLine: 'Jaga langkahmu di rimba. Sebagai sahabat pengintai, aku tetap menghormatimu.',
  },
  {
    id: 'fan_mage',
    name: 'Lyra Astral',
    age: 25,
    gender: 'Wanita',
    world: 'FANTASY',
    occupation: 'Penyihir Menara Bintang',
    avatarEmoji: '✨',
    role: 'MAGE',
    personality: 'Puitis, ingin tahu, bersemangat soal ilmu sihir',
    personalGoal: 'Menyelaraskan aliran mana antara dua dunia tanpa merusak alam.',
    likedGiftTypes: ['scroll', 'potion', 'loot'],
    dislikedGiftTypes: ['armor'],
    likedDateIds: ['festival', 'picnic'],
    dislikedDateIds: ['training'],
    synergizesWith: ['real_librarian', 'real_barista', 'fan_healer'],
    clashesWith: ['real_trainer'],
    chapterTitles: [
      'Percikan Mana Pertama',
      'Teleskop Menara Tua',
      'Mantra Cahaya Damai',
      'Langit Beribu Bintang',
      'Harmoni Dua Dunia',
    ],
    questTitles: [
      'Catat Aliran Kristal Mana',
      'Stabilkan Rune Penjaga',
      'Uji Lentera Sihir Malam',
      'Amati Gerhana Bintang',
      'Sempurnakan Lingkar Damai',
    ],
    chapterTexts: [
      'Lyra kagum mendengar bahwa kamu menyeberang antar dunia dan langsung mencatat pengamatanmu di jurnal bercahaya.',
      'Lewat teropong menara, ia menunjukkan konstelasi yang konon bersinar di atas kedua dunia secara bersamaan.',
      'Mantra kembang api kecil buatannya gagal sedikit, membuat kalian berdua tertawa di beranda menara.',
      'Lyra mengakui bahwa penelitiannya jauh lebih bermakna sejak kamu hadir sebagai rekan diskusi terbaiknya.',
      'Bersama Lyra, ilmu dan rasa ingin tahu berpadu menjadi ikatan yang penuh keajaiban.',
    ],
    greetings: {
      STRANGER: 'Oh, seorang pengelana dua dunia! Aura energi di sekitarmu unik sekali.',
      FRIEND: 'Selamat datang di menara! Aku baru menemukan teori menarik soal aliran XP!',
      CLOSE: 'Kehadiranmu selalu membuat ruang belajarku terasa hidup dan hangat.',
      SWEETHEART: 'Bintang-bintang malam ini pun tidak secerah saat kita mengobrol berdua.',
      PARTNER: 'Dua dunia boleh terpisah jarak, tapi ikatan kita selaras di setiap langit.',
    },
    confessionAcceptLine: 'Bintang pun setuju dengan keputusan ini! Aku bahagia sekali menerimamu sebagai pasanganku.',
    confessionDeclineLine: 'Sungguh manis mendengar pengakuanmu, tapi beri kita waktu mempererat persahabatan ini lebih dulu ya.',
    breakupLine: 'Semoga bintang penuntun selalu menerangi jalanmu di kedua dunia.',
  },
  {
    id: 'fan_merchant',
    name: 'Darian Emas',
    age: 29,
    gender: 'Pria',
    world: 'FANTASY',
    occupation: 'Saudagar Karavan Lintas Wilayah',
    avatarEmoji: '⚖️',
    role: 'MERCHANT',
    personality: 'Elegan, berpengalaman, jujur dalam transaksi',
    personalGoal: 'Membangun jalur perdagangan aman bebas bandit lintas lima wilayah.',
    likedGiftTypes: ['accessory', 'loot', 'scroll'],
    dislikedGiftTypes: ['food'],
    likedDateIds: ['shopping', 'festival'],
    dislikedDateIds: ['training'],
    synergizesWith: ['real_coworker', 'real_vendor', 'fan_knight'],
    clashesWith: ['fan_healer', 'fan_archer'],
    chapterTitles: [
      'Kafilah di Gerbang Kota',
      'Batu Permata Tak Bernilai',
      'Perjanjian Para Saudagar',
      'Jamuan Teh Karavan',
      'Kemitraan Sejati',
    ],
    questTitles: [
      'Taksir Barang Karavan',
      'Amankan Surat Izin Dagang',
      'Cari Mitra Pemasok Relik',
      'Kawalan Rute Dagang Aman',
      'Buka Balai Dagang Baru',
    ],
    chapterTexts: [
      'Darian menaksir barang temuanmu dengan adil dan memuji matamu yang jeli melihat kualitas.',
      'Di tengah perjalanan karavan, ia menunjukkan cara membedakan artefak asli dari barang tiruan.',
      'Meski tampak berhitung, Darian diam-diam menyumbangkan setengah labanya untuk desa yang tertimpa bencana.',
      'Dalam jamuan teh karavan, Darian berkata bahwa kepercayaanmu adalah investasi yang tak ternilai.',
      'Bersama Darian, setiap hasil jerih payahmu selalu dihargai setinggi-tingginya.',
    ],
    greetings: {
      STRANGER: 'Salam hormat, pengelana! Mari lihat koleksi karavan terbaik kami.',
      FRIEND: 'Ah, sahabat yang membawa keberuntungan! Ada relik menarik hari ini?',
      CLOSE: 'Untukmu, aku selalu terbuka berbagi informasi harga terbaik sebelum pasar dibuka.',
      SWEETHEART: 'Emas berkilau di peti, namun kehadiranmulah harta yang paling kunantikan.',
      PARTNER: 'Kafilah ini dan seluruh jaringan dagangku siap mendukung perjuanganmu!',
    },
    confessionAcceptLine: 'Tak ada perjanjian yang lebih membahagiakan selain berjalan bersamamu dengan setia.',
    confessionDeclineLine: 'Aku sangat menghargaimu, namun hubungan butuh fondasi kedekatan yang lebih matang sebelum melangkah ke sana.',
    breakupLine: 'Pintu karavanku tetap menyambutmu dengan hormat sebagai mitra dan sahabat.',
  },
  {
    id: 'fan_knight',
    name: 'Seraphina Besi',
    age: 27,
    gender: 'Wanita',
    world: 'FANTASY',
    occupation: 'Komandan Ksatria Penjaga',
    avatarEmoji: '🛡️',
    role: 'KNIGHT',
    personality: 'Tegas, berwibawa, sangat setia pada keadilan',
    personalGoal: 'Melatih generasi penjaga muda yang berani dan penuh belas kasih.',
    likedGiftTypes: ['weapon', 'armor'],
    dislikedGiftTypes: ['loot'],
    likedDateIds: ['training', 'festival'],
    dislikedDateIds: ['shopping'],
    synergizesWith: ['real_trainer', 'fan_archer', 'real_coworker'],
    clashesWith: ['fan_tavern'],
    chapterTitles: [
      'Sumpah di Gerbang Besi',
      'Baja yang Ditempa',
      'Barisan Para Rekrutan',
      'Malam Penjaga Menara',
      'Perisai Tak Terpecahkan',
    ],
    questTitles: [
      'Periksa Kesiapan Perisai',
      'Bantu Latih Penjaga Muda',
      'Patroli Batas Wilayah',
      'Tegakkan Panji Kehormatan',
      'Upacara Penjaga Utama',
    ],
    chapterTexts: [
      'Seraphina menguji kuda-kudamu dan langsung menghargai disiplinmu yang jarang dimiliki pemula.',
      'Di lapangan latihan, ia berbagi filosofi bahwa perisai diciptakan untuk melindungi, bukan pamer kekuatan.',
      'Saat rekrutan gugup menghadapi badai monster, ketenangan kalian berdua membangkitkan semangat seluruh barisan.',
      'Melepas zirah berat di sore hari, Seraphina tersenyum lembut—sisi manusiawi yang jarang ia perlihatkan.',
      'Kalian berdiri sejajar sebagai pelindung yang saling menguatkan di masa damai maupun genting.',
    ],
    greetings: {
      STRANGER: 'Tegakkan badanmu, petualang. Gerbang kota terjaga selama para ksatria berdiri.',
      FRIEND: 'Ketangguhanmu patut dipuji. Mau berlatih teknik bertahan bersama?',
      CLOSE: 'Aku percaya penuh padamu di garis depan—maupun di saat tenang.',
      SWEETHEART: 'Di balik baju zirah ini, hatiku selalu merasa damai bersamamu.',
      PARTNER: 'Selama perisaiku berdiri, aku akan memastikan kita melangkah selamat bersama.',
    },
    confessionAcceptLine: 'Dengan penuh kehormatan dan ketulusan hati—aku bersedia berjalan sebagai pasanganmu.',
    confessionDeclineLine: 'Keberanianmu menyatakan perasaan patut dihormati, tetapi biarkan kita mempererat ikatan ini dulu.',
    breakupLine: 'Kehormatanku padamu tetap terjaga selamanya. Teruslah berjuang dengan mulia.',
  },
  {
    id: 'fan_tavern',
    name: 'Bram Bara',
    age: 30,
    gender: 'Pria',
    world: 'FANTASY',
    occupation: 'Pemilik Kedai & Juru Masak',
    avatarEmoji: '🍲',
    role: 'COOK',
    personality: 'Hangat, ceria, penggerak semangat para petualang',
    personalGoal: 'Mengadakan festival panen dan hidangan gratis tahunan bagi warga desa.',
    likedGiftTypes: ['food', 'material'],
    dislikedGiftTypes: ['scroll'],
    likedDateIds: ['festival', 'picnic'],
    dislikedDateIds: ['shopping'],
    synergizesWith: ['real_neighbor', 'fan_healer', 'fan_archer'],
    clashesWith: ['fan_knight'],
    chapterTitles: [
      'Tungku Kedai Hangat',
      'Sup Perintis Pertama',
      'Kisah di Balik Meja Kayu',
      'Malam Musik Desa',
      'Pesta Panen Penuh Tawa',
    ],
    questTitles: [
      'Kumpulkan Bahan Sup Hangat',
      'Layani Meja Petualang',
      'Cicipi Menu Festival',
      'Siapkan Panggangan Alun-Alun',
      'Pimpin Festival Panen Desa',
    ],
    chapterTexts: [
      'Bram menyuguhkan semangkuk sup panas ekstra besar begitu tahu kamu baru saja kembali dari hutan.',
      'Dapur kedainya selalu riuh penuh tawa saat Bram mengajakmu mencicipi bumbu rahasia rimba.',
      'Ia mengenang para petualang yang pernah singgah dan berkata kamu memiliki hati paling tulus.',
      'Saat kedai tutup, Bram menyeduh cokelat hangat dan mendengarkan segala keluh kesahmu.',
      'Bersama Bram, meja makan selalu menjadi tempat terbaik untuk merayakan kemenangan hidup.',
    ],
    greetings: {
      STRANGER: 'Masuk, masuk! Tungku selalu menyala dan sup selalu hangat di kedai Bram!',
      FRIEND: 'Haha, pahlawan kita datang! Duduklah, ada porsi istimewa buatmu!',
      CLOSE: 'Kedai serasa sepi kalau seharian kamu belum mampir menyapa!',
      SWEETHEART: 'Semua resepku terasa lebih enak setiap kali kubuat memikirkan senyummu.',
      PARTNER: 'Pulang dari misi apa pun, meja terbaik dan pelukan hangat di kedai ini selalu milikmu!',
    },
    confessionAcceptLine: 'Wah, hatiku rasanya mekar seperti roti panggang! Ayo kita bangun hidup hangat bersama-sama!',
    confessionDeclineLine: 'Haha, terima kasih banyak atas ketulusanmu! Ayo bersenang-senang sebagai teman dekat lebih lama dulu ya.',
    breakupLine: 'Meja kedai tetap terbuka lebar buatmu kapan saja, kawan baikku!',
  },
];

export const RELATIONSHIP_CHARACTERS: RelationshipCharacterDefinition[] =
  RELATIONSHIP_CHARACTER_SPECS.map(buildCharacterFromConfig);

export const RELATIONSHIP_CHARACTER_MAP: Record<string, RelationshipCharacterDefinition> = Object.fromEntries(
  RELATIONSHIP_CHARACTERS.map((char) => [char.id, char])
);

export const DATE_ACTIVITY_MAP: Record<DateActivityId, DateActivityDefinition> = Object.fromEntries(
  DATE_ACTIVITIES.map((d) => [d.id, d])
) as Record<DateActivityId, DateActivityDefinition>;

export function getRelationshipStage(affection: number, isPartner: boolean): RelationshipStage {
  if (isPartner) return 'PARTNER';
  if (affection >= RelationshipConfig.STAGE_SWEETHEART_MIN) return 'SWEETHEART';
  if (affection >= RelationshipConfig.STAGE_CLOSE_MIN) return 'CLOSE';
  if (affection >= RelationshipConfig.STAGE_FRIEND_MIN) return 'FRIEND';
  return 'STRANGER';
}

export function getRelationshipStageLabel(stage: RelationshipStage): string {
  switch (stage) {
    case 'PARTNER':
      return 'Pasangan';
    case 'SWEETHEART':
      return 'Kasih';
    case 'CLOSE':
      return 'Dekat';
    case 'FRIEND':
      return 'Teman';
    case 'STRANGER':
    default:
      return 'Kenalan';
  }
}

export function getMoodLabel(mood: PartnerMood): string {
  switch (mood) {
    case 'HAPPY':
      return 'Bahagia';
    case 'UPSET':
      return 'Kecewa';
    case 'NEUTRAL':
    default:
      return 'Netral';
  }
}

export function createDefaultRelationshipProgress(characterId: string): RelationshipProgressState {
  return {
    characterId,
    affection: 0,
    isPartner: false,
    mood: 'NEUTRAL',
    chapterUnlocked: 0,
    lastMetDay: 0,
    lastDateDay: 0,
    lastAttentionDay: 0,
    lowAffectionDays: 0,
    giftsGiven: 0,
    datesCompleted: 0,
    livesInHome: false,
    assignedBusinessId: null,
  };
}

export function getHomeMaxPartnerSlots(tier: HomeTierId | null): number {
  switch (tier) {
    case 'manor':
      return 5;
    case 'house':
      return 3;
    case 'cottage':
      return 2;
    case 'tent':
      return 1;
    default:
      return 0;
  }
}

export function getActivePartnerProgressList(player: PlayerState): RelationshipProgressState[] {
  const rels = player.relationships ?? {};
  return Object.values(rels).filter((r) => Boolean(r?.isPartner) && Boolean(RELATIONSHIP_CHARACTER_MAP[r.characterId]));
}

export function getPartnerHarmonyStats(partners: RelationshipProgressState[]): {
  synergyPairCount: number;
  clashPairCount: number;
  synergyMultiplier: number;
} {
  let synergyPairCount = 0;
  let clashPairCount = 0;
  const ids = partners.map((p) => p.characterId);
  for (let i = 0; i < ids.length; i++) {
    const charA = RELATIONSHIP_CHARACTER_MAP[ids[i]];
    if (!charA) continue;
    for (let j = i + 1; j < ids.length; j++) {
      const idB = ids[j];
      if (charA.synergizesWith.includes(idB)) synergyPairCount += 1;
      if (charA.clashesWith.includes(idB)) clashPairCount += 1;
    }
  }
  const synergyMultiplier = 1 + Math.min(0.3, synergyPairCount * 0.12);
  return { synergyPairCount, clashPairCount, synergyMultiplier };
}

export function getRelationshipBenefits(player: PlayerState): RelationshipBenefitsSummary {
  const partners = getActivePartnerProgressList(player);
  const tier = getHeroTier(player.heroLevel);
  const harmony = getPartnerHarmonyStats(partners);

  let healerScore = 0;
  let merchantScore = 0;
  let knightScore = 0;
  let mageScore = 0;
  let cookScore = 0;
  let homeLivingCount = 0;
  const businessBonusByBizId: Partial<Record<BusinessId, number>> = {};

  const homeActive = Boolean(player.home?.tier) && !player.home?.upkeepUnpaid;

  for (const p of partners) {
    const def = RELATIONSHIP_CHARACTER_MAP[p.characterId];
    if (!def) continue;
    const moodFactor = p.mood === 'HAPPY' ? 1.0 : p.mood === 'NEUTRAL' ? 0.85 : 0.25;
    const affectionFactor = 0.65 + (Math.max(0, Math.min(100, p.affection)) / 100) * 0.35;
    const effWeight = moodFactor * affectionFactor * harmony.synergyMultiplier;

    switch (def.role) {
      case 'HEALER':
        healerScore += effWeight;
        break;
      case 'MERCHANT':
        merchantScore += effWeight;
        break;
      case 'KNIGHT':
        knightScore += effWeight;
        break;
      case 'MAGE':
        mageScore += effWeight;
        break;
      case 'COOK':
        cookScore += effWeight;
        break;
    }

    if (homeActive && p.livesInHome) {
      homeLivingCount += 1;
    }
    if (p.assignedBusinessId && (player.businesses ?? []).some((b) => b.id === p.assignedBusinessId)) {
      const existing = businessBonusByBizId[p.assignedBusinessId] ?? 0;
      businessBonusByBizId[p.assignedBusinessId] = Math.min(
        RelationshipConfig.BUSINESS_HELPER_PCT_CAP,
        existing + Math.round(RelationshipConfig.BUSINESS_HELPER_INCOME_PCT * moodFactor)
      );
    }
  }

  const tierFactor = 1 + (tier - 1) * 0.12;

  const hpRecoveryBonusPct = Math.min(
    RelationshipConfig.HEALER_HP_RECOVERY_PCT_CAP,
    Math.round(healerScore * 12 * (1 + (tier - 1) * 0.06))
  );
  const sellPriceBonusPct = Math.min(
    RelationshipConfig.MERCHANT_SELL_PCT_CAP,
    Math.round(merchantScore * 7 * (1 + (tier - 1) * 0.05))
  );
  const defenseBonus = Math.min(
    RelationshipConfig.KNIGHT_DEFENSE_CAP,
    Math.round(knightScore * (8 + tier * 9) * tierFactor * 0.45)
  );
  const xpBonusPct = Math.min(
    RelationshipConfig.MAGE_XP_PCT_CAP,
    Math.round(mageScore * 8 * (1 + (tier - 1) * 0.05))
  );
  const mealWinBonusPct = Math.min(
    RelationshipConfig.COOK_MEAL_WIN_PCT_CAP,
    Math.round(cookScore * 4 * (1 + (tier - 1) * 0.04))
  );
  const mealHpBuffBonus = Math.min(
    RelationshipConfig.COOK_MEAL_HP_BUFF_CAP,
    Math.round(cookScore * (6 + tier * 1.1))
  );

  const homeLivingHpBonus = Math.min(
    RelationshipConfig.HOME_LIVING_BONUS_CAP,
    homeLivingCount * RelationshipConfig.HOME_LIVING_HP_PER_PARTNER
  );
  const homeLivingEnergyBonus = Math.min(
    RelationshipConfig.HOME_LIVING_BONUS_CAP,
    homeLivingCount * RelationshipConfig.HOME_LIVING_ENERGY_PER_PARTNER
  );

  return {
    partnerCount: partners.length,
    maxPartners: RelationshipConfig.MAX_PARTNERS,
    synergyPairCount: harmony.synergyPairCount,
    clashPairCount: harmony.clashPairCount,
    hpRecoveryBonusPct,
    sellPriceBonusPct,
    defenseBonus,
    xpBonusPct,
    mealWinBonusPct,
    mealHpBuffBonus,
    homeLivingCount,
    homeLivingHpBonus,
    homeLivingEnergyBonus,
    businessBonusByBizId,
  };
}

export function hydrateRelationshipsMap(
  raw: Record<string, RelationshipProgressState> | undefined
): Record<string, RelationshipProgressState> {
  const out: Record<string, RelationshipProgressState> = {};
  for (const char of RELATIONSHIP_CHARACTERS) {
    const existing = raw?.[char.id];
    if (existing) {
      out[char.id] = {
        characterId: char.id,
        affection: Math.max(0, Math.min(RelationshipConfig.MAX_AFFECTION, Math.round(Number(existing.affection) || 0))),
        isPartner: Boolean(existing.isPartner),
        mood: existing.mood === 'HAPPY' || existing.mood === 'UPSET' ? existing.mood : 'NEUTRAL',
        chapterUnlocked: Math.max(0, Math.min(5, Math.round(Number(existing.chapterUnlocked) || 0))),
        lastMetDay: Math.max(0, Math.round(Number(existing.lastMetDay) || 0)),
        lastDateDay: Math.max(0, Math.round(Number(existing.lastDateDay) || 0)),
        lastAttentionDay: Math.max(0, Math.round(Number(existing.lastAttentionDay) || 0)),
        lowAffectionDays: Math.max(0, Math.round(Number(existing.lowAffectionDays) || 0)),
        giftsGiven: Math.max(0, Math.round(Number(existing.giftsGiven) || 0)),
        datesCompleted: Math.max(0, Math.round(Number(existing.datesCompleted) || 0)),
        livesInHome: Boolean(existing.livesInHome),
        assignedBusinessId: existing.assignedBusinessId ?? null,
      };
    } else {
      out[char.id] = createDefaultRelationshipProgress(char.id);
    }
  }
  return out;
}

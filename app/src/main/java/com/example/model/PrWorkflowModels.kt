package com.example.model

enum class WorkflowStage(
  val stepNumber: String,
  val title: String,
  val shortLabel: String,
  val description: String,
  val isRevisionNode: Boolean = false,
) {
  RISET_AUDIENS(
    stepNumber = "1",
    title = "Riset & Analisis Audiens",
    shortLabel = "Riset Audiens",
    description = "Identifikasi segmen audiens target, demografi, masalah utama, dan wawasan perilaku.",
  ),
  TUJUAN_KAMPANYE(
    stepNumber = "2",
    title = "Tentukan Tujuan Kampanye",
    shortLabel = "Tujuan Kampanye",
    description = "Tetapkan tujuan program kehumasan dan pesan kunci yang ingin disampaikan.",
  ),
  ANALISIS_CONTENT(
    stepNumber = "3",
    title = "Analisis Content",
    shortLabel = "Analisis Konten",
    description = "Rancang sudut pandang konten, format visual, platform distribusi, serta catatan tren/kompetitor.",
  ),
  OUTLINE_CONTENT(
    stepNumber = "4",
    title = "Outline Content",
    shortLabel = "Outline & Keputusan",
    description = "Susun hook, poin utama, serta CTA lalu tentukan apakah outline perlu revisi.",
  ),
  REVISI_OUTLINE(
    stepNumber = "4R",
    title = "Revisi Outline",
    shortLabel = "Revisi Outline",
    description = "Perbaiki struktur hook, alur argumen, atau CTA sebelum masuk ke jadwal produksi.",
    isRevisionNode = true,
  ),
  JADWAL_TAKE(
    stepNumber = "5",
    title = "Penentuan Jadwal Take Konten",
    shortLabel = "Jadwal Take",
    description = "Atur jadwal pengambilan konten, lokasi, PIC produksi, dan daftar kesiapan peralatan.",
  ),
  PRODUKSI_KONTEN(
    stepNumber = "6",
    title = "Produksi Konten",
    shortLabel = "Produksi & Kurasi",
    description = "Pantau proses produksi, tautan draf, dan evaluasi kelayakan hasil konten.",
  ),
  REVISI_PRODUKSI(
    stepNumber = "6R",
    title = "Revisi Produksi",
    shortLabel = "Revisi Produksi",
    description = "Lakukan penyuntingan ulang visual, audio, atau narasi karena hasil dinilai belum layak.",
    isRevisionNode = true,
  ),
  PUBLIKASI_KONTEN(
    stepNumber = "7",
    title = "Publikasi Konten",
    shortLabel = "Publikasi",
    description = "Jadwalkan waktu tayang optimal, pilih kanal resmi, lengkapi caption, dan tandai terbit.",
  ),
  EVALUASI_ENGAGEMENT(
    stepNumber = "8",
    title = "Evaluasi Respon Publik",
    shortLabel = "Respon Publik",
    description = "Catat metrik jangkauan & interaksi, lalu putuskan apakah respon publik (engagement) bagus.",
  ),
  REVISI_KONTEN_ENGAGEMENT(
    stepNumber = "8R",
    title = "Revisi & Optimasi Konten",
    shortLabel = "Revisi Optimasi",
    description = "Evaluasi performa kurang optimal; siapkan catatan perbaikan dan kembalikan ke Produksi Konten.",
    isRevisionNode = true,
  ),
  EVALUASI_LAPORAN(
    stepNumber = "9",
    title = "Evaluasi & Laporan Hasil",
    shortLabel = "Laporan Hasil",
    description = "Rangkum pembelajaran utama, capaian program kehumasan, dan keputusan kelanjutan konten.",
  ),
  SELESAI(
    stepNumber = "✓",
    title = "Program Selesai",
    shortLabel = "Selesai",
    description = "Alur penjadwalan konten kehumasan selesai dengan laporan akhir terdokumentasi.",
  );

  companion object {
    val primaryStages: List<WorkflowStage> = listOf(
      RISET_AUDIENS,
      TUJUAN_KAMPANYE,
      ANALISIS_CONTENT,
      OUTLINE_CONTENT,
      JADWAL_TAKE,
      PRODUKSI_KONTEN,
      PUBLIKASI_KONTEN,
      EVALUASI_ENGAGEMENT,
      EVALUASI_LAPORAN,
      SELESAI,
    )
  }
}

enum class OutlineDecision(val label: String) {
  BELUM_DIPUTUSKAN("Belum Diputuskan"),
  YA_REVISI("Ya — Perlu Revisi"),
  TIDAK_LANJUT("Tidak — Lanjut Jadwal Take"),
}

enum class ProductionDecision(val label: String) {
  BELUM_DIPUTUSKAN("Belum Dinilai"),
  TIDAK_LAYAK("Tidak Layak — Revisi Produksi"),
  LAYAK("Layak — Siap Publikasi"),
}

enum class EngagementDecision(val label: String) {
  BELUM_DIPUTUSKAN("Belum Dievaluasi"),
  TIDAK_BAGUS("Tidak — Perlu Revisi ke Produksi"),
  YA_BAGUS("Ya — Respon Publik Bagus"),
}

enum class ContinueDecision(val label: String) {
  BELUM_DIPUTUSKAN("Belum Diputuskan"),
  YA_LANJUT("Ya — Lanjut Bikin Konten Lain"),
  TIDAK_SELESAI("Tidak — Tandai Selesai"),
}

data class ProductionChecklistItem(
  val id: String,
  val label: String,
  val isChecked: Boolean,
)

data class RevisionEntry(
  val id: String,
  val stageLabel: String,
  val note: String,
  val timestamp: String,
)

data class PrContentItem(
  val id: String,
  val title: String,
  val campaignName: String,
  val currentStage: WorkflowStage,
  val completedStages: Set<WorkflowStage> = emptySet(),
  val updatedAt: String = "01 Des 2026, 09:00",

  // Stage 1: Riset & Analisis Audiens
  val audienceSegment: String = "",
  val demographics: String = "",
  val painPoints: String = "",
  val audienceInsights: String = "",

  // Stage 2: Tentukan Tujuan Kampanye
  val selectedGoals: List<String> = listOf("Brand Awareness"),
  val keyMessages: String = "",

  // Stage 3: Analisis Content
  val contentAngle: String = "",
  val contentFormat: String = "Short Video (Reels/TikTok)",
  val targetPlatform: String = "Instagram & TikTok",
  val competitorTrendNotes: String = "",

  // Stage 4: Outline Content & Revision Branch
  val outlineHook: String = "",
  val outlineKeyPoints: String = "",
  val outlineCta: String = "",
  val outlineDecision: OutlineDecision = OutlineDecision.BELUM_DIPUTUSKAN,
  val pendingOutlineRevisionNote: String = "",
  val outlineRevisionCount: Int = 0,

  // Stage 5: Penentuan Jadwal Take Konten
  val shootDateTime: String = "",
  val shootLocation: String = "",
  val shootPic: String = "",
  val productionChecklist: List<ProductionChecklistItem> = defaultChecklist(),

  // Stage 6: Produksi Konten & Decision
  val productionStatus: String = "Dalam Proses",
  val draftLink: String = "",
  val productionNotes: String = "",
  val productionDecision: ProductionDecision = ProductionDecision.BELUM_DIPUTUSKAN,
  val pendingProductionRevisionNote: String = "",
  val productionRevisionCount: Int = 0,

  // Stage 7: Publikasi Konten
  val publishDateTime: String = "",
  val publishChannel: String = "",
  val publishCaption: String = "",
  val isPublished: Boolean = false,

  // Stage 8: Evaluasi Respon Publik (Engagement)
  val metricReach: String = "",
  val metricInteractions: String = "",
  val metricSavesCtr: String = "",
  val engagementSummary: String = "",
  val engagementDecision: EngagementDecision = EngagementDecision.BELUM_DIPUTUSKAN,
  val pendingEngagementRevisionNote: String = "",
  val engagementRevisionCount: Int = 0,

  // Stage 9: Evaluasi & Laporan Hasil
  val keyLearnings: String = "",
  val performanceTakeaway: String = "",
  val reportNotes: String = "",
  val continueDecision: ContinueDecision = ContinueDecision.BELUM_DIPUTUSKAN,

  // Global Revision Log
  val revisionHistory: List<RevisionEntry> = emptyList(),
) {
  val totalRevisionCount: Int
    get() = outlineRevisionCount + productionRevisionCount + engagementRevisionCount

  val activeBranchBadge: String
    get() = when (currentStage) {
      WorkflowStage.REVISI_OUTLINE -> "Cabang: Revisi Outline"
      WorkflowStage.REVISI_PRODUKSI -> "Cabang: Revisi Produksi"
      WorkflowStage.REVISI_KONTEN_ENGAGEMENT -> "Cabang: Revisi Optimasi"
      WorkflowStage.SELESAI -> "Status: Selesai"
      else -> "Tahap ${currentStage.stepNumber}: ${currentStage.shortLabel}"
    }
}

fun defaultChecklist(): List<ProductionChecklistItem> = listOf(
  ProductionChecklistItem("chk_1", "Naskah / teleprompter siap", false),
  ProductionChecklistItem("chk_2", "Kamera, mikrofon, & pencahayaan dicek", false),
  ProductionChecklistItem("chk_3", "Izin lokasi & narasumber terkonfirmasi", false),
  ProductionChecklistItem("chk_4", "Aset grafis / lower-third humas disiapkan", false),
)

object PrReferenceOptions {
  val campaignGoalOptions = listOf(
    "Brand Awareness",
    "Education",
    "Engagement",
    "Trust / Reputation",
    "Crisis Clarification",
    "Community Advocacy",
  )

  val contentFormatOptions = listOf(
    "Short Video (Reels/TikTok)",
    "Carousel Edukatif",
    "Artikel / Siaran Pers",
    "Infografis Interaktif",
    "Podcast / Video Wawancara",
  )

  val platformOptions = listOf(
    "Instagram & TikTok",
    "LinkedIn & Website Resmi",
    "YouTube Shorts & Instagram",
    "X (Twitter) & Portal Berita",
    "Semua Kanal Humas Terpadu",
  )

  val productionStatusOptions = listOf(
    "Persiapan Aset",
    "Dalam Proses",
    "Penyuntingan (Editing)",
    "Siap Kurasi PR",
    "Final Disetujui",
  )
}

object SamplePrData {
  fun createDefaultItems(): List<PrContentItem> = listOf(
    PrContentItem(
      id = "pr_item_1",
      title = "Kampanye Literasi Digital Kampus 2026",
      campaignName = "Program Kehumasan: Smart Campus Integrity",
      currentStage = WorkflowStage.OUTLINE_CONTENT,
      completedStages = setOf(
        WorkflowStage.RISET_AUDIENS,
        WorkflowStage.TUJUAN_KAMPANYE,
        WorkflowStage.ANALISIS_CONTENT,
      ),
      updatedAt = "01 Des 2026, 08:45",
      audienceSegment = "Mahasiswa baru & komunitas akademik usia 18–24 tahun",
      demographics = "Jabodetabek & kota pendidikan, pengguna aktif Instagram/TikTok > 3 jam/hari",
      painPoints = "Sulit memverifikasi berita resmi kampus vs informasi berantai di grup chat",
      audienceInsights = "Video berdurasi 45–60 detik dengan studi kasus nyata mendapat rasio tonton 2,4x lebih tinggi",
      selectedGoals = listOf("Education", "Trust / Reputation", "Engagement"),
      keyMessages = "Selalu verifikasi informasi akademik melalui kanal resmi Humas dalam 3 langkah cepat.",
      contentAngle = "POV Mahasiswa: Deteksi Berita Palsu dalam 30 Detik Sebelum Membagikan",
      contentFormat = "Short Video (Reels/TikTok)",
      targetPlatform = "Instagram & TikTok",
      competitorTrendNotes = "Format split-screen perbandingan informasi asli vs hoaks sedang tinggi retensinya.",
      outlineHook = "Pernah hampir salah jadwal KRS gara-gara broadcast WhatsApp? Ini cara cek faktanya!",
      outlineKeyPoints = "1. Kenali ciri pesan berantai tanpa sumber\n2. Cek portal resmi & centang verifikasi Humas\n3. Gunakan fitur lapor cepat di tautan bio",
      outlineCta = "Simpan video ini & bagikan ke grup kelas supaya tidak ada yang tertinggal info resmi!",
      outlineDecision = OutlineDecision.YA_REVISI,
      outlineRevisionCount = 1,
      revisionHistory = listOf(
        RevisionEntry(
          id = "rev_init_1",
          stageLabel = "Revisi Outline",
          note = "Hook diperkuat dengan contoh kasus KRS dan durasi poin dipadatkan agar pas 45 detik.",
          timestamp = "30 Nov 2026, 16:20",
        ),
      ),
      shootDateTime = "03 Des 2026, 10:00 WIB",
      shootLocation = "Studio Mini Humas & Selasar Perpustakaan",
      shootPic = "Abdurrahman Farisy & Tim Kreatif",
      productionChecklist = listOf(
        ProductionChecklistItem("chk_1", "Naskah / teleprompter siap", true),
        ProductionChecklistItem("chk_2", "Kamera, mikrofon, & pencahayaan dicek", true),
        ProductionChecklistItem("chk_3", "Izin lokasi & narasumber terkonfirmasi", false),
        ProductionChecklistItem("chk_4", "Aset grafis / lower-third humas disiapkan", false),
      ),
    ),
    PrContentItem(
      id = "pr_item_2",
      title = "Peluncuran Layanan Publik Terpadu Satu Pintu",
      campaignName = "Transformasi Layanan Informasi Publik 2026",
      currentStage = WorkflowStage.PRODUKSI_KONTEN,
      completedStages = setOf(
        WorkflowStage.RISET_AUDIENS,
        WorkflowStage.TUJUAN_KAMPANYE,
        WorkflowStage.ANALISIS_CONTENT,
        WorkflowStage.OUTLINE_CONTENT,
        WorkflowStage.JADWAL_TAKE,
      ),
      updatedAt = "01 Des 2026, 09:10",
      audienceSegment = "Masyarakat umum, mitra eksternal, dan jurnalis lokal",
      demographics = "Usia 23–45 tahun, pengakses layanan administrasi daring & portal berita",
      painPoints = "Mengira pengurusan surat & informasi publik masih harus datang tatap muka berulang kali",
      audienceInsights = "Carousel visual alur layanan 3-langkah sangat efektif menurunkan pertanyaan berulang ke CS",
      selectedGoals = listOf("Brand Awareness", "Trust / Reputation"),
      keyMessages = "Semua permohonan informasi publik kini tuntas satu pintu secara transparan dan terukur.",
      contentAngle = "Before-After alur pengajuan layanan dari 5 hari kerja menjadi pelacakan real-time",
      contentFormat = "Carousel Edukatif",
      targetPlatform = "LinkedIn & Website Resmi",
      competitorTrendNotes = "Infografis bernuansa bersih dengan ikon langkah bernomor sangat mudah dibagikan ulang.",
      outlineHook = "Urus layanan informasi kini cukup dari genggaman — begini alur terbarunya.",
      outlineKeyPoints = "1. Akses portal satu pintu\n2. Unggah dokumen terverifikasi\n3. Pantau nomor tiket progres secara langsung",
      outlineCta = "Kunjungi portal resmi di tautan profil untuk mencoba layanan hari ini.",
      outlineDecision = OutlineDecision.TIDAK_LANJUT,
      shootDateTime = "29 Nov 2026, 13:30 WIB",
      shootLocation = "Ruang Pelayanan Terpadu Lantai 1",
      shootPic = "Abimanyu Akusara Fadilah",
      productionChecklist = listOf(
        ProductionChecklistItem("chk_1", "Naskah / teleprompter siap", true),
        ProductionChecklistItem("chk_2", "Kamera, mikrofon, & pencahayaan dicek", true),
        ProductionChecklistItem("chk_3", "Izin lokasi & narasumber terkonfirmasi", true),
        ProductionChecklistItem("chk_4", "Aset grafis / lower-third humas disiapkan", true),
      ),
      productionStatus = "Siap Kurasi PR",
      draftLink = "https://drive.humas.id/draft/layanan-terpadu-v1",
      productionNotes = "Draft 7 slide carousel telah selesai. Periksa kontras teks pada slide ke-4 sebelum keputusan Layak/Tidak Layak.",
      productionDecision = ProductionDecision.BELUM_DIPUTUSKAN,
    ),
    PrContentItem(
      id = "pr_item_3",
      title = "Seri Edukasi Transparansi Anggaran & Kinerja Tahunan",
      campaignName = "Akuntabilitas Publik Akhir Tahun",
      currentStage = WorkflowStage.EVALUASI_ENGAGEMENT,
      completedStages = setOf(
        WorkflowStage.RISET_AUDIENS,
        WorkflowStage.TUJUAN_KAMPANYE,
        WorkflowStage.ANALISIS_CONTENT,
        WorkflowStage.OUTLINE_CONTENT,
        WorkflowStage.JADWAL_TAKE,
        WorkflowStage.PRODUKSI_KONTEN,
        WorkflowStage.PUBLIKASI_KONTEN,
      ),
      updatedAt = "01 Des 2026, 07:55",
      audienceSegment = "Pemangku kepentingan, akademisi, media massa, dan publik umum",
      demographics = "Usia 25–50 tahun, pembaca aktif LinkedIn, Instagram, dan siaran pers",
      painPoints = "Laporan kinerja tahunan sering dianggap terlalu teknis dan sulit dicerna masyarakat",
      audienceInsights = "Ringkasan visual berbasis dampak nyata per program meningkatkan rasio simpan hingga 18%",
      selectedGoals = listOf("Trust / Reputation", "Education", "Engagement"),
      keyMessages = "Setiap anggaran publik dikelola akuntabel dengan capaian layanan yang dapat diaudit bersama.",
      contentAngle = "Infografis ringkas 60 detik: ke mana manfaat program publik mengalir sepanjang tahun",
      contentFormat = "Infografis Interaktif",
      targetPlatform = "Semua Kanal Humas Terpadu",
      competitorTrendNotes = "Penggunaan angka sorotan besar (hero stats) mendorong diskusi positif di komentar.",
      outlineHook = "3 capaian utama layanan publik tahun ini yang berdampak langsung untuk warga.",
      outlineKeyPoints = "1. Indeks kepuasan layanan naik 14%\n2. Digitalisasi 92% dokumen publik\n3. Forum dialog terbuka setiap triwulan",
      outlineCta = "Unduh laporan lengkap atau sampaikan masukan Anda di kolom komentar!",
      outlineDecision = OutlineDecision.TIDAK_LANJUT,
      shootDateTime = "24 Nov 2026, 09:00 WIB",
      shootLocation = "Studio Desain Grafis Humas",
      shootPic = "Nauval AryoTama",
      productionChecklist = listOf(
        ProductionChecklistItem("chk_1", "Naskah / teleprompter siap", true),
        ProductionChecklistItem("chk_2", "Kamera, mikrofon, & pencahayaan dicek", true),
        ProductionChecklistItem("chk_3", "Izin lokasi & narasumber terkonfirmasi", true),
        ProductionChecklistItem("chk_4", "Aset grafis / lower-third humas disiapkan", true),
      ),
      productionStatus = "Final Disetujui",
      draftLink = "https://drive.humas.id/final/transparansi-2026",
      productionNotes = "Visual infografis disetujui tanpa revisi mayor.",
      productionDecision = ProductionDecision.LAYAK,
      publishDateTime = "27 Nov 2026, 11:30 WIB",
      publishChannel = "Instagram, LinkedIn, & Portal Humas",
      publishCaption = "Transparansi bukan sekadar angka, melainkan komitmen nyata layanan publik yang berdampak. Simak ringkasan capaian 2026 berikut.",
      isPublished = true,
      metricReach = "42.800 impresi",
      metricInteractions = "3.420 likes • 284 komentar • 615 bagikan",
      metricSavesCtr = "1.190 simpan • CTR 4,8%",
      engagementSummary = "Sentimen komentar 94% positif; banyak audiens menanyakan jadwal forum dialog triwulan berikutnya.",
      engagementDecision = EngagementDecision.BELUM_DIPUTUSKAN,
      keyLearnings = "Penyajian data berbasis dampak warga jauh lebih efektif dibanding tabel angka mentah.",
      performanceTakeaway = "Engagement Rate mencapai 9,7% (melampaui target KPI 5%).",
      reportNotes = "Direkomendasikan melanjutkan seri Q&A interaktif pada siklus konten berikutnya.",
    ),
  )
}

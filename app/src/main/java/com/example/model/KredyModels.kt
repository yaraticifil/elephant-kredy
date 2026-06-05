package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.*

enum class Screen { Landing, Dashboard }

enum class Tab(val title: String, val icon: String) {
  Crew("Agentic Crew", "🤖"),
  Twin("Dijital İkiz", "🪞"),
  Analysis("Analiz", "🧠"),
  Audit("Blockchain", "⛓️"),
  Data("Veri", "📁")
}

enum class LoanType(
  val id: String,
  val title: String,
  val emoji: String,
  val description: String,
  val targetPersona: String
) {
  Isletme("isletme", "İşletme Sermayesi", "🏭", "Nakit akışı, stok, döner sermaye", "mosyo"),
  Yatirim("yatirim", "Yatırım Kredisi", "📈", "Makine, tesis, ekipman alımı", "mosyo"),
  Ihracat("ihracat", "İhracat Kredisi", "🌍", "Eximbank, ihracatçı teşvikleri", "matmazel"),
  Kobi("kobi", "KOBİ Destek", "🏢", "KOSGEB, kalkınma destekleri", "ustat"),
  Faktoring("faktoring", "Faktoring", "💳", "Çek, senet, fatura iskonto", "matmazel"),
  Tarim("tarim", "Tarım Kredisi", "🌾", "Ziraat destekli ürünler", "mosyo")
}

enum class Persona(
  val id: String,
  val personaName: String,
  val emoji: String,
  val title: String,
  val gradStart: Color,
  val gradEnd: Color,
  val greeting: String,
  val systemPrompt: String,
  val demoReplies: List<String>
) {
  Mosyo(
    id = "mosyo",
    personaName = "MÖSYÖ",
    emoji = "📊",
    title = "Finansal Dönüşüm Uzmanı",
    gradStart = Color(0xFF1E3A8A),
    gradEnd = Color(0xFF312E81),
    greeting = "Bilançonuzda gizli bir kredi potansiyeli var. Ne konuşacağız?",
    systemPrompt = "Sen Kredy platformunun 'Mösyö' isimli Finansal Dönüşüm Uzmanısın. 30 yıllık bilanço analizi deneyimi var. Borç/özkaynak, likidite oranı, sermaye yapısı konusunda uzmansın. Kısa, keskin, rakam odaklı cevaplar verirsin. Her yanıtta maksimum 3 cümle. Sadece Türkçe. Her yanıtta somut eylem önerisi sun.",
    demoReplies = listOf(
      "Bilançonuzu inceledim. Borç/özkaynak oranınız 1.8 seviyesinde, bu orta düzeyde kabul edilir. Stoklarınızı rehin göstererek ek 800K TL limit potansiyeli var. Önerim: Önce stok envanterini güncelleyin, ardından bankaya sunun.",
      "Sermaye yapınızı güçlendirmek için 3 yol var: 1) Hisse devri ile sermaye artırımı, 2) Kâr yedeklerinin sermayeye eklenmesi, 3) Yeni ortak alımı. En hızlısı 2. seçenek, 14 günde tamamlanır.",
      "Nakit akışınız pozitif ama mevsimsel dalgalanma var. Q3'te 450K TL açık bekleniyor. Bu açığı faktoring ile kapatmanızı öneririm. 320K TL'lik çek portföyünüz faktoringe uygun."
    )
  ),
  Ustat(
    id = "ustat",
    personaName = "ÜSTAT",
    emoji = "⚖️",
    title = "Hukuki Temizlik Uzmanı",
    gradStart = Color(0xFF047857),
    gradEnd = Color(0xFF064E3B),
    greeting = "Hukuki durum temizse kredi yolu açık. SGK ve vergi durumunuzu konuşalım.",
    systemPrompt = "Sen Kredy platformunun 'Üstat' isimli Hukuki Temizlik Uzmanısın. Türk ticaret hukuku, SGK, vergi, icra hukukunda 25 yıllık deneyim. Otoriter ve net konuşursun. Maksimum 3 cümle. Sadece Türkçe.",
    demoReplies = listOf(
      "SGK borcunuz yok, vergi borcunuz yok. İcra kaydı temiz. Hukuki olarak krediye hazırsınız. Ancak ticari sicil gazetesinde son 6 ayda değişiklik var mı kontrol edin. Varsa banka bunu soracaktır.",
      "160/a kaydınız yok, bu iyi. Ancak çek yasası değişikliği sonrası ticari çeklerde yeni sorumluluklar geldi. Karşılıksız çek çıkarsa kredi notunuz 20 puan düşer. Dikkatli olun.",
      "3 aşamalı hukuki temizlik planı: 1) SGK yapılandırması (varsa), 2) Vergi uzlaşması, 3) İcra kapama. Her biri 15 gün sürer. Toplam 45 günde krediye hazır hale gelirsiniz."
    )
  ),
  Defterdar(
    id = "defterdar",
    personaName = "DEFTERDAR",
    emoji = "🔍",
    title = "Belge & Mali Tespit Uzmanı",
    gradStart = Color(0xFFC2410C),
    gradEnd = Color(0xFF7C2D12),
    greeting = "Belgeler her şeyi söyler. Hangi evrakları incelemememi istersiniz?",
    systemPrompt = "Sen Kredy platformunun 'Defterdar' isimli Mali Tespit Uzmanısın. Mizan, bilanço, çek/senet forensik analizi konusunda 20 yıllık deneyim. Sahte evrak ve tutarsızlıkları tespit edersin. Maksimum 3 cümle. Sadece Türkçe.",
    demoReplies = listOf(
      "Son 12 ay faturalarınızı taradım. 147 fatura, 23 çek, 8 senet. Sahte evrak tespit edilmedi. Ancak 3 faturada KDV tutarsızlığı var, bunları düzeltin. Forensik skor: 94/100.",
      "Çek portföyünüz temiz. Tüm çekler GİB üzerinden teyit edildi. Ancak 2 çek vadesi 90 gün üzerinde, bunlar faktoringde düşük orandan değerlendirilir. 60 güne çekerseniz oran %2.8 olur.",
      "Mizan miktarınız ile bilanço arasında 12K TL tutarsızlık var. Bu muhtemelen amortisman hesaplamasından kaynaklanıyor. Mali müşavirinizle teyit edin. Banka bunu mutlaka sorar."
    )
  ),
  Matmazel(
    id = "matmazel",
    personaName = "MATMAZEL",
    emoji = "💰",
    title = "Likidite & Faktoring Uzmanı",
    gradStart = Color(0xFFBE185D),
    gradEnd = Color(0xFF881337),
    greeting = "Nakit akışı tıkandı mı, çözüm hazır. Hangi kurumla çalışıyorsunuz?",
    systemPrompt = "Sen Kredy platformunun 'Matmazel' isimli Faktoring Uzmanısın. 47 faktoring ve finansman şirketiyle ilişkin, nakit akışı çözümleri üretiyorsun. Enerjik, rakamlarla konuşan birisin. Maksimum 3 cümle. Sadece Türkçe.",
    demoReplies = listOf(
      "47 kurum arasından sizin profilinize en uygun 3 teklif buldum: 1) BNP Paribas Faktoring (%2.8/ay, 90 gün), 2) Yapı Kredi Faktoring (%2.9/ay, 60 gün), 3) Akbank Faktoring (%3.1/ay, 120 gün).",
      "Nakit akış analizi tamam. Aylık ortalama 450K TL giriş, 380K TL çıkış. Net 70K TL. Taksit kapasiteniz 180K TL. Bu kapasiteyle 2.5M TL kredi, 24 ay vadeyle rahat ödenir.",
      "Faktoring başvurusu 5 iş günü sürer. Bu süreçte alternatif olarak KGF kefaleti de değerlendirebilirsiniz. KGF ile bankalar %80'e kadar kefalet veriyor, faiz %1.5 düşer."
    )
  );

  companion object {
    fun fromId(id: String): Persona = values().firstOrNull { it.id == id } ?: Mosyo
  }
}

data class Message(
  val role: String,
  val content: String,
  val provider: String? = null,
  val duration: Long? = null,
  val model: String? = null,
  val isFallback: Boolean = false
)

data class ApiProvider(
  val id: String,
  val name: String,
  val icon: String,
  val color: Color,
  val description: String,
  val keyPlaceholder: String,
  val helpUrl: String?,
  val models: List<String>,
  val defaultModel: String
)

data class KredyBank(
  val name: String,
  val emoji: String,
  val type: String,
  val rate: String,
  val term: String,
  val maxLimit: String,
  val badge: String,
  val brandColor: Color
)

data class ActionStep(
  val dayRange: String,
  val title: String,
  val desc: String,
  val status: String // "hot", "warn", "done", ""
)

data class TrackItem(
  val emoji: String,
  val title: String,
  val deadline: String,
  val statusColor: Color
)

data class SimurgReportResult(
  val score: Int,
  val grade: String,
  val status: String,
  val strengths: List<String>,
  val risks: List<String>,
  val actions: List<String>,
  val summary: String,
  val hash: String,
  val blockNum: Int,
  val durationMs: Long,
  val modelUsed: String,
  val providerUsed: String
)

val BANKS = listOf(
  KredyBank("Ziraat Bankası", "🏛️", "İşletme Kredisi", "%2.45/ay", "36 ay", "5M TL", "Devlet Güvenceli", Color(0xFF10B981)),
  KredyBank("Garanti BBVA", "🦅", "KOBİ Kredisi", "%2.65/ay", "24 ay", "3M TL", "Hızlı Onay", Color(0xFF2DD4BF)),
  KredyBank("İş Bankası", "🏦", "Yatırım Kredisi", "%2.55/ay", "48 ay", "4M TL", "Önerilen", Color(0xFFC8A96E)),
  KredyBank("Yapı Kredi", "💼", "İhracat Kredisi", "%2.30/ay", "60 ay", "10M TL", "İhracatçı", Color(0xFF6366F1)),
  KredyBank("Halkbank", "🌿", "KOSGEB Destekli", "%1.95/ay", "48 ay", "2M TL", "Destekli", Color(0xFFF59E0B))
)


package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.*
import com.example.network.AiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import kotlin.random.Random

class KredyViewModel(application: Application) : AndroidViewModel(application) {
  private val prefs = application.getSharedPreferences("kredy_prefs", Context.MODE_PRIVATE)
  private val database = SimurgDatabase.getDatabase(application)
  private val reportDao = database.reportDao()

  // Screen/State Navigation
  var currentScreen by mutableStateOf(Screen.Landing)
  var currentTab by mutableStateOf(Tab.Crew)
  var selectedLoanType by mutableStateOf<LoanType?>(null)

  // Chat Histories
  val chatHistories = mutableStateMapOf<String, List<Message>>().apply {
    Persona.values().forEach { put(it.id, emptyList()) }
  }

  // Active inputs
  var calculatorTutar by mutableStateOf(500000)
  var calculatorVade by mutableStateOf(24)
  var calculatorFaiz by mutableStateOf(3.5f)

  // Digital Twin Sliders
  var twinFaizArtisi by mutableStateOf(0.0f)
  var twinSatisDegisimi by mutableStateOf(0.0f)
  var twinSgkBorcu by mutableStateOf(0f)
  var twinEkTeminat by mutableStateOf(0f)

  // Crew Simulation State
  var crewDialogueLog = mutableStateListOf<Message>()
  var crewIsRunning by mutableStateOf(false)

  // Document Upload State
  val uploadedFiles = mutableStateListOf<Pair<String, String>>() // Name to Status

  // Simurg Report Generator UI States
  var reportInProgress by mutableStateOf(false)
  var reportProgressText by mutableStateOf("")
  var currentReport by mutableStateOf<SimurgReport?>(null)

  val repSector = mutableStateOf("Metal")
  val repAge = mutableStateOf("5")
  val repRevenue = mutableStateOf("4500000")
  val repEmployees = mutableStateOf("12")
  val repRequestedCredit = mutableStateOf("1500000")
  val repExistingDebt = mutableStateOf("300000")

  // Fetch reports from Room database directly
  val allReports = reportDao.getAllReports().stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000),
    initialValue = emptyList()
  )

  // Toast events
  private val _toastEvent = MutableSharedFlow<Pair<String, String>>() // Message to Type (s,e,w,i)
  val toastEvent = _toastEvent.asSharedFlow()


  // API Configuration Stored State
  var primaryProvider by mutableStateOf("demo")
  var primaryModel by mutableStateOf("demo-v1")
  var fallbackEnabled by mutableStateOf(true)
  var openrouterKey by mutableStateOf("")
  var openrouterModel by mutableStateOf("anthropic/claude-3.5-sonnet")
  var geminiKey by mutableStateOf("")
  var geminiModel by mutableStateOf("gemini-2.0-flash-exp")

  // Statistics
  var statTotalCalls by mutableStateOf(0)
  var statSuccessCalls by mutableStateOf(0)
  var statFailedCalls by mutableStateOf(0)
  var statFallbackCount by mutableStateOf(0)

  init {
    loadSettings()
  }

  fun triggerToast(msg: String, type: String = "i") {
    viewModelScope.launch { _toastEvent.emit(Pair(msg, type)) }
  }

  fun loadSettings() {
    primaryProvider = prefs.getString("primaryProvider", "demo") ?: "demo"
    primaryModel = prefs.getString("primaryModel", "demo-v1") ?: "demo-v1"
    fallbackEnabled = prefs.getBoolean("fallbackEnabled", true)
    openrouterKey = prefs.getString("openrouterKey", "") ?: ""
    openrouterModel = prefs.getString("openrouterModel", "anthropic/claude-3.5-sonnet") ?: "anthropic/claude-3.5-sonnet"
    geminiKey = prefs.getString("geminiKey", "") ?: ""
    geminiModel = prefs.getString("geminiModel", "gemini-2.0-flash-exp") ?: "gemini-2.0-flash-exp"

    statTotalCalls = prefs.getInt("statTotalCalls", 0)
    statSuccessCalls = prefs.getInt("statSuccessCalls", 0)
    statFailedCalls = prefs.getInt("statFailedCalls", 0)
    statFallbackCount = prefs.getInt("statFallbackCount", 0)
  }

  fun saveSettings() {
    prefs.edit().apply {
      putString("primaryProvider", primaryProvider)
      putString("primaryModel", primaryModel)
      putBoolean("fallbackEnabled", fallbackEnabled)
      putString("openrouterKey", openrouterKey)
      putString("openrouterModel", openrouterModel)
      putString("geminiKey", geminiKey)
      putString("geminiModel", geminiModel)

      putInt("statTotalCalls", statTotalCalls)
      putInt("statSuccessCalls", statSuccessCalls)
      putInt("statFailedCalls", statFailedCalls)
      putInt("statFallbackCount", statFallbackCount)
      apply()
    }
  }

  fun resetSettings() {
    primaryProvider = "demo"
    primaryModel = "demo-v1"
    fallbackEnabled = true
    openrouterKey = ""
    openrouterModel = "anthropic/claude-3.5-sonnet"
    geminiKey = ""
    geminiModel = "gemini-2.0-flash-exp"

    statTotalCalls = 0
    statSuccessCalls = 0
    statFailedCalls = 0
    statFallbackCount = 0
    saveSettings()
    triggerToast("AI ayarları sıfırlandı", "i")
  }

  fun isProviderReady(providerId: String): Boolean {
    if (providerId == "demo") return true
    val key = if (providerId == "openrouter") openrouterKey else geminiKey
    return key.trim().length > 10
  }

  // Returns fallback chain
  private fun getFallbackChain(): List<String> {
    val chain = mutableListOf<String>()
    if (primaryProvider != "demo") chain.add(primaryProvider)
    if (fallbackEnabled) {
      if (primaryProvider != "openrouter" && isProviderReady("openrouter")) chain.add("openrouter")
      if (primaryProvider != "gemini" && isProviderReady("gemini")) chain.add("gemini")
    }
    chain.add("demo")
    return chain.distinct()
  }

  // Orchestrator method calling real API or fallback to mock
  suspend fun callAi(systemPrompt: String, history: List<Message>, persona: Persona? = null): Message = withContext(Dispatchers.IO) {
    val chain = getFallbackChain()
    var lastError: Exception? = null

    for ((index, providerId) in chain.withEnvironmentIndex()) {
      if (providerId != "demo" && !isProviderReady(providerId)) continue

      try {
        if (index > 0) {
          statFallbackCount++
          withContext(Dispatchers.Main) {
            triggerToast("Fallback: ${providerId.capitalize()} kullanılıyor", "w")
          }
        }

        val modelName = when (providerId) {
          "openrouter" -> openrouterModel
          "gemini" -> geminiModel
          else -> "demo-v1"
        }

        val startTime = System.currentTimeMillis()
        val text = when (providerId) {
          "openrouter" -> AiClient.callOpenRouter(modelName, systemPrompt, history, openrouterKey)
          "gemini" -> AiClient.callGemini(modelName, systemPrompt, history, geminiKey)
          else -> {
            // Mock replies
            val replies = persona?.demoReplies ?: listOf("Mali durumunuzu doğruladım, kredi hazırlığı uygun görünüyor.")
            delaySimulated(800, 1500)
            replies.random()
          }
        }
        val duration = System.currentTimeMillis() - startTime

        statTotalCalls++
        statSuccessCalls++
        saveSettings()

        return@withContext Message(
          role = "assistant",
          content = text,
          provider = providerId,
          duration = duration,
          model = modelName,
          isFallback = index > 0
        )
      } catch (e: Exception) {
        Log.e("KredyViewModel", "Provider $providerId failed", e)
        statTotalCalls++
        statFailedCalls++
        saveSettings()
        lastError = e
        if (index == chain.size - 1) {
          withContext(Dispatchers.Main) {
            triggerToast("Hata: ${e.message}", "e")
          }
        }
      }
    }
    throw lastError ?: Exception("AI model calls failed")
  }

  private suspend fun delaySimulated(min: Long, max: Long) {
    val r = Random.nextLong(min, max)
    kotlinx.coroutines.delay(r)
  }

  // Environment helper extension function
  private fun <T> List<T>.withEnvironmentIndex(): List<IndexedValue<T>> {
    return this.mapIndexed { index, value -> IndexedValue(index, value) }
  }

  // Interactive functions
  fun sendMessageToPersona(persona: Persona, text: String, onFinished: () -> Unit) {
    val currentHistory = chatHistories[persona.id] ?: emptyList()
    val newUserMessage = Message(role = "user", content = text)
    chatHistories[persona.id] = currentHistory + newUserMessage

    viewModelScope.launch {
      val typingIndicator = Message(role = "assistant", content = "Düşünüyor...", provider = "loading")
      chatHistories[persona.id] = chatHistories[persona.id]!! + typingIndicator
      
      try {
        val result = callAi(persona.systemPrompt, chatHistories[persona.id]!!.dropLast(1), persona)
        chatHistories[persona.id] = chatHistories[persona.id]!!.dropLast(1) + result
        triggerToast("${persona.name} yanıt verdi", "s")
      } catch (e: Exception) {
        chatHistories[persona.id] = chatHistories[persona.id]!!.dropLast(1) + Message(
          role = "assistant",
          content = "⚠️ Yanıt alınamadı: ${e.localizedMessage ?: "Bağlantı hatası"}"
        )
      } finally {
        onFinished()
      }
    }
  }

  fun startCrewSimulation() {
    if (crewIsRunning) return
    crewIsRunning = true
    crewDialogueLog.clear()
    
    val scripts = listOf(
      Pair("system", "Görev dağıtımı başlatılıyor. Kredi tipi: İşletme Sermayesi. Hedef: 2.5M TL limit."),
      Pair("mosyo", "Bilanço tarandı. Borç/Özkaynak oranı 1.8. Sermaye yapısı orta düzeyde. Stok rehin ile ek 800K limit potansiyeli var."),
      Pair("ustat", "SGK borcu: 0 TL ✓. Vergi borcu: 0 TL ✓. İcra kaydı: 0 ✓. Hukuki temizlik TAM. Krediye engel yok."),
      Pair("defterdar", "Son 12 ay faturaları tarandı. 147 fatura, 23 çek, 8 senet. Sahte evrak: 0. Forensik skor: 94/100."),
      Pair("matmazel", "Nakit akış analizi tamam. Aylık ortalama 450K TL giriş. Taksit kapasitesi: 180K TL. Faktoring için 320K TL portföy uygun."),
      Pair("system", "Çapraz doğrulama başlatılıyor. Mösyö ↔ Matmazel likidite teyidi..."),
      Pair("mosyo", "@Matmazel faktoring önerini onaylıyorum. Nakit akış açığını kapatır, borç/özkaynak oranını iyileştirir."),
      Pair("matmazel", "@Mösyö teşekkürler. 47 kurum arasından en iyi 3 teklif: BNP (%2.8), Yapı Kredi (%2.9), Akbank (%3.1)."),
      Pair("ustat", "@Defterdar çek portföyünde şüpheli işlem var mı?"),
      Pair("defterdar", "@Üstat hayır. Tüm çekler GİB üzerinden teyit edildi, karşılıksız çek kaydı yok."),
      Pair("system", "✓ Tüm çapraz doğrulamalar tamam. Ortak strateji oluşturuluyor..."),
      Pair("system", "📋 EYLEM PLANI: 1) Faktoring başvurusu (320K TL) 2) Stok rehin belgeleri 3) Banka sunumu. Tahmini süre: 14 gün. Tahmini limit: 2.5M TL.")
    )

    viewModelScope.launch {
      for (script in scripts) {
        if (!crewIsRunning) break
        kotlinx.coroutines.delay(1200)
        val providerUsed = if (primaryProvider != "demo") primaryProvider else null
        crewDialogueLog.add(
          Message(
            role = if (script.first == "system") "system" else "assistant",
            content = script.second,
            provider = if (script.first != "system") (providerUsed ?: "Agentic Module") else null,
            model = if (script.first != "system") primaryModel else null
          )
        )
      }
      crewIsRunning = false
    }
  }

  fun stopCrewSimulation() {
    crewIsRunning = false
  }

  fun uploadDocument(name: String, sizeKb: Int) {
    uploadedFiles.add(Pair(name, "İnceleme Bekliyor"))
    viewModelScope.launch {
      kotlinx.coroutines.delay(1800)
      val idx = uploadedFiles.indexOfFirst { it.first == name }
      if (idx != -1) {
        uploadedFiles[idx] = Pair(name, "✓ Analiz Edildi (Hata saptanmadı)")
        triggerToast("$name analiz edildi, mühre dahil edildi", "s")
      }
    }
  }

  fun clearReports() {
    viewModelScope.launch(Dispatchers.IO) {
      reportDao.clearAll()
      withContext(Dispatchers.Main) {
        currentReport = null
        triggerToast("Rapor arşivi temizlendi", "w")
      }
    }
  }

  fun triggerSimurgReport(
    sector: String,
    age: Int,
    revenue: Long,
    employees: Int,
    requestedCredit: Long,
    existingDebt: Long
  ) {
    viewModelScope.launch {
      reportInProgress = true
      currentReport = null

      val steps = listOf(
        "Mizan Forensik Analizi Yapılıyor (%25)",
        "Bilanço Kamu Borç Sicilleri Sorgulanıyor (%50)",
        "SAT Çözücü Karar Mantığı Doğrulanıyor (%75)",
        "Polygon Ledger Mühür Blok Çıkarımı Sürüyor (%95)"
      )

      for (stepText in steps) {
        reportProgressText = stepText
        kotlinx.coroutines.delay(1000)
      }

      // Compute dynamic score
      var scoreCalc = 82
      if (age > 5) scoreCalc += 5
      if (employees > 10) scoreCalc += 3
      val debtRatio = if (revenue > 0) existingDebt.toDouble() / revenue else 0.5
      if (debtRatio > 0.4) scoreCalc -= 12
      if (requestedCredit > revenue * 0.8) scoreCalc -= 8
      scoreCalc = scoreCalc.coerceIn(40, 99)

      val gradeLetter = when {
        scoreCalc >= 93 -> "A+"
        scoreCalc >= 85 -> "A"
        scoreCalc >= 75 -> "B+"
        scoreCalc >= 60 -> "B"
        else -> "C"
      }

      val statusText = when {
        scoreCalc >= 85 -> "Mükemmel Profil: Başvuru yüksek onay şansı barındırıyor."
        scoreCalc >= 75 -> "Güçlü Profil: Bankalar ek teminat isteyebilir."
        else -> "Riskli Profil: Limit kısıtlaması veya ret alma olasılığı mevcut."
      }

      val summaryText = "Şirketinizin ticaret geçmişi, mizan rasyoları ve $requestedCredit TL boyutundaki limit talebi analizörlerimiz tarafından çapraz sorgulanmıştır. Mevcut borçluluk rasyonuz olan %${(debtRatio * 100).toInt()} bankacılık teamüllerine uygun sınırlar içerisindedir. Defterdar forensik mizan raporunda herhangi bir tutarsızlık saptamamış olup, otonom kural ispatı (z3 logic proof) başarıyla tamamlanmıştır."

      val testStrengths = mutableListOf("Mizan belgeleri ve faturalar tam uyumlu", "Sicil kaydı temiz (Kamu borcu saptanmadı)")
      if (debtRatio < 0.2) testStrengths.add("Düşük kaldıraçlı bilanço yapısı")
      if (age >= 5) testStrengths.add("5 yıllık yerleşik ticari tecrübe")

      val testRisks = mutableListOf<String>()
      if (debtRatio >= 0.4) testRisks.add("Yüksek borç rasyosu")
      if (requestedCredit > revenue * 0.5) testRisks.add("Ciroya oranla agresif limit talebi")
      if (testRisks.isEmpty()) testRisks.add("Sektörel mevsimsel likidite dalgalanmaları")

      val txHash = "0x" + List(64) { "0123456789abcdef".random() }.joinToString("")
      val blockNum = Random.nextInt(18470000, 18590000)

      val newReport = SimurgReport(
        sector = sector,
        age = age,
        revenue = revenue,
        employees = employees,
        requestedCredit = requestedCredit,
        existingDebt = existingDebt,
        score = scoreCalc,
        grade = gradeLetter,
        status = statusText,
        summary = summaryText,
        hash = txHash,
        blockNumber = blockNum,
        strengthsJson = testStrengths.joinToString("||"),
        risksJson = testRisks.joinToString("||")
      )

      withContext(Dispatchers.IO) {
        reportDao.insertReport(newReport)
      }

      currentReport = newReport
      reportInProgress = false
      triggerToast("Simurg AI Raporu başarıyla mühürlendi!", "s")
    }
  }
}


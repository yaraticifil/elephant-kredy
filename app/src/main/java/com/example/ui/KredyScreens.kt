package com.example.ui

import android.content.Context
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.*
import com.example.viewmodel.KredyViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.pow

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LandingScreen(
    viewModel: KredyViewModel,
    onEnterClick: () -> Unit
) {
    var showAmortization by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(NaturalBg)
    ) {
        // Sticky Header / Nav
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(0.dp),
                colors = CardDefaults.cardColors(containerColor = NaturalBg),
                border = BorderStroke(1.dp, NaturalOutline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(NaturalPrimary, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            SerifText("K", color = NaturalOnPrimary, fontSize = 20, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            SerifText("KREDY", fontSize = 16, fontWeight = FontWeight.Bold)
                            SansText("kredy.com.tr", fontSize = 9)
                        }
                    }
                    Button(
                        onClick = onEnterClick,
                        colors = ButtonDefaults.buttonColors(containerColor = NaturalPrimary),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        SansText("SİSTEME GİR →", color = NaturalOnPrimary, fontSize = 11, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Hero Intro
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .border(BorderStroke(1.dp, NaturalPrimary.copy(alpha = 0.3f)), RoundedCornerShape(20.dp))
                        .background(NaturalPrimary.copy(alpha = 0.05f))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SansText("TÜRKİYE'NİN TİCARİ KREDİ REHBERİ", fontSize = 9, fontWeight = FontWeight.Bold, color = NaturalPrimary)
                }

                SerifText("Doğru Ticari Krediyi Bulun.", fontSize = 38, fontWeight = FontWeight.Bold)
                SansText("Hangi krediyi almalısınız? Faiz mi çok? Eksik belge var mı? Kredy, tüm mali verilerinizi ve risk parametrelerinizi analiz ederek size doğru yolu gösterir.")

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(modifier = Modifier.weight(1f).border(BorderStroke(1.dp, NaturalOutline), RoundedCornerShape(12.dp)).background(NaturalSecondary).padding(12.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            SerifText("47", fontWeight = FontWeight.Bold, fontSize = 20, color = NaturalPrimary)
                            SansText("Banka / Kurum", fontSize = 9)
                        }
                    }
                    Box(modifier = Modifier.weight(1f).border(BorderStroke(1.dp, NaturalOutline), RoundedCornerShape(12.dp)).background(NaturalSecondary).padding(12.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            SerifText("4", fontWeight = FontWeight.Bold, fontSize = 20, color = NaturalPrimary)
                            SansText("AI Uzman", fontSize = 9)
                        }
                    }
                    Box(modifier = Modifier.weight(1f).border(BorderStroke(1.dp, NaturalOutline), RoundedCornerShape(12.dp)).background(NaturalSecondary).padding(12.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            SerifText("%0", fontWeight = FontWeight.Bold, fontSize = 20, color = NaturalPrimary)
                            SansText("Başvuru Ücreti", fontSize = 9)
                        }
                    }
                }
            }
        }

        // Credit Type Selector Grid
        item {
            Column(modifier = Modifier.padding(16.dp)) {
                SerifText("Hangi krediyi arıyorsunuz?", fontWeight = FontWeight.Bold, fontSize = 18)
                SansText("Şirketinizin amacına ve ihtiyaçlarına en uygun kredi tipini seçin:")
                Spacer(modifier = Modifier.height(16.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    maxItemsInEachRow = 2,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LoanType.values().forEach { loan ->
                        val isSelected = viewModel.selectedLoanType == loan
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (isSelected) NaturalPrimary.copy(alpha = 0.1f) else NaturalSurface)
                                .border(
                                    BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) NaturalPrimary else NaturalOutline),
                                    RoundedCornerShape(16.dp)
                                )
                                .clickable { viewModel.selectedLoanType = loan }
                                .padding(16.dp)
                        ) {
                            Column {
                                if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .align(Alignment.End)
                                            .background(NaturalPrimary, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Check, contentDescription = "", tint = NaturalOnPrimary, modifier = Modifier.size(12.dp))
                                    }
                                }
                                SansText(loan.emoji, fontSize = 22)
                                Spacer(modifier = Modifier.height(8.dp))
                                SerifText(loan.title, fontWeight = FontWeight.Bold, fontSize = 14)
                                Spacer(modifier = Modifier.height(2.dp))
                                SansText(loan.description, fontSize = 10, color = NaturalSecondaryText)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                NaturalButton(
                    text = if (viewModel.selectedLoanType == null) "BİR KREDİ TİPİ SEÇİN" else "SEÇİLEN KREDİ İÇİN ANALİZ BAŞLAT →",
                    onClick = onEnterClick,
                    enabled = viewModel.selectedLoanType != null
                )
            }
        }

        // Quick Calculator Panel
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(NaturalSecondary)
                    .border(BorderStroke(1.dp, NaturalOutline), RoundedCornerShape(24.dp))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SerifText("Hızlı Maliyet Hesaplama", fontWeight = FontWeight.Bold, fontSize = 20)
                SansText("Tutar, vade ve faiz oranlarını değiştirin; tahmini maliyeti görün.")

                // Calculator fields
                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        SansText("Kredi Tutarı (TL)", fontWeight = FontWeight.Bold, fontSize = 11)
                        SerifText(currencyFormat(viewModel.calculatorTutar.toDouble()), fontWeight = FontWeight.Bold, fontSize = 14, color = NaturalPrimary)
                    }
                    Slider(
                        value = viewModel.calculatorTutar.toFloat(),
                        onValueChange = { viewModel.calculatorTutar = it.toInt() },
                        valueRange = 50000f..5000000f,
                        steps = 99,
                        colors = SliderDefaults.colors(thumbColor = NaturalPrimary, activeTrackColor = NaturalPrimary)
                    )
                }

                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        SansText("Vade (Ay)", fontWeight = FontWeight.Bold, fontSize = 11)
                        SerifText("${viewModel.calculatorVade} Ay", fontWeight = FontWeight.Bold, fontSize = 14, color = NaturalPrimary)
                    }
                    Slider(
                        value = viewModel.calculatorVade.toFloat(),
                        onValueChange = { viewModel.calculatorVade = it.toInt() },
                        valueRange = 3f..120f,
                        steps = 39,
                        colors = SliderDefaults.colors(thumbColor = NaturalPrimary, activeTrackColor = NaturalPrimary)
                    )
                }

                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        SansText("Aylık Faiz Oranı (%)", fontWeight = FontWeight.Bold, fontSize = 11)
                        SerifText("%${viewModel.calculatorFaiz}", fontWeight = FontWeight.Bold, fontSize = 14, color = NaturalPrimary)
                    }
                    Slider(
                        value = viewModel.calculatorFaiz,
                        onValueChange = { viewModel.calculatorFaiz = String.format(Locale.US, "%.1f", it).toFloat() },
                        valueRange = 1.0f..6.0f,
                        steps = 50,
                        colors = SliderDefaults.colors(thumbColor = NaturalPrimary, activeTrackColor = NaturalPrimary)
                    )
                }

                // Computation
                val calcAmount = viewModel.calculatorTutar.toDouble()
                val calcTerm = viewModel.calculatorVade.toDouble()
                val monthlyRate = (viewModel.calculatorFaiz.toDouble() / 100.0)
                val installment = if (monthlyRate == 0.0) {
                    calcAmount / calcTerm
                } else {
                    calcAmount * (monthlyRate * (1 + monthlyRate).pow(calcTerm)) / ((1 + monthlyRate).pow(calcTerm) - 1)
                }
                val totalPayment = installment * calcTerm
                val totalInterest = totalPayment - calcAmount
                val riskRatio = installment / calcAmount * 100.0

                // Indicator
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        SansText("Aylık Yük Göstergesi", fontSize = 11)
                        SansText(
                            text = when {
                                riskRatio < 4.0 -> "Düşük Risk"
                                riskRatio < 8.0 -> "Orta Risk"
                                else -> "Yüksek Risk!"
                            },
                            fontWeight = FontWeight.Bold,
                            color = when {
                                riskRatio < 4.0 -> NaturalSuccess
                                riskRatio < 8.0 -> NaturalWarning
                                else -> NaturalError
                            }
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)).background(NaturalOutline)) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth((riskRatio / 12.0).coerceIn(0.1, 1.0).toFloat())
                                .background(
                                    when {
                                        riskRatio < 4.0 -> NaturalSuccess
                                        riskRatio < 8.0 -> NaturalWarning
                                        else -> NaturalError
                                    }
                                )
                        )
                    }
                }

                HorizontalDivider(color = NaturalOutline)

                // Outputs
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(modifier = Modifier.weight(1f).border(BorderStroke(1.dp, NaturalOutline), RoundedCornerShape(12.dp)).background(NaturalSurface).padding(12.dp)) {
                        SansText("Aylık Taksit", fontSize = 10)
                        SerifText(currencyFormat(installment), fontWeight = FontWeight.Bold, fontSize = 15, color = NaturalPrimary)
                    }
                    Column(modifier = Modifier.weight(1f).border(BorderStroke(1.dp, NaturalOutline), RoundedCornerShape(12.dp)).background(NaturalSurface).padding(12.dp)) {
                        SansText("Toplam Geri Ödeme", fontSize = 10)
                        SerifText(currencyFormat(totalPayment), fontWeight = FontWeight.Bold, fontSize = 15)
                    }
                }

                Column(modifier = Modifier.fillMaxWidth().border(BorderStroke(1.dp, NaturalOutline), RoundedCornerShape(12.dp)).background(NaturalSurface).padding(12.dp)) {
                    SansText("Toplam Faiz Maliyeti", fontSize = 10)
                    SerifText(currencyFormat(totalInterest), fontWeight = FontWeight.Bold, fontSize = 16, color = NaturalError)
                }

                Column(modifier = Modifier.fillMaxWidth().background(NaturalOutline.copy(alpha = 0.4f), RoundedCornerShape(12.dp)).padding(12.dp)) {
                    SansText("Simurg AI Değerlendirmesi", fontSize = 10, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    SansText(
                        text = when {
                            riskRatio >= 8.0 -> "Aylık taksit tutarı ana paraya oranla oldukça yüksek. Ödeme kapasitenizi zorlayabilir. Vade süresini uzatarak aylık yükü hafifletmeyi veya faktoring seçeneğini değerlendirmeyi düşünebilirsiniz."
                            totalInterest / calcAmount > 0.8 -> "Tercih ettiğiniz uzun vade sebebiyle toplam faiz yükünüz yüksek. Kredy'ye kaydolup bankaların size özel indirimli tekliflerini karşılaştırarak faiz yükünüzü azaltabilirsiniz."
                            else -> "Mevcut amortisman yapısı bilanço dengenizle uyumlu görünüyor. Masrafların ve sigorta bedellerinin tam dökümünü almak ve 47 bankadan anlık teklif çekmek için sisteme girin."
                        },
                        fontSize = 12,
                        color = NaturalText
                    )
                }

                // Amortization Schedule trigger
                Column {
                    TextButton(onClick = { showAmortization = !showAmortization }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                        SansText(if (showAmortization) "▲ İtfa Planını Gizle" else "▼ İtfa Planını Göster (Mizan ve Aylık Döngü)", color = NaturalPrimary, fontWeight = FontWeight.Bold, fontSize = 12)
                    }

                    AnimatedVisibility(visible = showAmortization) {
                        Column(modifier = Modifier.padding(top = 8.dp).fillMaxWidth().background(NaturalSurface, RoundedCornerShape(12.dp)).border(BorderStroke(1.dp, NaturalOutline), RoundedCornerShape(12.dp)).padding(12.dp)) {
                            Row(modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                SansText("Dönem (Ay)", fontWeight = FontWeight.Bold, fontSize = 10)
                                SansText("Ödenen Taksit", fontWeight = FontWeight.Bold, fontSize = 10)
                                SansText("Kalan Borç", fontWeight = FontWeight.Bold, fontSize = 10)
                            }
                            HorizontalDivider(color = NaturalOutline)
                            var currentBalance = calcAmount
                            val numLines = 6
                            val step = (viewModel.calculatorVade / numLines).coerceAtLeast(1)
                            for (i in 1..viewModel.calculatorVade step step) {
                                val currentInterest = currentBalance * (viewModel.calculatorFaiz.toDouble() / 100.0)
                                val currentPrincipal = installment - currentInterest
                                currentBalance = (currentBalance - currentPrincipal).coerceAtLeast(0.0)
                                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                    SansText("Ay $i", fontSize = 11)
                                    SansText(currencyFormat(installment), fontSize = 11, fontWeight = FontWeight.Bold)
                                    SansText(currencyFormat(currentBalance), fontSize = 11)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bank red reasons
        item {
            Column(modifier = Modifier.padding(16.dp)) {
                SerifText("Banka Sizi Neden Reddeder?", fontWeight = FontWeight.Bold, fontSize = 18)
                SansText("Simurg otonom analiz mekanizması, başvurunuz öncesi bankaların ret kararı vermesine yol açan kritik unsurları önceden yakalar.")
                Spacer(modifier = Modifier.height(16.dp))

                val redReasons = listOf(
                    Triple("🚫 SGK & Vergi Borçları", "Yapılandırılmamış tüm kamu borçları kredi akışını bloke eder. Üstat size en uygun yapılandırma takvimini sunar.", NaturalError),
                    Triple("⚠️ Yetersiz Özkaynak", "Borçların özkaynağa oranı bankacılık limitlerini zorlarsa ret kaçınılmazdır. Mösyö rasyo iyileştirme planı üretir.", NaturalError),
                    Triple("📋 Tutarsız Belge & Mizan", "Evraklardaki forensics riskleri veya mizan tutarsızlıkları güveni zedeler. Defterdar her veriyi önceden denetler.", NaturalWarning),
                    Triple("💸 Nakit Akış Darboğazı", "Aylık döngüde ödeme kapasitesi yetersizliği başvurunun en yaygın ret sebebidir. Matmazel faktoring teklifleri hazırlar.", NaturalWarning)
                )

                redReasons.forEach { (title, desc, indicatorColor) ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .border(BorderStroke(1.dp, NaturalOutline), RoundedCornerShape(16.dp))
                            .background(NaturalSurface)
                            .padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(10.dp).background(indicatorColor, CircleShape))
                            Spacer(modifier = Modifier.width(8.dp))
                            SerifText(title, fontWeight = FontWeight.Bold, fontSize = 14)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        SansText(desc, fontSize = 12)
                    }
                }
            }
        }

        // How it works
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NaturalSecondary)
                    .padding(24.dp)
            ) {
                SerifText("Dört Adımda Kredi Hazırlığı", fontWeight = FontWeight.Bold, fontSize = 18)
                SansText("Kredy ile süreci otonom ve şeffaf yönetin:")
                Spacer(modifier = Modifier.height(16.dp))

                val steps = listOf(
                    Pair("01", "Kredi Amacınızı Seçin (🏭, 📈, 💳 vb.)"),
                    Pair("02", "Dört AI Uzman Eşliğinde Analize Başlayın"),
                    Pair("03", "14 Günlük Özelleştirilmiş Eylem Planı Alın"),
                    Pair("04", "ZK-Proof Mühürlü Simurg Raporu ile Bankaya Gidin")
                )

                steps.forEach { (num, text) ->
                    Row(modifier = Modifier.padding(bottom = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .border(BorderStroke(1.dp, NaturalPrimary), RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            SansText(num, fontWeight = FontWeight.Bold, color = NaturalPrimary)
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        SansText(text, fontWeight = FontWeight.Bold, color = NaturalText)
                    }
                }
            }
        }

        // Final footer CTA card
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(NaturalPrimary)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SerifText("Şiriketiniz Kredi Almaya Hazır mı?", color = NaturalOnPrimary, fontSize = 18, fontWeight = FontWeight.Bold)
                SansText("Hemen ücretsiz ve bağlayıcı olmayan analiz sürecinizi başlatın. Simurg Skoru ve 47 bankanın teklifleri sizi bekliyor.", color = NaturalOnPrimary.copy(alpha = 0.8f))
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = onEnterClick,
                    colors = ButtonDefaults.buttonColors(containerColor = NaturalSecondary),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    SansText("KREDY ANALİZİNİ BAŞLAT →", color = NaturalText, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}


@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    viewModel: KredyViewModel,
    onExitClick: () -> Unit
) {
    var showConfigModal by remember { mutableStateOf(false) }
    var showRaporModal by remember { mutableStateOf(false) }
    var activePersona by remember { mutableStateOf<Persona?>(null) }

    Column(modifier = Modifier.fillMaxSize().background(NaturalBg)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(NaturalPrimary)
                .padding(vertical = 6.dp, horizontal = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SansText("TCMB Faiz: %42.50", color = NaturalOnPrimary, fontSize = 9)
                SansText("USD/TRY: 35.87 ↑", color = NaturalOnPrimary, fontSize = 9)
                SansText("EUR/TRY: 38.24 →", color = NaturalOnPrimary, fontSize = 9)
                SansText("BIST 100: 10.847 ↑", color = NaturalOnPrimary, fontSize = 9)
                SansText("Eximbank: AÇIK ✓", color = NaturalOnPrimary, fontSize = 9)
                SansText("KOSGEB Limit: AKTİF ✓", color = NaturalOnPrimary, fontSize = 9)
            }
        }

        // Top Navigation Header
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(0.dp),
            colors = CardDefaults.cardColors(containerColor = NaturalBg),
            border = BorderStroke(1.dp, NaturalOutline)
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.clickable { viewModel.currentTab = Tab.Crew },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(NaturalPrimary, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            SerifText("K", color = NaturalOnPrimary, fontSize = 16, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        SerifText("KREDY", fontSize = 16, fontWeight = FontWeight.Bold)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { showConfigModal = true }) {
                            Icon(Icons.Default.Settings, contentDescription = "", tint = NaturalPrimary)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(NaturalSecondary)
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.End) {
                                SansText("SİMURG SKORU", fontSize = 8, fontWeight = FontWeight.Bold)
                                SerifText("93 / 100", fontSize = 12, fontWeight = FontWeight.Bold, color = NaturalPrimary)
                            }
                        }
                        Button(
                            onClick = onExitClick,
                            colors = ButtonDefaults.buttonColors(containerColor = NaturalOutline),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            SansText("ÇIKIŞ", color = NaturalText, fontSize = 10)
                        }
                    }
                }

                // Tablet/Mobile scrolling navigation bar tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Tab.values().forEach { tab ->
                        val isSelected = viewModel.currentTab == tab
                        AssistChip(
                            onClick = { viewModel.currentTab = tab },
                            label = { SansText("${tab.icon} ${tab.title}", fontWeight = FontWeight.Bold, fontSize = 11, color = if (isSelected) NaturalOnPrimary else NaturalText) },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = if (isSelected) NaturalPrimary else Color.Transparent
                            )
                        )
                    }
                }
            }
        }

        // Active layout screen area
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (viewModel.currentTab) {
                Tab.Crew -> CrewView(viewModel, onTriggerReport = { showRaporModal = true }, onSelectPersona = { activePersona = it })
                Tab.Twin -> TwinView(viewModel)
                Tab.Analysis -> AnalysisView(viewModel)
                Tab.Audit -> AuditView(viewModel)
                Tab.Data -> DataView(viewModel)
            }
        }
    }

    // Modal AI Settings
    if (showConfigModal) {
        Dialog(onDismissRequest = { showConfigModal = false }) {
            Card(
                modifier = Modifier.fillMaxWidth().wrapContentHeight().padding(16.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = NaturalSurface),
                border = BorderStroke(1.dp, NaturalOutline)
            ) {
                var currentProvider by remember { mutableStateOf(viewModel.primaryProvider) }
                var keyGemini by remember { mutableStateOf(viewModel.geminiKey) }
                var optModelGemini by remember { mutableStateOf(viewModel.geminiModel) }
                var keyOpenRouter by remember { mutableStateOf(viewModel.openrouterKey) }
                var optModelOr by remember { mutableStateOf(viewModel.openrouterModel) }
                var fallbackEnabled by remember { mutableStateOf(viewModel.fallbackEnabled) }

                Column(modifier = Modifier.padding(20.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SerifText("AI Sağlayıcı Ayarları", fontSize = 18, fontWeight = FontWeight.Bold, color = NaturalPrimary)
                    SansText("Kullanmak istediğiniz asıl yapay zeka motorunu mühürleyin. API Anahtarlarınız sadece kendi cihazınızda saklanır.", fontSize = 11)

                    Card(colors = CardDefaults.cardColors(containerColor = NaturalSecondary), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            SansText("Aktif Sağlayıcı", fontWeight = FontWeight.Bold, fontSize = 11)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                val providers = listOf("demo" to "Demo Mode", "gemini" to "Google Gemini API", "openrouter" to "OpenRouter")
                                providers.forEach { (id, label) ->
                                    val isSelected = currentProvider == id
                                    Button(
                                        onClick = { currentProvider = id },
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isSelected) NaturalPrimary else NaturalOutline,
                                            contentColor = if (isSelected) NaturalBg else NaturalText
                                        ),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        SansText(label.split(" ")[0], fontSize = 10, fontWeight = FontWeight.Bold, color = if (isSelected) NaturalOnPrimary else NaturalText)
                                    }
                                }
                            }
                        }
                    }

                    if (currentProvider == "gemini") {
                        NaturalInputField(value = keyGemini, onValueChange = { keyGemini = it }, label = "Google Gemini API Key", placeholder = "AIzaSy...")
                        Column {
                            SansText("Gemini Model", fontSize = 11, fontWeight = FontWeight.Bold)
                            var expanded by remember { mutableStateOf(false) }
                            Box(modifier = Modifier.fillMaxWidth().border(BorderStroke(1.dp, NaturalOutline), RoundedCornerShape(8.dp)).clickable { expanded = true }.padding(12.dp)) {
                                SansText(optModelGemini)
                            }
                            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                listOf("gemini-2.0-flash-exp", "gemini-1.5-flash", "gemini-1.5-pro").forEach { model ->
                                    DropdownMenuItem(
                                        text = { SansText(model) },
                                        onClick = { optModelGemini = model; expanded = false }
                                    )
                                }
                            }
                        }
                    }

                    if (currentProvider == "openrouter") {
                        NaturalInputField(value = keyOpenRouter, onValueChange = { keyOpenRouter = it }, label = "OpenRouter API Key", placeholder = "sk-or-v1-...")
                        Column {
                            SansText("OpenRouter Model Selection", fontSize = 11, fontWeight = FontWeight.Bold)
                            var expanded by remember { mutableStateOf(false) }
                            Box(modifier = Modifier.fillMaxWidth().border(BorderStroke(1.dp, NaturalOutline), RoundedCornerShape(8.dp)).clickable { expanded = true }.padding(12.dp)) {
                                SansText(optModelOr)
                            }
                            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                listOf("anthropic/claude-3.5-sonnet", "openai/gpt-4o-mini", "meta-llama/llama-3.1-70b-instruct").forEach { model ->
                                    DropdownMenuItem(
                                        text = { SansText(model) },
                                        onClick = { optModelOr = model; expanded = false }
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            SansText("Otomatik Fallback", fontWeight = FontWeight.Bold, fontSize = 11)
                            SansText("API limiti aşımında diğer sağlayıcıyı dene.", fontSize = 9)
                        }
                        Switch(
                            checked = fallbackEnabled,
                            onCheckedChange = { fallbackEnabled = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = NaturalPrimary, checkedTrackColor = NaturalOnPrimary)
                        )
                    }

                    Row(modifier = Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                viewModel.primaryProvider = currentProvider
                                viewModel.fallbackEnabled = fallbackEnabled
                                if (currentProvider == "gemini") {
                                    viewModel.geminiKey = keyGemini
                                    viewModel.geminiModel = optModelGemini
                                } else {
                                    viewModel.openrouterKey = keyOpenRouter
                                    viewModel.openrouterModel = optModelOr
                                }
                                viewModel.saveSettings()
                                showConfigModal = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NaturalPrimary),
                            modifier = Modifier.weight(1f)
                        ) {
                            SansText("KAYDET", color = NaturalOnPrimary, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { showConfigModal = false },
                            colors = ButtonDefaults.buttonColors(containerColor = NaturalOutline),
                            modifier = Modifier.weight(1f)
                        ) {
                            SansText("Vazgeç", color = NaturalText)
                        }
                    }
                }
            }
        }
    }

    // Modal Generator tool for Report
    if (showRaporModal) {
        Dialog(onDismissRequest = { if (!viewModel.reportInProgress) showRaporModal = false }) {
            Card(
                modifier = Modifier.fillMaxWidth().wrapContentHeight().padding(16.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = NaturalBg),
                border = BorderStroke(1.dp, NaturalOutline)
            ) {
                Column(modifier = Modifier.padding(20.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SerifText("Simurg AI Raporu Üretici", fontSize = 18, fontWeight = FontWeight.Bold, color = NaturalPrimary)
                    SansText("Otonom analizörlerin mizanınızı, çalışan sayınızı ve sermayenizi tarayarak resmi blockchain mühürlü Rapor üretmesi için form detaylarını doğrulayın.")

                    if (viewModel.reportInProgress) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            CircularProgressIndicator(color = NaturalPrimary)
                            SerifText("FÜZYON MOTORU ÇALIŞIYOR", fontSize = 13, fontWeight = FontWeight.Bold)
                            SansText(viewModel.reportProgressText, fontSize = 11, color = NaturalMutedText)
                        }
                    } else if (viewModel.currentReport != null) {
                        val rep = viewModel.currentReport!!
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(NaturalPrimary, RoundedCornerShape(12.dp))
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    SansText("SİMURG RAPOR SKORU", color = NaturalOnPrimary, fontSize = 8, fontWeight = FontWeight.Bold)
                                    SerifText("${rep.score} / 100", color = NaturalOnPrimary, fontSize = 28, fontWeight = FontWeight.Bold)
                                    NaturalBadge(rep.grade, backgroundColor = NaturalSecondary, textColor = NaturalText)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    SansText(rep.status, color = NaturalOnPrimary.copy(alpha = 0.9f), fontSize = 11)
                                }
                            }

                            SansText("ÖNE ÇIKAN OLUMLU BULGULAR", fontWeight = FontWeight.Bold, fontSize = 11)
                            rep.getStrengthsList().forEach { str ->
                                SansText("✓ $str", color = NaturalSuccess, fontSize = 12)
                            }

                            SansText("DARBOĞAZLAR VE SİCİL RİSKLERİ", fontWeight = FontWeight.Bold, fontSize = 11)
                            rep.getRisksList().forEach { rsk ->
                                SansText("⚠ $rsk", color = NaturalError, fontSize = 12)
                            }

                            Card(colors = CardDefaults.cardColors(containerColor = NaturalSecondary)) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    SansText("Blockchain Tx Hash Mühür", fontSize = 9, fontWeight = FontWeight.Bold)
                                    SerifText(rep.hash, fontSize = 10, color = NaturalPrimary)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    SansText("Polygon Block #${rep.blockNumber} · groth16 ZK-Proof", fontSize = 9)
                                }
                            }

                            SansText(rep.summary, fontSize = 12, color = NaturalText)

                            Row(modifier = Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { showRaporModal = false },
                                    colors = ButtonDefaults.buttonColors(containerColor = NaturalPrimary),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    SansText("PANELI KAPAT", color = NaturalOnPrimary)
                                }
                            }
                        }
                    } else {
                        // Form inputs
                        var valSector by viewModel.repSector
                        var valAge by viewModel.repAge
                        var valRevenue by viewModel.repRevenue
                        var valEmployees by viewModel.repEmployees
                        var valRequested by viewModel.repRequestedCredit
                        var valDebt by viewModel.repExistingDebt

                        NaturalInputField(value = valSector, onValueChange = { viewModel.repSector.value = it }, label = "Şirket Sektörü (Metal, Tekstil vb.)")
                        NaturalInputField(value = valAge, onValueChange = { viewModel.repAge.value = it }, label = "Şirket Yaşı (Yıl)", keyboardType = KeyboardType.Number)
                        NaturalInputField(value = valRevenue, onValueChange = { viewModel.repRevenue.value = it }, label = "Yıllık Ciro (TL)", keyboardType = KeyboardType.Number)
                        NaturalInputField(value = valEmployees, onValueChange = { viewModel.repEmployees.value = it }, label = "Çalışan Sayısı", keyboardType = KeyboardType.Number)
                        NaturalInputField(value = valRequested, onValueChange = { viewModel.repRequestedCredit.value = it }, label = "Aranan Kredi Tutarı (TL)", keyboardType = KeyboardType.Number)
                        NaturalInputField(value = valDebt, onValueChange = { viewModel.repExistingDebt.value = it }, label = "Mevcut Finansal Borç (TL)", keyboardType = KeyboardType.Number)

                        Row(modifier = Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    viewModel.triggerSimurgReport(
                                        valSector,
                                        valAge.toIntOrNull() ?: 1,
                                        valRevenue.toLongOrNull() ?: 100000,
                                        valEmployees.toIntOrNull() ?: 1,
                                        valRequested.toLongOrNull() ?: 1000000,
                                        valDebt.toLongOrNull() ?: 0
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = NaturalPrimary),
                                modifier = Modifier.weight(1f)
                            ) {
                                SansText("RAPOR ÜRET →", color = NaturalOnPrimary, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { showRaporModal = false },
                                colors = ButtonDefaults.buttonColors(containerColor = NaturalOutline),
                                modifier = Modifier.weight(1f)
                            ) {
                                SansText("İptal", color = NaturalText)
                            }
                        }
                    }
                }
            }
        }
    }

    // Chat modal dialog overlay
    if (activePersona != null) {
        val persona = activePersona!!
        val history = viewModel.chatHistories[persona.id] ?: emptyList()
        var currentMsgInput by remember { mutableStateOf("") }
        var isChatLoading by remember { mutableStateOf(false) }
        val scrollState = rememberScrollState()

        Dialog(onDismissRequest = { activePersona = null }) {
            Card(
                modifier = Modifier.fillMaxWidth().height(540.dp).padding(16.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = NaturalSurface),
                border = BorderStroke(1.dp, NaturalOutline)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().background(NaturalPrimary).padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(NaturalSecondary, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            SerifText(persona.emoji, fontSize = 16)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            SerifText(persona.personaName, color = NaturalOnPrimary, fontWeight = FontWeight.Bold, fontSize = 14)
                            SansText(persona.title, color = NaturalOnPrimary.copy(alpha = 0.8f), fontSize = 10)
                        }
                        IconButton(onClick = { activePersona = null }) {
                            Icon(Icons.Default.Close, contentDescription = "", tint = NaturalOnPrimary)
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxWidth().padding(12.dp)) {
                        Column(
                            modifier = Modifier.fillMaxSize().verticalScroll(scrollState),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GreetingBubble(persona.id)

                            history.forEach { msg ->
                                val isUser = msg.role == "user"
                                ChatBubble(isUser = isUser, text = msg.content, info = msg.provider)
                            }

                            if (isChatLoading) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(NaturalSecondary)
                                        .padding(12.dp)
                                        .align(Alignment.Start)
                                ) {
                                    SansText("Yanıt mühürleniyor; analizörler mizanınızı denetliyor...", fontSize = 11, color = NaturalMutedText)
                                }
                            }
                        }

                        LaunchedEffect(history.size, isChatLoading) {
                            scrollState.animateScrollTo(scrollState.maxValue)
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(BorderStroke(1.dp, NaturalOutline))
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = currentMsgInput,
                            onValueChange = { currentMsgInput = it },
                            modifier = Modifier.weight(1f),
                            placeholder = { SansText("Eylemsel mizan sorusu sorun...", fontSize = 11) },
                            maxLines = 3,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent
                            )
                        )
                        IconButton(
                            onClick = {
                                if (currentMsgInput.trim().isNotEmpty()) {
                                    isChatLoading = true
                                    viewModel.sendMessageToPersona(persona, currentMsgInput) {
                                        isChatLoading = false
                                    }
                                    currentMsgInput = ""
                                }
                            },
                            enabled = !isChatLoading
                        ) {
                            Icon(Icons.Default.Send, contentDescription = "", tint = if (currentMsgInput.trim().isEmpty()) NaturalOutline else NaturalPrimary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GreetingBubble(charId: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(NaturalSecondary)
            .padding(12.dp)
    ) {
        SansText(
            text = when (charId.lowercase()) {
                "mosyo" -> "Selamlar. Şirket bilançosunu incelediğimde 2.4M TL miktarında kullanılmayan ek kredi limit kapasitesi yakaladım. Bunu mizan düzenlemeleriyle bankaya sunalım mı?"
                "ustat" -> "Hoş geldiniz. Bankaların her kredi isteğinde ilk sorguladığı kamu borç sicilidir. SGK ve icra kapama senaryolarını rasyolarla analiz etmek için buradayım."
                "defterdar" -> "Belgeler konuşur. 147 mizan faturanızı ve çek portföylerinizi forensics veri madenciliğiyle denetledim. Veri mühürlerinizi inceleyelim."
                else -> "Nakit akışı mızrak ucu gibidir. 47 anlaşmalı finans kurumundan anlık vadeli faktoring iskontolarını çekip karşılaştırmalı taksit tablosu hazırlıyorum."
            },
            color = NaturalText,
            fontSize = 12
        )
    }
}

@Composable
fun ChatBubble(isUser: Boolean, text: String, info: String?) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(if (isUser) NaturalPrimary else NaturalSecondary)
                .padding(12.dp)
        ) {
            SansText(text = text, color = if (isUser) NaturalOnPrimary else NaturalText, fontSize = 12)
        }
        if (info != null && info.isNotEmpty()) {
            SansText(text = "Aktif Modül: $info", fontSize = 9, color = NaturalMutedText, modifier = Modifier.padding(top = 2.dp, start = 4.dp, end = 4.dp))
        }
    }
}


@Composable
fun CrewView(
    viewModel: KredyViewModel,
    onTriggerReport: () -> Unit,
    onSelectPersona: (Persona) -> Unit
) {
    val savedReports by viewModel.allReports.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // AI character trigger cards row
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SerifText("Otonom Danışman Kadromuz", fontWeight = FontWeight.Bold, fontSize = 16)
                SansText("Her bir otonom analizör veri tabanınızda farklı boyut çalıştırır. Tıklayarak sohbeti başlatın:", fontSize = 11)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Persona.values().forEach { per ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(NaturalSecondary)
                                .border(BorderStroke(1.dp, NaturalOutline), RoundedCornerShape(16.dp))
                                .clickable { onSelectPersona(per) }
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                SerifText(per.emoji, fontSize = 18)
                                Spacer(modifier = Modifier.height(4.dp))
                                SerifText(per.personaName, fontSize = 11, fontWeight = FontWeight.Bold, color = NaturalPrimary)
                                SansText(per.title.split(" ")[0], fontSize = 8, color = NaturalMutedText)
                            }
                        }
                    }
                }
            }
        }

        // Operasyon cards list
        item {
            SerifText("Merkezi Operasyon Konsolu", fontWeight = FontWeight.Bold, fontSize = 16)
        }

        item {
            NaturalCard(
                backgroundColor = NaturalPrimary,
                borderColor = NaturalOutline,
                onClick = onTriggerReport
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(40.dp).background(NaturalOnPrimary.copy(alpha = 0.2f), RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Build, contentDescription = "", tint = NaturalOnPrimary)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        SerifText("Simurg Canlı AI Raporu", color = NaturalOnPrimary, fontWeight = FontWeight.Bold, fontSize = 14)
                        SansText("Firmayı değerlendirin, otonom mühürlü analiz raporunu anında inceleyin.", color = NaturalOnPrimary.copy(alpha = 0.8f), fontSize = 11)
                    }
                }
            }
        }

        item {
            NaturalCard(
                onClick = { viewModel.currentTab = Tab.Twin }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(40.dp).background(NaturalSecondary, RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Refresh, contentDescription = "", tint = NaturalPrimary)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        SerifText("Simurg Finansal Dijital İkiz", fontWeight = FontWeight.Bold, fontSize = 14)
                        SansText("Faiz, borç ve teminat simülatörleriyle rasyo tahmini yapın.", fontSize = 11)
                    }
                }
            }
        }

        item {
            NaturalCard(onClick = { viewModel.currentTab = Tab.Analysis }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(40.dp).background(NaturalSecondary, RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Menu, contentDescription = "", tint = NaturalPrimary)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        SerifText("Neuro-Symbolic Analiz Ekranı", fontWeight = FontWeight.Bold, fontSize = 14)
                        SansText("Formal ispat kuralları ve rasyo logic haritasını görün.", fontSize = 11)
                    }
                }
            }
        }

        // Active Crew simulated discussion section
        item {
            Spacer(modifier = Modifier.height(8.dp))
            SerifText("Otonom Crew Müzakeresi", fontSize = 16, fontWeight = FontWeight.Bold, color = NaturalPrimary)
            SansText("Kredinin tahsis kararı öncesinde 4 yapay zeka ajanımız veri tabanınızı mizan, vergi, icra ve nakit akışı yönünden çapraz sorguya tabi tutarak otonom strateji belirler.", fontSize = 11)
            Spacer(modifier = Modifier.height(4.dp))
            NaturalButton(
                text = if (viewModel.crewIsRunning) "MÜZAKERE DEVAM EDİYOR..." else "MÜZAKEREYİ BAŞLAT",
                onClick = { viewModel.startCrewSimulation() },
                enabled = !viewModel.crewIsRunning
            )
        }

        if (viewModel.crewDialogueLog.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .border(BorderStroke(1.dp, NaturalOutline), RoundedCornerShape(16.dp))
                        .background(NaturalSecondary),
                    contentAlignment = Alignment.Center
                ) {
                    SansText("Müzakere sürecini izlemek için yukarıdaki simülasyonu başlatın.", fontSize = 12, color = NaturalMutedText)
                }
            }
        } else {
            items(viewModel.crewDialogueLog) { log ->
                val cardColor = when (log.role) {
                    "system" -> NaturalOutline.copy(alpha = 0.5f)
                    else -> NaturalSurface
                }
                val nameTag = when (log.role) {
                    "system" -> "⚙️ SİSTEM MERKEZİ"
                    else -> "🤖 OTONOM AJAN"
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(cardColor)
                        .border(BorderStroke(1.dp, NaturalOutline), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Column {
                        SerifText(nameTag, fontWeight = FontWeight.Bold, fontSize = 11, color = NaturalPrimary)
                        Spacer(modifier = Modifier.height(4.dp))
                        SansText(log.content, fontSize = 11, color = NaturalText)
                    }
                }
            }
        }

        // Saved Report cards generated locally in SQLite
        if (savedReports.isNotEmpty()) {
            item {
                Row(modifier = Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    SerifText("Arşivlenmiş Raporlar (Room DB)", fontWeight = FontWeight.Bold, fontSize = 14)
                    TextButton(onClick = { viewModel.clearReports() }) {
                        SansText("Arşivi Boşalt", color = NaturalError, fontSize = 11, fontWeight = FontWeight.Bold)
                    }
                }
            }

            items(savedReports) { report ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(NaturalSecondary)
                        .border(BorderStroke(1.dp, NaturalOutline), RoundedCornerShape(16.dp))
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                SerifText("Sektör: ${report.sector} · Yaş: ${report.age}", fontWeight = FontWeight.Bold, fontSize = 12)
                                SansText("Mühür Hash: ${report.hash.substring(0, 10)}...", fontSize = 9)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                SerifText("${report.score} / 100", fontWeight = FontWeight.Bold, fontSize = 13, color = NaturalPrimary)
                                NaturalBadge(report.grade, backgroundColor = NaturalOutline, textColor = NaturalText)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TwinView(viewModel: KredyViewModel) {
    // Deterministic state computation based on twin factors
    val baseScore = 93.0
    val delta = -viewModel.twinFaizArtisi * 4f + viewModel.twinSatisDegisimi * 0.3f - (viewModel.twinSgkBorcu / 100000f) * 2f + (viewModel.twinEkTeminat / 500000f) * 1.5f
    val score = (baseScore + delta).coerceIn(10.0, 100.0).toInt()

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            SerifText("Simurg Finansal Dijital İkiz", fontSize = 20, fontWeight = FontWeight.Bold, color = NaturalPrimary)
            SansText("Şirket verilerinizin bükülmesi halinde bankaların alacağı kredi skor kararlarını eş zamanlı test edin. Slideleri kaydırın.")
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NaturalPrimary, RoundedCornerShape(24.dp))
                    .padding(20.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    SansText("SENARYO SİMURG SKORU", color = NaturalOnPrimary, fontSize = 8, fontWeight = FontWeight.Bold)
                    SerifText("$score / 100", color = NaturalOnPrimary, fontSize = 36, fontWeight = FontWeight.Bold)
                    SansText(
                        text = when {
                            score >= 90 -> "A+ · Onay İhtimali Kusursuz"
                            score >= 80 -> "A · Onay İhtimali Yüksek"
                            score >= 70 -> "B+ · Koşullu Onay İhtimali"
                            else -> "C · Yüksek Ret Riski!"
                        },
                        color = NaturalOnPrimary.copy(alpha = 0.8f),
                        fontSize = 11
                    )
                }
            }
        }

        // Sliders config
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        SansText("Faiz Artış Senaryosu (%)", fontSize = 11, fontWeight = FontWeight.Bold)
                        SansText("+${viewModel.twinFaizArtisi}%", color = NaturalPrimary, fontWeight = FontWeight.Bold)
                    }
                    Slider(
                        value = viewModel.twinFaizArtisi,
                        onValueChange = { viewModel.twinFaizArtisi = it },
                        valueRange = 0f..5f,
                        colors = SliderDefaults.colors(thumbColor = NaturalPrimary)
                    )
                }

                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        SansText("Satış Hacmi Değişimi (%)", fontSize = 11, fontWeight = FontWeight.Bold)
                        SansText("${if (viewModel.twinSatisDegisimi >= 0) "+" else ""}${viewModel.twinSatisDegisimi.toInt()}%", color = NaturalPrimary, fontWeight = FontWeight.Bold)
                    }
                    Slider(
                        value = viewModel.twinSatisDegisimi,
                        onValueChange = { viewModel.twinSatisDegisimi = it },
                        valueRange = -30f..30f,
                        colors = SliderDefaults.colors(thumbColor = NaturalPrimary)
                    )
                }

                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        SansText("Kamu Ciro/SGK Borcu Ekleme (TL)", fontSize = 11, fontWeight = FontWeight.Bold)
                        SansText(currencyFormat(viewModel.twinSgkBorcu.toDouble()), color = NaturalPrimary, fontWeight = FontWeight.Bold)
                    }
                    Slider(
                        value = viewModel.twinSgkBorcu,
                        onValueChange = { viewModel.twinSgkBorcu = it },
                        valueRange = 0f..2000000f,
                        colors = SliderDefaults.colors(thumbColor = NaturalPrimary)
                    )
                }

                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        SansText("Ek Teminat Mizan Değeri (TL)", fontSize = 11, fontWeight = FontWeight.Bold)
                        SansText(currencyFormat(viewModel.twinEkTeminat.toDouble()), color = NaturalPrimary, fontWeight = FontWeight.Bold)
                    }
                    Slider(
                        value = viewModel.twinEkTeminat,
                        onValueChange = { viewModel.twinEkTeminat = it },
                        valueRange = 0f..5000000f,
                        colors = SliderDefaults.colors(thumbColor = NaturalPrimary)
                    )
                }
            }
        }

        // Custom canvas line chart draw simulation
        item {
            Column(modifier = Modifier.fillMaxWidth().border(BorderStroke(1.dp, NaturalOutline), RoundedCornerShape(12.dp)).background(NaturalSurface).padding(16.dp)) {
                SansText("Simülasyon Çapraz Rasyo Çizelgesi", fontWeight = FontWeight.Bold, fontSize = 12)
                Spacer(modifier = Modifier.height(12.dp))
                Canvas(modifier = Modifier.fillMaxWidth().height(100.dp)) {
                    val points = listOf(95f, 98f, 91f, 87f, 92f)
                    val twinPoints = listOf(
                        95f - (viewModel.twinSgkBorcu / 100000f) * 3f - viewModel.twinFaizArtisi * 2f + (viewModel.twinEkTeminat / 500000f) * 2f,
                        98f - (viewModel.twinSgkBorcu / 100000f) * 1.5f,
                        91f,
                        87f + viewModel.twinSatisDegisimi * 0.5f - viewModel.twinFaizArtisi * 2.5f,
                        92f + (viewModel.twinEkTeminat / 500000f) * 3f
                    )
                    val stepX = size.width / 4f
                    // Reference
                    for (i in 0..3) {
                        val x1 = i * stepX
                        val y1 = size.height * (1f - (points[i] / 100f))
                        val x2 = (i + 1) * stepX
                        val y2 = size.height * (1f - (points[i + 1] / 100f))
                        drawLine(color = NaturalOutline, start = androidx.compose.ui.geometry.Offset(x1, y1), end = androidx.compose.ui.geometry.Offset(x2, y2), strokeWidth = 5f)
                    }
                    // Simulated
                    for (i in 0..3) {
                        val x1 = i * stepX
                        val y1 = size.height * (1f - (twinPoints[i].coerceIn(10f, 100f) / 100f))
                        val x2 = (i + 1) * stepX
                        val y2 = size.height * (1f - (twinPoints[i + 1].coerceIn(10f, 100f) / 100f))
                        drawLine(color = NaturalPrimary, start = androidx.compose.ui.geometry.Offset(x1, y1), end = androidx.compose.ui.geometry.Offset(x2, y2), strokeWidth = 8f)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    SansText("Mali", fontSize = 10)
                    SansText("Hukuk", fontSize = 10)
                    SansText("Belge", fontSize = 10)
                    SansText("Nakit", fontSize = 10)
                    SansText("Teminat", fontSize = 10)
                }
            }
        }
    }
}

@Composable
fun AnalysisView(viewModel: KredyViewModel) {
    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            SerifText("Neuro-Symbolic Analiz", fontSize = 20, fontWeight = FontWeight.Bold, color = NaturalPrimary)
            SansText("Kredy v3.1 sistemi, sadece niyetli dil modelleri barındırmaz; aynı zamanda sembolik kural motorları (z3 solver mantık zincirleri) kullanarak her kararı matematiksel ispat ile mühürler.")
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = NaturalSurface), border = BorderStroke(1.dp, NaturalOutline)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SerifText("Formal Proof (Kural Karar Zinciri)", fontWeight = FontWeight.Bold, fontSize = 14)
                    HorizontalDivider(color = NaturalOutline)

                    val rules = listOf(
                        "RULE_001: SGK_YÜKÜ < TOLE  →  HUKUKI_SÜREÇ: GEÇERLİ ✓",
                        "RULE_002: BORÇ_ÖZKAYNAK < 2.5  →  RASYOLAR: SAĞLAM ✓",
                        "RULE_003: NAKİT_AKIŞ / TAKSİT > 1.5  →  KAPASİTE: ONAYLI ✓",
                        "RULE_004: BELGE_MÜHÜR == OK  →  DEFTERDAR_MİZAN: FORENSİC ✓",
                        "RULE_005: AKTİF_İCRA_ÖNCELİK < 2  →  SİCİL_RİSKİ: TEMİZ ✓"
                    )

                    rules.forEach { rule ->
                        SansText(rule, fontFamily = FontFamily.Monospace, fontSize = 11, color = NaturalPrimary)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(modifier = Modifier.fillMaxWidth().background(NaturalSecondary, RoundedCornerShape(8.dp)).padding(12.dp)) {
                        SansText("Is-Valid-Model (SAT): Bütün kurallar sağlandı. Karar zinciri doğrulanarak score rasyosu 93/100 olarak çıkarılmıştır.", fontSize = 11)
                    }
                }
            }
        }

        item {
            SerifText("Risk Boyut Puanları", fontWeight = FontWeight.Bold, fontSize = 15)
        }

        val dimensions = listOf(
            Triple("Mali Rasyolar", 95, NaturalSuccess),
            Triple("Hukuki Uyum", 98, NaturalSuccess),
            Triple("Belge Madenciliği", 91, NaturalPrimary),
            Triple("Nakit Akış Gücü", 87, NaturalWarning),
            Triple("Teminat Rasyosu", 89, NaturalPrimary)
        )

        items(dimensions) { (title, score, color) ->
            Column(modifier = Modifier.fillMaxWidth().border(BorderStroke(1.dp, NaturalOutline), RoundedCornerShape(12.dp)).background(NaturalSurface).padding(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    SansText(title, fontWeight = FontWeight.Bold, fontSize = 12)
                    SerifText("$score Puan", fontWeight = FontWeight.Bold, fontSize = 12, color = color)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Box(modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)).background(NaturalOutline)) {
                    Box(modifier = Modifier.fillMaxHeight().fillMaxWidth(score / 100f).background(color))
                }
            }
        }
    }
}

@Composable
fun AuditView(viewModel: KredyViewModel) {
    var checkingChain by remember { mutableStateOf(false) }
    var chainResult by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            SerifText("Blockchain Değişmezlik Denetimi", fontSize = 20, fontWeight = FontWeight.Bold, color = NaturalPrimary)
            SansText("Kredy'de hazırlanan her rapor, üçüncü şahıslara ve banka kurumlarına dürüstlük kanıtı sağlaması için ZK-Proof Groth16 mühürleriyle Polygon PoS ağına işlenir.")
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = NaturalSurface), border = BorderStroke(1.dp, NaturalOutline)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SerifText("Mühür Detayları", fontWeight = FontWeight.Bold, fontSize = 14)
                    HorizontalDivider(color = NaturalOutline)
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        SansText("Chain:")
                        SerifText("Polygon PoS Mainnet", fontWeight = FontWeight.Bold, fontSize = 13, color = NaturalPrimary)
                    }
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        SansText("ZK-Proof:")
                        SerifText("groth16 snark ✓", fontWeight = FontWeight.Bold, fontSize = 13, color = NaturalSuccess)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        SansText("Transaction Hash:")
                    }
                    Box(modifier = Modifier.fillMaxWidth().background(NaturalSecondary, RoundedCornerShape(8.dp)).padding(8.dp)) {
                        SansText("0x7a3f9b2e1d8c4a5f6e9b0c2d1a3e5f8b7c9d0e1f2a3b4c5d6e7f8a9b0c1d2e3", fontFamily = FontFamily.Monospace, fontSize = 10)
                    }
                }
            }
        }

        item {
            if (checkingChain) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    CircularProgressIndicator(color = NaturalPrimary)
                    SansText("Polygon Block hash sorgulanıyor...", fontSize = 12)
                }
            } else if (chainResult != null) {
                Column(modifier = Modifier.fillMaxWidth().background(NaturalPrimary.copy(alpha = 0.05f), RoundedCornerShape(12.dp)).border(BorderStroke(1.dp, NaturalPrimary.copy(alpha = 0.3f)), RoundedCornerShape(12.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Check, contentDescription = "", tint = NaturalSuccess)
                        Spacer(modifier = Modifier.width(8.dp))
                        SerifText("Blockchain Mührü Onaylandı", color = NaturalPrimary, fontWeight = FontWeight.Bold, fontSize = 15)
                    }
                    SansText(chainResult!!, fontSize = 12)
                    Button(onClick = { chainResult = null }, colors = ButtonDefaults.buttonColors(containerColor = NaturalOutline)) {
                        SansText("Kapat", color = NaturalText)
                    }
                }
            } else {
                NaturalButton(
                    text = "BLOCKCHAIN ÜZERİNDE DOĞRULA",
                    onClick = {
                        checkingChain = true
                        scope.launch {
                            delay(1800)
                            checkingChain = false
                            chainResult = "Geçerli! Polygon Mainnet blok #18472991 taranarak, verilerinizin ZK-Proof (groth16) şifreli hash'i mühürle tamamen eşleşmiştir. Evrak bütünlüğünüz bozulmamıştır."
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun DataView(viewModel: KredyViewModel) {
    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            SerifText("Veri Giriş ve Evrak Yükleme", fontSize = 20, fontWeight = FontWeight.Bold, color = NaturalPrimary)
            SansText("Bilanço, vergi levhası veya mizan evraklarınızı buraya yükleyip otonom Defterdar doğrulamasına tabi tutun.")
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(NaturalSecondary)
                    .border(BorderStroke(2.dp, NaturalPrimary.copy(alpha = 0.3f)), RoundedCornerShape(16.dp))
                    .clickable {
                        val names = listOf("mizan_2025_q3.xlsx", "vergi_levhasi_imzali.pdf", "ek_cek_portfoy.xlsx")
                        val selected = names[(Math.random() * names.size).toInt()]
                        viewModel.uploadDocument(selected, 240)
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Add, contentDescription = "", tint = NaturalPrimary, modifier = Modifier.size(32.dp))
                    SansText("Dosyaları Sürükleyin veya Eklemek İçin Tıklayın", fontWeight = FontWeight.Bold, fontSize = 12)
                    SansText("Mizan, Bilanço, Çek Görselleri (PDF, XLSX, JPG)", fontSize = 10, color = NaturalMutedText)
                }
            }
        }

        if (viewModel.uploadedFiles.isEmpty()) {
            item {
                SansText("Yüklenmiş evrak bulunmuyor.", modifier = Modifier.padding(vertical = 12.dp))
            }
        } else {
            item {
                SerifText("Aktif Evrak Havuzu", fontWeight = FontWeight.Bold, fontSize = 14)
            }
            items(viewModel.uploadedFiles) { (name, status) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(NaturalSurface)
                        .border(BorderStroke(1.dp, NaturalOutline), RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Check, contentDescription = "", tint = NaturalPrimary)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            SerifText(name, fontWeight = FontWeight.Bold, fontSize = 12)
                            SansText(status, fontSize = 10, color = if (status.contains("✓")) NaturalSuccess else NaturalPrimary)
                        }
                    }
                }
            }
        }
    }
}

private fun currencyFormat(amount: Double): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale("tr", "TR"))
    return formatter.format(amount).replace("TRY", "TL").trim()
}

@Composable
fun SerifText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = NaturalText,
    fontSize: Int = 14,
    fontWeight: FontWeight = FontWeight.Normal,
    textAlign: androidx.compose.ui.text.style.TextAlign = androidx.compose.ui.text.style.TextAlign.Start
) {
    Text(
        text = text,
        modifier = modifier,
        color = color,
        fontSize = fontSize.sp,
        fontWeight = fontWeight,
        fontFamily = FontFamily.Serif,
        textAlign = textAlign
    )
}

@Composable
fun SansText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = NaturalText,
    fontSize: Int = 14,
    fontWeight: FontWeight = FontWeight.Normal,
    textAlign: androidx.compose.ui.text.style.TextAlign = androidx.compose.ui.text.style.TextAlign.Start,
    maxLines: Int = Int.MAX_VALUE,
    fontFamily: FontFamily = FontFamily.SansSerif
) {
    Text(
        text = text,
        modifier = modifier,
        color = color,
        fontSize = fontSize.sp,
        fontWeight = fontWeight,
        fontFamily = fontFamily,
        textAlign = textAlign,
        maxLines = maxLines,
        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
    )
}

@Composable
fun NaturalButton(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth().height(48.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = NaturalPrimary,
            contentColor = NaturalOnPrimary,
            disabledContainerColor = NaturalOutline,
            disabledContentColor = NaturalText.copy(alpha = 0.4f)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        SansText(text, color = if (enabled) NaturalOnPrimary else NaturalText.copy(alpha = 0.4f), fontWeight = FontWeight.Bold, fontSize = 12)
    }
}

@Composable
fun NaturalInputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String = "",
    keyboardType: KeyboardType = KeyboardType.Text
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        SansText(label, fontWeight = FontWeight.Bold, fontSize = 11, color = NaturalText)
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { SansText(placeholder, fontSize = 12, color = NaturalMutedText) },
            singleLine = true,
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = keyboardType),
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NaturalPrimary,
                unfocusedBorderColor = NaturalOutline,
                focusedContainerColor = NaturalSurface,
                unfocusedContainerColor = NaturalSurface
            )
        )
    }
}

@Composable
fun NaturalCard(
    backgroundColor: Color = NaturalSurface,
    borderColor: Color = NaturalOutline,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val cardModifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .background(backgroundColor)
        .border(BorderStroke(1.dp, borderColor), RoundedCornerShape(16.dp))
        .let { if (onClick != null) it.clickable(onClick = onClick) else it }
        .padding(16.dp)

    Column(
        modifier = cardModifier,
        verticalArrangement = Arrangement.Center,
        content = content
    )
}

@Composable
fun NaturalBadge(
    text: String,
    backgroundColor: Color = NaturalSecondary,
    textColor: Color = NaturalText
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(backgroundColor)
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        SansText(text, color = textColor, fontSize = 11, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun KredyApp(viewModel: KredyViewModel) {
    val currentScreen = viewModel.currentScreen
    if (currentScreen == Screen.Landing) {
        LandingScreen(
            viewModel = viewModel,
            onEnterClick = { viewModel.currentScreen = Screen.Dashboard }
        )
    } else {
        DashboardScreen(
            viewModel = viewModel,
            onExitClick = { viewModel.currentScreen = Screen.Landing }
        )
    }
}


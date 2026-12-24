package com.sumeyyeyetim.ikibilet.ui.setup

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sumeyyeyetim.ikibilet.ui.theme.*
import java.util.Locale

private val allGenres = listOf("Komedi", "Dram", "Bilim kurgu", "Gerilim", "Müzikal", "Animasyon", "Belgesel")
private val durations = listOf("90 dk", "2 saat", "Fark etmez")
private const val MaxNameLength = 12

// ─────────────────────────────────────────────
// Ana ekran: durum burada tutulur, düzen ekranın şekline göre seçilir
// ─────────────────────────────────────────────
@Composable
fun SetupScreen(
    modifier: Modifier = Modifier,
    onStart: () -> Unit = {}
) {
    // Durum iki düzende de ortak. rememberSaveable sayesinde ekran dönünce korunur.
    var name1 by rememberSaveable { mutableStateOf("Deniz") }
    var name2 by rememberSaveable { mutableStateOf("Ece") }
    var genres by rememberSaveable { mutableStateOf(listOf("Komedi", "Dram", "Bilim kurgu")) }
    var duration by rememberSaveable { mutableStateOf("2 saat") }

    val focusManager = LocalFocusManager.current
    val canStart = name1.isNotBlank() && name2.isNotBlank()

    // Her bölümü bir kez tanımlıyoruz, iki düzen de aynı parçaları kullanıyor
    val people: @Composable () -> Unit = {
        PeopleSection(name1, { name1 = it }, name2, { name2 = it })
    }
    val genreSection: @Composable () -> Unit = {
        GenresSection(genres) { genre ->
            genres = if (genre in genres) genres - genre else genres + genre
        }
    }
    val durationSection: @Composable () -> Unit = {
        DurationSection(duration) { duration = it }
    }
    val startButton: @Composable (Dp) -> Unit = { height ->
        StartButton(canStart, name1, name2, onStart, height)
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()   // sistem çubukları, kamera çentiği ve klavye kadar boşluk
            .pointerInput(Unit) { detectTapGestures { focusManager.clearFocus() } }
    ) {
        // Genişlik yükseklikten fazlaysa telefon yan çevrilmiştir (veya tablettir)
        val isLandscape = maxWidth > maxHeight

        if (isLandscape) {
            LandscapeLayout(people, genreSection, durationSection, startButton)
        } else {
            PortraitLayout(maxHeight, people, genreSection, durationSection, startButton)
        }
    }
}

// ─────────────────────────────────────────────
// Dikey düzen: tek sütun, buton en altta
// ─────────────────────────────────────────────
@Composable
private fun BoxScope.PortraitLayout(
    screenHeight: Dp,
    people: @Composable () -> Unit,
    genres: @Composable () -> Unit,
    duration: @Composable () -> Unit,
    startButton: @Composable (Dp) -> Unit
) {
    Column(
        modifier = Modifier
            .align(Alignment.TopCenter)
            .widthIn(max = 520.dp)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .heightIn(min = screenHeight)   // en az ekran boyu: buton en alta yapışır
            .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Brand()
                Spacer(Modifier.weight(1f))
                ListLink()
            }
            Spacer(Modifier.height(22.dp))
            TitleBlock(titleSize = 42.sp, subtitleSize = 16.sp)
            Spacer(Modifier.height(28.dp))
            people()
            Spacer(Modifier.height(26.dp))
            genres()
            Spacer(Modifier.height(26.dp))
            duration()
            Spacer(Modifier.height(24.dp))
        }
        Box(Modifier.padding(top = 8.dp)) { startButton(58.dp) }
    }
}

// ─────────────────────────────────────────────
// Yatay düzen: solda başlık ve buton, sağda seçenekler
// ─────────────────────────────────────────────
@Composable
private fun LandscapeLayout(
    people: @Composable () -> Unit,
    genres: @Composable () -> Unit,
    duration: @Composable () -> Unit,
    startButton: @Composable (Dp) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(32.dp)
    ) {
        // Sol sütun: sabit, kaymaz
        Column(
            modifier = Modifier
                .width(300.dp)
                .fillMaxHeight()
        ) {
            Brand()
            Spacer(Modifier.height(18.dp))
            TitleBlock(titleSize = 36.sp, subtitleSize = 14.sp)
            Spacer(Modifier.weight(1f))   // butonu sütunun altına iter
            startButton(52.dp)
        }

        // Sağ sütun: sığmazsa kendi içinde kayar
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) { ListLink() }
            people()
            Spacer(Modifier.height(18.dp))
            genres()
            Spacer(Modifier.height(18.dp))
            duration()
            Spacer(Modifier.height(8.dp))
        }
    }
}

// ─────────────────────────────────────────────
// Parçalar
// ─────────────────────────────────────────────
@Composable
private fun Brand() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        TicketLogo()
        Spacer(Modifier.width(10.dp))
        Text("İki Bilet", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onBackground)
    }
}

@Composable
private fun ListLink() {
    TextButton(onClick = { /* Listemiz ekranını sonra bağlayacağız */ }) {
        Text("Listemiz", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground)
    }
}

@Composable
private fun TitleBlock(titleSize: TextUnit, subtitleSize: TextUnit) {
    Text(
        text = "Bu akşam\nne izlesek?",
        fontFamily = Fraunces,
        fontWeight = FontWeight.SemiBold,
        fontSize = titleSize,
        lineHeight = titleSize * 1.05f,
        letterSpacing = (-1).sp,
        color = MaterialTheme.colorScheme.onBackground
    )
    Spacer(Modifier.height(10.dp))
    Text(
        "İkiniz de film seçin, ortak olanları biz bulalım.",
        fontSize = subtitleSize,
        lineHeight = subtitleSize * 1.45f,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun PeopleSection(
    name1: String, onName1: (String) -> Unit,
    name2: String, onName2: (String) -> Unit
) {
    val focusManager = LocalFocusManager.current
    SectionTitle("Kimler seçiyor?")
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        PersonCard(
            label = "1. kişi", name = name1, onNameChange = onName1,
            avatarColor = Cherry, avatarTextColor = Color.White,
            imeAction = ImeAction.Next,
            onImeAction = { focusManager.moveFocus(FocusDirection.Next) },
            modifier = Modifier.weight(1f)
        )
        PersonCard(
            label = "2. kişi", name = name2, onNameChange = onName2,
            avatarColor = SeaFoam, avatarTextColor = SeaFoamInk,
            imeAction = ImeAction.Done,
            onImeAction = { focusManager.clearFocus() },
            modifier = Modifier.weight(1f)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GenresSection(genres: List<String>, onToggle: (String) -> Unit) {
    Row(verticalAlignment = Alignment.Bottom) {
        SectionTitle("Türler", Modifier.weight(1f))
        Text(
            if (genres.isEmpty()) "Hepsi" else "${genres.size} seçili",
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 10.dp)
        )
    }
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        allGenres.forEach { genre ->
            GenreChip(label = genre, selected = genre in genres, onToggle = { onToggle(genre) })
        }
    }
}

@Composable
private fun DurationSection(selected: String, onSelect: (String) -> Unit) {
    SectionTitle("En fazla süre")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Almond, RoundedCornerShape(16.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        durations.forEach { d ->
            val isSelected = d == selected
            val shape = RoundedCornerShape(12.dp)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .shadow(if (isSelected) 2.dp else 0.dp, shape)
                    .clip(shape)
                    .background(if (isSelected) Color.White else Color.Transparent)
                    .selectable(selected = isSelected, role = Role.RadioButton, onClick = { onSelect(d) }),
                contentAlignment = Alignment.Center
            ) {
                Text(d, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = if (isSelected) Ink else AlmondInk)
            }
        }
    }
}

@Composable
private fun StartButton(
    canStart: Boolean,
    name1: String,
    name2: String,
    onStart: () -> Unit,
    height: Dp
) {
    val colors = MaterialTheme.colorScheme
    Column {
        Button(
            onClick = onStart,
            enabled = canStart,
            modifier = Modifier.fillMaxWidth().height(height),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.primary,
                contentColor = colors.onPrimary,
                disabledContainerColor = colors.primary.copy(alpha = 0.35f),
                disabledContentColor = Color.White.copy(alpha = 0.85f)
            )
        ) {
            Text("Seçmeye başla  →", fontSize = 17.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(10.dp))
        Text(
            if (canStart) "${name1.trim()} ve ${name2.trim()} sırayla seçecek"
            else "Başlamak için iki ismi de yazın",
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            fontSize = 13.sp,
            color = colors.onSurfaceVariant
        )
    }
}

@Composable
private fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        modifier = modifier.padding(bottom = 10.dp),
        fontSize = 15.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onBackground
    )
}

@Composable
private fun PersonCard(
    label: String,
    name: String,
    onNameChange: (String) -> Unit,
    avatarColor: Color,
    avatarTextColor: Color,
    imeAction: ImeAction,
    onImeAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(18.dp)
    val initial = name.trim().take(1).uppercase(Locale.forLanguageTag("tr")).ifEmpty { "?" }

    Row(
        modifier = modifier
            .clip(shape)
            .background(Color.White)
            .border(1.dp, Line, shape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(38.dp).background(avatarColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(initial, color = avatarTextColor, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
        }
        Spacer(Modifier.width(10.dp))
        Column {
            Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = InkMuted)
            BasicTextField(
                value = name,
                onValueChange = { onNameChange(it.take(MaxNameLength)) },
                singleLine = true,
                textStyle = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Ink),
                cursorBrush = SolidColor(Cherry),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = imeAction
                ),
                keyboardActions = KeyboardActions(onAny = { onImeAction() }),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun GenreChip(label: String, selected: Boolean, onToggle: () -> Unit) {
    val shape = RoundedCornerShape(22.dp)
    Row(
        modifier = Modifier
            .height(44.dp)
            .clip(shape)
            .background(if (selected) SeaFoam else Color.White)
            .border(1.dp, if (selected) SeaFoamBorder else Line, shape)
            .toggleable(value = selected, role = Role.Checkbox, onValueChange = { onToggle() })
            .padding(horizontal = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (selected) CheckMark(SeaFoamInk)
        Text(label, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = if (selected) SeaFoamInk else Ink)
    }
}

@Composable
private fun CheckMark(color: Color) {
    Canvas(Modifier.size(16.dp)) {
        val path = Path().apply {
            moveTo(size.width * 0.2f, size.height * 0.52f)
            lineTo(size.width * 0.4f, size.height * 0.72f)
            lineTo(size.width * 0.8f, size.height * 0.3f)
        }
        drawPath(path, color, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
private fun TicketLogo() {
    Canvas(Modifier.size(width = 40.dp, height = 32.dp)) {
        val ticket = Size(22.dp.toPx(), 16.dp.toPx())
        val corner = CornerRadius(4.dp.toPx())
        rotate(-10f, pivot = Offset(15.dp.toPx(), 14.dp.toPx())) {
            drawRoundRect(SeaFoam, topLeft = Offset(4.dp.toPx(), 6.dp.toPx()), size = ticket, cornerRadius = corner)
        }
        rotate(8f, pivot = Offset(25.dp.toPx(), 18.dp.toPx())) {
            drawRoundRect(Cherry, topLeft = Offset(14.dp.toPx(), 10.dp.toPx()), size = ticket, cornerRadius = corner)
        }
    }
}

// İki önizleme: Android Studio'da Split görünümünde ikisini yan yana görürsün
@Preview(name = "Dikey", widthDp = 390, heightDp = 844)
@Composable
private fun SetupPortraitPreview() {
    IkiBiletTheme { SetupScreen() }
}

@Preview(name = "Yatay", widthDp = 844, heightDp = 390)
@Composable
private fun SetupLandscapePreview() {
    IkiBiletTheme { SetupScreen() }
}
package com.shifthackz.aisdv1.presentation.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.shifthackz.aisdv1.core.mvi.MviComponent
import com.shifthackz.aisdv1.core.navigation.RootAppRouter
import com.shifthackz.aisdv1.domain.entity.AiGenerationResult
import com.shifthackz.aisdv1.domain.entity.DownloadState
import com.shifthackz.aisdv1.domain.entity.FeatureTag
import com.shifthackz.aisdv1.domain.entity.LocalAiModel
import com.shifthackz.aisdv1.domain.entity.ModelDownloadRequest
import com.shifthackz.aisdv1.domain.entity.ServerSource
import com.shifthackz.aisdv1.domain.feature.work.ModelDownloadManager
import com.shifthackz.aisdv1.domain.preference.PreferenceManager
import com.shifthackz.aisdv1.domain.usecase.downloadable.GetLocalOnnxModelsUseCase
import com.shifthackz.aisdv1.domain.usecase.downloadable.ObserveLocalOnnxModelsUseCase
import com.shifthackz.aisdv1.domain.usecase.gallery.GetAllGalleryIdsUseCase
import com.shifthackz.aisdv1.domain.usecase.gallery.GetGalleryItemsUseCase
import com.shifthackz.aisdv1.domain.usecase.generation.ObserveGenerationPerformanceUseCase
import com.shifthackz.aisdv1.domain.usecase.settings.ConnectToLocalDiffusionUseCase
import com.shifthackz.aisdv1.presentation.components.model.asString
import com.shifthackz.aisdv1.presentation.components.widget.card.GlassPrismCard
import com.shifthackz.aisdv1.presentation.components.widget.card.GlassPrismPill
import com.shifthackz.aisdv1.presentation.components.widget.image.SampledBase64Image
import com.shifthackz.aisdv1.presentation.generation.img2img.ImageToImageIntent
import com.shifthackz.aisdv1.presentation.generation.img2img.ImageToImageViewModel
import com.shifthackz.aisdv1.presentation.generation.modal.GenerationModalRenderer
import com.shifthackz.aisdv1.presentation.generation.model.GenerationModal
import com.shifthackz.aisdv1.presentation.generation.performance.GenerationPerformanceOverlay
import com.shifthackz.aisdv1.presentation.generation.txt2img.TextToImageIntent
import com.shifthackz.aisdv1.presentation.generation.txt2img.TextToImageViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SimpleStudioScreen(
    textToImageViewModel: TextToImageViewModel,
    imageToImageViewModel: ImageToImageViewModel,
    router: RootAppRouter,
    preferenceManager: PreferenceManager,
    observePerformance: ObserveGenerationPerformanceUseCase,
    getAllGalleryIdsUseCase: GetAllGalleryIdsUseCase,
    getGalleryItemsUseCase: GetGalleryItemsUseCase,
    observeLocalOnnxModelsUseCase: ObserveLocalOnnxModelsUseCase,
    getLocalOnnxModelsUseCase: GetLocalOnnxModelsUseCase,
    connectToLocalDiffusionUseCase: ConnectToLocalDiffusionUseCase,
    modelDownloadManager: ModelDownloadManager,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val onnxModels by observeLocalOnnxModelsUseCase().collectAsState(initial = emptyList())
    val downloadBatches by modelDownloadManager.batches.collectAsState(initial = emptyList())

    var recentGallery by remember { mutableStateOf<List<AiGenerationResult>>(emptyList()) }
    var customChipsMap by remember {
        mutableStateOf(SimpleQuickChips.parseCustomChips(preferenceManager.customQuickChipsRaw))
    }
    var selectedCategory by rememberSaveable { mutableStateOf("உடை மடிப்பு") }
    var showNegativeSection by rememberSaveable { mutableStateOf(false) }
    var showAddChipDialog by remember { mutableStateOf(false) }
    var quickDownloadError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        runCatching {
            val loaded = getLocalOnnxModelsUseCase()
            val selectedOrFirst = loaded.firstOrNull { it.downloaded && it.selected }
                ?: loaded.firstOrNull { it.downloaded }
            if (selectedOrFirst != null && preferenceManager.localOnnxModelId.isBlank()) {
                connectToLocalDiffusionUseCase(selectedOrFirst.id, "")
            }
        }
    }

    MviComponent(viewModel = textToImageViewModel) { txtState, processTxt ->
        MviComponent(viewModel = imageToImageViewModel) { imgState, processImg ->
            val supportsImg2Img = FeatureTag.Img2Img in txtState.mode.featureTags
            val activeImg2Img = imgState.hasInputImage && supportsImg2Img
            val isGenerating = txtState.generating || imgState.generating

            LaunchedEffect(
                txtState.generating,
                imgState.generating,
                txtState.results.size,
                imgState.results.size,
            ) {
                runCatching {
                    val ids = getAllGalleryIdsUseCase().sortedDescending().take(8)
                    recentGallery = if (ids.isEmpty()) emptyList() else getGalleryItemsUseCase(ids)
                }
            }

            // Auto-select downloaded ONNX model when ChilloutMix finishes downloading
            val activeOnnxBatch = downloadBatches.firstOrNull { it.type == LocalAiModel.Type.ONNX }
            LaunchedEffect(onnxModels) {
                val downloaded = onnxModels.firstOrNull { it.downloaded }
                if (downloaded != null && onnxModels.none { it.selected } &&
                    txtState.mode == ServerSource.LOCAL_MICROSOFT_ONNX
                ) {
                    connectToLocalDiffusionUseCase(downloaded.id, "")
                }
            }

            val selectedOnnxModel = onnxModels.firstOrNull { it.selected && it.downloaded }
                ?: onnxModels.firstOrNull { it.downloaded }

            val allCategories = remember(customChipsMap) {
                val merged = linkedMapOf<String, List<StudioQuickChip>>()
                SimpleQuickChips.categories.forEach { (cat, list) ->
                    val extras = customChipsMap[cat].orEmpty()
                    merged[cat] = list + extras
                }
                customChipsMap.forEach { (cat, list) ->
                    if (!merged.containsKey(cat)) merged[cat] = list
                }
                if (!merged.containsKey("Custom") && customChipsMap["Custom"].isNullOrEmpty()) {
                    merged["Custom"] = emptyList()
                }
                merged
            }

            val categoryNames = remember(allCategories) { allCategories.keys.toList() }
            if (selectedCategory !in categoryNames && categoryNames.isNotEmpty()) {
                selectedCategory = categoryNames.first()
            }

            val latestSessionResult = remember(txtState.results, imgState.results, recentGallery) {
                imgState.results.firstOrNull()
                    ?: txtState.results.firstOrNull()
                    ?: recentGallery.firstOrNull()
            }

            val fieldColors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color(0xFFF6EEFF),
                focusedContainerColor = Color(0xFF140F22).copy(alpha = 0.42f),
                unfocusedContainerColor = Color(0xFF140F22).copy(alpha = 0.30f),
                focusedBorderColor = Color(0xFFF3B8FF),
                unfocusedBorderColor = Color.White.copy(alpha = 0.32f),
                focusedLabelColor = Color(0xFFF3B8FF),
                unfocusedLabelColor = Color(0xFFE0D4EE),
                cursorColor = Color(0xFFFFC599),
            )

            Scaffold(
                modifier = modifier.fillMaxSize(),
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "SDAI Offline Studio",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            )
                            val statusText = when {
                                txtState.mode == ServerSource.LOCAL_MICROSOFT_ONNX && selectedOnnxModel != null ->
                                    "Offline Ready • ${selectedOnnxModel.name}"
                                txtState.mode == ServerSource.LOCAL_MICROSOFT_ONNX ->
                                    "ONNX Model இல்லை • கீழே Download செய்யவும்"
                                else -> "Engine • ${txtState.mode.name}"
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(top = 2.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (txtState.mode != ServerSource.LOCAL_MICROSOFT_ONNX || selectedOnnxModel != null) {
                                                Color(0xFF69F0AE)
                                            } else {
                                                Color(0xFFFFB74D)
                                            },
                                        ),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = statusText,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFEFE5FA),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        // Part 4: Settings Button
                        Box(
                            modifier = Modifier
                                .testTag("settings_button")
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            Color(0xFF2B1F40).copy(alpha = 0.65f),
                                            Color(0xFF19132B).copy(alpha = 0.55f),
                                        ),
                                    ),
                                )
                                .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                                .clickable { router.navigateToSettings() }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Settings,
                                    contentDescription = "Settings",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Settings",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .navigationBarsPadding()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // PART 1: Input Image (சிறிய பகுதி)
                    GlassPrismCard(
                        contentPadding = PaddingValues(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.White.copy(alpha = 0.10f))
                                    .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                                    .clickable { processImg(ImageToImageIntent.PickGallery) },
                                contentAlignment = Alignment.Center,
                            ) {
                                if (imgState.hasInputImage) {
                                    SampledBase64Image(
                                        base64 = imgState.imageBase64,
                                        contentDescription = "Input photo",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.PhotoLibrary,
                                        contentDescription = "Select input photo",
                                        tint = Color(0xFFF3D9FF),
                                        modifier = Modifier.size(28.dp),
                                    )
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "1. Input Image (சிறிய பகுதி)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = when {
                                        !imgState.hasInputImage ->
                                            "விருப்பம்: Photo கொடுத்தால் Edit ஆகும்; இல்லையெனில் Prompt-ல் புதிய Photo"
                                        supportsImg2Img ->
                                            "Photo-to-Photo தயார் • Strength: ${(imgState.denoisingStrength * 100).toInt()}%"
                                        else ->
                                            "Offline ONNX புதிய Photo (Txt2Img) மட்டும்; Photo Edit-க்கு Settings > Server மாற்றவும்"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFEADCF8),
                                )
                            }

                            Column(
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                GlassPrismPill(
                                    label = if (imgState.hasInputImage) "Change" else "Pick",
                                    selected = false,
                                    onClick = { processImg(ImageToImageIntent.PickGallery) },
                                    modifier = Modifier.testTag("pick_input_image_button"),
                                )
                                if (imgState.hasInputImage) {
                                    GlassPrismPill(
                                        label = "Clear ×",
                                        selected = true,
                                        onClick = { processImg(ImageToImageIntent.ClearImageInput) },
                                        accentColor = Color(0xFFFF8A80),
                                        modifier = Modifier.testTag("clear_input_image_button"),
                                    )
                                }
                            }
                        }

                        if (activeImg2Img) {
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = "Edit ${(imgState.denoisingStrength * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                )
                                Slider(
                                    value = imgState.denoisingStrength,
                                    onValueChange = { processImg(ImageToImageIntent.UpdateDenoisingStrength(it)) },
                                    valueRange = 0.1f..0.95f,
                                    modifier = Modifier.weight(1f),
                                )
                                GlassPrismPill(
                                    label = "Inpaint",
                                    selected = false,
                                    onClick = { processImg(ImageToImageIntent.NavigateToInPaint) },
                                )
                            }
                        }
                    }

                    // Offline Model quick-check banner (inside Part 2 area if ONNX model missing)
                    if (txtState.mode == ServerSource.LOCAL_MICROSOFT_ONNX && selectedOnnxModel == null) {
                        val firstCatalogModel = onnxModels.firstOrNull { it.sources.isNotEmpty() }
                        GlassPrismCard(
                            tintTop = Color(0xFF422138).copy(alpha = 0.62f),
                            tintBottom = Color(0xFF28162B).copy(alpha = 0.52f),
                            highlightAccent = Color(0xFFFFB74D),
                            contentPadding = PaddingValues(12.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Download,
                                    contentDescription = null,
                                    tint = Color(0xFFFFD180),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (activeOnnxBatch?.isRunning == true) {
                                            "Model Downloading... ${activeOnnxBatch.totalProgress}%"
                                        } else {
                                            "முதல் முறை Offline ONNX Model தேவை (1.0 - 1.2 GB)"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White,
                                    )
                                    Text(
                                        text = if (activeOnnxBatch?.isRunning == true) {
                                            "Background-ல் Download ஆகிறது..."
                                        } else {
                                            "1-Tap-ல் ChilloutMix Auto-Download செய்யலாம் அல்லது Settings-ல் தேர்வு செய்யலாம்"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFF3E2D0),
                                    )
                                }
                            }
                            if (activeOnnxBatch?.isRunning == true) {
                                Spacer(Modifier.height(8.dp))
                                LinearProgressIndicator(
                                    progress = { (activeOnnxBatch.totalProgress / 100f).coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp)),
                                    color = Color(0xFFFFC599),
                                )
                            } else {
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            quickDownloadError = null
                                            scope.launch {
                                                runCatching {
                                                    val catalog = getLocalOnnxModelsUseCase()
                                                    val chillout = catalog.firstOrNull {
                                                        it.name.contains("chillout", ignoreCase = true) && it.sources.isNotEmpty()
                                                    } ?: firstCatalogModel ?: catalog.firstOrNull { it.sources.isNotEmpty() }
                                                    if (chillout != null) {
                                                        modelDownloadManager.start(
                                                            ModelDownloadRequest(
                                                                type = LocalAiModel.Type.ONNX,
                                                                modelId = chillout.id,
                                                                sourceUrl = chillout.sources.first(),
                                                            ),
                                                        )
                                                    } else {
                                                        quickDownloadError = "Internet On செய்து Settings-ல் Refresh செய்யவும்"
                                                    }
                                                }.onFailure { err ->
                                                    quickDownloadError = err.message ?: "Download தொடங்க முடியவில்லை"
                                                }
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFFFFB74D),
                                            contentColor = Color(0xFF1D1024),
                                        ),
                                        modifier = Modifier.weight(1f).testTag("quick_download_onnx_button"),
                                    ) {
                                        Text("Auto Download (1.2 GB)", maxLines = 1)
                                    }
                                    OutlinedButton(
                                        onClick = { router.navigateToSettings() },
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                    ) {
                                        Text("Settings")
                                    }
                                }
                                quickDownloadError?.let { msg ->
                                    Text(
                                        text = msg,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFFFAB91),
                                        modifier = Modifier.padding(top = 6.dp),
                                    )
                                }
                            }
                        }
                    }

                    // PART 2: Positive & Negative Prompt + Quick Chips
                    GlassPrismCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "2. Prompt & Quick Chips",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (txtState.prompt.isNotBlank()) {
                                    Text(
                                        text = "Clear",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(0xFFFFC599),
                                        modifier = Modifier
                                            .clickable {
                                                processTxt(TextToImageIntent.UpdatePrompt(""))
                                                processImg(ImageToImageIntent.UpdatePrompt(""))
                                            }
                                            .padding(4.dp),
                                    )
                                }
                                Text(
                                    text = if (showNegativeSection) "Hide Neg ▲" else "Negative ▼",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFE8A4FF),
                                    modifier = Modifier
                                        .clickable { showNegativeSection = !showNegativeSection }
                                        .padding(4.dp),
                                )
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        OutlinedTextField(
                            value = txtState.prompt,
                            onValueChange = { value ->
                                processTxt(TextToImageIntent.UpdatePrompt(value))
                                processImg(ImageToImageIntent.UpdatePrompt(value))
                            },
                            label = { Text("Positive Prompt (தமிழ் / English)") },
                            placeholder = { Text("எ.கா: realistic photo of South Indian woman in cotton saree...") },
                            minLines = 3,
                            maxLines = 6,
                            colors = fieldColors,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("positive_prompt_input"),
                        )

                        if (SimpleQuickChips.hasDressTuckCue(txtState.prompt)) {
                            Spacer(Modifier.height(6.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF69F0AE).copy(alpha = 0.16f))
                                    .border(1.dp, Color(0xFF69F0AE).copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = Color(0xFF69F0AE),
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = "இயல்பான உடை மடிப்பு Physics Active (Cut ஆகாமல் மடித்தது போல் வரும்)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFDFFFE9),
                                )
                            }
                        }

                        if (showNegativeSection) {
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Negative Prompt (தவிர்க்க வேண்டியவை)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color(0xFFF3D9FF),
                                )
                                GlassPrismPill(
                                    label = "Auto Preset",
                                    selected = false,
                                    onClick = {
                                        val next = SimpleQuickChips.toggleTag(
                                            txtState.negativePrompt,
                                            SimpleQuickChips.defaultNegativePreset,
                                        )
                                        processTxt(TextToImageIntent.UpdateNegativePrompt(next))
                                        processImg(ImageToImageIntent.UpdateNegativePrompt(next))
                                    },
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            OutlinedTextField(
                                value = txtState.negativePrompt,
                                onValueChange = { value ->
                                    processTxt(TextToImageIntent.UpdateNegativePrompt(value))
                                    processImg(ImageToImageIntent.UpdateNegativePrompt(value))
                                },
                                label = { Text("Negative Prompt") },
                                minLines = 2,
                                maxLines = 4,
                                colors = fieldColors,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("negative_prompt_input"),
                            )
                            Spacer(Modifier.height(6.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                SimpleQuickChips.defaultNegativeChips.forEach { chip ->
                                    val active = SimpleQuickChips.containsTag(txtState.negativePrompt, chip.tag)
                                    GlassPrismPill(
                                        label = chip.label,
                                        selected = active,
                                        accentColor = Color(0xFFFF8A80),
                                        onClick = {
                                            val updated = SimpleQuickChips.toggleTag(txtState.negativePrompt, chip.tag)
                                            processTxt(TextToImageIntent.UpdateNegativePrompt(updated))
                                            processImg(ImageToImageIntent.UpdateNegativePrompt(updated))
                                        },
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        // Category tabs + Add custom chip button
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            items(categoryNames) { cat ->
                                GlassPrismPill(
                                    label = cat,
                                    selected = selectedCategory == cat,
                                    onClick = { selectedCategory = cat },
                                )
                            }
                            item {
                                GlassPrismPill(
                                    label = "+ Add Chip",
                                    selected = false,
                                    accentColor = Color(0xFFFFC599),
                                    onClick = { showAddChipDialog = true },
                                    modifier = Modifier.testTag("add_custom_chip_button"),
                                )
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        val chips = allCategories[selectedCategory].orEmpty()
                        if (chips.isEmpty()) {
                            Text(
                                text = "இங்கே புதிய Quick Chip சேர்க்க '+ Add Chip' தட்டவும்.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFE0D4EE),
                            )
                        } else {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                chips.forEach { chip ->
                                    val selected = SimpleQuickChips.containsTag(txtState.prompt, chip.tag)
                                    val isCustom = customChipsMap[selectedCategory]
                                        ?.any { it.label == chip.label && it.tag == chip.tag } == true
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        GlassPrismPill(
                                            label = chip.label,
                                            selected = selected,
                                            onClick = {
                                                val updated = SimpleQuickChips.toggleTag(txtState.prompt, chip.tag)
                                                processTxt(TextToImageIntent.UpdatePrompt(updated))
                                                processImg(ImageToImageIntent.UpdatePrompt(updated))
                                            },
                                        )
                                        if (isCustom) {
                                            IconButton(
                                                onClick = {
                                                    val next = customChipsMap.toMutableMap()
                                                    val filtered = next[selectedCategory].orEmpty()
                                                        .filterNot { it.label == chip.label && it.tag == chip.tag }
                                                    if (filtered.isEmpty()) next.remove(selectedCategory)
                                                    else next[selectedCategory] = filtered
                                                    customChipsMap = next
                                                    preferenceManager.customQuickChipsRaw =
                                                        SimpleQuickChips.encodeCustomChips(next)
                                                },
                                                modifier = Modifier.size(28.dp),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Close,
                                                    contentDescription = "Delete custom chip",
                                                    tint = Color(0xFFFFAB91),
                                                    modifier = Modifier.size(16.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        // Generate CTA
                        Button(
                            onClick = {
                                val expanded = SimpleQuickChips.expandDressStylePhysics(
                                    rawPrompt = txtState.prompt,
                                    rawNegative = txtState.negativePrompt,
                                )
                                if (activeImg2Img) {
                                    processImg(
                                        ImageToImageIntent.ApplyPrompts(
                                            expanded.prompt,
                                            expanded.negativePrompt,
                                        ),
                                    )
                                    processImg(ImageToImageIntent.Generate)
                                } else {
                                    processTxt(
                                        TextToImageIntent.ApplyPrompts(
                                            expanded.prompt,
                                            expanded.negativePrompt,
                                        ),
                                    )
                                    processTxt(TextToImageIntent.Generate)
                                }
                            },
                            enabled = !isGenerating && txtState.prompt.isNotBlank(),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFE091FF),
                                contentColor = Color(0xFF1A0F28),
                                disabledContainerColor = Color.White.copy(alpha = 0.16f),
                                disabledContentColor = Color.White.copy(alpha = 0.5f),
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("create_photo_button"),
                        ) {
                            if (isGenerating) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = Color(0xFF1A0F28),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("உருவாக்குகிறது...", fontWeight = FontWeight.Bold)
                            } else {
                                Icon(
                                    imageVector = if (activeImg2Img) Icons.Rounded.Brush else Icons.Rounded.AutoFixHigh,
                                    contentDescription = null,
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (activeImg2Img) "Edit Photo ✨" else "Create Photo ✨",
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }

                        txtState.promptValidationError?.let { err ->
                            Text(
                                text = err.asString(),
                                color = Color(0xFFFF8A80),
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(top = 6.dp),
                            )
                        }
                        val blockingErr = txtState.error?.asString() ?: imgState.error
                        blockingErr?.let { err ->
                            Text(
                                text = err,
                                color = Color(0xFFFF8A80),
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(top = 6.dp),
                            )
                        }
                    }

                    // PART 3: Output பகுதி
                    GlassPrismCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "3. Output பகுதி",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                            )
                            GlassPrismPill(
                                label = "All Gallery (${recentGallery.size})",
                                selected = false,
                                onClick = { router.navigateToGallery() },
                                modifier = Modifier.testTag("open_gallery_button"),
                            )
                        }

                        Spacer(Modifier.height(10.dp))

                        if (latestSessionResult == null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.White.copy(alpha = 0.08f))
                                    .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(16.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Rounded.Collections,
                                        contentDescription = null,
                                        tint = Color(0xFFE0D4EE),
                                        modifier = Modifier.size(34.dp),
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = "உருவாக்கிய Photo இங்கே உடனடியாகத் தெரியும்",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFEFE5FA),
                                    )
                                }
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(Color.Black.copy(alpha = 0.25f))
                                    .clickable {
                                        if (latestSessionResult.id > 0L) {
                                            router.navigateToGalleryDetails(latestSessionResult.id)
                                        } else {
                                            processTxt(TextToImageIntent.ViewGenerationResult(latestSessionResult))
                                        }
                                    },
                            ) {
                                SampledBase64Image(
                                    base64 = latestSessionResult.image,
                                    contentDescription = "Generated output photo",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }

                            Spacer(Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                GlassPrismPill(
                                    label = "Save",
                                    selected = false,
                                    onClick = { processTxt(TextToImageIntent.SaveResult(latestSessionResult.image)) },
                                    modifier = Modifier.weight(1f),
                                )
                                GlassPrismPill(
                                    label = "Share",
                                    selected = false,
                                    onClick = { processTxt(TextToImageIntent.ShareResult(latestSessionResult.image)) },
                                    modifier = Modifier.weight(1f),
                                )
                                GlassPrismPill(
                                    label = "Zoom",
                                    selected = false,
                                    onClick = {
                                        if (latestSessionResult.id > 0L) {
                                            router.navigateToGalleryDetails(latestSessionResult.id)
                                        } else {
                                            processTxt(TextToImageIntent.ViewGenerationResult(latestSessionResult))
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                                GlassPrismPill(
                                    label = "Use Input",
                                    selected = false,
                                    onClick = {
                                        processImg(ImageToImageIntent.ApplyImageInput(latestSessionResult.image))
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }

                        if (recentGallery.size > 1) {
                            Spacer(Modifier.height(10.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(recentGallery) { item ->
                                    Box(
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .border(
                                                1.dp,
                                                Color.White.copy(alpha = 0.45f),
                                                RoundedCornerShape(12.dp),
                                            )
                                            .clickable { router.navigateToGalleryDetails(item.id) },
                                    ) {
                                        SampledBase64Image(
                                            base64 = item.image,
                                            contentDescription = "Recent gallery photo",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                }
            }

            // Custom chip modal
            if (showAddChipDialog) {
                AddCustomQuickChipDialog(
                    initialCategory = selectedCategory,
                    onDismiss = { showAddChipDialog = false },
                    onConfirm = { category, label, tag ->
                        val next = customChipsMap.toMutableMap()
                        val list = next[category].orEmpty().toMutableList()
                        list.add(StudioQuickChip(label = label, tag = tag))
                        next[category] = list
                        customChipsMap = next
                        preferenceManager.customQuickChipsRaw = SimpleQuickChips.encodeCustomChips(next)
                        selectedCategory = category
                        showAddChipDialog = false
                    },
                )
            }

            // Modals from TextToImage / ImageToImage ViewModels
            if (txtState.screenModal != GenerationModal.None) {
                GenerationModalRenderer(
                    generationStartedAt = txtState.generationStartedAt,
                    performanceOverlay = {
                        val history = remember(observePerformance) { observePerformance() }
                        GenerationPerformanceOverlay(history)
                    },
                    screenModal = txtState.screenModal,
                    onDismissRequest = { processTxt(TextToImageIntent.DismissModal) },
                    onCancelGeneration = { processTxt(TextToImageIntent.CancelGeneration) },
                    onSaveRequest = { processTxt(TextToImageIntent.SaveGenerationResults(it)) },
                    onReportRequest = { processTxt(TextToImageIntent.ReportGenerationResult(it)) },
                    onViewDetailRequest = { processTxt(TextToImageIntent.ViewGenerationResult(it)) },
                    onBenchmarkRequest = { processTxt(TextToImageIntent.RunBenchmarkFromPrompt) },
                    onSkipBenchmarkRequest = { processTxt(TextToImageIntent.SkipBenchmarkPrompt) },
                    onBenchmarkContinueRequest = { processTxt(TextToImageIntent.ContinueAfterBenchmarkWarning) },
                    onBenchmarkDoNotAskRequest = { processTxt(TextToImageIntent.SuppressBenchmarkWarningAndContinue) },
                )
            } else if (imgState.screenModal != GenerationModal.None) {
                GenerationModalRenderer(
                    generationStartedAt = imgState.generationStartedAt,
                    performanceOverlay = {
                        val history = remember(observePerformance) { observePerformance() }
                        GenerationPerformanceOverlay(history)
                    },
                    screenModal = imgState.screenModal,
                    onDismissRequest = { processImg(ImageToImageIntent.DismissModal) },
                    onCancelGeneration = { processImg(ImageToImageIntent.CancelGeneration) },
                    onSaveRequest = { processImg(ImageToImageIntent.SaveGenerationResults(it)) },
                    onReportRequest = { processImg(ImageToImageIntent.ReportGenerationResult(it)) },
                    onViewDetailRequest = { processImg(ImageToImageIntent.ViewGenerationResult(it)) },
                    onBenchmarkRequest = { processImg(ImageToImageIntent.RunBenchmarkFromPrompt) },
                    onSkipBenchmarkRequest = { processImg(ImageToImageIntent.SkipBenchmarkPrompt) },
                    onBenchmarkContinueRequest = { processImg(ImageToImageIntent.ContinueAfterBenchmarkWarning) },
                    onBenchmarkDoNotAskRequest = { processImg(ImageToImageIntent.SuppressBenchmarkWarningAndContinue) },
                )
            }
        }
    }
}

@Composable
private fun AddCustomQuickChipDialog(
    initialCategory: String,
    onDismiss: () -> Unit,
    onConfirm: (category: String, label: String, tag: String) -> Unit,
) {
    var category by remember { mutableStateOf(initialCategory) }
    var label by remember { mutableStateOf("") }
    var tag by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("புதிய Quick Chip சேர்") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Chip பெயர் (தமிழ் / English)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = tag,
                    onValueChange = { tag = it },
                    label = { Text("Prompt வார்த்தைகள் (English)") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanLabel = label.trim()
                    val cleanTag = tag.trim()
                    if (cleanLabel.isNotEmpty() && cleanTag.isNotEmpty()) {
                        onConfirm(category.trim().ifBlank { "Custom" }, cleanLabel, cleanTag)
                    }
                },
                enabled = label.isNotBlank() && tag.isNotBlank(),
            ) {
                Text("சேர்")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("ரத்து")
            }
        },
    )
}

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Refresh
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.shifthackz.aisdv1.core.mvi.MviComponent
import com.shifthackz.aisdv1.core.navigation.LaunchSource
import com.shifthackz.aisdv1.core.navigation.RootAppRouter
import com.shifthackz.aisdv1.domain.entity.LocalAiModel
import com.shifthackz.aisdv1.domain.entity.ModelDownloadRequest
import com.shifthackz.aisdv1.domain.entity.ServerSource
import com.shifthackz.aisdv1.domain.feature.work.ModelDownloadManager
import com.shifthackz.aisdv1.domain.usecase.downloadable.DeleteModelUseCase
import com.shifthackz.aisdv1.domain.usecase.downloadable.GetLocalOnnxModelsUseCase
import com.shifthackz.aisdv1.domain.usecase.downloadable.ObserveLocalOnnxModelsUseCase
import com.shifthackz.aisdv1.domain.usecase.settings.ConnectToLocalDiffusionUseCase
import com.shifthackz.aisdv1.presentation.components.widget.card.GlassPrismCard
import com.shifthackz.aisdv1.presentation.components.widget.card.GlassPrismPill
import com.shifthackz.aisdv1.presentation.components.widget.navigation.PlatformBackHandler
import com.shifthackz.aisdv1.presentation.generation.img2img.ImageToImageIntent
import com.shifthackz.aisdv1.presentation.generation.img2img.ImageToImageViewModel
import com.shifthackz.aisdv1.presentation.generation.txt2img.TextToImageIntent
import com.shifthackz.aisdv1.presentation.generation.txt2img.TextToImageViewModel
import com.shifthackz.aisdv1.presentation.generation.widget.input.GenerationAspectRatio
import com.shifthackz.aisdv1.presentation.settings.SettingsIntent
import com.shifthackz.aisdv1.presentation.settings.SettingsScreenContent
import com.shifthackz.aisdv1.presentation.settings.SettingsViewModel
import com.shifthackz.aisdv1.presentation.settings.platform.rememberSettingsPlatformActions
import kotlinx.coroutines.launch
import org.koin.core.parameter.parametersOf
import org.koin.mp.KoinPlatform.getKoin
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SimpleSettingsScreen(
    router: RootAppRouter,
    textToImageViewModel: TextToImageViewModel,
    imageToImageViewModel: ImageToImageViewModel,
    observeLocalOnnxModelsUseCase: ObserveLocalOnnxModelsUseCase,
    getLocalOnnxModelsUseCase: GetLocalOnnxModelsUseCase,
    connectToLocalDiffusionUseCase: ConnectToLocalDiffusionUseCase,
    deleteModelUseCase: DeleteModelUseCase,
    modelDownloadManager: ModelDownloadManager,
    modifier: Modifier = Modifier,
) {
    val koin = remember { getKoin() }
    val platformActions = rememberSettingsPlatformActions()
    val settingsViewModel = remember(koin, router, platformActions) {
        koin.get<SettingsViewModel> { parametersOf(router, platformActions) }
    }
    val scope = rememberCoroutineScope()

    var showFullSdaiSettings by rememberSaveable { mutableStateOf(false) }
    var isRefreshingCatalog by remember { mutableStateOf(false) }
    var catalogError by remember { mutableStateOf<String?>(null) }

    val observedOnnxModels by observeLocalOnnxModelsUseCase().collectAsState(initial = emptyList())
    val downloadBatches by modelDownloadManager.batches.collectAsState(initial = emptyList())

    fun refreshOnnxCatalog() {
        scope.launch {
            isRefreshingCatalog = true
            catalogError = null
            runCatching {
                getLocalOnnxModelsUseCase()
            }.onFailure { err ->
                catalogError = err.message ?: "இணையம் (Internet) சரிபார்க்கவும்"
            }
            isRefreshingCatalog = false
        }
    }

    LaunchedEffect(Unit) {
        refreshOnnxCatalog()
    }

    PlatformBackHandler(
        isEnabled = showFullSdaiSettings,
        onBack = { showFullSdaiSettings = false },
    )

    MviComponent(viewModel = settingsViewModel) { settingsState, processSettings ->
        if (showFullSdaiSettings) {
            Column(modifier = modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    GlassPrismPill(
                        label = "← Simple Settings",
                        selected = true,
                        onClick = { showFullSdaiSettings = false },
                    )
                }
                SettingsScreenContent(
                    modifier = Modifier.weight(1f),
                    state = settingsState,
                    platformActions = platformActions,
                    processIntent = processSettings,
                )
            }
            return@MviComponent
        }

        MviComponent(viewModel = textToImageViewModel) { txtState, processTxt ->
            val processImg = { intent: ImageToImageIntent -> imageToImageViewModel.processIntent(intent) }
            val activeBatch = downloadBatches.firstOrNull { it.type == LocalAiModel.Type.ONNX }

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
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = { router.navigateBack() },
                            modifier = Modifier.testTag("settings_back_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back to Studio",
                                tint = Color.White,
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Settings & Offline Models",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            )
                            Text(
                                text = "Engine: ${settingsState.serverSource.name}",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFEFE5FA),
                            )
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
                    // 1. Offline ONNX Auto-Downloader
                    GlassPrismCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "1. ONNX Models (Auto Download)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                )
                                Text(
                                    text = "1-Tap Download செய்து இணையம் இன்றி Photo உருவாக்கலாம்",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFE0D4EE),
                                )
                            }
                            IconButton(
                                onClick = { refreshOnnxCatalog() },
                                enabled = !isRefreshingCatalog,
                            ) {
                                if (isRefreshingCatalog) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = Color.White,
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = "Refresh models",
                                        tint = Color.White,
                                    )
                                }
                            }
                        }

                        if (activeBatch?.isRunning == true) {
                            Spacer(Modifier.height(8.dp))
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.White.copy(alpha = 0.10f))
                                    .padding(10.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Downloading ${activeBatch.modelName ?: "ONNX Model"} (${activeBatch.totalProgress}%)",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color(0xFFFFD180),
                                    )
                                    Text(
                                        text = "Cancel",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(0xFFFF8A80),
                                        modifier = Modifier.clickable {
                                            scope.launch {
                                                modelDownloadManager.cancel(
                                                    type = LocalAiModel.Type.ONNX,
                                                    modelId = activeBatch.modelId,
                                                )
                                            }
                                        },
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { (activeBatch.totalProgress / 100f).coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth(),
                                    color = Color(0xFFFFC599),
                                )
                            }
                        }

                        catalogError?.let { err ->
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = err,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFFF8A80),
                            )
                        }

                        Spacer(Modifier.height(8.dp))

                        val displayModels = observedOnnxModels.filter { it.id != LocalAiModel.CustomOnnx.id }
                        if (displayModels.isEmpty()) {
                            Text(
                                text = if (isRefreshingCatalog) {
                                    "Models பட்டியல் ஏற்றப்படுகிறது..."
                                } else {
                                    "Model பட்டியல் பெற இணையம் (Internet) ON செய்து Refresh தட்டவும்."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFEFE5FA),
                            )
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                displayModels.forEach { model ->
                                    val isDownloadingThis =
                                        activeBatch?.isRunning == true && activeBatch.modelId == model.id
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(
                                                if (model.selected) {
                                                    Color(0xFF69F0AE).copy(alpha = 0.14f)
                                                } else {
                                                    Color.White.copy(alpha = 0.08f)
                                                },
                                            )
                                            .border(
                                                1.dp,
                                                if (model.selected) {
                                                    Color(0xFF69F0AE).copy(alpha = 0.5f)
                                                } else {
                                                    Color.White.copy(alpha = 0.2f)
                                                },
                                                RoundedCornerShape(14.dp),
                                            )
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = model.name,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color.White,
                                            )
                                            Text(
                                                text = "${model.size} • ${if (model.downloaded) "Downloaded" else "Online Mirror"}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color(0xFFE0D4EE),
                                            )
                                        }
                                        when {
                                            model.downloaded && model.selected -> {
                                                Icon(
                                                    imageVector = Icons.Rounded.CheckCircle,
                                                    contentDescription = "Selected",
                                                    tint = Color(0xFF69F0AE),
                                                    modifier = Modifier.size(22.dp),
                                                )
                                                Spacer(Modifier.width(6.dp))
                                                IconButton(
                                                    onClick = {
                                                        scope.launch { deleteModelUseCase(model.id) }
                                                    },
                                                    modifier = Modifier.size(32.dp),
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Delete,
                                                        contentDescription = "Delete model",
                                                        tint = Color(0xFFFF8A80),
                                                        modifier = Modifier.size(18.dp),
                                                    )
                                                }
                                            }
                                            model.downloaded -> {
                                                GlassPrismPill(
                                                    label = "Select",
                                                    selected = true,
                                                    onClick = {
                                                        scope.launch {
                                                            connectToLocalDiffusionUseCase(model.id, "")
                                                        }
                                                    },
                                                )
                                            }
                                            isDownloadingThis -> {
                                                Text(
                                                    text = "${activeBatch?.totalProgress ?: 0}%",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = Color(0xFFFFD180),
                                                )
                                            }
                                            else -> {
                                                val url = model.sources.firstOrNull()
                                                if (url != null) {
                                                    GlassPrismPill(
                                                        label = "Download",
                                                        selected = false,
                                                        accentColor = Color(0xFFFFB74D),
                                                        onClick = {
                                                            scope.launch {
                                                                modelDownloadManager.start(
                                                                    ModelDownloadRequest(
                                                                        type = LocalAiModel.Type.ONNX,
                                                                        modelId = model.id,
                                                                        sourceUrl = url,
                                                                    ),
                                                                )
                                                            }
                                                        },
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = { router.navigateToServerSetup(LaunchSource.SETTINGS) },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            modifier = Modifier.fillMaxWidth().testTag("all_providers_setup_button"),
                        ) {
                            Text("All Providers (MNN / MediaPipe / SDXL / Cloud)")
                        }
                    }

                    // 2. Output Size, Steps, CFG, Seed
                    GlassPrismCard {
                        Text(
                            text = "2. Image Size & Quality",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Aspect Ratio (${txtState.width} × ${txtState.height})",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFE0D4EE),
                        )
                        Spacer(Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            GenerationAspectRatio.entries.forEach { ratio ->
                                GlassPrismPill(
                                    label = ratio.displayName,
                                    selected = false,
                                    onClick = {
                                        processTxt(TextToImageIntent.ApplyAspectRatio(ratio))
                                        processImg(ImageToImageIntent.ApplyAspectRatio(ratio))
                                    },
                                )
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "Steps: ${txtState.samplingSteps} (20-28 Realistic)",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                        )
                        Slider(
                            value = txtState.samplingSteps.toFloat().coerceIn(8f, 40f),
                            onValueChange = { value ->
                                val steps = value.roundToInt()
                                processTxt(TextToImageIntent.UpdateSamplingSteps(steps))
                                processImg(ImageToImageIntent.UpdateSamplingSteps(steps))
                            },
                            valueRange = 8f..40f,
                        )

                        Spacer(Modifier.height(6.dp))
                        val cfgText = ((txtState.cfgScale * 10f).roundToInt() / 10f).toString()
                        Text(
                            text = "Guidance (CFG): $cfgText",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                        )
                        Slider(
                            value = txtState.cfgScale.coerceIn(1f, 15f),
                            onValueChange = { value ->
                                val rounded = (value * 2f).roundToInt() / 2f
                                processTxt(TextToImageIntent.UpdateCfgScale(rounded))
                                processImg(ImageToImageIntent.UpdateCfgScale(rounded))
                            },
                            valueRange = 1f..15f,
                        )

                        Spacer(Modifier.height(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedTextField(
                                value = txtState.seed,
                                onValueChange = { seed ->
                                    processTxt(TextToImageIntent.UpdateSeed(seed))
                                    processImg(ImageToImageIntent.UpdateSeed(seed))
                                },
                                label = { Text("Seed (காலி = Random)") },
                                singleLine = true,
                                colors = fieldColors,
                                modifier = Modifier.weight(1f),
                            )
                            GlassPrismPill(
                                label = "Random",
                                selected = txtState.seed.isBlank(),
                                onClick = {
                                    processTxt(TextToImageIntent.UpdateSeed(""))
                                    processImg(ImageToImageIntent.UpdateSeed(""))
                                },
                            )
                        }
                    }

                    // 3. Offline Preferences
                    GlassPrismCard {
                        Text(
                            text = "3. Device & Auto-Save Options",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                        )
                        Spacer(Modifier.height(6.dp))

                        if (settingsState.showLocalMicrosoftONNXUseNNAPI) {
                            SettingSwitchRow(
                                title = "Use NNAPI Hardware Acceleration",
                                subtitle = "சில போன்களில் வேகமாக வேலை செய்யும்",
                                checked = settingsState.localUseNNAPI,
                                onCheckedChange = { processSettings(SettingsIntent.UpdateFlag.NNAPI(it)) },
                            )
                        }

                        SettingSwitchRow(
                            title = "Auto-Save Generated Photos",
                            subtitle = "உருவாக்கியதும் Gallery-ல் தானாக சேமிக்கும்",
                            checked = settingsState.autoSaveAiResults,
                            onCheckedChange = { processSettings(SettingsIntent.UpdateFlag.AutoSaveResult(it)) },
                        )

                        SettingSwitchRow(
                            title = "Save to Phone Gallery (MediaStore)",
                            subtitle = "போன் Photos ஆப்பில் தெரியும்",
                            checked = settingsState.saveToMediaStore,
                            onCheckedChange = { processSettings(SettingsIntent.UpdateFlag.SaveToMediaStore(it)) },
                        )

                        SettingSwitchRow(
                            title = "Show Live CPU/RAM Usage",
                            subtitle = "உருவாக்கும்போது வேகமும் RAM அளவும் காட்டும்",
                            checked = settingsState.shouldShowPerformanceOverlay,
                            onCheckedChange = {
                                processSettings(SettingsIntent.UpdateFlag.PerformanceOverlay(it))
                            },
                        )
                    }

                    // 4. Shortcuts & Full SDAI Settings
                    GlassPrismCard(contentPadding = PaddingValues(12.dp)) {
                        Text(
                            text = "4. Shortcuts & Advanced SDAI",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            GlassPrismPill(
                                label = "Gallery",
                                selected = false,
                                onClick = { router.navigateToGallery() },
                                modifier = Modifier.weight(1f),
                            )
                            GlassPrismPill(
                                label = "History",
                                selected = false,
                                onClick = { router.navigateToHistory() },
                                modifier = Modifier.weight(1f),
                            )
                            GlassPrismPill(
                                label = "Upscaler",
                                selected = false,
                                onClick = { router.navigateToUpscaler() },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = { showFullSdaiSettings = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White.copy(alpha = 0.16f),
                                contentColor = Color.White,
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("full_sdai_settings_button"),
                        ) {
                            Text("Full SDAI Advanced Settings திற")
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = Color.White,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFE0D4EE),
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}

package com.shifthackz.aisdv1.presentation.components.widget.image

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import com.shifthackz.aisdv1.presentation.components.generated.resources.Res
import com.shifthackz.aisdv1.presentation.components.generated.resources.bg_studio_butterfly
import com.shifthackz.aisdv1.presentation.components.generated.resources.sdai_logo
import org.jetbrains.compose.resources.painterResource

/**
 * Returns the shared SDAI logo without exporting generated resource accessors.
 *
 * @author Dmitriy Moroz
 */
@Composable
fun sdaiLogoPainter(): Painter = painterResource(Res.drawable.sdai_logo)

/**
 * Returns the ultra-premium butterfly sunset meadow background image for the glassmorphic UI.
 */
@Composable
fun studioBackgroundPainter(): Painter = painterResource(Res.drawable.bg_studio_butterfly)

package com.example.android_dialog.ui.dialog

import android.app.Activity
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.view.View
import android.view.WindowManager
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat
import com.example.android_dialog.R
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** Solid near-black so the label stays readable. Shape and stroke follow the original panel. */
private val PanelFill = Color(0xFF1B1B1F)
private val PanelStroke = Color.White
private val PanelCorner = 30.dp
private val PanelMaxSize = 300.dp
private val PanelMargin = 30.dp
private val PanelPadding = 20.dp
private val PanelBorder = 2.dp

/** Matches [android.view.animation.DecelerateInterpolator] with factor 1. */
private val DecelerateEasing = Easing { fraction ->
    val remaining = 1f - fraction
    1f - remaining * remaining
}

/** Matches [android.view.animation.AccelerateInterpolator] with factor 1. */
private val AccelerateEasing = Easing { fraction ->
    fraction * fraction
}

@Composable
fun FadeAnimDialog(
    visible: Boolean,
    onDismissed: () -> Unit,
    onEvent: (FadeDialogEvent) -> Unit,
    content: @Composable () -> Unit = { OperatePanel() },
) {
    var entered by rememberSaveable { mutableStateOf(false) }
    val controller = remember {
        FadeDialogController().also { created ->
            if (visible && entered) created.restoreShown()
        }
    }
    val alpha = remember {
        Animatable(if (controller.phase == DialogPhase.Shown) 1f else 0f)
    }
    val scope = rememberCoroutineScope()
    val currentOnEvent by rememberUpdatedState(onEvent)
    val currentOnDismissed by rememberUpdatedState(onDismissed)
    var motionTicket by remember { mutableIntStateOf(0) }
    var motionJob by remember { mutableStateOf<Job?>(null) }

    fun animateAlpha(target: Float, durationMillis: Int, easing: Easing, onReached: () -> Unit) {
        val ticket = motionTicket + 1
        motionTicket = ticket
        motionJob?.cancel()
        motionJob = scope.launch {
            alpha.animateTo(target, tween(durationMillis = durationMillis, easing = easing))
            if (ticket == motionTicket) onReached()
        }
    }

    fun startEnter() {
        if (!controller.beginEnter()) return
        currentOnEvent(FadeDialogEvent.EnterStart)
        val ticket = motionTicket + 1
        motionTicket = ticket
        motionJob?.cancel()
        motionJob = scope.launch {
            alpha.snapTo(0f)
            alpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = DialogMotion.FADE_DURATION_MILLIS,
                    easing = DecelerateEasing,
                ),
            )
            if (ticket != motionTicket) return@launch
            if (controller.onEnterFinished()) {
                entered = true
                currentOnEvent(FadeDialogEvent.EnterEnd)
            }
        }
    }

    fun startExit() {
        if (!controller.requestDismiss()) return
        currentOnEvent(FadeDialogEvent.ExitStart)
        animateAlpha(
            target = 0f,
            durationMillis = DialogMotion.FADE_DURATION_MILLIS,
            easing = AccelerateEasing,
        ) {
            if (!controller.onExitFinished()) return@animateAlpha
            entered = false
            currentOnEvent(FadeDialogEvent.ExitEnd)
            currentOnDismissed()
        }
    }

    LaunchedEffect(visible) {
        if (!visible || controller.phase != DialogPhase.Hidden) return@LaunchedEffect
        if (entered) {
            controller.restoreShown()
            alpha.snapTo(1f)
        } else {
            startEnter()
        }
    }

    if (controller.phase == DialogPhase.Hidden) return

    Dialog(
        onDismissRequest = { startExit() },
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        val view = LocalView.current
        SideEffect { configureFadeDialogWindow(view) }

        PredictiveBackHandler(
            enabled = controller.phase == DialogPhase.Entering ||
                controller.phase == DialogPhase.Shown,
        ) { progress ->
            motionJob?.cancel()
            motionTicket += 1
            alpha.snapTo(1f)
            try {
                progress.collect { backEvent ->
                    alpha.snapTo((1f - backEvent.progress).coerceIn(0f, 1f))
                }
                startExit()
            } catch (cancelled: CancellationException) {
                animateAlpha(target = 1f, durationMillis = 150, easing = DecelerateEasing) {
                    if (controller.onEnterFinished()) {
                        entered = true
                        currentOnEvent(FadeDialogEvent.EnterEnd)
                    }
                }
                throw cancelled
            }
        }

        val scrimDescription = stringResource(R.string.dialog_scrim)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { this.alpha = alpha.value }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { startExit() },
                )
                .semantics { contentDescription = scrimDescription }
                .windowInsetsPadding(WindowInsets.safeDrawing),
            contentAlignment = Alignment.Center,
        ) {
            content()
        }
    }
}

@Composable
fun OperatePanel(modifier: Modifier = Modifier) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(PanelMargin),
        contentAlignment = Alignment.Center,
    ) {
        val side = minOf(PanelMaxSize, maxWidth, maxHeight)
        val shape = RoundedCornerShape(PanelCorner)
        Column(
            modifier = Modifier
                .size(side)
                .background(PanelFill, shape)
                .border(PanelBorder, PanelStroke, shape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                )
                .padding(PanelPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = stringResource(R.string.panel_title),
                color = Color.White,
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.panel_hint),
                color = Color.White.copy(alpha = 0.85f),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
        }
    }
}

private fun configureFadeDialogWindow(view: View) {
    val window = (view as? DialogWindowProvider)?.window
        ?: (view.parent as? DialogWindowProvider)?.window
        ?: return
    WindowCompat.setDecorFitsSystemWindows(window, false)
    window.setBackgroundDrawable(ColorDrawable(android.graphics.Color.TRANSPARENT))
    window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
    window.setDimAmount(0f)
    window.setWindowAnimations(0)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        @Suppress("DEPRECATION")
        window.isNavigationBarContrastEnforced = false
        @Suppress("DEPRECATION")
        window.isStatusBarContrastEnforced = false
    }
    @Suppress("DEPRECATION")
    window.statusBarColor = android.graphics.Color.TRANSPARENT
    @Suppress("DEPRECATION")
    window.navigationBarColor = android.graphics.Color.TRANSPARENT

    val activityWindow = (view.context as? Activity)?.window ?: return
    val activityController = WindowCompat.getInsetsController(activityWindow, activityWindow.decorView)
    val dialogController = WindowCompat.getInsetsController(window, view)
    dialogController.isAppearanceLightStatusBars = activityController.isAppearanceLightStatusBars
    dialogController.isAppearanceLightNavigationBars = activityController.isAppearanceLightNavigationBars
}

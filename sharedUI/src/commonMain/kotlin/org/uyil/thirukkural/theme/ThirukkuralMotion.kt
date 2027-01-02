package org.uyil.thirukkural.theme

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import org.uyil.thirukkural.motion.Motion

private const val HIDDEN_SCALE = 0.95f

/** How an element appears. */
internal val enterTransition: EnterTransition = fadeIn(Motion.Enter.toSpec()) + scaleIn(Motion.Enter.toSpec(), initialScale = HIDDEN_SCALE)

/** How an element leaves. */
internal val exitTransition: ExitTransition = fadeOut(Motion.Exit.toSpec()) + scaleOut(Motion.Exit.toSpec(), targetScale = HIDDEN_SCALE)

/** Returns the animation for a value that changes, such as a color. */
internal fun <T> Motion.toSpec(): TweenSpec<T> = tween(duration, easing = CubicBezierEasing(a = x1.toFloat(), b = y1.toFloat(), c = x2.toFloat(), d = y2.toFloat()))

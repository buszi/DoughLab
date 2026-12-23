package io.buszi.kitchenlab.core.ai.tagging

/**
 * Limits found by trying the AI with real recipes. From [FITS] it is nearly always right. Between them it is often wrong about
 * built-in tags, but it missed some of the user's own that did fit.
 */
object TagLikelihood {
    const val FITS = 0.8f
    const val MAYBE = 0.5f
}

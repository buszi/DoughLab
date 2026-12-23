package io.buszi.kitchenlab.core.ai.tagging

/** Limits found by trying the AI with real recipes: from [FITS] it added no tag wrongly, and it missed none above [MAYBE]. */
object TagLikelihood {
    const val FITS = 0.8f
    const val MAYBE = 0.5f
}

package io.buszi.doughlab.core.math.dough

import io.buszi.doughlab.core.math.yeast.FermentationProfile

/** The changes every calculator offers. [C] is the implementing class. */
interface EditableDoughConfig<C : EditableDoughConfig<C>> : DoughConfig {
    fun withFermentation(fermentation: FermentationProfile): C

    /** @param percent null to estimate the yeast again. */
    fun withYeastPercent(percent: Double?): C
}

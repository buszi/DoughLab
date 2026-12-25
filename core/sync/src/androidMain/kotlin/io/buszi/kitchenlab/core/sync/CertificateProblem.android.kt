package io.buszi.kitchenlab.core.sync

import java.security.cert.CertificateException
import javax.net.ssl.SSLPeerUnverifiedException

internal actual fun Throwable.isCertificateProblem(): Boolean =
    generateSequence(this) { it.cause }.take(10).any { it is CertificateException || it is SSLPeerUnverifiedException }

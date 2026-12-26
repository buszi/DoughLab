package io.buszi.kitchenlab.server.backup

data class DailyCopyResult(val name: String, val copiedPhotos: Int, val deletedCopies: Int, val deletedPhotos: Int)

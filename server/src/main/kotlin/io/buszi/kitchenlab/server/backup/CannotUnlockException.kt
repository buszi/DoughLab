package io.buszi.kitchenlab.server.backup

import java.io.File
import java.io.IOException

class CannotUnlockException(file: File, cause: Throwable) :
    IOException("Can't open ${file.name}: it was made with another KITCHENLAB_BACKUP_KEY or is damaged", cause)

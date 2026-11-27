package vku.recruitment.extension

import android.content.Context
import android.content.Intent
import vku.recruitment.data.local.CachedFile

/** Opens [file] in another app, letting the user pick which one. */
fun Context.openFile(file: CachedFile, chooserTitle: String) {
    val view = Intent(Intent.ACTION_VIEW)
        .setDataAndType(file.uri, file.mimeType)
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    startActivity(Intent.createChooser(view, chooserTitle))
}

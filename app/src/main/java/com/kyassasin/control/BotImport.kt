package com.kyassasin.control
import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import java.io.File
object BotImport {
    fun copyTreeIntoApp(context: Context, tree: Uri) {
        val id=DocumentsContract.getTreeDocumentId(tree)
        val root=DocumentsContract.buildDocumentUriUsingTree(tree,id)
        val name=id.substringAfterLast(':').substringAfterLast('/').ifBlank { "imported-bot" }
        copy(context,tree,root,File(context.filesDir,"bots/$name"))
    }
    private fun copy(context: Context, tree: Uri, dir: Uri, target: File) {
        target.mkdirs()
        val children=DocumentsContract.buildChildDocumentsUriUsingTree(tree,DocumentsContract.getDocumentId(dir))
        context.contentResolver.query(children,arrayOf(DocumentsContract.Document.COLUMN_DOCUMENT_ID,DocumentsContract.Document.COLUMN_DISPLAY_NAME,DocumentsContract.Document.COLUMN_MIME_TYPE),null,null,null)?.use { c ->
            while(c.moveToNext()) {
                val child=DocumentsContract.buildDocumentUriUsingTree(tree,c.getString(0))
                val out=File(target,c.getString(1))
                if(c.getString(2)==DocumentsContract.Document.MIME_TYPE_DIR) copy(context,tree,child,out)
                else context.contentResolver.openInputStream(child)?.use { input -> out.outputStream().use(input::copyTo) }
            }
        }
    }
}

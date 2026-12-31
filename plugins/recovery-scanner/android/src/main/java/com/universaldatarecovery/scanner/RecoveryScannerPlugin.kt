
package com.universaldatarecovery.scanner

import android.provider.MediaStore
import android.os.Build
import com.getcapacitor.*
import com.getcapacitor.annotation.CapacitorPlugin
import org.json.JSONArray
import org.json.JSONObject

@CapacitorPlugin(name = "RecoveryScanner")
class RecoveryScannerPlugin : Plugin() {

    @PluginMethod
    fun scanFiles(call: PluginCall) {
        val type = call.getString("type", "all") ?: "all"

        val files = JSONArray()
        val resolver = context.contentResolver

        val collections = when (type) {
            "image" -> listOf(MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            "video" -> listOf(MediaStore.Video.Media.EXTERNAL_CONTENT_URI)
            "audio" -> listOf(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI)
            else -> listOf(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
            )
        }

        val projection = arrayOf(
            MediaStore.MediaColumns._ID,
            MediaStore.MediaColumns.DISPLAY_NAME,
            MediaStore.MediaColumns.MIME_TYPE,
            MediaStore.MediaColumns.SIZE,
            MediaStore.MediaColumns.DATE_MODIFIED
        )

        try {
            for (collection in collections) {
                resolver.query(
                    collection,
                    projection,
                    null,
                    null,
                    "${MediaStore.MediaColumns.DATE_MODIFIED} DESC"
                )?.use { cursor ->

                    val idIndex = cursor.getColumnIndexOrThrow(
                        MediaStore.MediaColumns._ID
                    )
                    val nameIndex = cursor.getColumnIndexOrThrow(
                        MediaStore.MediaColumns.DISPLAY_NAME
                    )
                    val mimeIndex = cursor.getColumnIndexOrThrow(
                        MediaStore.MediaColumns.MIME_TYPE
                    )
                    val sizeIndex = cursor.getColumnIndexOrThrow(
                        MediaStore.MediaColumns.SIZE
                    )
                    val dateIndex = cursor.getColumnIndexOrThrow(
                        MediaStore.MediaColumns.DATE_MODIFIED
                    )

                    while (cursor.moveToNext()) {
                        val id = cursor.getLong(idIndex)
                        val name = cursor.getString(nameIndex) ?: "Unknown"
                        val mime = cursor.getString(mimeIndex) ?: ""
                        val size = cursor.getLong(sizeIndex)
                        val date = cursor.getLong(dateIndex)

                        val uri = android.content.ContentUris.withAppendedId(
                            collection, id
                        )

                        val item = JSONObject()
                        item.put("name", name)
                        item.put("uri", uri.toString())
                        item.put("mimeType", mime)
                        item.put("size", size)
                        item.put("dateModified", date)
                        item.put("isTrashed", false)

                        files.put(item)
                    }
                }
            }

            val result = JSObject()
            result.put("files", files)
            result.put("total", files.length())

            call.resolve(result)

        } catch (e: Exception) {
            call.reject("Scan failed: ${e.message}")
        }
    }
}

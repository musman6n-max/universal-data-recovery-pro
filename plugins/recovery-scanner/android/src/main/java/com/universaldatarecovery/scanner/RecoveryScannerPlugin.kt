package com.universaldatarecovery.scanner

import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.content.ContentUris
import android.Manifest
import com.getcapacitor.*
import com.getcapacitor.annotation.CapacitorPlugin
import com.getcapacitor.annotation.Permission
import com.getcapacitor.annotation.PermissionCallback
import org.json.JSONArray
import org.json.JSONObject
import android.app.Activity
import android.content.Intent
import com.getcapacitor.ActivityResult
import com.getcapacitor.annotation.ActivityCallback

@CapacitorPlugin(
name = "RecoveryScanner",
permissions = [
Permission(
alias = "images",
strings = [
Manifest.permission.READ_MEDIA_IMAGES,
Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED,
Manifest.permission.READ_EXTERNAL_STORAGE
]
),
Permission(
alias = "videos",
strings = [
Manifest.permission.READ_MEDIA_VIDEO,
Manifest.permission.READ_EXTERNAL_STORAGE
]
),
Permission(
alias = "audio",
strings = [
Manifest.permission.READ_MEDIA_AUDIO,
Manifest.permission.READ_EXTERNAL_STORAGE
]
)
]
)
class RecoveryScannerPlugin : Plugin() {
@PluginMethod
fun chooseFolder(call: PluginCall) {
    val intent = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE)
    startActivityForResult(call, intent, "folderPicked")
}

@ActivityCallback
private fun folderPicked(call: PluginCall, result: ActivityResult) {
    if (call == null) return

    if (result.resultCode == Activity.RESULT_OK) {
        val uri = result.data?.data

        if (uri == null) {
            call.reject("No folder selected")
            return
        }

        try {
            val flags = result.data?.flags ?: 0

val permissionFlags = flags and (
    Intent.FLAG_GRANT_READ_URI_PERMISSION or
    Intent.FLAG_GRANT_WRITE_URI_PERMISSION
)

if (permissionFlags == 0) {
    call.reject("Folder permission not granted")
    return
}

context.contentResolver.takePersistableUriPermission(
    uri,
    permissionFlags
)

            context.contentResolver.takePersistableUriPermission(
                uri,
                flags and (
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or
                    Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
            )

            val response = JSObject()
            response.put("uri", uri.toString())
            response.put("name", uri.lastPathSegment ?: "Selected Folder")

            call.resolve(response)
        } catch (e: Exception) {
            call.reject("Folder permission failed: ${e.message}")
        }
    } else {
        call.reject("Folder selection cancelled")
    }
}
@PluginMethod  
fun scanFiles(call: PluginCall) {  
    val type = call.getString("type", "all") ?: "all"  

    val aliases = when (type) {  
        "image" -> arrayOf("images")  
        "video" -> arrayOf("videos")  
        "audio" -> arrayOf("audio")  
        else -> arrayOf("images", "videos", "audio")  
    }  

    requestPermissionForAliases(  
        aliases,  
        call,  
        "permissionsCallback"  
    )  
}  

@PermissionCallback  
private fun permissionsCallback(call: PluginCall) {  
    val type = call.getString("type", "all") ?: "all"  

    val aliases = when (type) {  
        "image" -> arrayOf("images")  
        "video" -> arrayOf("videos")  
        "audio" -> arrayOf("audio")  
        else -> arrayOf("images", "videos", "audio")  
    }  

    for (alias in aliases) {  
        if (getPermissionState(alias) != PermissionState.GRANTED) {  
            call.reject("Permission not granted: $alias")  
            return  
        }  
    }  

    scanMedia(call, type)  
}  

private fun scanMedia(call: PluginCall, type: String) {  

    val files = JSONArray()  
    val resolver = context.contentResolver  

    val collections = when (type) {  
        "image" -> listOf(  
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI  
        )  
        "video" -> listOf(  
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI  
        )  
        "audio" -> listOf(  
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI  
        )  
        else -> listOf(  
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,  
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI,  
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI  
        )  
    }  

    val projection = mutableListOf(  
        MediaStore.MediaColumns._ID,  
        MediaStore.MediaColumns.DISPLAY_NAME,  
        MediaStore.MediaColumns.MIME_TYPE,  
        MediaStore.MediaColumns.SIZE,  
        MediaStore.MediaColumns.DATE_MODIFIED  
    )  

    if (Build.VERSION.SDK_INT >= 30) {  
        projection.add(MediaStore.MediaColumns.IS_TRASHED)  
    }  

    try {  
        for (collection in collections) {  

            val cursor = if (Build.VERSION.SDK_INT >= 30) {  
                val args = Bundle().apply {  
                    putInt(  
                        MediaStore.QUERY_ARG_MATCH_TRASHED,  
                        MediaStore.MATCH_INCLUDE  
                    )  
                }  

                resolver.query(  
                    collection,  
                    projection.toTypedArray(),  
                    args,  
                    null  
                )  
            } else {  
                resolver.query(  
                    collection,  
                    projection.toTypedArray(),  
                    null,  
                    null,  
                    "${MediaStore.MediaColumns.DATE_MODIFIED} DESC"  
                )  
            }  

            cursor?.use {  

                while (it.moveToNext()) {  

                    val id = it.getLong(  
                        it.getColumnIndexOrThrow(  
                            MediaStore.MediaColumns._ID  
                        )  
                    )  

                    val name = it.getString(  
                        it.getColumnIndexOrThrow(  
                            MediaStore.MediaColumns.DISPLAY_NAME  
                        )  
                    ) ?: "Unknown"  

                    val mime = it.getString(  
                        it.getColumnIndexOrThrow(  
                            MediaStore.MediaColumns.MIME_TYPE  
                        )  
                    ) ?: ""  

                    val size = it.getLong(  
                        it.getColumnIndexOrThrow(  
                            MediaStore.MediaColumns.SIZE  
                        )  
                    )  

                    val date = it.getLong(  
                        it.getColumnIndexOrThrow(  
                            MediaStore.MediaColumns.DATE_MODIFIED  
                        )  
                    )  

                    val trashed = if (Build.VERSION.SDK_INT >= 30) {  
                        it.getInt(  
                            it.getColumnIndexOrThrow(  
                                MediaStore.MediaColumns.IS_TRASHED  
                            )  
                        ) == 1  
                    } else {  
                        false  
                    }  

                    val uri = ContentUris.withAppendedId(  
                        collection,  
                        id  
                    )  

                    val item = JSONObject().apply {  
                        put("name", name)  
                        put("uri", uri.toString())  
                        put("mimeType", mime)  
                        put("size", size)  
                        put("dateModified", date)  
                        put("isTrashed", trashed)  
                    }  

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

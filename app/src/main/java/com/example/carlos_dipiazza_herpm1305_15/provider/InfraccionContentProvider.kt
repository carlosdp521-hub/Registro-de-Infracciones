package com.example.carlos_dipiazza_herpm1305_15.provider

import android.content.ContentProvider
import android.content.ContentUris
import android.content.ContentValues
import android.database.Cursor
import android.net.Uri
import com.example.carlos_dipiazza_herpm1305_15.data.DatabaseHelper

class InfraccionContentProvider : ContentProvider() {
    private lateinit var helper: DatabaseHelper

    override fun onCreate(): Boolean {
        val appContext = context ?: return false
        helper = DatabaseHelper(appContext)
        return true
    }

    override fun query(
        uri: Uri, projection: Array<String>?, selection: String?,
        selectionArgs: Array<String>?, sortOrder: String?
    ): Cursor = helper.readableDatabase.query(
        DatabaseHelper.TABLE_INFRACCIONES, projection, selection, selectionArgs,
        null, null, sortOrder ?: "${DatabaseHelper.COL_FOLIO} DESC"
    ).also { cursor ->
        cursor.setNotificationUri(context?.contentResolver, uri)
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri? {
        requireNotNull(values) { "Los valores no pueden ser nulos" }
        val id = helper.writableDatabase.insert(
            DatabaseHelper.TABLE_INFRACCIONES, null, values
        )
        if (id == -1L) return null
        context?.contentResolver?.notifyChange(uri, null)
        return ContentUris.withAppendedId(CONTENT_URI, id)
    }

    override fun update(
        uri: Uri, values: ContentValues?, selection: String?,
        selectionArgs: Array<String>?
    ): Int {
        requireNotNull(values) { "Los valores no pueden ser nulos" }
        val count = helper.writableDatabase.update(
            DatabaseHelper.TABLE_INFRACCIONES, values, selection, selectionArgs
        )
        if (count > 0) context?.contentResolver?.notifyChange(uri, null)
        return count
    }

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<String>?): Int {
        val count = helper.writableDatabase.delete(
            DatabaseHelper.TABLE_INFRACCIONES, selection, selectionArgs
        )
        if (count > 0) context?.contentResolver?.notifyChange(uri, null)
        return count
    }

    override fun getType(uri: Uri): String {
        val item = uri.lastPathSegment?.toLongOrNull() != null
        return if (item) "vnd.android.cursor.item/vnd.com.example.infraccion"
        else "vnd.android.cursor.dir/vnd.com.example.infraccion"
    }

    companion object {
        const val AUTHORITY = "com.example.carlos_dipiazza_herpm1305_15.provider"
        val CONTENT_URI: Uri = Uri.parse(
            "content://$AUTHORITY/${DatabaseHelper.TABLE_INFRACCIONES}"
        )
    }
}

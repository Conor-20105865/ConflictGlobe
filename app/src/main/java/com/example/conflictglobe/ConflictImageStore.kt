package com.example.conflictglobe

import android.content.Context
import com.google.firebase.auth.FirebaseAuth

object ConflictImageStore {

    private const val PREFS = "conflict_images"

    private fun imageKey(id: Long): String? {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
            ?: return null

        return "${uid}_${id}"
    }

    fun save(context: Context, id: Long, imageUri: String?) {
        val key = imageKey(id) ?: return

        val prefs = context.getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE
        )

        val editor = prefs.edit()

        if (imageUri == null) {
            editor.remove(key)
        } else {
            editor.putString(key, imageUri)
        }

        editor.apply()
    }

    fun load(context: Context, id: Long): String? {
        val key = imageKey(id) ?: return null

        return context.getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE
        ).getString(key, null)
    }

    fun delete(context: Context, id: Long) {
        save(context, id, null)
    }
}

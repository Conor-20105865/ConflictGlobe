package com.example.conflictglobe

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
//displays a conflicts full info with edit and delet options
// Screen that displays the details of a specific conflict
class ConflictDetailActivity : AppCompatActivity(), ConflictDetailView {

    // Store the ID of the conflict we want to view
    private var id: Long = -1
    private lateinit var presenter: ConflictDetailPresenter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)
        presenter = ConflictDetailPresenter(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // Get the conflict ID passed in from the previous screen
        id = intent.getLongExtra("id", -1)

        //clicky listener for edit
        findViewById<Button>(R.id.editButton).setOnClickListener {
            startActivity(
                Intent(this, AddEditConflictActivity::class.java)
                    .putExtra("id", id)
            )
        }
        //clicky listener for delete
        findViewById<Button>(R.id.deleteButton).setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle(getString(R.string.delete_dialog_title))
                .setMessage(getString(R.string.delete_dialog_message))
                .setNegativeButton(getString(R.string.cancel), null)
                .setPositiveButton(getString(R.string.delete)) { _, _ ->

                    findViewById<Button>(R.id.deleteButton).isEnabled = false
                    findViewById<Button>(R.id.editButton).isEnabled = false

                    presenter.deleteConflict(id)
                }
                .show()
        }
    }

    override fun onResume() {
        super.onResume()

        val uid = FirebaseAuth.getInstance().currentUser?.uid

        if (uid == null) {
            finish()
            return
        }

        findViewById<Button>(R.id.editButton).isEnabled = false
        findViewById<Button>(R.id.deleteButton).isEnabled = false

        FirestoreConflictStore.load(
            context = applicationContext,
            onSuccess = { conflicts ->
                if (!isFinishing && !isDestroyed &&
                    FirebaseAuth.getInstance().currentUser?.uid == uid
                ) {
                    ConflictStore.conflicts.clear()
                    ConflictStore.conflicts.addAll(conflicts)

                    presenter.loadConflict(
                        id,
                        ConflictStore.conflicts
                    )
                }
            },
            onError = { message ->
                if (!isFinishing && !isDestroyed &&
                    FirebaseAuth.getInstance().currentUser?.uid == uid
                ) {
                    Toast.makeText(
                        this,
                        message,
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        )
    }

    override fun showConflict(conflict: Conflict) {
        findViewById<Button>(R.id.editButton).isEnabled = true
        findViewById<Button>(R.id.deleteButton).isEnabled = true

        title = conflict.name

        val imageView =
            findViewById<ImageView>(R.id.conflictDetailImage)

        imageView.setImageDrawable(null)

        if (conflict.imageUri != null) {
            try {
                imageView.setImageURI(
                    Uri.parse(conflict.imageUri)
                )

                imageView.visibility =
                    if (imageView.drawable != null)
                        View.VISIBLE
                    else
                        View.GONE

            } catch (_: Exception) {
                imageView.visibility = View.GONE
            }
        } else {
            imageView.visibility = View.GONE
        }

        val startDateStr =
            conflict.startDate.ifBlank {
                getString(R.string.not_set)
            }

        val latStr =
            conflict.latitude?.toString() ?: "—"

        val lonStr =
            conflict.longitude?.toString() ?: "—"

        findViewById<TextView>(R.id.detailText).text =
            getString(
                R.string.detail_format,
                conflict.region,
                startDateStr,
                conflict.status,
                conflict.severity,
                latStr,
                lonStr,
                conflict.description
            )
    }

    override fun onConflictNotFound() {
        finish()
    }

    override fun onConflictDeleted() {
        if (isFinishing || isDestroyed) return

        ConflictImageStore.delete(applicationContext, id)
        finish()
    }

    override fun showError(message: String) {
        if (isFinishing || isDestroyed) return

        findViewById<Button>(R.id.deleteButton).isEnabled = true
        findViewById<Button>(R.id.editButton).isEnabled = true

        Toast.makeText(
            this,
            message,
            Toast.LENGTH_LONG
        ).show()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}

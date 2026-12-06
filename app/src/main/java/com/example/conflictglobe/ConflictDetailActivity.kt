package com.example.conflictglobe

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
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

                    presenter.deleteConflict(
                        id,
                        ConflictStore.conflicts
                    ) {
                        ConflictStore.save(this)
                    }
                }
                .show()
        }
    }

    override fun onResume() {
        super.onResume()

        ConflictStore.load(this)

        presenter.loadConflict(
            id,
            ConflictStore.conflicts
        )
    }

    override fun showConflict(conflict: Conflict) {
        title = conflict.name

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
        finish()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}

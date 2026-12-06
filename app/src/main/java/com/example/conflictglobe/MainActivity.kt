package com.example.conflictglobe

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
//displays conflicts and handles search and filter
// main screen to show list of conflicts
class MainActivity : AppCompatActivity(), ConflictListView {

    // adapter for managing recyclerview list
    private lateinit var adapter: ConflictAdapter
    private lateinit var search: EditText
    private lateinit var filter: Spinner
    private lateinit var presenter: ConflictListPresenter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        presenter = ConflictListPresenter(this)

        search = findViewById(R.id.searchInput)
        filter = findViewById(R.id.statusFilter)

        val filterOptions = listOf(
            getString(R.string.all_statuses),
            getString(R.string.status_active),
            getString(R.string.status_ceasefire),
            getString(R.string.status_ended)
        )

        filter.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            filterOptions
        )

        filter.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {

            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                refresh()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
            }
        }

        // setup list adapter
        adapter = ConflictAdapter(ConflictStore.conflicts) { conflict ->
            startActivity(
                Intent(this, ConflictDetailActivity::class.java)
                    .putExtra("id", conflict.id)
            )
        }

        // configure RecyclerView display
        findViewById<RecyclerView>(R.id.conflictList).apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = this@MainActivity.adapter
        }

        // handle text changes in the search input
        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {
            }

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {
                refresh()
            }

            override fun afterTextChanged(s: Editable?) {
            }
        })

        findViewById<View>(R.id.statsButton).setOnClickListener {
            startActivity(
                Intent(
                    this,
                    GlobeStatsActivity::class.java
                )
            )
        }

        findViewById<View>(R.id.addButton).setOnClickListener {
            startActivity(
                Intent(
                    this,
                    AddEditConflictActivity::class.java
                )
            )
        }

        findViewById<View>(R.id.logoutButton).setOnClickListener {
            logout()
        }
    }

    // refresh data when you come back to this screen
    override fun onResume() {
        super.onResume()

        if (FirebaseAuth.getInstance().currentUser == null) {
            logout()
            return
        }

        loadConflicts()
    }

    private fun loadConflicts() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
            ?: return

        ConflictStore.conflicts.clear()
        refresh()

        FirestoreConflictStore.load(
            context = applicationContext,
            onSuccess = { conflicts ->

                if (!isFinishing && !isDestroyed &&
                    FirebaseAuth.getInstance().currentUser?.uid == uid
                ) {
                    ConflictStore.conflicts.clear()
                    ConflictStore.conflicts.addAll(conflicts)

                    refresh()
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

    private fun logout() {
        ConflictStore.conflicts.clear()
        FirebaseAuth.getInstance().signOut()

        val intent = Intent(this, LoginActivity::class.java)

        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(intent)
        finish()
    }

    // filters the conflicts list based on current search text
    private fun refresh() {
        if (!::adapter.isInitialized) return

        val query = search.text.toString()

        val selectedStatus =
            filter.selectedItem?.toString()
                ?: getString(R.string.all_statuses)

        presenter.filterConflicts(
            ConflictStore.conflicts,
            query,
            selectedStatus,
            getString(R.string.all_statuses)
        )
    }

    override fun showConflicts(conflicts: List<Conflict>) {
        adapter.update(conflicts)
    }
}

package com.example.conflictglobe

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.MenuItem
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.navigation.NavigationView
import com.google.firebase.auth.FirebaseAuth
//displays conflicts and handles search and filter
// main screen to show list of conflicts
class MainActivity : AppCompatActivity(), ConflictListView, ExternalConflictView {

    // adapter for managing recyclerview list
    private lateinit var adapter: ConflictAdapter
    private lateinit var search: EditText
    private lateinit var filter: Spinner
    private lateinit var presenter: ConflictListPresenter
    private lateinit var drawerLayout: DrawerLayout
    private lateinit var drawerToggle: ActionBarDrawerToggle
    private lateinit var externalPresenter: ExternalConflictPresenter
    private lateinit var externalAdapter: ExternalConflictAdapter

    private var showingExternal = false
    private var externalLoading = false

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

        findViewById<View>(R.id.addButton).setOnClickListener {
            startActivity(
                Intent(
                    this,
                    AddEditConflictActivity::class.java
                )
            )
        }

        setupNavigationDrawer()
        setupExternalConflicts()
    }

    private fun setupNavigationDrawer() {

        drawerLayout = findViewById(R.id.drawerLayout)

        val navigationView =
            findViewById<NavigationView>(R.id.navigationView)

        drawerToggle = ActionBarDrawerToggle(
            this,
            drawerLayout,
            R.string.drawer_open,
            R.string.drawer_close
        )

        drawerLayout.addDrawerListener(drawerToggle)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        drawerToggle.syncState()

        val header = navigationView.getHeaderView(0)

        header.findViewById<TextView>(R.id.navUserEmail).text =
            FirebaseAuth.getInstance().currentUser?.email ?: ""

        navigationView.setCheckedItem(R.id.nav_conflicts)

        navigationView.setNavigationItemSelectedListener { item ->

            drawerLayout.closeDrawer(GravityCompat.START)

            when (item.itemId) {

                R.id.nav_conflicts -> {
                    true
                }

                R.id.nav_globe -> {
                    startActivity(
                        Intent(this, GlobeStatsActivity::class.java)
                    )
                    true
                }

                R.id.nav_theme -> {
                    showThemeDialog()
                    true
                }

                R.id.nav_logout -> {
                    logout()
                    true
                }

                else -> false
            }
        }

        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                        drawerLayout.closeDrawer(GravityCompat.START)
                    } else {
                        isEnabled = false
                        onBackPressedDispatcher.onBackPressed()
                        isEnabled = true
                    }
                }
            }
        )
    }

    private fun setupExternalConflicts() {

        externalPresenter = ExternalConflictPresenter(this)

        externalAdapter = ExternalConflictAdapter(emptyList()) { conflict ->

            Toast.makeText(
                this,
                conflict.name,
                Toast.LENGTH_SHORT
            ).show()
        }

        findViewById<RecyclerView>(R.id.externalConflictList).apply {

            layoutManager = LinearLayoutManager(this@MainActivity)

            adapter = externalAdapter
        }

        val toggle = findViewById<MaterialButtonToggleGroup>(
            R.id.conflictSourceToggle
        )

        toggle.addOnButtonCheckedListener { _, checkedId, isChecked ->

            if (isChecked) {

                switchConflictSource(
                    checkedId == R.id.externalConflictsButton
                )
            }
        }

        findViewById<View>(R.id.refreshExternalButton)
            .setOnClickListener {

                externalPresenter.load(
                    applicationContext,
                    forceRefresh = true
                )
            }
    }

    private fun switchConflictSource(external: Boolean) {

        showingExternal = external

        findViewById<View>(R.id.conflictList).visibility =
            if (external) View.GONE else View.VISIBLE

        findViewById<View>(R.id.externalConflictList).visibility =
            if (external) View.VISIBLE else View.GONE

        findViewById<View>(R.id.statusFilter).visibility =
            if (external) View.GONE else View.VISIBLE

        findViewById<View>(R.id.addButton).visibility =
            if (external) View.GONE else View.VISIBLE

        findViewById<View>(R.id.refreshExternalButton).visibility =
            if (external) View.VISIBLE else View.GONE

        findViewById<View>(R.id.externalSourceInfo).visibility =
            if (external) View.VISIBLE else View.GONE

        findViewById<View>(R.id.externalLoading).visibility =
            if (external && externalLoading)
                View.VISIBLE
            else
                View.GONE

        search.text.clear()

        if (external) {

            externalPresenter.load(applicationContext)

        } else {

            refresh()
        }
    }

    private fun showThemeDialog() {

        val options = arrayOf(
            "Light",
            "Dark",
            "System default"
        )

        val modes = intArrayOf(
            AppCompatDelegate.MODE_NIGHT_NO,
            AppCompatDelegate.MODE_NIGHT_YES,
            AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        )

        val currentMode = ThemePreferences.getMode(this)
        val selectedIndex = modes.indexOf(currentMode)

        AlertDialog.Builder(this)
            .setTitle("Application appearance")
            .setSingleChoiceItems(
                options,
                selectedIndex
            ) { dialog, which ->

                dialog.dismiss()

                ThemePreferences.setMode(
                    applicationContext,
                    modes[which]
                )
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {

        if (drawerToggle.onOptionsItemSelected(item)) {
            return true
        }

        return super.onOptionsItemSelected(item)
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
            this,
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

        if (showingExternal) {

            if (::externalPresenter.isInitialized) {
                externalPresenter.search(
                    search.text.toString()
                )
            }

            return
        }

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

    override fun showExternalConflicts(
        conflicts: List<ExternalConflict>
    ) {
        externalAdapter.update(conflicts)
    }

    override fun showExternalLoading(isLoading: Boolean) {

        externalLoading = isLoading

        findViewById<ProgressBar>(R.id.externalLoading).visibility =
            if (isLoading && showingExternal)
                View.VISIBLE
            else
                View.GONE

        findViewById<View>(R.id.refreshExternalButton).isEnabled =
            !isLoading
    }

    override fun showExternalError(message: String) {

        if (!showingExternal) return

        Toast.makeText(
            this,
            message,
            Toast.LENGTH_LONG
        ).show()
    }

    override fun onDestroy() {

        if (::externalPresenter.isInitialized) {
            externalPresenter.destroy()
        }

        super.onDestroy()
    }
}

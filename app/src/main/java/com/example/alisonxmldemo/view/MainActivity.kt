package com.example.alisonxmldemo.view

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.alisonxmldemo.NoteApplication
import com.example.alisonxmldemo.R
import com.example.alisonxmldemo.adapters.NoteAdapter
import com.example.alisonxmldemo.databinding.ActivityMainBinding
import com.example.alisonxmldemo.model.Note
import com.example.alisonxmldemo.viewmodel.NoteViewModel
import com.example.alisonxmldemo.viewmodel.NoteViewModelFactory

class MainActivity : AppCompatActivity() {

    private val binding by lazy { ActivityMainBinding.inflate(layoutInflater) }
    private lateinit var noteViewModel: NoteViewModel
    private lateinit var noteAdapter: NoteAdapter

    private val addNoteLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            val title = result.data?.getStringExtra(NoteAddActivity.EXTRA_TITLE) ?: ""
            val description = result.data?.getStringExtra(NoteAddActivity.EXTRA_DESCRIPTION) ?: ""
            val note = Note(title = title, description = description)
            noteViewModel.insert(note)
            Toast.makeText(this, "Note saved", Toast.LENGTH_SHORT).show()
        }
    }

    private val editNoteLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            val id = result.data?.getIntExtra(NoteAddActivity.EXTRA_ID, -1) ?: -1
            if (id == -1) {
                Toast.makeText(this, "Note cannot be updated", Toast.LENGTH_SHORT).show()
                return@registerForActivityResult
            }
            val title = result.data?.getStringExtra(NoteAddActivity.EXTRA_TITLE) ?: ""
            val description = result.data?.getStringExtra(NoteAddActivity.EXTRA_DESCRIPTION) ?: ""
            val note = Note(id = id, title = title, description = description)
            noteViewModel.update(note)
            Toast.makeText(this, "Note updated", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        title = "Todo App"

        binding.fabAddNote.setOnClickListener {
            val intent = Intent(this, NoteAddActivity::class.java)
            addNoteLauncher.launch(intent)
        }

        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        noteAdapter = NoteAdapter()
        binding.recyclerView.adapter = noteAdapter

        val viewModelFactory = NoteViewModelFactory((application as NoteApplication).repository)
        noteViewModel = ViewModelProvider(this, viewModelFactory)[NoteViewModel::class.java]

        noteViewModel.myAllNotes.observe(this) { notes ->
            noteAdapter.setNotes(notes)
        }

        noteAdapter.onItemClickListener = { note ->
            val intent = Intent(this@MainActivity, NoteAddActivity::class.java).apply {
                putExtra(NoteAddActivity.EXTRA_ID, note.id)
                putExtra(NoteAddActivity.EXTRA_TITLE, note.title)
                putExtra(NoteAddActivity.EXTRA_DESCRIPTION, note.description)
            }
            editNoteLauncher.launch(intent)
        }

        ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    val note = noteAdapter.getNoteAt(position)
                    noteViewModel.delete(note)
                    Toast.makeText(this@MainActivity, "Note deleted", Toast.LENGTH_SHORT).show()
                }
            }
        }).attachToRecyclerView(binding.recyclerView)
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.todo_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.add_note_menu -> {
                val intent = Intent(this, NoteAddActivity::class.java)
                addNoteLauncher.launch(intent)
                true
            }
            R.id.delete_all_notes_menu -> {
                showDeleteAllConfirmationDialog()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun showDeleteAllConfirmationDialog() {
        AlertDialog.Builder(this)
            .setTitle("Delete all notes")
            .setMessage("Are you sure you want to delete all notes?")
            .setPositiveButton("Yes") { _, _ ->
                noteViewModel.deleteAllNotes()
                Toast.makeText(this, "All notes deleted", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("No", null)
            .show()
    }
}

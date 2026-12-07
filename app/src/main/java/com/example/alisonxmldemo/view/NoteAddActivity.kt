package com.example.alisonxmldemo.view

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.alisonxmldemo.databinding.ActivityNoteAddBinding

class NoteAddActivity : AppCompatActivity() {

    private val binding by lazy { ActivityNoteAddBinding.inflate(layoutInflater) }
    private var noteId = -1

    companion object {
        const val EXTRA_ID = "EXTRA_ID"
        const val EXTRA_TITLE = "EXTRA_TITLE"
        const val EXTRA_DESCRIPTION = "EXTRA_DESCRIPTION"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        if (intent.hasExtra(EXTRA_ID)) {
            title = "Edit Note"
            noteId = intent.getIntExtra(EXTRA_ID, -1)
            binding.editTextTitle.setText(intent.getStringExtra(EXTRA_TITLE))
            binding.editTextDescription.setText(intent.getStringExtra(EXTRA_DESCRIPTION))
            binding.buttonSave.text = "Update"
        } else {
            title = "Add Note"
        }

        binding.buttonCancel.setOnClickListener {
            setResult(RESULT_CANCELED)
            finish()
        }

        binding.buttonSave.setOnClickListener {
            saveNote()
        }
    }

    private fun saveNote() {
        val titleText = binding.editTextTitle.text.toString().trim()
        val descriptionText = binding.editTextDescription.text.toString().trim()

        if (titleText.isEmpty() || descriptionText.isEmpty()) {
            Toast.makeText(this, "Please enter both title and description", Toast.LENGTH_SHORT).show()
            return
        }

        val data = Intent().apply {
            putExtra(EXTRA_TITLE, titleText)
            putExtra(EXTRA_DESCRIPTION, descriptionText)
            if (noteId != -1) {
                putExtra(EXTRA_ID, noteId)
            }
        }

        setResult(RESULT_OK, data)
        finish()
    }
}

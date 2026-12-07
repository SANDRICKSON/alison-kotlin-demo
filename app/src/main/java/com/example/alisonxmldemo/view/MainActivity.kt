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
import com.example.alisonxmldemo.adapters.MyImagesAdapter
import com.example.alisonxmldemo.databinding.ActivityMainBinding
import com.example.alisonxmldemo.model.MyImages
import com.example.alisonxmldemo.viewmodel.ImagesViewModel
import com.example.alisonxmldemo.viewmodel.ImagesViewModelFactory

class MainActivity : AppCompatActivity() {

    private val binding by lazy { ActivityMainBinding.inflate(layoutInflater) }
    private lateinit var imagesViewModel: ImagesViewModel
    private lateinit var myImagesAdapter: MyImagesAdapter

    private val addImageLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            val title = result.data?.getStringExtra(AddImageActivity.EXTRA_IMAGE_TITLE) ?: ""
            val description = result.data?.getStringExtra(AddImageActivity.EXTRA_IMAGE_DESCRIPTION) ?: ""
            val imageString = result.data?.getStringExtra(AddImageActivity.EXTRA_IMAGE_STRING) ?: ""

            val myImages = MyImages(imageTitle = title, imageDescription = description, imageAsString = imageString)
            imagesViewModel.insert(myImages)
            Toast.makeText(this, "Image saved", Toast.LENGTH_SHORT).show()
        }
    }

    private val editImageLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            val id = result.data?.getIntExtra(AddImageActivity.EXTRA_IMAGE_ID, -1) ?: -1
            if (id == -1) {
                Toast.makeText(this, "Image cannot be updated", Toast.LENGTH_SHORT).show()
                return@registerForActivityResult
            }
            val title = result.data?.getStringExtra(AddImageActivity.EXTRA_IMAGE_TITLE) ?: ""
            val description = result.data?.getStringExtra(AddImageActivity.EXTRA_IMAGE_DESCRIPTION) ?: ""
            val imageString = result.data?.getStringExtra(AddImageActivity.EXTRA_IMAGE_STRING) ?: ""

            val myImages = MyImages(imageTitle = title, imageDescription = description, imageAsString = imageString).apply {
                imageId = id
            }
            imagesViewModel.update(myImages)
            Toast.makeText(this, "Image updated", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        title = "My Images"

        binding.fabAddNote.setOnClickListener {
            val intent = Intent(this, AddImageActivity::class.java)
            addImageLauncher.launch(intent)
        }

        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        myImagesAdapter = MyImagesAdapter()
        binding.recyclerView.adapter = myImagesAdapter

        val viewModelFactory = ImagesViewModelFactory((application as NoteApplication).repository)
        imagesViewModel = ViewModelProvider(this, viewModelFactory)[ImagesViewModel::class.java]

        imagesViewModel.myAllImages.observe(this) { images ->
            myImagesAdapter.setImages(images)
        }

        myImagesAdapter.onItemClickListener = { myImage ->
            val intent = Intent(this@MainActivity, AddImageActivity::class.java).apply {
                putExtra(AddImageActivity.EXTRA_IMAGE_ID, myImage.imageId)
                putExtra(AddImageActivity.EXTRA_IMAGE_TITLE, myImage.imageTitle)
                putExtra(AddImageActivity.EXTRA_IMAGE_DESCRIPTION, myImage.imageDescription)
                putExtra(AddImageActivity.EXTRA_IMAGE_STRING, myImage.imageAsString)
            }
            editImageLauncher.launch(intent)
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
                    val myImage = myImagesAdapter.getImageAt(position)
                    imagesViewModel.delete(myImage)
                    Toast.makeText(this@MainActivity, "Image deleted", Toast.LENGTH_SHORT).show()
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
                val intent = Intent(this, AddImageActivity::class.java)
                addImageLauncher.launch(intent)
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
            .setTitle("Delete all images")
            .setMessage("Are you sure you want to delete all images?")
            .setPositiveButton("Yes") { _, _ ->
                imagesViewModel.deleteAllImages()
                Toast.makeText(this, "All images deleted", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("No", null)
            .show()
    }
}

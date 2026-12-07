package com.example.alisonxmldemo.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.example.alisonxmldemo.R
import com.example.alisonxmldemo.model.MyImages
import com.example.alisonxmldemo.util.ConvertImage

class MyImagesAdapter : RecyclerView.Adapter<MyImagesAdapter.MyImagesViewHolder>() {

    private var imagesList: List<MyImages> = ArrayList()
    var onItemClickListener: ((MyImages) -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyImagesViewHolder {
        val view: View = LayoutInflater.from(parent.context).inflate(R.layout.image_item, parent, false)
        return MyImagesViewHolder(view)
    }

    override fun onBindViewHolder(holder: MyImagesViewHolder, position: Int) {
        val currentImage = imagesList[position]
        holder.textViewTitle.text = currentImage.imageTitle
        holder.textViewDescription.text = currentImage.imageDescription

        val bitmap = ConvertImage.convertToBitmap(currentImage.imageAsString)
        if (bitmap != null) {
            holder.imageViewItem.setImageBitmap(bitmap)
        } else {
            holder.imageViewItem.setImageResource(R.drawable.small_icon)
        }

        holder.itemView.setOnClickListener {
            onItemClickListener?.invoke(currentImage)
        }
    }

    fun setImages(images: List<MyImages>) {
        this.imagesList = images
        notifyDataSetChanged()
    }

    fun getImageAt(position: Int): MyImages {
        return imagesList[position]
    }

    override fun getItemCount(): Int {
        return imagesList.size
    }

    class MyImagesViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imageViewItem: ImageView = itemView.findViewById(R.id.imageViewItem)
        val textViewTitle: TextView = itemView.findViewById(R.id.textViewTitle)
        val textViewDescription: TextView = itemView.findViewById(R.id.textViewDescription)
        val cardView: CardView = itemView.findViewById(R.id.cardView)
    }
}

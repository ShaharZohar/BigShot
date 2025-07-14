package com.bigshot.ui.property

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.bigshot.R
import com.bigshot.databinding.ItemPropertyBinding
import com.bigshot.model.Property
import java.text.NumberFormat
import java.util.Locale

class PropertyAdapter(private val onPropertyClick: (Property) -> Unit) :
    ListAdapter<Property, PropertyAdapter.PropertyViewHolder>(PropertyDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PropertyViewHolder {
        val binding = ItemPropertyBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PropertyViewHolder(binding, onPropertyClick)
    }

    override fun onBindViewHolder(holder: PropertyViewHolder, position: Int) {
        val property = getItem(position)
        holder.bind(property)
    }

    class PropertyViewHolder(
        private val binding: ItemPropertyBinding,
        private val onPropertyClick: (Property) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(property: Property) {
            binding.apply {
                // Set property details
                titleTextView.text = property.title
                addressTextView.text = "${property.city}, ${property.state}"
                
                // Format price
                val formatter = NumberFormat.getCurrencyInstance(Locale.US)
                priceTextView.text = formatter.format(property.price)
                
                // Set property features
                bedroomsTextView.text = itemView.context.getString(
                    R.string.bedrooms_format,
                    property.bedrooms
                )
                
                bathroomsTextView.text = itemView.context.getString(
                    R.string.bathrooms_format,
                    property.bathrooms
                )
                
                areaTextView.text = itemView.context.getString(
                    R.string.area_format,
                    property.squareFeet
                )
                
                // Handle featured badge
                featuredBadge.visibility = if (property.isFeatured) View.VISIBLE else View.GONE
                
                // Load property image
                if (property.images.isNotEmpty()) {
                    propertyImageView.load(property.images[0]) {
                        crossfade(true)
                        placeholder(R.drawable.ic_launcher_foreground)
                        error(R.drawable.ic_launcher_foreground)
                    }
                } else {
                    propertyImageView.load(R.drawable.ic_launcher_foreground)
                }
                
                // Set click listener
                propertyCard.setOnClickListener {
                    onPropertyClick(property)
                }
            }
        }
    }

    private class PropertyDiffCallback : DiffUtil.ItemCallback<Property>() {
        override fun areItemsTheSame(oldItem: Property, newItem: Property): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Property, newItem: Property): Boolean {
            return oldItem == newItem
        }
    }
}

package com.example.tastetrail.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.tastetrail.DetailActivity
import com.example.tastetrail.R
import com.example.tastetrail.model.Recipe

class RecipeAdapter(
    private val context: Context,
    private val recipeList: ArrayList<Recipe>
) : RecyclerView.Adapter<RecipeAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cardRecipe: LinearLayout = itemView.findViewById(R.id.cardRecipe)
        val imgRecipe: ImageView = itemView.findViewById(R.id.imgRecipe)
        val tvRecipeName: TextView = itemView.findViewById(R.id.tvRecipeName)
        val tvRecipeArea: TextView = itemView.findViewById(R.id.tvRecipeArea)
        val tvRecipeCategory: TextView = itemView.findViewById(R.id.tvRecipeCategory)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_recipe, parent, false)

        return ViewHolder(view)
    }

    override fun getItemCount(): Int {
        return recipeList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val recipe = recipeList[position]

        holder.tvRecipeName.text = recipe.name
        holder.tvRecipeArea.text = "Klik untuk melihat resep asli"
        holder.tvRecipeCategory.text = recipe.category

        Glide.with(context)
            .load(recipe.image)
            .centerCrop()
            .into(holder.imgRecipe)

        holder.cardRecipe.setOnClickListener {
            val intent = Intent(context, DetailActivity::class.java)
            intent.putExtra("id", recipe.id)
            intent.putExtra("name", recipe.name)
            intent.putExtra("image", recipe.image)
            context.startActivity(intent)
        }
    }
}
package com.example.tastetrail

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import com.example.tastetrail.adapter.RecipeAdapter
import com.example.tastetrail.model.Recipe

class MainActivity : AppCompatActivity() {

    private lateinit var swipeRefresh: SwipeRefreshLayout
    private lateinit var rvRecipes: RecyclerView
    private lateinit var etSearch: EditText

    private lateinit var chipAll: TextView
    private lateinit var chipChicken: TextView
    private lateinit var chipSeafood: TextView
    private lateinit var chipDessert: TextView

    private lateinit var recipeAdapter: RecipeAdapter

    private val recipeList = ArrayList<Recipe>()
    private val originalRecipeList = ArrayList<Recipe>()

    private var currentCategory = "all"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        swipeRefresh = findViewById(R.id.swipeRefresh)
        rvRecipes = findViewById(R.id.rvRecipes)
        etSearch = findViewById(R.id.etSearch)

        chipAll = findViewById(R.id.chipAll)
        chipChicken = findViewById(R.id.chipChicken)
        chipSeafood = findViewById(R.id.chipSeafood)
        chipDessert = findViewById(R.id.chipDessert)

        setupRecyclerView()
        setupSwipeRefresh()
        setupSearch()
        setupCategory()

        loadRecipes("all")
    }

    private fun setupRecyclerView() {
        recipeAdapter = RecipeAdapter(this, recipeList)

        rvRecipes.layoutManager = LinearLayoutManager(this)
        rvRecipes.adapter = recipeAdapter
    }

    private fun setupSwipeRefresh() {
        swipeRefresh.setColorSchemeResources(
            R.color.primary,
            R.color.secondary,
            R.color.accent_yellow
        )

        swipeRefresh.setOnRefreshListener {
            etSearch.text.clear()
            loadRecipes(currentCategory)
        }
    }

    private fun setupSearch() {
        etSearch.addTextChangedListener(object : TextWatcher {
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
                filterRecipes(s.toString())
            }

            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun setupCategory() {
        chipAll.setOnClickListener {
            setActiveChip(chipAll)
            loadRecipes("all")
        }

        chipChicken.setOnClickListener {
            setActiveChip(chipChicken)
            loadRecipes("Chicken")
        }

        chipSeafood.setOnClickListener {
            setActiveChip(chipSeafood)
            loadRecipes("Seafood")
        }

        chipDessert.setOnClickListener {
            setActiveChip(chipDessert)
            loadRecipes("Dessert")
        }
    }

    private fun setActiveChip(activeChip: TextView) {
        val chips = listOf(
            chipAll,
            chipChicken,
            chipSeafood,
            chipDessert
        )

        for (chip in chips) {
            chip.background = ContextCompat.getDrawable(
                this,
                R.drawable.category_background
            )

            chip.setTextColor(
                ContextCompat.getColor(
                    this,
                    R.color.primary_dark
                )
            )
        }

        activeChip.background = ContextCompat.getDrawable(
            this,
            R.drawable.category_active_background
        )

        activeChip.setTextColor(
            ContextCompat.getColor(
                this,
                R.color.white
            )
        )
    }

    private fun loadRecipes(category: String) {
        currentCategory = category
        swipeRefresh.isRefreshing = true

        val requestQueue = Volley.newRequestQueue(this)

        val apiUrl = if (category == "all") {
            "https://www.themealdb.com/api/json/v1/1/search.php?s="
        } else {
            "https://www.themealdb.com/api/json/v1/1/filter.php?c=$category"
        }

        val request = JsonObjectRequest(
            Request.Method.GET,
            apiUrl,
            null,
            { response ->
                recipeList.clear()
                originalRecipeList.clear()

                val mealsArray = response.optJSONArray("meals")

                if (mealsArray != null) {
                    for (i in 0 until mealsArray.length()) {
                        val mealObject = mealsArray.getJSONObject(i)

                        val recipe = Recipe(
                            id = mealObject.optString("idMeal"),
                            name = formatTitle(mealObject.optString("strMeal")),
                            category = if (category == "all") {
                                "Resep Pilihan"
                            } else {
                                translateCategory(category)
                            },
                            image = mealObject.optString("strMealThumb")
                        )

                        recipeList.add(recipe)
                        originalRecipeList.add(recipe)
                    }
                } else {
                    Toast.makeText(
                        this,
                        "Data resep tidak ditemukan",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                recipeAdapter.notifyDataSetChanged()
                swipeRefresh.isRefreshing = false
            },
            {
                swipeRefresh.isRefreshing = false

                Toast.makeText(
                    this,
                    "Gagal mengambil data resep",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )

        requestQueue.add(request)
    }

    private fun filterRecipes(keyword: String) {
        recipeList.clear()

        if (keyword.isEmpty()) {
            recipeList.addAll(originalRecipeList)
        } else {
            val searchKeyword = keyword.lowercase()

            for (recipe in originalRecipeList) {
                if (
                    recipe.name.lowercase().contains(searchKeyword) ||
                    recipe.category.lowercase().contains(searchKeyword)
                ) {
                    recipeList.add(recipe)
                }
            }
        }

        recipeAdapter.notifyDataSetChanged()
    }

    private fun translateCategory(category: String): String {
        return when (category) {
            "Chicken" -> "Ayam"
            "Seafood" -> "Seafood"
            "Dessert" -> "Dessert"
            else -> category
        }
    }

    private fun formatTitle(text: String): String {
        return text
            .lowercase()
            .split(" ")
            .joinToString(" ") { word ->
                word.replaceFirstChar {
                    it.uppercase()
                }
            }
    }
}
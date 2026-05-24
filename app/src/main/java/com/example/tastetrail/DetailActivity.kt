package com.example.tastetrail

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import com.bumptech.glide.Glide

class DetailActivity : AppCompatActivity() {

    private lateinit var imgDetail: ImageView
    private lateinit var tvDetailName: TextView
    private lateinit var tvDetailArea: TextView
    private lateinit var tvDetailCategory: TextView
    private lateinit var tvAboutRecipe: TextView
    private lateinit var tvIngredients: TextView
    private lateinit var tvDetailInstructions: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        imgDetail = findViewById(R.id.imgDetail)
        tvDetailName = findViewById(R.id.tvDetailName)
        tvDetailArea = findViewById(R.id.tvDetailArea)
        tvDetailCategory = findViewById(R.id.tvDetailCategory)
        tvAboutRecipe = findViewById(R.id.tvAboutRecipe)
        tvIngredients = findViewById(R.id.tvIngredients)
        tvDetailInstructions = findViewById(R.id.tvDetailInstructions)

        val id = intent.getStringExtra("id") ?: ""
        val name = intent.getStringExtra("name") ?: "Resep"
        val image = intent.getStringExtra("image") ?: ""

        tvDetailName.text = name

        Glide.with(this)
            .load(image)
            .centerCrop()
            .into(imgDetail)

        loadRecipeDetail(id)
    }

    private fun loadRecipeDetail(id: String) {
        val url = "https://www.themealdb.com/api/json/v1/1/lookup.php?i=$id"
        val requestQueue = Volley.newRequestQueue(this)

        val request = JsonObjectRequest(
            Request.Method.GET,
            url,
            null,
            { response ->
                val mealsArray = response.optJSONArray("meals")

                if (mealsArray != null && mealsArray.length() > 0) {
                    val meal = mealsArray.getJSONObject(0)

                    val name = meal.optString("strMeal", "Resep")
                    val area = meal.optString("strArea", "Tidak diketahui")
                    val category = meal.optString("strCategory", "Umum")
                    val image = meal.optString("strMealThumb", "")
                    val instructions = meal.optString("strInstructions", "")

                    tvDetailName.text = name
                    tvDetailArea.text = "Asal: $area"
                    tvDetailCategory.text = category

                    tvAboutRecipe.text =
                        "Resep $name merupakan hidangan kategori $category yang berasal dari $area."

                    tvIngredients.text = getIngredients(meal)
                    tvDetailInstructions.text = formatInstructions(instructions)

                    Glide.with(this)
                        .load(image)
                        .centerCrop()
                        .into(imgDetail)
                } else {
                    Toast.makeText(this, "Detail resep tidak ditemukan", Toast.LENGTH_SHORT).show()
                }
            },
            {
                Toast.makeText(this, "Gagal memuat detail resep", Toast.LENGTH_SHORT).show()
            }
        )

        requestQueue.add(request)
    }

    private fun getIngredients(meal: org.json.JSONObject): String {
        val result = StringBuilder()

        for (i in 1..20) {
            val ingredient = meal.optString("strIngredient$i", "").trim()
            val measure = meal.optString("strMeasure$i", "").trim()

            if (ingredient.isNotEmpty() && ingredient != "null") {
                result.append("• ")

                if (measure.isNotEmpty() && measure != "null") {
                    result.append("$measure ")
                }

                result.append(ingredient)
                result.append("\n")
            }
        }

        return if (result.isNotEmpty()) {
            result.toString().trim()
        } else {
            "Bahan tidak tersedia."
        }
    }

    private fun formatInstructions(instructions: String): String {
        if (instructions.isBlank()) {
            return "Instruksi memasak tidak tersedia."
        }

        val steps = instructions
            .replace("\r", "")
            .split(". ")
            .filter { it.trim().isNotEmpty() }

        val result = StringBuilder()

        for (i in steps.indices) {
            result.append("${i + 1}. ${steps[i].trim()}")

            if (!steps[i].trim().endsWith(".")) {
                result.append(".")
            }

            result.append("\n\n")
        }

        return result.toString().trim()
    }
}
package com.example.dapurnusantara.data.repository

import com.example.dapurnusantara.data.api.MealApiService
import com.example.dapurnusantara.data.model.Favorite
import com.example.dapurnusantara.data.model.Meal
import com.example.dapurnusantara.data.model.Profile
import com.example.dapurnusantara.data.supabase.SupabaseConfig
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.filter.PostgrestFilterBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Repository class that coordinates API calls to TheMealDB and Database/Auth operations with Supabase.
 */
class RecipeRepository(
    private val apiService: MealApiService = MealApiService.create()
) {

    // Cache of static traditional Indonesian recipes categorized by region
    private val indonesianRecipes = listOf(
        // Sumatera
        Meal(
            idMeal = "indo_1",
            strMeal = "Rendang",
            strMealThumb = "rendang_baru",
            strCategory = "Beef",
            strArea = "Sumatera",
            strInstructions = "1. Potong daging sapi ukuran kotak.\n2. Haluskan bumbu (bawang merah, bawang putih, cabai, jahe, kunyit, ketumbar).\n3. Rebus santan bersama bumbu halus, serai, daun jeruk, dan asam kandis hingga mengeluarkan minyak.\n4. Masukkan daging sapi, aduk rata.\n5. Masak dengan api kecil selama beberapa jam hingga santan mengering dan bumbu meresap berwarna cokelat gelap.",
            strIngredient1 = "Daging Sapi", strMeasure1 = "1 kg",
            strIngredient2 = "Santan Kental", strMeasure2 = "1 Liter",
            strIngredient3 = "Serai", strMeasure3 = "2 batang",
            strIngredient4 = "Daun Jeruk", strMeasure4 = "5 lembar",
            strIngredient5 = "Bawang Merah", strMeasure5 = "10 siung"
        ),
        Meal(
            idMeal = "indo_2",
            strMeal = "Pempek Palembang",
            strMealThumb = "pempek_palembang",
            strCategory = "Seafood",
            strArea = "Sumatera",
            strInstructions = "1. Campur ikan tenggiri giling, air, garam, dan penyedap rasa hingga merata dan kental.\n2. Tambahkan tepung sagu sedikit demi sedikit hingga adonan kalis.\n3. Bentuk adonan menjadi pempek lenjer atau isi telur (pempek kapal selam).\n4. Rebus air sampai mendidih, masukkan pempek hingga mengapung. Angkat dan tiriskan.\n5. Goreng pempek dan sajikan bersama kuah cuko pedas-asam.",
            strIngredient1 = "Ikan Tenggiri Giling", strMeasure1 = "500 gram",
            strIngredient2 = "Tepung Sagu/Tapioka", strMeasure2 = "400 gram",
            strIngredient3 = "Air", strMeasure3 = "250 ml",
            strIngredient4 = "Garam", strMeasure4 = "1 sdm",
            strIngredient5 = "Gula Merah (Cuko)", strMeasure5 = "250 gram"
        ),
        // Jawa
        Meal(
            idMeal = "indo_3",
            strMeal = "Gudeg Jogja",
            strMealThumb = "gudeg_jogja",
            strCategory = "Vegetarian",
            strArea = "Jawa",
            strInstructions = "1. Susun daun jati di dasar panci (jika ada).\n2. Masukkan nangka muda yang dipotong-potong, bumbu halus (bawang merah, putih, ketumbar, kemiri), gula merah, garam, daun salam, dan lengkuas.\n3. Tuang santan encer dan air kelapa. Rebus dengan api kecil hingga air menyusut setengah.\n4. Tambahkan telur rebus dan tahu, tuang santan kental.\n5. Masak terus dengan api kecil semalaman hingga bumbu meresap dan berwarna cokelat kemerahan kering.",
            strIngredient1 = "Nangka Muda (Gori)", strMeasure1 = "1 kg",
            strIngredient2 = "Santan Kental", strMeasure2 = "500 ml",
            strIngredient3 = "Gula Merah", strMeasure3 = "200 gram",
            strIngredient4 = "Telur Rebus", strMeasure4 = "5 butir",
            strIngredient5 = "Air Kelapa", strMeasure5 = "1 Liter"
        ),
        Meal(
            idMeal = "indo_4",
            strMeal = "Rawon Daging Sapi",
            strMealThumb = "https://asset.kompas.com/crops/hNtKM00giVbyEov1LyRMTB65YP8=/0x38:1000x705/1200x800/data/photo/2023/09/08/64faa742ca9ae.jpg",
            strCategory = "Beef",
            strArea = "Jawa",
            strInstructions = "1. Rebus daging sapi hingga empuk, lalu potong dadu. Saring kaldunya.\n2. Tumis bumbu halus (bawang merah, putih, kemiri, cabai, jahe, kunyit) bersama kluwek yang sudah diseduh air hangat.\n3. Masukkan tumisan bumbu ke panci kaldu daging.\n4. Tambahkan daun jeruk, serai, daun salam, dan lengkuas. Rebus hingga bumbu meresap ke daging.\n5. Sajikan panas bersama tauge pendek, telur asin, dan sambal terasi.",
            strIngredient1 = "Daging Sapi (Sengkel)", strMeasure1 = "500 gram",
            strIngredient2 = "Kluwek", strMeasure2 = "5 buah",
            strIngredient3 = "Serai", strMeasure3 = "2 batang",
            strIngredient4 = "Tauge Pendek", strMeasure4 = "100 gram",
            strIngredient5 = "Telur Asin", strMeasure5 = "2 butir"
        ),
        Meal(
            idMeal = "indo_5",
            strMeal = "Sate Ayam Madura",
            strMealThumb = "https://dapoernde.com/wp-content/uploads/2025/11/sate-madura-by-dapoer-nde.webp",
            strCategory = "Chicken",
            strArea = "Jawa",
            strInstructions = "1. Potong fillet dada ayam kecil-kecil, tusuk dengan tusukan sate.\n2. Haluskan bumbu kacang (kacang tanah goreng, bawang merah, bawang putih, kemiri, gula merah, garam).\n3. Rebus bumbu halus dengan sedikit air dan minyak hingga mengeluarkan minyak.\n4. Lumuri sate mentah dengan kecap manis dan sedikit bumbu kacang, bakar hingga matang.\n5. Sajikan sate dengan siraman bumbu kacang, irisan bawang merah, cabai rawit, dan kecap manis.",
            strIngredient1 = "Fillet Dada Ayam", strMeasure1 = "500 gram",
            strIngredient2 = "Kacang Tanah", strMeasure2 = "250 gram",
            strIngredient3 = "Kecap Manis", strMeasure3 = "5 sdm",
            strIngredient4 = "Bawang Merah", strMeasure4 = "5 siung",
            strIngredient5 = "Tusuk Sate", strMeasure5 = "20 pcs"
        ),
        // Bali & Nusa Tenggara
        Meal(
            idMeal = "indo_6",
            strMeal = "Ayam Betutu Bali",
            strMealThumb = "https://indonesiakaya.com/wp-content/uploads/2023/04/ab_Artboard_1.jpg",
            strCategory = "Chicken",
            strArea = "Bali & Nusa Tenggara",
            strInstructions = "1. Lumuri ayam utuh dengan air jeruk nipis dan garam.\n2. Cincang kasar bumbu genep (bawang merah, putih, cabai, serai, jahe, kencur, lengkuas, kunyit, terasi, kemiri).\n3. Tumis bumbu cincang hingga harum.\n4. Balurkan bumbu ke seluruh bagian ayam, termasuk bagian dalam perut ayam.\n5. Bungkus dengan daun pisang rapat-rapat, lalu kukus selama 2 jam kemudian panggang sebentar hingga matang kecokelatan.",
            strIngredient1 = "Ayam Utuh", strMeasure1 = "1 ekor",
            strIngredient2 = "Bawang Merah Cincang", strMeasure2 = "15 siung",
            strIngredient3 = "Serai Cincang", strMeasure3 = "4 batang",
            strIngredient4 = "Kencur", strMeasure4 = "2 cm",
            strIngredient5 = "Daun Pisang", strMeasure5 = "Secukupnya"
        ),
        // Sulawesi
        Meal(
            idMeal = "indo_7",
            strMeal = "Coto Makassar",
            strMealThumb = "https://d1vbn70lmn1nqe.cloudfront.net/prod/wp-content/uploads/2023/07/26025049/Resep-Coto-Makassar-Kuah-Kental-Enak-Gurih-dan-Nikmat.jpg.webp",
            strCategory = "Beef",
            strArea = "Sulawesi",
            strInstructions = "1. Rebus daging sapi dan jeroan bersama air cucian beras, serai, lengkuas, dan jahe hingga empuk. Potong dadu.\n2. Haluskan bumbu (bawang putih, kemiri sangrai, ketumbar sangrai, jintan, merica).\n3. Tumis bumbu halus bersama serai dan daun salam hingga matang.\n4. Masukkan bumbu tumis dan kacang tanah goreng halus ke dalam air rebusan daging. Didihkan.\n5. Sajikan kuah bersama potongan daging, taburan bawang goreng, irisan seledri, jeruk nipis, dan ketupat.",
            strIngredient1 = "Daging Sapi & Jeroan", strMeasure1 = "500 gram",
            strIngredient2 = "Air Cucian Beras", strMeasure2 = "1.5 Liter",
            strIngredient3 = "Kacang Tanah Halus", strMeasure3 = "150 gram",
            strIngredient4 = "Ketumbar", strMeasure4 = "1 sdm",
            strIngredient5 = "Jeruk Nipis", strMeasure5 = "2 buah"
        ),
        // Kalimantan
        Meal(
            idMeal = "indo_8",
            strMeal = "Soto Banjar",
            strMealThumb = "https://img-global.cpcdn.com/recipes/57b52ad2b52c11bc/1200x630cq80/photo.jpg",
            strCategory = "Chicken",
            strArea = "Kalimantan",
            strInstructions = "1. Rebus ayam utuh hingga empuk, tiriskan dan suwir-suwir dagingnya.\n2. Tumis bumbu halus (bawang merah, putih, merica, pala) beserta kapulaga, cengkeh, kayu manis, dan pekak.\n3. Tuang tumisan bumbu ke dalam kuah kaldu ayam.\n4. Tambahkan susu cair atau kentang rebus halus ke dalam kuah untuk memberikan tekstur creamy gurih.\n5. Sajikan dengan ketupat, soun, perkedel kentang, telur rebus, seledri, dan jeruk nipis.",
            strIngredient1 = "Ayam Kampung", strMeasure1 = "1 ekor",
            strIngredient2 = "Susu Cair Evaporasi", strMeasure2 = "100 ml",
            strIngredient3 = "Kayu Manis", strMeasure3 = "3 cm",
            strIngredient4 = "Cengkeh", strMeasure4 = "3 butir",
            strIngredient5 = "Perkedel Kentang", strMeasure5 = "5 buah"
        ),
        // Maluku & Papua
        Meal(
            idMeal = "indo_9",
            strMeal = "Papeda Kuah Kuning",
            strMealThumb = "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRrUFu2L9_eAyrnJPMqQRPudfVCEuUSBkRPmecO2YkHv28F7pZkenfrpEo&s=10    ",
            strCategory = "Seafood",
            strArea = "Maluku & Papua",
            strInstructions = "1. Papeda: Larutkan tepung sagu dengan air dingin, lalu siram dengan air mendidih sambil diaduk cepat hingga mengental bening.\n2. Kuah Kuning: Rebus ikan kakap/tongkol dengan serai, daun salam, jahe, dan daun jeruk.\n3. Tumis bumbu halus (bawang merah, putih, kemiri, kunyit, jahe).\n4. Masukkan tumisan bumbu ke rebusan ikan, tambahkan garam, cabai rawit utuh, dan air asam/jeruk nipis.\n5. Sebelum diangkat, taburkan daun kemangi. Sajikan ikan kuah kuning panas bersama papeda.",
            strIngredient1 = "Tepung Sagu Basah", strMeasure1 = "250 gram",
            strIngredient2 = "Ikan Kakap Merah", strMeasure2 = "500 gram",
            strIngredient3 = "Kunyit", strMeasure3 = "3 cm",
            strIngredient4 = "Daun Kemangi", strMeasure4 = "1 ikat",
            strIngredient5 = "Jeruk Nipis", strMeasure5 = "2 buah"
        )
    )

    // ==========================================
    // RECIPE OPERATIONS (LOCAL + API HYBRID)
    // ==========================================

    suspend fun getMealsByRegion(region: String): List<Meal> = withContext(Dispatchers.IO) {
        // Return static traditional recipes matching this region
        indonesianRecipes.filter { it.strArea?.lowercase() == region.lowercase() }
    }

    suspend fun searchMeals(query: String): List<Meal> = withContext(Dispatchers.IO) {
        if (query.isBlank()) {
            return@withContext indonesianRecipes
        }
        
        // Search in local traditional recipes first
        val localMatches = indonesianRecipes.filter { it.strMeal.lowercase().contains(query.lowercase()) }
        if (localMatches.isNotEmpty()) {
            return@withContext localMatches
        }

        // Fallback to TheMealDB API
        try {
            val response = apiService.searchMeals(query)
            response.meals ?: emptyList()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun getMealDetails(id: String): Meal? = withContext(Dispatchers.IO) {
        // Check if it's a local recipe first
        val localMeal = indonesianRecipes.find { it.idMeal == id }
        if (localMeal != null) {
            return@withContext localMeal
        }

        // Otherwise fetch from TheMealDB API
        try {
            val response = apiService.getMealDetails(id)
            response.meals?.firstOrNull()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // ==========================================
    // SUPABASE AUTH OPERATIONS
    // ==========================================

    suspend fun register(email: String, password: String, name: String): Result<Profile> = withContext(Dispatchers.IO) {
        try {
            val client = SupabaseConfig.client
            // 1. Sign up user via Supabase Auth
            client.auth.signUpWith(Email) {
                this.email = email
                this.password = password
            }
            
            // 2. Retrieve user ID from registered user session or current user
            val userId = client.auth.currentUserOrNull()?.id 
                ?: return@withContext Result.failure(Exception("Registration successful, but user session not found."))

            // 3. Create profile entry in profiles table
            val profile = Profile(id = userId, nama = name, email = email, foto_url = "")
            client.postgrest.from("profiles").insert(profile)
            
            Result.success(profile)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    suspend fun login(email: String, password: String): Result<Profile> = withContext(Dispatchers.IO) {
        try {
            val client = SupabaseConfig.client
            // 1. Sign in user
            client.auth.signInWith(Email) {
                this.email = email
                this.password = password
            }

            val userId = client.auth.currentUserOrNull()?.id 
                ?: return@withContext Result.failure(Exception("Login successful, but user session not found."))

            // 2. Fetch corresponding profile
            val profile = client.postgrest.from("profiles").select {
                filter {
                    Profile::id eq userId
                }
            }.decodeList<Profile>().firstOrNull() ?: throw Exception("Profile not found")

            Result.success(profile)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    suspend fun logout(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            SupabaseConfig.client.auth.signOut()
            Result.success(Unit)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    suspend fun getCurrentUserProfile(): Profile? = withContext(Dispatchers.IO) {
        try {
            val client = SupabaseConfig.client
            val user = client.auth.currentUserOrNull() ?: return@withContext null
            
            client.postgrest.from("profiles").select {
                filter {
                    Profile::id eq user.id
                }
            }.decodeList<Profile>().firstOrNull()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun updateProfile(name: String, photoUrl: String): Result<Profile> = withContext(Dispatchers.IO) {
        try {
            val client = SupabaseConfig.client
            val user = client.auth.currentUserOrNull() 
                ?: return@withContext Result.failure(Exception("User session not found."))
            
            val updatedProfile = Profile(
                id = user.id,
                nama = name,
                email = user.email,
                foto_url = photoUrl
            )

            client.postgrest.from("profiles").update(updatedProfile) {
                filter {
                    Profile::id eq user.id
                }
            }

            Result.success(updatedProfile)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    // ==========================================
    // SUPABASE DATABASE FAVORITES CRUD
    // ==========================================

    suspend fun getFavorites(): List<Favorite> = withContext(Dispatchers.IO) {
        try {
            val client = SupabaseConfig.client
            val user = client.auth.currentUserOrNull() ?: return@withContext emptyList()

            client.postgrest.from("favorites").select {
                filter {
                    Favorite::user_id eq user.id
                }
            }.decodeList<Favorite>()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun addFavorite(recipeId: String, recipeName: String, recipeImage: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val client = SupabaseConfig.client
            val user = client.auth.currentUserOrNull() 
                ?: return@withContext Result.failure(Exception("User not authenticated."))

            val fav = Favorite(
                user_id = user.id,
                recipe_id = recipeId,
                recipe_name = recipeName,
                recipe_image = recipeImage
            )

            client.postgrest.from("favorites").insert(fav)
            Result.success(Unit)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    suspend fun removeFavorite(recipeId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val client = SupabaseConfig.client
            val user = client.auth.currentUserOrNull() 
                ?: return@withContext Result.failure(Exception("User not authenticated."))

            client.postgrest.from("favorites").delete {
                filter {
                    Favorite::user_id eq user.id
                    Favorite::recipe_id eq recipeId
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    suspend fun isFavorite(recipeId: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val client = SupabaseConfig.client
            val user = client.auth.currentUserOrNull() ?: return@withContext false

            val matches = client.postgrest.from("favorites").select {
                filter {
                    Favorite::user_id eq user.id
                    Favorite::recipe_id eq recipeId
                }
            }.decodeList<Favorite>()

            matches.isNotEmpty()
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}

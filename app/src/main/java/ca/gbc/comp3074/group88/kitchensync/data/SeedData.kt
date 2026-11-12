package ca.gbc.comp3074.group88.kitchensync.data

import androidx.room.withTransaction
import ca.gbc.comp3074.group88.kitchensync.models.CollectionRecipe
import ca.gbc.comp3074.group88.kitchensync.models.Ingredient
import ca.gbc.comp3074.group88.kitchensync.models.MealEntry
import ca.gbc.comp3074.group88.kitchensync.models.MealType
import ca.gbc.comp3074.group88.kitchensync.models.NutritionalGoal
import ca.gbc.comp3074.group88.kitchensync.models.Recipe
import ca.gbc.comp3074.group88.kitchensync.models.RecipeCollection
import ca.gbc.comp3074.group88.kitchensync.models.RecipeIngredient
import ca.gbc.comp3074.group88.kitchensync.models.StatusType
import ca.gbc.comp3074.group88.kitchensync.models.User
import java.time.LocalDate

// seed data for testing
// nutritional numbers are examples and not real values
object SeedData {

    suspend fun seed(database: AppDatabase) {
        // withTransaction = all saves together or none of it saves
        database.withTransaction {
            val today = LocalDate.now()

            // default user and goals
            database.userDao().insertUser(User(userID = 1, name = "User"))

            database.nutritionalGoalDao().insertNutritionalGoal(
                NutritionalGoal(
                    userID = 1,
                    calories = 2000,
                    protein = 150,
                    carbs = 250,
                    fat = 70
                )
            )

            // recipes seed data
            val breakfastID = database.recipeDao().insertRecipe(
                Recipe(
                    name = "English Breakfast",
                    imageURI = "",
                    cookTime = 30,
                    mealType = MealType.BREAKFAST,
                    difficulty = "Easy",
                    servings = 2,
                    calories = 550,
                    protein = 25,
                    carbs = 40,
                    fat = 30,
                    notes = "Great for weekends.",
                    instructions = "Cook the bacon.\nFry the eggs.\nToast the bread and serve."
                )
            ).toInt()

            val oatmealID = database.recipeDao().insertRecipe(
                Recipe(
                    name = "Oatmeal with Berries",
                    imageURI = "",
                    cookTime = 10,
                    mealType = MealType.BREAKFAST,
                    difficulty = "Easy",
                    servings = 1,
                    calories = 320,
                    protein = 10,
                    carbs = 55,
                    fat = 7,
                    notes = "Use any berries you have.",
                    instructions = "Cook the oats with the milk.\nPour into a bowl.\nTop with the berries."
                )
            ).toInt()

            val saladID = database.recipeDao().insertRecipe(
                Recipe(
                    name = "Garden Salad + Grilled Chicken",
                    imageURI = "",
                    cookTime = 30,
                    mealType = MealType.LUNCH,
                    difficulty = "Easy",
                    servings = 1,
                    calories = 400,
                    protein = 35,
                    carbs = 15,
                    fat = 18,
                    notes = "Add any vegetables you have.",
                    instructions = "Grill the chicken.\nChop the vegetables.\nSlice the chicken and serve over the salad."
                )
            ).toInt()

            val wrapID = database.recipeDao().insertRecipe(
                Recipe(
                    name = "Chicken Caesar Wrap",
                    imageURI = "",
                    cookTime = 15,
                    mealType = MealType.LUNCH,
                    difficulty = "Easy",
                    servings = 1,
                    calories = 520,
                    protein = 35,
                    carbs = 42,
                    fat = 22,
                    notes = "Good for leftover chicken.",
                    instructions = "Slice the cooked chicken.\nToss with the lettuce and dressing.\nRoll it all in the tortilla."
                )
            ).toInt()

            val sinigangID = database.recipeDao().insertRecipe(
                Recipe(
                    name = "Lechon Kawali Sinigang",
                    imageURI = "",
                    cookTime = 50,
                    mealType = MealType.DINNER,
                    difficulty = "Easy",
                    servings = 4,
                    calories = 450,
                    protein = 25,
                    carbs = 20,
                    fat = 28,
                    notes = "Serve with rice.",
                    instructions = "Simmer the tomato and onion.\nAdd the vegetables and fish sauce.\nAdd the lechon and serve hot."
                )
            ).toInt()

            val spaghettiID = database.recipeDao().insertRecipe(
                Recipe(
                    name = "Spaghetti Bolognese",
                    imageURI = "",
                    cookTime = 45,
                    mealType = MealType.DINNER,
                    difficulty = "Medium",
                    servings = 4,
                    calories = 650,
                    protein = 32,
                    carbs = 75,
                    fat = 22,
                    notes = "Freezes well.",
                    instructions = "Brown the beef.\nAdd the sauce and simmer.\nCook the spaghetti and serve with the sauce."
                )
            ).toInt()

            val cheesecakeID = database.recipeDao().insertRecipe(
                Recipe(
                    name = "Cheesecake",
                    imageURI = "",
                    cookTime = 310,
                    mealType = MealType.DESSERT,
                    difficulty = "Medium",
                    servings = 4,
                    calories = 300,
                    protein = 6,
                    carbs = 28,
                    fat = 18,
                    notes = "Chill overnight if you can.",
                    instructions = "Press the crust into a pan.\nMix and pour in the filling.\nBake, then chill before serving."
                )
            ).toInt()

            val appleID = database.recipeDao().insertRecipe(
                Recipe(
                    name = "Apple with Peanut Butter",
                    imageURI = "",
                    cookTime = 5,
                    mealType = MealType.SNACK,
                    difficulty = "Easy",
                    servings = 1,
                    calories = 200,
                    protein = 5,
                    carbs = 25,
                    fat = 9,
                    notes = "Quick snack.",
                    instructions = "Slice the apple.\nServe with the peanut butter."
                )
            ).toInt()

            // ingredients seed data, updated for version 3 DB changes

            // Helper function to create an ingredient and link it to a recipe
            suspend fun addIngredientToRecipe(
                recipeID: Int,
                name: String,
                quantity: Double,
                unit: String
            ) {
                // Create the ingredient
                val ingredientID = database.ingredientDao().insertIngredient(
                    Ingredient(
                        name = name,
                        caloriesPerServing = null,
                        proteinPerServing = null,
                        carbsPerServing = null,
                        fatPerServing = null
                    )
                ).toInt()

                // Link the ingredient to its recipe with the appropriate quantity and unit
                database.recipeIngredientDao().addRecipeIngredient(
                    RecipeIngredient(
                        recipeID = recipeID,
                        ingredientID = ingredientID,
                        quantity = quantity,
                        unit = unit
                    )
                )
            }

            // English Breakfast
            addIngredientToRecipe(breakfastID, "Eggs", 2.0, "pieces")
            addIngredientToRecipe(breakfastID, "Bacon", 3.0, "strips")
            addIngredientToRecipe(breakfastID, "Toast", 2.0, "slices")

            // Oatmeal with Berries
            addIngredientToRecipe(oatmealID, "Rolled oats", 0.5, "cup")
            addIngredientToRecipe(oatmealID, "Milk", 1.0, "cup")
            addIngredientToRecipe(oatmealID, "Berries", 0.5, "cup")

            // Garden Salad + Grilled Chicken
            addIngredientToRecipe(saladID, "Chicken breast", 200.0, "g")
            addIngredientToRecipe(saladID, "Lettuce", 1.0, "cup")
            addIngredientToRecipe(saladID, "Tomatoes", 2.0, "pieces")

            // Chicken Caesar Wrap
            addIngredientToRecipe(wrapID, "Cooked chicken", 150.0, "g")
            addIngredientToRecipe(wrapID, "Tortilla", 1.0, "piece")
            addIngredientToRecipe(wrapID, "Caesar dressing", 2.0, "tbsp")

            // Lechon Kawali Sinigang
            addIngredientToRecipe(sinigangID, "Lechon", 1.0, "lb")
            addIngredientToRecipe(sinigangID, "Tomato", 2.0, "pieces")
            addIngredientToRecipe(sinigangID, "Fish sauce", 1.0, "tbsp")

            // Spaghetti Bolognese
            addIngredientToRecipe(spaghettiID, "Spaghetti", 400.0, "g")
            addIngredientToRecipe(spaghettiID, "Ground beef", 500.0, "g")
            addIngredientToRecipe(spaghettiID, "Pasta sauce", 3.0, "cups")

            // Cheesecake
            addIngredientToRecipe(cheesecakeID, "Cream cheese", 500.0, "g")
            addIngredientToRecipe(cheesecakeID, "Sugar", 1.0, "cup")
            addIngredientToRecipe(cheesecakeID, "Graham crumbs", 2.0, "cups")

            // Apple with Peanut Butter
            addIngredientToRecipe(appleID, "Apple", 1.0, "piece")
            addIngredientToRecipe(appleID, "Peanut butter", 2.0, "tbsp")

            // collections with 2 recipes
            val collectionID = database.recipeCollectionDao().insertCollection(
                RecipeCollection(name = "Quick Meals", tag = "Under 30 min")
            ).toInt()

            database.collectionRecipeDao().addRecipeToCollection(
                CollectionRecipe(collectionID = collectionID, recipeID = oatmealID)
            )
            database.collectionRecipeDao().addRecipeToCollection(
                CollectionRecipe(collectionID = collectionID, recipeID = wrapID)
            )

            // one logged meal and one planned meal for the day
            database.mealEntryDao().insertMealEntry(
                MealEntry(
                    userID = 1,
                    date = today,
                    mealType = MealType.BREAKFAST,
                    recipeID = breakfastID,
                    status = StatusType.LOGGED
                )
            )
            database.mealEntryDao().insertMealEntry(
                MealEntry(
                    userID = 1,
                    date = today,
                    mealType = MealType.DINNER,
                    recipeID = sinigangID,
                    status = StatusType.PLANNED
                )
            )
        }
    }
}
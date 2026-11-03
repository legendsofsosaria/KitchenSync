package ca.gbc.comp3074.group88.kitchensync.data

import androidx.room.withTransaction
import ca.gbc.comp3074.group88.kitchensync.models.CollectionRecipe
import ca.gbc.comp3074.group88.kitchensync.models.Ingredient
import ca.gbc.comp3074.group88.kitchensync.models.MealEntry
import ca.gbc.comp3074.group88.kitchensync.models.MealType
import ca.gbc.comp3074.group88.kitchensync.models.NutritionalGoal
import ca.gbc.comp3074.group88.kitchensync.models.Recipe
import ca.gbc.comp3074.group88.kitchensync.models.RecipeCollection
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
                    goalName = "Daily Goal",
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

            // ingredients seed data
            listOf(
                Ingredient(recipeID = breakfastID, name = "Eggs", quantity = 2f, unit = "pieces"),
                Ingredient(recipeID = breakfastID, name = "Bacon", quantity = 3f, unit = "strips"),
                Ingredient(recipeID = breakfastID, name = "Toast", quantity = 2f, unit = "slices"),
                Ingredient(recipeID = oatmealID, name = "Rolled oats", quantity = 0.5f, unit = "cup"),
                Ingredient(recipeID = oatmealID, name = "Milk", quantity = 1f, unit = "cup"),
                Ingredient(recipeID = oatmealID, name = "Berries", quantity = 0.5f, unit = "cup"),
                Ingredient(recipeID = saladID, name = "Chicken breast", quantity = 200f, unit = "g"),
                Ingredient(recipeID = saladID, name = "Lettuce", quantity = 1f, unit = "cup"),
                Ingredient(recipeID = saladID, name = "Tomatoes", quantity = 2f, unit = "pieces"),
                Ingredient(recipeID = wrapID, name = "Cooked chicken", quantity = 150f, unit = "g"),
                Ingredient(recipeID = wrapID, name = "Tortilla", quantity = 1f, unit = "piece"),
                Ingredient(recipeID = wrapID, name = "Caesar dressing", quantity = 2f, unit = "tbsp"),
                Ingredient(recipeID = sinigangID, name = "Lechon", quantity = 1f, unit = "lb"),
                Ingredient(recipeID = sinigangID, name = "Tomato", quantity = 2f, unit = "pieces"),
                Ingredient(recipeID = sinigangID, name = "Fish sauce", quantity = 1f, unit = "tbsp"),
                Ingredient(recipeID = spaghettiID, name = "Spaghetti", quantity = 400f, unit = "g"),
                Ingredient(recipeID = spaghettiID, name = "Ground beef", quantity = 500f, unit = "g"),
                Ingredient(recipeID = spaghettiID, name = "Pasta sauce", quantity = 3f, unit = "cups"),
                Ingredient(recipeID = cheesecakeID, name = "Cream cheese", quantity = 500f, unit = "g"),
                Ingredient(recipeID = cheesecakeID, name = "Sugar", quantity = 1f, unit = "cup"),
                Ingredient(recipeID = cheesecakeID, name = "Graham crumbs", quantity = 2f, unit = "cups"),
                Ingredient(recipeID = appleID, name = "Apple", quantity = 1f, unit = "piece"),
                Ingredient(recipeID = appleID, name = "Peanut butter", quantity = 2f, unit = "tbsp")
            ).forEach { ingredient ->
                database.ingredientDao().insertIngredient(ingredient)
            }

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
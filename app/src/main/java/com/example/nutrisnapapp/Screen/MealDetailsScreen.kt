package com.example.nutrisnapapp.Screen


import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.navigation.NavController
import com.example.nutrisnapapp.R
import com.example.nutrisnapapp.data.model.IngredientInfo
import com.example.nutrisnapapp.data.model.Meal
import com.example.nutrisnapapp.data.model.NutritionFacts
import kotlin.math.roundToInt


@Composable
fun MealDetailScreen(meal: Meal, navController: NavController) {
    Column(modifier = Modifier.background(Color(0xFFa8e1d3).copy(alpha = 0.5f))) {
        AllContent(meal, onClose = { navController.popBackStack() })
        Spacer(modifier = Modifier.height(10.dp))
        MealDetailComponent(meal)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MealDetailComponent(meal: Meal) {
    Box(
        modifier = Modifier
            .background(
                Color(0xFFffddb0),
                shape = RoundedCornerShape(topStart = 60.dp, topEnd = 60.dp)
            )
            .padding(10.dp)
            .fillMaxHeight()
    ) {
        // Use verticalScroll on the Column for standard scrolling behavior
        Column(
            modifier = Modifier
                .padding(15.dp)

        ) {

            Text(
                meal.summary,
                style = MaterialTheme.typography.bodyMediumEmphasized,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black,
                fontSize = 16.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            // MODIFICATION: Use a Row to place nutrition and ingredients side-by-side.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp) // Adds space between the two columns
            ) {
                // Column for Nutrition Values (takes 50% of the width)
                Column(modifier = Modifier.weight(1f)) {
                    NutrientInfoSection(nutritionFacts = meal.nutrition_facts, meal = meal)
                }

                // Column for Ingredients (takes the other 50% of the width)
                Column(modifier = Modifier.weight(1f)) {
                    meal.ingredients?.let { ingredients ->
                        if (ingredients.isNotEmpty()) {
                            IngredientsList(ingredients = ingredients)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AllContent(meal: Meal, onClose: () -> Unit) {
    Box {
        ProductBackground(
            modifier = Modifier
                .fillMaxWidth()
                .height(400.dp)
        )

        Content(
            meal = meal,
            onCloseClick = onClose,
            modifier = Modifier
                .statusBarsPadding()
                .padding(top = 0.dp)
        )
    }
}

@Composable
private fun ProductBackground(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(
                color = Color(0xFFa8e1d3).copy(alpha = 0.1f),
                shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)
            )
    )
}

@Composable
fun Content(meal: Meal, modifier: Modifier, onCloseClick: () -> Unit) {
    ConstraintLayout(modifier.fillMaxWidth()) {
        val (actionBar, highlights, productImg) = createRefs()

        ActionBar(
            headline = meal.food_item,
            onClose = onCloseClick,
            modifier = Modifier
                .padding(horizontal = 19.dp)
                .constrainAs(actionBar) {
                    top.linkTo(parent.top)
                }
        )
        Image(
            painter = painterResource(id = R.drawable._561652_background_removed),
            contentDescription = null,
            contentScale = ContentScale.FillHeight,

            modifier = Modifier
                .height(256.dp)
                .constrainAs(productImg) {
                    end.linkTo(parent.end)
                    top.linkTo(anchor = actionBar.bottom, margin = 20.dp)
                }
                .size(300.dp)
                .scale(1.5f)
        )
        ProductHighlights(
            meal = meal,
            modifier = Modifier.constrainAs(highlights) {
                start.linkTo(anchor = parent.start, margin = 13.dp)
                top.linkTo(productImg.top)
            }
        )
    }
}

@Composable
private fun ActionBar(
    modifier: Modifier = Modifier,
    headline: String,
    onClose: () -> Unit

) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(headline, style = MaterialTheme.typography.titleLarge, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
        CloseButton(onClick = onClose)

    }

}

@Composable
private fun CloseButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.size(44.dp),
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.secondary
    ) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_close),
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
fun ProductHighlights(
    modifier: Modifier = Modifier,
    meal: Meal
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // FIX: Added null safety to prevent crashes if data is missing.
        Highlight(text = "Fat: ${meal.nutrition_facts.total_fat_g}g", color = Color.Red.copy(alpha = 0.5f), value = meal.nutrition_facts.total_fat_g?.toInt() ?: 0)
        Highlight(text = "Carbs: ${meal.nutrition_facts.total_carbohydrate_g}g", color = Color.Red.copy(alpha = 0.5f), value = meal.nutrition_facts.total_carbohydrate_g?.toInt() ?: 0)
        Highlight(text = "Protein: ${meal.nutrition_facts.protein_g}g", color = Color.Red.copy(alpha = 0.5f), value = meal.nutrition_facts.protein_g?.toInt() ?: 0)
        Highlight(text = "Calories: ${meal.calories}kcal", color = Color.Red.copy(alpha = 0.5f), value = meal.calories ?: 0)
    }
}

@Composable
private fun Highlight(
    modifier: Modifier = Modifier,
    text: String,
    color: Color,
    value: Int
) {
    val progress = value.toFloat() / 100f
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(percent = 50),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f) // Make it slightly transparent
    ) {
        Box(
            modifier = Modifier.padding(
                vertical = 8.dp,
                horizontal = 12.dp
            )
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.width(10.dp))

                Box(contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.size(43.dp),
                        color = color,
                        strokeWidth = ProgressIndicatorDefaults.CircularStrokeWidth,
                        trackColor = ProgressIndicatorDefaults.circularTrackColor,
                        strokeCap = ProgressIndicatorDefaults.CircularDeterminateStrokeCap,
                    )
                    Text(
                        text = "$value",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
fun IngredientsList(ingredients: List<IngredientInfo>) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Ingredients",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        Column(verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.verticalScroll(rememberScrollState())) {
            ingredients.forEach { ingredient ->
                IngredientItem(ingredient = ingredient)
            }
        }
    }
}

@Composable
fun NutrientInfoSection(nutritionFacts: NutritionFacts, meal: Meal) {
    Card(
        modifier = Modifier.fillMaxWidth().fillMaxHeight(.7f),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Nutrition",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                // FIX: Added null safety to prevent crashes
                NutrientInfoItem(
                    name = "Protein",
                    value = nutritionFacts.protein_g?.toFloat() ?: 0f,
                    unit = "g",
                    goal = 100f,
                    color = Color(0xFF4CAF50) // Green
                )
                NutrientInfoItem(
                    name = "Fiber",
                    value = nutritionFacts.dietary_fiber_g?.toFloat() ?: 0f,
                    unit = "g",
                    goal = 100f,
                    color = Color(0xFF4CAF50)
                )
                NutrientInfoItem(
                    name = "Salt",
                    value = (nutritionFacts.sodium_mg / 100.0).toFloat(),
                    unit = "g",
                    goal = 100f,
                    color = Color(0xFF4CAF50)
                )
                NutrientInfoItem(
                    name = "Sugar",
                    value = nutritionFacts.total_sugars_g?.toFloat() ?: 0f,
                    unit = "g",
                    goal = 100f,
                    color = Color(0xFF4CAF50)
                )
                NutrientInfoItem(
                    name = "Saturates",
                    value = nutritionFacts.saturated_fat_g?.toFloat() ?: 0f,
                    unit = "g",
                    goal = 100f,
                    color = Color(0xFF4CAF50)
                )
                NutrientInfoItem(
                    name = "Fat",
                    value = nutritionFacts.total_fat_g?.toFloat() ?: 0f,
                    unit = "g",
                    goal = 100f,
                    color = Color(0xFFF44336) // Red for fat
                )
            }
        }
    }
}


@Composable
fun NutrientInfoItem(
    name: String,
    value: Float,
    unit: String,
    goal: Float,
    color: Color
) {
    val progress = if (goal > 0) (value / goal).coerceIn(0f, 1f) else 0f

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "${value.roundToInt()}$unit",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
        }
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = color,
            trackColor = color.copy(alpha = 0.2f)
        )
    }
}

@Composable
fun IngredientItem(ingredient: IngredientInfo) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F4C3).copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
//            Icon(
//                imageVector = Icons.Default.Build,
//                contentDescription = ingredient.name,
//                modifier = Modifier
//                    .size(56.dp)
//                    .background(Color.White, CircleShape)
//                    .padding(8.dp),
//                tint = MaterialTheme.colorScheme.primary
//            )

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = ingredient.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = ingredient.info,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
package fi.oamk.calories

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// App colors
private val AppColors = lightColorScheme(
    primary = Color(0xFF304878),
    secondary = Color(0xFF304878),
    background = Color(0xFFFAF9FF),
    surface = Color(0xFFFAF9FF)
)

// Main activity where the app starts
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme(colorScheme = AppColors) {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = MaterialTheme.colorScheme.background
                ) { innerPadding ->
                    CalorieApp(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

// Main composable that stores all app data and displays the UI
@Composable
fun CalorieApp(modifier: Modifier = Modifier) {

    // State variables for user input and calculation result
    var weightInput by remember { mutableStateOf("80") }
    val weight = weightInput.toIntOrNull() ?: 0

    var male by remember { mutableStateOf(true) }
    var intensity by remember { mutableStateOf(1.3f) }
    var result by remember { mutableIntStateOf(0) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        // App title
        Heading("Calories")

        // Weight input field
        WeightField(
            weightInput = weightInput,
            onValueChange = { weightInput = it }
        )

        // Gender selection
        GenderChoices(
            male = male,
            setGenderMale = { male = it }
        )

        // Physical activity selection
        IntensityList(
            onIntensitySelected = { intensity = it }
        )

        // Displays the calculated calories
        Text(
            text = result.toString(),
            color = MaterialTheme.colorScheme.secondary,
            fontWeight = FontWeight.Bold
        )

        // Button that calculates the result
        Calculation(
            male = male,
            weight = weight,
            intensity = intensity,
            setResult = { result = it }
        )
    }
}

// Displays the app heading
@Composable
fun Heading(title: String) {
    Text(
        text = title,
        fontSize = 24.sp,
        textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp, bottom = 16.dp)
    )
}

// Text field where the user enters their weight
@Composable
fun WeightField(
    weightInput: String,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = weightInput,
        onValueChange = {
            // Only allow numbers in the weight field
            if (it.isEmpty() || it.all { char -> char.isDigit() }) {
                onValueChange(it)
            }
        },
        label = { Text("Enter weight") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

// Radio buttons for selecting gender
@Composable
fun GenderChoices(
    male: Boolean,
    setGenderMale: (Boolean) -> Unit
) {
    Column {

        // Male option
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = male,
                onClick = { setGenderMale(true) }
            )
            Text(
                text = "Male",
                modifier = Modifier.clickable {
                    setGenderMale(true)
                }
            )
        }

        // Female option
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = !male,
                onClick = { setGenderMale(false) }
            )
            Text(
                text = "Female",
                modifier = Modifier.clickable {
                    setGenderMale(false)
                }
            )
        }
    }
}

// Dropdown menu for selecting activity intensity
@Composable
fun IntensityList(
    onIntensitySelected: (Float) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var selectedText by remember { mutableStateOf("Light") }
    var textFieldSize by remember { mutableStateOf(Size.Zero) }

    // Used to convert the text field width into dp
    val density = LocalDensity.current

    // Available activity levels
    val items = listOf(
        "Light",
        "Usual",
        "Moderate",
        "Hard",
        "Very hard"
    )

    Column {

        // Text field that displays the selected activity level
        OutlinedTextField(
            readOnly = true,
            value = selectedText,
            onValueChange = {},
            label = { Text("Select intensity") },
            trailingIcon = {
                Text(
                    text = if (expanded) "⌃" else "⌄",
                    modifier = Modifier
                        .clickable {
                            expanded = !expanded
                        }
                        .padding(horizontal = 12.dp),
                    fontSize = 20.sp
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                // Save the text field size for the dropdown menu
                .onGloballyPositioned { coordinates ->
                    textFieldSize = Size(
                        coordinates.size.width.toFloat(),
                        coordinates.size.height.toFloat()
                    )
                }
                .clickable {
                    expanded = true
                }
        )

        // Dropdown menu appears when expanded is true
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
            },
            modifier = Modifier.width(
                with(density) {
                    textFieldSize.width.toDp()
                }
            )
        ) {

            // Go through all activity level options
            items.forEach { item ->

                // Each activity level has its own multiplier
                val intensity = when (item) {
                    "Light" -> 1.3f
                    "Usual" -> 1.5f
                    "Moderate" -> 1.7f
                    "Hard" -> 2.0f
                    "Very hard" -> 2.2f
                    else -> 0.0f
                }

                DropdownMenuItem(
                    text = {
                        Text(item)
                    },
                    onClick = {
                        // Update the selected intensity
                        onIntensitySelected(intensity)
                        selectedText = item
                        expanded = false
                    }
                )
            }
        }
    }
}

// Calculates calorie consumption when the button is clicked
@Composable
fun Calculation(
    male: Boolean,
    weight: Int,
    intensity: Float,
    setResult: (Int) -> Unit
) {
    Button(
        onClick = {

            // Use a different formula depending on gender
            if (male) {
                setResult(
                    ((879 + 10.2 * weight) * intensity).toInt()
                )
            } else {
                setResult(
                    ((795 + 7.18 * weight) * intensity).toInt()
                )
            }
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(text = "CALCULATE")
    }
}

@Preview(showBackground = true)
@Composable
fun CalorieAppPreview() {
    MaterialTheme(colorScheme = AppColors) {
        CalorieApp()
    }
}

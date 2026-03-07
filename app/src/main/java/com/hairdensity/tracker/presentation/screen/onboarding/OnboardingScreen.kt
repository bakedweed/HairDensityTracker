package com.hairdensity.tracker.presentation.screen.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.hairdensity.tracker.domain.model.Gender
import com.hairdensity.tracker.domain.model.HairColor
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
    onComplete: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Setup Your Profile") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                LinearProgressIndicator(
                    progress = { (uiState.currentStep + 1).toFloat() / uiState.totalSteps },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp)
                )

                Text(
                    text = "Step ${uiState.currentStep + 1} of ${uiState.totalSteps}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(24.dp))

                AnimatedContent(targetState = uiState.currentStep, label = "step") { step ->
                    when (step) {
                        0 -> NameStep(name = uiState.name, onNameChanged = viewModel::setName)
                        1 -> GenderStep(selectedGender = uiState.gender, onGenderSelected = viewModel::setGender)
                        2 -> AgeStep(age = uiState.age, onAgeChanged = viewModel::setAge)
                        3 -> TreatmentStep(
                            startDate = uiState.treatmentStartDate,
                            onDateSelected = viewModel::setTreatmentStartDate,
                            treatmentType = uiState.treatmentType,
                            onTreatmentTypeChanged = viewModel::setTreatmentType
                        )
                        4 -> HairColorStep(selectedColor = uiState.hairColor, onColorSelected = viewModel::setHairColor)
                    }
                }

                if (uiState.error != null) {
                    Text(
                        text = uiState.error!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (uiState.currentStep > 0) {
                    OutlinedButton(onClick = viewModel::previousStep) { Text("Back") }
                } else {
                    Spacer(modifier = Modifier)
                }

                if (uiState.currentStep < uiState.totalSteps - 1) {
                    Button(onClick = viewModel::nextStep, enabled = uiState.isStepValid) {
                        Text("Next")
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, null, Modifier.padding(start = 4.dp))
                    }
                } else {
                    Button(
                        onClick = { viewModel.saveProfile(onComplete) },
                        enabled = uiState.isStepValid && !uiState.isLoading
                    ) {
                        Icon(Icons.Default.Check, null, Modifier.padding(end = 4.dp))
                        Text("Get Started")
                    }
                }
            }
        }
    }
}

@Composable
private fun NameStep(name: String, onNameChanged: (String) -> Unit) {
    Column {
        Text("What's your name?", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Used to identify this profile",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
        )
        OutlinedTextField(
            value = name,
            onValueChange = onNameChanged,
            label = { Text("Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun GenderStep(selectedGender: Gender?, onGenderSelected: (Gender) -> Unit) {
    Column {
        Text("What is your gender?", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Helps calibrate the analysis for typical hair patterns",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
        )
        Column(Modifier.selectableGroup()) {
            Gender.entries.forEach { gender ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = selectedGender == gender,
                            onClick = { onGenderSelected(gender) },
                            role = Role.RadioButton
                        )
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = selectedGender == gender, onClick = null)
                    Text(
                        text = gender.name.lowercase().replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(start = 16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AgeStep(age: String, onAgeChanged: (String) -> Unit) {
    Column {
        Text("How old are you?", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Age helps contextualize your hair density measurements",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
        )
        OutlinedTextField(
            value = age,
            onValueChange = { if (it.length <= 3 && it.all { c -> c.isDigit() }) onAgeChanged(it) },
            label = { Text("Age") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TreatmentStep(
    startDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    treatmentType: String,
    onTreatmentTypeChanged: (String) -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }

    Column {
        Text("Treatment Details", style = MaterialTheme.typography.headlineMedium)
        Text(
            "When did you start your hair treatment?",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
        )
        OutlinedButton(onClick = { showDatePicker = true }, modifier = Modifier.fillMaxWidth()) {
            Text("Start Date: $startDate")
        }
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = treatmentType,
            onValueChange = onTreatmentTypeChanged,
            label = { Text("Treatment Type (optional)") },
            placeholder = { Text("e.g., Minoxidil, Finasteride, PRP...") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        if (showDatePicker) {
            val datePickerState = rememberDatePickerState(
                initialSelectedDateMillis = startDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
            )
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            onDateSelected(Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate())
                        }
                        showDatePicker = false
                    }) { Text("OK") }
                },
                dismissButton = {
                    TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
                }
            ) { DatePicker(state = datePickerState) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HairColorStep(selectedColor: HairColor, onColorSelected: (HairColor) -> Unit) {
    Column {
        Text("What is your hair color?", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Hair color determines which analysis strategy works best",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HairColor.entries.forEach { color ->
                FilterChip(
                    selected = selectedColor == color,
                    onClick = { onColorSelected(color) },
                    label = { Text(color.displayName) }
                )
            }
        }
    }
}

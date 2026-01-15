package com.example.watercontrol

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.watercontrol.ui.theme.WaterControlTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WaterControlTheme {
                val navController = rememberNavController()
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NavHost(navController = navController, startDestination = "main") {
                        composable("main") { MainScreen(navController) }
                        composable("history") { HistoryScreen(onBackClick = { navController.popBackStack() }) }
                        composable("settings") { SettingsScreen(onBackClick = { navController.popBackStack() }) }
                    }
                }
            }
        }
    }
}


@Composable
fun MainScreen(navController: NavController, viewModel: WaterViewModel = viewModel()) {
    LaunchedEffect(Unit) { viewModel.refreshData() }

    val todayTotal by viewModel.todayTotal.collectAsState()
    val todayEntries by viewModel.todayEntries.collectAsState()
    val dailyGoal by viewModel.dailyGoal.collectAsState()
    val context = LocalContext.current
    var amountInput by rememberSaveable { mutableStateOf("") }
    val isInputValid = amountInput.toIntOrNull()?.let { it > 0 } ?: false
    val progress = if (dailyGoal > 0) (todayTotal.toFloat() / dailyGoal.toFloat()).coerceIn(0f, 1f) else 0f

    Box(modifier = Modifier.fillMaxSize().background(
        brush = Brush.verticalGradient(listOf(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f), Color.White))
    )) {

        Column(modifier = Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(text = stringResource(R.string.today_water), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                IconButton(onClick = { navController.navigate("settings") }) {
                    Icon(imageVector = Icons.Default.Settings, contentDescription = stringResource(R.string.settings), tint = MaterialTheme.colorScheme.primary)
                }
            }
            Spacer(modifier = Modifier.height(40.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                Icon(imageVector = Icons.Filled.WaterDrop, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(72.dp))
                Spacer(modifier = Modifier.width(16.dp))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "$todayTotal ${stringResource(R.string.ml)}", style = MaterialTheme.typography.displayLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text(text = "/ $dailyGoal ${stringResource(R.string.ml)}", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
            Box(modifier = Modifier.fillMaxWidth(0.9f).height(60.dp)) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(20.dp).align(Alignment.Center).clip(RoundedCornerShape(10.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                )
                Text(text = "${(progress * 100).toInt()}%", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.align(Alignment.Center))
            }
            Spacer(modifier = Modifier.height(40.dp))
            Text(text = stringResource(R.string.today_entries), style = MaterialTheme.typography.titleLarge, modifier = Modifier.align(Alignment.Start))
            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
                if (todayEntries.isEmpty()) {
                    item {
                        Text(text = stringResource(R.string.no_entries_today), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.fillMaxWidth().padding(32.dp), textAlign = TextAlign.Center)
                    }
                } else {
                    items(todayEntries) { entry ->
                        Card(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), elevation = CardDefaults.cardElevation(4.dp), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))) {
                            Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Filled.WaterDrop, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(text = entry.timestamp.toLocalTime().toString().substring(0, 5), style = MaterialTheme.typography.bodyLarge)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(text = "${entry.amount} ${stringResource(R.string.ml)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.width(16.dp))
                                    IconButton(onClick = { viewModel.deleteEntry(entry) }) {
                                        Icon(imageVector = Icons.Default.Delete, contentDescription = stringResource(R.string.delete), tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = amountInput,
                onValueChange = { if (it.all { char -> char.isDigit() }) amountInput = it },
                label = { Text(stringResource(R.string.enter_amount)) },
                suffix = { Text(stringResource(R.string.ml)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                isError = amountInput.isNotEmpty() && !isInputValid,
                supportingText = { if (amountInput.isNotEmpty() && !isInputValid) Text(stringResource(R.string.invalid_amount)) },
                modifier = Modifier.fillMaxWidth(0.85f)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(0.85f), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Button(
                    onClick = {
                        val amount = amountInput.toIntOrNull() ?: 0
                        if (amount > 0) {
                            viewModel.addWater(amount)
                            amountInput = ""
                            val msg = context.getString(R.string.added_success, amount)
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        }
                    },
                    enabled = isInputValid,
                    modifier = Modifier.weight(1f).height(52.dp)
                ) { Text(stringResource(R.string.add)) }
                OutlinedButton(onClick = { navController.navigate("history") }, modifier = Modifier.weight(1f).height(52.dp)) {
                    Text(stringResource(R.string.history))
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
            Text(text = stringResource(R.string.app_name), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun HistoryScreen(onBackClick: () -> Unit, viewModel: WaterViewModel = viewModel()) {
    val allDays by viewModel.allDays.collectAsState()
    Column(modifier = Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = stringResource(R.string.history_title), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(24.dp))
        if (allDays.isEmpty()) {
            Text(text = stringResource(R.string.no_history), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        } else {
            LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
                items(allDays) { day ->
                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), elevation = CardDefaults.cardElevation(2.dp)) {
                        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(text = day.date.toString(), style = MaterialTheme.typography.titleMedium)
                            Text(text = "${day.totalAmount} ${stringResource(R.string.ml)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = onBackClick) { Text(stringResource(R.string.back_to_main)) }
    }
}

@Composable
fun SettingsScreen(onBackClick: () -> Unit, viewModel: WaterViewModel = viewModel()) {
    var goalInput by rememberSaveable { mutableStateOf(viewModel.dailyGoal.value.toString()) }
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text(text = stringResource(R.string.settings), style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(48.dp))
        Text(text = stringResource(R.string.daily_goal_setting), style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(24.dp))
        OutlinedTextField(
            value = goalInput,
            onValueChange = { if (it.all { char -> char.isDigit() || char.isWhitespace() }) goalInput = it.trim() },
            label = { Text(stringResource(R.string.goal_in_ml)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(0.75f)
        )
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = {
                val newGoal = goalInput.toIntOrNull() ?: 2000
                if (newGoal in 500..10000) {
                    viewModel.setDailyGoal(newGoal)
                    viewModel.refreshData()
                    val msg = context.getString(R.string.goal_set_toast, newGoal)
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    onBackClick()
                } else {
                    Toast.makeText(context, context.getString(R.string.goal_error_toast), Toast.LENGTH_LONG).show()
                }
            },
            modifier = Modifier.fillMaxWidth(0.75f)
        ) { Text(stringResource(R.string.save)) }
        Spacer(modifier = Modifier.height(48.dp))
        OutlinedButton(onClick = onBackClick) { Text(stringResource(R.string.cancel_back)) }
    }
}
package com.example.financeandtaxcalculator.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import com.example.financeandtaxcalculator.*
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)


@Composable
fun MainScreen() {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Tax", "Discount", "Revenue", "Finance")

    Scaffold(
        topBar = {
            Column {
                CenterAlignedTopAppBar(
                    title = { Text("Finance Calculator", fontWeight = FontWeight.Bold) },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
                TabRow(selectedTabIndex = selectedTab) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = { Text(title) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            when (selectedTab) {
                0 -> TaxCalculatorScreen()
                1 -> DiscountCalculatorScreen()
                2 -> RevenueShareScreen()
                3 -> FinanceStatementScreen()
            }
        }
    }
}


@Composable
fun TaxCalculatorScreen() {
    var total by remember { mutableStateOf("") }
    var taxPercent by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<TaxResult?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Tax Calculator (Net Sales)", style = MaterialTheme.typography.headlineSmall)
        
        OutlinedTextField(
            value = total,
            onValueChange = { total = formatNumber(it) },
            label = { Text("Total Amount (example 22,000)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        
        OutlinedTextField(
            value = taxPercent,
            onValueChange = { taxPercent = it },
            label = { Text("Tax Percent (example 10)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        
        Button(
            onClick = {
                val t = total.replace(",", "").toDoubleOrNull() ?: 0.0
                val p = taxPercent.replace(",", "").toDoubleOrNull() ?: 0.0
                result = calculateTax(t, p)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Calculate")
        }

        result?.let {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Net Sales: ${String.format("%.2f", it.net_sales)}")
                    Text("Pajak (Rp): ${String.format("%.2f", it.pajak_rp)}")
                }
            }
        }
    }
}


@Composable
fun DiscountCalculatorScreen() {
    var discounts by remember { mutableStateOf("") }
    var totalBefore by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<DiscountResult?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Hierarchical Discount", style = MaterialTheme.typography.headlineSmall)

        OutlinedTextField(
            value = discounts,
            onValueChange = { discounts = it },
            label = { Text("Discounts % (comma separated, example 20,10)") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = totalBefore,
            onValueChange = { totalBefore = formatNumber(it) },
            label = { Text("Total Before Discount (example 100,000)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                val dList = discounts.split(",").mapNotNull { it.trim().toIntOrNull() }.toIntArray()
                val t = totalBefore.replace(",", "").toIntOrNull() ?: 0
                result = calculateHierarchicalDiscount(dList, t)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Calculate")
        }

        result?.let {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Total Diskon: ${it.total_diskon}")
                    Text("Harga Setelah Diskon: ${it.total_harga_setelah_diskon}")
                }
            }
        }
    }
}


@Composable
fun RevenueShareScreen() {
    var price by remember { mutableStateOf("") }
    var markup by remember { mutableStateOf("") }
    var share by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<RevenueShareResult?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Ojol Revenue Share", style = MaterialTheme.typography.headlineSmall)

        OutlinedTextField(
            value = price,
            onValueChange = { price = formatNumber(it) },
            label = { Text("Harga Sebelum Markup (example 10,000)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = markup,
            onValueChange = { markup = it },
            label = { Text("Markup % (example 20)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = share,
            onValueChange = { share = it },
            label = { Text("Share % (example 20)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                val p = price.replace(",", "").toDoubleOrNull() ?: 0.0
                val m = markup.replace(",", "").toDoubleOrNull() ?: 0.0
                val s = share.replace(",", "").toDoubleOrNull() ?: 0.0
                result = calculateRevenueShare(p, m, s)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Calculate")
        }

        result?.let {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Net Untuk Resto: ${String.format("%.2f", it.net_untuk_resto)}")
                    Text("Share Untuk Ojol: ${String.format("%.2f", it.share_untuk_ojol)}")
                }
            }
        }
    }
}


@Composable
fun FinanceStatementScreen() {
    // Default Data
    val uangMasuk = remember {
        listOf(
            FinanceIn(1, "2021-09-29", 350000),
            FinanceIn(2, "2021-10-01", 200000),
            FinanceIn(3, "2021-10-03", 300000),
            FinanceIn(4, "2021-10-05", 150000),
        )
    }
    val uangKeluar = remember {
        listOf(
            FinanceOut(1, "2021-09-30", 250000),
            FinanceOut(2, "2021-10-02", 100000),
            FinanceOut(3, "2021-10-04", 150000),
            FinanceOut(4, "2021-10-06", 50000),
        )
    }

    val statement = remember { generateFinanceStatement(uangMasuk, uangKeluar, startDate = "2021-10-01", endDate = "2021-10-06") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text("Finance Statement (1-6 Oct 2021)", style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(8.dp))
        }

        items(statement) { item ->
            Card(elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                ) {
                    Text("Date: ${item.date}", fontWeight = FontWeight.Bold)
                    Divider(modifier = Modifier.padding(vertical = 4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("In: ${item.amount_in}", color = MaterialTheme.colorScheme.primary)
                        Text("Out: ${item.amount_out}", color = MaterialTheme.colorScheme.error)
                    }
                    Text(
                        "Balance: ${item.balance}",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.align(Alignment.End)
                    )
                }
            }
        }
    }
}

fun formatNumber(input: String): String {
    if (input.isEmpty()) return ""
    // Remove existing commas to handle re-formatting
    val cleanString = input.replace(",", "")
    // Check if it's a valid number
    val number = cleanString.toDoubleOrNull() ?: return input
    // Format with commas, enforcing US symbols (comma for thousands, dot for decimal)
    // This prevents issues on devices with ID locale where dot is thousands separator
    val symbols = DecimalFormatSymbols(Locale.US)
    val formatter = DecimalFormat("#,###.##", symbols)
    return formatter.format(number)
}

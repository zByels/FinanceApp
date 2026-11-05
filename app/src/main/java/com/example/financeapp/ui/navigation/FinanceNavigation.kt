package com.example.financeapp.ui.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import kotlin.math.roundToLong
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.financeapp.data.datastore.AppSettings
import com.example.financeapp.data.remote.dto.AccountDto
import com.example.financeapp.data.remote.dto.CategoryDto
import com.example.financeapp.data.remote.dto.TransactionDto
import com.example.financeapp.ui.screens.catalog.FinanceUiState
import com.example.financeapp.ui.screens.catalog.FinanceViewModel
import com.example.financeapp.ui.screens.settings.SettingsViewModel
import java.text.NumberFormat
import java.util.Locale

private data class NavItem(val route: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)
private val navItems = listOf(
    NavItem("home", "Início", Icons.Filled.Home),
    NavItem("transactions", "Transações", Icons.Filled.ReceiptLong),
    NavItem("accounts", "Contas", Icons.Filled.AccountBalanceWallet),
    NavItem("categories", "Categorias", Icons.Filled.Category),
    NavItem("settings", "Config.", Icons.Filled.Settings)
)

@Composable
fun FinanceNavigation(
    sessionName: String,
    financeViewModel: FinanceViewModel,
    settingsViewModel: SettingsViewModel,
    onLogout: () -> Unit
) {
    val navController = rememberNavController()
    val state by financeViewModel.state.collectAsState()
    val settings by settingsViewModel.settings.collectAsState()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(state.error) {
        state.error?.let {
            snackbar.showSnackbar(it)
            financeViewModel.dismissError()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            NavigationBar {
                navItems.forEach { item ->
                    NavigationBarItem(
                        selected = currentRoute == item.route,
                        onClick = {
                            if (item.route == "home") {
                                navController.popBackStack("home", inclusive = false)
                            } else {
                                navController.navigate(item.route) {
                                    popUpTo("home") {
                                        inclusive = false
                                    }
                                    launchSingleTop = true
                                }
                            }
                        },
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(navController, startDestination = "home", modifier = Modifier.padding(padding)) {
            composable("home") {
                DashboardScreen(sessionName, state, onNavigate = { navController.navigate(it) })
            }
            composable("transactions") {
                TransactionsScreen(state, financeViewModel, settings.sortOrder)
            }
            composable("accounts") { AccountsScreen(state, financeViewModel) }
            composable("categories") { CategoriesScreen(state, financeViewModel) }
            composable("settings") { SettingsScreen(settings, settingsViewModel, sessionName, onLogout) }
        }
    }
}

@Composable
fun LoadingScreen() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
}

@Composable
private fun DashboardScreen(
    userName: String,
    state: FinanceUiState,
    onNavigate: (String) -> Unit
) {
    val income = state.transactions.filter { it.type.equals("INCOME", true) }.sumOf { it.amount }
    val expenses = state.transactions.filter { it.type.equals("EXPENSE", true) }.sumOf { it.amount }
    val balance = income - expenses
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
        Text("Olá, $userName", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("Aqui está o resumo das suas finanças.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(20.dp))
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp)) {
                Text("Saldo total", color = MaterialTheme.colorScheme.onPrimary)
                Text(brl(balance), style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(14.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column { Text("Entradas", color = MaterialTheme.colorScheme.onPrimary); Text(brl(income), color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.SemiBold) }
                    Column { Text("Saídas", color = MaterialTheme.colorScheme.onPrimary); Text(brl(expenses), color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.SemiBold) }
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        Text("Seus cadastros", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SummaryTile("Contas", state.accounts.size.toString(), Modifier.weight(1f))
            SummaryTile("Categorias", state.categories.size.toString(), Modifier.weight(1f))
            SummaryTile("Transações", state.transactions.size.toString(), Modifier.weight(1f))
        }
        Spacer(Modifier.height(18.dp))
        Text("Acesso rápido", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        Button(onClick = { onNavigate("transactions") }, modifier = Modifier.fillMaxWidth()) { Text("Gerenciar transações") }
        OutlinedButton(onClick = { onNavigate("accounts") }, modifier = Modifier.fillMaxWidth()) { Text("Gerenciar contas") }
        OutlinedButton(onClick = { onNavigate("categories") }, modifier = Modifier.fillMaxWidth()) { Text("Gerenciar categorias") }
        if (state.loading) { Spacer(Modifier.height(8.dp)); LinearProgressIndicator(Modifier.fillMaxWidth()) }
    }
}

@Composable
private fun SummaryTile(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier) { Column(Modifier.padding(12.dp)) { Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold); Text(label, style = MaterialTheme.typography.bodySmall) } }
}

@Composable
private fun TransactionsScreen(state: FinanceUiState, viewModel: FinanceViewModel, sortOrder: String) {
    var editing by remember { mutableStateOf<TransactionDto?>(null) }
    var showDialog by remember { mutableStateOf(false) }
    val list = when (sortOrder) {
        "maior_valor" -> state.transactions.sortedByDescending { it.amount }
        "menor_valor" -> state.transactions.sortedBy { it.amount }
        else -> state.transactions.sortedByDescending { it.date }
    }
    Scaffold(floatingActionButton = {
        FloatingActionButton(onClick = { editing = null; showDialog = true }) { Icon(Icons.Filled.Add, contentDescription = "Adicionar") }
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            Text("Transações", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(vertical = 16.dp))
            if (list.isEmpty() && !state.loading) Text("Nenhuma transação cadastrada. Toque em + para adicionar.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(list, key = { it.id }) { item ->
                    val category = state.categories.firstOrNull { it.id == item.categoryId }?.name ?: "Sem categoria"
                    val account = state.accounts.firstOrNull { it.id == item.accountId }?.name ?: "Sem conta"
                    Card(Modifier.fillMaxWidth()) {
                        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(item.description, fontWeight = FontWeight.SemiBold)
                                Text("$category · $account", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(item.date.replace('T', ' ').take(16), style = MaterialTheme.typography.labelSmall)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(brl(item.amount), color = if (item.type == "INCOME") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                                Row {
                                    IconButton(onClick = { editing = item; showDialog = true }) { Icon(Icons.Filled.Edit, contentDescription = "Editar") }
                                    IconButton(onClick = { viewModel.deleteTransaction(item.id) }) { Icon(Icons.Filled.Delete, contentDescription = "Excluir") }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    if (showDialog) TransactionDialog(
        initial = editing,
        categories = state.categories,
        accounts = state.accounts,
        onDismiss = { showDialog = false },
        onSave = { id, description, amount, type, categoryId, accountId ->
            viewModel.saveTransaction(id, description, amount, type, categoryId, accountId)
            showDialog = false
        }
    )
}


@Composable
private fun TransactionDialog(
    initial: TransactionDto?,
    categories: List<CategoryDto>,
    accounts: List<AccountDto>,
    onDismiss: () -> Unit,
    onSave: (Long, String, Double, String, Long?, Long?) -> Unit
) {
    var description by remember(initial?.id) {
        mutableStateOf(initial?.description.orEmpty())
    }

    var amountDigits by remember(initial?.id) {
        mutableStateOf(
            initial?.amount?.let {
                (it * 100).roundToLong().toString()
            }.orEmpty()
        )
    }

    var type by remember(initial?.id) {
        mutableStateOf(initial?.type ?: "EXPENSE")
    }

    var categoryId by remember(initial?.id) {
        mutableStateOf(initial?.categoryId ?: categories.firstOrNull()?.id)
    }

    var accountId by remember(initial?.id) {
        mutableStateOf(initial?.accountId ?: accounts.firstOrNull()?.id)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (initial == null) "Nova transação" else "Editar transação")
        },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Descrição") },
                    singleLine = true
                )

                OutlinedTextField(
                    value = formatAmountDigits(amountDigits),
                    onValueChange = { input ->
                        amountDigits = input
                            .filter { it.isDigit() }
                            .take(15)
                    },
                    label = { Text("Valor (R$)") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),
                    singleLine = true
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = type == "INCOME",
                        onClick = { type = "INCOME" },
                        label = { Text("Entrada") }
                    )

                    FilterChip(
                        selected = type == "EXPENSE",
                        onClick = { type = "EXPENSE" },
                        label = { Text("Saída") }
                    )
                }

                if (categories.isNotEmpty()) {
                    ChoicePicker(
                        "Categoria",
                        categoryId,
                        categories.map { it.id to it.name }
                    ) {
                        categoryId = it
                    }
                }

                if (accounts.isNotEmpty()) {
                    ChoicePicker(
                        "Conta",
                        accountId,
                        accounts.map { it.id to it.name }
                    ) {
                        accountId = it
                    }
                }

                if (categories.isEmpty() || accounts.isEmpty()) {
                    Text(
                        "Cadastre ao menos uma categoria e uma conta para vincular a transação.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val amountValue =
                        (amountDigits.toLongOrNull() ?: 0L) / 100.0

                    onSave(
                        initial?.id ?: 0L,
                        description,
                        amountValue,
                        type,
                        categoryId,
                        accountId
                    )
                }
            ) {
                Text("Salvar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}


@Composable
private fun AccountsScreen(state: FinanceUiState, viewModel: FinanceViewModel) {
    var editing by remember { mutableStateOf<AccountDto?>(null) }
    var showDialog by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Contas", style = MaterialTheme.typography.headlineMedium)
            Button(onClick = { editing = null; showDialog = true }) { Icon(Icons.Filled.Add, null); Text("Adicionar") }
        }
        Spacer(Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.accounts, key = { it.id }) { account ->
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) { Text(account.name, fontWeight = FontWeight.SemiBold); Text(account.type, style = MaterialTheme.typography.bodySmall); Text("Saldo inicial: ${brl(account.balance)}", style = MaterialTheme.typography.bodySmall) }
                        IconButton(onClick = { editing = account; showDialog = true }) { Icon(Icons.Filled.Edit, null) }
                        IconButton(onClick = { viewModel.deleteAccount(account.id) }) { Icon(Icons.Filled.Delete, null) }
                    }
                }
            }
        }
    }
    if (showDialog) AccountDialog(editing, onDismiss = { showDialog = false }) { id, name, type, balance -> viewModel.saveAccount(id, name, type, balance); showDialog = false }
}

@Composable
private fun AccountDialog(initial: AccountDto?, onDismiss: () -> Unit, onSave: (Long, String, String, Double) -> Unit) {
    var name by remember(initial?.id) { mutableStateOf(initial?.name.orEmpty()) }
    var type by remember(initial?.id) { mutableStateOf(initial?.type ?: "Corrente") }
    var balance by remember(initial?.id) { mutableStateOf(initial?.balance?.toString() ?: "0") }
    AlertDialog(onDismissRequest = onDismiss, title = { Text(if (initial == null) "Nova conta" else "Editar conta") },
        text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(name, { name = it }, label = { Text("Nome da conta") }, singleLine = true)
            OutlinedTextField(balance, { balance = it.replace(',', '.') }, label = { Text("Saldo inicial") }, singleLine = true)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Corrente", "Poupança", "Dinheiro", "Carteira").forEach { option -> FilterChip(type == option, { type = option }, label = { Text(option) }) }
            }
        } },
        confirmButton = { TextButton(onClick = { onSave(initial?.id ?: 0L, name, type, balance.toDoubleOrNull() ?: 0.0) }) { Text("Salvar") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } })
}

@Composable
private fun CategoriesScreen(state: FinanceUiState, viewModel: FinanceViewModel) {
    var editing by remember { mutableStateOf<CategoryDto?>(null) }
    var showDialog by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Categorias", style = MaterialTheme.typography.headlineMedium)
            Button(onClick = { editing = null; showDialog = true }) { Icon(Icons.Filled.Add, null); Text("Adicionar") }
        }
        Spacer(Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.categories, key = { it.id }) { category ->
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(category.name, Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                        IconButton(onClick = { editing = category; showDialog = true }) { Icon(Icons.Filled.Edit, null) }
                        IconButton(onClick = { viewModel.deleteCategory(category.id) }) { Icon(Icons.Filled.Delete, null) }
                    }
                }
            }
        }
    }
    if (showDialog) CategoryDialog(editing, onDismiss = { showDialog = false }) { id, name -> viewModel.saveCategory(id, name); showDialog = false }
}

@Composable
private fun CategoryDialog(initial: CategoryDto?, onDismiss: () -> Unit, onSave: (Long, String) -> Unit) {
    var name by remember(initial?.id) { mutableStateOf(initial?.name.orEmpty()) }
    AlertDialog(onDismissRequest = onDismiss, title = { Text(if (initial == null) "Nova categoria" else "Editar categoria") },
        text = { OutlinedTextField(name, { name = it }, label = { Text("Nome") }, singleLine = true) },
        confirmButton = { TextButton(onClick = { onSave(initial?.id ?: 0L, name) }) { Text("Salvar") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } })
}

@Composable
private fun SettingsScreen(settings: AppSettings, viewModel: SettingsViewModel, userName: String, onLogout: () -> Unit) {
    var displayName by remember(settings.displayName) { mutableStateOf(settings.displayName) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Configurações", style = MaterialTheme.typography.headlineMedium)
        Text("Personalize sua experiência no FinanceApp.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        OutlinedTextField(displayName, { displayName = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Nome exibido") }, singleLine = true)
        Button(onClick = { viewModel.setDisplayName(displayName) }) { Text("Salvar nome") }
        HorizontalDivider()
        SettingSwitch("Tema escuro", "Ativa a aparência escura do aplicativo.", settings.darkTheme, viewModel::setDarkTheme)
        SettingSwitch("Notificações", "Preferência para avisos do aplicativo.", settings.notificationsEnabled, viewModel::setNotifications)
        HorizontalDivider()
        Text("Ordenação das transações", style = MaterialTheme.typography.titleMedium)
        Column {
            FilterChip(settings.sortOrder == "recentes", { viewModel.setSortOrder("recentes") }, label = { Text("Mais recentes") })
            FilterChip(settings.sortOrder == "maior_valor", { viewModel.setSortOrder("maior_valor") }, label = { Text("Maior valor") })
            FilterChip(settings.sortOrder == "menor_valor", { viewModel.setSortOrder("menor_valor") }, label = { Text("Menor valor") })
        }
        HorizontalDivider()
        Text("Conta: $userName", style = MaterialTheme.typography.bodyMedium)
        OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Filled.Logout, null); Spacer(Modifier.width(8.dp)); Text("Sair da conta") }
    }
}

@Composable
private fun SettingSwitch(title: String, description: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) { Text(title, fontWeight = FontWeight.SemiBold); Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun ChoicePicker(label: String, selectedId: Long?, options: List<Pair<Long, String>>, onSelect: (Long) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val selected = options.firstOrNull { it.first == selectedId }?.second ?: "Selecionar $label"
    Box {
        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) { Text("$label: $selected") }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option -> DropdownMenuItem(text = { Text(option.second) }, onClick = { onSelect(option.first); expanded = false }) }
        }
    }
}

private fun brl(value: Double): String = NumberFormat.getCurrencyInstance(Locale("pt", "BR")).format(value)


private fun formatAmountDigits(digits: String): String {
    if (digits.isBlank()) return ""

    val cents = digits.toLongOrNull() ?: return ""

    return NumberFormat.getNumberInstance(Locale("pt", "BR")).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }.format(cents / 100.0)
}

package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CustomerOrder
import com.example.data.StockItem
import com.example.ui.WaterViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PedidosScreen(
    viewModel: WaterViewModel,
    orders: List<CustomerOrder>,
    stockItems: List<StockItem>,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("Todos") } // "Todos", "Pendente", "Entregue", "Cancelado"
    var showAddDialog by remember { mutableStateOf(false) }

    // Filtering logic
    val filteredOrders = orders.filter { order ->
        val matchesSearch = order.customerName.contains(searchQuery, ignoreCase = true) ||
                order.customerAddress.contains(searchQuery, ignoreCase = true) ||
                order.waterType.contains(searchQuery, ignoreCase = true)
        
        val matchesFilter = when (selectedFilter) {
            "Pendente" -> order.status == "Pendente"
            "Entregue" -> order.status == "Entregue"
            "Cancelado" -> order.status == "Cancelado"
            else -> true
        }
        matchesSearch && matchesFilter
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            Surface(
                shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                shadowElevation = 3.dp
            ) {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.ShoppingCart,
                                contentDescription = "Pedidos",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp).padding(end = 4.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Column {
                                Text(
                                    "Armazém das Águas",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                )
                                Text(
                                    "PEDIDOS DE CLIENTES",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.secondary,
                                        letterSpacing = 1.sp
                                    )
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                shape = RoundedCornerShape(16.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .padding(16.dp)
                    .testTag("add_order_fab")
            ) {
                Icon(Icons.Default.AddShoppingCart, contentDescription = "Novo Pedido")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Pesquisar por cliente, endereço ou galão...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Pesquisar") },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Limpar")
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("order_search_bar"),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                )
            )

            // Horizontal filters row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val filters = listOf("Todos", "Pendente", "Entregue", "Cancelado")
                filters.forEach { filter ->
                    val isSelected = selectedFilter == filter
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.testTag("filter_chip_$filter")
                    )
                }
            }

            // Orders list view
            if (filteredOrders.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.ReceiptLong,
                            contentDescription = "Sem pedidos",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.size(72.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "Nenhum pedido encontrado",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(filteredOrders, key = { it.id }) { order ->
                        OrderCard(
                            order = order,
                            onStatusChange = { newStatus ->
                                val updated = order.copy(status = newStatus)
                                viewModel.updateOrder(updated, order.status)
                            },
                            onDelete = { viewModel.deleteOrder(order) }
                        )
                    }
                }
            }
        }

        if (showAddDialog) {
            AddOrderDialog(
                stockItems = stockItems,
                onDismiss = { showAddDialog = false },
                onAdd = { name, phone, address, waterType, qty, pricePerUnit ->
                    viewModel.createOrder(name, phone, address, waterType, qty, pricePerUnit)
                }
            )
        }
    }
}

@Composable
fun OrderCard(
    order: CustomerOrder,
    onStatusChange: (String) -> Unit,
    onDelete: () -> Unit
) {
    val formatter = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }
    val dateString = formatter.format(Date(order.timestamp))

    val (statusLabel, statusColor, containerColor) = when (order.status) {
        "Pendente" -> Triple("Pendente", Color(0xFFF59E0B), Color(0xFFFEF3C7))
        "Entregue" -> Triple("Entregue", Color(0xFF10B981), Color(0xFFD1FAE5))
        "Cancelado" -> Triple("Cancelado", Color(0xFFEF4444), Color(0xFFFEE2E2))
        else -> Triple(order.status, MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("order_item_${order.id}"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header: Customer & Date
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = order.customerName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = dateString,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    color = containerColor,
                    shape = MaterialTheme.shapes.extraSmall,
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Text(
                        text = statusLabel,
                        color = statusColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Body: Address & product
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Phone, contentDescription = "Telefone", modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.width(6.dp))
                Text(order.customerPhone, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.Top) {
                Icon(Icons.Default.Place, contentDescription = "Localização", modifier = Modifier.size(16.dp).padding(top = 2.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.width(6.dp))
                Text(order.customerAddress, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Divider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

            // Details and actions footer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${order.quantity}x ${order.waterType}",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = String.format("Total: R$ %.2f", order.totalPrice),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                // Status adjustment actions
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (order.status == "Pendente") {
                        IconButton(
                            onClick = { onStatusChange("Entregue") },
                            modifier = Modifier.testTag("deliver_order_btn_${order.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Marcar Entregue",
                                tint = Color(0xFF10B981),
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        IconButton(
                            onClick = { onStatusChange("Cancelado") },
                            modifier = Modifier.testTag("cancel_order_btn_${order.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Cancel,
                                contentDescription = "Marcar Cancelado",
                                tint = Color(0xFFEF4444),
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    } else if (order.status == "Cancelado") {
                        IconButton(onClick = { onStatusChange("Pendente") }) {
                            Icon(
                                imageVector = Icons.Default.Restore,
                                contentDescription = "Reativar Pedido",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Excluir Registro",
                            tint = Color(0xFF94A3B8)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddOrderDialog(
    stockItems: List<StockItem>,
    onDismiss: () -> Unit,
    onAdd: (String, String, String, String, Int, Double) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    
    var selectedStockItem by remember { mutableStateOf<StockItem?>(null) }
    var dropdownExpanded by remember { mutableStateOf(false) }

    var qty by remember { mutableStateOf(1) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    // Pre-select first stock item if available
    LaunchedEffect(stockItems) {
        if (stockItems.isNotEmpty()) {
            selectedStockItem = stockItems.first()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Novo Pedido de Água", fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (stockItems.isEmpty()) {
                    Text(
                        "Alerta: Toque no menu anterior 'Estoque' e cadastre tipos de galões antes de registrar pedidos!",
                        color = Color(0xFFEF4444),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nome do Cliente") },
                        modifier = Modifier.fillMaxWidth().testTag("add_order_customer_name")
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Telefone de Contato") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text("Endereço de Entrega") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Product choosing dropdown
                    ExposedDropdownMenuBox(
                        expanded = dropdownExpanded,
                        onExpandedChange = { dropdownExpanded = !dropdownExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedStockItem?.name ?: "Selecione o galão...",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Tipo de Galão") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                                .testTag("order_dropdown")
                        )
                        ExposedDropdownMenu(
                            expanded = dropdownExpanded,
                            onDismissRequest = { dropdownExpanded = false }
                        ) {
                            stockItems.forEach { item ->
                                DropdownMenuItem(
                                    text = { Text("${item.name} (${String.format("R$ %.2f", item.price)})") },
                                    onClick = {
                                        selectedStockItem = item
                                        dropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Quantity tally stepper with validation warning inside UI
                    selectedStockItem?.let { item ->
                        val isStockLow = item.quantity < qty
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    "Quantidade",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    "Disponível: ${item.quantity} un",
                                    fontSize = 12.sp,
                                    color = if (isStockLow) Color.Red else Color.Gray,
                                    fontWeight = if (isStockLow) FontWeight.Bold else FontWeight.Normal
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { if (qty > 1) qty-- }) {
                                    Icon(Icons.Default.RemoveCircleOutline, contentDescription = "Menos")
                                }
                                Text(
                                    text = "$qty",
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )
                                IconButton(onClick = { qty++ }) {
                                    Icon(Icons.Default.AddCircleOutline, contentDescription = "Mais")
                                }
                            }
                        }

                        // Live calculated price sum!
                        val calculatedTotal = item.price * qty
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Total Calculado:", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text(
                                    String.format("R$ %.2f", calculatedTotal),
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                )
                            }
                        }

                        if (isStockLow) {
                            Text(
                                "Alerta: Quantidade pedida excede o estoque atual!",
                                color = Color(0xFFEF4444),
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }

                errorMsg?.let {
                    Text(it, color = Color.Red, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val currentSelected = selectedStockItem
                    if (name.isBlank() || phone.isBlank() || address.isBlank() || currentSelected == null) {
                        errorMsg = "Preencha todos os campos corretamente!"
                    } else {
                        onAdd(name, phone, address, currentSelected.name, qty, currentSelected.price)
                        onDismiss()
                    }
                },
                enabled = stockItems.isNotEmpty(),
                modifier = Modifier.testTag("dialog_confirm_order")
            ) {
                Text("Confirmar Pedido")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

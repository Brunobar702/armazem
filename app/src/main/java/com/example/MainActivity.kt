package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.Screen
import com.example.ui.WaterViewModel
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.EstoqueScreen
import com.example.ui.screens.FuncionariosScreen
import com.example.ui.screens.PedidosScreen

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        MainAppShell()
      }
    }
  }
}

@Composable
fun MainAppShell(viewModel: WaterViewModel = viewModel()) {
  val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
  val stockItems by viewModel.stockItems.collectAsStateWithLifecycle()
  val orders by viewModel.orders.collectAsStateWithLifecycle()
  val employees by viewModel.employees.collectAsStateWithLifecycle()
  val isAdminAuthenticated by viewModel.isAdminAuthenticated.collectAsStateWithLifecycle()
  val passwordError by viewModel.passwordError.collectAsStateWithLifecycle()

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    bottomBar = {
      NavigationBar(
        modifier = Modifier.testTag("bottom_nav_bar")
      ) {
        NavigationBarItem(
          selected = currentScreen is Screen.Estoque,
          onClick = { viewModel.setScreen(Screen.Estoque) },
          icon = { Icon(Icons.Default.WaterDrop, contentDescription = "Estoque") },
          label = { Text("Estoque") },
          modifier = Modifier.testTag("tab_estoque")
        )
        NavigationBarItem(
          selected = currentScreen is Screen.Pedidos,
          onClick = { viewModel.setScreen(Screen.Pedidos) },
          icon = { Icon(Icons.Default.ShoppingCart, contentDescription = "Pedidos") },
          label = { Text("Pedidos") },
          modifier = Modifier.testTag("tab_pedidos")
        )
        NavigationBarItem(
          selected = currentScreen is Screen.Funcionarios,
          onClick = { viewModel.setScreen(Screen.Funcionarios) },
          icon = { Icon(Icons.Default.People, contentDescription = "Funcionários") },
          label = { Text("Funcionários") },
          modifier = Modifier.testTag("tab_funcionarios")
        )
        NavigationBarItem(
          selected = currentScreen is Screen.Admin,
          onClick = { viewModel.setScreen(Screen.Admin) },
          icon = { Icon(Icons.Default.AdminPanelSettings, contentDescription = "Admin") },
          label = { Text("Admin") },
          modifier = Modifier.testTag("tab_admin")
        )
      }
    }
  ) { innerPadding ->
    val modifier = Modifier.padding(innerPadding)
    when (currentScreen) {
      is Screen.Estoque -> {
        EstoqueScreen(
          viewModel = viewModel,
          stockItems = stockItems,
          modifier = modifier
        )
      }
      is Screen.Pedidos -> {
        PedidosScreen(
          viewModel = viewModel,
          orders = orders,
          stockItems = stockItems,
          modifier = modifier
        )
      }
      is Screen.Funcionarios -> {
        FuncionariosScreen(
          viewModel = viewModel,
          employees = employees,
          modifier = modifier
        )
      }
      is Screen.Admin -> {
        AdminScreen(
          viewModel = viewModel,
          orders = orders,
          isAuthenticated = isAdminAuthenticated,
          passwordError = passwordError,
          modifier = modifier
        )
      }
    }
  }
}


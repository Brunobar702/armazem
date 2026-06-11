package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed class Screen {
    object Estoque : Screen()
    object Pedidos : Screen()
    object Funcionarios : Screen()
    object Admin : Screen()
}

class WaterViewModel(application: Application) : AndroidViewModel(application) {
    private val database = WaterDatabase.getDatabase(application)
    private val repository = WaterRepository(database)

    // Current page in bottom navigation tab flow
    private val _currentScreen = MutableStateFlow<Screen>(Screen.Estoque)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    // Protected Administration Access State
    private val _isAdminAuthenticated = MutableStateFlow(false)
    val isAdminAuthenticated: StateFlow<Boolean> = _isAdminAuthenticated.asStateFlow()

    private val _passwordError = MutableStateFlow<String?>(null)
    val passwordError: StateFlow<String?> = _passwordError.asStateFlow()

    // Observable states from local database
    val stockItems: StateFlow<List<StockItem>> = repository.allStockItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val orders: StateFlow<List<CustomerOrder>> = repository.allOrders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val employees: StateFlow<List<Employee>> = repository.allEmployees
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.seedDatabaseIfEmpty()
        }
    }

    fun setScreen(screen: Screen) {
        _currentScreen.value = screen
    }

    fun authenticateAdmin(password: String): Boolean {
        return if (password == "1234") {
            _isAdminAuthenticated.value = true
            _passwordError.value = null
            true
        } else {
            _passwordError.value = "Senha Administrativa Incorreta! Tente 1234"
            false
        }
    }

    fun logoutAdmin() {
        _isAdminAuthenticated.value = false
        _passwordError.value = null
    }

    fun clearPasswordError() {
        _passwordError.value = null
    }

    // --- Database operations inside background Coroutines scopes ---

    // Stock Operations
    fun addStockItem(name: String, capacity: Double, quantity: Int, price: Double) {
        viewModelScope.launch {
            repository.saveStockItem(StockItem(name = name, capacityLiters = capacity, quantity = quantity, price = price))
        }
    }

    fun updateStockItem(item: StockItem) {
        viewModelScope.launch {
            repository.updateStockItem(item)
        }
    }

    fun deleteStockItem(item: StockItem) {
        viewModelScope.launch {
            repository.deleteStockItem(item)
        }
    }

    // Customer Orders Operations
    fun createOrder(name: String, phone: String, address: String, waterType: String, qty: Int, pricePerUnit: Double) {
        viewModelScope.launch {
            val total = pricePerUnit * qty
            val order = CustomerOrder(
                customerName = name,
                customerPhone = phone,
                customerAddress = address,
                waterType = waterType,
                quantity = qty,
                totalPrice = total,
                status = "Pendente"
            )
            repository.saveOrder(order)
        }
    }

    fun updateOrder(order: CustomerOrder, previousStatus: String) {
        viewModelScope.launch {
            repository.updateOrder(order, previousStatus)
        }
    }

    fun deleteOrder(order: CustomerOrder) {
        viewModelScope.launch {
            repository.deleteOrder(order)
        }
    }

    // Employees Operations
    fun createEmployee(name: String, role: String, phone: String, status: String) {
        viewModelScope.launch {
            val emp = Employee(name = name, role = role, phone = phone, status = status)
            repository.saveEmployee(emp)
        }
    }

    fun updateEmployee(employee: Employee) {
        viewModelScope.launch {
            repository.updateEmployee(employee)
        }
    }

    fun deleteEmployee(employee: Employee) {
        viewModelScope.launch {
            repository.deleteEmployee(employee)
        }
    }

    // Reset/clear database action
    fun clearAllData() {
        viewModelScope.launch {
            repository.clearDatabase()
        }
    }
}

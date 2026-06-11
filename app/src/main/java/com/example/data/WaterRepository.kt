package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class WaterRepository(private val db: WaterDatabase) {
    private val stockDao = db.stockItemDao()
    private val orderDao = db.customerOrderDao()
    private val employeeDao = db.employeeDao()

    val allStockItems: Flow<List<StockItem>> = stockDao.getAllStockItems()
    val allOrders: Flow<List<CustomerOrder>> = orderDao.getAllOrders()
    val allEmployees: Flow<List<Employee>> = employeeDao.getAllEmployees()

    // Seeds initial stock and employees if they don't exist yet
    suspend fun seedDatabaseIfEmpty() {
        val stocks = allStockItems.first()
        if (stocks.isEmpty()) {
            stockDao.insertStockItem(StockItem(name = "Galão 20L (Retornável)", capacityLiters = 20.0, quantity = 65, price = 14.00))
            stockDao.insertStockItem(StockItem(name = "Galão 10L (Retornável)", capacityLiters = 10.0, quantity = 35, price = 9.00))
            stockDao.insertStockItem(StockItem(name = "Garrafa 5L (Descartável)", capacityLiters = 5.0, quantity = 50, price = 6.50))
            stockDao.insertStockItem(StockItem(name = "Garrafa 1.5L (Fardo c/ 6)", capacityLiters = 9.0, quantity = 20, price = 15.00))
        }

        val employees = allEmployees.first()
        if (employees.isEmpty()) {
            employeeDao.insertEmployee(Employee(name = "Carlos Souza", role = "Entregador", phone = "(11) 98765-4321", status = "Ativo"))
            employeeDao.insertEmployee(Employee(name = "Mariana Alves", role = "Atendente Comercial", phone = "(11) 97654-3210", status = "Ativo"))
            employeeDao.insertEmployee(Employee(name = "Roberto Lima", role = "Supervisor Comercial", phone = "(11) 96543-2109", status = "Ativo"))
        }
    }

    // Stock Actions
    suspend fun saveStockItem(item: StockItem) = stockDao.insertStockItem(item)
    suspend fun updateStockItem(item: StockItem) = stockDao.updateStockItem(item)
    suspend fun deleteStockItem(item: StockItem) = stockDao.deleteStockItem(item)

    // Order Actions
    suspend fun saveOrder(order: CustomerOrder) {
        orderDao.insertOrder(order)
        
        // Reduce stock when standard active order is placed
        if (order.status != "Cancelado") {
            val stocks = stockDao.getAllStockItems().first()
            val matchingStock = stocks.firstOrNull { it.name.trim().lowercase() == order.waterType.trim().lowercase() }
            if (matchingStock != null) {
                val newQty = (matchingStock.quantity - order.quantity).coerceAtLeast(0)
                stockDao.updateStockItem(matchingStock.copy(quantity = newQty))
            }
        }
    }
    
    suspend fun updateOrder(order: CustomerOrder, previousStatus: String) {
        orderDao.insertOrder(order)
        
        val stocks = stockDao.getAllStockItems().first()
        val matchingStock = stocks.firstOrNull { it.name.trim().lowercase() == order.waterType.trim().lowercase() }
        if (matchingStock != null) {
            if (previousStatus != "Cancelado" && order.status == "Cancelado") {
                // Refunding stock because it got cancelled
                val newQty = matchingStock.quantity + order.quantity
                stockDao.updateStockItem(matchingStock.copy(quantity = newQty))
            } else if (previousStatus == "Cancelado" && order.status != "Cancelado") {
                // Redeeming stock because it went back to active/delivered
                val newQty = (matchingStock.quantity - order.quantity).coerceAtLeast(0)
                stockDao.updateStockItem(matchingStock.copy(quantity = newQty))
            } else if (previousStatus != "Cancelado" && order.status != "Cancelado" && order.status != previousStatus) {
                // If quantity changes or water type changes, or simply a state update, we keep database synchronized
                // (Already covered by the direct replacement, status conversion check is key)
            }
        }
    }

    suspend fun deleteOrder(order: CustomerOrder) = orderDao.deleteOrder(order)

    // Employee Actions
    suspend fun saveEmployee(employee: Employee) = employeeDao.insertEmployee(employee)
    suspend fun updateEmployee(employee: Employee) = employeeDao.updateEmployee(employee)
    suspend fun deleteEmployee(employee: Employee) = employeeDao.deleteEmployee(employee)

    // Clear Database Action
    suspend fun clearDatabase() {
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            db.clearAllTables()
        }
    }
}

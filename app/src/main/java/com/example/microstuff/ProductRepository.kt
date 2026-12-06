package com.example.microstuff

import com.example.microstuff.model.Product
import java.util.Locale


object ProductRepository {
    val DEFAULT_CATEGORIES = listOf("Makanan & Mie", "Minuman", "Sembako", "Snack", "Kebutuhan Rumah", "Lainnya")
    val UNITS = listOf("Pcs / Bungkus", "Botol", "Sachet", "Kg", "Liter", "Dus / Karton")

     private val items = mutableListOf(
         Product("PRD-00001", "IDM-001", "Indomie Goreng Spesial", price = 3500, stock = 25,
         category = "Makanan & Mie", costPrice = 2800, lowStockThreshold = 5),
         Product("PRD-00002", "AQU-600", "Aqua 600ml Dingin", price = 4000, stock = 8,
             category = "Minuman", unit = "Botol", costPrice = 3000, lowStockThreshold = 10),
         Product("PRD-00003", "KPL-010", "Kopi Kapal Api Sachet", price = 5000, stock = 3,
             category = "Minuman", costPrice = 4000, lowStockThreshold = 10),
         Product("PRD-00004", "TBS-450", "Teh Botol Sosro 450ml", price = 5000, stock = 15,
             category = "Minuman", unit = "Botol", costPrice = 3800, lowStockThreshold = 10),
         Product("PRD-00005", "SNC-002", "Minyak Goreng SunCo 2L", price = 38500, stock = 0,
             category = "Sembako", costPrice = 35000, lowStockThreshold = 10),
         Product("PRD-00006", "GLK-1KG", "Gula Pasir Gulaku 1kg", price = 18000, stock = 12,
             category = "Sembako", costPrice = 16000, lowStockThreshold = 10)
     )

    fun all(): List<Product> = items.toList()
    fun find(id: String): Product? = items.firstOrNull{it.id == id}

    fun cateogories(): List<String> = (DEFAULT_CATEGORIES + items.map { it.category }).distinct()

    fun isBarcodeTaken(barcode: String, exceptId: String?): Boolean = items.any {
        it.barcode.equals(barcode, ignoreCase = true && it.id != exceptId)
    }

    fun nextId(): String {
        val max = items.mapNotNull { it.id.removePrefix("PRD-").toIntOrNull() }.maxOrNull() ?: 0
        return String.format(Locale.US, "PRD-%05d", max + 1)
    }

    fun add(product: Product)   {items.add(product)}

    fun update(product: Product) {
        val index = items.indexOfFirst { it.id == product.id }
        if (index >= 0) items[index] = product
    }

    fun delete(id: String){ items.removeAll {it.id == id}}


}
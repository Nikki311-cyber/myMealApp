package de.nikki.mymealapp.ui.products

import android.app.Application
import android.database.sqlite.SQLiteConstraintException
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import de.nikki.mymealapp.data.AppDatabase
import de.nikki.mymealapp.data.ProductWithUsage
import de.nikki.mymealapp.data.model.Product
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProductViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getInstance(application).productDao()

    val products: StateFlow<List<ProductWithUsage>> = dao.getAllWithUsage()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun update(product: Product) {
        viewModelScope.launch {
            dao.update(product)
        }
    }

    fun delete(product: Product) {
        viewModelScope.launch {
            try {
                dao.delete(product)
            } catch (e: SQLiteConstraintException) {
                // Artikel wird doch noch in einem Rezept benutzt (RESTRICT) -> nichts tun
            }
        }
    }
}
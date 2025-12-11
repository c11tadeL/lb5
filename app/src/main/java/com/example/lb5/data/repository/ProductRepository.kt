package com.example.lb5.data.repository

import com.example.lb5.data.api.RetrofitClient
import com.example.lb5.data.dao.CategoryDao
import com.example.lb5.data.dao.ProductDao
import com.example.lb5.data.dao.PromotionDao
import com.example.lb5.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class ProductRepository(
    private val categoryDao: CategoryDao,
    private val productDao: ProductDao,
    private val promotionDao: PromotionDao
) {

    fun getCategoriesWithProducts(): Flow<List<CategoryWithProducts>> {
        return combine(
            categoryDao.getAllCategories(),
            productDao.getAllProducts()
        ) { categories, products ->
            categories.map { category ->
                CategoryWithProducts(
                    category = category,
                    products = products.filter { it.categoryId == category.id }
                )
            }
        }
    }

    fun getListItems(): Flow<List<ListItem>> {
        return combine(
            getCategoriesWithProducts(),
            promotionDao.getAllPromotions()
        ) { categoriesWithProducts, promotions ->
            val items = mutableListOf<ListItem>()

            promotions.forEach { promotion ->
                items.add(
                    ListItem.PromotionItem(
                        id = promotion.id + 10000,
                        promotion = promotion
                    )
                )
            }

            categoriesWithProducts.forEach { categoryWithProducts ->
                items.add(
                    ListItem.CategoryHeader(
                        id = categoryWithProducts.category.id * 1000,
                        categoryWithProducts = categoryWithProducts
                    )
                )
            }

            items
        }
    }


    suspend fun fetchDataFromApi(): Result<String> {
        return try {
            val response = RetrofitClient.apiService.getAllData()

            categoryDao.insertCategories(response.categories)
            productDao.insertProducts(response.products)
            promotionDao.insertPromotions(response.promotions)

            Result.success("✅ Завантажено: ${response.categories.size} категорій, ${response.products.size} продуктів, ${response.promotions.size} акцій")
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    suspend fun deleteProduct(product: Product) {
        productDao.deleteProduct(product)
    }

    suspend fun deleteCategory(category: Category) {
        categoryDao.deleteCategory(category)
    }

    suspend fun deletePromotion(promotion: Promotion) {
        promotionDao.deletePromotion(promotion)
    }
}
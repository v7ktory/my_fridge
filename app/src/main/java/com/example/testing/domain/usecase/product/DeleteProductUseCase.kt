package com.example.testing.domain.usecase.product

import com.example.testing.domain.model.Product
import com.example.testing.domain.repository.ProductRepository
import javax.inject.Inject

class DeleteProductUseCase @Inject constructor(
    private val repository: ProductRepository
) {
    suspend operator fun invoke(product: Product) = repository.deleteProduct(product)
}

package com.example.testing.domain.usecase.product

import com.example.testing.domain.repository.ProductRepository
import javax.inject.Inject

class GetProductsUseCase @Inject constructor(
    private val repository: ProductRepository
) {
    operator fun invoke() = repository.observeProducts()
}

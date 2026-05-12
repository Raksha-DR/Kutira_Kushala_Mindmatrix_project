package com.example.kutira_kushala.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kutira_kushala.data.DirectoryFilter
import com.example.kutira_kushala.data.model.BusinessProfile
import com.example.kutira_kushala.data.model.ProductCategory
import com.example.kutira_kushala.data.repo.BusinessRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

class BuyerViewModel(
    private val businessRepository: BusinessRepository = BusinessRepository(),
) : ViewModel() {
    private val _filter = MutableStateFlow(DirectoryFilter())
    val directoryFilter: StateFlow<DirectoryFilter> = _filter.asStateFlow()

    val businesses: StateFlow<List<BusinessProfile>> = _filter
        .flatMapLatest { businessRepository.observeDirectory(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun setCategory(category: ProductCategory?) {
        _filter.value = _filter.value.copy(category = category)
    }

    fun setOnlyAcceptingOrders(value: Boolean) {
        _filter.value = _filter.value.copy(onlyAcceptingOrders = value)
    }
}

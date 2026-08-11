package com.example.mylauncher.util

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras

/**
 * Minimal ViewModelProvider.Factory that just calls a supplied lambda.
 * Avoids pulling in a DI framework for a project this size while keeping
 * ViewModels unit-testable (dependencies are passed in explicitly).
 */
class SimpleViewModelFactory<T : ViewModel>(private val create: () -> T) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <VM : ViewModel> create(modelClass: Class<VM>, extras: CreationExtras): VM {
        return create() as VM
    }
}

package com.example.konvector

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class ConverterViewModel : ViewModel() {
    private val repository = CurrencyRepository()

    // Курсы валют
    private val _exchangeRates = MutableLiveData<Map<Currency, Double>>()
    val exchangeRates: LiveData<Map<Currency, Double>> = _exchangeRates

    // Результат конвертации
    private val _conversionResult = MutableLiveData<String?>()
    val conversionResult: LiveData<String?> = _conversionResult

    // Сообщение об ошибке
    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    init {
        // Загружаем начальные курсы
        _exchangeRates.value = repository.getExchangeRates()
    }

    fun updateRate(currency: Currency, rateString: String) {
        val rate = rateString.toDoubleOrNull()
        if (rate != null && rate > 0) {
            repository.updateRate(currency, rate)
            _exchangeRates.value = repository.getExchangeRates()
        }
    }

    fun convert(amount: Double, from: Currency, to: Currency) {
        val result = repository.convert(amount, from, to)
        _conversionResult.value = String.format("%.2f %s", result, to.symbol)
        _errorMessage.value = null
    }

    fun validateInput(amount: String): Boolean {
        return when {
            amount.isBlank() -> {
                _errorMessage.value = "Поле не может быть пустым"
                false
            }
            !amount.matches(Regex("^\\d+(\\.\\d+)?$")) -> {
                _errorMessage.value = "Введите корректное число"
                false
            }
            amount.toDoubleOrNull() == null -> {
                _errorMessage.value = "Введите корректное число"
                false
            }
            amount.toDouble() <= 0 -> {
                _errorMessage.value = "Сумма должна быть положительной"
                false
            }
            else -> {
                _errorMessage.value = null
                true
            }
        }
    }

    fun clearResult() {
        _conversionResult.value = null
        _errorMessage.value = null
    }

    fun getRate(currency: Currency): Double? {
        return repository.getRate(currency)
    }
}
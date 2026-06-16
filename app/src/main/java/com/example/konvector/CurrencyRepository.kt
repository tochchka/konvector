package com.example.konvector

import java.util.*

class CurrencyRepository {
    // Курсы валют относительно рубля (RUB)
    private val exchangeRates = mutableMapOf(
        Currency.USD to 92.50,
        Currency.EUR to 100.20
    )

    fun getExchangeRates(): Map<Currency, Double> {
        return exchangeRates.toMap()
    }

    fun updateRate(currency: Currency, newRate: Double) {
        if (newRate > 0) {
            exchangeRates[currency] = newRate
        }
    }

    fun getRate(currency: Currency): Double? {
        return if (currency == Currency.RUB) 1.0 else exchangeRates[currency]
    }

    fun convert(amount: Double, from: Currency, to: Currency): Double {
        // Если валюты одинаковые - возвращаем исходную сумму
        if (from == to) return amount

        // Получаем курсы относительно рубля
        val fromRate = getRate(from) ?: return 0.0
        val toRate = getRate(to) ?: return 0.0

        // Конвертация через рубль
        return if (from == Currency.RUB) {
            amount / toRate
        } else if (to == Currency.RUB) {
            amount * fromRate
        } else {
            amount * fromRate / toRate
        }
    }
}
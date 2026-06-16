package com.example.konvector

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: ConverterViewModel

    // UI элементы
    private lateinit var etAmount: EditText
    private lateinit var spinnerFrom: Spinner
    private lateinit var spinnerTo: Spinner
    private lateinit var btnConvert: Button
    private lateinit var tvResult: TextView
    private lateinit var tvError: TextView
    private lateinit var etRateUSD: EditText
    private lateinit var etRateEUR: EditText
    private lateinit var tvRateUSD: TextView
    private lateinit var tvRateEUR: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Инициализация ViewModel
        viewModel = ViewModelProvider(this)[ConverterViewModel::class.java]

        // Инициализация UI элементов
        initViews()

        // Настройка адаптеров для Spinner
        setupSpinners()

        // Настройка слушателей
        setupListeners()

        // Наблюдение за LiveData
        observeData()

        // Загрузка начальных курсов
        updateRateFields()
    }

    private fun initViews() {
        etAmount = findViewById(R.id.etAmount)
        spinnerFrom = findViewById(R.id.spinnerFrom)
        spinnerTo = findViewById(R.id.spinnerTo)
        btnConvert = findViewById(R.id.btnConvert)
        tvResult = findViewById(R.id.tvResult)
        tvError = findViewById(R.id.tvError)
        etRateUSD = findViewById(R.id.etRateUSD)
        etRateEUR = findViewById(R.id.etRateEUR)
        tvRateUSD = findViewById(R.id.tvRateUSD)
        tvRateEUR = findViewById(R.id.tvRateEUR)
    }

    private fun setupSpinners() {
        // Создаем адаптер для списка валют
        val currencies = Currency.values()
        val currencyNames = currencies.map { "${it.code} (${it.symbol})" }

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            currencyNames
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        spinnerFrom.adapter = adapter
        spinnerTo.adapter = adapter

        // Устанавливаем начальные значения
        spinnerFrom.setSelection(Currency.USD.ordinal)
        spinnerTo.setSelection(Currency.EUR.ordinal)
    }

    private fun setupListeners() {
        // Кнопка конвертации
        btnConvert.setOnClickListener {
            performConversion()
        }

        // Очистка ошибки при вводе
        etAmount.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                viewModel.clearResult()
            }
        })

        // Изменение курсов
        etRateUSD.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                s?.toString()?.let {
                    viewModel.updateRate(Currency.USD, it)
                }
            }
        })

        etRateEUR.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                s?.toString()?.let {
                    viewModel.updateRate(Currency.EUR, it)
                }
            }
        })

        // Изменение валюты сбрасывает результат
        spinnerFrom.setOnItemSelectedListener(object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                viewModel.clearResult()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        })

        spinnerTo.setOnItemSelectedListener(object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                viewModel.clearResult()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        })
    }

    private fun observeData() {
        // Наблюдение за результатом конвертации
        viewModel.conversionResult.observe(this) { result ->
            if (result != null) {
                tvResult.text = "Результат: $result"
                tvResult.visibility = android.view.View.VISIBLE
            } else {
                tvResult.visibility = android.view.View.GONE
            }
        }

        // Наблюдение за ошибками
        viewModel.errorMessage.observe(this) { error ->
            if (error != null) {
                tvError.text = error
                tvError.visibility = android.view.View.VISIBLE
            } else {
                tvError.visibility = android.view.View.GONE
            }
        }

        // Наблюдение за курсами валют
        viewModel.exchangeRates.observe(this) { rates ->
            updateRateFields()
        }
    }

    private fun updateRateFields() {
        val rates = viewModel.exchangeRates.value ?: return

        rates[Currency.USD]?.let {
            etRateUSD.setText(String.format("%.2f", it))
        }
        rates[Currency.EUR]?.let {
            etRateEUR.setText(String.format("%.2f", it))
        }
    }

    private fun performConversion() {
        val amountString = etAmount.text.toString()

        // Валидация ввода
        if (!viewModel.validateInput(amountString)) {
            return
        }

        val amount = amountString.toDouble()
        val fromCurrency = Currency.values()[spinnerFrom.selectedItemPosition]
        val toCurrency = Currency.values()[spinnerTo.selectedItemPosition]

        viewModel.convert(amount, fromCurrency, toCurrency)
    }
}
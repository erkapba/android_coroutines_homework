@HiltViewModel
class MainViewModel @Inject constructor(
    private val subscribeTotalUseCase: SubscribeTotalUseCase,
    private val subscribeOperationsUseCase: SubscribeOperationsUseCase,
    val uiMapper: OperationToUiItemMapper,
) : ViewModel() {

    private val _operations: MutableStateFlow<List<OperationItem>> = MutableStateFlow(emptyList())
    val operations: StateFlow<List<OperationItem>> = _operations.asStateFlow()

    // Заменяем обычное поле на MutableStateFlow
    private val _total = MutableStateFlow<TotalItem?>(null)
    // Внешний доступ через StateFlow
    val total: StateFlow<TotalItem?> = _total.asStateFlow()

    init {
        viewModelScope.launch {
            // Подписываемся на поток операций
            subscribeOperationsUseCase.invoke()
                .operations
                .map { uiMapper.invoke(it) }
                .collect { operationsList ->
                    _operations.value = operationsList
                    // При обновлении операций пересчитываем total
                    updateTotal()
                }
        }

        // Дополнительно запускаем пересчёт total при старте
        viewModelScope.launch {
            updateTotal()
        }
    }

    // Метод для пересчёта total на основе текущих операций
    private suspend fun updateTotal() {
        val currentOperations = _operations.value

        val incomes = currentOperations
            .filter { it.operationType == OperationType.INCOME }
            .sumOf { it.operationSum }

        val outcomes = currentOperations
            .filter { it.operationType == OperationType.OUTCOME }
            .sumOf { it.operationSum }

        // Избегаем деления на ноль
        val progress = if (incomes > 0) {
            (outcomes.toFloat() / incomes.toFloat()) * 100f
        } else {
            0f
        }

        // Получаем текущее значение total из use case
        val totalAmount = subscribeTotalUseCase.invoke().amount

        // Обновляем состояние
        _total.value = TotalItem(
            total = totalAmount,
            income = incomes,
            outcome = outcomes,
            progress = progress
        )
    }
}

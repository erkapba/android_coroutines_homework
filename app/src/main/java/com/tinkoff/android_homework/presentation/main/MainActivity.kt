@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private val viewModel by viewModels<MainViewModel>()

    private val operationAdapter = OperationAdapter()

    private lateinit var operationsRecyclerView: RecyclerView
    private lateinit var totalSum: TextView
    private lateinit var outcome: TextView
    private lateinit var income: TextView
    private lateinit var progressBar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        operationsRecyclerView = findViewById(R.id.operations_recycler)

        totalSum = findViewById(R.id.sum)
        outcome = findViewById(R.id.outcome)
        income = findViewById(R.id.income)
        progressBar = findViewById(R.id.progress_bar)

        initOperationsRecycler()

        subscribeToOperations()
        subscribeToTotal()
    }

    private fun subscribeToTotal() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.total
                    .collect { totalItem ->
                        income.text = totalItem?.income.toString()
                outcome.text = totalItem?.outcome.toString()
                totalSum.text = totalItem?.total.toString()

                Log.e("TAGRTRT", "totalItem?.progress :${totalItem?.progress}")
                progressBar.progress = totalItem?.progress?.toInt() ?: 0
            }
        }
    }
}

    private fun subscribeToOperations() {
        lifecycleScope.launch {
            viewModel.operations.collect {
                operationAdapter.data = it
            }
        }
    }

    private fun initOperationsRecycler() {
        operationsRecyclerView.adapter = operationAdapter
        operationsRecyclerView.layoutManager = LinearLayoutManager(baseContext)
    }
}

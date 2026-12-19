package br.edu.utfpr.bill_splitter_mvp.model

/**
 * A bill expense.
 * - shared = true  -> split among everyone (payer is null)
 * - shared = false -> paid only by [payer]
 * [description] is optional ("Dinner", "Drinks"...).
 */
data class Expense(
    val id: Long = 0,
    val amount: Double,
    val shared: Boolean,
    val payer: String? = null,
    val description: String? = null
)

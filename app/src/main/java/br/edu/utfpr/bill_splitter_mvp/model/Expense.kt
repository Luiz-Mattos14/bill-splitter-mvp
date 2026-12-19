package br.edu.utfpr.bill_splitter_mvp.model

/**
 * A bill expense.
 * - shared = true  -> split among everyone (payer is null)
 * - shared = false -> paid only by [payer]
 * [description] is optional ("Dinner", "Drinks"...).
 *
 * @property id row id in the database (0 while it is not saved)
 * @property amount value in reais
 * @property shared true when it is split among everyone
 * @property payer who paid it, null for a shared expense
 * @property description optional text, for example "Dinner"
 */
data class Expense(
    val id: Long = 0,
    val amount: Double,
    val shared: Boolean,
    val payer: String? = null,
    val description: String? = null
)

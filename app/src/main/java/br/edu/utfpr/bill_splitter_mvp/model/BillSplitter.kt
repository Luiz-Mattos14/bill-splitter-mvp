package br.edu.utfpr.bill_splitter_mvp.model

/**
 * How much one person has to pay.
 *
 * @property name person name
 * @property amount total the person pays, in reais
 * @property individual part of [amount] that comes from the person's own expenses
 */
data class Share(val name: String, val amount: Double, val individual: Double = 0.0)

/**
 * Split rule (Q4), pure Kotlin: no screen and no database, so it is easy to test.
 * - shared expense     -> divided equally among all participants
 * - individual expense -> charged only to the person who paid it
 * Everything is calculated in cents, so the shares always add up to the total.
 */
object BillSplitter {

    /**
     * Calculates how much each person pays. If a payer is not among the participants, it is added at the end (no money is lost).
     *
     * @param participants people taking part in the split
     * @param expenses all the launched expenses
     * @return one [Share] per participant in the same order of [participants]; empty if there are no participants
     */
    fun split(participants: List<Person>, expenses: List<Expense>): List<Share> {
        if ( participants.isEmpty() ) return emptyList()

        // name (ignoring case) -> cents; keeps the order the people were added
        val cents = LinkedHashMap<String, Long>()
        val individualCents = HashMap<String, Long>()
        val names = HashMap<String, String>()
        for ( person in participants ) {
            cents[ key( person.name ) ] = 0L
            names[ key( person.name ) ] = person.name
        }

        var sharedCents = 0L
        for ( expense in expenses ) {
            if ( expense.shared ) {
                sharedCents += toCents( expense.amount )
            } else {
                val payer = expense.payer ?: continue
                val k = key( payer )
                names.putIfAbsent( k, payer.trim() )
                cents[ k ] = ( cents[ k ] ?: 0L ) + toCents( expense.amount )
                individualCents[ k ] = ( individualCents[ k ] ?: 0L ) + toCents( expense.amount )
            }
        }

        // equal part for everyone; the leftover cents go one by one to the first people
        val count = participants.size
        val part = sharedCents / count
        val leftover = ( sharedCents % count ).toInt()
        participants.forEachIndexed { index, person ->
            val k = key( person.name )
            cents[ k ] = cents.getValue( k ) + part + if ( index < leftover ) 1 else 0
        }

        return cents.map { ( k, value ) -> Share( names.getValue( k ), value / 100.0, ( individualCents[ k ] ?: 0L ) / 100.0 ) }
    }

    /**
     * Sum of the shared expenses only.
     *
     * @param expenses all the launched expenses
     * @return total of the shared expenses
     */
    fun sharedTotal(expenses: List<Expense>): Double =
        expenses.filter { it.shared }.sumOf { toCents( it.amount ) } / 100.0

    /**
     * Sum of all the expenses.
     *
     * @param expenses all the launched expenses
     * @return total of the bill
     */
    fun total(expenses: List<Expense>): Double = expenses.sumOf { toCents( it.amount ) } / 100.0

    /**
     * Name used to compare people, ignoring case and spaces at the ends.
     *
     * @param name person name
     * @return normalized name
     */
    private fun key(name: String) = name.trim().lowercase()

    /**
     * Converts reais to cents, rounding to the nearest cent.
     *
     * @param amount value in reais
     * @return value in cents
     */
    private fun toCents(amount: Double): Long = Math.round( amount * 100 )
}

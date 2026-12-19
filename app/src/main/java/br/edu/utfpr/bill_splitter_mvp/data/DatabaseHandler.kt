package br.edu.utfpr.bill_splitter_mvp.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import br.edu.utfpr.bill_splitter_mvp.model.Expense
import br.edu.utfpr.bill_splitter_mvp.model.Person

/**
 * Model: SQLiteOpenHelper + Singleton (same pattern as the course projects).
 * Tables follow the assignment statement:
 * - todasAsPessoas   : name history (autocomplete suggestions)
 * - pessoaParaRatear : only the people taking part in the split
 * - Despesas         : launched expenses
 */
class DatabaseHandler internal constructor(context: Context, databaseName: String = DATABASE_NAME) :
    SQLiteOpenHelper(context, databaseName, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase?) {
        db?.execSQL("CREATE TABLE IF NOT EXISTS $TABLE_ALL_PEOPLE " +
                "(_id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT)")
        db?.execSQL("CREATE TABLE IF NOT EXISTS $TABLE_PARTICIPANTS " +
                "(_id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT)")
        db?.execSQL("CREATE TABLE IF NOT EXISTS $TABLE_EXPENSES " +
                "(_id INTEGER PRIMARY KEY AUTOINCREMENT, amount REAL, shared INTEGER, payer TEXT, description TEXT)")
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        // keeps the saved data: only adds what the new version needs
        if (oldVersion < 2) {
            db?.execSQL("ALTER TABLE $TABLE_EXPENSES ADD COLUMN description TEXT")   // v2: expense description
        }
    }

    // ---------------------------------------------------------------- people

    /**
     * Saves the name in the history table and in the split table.
     * @return false if the name is empty or the person is already in the split.
     */
    fun registerPerson(name: String): Boolean {
        val cleanName = name.trim()
        if (cleanName.isEmpty() || nameExists(TABLE_PARTICIPANTS, cleanName)) return false

        val v = ContentValues()
        v.put("name", cleanName)
        if (!nameExists(TABLE_ALL_PEOPLE, cleanName)) {
            writableDatabase.insert(TABLE_ALL_PEOPLE, null, v)
        }
        writableDatabase.insert(TABLE_PARTICIPANTS, null, v)
        return true
    }

    private fun nameExists(table: String, name: String): Boolean {
        val c = writableDatabase.query(table, null, "name = ? COLLATE NOCASE", arrayOf(name), null, null, null)
        return c.use { it.moveToNext() }
    }

    /** Whole history (autocomplete suggestions). */
    fun getAllPeople(): MutableList<Person> = listPeople(TABLE_ALL_PEOPLE)

    /** Only the people in the split (Spinner and split screen). */
    fun getSplitParticipants(): MutableList<Person> = listPeople(TABLE_PARTICIPANTS)

    private fun listPeople(table: String): MutableList<Person> {
        val people = mutableListOf<Person>()
        writableDatabase.query(table, null, null, null, null, null, "name COLLATE NOCASE").use { c ->
            while (c.moveToNext()) {
                people.add(Person(c.getLong(ID), c.getString(NAME)))
            }
        }
        return people
    }

    // -------------------------------------------------------------- expenses

    /** A shared expense is saved without a payer; a blank description is saved as null. */
    fun insertExpense(e: Expense) {
        val v = ContentValues()
        v.put("amount", e.amount)
        v.put("shared", if (e.shared) 1 else 0)
        if (e.shared) v.putNull("payer") else v.put("payer", e.payer)
        val description = e.description?.trim()
        if (description.isNullOrEmpty()) v.putNull("description") else v.put("description", description)
        writableDatabase.insert(TABLE_EXPENSES, null, v)
    }

    fun getExpenses(): MutableList<Expense> {
        val expenses = mutableListOf<Expense>()
        writableDatabase.query(TABLE_EXPENSES, null, null, null, null, null, null).use { c ->
            while (c.moveToNext()) {
                expenses.add(
                    Expense(
                        c.getLong(ID),
                        c.getDouble(AMOUNT),
                        c.getInt(SHARED) == 1,
                        if (c.isNull(PAYER)) null else c.getString(PAYER),
                        if (c.isNull(DESCRIPTION)) null else c.getString(DESCRIPTION)
                    )
                )
            }
        }
        return expenses
    }

    // ------------------------------------------------------------ new bill

    /** Clears participants and expenses. The name history is kept. */
    fun clearBill() {
        writableDatabase.delete(TABLE_EXPENSES, null, null)
        writableDatabase.delete(TABLE_PARTICIPANTS, null, null)
    }

    companion object {
        private const val DATABASE_NAME = "dbfile.sqlite"
        private const val DATABASE_VERSION = 2
        private const val TABLE_ALL_PEOPLE = "todasAsPessoas"
        private const val TABLE_PARTICIPANTS = "pessoaParaRatear"
        private const val TABLE_EXPENSES = "Despesas"

        // column positions (people tables: _id, name | expenses: _id, amount, shared, payer, description)
        const val ID = 0
        const val NAME = 1
        const val AMOUNT = 1
        const val SHARED = 2
        const val PAYER = 3
        const val DESCRIPTION = 4

        @Volatile
        private var instance: DatabaseHandler? = null

        fun getInstance(context: Context): DatabaseHandler =
            instance ?: synchronized(this) {
                instance ?: DatabaseHandler(context.applicationContext).also { instance = it }
            }
    }
}

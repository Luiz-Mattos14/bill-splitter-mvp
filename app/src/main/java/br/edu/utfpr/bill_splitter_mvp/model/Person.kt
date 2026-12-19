package br.edu.utfpr.bill_splitter_mvp.model

/**
 * A person who can take part in the bill split.
 *
 * @property id row id in the database (0 while it is not saved)
 * @property name person name
 */
data class Person(
    val id: Long = 0,
    val name: String
)

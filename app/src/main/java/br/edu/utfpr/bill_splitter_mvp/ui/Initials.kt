package br.edu.utfpr.bill_splitter_mvp.ui

/** First letter of the first and of the last word: "Maria da Silva" -> "MS". */
fun initialsOf(name: String): String {
    val words = name.trim().split( Regex( "\\s+" ) )
    val first = words.first().take( 1 )
    val last = if ( words.size > 1 ) words.last().take( 1 ) else ""
    return ( first + last ).uppercase()
}

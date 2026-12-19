package br.edu.utfpr.bill_splitter_mvp.ui

import android.content.Context
import android.graphics.Typeface
import android.text.Spannable
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import br.edu.utfpr.bill_splitter_mvp.R
import com.google.android.material.color.MaterialColors

/**
 * Adapter of the name suggestions: person icon and the typed part in bold, in the primary color.
 * [typed] gives what is in the field now (the filtering itself is done by the ArrayAdapter).
 */
class SuggestionAdapter(context: Context, names: List<String>, private val typed: () -> String) :
    ArrayAdapter<String>(context, R.layout.list_element_suggestion, R.id.tvNameListElementSuggestion, names) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = super.getView( position, convertView, parent )

        // no line above the first suggestion
        view.findViewById<View>( R.id.vDividerListElementSuggestion ).visibility =
            if ( position == 0 ) View.GONE else View.VISIBLE

        val name = getItem( position ) ?: return view
        val text = SpannableString( name )

        // the match is at the start of the name or of a later word ("da" in "Maria da Silva")
        val query = typed().trim()
        val start = matchStart( name, query )
        if ( query.isNotEmpty() && start >= 0 ) {
            val end = start + query.length
            text.setSpan( StyleSpan( Typeface.BOLD ), start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE )
            text.setSpan(
                ForegroundColorSpan( MaterialColors.getColor( view, androidx.appcompat.R.attr.colorPrimary ) ),
                start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }
        view.findViewById<TextView>( R.id.tvNameListElementSuggestion ).text = text

        return view
    }

    private fun matchStart(name: String, query: String): Int {
        if ( query.isEmpty() ) return -1
        if ( name.startsWith( query, ignoreCase = true ) ) return 0

        val later = name.indexOf( " " + query, ignoreCase = true )
        return if ( later >= 0 ) later + 1 else -1
    }
}

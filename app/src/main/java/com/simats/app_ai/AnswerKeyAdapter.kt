package com.simats.app_ai

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView

class AnswerKeyAdapter(private val questions: List<QuestionAnswer>) :
    RecyclerView.Adapter<AnswerKeyAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val questionNumber: TextView = view.findViewById(R.id.question_number)
        val optionsContainer: LinearLayout = view.findViewById(R.id.options_container)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_answer_key_question, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val question = questions[position]
        holder.questionNumber.text = question.questionNumber.toString()

        val context = holder.itemView.context
        val density = context.resources.displayMetrics.density
        val size = (40 * density).toInt()
        val margin = (4 * density).toInt()

        holder.optionsContainer.removeAllViews()
        for (i in 0 until question.numOptions) {
            val optionView = LayoutInflater.from(context)
                .inflate(R.layout.item_option_bubble, holder.optionsContainer, false) as TextView
            
            optionView.text = ('A' + i).toString()
            
            if (question.selectedOption == i) {
                optionView.setBackgroundResource(R.drawable.option_selected_background)
                optionView.setTextColor(ContextCompat.getColor(context, android.R.color.white))
            } else {
                optionView.setBackgroundResource(R.drawable.option_unselected_background)
                optionView.setTextColor(ContextCompat.getColor(context, android.R.color.black))
            }

            optionView.setOnClickListener {
                question.selectedOption = i
                notifyItemChanged(position)
            }

            // Fix: Use equal width and height to ensure a perfect circle
            val params = LinearLayout.LayoutParams(size, size)
            params.setMargins(margin, 0, margin, 0)
            optionView.layoutParams = params
            
            holder.optionsContainer.addView(optionView)
        }
    }

    override fun getItemCount() = questions.size
}
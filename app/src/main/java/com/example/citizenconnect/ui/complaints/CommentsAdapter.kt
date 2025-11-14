package com.example.smartcitizenconnect.ui.complaints

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.smartcitizenconnect.R
import com.example.smartcitizenconnect.data.model.Comment
import com.example.smartcitizenconnect.utils.DateUtils

/**
 * Adapter for comments list
 */
class CommentsAdapter(
    private val comments: List<Comment>
) : RecyclerView.Adapter<CommentsAdapter.CommentViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CommentViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_comment, parent, false)
        return CommentViewHolder(view)
    }

    override fun onBindViewHolder(holder: CommentViewHolder, position: Int) {
        holder.bind(comments[position])
    }

    override fun getItemCount(): Int = comments.size

    inner class CommentViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvCommentText: TextView = itemView.findViewById(R.id.tvCommentText)
        private val tvUserId: TextView = itemView.findViewById(R.id.tvUserId)
        private val tvTimestamp: TextView = itemView.findViewById(R.id.tvTimestamp)

        fun bind(comment: Comment) {
            tvCommentText.text = comment.text
            
            // Display "Officer Name" or "Citizen Name" based on isOfficial flag
            val prefix = if (comment.isOfficial) "👮 Officer" else "👤 Citizen"
            tvUserId.text = "$prefix ${comment.userName.ifEmpty { comment.userId }}"

            val timestamp = comment.createdAt?.toDate()?.time ?: 0L
            tvTimestamp.text = DateUtils.getRelativeTimeString(timestamp)
        }
    }
}


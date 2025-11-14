package com.example.smartcitizenconnect.ui.chatbot

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.smartcitizenconnect.databinding.ItemChatMessageBinding

/**
 * Adapter for chat messages
 */
class ChatAdapter : ListAdapter<ChatMessage, ChatAdapter.ChatViewHolder>(ChatDiffCallback()) {
    
    override fun submitList(list: List<ChatMessage>?) {
        android.util.Log.d("ChatAdapter", "submitList called with ${list?.size ?: 0} messages")
        list?.forEachIndexed { index, message ->
            android.util.Log.d("ChatAdapter", "  Message $index: isUser=${message.isUser}, text=${message.text.take(30)}...")
        }
        super.submitList(list)
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatViewHolder {
        val binding = ItemChatMessageBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ChatViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: ChatViewHolder, position: Int) {
        val message = getItem(position)
        android.util.Log.d("ChatAdapter", "Binding message at position $position: isUser=${message.isUser}, text=${message.text}")
        holder.bind(message)
    }
    
    class ChatViewHolder(
        private val binding: ItemChatMessageBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(message: ChatMessage) {
            android.util.Log.d("ChatAdapter", "bind() called: isUser=${message.isUser}, text=${message.text.take(50)}")
            if (message.isUser) {
                // User message
                binding.userMessageCard.visibility = android.view.View.VISIBLE
                binding.botMessageCard.visibility = android.view.View.GONE
                binding.tvUserMessage.text = message.text
                binding.tvUserTime.text = message.timestamp
                android.util.Log.d("ChatAdapter", "Showing USER message")
            } else {
                // Bot message
                binding.userMessageCard.visibility = android.view.View.GONE
                binding.botMessageCard.visibility = android.view.View.VISIBLE
                binding.tvBotMessage.text = message.text
                binding.tvBotTime.text = message.timestamp
                android.util.Log.d("ChatAdapter", "Showing BOT message")
            }
        }
    }
    
    class ChatDiffCallback : DiffUtil.ItemCallback<ChatMessage>() {
        override fun areItemsTheSame(oldItem: ChatMessage, newItem: ChatMessage): Boolean {
            return oldItem.timestamp == newItem.timestamp && oldItem.text == newItem.text
        }
        
        override fun areContentsTheSame(oldItem: ChatMessage, newItem: ChatMessage): Boolean {
            return oldItem == newItem
        }
    }
}

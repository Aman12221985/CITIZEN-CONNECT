package com.example.smartcitizenconnect.ui.chatbot

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.smartcitizenconnect.databinding.ActivityChatbotBinding
import kotlinx.coroutines.launch

/**
 * AI-Powered FAQ Chatbot Activity
 * Provides instant answers to common questions using Gemini AI
 */
class ChatbotActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityChatbotBinding
    private val viewModel: ChatbotViewModel by viewModels()
    private lateinit var chatAdapter: ChatAdapter
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatbotBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupUI()
        setupRecyclerView()
        observeViewModel()
        showWelcomeMessage()
    }
    
    private fun setupUI() {
        // Set up toolbar with default colors
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "AI Assistant"
        
        // Ensure EditText is fully visible when focused
        binding.etMessage.setOnFocusChangeListener { view, hasFocus ->
            if (hasFocus) {
                binding.etMessage.post {
                    binding.etMessage.requestFocus()
                }
            }
        }
        
        // Send button click
        binding.btnSend.setOnClickListener {
            sendMessage()
        }
        
        // Quick question chips
        binding.chipHowToSubmit.setOnClickListener {
            sendQuickQuestion("How do I submit a complaint?")
        }
        
        binding.chipTrackStatus.setOnClickListener {
            sendQuickQuestion("How can I track my complaint status?")
        }
        
        binding.chipResponseTime.setOnClickListener {
            sendQuickQuestion("What is the expected response time?")
        }
        
        binding.chipCategories.setOnClickListener {
            sendQuickQuestion("What types of complaints can I report?")
        }
    }
    
    private fun setupRecyclerView() {
        chatAdapter = ChatAdapter()
        binding.rvChat.apply {
            layoutManager = LinearLayoutManager(this@ChatbotActivity)
            adapter = chatAdapter
        }
    }
    
    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.messages.collect { messages ->
                chatAdapter.submitList(messages)
                if (messages.isNotEmpty()) {
                    binding.rvChat.smoothScrollToPosition(messages.size - 1)
                }
            }
        }
        
        lifecycleScope.launch {
            viewModel.isLoading.collect { isLoading ->
                binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
                binding.btnSend.isEnabled = !isLoading
            }
        }
        
        lifecycleScope.launch {
            viewModel.error.collect { error ->
                error?.let {
                    Toast.makeText(this@ChatbotActivity, it, Toast.LENGTH_SHORT).show()
                    viewModel.clearError()
                }
            }
        }
    }
    
    private fun showWelcomeMessage() {
        viewModel.addWelcomeMessage()
    }
    
    private fun sendMessage() {
        val message = binding.etMessage.text.toString().trim()
        
        if (message.isEmpty()) {
            Toast.makeText(this, "Please enter a question", Toast.LENGTH_SHORT).show()
            return
        }
        
        if (message.length < 3) {
            Toast.makeText(this, "Please enter a more specific question", Toast.LENGTH_SHORT).show()
            return
        }
        
        // Clear input
        binding.etMessage.text?.clear()
        
        // Hide quick questions after first message
        binding.quickQuestionsChipGroup.visibility = View.GONE
        
        // Send to AI
        viewModel.sendMessage(message)
    }
    
    private fun sendQuickQuestion(question: String) {
        // Hide quick questions
        binding.quickQuestionsChipGroup.visibility = View.GONE
        
        // Send question
        viewModel.sendMessage(question)
    }
    
    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}

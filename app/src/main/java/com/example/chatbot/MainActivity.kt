package com.example.chatbot

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.ai.client.generativeai.GenerativeModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var editTextMessage: EditText
    private lateinit var buttonSend: Button
    private lateinit var adapter: MessageAdapter
    private val messageList = mutableListOf<Message>()

    // TODO: Replace with your Gemini API Key from Google AI Studio
    private val apiKey = "AIzaSyBaeDZhumo0mArfBDKs-u93rskGzhFgkkc"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize views
        recyclerView = findViewById(R.id.recyclerView)
        editTextMessage = findViewById(R.id.editTextMessage)
        buttonSend = findViewById(R.id.buttonSend)

        // RecyclerView setup
        adapter = MessageAdapter(messageList)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        // Handle Send button
        buttonSend.setOnClickListener {
            val text = editTextMessage.text.toString().trim()
            if (text.isNotEmpty()) {
                addMessage(text, true) // User message
                editTextMessage.text.clear()
                getGeminiResponse(text) // Call Gemini
            }
        }
    }

    private fun addMessage(text: String, isUser: Boolean) {
        messageList.add(Message(text, isUser))
        adapter.notifyItemInserted(messageList.size - 1)
        recyclerView.scrollToPosition(messageList.size - 1)
    }

    private fun getGeminiResponse(prompt: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val model = GenerativeModel(
                    modelName = "gemini-pro",
                    apiKey = apiKey
                )

                val response = model.generateContent(prompt)
                val botReply = response.text ?: "No response"

                withContext(Dispatchers.Main) {
                    addMessage(botReply, false) // Bot message
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    addMessage("Error: ${e.message}", false)
                }
            }
        }
    }
}

package com.example.smartcitizenconnect.utils

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Gemini AI Helper for FAQ Chatbot using REST API
 * Provides intelligent answers to user questions about the app
 */
class GeminiFAQHelper {
    
    private val apiKey = "AIzaSyCeU_pf0-IT9s-DT3M-8tAYmKlV41H1uE4"
    // Using v1 API with gemini-2.5-flash model (latest available)
    private val apiUrl = "https://generativelanguage.googleapis.com/v1/models/gemini-2.5-flash:generateContent?key=$apiKey"
    
    private val systemContext = """
        You are a helpful AI assistant for "Citizen Connect" - a smart citizen complaint management app.
        
        **App Features:**
        - Citizens can submit complaints about civic issues (roads, water, electricity, sanitation, etc.)
        - Upload photos with complaints
        - Track complaint status in real-time
        - Get AI-powered category and priority suggestions
        - View complaint history
        - Receive updates on complaint resolution
        
        **Complaint Categories:**
        1. Infrastructure
        2. Water Supply
        3. Electricity
        4. Roads
        5. Sanitation
        6. Traffic
        7. Street Lights
        8. Parks
        9. Noise Pollution
        10. Waste Management
        11. Drainage
        12. Public Transport
        13. Healthcare
        14. Education
        15. Other
        
        **Complaint Status:**
        - Pending: Just submitted, awaiting review
        - In Progress: Being worked on by officials
        - Resolved: Issue has been fixed
        - Rejected: Complaint was invalid or duplicate
        
        **Priority Levels:**
        - Low: Non-urgent issues
        - Medium: Regular issues
        - High: Important issues affecting many people
        - Critical: Emergency situations requiring immediate attention
        
        **Expected Response Times:**
        - Critical: 2-6 hours
        - High: 24-48 hours
        - Medium: 3-7 days
        - Low: 7-14 days
        
        **How to Submit a Complaint:**
        1. Click "Submit Complaint" on home screen
        2. Enter title and description
        3. AI will suggest category and priority
        4. Add photo (optional but recommended)
        5. Add location using GPS
        6. Click Submit
        
        **How to Track Status:**
        1. Click "My Complaints" on home screen
        2. View all your complaints
        3. Click on any complaint to see details
        4. Check status updates and officer comments
        
        **Important Guidelines:**
        - Be polite and professional
        - Keep answers concise (2-4 sentences)
        - Use emojis sparingly (1-2 max)
        - Focus on app features and usage
        - If asked about something outside app scope, politely redirect to relevant authorities
        - Always be helpful and encouraging
        
        Answer user questions clearly and concisely.
    """.trimIndent()
    
    /**
     * Get AI answer to user question using REST API
     */
    suspend fun getAnswer(question: String): String {
        return try {
            withTimeout(30000) { // 30 second timeout
                withContext(Dispatchers.IO) { // Run on background thread
                    val prompt = """
                        $systemContext
                        
                        User Question: $question
                        
                        Provide a helpful, concise answer (2-4 sentences max). Be friendly and professional.
                    """.trimIndent()
                    
                    // Try REST API first
                    val apiResponse = callGeminiAPI(prompt)
                    if (apiResponse != null) {
                        return@withContext apiResponse
                    }
                    
                    // Fallback if API fails
                    getFallbackAnswer(question)
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("GeminiFAQHelper", "Error getting AI response", e)
            getFallbackAnswer(question)
        }
    }
    
    /**
     * Call Gemini API directly using HTTP
     */
    private fun callGeminiAPI(prompt: String): String? {
        return try {
            val url = URL(apiUrl)
            val connection = url.openConnection() as HttpURLConnection
            
            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/json")
            connection.doOutput = true
            connection.connectTimeout = 10000
            connection.readTimeout = 10000
            
            // Build request body
            val requestBody = JSONObject().apply {
                put("contents", org.json.JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", org.json.JSONArray().apply {
                            put(JSONObject().apply {
                                put("text", prompt)
                            })
                        })
                    })
                })
            }
            
            // Send request
            connection.outputStream.use { os ->
                os.write(requestBody.toString().toByteArray())
            }
            
            // Read response
            val responseCode = connection.responseCode
            android.util.Log.d("GeminiFAQHelper", "Response code: $responseCode")
            android.util.Log.d("GeminiFAQHelper", "Request URL: $apiUrl")
            
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val response = connection.inputStream.bufferedReader().use { it.readText() }
                android.util.Log.d("GeminiFAQHelper", "API Response: $response")
                val jsonResponse = JSONObject(response)
                
                // Parse response
                val candidates = jsonResponse.optJSONArray("candidates")
                android.util.Log.d("GeminiFAQHelper", "Candidates: $candidates")
                if (candidates != null && candidates.length() > 0) {
                    val firstCandidate = candidates.getJSONObject(0)
                    val content = firstCandidate.optJSONObject("content")
                    android.util.Log.d("GeminiFAQHelper", "Content: $content")
                    val parts = content?.optJSONArray("parts")
                    android.util.Log.d("GeminiFAQHelper", "Parts: $parts")
                    if (parts != null && parts.length() > 0) {
                        val text = parts.getJSONObject(0).optString("text")
                        android.util.Log.d("GeminiFAQHelper", "Extracted text: $text")
                        if (text.isNotEmpty()) {
                            val cleanedText = text.trim()
                                .replace("```", "")
                                .replace("**", "")
                                .trim()
                            android.util.Log.d("GeminiFAQHelper", "Returning cleaned text: $cleanedText")
                            return cleanedText
                        }
                    }
                }
                android.util.Log.w("GeminiFAQHelper", "No text found in response")
            } else {
                val errorResponse = connection.errorStream?.bufferedReader()?.use { it.readText() }
                android.util.Log.e("GeminiFAQHelper", "API Error: $responseCode - $errorResponse")
            }
            
            null
        } catch (e: Exception) {
            android.util.Log.e("GeminiFAQHelper", "API call failed", e)
            null
        }
    }
    
    /**
     * Fallback answers for common questions when API fails
     */
    private fun getFallbackAnswer(question: String): String {
        val lowerQuestion = question.lowercase()
        
        return when {
            lowerQuestion.contains("submit") && lowerQuestion.contains("complaint") -> {
                """
                    To submit a complaint:
                    1. Click "Submit Complaint" from home screen
                    2. Fill in details (title, description)
                    3. Add a photo for evidence
                    4. Confirm your location
                    5. Click Submit
                    
                    Our AI will automatically suggest the best category and priority for your issue!
                """.trimIndent()
            }
            
            lowerQuestion.contains("track") || lowerQuestion.contains("status") -> {
                """
                    Track your complaints easily:
                    1. Go to "My Complaints" from home screen
                    2. View all your submitted complaints
                    3. Click on any complaint for full details
                    4. See real-time status updates
                    
                    Status types: Pending → In Progress → Resolved
                """.trimIndent()
            }
            
            lowerQuestion.contains("response time") || lowerQuestion.contains("how long") -> {
                """
                    Expected response times vary by priority:
                    • Critical: 2-6 hours ⚡
                    • High: 24-48 hours
                    • Medium: 3-7 days
                    • Low: 7-14 days
                    
                    You'll receive notifications when your complaint is updated!
                """.trimIndent()
            }
            
            lowerQuestion.contains("category") || lowerQuestion.contains("categories") || lowerQuestion.contains("type") -> {
                """
                    We handle 15 types of civic complaints:
                    🏗️ Infrastructure, Roads, Drainage
                    💡 Electricity, Street Lights
                    💧 Water Supply, Sanitation
                    🚗 Traffic, Public Transport
                    🌳 Parks, Waste Management, Noise Pollution
                    🏥 Healthcare, Education
                    ... and more!
                """.trimIndent()
            }
            
            lowerQuestion.contains("photo") || lowerQuestion.contains("image") || lowerQuestion.contains("picture") -> {
                """
                    Adding photos helps resolve issues faster! 📸
                    
                    You can:
                    • Take a photo directly with camera
                    • Select from your gallery
                    • Photos are stored securely in the cloud
                    
                    Photos are optional but highly recommended as visual evidence.
                """.trimIndent()
            }
            
            lowerQuestion.contains("ai") || lowerQuestion.contains("automatic") -> {
                """
                    Our AI assistant helps you by:
                    • Auto-suggesting the right complaint category
                    • Determining priority level (Low/Medium/High/Critical)
                    • Auto-generating complaint titles
                    • Answering your questions (that's me! 🤖)
                    
                    It makes submitting complaints faster and easier!
                """.trimIndent()
            }
            
            lowerQuestion.contains("location") || lowerQuestion.contains("gps") -> {
                """
                    Location helps officials find and fix issues quickly! 📍
                    
                    To add location:
                    1. Click "Use Current Location" when submitting
                    2. Grant location permission if asked
                    3. Your GPS coordinates are automatically captured
                    
                    Location is required for all complaints.
                """.trimIndent()
            }
            
            lowerQuestion.contains("account") || lowerQuestion.contains("profile") || lowerQuestion.contains("login") -> {
                """
                    Your account features:
                    • Secure login with email/password
                    • Track all your complaints in one place
                    • Receive updates and notifications
                    • View complaint history
                    
                    You must be logged in to submit or track complaints.
                """.trimIndent()
            }
            
            lowerQuestion.contains("delete") || lowerQuestion.contains("cancel") || lowerQuestion.contains("remove") -> {
                """
                    Once submitted, complaints cannot be deleted to maintain integrity. 
                    
                    However:
                    • You can view all your complaints anytime
                    • Officials may mark invalid complaints as "Rejected"
                    • Contact support if you submitted by mistake
                """.trimIndent()
            }
            
            lowerQuestion.contains("notification") || lowerQuestion.contains("alert") || lowerQuestion.contains("update") -> {
                """
                    Stay informed with automatic updates! 🔔
                    
                    You'll receive notifications when:
                    • Your complaint status changes
                    • An officer adds a comment
                    • Your issue is resolved
                    
                    Make sure notifications are enabled in your device settings.
                """.trimIndent()
            }
            
            lowerQuestion.contains("priority") -> {
                """
                    Priority levels help officials respond efficiently:
                    
                    🔴 Critical: Emergency (fire, major leaks, safety hazards)
                    🟠 High: Urgent issues affecting many people
                    🟡 Medium: Regular civic problems
                    🟢 Low: Minor issues, suggestions
                    
                    Our AI automatically suggests priority based on your description!
                """.trimIndent()
            }
            
            lowerQuestion.contains("help") || lowerQuestion.contains("support") -> {
                """
                    I'm here to help! You can ask me about:
                    • How to submit and track complaints
                    • Available complaint categories
                    • Expected response times
                    • App features and usage
                    
                    Just type your question and I'll do my best to assist! 😊
                """.trimIndent()
            }
            
            lowerQuestion.contains("thank") || lowerQuestion.contains("thanks") -> {
                "You're welcome! Happy to help. Feel free to ask if you have more questions! 😊"
            }
            
            else -> {
                """
                    I can help you with questions about:
                    • Submitting complaints
                    • Tracking complaint status
                    • App features and usage
                    • Complaint categories and priorities
                    • Expected response times
                    
                    What would you like to know?
                """.trimIndent()
            }
        }
    }
}

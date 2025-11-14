package com.example.smartcitizenconnect.utils

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * AI Helper class for Gemini API integration using REST API
 * Provides intelligent complaint categorization and priority detection
 */
class GeminiAIHelper {

    companion object {
        // Gemini API key for AI-powered complaint analysis
        private const val GEMINI_API_KEY = "AIzaSyCeU_pf0-IT9s-DT3M-8tAYmKlV41H1uE4"
        // Using v1 API with gemini-2.5-flash model (latest available)
        private const val API_URL = "https://generativelanguage.googleapis.com/v1/models/gemini-2.5-flash:generateContent?key=$GEMINI_API_KEY"
        
        private val categories = listOf(
            "Infrastructure",
            "Water Supply",
            "Electricity",
            "Roads",
            "Sanitation",
            "Traffic",
            "Street Lights",
            "Parks",
            "Noise Pollution",
            "Waste Management",
            "Drainage",
            "Public Transport",
            "Healthcare",
            "Education",
            "Other"
        )
        
        private val priorities = listOf("Low", "Medium", "High", "Critical")
    }

    /**
     * Analyzes complaint description and suggests appropriate category
     * @param description The complaint description text
     * @return Suggested category name
     */
    suspend fun suggestCategory(description: String): String {
        return withContext(Dispatchers.IO) {
            try {
                if (description.isBlank()) return@withContext "Other"
                
                val prompt = """
                    Analyze this complaint and categorize it into ONE of these categories:
                    ${categories.joinToString(", ")}
                    
                    Complaint: "$description"
                    
                    Rules:
                    - Return ONLY the category name, nothing else
                    - If unclear, return "Other"
                    
                    Category:
                """.trimIndent()

                val response = callGeminiAPI(prompt)
                val suggestedCategory = response?.trim() ?: ""
                
                // Validate that the response is one of our categories
                return@withContext if (categories.contains(suggestedCategory)) {
                    suggestedCategory
                } else {
                    // Fallback to keyword matching if AI returns invalid category
                    getCategoryByKeywords(description)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                // Fallback to keyword-based categorization if AI fails
                return@withContext getCategoryByKeywords(description)
            }
        }
    }

    /**
     * Analyzes complaint description and suggests priority level
     * @param description The complaint description text
     * @return Suggested priority level
     */
    suspend fun suggestPriority(description: String): String {
        return withContext(Dispatchers.IO) {
            try {
                if (description.isBlank()) return@withContext "Medium"
                
                val prompt = """
                    Analyze this complaint and assign a priority level.
                    Priority levels: ${priorities.joinToString(", ")}
                    
                    Complaint: "$description"
                    
                    Guidelines:
                    - Critical: Life-threatening, immediate danger, fire, major accidents
                    - High: Significant impact, no water/electricity for days, major road damage
                    - Medium: Moderate issues, streetlight not working, minor leakage
                    - Low: Cosmetic issues, park maintenance, minor repairs
                    
                    Return ONLY the priority level, nothing else.
                    
                    Priority:
                """.trimIndent()

                val response = callGeminiAPI(prompt)
                val suggestedPriority = response?.trim() ?: ""
                
                // Validate response
                return@withContext if (priorities.contains(suggestedPriority)) {
                    suggestedPriority
                } else {
                    getPriorityByKeywords(description)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                return@withContext getPriorityByKeywords(description)
            }
        }
    }
    
    /**
     * Call Gemini API directly using HTTP (must be called from IO dispatcher)
     */
    private suspend fun callGeminiAPI(prompt: String): String? {
        return withContext(Dispatchers.IO) {
            try {
                val url = URL(API_URL)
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
                    put("generationConfig", JSONObject().apply {
                        put("temperature", 0.3)
                        put("topK", 1)
                        put("topP", 0.8)
                        put("maxOutputTokens", 50)
                    })
                }
                
                // Send request
                connection.outputStream.use { os ->
                    os.write(requestBody.toString().toByteArray())
                }
                
                // Read response
                val responseCode = connection.responseCode
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val response = connection.inputStream.bufferedReader().use { it.readText() }
                    val jsonResponse = JSONObject(response)
                    
                    // Parse response
                    val candidates = jsonResponse.optJSONArray("candidates")
                    if (candidates != null && candidates.length() > 0) {
                        val firstCandidate = candidates.getJSONObject(0)
                        val content = firstCandidate.optJSONObject("content")
                        val parts = content?.optJSONArray("parts")
                        if (parts != null && parts.length() > 0) {
                            return@withContext parts.getJSONObject(0).optString("text")?.trim()
                        }
                    }
                }
                
                null
            } catch (e: Exception) {
                android.util.Log.e("GeminiAIHelper", "API call failed", e)
                null
            }
        }
    }

    /**
     * Fallback keyword-based categorization when AI is unavailable
     */
    private fun getCategoryByKeywords(description: String): String {
        val lowerDesc = description.lowercase()
        
        return when {
            lowerDesc.contains("water") || lowerDesc.contains("pipe") || 
            lowerDesc.contains("tap") || lowerDesc.contains("leakage") || 
            lowerDesc.contains("supply") -> "Water Supply"
            
            lowerDesc.contains("light") || lowerDesc.contains("electricity") || 
            lowerDesc.contains("power") || lowerDesc.contains("transformer") || 
            lowerDesc.contains("electrical") -> "Electricity"
            
            lowerDesc.contains("streetlight") || lowerDesc.contains("street light") || 
            lowerDesc.contains("lamp post") || lowerDesc.contains("pole light") -> "Street Lights"
            
            lowerDesc.contains("road") || lowerDesc.contains("pothole") || 
            lowerDesc.contains("street") || lowerDesc.contains("footpath") || 
            lowerDesc.contains("highway") || lowerDesc.contains("pavement") -> "Roads"
            
            lowerDesc.contains("garbage") || lowerDesc.contains("waste") || 
            lowerDesc.contains("trash") || lowerDesc.contains("rubbish") -> "Waste Management"
            
            lowerDesc.contains("sewage") || lowerDesc.contains("drain") || 
            lowerDesc.contains("gutter") || lowerDesc.contains("sewer") || 
            lowerDesc.contains("clogged") -> "Drainage"
            
            lowerDesc.contains("toilet") || lowerDesc.contains("bathroom") || 
            lowerDesc.contains("latrine") || lowerDesc.contains("cleanliness") -> "Sanitation"
            
            lowerDesc.contains("traffic") || lowerDesc.contains("signal") || 
            lowerDesc.contains("congestion") || lowerDesc.contains("vehicle") || 
            lowerDesc.contains("accident") -> "Traffic"
            
            lowerDesc.contains("bus") || lowerDesc.contains("auto") || 
            lowerDesc.contains("transport") || lowerDesc.contains("metro") -> "Public Transport"
            
            lowerDesc.contains("tree") || lowerDesc.contains("park") || 
            lowerDesc.contains("garden") || lowerDesc.contains("green") -> "Parks"
            
            lowerDesc.contains("noise") || lowerDesc.contains("loud") || 
            lowerDesc.contains("sound") || lowerDesc.contains("music") -> "Noise Pollution"
            
            lowerDesc.contains("hospital") || lowerDesc.contains("clinic") || 
            lowerDesc.contains("doctor") || lowerDesc.contains("medical") || 
            lowerDesc.contains("health") -> "Healthcare"
            
            lowerDesc.contains("school") || lowerDesc.contains("education") || 
            lowerDesc.contains("college") || lowerDesc.contains("teacher") -> "Education"
            
            lowerDesc.contains("building") || lowerDesc.contains("construction") || 
            lowerDesc.contains("bridge") || lowerDesc.contains("wall") || 
            lowerDesc.contains("structure") -> "Infrastructure"
            
            else -> "Other"
        }
    }

    /**
     * Fallback keyword-based priority detection when AI is unavailable
     */
    private fun getPriorityByKeywords(description: String): String {
        val lowerDesc = description.lowercase()
        
        return when {
            lowerDesc.contains("fire") || lowerDesc.contains("accident") || 
            lowerDesc.contains("danger") || lowerDesc.contains("emergency") || 
            lowerDesc.contains("urgent") -> "Critical"
            
            lowerDesc.contains("no water") || lowerDesc.contains("no electricity") || 
            lowerDesc.contains("major") || lowerDesc.contains("serious") || 
            lowerDesc.contains("days") -> "High"
            
            lowerDesc.contains("broken") || lowerDesc.contains("not working") || 
            lowerDesc.contains("damaged") || lowerDesc.contains("repair") -> "Medium"
            
            else -> "Low"
        }
    }

    /**
     * Comprehensive analysis - returns both category and priority
     */
    suspend fun analyzeComplaint(description: String): ComplaintAnalysis {
        return withContext(Dispatchers.IO) {
            ComplaintAnalysis(
                suggestedCategory = suggestCategory(description),
                suggestedPriority = suggestPriority(description),
                confidence = if (GEMINI_API_KEY != "YOUR_GEMINI_API_KEY_HERE") "High" else "Medium"
            )
        }
    }
}

/**
 * Data class to hold AI analysis results
 */
data class ComplaintAnalysis(
    val suggestedCategory: String,
    val suggestedPriority: String,
    val confidence: String
)

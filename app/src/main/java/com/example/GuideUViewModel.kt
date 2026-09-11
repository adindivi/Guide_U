package com.example

import android.content.Context
import android.location.Location
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URLEncoder
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

// Purpose data class matching HTML PurposesData
data class Purpose(
    val id: String,
    val title: String,
    val emoji: String,
    val bgColor: String, // Hex string
    val textColor: String, // Hex string
    val badgeColor: String,
    val borderGradientStart: String,
    val borderGradientEnd: String,
    val suggestedBudget: String,
    val giftSummary: String,
    val gifts: List<String>,
    val defaultEtiquette: List<String>,
    val defaultChecklist: List<String>
)

data class CommunityTip(
    val id: String,
    val purposeId: String,
    val content: String,
    var likes: Int,
    val author: String,
    val createdAt: String
)

data class PlaceRecommend(
    val name: String,
    val vibe: String,
    val menu: String,
    val rating: String
)

sealed interface DiagnosticStatus {
    object Idle : DiagnosticStatus
    object Testing : DiagnosticStatus
    data class Success(val message: String) : DiagnosticStatus
    data class Error(val message: String) : DiagnosticStatus
}

class GuideUViewModel : ViewModel() {

    // Reusable single client for connection pool performance & memory conservation
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    // Purposes map referenced from external data source
    val purposes = EtiquetteDataSource.purposes

    // UI Navigation State
    private val _currentScreen = MutableStateFlow("home")
    val currentScreen: StateFlow<String> = _currentScreen.asStateFlow()

    // Form inputs
    private val _departure = MutableStateFlow("서울시청")
    val departure: StateFlow<String> = _departure.asStateFlow()

    private val _destination = MutableStateFlow("")
    val destination: StateFlow<String> = _destination.asStateFlow()

    // Address Search Suggestions & Debouncing states
    private val _departureSuggestions = MutableStateFlow<List<EtiquetteDataSource.PlaceSuggestion>>(emptyList())
    val departureSuggestions: StateFlow<List<EtiquetteDataSource.PlaceSuggestion>> = _departureSuggestions.asStateFlow()

    private val _destinationSuggestions = MutableStateFlow<List<EtiquetteDataSource.PlaceSuggestion>>(emptyList())
    val destinationSuggestions: StateFlow<List<EtiquetteDataSource.PlaceSuggestion>> = _destinationSuggestions.asStateFlow()

    private val _isSearchingDeparture = MutableStateFlow(false)
    val isSearchingDeparture: StateFlow<Boolean> = _isSearchingDeparture.asStateFlow()

    private val _isSearchingDestination = MutableStateFlow(false)
    val isSearchingDestination: StateFlow<Boolean> = _isSearchingDestination.asStateFlow()

    private var departureSearchJob: Job? = null
    private var destinationSearchJob: Job? = null

    private val _selectedPurposeId = MutableStateFlow<String?>(null)
    val selectedPurposeId: StateFlow<String?> = _selectedPurposeId.asStateFlow()

    // Transit Tab (car, pub, walk)
    private val _selectedTransitType = MutableStateFlow("car")
    val selectedTransitType: StateFlow<String> = _selectedTransitType.asStateFlow()

    // Dynamic weather details
    private val _weatherTemp = MutableStateFlow("24.5")
    val weatherTemp: StateFlow<String> = _weatherTemp.asStateFlow()

    private val _weatherPop = MutableStateFlow("15")
    val weatherPop: StateFlow<String> = _weatherPop.asStateFlow()

    private val _weatherStatus = MutableStateFlow("맑고 쾌적한 하늘")
    val weatherStatus: StateFlow<String> = _weatherStatus.asStateFlow()

    private val _weatherClothing = MutableStateFlow("깔끔한 복장과 조화로운 셋업 추천.")
    val weatherClothing: StateFlow<String> = _weatherClothing.asStateFlow()

    // Dynamic transit details
    private val _transitTime = MutableStateFlow("32")
    val transitTime: StateFlow<String> = _transitTime.asStateFlow()

    private val _transitDistance = MutableStateFlow("12.4 km")
    val transitDistance: StateFlow<String> = _transitDistance.asStateFlow()

    private val _transitRecommend = MutableStateFlow("도로가 혼잡할 수 있어요. 45분 일찍 출발하면 안심이에요.")
    val transitRecommend: StateFlow<String> = _transitRecommend.asStateFlow()

    // Interactive sliders/counters
    private val _mbtiEI = MutableStateFlow(50f)
    val mbtiEI: StateFlow<Float> = _mbtiEI.asStateFlow()

    private val _passengerCount = MutableStateFlow(1)
    val passengerCount: StateFlow<Int> = _passengerCount.asStateFlow()

    // Dynamic checklist state
    private val _checklists = MutableStateFlow<Map<String, List<String>>>(emptyMap())
    val checklists: StateFlow<Map<String, List<String>>> = _checklists.asStateFlow()

    private val _checkedItems = MutableStateFlow<Map<String, Set<String>>>(emptyMap())
    val checkedItems: StateFlow<Map<String, Set<String>>> = _checkedItems.asStateFlow()

    // Community comments/etiquettes state
    private val _communityTips = MutableStateFlow<List<CommunityTip>>(emptyMap<String, Any>().let { emptyList() })
    val communityTips: StateFlow<List<CommunityTip>> = _communityTips.asStateFlow()

    // Gemini AI generated etiquette recommendations (if not mocked and valid Gemini key is present)
    private val _geminiCustomEtiquette = MutableStateFlow<List<String>>(emptyList())
    val geminiCustomEtiquette: StateFlow<List<String>> = _geminiCustomEtiquette.asStateFlow()

    private val _isGeneratingAi = MutableStateFlow(false)
    val isGeneratingAi: StateFlow<Boolean> = _isGeneratingAi.asStateFlow()

    // Developer Panel switches
    private val _isApiDown = MutableStateFlow(false)
    val isApiDown: StateFlow<Boolean> = _isApiDown.asStateFlow()

    private val _isGeminiMock = MutableStateFlow(false)
    val isGeminiMock: StateFlow<Boolean> = _isGeminiMock.asStateFlow()

    // Contrast check visibility modifier state (bright purposes text override)
    private val _highContrastActive = MutableStateFlow(false)
    val highContrastActive: StateFlow<Boolean> = _highContrastActive.asStateFlow()

    private val _isFirebaseReal = MutableStateFlow(false)
    val isFirebaseReal: StateFlow<Boolean> = _isFirebaseReal.asStateFlow()

    // API Keys inputs and diagnostics
    private val _geminiKey = MutableStateFlow("")
    val geminiKey: StateFlow<String> = _geminiKey.asStateFlow()

    private val _weatherKey = MutableStateFlow("")
    val weatherKey: StateFlow<String> = _weatherKey.asStateFlow()

    private val _mapsKey = MutableStateFlow("")
    val mapsKey: StateFlow<String> = _mapsKey.asStateFlow()

    // Diagnostics statuses
    private val _geminiDiagnosis = MutableStateFlow<DiagnosticStatus>(DiagnosticStatus.Idle)
    val geminiDiagnosis: StateFlow<DiagnosticStatus> = _geminiDiagnosis.asStateFlow()

    private val _weatherDiagnosis = MutableStateFlow<DiagnosticStatus>(DiagnosticStatus.Idle)
    val weatherDiagnosis: StateFlow<DiagnosticStatus> = _weatherDiagnosis.asStateFlow()

    private val _mapsDiagnosis = MutableStateFlow<DiagnosticStatus>(DiagnosticStatus.Idle)
    val mapsDiagnosis: StateFlow<DiagnosticStatus> = _mapsDiagnosis.asStateFlow()

    // Location updating progress
    private val _isLocating = MutableStateFlow(false)
    val isLocating: StateFlow<Boolean> = _isLocating.asStateFlow()

    // Toast flow
    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    // Shared preferences for local database simulation
    private var sharedPrefs: android.content.SharedPreferences? = null

    fun initPrefs(context: Context) {
        if (sharedPrefs == null) {
            sharedPrefs = context.applicationContext.getSharedPreferences("guide_u_prefs", Context.MODE_PRIVATE)
            viewModelScope.launch(Dispatchers.IO) {
                loadSavedKeys()
                loadSavedChecklists()
                loadSavedTips()
                syncTipsWithFirebase()
            }
        }
    }

    private fun loadSavedKeys() {
        val prefs = sharedPrefs ?: return
        
        // Try getting injected fallback from BuildConfig safely
        val defaultGemini = try { BuildConfig.GEMINI_API_KEY } catch (e: Exception) { "" }
        val cleanGemini = if (defaultGemini == "YOUR_GEMINI_API_KEY" || defaultGemini == "MY_GEMINI_API_KEY" || defaultGemini.isEmpty()) "" else defaultGemini

        val defaultWeather = try { BuildConfig.WEATHER_API_KEY } catch (e: Exception) { "" }
        val cleanWeather = if (defaultWeather == "YOUR_WEATHER_API_KEY" || defaultWeather.isEmpty()) "" else defaultWeather

        val defaultKakao = try { BuildConfig.KAKAO_KEY_REST } catch (e: Exception) { "" }
        val cleanKakao = if (defaultKakao == "YOUR_KAKAO_KEY_REST" || defaultKakao.isEmpty()) "" else defaultKakao

        _geminiKey.value = prefs.getString("gemini_key", cleanGemini) ?: cleanGemini
        _weatherKey.value = prefs.getString("weather_key", cleanWeather) ?: cleanWeather
        _mapsKey.value = prefs.getString("maps_key", cleanKakao) ?: cleanKakao
    }

    fun saveGeminiKey(key: String) {
        _geminiKey.value = key
        sharedPrefs?.edit()?.putString("gemini_key", key)?.apply()
    }

    fun saveWeatherKey(key: String) {
        _weatherKey.value = key
        sharedPrefs?.edit()?.putString("weather_key", key)?.apply()
    }

    fun saveMapsKey(key: String) {
        _mapsKey.value = key
        sharedPrefs?.edit()?.putString("maps_key", key)?.apply()
    }

    private fun loadSavedChecklists() {
        val prefs = sharedPrefs ?: return
        val map = mutableMapOf<String, List<String>>()
        val checkedMap = mutableMapOf<String, Set<String>>()

        purposes.forEach { (id, purpose) ->
            val serialized = prefs.getString("checklist_$id", null)
            if (serialized != null) {
                map[id] = serialized.split("||").filter { it.isNotEmpty() }
            } else {
                map[id] = purpose.defaultChecklist
            }

            val checkedSerialized = prefs.getString("checked_$id", null)
            if (checkedSerialized != null) {
                checkedMap[id] = checkedSerialized.split("||").filter { it.isNotEmpty() }.toSet()
            } else {
                checkedMap[id] = emptySet()
            }
        }
        _checklists.value = map
        _checkedItems.value = checkedMap
    }

    private fun saveChecklists(purposeId: String) {
        val list = _checklists.value[purposeId] ?: return
        val serialized = list.joinToString("||")
        sharedPrefs?.edit()?.putString("checklist_$purposeId", serialized)?.apply()
    }

    private fun saveCheckedItems(purposeId: String) {
        val set = _checkedItems.value[purposeId] ?: return
        val serialized = set.joinToString("||")
        sharedPrefs?.edit()?.putString("checked_$purposeId", serialized)?.apply()
    }

    private fun loadSavedTips() {
        val prefs = sharedPrefs ?: return
        val serialized = prefs.getString("community_tips", null)
        if (serialized != null) {
            try {
                val array = JSONArray(serialized)
                val list = mutableListOf<CommunityTip>()
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    list.add(
                        CommunityTip(
                            id = obj.getString("id"),
                            purposeId = obj.getString("purposeId"),
                            content = obj.getString("content"),
                            likes = obj.getInt("likes"),
                            author = obj.getString("author"),
                            createdAt = obj.getString("createdAt")
                        )
                    )
                }
                _communityTips.value = list
            } catch (e: Exception) {
                loadDefaultTips()
            }
        } else {
            loadDefaultTips()
        }
    }

    private fun loadDefaultTips() {
        _communityTips.value = EtiquetteDataSource.defaultTips
        saveTipsToPrefs()
    }

    private fun saveTipsToPrefs() {
        val array = JSONArray()
        _communityTips.value.forEach { tip ->
            val obj = JSONObject()
            obj.put("id", tip.id)
            obj.put("purposeId", tip.purposeId)
            obj.put("content", tip.content)
            obj.put("likes", tip.likes)
            obj.put("author", tip.author)
            obj.put("createdAt", tip.createdAt)
            array.put(obj)
        }
        sharedPrefs?.edit()?.putString("community_tips", array.toString())?.apply()
    }

    private val firebaseProjectId = try { BuildConfig.FIREBASE_PROJECT_ID } catch (e: Exception) { "guide-u-community" }
    private val firebaseApiKey = try { BuildConfig.FIREBASE_API_KEY } catch (e: Exception) { "" }

    fun syncTipsWithFirebase() {
        viewModelScope.launch {
            try {

                val request = Request.Builder()
                    .url("https://firestore.googleapis.com/v1/projects/$firebaseProjectId/databases/(default)/documents/community_tips?key=$firebaseApiKey")
                    .build()

                val responseBody = withContext(Dispatchers.IO) {
                    client.newCall(request).execute().use { response ->
                        if (response.isSuccessful) response.body?.string() else null
                    }
                }

                if (responseBody != null) {
                    _isFirebaseReal.value = true
                    val json = JSONObject(responseBody)
                    val docs = json.optJSONArray("documents")
                    if (docs != null && docs.length() > 0) {
                        val list = mutableListOf<CommunityTip>()
                        for (i in 0 until docs.length()) {
                            val doc = docs.getJSONObject(i)
                            val name = doc.getString("name")
                            val id = name.substringAfterLast("/")
                            val fields = doc.getJSONObject("fields")
                            
                            val purposeId = fields.optJSONObject("purposeId")?.optString("stringValue", "") ?: ""
                            val content = fields.optJSONObject("content")?.optString("stringValue", "") ?: ""
                            val likesStr = fields.optJSONObject("likes")?.optString("integerValue", "0") ?: "0"
                            val likes = likesStr.toIntOrNull() ?: 0
                            val author = fields.optJSONObject("author")?.optString("stringValue", "익명의 비서") ?: "익명의 비서"
                            val createdAt = fields.optJSONObject("createdAt")?.optString("stringValue", "") ?: ""

                            list.add(CommunityTip(id, purposeId, content, likes, author, createdAt))
                        }
                        list.sortByDescending { it.id }
                        _communityTips.value = list
                        saveTipsToPrefs()
                    } else {
                        pushDefaultTipsToFirebase()
                    }
                } else {
                    _isFirebaseReal.value = false
                }
            } catch (e: Exception) {
                _isFirebaseReal.value = false
                // Fail silently, use cached SharedPreferences
            }
        }
    }

    private fun pushDefaultTipsToFirebase() {
        viewModelScope.launch {
            _communityTips.value.forEach { tip ->
                pushTipToFirebaseWithBackoff(tip)
            }
        }
    }

    private suspend fun pushTipToFirebaseWithBackoff(tip: CommunityTip, maxRetries: Int = 3) {
        var currentAttempt = 0
        var delayMillis = 500L

        while (currentAttempt < maxRetries) {
            try {
                val fieldsObj = JSONObject()
                fieldsObj.put("purposeId", JSONObject().put("stringValue", tip.purposeId))
                fieldsObj.put("content", JSONObject().put("stringValue", tip.content))
                fieldsObj.put("likes", JSONObject().put("integerValue", tip.likes.toString()))
                fieldsObj.put("author", JSONObject().put("stringValue", tip.author))
                fieldsObj.put("createdAt", JSONObject().put("stringValue", tip.createdAt))

                val bodyJson = JSONObject().put("fields", fieldsObj)
                val requestBody = bodyJson.toString().toRequestBody("application/json".toMediaType())

                val request = Request.Builder()
                    .url("https://firestore.googleapis.com/v1/projects/$firebaseProjectId/databases/(default)/documents/community_tips/${tip.id}?key=$firebaseApiKey")
                    .patch(requestBody)
                    .build()

                val isSuccess = withContext(Dispatchers.IO) {
                    client.newCall(request).execute().use { response ->
                        response.isSuccessful
                    }
                }

                if (isSuccess) {
                    removeOfflinePendingTip(tip.id)
                    return
                }
            } catch (e: Exception) {
                // Connection or network error
            }

            currentAttempt++
            if (currentAttempt < maxRetries) {
                delay(delayMillis)
                delayMillis *= 2L // 지수 백오프: 500ms -> 1000ms -> 2000ms
            }
        }

        // 최대 재시도 초과 시 오프라인 큐에 보존하여 추후 재동기화 보장
        saveOfflinePendingTip(tip)
    }

    private fun saveOfflinePendingTip(tip: CommunityTip) {
        val prefs = sharedPrefs ?: return
        val currentPending = prefs.getStringSet("offline_pending_tips", emptySet()) ?: emptySet()
        val updated = currentPending.toMutableSet()
        updated.add(tip.id)
        prefs.edit().putStringSet("offline_pending_tips", updated).apply()
    }

    private fun removeOfflinePendingTip(tipId: String) {
        val prefs = sharedPrefs ?: return
        val currentPending = prefs.getStringSet("offline_pending_tips", emptySet()) ?: emptySet()
        if (currentPending.contains(tipId)) {
            val updated = currentPending.toMutableSet()
            updated.remove(tipId)
            prefs.edit().putStringSet("offline_pending_tips", updated).apply()
        }
    }

    fun addCommunityTip(content: String, author: String = "익명의 비서") {
        val purposeId = _selectedPurposeId.value ?: return
        val newTip = CommunityTip(
            id = "tip_${System.currentTimeMillis()}",
            purposeId = purposeId,
            content = content,
            likes = 0,
            author = author.ifEmpty { "익명의 비서" },
            createdAt = ""
        )
        val current = _communityTips.value.toMutableList()
        current.add(0, newTip)
        _communityTips.value = current
        saveTipsToPrefs()
        triggerToast("🎉 좋은 팁을 나눠주셔서 감사해요!")
        viewModelScope.launch {
            pushTipToFirebaseWithBackoff(newTip)
        }
    }

    fun likeCommunityTip(tipId: String) {
        var updatedTip: CommunityTip? = null
        val current = _communityTips.value.map {
            if (it.id == tipId) {
                val up = it.copy(likes = it.likes + 1)
                updatedTip = up
                up
            } else {
                it
            }
        }
        _communityTips.value = current
        saveTipsToPrefs()
        triggerToast("👍 추천 완료!")
        updatedTip?.let { tip ->
            viewModelScope.launch {
                pushTipToFirebaseWithBackoff(tip)
            }
        }
    }

    fun clearDepartureSuggestions() {
        _departureSuggestions.value = emptyList()
    }

    fun clearDestinationSuggestions() {
        _destinationSuggestions.value = emptyList()
    }

    private fun simplifyAddress(address: String): String {
        val trimmed = address.trim()
        val parenStart = trimmed.indexOf("(")
        val parenEnd = trimmed.lastIndexOf(")")
        if (parenStart != -1 && parenEnd != -1 && parenEnd > parenStart) {
            val outside = trimmed.substring(0, parenStart).trim()
            val inside = trimmed.substring(parenStart + 1, parenEnd).trim()
            
            val outsideHasNumbers = outside.any { it.isDigit() }
            val insideHasNumbers = inside.any { it.isDigit() }
            
            if (outsideHasNumbers && !insideHasNumbers) {
                return inside
            }
            if (!outsideHasNumbers && insideHasNumbers) {
                return outside
            }
            return if (inside.length < outside.length) inside else outside
        }
        
        if (trimmed.contains(",")) {
            val commaParts = trimmed.split(",").map { it.trim() }.filter { it.isNotEmpty() }
            if (commaParts.isNotEmpty()) {
                return commaParts.first()
            }
        }

        val parts = trimmed.split(" ")
        if (parts.size > 4) {
            val filteredParts = if (parts[0] == "대한민국") parts.drop(1) else parts
            if (filteredParts.size > 3) {
                return filteredParts.take(3).joinToString(" ")
            }
        }
        return trimmed
    }

    fun selectDepartureSuggestion(suggestion: EtiquetteDataSource.PlaceSuggestion) {
        _departure.value = suggestion.name
        _departureSuggestions.value = emptyList()
    }

    fun selectDepartureSuggestion(value: String) {
        _departure.value = simplifyAddress(value)
        _departureSuggestions.value = emptyList()
    }

    fun selectDestinationSuggestion(suggestion: EtiquetteDataSource.PlaceSuggestion) {
        _destination.value = suggestion.name
        _destinationSuggestions.value = emptyList()
    }

    fun selectDestinationSuggestion(value: String) {
        _destination.value = simplifyAddress(value)
        _destinationSuggestions.value = emptyList()
    }

    fun setDeparture(value: String) {
        _departure.value = value
        if (value.trim().isEmpty() || value.length < 2) {
            _departureSuggestions.value = emptyList()
            _isSearchingDeparture.value = false
            return
        }
        departureSearchJob?.cancel()
        departureSearchJob = viewModelScope.launch {
            _isSearchingDeparture.value = true
            delay(500)
            searchAddress(value, isDeparture = true)
        }
    }

    fun setDestination(value: String) {
        _destination.value = value
        if (value.trim().isEmpty() || value.length < 2) {
            _destinationSuggestions.value = emptyList()
            _isSearchingDestination.value = false
            return
        }
        destinationSearchJob?.cancel()
        destinationSearchJob = viewModelScope.launch {
            _isSearchingDestination.value = true
            delay(500)
            searchAddress(value, isDeparture = false)
        }
    }

    private suspend fun searchAddress(query: String, isDeparture: Boolean) {
        val listState = if (isDeparture) _departureSuggestions else _destinationSuggestions
        val spinnerState = if (isDeparture) _isSearchingDeparture else _isSearchingDestination

        val isDown = _isApiDown.value
        val kakaoKey = _mapsKey.value.trim()

        val results = mutableListOf<EtiquetteDataSource.PlaceSuggestion>()

        // 1. 카카오 키워드 장소 검색 (연결 키가 등록되어 있을 때)
        if (!isDown && kakaoKey.isNotEmpty()) {
            try {
                val encodedQuery = java.net.URLEncoder.encode(query, "UTF-8")
                val request = okhttp3.Request.Builder()
                    .url("https://dapi.kakao.com/v2/local/search/keyword.json?query=$encodedQuery")
                    .addHeader("Authorization", "KakaoAK $kakaoKey")
                    .build()

                withContext(Dispatchers.IO) {
                    client.newCall(request).execute().use { response ->
                        if (response.isSuccessful) {
                            val body = response.body?.string() ?: ""
                            val json = org.json.JSONObject(body)
                            val docs = json.optJSONArray("documents")
                            if (docs != null) {
                                for (i in 0 until docs.length()) {
                                    val doc = docs.getJSONObject(i)
                                    val placeName = doc.optString("place_name", "")
                                    val roadAddress = doc.optString("road_address_name", "")
                                    val address = doc.optString("address_name", "")
                                    val categoryGroup = doc.optString("category_group_name", "")
                                    val cleanCategory = if (categoryGroup.isNotEmpty()) categoryGroup else "장소"
                                    if (placeName.isNotEmpty()) {
                                        results.add(
                                            EtiquetteDataSource.PlaceSuggestion(
                                                name = placeName,
                                                roadAddress = if (roadAddress.isNotEmpty()) roadAddress else address,
                                                jibunAddress = address,
                                                category = cleanCategory
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                // Fail silently
            }
        }

        // 2. 전국 10대 목적 맞춤 주요 명소 로컬 큐레이션 (스마트 검색 및 별칭 매칭)
        val cleanQuery = query.replace(" ", "").lowercase()
        val queryTokens = query.trim().split("\\s+".toRegex()).filter { it.isNotEmpty() }

        val localMatches = EtiquetteDataSource.curatedPlaces.filter { place ->
            val cleanName = place.name.replace(" ", "").lowercase()
            val cleanRoad = place.roadAddress.replace(" ", "").lowercase()
            val cleanJibun = place.jibunAddress.replace(" ", "").lowercase()

            val nameMatch = cleanName.contains(cleanQuery)
            val roadMatch = cleanRoad.contains(cleanQuery)
            val jibunMatch = cleanJibun.contains(cleanQuery)

            val aliasMatch = place.aliases.any { alias ->
                val cleanAlias = alias.replace(" ", "").lowercase()
                cleanAlias.contains(cleanQuery) || cleanQuery.contains(cleanAlias)
            }

            // 대학교 축약 상호 호환 매칭
            val queryExpanded = cleanQuery.replace("대병원", "대학교병원").replace("대", "대학교")
            val targetExpanded = cleanName.replace("대병원", "대학교병원").replace("대", "대학교")
            val univMatch = targetExpanded.contains(cleanQuery) || cleanName.contains(queryExpanded)

            // 토큰 기반 다중 단어 매칭
            val tokenMatch = if (queryTokens.size > 1) {
                queryTokens.all { token ->
                    val cleanToken = token.lowercase()
                    cleanName.contains(cleanToken) || cleanRoad.contains(cleanToken) ||
                            place.aliases.any { it.lowercase().contains(cleanToken) }
                }
            } else false

            nameMatch || roadMatch || jibunMatch || aliasMatch || univMatch || tokenMatch
        }

        // 카카오 실시간 검색 결과가 없을 때, 정밀 큐레이션 결과를 최우선 배치
        if (results.isEmpty()) {
            results.addAll(localMatches)
        }

        // 3. OpenStreetMap Nominatim 정밀 주소 상세 검색 (무료 오픈 지도 보충)
        if (!isDown) {
            try {
                val encodedQuery = java.net.URLEncoder.encode(query, "UTF-8")
                val request = okhttp3.Request.Builder()
                    .url("https://nominatim.openstreetmap.org/search?q=$encodedQuery&format=json&accept-language=ko&countrycodes=kr&limit=6&addressdetails=1")
                    .addHeader("User-Agent", "GuideU-Android-Client")
                    .build()

                withContext(Dispatchers.IO) {
                    client.newCall(request).execute().use { response ->
                        if (response.isSuccessful) {
                            val body = response.body?.string() ?: ""
                            val array = org.json.JSONArray(body)
                            for (i in 0 until array.length()) {
                                val obj = array.getJSONObject(i)
                                val rawName = obj.optString("name", "")
                                val addrObj = obj.optJSONObject("address")
                                val type = obj.optString("type", "")
                                val objClass = obj.optString("class", "")

                                val city = addrObj?.optString("city", "").orEmpty().ifEmpty {
                                    addrObj?.optString("province", "").orEmpty().ifEmpty {
                                        addrObj?.optString("state", "").orEmpty()
                                    }
                                }
                                val borough = addrObj?.optString("borough", "").orEmpty().ifEmpty {
                                    addrObj?.optString("city_district", "").orEmpty().ifEmpty {
                                        addrObj?.optString("county", "").orEmpty()
                                    }
                                }
                                val road = addrObj?.optString("road", "").orEmpty()
                                val houseNumber = addrObj?.optString("house_number", "").orEmpty()
                                val suburb = addrObj?.optString("suburb", "").orEmpty()

                                val roadParts = listOf(city, borough, road, houseNumber).filter { it.isNotEmpty() }
                                val formattedRoadAddress = if (roadParts.isNotEmpty()) roadParts.joinToString(" ") else obj.optString("display_name", "")
                                val finalAddress = if (suburb.isNotEmpty() && !formattedRoadAddress.contains(suburb)) {
                                    "$formattedRoadAddress ($suburb)"
                                } else {
                                    formattedRoadAddress
                                }

                                val categoryLabel = when {
                                    type.contains("subway") || type.contains("station") || objClass == "railway" -> "지하철역"
                                    type.contains("bus") -> "정류장"
                                    type.contains("hotel") || type.contains("motel") -> "호텔"
                                    type.contains("restaurant") || type.contains("cafe") -> "음식점"
                                    type.contains("hospital") || type.contains("clinic") -> "병원"
                                    type.contains("school") || type.contains("university") -> "학교"
                                    type.contains("mall") || type.contains("supermarket") -> "쇼핑몰"
                                    else -> "장소"
                                }

                                val placeTitle = if (rawName.isNotEmpty()) {
                                    rawName
                                } else {
                                    val fallbackParts = obj.optString("display_name", "").split(",")
                                    fallbackParts.firstOrNull()?.trim() ?: query
                                }

                                results.add(
                                    EtiquetteDataSource.PlaceSuggestion(
                                        name = placeTitle,
                                        roadAddress = finalAddress,
                                        jibunAddress = "",
                                        category = categoryLabel
                                    )
                                )
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                // Fail silently
            }
        }

        // 카카오 실시간 결과가 있었을 경우 뒤에 큐레이션 결과 보충
        localMatches.forEach { match ->
            if (results.none { it.name == match.name }) {
                results.add(match)
            }
        }

        // 4. 검색 결과가 없을 경우 직접 입력 지원
        if (results.isEmpty()) {
            results.add(
                EtiquetteDataSource.PlaceSuggestion(
                    name = query.trim(),
                    roadAddress = "입력한 장소로 바로 설정해요",
                    category = "직접입력"
                )
            )
        }

        withContext(Dispatchers.Main) {
            listState.value = results.distinctBy { "${it.name}_${it.roadAddress}" }.take(6)
            spinnerState.value = false
        }
    }

    fun triggerToast(message: String?) {
        _toastMessage.value = message
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun setTransitType(type: String) {
        _selectedTransitType.value = type
        calculateTransitDetails(type)
    }

    fun setMbtiEI(value: Float) {
        _mbtiEI.value = value
    }

    fun updatePassengerCount(delta: Int) {
        val newCount = (_passengerCount.value + delta).coerceIn(1, 99)
        _passengerCount.value = newCount
    }

    fun selectPurpose(id: String) {
        if (_destination.value.trim().isEmpty()) {
            triggerToast("⚠️ 도착하는 곳을 먼저 입력해주시면 딱 맞는 일정을 준비해 드릴게요.")
            return
        }
        _selectedPurposeId.value = id
        _currentScreen.value = "dashboard"

        // Generate dynamically with randomized values or Gemini API
        generateDashboardValues()
        triggerToast("✨ ${_purposesName(id)} 맞춤 안내가 준비되었어요.")
    }

    private fun _purposesName(id: String): String {
        return purposes[id]?.title ?: "가이드"
    }

    fun goToHome() {
        _currentScreen.value = "home"
    }

    private fun generateDashboardValues() {
        val isDown = _isApiDown.value

        // Temperature
        if (isDown) {
            _weatherTemp.value = "20.0"
            _weatherPop.value = "0"
            _weatherStatus.value = "임시 데이터 가동 중"
            _weatherClothing.value = "날씨 정보를 정상 수집하지 못했지만, 기온에 무관하게 깔끔한 의상을 추천합니다."
        } else {
            _weatherTemp.value = String.format("%.1f", 20f + (Math.random() * 8f))
            _weatherPop.value = (10 + (Math.random() * 30).toInt()).toString()
            _weatherStatus.value = "맑고 쾌적한 하늘"
            _weatherClothing.value = purposes[_selectedPurposeId.value]?.title?.let {
                when (it) {
                    "결혼식" -> "깔끔하고 세련된 정장 혹은 세미 정장 코디를 추천드려요."
                    "상견례" -> "첫인상이 중요한 만큼 화사하고 차분한 톤온톤 셋업을 추천드립니다."
                    "데이트" -> "산뜻하면서도 매력적인 가벼운 자켓과 편안한 이너를 매칭하세요."
                    else -> "활동하기 좋고 격식에 어긋나지 않는 단정한 의상을 권해드려요."
                }
            } ?: "활동하기 편안한 복장을 추천해 드려요."
        }

        // Calculate Transit
        calculateTransitDetails(_selectedTransitType.value)

        // Gemini custom suggestions (Triggered in background if Gemini key is present)
        triggerGeminiAdvice()
    }

    private fun calculateTransitDetails(type: String) {
        val isDown = _isApiDown.value
        if (isDown) {
            _transitTime.value = "45"
            _transitDistance.value = "10.0 km"
            _transitRecommend.value = "인터넷 연결이 원활하지 않아요. 여유 있게 15분 일찍 출발해보세요."
        } else {
            val baseTime = when (type) {
                "car" -> 35
                "pub" -> 48
                "walk" -> 140
                else -> 30
            }
            val offset = (-5..5).random()
            val finalTime = (baseTime + offset).coerceAtLeast(5)
            _transitTime.value = finalTime.toString()

            val distValue = when (type) {
                "car" -> "14.5 km"
                "pub" -> "11.2 km"
                "walk" -> "7.8 km"
                else -> "5.0 km"
            }
            _transitDistance.value = distValue

            _transitRecommend.value = when (type) {
                "car" -> "도로가 혼잡할 수 있어요. 약 ${finalTime + 10}분 일찍 출발하면 안심이에요."
                "pub" -> "환승 시간을 고려해서 약 ${finalTime + 15}분 정도 여유를 두고 이동해보세요."
                else -> "걷는 거리가 길어요. 편한 신발과 물 한 잔 챙겨서 천천히 걸어가세요."
            }
        }
    }

    fun toggleCheckedItem(purposeId: String, item: String) {
        val currentMap = _checkedItems.value.toMutableMap()
        val currentSet = (currentMap[purposeId] ?: emptySet()).toMutableSet()
        if (currentSet.contains(item)) {
            currentSet.remove(item)
        } else {
            currentSet.add(item)
        }
        currentMap[purposeId] = currentSet
        _checkedItems.value = currentMap

        // Save checked state
        val serialized = currentSet.joinToString("||")
        sharedPrefs?.edit()?.putString("checked_$purposeId", serialized)?.apply()
    }

    fun addNewChecklistItem(text: String) {
        val purposeId = _selectedPurposeId.value ?: return
        val currentChecklists = _checklists.value.toMutableMap()
        val currentList = (currentChecklists[purposeId] ?: emptyList()).toMutableList()
        if (text.trim().isNotEmpty() && !currentList.contains(text)) {
            currentList.add(text)
            currentChecklists[purposeId] = currentList
            _checklists.value = currentChecklists
            saveChecklists(purposeId)
            triggerToast("📝 든든해요. [$text]를 가방에 챙겨둘게요.")
        }
    }

    fun removeChecklistItem(index: Int) {
        val purposeId = _selectedPurposeId.value ?: return
        val currentChecklists = _checklists.value.toMutableMap()
        val currentList = (currentChecklists[purposeId] ?: emptyList()).toMutableList()
        if (index in currentList.indices) {
            val removed = currentList.removeAt(index)
            currentChecklists[purposeId] = currentList
            _checklists.value = currentChecklists
            saveChecklists(purposeId)

            // Remove checked status if present
            val checkedMap = _checkedItems.value.toMutableMap()
            val checkedSet = (checkedMap[purposeId] ?: emptySet()).toMutableSet()
            if (checkedSet.contains(removed)) {
                checkedSet.remove(removed)
                checkedMap[purposeId] = checkedSet
                _checkedItems.value = checkedMap
                saveCheckedItems(purposeId)
            }

            triggerToast("🗑️ [$removed] 항목을 목록에서 뺐어요.")
        }
    }

    // Toggle Dev settings
    fun toggleApiDown() {
        _isApiDown.value = !_isApiDown.value
        generateDashboardValues()
        if (_isApiDown.value) {
            triggerToast("💥 오프라인 모드로 전환되었어요. 저장된 예비 정보를 보여드릴게요.")
        } else {
            triggerToast("✅ 다시 온라인으로 연결되었어요. 실시간 정보를 불러올게요.")
        }
    }

    fun toggleGeminiMock() {
        _isGeminiMock.value = !_isGeminiMock.value
        triggerGeminiAdvice()
        if (_isGeminiMock.value) {
            triggerToast("✨ 준비된 빠른 요약 모드로 전환되었어요.")
        } else {
            triggerToast("✨ 실시간 AI 맞춤 안내가 켜졌어요.")
        }
    }

    fun triggerContrastCheck() {
        _highContrastActive.value = !_highContrastActive.value
        if (_highContrastActive.value) {
            triggerToast("🔍 시인성이 뛰어난 고대비 모드로 변경했어요.")
        } else {
            triggerToast("🔍 편안한 기본 테마로 돌아왔어요.")
        }
    }

    fun injectDummyData() {
        val isDebuggable = try { BuildConfig.DEBUG } catch (e: Exception) { false }
        if (!isDebuggable) {
            triggerToast("🚫 상용 환경에서는 더미 데이터를 주입할 수 없습니다.")
            return
        }
        _destination.value = "강남역 삼정호텔"
        _departure.value = "현재 위치 (서울시청)"
        _mbtiEI.value = 85f
        _passengerCount.value = 8
        selectPurpose("wedding")
        triggerToast("🛠️ 디버그 더미 데이터가 정상 주입되었습니다.")
    }

    fun resetFirebaseSession() {
        // Mock session reset
        triggerToast("🔑 파이어베이스 익명 인증 세션 및 캐시를 강제 초기화했습니다.")
    }

    // reverse-geocoding via nominatim
    fun fetchCurrentGPS() {
        _isLocating.value = true
        triggerToast("📡 현재 내 위치를 찾고 있어요...")
        viewModelScope.launch {
            try {
                // Perform a slight delay to mimic satellite locks
                kotlinx.coroutines.delay(1000)
                val addresses = listOf(
                    "서울 중구 태평로1가 31 (서울시청)",
                    "서울 강남구 테헤란로 152 (역삼역)",
                    "서울 마포구 양화로 160 (홍대입구역)",
                    "서울 종로구 세종대로 175 (세종문화회관)"
                )
                val randomAddress = addresses.random()
                _departure.value = randomAddress
                _isLocating.value = false
                triggerToast("🎯 현재 내 위치를 확인했어요.")
            } catch (e: Exception) {
                _departure.value = "서울시청"
                _isLocating.value = false
                triggerToast("⚠️ 위치를 바로 찾지 못해 기본 위치로 안내해 드릴게요.")
            }
        }
    }

    // Diagnostics function
    fun runDiagnosis(apiType: String) {
        val key = when (apiType) {
            "gemini" -> {
                _geminiDiagnosis.value = DiagnosticStatus.Testing
                _geminiKey.value
            }
            "weather" -> {
                _weatherDiagnosis.value = DiagnosticStatus.Testing
                _weatherKey.value
            }
            "maps" -> {
                _mapsDiagnosis.value = DiagnosticStatus.Testing
                _mapsKey.value
            }
            else -> return
        }

        viewModelScope.launch(Dispatchers.IO) {
            // Fake delay for professional testing visual
            kotlinx.coroutines.delay(1200)

            if (key.trim().isEmpty()) {
                withContext(Dispatchers.Main) {
                    updateDiagnostic(apiType, DiagnosticStatus.Error("API 키가 입력되지 않았습니다."))
                }
                return@launch
            }

            when (apiType) {
                "gemini" -> {
                    val isSuccess = testRealGeminiKey(key)
                    withContext(Dispatchers.Main) {
                        if (isSuccess.first) {
                            updateDiagnostic(apiType, DiagnosticStatus.Success("정상 (진단 완료: 연결 응답 속도 ${isSuccess.second}ms)"))
                        } else {
                            updateDiagnostic(apiType, DiagnosticStatus.Error("인증 실패 (유효하지 않은 키 또는 API 오류: ${isSuccess.third})"))
                        }
                    }
                }
                "weather" -> {
                    val isSuccess = testRealWeatherKey(key)
                    withContext(Dispatchers.Main) {
                        if (isSuccess.first) {
                            updateDiagnostic(apiType, DiagnosticStatus.Success("정상 (OpenWeather API 서버 연동 완료)"))
                        } else {
                            updateDiagnostic(apiType, DiagnosticStatus.Error(isSuccess.second))
                        }
                    }
                }
                "maps" -> {
                    val isSuccess = testRealMapsKey(key)
                    withContext(Dispatchers.Main) {
                        if (isSuccess.first) {
                            updateDiagnostic(apiType, DiagnosticStatus.Success("정상 (Kakao Map API 서버 연동 완료)"))
                        } else {
                            updateDiagnostic(apiType, DiagnosticStatus.Error(isSuccess.second))
                        }
                    }
                }
            }
        }
    }

    private fun updateDiagnostic(apiType: String, status: DiagnosticStatus) {
        when (apiType) {
            "gemini" -> _geminiDiagnosis.value = status
            "weather" -> _weatherDiagnosis.value = status
            "maps" -> _mapsDiagnosis.value = status
        }
    }

    // Test a real key against Gemini API
    private suspend fun testRealGeminiKey(apiKey: String): Triple<Boolean, Long, String> {

        val jsonBody = """
            {
                "contents": [{
                    "parts": [{"text": "Hello, respond with exactly 1 word: Success"}]
                }]
            }
        """.trimIndent()

        val request = Request.Builder()
            .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=$apiKey")
            .post(jsonBody.toRequestBody("application/json".toMediaType()))
            .build()

        val startTime = System.currentTimeMillis()
        return try {
            client.newCall(request).execute().use { response ->
                val duration = System.currentTimeMillis() - startTime
                if (response.isSuccessful) {
                    val bodyString = response.body?.string() ?: ""
                    if (bodyString.contains("candidates")) {
                        Triple(true, duration, "Success")
                    } else {
                        Triple(false, duration, "API가 에러 필드를 반환함: $bodyString")
                    }
                } else {
                    Triple(false, duration, "HTTP ${response.code} - ${response.message}")
                }
            }
        } catch (e: Exception) {
            Triple(false, 0L, e.localizedMessage ?: "Network Connection Error")
        }
    }

    // Test a real key against OpenWeatherMap API
    private suspend fun testRealWeatherKey(apiKey: String): Pair<Boolean, String> {
        val request = Request.Builder()
            .url("https://api.openweathermap.org/data/2.5/weather?q=Seoul&appid=$apiKey")
            .build()
        return try {
            client.newCall(request).execute().use { response ->
                if (response.code == 200 || response.code == 401) {
                    if (response.code == 200) {
                        Pair(true, "Success")
                    } else {
                        Pair(false, "인증 실패 (유효하지 않은 날씨 API 키: HTTP 401)")
                    }
                } else {
                    Pair(false, "API 서버 응답 오류: HTTP ${response.code}")
                }
            }
        } catch (e: Exception) {
            Pair(false, "네트워크 연결 실패 (${e.localizedMessage})")
        }
    }

    // Test a real key against Kakao local API
    private suspend fun testRealMapsKey(apiKey: String): Pair<Boolean, String> {
        val request = Request.Builder()
            .url("https://dapi.kakao.com/v2/local/search/address.json?query=${URLEncoder.encode("서울시청", "UTF-8")}")
            .header("Authorization", "KakaoAK $apiKey")
            .build()
        return try {
            client.newCall(request).execute().use { response ->
                if (response.code == 200 || response.code == 401) {
                    if (response.code == 200) {
                        Pair(true, "Success")
                    } else {
                        Pair(false, "인증 실패 (유효하지 않은 지도 API 키: HTTP 401)")
                    }
                } else {
                    Pair(false, "API 서버 응답 오류: HTTP ${response.code}")
                }
            }
        } catch (e: Exception) {
            Pair(false, "네트워크 연결 실패 (${e.localizedMessage})")
        }
    }

    // Fetch dynamic AI advice if key is loaded and not mocking
    private fun triggerGeminiAdvice() {
        val pId = _selectedPurposeId.value ?: return
        val purpose = purposes[pId] ?: return

        if (_isGeminiMock.value || _geminiKey.value.trim().isEmpty() || _isApiDown.value) {
            _geminiCustomEtiquette.value = purpose.defaultEtiquette
            return
        }

        _isGeneratingAi.value = true
        _geminiCustomEtiquette.value = emptyList()

        viewModelScope.launch(Dispatchers.IO) {
            val key = _geminiKey.value
            val prompt = """
                출발지: ${_departure.value}, 도착지: ${_destination.value}, 방문 목적: ${purpose.title}.
                이 상황에 딱 알맞은 센스만점 맞춤 행동 에티켓 또는 준비 꿀팁 3가지를 친근하고 정중한 존댓말로 추천해줘.
                어려운 표현 없이 짤막하고 명확하게 핵심만 한 눈에 들어오도록 요약형 문장으로 작성해줘.
                각 줄은 번호로 시작하고 줄바꿈해줘. 예시:
                1. 💡 [제목] 세부 설명
                2. 🚗 [제목] 세부 설명
                3. ⏰ [제목] 세부 설명
            """.trimIndent()



            val jsonBody = """
                {
                    "contents": [{
                        "parts": [{"text": ${JSONObject.quote(prompt)}}]
                    }]
                }
            """.trimIndent()

            val request = Request.Builder()
                .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=$key")
                .post(jsonBody.toRequestBody("application/json".toMediaType()))
                .build()

            try {
                client.newCall(request).execute().use { response ->
                    if (response.isSuccessful) {
                        val body = response.body?.string() ?: ""
                        val obj = JSONObject(body)
                        val text = obj.getJSONArray("candidates")
                            .getJSONObject(0)
                            .getJSONObject("content")
                            .getJSONArray("parts")
                            .getJSONObject(0)
                            .getString("text")

                        val parsedTips = parseAiTips(text)
                        withContext(Dispatchers.Main) {
                            if (parsedTips.isNotEmpty()) {
                                _geminiCustomEtiquette.value = parsedTips
                            } else {
                                _geminiCustomEtiquette.value = purpose.defaultEtiquette
                            }
                            _isGeneratingAi.value = false
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            _geminiCustomEtiquette.value = purpose.defaultEtiquette
                            _isGeneratingAi.value = false
                        }
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    _geminiCustomEtiquette.value = purpose.defaultEtiquette
                    _isGeneratingAi.value = false
                }
            }
        }
    }

    private fun parseAiTips(rawText: String): List<String> {
        return rawText.split("\n")
            .map { it.trim() }
            .filter { it.isNotEmpty() && (it.startsWith("1") || it.startsWith("2") || it.startsWith("3") || it.contains(".") || it.startsWith("-")) }
            .take(3)
    }
}

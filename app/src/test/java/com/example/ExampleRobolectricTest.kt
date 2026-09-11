package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("가유 (Guide U)", appName)
  }

  @Test
  fun `verify curated places and clean destination selection`() {
    val places = EtiquetteDataSource.curatedPlaces
    org.junit.Assert.assertTrue(places.isNotEmpty())
    
    // 검증: 물음표 배제 및 도로명 주소와 카테고리가 정돈되어 있는지 확인
    places.forEach { place ->
      org.junit.Assert.assertFalse(place.name.contains("?"))
      org.junit.Assert.assertFalse(place.roadAddress.contains("?"))
      org.junit.Assert.assertTrue(place.name.isNotBlank())
      org.junit.Assert.assertTrue(place.roadAddress.isNotBlank())
    }

    val viewModel = GuideUViewModel()
    val targetPlace = places.first { it.name.contains("삼정호텔") }
    
    // 네이버/카카오 지도 스타일 장소 선택 시 군더더기 없는 장소명 반영 검증
    viewModel.selectDestinationSuggestion(targetPlace)
    assertEquals("삼정호텔 웨딩홀", viewModel.destination.value)
    
    // 문자열 직접 선택 시에도 콤마나 군더더기 없이 간소화되는지 검증
    viewModel.selectDestinationSuggestion("강남역, 테헤란로, 역삼1동, 강남구, 서울특별시, 06615, 대한민국")
    assertEquals("강남역", viewModel.destination.value)
  }

  @Test
  fun `verify chungang university hospital search in gwangmyeong and heukseok`() {
    val places = EtiquetteDataSource.curatedPlaces
    val gwangmyeongHospital = places.find { it.name.contains("광명") && it.name.contains("중앙대") }
    val heukseokHospital = places.find { it.name.contains("흑석") && it.name.contains("중앙대") }

    org.junit.Assert.assertNotNull(gwangmyeongHospital)
    org.junit.Assert.assertNotNull(heukseokHospital)
    assertEquals("경기 광명시 덕안로 110", gwangmyeongHospital?.roadAddress)
    assertEquals("서울 동작구 흑석로 102", heukseokHospital?.roadAddress)

    val cleanQuery = "중앙대병원"
    val matches = places.filter { place ->
      val cleanName = place.name.replace(" ", "").lowercase()
      val aliasMatch = place.aliases.any { it.contains(cleanQuery) }
      val univMatch = cleanName.contains("중앙대")
      aliasMatch || univMatch
    }
    org.junit.Assert.assertTrue(matches.any { it.name.contains("광명") })
    org.junit.Assert.assertTrue(matches.any { it.name.contains("흑석") })
  }
}


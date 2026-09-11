package com.example

/**
 * 가유 (Guide U) 서비스에서 사용되는 정적 목적 정의 데이터,
 * 기본 주소 목록 및 기본 커뮤니티 팁 데이터를 격리하여 관리하는 데이터 소스 객체입니다.
 * 텍스트가 토스 스타일의 명사형 및 핵심 키워드로 간략하게 축약되어 마이크로 카피가 최적화되었습니다.
 */
object EtiquetteDataSource {
    val purposes = mapOf(
        "wedding" to Purpose(
            id = "wedding",
            title = "결혼식",
            emoji = "💍",
            bgColor = "#FFF0F3",
            textColor = "#FF4D6D",
            badgeColor = "#FFF0F3",
            borderGradientStart = "#FF8093",
            borderGradientEnd = "#FF4D6D",
            suggestedBudget = "5만 원 ~ 15만 원",
            giftSummary = "커플 잔 세트, 디퓨저",
            gifts = listOf("커플 도자기 식기", "디퓨저 룸스프레이 세트", "모바일 상품권"),
            defaultEtiquette = listOf(
                "💰 **축의금**: 친밀도 비례, 사전 봉투 준비",
                "👗 **의상**: 흰색 옷 절대 불가 (차분한 정장)",
                "⏰ **도착**: 식 시작 30분 전 로비 안착"
            ),
            defaultChecklist = listOf("축의금 봉투 준비", "휴대폰 배터리 충전", "눈물용 손수건 준비")
        ),
        "funeral" to Purpose(
            id = "funeral",
            title = "장례식",
            emoji = "🕯️",
            bgColor = "#F1F5F9",
            textColor = "#1E293B",
            badgeColor = "#E2E8F0",
            borderGradientStart = "#64748B",
            borderGradientEnd = "#1E293B",
            suggestedBudget = "5만 원 ~ 10만 원",
            giftSummary = "조의금 현금 준비",
            gifts = listOf("조의금 봉투", "국화 헌화"),
            defaultEtiquette = listOf(
                "🖤 **복장**: 검은색 등 어두운 복장 및 검은 양말",
                "🚭 **분향**: 향불은 입으로 불지 않고 흔들어 끄기",
                "🙇 **조문**: 두 번 절한 후 가벼운 목례"
            ),
            defaultChecklist = listOf("어두운 복장 체크", "검은색 양말", "조의금 봉투 준비")
        ),
        "friend" to Purpose(
            id = "friend",
            title = "친구 모임",
            emoji = "🍻",
            bgColor = "#ECFDF5",
            textColor = "#059669",
            badgeColor = "#D1FAE5",
            borderGradientStart = "#34D399",
            borderGradientEnd = "#059669",
            suggestedBudget = "3만 원 ~ 5만 원",
            giftSummary = "디저트, 기프티콘",
            gifts = listOf("조각 타르트 세트", "커피 쿠폰 기프티콘", "가벼운 비타민"),
            defaultEtiquette = listOf(
                "⏰ **지각**: 약속 10분 전 사전 위치 공유",
                "💸 **정산**: 모임 직후 미루지 않고 즉시 송금"
            ),
            defaultChecklist = listOf("정산용 은행 앱 준비", "보조 배터리 지참", "편안한 신발 착용")
        ),
        "reunion" to Purpose(
            id = "reunion",
            title = "동창회",
            emoji = "🎒",
            bgColor = "#EEF2FF",
            textColor = "#4F46E5",
            badgeColor = "#E0E7FF",
            borderGradientStart = "#818CF8",
            borderGradientEnd = "#4F46E5",
            suggestedBudget = "3만 ~ 5만 원",
            giftSummary = "모임용 음료",
            gifts = listOf("숙취해소제", "기념 스티커"),
            defaultEtiquette = listOf(
                "🤐 **금기**: 연봉, 자산, 결혼 등 민감 질문 제한",
                "🤝 **대화**: 즐거운 추억 공유, 상호 예의 준수"
            ),
            defaultChecklist = listOf("회비 앱/현금 준비", "단정한 캐주얼 복장", "숙취해소제 지참")
        ),
        "meeting" to Purpose(
            id = "meeting",
            title = "상견례",
            emoji = "🎎",
            bgColor = "#FFFBEB",
            textColor = "#D97706",
            badgeColor = "#FEF3C7",
            borderGradientStart = "#FBBF24",
            borderGradientEnd = "#D97706",
            suggestedBudget = "20만 원 ~ 30만 원",
            giftSummary = "정과 세트, 화분",
            gifts = listOf("수제 도라지정과", "꽃바구니/화분", "정통 떡케이크"),
            defaultEtiquette = listOf(
                "🛑 **대화**: 정치, 종교, 자산 관련 언급 배제",
                "🍴 **식사**: 어른 식사 속도에 맞추어 식사 진행"
            ),
            defaultChecklist = listOf("양가 첫 선물 준비", "가글/민트 캔디 준비", "단정한 정장")
        ),
        "date" to Purpose(
            id = "date",
            title = "데이트",
            emoji = "💖",
            bgColor = "#FFF5F5",
            textColor = "#E53E3E",
            badgeColor = "#FED7D7",
            borderGradientStart = "#F87171",
            borderGradientEnd = "#E53E3E",
            suggestedBudget = "5만 원 ~ 10만 원",
            giftSummary = "미니 꽃다발, 마카롱",
            gifts = listOf("계절 미니 꽃다발", "수제 마카롱세트", "네컷사진 촬영권"),
            defaultEtiquette = listOf(
                "🍽️ **메뉴**: 상대 선호도 및 알레르기 사전 확인",
                "📵 **집중**: 모임 중 불필요한 휴대폰 사용 금지"
            ),
            defaultChecklist = listOf("향수/외모 체크", "재미있는 화제 준비", "휴대용 티슈/거울")
        ),
        "exam" to Purpose(
            id = "exam",
            title = "시험",
            emoji = "📝",
            bgColor = "#ECFEFF",
            textColor = "#0891B2",
            badgeColor = "#CFFAFE",
            borderGradientStart = "#22D3EE",
            borderGradientEnd = "#0891B2",
            suggestedBudget = "1만 원 ~ 2만 원",
            giftSummary = "찹쌀떡, 포도당 캔디",
            gifts = listOf("합격 찹쌀떡", "포도당 캔디", "초콜릿"),
            defaultEtiquette = listOf(
                "🤫 **소음**: 다리 떨기, 연속 노크, 필기구 잡음 통제",
                "🤐 **질문**: 쉬는 시간 동료 가채점 질문 보류"
            ),
            defaultChecklist = listOf("수험표와 신분증 필수", "무소음 아날로그 시계", "수험용 펜과 컴퓨터사인펜")
        ),
        "housewarming" to Purpose(
            id = "housewarming",
            title = "집들이",
            emoji = "🏡",
            bgColor = "#FFF7ED",
            textColor = "#EA580C",
            badgeColor = "#FFEDD5",
            borderGradientStart = "#FB923C",
            borderGradientEnd = "#EA580C",
            suggestedBudget = "3만 원 ~ 7만 원",
            giftSummary = "롤휴지, 디퓨저",
            gifts = listOf("유기농 롤휴지", "인테리어 디퓨저", "고급 머그컵 세트"),
            defaultEtiquette = listOf(
                "⏰ **시간**: 정시 엄수 (너무 일찍 가는 행동 지양)",
                "🚪 **매너**: 허락 없이 방 문 열기 절대 금지"
            ),
            defaultChecklist = listOf("집들이 선물 준비", "깨끗한 양말 착용", "가벼운 대화거리")
        ),
        "business" to Purpose(
            id = "business",
            title = "비즈니스",
            emoji = "💼",
            bgColor = "#F8FAFC",
            textColor = "#334155",
            badgeColor = "#F1F5F9",
            borderGradientStart = "#94A3B8",
            borderGradientEnd = "#334155",
            suggestedBudget = "회사 실비 처리",
            giftSummary = "기념 필기류",
            gifts = listOf("다이어리 볼펜", "커피 기프티콘"),
            defaultEtiquette = listOf(
                "🤝 **명함**: 두 손으로 수령, 테이블 정돈 배치",
                "⏰ **착석**: 미팅 시작 10분 전 사전 도착",
                "👗 **복장**: 정돈된 비즈니스 캐주얼 엄수"
            ),
            defaultChecklist = listOf("회사 명함첩 지참", "태블릿 및 다이어리", "미팅 기획 서류")
        ),
        "hospital" to Purpose(
            id = "hospital",
            title = "병문안",
            emoji = "🏥",
            bgColor = "#F0FDF4",
            textColor = "#166534",
            badgeColor = "#DCFCE7",
            borderGradientStart = "#4ADE80",
            borderGradientEnd = "#166534",
            suggestedBudget = "2만 원 ~ 3만 원",
            giftSummary = "음료, 손소독제",
            gifts = listOf("음료 박스 선물", "손소독 스프레이"),
            defaultEtiquette = listOf(
                "🤫 **면회**: 다인실 면회는 20분 내 콤팩트 진행",
                "💐 **꽃**: 병실 내 생화 반입 가능 여부 확인",
                "🧼 **소독**: 면회 전후 손 세정 소독 필수"
            ),
            defaultChecklist = listOf("KF94 마스크 필수", "환자 응원 손편지", "가벼운 음료 세트")
        )
    )

    val defaultTips = listOf(
        CommunityTip("m1", "wedding", "봉투 사전 준비 필수", 14, "프로하객", ""),
        CommunityTip("m2", "wedding", "ATM기는 지하 1층 동쪽에 위치", 23, "길잡이", ""),
        CommunityTip("m3", "funeral", "헌화 시 꽃봉오리는 영정 방향 배치", 19, "예의바름", ""),
        CommunityTip("m4", "meeting", "첫 인사는 날씨/건강 화제 추천", 8, "소통코치", ""),
        CommunityTip("m5", "exam", "고사장 추위에 대비해 얇게 겹쳐 입기", 11, "수험생", ""),
        CommunityTip("m6", "housewarming", "선물은 손세정제(핸드워시)가 인기", 5, "집순이", "")
    )

    data class PlaceSuggestion(
        val name: String,
        val roadAddress: String,
        val jibunAddress: String = "",
        val category: String = "",
        val aliases: List<String> = emptyList()
    ) {
        val displayAddress: String
            get() = if (roadAddress.isNotEmpty()) roadAddress else jibunAddress
    }

    val curatedPlaces = listOf(
        // 결혼식 & 연회
        PlaceSuggestion("삼정호텔 웨딩홀", "서울 강남구 봉은사로 150", "서울 강남구 역삼동 602", "웨딩홀 · 호텔", listOf("삼정호텔", "역삼 삼정호텔")),
        PlaceSuggestion("아펠가모 반포", "서울 서초구 사평대로 108", "서울 서초구 반포동 19-3", "웨딩홀", listOf("아펠가모", "반포 아펠가모")),
        PlaceSuggestion("아펠가모 광화문", "서울 종로구 종로1길 50", "서울 종로구 중학동 19", "웨딩홀", listOf("아펠가모", "광화문 아펠가모")),
        PlaceSuggestion("더라움 마제스틱볼룸", "서울 강남구 언주로 564", "서울 강남구 역삼동 680-1", "웨딩홀", listOf("라움", "더라움")),
        PlaceSuggestion("더채플앳청담", "서울 강남구 선릉로 757", "서울 강남구 논현동 94-9", "웨딩홀", listOf("더채플", "청담 채플")),
        PlaceSuggestion("엘타워 그랜드홀", "서울 서초구 강남대로 213", "서울 서초구 양재동 24", "웨딩홀 · 컨벤션", listOf("엘타워", "양재 엘타워")),
        PlaceSuggestion("빌라드지디 수서", "서울 강남구 밤고개로21길 79", "서울 강남구 율현동 108-8", "하우스웨딩", listOf("빌라드지디", "수서 빌라드지디")),
        PlaceSuggestion("상록아트홀", "서울 강남구 언주로 508", "서울 강남구 역삼동 701", "웨딩홀", listOf("상록회관", "선릉 상록아트홀")),

        // 장례식장 & 병원
        PlaceSuggestion("중앙대학교병원 (서울 흑석)", "서울 동작구 흑석로 102", "서울 동작구 흑석동 224-1", "상급종합병원 · 흑석", listOf("중앙대병원", "중대병원", "중앙대학교병원", "흑석 중앙대병원", "흑석동 중앙대병원", "중앙대 흑석")),
        PlaceSuggestion("중앙대학교 광명병원", "경기 광명시 덕안로 110", "경기 광명시 일직동 514-1", "종합병원 · 광명", listOf("중앙대병원", "중대병원", "중앙대학교 광명병원", "광명 중앙대병원", "광명 중앙대학교병원", "중앙대 광명", "일직동 중앙대병원")),
        PlaceSuggestion("삼성서울병원 장례식장", "서울 강남구 일원로 81", "서울 강남구 일원동 50", "장례식장 · 병원", listOf("삼성서울병원", "삼성병원", "일원동 삼성병원")),
        PlaceSuggestion("신촌세브란스병원 장례식장", "서울 서대문구 연세로 50-1", "서울 서대문구 신촌동 134", "장례식장 · 병원", listOf("세브란스병원", "신촌세브란스", "연세대병원")),
        PlaceSuggestion("서울아산병원 장례식장", "서울 송파구 올림픽로43길 88", "서울 송파구 풍납동 388-1", "장례식장 · 병원", listOf("아산병원", "서울아산병원", "풍납동 아산병원")),
        PlaceSuggestion("서울대학교병원 장례식장", "서울 종로구 대학로 101", "서울 종로구 연건동 28", "장례식장 · 병원", listOf("서울대병원", "연건동 서울대병원", "혜화 서울대병원")),
        PlaceSuggestion("서울성모병원 장례식장", "서울 서초구 반포대로 222", "서울 서초구 반포동 505", "장례식장 · 병원", listOf("성모병원", "강남성모병원", "반포 성모병원")),
        PlaceSuggestion("건국대학교병원", "서울 광진구 능동로 120-1", "서울 광진구 화양동 4-12", "상급종합병원 · 건대", listOf("건대병원", "건국대병원", "화양동 건대병원")),
        PlaceSuggestion("한양대학교병원", "서울 성동구 왕십리로 222-1", "서울 성동구 행당동 17", "상급종합병원 · 한양대", listOf("한양대병원", "왕십리 한양대병원")),
        PlaceSuggestion("이화여자대학교 서울병원", "서울 강서구 공항대로 260", "서울 강서구 마곡동 760", "상급종합병원 · 마곡", listOf("이대서울병원", "이대병원", "마곡 이대병원")),
        PlaceSuggestion("이화여자대학교 목동병원", "서울 양천구 안양천로 1071", "서울 양천구 목동 911-1", "상급종합병원 · 목동", listOf("이대목동병원", "목동 이대병원")),
        PlaceSuggestion("순천향대학교 부속 서울병원", "서울 용산구 대사관로 59", "서울 용산구 한남동 657", "종합병원 · 한남", listOf("순천향대병원", "한남동 순천향병원")),
        PlaceSuggestion("아주대학교병원", "경기 수원시 영통구 월드컵로 164", "경기 수원시 영통구 원천동 산5", "상급종합병원 · 수원", listOf("아주대병원", "수원 아주대병원")),

        // 교통 & 랜드마크 & 약속 장소
        PlaceSuggestion("서울시청", "서울 중구 세종대로 110", "서울 중구 태평로1가 31", "공공기관 · 시청"),
        PlaceSuggestion("강남역 2호선", "서울 강남구 강남대로 396", "서울 강남구 역삼동 858", "지하철역"),
        PlaceSuggestion("홍대입구역", "서울 마포구 양화로 160", "서울 마포구 동교동 165-8", "지하철역"),
        PlaceSuggestion("세종문화회관", "서울 종로구 세종대로 175", "서울 종로구 세종로 81-3", "공연장 · 문화"),
        PlaceSuggestion("코엑스몰", "서울 강남구 영동대로 513", "서울 강남구 삼성동 159", "복합쇼핑몰"),
        PlaceSuggestion("더현대 서울", "서울 영등포구 여의대로 108", "서울 영등포구 여의도동 22", "백화점 · 쇼핑"),
        PlaceSuggestion("롯데월드몰", "서울 송파구 올림픽로 300", "서울 송파구 신천동 29", "복합쇼핑몰"),
        PlaceSuggestion("신세계백화점 강남점", "서울 서초구 신반포로 176", "서울 서초구 반포동 19-3", "백화점 · 쇼핑"),
        PlaceSuggestion("성수 에스팩토리", "서울 성동구 연무장15길 11", "서울 성동구 성수동2가 273-13", "복합문화공간"),
        PlaceSuggestion("서울역 (KTX)", "서울 용산구 한강대로 405", "서울 중구 봉래동2가 122-28", "KTX · 기차역"),
        PlaceSuggestion("수서역 (SRT)", "서울 강남구 밤고개로 99", "서울 강남구 수서동 214-4", "SRT · 기차역"),

        // 상견례 & 미식
        PlaceSuggestion("경복궁 관훈점", "서울 종로구 인사동5길 38", "서울 종로구 관훈동 198-42", "한정식"),
        PlaceSuggestion("경복궁 서초점", "서울 서초구 서초대로 240", "서울 서초구 서초동 1542-1", "한정식"),
        PlaceSuggestion("한정식 온달", "서울 종로구 삼청로 124-1", "서울 종로구 삼청동 35-1", "한정식"),
        PlaceSuggestion("더 플라자 도원", "서울 중구 소공로 119", "서울 중구 태평로2가 23", "중식당 · 호텔"),
        PlaceSuggestion("봉우리 역삼본점", "서울 강남구 논현로94길 25-3", "서울 강남구 역삼동 670-20", "한정식"),

        // 시험 & 교육
        PlaceSuggestion("경기고등학교", "서울 강남구 영동대로 643", "서울 강남구 삼성동 74", "학교 · 고등학교"),
        PlaceSuggestion("서강대학교", "서울 마포구 백범로 35", "서울 마포구 신수동 1-1", "대학교"),
        PlaceSuggestion("서울대학교 관악캠퍼스", "서울 관악구 관악로 1", "서울 관악구 신림동 산56-1", "대학교"),
        PlaceSuggestion("한양대학교 서울캠퍼스", "서울 성동구 왕십리로 222", "서울 성동구 행당동 17", "대학교"),
        PlaceSuggestion("연세대학교 신촌캠퍼스", "서울 서대문구 연세로 50", "서울 서대문구 신촌동 134", "대학교"),

        // 집들이 & 주거
        PlaceSuggestion("마포 래미안 푸르지오", "서울 마포구 마포대로 195", "서울 마포구 아현동 777", "아파트 · 주거"),
        PlaceSuggestion("반포 아크로리버파크", "서울 서초구 신반포로15길 19", "서울 서초구 반포동 2-12", "아파트 · 주거"),
        PlaceSuggestion("송도 더샵 센트럴파크", "인천 연수구 센트럴로 232", "인천 연수구 송도동 23-1", "아파트 · 주거"),
        PlaceSuggestion("광교 푸르지오 월드마크", "경기 수원시 영통구 센트럴타운로 107", "경기 수원시 영통구 이의동 1331", "아파트 · 주거"),

        // 비즈니스 & IT
        PlaceSuggestion("강남파이낸스센터 (GFC)", "서울 강남구 테헤란로 152", "서울 강남구 역삼동 737", "오피스 · 빌딩"),
        PlaceSuggestion("판교 유스페이스", "경기 성남시 분당구 대왕판교로 660", "경기 성남시 분당구 삼평동 670", "IT밸리 · 업무"),
        PlaceSuggestion("현대모터스튜디오 서울", "서울 강남구 언주로 738", "서울 강남구 논현동 93-6", "전시장 · 복합공간"),

        // 병문안
        PlaceSuggestion("분당서울대학교병원", "경기 성남시 분당구 구미로173번길 82", "경기 성남시 분당구 구미동 300", "종합병원"),
        PlaceSuggestion("고려대학교 안암병원", "서울 성북구 고려대로 73", "서울 성북구 안암동5가 126-1", "종합병원")
    )

    val mockAddresses = curatedPlaces.map { "${it.displayAddress} (${it.name})" }
}


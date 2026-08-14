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

    val mockAddresses = listOf(
        "서울 중구 태평로1가 31 (서울시청)",
        "서울 강남구 테헤란로 152 (역삼역 강남파이낸스센터)",
        "서울 마포구 양화로 160 (홍대입구역 아일렉스)",
        "서울 종로구 세종대로 175 (세종문화회관)",
        "서울 서초구 반포동 19-3 (아펠가모 반포)",
        "서울 강남구 역삼동 602 (삼정호텔 웨딩홀)",
        "서울 강남구 대치동 948-1 (삼성서울병원 장례식장)",
        "서울 서대문구 신촌동 134 (신촌세브란스병원 장례식장)",
        "서울 종로구 대학로 101 (서울대학교병원 장례식장)",
        "서울 종로구 삼청동 35-1 (한정식 온달)",
        "서울 강남구 역삼동 735 (경복궁 관훈점)",
        "서울 중구 태평로2가 23 (더 플라자 도원)",
        "서울 강남구 개포동 116 (경기고등학교)",
        "서울 마포구 대흥동 1 (서강대학교)",
        "서울 관악구 신림동 599 (서울대학교)",
        "경기 수원시 영통구 광교동 (광교 푸르지오 월드마크)",
        "서울 마포구 아현동 777 (마포 래미안 푸르지오)",
        "인천 연수구 송도동 23-1 (송도 더샵 센트럴파크)"
    )
}

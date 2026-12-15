    
    const BUS_NETWORK_TOPOLOGY = {
      hubs: [
        { id: "MUGEUK", name: "무극 (금왕)", zone: "Pusat 금왕", connects: ["생극", "삼성", "대소", "맹동", "혁신", "음성"], desc: "Simpul utama 금왕·무극: terhubung ke 생극·감곡 (utara), 삼성·대소 (barat), 맹동·혁신 (selatan), dan 음성 (tenggara)." },
        { id: "DAESO", name: "대소", zone: "Koridor Barat", connects: ["무극", "삼성", "광혜원", "덕산", "진천"], desc: "Simpul koridor tengah: 도청2리·성본·대금고·소석·삼정1리 menuju 무극, 삼성, 광혜원, dan 덕산." },
        { id: "SEONGBON", name: "성본 (산단/경유)", zone: "Jalur Tengah", connects: ["무극", "대소", "삼성", "맹동"], desc: "Titik persinggahan jalur 무극↔대소 (도청2리·성본·대금고·소석·부윤)." },
        { id: "SAMSUNG", name: "삼성", zone: "Barat Laut", connects: ["무극", "대소", "광혜원", "생극"], desc: "Jalur 삼성: 양덕·용대·축산·대정·삼정1리·천평·성미 menuju 무극, 대소, dan 광혜원." },
        { id: "SAENGGEUK", name: "생극", zone: "Utara", connects: ["무극", "감곡", "삼성"], desc: "Jalur utara: 병암·오생·차평·차곡·팔성·관말 menghubungkan 무극 dengan 감곡 & 장호원." },
        { id: "GAMGOK", name: "감곡", zone: "Ujung Utara", connects: ["생극", "장호원", "문촌"], desc: "Simpul ujung utara: terhubung ke 장호원 (북서), 오향4리·잿말·월정·수상, dan 문촌·사곡2리 (timur)." },
        { id: "GWANGHYEWON", name: "광혜원", zone: "Perbatasan Jincheon", connects: ["대소", "삼성", "이월", "백곡"], desc: "Simpul perbatasan 진천·음성: 죽현·구암·광혜원고·큰실원·작은실원 menuju 대소, 삼성, dan 이월." },
        { id: "IWOL", name: "이월", zone: "Jincheon Utara", connects: ["광혜원", "백곡", "진천", "덕산"], desc: "Jalur 이월: 내신·월성·사곡·신계·미잠·신월·용사·일영·중산·장양 menuju 진천 dan 덕산." },
        { id: "JINCHEON", name: "진천", zone: "Pusat Jincheon", connects: ["이월", "백곡", "덕산", "초평", "문백"], desc: "Pusat 진천: terhubung ke 이월, 백곡, 덕산, 초평 (소강정·오갑), dan 문백·오창·청주." },
        { id: "BAEKGOK", name: "백곡", zone: "Jincheon Barat", connects: ["진천", "이월", "입장", "천안"], desc: "Jalur barat: 성대·대명·회동·양백·배티·갈월·대문·연곡·운용 menuju 입장 dan 천안." },
        { id: "DEOKSAN", name: "덕산", zone: "Koridor Tengah-Selatan", connects: ["대소", "이월", "진천", "혁신", "맹동"], desc: "Simpul 덕산: 가직·신척산단·홍개·용촌·봉암·석미·구산·옥동 menuju 대소, 혁신, dan 진천." },
        { id: "HYEOKSIN", name: "혁신 (충북혁신도시)", zone: "Kota Inovasi", connects: ["무극", "맹동", "덕산", "초평", "보천"], desc: "Simpul 충북혁신도시: 신평·장암·선옥·기지·금한·영구·상통·통동 menuju 맹동, 덕산, dan 초평." },
        { id: "MAENGDONG", name: "맹동", zone: "Tengah-Timur", connects: ["무극", "혁신", "보천", "음성"], desc: "Simpul 맹동: 본성·인곡·마산·동성초·이주마을·통동 menghubungkan 무극, 혁신, dan 보천." },
        { id: "CHOPYEONG", name: "초평", zone: "Selatan", connects: ["진천", "혁신", "증평"], desc: "Jalur 초평: 오갑·구산·금한·영구·연담·양화절·빈탄·수의·사곡 menuju 증평 dan 진천." },
        { id: "JEUNGPYEONG", name: "증평", zone: "Ujung Selatan", connects: ["초평", "문백", "보천"], desc: "Simpul selatan: terhubung ke 초평 (수의·사곡), 문백·오창, dan 보천." },
        { id: "BOCHEON", name: "보천", zone: "Tenggara", connects: ["맹동", "혁신", "음성", "증평"], desc: "Simpul 보천 (원남): 덕정·삼생·마송·주봉·원남산단·하당·반나무재 menuju 음성 dan 증평." },
        { id: "EUMSEONG", name: "음성", zone: "Pusat Eumseong", connects: ["무극", "보천", "충주", "괴산"], desc: "Pusat 음성군청: 사정리·백야·예순터·옥영·소여·초천·생골·한벌·비산·평곡 menuju 충주 (주덕) dan 괴산." }
      ],
      corridors: [
        { code: "Koridor 1", title: "무극 ↔ 성본 · 대소 ↔ 광혜원 · 이월 · 진천", stops: "무극 → 도청2리/성본 → 대금고/소석 → 대소 → 성미/삼정1리 → 광혜원 → 이월 → 진천" },
        { code: "Koridor 2", title: "무극 ↔ 삼성 ↔ 대소 · 광혜원", stops: "무극 → 내곡/연방죽 → 구계1·2리/상봉 → 삼성 → 대정/양덕/용대 → 대소 · 광혜원" },
        { code: "Koridor 3", title: "무극 ↔ 생극 ↔ 감곡 · 장호원", stops: "무극 → 병암 → 생극 → 오생/차곡 → 차평/팔성/관말 → 감곡 → 장호원 / 문촌" },
        { code: "Koridor 4", title: "무극 ↔ 맹동 ↔ 혁신도시 ↔ 초평 · 증평", stops: "무극 → 봉곡/본성 → 맹동 → 동성초/이주마을 → 혁신도시 → 기지/금한/영구 → 초평 → 증평" },
        { code: "Koridor 5", title: "무극 ↔ 음성 · 보천 ↔ 충주 · 괴산", stops: "무극 → 사정리/백야/예순터 → 소여/초천/생골 → 음성 → 비산/주덕(충주) · 보천/괴산" },
        { code: "Koridor 6", title: "진천 ↔ 백곡 · 문백 ↔ 천안 · 오창 · 청주", stops: "진천 → 백곡(배티/입장→천안) · 진천 → 문백(안농/은탄→오창·청주)" }
      ]
    };

    let BUS_SCHEDULES = [{"id": "d1-m2d-0620", "board": "BOARD_DAESO_STOP", "hub": "DAESO_STOP", "category": "시내", "dir": "M2D", "time": "06:20", "origin": "무극", "stops": "성본·대소·광혜·진천", "note": "무극→성본 ~10–15분", "busNo": "500번"}, {"id": "d1-m2d-0640", "board": "BOARD_DAESO_STOP", "hub": "DAESO_STOP", "category": "시내", "dir": "M2D", "time": "06:40", "origin": "무극", "stops": "성본·대소·내산·진천", "note": "무극→성본 ~10–15분", "busNo": "901번"}, {"id": "d1-m2d-0720", "board": "BOARD_DAESO_STOP", "hub": "DAESO_STOP", "category": "시내", "dir": "M2D", "time": "07:20", "origin": "무극", "stops": "성본·대소·광혜·광혜고·진천", "note": "무극→성본 ~10–15분", "busNo": "900번"}, {"id": "d1-m2d-0750", "board": "BOARD_DAESO_STOP", "hub": "DAESO_STOP", "category": "시내", "dir": "M2D", "time": "07:50", "origin": "무극", "stops": "성본·대소", "note": "무극→성본 ~10–15분", "busNo": "905번"}, {"id": "d1-m2d-0810", "board": "BOARD_DAESO_STOP", "hub": "DAESO_STOP", "category": "시내", "dir": "M2D", "time": "08:10", "origin": "무극", "stops": "성본·대소, 소석", "note": "무극→성본 ~10–15분", "busNo": "908번"}, {"id": "d1-m2d-0840", "board": "BOARD_DAESO_STOP", "hub": "DAESO_STOP", "category": "시내", "dir": "M2D", "time": "08:40", "origin": "무극", "stops": "성본·대소·광혜·선수촌·진천", "note": "무극→성본 ~10–15분", "busNo": "904번"}, {"id": "d1-m2d-0930", "board": "BOARD_DAESO_STOP", "hub": "DAESO_STOP", "category": "시내", "dir": "M2D", "time": "09:30", "origin": "무극", "stops": "성본·대소·내산·진천", "note": "무극→성본 ~10–15분", "busNo": "901번"}, {"id": "d1-m2d-1020", "board": "BOARD_DAESO_STOP", "hub": "DAESO_STOP", "category": "시내", "dir": "M2D", "time": "10:20", "origin": "무극", "stops": "성본·대소", "note": "무극→성본 ~10–15분", "busNo": "909번"}, {"id": "d1-m2d-1120", "board": "BOARD_DAESO_STOP", "hub": "DAESO_STOP", "category": "시내", "dir": "M2D", "time": "11:20", "origin": "무극", "stops": "성본·대소·광혜·진천", "note": "무극→성본 ~10–15분", "busNo": "900번"}, {"id": "d1-m2d-1210", "board": "BOARD_DAESO_STOP", "hub": "DAESO_STOP", "category": "시내", "dir": "M2D", "time": "12:10", "origin": "도청2리", "stops": "도청2리·성본·대소", "note": "성본 경유", "busNo": "902번"}, {"id": "d1-m2d-1300", "board": "BOARD_DAESO_STOP", "hub": "DAESO_STOP", "category": "시내", "dir": "M2D", "time": "13:00", "origin": "무극", "stops": "성본·대소·삼성·무극", "note": "무극→성본 ~10–15분", "busNo": "3001번"}, {"id": "d1-m2d-1400", "board": "BOARD_DAESO_STOP", "hub": "DAESO_STOP", "category": "시내", "dir": "M2D", "time": "14:00", "origin": "무극", "stops": "성본·대소·내산·진천", "note": "무극→성본 ~10–15분", "busNo": "901번"}, {"id": "d1-m2d-1515", "board": "BOARD_DAESO_STOP", "hub": "DAESO_STOP", "category": "시내", "dir": "M2D", "time": "15:15", "origin": "무극", "stops": "성본·대소·광혜·진천", "note": "무극→성본 ~10–15분", "busNo": "900번"}, {"id": "d1-m2d-1540", "board": "BOARD_DAESO_STOP", "hub": "DAESO_STOP", "category": "시내", "dir": "M2D", "time": "15:40", "origin": "무극", "stops": "성본·대소·성미·삼성", "note": "무극→성본 ~10–15분", "busNo": "907번"}, {"id": "d1-m2d-1620", "board": "BOARD_DAESO_STOP", "hub": "DAESO_STOP", "category": "시내", "dir": "M2D", "time": "16:20", "origin": "무극", "stops": "성본·대소·소석", "note": "무극→성본 ~10–15분", "busNo": "908번"}, {"id": "d1-m2d-1720", "board": "BOARD_DAESO_STOP", "hub": "DAESO_STOP", "category": "시내", "dir": "M2D", "time": "17:20", "origin": "무극", "stops": "성본·대소·삼성·무극", "note": "무극→성본 ~10–15분", "busNo": "906번"}, {"id": "d1-m2d-1810", "board": "BOARD_DAESO_STOP", "hub": "DAESO_STOP", "category": "시내", "dir": "M2D", "time": "18:10", "origin": "무극", "stops": "성본·대소", "note": "무극→성본 ~10–15분", "busNo": "909번"}, {"id": "d1-m2d-1850", "board": "BOARD_DAESO_STOP", "hub": "DAESO_STOP", "category": "시내", "dir": "M2D", "time": "18:50", "origin": "무극", "stops": "성본·대소·삼성·무극", "note": "무극→성본 ~10–15분", "busNo": "3001번"}, {"id": "d1-m2d-1920", "board": "BOARD_DAESO_STOP", "hub": "DAESO_STOP", "category": "시내", "dir": "M2D", "time": "19:20", "origin": "무극", "stops": "성본·대소·삼성·무극", "note": "무극→성본 ~10–15분", "busNo": "3001번"}, {"id": "d1-m2d-2010", "board": "BOARD_DAESO_STOP", "hub": "DAESO_STOP", "category": "시내", "dir": "M2D", "time": "20:10", "origin": "무극", "stops": "성본·대소·광혜·진천", "note": "무극→성본 ~10–15분", "busNo": "900번"}, {"id": "d1-d2m-0700", "board": "BOARD_DAESO_STOP", "hub": "DAESO_STOP", "category": "시내", "dir": "D2M", "time": "07:00", "origin": "대소", "stops": "성본 → 무극 · 음성", "note": "대소→성본 ~5–10분 · 종점 무극", "busNo": "500번"}, {"id": "d1-d2m-0710", "board": "BOARD_DAESO_STOP", "hub": "DAESO_STOP", "category": "시내", "dir": "D2M", "time": "07:10", "origin": "대소", "stops": "본대2·무극", "note": "대소 출발", "busNo": "513번"}, {"id": "d1-d2m-0745", "board": "BOARD_DAESO_STOP", "hub": "DAESO_STOP", "category": "시내", "dir": "D2M", "time": "07:45", "origin": "대소", "stops": "성본 → 무극", "note": "대소→성본 ~5–10분 · 종점 무극", "busNo": "796번"}, {"id": "d1-d2m-0820", "board": "BOARD_DAESO_STOP", "hub": "DAESO_STOP", "category": "시내", "dir": "D2M", "time": "08:20", "origin": "대소", "stops": "성본·도청2리 → 무극", "note": "대소→성본 ~5–10분 · 종점 무극", "busNo": "905번"}, {"id": "d1-d2m-0900", "board": "BOARD_DAESO_STOP", "hub": "DAESO_STOP", "category": "시내", "dir": "D2M", "time": "09:00", "origin": "대소", "stops": "성본 → 무극", "note": "대소→성본 ~5–10분 · 종점 무극", "busNo": "3001번"}, {"id": "d1-d2m-0920", "board": "BOARD_DAESO_STOP", "hub": "DAESO_STOP", "category": "시내", "dir": "D2M", "time": "09:20", "origin": "대소", "stops": "성본·도청2리 → 무극", "note": "대소→성본 ~5–10분 · 종점 무극", "busNo": "799번"}, {"id": "d1-d2m-0950", "board": "BOARD_DAESO_STOP", "hub": "DAESO_STOP", "category": "시내", "dir": "D2M", "time": "09:50", "origin": "대소", "stops": "성본 → 무극", "note": "대소→성본 ~5–10분 · 종점 무극", "busNo": "512번"}, {"id": "d1-d2m-1050", "board": "BOARD_DAESO_STOP", "hub": "DAESO_STOP", "category": "시내", "dir": "D2M", "time": "10:50", "origin": "대소", "stops": "성본 → 무극", "note": "대소→성본 ~5–10분 · 종점 무극", "busNo": "3002번"}, {"id": "d1-d2m-1150", "board": "BOARD_DAESO_STOP", "hub": "DAESO_STOP", "category": "시내", "dir": "D2M", "time": "11:50", "origin": "대소", "stops": "성본 → 무극", "note": "대소→성본 ~5–10분 · 종점 무극", "busNo": "500번"}, {"id": "d1-d2m-1240", "board": "BOARD_DAESO_STOP", "hub": "DAESO_STOP", "category": "시내", "dir": "D2M", "time": "12:40", "origin": "대소", "stops": "성본 → 무극", "note": "대소→성본 ~5–10분 · 종점 무극", "busNo": "902번"}, {"id": "d1-d2m-1330", "board": "BOARD_DAESO_STOP", "hub": "DAESO_STOP", "category": "시내", "dir": "D2M", "time": "13:30", "origin": "대소", "stops": "성본 → 무극", "note": "대소→성본 ~5–10분 · 종점 무극", "busNo": "500번"}, {"id": "d1-d2m-1420", "board": "BOARD_DAESO_STOP", "hub": "DAESO_STOP", "category": "시내", "dir": "D2M", "time": "14:20", "origin": "대소", "stops": "성본 → 무극", "note": "대소→성본 ~5–10분 · 종점 무극", "busNo": "3002번"}, {"id": "d1-d2m-1520", "board": "BOARD_DAESO_STOP", "hub": "DAESO_STOP", "category": "시내", "dir": "D2M", "time": "15:20", "origin": "대소", "stops": "성본 → 무극", "note": "대소→성본 ~5–10분 · 종점 무극", "busNo": "511번"}, {"id": "d1-d2m-1600", "board": "BOARD_DAESO_STOP", "hub": "DAESO_STOP", "category": "시내", "dir": "D2M", "time": "16:00", "origin": "대소", "stops": "성본 → 무극", "note": "대소→성본 ~5–10분 · 종점 무극", "busNo": "500번"}, {"id": "d1-d2m-1650", "board": "BOARD_DAESO_STOP", "hub": "DAESO_STOP", "category": "시내", "dir": "D2M", "time": "16:50", "origin": "대소", "stops": "성본 → 무극", "note": "대소→성본 ~5–10분 · 종점 무극", "busNo": "3002번"}, {"id": "d1-d2m-1720", "board": "BOARD_DAESO_STOP", "hub": "DAESO_STOP", "category": "시내", "dir": "D2M", "time": "17:20", "origin": "대소", "stops": "성본 → 무극", "note": "대소→성본 ~5–10분 · 종점 무극", "busNo": "908번"}, {"id": "d1-d2m-1745", "board": "BOARD_DAESO_STOP", "hub": "DAESO_STOP", "category": "시내", "dir": "D2M", "time": "17:45", "origin": "대소", "stops": "성본 → 무극", "note": "대소→성본 ~5–10분 · 종점 무극", "busNo": "500번"}, {"id": "d1-d2m-1840", "board": "BOARD_DAESO_STOP", "hub": "DAESO_STOP", "category": "시내", "dir": "D2M", "time": "18:40", "origin": "대소", "stops": "성본 → 무극", "note": "대소→성본 ~5–10분 · 종점 무극", "busNo": "909번"}, {"id": "d1-d2m-1920", "board": "BOARD_DAESO_STOP", "hub": "DAESO_STOP", "category": "시내", "dir": "D2M", "time": "19:20", "origin": "대소", "stops": "성본 → 무극", "note": "대소→성본 ~5–10분 · 종점 무극", "busNo": "3001번"}, {"id": "d1-d2m-2110", "board": "BOARD_DAESO_STOP", "hub": "DAESO_STOP", "category": "시내", "dir": "D2M", "time": "21:10", "origin": "대소", "stops": "성본 → 무극", "note": "대소→성본 ~5–10분 · 종점 무극", "busNo": "500번"}, {"id": "b6-ig-0615", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "06:15", "origin": "진천", "stops": "이월(06:40)·광혜·대소·성본·무극", "note": "9/1 변경", "busNo": "시내버스"}, {"id": "b6-ig-0640", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "06:40", "origin": "진천", "stops": "광혜·대소·성미·삼성·무극", "note": "9/1 변경", "busNo": "시내버스"}, {"id": "b6-ig-0730", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "07:30", "origin": "진천", "stops": "이월(07:50)·광고·광혜·대소·삼성·무극", "note": "9/1 변경", "busNo": "시내버스"}, {"id": "b6-ig-0820", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "08:20", "origin": "진천", "stops": "이월(08:40)·광혜·대소·성미·청·삼·무극", "note": "9/1 변경", "busNo": "시내버스"}, {"id": "b6-ig-1010", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "10:10", "origin": "진천", "stops": "이월(10:30)·광혜·대소·삼성·무극", "note": "9/1 변경", "busNo": "시내버스"}, {"id": "b6-ig-1100", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "11:00", "origin": "진천", "stops": "이월(11:20)·광혜·대소·성본·무극", "note": "9/1 변경", "busNo": "시내버스"}, {"id": "b6-ig-1240", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "12:40", "origin": "진천", "stops": "이월(13:00)·선수촌·광혜·대소·무극", "note": "9/1 변경", "busNo": "시내버스"}, {"id": "b6-ig-1330", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "13:30", "origin": "진천", "stops": "이월(13:50)·광혜·대소·성본·무극", "note": "9/1 변경", "busNo": "시내버스"}, {"id": "b6-ig-1510", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "15:10", "origin": "진천", "stops": "이월(15:30)·광혜·대소·성본·무극", "note": "9/1 변경", "busNo": "시내버스"}, {"id": "b6-ig-1650", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "16:50", "origin": "진천", "stops": "이월(17:10)·선수촌·광혜·대소·성본·무극", "note": "9/1 변경", "busNo": "시내버스"}, {"id": "b6-ig-1830", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "18:30", "origin": "진천", "stops": "이월(18:50)·선수촌·광혜·대소·성본·무극", "note": "9/1 변경", "busNo": "시내버스"}, {"id": "b6-ig-1920", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "19:20", "origin": "진천", "stops": "이월(19:40)·광혜·대소·부윤·무극", "note": "9/1 변경", "busNo": "시내버스"}, {"id": "b6-ig-2020", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "20:20", "origin": "진천", "stops": "이월(20:40)·광혜·대소·성본·무극", "note": "9/1 변경", "busNo": "시내버스"}, {"id": "b5-cj-0645", "board": "BOARD_INTERCITY_LIST", "hub": "MUGEUK_TERM", "category": "시외", "dir": "OTHER", "time": "06:45", "origin": "무극터미널", "stops": "청주(청주대) · 광혜원·진천 경유", "note": "무극터미널 시외", "busNo": "시외버스"}, {"id": "b5-cj-0855", "board": "BOARD_INTERCITY_LIST", "hub": "MUGEUK_TERM", "category": "시외", "dir": "OTHER", "time": "08:55", "origin": "무극터미널", "stops": "청주(청주대) · 진천", "note": "무극터미널 시외", "busNo": "시외버스"}, {"id": "b5-cj-1125", "board": "BOARD_INTERCITY_LIST", "hub": "MUGEUK_TERM", "category": "시외", "dir": "OTHER", "time": "11:25", "origin": "무극터미널", "stops": "청주(청주대) · 진천", "note": "무극터미널 시외", "busNo": "시외버스"}, {"id": "b5-cj-1300", "board": "BOARD_INTERCITY_LIST", "hub": "MUGEUK_TERM", "category": "시외", "dir": "OTHER", "time": "13:00", "origin": "무극터미널", "stops": "청주(청주대) · 진천·혁신", "note": "무극터미널 시외", "busNo": "시외버스"}, {"id": "b5-cj-1450", "board": "BOARD_INTERCITY_LIST", "hub": "MUGEUK_TERM", "category": "시외", "dir": "OTHER", "time": "14:50", "origin": "무극터미널", "stops": "청주(청주대) · 진천", "note": "무극터미널 시외", "busNo": "시외버스"}, {"id": "b5-cj-1650", "board": "BOARD_INTERCITY_LIST", "hub": "MUGEUK_TERM", "category": "시외", "dir": "OTHER", "time": "16:50", "origin": "무극터미널", "stops": "청주(청주대) · 진천·혁신", "note": "무극터미널 시외", "busNo": "시외버스"}, {"id": "b5-cj-1905", "board": "BOARD_INTERCITY_LIST", "hub": "MUGEUK_TERM", "category": "시외", "dir": "OTHER", "time": "19:05", "origin": "무극터미널", "stops": "청주(청주대) · 진천·혁신", "note": "무극터미널 시외", "busNo": "시외버스"}, {"id": "b5-cc-0850", "board": "BOARD_INTERCITY_LIST", "hub": "MUGEUK_TERM", "category": "시외", "dir": "OTHER", "time": "08:50", "origin": "무극터미널", "stops": "충주(주덕) · 음성", "note": "무극터미널 시외", "busNo": "시외버스"}, {"id": "b5-cc-1712", "board": "BOARD_INTERCITY_LIST", "hub": "MUGEUK_TERM", "category": "시외", "dir": "OTHER", "time": "17:12", "origin": "무극터미널", "stops": "충주(주덕) · 음성", "note": "무극터미널 시외", "busNo": "시외버스"}, {"id": "b5-cc-2000", "board": "BOARD_INTERCITY_LIST", "hub": "MUGEUK_TERM", "category": "시외", "dir": "OTHER", "time": "20:00", "origin": "무극터미널", "stops": "충주(주덕) · 직통", "note": "직통", "busNo": "시외버스"}, {"id": "b4-dsl-1400", "board": "BOARD_INTERCITY_LIST", "hub": "MUGEUK_TERM", "category": "시외", "dir": "OTHER", "time": "14:00", "origin": "동서울", "stops": "동서울 방면", "note": "토,일,공휴일운행안함", "weekendNo": true, "busNo": "시외버스"}, {"id": "b4-me-1030", "board": "BOARD_INTERCITY_LIST", "hub": "MUGEUK_TERM", "category": "시외", "dir": "OTHER", "time": "10:30", "origin": "무극·음성", "stops": "토,일,공휴일운행안함", "note": "토,일,공휴일운행안함", "weekendNo": true, "busNo": "시외버스"}, {"id": "b4-me-1140", "board": "BOARD_INTERCITY_LIST", "hub": "MUGEUK_TERM", "category": "시외", "dir": "OTHER", "time": "11:40", "origin": "무극·음성", "stops": "토,일,공휴일운행안함", "note": "토,일,공휴일운행안함", "weekendNo": true, "busNo": "시외버스"}, {"id": "g1-0720", "board": "BOARD_GAMGOK_MUGEUK", "hub": "MUGEUK_TERM", "category": "시내", "dir": "M2D", "time": "07:20", "origin": "감곡", "stops": "무극", "note": "감곡→무극", "busNo": "시내버스"}, {"id": "g1-0750", "board": "BOARD_GAMGOK_MUGEUK", "hub": "MUGEUK_TERM", "category": "시내", "dir": "M2D", "time": "07:50", "origin": "감곡", "stops": "무극", "note": "감곡→무극", "busNo": "시내버스"}, {"id": "g1-0830", "board": "BOARD_GAMGOK_MUGEUK", "hub": "MUGEUK_TERM", "category": "시내", "dir": "M2D", "time": "08:30", "origin": "감곡", "stops": "무극 · 복지회관", "note": "복지회관 경유", "busNo": "시내버스"}, {"id": "g1-1410", "board": "BOARD_GAMGOK_MUGEUK", "hub": "MUGEUK_TERM", "category": "시내", "dir": "M2D", "time": "14:10", "origin": "감곡", "stops": "무극 · 원당2·송곡2", "note": "원당2·송곡2 경유", "busNo": "시내버스"}, {"id": "g1-1600", "board": "BOARD_GAMGOK_MUGEUK", "hub": "MUGEUK_TERM", "category": "시내", "dir": "M2D", "time": "16:00", "origin": "감곡", "stops": "무극 · 원당2·송곡2", "note": "원당2·송곡2 경유", "busNo": "시내버스"}, {"id": "g2-exp-0705", "board": "BOARD_GAMGOK_MUGEUK", "hub": "DAESO_STOP", "category": "시내", "dir": "M2D", "time": "07:05", "origin": "(급행) 감곡/무극", "stops": "금왕·대소", "note": "급행 · 금왕·대소", "busNo": "3002번"}, {"id": "g2-exp-1205", "board": "BOARD_GAMGOK_MUGEUK", "hub": "DAESO_STOP", "category": "시내", "dir": "M2D", "time": "12:05", "origin": "(급행) 감곡/무극", "stops": "금왕·대소", "note": "급행 · 금왕·대소", "busNo": "3002번"}, {"id": "g2-exp-1845", "board": "BOARD_GAMGOK_MUGEUK", "hub": "EUMSEONG_CITY", "category": "시내", "dir": "M2D", "time": "18:45", "origin": "(급행) 감곡/무극", "stops": "금왕·혁신도시", "note": "급행 · 금왕·혁신도시", "busNo": "3002번"}, {"id": "e94-m2e-0740", "board": "BOARD_EUMSEONG_904", "hub": "MUGEUK_TERM", "category": "시내", "dir": "D2M", "time": "07:40", "origin": "무극", "stops": "음성", "note": "9/4 변경", "busNo": "시내버스"}, {"id": "e94-e2m-0800", "board": "BOARD_EUMSEONG_904", "hub": "MUGEUK_TERM", "category": "시내", "dir": "M2D", "time": "08:00", "origin": "음성", "stops": "무극 · 반도체고", "note": "9/4 변경", "busNo": "시내버스"}, {"id": "sn-0710", "board": "BOARD_SEOUL_NAMBU", "hub": "JINCHEON_LINE", "category": "시외", "dir": "OTHER", "time": "07:10", "origin": "진천/음성권", "stops": "서울남부(서초동)", "note": "서울남부 방면", "busNo": "시외버스"}, {"id": "sn-1020", "board": "BOARD_SEOUL_NAMBU", "hub": "EUMSEONG_CITY", "category": "시외", "dir": "OTHER", "time": "10:20", "origin": "서울남부/출발지", "stops": "덕산·혁신도시·진천", "note": "혁신도시·진천 경유", "busNo": "시외버스"}, {"id": "sa-0810", "board": "BOARD_SUWON_ICN", "hub": "MUGEUK_TERM", "category": "시외", "dir": "OTHER", "time": "08:10", "origin": "무극/음성권", "stops": "수원·안산", "note": "수원·안산 방면", "busNo": "시외버스"}, {"id": "icn-0700", "board": "BOARD_SUWON_ICN", "hub": "MUGEUK_TERM", "category": "시외", "dir": "OTHER", "time": "07:00", "origin": "음성/무극권", "stops": "인천공항", "note": "인천공항행", "busNo": "시외버스"}, {"id": "e94-m2e-0640", "board": "BOARD_EUMSEONG_904", "hub": "MUGEUK_TERM", "category": "시내", "dir": "D2M", "time": "06:40", "origin": "무극", "stops": "음성", "note": "9/4 변경", "busNo": "시내버스"}, {"id": "e94-m2e-0850", "board": "BOARD_EUMSEONG_904", "hub": "MUGEUK_TERM", "category": "시내", "dir": "D2M", "time": "08:50", "origin": "무극", "stops": "음성", "note": "9/4 변경", "busNo": "시내버스"}, {"id": "e94-m2e-1030", "board": "BOARD_EUMSEONG_904", "hub": "MUGEUK_TERM", "category": "시내", "dir": "D2M", "time": "10:30", "origin": "무극", "stops": "음성", "note": "9/4 변경", "busNo": "시내버스"}, {"id": "e94-m2e-1250", "board": "BOARD_EUMSEONG_904", "hub": "MUGEUK_TERM", "category": "시내", "dir": "D2M", "time": "12:50", "origin": "무극", "stops": "음성", "note": "9/4 변경", "busNo": "시내버스"}, {"id": "e94-m2e-1520", "board": "BOARD_EUMSEONG_904", "hub": "MUGEUK_TERM", "category": "시내", "dir": "D2M", "time": "15:20", "origin": "무극", "stops": "음성", "note": "9/4 변경", "busNo": "시내버스"}, {"id": "e94-m2e-1740", "board": "BOARD_EUMSEONG_904", "hub": "MUGEUK_TERM", "category": "시내", "dir": "D2M", "time": "17:40", "origin": "무극", "stops": "음성", "note": "9/4 변경", "busNo": "시내버스"}, {"id": "sa-1510", "board": "BOARD_SUWON_ICN", "hub": "MUGEUK_TERM", "category": "시외", "dir": "OTHER", "time": "15:10", "origin": "무극/음성권", "stops": "수원·안산", "note": "수원·안산 방면", "busNo": "시외버스"}, {"id": "ai-0720", "board": "BOARD_SUWON_ICN", "hub": "MUGEUK_TERM", "category": "시외", "dir": "OTHER", "time": "07:20", "origin": "무극/음성권", "stops": "삼성·일죽·안산종점", "note": "안산종점 방면", "busNo": "시외버스"}, {"id": "ai-1310", "board": "BOARD_SUWON_ICN", "hub": "MUGEUK_TERM", "category": "시외", "dir": "OTHER", "time": "13:10", "origin": "무극/음성권", "stops": "삼성·일죽·안산·인천", "note": "안산·인천 방면", "busNo": "시외버스"}, {"id": "ai-1830", "board": "BOARD_SUWON_ICN", "hub": "MUGEUK_TERM", "category": "시외", "dir": "OTHER", "time": "18:30", "origin": "무극/음성권", "stops": "삼성·일죽·안산·인천", "note": "안산·인천 방면", "busNo": "시외버스"}, {"id": "jp-1255", "board": "BOARD_SUWON_ICN", "hub": "EUMSEONG_CITY", "category": "시외", "dir": "OTHER", "time": "12:55", "origin": "무극/음성권", "stops": "혁신도시·증평", "note": "화·수 운행 참고", "busNo": "시외버스"}, {"id": "cc-1945", "board": "BOARD_SUWON_ICN", "hub": "MUGEUK_TERM", "category": "시외", "dir": "OTHER", "time": "19:45", "origin": "무극/음성권", "stops": "무극·충주", "note": "충주 방면", "busNo": "시외버스"}, {"id": "icn-0530", "board": "BOARD_SUWON_ICN", "hub": "MUGEUK_TERM", "category": "시외", "dir": "OTHER", "time": "05:30", "origin": "음성/무극권", "stops": "인천공항", "note": "인천공항행", "busNo": "시외버스"}, {"id": "icn-1300", "board": "BOARD_SUWON_ICN", "hub": "MUGEUK_TERM", "category": "시외", "dir": "OTHER", "time": "13:00", "origin": "음성/무극권", "stops": "인천공항", "note": "인천공항행", "busNo": "시외버스"}, {"id": "icn-1430", "board": "BOARD_SUWON_ICN", "hub": "MUGEUK_TERM", "category": "시외", "dir": "OTHER", "time": "14:30", "origin": "음성/무극권", "stops": "인천공항", "note": "인천공항행", "busNo": "시외버스"}, {"id": "img1-gm-0840", "board": "BOARD_GAMGOK_MUGEUK", "hub": "MUGEUK_TERM", "category": "시내", "dir": "M2D", "time": "08:40", "origin": "감곡", "stops": "무극 · 오생,차곡,본말,생극", "note": "오생,차곡,본말,생극", "busNo": "시내버스"}, {"id": "img1-gm-0940", "board": "BOARD_GAMGOK_MUGEUK", "hub": "MUGEUK_TERM", "category": "시내", "dir": "M2D", "time": "09:40", "origin": "감곡", "stops": "무극 · 오향4리", "note": "오향4리", "busNo": "시내버스"}, {"id": "img1-gm-1030", "board": "BOARD_GAMGOK_MUGEUK", "hub": "MUGEUK_TERM", "category": "시내", "dir": "M2D", "time": "10:30", "origin": "감곡", "stops": "무극", "note": "감곡→무극", "busNo": "시내버스"}, {"id": "img1-gm-1120", "board": "BOARD_GAMGOK_MUGEUK", "hub": "MUGEUK_TERM", "category": "시내", "dir": "M2D", "time": "11:20", "origin": "감곡", "stops": "무극", "note": "감곡→무극", "busNo": "시내버스"}, {"id": "img1-gm-1150", "board": "BOARD_GAMGOK_MUGEUK", "hub": "MUGEUK_TERM", "category": "시내", "dir": "M2D", "time": "11:50", "origin": "감곡", "stops": "무극", "note": "감곡→무극", "busNo": "시내버스"}, {"id": "img1-gm-1320", "board": "BOARD_GAMGOK_MUGEUK", "hub": "MUGEUK_TERM", "category": "시내", "dir": "M2D", "time": "13:20", "origin": "감곡", "stops": "무극", "note": "감곡→무극", "busNo": "시내버스"}, {"id": "img1-gm-1500", "board": "BOARD_GAMGOK_MUGEUK", "hub": "MUGEUK_TERM", "category": "시내", "dir": "M2D", "time": "15:00", "origin": "감곡", "stops": "무극", "note": "감곡→무극", "busNo": "시내버스"}, {"id": "img1-gm-1650", "board": "BOARD_GAMGOK_MUGEUK", "hub": "MUGEUK_TERM", "category": "시내", "dir": "M2D", "time": "16:50", "origin": "감곡", "stops": "무극", "note": "감곡→무극", "busNo": "시내버스"}, {"id": "img1-gm-1720", "board": "BOARD_GAMGOK_MUGEUK", "hub": "MUGEUK_TERM", "category": "시내", "dir": "M2D", "time": "17:20", "origin": "감곡", "stops": "무극", "note": "감곡→무극", "busNo": "시내버스"}, {"id": "img1-gm-1840", "board": "BOARD_GAMGOK_MUGEUK", "hub": "MUGEUK_TERM", "category": "시내", "dir": "M2D", "time": "18:40", "origin": "감곡", "stops": "무극", "note": "감곡→무극", "busNo": "시내버스"}, {"id": "img1-gm-1930", "board": "BOARD_GAMGOK_MUGEUK", "hub": "MUGEUK_TERM", "category": "시내", "dir": "M2D", "time": "19:30", "origin": "감곡", "stops": "무극", "note": "감곡→무극", "busNo": "시내버스"}, {"id": "img1-gm-2010", "board": "BOARD_GAMGOK_MUGEUK", "hub": "MUGEUK_TERM", "category": "시내", "dir": "M2D", "time": "20:10", "origin": "감곡", "stops": "무극", "note": "감곡→무극", "busNo": "시내버스"}, {"id": "img1-gmc-0750", "board": "BOARD_GAMGOK_MUGEUK", "hub": "MUGEUK_TERM", "category": "시내", "dir": "OTHER", "time": "07:50", "origin": "감곡", "stops": "문촌", "note": "감곡→문촌", "busNo": "시내버스"}, {"id": "img1-gmc-0910", "board": "BOARD_GAMGOK_MUGEUK", "hub": "MUGEUK_TERM", "category": "시내", "dir": "OTHER", "time": "09:10", "origin": "감곡", "stops": "문촌", "note": "감곡→문촌", "busNo": "시내버스"}, {"id": "img1-gmc-1110", "board": "BOARD_GAMGOK_MUGEUK", "hub": "MUGEUK_TERM", "category": "시내", "dir": "OTHER", "time": "11:10", "origin": "감곡", "stops": "문촌 · 사곡", "note": "사곡", "busNo": "시내버스"}, {"id": "img1-gmc-1400", "board": "BOARD_GAMGOK_MUGEUK", "hub": "MUGEUK_TERM", "category": "시내", "dir": "OTHER", "time": "14:00", "origin": "감곡", "stops": "문촌 · 사곡", "note": "사곡", "busNo": "시내버스"}, {"id": "img1-gmc-1640", "board": "BOARD_GAMGOK_MUGEUK", "hub": "MUGEUK_TERM", "category": "시내", "dir": "OTHER", "time": "16:40", "origin": "감곡", "stops": "문촌 · 사곡", "note": "사곡", "busNo": "시내버스"}, {"id": "img1-gmc-1740", "board": "BOARD_GAMGOK_MUGEUK", "hub": "MUGEUK_TERM", "category": "시내", "dir": "OTHER", "time": "17:40", "origin": "감곡", "stops": "문촌", "note": "감곡→문촌", "busNo": "시내버스"}, {"id": "img1-gmc-1900", "board": "BOARD_GAMGOK_MUGEUK", "hub": "MUGEUK_TERM", "category": "시내", "dir": "OTHER", "time": "19:00", "origin": "감곡", "stops": "문촌", "note": "감곡→문촌", "busNo": "시내버스"}, {"id": "img1-gj-0830", "board": "BOARD_GAMGOK_MUGEUK", "hub": "MUGEUK_TERM", "category": "시내", "dir": "OTHER", "time": "08:30", "origin": "감곡", "stops": "잿말,월정,수상 · 오향4리", "note": "오향4리", "busNo": "시내버스"}, {"id": "img1-gj-1000", "board": "BOARD_GAMGOK_MUGEUK", "hub": "MUGEUK_TERM", "category": "시내", "dir": "OTHER", "time": "10:00", "origin": "감곡", "stops": "잿말,월정,수상 · 수상", "note": "수상", "busNo": "시내버스"}, {"id": "img1-gj-1250", "board": "BOARD_GAMGOK_MUGEUK", "hub": "MUGEUK_TERM", "category": "시내", "dir": "OTHER", "time": "12:50", "origin": "감곡", "stops": "잿말,월정,수상 · 오향4리", "note": "오향4리", "busNo": "시내버스"}, {"id": "img1-gj-1440", "board": "BOARD_GAMGOK_MUGEUK", "hub": "MUGEUK_TERM", "category": "시내", "dir": "OTHER", "time": "14:40", "origin": "감곡", "stops": "잿말,월정,수상 · 오향4리,수상", "note": "오향4리,수상", "busNo": "시내버스"}, {"id": "img1-gj-1600", "board": "BOARD_GAMGOK_MUGEUK", "hub": "MUGEUK_TERM", "category": "시내", "dir": "OTHER", "time": "16:00", "origin": "감곡", "stops": "잿말,월정,수상 · 오향4리", "note": "오향4리", "busNo": "시내버스"}, {"id": "img1-gj-1740", "board": "BOARD_GAMGOK_MUGEUK", "hub": "MUGEUK_TERM", "category": "시내", "dir": "OTHER", "time": "17:40", "origin": "감곡", "stops": "잿말,월정,수상", "note": "감곡→잿말,월정,수상", "busNo": "시내버스"}, {"id": "img1-gj-1930", "board": "BOARD_GAMGOK_MUGEUK", "hub": "MUGEUK_TERM", "category": "시내", "dir": "OTHER", "time": "19:30", "origin": "감곡", "stops": "잿말,월정,수상", "note": "감곡→잿말,월정,수상", "busNo": "시내버스"}, {"id": "img1-gp-1820", "board": "BOARD_GAMGOK_MUGEUK", "hub": "MUGEUK_TERM", "category": "시내", "dir": "OTHER", "time": "18:20", "origin": "감곡", "stops": "팔성,관말,용대,삼성 · 생극,팔성,용대,삼성,대정", "note": "생극,팔성,용대,삼성,대정", "busNo": "시내버스"}, {"id": "img2-cj-1040", "board": "BOARD_INTERCITY_LIST", "hub": "MUGEUK_TERM", "category": "시외", "dir": "OTHER", "time": "10:40", "origin": "무극터미널", "stops": "청주(청주대)", "note": "무극터미널 시외", "busNo": "시외버스"}, {"id": "img2-cc-0955", "board": "BOARD_INTERCITY_LIST", "hub": "MUGEUK_TERM", "category": "시외", "dir": "OTHER", "time": "09:55", "origin": "무극터미널", "stops": "충주(주덕)", "note": "무극터미널 시외", "busNo": "시외버스"}, {"id": "img2-cc-1145", "board": "BOARD_INTERCITY_LIST", "hub": "MUGEUK_TERM", "category": "시외", "dir": "OTHER", "time": "11:45", "origin": "무극터미널", "stops": "충주(주덕)", "note": "무극터미널 시외", "busNo": "시외버스"}, {"id": "img2-cc-1305", "board": "BOARD_INTERCITY_LIST", "hub": "MUGEUK_TERM", "category": "시외", "dir": "OTHER", "time": "13:05", "origin": "무극터미널", "stops": "충주(주덕)", "note": "무극터미널 시외", "busNo": "시외버스"}, {"id": "img2-cc-1915", "board": "BOARD_INTERCITY_LIST", "hub": "MUGEUK_TERM", "category": "시외", "dir": "OTHER", "time": "19:15", "origin": "무극터미널", "stops": "충주(주덕)", "note": "무극터미널 시외", "busNo": "시외버스"}, {"id": "img2-jh-0745", "board": "BOARD_INTERCITY_LIST", "hub": "MUGEUK_TERM", "category": "시외", "dir": "OTHER", "time": "07:45", "origin": "무극터미널", "stops": "장호원(생극,감곡)", "note": "무극터미널 시외", "busNo": "시외버스"}, {"id": "img2-jh-0827", "board": "BOARD_INTERCITY_LIST", "hub": "MUGEUK_TERM", "category": "시외", "dir": "OTHER", "time": "08:27", "origin": "무극터미널", "stops": "장호원(생극,감곡)", "note": "무극터미널 시외", "busNo": "시외버스"}, {"id": "img2-jh-1505", "board": "BOARD_INTERCITY_LIST", "hub": "MUGEUK_TERM", "category": "시외", "dir": "OTHER", "time": "15:05", "origin": "무극터미널", "stops": "장호원(생극,감곡)", "note": "무극터미널 시외", "busNo": "시외버스"}, {"id": "img2-jp-1040", "board": "BOARD_INTERCITY_LIST", "hub": "MUGEUK_TERM", "category": "시외", "dir": "OTHER", "time": "10:40", "origin": "무극터미널", "stops": "증평", "note": "무극터미널 시외", "busNo": "시외버스"}, {"id": "img7-ai-0730", "board": "BOARD_SUWON_ICN", "hub": "MUGEUK_TERM", "category": "시외", "dir": "OTHER", "time": "07:30", "origin": "무극/음성권", "stops": "삼성,일죽,인천(우등)", "note": "우등", "busNo": "시외버스"}, {"id": "img7-ai-1200", "board": "BOARD_SUWON_ICN", "hub": "MUGEUK_TERM", "category": "시외", "dir": "OTHER", "time": "12:00", "origin": "무극/음성권", "stops": "삼성,일죽,안산종점", "note": "안산종점", "busNo": "시외버스"}, {"id": "img7-ai-1410", "board": "BOARD_SUWON_ICN", "hub": "MUGEUK_TERM", "category": "시외", "dir": "OTHER", "time": "14:10", "origin": "무극/음성권", "stops": "삼성,일죽,인천(우등)", "note": "우등", "busNo": "시외버스"}, {"id": "img7-jp-2005", "board": "BOARD_SUWON_ICN", "hub": "EUMSEONG_CITY", "category": "시외", "dir": "OTHER", "time": "20:05", "origin": "무극/음성권", "stops": "혁신도시,증평", "note": "증평 방면", "busNo": "시외버스"}, {"id": "jc91-0615", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "06:15", "origin": "진천", "stops": "이월(06:40)·광혜·대소·성본·무극", "note": "9/1 변경 · 이월 예상 06:40", "busNo": "500번"}, {"id": "jc91-0630", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "06:30", "origin": "진천", "stops": "이월(06:50)·광혜·상곡·삼성·용대·감곡", "note": "9/1 변경 · 이월 예상 06:50", "busNo": "506번"}, {"id": "jc91-0640", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "06:40", "origin": "진천", "stops": "이월(07:00)·광혜·대소·성미·삼성·무극", "note": "9/1 변경 (흐린 구간 보완)", "busNo": "501번"}, {"id": "jc91-0710", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "07:10", "origin": "진천", "stops": "이월(07:30)·선수촌·광혜고·실원", "note": "9/1 변경 · 이월 예상 07:30", "busNo": "520번"}, {"id": "jc91-0730", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "07:30", "origin": "진천", "stops": "이월(07:50)·광고·광혜·대소·삼성·무극", "note": "9/1 변경 · 이월 예상 07:50", "busNo": "503번"}, {"id": "jc91-0820", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "08:20", "origin": "진천", "stops": "이월(08:40)·광혜·대소·성미·청룡·삼성·무극", "note": "9/1 변경 · 이월 예상 08:40", "busNo": "502번"}, {"id": "jc91-0900", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "09:00", "origin": "진천", "stops": "이월(09:20)·선수촌·광혜·실원", "note": "9/1 변경 · 이월 예상 09:20", "busNo": "520번"}, {"id": "jc91-0930", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "09:30", "origin": "진천", "stops": "이월(09:50)·광혜·상곡·삼성·무극", "note": "9/1 변경 · 이월 예상 09:50", "busNo": "508번"}, {"id": "jc91-1010", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "10:10", "origin": "진천", "stops": "이월(10:30)·광혜·대소·삼성·무극", "note": "9/1 변경 · 이월 예상 10:30", "busNo": "504번"}, {"id": "jc91-1100", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "11:00", "origin": "진천", "stops": "이월(11:20)·광혜·대소·성본·무극", "note": "9/1 변경 · 이월 예상 11:20", "busNo": "500번"}, {"id": "jc91-1150", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "11:50", "origin": "진천", "stops": "이월(12:10)·광혜·대소·성미·삼성·무극", "note": "9/1 변경 · 이월 예상 12:10", "busNo": "501번"}, {"id": "jc91-1240", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "12:40", "origin": "진천", "stops": "이월(13:00)·선수촌·광혜·대소·무극", "note": "9/1 변경 · 이월 예상 13:00", "busNo": "500번"}, {"id": "jc91-1330", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "13:30", "origin": "진천", "stops": "이월(13:50)·광혜·대소·성본·무극", "note": "9/1 변경 · 이월 예상 13:50", "busNo": "500번"}, {"id": "jc91-1420", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "14:20", "origin": "진천", "stops": "이월(14:40)·광혜·상곡·삼성·대정·능산", "note": "9/1 변경 · 이월 예상 14:40", "busNo": "509번"}, {"id": "jc91-1510", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "15:10", "origin": "진천", "stops": "이월(15:30)·광혜·대소·성본·무극", "note": "9/1 변경 · 이월 예상 15:30", "busNo": "500번"}, {"id": "jc91-1600", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "16:00", "origin": "진천", "stops": "이월(16:20)·광혜·대소·성본·무극", "note": "9/1 변경 · 이월 예상 16:20", "busNo": "500번"}, {"id": "jc91-1650", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "16:50", "origin": "진천", "stops": "이월(17:10)·선수촌·광혜·대소·성본·무극", "note": "9/1 변경 · 이월 예상 17:10", "busNo": "500번"}, {"id": "jc91-1740", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "17:40", "origin": "진천", "stops": "이월(18:00)·광혜·상곡·삼성·무극", "note": "9/1 변경 · 이월 예상 18:00", "busNo": "508번"}, {"id": "jc91-1830", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "18:30", "origin": "진천", "stops": "이월(18:50)·선수촌·광혜·대소·성본·무극", "note": "9/1 변경 · 이월 예상 18:50", "busNo": "500번"}, {"id": "jc91-1920", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "19:20", "origin": "진천", "stops": "이월(19:40)·광혜·대소·부윤·무극", "note": "9/1 변경 · 이월 예상 19:40", "busNo": "505번"}, {"id": "jc91-2020", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "20:20", "origin": "진천", "stops": "이월(20:40)·광혜·대소·성본·무극", "note": "9/1 변경 · 이월 예상 20:40", "busNo": "500번"}, {"id": "jc91-cp-0620", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "06:20", "origin": "진천", "stops": "초평·증평 · 반탄·사곡", "note": "9/1 변경 · 초평·증평 방면", "busNo": "202번"}, {"id": "jc91-cp-0640", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "06:40", "origin": "진천", "stops": "초평·증평 · 형석고(주중)", "note": "9/1 변경 · 형석고 경유", "busNo": "200번"}, {"id": "jc91-cp-0720", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "07:20", "origin": "진천", "stops": "초평·증평 · 은암산단", "note": "9/1 변경 · 은암산단", "busNo": "204번"}, {"id": "jc91-cp-0750", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "07:50", "origin": "진천", "stops": "초평·증평 · 반탄·사곡", "note": "9/1 변경 (흐린 구간 보완: 반탄·사곡)", "busNo": "204번"}, {"id": "jc91-cp-0840", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "08:40", "origin": "진천", "stops": "초평·증평 · 은암산단", "note": "9/1 변경 · 은암산단", "busNo": "200번"}, {"id": "jc91-cp-0920", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "09:20", "origin": "진천", "stops": "초평·증평 · 반탄·사곡·수의", "note": "9/1 변경 · 반탄·사곡·수의", "busNo": "204번"}, {"id": "jc91-cp-1000", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "10:00", "origin": "진천", "stops": "초평·증평 · 은암산단", "note": "9/1 변경 · 은암산단", "busNo": "200번"}, {"id": "jc91-cp-1050", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "10:50", "origin": "진천", "stops": "초평·증평 · 반탄·사곡", "note": "9/1 변경 · 반탄·사곡", "busNo": "203번"}, {"id": "jc91-cp-1140", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "11:40", "origin": "진천", "stops": "초평·증평 · 은암산단", "note": "9/1 변경 · 은암산단", "busNo": "200번"}, {"id": "jc91-cp-1230", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "12:30", "origin": "진천", "stops": "초평·증평 · 은암산단", "note": "9/1 변경 · 은암산단", "busNo": "200번"}, {"id": "jc91-cp-1320", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "13:20", "origin": "진천", "stops": "초평·증평 · 은암산단", "note": "9/1 변경 · 은암산단", "busNo": "200번"}, {"id": "jc91-cp-1400", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "14:00", "origin": "진천", "stops": "초평·증평 · 은암산단", "note": "9/1 변경 · 은암산단", "busNo": "200번"}, {"id": "jc91-cp-1450", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "14:50", "origin": "진천", "stops": "초평·증평 · 반탄·사곡", "note": "9/1 변경 · 반탄·사곡", "busNo": "203번"}, {"id": "jc91-cp-1540", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "15:40", "origin": "진천", "stops": "초평·증평 · 은암산단", "note": "9/1 변경 · 은암산단", "busNo": "200번"}, {"id": "jc91-cp-1610", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "16:10", "origin": "진천", "stops": "초평·증평 · 반탄·사곡", "note": "9/1 변경 · 반탄·사곡", "busNo": "203번"}, {"id": "jc91-cp-1700", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "17:00", "origin": "진천", "stops": "초평·증평 · 은암산단", "note": "9/1 변경 · 은암산단", "busNo": "200번"}, {"id": "jc91-cp-1750", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "17:50", "origin": "진천", "stops": "초평·증평 · 은암산단", "note": "9/1 변경 · 은암산단", "busNo": "200번"}, {"id": "jc91-cp-1830", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "18:30", "origin": "진천", "stops": "초평·증평 · 반탄·사곡", "note": "9/1 변경 · 반탄·사곡", "busNo": "202번"}, {"id": "jc91-cp-1920", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "19:20", "origin": "진천", "stops": "초평·증평 · 은암산단", "note": "9/1 변경 · 은암산단", "busNo": "200번"}, {"id": "jc91-cp-2020", "board": "BOARD_JINCHEON", "hub": "JINCHEON_LINE", "category": "시내", "dir": "OTHER", "time": "20:20", "origin": "진천", "stops": "초평·증평 · 은암산단", "note": "9/1 변경 · 은암산단", "busNo": "200번"}];

    const SVG_ICONS = {
      clock: `<svg class="ui-ico" viewBox="0 0 24 24"><circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/></svg>`,
      moon: `<svg class="ui-ico" viewBox="0 0 24 24"><path d="M21 12.8A9 9 0 1 1 11.2 3a7 7 0 0 0 9.8 9.8z"/></svg>`,
      sun: `<svg class="ui-ico" viewBox="0 0 24 24"><circle cx="12" cy="12" r="4"/><path d="M12 2v2m0 16v2M4.93 4.93l1.41 1.41m11.32 11.32 1.41 1.41M2 12h2m16 0h2M4.93 19.07l1.41-1.41m11.32-11.32 1.41-1.41"/></svg>`,
      bus: `<svg class="ui-ico" viewBox="0 0 24 24"><rect x="4" y="3" width="16" height="15" rx="3"/><path d="M4 11h16M8 18v2m8-2v2M7.5 14.5h.01M16.5 14.5h.01"/></svg>`,
      map: `<svg class="ui-ico" viewBox="0 0 24 24"><path d="M9 18l-6 3V6l6-3 6 3 6-3v15l-6 3-6-3z"/><path d="M9 3v15m6-12v15"/></svg>`,
      bell: `<svg class="ui-ico" viewBox="0 0 24 24"><path d="M18 8a6 6 0 0 0-12 0c0 7-3 9-3 9h18s-3-2-3-9"/><path d="M13.73 21a2 2 0 0 1-3.46 0"/></svg>`,
      starOutline: `<svg class="ui-ico" viewBox="0 0 24 24"><polygon points="12 3 14.9 8.9 21.4 9.8 16.7 14.4 17.8 20.9 12 17.8 6.2 20.9 7.3 14.4 2.6 9.8 9.1 8.9 12 3"/></svg>`,
      starFilled: `<svg class="ui-ico" viewBox="0 0 24 24" style="fill: currentColor;"><polygon points="12 3 14.9 8.9 21.4 9.8 16.7 14.4 17.8 20.9 12 17.8 6.2 20.9 7.3 14.4 2.6 9.8 9.1 8.9 12 3"/></svg>`,
      search: `<svg class="ui-ico" viewBox="0 0 24 24"><circle cx="11" cy="11" r="7"/><path d="M21 21l-4.35-4.35"/></svg>`,
      zap: `<svg class="ui-ico" viewBox="0 0 24 24"><polygon points="13 2 3 14 12 14 11 22 21 10 12 10 13 2"/></svg>`,
      eye: `<svg class="ui-ico" viewBox="0 0 24 24"><path d="M2 12s3.5-7 10-7 10 7 10 7-3.5 7-10 7S2 12 2 12z"/><circle cx="12" cy="12" r="3"/></svg>`,
      swap: `<svg class="ui-ico" viewBox="0 0 24 24"><path d="M7 7h11l-3-3M17 17H6l3 3"/></svg>`,
      arrowUp: `<svg class="ui-ico" viewBox="0 0 24 24"><path d="M12 19V5M5 12l7-7 7 7"/></svg>`,
      arrowRight: `<svg class="ui-ico" viewBox="0 0 24 24"><path d="M5 12h14M13 6l6 6-6 6"/></svg>`,
      locate: `<svg class="ui-ico" viewBox="0 0 24 24"><circle cx="12" cy="12" r="7"/><circle cx="12" cy="12" r="2.5"/><path d="M12 2v3m0 14v3M2 12h3m14 0h3"/></svg>`,
      external: `<svg class="ui-ico" viewBox="0 0 24 24"><path d="M14 4h6v6M20 4L10 14M20 14v6H4V4h6"/></svg>`
    };

    function mountStaticIcons() {
      const mapSlots = {
        glanceIco: SVG_ICONS.eye,
        swapGraphIco: SVG_ICONS.swap,
        mapGpsIco: SVG_ICONS.locate,
        topIco: SVG_ICONS.arrowUp,
        anchorDotIco: SVG_ICONS.locate,
        simIcoSlot: SVG_ICONS.clock,
        kickerHomeIco: SVG_ICONS.zap,
        btnAlarmNearIco: SVG_ICONS.bell,
        kickerMapIco: SVG_ICONS.map,
        kickerSavedIco: SVG_ICONS.starFilled,
        kickerSearchIco: SVG_ICONS.search,
        dockHomeIco: SVG_ICONS.bus,
        dockMapIco: SVG_ICONS.map,
        dockSavedIco: SVG_ICONS.starOutline,
        dockSearchIco: SVG_ICONS.search
      };
      Object.entries(mapSlots).forEach(([id, svg]) => {
        const el = document.getElementById(id);
        if (el) el.innerHTML = svg;
      });
      const logoEl = document.getElementById("brandLogoSlot");
      if (logoEl) {
        logoEl.innerHTML = `<svg viewBox="0 0 24 24" style="width:22px;height:22px;stroke:#191919;fill:none;stroke-width:2.1;stroke-linecap:round;stroke-linejoin:round;"><rect x="4" y="3" width="16" height="14" rx="3"/><path d="M4 11h16M8 17v2m8-2v2M17.5 5.5a4 4 0 0 1 2.5 2.5"/></svg>`;
      }
    }

    const STORAGE_KEY = "eumseong_bus_radar_v27";
    const APP_VERSION = "3.4";
    let HOLIDAYS = new Set();
    function esc(v){ return String(v ?? "").replace(/[&<>"']/g, c => ({"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"’"}[c])); }
    function isHolidayDate(d){
      const key = `${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,"0")}-${String(d.getDate()).padStart(2,"0")}`;
      return HOLIDAYS.has(key);
    }
    async function loadExternalSchedules(){
      if (location.protocol === "file:") return; // APK: jadwal tertanam yang sama dipakai.
      try {
        const res = await fetch("./schedules.json", { cache: "no-cache" });
        if (!res.ok) return;
        const data = await res.json();
        if (Array.isArray(data.koreanPublicHolidays)) HOLIDAYS = new Set(data.koreanPublicHolidays);
        if (Array.isArray(data.schedules) && data.schedules.length) {
          const valid = data.schedules.filter(x => x && x.id && /^\d{2}:\d{2}$/.test(x.time||"") && x.origin && x.stops);
          if (valid.length) {
            const custom = BUS_SCHEDULES.filter(x => String(x.id).startsWith("custom-"));
            BUS_SCHEDULES = valid.concat(custom.filter(c => !valid.some(v => v.id === c.id)));
          }
        }
        renderAll();
      } catch (e) {}
    }
    const defaultState = {
      theme: "dark",
      corridorDir: "ALL",
      countdownAnchor: "SEONGBON",
      simOffsetMinutes: 0,
      simDrawerOpen: false,
      customSchedules: [],
      savedIds: ["d1-m2d-0750", "d1-d2m-1745"],
      tripNote: "",
      alarms: {},
      simSetDay: "",
      settings: {
        leadMinutes: 10,
        walkBuffer: 5,
        autoArmNext: false,
        autoCleanAlarm: true,
        autoWeekendWarn: true,
        peakDelayAdvisor: true,
        widgetTimeMode: "origin"
      }
    };

    let state = JSON.parse(JSON.stringify(defaultState));
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      if (raw) {
        const parsed = JSON.parse(raw);
        const cleanCustom = (Array.isArray(parsed.customSchedules) ? parsed.customSchedules : [])
          .filter(cs => cs && typeof cs.id === "string" && /^\d{2}:\d{2}$/.test(cs.time||"") && typeof cs.origin === "string" && typeof cs.stops === "string")
          .map(cs => ({ id: cs.id, board: cs.board || "BOARD_DAESO_STOP", hub: cs.hub || "DAESO_STOP",
            category: cs.category || "시내", dir: cs.dir || "M2D", time: cs.time,
            origin: cs.origin.slice(0,80), stops: cs.stops.slice(0,120),
            note: String(cs.note || "Jadwal Tambahan").slice(0,120), busNo: String(cs.busNo || "추가") }));
        state = Object.assign(JSON.parse(JSON.stringify(defaultState)), parsed, {
          settings: Object.assign(JSON.parse(JSON.stringify(defaultState.settings)),
            (parsed.settings && typeof parsed.settings === "object") ? parsed.settings : {}),
          customSchedules: cleanCustom,
          savedIds: Array.isArray(parsed.savedIds) ? parsed.savedIds.filter(x => typeof x === "string") : defaultState.savedIds,
          alarms: (parsed.alarms && typeof parsed.alarms === "object" && !Array.isArray(parsed.alarms)) ? parsed.alarms : {},
          tripNote: typeof parsed.tripNote === "string" ? parsed.tripNote : ""
        });
        if (!state.alarms) state.alarms = {};
        if (!["origin", "anchor"].includes(state.settings.widgetTimeMode)) state.settings.widgetTimeMode = "origin";
        const simDay = state.simSetDay || "";
        const todayKey = new Date().toDateString();
        if ((state.simOffsetMinutes || 0) !== 0 && simDay !== todayKey) {
          state.simOffsetMinutes = 0; state.simSetDay = "";
        }
        if (state.customSchedules.length) {
          const existingIds = new Set(BUS_SCHEDULES.map(x => x.id));
          state.customSchedules.forEach(cs => {
            if (cs && cs.id && !existingIds.has(cs.id)) {
              BUS_SCHEDULES.push(cs);
              existingIds.add(cs.id);
            }
          });
        }
      }
    } catch (e) {}

    let audioCtx = null, toastTimer = null, isSliderDragging = false;
    let mapState = { mode: "INSPECT", scale: 1, tx: 0, ty: 0, routeFrom: "DAESO", routeTo: "MUGEUK", selected: "DAESO", activeLine: "ALL", gps: null };
    const HUB_LABELS = { MUGEUK_TERM: "무극", DAESO_STOP: "대소", SEONGBON: "성본", JINCHEON_LINE: "진천", EUMSEONG_CITY: "음성" };

    const HUB_PCT_COORDS = {
      MUGEUK_TERM: { x: 20, y: 25, label: "무극", svg: [80, 75] },
      DAESO_STOP: { x: 80, y: 25, label: "대소", svg: [320, 75] },
      SEONGBON: { x: 50, y: 44, label: "성본", svg: [200, 132] },
      JINCHEON_LINE: { x: 22, y: 63, label: "진천", svg: [88, 189] },
      EUMSEONG_CITY: { x: 78, y: 63, label: "음성", svg: [312, 189] }
    };

    const GEO_NODES = {
      GAMGOK:{lat:37.093,lon:127.738,labelDx:0,labelDy:-16,anchor:"middle"},
      SAENGGEUK:{lat:37.020,lon:127.688,labelDx:18,labelDy:-4,anchor:"start"},
      SAMSUNG:{lat:36.995,lon:127.565,labelDx:0,labelDy:-16,anchor:"middle"},
      MUGEUK:{lat:36.985,lon:127.692,labelDx:18,labelDy:-8,anchor:"start"},
      SEONGBON:{lat:36.966,lon:127.612,labelDx:0,labelDy:24,anchor:"middle"},
      DAESO:{lat:36.968,lon:127.542,labelDx:-16,labelDy:-10,anchor:"end"},
      GWANGHYEWON:{lat:36.995,lon:127.475,labelDx:0,labelDy:-16,anchor:"middle"},
      BAEKGOK:{lat:36.985,lon:127.385,labelDx:0,labelDy:-16,anchor:"middle"},
      IWOL:{lat:36.955,lon:127.445,labelDx:-16,labelDy:4,anchor:"end"},
      JINCHEON:{lat:36.855,lon:127.435,labelDx:0,labelDy:24,anchor:"middle"},
      DEOKSAN:{lat:36.925,lon:127.565,labelDx:-16,labelDy:14,anchor:"end"},
      MAENGDONG:{lat:36.935,lon:127.665,labelDx:18,labelDy:14,anchor:"start"},
      HYEOKSIN:{lat:36.885,lon:127.635,labelDx:0,labelDy:24,anchor:"middle"},
      CHOPYEONG:{lat:36.835,lon:127.545,labelDx:0,labelDy:24,anchor:"middle"},
      JEUNGPYEONG:{lat:36.785,lon:127.585,labelDx:0,labelDy:24,anchor:"middle"},
      BOCHEON:{lat:36.875,lon:127.735,labelDx:16,labelDy:4,anchor:"start"},
      EUMSEONG:{lat:36.940,lon:127.690,labelDx:18,labelDy:-6,anchor:"start"}
    };
    const GEO_EDGES = [
      ["GAMGOK","SAENGGEUK",18,"CITY"],["SAENGGEUK","MUGEUK",16,"CITY"],["SAENGGEUK","SAMSUNG",24,"CITY"],
      ["SAMSUNG","MUGEUK",22,"MAIN"],["SAMSUNG","DAESO",14,"MAIN"],["SAMSUNG","GWANGHYEWON",18,"JIN"],
      ["MUGEUK","SEONGBON",12,"MAIN"],["SEONGBON","DAESO",7,"MAIN"],["DAESO","GWANGHYEWON",15,"JIN"],
      ["DAESO","DEOKSAN",16,"JIN"],["GWANGHYEWON","IWOL",14,"JIN"],["GWANGHYEWON","BAEKGOK",20,"JIN"],
      ["IWOL","BAEKGOK",18,"JIN"],["IWOL","JINCHEON",20,"JIN"],["IWOL","DEOKSAN",24,"JIN"],
      ["JINCHEON","BAEKGOK",28,"JIN"],["JINCHEON","DEOKSAN",24,"JIN"],["JINCHEON","CHOPYEONG",22,"INTER"],
      ["DEOKSAN","HYEOKSIN",16,"INTER"],["DEOKSAN","MAENGDONG",20,"INTER"],["MUGEUK","MAENGDONG",14,"INTER"],
      ["MAENGDONG","HYEOKSIN",15,"INTER"],["MAENGDONG","BOCHEON",20,"CITY"],["HYEOKSIN","CHOPYEONG",18,"INTER"],
      ["HYEOKSIN","BOCHEON",20,"CITY"],["CHOPYEONG","JEUNGPYEONG",16,"INTER"],["JEUNGPYEONG","BOCHEON",24,"CITY"],
      ["BOCHEON","EUMSEONG",18,"CITY"],["MUGEUK","EUMSEONG",16,"CITY"]
    ];
    const GEO_BOUNDS = {minLon:127.335,maxLon:127.795,minLat:36.735,maxLat:37.135};
    function geoProject(lat,lon){
      const x=18+((lon-GEO_BOUNDS.minLon)/(GEO_BOUNDS.maxLon-GEO_BOUNDS.minLon))*384;
      const y=18+((GEO_BOUNDS.maxLat-lat)/(GEO_BOUNDS.maxLat-GEO_BOUNDS.minLat))*324;
      return [x,y];
    }
    function geoNode(id){ return BUS_NETWORK_TOPOLOGY.hubs.find(h=>h.id===id) || BUS_NETWORK_TOPOLOGY.hubs[0]; }
    function geoShort(id){ return geoNode(id).name.split(" ")[0]; }
    function geoDistanceKm(a,b){
      const R=6371,dLat=(b.lat-a.lat)*Math.PI/180,dLon=(b.lon-a.lon)*Math.PI/180;
      const q=Math.sin(dLat/2)**2+Math.cos(a.lat*Math.PI/180)*Math.cos(b.lat*Math.PI/180)*Math.sin(dLon/2)**2;
      return 2*R*Math.asin(Math.sqrt(q));
    }
    function nextBusForGeoNode(id,effDate=getEffectiveNow()){
      const kw=geoShort(id);
      return BUS_SCHEDULES.filter(b=>b.origin.includes(kw)||b.stops.includes(kw))
        .sort((a,b)=>timeToMinutes(a.time)-timeToMinutes(b.time))
        .find(b=>getDeltaInfo(b.time,effDate).diff>=0) || null;
    }
    function corridorsForGeoNode(id){
      const kw=geoShort(id);
      return BUS_NETWORK_TOPOLOGY.corridors.filter(c=>c.title.includes(kw)||c.stops.includes(kw));
    }
    function findShortestTopologyPath(startId,endId){
      if(startId===endId) return {path:[startId],minutes:0};
      const adj={};
      GEO_EDGES.forEach(([u,v,min])=>{ (adj[u] ||= []).push([v,min]); (adj[v] ||= []).push([u,min]); });
      const dist={[startId]:0}, prev={}, open=new Set([startId]);
      while(open.size){
        let cur=null,best=Infinity;
        open.forEach(id=>{ if(dist[id]<best){best=dist[id];cur=id;} });
        if(cur===endId) break;
        open.delete(cur);
        (adj[cur]||[]).forEach(([nxt,min])=>{
          const nd=dist[cur]+min;
          if(dist[nxt]===undefined||nd<dist[nxt]){dist[nxt]=nd;prev[nxt]=cur;open.add(nxt);}
        });
      }
      if(dist[endId]===undefined) return {path:[startId,endId],minutes:0};
      const path=[endId]; let cur=endId;
      while(cur!==startId){cur=prev[cur];path.unshift(cur);}
      return {path,minutes:dist[endId]};
    }
    function estimateBusOnMap(effDate=getEffectiveNow()){
      const cur=effDate.getHours()*60+effDate.getMinutes()+effDate.getSeconds()/60;
      const trips=BUS_SCHEDULES.filter(b=>b.board==="BOARD_DAESO_STOP"&&b.stops.includes("성본")&&(b.origin.includes("무극")||b.origin.includes("대소")))
        .sort((a,b)=>timeToMinutes(a.time)-timeToMinutes(b.time));
      const running=trips.find(b=>{const e=cur-timeToMinutes(b.time);return e>=0&&e<=24;});
      const bus=running||trips.find(b=>timeToMinutes(b.time)>=cur)||trips[0];
      if(!bus) return null;
      const reverse=bus.origin.includes("대소");
      const ids=reverse?["DAESO","SEONGBON","MUGEUK"]:["MUGEUK","SEONGBON","DAESO"];
      const leg1=reverse?7:12,total=reverse?22:24,elapsed=cur-timeToMinutes(bus.time);
      let frac=0,status="";
      if(elapsed<0){frac=0;status=`Estimasi jadwal: menunggu ${bus.busNo||"버스"} ${bus.time} di ${geoShort(ids[0])} (${getDeltaInfo(bus.time,effDate).label})`;}
      else if(elapsed<=leg1){frac=(elapsed/leg1)*0.5;status=`Estimasi jadwal: ${bus.busNo||"버스"} ${bus.time} ${geoShort(ids[0])} → 성본`;}
      else if(elapsed<=total){frac=0.5+((elapsed-leg1)/(total-leg1))*0.5;status=`Estimasi jadwal: ${bus.busNo||"버스"} ${bus.time} 성본 → ${geoShort(ids[2])}`;}
      else {frac=1;status=`Estimasi jadwal: ${bus.busNo||"버스"} ${bus.time} tiba ${geoShort(ids[2])}`;}
      const pts=ids.map(id=>geoProject(GEO_NODES[id].lat,GEO_NODES[id].lon));
      const seg=frac<0.5?0:1,t=frac<0.5?frac*2:(frac-0.5)*2;
      return {bus,ids,frac,x:lerp(pts[seg][0],pts[seg+1][0],t),y:lerp(pts[seg][1],pts[seg+1][1],t),status};
    }
    function renderInteractiveMap(){
      const svg=document.getElementById("interactiveMapSvg"); if(!svg) return;
      const route=findShortestTopologyPath(mapState.routeFrom,mapState.routeTo||mapState.routeFrom);
      const routeEdges=new Set();
      for(let i=0;i<route.path.length-1;i++){routeEdges.add(route.path[i]+"-"+route.path[i+1]);routeEdges.add(route.path[i+1]+"-"+route.path[i]);}
      const lineColors={MAIN:"#fee500",INTER:"#38bdf8",JIN:"#f97316",CITY:"#22c55e"};
      const bg=`
        <defs><linearGradient id="geoLand" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color="#10243a"/><stop offset="1" stop-color="#0a2a2a"/></linearGradient></defs>
        <rect x="-500" y="-500" width="1420" height="1360" fill="url(#geoLand)"/>
        <path d="M-40 300 C70 255 105 300 190 250 S330 190 470 225 L470 420 L-40 420Z" fill="rgba(34,197,94,.10)"/>
        <path d="M-30 70 C80 35 150 95 250 55 S390 20 460 55 L460 -40 L-30 -40Z" fill="rgba(56,189,248,.08)"/>
        <path d="M35 355 C95 285 80 220 145 175 S235 90 330 35" fill="none" stroke="rgba(56,189,248,.34)" stroke-width="7" stroke-linecap="round"/>
        <path d="M0 128 H420 M0 238 H420 M105 0 V360 M245 0 V360 M355 0 V360" stroke="rgba(148,163,184,.13)" stroke-width="1"/>
        <text x="382" y="34" fill="#dbeafe" font-size="11" font-weight="900">U</text>
        <path d="M387 52 L381 66 H393Z" fill="#dbeafe"/>
        <text x="28" y="338" fill="rgba(219,234,254,.62)" font-size="11" font-weight="800">진천군</text>
        <text x="330" y="96" fill="rgba(219,234,254,.62)" font-size="11" font-weight="800">음성군</text>`;
      const edges=GEO_EDGES.map(([u,v,min,line])=>{
        const a=geoProject(GEO_NODES[u].lat,GEO_NODES[u].lon),b=geoProject(GEO_NODES[v].lat,GEO_NODES[v].lon);
        const inRoute=routeEdges.has(u+"-"+v),dim=mapState.activeLine!=="ALL"&&mapState.activeLine!==line&&!inRoute;
        return `<line data-edge="${u}-${v}" x1="${a[0]}" y1="${a[1]}" x2="${b[0]}" y2="${b[1]}" stroke="${inRoute?"#ffffff":lineColors[line]}" stroke-width="${inRoute?7:3.4}" stroke-linecap="round" opacity="${dim?0.16:0.92}"/>
                <line x1="${a[0]}" y1="${a[1]}" x2="${b[0]}" y2="${b[1]}" stroke="${lineColors[line]}" stroke-width="${inRoute?3.6:1.4}" stroke-linecap="round" opacity="${dim?0.16:0.95}"/>`;
      }).join("");
      const gps=mapState.gps?(()=>{const p=geoProject(mapState.gps.lat,mapState.gps.lon);return `<g id="mapGpsMarker"><circle cx="${p[0]}" cy="${p[1]}" r="16" fill="rgba(56,189,248,.22)"/><circle cx="${p[0]}" cy="${p[1]}" r="7" fill="#38bdf8" stroke="#fff" stroke-width="3"/><text class="geo-label" x="${p[0]}" y="${p[1]+28}" text-anchor="middle" fill="#fff" font-size="11" font-weight="900">Saya</text></g>`;})():"";
      const est=estimateBusOnMap();
      const busMarker=est?`<g id="mapBusEstimate" transform="translate(${est.x} ${est.y})"><circle r="15" fill="rgba(254,229,0,.24)"/><rect x="-11" y="-9" width="22" height="17" rx="5" fill="#fee500" stroke="#0b1622" stroke-width="2"/><path d="M-11 -1 H11 M-6 8 V12 M6 8 V12" stroke="#0b1622" stroke-width="2" fill="none"/><circle cx="-5.5" cy="3.5" r="1.6" fill="#0b1622"/><circle cx="5.5" cy="3.5" r="1.6" fill="#0b1622"/><text class="geo-label" x="-8" y="30" text-anchor="end" fill="#fff" font-size="10.5" font-weight="900">Estimasi ${esc(est.bus.busNo||"버스")}</text></g>`:"";
      const nodes=BUS_NETWORK_TOPOLOGY.hubs.map(h=>{
        const g=GEO_NODES[h.id],p=geoProject(g.lat,g.lon),short=geoShort(h.id);
        const selected=mapState.selected===h.id,start=mapState.routeFrom===h.id,end=mapState.routeTo===h.id,inRoute=route.path.includes(h.id);
        const fill=start?"#38bdf8":end?"#10b981":selected||inRoute?"#fee500":"#f8fafc";
        return `<g class="geo-node" data-node="${h.id}" tabindex="0" role="button" aria-label="${esc(h.name)}" onclick="onGeoNodeTap('${h.id}')" onkeydown="if(event.key==='Enter'||event.key===' '){event.preventDefault();onGeoNodeTap('${h.id}')}">
          <circle cx="${p[0]}" cy="${p[1]}" r="17" fill="transparent"/>
          <circle class="geo-node-ring" cx="${p[0]}" cy="${p[1]}" r="${selected||start||end?9:7}" fill="${fill}" stroke="#0b1622" stroke-width="2.4"/>
          <circle cx="${p[0]}" cy="${p[1]}" r="2.6" fill="#0b1622"/>
          <text class="geo-label" data-label="${h.id}" x="${p[0]+g.labelDx}" y="${p[1]+g.labelDy}" text-anchor="${g.anchor}" fill="#ffffff" font-size="12" font-weight="900">${esc(short)}</text>
        </g>`;
      }).join("");
      svg.innerHTML=`<g id="interactiveMapWorld" transform="translate(${mapState.tx} ${mapState.ty}) scale(${mapState.scale})">${bg}${edges}${gps}${nodes}${busMarker}</g>`;
      const note=document.getElementById("mapLiveTrackNote");
      if(note&&est) note.textContent=est.status+" · bukan GPS bus sebenarnya";
    }
    function applyMapTransform(){
      const world=document.getElementById("interactiveMapWorld");
      if(world) world.setAttribute("transform",`translate(${mapState.tx} ${mapState.ty}) scale(${mapState.scale})`);
    }
    function clampMapTransform(){
      mapState.scale=Math.max(0.72,Math.min(3.2,mapState.scale));
      const maxX=260*mapState.scale,maxY=220*mapState.scale;
      mapState.tx=Math.max(-maxX,Math.min(maxX,mapState.tx));
      mapState.ty=Math.max(-maxY,Math.min(maxY,mapState.ty));
    }
    function zoomMap(delta){
      const old=mapState.scale; mapState.scale=Math.max(0.72,Math.min(3.2,Number((mapState.scale+delta).toFixed(2))));
      const cx=210,cy=180,ratio=mapState.scale/old;
      mapState.tx=cx-(cx-mapState.tx)*ratio; mapState.ty=cy-(cy-mapState.ty)*ratio;
      clampMapTransform(); applyMapTransform();
    }
    function resetMapView(){mapState.scale=1;mapState.tx=0;mapState.ty=0;applyMapTransform();}
    function initMapGestures(){
      const view=document.getElementById("interactiveMapViewport"); if(!view||view.dataset.ready) return; view.dataset.ready="1";
      const pointers=new Map(); let lastPinch=0,lastMid=null,moved=false;
      view.addEventListener("pointerdown",e=>{
        if(e.target.closest("button")) return;
        pointers.set(e.pointerId,{x:e.clientX,y:e.clientY}); moved=false;
        try{view.setPointerCapture?.(e.pointerId);}catch(_){}
      });
      view.addEventListener("pointermove",e=>{
        if(!pointers.has(e.pointerId)) return;
        const prev=pointers.get(e.pointerId); pointers.set(e.pointerId,{x:e.clientX,y:e.clientY});
        const pts=[...pointers.values()];
        if(pts.length===1){
          const dx=e.clientX-prev.x,dy=e.clientY-prev.y;
          if(Math.abs(dx)+Math.abs(dy)>2) moved=true;
          mapState.tx+=dx;mapState.ty+=dy;clampMapTransform();applyMapTransform();
        }else if(pts.length>=2){
          const dist=Math.hypot(pts[0].x-pts[1].x,pts[0].y-pts[1].y);
          const mid={x:(pts[0].x+pts[1].x)/2,y:(pts[0].y+pts[1].y)/2};
          if(lastPinch>0){
            const rect=view.getBoundingClientRect(),sx=420/rect.width,sy=360/rect.height;
            const cx=(mid.x-rect.left)*sx,cy=(mid.y-rect.top)*sy,old=mapState.scale;
            mapState.scale=Math.max(0.72,Math.min(3.2,old*(dist/lastPinch)));
            const ratio=mapState.scale/old;
            mapState.tx=cx-(cx-mapState.tx)*ratio+(mid.x-lastMid.x)*sx;
            mapState.ty=cy-(cy-mapState.ty)*ratio+(mid.y-lastMid.y)*sy;
            clampMapTransform();applyMapTransform();moved=true;
          }
          lastPinch=dist;lastMid=mid;
        }
      });
      const end=e=>{pointers.delete(e.pointerId);if(pointers.size<2){lastPinch=0;lastMid=null;}};
      view.addEventListener("pointerup",end);view.addEventListener("pointercancel",end);
      view.addEventListener("wheel",e=>{e.preventDefault();zoomMap(e.deltaY<0?0.18:-0.18);},{passive:false});
      view.addEventListener("click",e=>{if(moved){e.preventDefault();e.stopPropagation();moved=false;}},true);
    }
    function setMapMode(mode){
      mapState.mode=mode;
      document.getElementById("mapModeInspectBtn")?.classList.toggle("active",mode==="INSPECT");
      document.getElementById("mapModeRouteBtn")?.classList.toggle("active",mode==="ROUTE");
      if(mode==="ROUTE") showToast("Mode Rute: ketuk awal lalu tujuan di peta");
      updateMapHud(getEffectiveNow());
    }
    function filterMapLine(lineKey,btnEl){
      mapState.activeLine=lineKey;
      document.querySelectorAll(".leg-pill").forEach(b=>b.classList.toggle("active",b===btnEl||b.dataset.line===lineKey));
      renderInteractiveMap();
    }
    function setRouteEndpoint(which,id){
      if(which==="from") mapState.routeFrom=id; else mapState.routeTo=id;
      mapState.selected=id;
      const fromSel=document.getElementById("graphFromSelect"),toSel=document.getElementById("graphToSelect");
      if(fromSel) fromSel.value=mapState.routeFrom;
      if(toSel&&mapState.routeTo) toSel.value=mapState.routeTo;
      computeShortestGraphRoute(false); renderGeoNodeDetail(id); updateMapHud(getEffectiveNow());
    }
    function onGeoNodeTap(id){
      selectedTopologyHubId=id; mapState.selected=id;
      if(mapState.mode==="ROUTE"){
        if(!mapState.routeFrom||(mapState.routeFrom&&mapState.routeTo)){mapState.routeFrom=id;mapState.routeTo=null;showToast("Awal: "+geoNode(id).name+" — ketuk tujuan");}
        else if(mapState.routeFrom!==id){mapState.routeTo=id;}
        const fromSel=document.getElementById("graphFromSelect"),toSel=document.getElementById("graphToSelect");
        if(fromSel) fromSel.value=mapState.routeFrom;
        if(toSel&&mapState.routeTo) toSel.value=mapState.routeTo;
        computeShortestGraphRoute(false);
      }
      renderGeoNodeDetail(id); renderNetworkTopology(false); updateMapHud(getEffectiveNow());
    }
    function onMapNodeTap(hubKey){
      const map={MUGEUK_TERM:"MUGEUK",DAESO_STOP:"DAESO",SEONGBON:"SEONGBON",JINCHEON_LINE:"JINCHEON",EUMSEONG_CITY:"EUMSEONG"};
      onGeoNodeTap(map[hubKey]||hubKey);
    }
    function renderGeoNodeDetail(id=mapState.selected){
      const box=document.getElementById("mapNodeDetail"); if(!box) return;
      const h=geoNode(id),g=GEO_NODES[id],next=nextBusForGeoNode(id),corridors=corridorsForGeoNode(id);
      const kakao=`https://map.kakao.com/link/map/${encodeURIComponent(h.name)},${g.lat},${g.lon}`;
      const nearest=mapState.gps?`<div class="map-node-detail-meta">Dari GPS Anda: sekitar ${geoDistanceKm(mapState.gps,g).toFixed(1)} km garis lurus.</div>`:"";
      box.innerHTML=`
        <div class="map-node-detail-head"><div>
          <div class="map-node-detail-title">${esc(h.name)}</div>
          <div class="map-node-detail-meta">${esc(h.zone)} · ${g.lat.toFixed(4)}, ${g.lon.toFixed(4)} · koordinat wilayah perkiraan</div>
          <div class="map-node-detail-meta">${esc(h.desc)}</div>
          <div class="map-node-detail-meta"><strong>Bus berikutnya:</strong> ${next?`${next.time} · ${esc(next.busNo||"버스")} · ${esc(formatRouteChain(next.origin,next.stops))} (${getDeltaInfo(next.time,getEffectiveNow()).label})`:"tidak ada sisa jadwal yang menyebut simpul ini hari ini"}</div>
          <div class="map-node-detail-meta"><strong>Koridor:</strong> ${corridors.length?corridors.map(c=>esc(c.code+" "+c.title)).join(" · "):"lihat jadwal terkait"}</div>
          ${nearest}
        </div></div>
        <div class="map-node-actions">
          <button type="button" class="btn-primary" onclick="setRouteEndpoint('from','${id}')">${SVG_ICONS.map}Jadikan awal</button>
          <button type="button" class="btn-secondary" onclick="setRouteEndpoint('to','${id}')">${SVG_ICONS.arrowRight}Jadikan tujuan</button>
          <button type="button" class="btn-secondary" onclick="searchTopologyStop('${esc(geoShort(id))}')">${SVG_ICONS.search}Jadwal</button>
          <a class="btn-secondary" href="${kakao}" target="_blank" rel="noopener">${SVG_ICONS.external}KakaoMap</a>
        </div>`;
    }
    function locateOnMap(){
      const btn=document.getElementById("mapGpsBtn");
      if(!navigator.geolocation){showToast("GPS tidak tersedia di perangkat ini");return;}
      if(btn) btn.disabled=true;
      navigator.geolocation.getCurrentPosition(pos=>{
        if(btn) btn.disabled=false;
        mapState.gps={lat:pos.coords.latitude,lon:pos.coords.longitude,accuracy:pos.coords.accuracy};
        let nearest=null,best=Infinity;
        Object.entries(GEO_NODES).forEach(([id,g])=>{const d=geoDistanceKm(mapState.gps,g);if(d<best){best=d;nearest=id;}});
        mapState.selected=nearest; selectedTopologyHubId=nearest;
        renderInteractiveMap(); renderGeoNodeDetail(nearest); renderNetworkTopology(false);
        showToast(`GPS aktif · simpul terdekat ${geoNode(nearest).name} sekitar ${best.toFixed(1)} km`);
        updateMapHud(getEffectiveNow());
      },()=>{if(btn)btn.disabled=false;showToast("Izin GPS ditolak atau lokasi belum tersedia; peta tetap bisa dipakai");},
      {enableHighAccuracy:true,timeout:10000,maximumAge:30000});
    }
    function renderRouteFromMapNodes(effDate=getEffectiveNow()){
      const listEl=document.getElementById("hubScheduleList"); if(!listEl) return;
      const fromKw=geoShort(mapState.routeFrom),toKw=mapState.routeTo?geoShort(mapState.routeTo):"";
      const matched=BUS_SCHEDULES.filter(b=>{
        const ok=b.origin.includes(fromKw)||b.stops.includes(fromKw);
        return ok&&(!toKw||b.origin.includes(toKw)||b.stops.includes(toKw));
      }).sort((a,b)=>timeToMinutes(a.time)-timeToMinutes(b.time));
      const next=matched.find(b=>getDeltaInfo(b.time,effDate).diff>=0);
      renderBusList(listEl,matched,effDate,next?next.id:null,
        `Tidak ada bus langsung ${esc(fromKw)} → ${esc(toKw)}. Rute graf/transit ada di panel peta.`,fromKw+">"+toKw);
    }
    function updateMapHud(effDate=getEffectiveNow()){
      const titleEl=document.getElementById("mapHudTitle"),subEl=document.getElementById("mapHudSub"),btnEl=document.getElementById("mapHudAlarmBtn");
      if(!titleEl||!subEl||!btnEl) return;
      const est=estimateBusOnMap(effDate);
      const note=document.getElementById("mapLiveTrackNote");
      if(note&&est) note.textContent=est.status+" · bukan GPS bus sebenarnya";
      if(mapState.mode==="ROUTE"){
        const route=mapState.routeTo?findShortestTopologyPath(mapState.routeFrom,mapState.routeTo):null;
        titleEl.textContent=`Rute: ${geoShort(mapState.routeFrom)} → ${mapState.routeTo?geoShort(mapState.routeTo):"pilih tujuan"}`;
        subEl.textContent=route?`${route.path.map(geoShort).join(" → ")} · estimasi perjalanan ${route.minutes} menit di luar waktu tunggu`:"Ketuk simpul tujuan pada peta";
        const next=mapState.routeTo?nextBusForGeoNode(mapState.routeFrom,effDate):null;
        btnEl.style.display=next?"inline-flex":"none";
        if(next) btnEl.onclick=()=>toggleAlarm(next.id);
        return;
      }
      const next=nextBusForGeoNode(mapState.selected,effDate);
      titleEl.textContent=next?`${geoNode(mapState.selected).name} · Next ${next.time} (${getDeltaInfo(next.time,effDate).label})`:`${geoNode(mapState.selected).name} · tidak ada bus tersisa`;
      subEl.textContent=next?`${next.busNo||"버스"} · ${formatRouteChain(next.origin,next.stops)}`:"Ketuk simpul lain atau cek jadwal besok dengan simulasi jam";
      btnEl.style.display=next?"inline-flex":"none";
      if(next) btnEl.onclick=()=>toggleAlarm(next.id);
    }
    function selectHub(hubKey){
      const selectEl=document.getElementById("hubSelect"); if(selectEl&&selectEl.value!==hubKey) selectEl.value=hubKey;
      const map={DAESO_STOP:"DAESO",MUGEUK_TERM:"MUGEUK",BOARD_JINCHEON:"JINCHEON",BOARD_GAMGOK_MUGEUK:"GAMGOK",BOARD_EUMSEONG_904:"EUMSEONG",BOARD_SEOUL_NAMBU:"HYEOKSIN",BOARD_SUWON_ICN:"MUGEUK"};
      if(map[hubKey]){mapState.selected=map[hubKey];selectedTopologyHubId=map[hubKey];renderInteractiveMap();renderGeoNodeDetail(map[hubKey]);}
      renderHubSchedule(hubKey); updateMapHud(getEffectiveNow());
    }

    function saveState() { try { localStorage.setItem(STORAGE_KEY, JSON.stringify(state)); } catch (e) {} }
    function getEffectiveNow() { return new Date(Date.now() + (Number(state.simOffsetMinutes) || 0) * 60000); }
    function timeToMinutes(hhmm) { const [h, m] = String(hhmm || "00:00").split(":").map(Number); return (Number(h) || 0) * 60 + (Number(m) || 0); }
    function formatMinutesToHHMM(totalMin) { const norm = ((Math.round(totalMin) % 1440) + 1440) % 1440; return `${String(Math.floor(norm / 60)).padStart(2, "0")}:${String(norm % 60).padStart(2, "0")}`; }
    function getPeakDelayMinutes(hhmm) { if (!state.settings.peakDelayAdvisor) return 0; const m = timeToMinutes(hhmm); return ((m >= 420 && m <= 540) || (m >= 1020 && m <= 1140)) ? 5 : 0; }
    function lerp(a, b, t) { return a + (b - a) * Math.max(0, Math.min(1, t)); }

    function getAnchorOffsetMinutes(bus) {
      const anc = state.countdownAnchor || "SEONGBON";
      if (anc === "SEONGBON") {
        if (bus.origin.includes("무극") && bus.stops.includes("성본")) return 12;
        if (bus.origin.includes("대소") && bus.stops.includes("성본")) return 7;
        return 0;
      }
      if (anc === "MUGEUK") return bus.origin.includes("대소") ? 25 : 0;
      if (anc === "DAESO") return bus.origin.includes("무극") ? 25 : 0;
      return 0;
    }

    function getEffectiveBusTimeStr(bus) {
      return formatMinutesToHHMM(timeToMinutes(bus.time) + getPeakDelayMinutes(bus.time) + getAnchorOffsetMinutes(bus));
    }

    function computeIntermediateEta(bus) {
      const baseMin = timeToMinutes(bus.time), pk = getPeakDelayMinutes(bus.time), out = [];
      if (bus.origin.includes("무극") && bus.stops.includes("성본")) out.push(`성본 ~${formatMinutesToHHMM(baseMin + 10 + pk)}–${formatMinutesToHHMM(baseMin + 15 + pk)}`);
      else if (bus.origin.includes("대소") && bus.stops.includes("성본")) out.push(`성본 ~${formatMinutesToHHMM(baseMin + 5 + pk)}–${formatMinutesToHHMM(baseMin + 10 + pk)}`);
      if (bus.origin.includes("진천") && bus.stops.includes("이월")) out.push(`이월 ~${formatMinutesToHHMM(baseMin + 20 + pk)}`);
      if (pk > 0) out.push(`Jam sibuk +${pk}m`);
      return out.join(" · ");
    }

    function getDeltaInfo(busTimeStr, effDate) {
      const curMin = effDate.getHours() * 60 + effDate.getMinutes() + effDate.getSeconds() / 60;
      const diff = Math.round(timeToMinutes(busTimeStr) - curMin);
      if (diff < 0) return { diff, status: "passed", label: `Lewat ${Math.abs(diff)}m` };
      if (diff === 0) return { diff, status: "now", label: "Sekarang" };
      if (diff <= 15) return { diff, status: "soon", label: `Dalam ${diff}m` };
      const h = Math.floor(diff / 60), m = diff % 60;
      return { diff, status: "upcoming", label: h > 0 ? `Dalam ${h}j ${m}m` : `Dalam ${m}m` };
    }

    function getBusPositionStageLabel(bus, effDate) {
      if (!bus) return "Menunggu jadwal";
      const d = getDeltaInfo(bus.time, effDate);
      const baseM = timeToMinutes(bus.time);
      const curM = effDate.getHours() * 60 + effDate.getMinutes() + effDate.getSeconds() / 60;
      const elapsed = curM - baseM;
      if (elapsed < 0) return `Menunggu berangkat ${bus.time} (${d.label})`;
      if (bus.origin.includes("무극") && bus.stops.includes("성본")) {
        if (elapsed <= 12) return `Berjalan 무극 → 성본 (${Math.floor(elapsed)}m dari ${bus.time})`;
        if (elapsed <= 22) return `Lewat 성본 (경유) · ~${Math.floor(elapsed)}m`;
        return `Menuju 대소 (${Math.floor(elapsed)}m dari ${bus.time})`;
      }
      if (bus.origin.includes("대소") && bus.stops.includes("성본")) {
        if (elapsed <= 7) return `Berjalan 대소 → 성본 (${Math.floor(elapsed)}m dari ${bus.time})`;
        if (elapsed <= 15) return `Lewat 성본 (경유) · ~${Math.floor(elapsed)}m`;
        return `Menuju 무극 (${Math.floor(elapsed)}m dari ${bus.time})`;
      }
      return `Berjalan (${formatRouteChain(bus.origin, bus.stops)})`;
    }

    function startBusSmoothLoop() {
      setInterval(() => {
        if (!document.getElementById("view-map")?.classList.contains("active")) return;
        const est = estimateBusOnMap(getEffectiveNow());
        const marker = document.getElementById("mapBusEstimate");
        if (est && marker) marker.setAttribute("transform", `translate(${est.x} ${est.y})`);
        const note = document.getElementById("mapLiveTrackNote");
        if (est && note) note.textContent = est.status + " · bukan GPS bus sebenarnya";
      }, 1000);
    }
    function updateScheduleBusMarker() {
      const est = estimateBusOnMap(getEffectiveNow());
      const marker = document.getElementById("mapBusEstimate");
      if (est && marker) marker.setAttribute("transform", `translate(${est.x} ${est.y})`);
    }

    function playBeep() {
      try {
        if (!audioCtx) audioCtx = new (window.AudioContext || window.webkitAudioContext)();
        const osc = audioCtx.createOscillator(), gain = audioCtx.createGain();
        osc.type = "sine"; osc.frequency.setValueAtTime(880, audioCtx.currentTime);
        gain.gain.setValueAtTime(0.14, audioCtx.currentTime);
        osc.connect(gain); gain.connect(audioCtx.destination);
        osc.start(); osc.stop(audioCtx.currentTime + 0.35);
      } catch (e) {}
    }

    function showToast(msg) {
      const banner = document.getElementById("toastBanner"), text = document.getElementById("toastText");
      if (!banner || !text) return;
      text.textContent = msg; banner.classList.add("show");
      clearTimeout(toastTimer); toastTimer = setTimeout(() => banner.classList.remove("show"), 6000);
    }
    function dismissToast() { document.getElementById("toastBanner")?.classList.remove("show"); }

    function setCountdownAnchor(anc, btnEl) {
      state.countdownAnchor = anc;
      document.querySelectorAll(".anchor-btn").forEach(b => b.classList.toggle("active", b.dataset.anchor === anc));
      const lbl = document.getElementById("anchorLabel");
      if (lbl) lbl.textContent = anc === "MUGEUK" ? "무극터미널" : (anc === "DAESO" ? "대소터미널" : "성본 (GS25)");
      saveState(); renderAll();
    }


    function toggleSaved(busId, ev) {
      if (ev) ev.stopPropagation();
      const idx = state.savedIds.indexOf(busId);
      if (idx >= 0) state.savedIds.splice(idx, 1); else state.savedIds.push(busId);
      saveState(); renderAll();
    }


    function toggleAlarm(busId) {
      if (state.alarms[busId]) { delete state.alarms[busId]; showToast("Alarm dimatikan."); }
      else {
        state.alarms[busId] = { leadMin: Number(state.settings.leadMinutes) || 10, fired: false };
        showToast(`Alarm aktif ${state.settings.leadMinutes} menit sebelum bus.`);
        if ("Notification" in window && Notification.permission === "default") Notification.requestPermission().catch(() => {});
      }
      saveState(); renderAll(true);
    }
    const listSignatures = new WeakMap();
    function busListSignature(buses, nextId, extra) {
      return [buses.map(b => b.id).join(","), nextId || "", state.savedIds.join(","), Object.keys(state.alarms).sort().join(","),
        state.countdownAnchor, state.settings.autoWeekendWarn, state.settings.peakDelayAdvisor, extra || ""].join("|");
    }
    function updateRowCountdown(row, effDate) {
      const bus = BUS_SCHEDULES.find(b => b.id === row.dataset.busId);
      if (!bus) return;
      const delta = getDeltaInfo(getEffectiveBusTimeStr(bus), effDate);
      const el = row.querySelector(".bus-delta");
      if (el) {
        el.textContent = delta.label;
        el.className = "bus-delta " + (delta.status === "passed" ? "delta-passed" : delta.status === "now" ? "delta-now" : delta.status === "soon" ? "delta-soon" : "");
      }
      row.classList.toggle("passed", delta.status === "passed");
      row.classList.toggle("soon", delta.status === "soon");
      row.classList.toggle("now", delta.status === "now");
      row.classList.toggle("alarm-armed", Boolean(state.alarms[bus.id]));
      const statusEl = row.querySelector(".bus-status-tag");
      if (statusEl) {
        const statusText = row.classList.contains("next-up") ? "Berikutnya"
          : delta.status === "passed" ? "Sudah lewat"
          : delta.status === "now" ? "Sekarang"
          : delta.status === "soon" ? "Segera"
          : state.alarms[bus.id] ? "Alarm aktif" : "Terjadwal";
        statusEl.textContent = statusText;
        statusEl.className = "bus-status-tag status-" + (row.classList.contains("next-up") ? "next" : delta.status);
      }
    }
    function updateVisibleCountdowns(effDate) {
      document.querySelectorAll(".bus-item[data-bus-id]").forEach(row => updateRowCountdown(row, effDate));
    }
    function renderBusList(container, buses, effDate, nextId, emptyText, extra) {
      if (!container) return;
      const sig = busListSignature(buses, nextId, extra);
      if (listSignatures.get(container) === sig && container.querySelectorAll(".bus-item").length === buses.length) {
        container.querySelectorAll(".bus-item").forEach(row => {
          row.classList.toggle("next-up", row.dataset.busId === nextId);
          updateRowCountdown(row, effDate);
        });
        return;
      }
      listSignatures.set(container, sig);
      container.innerHTML = "";
      if (!buses.length) { container.innerHTML = `<div class="empty-state">${emptyText}</div>`; return; }
      buses.forEach(bus => container.appendChild(createBusRow(bus, effDate, bus.id === nextId)));
    }
    function goTop() { window.scrollTo({ top: 0, behavior: matchMedia("(prefers-reduced-motion: reduce)").matches ? "auto" : "smooth" }); }
    function returnToCorridorTab() {
      closeRouteSheet(); closePocketGlance();
      state.simDrawerOpen = false;
      document.getElementById("simDrawer")?.classList.remove("open");
      switchTab("home", document.querySelector('.dock-item[data-tab="home"]'));
      goTop();
    }
    window.__androidBack = function() {
      if (document.getElementById("routeBottomSheet")?.classList.contains("open")) { closeRouteSheet(); return true; }
      if (document.getElementById("glanceOverlay")?.classList.contains("open")) { closePocketGlance(); return true; }
      if (state.simDrawerOpen) { toggleSimDrawer(); return true; }
      const active = document.querySelector(".view-section.active");
      if (active && active.id !== "view-home") { returnToCorridorTab(); return true; }
      return false;
    };
    addEventListener("scroll", () => {
      document.getElementById("topBtn")?.classList.toggle("show", scrollY > 650);
    }, { passive: true });

    function createBusRow(bus, effDate, isNextUp = false) {
      const effTimeStr = getEffectiveBusTimeStr(bus);
      const delta = getDeltaInfo(effTimeStr, effDate);
      const isSaved = state.savedIds.includes(bus.id);
      const day = effDate.getDay(), isWeekend = day === 0 || day === 6 || isHolidayDate(effDate);
      const row = document.createElement("div");
      row.className = ["bus-item", delta.status === "passed" ? "passed" : "", delta.status === "soon" ? "soon" : "", delta.status === "now" ? "now" : "", isNextUp ? "next-up" : "", state.alarms[bus.id] ? "alarm-armed" : ""].filter(Boolean).join(" ");
      row.dataset.busId = bus.id;
      row.onclick = () => openBusDetailSheet(bus.id);
      const deltaClass = delta.status === "passed" ? "delta-passed" : (delta.status === "now" ? "delta-now" : (delta.status === "soon" ? "delta-soon" : ""));
      const pkMin = getPeakDelayMinutes(bus.time), etaLine = computeIntermediateEta(bus);
      const weekendTag = isWeekend && state.settings.autoWeekendWarn
        ? (bus.weekendNo
            ? `<span class="tag-badge tag-weekend-no">Libur</span>`
            : `<span class="tag-badge" style="background:rgba(14,165,104,0.13);color:var(--accent-green);">Aktif</span>`)
        : "";
      const peakTag = pkMin > 0 ? `<span class="tag-badge tag-peak">+${pkMin}m</span>` : "";
      const ancTag = effTimeStr !== bus.time ? `<br><span class="bus-anchor-time">Tiba ${esc(anchorDisplayName())} ±${effTimeStr}</span>` : "";
      row.innerHTML = `
        <div class="bus-time-col"><span class="bus-badge-pill ${getBusBadgeClass(bus)}">${esc(bus.busNo || "버스")}</span><div class="bus-time">${bus.time}</div><div class="bus-delta ${deltaClass}">${delta.label}</div><span class="bus-status-tag status-${isNextUp ? "next" : delta.status}">${isNextUp ? "Berikutnya" : delta.status === "passed" ? "Sudah lewat" : delta.status === "now" ? "Sekarang" : delta.status === "soon" ? "Segera" : state.alarms[bus.id] ? "Alarm aktif" : "Terjadwal"}</span></div>
        <div class="bus-route-col"><div class="bus-route-main">${esc(formatRouteChain(bus.origin, bus.stops))}</div><div class="bus-route-sub">${esc(bus.note)}${ancTag}</div>${etaLine ? `<div class="tag-eta">${etaLine}</div>` : ""}</div>
        <div class="bus-right-col">${peakTag}${weekendTag}<button class="star-btn" title="Simpan ke favorit" onclick="toggleSaved('${bus.id}', event)">${isSaved ? SVG_ICONS.starFilled : SVG_ICONS.starOutline}</button></div>
      `;

      const shell = document.createElement("div");
      shell.className = "bus-swipe-shell";
      const bg = document.createElement("div");
      bg.className = "bus-swipe-bg";
      bg.innerHTML = `<span>Alarm</span><span>${SVG_ICONS.starFilled}<span>Favorit</span></span>`;
      shell.appendChild(bg);
      shell.appendChild(row);

      let startX = 0, startY = 0, curDx = 0, swiping = false, axisLocked = null;
      row.addEventListener("pointerdown", e => {
        if (e.target.closest("button")) return;
        startX = e.clientX;
        startY = e.clientY;
        curDx = 0;
        swiping = true;
        axisLocked = null;
        row.style.transition = "none";
      });
      row.addEventListener("pointermove", e => {
        if (!swiping) return;
        const dx = e.clientX - startX;
        const dy = e.clientY - startY;
        if (!axisLocked && (Math.abs(dx) > 8 || Math.abs(dy) > 8)) {
          axisLocked = Math.abs(dx) > Math.abs(dy) * 1.35 ? "x" : "y";
        }
        if (axisLocked !== "x") return;
        curDx = Math.max(-90, Math.min(90, dx));
        if (Math.abs(curDx) > 10) {
          shell.classList.add("is-swiping");
          row.style.transform = `translateX(${curDx}px)`;
        }
      });
      const finishSwipe = () => {
        if (!swiping) return;
        swiping = false;
        shell.classList.remove("is-swiping");
        row.style.transition = "transform 0.18s ease-out";
        row.style.transform = "translateX(0px)";
if (curDx > 52) {
          toggleAlarm(bus.id);
        } else if (curDx < -52) {
          toggleSaved(bus.id);
          showToast(state.savedIds.includes(bus.id) ? `Disimpan ke favorit: ${bus.time}` : `Dihapus dari favorit: ${bus.time}`);
        }
        curDx = 0;
      };
      row.addEventListener("pointerup", finishSwipe);
      row.addEventListener("pointercancel", finishSwipe);

      return shell;
    }

    function getCorridorBuses() {
      const list = BUS_SCHEDULES.filter(b =>
        b.board === "BOARD_DAESO_STOP" ||
        (b.board === "BOARD_JINCHEON" && (b.stops.includes("대소") || b.stops.includes("성본") || b.stops.includes("무극"))) ||
        (b.board === "BOARD_INTERCITY_LIST" && b.stops.includes("진천"))
      );
      let filtered = state.corridorDir === "ALL" ? list : list.filter(b => b.dir === state.corridorDir);
      if (activeCommutePreset === "TO_JINCHEON") {
        filtered = filtered.filter(b => b.origin.includes("진천") || b.stops.includes("진천") || b.stops.includes("광혜"));
      }
      if (pinRadarActive) {
        const dropVal = document.getElementById("pinDropStopSelect")?.value || "";
        if (dropVal) {
          filtered = filtered.filter(b => b.stops.includes(dropVal) || b.origin.includes(dropVal));
        }
      }
      const sorted = filtered.sort((a, b) => timeToMinutes(a.time) - timeToMinutes(b.time));
      if (quickBusMode === "SOON15") {
        const nowEff = new Date(getEffectiveNow().getTime() + routeScrubMinutes * 60000);
        return sorted.filter(b => {
          const df = getDeltaInfo(getEffectiveBusTimeStr(b), nowEff).diff;
          return df >= 0 && df <= 15;
        });
      }
      if (quickBusMode === "LASTBUS" && sorted.length > 0) {
        return sorted.slice(-4);
      }
      return sorted;
    }

    function updateLeaveByAndRecovery(buses, nextBus, effDate) {
      const lbEl = document.getElementById("leaveByBanner"), lbTxt = document.getElementById("leaveByText"), lbCd = document.getElementById("leaveByCountdown");
      if (lbEl && lbTxt && lbCd) {
        if (!nextBus) { lbEl.className = "leave-banner"; lbTxt.textContent = "Tidak ada bus koridor tersisa hari ini."; lbCd.textContent = "--"; }
        else {
          const effStr = getEffectiveBusTimeStr(nextBus);
          const walk = Number(state.settings.walkBuffer) || 0, pk = getPeakDelayMinutes(nextBus.time);
          const leaveAtMin = timeToMinutes(effStr) - walk;
          const curMin = effDate.getHours() * 60 + effDate.getMinutes() + effDate.getSeconds() / 60;
          const rem = Math.round(leaveAtMin - curMin), leaveStr = formatMinutesToHHMM(leaveAtMin);
          if (rem <= 0) { lbEl.className = "leave-banner urgent"; lbTxt.textContent = `Sudah mepet / keluar sekarang (${leaveStr}) untuk bus ${nextBus.time}`; lbCd.textContent = "0m"; }
          else if (rem <= 5) { lbEl.className = "leave-banner urgent"; lbTxt.textContent = `Keluar maksimal ${rem} menit lagi (${leaveStr}) · Bus ${nextBus.time}`; lbCd.textContent = `${rem}m`; }
          else { lbEl.className = "leave-banner good"; lbTxt.textContent = `Batas aman keluar: ${leaveStr} (jalan ${walk}m${pk ? ` + sibuk ${pk}m` : ""})`; lbCd.textContent = `${rem}m`; }
        }
      }
    }

    function updateSlide1NearestBus(nextBus, effDate, backupBus = null) {
      const bkRow = document.getElementById("slide1BackupRow");
      const bkTxt = document.getElementById("slide1BackupText");
      const bkBtn = document.getElementById("slide1BackupArmBtn");
      if (bkRow && bkTxt && bkBtn) {
        if (backupBus) {
          bkRow.style.display = "flex";
          bkTxt.textContent = `Cadangan: ${backupBus.time} · ${backupBus.busNo || "버스"} (${backupBus.origin}→${backupBus.stops})`;
          bkBtn.onclick = (e) => { e.stopPropagation(); toggleAlarm(backupBus.id); };
        } else bkRow.style.display = "none";
      }
      const ancBadge = document.getElementById("slide1AnchorBadge");
      const anc = state.countdownAnchor || "SEONGBON";
      if (ancBadge) ancBadge.textContent = anc === "MUGEUK" ? "Rute : 무극" : (anc === "DAESO" ? "Rute : 대소" : "Rute : 성본");
    }

    let showPassedAccordion = false;

    function togglePassedAccordion() {
      showPassedAccordion = !showPassedAccordion;
      renderHomeCorridor();
    }

    function formatRouteChain(origin, stops) {
      const o = String(origin || "").trim();
      let s = String(stops || "").trim();
      if (o && s.startsWith(o + "·")) s = s.slice(o.length + 1).trim();
      else if (o && s.startsWith(o + " ")) s = s.slice(o.length + 1).trim();
      return s ? `${o} → ${s}` : o;
    }

    function getBusBadgeClass(bus) {
      if (bus.category === "시외") return "badge-intercity";
      const no = String(bus.busNo || "");
      if (no.includes("500") || no.includes("3001") || no.includes("3002")) return "badge-corridor";
      return "badge-rural";
    }

    
    let routeScrubMinutes = 0;
    let pinRadarActive = false;
    let quickBusMode = "NONE"; // NONE | SOON15 | LASTBUS

    function onRouteScrubChange(val) {
      routeScrubMinutes = Number(val) || 0;
      renderHomeCorridor();
    }

    function resetRouteScrub() {
      routeScrubMinutes = 0;
      const sl = document.getElementById("routeScrubSlider");
      if (sl) sl.value = "0";
      renderHomeCorridor();
    }

    function onPinStopsChange() {
      const bEl = document.getElementById("pinBoardStopSelect");
      const dEl = document.getElementById("pinDropStopSelect");
      if (bEl && bEl.value) {
        const anc = bEl.value === "무극" ? "MUGEUK" : (bEl.value === "대소" ? "DAESO" : "SEONGBON");
        setCountdownAnchor(anc, document.querySelector(`.anchor-btn[data-anchor="${anc}"]`));
      }
      if (pinRadarActive) renderHomeCorridor();
      if (dEl && dEl.value) showToast(`Target turun disetel ke: ${dEl.value}`);
    }

    function togglePinRadarMode() {
      pinRadarActive = !pinRadarActive;
      const btn = document.getElementById("btnTogglePinRadar");
      if (btn) btn.classList.toggle("active", pinRadarActive);
      showToast(pinRadarActive ? "Radar Halte Saya aktif (difilter ke halte tujuan)" : "Radar Halte Saya nonaktif");
      renderHomeCorridor();
    }

    function toggleQuickBusMode(mode, btnEl) {
      if (quickBusMode === mode) {
        quickBusMode = "NONE";
        if (btnEl) btnEl.classList.remove("active");
      } else {
        quickBusMode = mode;
        document.querySelectorAll('[data-qmode]').forEach(b => b.classList.remove("active"));
        if (btnEl) btnEl.classList.add("active");
      }
      renderHomeCorridor();
    }

    function updateLiveSecondsBadge(nextBus, effDate) {
      const secEl = document.getElementById("liveSecTimer");
      const scrubLbl = document.getElementById("scrubPositionLabel");
      if (!secEl) return;

      if (!nextBus) {
        secEl.textContent = "--m --s";
        secEl.className = "live-sec-badge";
        return;
      }

      const effStr = getEffectiveBusTimeStr(nextBus);
      const targetMin = timeToMinutes(effStr);
      const curSecTotal = effDate.getHours() * 3600 + effDate.getMinutes() * 60 + effDate.getSeconds();
      const diffSec = Math.round(targetMin * 60 - curSecTotal);

      secEl.classList.remove("mepet", "kritis");
      if (diffSec <= 0) {
        secEl.textContent = "00m 00s";
        secEl.classList.add("kritis");
      } else {
        const mins = Math.floor(diffSec / 60);
        const secs = diffSec % 60;
        secEl.textContent = `${String(mins).padStart(2, "0")}m ${String(secs).padStart(2, "0")}s`;
        if (mins <= 5) secEl.classList.add("kritis");
        else if (mins <= 12) secEl.classList.add("mepet");
      }

      if (scrubLbl) {
        const shiftTxt = routeScrubMinutes === 0 ? "Real-time" : (routeScrubMinutes > 0 ? `+${routeScrubMinutes}m` : `${routeScrubMinutes}m`);
        scrubLbl.textContent = `Posisi Est. (${shiftTxt}): ${formatRouteChain(nextBus.origin, nextBus.stops)}`;
      }
    }

    let latestNextBusRef = null;
    let lastWidgetSig = "";
    // Teruskan bus berikutnya ke widget Android lewat jembatan native.
    // Hanya dikirim bila isinya berubah, bukan tiap detik.
    const PLACE_DISPLAY_NAMES = {
      "대소": "Daeso", "성본": "Seongbon", "무극": "Mugeuk", "진천": "Jincheon",
      "광혜원": "Gwanghyewon", "광혜": "Gwanghyewon", "음성": "Eumseong",
      "감곡": "Gamgok", "삼성": "Samseong", "생극": "Saenggeuk", "맹동": "Maengdong",
      "혁신": "Hyeoksin", "덕산": "Deoksan", "이월": "Iwol", "백곡": "Baekgok",
      "초평": "Chopyeong", "증평": "Jeungpyeong", "보천": "Bocheon", "청주": "Cheongju",
      "충주": "Chungju", "서울남부": "Seoul Nambu", "수원": "Suwon", "안산": "Ansan",
      "인천공항": "Incheon Airport"
    };
    function placeDisplayName(value) {
      const raw = String(value || "").trim();
      return PLACE_DISPLAY_NAMES[raw] || raw;
    }
    function anchorDisplayName() {
      const anc = state.countdownAnchor || "SEONGBON";
      return anc === "MUGEUK" ? "Mugeuk" : (anc === "DAESO" ? "Daeso" : "Seongbon");
    }
    function busWidgetTimes(bus, effDate) {
      const originName = placeDisplayName(bus.origin);
      const anchorName = anchorDisplayName();
      const departTime = bus.time;
      const arriveTime = getEffectiveBusTimeStr(bus);
      const mode = state.settings.widgetTimeMode === "anchor" ? "anchor" : "origin";
      const atMillis = (hhmm) => {
        const d = new Date(effDate);
        d.setHours(Number(hhmm.slice(0, 2)), Number(hhmm.slice(3, 5)), 0, 0);
        return d.getTime() - (Number(state.simOffsetMinutes) || 0) * 60000;
      };
      const departAt = atMillis(departTime);
      const arriveAt = atMillis(arriveTime);
      const primaryIsAnchor = mode === "anchor";
      return {
        mode, originName, anchorName, departTime, arriveTime, departAt, arriveAt,
        departLabel: `Berangkat ${originName}`,
        arriveLabel: `Tiba ${anchorName}`,
        primaryLabel: primaryIsAnchor ? `Tiba ${anchorName}` : `Berangkat ${originName}`,
        primaryTime: primaryIsAnchor ? `±${arriveTime}` : departTime,
        secondaryLabel: primaryIsAnchor ? `Berangkat ${originName}` : `Tiba ${anchorName}`,
        secondaryTime: primaryIsAnchor ? departTime : `±${arriveTime}`,
        countdownLabel: primaryIsAnchor ? `Menuju tiba ${anchorName}` : `Menuju berangkat ${originName}`,
        countdownAt: primaryIsAnchor ? arriveAt : departAt
      };
    }
    function widgetScenePayload(nextBus, effDate) {
      const w = window.BusWeather?.state?.() || {};
      let progress = 0, sceneFrom = "무극", sceneMid = "성본", sceneTo = "대소", sceneStatus = "Estimasi jadwal";
      if (nextBus) {
        const reverse = nextBus.origin.includes("대소");
        sceneFrom = reverse ? "대소" : "무극"; sceneTo = reverse ? "무극" : "대소";
        const depart = timeToMinutes(nextBus.time), arrive = depart + getAnchorOffsetMinutes(nextBus);
        const cur = effDate.getHours()*60 + effDate.getMinutes() + effDate.getSeconds()/60;
        progress = arrive > depart ? Math.max(0, Math.min(1, (cur-depart)/(arrive-depart))) : 0;
        sceneStatus = cur < depart ? `Menunggu berangkat ${nextBus.time}` : `Berjalan menuju ${anchorDisplayName()}`;
      }
      return {
        weatherCode:Number(w.code)||0, weatherIsDay:w.isDay==null?1:Number(w.isDay),
        weatherCloud:Number(w.cloud)||0, weatherRain:Number(w.rain)||0,
        weatherSnow:Number(w.snow)||0, weatherPrecip:Number(w.precip)||0,
        weatherTemp:w.temp==null?null:Number(w.temp), weatherLabel:String(w.label||"Eumseong"),
        weatherLive:Boolean(w.live), weatherAt:Number(w.at)||0,
        sceneProgress:progress, sceneFrom, sceneMid, sceneTo, sceneStatus
      };
    }
    function pushWidgetData(nextBus, effDate, upcomingList = [], force=false) {
      try {
        if (!window.AndroidBridge || !AndroidBridge.updateWidgetData) return;
        let payload;
        if (!nextBus) {
          payload = {
            hasData: true, empty: true, mode: state.settings.widgetTimeMode || "origin",
            route: "Tidak ada bus tersisa hari ini", busNo: "",
            originName: "", anchorName: anchorDisplayName(),
            departLabel: "Berangkat asal", departTime: "--:--",
            arriveLabel: `Tiba ${anchorDisplayName()}`, arriveTime: "±--:--",
            primaryLabel: "Jadwal hari ini", primaryTime: "Habis",
            secondaryLabel: "Bus berikutnya", secondaryTime: "Buka aplikasi",
            countdownLabel: "Tidak ada hitung mundur", countdownAt: 0,
            departAt: 0, arriveAt: 0, alarmText: "Alarm: tidak ada bus tersisa",
            upcoming: [], updatedAt: Date.now(), ...widgetScenePayload(null, effDate)
          };
        } else {
          const times = busWidgetTimes(nextBus, effDate);
          const alarm = state.alarms[nextBus.id];
          const upcoming = (upcomingList.length ? upcomingList : [nextBus]).slice(0, 3).map(bus => {
            const t = busWidgetTimes(bus, effDate);
            return {
              busNo: bus.busNo || "", route: formatRouteChain(bus.origin, bus.stops),
              departLabel: t.departLabel, departTime: t.departTime,
              arriveLabel: t.arriveLabel, arriveTime: `±${t.arriveTime}`,
              primaryLabel: t.primaryLabel, primaryTime: t.primaryTime,
              alarm: Boolean(state.alarms[bus.id])
            };
          });
          payload = Object.assign({
            hasData: true, empty: false,
            route: formatRouteChain(nextBus.origin, nextBus.stops),
            busNo: nextBus.busNo || "",
            alarmText: alarm
              ? `Alarm aktif ${Number(alarm.leadMin) || Number(state.settings.leadMinutes) || 10} menit sebelum bus`
              : "Alarm: tidak aktif untuk bus ini",
            upcoming, updatedAt: Date.now(), ...widgetScenePayload(nextBus, effDate)
          }, times);
        }
        const sigPayload = Object.assign({}, payload);
        delete sigPayload.updatedAt;
        const sig = JSON.stringify(sigPayload);
        if (!force && sig === lastWidgetSig) return;
        lastWidgetSig = sig;
        AndroidBridge.updateWidgetData(JSON.stringify(payload));
      } catch (e) {}
    }

    function updateBentoHero(nextBus, effDate, upcomingList = []) {
      latestNextBusRef = nextBus || null;
      const heroCard = document.getElementById("bentoHeroCard");
      const noEl = document.getElementById("bentoHeroBusNo");
      const tEl = document.getElementById("bentoHeroTime");
      const cdEl = document.getElementById("bentoHeroCountdown");
      const rtEl = document.getElementById("bentoHeroRoute");
      const sbEl = document.getElementById("bentoHeroSub");
      const fillEl = document.getElementById("bentoTrackFill");
      const ancBadge = document.getElementById("slide1AnchorBadge");
      const anc = state.countdownAnchor || "SEONGBON";
      if (ancBadge) ancBadge.textContent = anc === "MUGEUK" ? "무극" : (anc === "DAESO" ? "대소" : "성본");

      if (!tEl || !cdEl || !rtEl || !sbEl) return;

      pushWidgetData(nextBus, effDate, upcomingList);
      const departLabelEl = document.getElementById("heroDepartLabel");
      const departTimeEl = document.getElementById("heroDepartTime");
      const arriveLabelEl = document.getElementById("heroArriveLabel");
      const arriveTimeEl = document.getElementById("heroArriveTime");
      const alarmStatusEl = document.getElementById("heroAlarmStatus");
      if (!nextBus) {
        if (departLabelEl) departLabelEl.textContent = "Berangkat asal";
        if (departTimeEl) departTimeEl.textContent = "--:--";
        if (arriveLabelEl) arriveLabelEl.textContent = `Tiba ${anchorDisplayName()}`;
        if (arriveTimeEl) arriveTimeEl.textContent = "±--:--";
        if (alarmStatusEl) {
          alarmStatusEl.textContent = "Jadwal hari ini habis · cek bus besok di aplikasi";
          alarmStatusEl.className = "hero-alarm-status is-empty";
        }
        if (noEl) noEl.textContent = "SELESAI";
        tEl.textContent = "--:--";
        cdEl.textContent = "Habis";
        rtEl.textContent = "Tidak ada bus tersisa";
        sbEl.textContent = "Cek simulasi jam untuk besok";
        if (fillEl) fillEl.style.width = "100%";
        heroCard?.classList.remove("urgent-pulse");
        return;
      }

      const effStr = getEffectiveBusTimeStr(nextBus);
      const d = getDeltaInfo(effStr, effDate);
      const eta = computeIntermediateEta(nextBus);
      const times = busWidgetTimes(nextBus, effDate);
      if (departLabelEl) departLabelEl.textContent = times.departLabel;
      if (departTimeEl) departTimeEl.textContent = times.departTime;
      if (arriveLabelEl) arriveLabelEl.textContent = times.arriveLabel;
      if (arriveTimeEl) arriveTimeEl.textContent = `±${times.arriveTime}`;
      if (alarmStatusEl) {
        const alarm = state.alarms[nextBus.id];
        alarmStatusEl.textContent = alarm
          ? `Alarm aktif ${Number(alarm.leadMin) || Number(state.settings.leadMinutes) || 10} menit sebelum bus`
          : "Alarm belum aktif";
        alarmStatusEl.className = "hero-alarm-status" + (alarm ? " is-active" : "");
      }
      if (noEl) noEl.textContent = nextBus.busNo || "시내버스";
      tEl.textContent = nextBus.time;
      cdEl.textContent = (effStr !== nextBus.time) ? `${d.label} · tiba ${times.anchorName} ±${effStr}` : d.label;
      rtEl.textContent = `${formatRouteChain(nextBus.origin, nextBus.stops)}`;
      sbEl.textContent = eta ? `${eta} · Ketuk detail` : `${nextBus.note} · Ketuk detail`;

      if (heroCard) {
        heroCard.classList.toggle("urgent-pulse", d.diff >= 0 && d.diff <= 5);
      }
      if (fillEl) {
        const pct = Math.max(12, Math.min(95, 100 - Math.max(0, d.diff) * 1.4));
        fillEl.style.width = `${pct}%`;

      }
    }


    function openSelectedBusSheet() {
      if (!latestNextBusRef) return;
      openBusDetailSheet(latestNextBusRef.id);
    }

    function openBusDetailSheet(busId) {
      const bus = BUS_SCHEDULES.find(b => b.id === busId);
      if (!bus) return;
      const effDate = getEffectiveNow();
      const effStr = getEffectiveBusTimeStr(bus);
      const d = getDeltaInfo(effStr, effDate);
      const eta = computeIntermediateEta(bus);
      const isSaved = state.savedIds.includes(bus.id);

      const sheet = document.getElementById("routeBottomSheet");
      const titleEl = document.getElementById("sheetBusTitle");
      const badgeEl = document.getElementById("sheetBusBadge");
      const bodyEl = document.getElementById("sheetBusBody");
      if (!sheet || !titleEl || !badgeEl || !bodyEl) return;

      badgeEl.textContent = `${bus.category || "시내"} · ${d.label}`;
      titleEl.textContent = `${bus.time} · ${bus.busNo || "버스"}`;
      bodyEl.innerHTML = `
        <div style="padding:10px 12px;border-radius:16px;background:var(--chip-bg);margin-bottom:10px;">
          <div style="font-weight:800;margin-bottom:3px;">Jalur: ${esc(formatRouteChain(bus.origin, bus.stops))}</div>
          <div style="color:var(--text-muted);font-size:11.5px;">Catatan: ${esc(bus.note)}</div>
          ${eta ? `<div style="color:var(--accent-blue);font-weight:700;font-size:11.5px;margin-top:4px;">Estimasi titik antara: ${eta}</div>` : ""}
        </div>
        <div style="display:flex;gap:8px;">
          <button type="button" class="btn-primary" style="flex:1;justify-content:center;" onclick="toggleSaved('${bus.id}');closeRouteSheet();">${isSaved ? "Hapus dari Tersimpan" : "Simpan ke Tersimpan"}</button>
        </div>
      `;
      sheet.classList.add("open");
    }

    function closeRouteSheet() {
      document.getElementById("routeBottomSheet")?.classList.remove("open");
    }

    function renderHomeCorridor(effDate = getEffectiveNow()) {
      const container = document.getElementById("homeCorridorList");
      const accWrap = document.getElementById("passedAccordionWrap");
      const countBadge = document.getElementById("upcomingCountBadge");
      if (!container) return;

      const buses = getCorridorBuses();
      const passedList = buses.filter(b => getDeltaInfo(getEffectiveBusTimeStr(b), effDate).diff < 0);
      const upcomingList = buses.filter(b => getDeltaInfo(getEffectiveBusTimeStr(b), effDate).diff >= 0);
      const nextBus = upcomingList[0] || null;
      const backupBus = upcomingList[1] || null;

      const scrubbedDate = new Date(effDate.getTime() + routeScrubMinutes * 60000);
      updateSlide1NearestBus(nextBus, scrubbedDate, backupBus);
      updateBentoHero(nextBus, scrubbedDate, upcomingList);
      updateLiveSecondsBadge(nextBus, scrubbedDate);

      if (countBadge) countBadge.textContent = `${upcomingList.length} tersisa`;

      if (accWrap) {
        if (passedList.length > 0) {
          accWrap.innerHTML = `
            <button type="button" class="passed-accordion-btn" onclick="togglePassedAccordion()">
              <span>${showPassedAccordion ? "Sembunyikan" : "Tampilkan"} ${passedList.length} bus yang sudah lewat</span>
              <span>${showPassedAccordion ? "▲" : "▼"}</span>
            </button>
          `;
        } else {
          accWrap.innerHTML = "";
        }
      }

      const visibleBuses = (showPassedAccordion ? passedList : []).concat(upcomingList);
      renderBusList(container, visibleBuses, effDate, nextBus ? nextBus.id : null,
        "Tidak ada jadwal koridor tersisa untuk filter saat ini.", String(showPassedAccordion));

      updateLeaveByAndRecovery(buses, nextBus, effDate);
      updateMissedBusRecoveryBox(buses, nextBus, effDate);
    }

    function copyNextBusSummary() {
      const eff = getEffectiveNow(), nBus = getCorridorBuses().find(b => getDeltaInfo(getEffectiveBusTimeStr(b), eff).diff >= 0);
      if (!nBus) { showToast("Tidak ada bus koridor terdekat untuk disalin."); return; }
      const eta = computeIntermediateEta(nBus);
      const text = `[Bus Radar] ${nBus.time} (${nBus.origin} → ${nBus.stops}) · ${getDeltaInfo(getEffectiveBusTimeStr(nBus), eff).label}${eta ? " · " + eta : ""}`;
      if (navigator.clipboard && navigator.clipboard.writeText) navigator.clipboard.writeText(text).catch(() => {});
      showToast(`Disalin: ${nBus.time} (${nBus.origin} → ${nBus.stops})`);
    }

    function toggleWeekendFilterHint() {
      const dIdx = getEffectiveNow().getDay();
      showToast((dIdx === 0 || dIdx === 6) ? "Akhir pekan: periksa catatan '토,일,공휴일운행안함' pada rute antar-kota." : "Hari kerja: semua jadwal reguler beroperasi normal.");
    }
        function setCorridorDir(dir, btnEl) {
      state.corridorDir = dir;
      document.querySelectorAll(".seg-btn").forEach(b => b.classList.remove("active"));
      if (btnEl) btnEl.classList.add("active");
      saveState(); renderHomeCorridor();
    }

    function renderHubSchedule(hubKey = null, effDate = getEffectiveNow()) {
      const selectEl = document.getElementById("hubSelect"), listEl = document.getElementById("hubScheduleList"); if (!selectEl || !listEl) return;
      const val = hubKey || selectEl.value;
      const matched = BUS_SCHEDULES.filter(b => b.hub === val || b.board === val).sort((a, b) => timeToMinutes(a.time) - timeToMinutes(b.time));
      const nextBus = matched.find(b => getDeltaInfo(b.time, effDate).diff >= 0);
      renderBusList(listEl, matched, effDate, nextBus ? nextBus.id : null, "Jadwal tidak ditemukan untuk papan ini.", val);
    }
    
    
    let activeCommutePreset = "ALL";
    let activeGraphPathIds = ["SEONGBON", "DAESO", "GWANGHYEWON"];

    const TOPO_COORDS = {
      GAMGOK: [305, 28],
      SAENGGEUK: [265, 68],
      SAMSUNG: [175, 86],
      MUGEUK: [225, 118],
      SEONGBON: [190, 128],
      DAESO: [152, 134],
      GWANGHYEWON: [105, 114],
      BAEKGOK: [45, 148],
      IWOL: [92, 156],
      JINCHEON: [92, 198],
      DEOKSAN: [165, 166],
      MAENGDONG: [215, 162],
      HYEOKSIN: [210, 188],
      CHOPYEONG: [182, 214],
      JEUNGPYEONG: [222, 236],
      BOCHEON: [292, 194],
      EUMSEONG: [330, 152]
    };

    const TOPO_EDGES = [
      ["GAMGOK", "SAENGGEUK"],
      ["SAENGGEUK", "MUGEUK"],
      ["SAENGGEUK", "SAMSUNG"],
      ["SAMSUNG", "MUGEUK"],
      ["SAMSUNG", "DAESO"],
      ["SAMSUNG", "GWANGHYEWON"],
      ["MUGEUK", "SEONGBON"],
      ["SEONGBON", "DAESO"],
      ["DAESO", "GWANGHYEWON"],
      ["DAESO", "DEOKSAN"],
      ["GWANGHYEWON", "IWOL"],
      ["GWANGHYEWON", "BAEKGOK"],
      ["IWOL", "BAEKGOK"],
      ["IWOL", "JINCHEON"],
      ["IWOL", "DEOKSAN"],
      ["JINCHEON", "BAEKGOK"],
      ["JINCHEON", "DEOKSAN"],
      ["JINCHEON", "CHOPYEONG"],
      ["DEOKSAN", "HYEOKSIN"],
      ["DEOKSAN", "MAENGDONG"],
      ["MUGEUK", "MAENGDONG"],
      ["MAENGDONG", "HYEOKSIN"],
      ["MAENGDONG", "BOCHEON"],
      ["HYEOKSIN", "CHOPYEONG"],
      ["HYEOKSIN", "BOCHEON"],
      ["CHOPYEONG", "JEUNGPYEONG"],
      ["JEUNGPYEONG", "BOCHEON"],
      ["BOCHEON", "EUMSEONG"],
      ["MUGEUK", "EUMSEONG"]
    ];

    function applyCommutePreset(presetKey, btnEl) {
      activeCommutePreset = presetKey;
      document.querySelectorAll("#commutePresetBar .preset-chip").forEach(b => b.classList.toggle("active", b === btnEl));
      if (presetKey === "SHIFT_HOME") {
        setCountdownAnchor("SEONGBON", document.querySelector('.anchor-btn[data-anchor="SEONGBON"]'));
        state.corridorDir = "ALL";
      } else if (presetKey === "TO_DAESO") {
        state.corridorDir = "M2D";
      } else if (presetKey === "TO_MUGEUK") {
        state.corridorDir = "D2M";
      } else if (presetKey === "TO_JINCHEON") {
        state.corridorDir = "ALL";
      } else {
        state.corridorDir = "ALL";
      }
      document.querySelectorAll(".seg-btn").forEach(b => b.classList.toggle("active", b.dataset.dir === state.corridorDir));
      saveState();
      renderHomeCorridor();
    }

    function updateMissedBusRecoveryBox(buses, nextBus, effDate) {
      const box = document.getElementById("homeMissedRecoveryBox");
      if (!box) return;
      const recentlyPassed = [...buses].reverse().find(b => {
        const df = getDeltaInfo(getEffectiveBusTimeStr(b), effDate).diff;
        return df < 0 && df >= -18;
      });
      if (recentlyPassed && nextBus) {
        const passedAgo = Math.abs(getDeltaInfo(getEffectiveBusTimeStr(recentlyPassed), effDate).diff);
        const nextIn = getDeltaInfo(getEffectiveBusTimeStr(nextBus), effDate).diff;
        box.style.display = "block";
        box.innerHTML = `
          <div style="font-weight:800;color:var(--accent-amber);margin-bottom:2px;">Missed Bus Recovery · ${esc(recentlyPassed.busNo || "버스")} (${recentlyPassed.time}) lewat ${passedAgo}m lalu</div>
          <div style="color:var(--text-main);">Opsi tercepat berikutnya: <strong>${nextBus.time} (${esc(nextBus.busNo || "버스")})</strong> · ${esc(formatRouteChain(nextBus.origin, nextBus.stops))} (<strong>Dalam ${nextIn}m</strong>).</div>
        `;
      } else {
        box.style.display = "none";
      }
    }

    function initGraphRouteSelectors() {
      const fromSel = document.getElementById("graphFromSelect");
      const toSel = document.getElementById("graphToSelect");
      if (!fromSel || !toSel || fromSel.options.length > 0) return;
      BUS_NETWORK_TOPOLOGY.hubs.forEach(h => {
        const o1 = document.createElement("option");
        o1.value = h.id; o1.textContent = h.name;
        fromSel.appendChild(o1);
        const o2 = document.createElement("option");
        o2.value = h.id; o2.textContent = h.name;
        toSel.appendChild(o2);
      });
      fromSel.value = mapState.routeFrom;
      toSel.value = mapState.routeTo || "MUGEUK";
    }

    function computeShortestGraphRoute(fromSelectors=true) {
      initGraphRouteSelectors();
      const fromSel=document.getElementById("graphFromSelect"),toSel=document.getElementById("graphToSelect");
      if(fromSelectors){
        if(fromSel) mapState.routeFrom=fromSel.value;
        if(toSel) mapState.routeTo=toSel.value;
      }
      const route=mapState.routeTo?findShortestTopologyPath(mapState.routeFrom,mapState.routeTo):{path:[mapState.routeFrom],minutes:0};
      activeGraphPathIds=route.path;
      renderInteractiveMap();
      const resBox=document.getElementById("graphRouteResult"); if(!resBox) return;
      const names=route.path.map(geoShort),via=names.slice(1,-1);
      const direct=BUS_SCHEDULES.filter(b=>(b.origin.includes(names[0])||b.stops.includes(names[0]))&&(b.origin.includes(names[names.length-1])||b.stops.includes(names[names.length-1])))
        .sort((a,b)=>timeToMinutes(a.time)-timeToMinutes(b.time)).find(b=>getDeltaInfo(b.time,getEffectiveNow()).diff>=0);
      if(!mapState.routeTo){resBox.innerHTML=`<strong style="font-size:13px;color:var(--accent-blue);">Awal: ${names[0]} — ketuk simpul tujuan di peta.</strong>`;updateMapHud(getEffectiveNow());return;}
      resBox.innerHTML=`
        <div style="display:flex;align-items:center;justify-content:space-between;gap:8px;flex-wrap:wrap;">
          <strong style="font-size:13px;color:var(--accent-blue);">Rute terpendek: ${names.join(" → ")}</strong>
          <button type="button" onclick="renderRouteFromMapNodes()" class="btn-primary" style="min-height:44px;padding:8px 11px;font-size:11px;">Lihat Jadwal</button>
        </div>
        <div class="map-route-estimate">${via.length?`Transit/lewat: <strong>${via.join(" → ")}</strong>.`:"Terhubung langsung."}
        Estimasi perjalanan <strong>${route.minutes} menit</strong> dari bobot ruas koridor, belum termasuk menunggu bus dan berjalan ke halte.
        ${direct?`Bus langsung berikutnya ${direct.time} · ${esc(direct.busNo||"버스")} (${getDeltaInfo(direct.time,getEffectiveNow()).label}).`:"Tidak ada bus langsung tersisa; gunakan transit di simpul yang disorot."}</div>`;
      updateMapHud(getEffectiveNow());
    }

    let isGraphBodyCollapsed = false;
    function toggleRegionalGraphBody() {
      isGraphBodyCollapsed = !isGraphBodyCollapsed;
      const body = document.getElementById("regionalGraphBody");
      const btn = document.getElementById("btnToggleGraphBody");
      if (body) body.style.display = isGraphBodyCollapsed ? "none" : "block";
      if (btn) btn.textContent = isGraphBodyCollapsed ? "Buka Peta" : "Lipat";
    }
    function swapGraphNodes() {
      const fromSel=document.getElementById("graphFromSelect"),toSel=document.getElementById("graphToSelect");
      if(!fromSel||!toSel) return;
      [fromSel.value,toSel.value]=[toSel.value,fromSel.value];
      computeShortestGraphRoute(); showToast("Arah rute dibalik");
    }
    function onRegionalNodeTap(hubId){ onGeoNodeTap(hubId); }
    function renderRegionalTopoSvg(){ renderInteractiveMap(); }

    let selectedTopologyHubId = "DAESO";

    function selectTopologyHub(hubId) {
      selectedTopologyHubId=hubId; mapState.selected=hubId;
      renderInteractiveMap(); renderGeoNodeDetail(hubId); renderNetworkTopology(false); updateMapHud(getEffectiveNow());
    }

    function searchTopologyStop(keyword) {
      const searchBtn = document.querySelector('.dock-item[data-tab="search"]');
      switchTab("search", searchBtn);
      quickSearchKey(keyword);
      showToast("Menampilkan jadwal terkait: " + keyword);
    }

    function renderNetworkTopology(renderMap=true) {
      initGraphRouteSelectors();
      if(renderMap) renderInteractiveMap();
      const chipsEl = document.getElementById("networkHubChips");
      const detailEl = document.getElementById("networkHubDetail");
      const corrEl = document.getElementById("networkCorridorList");
      if (!chipsEl || !detailEl || !corrEl) return;

      chipsEl.innerHTML = BUS_NETWORK_TOPOLOGY.hubs.map(h => {
        const active = h.id === selectedTopologyHubId;
        const bg = active ? "var(--accent-blue)" : "var(--glass-bg-strong)";
        const fg = active ? "#ffffff" : "var(--text-main)";
        const bd = active ? "transparent" : "var(--line-subtle)";
        return `<button type="button" class="network-hub-chip${active ? " active" : ""}" title="${esc(h.name)}" aria-label="${esc(h.name)}" onclick="selectTopologyHub('${h.id}')" style="border-color:${bd};background:${bg};color:${fg};">${esc(h.name.split(" ")[0])}</button>`;
      }).join("");

      const activeHub = BUS_NETWORK_TOPOLOGY.hubs.find(h => h.id === selectedTopologyHubId) || BUS_NETWORK_TOPOLOGY.hubs[0];
      const connBadges = activeHub.connects.map(c =>
        `<button type="button" class="network-connect-btn" onclick="searchTopologyStop('${c}')">→ ${c}</button>`
      ).join(" ");

      detailEl.innerHTML = `
        <div class="network-detail-head">
          <strong class="network-detail-title">${activeHub.name} <span>(${activeHub.zone})</span></strong>
          <button type="button" onclick="searchTopologyStop('${activeHub.name.split(" ")[0]}')" class="btn-secondary network-search-btn">Cari Jadwal</button>
        </div>
        <div class="network-detail-desc">${activeHub.desc}</div>
        <div class="network-connect-row">
          <span class="network-connect-label">Terhubung ke:</span>
          ${connBadges}
        </div>
      `;

      corrEl.innerHTML = BUS_NETWORK_TOPOLOGY.corridors.map(c => `
        <div class="network-corridor-card">
          <div class="network-corridor-title">${c.code} · ${c.title}</div>
          <div class="network-corridor-stops">${esc(c.stops)}</div>
        </div>
      `).join("");
    }

    function renderTransitOptions(effDate = getEffectiveNow()) {
      const listEl = document.getElementById("transitResultList"); if (!listEl) return;
      const fromV = document.getElementById("transitFrom")?.value || "무극", toV = document.getElementById("transitTo")?.value || "청주";
      const curMin = effDate.getHours() * 60 + effDate.getMinutes();
      const direct = BUS_SCHEDULES.filter(b => (b.origin.includes(fromV) || b.stops.includes(fromV)) && (b.stops.includes(toV) || b.origin.includes(toV)) && timeToMinutes(b.time) >= curMin).sort((a, b) => timeToMinutes(a.time) - timeToMinutes(b.time));
      if (direct.length) { renderBusList(listEl, direct.slice(0, 4), effDate, null, "", fromV + ">" + toV); return; }
      listEl.innerHTML = ""; listSignatures.delete(listEl);
      const feeders = BUS_SCHEDULES.filter(b => (b.origin.includes(fromV) || b.stops.includes(fromV)) && (b.stops.includes("무극") || b.origin.includes("무극")) && timeToMinutes(b.time) >= curMin).sort((a, b) => timeToMinutes(a.time) - timeToMinutes(b.time));
      const onwards = BUS_SCHEDULES.filter(b => b.stops.includes(toV) && b.category === "시외").sort((a, b) => timeToMinutes(a.time) - timeToMinutes(b.time));
      if (!feeders.length || !onwards.length) { listEl.innerHTML = `<div class="empty-state">Tidak ada opsi koneksi tersisa untuk jam ini.</div>`; return; }
      const f1 = feeders[0], f1Min = timeToMinutes(f1.time) + 15, conn = onwards.find(o => timeToMinutes(o.time) >= f1Min + 5) || onwards[0], waitMin = Math.max(0, timeToMinutes(conn.time) - f1Min);
      const card = document.createElement("div"); card.className = "transit-card";
      card.innerHTML = `<strong>1) Feeder ${f1.time}</strong> (${esc(f1.origin)} → ${esc(f1.stops)}) · Tiba ~${formatMinutesToHHMM(f1Min)}<br><strong>2) Lanjutan ${conn.time}</strong> (${esc(conn.origin)} → ${esc(conn.stops)}) · Jeda ~${waitMin}m`;
      listEl.appendChild(card);
    }
    function renderSavedSection(effDate = getEffectiveNow()) {
      const savedContainer = document.getElementById("savedListContainer"), noteInput = document.getElementById("tripNoteInput");
      if (noteInput && noteInput.value !== (state.tripNote || "")) noteInput.value = state.tripNote || "";
      if (!savedContainer) return;
      const savedBuses = state.savedIds.map(id => BUS_SCHEDULES.find(b => b.id === id)).filter(Boolean);
      renderBusList(savedContainer, savedBuses, effDate, null, "Belum ada jadwal favorit.", "saved");
    }
    function saveTripNote(val) { state.tripNote = val; saveState(); }
    function renderSearchResults(effDate = getEffectiveNow()) {
      const listEl = document.getElementById("searchResultsList"); if (!listEl) return;
      const q = (document.getElementById("searchInput")?.value || "").trim().toLowerCase(), fromVal = document.getElementById("fromFilter")?.value || "ALL", afterStr = (document.getElementById("afterTimeFilter")?.value || "").trim();
      let afterMin = null;
      if (/^\d{1,2}:\d{2}$/.test(afterStr)) { const [h, m] = afterStr.split(":").map(Number); if (h >= 0 && h < 24 && m >= 0 && m < 60) afterMin = h * 60 + m; }
      const results = BUS_SCHEDULES.filter(b => {
        if (fromVal === "무극" && !b.origin.includes("무극") && !b.stops.includes("무극")) return false;
        if (fromVal === "대소" && !b.origin.includes("대소") && !b.stops.includes("대소")) return false;
        if (fromVal === "진천" && !b.origin.includes("진천") && !b.stops.includes("진천")) return false;
        if (fromVal === "시내" && b.category !== "시내") return false;
        if (fromVal === "시외" && b.category !== "시외") return false;
        if (afterMin !== null && timeToMinutes(b.time) < afterMin) return false;
        if (!q) return true;
        return `${b.time} ${b.busNo || ""} ${b.origin} ${b.stops} ${b.note} ${b.category}`.toLowerCase().includes(q);
      }).sort((a, b) => timeToMinutes(a.time) - timeToMinutes(b.time));
      renderBusList(listEl, results.slice(0, 50), effDate, null, "Tidak ada jadwal yang cocok.", q + "|" + fromVal + "|" + afterStr);
    }
    function quickSearchKey(k) { const inp = document.getElementById("searchInput"); if (inp) { inp.value = k; renderSearchResults(); } }
    function resetSearchFilters() {
      const inp = document.getElementById("searchInput");
      const fromEl = document.getElementById("fromFilter");
      const afterEl = document.getElementById("afterTimeFilter");
      if (inp) inp.value = "";
      if (fromEl) fromEl.value = "ALL";
      if (afterEl) afterEl.value = "";
      renderSearchResults();
    }
    function exportCustomSchedules() {
      const list = Array.isArray(state.customSchedules) ? state.customSchedules : [];
      if (!list.length) { showToast("Belum ada jadwal tambahan tersimpan."); return; }
      const lines = list.map(item => `${item.time} | ${item.origin} | ${item.stops} | ${item.note || "Jadwal Tambahan"}`);
      const text = lines.join("\n");
      if (navigator.clipboard && navigator.clipboard.writeText) navigator.clipboard.writeText(text).catch(() => {});
      showToast(`${list.length} jadwal tambahan disalin ke clipboard.`);
    }

    function importQuickSchedules() {
      const box = document.getElementById("quickImportBox"); if (!box) return;
      const lines = box.value.split("\n").map(l => l.trim()).filter(Boolean); let added = 0;
      lines.forEach((line, idx) => {
        const p = line.split("|").map(s => s.trim());
        if (p.length >= 3 && /^\d{1,2}:\d{2}$/.test(p[0])) {
          const [h, m] = p[0].split(":").map(Number);
          if (h >= 0 && h < 24 && m >= 0 && m < 60) {
            const newItem = { id: `custom-${Date.now()}-${idx}`, board: "BOARD_DAESO_STOP", hub: "DAESO_STOP", category: "시내", dir: p[1].includes("대소") ? "D2M" : "M2D", time: `${String(h).padStart(2, "0")}:${String(m).padStart(2, "0")}`, origin: p[1], stops: p[2], note: p[3] || "Jadwal Tambahan" };
            BUS_SCHEDULES.push(newItem); state.customSchedules.push(newItem); saveState(); added += 1;
          }
        }
      });
      if (added > 0) { box.value = ""; showToast(`${added} jadwal ditambahkan.`); renderAll(); } else showToast("Format: JAM | ASAL | TUJUAN | CATATAN");
    }
    function openPocketGlance() { document.getElementById("glanceOverlay")?.classList.add("open"); updatePocketGlance(getEffectiveNow()); }
    function closePocketGlance() { document.getElementById("glanceOverlay")?.classList.remove("open"); }
    function updatePocketGlance(effDate) {
      const ov = document.getElementById("glanceOverlay"); if (!ov || !ov.classList.contains("open")) return;
      const hh = String(effDate.getHours()).padStart(2, "0"), mm = String(effDate.getMinutes()).padStart(2, "0"), ss = String(effDate.getSeconds()).padStart(2, "0");
      const gClk = document.getElementById("glanceClock"), gDt = document.getElementById("glanceDate"), gBox = document.getElementById("glanceNextBox");
      if (gClk) gClk.textContent = `${hh}:${mm}:${ss}`;
      if (gDt) gDt.textContent = document.getElementById("liveDate")?.textContent || "";
      const nextBus = getCorridorBuses().find(b => getDeltaInfo(getEffectiveBusTimeStr(b), effDate).diff >= 0);
      if (gBox) {
        if (nextBus) {
          const d = getDeltaInfo(getEffectiveBusTimeStr(nextBus), effDate), eta = computeIntermediateEta(nextBus);
          gBox.innerHTML = `<div style="font-size:22px;font-weight:900;">${nextBus.time} · ${d.label}</div><div style="font-size:13px;font-weight:700;margin-top:4px;">${esc(formatRouteChain(nextBus.origin, nextBus.stops))}</div>${eta ? `<div class="tag-eta">${eta}</div>` : ""}`;
        } else gBox.textContent = "Tidak ada bus koridor tersisa.";
      }
    }
    function updateBadges() {
      const savedCount = state.savedIds.length;
      const savedBadge = document.getElementById("dockSavedBadge");
      if (savedBadge) { savedBadge.textContent = String(savedCount); savedBadge.style.display = savedCount > 0 ? "inline-flex" : "none"; }
    }
    function runAutomations(effDate) {
      if (!state.alarms || typeof state.alarms !== "object") state.alarms = {};
      let changed = false;
      Object.keys(state.alarms).forEach(id => {
        const alarm = state.alarms[id];
        const bus = BUS_SCHEDULES.find(b => b.id === id);
        if (!bus || !alarm) { delete state.alarms[id]; changed = true; return; }
        const diff = getDeltaInfo(getEffectiveBusTimeStr(bus), effDate).diff;
        const lead = Number(alarm.leadMin) || Number(state.settings.leadMinutes) || 10;
        if (!alarm.fired && diff <= lead && diff >= -2) {
          alarm.fired = true; changed = true;
          const msg = `Bus ${bus.busNo || ""} ${bus.time} (${bus.origin} → ${bus.stops}) dalam ${Math.max(0, diff)} menit`;
          showToast("" + msg);
          try { playBeep(); } catch (e) {}
          try { navigator.vibrate && navigator.vibrate([200, 100, 200]); } catch (e) {}
          try {
            if ("Notification" in window && Notification.permission === "granted") {
              new Notification("Eumseong Bus Radar", { body: msg });
            }
          } catch (e) {}
        }
        if (state.settings.autoCleanAlarm && diff < -30) { delete state.alarms[id]; changed = true; }
      });
      if (state.settings.autoArmNext) {
        const next = getCorridorBuses().find(b => getDeltaInfo(getEffectiveBusTimeStr(b), effDate).diff >= 0);
        if (next && !state.alarms[next.id]) {
          state.alarms[next.id] = { leadMin: Number(state.settings.leadMinutes) || 10, fired: false };
          changed = true;
        }
      }
      if (changed) saveState();
    }

    let lastListMinute = "";
    function tickClock(force = false) {
      try {
        const effDate = getEffectiveNow(); runAutomations(effDate);
        const hh = String(effDate.getHours()).padStart(2, "0"), mm = String(effDate.getMinutes()).padStart(2, "0"), ss = String(effDate.getSeconds()).padStart(2, "0");
        const clockEl = document.getElementById("liveClock"), dateEl = document.getElementById("liveDate"), dotEl = document.getElementById("clockDot"), dayPill = document.getElementById("dayStatusPill"), autoPill = document.getElementById("autoStatusPill");
        if (clockEl) clockEl.textContent = `${hh}:${mm}:${ss}`;
        const daysId = ["Minggu", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu"], daysKr = ["일", "월", "화", "수", "목", "금", "토"], dIdx = effDate.getDay();
        if (dateEl) dateEl.textContent = `${daysId[dIdx]} (${daysKr[dIdx]}) · ${String(effDate.getMonth() + 1).padStart(2, "0")}/${String(effDate.getDate()).padStart(2, "0")}`;
        if (dotEl) dotEl.classList.toggle("sim", (state.simOffsetMinutes || 0) !== 0);
        if (dayPill) {
          if (isHolidayDate(effDate)) { dayPill.textContent = "Hari Libur Korea · Cek Jadwal"; dayPill.className = "pill warn"; }
          else if (dIdx === 0 || dIdx === 6) { dayPill.textContent = "Akhir Pekan · Cek Libur"; dayPill.className = "pill warn"; }
          else { dayPill.textContent = "Hari Kerja"; dayPill.className = "pill"; }
        }
        const nextHdrPill = document.getElementById("hdrNextBusPill");
        if (nextHdrPill) { const nBus = getCorridorBuses().find(b => getDeltaInfo(getEffectiveBusTimeStr(b), effDate).diff >= 0); nextHdrPill.textContent = nBus ? `Next ${nBus.time} (${nBus.origin})` : "Habis"; }

        const minuteKey = effDate.toDateString() + " " + hh + ":" + mm + "|" + (state.simOffsetMinutes || 0);
        const listDue = force || minuteKey !== lastListMinute;
        if (listDue) {
          lastListMinute = minuteKey;
          renderHomeCorridor(effDate);
          if (mapState.mode === "ROUTE") renderRouteFromMapNodes(effDate); else renderHubSchedule(null, effDate);
          renderGeoNodeDetail(mapState.selected);
          renderSavedSection(effDate); renderSearchResults(effDate); renderTransitOptions(effDate);
        } else {
          updateVisibleCountdowns(effDate);
          const busesNow = getCorridorBuses();
          const nextNow = busesNow.find(b => getDeltaInfo(getEffectiveBusTimeStr(b), effDate).diff >= 0) || null;
          updateSlide1NearestBus(nextNow, effDate, busesNow[busesNow.indexOf(nextNow) + 1] || null);
          const nextIndex = busesNow.indexOf(nextNow);
          updateBentoHero(nextNow, effDate, nextIndex >= 0 ? busesNow.slice(nextIndex, nextIndex + 3) : []);
          updateLiveSecondsBadge(nextNow, effDate);
          updateLeaveByAndRecovery(busesNow, nextNow, effDate);
        }
        updateMapHud(effDate);
        updateScheduleBusMarker();
        updatePocketGlance(effDate); updateBadges();
        const autoPillEl = document.getElementById("autoStatusPill");
        if (autoPillEl) {
          const armed = Object.keys(state.alarms).length;
          autoPillEl.textContent = armed ? `Alarm ${armed} aktif` : "Alarm siap";
        }
      } catch (e) { console.error("Tick error:", e); }
    }

    function renderAll(force = true) { tickClock(force); }
    function switchTab(tabName, btnEl) {
      document.querySelectorAll(".view-section").forEach(sec => sec.classList.toggle("active", sec.id === `view-${tabName}`));
      document.querySelectorAll(".dock-item").forEach(btn => btn.classList.toggle("active", btn.dataset.tab === tabName));
      if(tabName==="map"){initMapGestures();computeShortestGraphRoute(false);renderGeoNodeDetail(mapState.selected);}
      renderAll();
    }
    function toggleSimDrawer() { state.simDrawerOpen = !state.simDrawerOpen; document.getElementById("simDrawer")?.classList.toggle("open", state.simDrawerOpen); saveState(); }
    function shiftSimMinutes(delta) { state.simOffsetMinutes = (state.simOffsetMinutes || 0) + delta; state.simSetDay = new Date().toDateString(); syncSliderWithSim(); saveState(); renderAll(); }
    function resetSimTime() { state.simOffsetMinutes = 0; syncSliderWithSim(); saveState(); renderAll(); }
    function setSimFromSlider(val) { const targetMin = Number(val), now = new Date(); state.simOffsetMinutes = targetMin - (now.getHours() * 60 + now.getMinutes()); state.simSetDay = now.toDateString(); const lbl = document.getElementById("simSliderLabel"); if (lbl) lbl.textContent = `Geser: ${formatMinutesToHHMM(targetMin)}`; saveState(); renderAll(); }
    function syncSliderWithSim() {
      if (isSliderDragging) return;
      const eff = getEffectiveNow(), mins = eff.getHours() * 60 + eff.getMinutes(), slider = document.getElementById("simSlider"), lbl = document.getElementById("simSliderLabel");
      if (slider) { slider.value = String(mins); slider.onpointerdown = () => { isSliderDragging = true; }; slider.onpointerup = () => { isSliderDragging = false; }; slider.onchange = () => { isSliderDragging = false; }; }
      if (lbl) lbl.textContent = `Geser: ${formatMinutesToHHMM(mins)}`;
    }
    function toggleTheme() { state.theme = state.theme === "dark" ? "light" : "dark"; applyTheme(); saveState(); }
    function applyTheme() { document.documentElement.setAttribute("data-theme", state.theme); const icon = document.getElementById("themeIcon"); if (icon) icon.innerHTML = state.theme === "dark" ? SVG_ICONS.sun : SVG_ICONS.moon; }
    function updateSettings() {
      const leadEl = document.getElementById("leadMinutesInput"), walkEl = document.getElementById("walkBufferInput"),
        autoArmEl = document.getElementById("autoArmNextToggle"), autoCleanEl = document.getElementById("autoCleanAlarmToggle"),
        autoWkndEl = document.getElementById("autoWeekendWarnToggle"), peakEl = document.getElementById("peakDelayToggle"),
        widgetModeEl = document.getElementById("widgetTimeModeSelect");
      if (leadEl) state.settings.leadMinutes = Math.max(1, Math.min(60, Number(leadEl.value) || 10));
      if (walkEl) state.settings.walkBuffer = Math.max(0, Math.min(45, Number(walkEl.value) || 5));
      if (autoArmEl) state.settings.autoArmNext = Boolean(autoArmEl.checked);
      if (autoCleanEl) state.settings.autoCleanAlarm = Boolean(autoCleanEl.checked);
      if (autoWkndEl) state.settings.autoWeekendWarn = Boolean(autoWkndEl.checked);
      if (peakEl) state.settings.peakDelayAdvisor = Boolean(peakEl.checked);
      if (widgetModeEl) state.settings.widgetTimeMode = widgetModeEl.value === "anchor" ? "anchor" : "origin";
      lastWidgetSig = "";
      saveState(); renderAll();
    }
    function hydrateUI() {
      applyTheme();
      document.getElementById("simDrawer")?.classList.toggle("open", Boolean(state.simDrawerOpen));
      syncSliderWithSim();
      document.querySelectorAll(".seg-btn").forEach(b => b.classList.toggle("active", b.dataset.dir === state.corridorDir));
      const anc = state.countdownAnchor || "SEONGBON";
      document.querySelectorAll(".anchor-btn").forEach(b => b.classList.toggle("active", b.dataset.anchor === anc));
      const ancLbl = document.getElementById("anchorLabel");
      if (ancLbl) ancLbl.textContent = anc === "MUGEUK" ? "무극터미널" : (anc === "DAESO" ? "대소터미널" : "성본 (GS25)");
      const leadEl = document.getElementById("leadMinutesInput"), walkEl = document.getElementById("walkBufferInput"), autoArmEl = document.getElementById("autoArmNextToggle"), autoCleanEl = document.getElementById("autoCleanAlarmToggle"), autoWkndEl = document.getElementById("autoWeekendWarnToggle"), peakEl = document.getElementById("peakDelayToggle"), widgetModeEl = document.getElementById("widgetTimeModeSelect"), noteInput = document.getElementById("tripNoteInput");
      if (leadEl) leadEl.value = String(state.settings.leadMinutes);
      if (walkEl) walkEl.value = String(state.settings.walkBuffer);
      if (autoArmEl) autoArmEl.checked = Boolean(state.settings.autoArmNext);
      if (autoCleanEl) autoCleanEl.checked = Boolean(state.settings.autoCleanAlarm);
      if (autoWkndEl) autoWkndEl.checked = Boolean(state.settings.autoWeekendWarn);
      if (peakEl) peakEl.checked = Boolean(state.settings.peakDelayAdvisor);
      if (widgetModeEl) widgetModeEl.value = state.settings.widgetTimeMode === "anchor" ? "anchor" : "origin";
      if (noteInput) noteInput.value = state.tripNote || "";
    }


    let sheetCooldownUntil = 0;
    const origOpenBusDetailSheet = openBusDetailSheet;
    openBusDetailSheet = function(busId) {
      if (Date.now() < sheetCooldownUntil) return;
      origOpenBusDetailSheet(busId);
    };
    const origCloseRouteSheet = closeRouteSheet;
    closeRouteSheet = function() {
      sheetCooldownUntil = Date.now() + 280;
      origCloseRouteSheet();
    };
    document.addEventListener("DOMContentLoaded", function() {
      document.getElementById("routeBottomSheet")?.classList.remove("open");
    });

    function handleBusOpenTarget(target) {
      const value = target || new URLSearchParams(location.search).get("open") || location.hash.replace("#","");
      if (value === "alarm" || value === "saved") switchTab("saved", document.querySelector('.dock-item[data-tab="saved"]'));
      else if (value === "map") switchTab("map", document.querySelector('.dock-item[data-tab="map"]'));
      else if (value === "refresh") { renderAll(true); window.BusWeather?.refresh(true); }
    }
    window.handleBusOpenTarget = handleBusOpenTarget;
    window.addEventListener("busweatherchange", () => { lastWidgetSig=""; if(latestNextBusRef) pushWidgetData(latestNextBusRef,getEffectiveNow(),[],true); });
    mountStaticIcons(); initGraphRouteSelectors(); computeShortestGraphRoute(false); renderNetworkTopology(false); renderGeoNodeDetail(mapState.selected); loadExternalSchedules(); initMapGestures(); startBusSmoothLoop(); handleBusOpenTarget();
    hydrateUI(); renderAll(); setInterval(tickClock, 1000);

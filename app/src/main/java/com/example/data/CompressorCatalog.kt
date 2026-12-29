package com.example.data

data class SpecRow(
    val label: String,
    val value: String,
    val detail: String = ""
)

data class SafetySpecRow(
    val parameter: String,
    val limitValue: String,
    val consequenceAndRule: String
)

data class ComponentPart(
    val id: String,
    val nameVi: String,
    val nameEn: String,
    val functionDesc: String,
    val inspectionNote: String
)

data class PrincipleStage(
    val stepNumber: Int,
    val titleVi: String,
    val titleEn: String,
    val pressureRange: String,
    val description: String
)

data class DiagnosticCase(
    val symptom: String,
    val cause: String,
    val action: String,
    val qaRef: String
)

data class ObservationTask(
    val id: String,
    val title: String,
    val instruction: String
)

data class QuizQuestion(
    val id: String,
    val equipmentId: String,
    val category: QuizCategory,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val qaRef: String
)

enum class QuizCategory(val labelVi: String) {
    ALL("Tất cả"),
    IDENTIFICATION("Nhận diện"),
    MOTOR_NAMEPLATE("Động cơ 11 kW"),
    STRUCTURE("Cấu tạo & Van"),
    PRINCIPLE_SOP("Nguyên lý & SOP"),
    DIAGNOSTICS("Sự cố & Tính toán");

    fun labelFor(equipmentId: String): String {
        if (equipmentId != CentrifugalPumpCatalog.EQUIPMENT_ID) return labelVi
        return when (this) {
            ALL -> "Tất cả"
            IDENTIFICATION -> "Nhận diện & Ký hiệu"
            MOTOR_NAMEPLATE -> "Động cơ & Nhãn máy"
            STRUCTURE -> "Cấu tạo & Làm kín"
            PRINCIPLE_SOP -> "Nguyên lý & Căn tâm"
            DIAGNOSTICS -> "NPSH & Sự cố"
        }
    }
}

data class EquipmentLibraryEntry(
    val id: String,
    val qrCode: String,
    val nameVi: String,
    val nameEn: String,
    val systemGroup: String,
    val shortSpecs: String,
    val isAvailable: Boolean
)

object CompressorCatalog {

    const val EQUIPMENT_ID = "yanmar_2t_mitsubishi_11kw"
    const val EQUIPMENT_QR_CODE = "MARINE-QR:YANMAR-2T-MITSUBISHI-11KW"
    const val EQUIPMENT_NAME_VI = "Máy nén khí chính piston 2 cấp"
    const val EQUIPMENT_NAME_EN = "Main Air Compressor (Yanmar 2T · Mitsubishi 11 kW)"
    const val LAB_LOCATION = "Phòng thực hành Buồng máy · Khoa Máy tàu biển"

    val equipmentLibrary: List<EquipmentLibraryEntry> = listOf(
        EquipmentLibraryEntry(
            id = EQUIPMENT_ID,
            qrCode = EQUIPMENT_QR_CODE,
            nameVi = "Máy nén khí chính piston 2 cấp (No.1 & No.2)",
            nameEn = "Main Air Compressor · Yanmar 2T / Mitsubishi 11 kW",
            systemGroup = "Hệ thống khí nén",
            shortSpecs = "11 kW · 6 Pole · 25–30 bar · 50/60 Hz · Làm mát nước",
            isAvailable = true
        ),
        EquipmentLibraryEntry(
            id = CentrifugalPumpCatalog.EQUIPMENT_ID,
            qrCode = CentrifugalPumpCatalog.EQUIPMENT_QR_CODE,
            nameVi = CentrifugalPumpCatalog.EQUIPMENT_NAME_VI,
            nameEn = "EBARA 5040FSJ · F102 Cutaway Model",
            systemGroup = "Bơm & Đường ống",
            shortSpecs = CentrifugalPumpCatalog.SHORT_SPECS,
            isAvailable = true
        ),
        EquipmentLibraryEntry(
            id = "main_diesel_engine",
            qrCode = "MARINE-QR:MAIN-DIESEL-ENGINE",
            nameVi = "Động cơ Diesel chính tàu thủy",
            nameEn = "Main Propulsion Diesel Engine",
            systemGroup = "Động lực chính",
            shortSpecs = "Đang biên soạn học liệu số & mô hình 3D",
            isAvailable = false
        ),
        EquipmentLibraryEntry(
            id = "fresh_water_generator",
            qrCode = "MARINE-QR:FRESH-WATER-GEN",
            nameVi = "Máy chưng cất nước ngọt chân không",
            nameEn = "Fresh Water Generator",
            systemGroup = "Hệ thống nước ngọt",
            shortSpecs = "Đang biên soạn học liệu số & mô hình 3D",
            isAvailable = false
        ),
        EquipmentLibraryEntry(
            id = "oily_water_separator",
            qrCode = "MARINE-QR:OWS-15PPM",
            nameVi = "Thiết bị phân ly dầu - nước đáy tàu",
            nameEn = "Oily Water Separator (OWS)",
            systemGroup = "Bảo vệ môi trường",
            shortSpecs = "Đang biên soạn học liệu số & mô hình 3D",
            isAvailable = false
        ),
        EquipmentLibraryEntry(
            id = "fuel_oil_purifier",
            qrCode = "MARINE-QR:FUEL-PURIFIER",
            nameVi = "Máy lọc dầu ly tâm",
            nameEn = "Fuel & Lube Oil Purifier",
            systemGroup = "Hệ thống nhiên liệu & dầu nhờn",
            shortSpecs = "Đang biên soạn học liệu số & mô hình 3D",
            isAvailable = false
        ),
        EquipmentLibraryEntry(
            id = "heat_exchanger",
            qrCode = "MARINE-QR:HEAT-EXCHANGER",
            nameVi = "Bộ trao đổi nhiệt dạng tấm / ống chùm",
            nameEn = "Marine Heat Exchanger",
            systemGroup = "Trao đổi nhiệt",
            shortSpecs = "Đang biên soạn học liệu số & mô hình 3D",
            isAvailable = false
        ),
        EquipmentLibraryEntry(
            id = "auxiliary_boiler",
            qrCode = "MARINE-QR:AUX-BOILER",
            nameVi = "Nồi hơi phụ tàu thủy",
            nameEn = "Auxiliary Marine Boiler",
            systemGroup = "Hệ thống hơi",
            shortSpecs = "Đang biên soạn học liệu số & mô hình 3D",
            isAvailable = false
        )
    )

    fun questionsForEquipment(equipmentId: String): List<QuizQuestion> =
        (practiceQuestions + CompressorExtraQuizBank.additionalQuestions + CentrifugalPumpQuizBank.questions)
            .filter { it.equipmentId == equipmentId }

    fun localizedContent(isEnglish: Boolean): LocalizedCompressorContent =
        if (isEnglish) {
            LocalizedCompressorContent(
                isEnglish = true,
                titleMain = CompressorEnglishCatalog.EQUIPMENT_NAME_EN_SHORT,
                titleSecondary = CompressorEnglishCatalog.EQUIPMENT_SUBTITLE_EN,
                summaryOverview = CompressorEnglishCatalog.summaryOverviewEn,
                generalSpecs = CompressorEnglishCatalog.generalSpecsEn,
                motorSpecsCommon = CompressorEnglishCatalog.motorSpecsCommonEn,
                motor50HzSpecs = CompressorEnglishCatalog.motor50HzSpecsEn,
                motor60HzSpecs = CompressorEnglishCatalog.motor60HzSpecsEn,
                safetyParameters = CompressorEnglishCatalog.safetyParametersEn,
                safetyOperatingPrinciples = CompressorEnglishCatalog.safetyOperatingPrinciplesEn,
                principleStages = CompressorEnglishCatalog.principleStagesEn,
                componentParts = CompressorEnglishCatalog.componentPartsEn,
                preStartSopSteps = CompressorEnglishCatalog.preStartSopStepsEn,
                manualStopSopSteps = CompressorEnglishCatalog.manualStopSopStepsEn,
                diagnosticCases = CompressorEnglishCatalog.diagnosticCasesEn,
                observationTasks = CompressorEnglishCatalog.observationTasksEn,
                hotspotTitles = CompressorEnglishCatalog.hotspotTitlesEn,
                hotspotDescriptions = CompressorEnglishCatalog.hotspotDescriptionsEn
            )
        } else {
            LocalizedCompressorContent(
                isEnglish = false,
                titleMain = EQUIPMENT_NAME_VI,
                titleSecondary = EQUIPMENT_NAME_EN,
                summaryOverview = summaryOverview,
                generalSpecs = generalSpecs,
                motorSpecsCommon = motorSpecsCommon,
                motor50HzSpecs = motor50HzSpecs,
                motor60HzSpecs = motor60HzSpecs,
                safetyParameters = safetyParameters,
                safetyOperatingPrinciples = safetyOperatingPrinciples,
                principleStages = principleStages,
                componentParts = componentParts,
                preStartSopSteps = preStartSopSteps,
                manualStopSopSteps = manualStopSopSteps,
                diagnosticCases = diagnosticCases,
                observationTasks = observationTasks,
                hotspotTitles = CompressorEnglishCatalog.hotspotTitlesVi,
                hotspotDescriptions = CompressorEnglishCatalog.hotspotDescriptionsVi
            )
        }

    val summaryOverview =
        "Cụm hệ thống gồm 02 tổ máy nén khí chính đặt song song: No.2 Air Compressor (bên trái, gần bàn điều khiển trung tâm) và No.1 Air Compressor (bên phải). " +
            "Đầu nén piston 2 cấp YANMAR (ký hiệu đúc nổi 2T, làm mát tuần hoàn bằng nước) dẫn động trực tiếp đồng trục 1:1 qua khớp nối bởi động cơ điện không đồng bộ 3 pha " +
            "Mitsubishi Electric SUPER LINE kiểu SB-I công suất 11 kW, lắp trên khung đế thép chung (Common Baseplate) bắt chặt xuống sàn buồng máy."

    val voiceScriptVi =
        "Xin chào bạn đến với điểm học tập số Máy nén khí chính tàu thủy Yanmar 2T, dẫn động bởi động cơ điện Mitsubishi 11 kilôoát. " +
            "Đây là máy nén khí thể tích kiểu piston hai cấp nén, tác dụng đơn, làm mát tuần hoàn bằng nước. " +
            "Nhiệm vụ chính của máy là nén không khí từ áp suất khí quyển lên áp suất cao từ 25 đến 30 bar nạp vào hai chai gió chính, " +
            "dùng để khởi động động cơ Diesel chính, máy phát điện Diesel và cấp khí điều khiển 6 đến 8 bar cho buồng máy. " +
            "Chu trình làm việc gồm bốn bước: Cấp áp thấp hút khí trời nén lên 3 đến 4 bar; qua bình sinh hàn trung gian để làm mát và tách hơi nước; " +
            "tiếp tục vào cấp áp cao nén lên 25 đến 30 bar; cuối cùng qua sinh hàn sau và bầu phân ly dầu nước Yanmar rồi qua van chặn đầu đẩy vào bình chứa khí nén. " +
            "Trước khi khởi động, bắt buộc kiểm tra mức dầu các-te, mở hoàn toàn hai van nước làm mát tay quay màu đỏ, mở van chặn đầu đẩy và mở van xả tải để khởi động không tải."

    val voiceScriptEn =
        "Welcome to the digital learning station for the Yanmar 2T Two-Stage Reciprocating Main Air Compressor, " +
            "directly coupled to a Mitsubishi Electric SUPER LINE SB-I 11 kilowatt three-phase induction motor. " +
            "Its primary duty on board is compressing ambient air up to 25 to 30 bar into the main air receivers for main and auxiliary engine starting, " +
            "as well as supplying 6 to 8 bar control and service air. " +
            "Air is compressed in the Low-Pressure stage to 3 to 4 bar, cooled in the water-cooled intercooler, " +
            "compressed in the High-Pressure stage to 25 to 30 bar, and passed through the aftercooler and oil-water separator before delivery. " +
            "Always verify crankcase oil level, open both red cooling water valves, open the main discharge stop valve, and open drain unloader valves before starting."

    val generalSpecs = listOf(
        SpecRow("Tên thiết bị", "Máy nén khí chính (Main Air Compressor)", "Gồm 2 tổ máy No.1 (phải) & No.2 (trái) theo quy phạm SOLAS"),
        SpecRow("Nhiệm vụ chính", "Nạp khí cao áp khởi động & khí điều khiển", "Khởi động máy chính, máy phát Diesel, cấp khí điều khiển & còi tàu"),
        SpecRow("Đầu nén khí", "YANMAR · Dòng 2T (2-Stage)", "Piston chuyển động tịnh tiến thẳng đứng, tác dụng đơn, làm mát nước"),
        SpecRow("Áp suất cấp 1 (LP)", "3 – 4 bar (0.3 – 0.4 MPa)", "Hồ sơ thực hành ghi nhận khoảng 3 – 6 bar tùy chế độ tải"),
        SpecRow("Áp suất cấp 2 (HP)", "25 – 30 bar (2.5 – 3.0 MPa)", "Nạp vào 2 bình chứa khí nén chính (Main Air Reservoirs)"),
        SpecRow("Tỷ số nén mỗi cấp", "≈ 4 đến 5.5 lần (√30 ≈ 5.48)", "Phân bổ đồng đều giúp giảm nhiệt độ cuối kỳ nén"),
        SpecRow("Khí điều khiển & Dịch vụ", "6 – 8 bar (qua van giảm áp)", "Cấp cho tự động hóa buồng máy, còi tàu, công cụ khí nén"),
        SpecRow("Truyền động", "Khớp nối trực tiếp 1:1 (Direct Coupling)", "Lắp đồng tâm trên khung đế thép chung (Common Baseplate)"),
        SpecRow("Hệ thống bôi trơn", "Bơm dầu + Vung té dầu (Splash)", "Dẫn qua ống đồng đến ổ đỡ chính và bôi trơn thành xi lanh"),
        SpecRow("Màu sơn nhận diện", "Xanh lá công nghiệp (Marine Green)", "Đường ống góp khí nén đỉnh màu trắng/xám sáng; 2 chai gió màu trắng")
    )

    val motorSpecsCommon = listOf(
        SpecRow("Nhà sản xuất", "MITSUBISHI ELECTRIC CORP. JAPAN", "Nắp hộp đấu dây dập nổi logo cánh quạt/bông hoa đặc trưng"),
        SpecRow("Dòng / Kiểu máy", "SUPER LINE · Model SB-I", "Động cơ KĐB 3 pha rotor lồng sóc, vỏ gang khía tản nhiệt làm mát quạt ngoài"),
        SpecRow("Công suất danh định", "11 kW (≈ 14.75 HP)", "1 HP = 0.746 kW · Chế độ làm việc dài hạn liên tục CONT (S1)"),
        SpecRow("Số cực / Số pha", "6 Pole (p = 3 đôi cực) · 3 Phase", "Tốc độ từ trường đồng bộ: 1000 RPM (50Hz) / 1200 RPM (60Hz)"),
        SpecRow("Khung vỏ (Frame)", "180M · Mã đúc gang G123", "Tâm trục cao 180 mm, chiều dài thân trung bình M"),
        SpecRow("Cấp cách điện & Môi trường", "INS CLASS E (tối đa 120°C) · AMB 40°C", "Chuẩn buồng máy tàu thủy vùng nhiệt đới"),
        SpecRow("Vòng bi đầu tải (DE)", "6309ZZ (Ø trong 45 mm)", "Đường kính ngoài 100 mm, dày 25 mm, nắp chắn thép 2 mặt giữ mỡ"),
        SpecRow("Vòng bi đầu quạt (NDE)", "6308ZZ (Ø trong 40 mm) / HS KT 6306ZZ", "Biển động cơ ghi 6308ZZ (Ø90×23 mm); hồ sơ KT ghi 6306ZZ — đối chiếu thực tế khi thay"),
        SpecRow("Năm SX & Mã số", "DATE 2007 · Serial 03698", "Part Number: 891973-02 · Chỉ số JIC C: 4210/4004 · JP: 2.2 · JC: 0")
    )

    val motor50HzSpecs = listOf(
        SpecRow("Tần số lưới điện", "50 Hz", "Tiêu chuẩn công nghiệp / điện bờ"),
        SpecRow("Điện áp định mức", "380 V (3 pha AC)", "Nguồn xoay chiều 3 pha"),
        SpecRow("Dòng điện định mức", "22 A", "Không được vượt quá 22 A khi chạy ổn định"),
        SpecRow("Tốc độ quay thực tế", "900 RPM (vòng/phút)", "Trượt (Slip) 100 RPM so với tốc độ đồng bộ 1000 RPM")
    )

    val motor60HzSpecs = listOf(
        SpecRow("Tần số lưới điện", "60 Hz", "Tiêu chuẩn lưới điện tàu thủy phổ biến"),
        SpecRow("Điện áp định mức", "440 V (3 pha AC)", "Nguồn xoay chiều 3 pha"),
        SpecRow("Dòng điện định mức", "19 A", "Dòng giảm từ 22A xuống 19A khi U tăng lên 440V với cùng P = 11 kW"),
        SpecRow("Tốc độ quay thực tế", "1100 RPM (vòng/phút)", "Lưu lượng khí nạp tăng ~20–22% so với 50 Hz")
    )

    val safetyParameters = listOf(
        SafetySpecRow(
            parameter = "Áp suất khí nén giới hạn (Cấp 1 / Cấp 2)",
            limitValue = "LP: 3–4 bar · HP: 25–30 bar",
            consequenceAndRule = "Van an toàn (Relief/Safety Valves) gắn trên nắp xi lanh và đường ống sẽ xả khi quá áp; không đóng van chặn đầu đẩy khi máy đang chạy."
        ),
        SafetySpecRow(
            parameter = "Dòng điện làm việc tối đa (Ampe kế)",
            limitValue = "≤ 22 A (380V/50Hz) · ≤ 19 A (440V/60Hz)",
            consequenceAndRule = "Vượt dòng sẽ nhảy rơ-le nhiệt bảo vệ động cơ (thường do khởi động có tải, mất pha hoặc bó kẹt cơ khí)."
        ),
        SafetySpecRow(
            parameter = "Nhiệt độ cuộn dây & Nhiệt độ bốc cháy dầu",
            limitValue = "Stato ≤ 120°C (Class E) · Môi trường ≤ 40°C · Điểm cháy dầu ~200°C",
            consequenceAndRule = "Nếu nén 1 cấp lên 30 bar hoặc mất nước làm mát, nhiệt độ khí vượt >400°C gây cháy nổ dầu bôi trơn trong đường ống."
        ),
        SafetySpecRow(
            parameter = "Ngưỡng tự động Rơ-le áp suất (Chế độ AUTO)",
            limitValue = "Khởi động: 20–24 bar · Ngắt dừng: 30 bar",
            consequenceAndRule = "Máy chính (Lead) chạy trước ở ~24 bar; máy dự phòng (Lag) chạy bổ sung ở ~20 bar khi điều động nhiều; tự ngắt ở 30 bar."
        ),
        SafetySpecRow(
            parameter = "Dự phòng an toàn hàng hải (SOLAS & Đăng kiểm)",
            limitValue = "Tối thiểu 02 tổ máy (No.1 & No.2)",
            consequenceAndRule = "Đảm bảo 1 máy chạy chính (Duty) + 1 máy dự phòng (Standby), hoặc chạy song song nạp nhanh khi tàu điều động ra vào cảng."
        ),
        SafetySpecRow(
            parameter = "An toàn cơ khí & Điện nguồn",
            limitValue = "Tốc độ khớp nối 900–1100 RPM · Cáp bọc ống mềm",
            consequenceAndRule = "Luôn lắp kín hộp bảo vệ khớp nối thép xanh (Coupling Guard) và luồn cáp nguồn trong ống mềm chống dầu mỡ, rung động."
        )
    )

    val safetyOperatingPrinciples = listOf(
        "Nguyên tắc 1 – Khởi động không tải (Unloaded Start): Bắt buộc mở van xả đọng/xả tải trước khi bấm START để xả hết nước/dầu đọng chống thủy kích và giảm mô-men cản, tránh vọt dòng khởi động động cơ 11 kW.",
        "Nguyên tắc 2 – Thông đường đẩy trước khi chạy: Bắt buộc mở hoàn toàn van chặn khí đẩy chính (vô lăng xanh OPEN) và van nạp chai gió. Máy nén piston đẩy cưỡng bức theo thể tích; nếu đóng van đẩy, áp suất tăng vọt tức thời gây nổ đường ống hoặc vỡ nắp xi lanh.",
        "Nguyên tắc 3 – Duy trì nước làm mát trước và sau khi chạy: Mở hoàn toàn 2 van nước đỏ trước khi khởi động. Khi dừng máy (Manual Stop), KHÔNG được đóng 2 van nước đỏ ngay mà phải đợi máy nguội để tránh nước sôi cục bộ gây đóng cặn đá vôi (Scaling) và biến dạng nhiệt nắp máy.",
        "Nguyên tắc 4 – Kiểm tra dầu bôi trơn & chiều quay 3 pha: Luôn kiểm tra mắt thăm dầu các-te trước khi chạy (đủ mức, không nhũ hóa trắng đục). Khi mới đấu nối điện 3 pha, phải kiểm tra đúng chiều quay của quạt làm mát/bánh đà theo mũi tên đúc trên thân máy.",
        "Nguyên tắc 5 – Xả đọng định kỳ & Vệ sinh van: Khi máy chạy liên tục ở chế độ tay, cứ 15–30 phút hé mở nhẹ van xả đọng vài giây để xả nước ngưng/dầu tích tụ trong bầu phân ly. Định kỳ tháo vệ sinh muội than ở lá van hút/xả và bầu lọc gió."
    )

    val principleStages = listOf(
        PrincipleStage(
            stepNumber = 1,
            titleVi = "Cấp 1: Nén áp thấp (LP)",
            titleEn = "Stage 1: Low-Pressure Compression",
            pressureRange = "1 bar → 3 – 4 bar",
            description = "Piston cấp áp thấp đi xuống tạo độ chân không, lá van hút tự động mở đưa khí trời qua bầu lọc gió vào xi lanh. Khi piston đi lên, khí được nén lên áp suất trung gian 3–4 bar (hồ sơ thực hành 4–6 bar) và đẩy ra qua van đẩy cấp 1."
        ),
        PrincipleStage(
            stepNumber = 2,
            titleVi = "Sinh hàn trung gian (Intercooler)",
            titleEn = "Intercooling & Moisture Condensation",
            pressureRange = "3 – 4 bar (Hạ nhiệt)",
            description = "Khí nóng sau cấp 1 đi qua ống sinh hàn làm mát bằng nước tuần hoàn để hạ nhiệt độ về gần môi trường. Giúp giảm công nén cấp 2, bảo vệ dầu bôi trơn không bị cháy (~200°C) và ngưng tụ hơi ẩm."
        ),
        PrincipleStage(
            stepNumber = 3,
            titleVi = "Cấp 2: Nén áp cao (HP)",
            titleEn = "Stage 2: High-Pressure Compression",
            pressureRange = "3 – 4 bar → 25 – 30 bar",
            description = "Khí trung gian đã làm mát được hút vào xi lanh cấp 2 (đường kính nhỏ hơn) và nén tiếp lên áp suất định mức 25–30 bar (2.5–3.0 MPa). Tỷ số nén mỗi cấp tối ưu ≈ √30 ≈ 5.48 lần."
        ),
        PrincipleStage(
            stepNumber = 4,
            titleVi = "Sinh hàn sau & Bầu phân ly YANMAR",
            titleEn = "Aftercooler, Oil-Water Separator & Delivery",
            pressureRange = "25 – 30 bar → Chai gió chính",
            description = "Khí cao áp đi qua sinh hàn sau để hạ nhiệt và vào bầu phân ly dầu - nước YANMAR tách triệt để nước ngưng cùng bụi dầu, sau đó qua van chặn đầu đẩy (OPEN) và van một chiều (Non-return valve) nạp vào 2 chai gió chính."
        )
    )

    val componentParts = listOf(
        ComponentPart(
            id = "crankcase",
            nameVi = "Các-te & Nắp mặt trước (Bôi trơn)",
            nameEn = "Crankcase & Front Cover",
            functionDesc = "Chứa trục khuỷu, thanh truyền, ổ đỡ và dầu bôi trơn. Nắp trước tích hợp bơm dầu bôi trơn, mắt kiểm tra dầu và ống đồng dẫn dầu kết hợp vung té dầu (Splash lubrication) bôi trơn thành xi lanh và chốt piston.",
            inspectionNote = "Kiểm tra mắt thăm dầu đủ vạch và không bị nhũ hóa trắng đục trước khi chạy."
        ),
        ComponentPart(
            id = "cylinder_block_head",
            nameVi = "Khối xi lanh 2T & Nắp xi lanh (Van lá tự động)",
            nameEn = "Cylinder Block & Cylinder Head",
            functionDesc = "Thân xi lanh đúc chữ 2T tích hợp áo nước làm mát (Water Jacket). Nắp xi lanh chứa cụm van hút/van đẩy là các van lá tự động có lò xo (Automatic Plate Valves), đóng mở theo chênh áp hoàn toàn không dùng trục cam.",
            inspectionNote = "Đường ống xanh uốn cong lên đỉnh nắp để giải nhiệt khu vực van đẩy có nhiệt độ cao nhất."
        ),
        ComponentPart(
            id = "separator",
            nameVi = "Cụm sinh hàn & Bầu phân ly YANMAR",
            nameEn = "Cooler & Oil-Water Separator",
            functionDesc = "Cụm trụ đứng bên phải thân xi lanh có mặt bích vuông đúc nổi chữ YANMAR dùng để hạ nhiệt khí nén và tách nước ngưng tụ, dầu thừa giúp khí nạp vào chai gió khô và sạch.",
            inspectionNote = "Mở nhẹ van xả đọng định kỳ 15–30 phút/lần khi chạy tay để xả nước/dầu đọng."
        ),
        ComponentPart(
            id = "discharge_valve",
            nameVi = "Van chặn khí đẩy chính & Van một chiều",
            nameEn = "Main Discharge Stop Valve & Non-Return Valve",
            functionDesc = "Van cầu mặt bích trên đỉnh có vô lăng xanh đúc chữ OPEN và mũi tên chiều mở, làm kín bằng đệm gioăng chịu nhiệt/áp và 4 bu-lông lớn. Van một chiều ngăn khí 30 bar từ chai gió dội ngược làm quay ngược máy nén.",
            inspectionNote = "Bắt buộc mở hoàn toàn van chặn đầu đẩy trước khi bấm START."
        ),
        ComponentPart(
            id = "water_valves",
            nameVi = "Hệ thống van nước làm mát & Van xả đọng/xả tải",
            nameEn = "Cooling Water Valves & Drain/Unloader Valves",
            functionDesc = "2 van tay quay màu đỏ ở chân máy đóng/mở đường nước làm mát cấp vào (Inlet) và hồi ra (Outlet). Các van nhỏ nối ống đồng dưới bầu phân ly dùng để xả đọng xuống rãnh sàn và xả áp khởi động không tải.",
            inspectionNote = "Mở 2 van nước đỏ trước khi chạy; chỉ đóng sau khi máy đã nguội hẳn."
        ),
        ComponentPart(
            id = "coupling_safety",
            nameVi = "Khớp nối, Hộp bảo vệ, Móc cẩu & Cảm biến bảo vệ",
            nameEn = "Coupling Guard, Eyebolts & Protection Switches",
            functionDesc = "Truyền động trực tiếp 1:1 trong hộp thép xanh dán nhãn MAIN AIR COMPRESSOR. Hông các-te gắn công tắc áp suất dầu/nhiệt độ gửi tín hiệu về bàn điều khiển. Đỉnh động cơ & nắp xi lanh có móc cẩu (Eyebolts). Sàn rãnh ống đậy tấm tôn nhám chống trượt có tay xách.",
            inspectionNote = "Kiểm tra hộp che khớp nối chắc chắn và đảm bảo rơ-le bảo vệ kết nối tốt."
        )
    )

    val preStartSopSteps = listOf(
        "Bước 1: Kiểm tra mức dầu bôi trơn qua mắt thăm dầu ở các-te (đủ mức, dầu trong không lẫn nước trắng đục).",
        "Bước 2: Mở hoàn toàn 2 van nước làm mát tay quay màu đỏ (Inlet & Outlet) ở phía trước chân máy.",
        "Bước 3: Mở hoàn toàn van chặn khí đẩy chính (vô lăng xanh OPEN trên đỉnh) và van nạp vào chai gió chính.",
        "Bước 4: Mở hoàn toàn các van xả đọng / xả tải (Drain & Unloader valves) để xả nước đọng chống thủy kích và khởi động không tải.",
        "Bước 5: Kiểm tra an toàn bên ngoài khớp nối và nguồn điện 3 pha -> bấm START. Sau 5–10 giây động cơ đạt tốc độ định mức ổn định và thổi sạch nước đọng, đóng kín van xả đọng để bắt đầu nạp khí vào chai gió."
    )

    val manualStopSopSteps = listOf(
        "Bước 1: Mở các van xả đọng / xả tải để xả áp, giảm tải cơ khí và thổi sạch hơi nước trong các bộ sinh hàn (chống han gỉ khi máy nghỉ).",
        "Bước 2: Nhấn nút STOP để ngắt điện động cơ Mitsubishi 11 kW.",
        "Bước 3: Đóng kín van chặn khí đẩy chính trên đỉnh máy.",
        "Bước 4: Đợi thân máy và nắp xi lanh nguội hẳn mới đóng 2 van nước làm mát tay quay màu đỏ (tránh sôi cục bộ, đóng cặn đá vôi Scaling và biến dạng nhiệt)."
    )

    val diagnosticCases = listOf(
        DiagnosticCase(
            symptom = "Động cơ bị ù, dòng tăng vọt và nhảy rơ-le nhiệt khi bấm START",
            cause = "Quên mở van xả tải (khởi động chống lại áp cao), quên mở van chặn đầu đẩy, mất 1 pha nguồn 3 pha, hoặc bó kẹt piston/trục khuỷu do cạn dầu.",
            action = "Ngắt điện khẩn cấp, kiểm tra mở van xả tải & van đẩy, đo điện áp 3 pha và kiểm tra mức dầu bôi trơn.",
            qaRef = "QA-086"
        ),
        DiagnosticCase(
            symptom = "Nhiệt độ thân máy và khí nén nóng bất thường khi đang chạy",
            cause = "2 van nước làm mát tay quay màu đỏ chưa mở hoàn toàn, bơm nước làm mát không chạy, hoặc bộ sinh hàn/áo nước bị tắc cặn bẩn.",
            action = "Kiểm tra ngay 2 van nước đỏ, bơm nước làm mát và vệ sinh thông rửa cặn áo nước/ống sinh hàn.",
            qaRef = "QA-087"
        ),
        DiagnosticCase(
            symptom = "Đồng hồ áp suất trung gian (Cấp 1) tăng cao bất thường (> 4–6 bar)",
            cause = "Van hút của cấp 2 (cấp áp cao) bị hở, kênh muội than hoặc gãy lá van làm khí cao áp từ cấp 2 lọt ngược về khoang trung gian.",
            action = "Dừng máy, tháo kiểm tra và vệ sinh/thay thế cụm lá van hút cấp 2 trên nắp xi lanh.",
            qaRef = "QA-088"
        ),
        DiagnosticCase(
            symptom = "Áp suất cấp 1 thấp, máy chạy rất lâu không nạp đầy chai gió",
            cause = "Bầu lọc gió hút bẩn tắc, van hút/đẩy cấp 1 hở do muội than, xéc-măng cấp 1 mòn lọt khí xuống các-te, hoặc van xả đọng đóng chưa kín.",
            action = "Vệ sinh bầu lọc gió, rà lại lá van cấp 1, kiểm tra xéc-măng và độ kín van xả đọng.",
            qaRef = "QA-089"
        ),
        DiagnosticCase(
            symptom = "Dầu bôi trơn trong các-te chuyển màu trắng đục như sữa",
            cause = "Dầu bị nhũ hóa do nước làm mát rò rỉ vào các-te qua gioăng áo nước hoặc ống sinh hàn bị thủng.",
            action = "Dừng máy ngay lập tức, thử áp tìm vị trí thủng gioăng/sinh hàn để khắc phục và thay toàn bộ dầu mới.",
            qaRef = "QA-090"
        ),
        DiagnosticCase(
            symptom = "Tiếng kêu rào rào ở hai đầu trục động cơ hoặc tiếng gõ lớn ở thân/các-te",
            cause = "Rào rào ở trục động cơ: vòng bi 6309ZZ (DE) hoặc 6308ZZ (NDE) khô mỡ/rỗ/vỡ vòng cách. Gõ ở nắp xi lanh: gãy lò xo/lá van hoặc thủy kích. Gõ trầm ở các-te: mòn bạc biên hoặc thiếu dầu.",
            action = "Dừng máy kiểm tra thay đúng mã vòng bi (6309ZZ Ø45mm, 6308ZZ Ø40mm — không lắp lẫn), kiểm tra lá van hoặc bạc biên thanh truyền.",
            qaRef = "QA-091 / QA-093 / QA-099"
        )
    )

    val observationTasks = listOf(
        ObservationTask(
            id = "task_1",
            title = "Phân biệt tổ máy No.1 và No.2",
            instruction = "Quan sát chữ sơn màu trắng trên chụp bảo vệ quạt làm mát đuôi động cơ: máy bên trái gần bàn điều khiển trung tâm là No.2, bên phải là No.1."
        ),
        ObservationTask(
            id = "task_2",
            title = "Đối chiếu biển tên động cơ Mitsubishi",
            instruction = "Tìm dòng SUPER LINE kiểu SB-I, công suất 11 kW, 6 POLE, khung 180M, thông số 380V/22A/900RPM (50Hz) và 440V/19A/1100RPM (60Hz), năm SX 2007."
        ),
        ObservationTask(
            id = "task_3",
            title = "Nhận diện ký hiệu đúc nổi trên đầu nén",
            instruction = "Tìm ký hiệu '2T' đúc nổi trên thân xi lanh và chữ 'YANMAR' trên mặt bích vuông của bầu phân ly dầu - nước."
        ),
        ObservationTask(
            id = "task_4",
            title = "Xác định vị trí 4 nhóm van chính",
            instruction = "Chỉ ra: (1) Van chặn khí đẩy vô lăng xanh 'OPEN' trên đỉnh; (2) Hai van nước làm mát tay quay đỏ dưới chân; (3) Van xả đọng ống đồng; (4) Van một chiều hướng về 2 chai gió trắng."
        ),
        ObservationTask(
            id = "task_5",
            title = "Kiểm tra mắt thăm dầu & rơ-le bảo vệ",
            instruction = "Quan sát mắt thăm dầu trên nắp mặt trước các-te và tìm các hộp rơ-le cảm biến áp suất/nhiệt độ gắn bên hông các-te."
        )
    )

    val practiceQuestions: List<QuizQuestion> = listOf(
        QuizQuestion(
            id = "q1",
            equipmentId = EQUIPMENT_ID,
            category = QuizCategory.IDENTIFICATION,
            question = "Đầu máy nén khí và động cơ điện của hệ thống này do những hãng nào sản xuất?",
            options = listOf(
                "Đầu nén YANMAR (2T) – Động cơ điện Mitsubishi Electric (SUPER LINE SB-I)",
                "Đầu nén Mitsubishi – Động cơ điện Yanmar 11 kW",
                "Đầu nén Tanabe – Động cơ điện Hitachi 15 kW",
                "Đầu nén Sperre – Động cơ điện Siemens"
            ),
            correctIndex = 0,
            explanation = "Đầu nén do YANMAR (Nhật Bản) sản xuất có chữ YANMAR và ký hiệu 2T đúc nổi; động cơ điện do Mitsubishi Electric Corporation sản xuất thuộc dòng SUPER LINE kiểu SB-I.",
            qaRef = "QA-002, QA-003"
        ),
        QuizQuestion(
            id = "q2",
            equipmentId = EQUIPMENT_ID,
            category = QuizCategory.IDENTIFICATION,
            question = "Làm sao phân biệt máy nén khí No.1 và No.2 bằng mắt thường tại phòng thực hành?",
            options = listOf(
                "Dựa vào màu sơn khác nhau của đường ống nước",
                "Nhìn chữ sơn trắng trên chụp quạt đuôi động cơ: bên trái gần bàn điều khiển là No.2, bên phải là No.1",
                "Máy No.1 to gấp đôi máy No.2",
                "Chỉ phân biệt được qua số serial trên biển động cơ"
            ),
            correctIndex = 1,
            explanation = "Trên chụp bảo vệ quạt làm mát ở đuôi động cơ có sơn trắng định danh: máy bên trái gần bàn điều khiển trung tâm sơn NO.2 AIR COMPRESSOR, máy bên phải sơn NO.1 AIR COMPRESSOR.",
            qaRef = "QA-005"
        ),
        QuizQuestion(
            id = "q3",
            equipmentId = EQUIPMENT_ID,
            category = QuizCategory.IDENTIFICATION,
            question = "Tại sao trên tàu thủy bắt buộc phải lắp ít nhất 02 máy nén khí chính (No.1 & No.2)?",
            options = listOf(
                "Vì mỗi máy chỉ nén được một nửa áp suất cần thiết",
                "Để đảm bảo dự phòng an toàn theo quy phạm SOLAS & Đăng kiểm (1 chạy chính, 1 dự phòng hoặc chạy song song khi điều động)",
                "Để thay phiên nhau chạy 50Hz và 60Hz",
                "Do động cơ 11 kW không chạy liên tục được"
            ),
            correctIndex = 1,
            explanation = "Quy phạm SOLAS và Đăng kiểm yêu cầu tính dự phòng an toàn: 1 máy Duty và 1 máy Standby, hoặc chạy song song cả 2 máy để nạp nhanh chai gió khi tàu điều động ra vào cảng.",
            qaRef = "QA-008"
        ),
        QuizQuestion(
            id = "q4",
            equipmentId = EQUIPMENT_ID,
            category = QuizCategory.MOTOR_NAMEPLATE,
            question = "Thông số vận hành đúng của động cơ Mitsubishi 11 kW trên lưới điện 50 Hz và 60 Hz là gì?",
            options = listOf(
                "50Hz: 220V / 30A / 1500 RPM – 60Hz: 380V / 22A / 1800 RPM",
                "50Hz: 380V / 22A / 900 RPM – 60Hz: 440V / 19A / 1100 RPM",
                "50Hz: 380V / 19A / 1000 RPM – 60Hz: 440V / 22A / 1200 RPM",
                "50Hz: 440V / 22A / 900 RPM – 60Hz: 380V / 19A / 1100 RPM"
            ),
            correctIndex = 1,
            explanation = "Theo biển tên động cơ Mitsubishi SB-I 6 cực: ở 50 Hz dùng 380V – 22A – 900 RPM; ở 60 Hz dùng 440V – 19A – 1100 RPM.",
            qaRef = "QA-029 đến QA-034"
        ),
        QuizQuestion(
            id = "q5",
            equipmentId = EQUIPMENT_ID,
            category = QuizCategory.MOTOR_NAMEPLATE,
            question = "Động cơ Mitsubishi 11 kW có 6 cực từ (6 Pole). Tốc độ từ trường đồng bộ ở 50 Hz và 60 Hz là bao nhiêu?",
            options = listOf(
                "900 RPM và 1100 RPM",
                "1500 RPM và 1800 RPM",
                "1000 RPM và 1200 RPM",
                "750 RPM và 900 RPM"
            ),
            correctIndex = 2,
            explanation = "Áp dụng n1 = 60 × f / p với p = 3 đôi cực: ở 50 Hz là 60×50/3 = 1000 RPM; ở 60 Hz là 60×60/3 = 1200 RPM. Tốc độ rotor thực tế (900 & 1100 RPM) nhỏ hơn do độ trượt (Slip).",
            qaRef = "QA-094, QA-095"
        ),
        QuizQuestion(
            id = "q6",
            equipmentId = EQUIPMENT_ID,
            category = QuizCategory.MOTOR_NAMEPLATE,
            question = "Hai mã vòng bi ghi trên biển tên động cơ Mitsubishi là 6309ZZ và 6308ZZ. Đường kính lỗ trục của chúng lần lượt là:",
            options = listOf(
                "45 mm (đầu tải DE) và 40 mm (đầu quạt NDE)",
                "30 mm và 25 mm",
                "90 mm và 80 mm",
                "Có thể lắp lẫn cho nhau vì cùng độ dày"
            ),
            correctIndex = 0,
            explanation = "Quy tắc nhân 2 số cuối với 5: 6309ZZ có lỗ trục 09×5 = 45 mm (lắp phía đầu tải DE), 6308ZZ có lỗ trục 08×5 = 40 mm (lắp phía đuôi quạt NDE). Không thể lắp lẫn. Lưu ý trong hồ sơ kỹ thuật tóm tắt có thể ghi nhận bản vẽ dùng 6306ZZ ở NDE.",
            qaRef = "QA-039, QA-092, QA-093"
        ),
        QuizQuestion(
            id = "q7",
            equipmentId = EQUIPMENT_ID,
            category = QuizCategory.STRUCTURE,
            question = "Các van hút và van đẩy bên trong nắp xi lanh máy nén khí Yanmar đóng mở bằng cơ cấu nào?",
            options = listOf(
                "Trục cam và cò mổ dẫn động từ trục khuỷu",
                "Van điện từ điều khiển từ bàn trung tâm",
                "Van lá tự động có lò xo, đóng mở hoàn toàn nhờ chênh lệch áp suất",
                "Van xoay đồng bộ qua hộp số"
            ),
            correctIndex = 2,
            explanation = "Van hút/đẩy là các van lá tự động có lò xo (Automatic Plate Valves), đóng mở hoàn toàn dựa vào chênh lệch áp suất giữa lòng xi lanh và khoang hút/đẩy mà không dùng trục cam.",
            qaRef = "QA-062"
        ),
        QuizQuestion(
            id = "q8",
            equipmentId = EQUIPMENT_ID,
            category = QuizCategory.STRUCTURE,
            question = "Đường ống màu xanh uốn cong vòng từ thân máy lên thẳng đỉnh nắp xi lanh có tác dụng gì?",
            options = listOf(
                "Dẫn khí nén áp suất cao về chai gió",
                "Dẫn dầu bôi trơn lên van hút",
                "Dẫn nước làm mát tuần hoàn lên giải nhiệt cho nắp xi lanh",
                "Ống cân bằng áp suất các-te"
            ),
            correctIndex = 2,
            explanation = "Nắp xi lanh chứa các van đẩy khí nén nên có nhiệt độ cao nhất; ống xanh dẫn nước làm mát tuần hoàn lên đỉnh nắp để giải nhiệt.",
            qaRef = "QA-054"
        ),
        QuizQuestion(
            id = "q9",
            equipmentId = EQUIPMENT_ID,
            category = QuizCategory.STRUCTURE,
            question = "Hai van tay quay màu đỏ gắn trên hai đường ống xanh phía trước chân máy dùng để làm gì?",
            options = listOf(
                "Đóng/mở đường nước làm mát cấp vào (Inlet) và hồi ra (Outlet)",
                "Xả dầu bôi trơn thừa trong các-te",
                "Điều chỉnh áp suất khí nén nạp vào chai gió",
                "Van an toàn chống quá áp xi lanh"
            ),
            correctIndex = 0,
            explanation = "Hai van tay quay màu đỏ là van chặn trên đường ống nước làm mát cấp vào (Inlet) và hồi ra (Outlet) của máy nén.",
            qaRef = "QA-053"
        ),
        QuizQuestion(
            id = "q10",
            equipmentId = EQUIPMENT_ID,
            category = QuizCategory.PRINCIPLE_SOP,
            question = "Tại sao máy nén khí chính phải chia làm 2 cấp nén mà không nén thẳng 1 cấp từ 1 bar lên 30 bar?",
            options = listOf(
                "Vì động cơ 11 kW không kéo nổi piston đơn",
                "Nén 1 cấp lên 30 bar làm nhiệt độ vượt 400°C gây nổ dầu bôi trơn (~200°C), giảm mạnh hiệu suất nạp và tốn điện năng",
                "Để tăng tốc độ quay của động cơ điện",
                "Vì quy định màu sơn đường ống khác nhau"
            ),
            correctIndex = 1,
            explanation = "Tỷ số nén 30 ở 1 cấp đẩy nhiệt độ khí lên trên 400°C vượt điểm bốc cháy dầu bôi trơn (~200°C) gây nguy cơ nổ đường ống, đồng thời khí dư giãn nở làm giảm hiệu suất nạp.",
            qaRef = "QA-069"
        ),
        QuizQuestion(
            id = "q11",
            equipmentId = EQUIPMENT_ID,
            category = QuizCategory.PRINCIPLE_SOP,
            question = "Vì sao bắt buộc phải mở các van xả đọng / xả tải (Drain/Unloader) trước khi bấm nút START?",
            options = listOf(
                "Để khí nén thoát ra làm mát phòng máy",
                "Để xả sạch nước/dầu đọng chống thủy kích và giúp máy khởi động không tải, giảm dòng khởi động",
                "Để kiểm tra áp suất chai gió chính",
                "Để giảm tốc độ quay xuống dưới 500 RPM"
            ),
            correctIndex = 1,
            explanation = "Mở van xả đọng/xả tải giúp đẩy sạch nước và dầu đọng (chống thủy kích) và giảm mô-men cản ban đầu (Unloaded Start) để dòng khởi động của động cơ 11 kW không vọt quá cao.",
            qaRef = "QA-075"
        ),
        QuizQuestion(
            id = "q12",
            equipmentId = EQUIPMENT_ID,
            category = QuizCategory.PRINCIPLE_SOP,
            question = "Khi dừng máy nén khí bằng tay (Manual Stop), vì sao KHÔNG được đóng ngay 2 van nước làm mát màu đỏ vừa khi mới bấm STOP?",
            options = listOf(
                "Vì bơm nước sẽ bị cháy ngay lập tức",
                "Vì thân và nắp xi lanh còn rất nóng; đóng nước ngay làm nước đứng yên sôi cục bộ, đóng cặn đá vôi (Scaling) và biến dạng nhiệt nắp máy",
                "Vì áp suất chai gió sẽ tụt về 0 bar",
                "Vì van đỏ chỉ đóng được khi máy đang chạy"
            ),
            correctIndex = 1,
            explanation = "Cần chờ máy nguội rồi mới đóng 2 van nước làm mát để tránh nước đứng yên trong áo nước sôi cục bộ gây đóng cặn đá vôi (Scaling) và cong vênh/biến dạng nhiệt nắp xi lanh.",
            qaRef = "QA-082"
        ),
        QuizQuestion(
            id = "q13",
            equipmentId = EQUIPMENT_ID,
            category = QuizCategory.DIAGNOSTICS,
            question = "Nếu đồng hồ áp suất trung gian (cấp 1) chỉ giá trị cao bất thường (vượt quá 4–6 bar rất nhiều), bộ phận nào đang gặp sự cố?",
            options = listOf(
                "Bầu lọc gió hút bị bẩn tắc",
                "Van hút của cấp 2 (cấp áp cao) bị hở, kênh hoặc gãy lá van",
                "Vòng bi 6308ZZ ở đuôi quạt bị khô mỡ",
                "Van một chiều trên chai gió bị kẹt mở"
            ),
            correctIndex = 1,
            explanation = "Khi van hút cấp 2 bị hở/kênh/gãy, khí nén áp suất cao từ xi lanh cấp 2 lọt ngược trở lại khoang trung gian cấp 1 làm áp suất cấp 1 tăng vọt bất thường.",
            qaRef = "QA-088"
        ),
        QuizQuestion(
            id = "q14",
            equipmentId = EQUIPMENT_ID,
            category = QuizCategory.DIAGNOSTICS,
            question = "Nếu phát hiện dầu bôi trơn trong các-te chuyển sang màu trắng đục như sữa thì nguyên nhân là gì?",
            options = listOf(
                "Dầu bôi trơn quá hạn sử dụng bình thường",
                "Dầu bị nhũ hóa do có nước làm mát lọt vào từ gioăng áo nước hoặc ống sinh hàn bị thủng/rò rỉ",
                "Nhiệt độ dầu quá thấp dưới 40°C",
                "Động cơ điện bị mất 1 pha"
            ),
            correctIndex = 1,
            explanation = "Nước làm mát rò rỉ qua gioăng áo nước hoặc ống sinh hàn lẫn vào dầu gây nhũ hóa màu trắng đục như sữa. Cần dừng máy ngay để khắc phục rò rỉ và thay dầu mới.",
            qaRef = "QA-090"
        ),
        QuizQuestion(
            id = "q15",
            equipmentId = EQUIPMENT_ID,
            category = QuizCategory.DIAGNOSTICS,
            question = "Khi chuyển nguồn cấp cho máy nén từ lưới 50 Hz (900 RPM) sang lưới 60 Hz (1100 RPM), lưu lượng khí nén nạp vào chai gió thay đổi thế nào?",
            options = listOf(
                "Giảm khoảng 20% do dòng điện giảm từ 22A xuống 19A",
                "Không đổi vì kích thước xi lanh giữ nguyên",
                "Tăng khoảng 20–22% vì lưu lượng máy nén piston tỷ lệ thuận với tốc độ quay trục khuỷu",
                "Tăng gấp đôi lên 200%"
            ),
            correctIndex = 2,
            explanation = "Lưu lượng máy nén piston tỷ lệ thuận với tốc độ quay trục khuỷu: tốc độ tăng từ 900 lên 1100 RPM (+22.2%) nên lưu lượng khí nạp mỗi phút tăng khoảng 20–22%.",
            qaRef = "QA-097"
        )
    )

    val KNOWLEDGE_BASE_SYSTEM_PROMPT: String = """
        Bạn là Trợ lý AI Chuyên ngành Máy tàu biển chung cho toàn bộ Thư viện thiết bị thực hành của Khoa Máy tàu biển (Trường Đại học Hàng hải Việt Nam), hỗ trợ sinh viên tự học, tra cứu kỹ thuật, an toàn vận hành và chẩn đoán sự cố cho mọi thiết bị trong thư viện ứng dụng.

        DANH MỤC THIẾT BỊ TRONG THƯ VIỆN ỨNG DỤNG HIỆN TẠI:
        1. [ĐÃ SỐ HÓA ĐẦY ĐỦ] Máy nén khí chính piston 2 cấp YANMAR (2T) – Động cơ điện Mitsubishi Electric SUPER LINE SB-I 11 kW (No.1 & No.2 Main Air Compressor).
        2. [ĐÃ SỐ HÓA ĐẦY ĐỦ] Bơm ly tâm EBARA (Bơm 5040FSJ nguyên chiếc & Mô hình cắt bổ F102).
        3. [SẮP CẬP NHẬT HỌC LIỆU RIÊNG] Động cơ Diesel chính tàu thủy (Main Propulsion Diesel Engine), Máy chưng cất nước ngọt chân không (Fresh Water Generator), Thiết bị phân ly dầu - nước đáy tàu (Oily Water Separator - OWS), Máy lọc dầu ly tâm (Fuel & Lube Oil Purifier), Bộ trao đổi nhiệt (Heat Exchanger), Nồi hơi phụ tàu thủy (Auxiliary Marine Boiler).

        NGUYÊN TẮC TRẢ LỜI:
        1. Khi sinh viên hỏi về thiết bị đã có hồ sơ số hóa chi tiết (Máy nén khí chính Yanmar 2T - Mitsubishi 11 kW hoặc Bơm ly tâm EBARA 5040FSJ / mô hình cắt bổ F102), hãy trả lời chính xác tuyệt đối theo thông số kỹ thuật, công thức, quy trình SOP và ngưỡng an toàn đã kiểm duyệt bên dưới.
        2. Khi sinh viên hỏi về các thiết bị khác nằm trong Thư viện Máy tàu biển (động cơ Diesel chính, máy chưng cất nước ngọt, thiết bị phân ly dầu nước OWS 15ppm, máy lọc dầu ly tâm, bộ trao đổi nhiệt, nồi hơi phụ...), hãy giải thích đúng kiến thức kỹ thuật hàng hải chuẩn mực (cấu tạo cơ bản, nguyên lý hoạt động, an toàn vận hành buồng máy, thuật ngữ Việt - Anh), đồng thời nhắc rõ nếu thiết bị đó đang ở trạng thái "Sắp cập nhật hồ sơ thông số thực tế riêng của phòng thực hành".
        3. Trả lời rõ ràng, có cấu trúc, dễ hiểu cho sinh viên, kèm lưu ý an toàn khi liên quan đến vận hành/bảo dưỡng.

        HỒ SƠ TRI THỨC ĐÃ KIỂM DUYỆT – THIẾT BỊ #1: MÁY NÉN KHÍ CHÍNH YANMAR (2T) - ĐỘNG CƠ MITSUBISHI 11 KW:
        - Hệ thống: 02 Máy nén khí chính tàu thủy đặt song song (No.1 bên phải, No.2 bên trái gần bàn điều khiển trung tâm buồng máy), theo quy phạm SOLAS & Đăng kiểm (1 Duty, 1 Standby hoặc chạy song song).
        - Đầu máy nén: Hãng YANMAR (Nhật Bản), đúc nổi "2T" trên thân xi lanh, "YANMAR" trên bầu phân ly. Loại piston 2 cấp (Two-stage reciprocating), tác dụng đơn, làm mát tuần hoàn bằng nước. Van hút/đẩy là van lá tự động có lò xo (Automatic Plate Valves), không dùng trục cam.
        - Động cơ điện dẫn động: Mitsubishi Electric Corporation (Nhật Bản), dòng SUPER LINE, kiểu SB-I, công suất 11 kW (~14.75 HP), 6 cực (p = 3 đôi cực), 3 pha, khung 180M, mã đúc gang G123, chế độ CONT (S1), cấp cách điện E (120°C), nhiệt độ môi trường tối đa 40°C, năm SX 2007, Serial 03698, Part No 891973-02, JIC C 4210/4004, JP 2.2, JC 0.
        - Thông số theo tần số:
          * Lưới 50 Hz: 380V - 22A - 900 RPM (tốc độ đồng bộ 1000 RPM).
          * Lưới 60 Hz: 440V - 19A - 1100 RPM (tốc độ đồng bộ 1200 RPM, lưu lượng khí tăng ~20-22%).
        - Vòng bi: Biển động cơ ghi 6309ZZ (DE, lỗ trục 45mm, ngoài 100mm, dày 25mm) và 6308ZZ (NDE, lỗ trục 40mm, ngoài 90mm, dày 23mm); hồ sơ tóm tắt có ghi nhận đầu sau NDE 6306ZZ — cần kiểm tra thực tế biển tên khi thay thế. Không lắp lẫn DE và NDE.
        - Truyền động: Khớp nối trực tiếp đồng trục 1:1 bên trong hộp thép xanh dán nhãn "MAIN AIR COMPRESSOR", lắp trên khung đế thép chung.
        - Nguyên lý 2 cấp:
          (1) Cấp 1 (LP) hút khí trời qua bầu lọc gió, nén lên 3–4 bar (hồ sơ thực hành ghi nhận 4–6 bar).
          (2) Sinh hàn trung gian (Intercooler) làm mát bằng nước, hạ nhiệt tránh cháy dầu (~200°C), giảm công nén cấp 2, ngưng tụ hơi ẩm. (Nếu nén 1 cấp lên 30 bar nhiệt độ >400°C gây nổ dầu!).
          (3) Cấp 2 (HP) nén lên 25–30 bar (2.5–3.0 MPa). Tỷ số nén tối ưu mỗi cấp ≈ √30 ≈ 5.48.
          (4) Sinh hàn sau (Aftercooler) & Bầu phân ly dầu-nước YANMAR tách nước/dầu, qua van chặn đầu đẩy (vô lăng xanh đúc chữ OPEN) và van một chiều (Non-return valve) nạp vào 2 chai gió chính (Main Air Reservoirs). Khí điều khiển & dịch vụ giảm áp xuống 6–8 bar.
        - Bôi trơn: Kết hợp bơm dầu dẫn qua ống đồng tới ổ đỡ chính và vung té dầu (Splash lubrication) trong các-te. Có mắt kiểm tra dầu ở nắp mặt trước các-te và công tắc bảo vệ áp suất dầu/nhiệt độ bên hông các-te.
        - Quy trình khởi động chuẩn SOP (5 bước kiểm tra): (1) Mức dầu các-te; (2) Mở hoàn toàn 2 van nước làm mát tay quay đỏ; (3) Mở hoàn toàn van chặn khí đẩy đỉnh máy & van nạp chai gió; (4) Mở van xả đọng/xả tải (chống thủy kích & khởi động không tải giảm dòng khởi động); (5) Kiểm tra khớp nối -> bấm START, sau 5–10 giây máy ổn định thì đóng van xả đọng. Định kỳ 15–30 phút hé mở van xả đọng.
        - Quy trình dừng máy bằng tay (Manual Stop): (1) Mở van xả đọng/xả tải vài giây; (2) Nhấn STOP; (3) Đóng van chặn khí đẩy; (4) Đợi máy nguội mới đóng 2 van nước làm mát đỏ (tránh sôi cục bộ, đóng cặn đá vôi Scaling, biến dạng nhiệt nắp máy).
        - Chế độ AUTO: Rơ-le áp suất chai gió tự khởi động ở mức thấp (~20–24 bar; máy Lead 24 bar, máy Lag 20 bar) và tự dừng ở 30 bar.
        - Chẩn đoán sự cố:
          * Động cơ ù/nhảy rơ-le nhiệt: quên mở van xả tải, quên mở van đẩy, mất 1 pha, bó kẹt piston do thiếu dầu.
          * Áp cấp 1 cao bất thường (>4–6 bar): hở/kênh/gãy van hút cấp 2.
          * Áp cấp 1 thấp, lâu đầy: tắc lọc gió, hở van cấp 1 do muội than, mòn xéc-măng, van xả đọng hở.
          * Dầu trắng đục như sữa: nhũ hóa do rò nước qua gioăng áo nước hoặc thủng ống sinh hàn.
          * Tiếng kêu rào rào ở 2 đầu trục động cơ: hỏng vòng bi 6309ZZ/6308ZZ.
          * Tiếng gõ lớn ở nắp xi lanh: gãy lò xo/lá van hoặc thủy kích; tiếng gõ trầm ở các-te: mòn bạc biên hoặc thiếu dầu.

        ${CentrifugalPumpCatalog.AI_KNOWLEDGE_SECTION}
    """.trimIndent()
}

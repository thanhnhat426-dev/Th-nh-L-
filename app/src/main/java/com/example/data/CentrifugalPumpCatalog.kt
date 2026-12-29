package com.example.data

enum class PumpUnitVariant(val labelVi: String, val labelEn: String, val qrPayload: String) {
    FULL_5040FSJ("Bơm 5040FSJ", "5040FSJ Unit", "02-bom-ly-tam#bom-5040fsj"),
    CUTAWAY_F102("Mô hình cắt bổ", "Cutaway Model", "02-bom-ly-tam#mo-hinh-cat-bo")
}

data class ReliabilitySpecRow(
    val label: String,
    val value: String,
    val confidence: String, // "Thấy trên ảnh" | "Suy ra" | "Lý thuyết" | "Chưa có"
    val photoRef: String = ""
)

data class NozzleComparisonRow(
    val criterion: String,
    val suction: String,
    val discharge: String
)

data class ImpellerTypeRow(
    val typeName: String,
    val feature: String,
    val application: String
)

data class SealComparisonRow(
    val criterion: String,
    val glandPacking: String,
    val mechanicalSeal: String
)

data class FormulaRow(
    val code: String,
    val title: String,
    val expression: String,
    val note: String
)

data class FlowControlRow(
    val method: String,
    val principle: String,
    val note: String
)

data class CavitationCauseRow(
    val cause: String,
    val prevention: String
)

data class PumpSystemRow(
    val system: String,
    val examples: String,
    val note: String
)

data class AlignmentMethodRow(
    val method: String,
    val tool: String,
    val accuracy: String,
    val whenUsed: String
)

data class ClearanceCheckRow(
    val item: String,
    val tool: String,
    val howToMeasure: String,
    val reference: String
)

data class MaintenanceRow(
    val task: String,
    val note: String
)

data class RegulationRow(
    val topic: String,
    val requirement: String,
    val document: String
)

data class VerifyOnMachineRow(
    val item: String,
    val howToVerify: String
)

data class PumpGlossaryRow(
    val termVi: String,
    val termEn: String
)

data class LocalizedPumpContent(
    val isEnglish: Boolean,
    val titleMain: String,
    val titleSecondary: String,
    val summaryOverview: String,
    val disclaimerNote: String,
    val voiceScript5040: String,
    val voiceScriptCutaway: String,
    val identificationTips: List<String>,
    val unit5040Specs: List<ReliabilitySpecRow>,
    val unitCutawaySpecs: List<ReliabilitySpecRow>,
    val separationNote: String,
    val marineSystems: List<PumpSystemRow>,
    val nonSelfPrimingNote: String,
    val componentParts: List<ComponentPart>,
    val nozzleComparison: List<NozzleComparisonRow>,
    val rotationNote: String,
    val impellerTypes: List<ImpellerTypeRow>,
    val sealComparisonRows: List<SealComparisonRow>,
    val lanternRingNote: String,
    val principleStages: List<PrincipleStage>,
    val formulaRows: List<FormulaRow>,
    val characteristicBullets: List<String>,
    val flowControlRows: List<FlowControlRow>,
    val affinityExample: String,
    val couplingModesNote: String,
    val cavitationSigns: List<String>,
    val cavitationCauses: List<CavitationCauseRow>,
    val cavitationDistinction: String,
    val primingMethods: List<String>,
    val preStartSteps: List<String>,
    val startRunSteps: List<String>,
    val stopSteps: List<String>,
    val alignmentMethods: List<AlignmentMethodRow>,
    val alignmentReasons: List<String>,
    val dialIndicatorSteps: List<String>,
    val clearanceChecks: List<ClearanceCheckRow>,
    val maintenanceRows: List<MaintenanceRow>,
    val repackingSteps: List<String>,
    val disassemblySteps: List<String>,
    val diagnosticCases: List<DiagnosticCase>,
    val safetyRules: List<String>,
    val regulations: List<RegulationRow>,
    val verifyOnMachine: List<VerifyOnMachineRow>,
    val glossaryRows: List<PumpGlossaryRow>,
    val observationTasks: List<ObservationTask>
)

object CentrifugalPumpCatalog {

    const val EQUIPMENT_ID = "centrifugal_pump"
    const val EQUIPMENT_QR_CODE = "02-bom-ly-tam#bom-5040fsj"
    const val EQUIPMENT_QR_CUTAWAY = "02-bom-ly-tam#mo-hinh-cat-bo"
    const val EQUIPMENT_NAME_VI = "Bơm ly tâm EBARA 5040FSJ"
    const val EQUIPMENT_NAME_EN = "EBARA 5040FSJ Centrifugal Pump"
    const val SHORT_SPECS = "5040FSJ · 1 cấp hút đầu trục · Mô hình cắt bổ F102"

    val voiceScriptVi5040 =
        "Đây là bơm ly tâm một cấp, hút đầu trục của hãng EBARA, ký hiệu đúc trên vỏ là 5040FSJ. " +
            "Bơm và động cơ điện đặt chung trên một bệ gang. Bạn hãy nhìn vào mặt trước vỏ bơm: mặt bích nằm trên đường tâm trục là cửa hút, chất lỏng đi vào mắt bánh công tác theo hướng trục. " +
            "Mặt bích hướng lên trên ở đỉnh vỏ là cửa đẩy. Vỏ bơm có dạng xoắn ốc, tiết diện tăng dần về phía cửa đẩy để biến động năng thành áp năng. " +
            "Bên trong vỏ là bánh công tác lắp trên đầu trục. Khi bánh công tác quay, chất lỏng bị văng từ tâm ra chu vi, áp suất ở mắt bánh giảm xuống và chất lỏng từ ống hút liên tục chảy vào. " +
            "Nhìn qua cửa sổ giá đỡ ổ bi, bạn thấy trục bơm và nắp ép tết với hai bu lông. Bơm làm kín trục bằng tết chèn; khi chạy cần để rò nhỏ giọt đều. " +
            "Trục bơm nối với động cơ qua khớp nối mặt bích đàn hồi. Hai trục phải được căn chỉnh đồng tâm. Khi vận hành: mở hết van hút, mồi bơm, khởi động khi van đẩy đóng rồi mở từ từ. Không tiết lưu bằng van hút để tránh xâm thực."

    val voiceScriptEn5040 =
        "This is an EBARA single-stage end-suction centrifugal pump, marked 5040FSJ on the casing. " +
            "The pump and its electric motor sit on a common cast-iron baseplate. The flange on the shaft centreline at the front of the casing is the suction; liquid enters the impeller eye axially. " +
            "The flange on top of the casing is the discharge. The volute casing widens towards the discharge and converts velocity into pressure. " +
            "The impeller throws the liquid outwards, so the pump must be primed before starting. Through the bearing bracket window you can see the shaft and the gland follower of the packed stuffing box; a steady drip of leakage is normal. " +
            "The pump shaft is joined to the motor by a flexible flange coupling, and the two shafts must be aligned. Open the suction valve fully, prime the pump, start against a closed discharge valve, then open it slowly. Never throttle the suction valve."

    val voiceScriptViCutaway =
        "Đây là mô hình cắt bổ của một bơm ly tâm EBARA cùng động cơ điện. Phần sơn đỏ là mặt cắt. " +
            "Hãy bắt đầu từ cửa hút ở mặt trước: chất lỏng đi thẳng vào mắt bánh công tác. Bánh công tác là kiểu kín, có đĩa trước và đĩa sau, chất lỏng đi giữa hai đĩa, văng ra chu vi rồi vào buồng xoắn ốc và lên cửa đẩy ở phía trên. " +
            "Van đồng trên đỉnh vỏ là van xả khí, dùng khi mồi bơm. Phía sau vỏ là hộp làm kín với nắp ép tết, tiếp theo là giá đỡ ổ trục đã cắt dọc, thấy trục và cốc tra dầu bằng đồng. " +
            "Động cơ cũng được cắt hở: bạn thấy lõi stato, cuộn dây đồng và rôto lồng sóc sơn đỏ. Nhãn bơm ghi cột áp 16 mét, số vòng quay 1450 vòng mỗi phút; thông số này chỉ dùng cho mô hình cắt bổ, không dùng cho bơm 5040FSJ."

    val voiceScriptEnCutaway =
        "This is a cutaway model of an EBARA centrifugal pump with its electric motor; the red surfaces are the cut faces. " +
            "Liquid enters the impeller eye through the suction at the front. The impeller is a closed type with front and back shrouds; the liquid passes between them, leaves at the rim, collects in the volute and rises to the discharge flange on top. " +
            "The brass valve on top of the casing is the air cock used when priming. Behind the casing are the stuffing box and gland, then the bearing housing, cut lengthwise, with its brass oil cup. " +
            "The motor is also cut open to show the stator core, the copper windings and the red-painted squirrel-cage rotor. The nameplate gives a head of 16 metres and a speed of 1450 rpm. Do not apply these nameplate ratings to the 5040FSJ pump."

    fun localizedContent(isEnglish: Boolean): LocalizedPumpContent =
        if (isEnglish) contentEn else contentVi

    private val sharedGlossary = listOf(
        PumpGlossaryRow("Bơm ly tâm", "Centrifugal pump"),
        PumpGlossaryRow("Bơm một cấp, hút đầu trục", "Single-stage end-suction pump"),
        PumpGlossaryRow("Vỏ bơm xoắn ốc", "Volute casing"),
        PumpGlossaryRow("Lưỡi cắt của vỏ xoắn ốc", "Cutwater, volute tongue"),
        PumpGlossaryRow("Nắp vỏ bơm", "Casing cover"),
        PumpGlossaryRow("Cửa hút", "Suction nozzle, suction branch"),
        PumpGlossaryRow("Cửa đẩy", "Discharge nozzle, discharge branch"),
        PumpGlossaryRow("Bánh công tác", "Impeller"),
        PumpGlossaryRow("Mắt bánh công tác", "Impeller eye"),
        PumpGlossaryRow("Cánh bánh công tác", "Impeller vane, blade"),
        PumpGlossaryRow("Bánh công tác kín, nửa hở, hở", "Closed, semi-open, open impeller"),
        PumpGlossaryRow("Đĩa trước, đĩa sau bánh công tác", "Front shroud, back shroud"),
        PumpGlossaryRow("Vòng làm kín (vòng chống mòn)", "Wear ring, casing ring"),
        PumpGlossaryRow("Lỗ cân bằng", "Balance hole"),
        PumpGlossaryRow("Đai ốc đầu trục", "Impeller nut"),
        PumpGlossaryRow("Then", "Key"),
        PumpGlossaryRow("Trục bơm", "Pump shaft"),
        PumpGlossaryRow("Ống lót trục", "Shaft sleeve"),
        PumpGlossaryRow("Hộp làm kín", "Stuffing box, seal chamber"),
        PumpGlossaryRow("Tết chèn", "Gland packing, soft packing"),
        PumpGlossaryRow("Nắp ép tết", "Gland follower, packing gland"),
        PumpGlossaryRow("Vòng lồng", "Lantern ring"),
        PumpGlossaryRow("Phớt cơ khí", "Mechanical seal"),
        PumpGlossaryRow("Giá đỡ ổ bi", "Bearing bracket, bearing frame"),
        PumpGlossaryRow("Ổ bi, ổ lăn", "Ball bearing, rolling bearing"),
        PumpGlossaryRow("Phớt chắn dầu", "Oil seal"),
        PumpGlossaryRow("Cốc tra dầu", "Oil cup, lubricator"),
        PumpGlossaryRow("Khớp nối mặt bích đàn hồi", "Flexible flange coupling, pin and bush coupling"),
        PumpGlossaryRow("Nửa khớp nối", "Coupling half, coupling hub"),
        PumpGlossaryRow("Tấm che khớp nối", "Coupling guard"),
        PumpGlossaryRow("Động cơ kín làm mát bằng quạt", "TEFC motor (totally enclosed fan cooled)"),
        PumpGlossaryRow("Stato / Rôto lồng sóc", "Stator / Squirrel-cage rotor"),
        PumpGlossaryRow("Vòng ngắn mạch", "End ring, short-circuit ring"),
        PumpGlossaryRow("Cuộn dây / Tốc độ đồng bộ / Độ trượt", "Winding / Synchronous speed / Slip"),
        PumpGlossaryRow("Hộp đấu dây", "Terminal box"),
        PumpGlossaryRow("Tai cẩu", "Lifting eye"),
        PumpGlossaryRow("Bệ chung", "Common baseplate"),
        PumpGlossaryRow("Căn đệm / Chân mềm", "Shim / Soft foot"),
        PumpGlossaryRow("Căn chỉnh đồng tâm", "Shaft alignment"),
        PumpGlossaryRow("Lệch song song / Lệch góc", "Parallel offset / Angular misalignment"),
        PumpGlossaryRow("Đồng hồ so / Thước lá / Thước thẳng", "Dial indicator / Feeler gauge / Straight edge"),
        PumpGlossaryRow("Độ đảo / Khe hở dọc trục", "Run-out / Axial float, end play"),
        PumpGlossaryRow("Lưu lượng / Cột áp / Hiệu suất", "Flow rate / Head / Efficiency"),
        PumpGlossaryRow("Điểm hiệu suất cao nhất", "Best efficiency point (BEP)"),
        PumpGlossaryRow("Đường đặc tính / Điểm làm việc", "Characteristic curve / Duty point"),
        PumpGlossaryRow("Luật tương tự", "Affinity laws"),
        PumpGlossaryRow("Xâm thực", "Cavitation"),
        PumpGlossaryRow("Độ dự trữ chống xâm thực", "Net positive suction head (NPSH)"),
        PumpGlossaryRow("Mồi bơm / Xả khí / Chạy khô", "Priming / Venting / Dry running"),
        PumpGlossaryRow("Van xả khí", "Air cock, vent cock"),
        PumpGlossaryRow("Van chặn / Van một chiều", "Stop valve / Non-return (check) valve"),
        PumpGlossaryRow("Phin lọc hút / Hộp van thông biển", "Suction strainer / Sea chest"),
        PumpGlossaryRow("Đồng hồ áp suất – chân không", "Compound gauge"),
        PumpGlossaryRow("Cắt điện, khóa, treo biển", "Lockout / tagout (LOTO)"),
        PumpGlossaryRow("Mô hình cắt bổ / Nhãn máy", "Cutaway (sectioned) model / Nameplate")
    )

    private val contentVi = LocalizedPumpContent(
        isEnglish = false,
        titleMain = EQUIPMENT_NAME_VI,
        titleSecondary = "EBARA 5040FSJ nguyên chiếc & Mô hình cắt bổ F102",
        summaryOverview =
            "Phòng thực hành Khoa Máy tàu biển có hai thiết bị bơm ly tâm một cấp hút đầu trục hãng EBARA (Nhật Bản): " +
                "(1) Bơm EBARA 5040FSJ nguyên chiếc (mã QR: 02-bom-ly-tam#bom-5040fsj) dùng để nhận dạng, đo mặt bích và tập căn chỉnh đồng tâm; " +
                "(2) Mô hình cắt bổ EBARA (mã QR: 02-bom-ly-tam#mo-hinh-cat-bo, mặt cắt sơn đỏ) dùng để quan sát bánh công tác kín, hộp tết, ổ trục và động cơ bên trong.",
        disclaimerNote =
            "Phiên bản 0.3 (bản nháp chờ giảng viên duyệt). Hai thiết bị khác đời máy và khác kích thước — TUYỆT ĐỐI không dùng thông số trên nhãn mô hình cắt bổ (HEAD 16 m, SPEED 1450) cho bơm 5040FSJ. " +
                "Biển tên đang treo sai chính tả \"CENTRIFUGEL PUMP\" cần sửa thành \"CENTRIFUGAL PUMP\".",
        voiceScript5040 = voiceScriptVi5040,
        voiceScriptCutaway = voiceScriptViCutaway,
        identificationTips = listOf(
            "Vỏ bơm dạng xoắn ốc (volute), giống vỏ ốc sên, tiết diện tăng dần về phía cửa đẩy.",
            "Cửa hút nằm đúng trên đường tâm trục, đối diện trực tiếp với mắt bánh công tác.",
            "Cửa đẩy đi ra theo phương tiếp tuyến với vỏ, ở hai thiết bị này hướng thẳng lên trên.",
            "Giữa vỏ bơm và khớp nối có giá đỡ ổ bi (bearing bracket) đúc chữ EBARA với cửa sổ hở nhìn thấy trục và nắp ép tết."
        ),
        unit5040Specs = listOf(
            ReliabilitySpecRow("Loại bơm", "Bơm ly tâm một cấp, một cửa hút, hút đầu trục (end-suction), vỏ xoắn ốc", "Thấy trên ảnh", "04, 08, 13"),
            ReliabilitySpecRow("Hãng sản xuất", "EBARA (Nhật Bản), chữ đúc nổi trên giá đỡ ổ bi", "Thấy trên ảnh", "05, 10"),
            ReliabilitySpecRow("Ký hiệu đúc trên vỏ", "5040FSJ", "Thấy trên ảnh", "04"),
            ReliabilitySpecRow("Ý nghĩa ký hiệu", "50: Ø danh nghĩa cửa hút (mm); 40: Ø danh nghĩa cửa đẩy (mm); FS: dòng hút đầu trục", "Suy ra", "04"),
            ReliabilitySpecRow("Cửa hút", "Mặt bích trên đường tâm trục, quay về phía trước bơm", "Thấy trên ảnh", "04, 08"),
            ReliabilitySpecRow("Cửa đẩy", "Mặt bích hướng thẳng lên trên, đặt ở đỉnh vỏ xoắn ốc (4 lỗ bu lông)", "Thấy trên ảnh", "04, 13"),
            ReliabilitySpecRow("Truyền động", "Động cơ xoay chiều kiểu kín làm mát quạt (TEFC), khớp nối mặt bích đàn hồi", "Thấy trên ảnh", "03, 07, 12"),
            ReliabilitySpecRow("Làm kín trục", "Tết chèn (gland packing), thấy nắp ép tết 2 bu lông qua cửa sổ giá đỡ", "Suy ra", "01, 10"),
            ReliabilitySpecRow("Bệ máy", "Bệ chung bằng gang đúc có các lỗ khoét; động cơ đặt trên bệ đỡ nâng cao", "Thấy trên ảnh", "02, 05, 11"),
            ReliabilitySpecRow("Nhãn máy", "Có nhãn trên giá đỡ ổ bi và trên thân động cơ nhưng chữ mờ, chưa đọc được", "Thấy trên ảnh", "03, 12, 14"),
            ReliabilitySpecRow("Q, H, n, P", "Chưa xác định. Cần lau sạch đọc nhãn hoặc tra catalogue EBARA đúng model", "Chưa có", ""),
            ReliabilitySpecRow("Biển tên đang treo", "\"CENTRIFUGEL PUMP\" — viết sai chính tả, cần sửa thành \"CENTRIFUGAL PUMP\"", "Thấy trên ảnh", "09, 12, 14"),
            ReliabilitySpecRow("Mã QR & Tình trạng", "Dán bên giá đỡ ổ bi. Mô hình trưng bày để hở mặt bích, không nối ống, không chạy được", "Thấy trên ảnh", "04, 06, 13, 14")
        ),
        unitCutawaySpecs = listOf(
            ReliabilitySpecRow("Loại thiết bị", "Bơm ly tâm 1 cấp hút đầu trục + động cơ cắt bổ một phần vỏ; mặt cắt sơn đỏ", "Thấy trên ảnh", "16, 17, 19"),
            ReliabilitySpecRow("Nhãn bơm", "エバラポンプ · TOKYO EBARA CORPORATION JAPAN · NO 25337 · HEAD 16 m · SPEED 1450 (MODEL/QUANT/DATE mờ)", "Thấy trên ảnh", "17, 25"),
            ReliabilitySpecRow("Chữ đúc trên thân", "F102 (đúc nổi phía dưới giá đỡ ổ trục)", "Thấy trên ảnh", "17"),
            ReliabilitySpecRow("Bánh công tác", "Kiểu kín (closed): thấy rõ đĩa trước, đĩa sau trên mặt cắt; đai ốc đầu trục dạng chụp", "Thấy trên ảnh", "21, 24"),
            ReliabilitySpecRow("Làm kín trục", "Hộp làm kín có nắp ép tết bắt bằng 2 gu-đông và đai ốc (tết chèn)", "Suy ra", "18"),
            ReliabilitySpecRow("Ổ trục & bôi trơn", "Giá đỡ cắt dọc lộ trục và 2 cụm ổ hai đầu; phía trên có cốc tra dầu bằng đồng có nắp", "Thấy trên ảnh", "18, 19"),
            ReliabilitySpecRow("Van xả khí", "Van đồng có núm vặn khía đặt trên đỉnh vỏ bơm (dùng khi mồi bơm)", "Thấy trên ảnh", "18, 24"),
            ReliabilitySpecRow("Động cơ điện", "KĐB 3 pha (cọc U, V, W), rôto lồng sóc sơn đỏ, cắt bổ lộ stato & cuộn đồng; 1450 vg/ph ≈ 4 cực lưới 50 Hz", "Thấy trên ảnh", "17, 20, 22"),
            ReliabilitySpecRow("Biển tên & Mã QR", "\"CUTTING MODEL: CENTRIFUGEL PUMP\" (sai chính tả). QR dán dưới nhãn bơm trên tấm đứng giữa động cơ–bơm", "Thấy trên ảnh", "16, 17, 21")
        ),
        separationNote =
            "Hai thiết bị cùng kiểu một cấp hút đầu trục nhưng khác đời máy và khác kích thước: " +
                "thông số trên nhãn mô hình cắt bổ (NO 25337, HEAD 16 m, SPEED 1450) KHÔNG dùng cho bơm 5040FSJ và ngược lại. " +
                "Khi học: xem bơm nguyên chiếc trước để nhận dạng ngoài, sau đó sang mô hình cắt bổ để xem bên trong.",
        marineSystems = listOf(
            PumpSystemRow("Làm mát", "Bơm nước biển làm mát chính, bơm nước ngọt làm mát máy chính và máy đèn", "Thường có bơm dự phòng tự khởi động"),
            PumpSystemRow("Ballast", "Bơm ballast", "Lưu lượng lớn; cần thiết bị mồi khi hút từ két thấp"),
            PumpSystemRow("Hút khô & cứu hỏa", "Bơm hút khô, bơm cứu hỏa, bơm chung (GS pump)", "Bơm ly tâm hút khô bắt buộc phải có thiết bị tự mồi"),
            PumpSystemRow("Sinh hoạt", "Bơm nước ngọt, nước nóng sinh hoạt", "Thường làm việc với két áp lực"),
            PumpSystemRow("Khác", "Bơm nước cấp nồi hơi cỡ nhỏ, bơm tuần hoàn", "Dùng bơm nhiều cấp khi cần cột áp cao")
        ),
        nonSelfPrimingNote =
            "Bơm ly tâm không tự hút được khi trong vỏ và ống hút còn không khí (khối lượng riêng không khí nhỏ hơn nước ~800 lần). " +
                "Khi bơm đặt cao hơn mặt chất lỏng phải có thiết bị mồi (bơm chân không, ejector) hoặc bố trí bơm thấp hơn két để chất lỏng tự chảy vào.",
        componentParts = listOf(
            ComponentPart("eb_volute", "1. Vỏ bơm xoắn ốc (Volute Casing)", "Gang đúc · Gân tăng cứng · Lưỡi cắt (Cutwater)",
                "Tiết diện tăng dần theo chiều quay để thu gom chất lỏng và biến động năng thành áp năng. Trên 5040FSJ có gân tăng cứng dọc đường xoắn, vấu có lỗ ren đỉnh vỏ cạnh cửa đẩy (xả khí/đồng hồ áp), lớp mỏng màu nâu dưới chân vỏ (có thể là shim [suy ra]). Trên mô hình cắt bổ thấy tiết diện rãnh chữ U và gờ định tâm.",
                "Kiểm tra nứt vỡ, ăn mòn và mài mòn nhất là ở lưỡi cắt (cutwater), mặt bích và gioăng."),
            ComponentPart("eb_nozzles", "2. Cửa hút & Cửa đẩy (Suction & Discharge Nozzles)", "Hút đầu trục 50 mm · Đẩy hướng lên 40 mm [suy ra]",
                "Cửa hút là mặt bích đúng đường tâm trục ở mặt trước; cửa đẩy là mặt bích đỉnh vỏ (4 lỗ bu lông trên 5040FSJ). Trên mô hình cắt bổ, cửa hút bị cắt một nửa lộ đường chất lỏng đi thẳng vào mắt bánh công tác.",
                "Đo đường kính trong hai mặt bích bằng thước cặp để kiểm tra lại ký hiệu 50 và 40."),
            ComponentPart("eb_impeller", "3. Bánh công tác (Impeller)", "Kiểu kín trên mô hình cắt bổ · Đai ốc dạng chụp",
                "Lắp trên đầu trục bằng then và đai ốc đầu trục (đai ốc dạng chụp ở mô hình cắt bổ). Mô hình cắt bổ lộ rõ kiểu kín: đĩa trước & đĩa sau sơn đỏ song song, ở giữa là rãnh cánh cong ngược. Có thể có lỗ cân bằng trên đĩa sau để giảm lực dọc trục [lý thuyết].",
                "Kiểm tra mòn/rỗ mép vào cánh (xâm thực), mòn cổ mắt bánh, cặn bám rãnh cánh, nứt và độ đảo; cân bằng lại sau sửa chữa."),
            ComponentPart("eb_wearring", "4. Vòng làm kín (Wear Ring)", "Hạn chế dòng hồi lưu áp cao → áp hút",
                "Chi tiết thay thế rẻ hơn vỏ và bánh công tác, tạo khe hở hẹp giữa vùng đẩy và vùng hút. Trên mô hình cắt bổ thấy khe hẹp giữa cổ mắt bánh và nắp vỏ phía hút (chưa xác định có vòng rời hay không).",
                "Đo đường kính trong vòng vỏ và ngoài cổ mắt bánh; khe hở rộng làm bơm chạy êm nhưng Q và H giảm."),
            ComponentPart("eb_shaft", "5. Trục bơm & Ống lót trục (Shaft & Sleeve)", "Trục thép · Ống lót bảo vệ vùng tết chèn",
                "Qua cửa sổ giá đỡ 5040FSJ thấy đoạn trục sáng màu. Đoạn trục đi qua hộp làm kín thường bọc ống lót trục (shaft sleeve) để khi tết chèn mài mòn chỉ cần thay ống lót, không phải thay trục [lý thuyết].",
                "Kiểm tra độ đảo trục, vết mòn/rãnh tại vị trí tết chèn, rãnh then và ren đầu trục."),
            ComponentPart("eb_seal", "6. Làm kín trục (Gland Packing / Mechanical Seal)", "Nắp ép tết 2 bu lông / gu-đông",
                "Cả 5040FSJ (nắp ép tết ô-van 2 bu lông thấy qua cửa sổ) và mô hình cắt bổ (2 gu-đông & đai ốc) đều suy ra dùng tết chèn (gland packing). Một số hộp làm kín có vòng lồng (lantern ring) cấp nước có áp làm mát và chặn khí lọt vào.",
                "Tết chèn khi chạy phải rò nhỏ giọt đều để bôi trơn/làm mát; siết quá chặt làm cháy tết và mòn ống lót."),
            ComponentPart("eb_bearing", "7. Giá đỡ ổ bi & Ổ bi (Bearing Bracket & Bearings)", "Đúc chữ EBARA · Cửa sổ hở · Cốc tra dầu đồng",
                "Thân gang nối vỏ bơm với cụm ổ bi, có chân phụ bắt bu lông xuống bệ. Bên trong có 2 ổ đỡ trục: ổ phía bánh công tác chịu tải hướng kính, ổ phía khớp nối chịu thêm lực dọc trục. Mô hình cắt bổ cắt dọc thấy trục chạy suốt và cốc tra dầu bằng đồng có nắp.",
                "Kiểm tra tiếng ồn, nhiệt độ ổ bi, độ rơ, lượng/chất lượng mỡ hoặc dầu và phớt chắn dầu."),
            ComponentPart("eb_coupling", "8. Khớp nối mặt bích đàn hồi (Flexible Flange Coupling)", "Chốt bọc vòng cao su đỏ · Khe hở giữa 2 mặt bích",
                "Gồm 2 nửa khớp mặt bích bằng gang bắt then trên moay-ơ, nối qua các chốt có vòng cao su đàn hồi màu đỏ (Ảnh 03). Bù lệch nhỏ và giảm va đập nhưng KHÔNG thay thế được căn chỉnh đồng tâm. Mô hình phòng thực hành đang không có tấm che khớp nối — bơm thật trên tàu BẮT BUỘC phải có tấm che!",
                "Kiểm tra vòng cao su đỏ, chốt/đai ốc, khe hở giữa 2 nửa khớp ở 4 vị trí và vết nứt mặt bích."),
            ComponentPart("eb_motor", "9. Động cơ điện 3 pha TEFC", "Cọc U, V, W · Rôto lồng sóc sơn đỏ (cắt bổ)",
                "Động cơ KĐB 3 pha kiểu kín làm mát bằng quạt đuôi (TEFC), có gân tản nhiệt dọc thân, tai cẩu, nhãn mờ và hộp đấu dây tháo nắp. Lưới 50 Hz: 2 cực ≈ 2900 vg/ph, 4 cực ≈ 1450 vg/ph (nhãn mô hình cắt bổ ghi SPEED 1450 → 4 cực, trượt 50 vg/ph so với 1500 vg/ph). Chân động cơ đặt trên bệ nâng cao để thêm/bớt căn đệm khi căn chỉnh.",
                "Kiểm tra nắp hộp đấu dây, điện trở cách điện định kỳ, tai cẩu và quạt làm mát."),
            ComponentPart("eb_baseplate", "10. Bệ máy chung (Common Baseplate)", "Gang đúc · Lỗ khoét tròn & ô-van · 4 bu lông móng",
                "Đỡ chung cả bơm và động cơ để giữ độ đồng tâm. Các lỗ khoét tròn/ô-van giúp giảm khối lượng và thoát nước. Giữa chân vỏ bơm 5040FSJ và bệ có lớp mỏng màu nâu (cần xác nhận có phải shim hay không).",
                "Kiểm tra bu lông móng, chân mềm (soft foot) và vết nứt/cong vênh bệ.")
        ),
        nozzleComparison = listOf(
            NozzleComparisonRow("Vị trí trên 5040FSJ", "Mặt trước vỏ, trên đường tâm trục", "Đỉnh vỏ xoắn ốc, hướng thẳng lên trên"),
            NozzleComparisonRow("Phương dòng chảy", "Song song trục, vào mắt bánh công tác", "Tiếp tuyến với vỏ xoắn ốc"),
            NozzleComparisonRow("Đường kính danh nghĩa", "Thường lớn hơn (50 mm theo ký hiệu)", "Thường nhỏ hơn (40 mm theo ký hiệu)"),
            NozzleComparisonRow("Đồng hồ lắp kèm", "Đồng hồ chân không hoặc áp suất–chân không (compound gauge)", "Đồng hồ áp suất (pressure gauge)"),
            NozzleComparisonRow("Van & phụ kiện ống", "Van chặn, phin lọc hút, (đường biển có hộp van thông biển)", "Van một chiều (sát bơm) rồi đến van chặn"),
            NozzleComparisonRow("Áp suất khi chạy", "Thấp, có thể nhỏ hơn áp suất khí quyển", "Cao")
        ),
        rotationNote =
            "Mẹo nhớ: chất lỏng vào tâm, ra chu vi — cửa thẳng hàng trục là cửa hút. " +
                "Chiều quay bánh công tác phải đi từ phần hẹp buồng xoắn tới phần mở rộng ra cửa đẩy. " +
                "Sau khi đấu điện lại phải chạy nhấp (jog) kiểm tra chiều quay: quay ngược vẫn đẩy được ít nước nhưng Q và H giảm mạnh, đai ốc đầu trục có thể bị nới lỏng.",
        impellerTypes = listOf(
            ImpellerTypeRow("Kín (Closed)", "Có đĩa trước và đĩa sau, hiệu suất cao, cần vòng làm kín ở mắt bánh", "Nước sạch, nước biển (mô hình cắt bổ F102 dùng kiểu này)"),
            ImpellerTypeRow("Nửa hở (Semi-open)", "Chỉ có đĩa sau", "Chất lỏng có cặn"),
            ImpellerTypeRow("Hở (Open)", "Không có đĩa, cánh gắn trực tiếp vào moay-ơ", "Chất lỏng bẩn, có hạt rắn")
        ),
        sealComparisonRows = listOf(
            SealComparisonRow("Cấu tạo", "Các vòng tết sợi tẩm bôi trơn, nén bằng nắp ép tết", "1 vòng quay theo trục + 1 vòng tĩnh, 2 mặt ép bằng lò xo"),
            SealComparisonRow("Rò rỉ khi chạy", "PHẢI có rò nhỏ giọt đều để bôi trơn & làm mát tết", "Gần như không thấy rò"),
            SealComparisonRow("Điều chỉnh", "Siết đều 2 đai ốc nắp ép tết khi máy chạy", "Không điều chỉnh; rò thì phải thay bộ phớt"),
            SealComparisonRow("Hư hỏng hay gặp", "Siết quá chặt gây cháy tết & mòn ống lót; siết lỏng rò nhiều", "Chạy khô làm cháy mặt phớt; cặn làm xước mặt phớt"),
            SealComparisonRow("Bảo dưỡng", "Thay tết định kỳ (so le 90°–120°)", "Thay cả bộ phớt")
        ),
        lanternRingNote = "Một số hộp làm kín có vòng lồng (lantern ring) đặt giữa các vòng tết, nhận nước có áp từ vỏ bơm để bôi trơn, làm mát tết và chặn không khí lọt vào khi áp suất hút thấp [lý thuyết].",
        principleStages = listOf(
            PrincipleStage(1, "Hút vào mắt bánh công tác", "Suction into Impeller Eye", "p_mắt < p_két",
                "Khi bánh công tác quay, áp suất ở mắt bánh giảm thấp hơn áp suất mặt thoáng két hút. Nhờ chênh áp, chất lỏng từ ống hút liên tục chảy vào tâm cánh theo hướng trục."),
            PrincipleStage(2, "Truyền năng lượng trong cánh", "Energy Addition in Vanes", "H_t∞ = (u₂·c₂ᵤ − u₁·c₁ᵤ) / g",
                "Chất lỏng bị cánh đẩy quay và chịu lực ly tâm, đi từ tâm ra chu vi ngoài; cả áp suất và vận tốc tăng dần từ mắt bánh ra mép ngoài cánh."),
            PrincipleStage(3, "Chuyển động năng thành áp năng", "Diffusion in Volute Casing", "Cửa đẩy (Discharge)",
                "Ra khỏi bánh công tác, chất lỏng đi vào buồng xoắn ốc có tiết diện mở rộng dần, vận tốc giảm xuống, động năng chuyển hóa thành áp năng rồi ra cửa đẩy đều, không xung động.")
        ),
        formulaRows = listOf(
            FormulaRow("(1)–(2)", "Phương trình cơ bản Euler", "H_t∞ = (u₂·c₂ᵤ − u₁·c₁ᵤ)/g  |  c₁ᵤ = 0 ⇒ H_t∞ = u₂·c₂ᵤ/g", "u₂ = π·D₂·n / 60 (m/s). Cột áp tăng theo bình phương tốc độ quay n và đường kính D₂. Cột áp thực < lý thuyết do số cánh hữu hạn & tổn thất."),
            FormulaRow("(3)", "Công suất trên trục bơm", "P [kW] = ρ · g · Q · H / (1000 · η)", "ρ: khối lượng riêng (kg/m³), Q: lưu lượng (m³/s), H: cột áp (m), η: hiệu suất bơm (số thập phân)."),
            FormulaRow("(4)", "Cột áp từ hai đồng hồ hút/đẩy", "H ≈ (p_đ − p_h)/(ρ·g) + (c_đ² − c_h²)/(2g) + Δz", "Đồng hồ chân không ở cửa hút cho giá trị âm. Khi 2 cửa khác đường kính như 5040FSJ (50/40 mm) thì thành phần động năng (c_đ²−c_h²)/(2g) ≠ 0!"),
            FormulaRow("(5)–(7)", "Luật tương tự (Affinity Laws)", "Q₂/Q₁ = n₂/n₁  |  H₂/H₁ = (n₂/n₁)²  |  P₂/P₁ = (n₂/n₁)³", "Giữ nguyên đường kính cánh D₂ khi thay đổi số vòng quay n bằng biến tần (VFD)."),
            FormulaRow("(8)", "Độ dự trữ chống xâm thực (NPSHa)", "NPSHa = p_a/(ρ·g) ± h_s − h_f − p_v/(ρ·g) > NPSHr", "Dấu (+) khi mặt thoáng két hút cao hơn tâm bơm; dấu (−) khi bơm đặt cao hơn mặt thoáng. Giữ khoảng dự trữ theo OEM hoặc ANSI/HI 9.6.1.")
        ),
        characteristicBullets = listOf(
            "Cột áp H lớn nhất khi Q = 0 (đóng van đẩy) và giảm dần khi Q tăng.",
            "Công suất P nhỏ nhất tại Q = 0 và tăng theo Q → khởi động bơm hướng kính khi van đẩy ĐÓNG hoặc hé mở để giảm dòng khởi động (nhưng KHÔNG chạy lâu khi van đóng vì nước nóng lên).",
            "Hiệu suất η đạt cực đại tại điểm thiết kế BEP (Best Efficiency Point); chạy lâu xa BEP gây rung, nóng, mòn và xâm thực.",
            "NPSHr do nhà chế tạo cung cấp trên đường đặc tính và TĂNG khi lưu lượng Q tăng.",
            "Điểm làm việc là giao điểm giữa đường đặc tính bơm và đường đặc tính hệ thống (tĩnh + tổn thất ∝ Q²)."
        ),
        flowControlRows = listOf(
            FlowControlRow("Tiết lưu van đẩy", "Thay đổi đường đặc tính hệ thống", "Đơn giản, phổ biến trên tàu, tốn năng lượng. TUYỆT ĐỐI không tiết lưu bằng van hút!"),
            FlowControlRow("Thay đổi tốc độ quay", "Thay đổi đường đặc tính bơm (biến tần VFD)", "Tiết kiệm năng lượng nhất (P ∝ n³)"),
            FlowControlRow("Đường hồi (by-pass)", "Cho một phần chất lỏng quay về phía hút", "Tốn năng lượng, dùng để bảo vệ bơm khi lưu lượng quá nhỏ"),
            FlowControlRow("Gọt bánh công tác", "Giảm đường kính D₂ (thay đổi vĩnh viễn)", "Chỉ làm một lần khi bơm thừa cột áp")
        ),
        affinityExample = "Ví dụ luật tương tự: Giảm số vòng quay 10% (n₂/n₁ = 0,90) ⇒ Q còn 90% (−10%), H còn 81% (−19%), P còn 72,9% (−27%). Giảm còn 80% ⇒ P còn 0,8³ ≈ 51%!",
        couplingModesNote =
            "• Ghép song song: hai bơm cùng hút & đẩy vào ống chung (cùng H thì cộng Q) — dùng tăng lưu lượng (vd bơm ballast). Lưu lượng thực luôn < Q₁+Q₂ vì tổn thất ống chung tăng theo Q².\n" +
                "• Ghép nối tiếp: chất lỏng qua bơm 1 rồi vào bơm 2 (cùng Q thì cộng H) — dùng tăng cột áp.",
        cavitationSigns = listOf(
            "Tiếng ồn lạo xạo như có sỏi chạy trong bơm.",
            "Rung động tăng mạnh.",
            "Kim đồng hồ áp suất đẩy và kim ampe kế dao động liên tục.",
            "Lưu lượng Q và cột áp H giảm; nặng có thể mất dòng.",
            "Khi tháo: mép vào cánh (ngay sau mắt bánh công tác) bị rỗ ăn sâu thành dạng tổ ong."
        ),
        cavitationCauses = listOf(
            CavitationCauseRow("Phin lọc hút bẩn, tắc", "Vệ sinh phin lọc định kỳ, theo dõi đồng hồ chân không"),
            CavitationCauseRow("Van hút mở không hết hoặc tiết lưu bằng van hút", "Mở hết van hút, chỉ điều chỉnh lưu lượng bằng van đẩy"),
            CavitationCauseRow("Nhiệt độ chất lỏng cao (p_v tăng)", "Bố trí bơm thấp hơn két, giữ nhiệt độ trong giới hạn thiết kế"),
            CavitationCauseRow("Độ cao hút lớn, mức két hút thấp", "Giữ mức két đủ cao, đặt bơm thấp"),
            CavitationCauseRow("Ống hút dài, nhỏ, nhiều cút", "Thiết kế ống hút ngắn, thẳng, đường kính đủ lớn"),
            CavitationCauseRow("Chạy Q lớn hơn thiết kế (NPSHr tăng)", "Đưa điểm làm việc về gần BEP"),
            CavitationCauseRow("Hộp van thông biển tắc, tàu lắc lộ cửa hút", "Vệ sinh hộp thông biển (sea chest), dùng cửa hút thấp")
        ),
        cavitationDistinction = "Cần phân biệt xâm thực với 2 hiện tượng biểu hiện tương tự: (1) Không khí lọt vào đường hút qua mối nối/tết chèn; (2) Tuần hoàn ngược khi bơm chạy ở lưu lượng quá nhỏ.",
        primingMethods = listOf(
            "Bơm đặt thấp hơn mặt chất lỏng trong két: mở van hút, mở van xả khí ở đỉnh vỏ (trên mô hình cắt bổ là van đồng núm vặn khía) cho tới khi nước chảy liên tục không bọt khí rồi đóng.",
            "Bơm đặt cao hơn mặt chất lỏng: dùng van một chiều ở đầu ống hút (van đáy) để đổ đầy, hoặc dùng thiết bị mồi chân không (bơm chân không vòng nước, ejector, bơm piston mồi).",
            "KHÔNG chạy bơm khô: gây cháy tết chèn/phớt cơ khí và có thể làm kẹt vòng làm kín."
        ),
        preStartSteps = listOf(
            "1. Kiểm tra bơm, động cơ, khớp nối, tấm che khớp nối, bu lông bệ; dọn dụng cụ/giẻ lau quanh máy.",
            "2. Kiểm tra mỡ hoặc dầu bôi trơn ổ bi theo loại bơm.",
            "3. Quay thử trục bằng tay qua khớp nối (CHỈ khi đã cắt điện): trục quay nhẹ, đều, không kẹt.",
            "4. Mở hoàn toàn van hút; kiểm tra các van trên đường đẩy theo sơ đồ hệ thống.",
            "5. Mồi bơm và xả khí qua van đỉnh vỏ cho đến khi chất lỏng chảy ra liên tục không bọt.",
            "6. Đóng van đẩy hoặc chỉ hé mở (bơm hướng kính).",
            "7. Kiểm tra nước làm mát hoặc nước chèn cho hộp làm kín (nếu có).",
            "8. Kiểm tra cấp điện và tín hiệu sẵn sàng trên bảng điều khiển."
        ),
        startRunSteps = listOf(
            "1. Khởi động động cơ. Nếu là lần đầu sau khi đấu điện: chạy nhấp (jog) để kiểm tra chiều quay.",
            "2. Theo dõi đồng hồ áp suất đẩy: áp phải tăng ngay lên giá trị ứng với van đẩy đóng. Không tăng là chưa mồi được hoặc quay ngược chiều.",
            "3. Mở từ từ van đẩy đến vị trí làm việc. Không chạy lâu khi van đẩy đóng vì chất lỏng trong vỏ bị nóng lên.",
            "4. Theo dõi trong ca: áp hút/đẩy ổn định, ampe ≤ định mức, tết chèn rò nhỏ giọt đều (phớt không rò), nhiệt độ ổ bi/motor bình thường, không rung/ồn lạ."
        ),
        stopSteps = listOf(
            "1. Đóng từ từ van đẩy (tránh sốc thủy lực / búa nước).",
            "2. Dừng động cơ điện.",
            "3. Đóng van hút nếu bơm dừng lâu hoặc chuẩn bị sửa chữa.",
            "4. Với bơm nước biển dừng lâu hoặc thời tiết rất lạnh: xả cạn nước trong vỏ bơm."
        ),
        alignmentReasons = listOf(
            "Lệch song song (offset/parallel misalignment): hai đường tâm song song nhưng cách nhau một khoảng.",
            "Lệch góc (angular misalignment): hai đường tâm cắt nhau dưới một góc (xét trên cả mặt phẳng đứng & ngang).",
            "Lệch trục gây rung mạnh ở tần số GẤP 2 LẦN tần số quay (2×RPM, nhất là dọc trục), nóng/hỏng ổ bi, mòn nhanh vòng cao su khớp nối, rò tết/phớt và có thể nứt trục."
        ),
        alignmentMethods = listOf(
            AlignmentMethodRow("Thước thẳng & thước lá", "Đặt lên vành 2 nửa khớp, đo khe hở mặt bích", "Thấp", "Căn sơ bộ, bơm nhỏ tốc độ thấp"),
            AlignmentMethodRow("Đồng hồ so vành & mặt (rim & face)", "Giá kẹp 1 trục, đo vành và mặt nửa khớp kia", "Khá", "Phổ biến nhất trên tàu"),
            AlignmentMethodRow("Đồng hồ so đảo ngược (reverse dial)", "2 đồng hồ so đo vành theo hai chiều", "Cao", "Khoảng cách giữa 2 khớp lớn"),
            AlignmentMethodRow("Laser", "Đầu phát/thu laser gắn trên 2 trục", "Cao, tự tính", "Xưởng, tàu có trang bị")
        ),
        dialIndicatorSteps = listOf(
            "1. Cắt điện, khóa và treo biển cấm đóng điện (LOTO) cho động cơ.",
            "2. Tháo tấm che khớp nối và chốt nối 2 nửa khớp để hai trục quay độc lập.",
            "3. Kiểm tra CHÂN MỀM (soft foot): đặt đồng hồ so ở từng chân động cơ, nới lần lượt từng bu lông; chân làm kim dịch rõ phải bù căn đệm trước khi căn chỉnh.",
            "4. Căn sơ bộ bằng thước thẳng và thước lá.",
            "5. Gắn giá kẹp đồng hồ so lên nửa khớp phía bơm (máy cố định); 1 đồng hồ chạm vành ngoài, 1 chạm mặt đầu nửa khớp động cơ.",
            "6. Kiểm tra độ võng giá kẹp (bracket sag) trước khi đo.",
            "7. Đặt 2 đồng hồ về 0 tại 12h. Quay 2 trục cùng nhau, ghi số 3h, 6h, 9h. Kiểm tra hợp lệ: (12 + 6) ≈ (3 + 9).",
            "8. Mặt phẳng đứng: Lệch song song = (vành 6h − 12h)/2; Độ dốc góc = (mặt 6h − 12h)/D. Căn đệm chân = lệch song song + độ dốc × khoảng cách tới chân.",
            "9. Thêm/bớt căn đệm sạch, phẳng dưới chân ĐỘNG CƠ (giữ cố định bơm đã nối ống); tránh chồng quá nhiều lá mỏng.",
            "10. Hiệu chỉnh mặt phẳng ngang theo số chỉ 3h và 9h bằng dịch ngang động cơ (vít đẩy nếu có).",
            "11. Siết bu lông chân theo trình tự chéo, đo lại toàn bộ cho tới khi đạt dung sai OEM (tốc độ càng cao dung sai càng nhỏ).",
            "12. Lắp chốt khớp, tấm che, ghi biên bản căn chỉnh (trước/sau) và xét thêm giãn nở nhiệt nếu chạy chất lỏng nóng."
        ),
        clearanceChecks = listOf(
            ClearanceCheckRow("Khe hở vòng làm kín", "Panme ngoài/trong hoặc thước cặp", "Đo Ø trong vòng vỏ & Ø ngoài cổ mắt bánh tại nhiều vị trí; khe hướng kính = hiệu 2 Ø", "Khe lắp ráp & giới hạn OEM"),
            ClearanceCheckRow("Khe hở 2 nửa khớp nối", "Thước lá", "Đo ở 4 vị trí 12, 3, 6, 9h; chênh lệch chỉ ra lệch góc", "Sổ tay hãng khớp nối"),
            ClearanceCheckRow("Độ đảo hướng kính trục", "Đồng hồ so", "Quay trục, đọc tại đoạn lắp ống lót và đầu trục", "Sổ tay OEM"),
            ClearanceCheckRow("Độ đảo bánh công tác", "Đồng hồ so", "Đo ở cổ mắt bánh khi lắp trên trục", "Sổ tay OEM"),
            ClearanceCheckRow("Khe hở dọc trục (axial float)", "Đồng hồ so", "Đẩy trục về hai phía, đọc độ dịch chuyển", "Sổ tay OEM"),
            ClearanceCheckRow("Độ mòn ống lót trục", "Panme", "Đo Ø tại vùng tết chèn so với vùng không mòn", "Thay khi có rãnh mòn rõ"),
            ClearanceCheckRow("Chân mềm (soft foot)", "Đồng hồ so", "Nới từng bu lông chân, đọc độ dịch chuyển", "Phải xử lý trước khi căn chỉnh")
        ),
        maintenanceRows = listOf(
            MaintenanceRow("Kiểm tra rò rỉ & chỉnh tết chèn", "Hàng ngày khi bơm chạy"),
            MaintenanceRow("Nghe ồn, rung, nhiệt độ ổ bi", "Hàng ngày khi bơm chạy"),
            MaintenanceRow("Vệ sinh phin lọc hút", "Theo chênh áp hoặc kế hoạch"),
            MaintenanceRow("Bổ sung / thay mỡ, dầu ổ bi", "Theo giờ chạy trong sổ tay"),
            MaintenanceRow("Thay tết chèn", "Khi siết hết hành trình nắp ép mà vẫn rò nhiều"),
            MaintenanceRow("Kiểm tra khớp nối, căn chỉnh đồng tâm", "Theo kế hoạch bảo dưỡng và khi rung tăng"),
            MaintenanceRow("Tháo kiểm tra bánh công tác, vòng làm kín", "Theo kế hoạch hoặc khi Q, H giảm"),
            MaintenanceRow("Đo điện trở cách điện động cơ", "Theo kế hoạch bộ phận điện")
        ),
        repackingSteps = listOf(
            "1. Cắt điện, khóa, treo biển (LOTO). Đóng van hút/đẩy, xả áp & xả cạn vỏ bơm.",
            "2. Tháo đai ốc, kéo nắp ép tết ra.",
            "3. Dùng móc lấy tết chuyên dùng rút hết các vòng cũ; lấy vòng lồng (nếu có) và nhớ vị trí.",
            "4. Vệ sinh sạch hộp làm kín, kiểm tra vết xước ống lót trục.",
            "5. Cắt vòng tết mới đúng kích thước bằng cách quấn quanh trục cùng Ø (mối vát/vuông).",
            "6. Lắp từng vòng bằng ống đẩy ép xuống đáy hộp; mối cắt 2 vòng liền kề lệch nhau 90°–120°; đặt vòng lồng đúng vị trí lỗ cấp nước.",
            "7. Lắp nắp ép tết, siết đều hai đai ốc BẰNG TAY, không siết chặt.",
            "8. Khi chạy: để rò nhiều lúc đầu rồi siết dần từng chút đều hai bên, chờ ổn định mới siết tiếp tới khi rò nhỏ giọt đều (ấm tay bình thường; nóng không đặt tay được là quá chặt)."
        ),
        disassemblySteps = listOf(
            "1. Cắt điện, khóa, treo biển LOTO; đóng van hút/đẩy, xả áp và xả cạn.",
            "2. Tháo tấm che và chốt khớp nối; đánh dấu vị trí tương đối 2 nửa khớp.",
            "3. Tháo đồng hồ, ống phụ và bu lông chân giá đỡ ổ bi.",
            "4. Tháo vòng bu lông giữa vỏ bơm và giá đỡ ổ bi, rút cụm quay ra (dịch động cơ nếu thiếu khoảng trống).",
            "5. Giữ trục, tháo đai ốc đầu trục (lưu ý chiều ren!), tháo bánh công tác và then.",
            "6. Tháo nắp vỏ sau, hộp làm kín và ống lót trục.",
            "7. Tháo nửa khớp nối bằng vam, tháo nắp ổ bi, ép trục cùng ổ bi ra khỏi giá đỡ.",
            "8. Vệ sinh, đo kiểm theo bảng khe hở, lập biên bản. Lắp ngược lại, thay gioăng/O-ring mới, quay thử nhẹ bằng tay rồi căn chỉnh trước khi chạy thử."
        ),
        diagnosticCases = listOf(
            DiagnosticCase("Bơm chạy nhưng không lên nước, áp đẩy không tăng", "Chưa mồi/mồi chưa hết khí; van hút đóng; quay ngược chiều; ống hút lọt khí; phin tắc; độ cao hút quá lớn", "Dừng bơm, mồi lại, kiểm tra van, chiều quay, phin lọc và mối nối ống hút", "Mục 14"),
            DiagnosticCase("Lưu lượng, áp suất thấp hơn bình thường", "Khe hở vòng làm kín lớn; bánh công tác mòn/bám cặn; phin bẩn; khí lọt qua tết; vòng quay thấp", "Vệ sinh phin, kiểm tết chèn, tháo kiểm bánh công tác và vòng làm kín", "Mục 14"),
            DiagnosticCase("Bơm mất nước sau một thời gian chạy", "Lọt khí đường hút/tết chèn; mức két hút tụt thấp; xâm thực", "Kiểm tra kín đường hút, mức két và điều kiện hút", "Mục 14"),
            DiagnosticCase("Động cơ quá tải, dòng điện cao", "Lưu lượng lớn hơn thiết kế (van đẩy mở quá/vỡ ống); ρ hoặc độ nhớt cao; tết quá chặt; cọ sát; lệch trục; mất pha", "Tiết lưu bớt van đẩy, nới tết, kiểm quay tay, căn chỉnh, kiểm tra điện", "Mục 14"),
            DiagnosticCase("Rung và ồn lớn", "Lệch trục (2×RPM); bánh mất cân bằng/dị vật; ổ bi hỏng; lỏng bu lông bệ; xâm thực; chạy xa BEP", "Kiểm tra bu lông, căn chỉnh, ổ bi và điều kiện hút", "Mục 14"),
            DiagnosticCase("Tiếng lạo xạo như sỏi, áp suất dao động", "Hiện tượng xâm thực (cavitation)", "Mở hết van hút, vệ sinh phin lọc, giảm lưu lượng, kiểm nhiệt độ chất lỏng", "Mục 8 & 14"),
            DiagnosticCase("Ổ bi nóng", "Thiếu/thừa mỡ, mỡ bẩn; ổ bi hỏng; lệch trục; lực dọc trục lớn", "Kiểm tra bôi trơn, căn chỉnh, thay ổ bi", "Mục 14"),
            DiagnosticCase("Tết chèn rò nhiều", "Tết mòn, siết chưa đủ, ống lót trục mòn, trục đảo", "Siết đều, thay tết, thay ống lót, kiểm độ đảo trục", "Mục 14"),
            DiagnosticCase("Tết chèn nóng, bốc khói", "Siết quá chặt; thiếu nước bôi trơn tết; chạy khô", "Nới nắp ép tết, kiểm tra nước chèn, không chạy khô", "Mục 14"),
            DiagnosticCase("Phớt cơ khí rò", "Mặt phớt xước, nứt do chạy khô/cặn; vòng chữ O hỏng", "Thay cả bộ phớt, tìm và xử lý nguyên nhân chạy khô", "Mục 14")
        ),
        safetyRules = listOf(
            "Trước mọi công việc tháo lắp, căn chỉnh, thay tết: cắt điện, khóa và treo biển cấm đóng điện (LOTO) tại bảng điện; kiểm tra không còn khả năng khởi động từ xa/tự động.",
            "Đóng van hút và van đẩy, xả hết áp suất và chất lỏng trước khi nới bu lông vỏ bơm hoặc nắp ép tết.",
            "Không chạm vào khớp nối, trục đang quay. Khớp nối BẮT BUỘC có tấm che khi bơm làm việc.",
            "Không chạy bơm khô, không chạy lâu khi van đẩy đóng hoàn toàn.",
            "Khi điều chỉnh tết chèn lúc bơm đang chạy: giữ tay, tóc, quần áo cách xa trục; dùng cờ lê đúng cỡ.",
            "Bơm nước biển/hút khô có thể chứa nước bẩn, dầu: mang găng tay, kính bảo hộ.",
            "Riêng mô hình phòng thực hành: bơm nặng và đặt sát sàn, KHÔNG đứng lên bệ, KHÔNG dùng tay kéo trục khi có người khác thao tác ở khớp nối."
        ),
        regulations = listOf(
            RegulationRow("Hệ thống hút khô", "Số lượng, bố trí bơm; bơm ly tâm hút khô BẮT BUỘC có thiết bị tự mồi", "SOLAS Ch. II-1, Reg. 35-1"),
            RegulationRow("Bơm cứu hỏa", "Số lượng, nguồn động lực, bố trí bơm cứu hỏa chính và sự cố", "SOLAS Ch. II-2, Reg. 10 & FSS Code"),
            RegulationRow("Bảo dưỡng kế hoạch", "Thiết bị phải bảo dưỡng theo kế hoạch và lưu hồ sơ", "ISM Code, Part A Sec. 10"),
            RegulationRow("Đăng kiểm", "Yêu cầu chế tạo, thử và kiểm tra bơm trên tàu", "Quy phạm VR, NK, DNV...")
        ),
        verifyOnMachine = listOf(
            VerifyOnMachineRow("5040FSJ: thông số Q, H, n, P & ký hiệu", "Lau sạch nhãn bơm, chụp vuông góc không flash, tra catalogue EBARA"),
            VerifyOnMachineRow("5040FSJ: đường kính cửa hút/đẩy", "Đo Ø trong hai mặt bích bằng thước cặp"),
            VerifyOnMachineRow("5040FSJ: thông số động cơ (P, U, I, n, IP)", "Đọc trực tiếp nhãn động cơ"),
            VerifyOnMachineRow("5040FSJ: kiểu làm kín & vòng lồng", "Tháo nắp ép tết hoặc xem sổ tay"),
            VerifyOnMachineRow("5040FSJ: kiểu ổ bi & bôi trơn", "Xem sổ tay hoặc tháo nắp ổ bi"),
            VerifyOnMachineRow("5040FSJ: kiểu bánh công tác & vòng làm kín", "Tháo kiểm tra"),
            VerifyOnMachineRow("5040FSJ: kiểu khớp nối & số chốt", "Quan sát, đếm tại máy"),
            VerifyOnMachineRow("5040FSJ: lớp mỏng màu nâu dưới chân vỏ", "Xác nhận có phải căn đệm (shim) không [Ảnh 11]"),
            VerifyOnMachineRow("5040FSJ: mũi tên chiều quay trên vỏ", "Quan sát trực tiếp trên vỏ bơm"),
            VerifyOnMachineRow("5040FSJ: lỗ ren trên đỉnh vỏ & chữ đúc mờ", "Quan sát tại máy [Ảnh 04, 08, 11]"),
            VerifyOnMachineRow("Cắt bổ F102: các dòng MODEL, QUANT, DATE & nhãn motor", "Lau sạch nhãn, chụp vuông góc không flash [Ảnh 25]"),
            VerifyOnMachineRow("Cắt bổ F102: kiểu ổ & cốc tra dầu/mỡ", "Quan sát trực tiếp"),
            VerifyOnMachineRow("Cắt bổ F102: có vòng làm kín rời không", "Quan sát mặt cắt tại máy [Ảnh 24]"),
            VerifyOnMachineRow("Cắt bổ F102: tấm đứng mang nhãn", "Kiểm tra có phải phần còn lại tấm che khớp [Ảnh 17, 19]"),
            VerifyOnMachineRow("Hai mã QR đã dán", "Quét thử bằng app, đối chiếu với 02-bom-ly-tam#bom-5040fsj & #mo-hinh-cat-bo")
        ),
        glossaryRows = sharedGlossary,
        observationTasks = listOf(
            ObservationTask("eb_t1", "1. [5040FSJ] Phân biệt cửa hút & cửa đẩy", "Đứng trước bơm, chỉ rõ cửa hút/đẩy, giải thích vì sao và đo Ø trong hai mặt bích kiểm chứng 50/40 mm."),
            ObservationTask("eb_t2", "2. [5040FSJ] Đọc ký hiệu đúc & nhãn máy", "Tìm ký hiệu 5040FSJ trên vỏ, EBARA trên giá đỡ; ghi lại phần đọc được trên nhãn bơm và nhãn động cơ."),
            ObservationTask("eb_t3", "3. [5040FSJ] Nhận dạng làm kín trục qua cửa sổ", "Nhìn qua cửa sổ giá đỡ ổ bi, chỉ trục, nắp ép tết và 2 bu lông ép tết; kết luận kiểu làm kín."),
            ObservationTask("eb_t4", "4. [5040FSJ] Xác định chiều quay từ buồng xoắn", "Dựa vào hướng mở rộng vỏ xoắn ốc để chỉ chiều quay đúng; kiểm tra có mũi tên trên vỏ không."),
            ObservationTask("eb_t5", "5. [5040FSJ] Kiểm tra khớp nối & thước lá", "Đếm số chốt khớp nối, kiểm vòng cao su đỏ; đo khe hở 2 nửa khớp ở 4 vị trí 12/3/6/9h."),
            ObservationTask("eb_t6", "6. [5040FSJ] Kiểm tra lệch song song sơ bộ", "Đặt thước thẳng lên vành 2 nửa khớp ở vị trí trên và bên cạnh, nhận xét độ lệch song song."),
            ObservationTask("eb_t7", "7. [5040FSJ] Đo đồng hồ so vành & mặt (có GV)", "Dưới hướng dẫn GV, gá đồng hồ so đo 4 vị trí 12/3/6/9h và kiểm tra (12+6) ≈ (3+9)."),
            ObservationTask("eb_t8", "8. [5040FSJ] Xác định vị trí chân mềm & shim", "Chỉ vị trí chân mềm có thể xuất hiện và nơi đặt căn đệm dưới chân động cơ."),
            ObservationTask("eb_t9", "9. [5040FSJ] Vẽ sơ đồ lắp cho hệ thống nước biển", "Liệt kê van chặn, van một chiều, phin lọc, compound gauge, hộp thông biển cần thiết khi lắp thật."),
            ObservationTask("eb_t10", "10. [Cắt bổ] Lần theo đường dòng chảy", "Dùng tay chỉ dòng từ cửa hút → mắt bánh → rãnh cánh → buồng xoắn → cửa đẩy; chỉ vùng áp thấp nhất & cao nhất."),
            ObservationTask("eb_t11", "11. [Cắt bổ] Đối chiếu chi tiết bên trong", "Chỉ đĩa trước, đĩa sau, đai ốc chụp, khe vòng làm kín, hộp tết, nắp ép, van xả khí đồng, cốc tra dầu đồng."),
            ObservationTask("eb_t12", "12. [Cắt bổ] Động cơ & tính số cực từ SPEED 1450", "Chỉ stato, cuộn đồng, rôto lồng sóc đỏ, vòng ngắn mạch, ổ đỡ, quạt; giải thích vì sao 1450 vg/ph ở 50 Hz là 4 cực.")
        )
    )

    private val contentEn = contentVi.copy(
        isEnglish = true,
        titleMain = EQUIPMENT_NAME_EN,
        titleSecondary = "Full EBARA 5040FSJ Unit & F102 Cutaway Model",
        summaryOverview =
            "The Marine Engineering lab houses two EBARA (Japan) single-stage end-suction centrifugal pumps: " +
                "(1) Full EBARA 5040FSJ unit (QR: 02-bom-ly-tam#bom-5040fsj) for external ID, flange sizing, and shaft alignment practice; " +
                "(2) EBARA Cutaway model (QR: 02-bom-ly-tam#mo-hinh-cat-bo, red cut faces) showing internal closed impeller, stuffing box, bearings, and TEFC motor.",
        disclaimerNote =
            "Draft v0.3 pending lecturer approval. The two units differ in generation and size — NEVER apply the cutaway nameplate (HEAD 16 m, SPEED 1450) to the 5040FSJ pump. " +
                "Misspelled sign \"CENTRIFUGEL PUMP\" should be corrected to \"CENTRIFUGAL PUMP\".",
        voiceScript5040 = voiceScriptEn5040,
        voiceScriptCutaway = voiceScriptEnCutaway,
        separationNote =
            "Both units are single-stage end-suction pumps but differ in generation and size. " +
                "Do NOT use cutaway ratings (NO 25337, HEAD 16 m, SPEED 1450) for the 5040FSJ pump. Start at the full 5040FSJ unit, then inspect internals on the cutaway model."
    )

    val AI_KNOWLEDGE_SECTION: String = """
        HỒ SƠ TRI THỨC ĐÃ CẬP NHẬT – THIẾT BỊ #2: BƠM LY TÂM EBARA (V0.3 – HAI THIẾT BỊ RIÊNG BIỆT):
        - QUY TẮC BẮT BUỘC: Tài liệu mô tả 02 thiết bị EBARA (Nhật Bản) khác đời máy và khác kích thước — TUYỆT ĐỐI không dùng thông số nhãn mô hình cắt bổ cho bơm 5040FSJ và ngược lại! Khi trả lời về chi tiết/thông số phải nói rõ của thiết bị nào. Với mục ghi [suy ra] hoặc [cần xác nhận] phải nêu rõ chưa xác nhận tại máy. Nếu câu hỏi ngoài tài liệu, trả lời: "Tài liệu của thiết bị này chưa có nội dung đó, em hãy hỏi giảng viên phụ trách phòng thực hành."
        - THIẾT BỊ 2A: BƠM EBARA 5040FSJ NGUYÊN CHIẾC (QR: 02-bom-ly-tam#bom-5040fsj):
          * Bơm ly tâm 1 cấp, 1 cửa hút, hút đầu trục (end-suction), vỏ xoắn ốc gang đúc có gân tăng cứng; đúc nổi "5040FSJ" trên vỏ [thấy trên ảnh] và "EBARA" trên giá đỡ ổ bi.
          * Ký hiệu 5040FSJ: 50 mm hút, 40 mm đẩy, FS hút đầu trục [suy ra]. Cửa hút ở tâm trục mặt trước; cửa đẩy thẳng lên đỉnh vỏ (4 bu lông).
          * Làm kín trục: tết chèn (gland packing) — qua cửa sổ giá đỡ thấy nắp ép tết ô-van 2 bu lông [suy ra].
          * Khớp nối mặt bích đàn hồi (pin & bush cao su đỏ) — mô hình thực hành KHÔNG có tấm che (bơm thật trên tàu BẮT BUỘC lắp tấm che).
          * Động cơ KĐB 3 pha kiểu kín làm mát quạt (TEFC) đặt trên bệ nâng cao thuộc bệ gang chung có lỗ khoét.
          * Lưu lượng Q, cột áp H, tốc độ n, công suất P: [chưa có] vì nhãn mờ. Dưới chân vỏ có lớp mỏng màu nâu nghi là shim [suy ra]. Biển treo sai chính tả "CENTRIFUGEL PUMP" → "CENTRIFUGAL PUMP".
          * Tình trạng: trưng bày, để hở mặt bích, không nối ống, không chạy được.
        - THIẾT BỊ 2B: MÔ HÌNH CẮT BỔ EBARA (QR: 02-bom-ly-tam#mo-hinh-cat-bo):
          * Mặt cắt sơn đỏ, thân ngoài xanh công nghiệp; đúc nổi "F102" dưới giá đỡ ổ trục.
          * Nhãn đọc được: "エバラポンプ", TOKYO EBARA CORPORATION JAPAN, NO 25337, HEAD 16 m, SPEED 1450 (MODEL/QUANT/DATE mờ).
          * Bánh công tác kiểu kín (closed): đĩa trước & đĩa sau sơn đỏ, đai ốc đầu trục dạng chụp.
          * Hộp làm kín nắp ép tết 2 gu-đông & đai ốc; giá đỡ cắt dọc lộ trục + 2 ổ + cốc tra dầu bằng đồng; van xả khí bằng đồng núm vặn khía trên đỉnh vỏ.
          * Động cơ cắt hở lộ stato, cuộn đồng, rôto lồng sóc sơn đỏ có cánh vòng ngắn mạch, cọc U-V-W, quạt nhiều cánh đuôi (tháo chụp quạt). SPEED 1450 ở 50 Hz ⇒ động cơ 4 cực (tốc độ đồng bộ 1500 vg/ph, độ trượt 50 vg/ph).
          * Biển treo sai: "CUTTING MODEL: CENTRIFUGEL PUMP" → "CENTRIFUGAL PUMP".
        - CÔNG THỨC CHÍNH:
          (1) Euler: H_t∞ = (u₂·c₂ᵤ − u₁·c₁ᵤ)/g; c₁ᵤ=0 ⇒ u₂·c₂ᵤ/g với u₂ = π·D₂·n/60.
          (3) Công suất trục: P [kW] = ρ·g·Q·H / (1000·η) (Q tính m³/s).
          (4) Cột áp 2 đồng hồ: H ≈ (p_đ − p_h)/(ρ·g) + (c_đ² − c_h²)/(2g) + Δz (lưu ý c_đ ≠ c_h khi cửa hút 50mm > đẩy 40mm!).
          (5)–(7) Luật tương tự: Q₂/Q₁ = n₂/n₁; H₂/H₁ = (n₂/n₁)²; P₂/P₁ = (n₂/n₁)³ (giảm n 10% ⇒ Q−10%, H−19%, P−27%; giảm còn 80% ⇒ P còn ~51%).
          (8) NPSHa = p_a/(ρ·g) ± h_s − h_f − p_v/(ρ·g) > NPSHr (+ dự trữ theo OEM / ANSI/HI 9.6.1).
        - NGUYÊN LÝ, ĐIỀU CHỈNH & GHÉP BƠM:
          * H lớn nhất tại Q=0; P nhỏ nhất tại Q=0 ⇒ khởi động bơm hướng kính khi van đẩy đóng/hé mở (không chạy lâu khi đóng). Tuyệt đối KHÔNG tiết lưu bằng van hút!
          * Bơm không tự mồi (ρ khí nhỏ hơn nước ~800 lần). Bơm ly tâm hút khô bắt buộc có tự mồi (SOLAS Ch. II-1 Reg. 35-1).
          * Ghép song song tăng Q (thực tế < Q₁+Q₂ do h_f ∝ Q²); ghép nối tiếp tăng H.
          * Thứ tự van đẩy từ bơm ra: van một chiều → van chặn. Cửa hút lắp đồng hồ chân không/compound gauge.
        - CĂN CHỈNH ĐỒNG TÂM (SHAFT ALIGNMENT):
          * Lệch trục (song song & góc) gây rung ở tần số 2×RPM (nhất là dọc trục).
          * Luôn kiểm tra và bù CHÂN MỀM (soft foot) trước; dịch chuyển ĐỘNG CƠ (giữ bơm cố định nối ống).
          * Đồng hồ so vành & mặt (rim & face): quay 12/3/6/9h, kiểm tra (12+6) ≈ (3+9). Lệch song song = (vành 6−12)/2; độ dốc = (mặt 6−12)/D.
        - BẢO DƯỠNG & THAY TẾT:
          * Thay tết 8 bước: mối cắt lệch 90°–120°, đặt vòng lồng đúng lỗ cấp nước, siết tay ban đầu rồi siết dần tới rò nhỏ giọt đều.
          * 10 sự cố: không lên nước, Q/H thấp, mất nước sau khi chạy, motor quá tải, rung ồn, xâm thực (lạo xạo như sỏi), ổ bi nóng, tết rò nhiều, tết nóng/khói, phớt cơ khí rò.
        - AN TOÀN: LOTO trước mọi tháo lắp/căn chỉnh; đóng van hút/đẩy & xả áp; lắp tấm che khớp nối khi chạy; không chạy khô; riêng mô hình thực hành không đứng lên bệ, không kéo tay trục khi người khác thao tác ở khớp nối.
    """.trimIndent()
}

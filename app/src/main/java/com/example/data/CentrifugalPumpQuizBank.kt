package com.example.data

object CentrifugalPumpQuizBank {

    val questions: List<QuizQuestion> = listOf(
        // === 25 CÂU TỰ KIỂM TRA TỪ TÀI LIỆU EBARA v0.3 ===
        QuizQuestion(
            id = "cp_q1",
            equipmentId = CentrifugalPumpCatalog.EQUIPMENT_ID,
            category = QuizCategory.IDENTIFICATION,
            question = "Trên bơm EBARA 5040FSJ, cửa hút nằm ở đâu?",
            options = listOf(
                "Đỉnh vỏ, hướng lên trên",
                "Mặt trước vỏ, trên đường tâm trục",
                "Mặt sau giá đỡ ổ bi",
                "Dưới đáy vỏ"
            ),
            correctIndex = 1,
            explanation = "Bơm hút đầu trục (end-suction) nhận chất lỏng theo hướng trục vào mắt bánh công tác ở mặt trước vỏ bơm.",
            qaRef = "PDF v0.3 · Câu 1"
        ),
        QuizQuestion(
            id = "cp_q2",
            equipmentId = CentrifugalPumpCatalog.EQUIPMENT_ID,
            category = QuizCategory.IDENTIFICATION,
            question = "Theo cách đặt tên thường dùng của EBARA, số 50 và 40 trong ký hiệu 5040FSJ chỉ gì?",
            options = listOf(
                "Lưu lượng và cột áp",
                "Công suất và số vòng quay",
                "Đường kính danh nghĩa cửa hút và cửa đẩy",
                "Số hiệu bánh công tác"
            ),
            correctIndex = 2,
            explanation = "50 mm là đường kính danh nghĩa cửa hút, 40 mm là đường kính danh nghĩa cửa đẩy [suy ra]; cần đo kiểm và xác nhận bằng catalogue.",
            qaRef = "PDF v0.3 · Câu 2"
        ),
        QuizQuestion(
            id = "cp_q3",
            equipmentId = CentrifugalPumpCatalog.EQUIPMENT_ID,
            category = QuizCategory.PRINCIPLE_SOP,
            question = "Vì sao bơm ly tâm hướng kính thường khởi động khi van đẩy đóng hoặc hé mở?",
            options = listOf(
                "Để tránh xâm thực",
                "Vì công suất tiêu thụ nhỏ nhất khi lưu lượng bằng không",
                "Để mồi bơm",
                "Để tăng hiệu suất"
            ),
            correctIndex = 1,
            explanation = "Công suất trên trục P nhỏ nhất tại Q = 0 giúp giảm dòng khởi động động cơ. Lưu ý không chạy lâu khi van đẩy đóng vì chất lỏng nóng lên.",
            qaRef = "PDF v0.3 · Câu 3"
        ),
        QuizQuestion(
            id = "cp_q4",
            equipmentId = CentrifugalPumpCatalog.EQUIPMENT_ID,
            category = QuizCategory.STRUCTURE,
            question = "Bộ phận nào biến động năng của chất lỏng thành áp năng sau khi ra khỏi bánh công tác?",
            options = listOf(
                "Vòng làm kín",
                "Buồng xoắn ốc của vỏ bơm",
                "Khớp nối",
                "Giá đỡ ổ bi"
            ),
            correctIndex = 1,
            explanation = "Tiết diện buồng xoắn ốc (volute) tăng dần theo chiều quay nên vận tốc giảm, động năng chuyển hóa thành áp năng.",
            qaRef = "PDF v0.3 · Câu 4"
        ),
        QuizQuestion(
            id = "cp_q5",
            equipmentId = CentrifugalPumpCatalog.EQUIPMENT_ID,
            category = QuizCategory.STRUCTURE,
            question = "Chức năng của vòng làm kín (wear ring) là gì?",
            options = listOf(
                "Ngăn chất lỏng rò ra ngoài dọc trục",
                "Hạn chế dòng rò từ vùng áp suất cao về vùng hút bên trong bơm",
                "Đỡ trục",
                "Truyền mô-men xoắn"
            ),
            correctIndex = 1,
            explanation = "Khi khe hở vòng làm kín mòn rộng, lưu lượng hồi lưu nội bộ tăng làm Q, H và hiệu suất giảm rõ rệt.",
            qaRef = "PDF v0.3 · Câu 5"
        ),
        QuizQuestion(
            id = "cp_q6",
            equipmentId = CentrifugalPumpCatalog.EQUIPMENT_ID,
            category = QuizCategory.STRUCTURE,
            question = "Khi làm kín trục bằng tết chèn (gland packing), khi bơm chạy cần điều chỉnh để:",
            options = listOf(
                "Không rò một giọt nào",
                "Rò nhỏ giọt đều",
                "Rò thành dòng",
                "Hộp làm kín thật nóng"
            ),
            correctIndex = 1,
            explanation = "Nước rò nhỏ giọt đều để bôi trơn và làm mát tết chèn. Siết quá chặt làm cháy tết và mòn sâu ống lót trục.",
            qaRef = "PDF v0.3 · Câu 6"
        ),
        QuizQuestion(
            id = "cp_q7",
            equipmentId = CentrifugalPumpCatalog.EQUIPMENT_ID,
            category = QuizCategory.DIAGNOSTICS,
            question = "Dấu hiệu nào điển hình của hiện tượng xâm thực (cavitation)?",
            options = listOf(
                "Tiếng lạo xạo như sỏi, áp suất đẩy dao động",
                "Động cơ không quay",
                "Rò dầu ở ổ bi",
                "Mặt bích cửa đẩy bị nứt"
            ),
            correctIndex = 0,
            explanation = "Các bọt hơi ngưng tụ sụp vỡ trong vùng áp suất cao tạo xung áp suất, gây tiếng ồn như sỏi chạy và kim áp kế dao động liên tục.",
            qaRef = "PDF v0.3 · Câu 7"
        ),
        QuizQuestion(
            id = "cp_q8",
            equipmentId = CentrifugalPumpCatalog.EQUIPMENT_ID,
            category = QuizCategory.DIAGNOSTICS,
            question = "Điều kiện để không xảy ra xâm thực là:",
            options = listOf(
                "NPSHa < NPSHr",
                "NPSHa = 0",
                "NPSHa > NPSHr với khoảng dự trữ",
                "Không phụ thuộc NPSH"
            ),
            correctIndex = 2,
            explanation = "Độ dự trữ chống xâm thực thực tế của hệ thống (NPSHa) phải lớn hơn yêu cầu của bơm (NPSHr) kèm biên dự trữ theo OEM hoặc ANSI/HI 9.6.1.",
            qaRef = "PDF v0.3 · Câu 8"
        ),
        QuizQuestion(
            id = "cp_q9",
            equipmentId = CentrifugalPumpCatalog.EQUIPMENT_ID,
            category = QuizCategory.DIAGNOSTICS,
            question = "Việc nào làm tăng nguy cơ xâm thực?",
            options = listOf(
                "Mở hết van hút",
                "Dùng van hút để tiết lưu lưu lượng",
                "Hạ thấp vị trí đặt bơm",
                "Vệ sinh phin lọc hút"
            ),
            correctIndex = 1,
            explanation = "Tiết lưu bằng van hút làm tăng tổn thất đường hút và tụt áp suất cửa hút, kéo giảm NPSHa mạnh.",
            qaRef = "PDF v0.3 · Câu 9"
        ),
        QuizQuestion(
            id = "cp_q10",
            equipmentId = CentrifugalPumpCatalog.EQUIPMENT_ID,
            category = QuizCategory.PRINCIPLE_SOP,
            question = "Vì sao phải mồi bơm ly tâm trước khi chạy?",
            options = listOf(
                "Để làm mát động cơ",
                "Vì bánh công tác quay trong không khí không tạo đủ độ chân không để hút chất lỏng",
                "Để kiểm tra chiều quay",
                "Để bôi trơn ổ bi"
            ),
            correctIndex = 1,
            explanation = "Khối lượng riêng của không khí nhỏ hơn nước khoảng 800 lần nên chênh áp tạo ra không đáng kể khi vỏ còn khí.",
            qaRef = "PDF v0.3 · Câu 10"
        ),
        QuizQuestion(
            id = "cp_q11",
            equipmentId = CentrifugalPumpCatalog.EQUIPMENT_ID,
            category = QuizCategory.PRINCIPLE_SOP,
            question = "Khi giảm số vòng quay xuống còn 80%, công suất của bơm giảm còn khoảng:",
            options = listOf(
                "80%",
                "64%",
                "51%",
                "40%"
            ),
            correctIndex = 2,
            explanation = "Theo luật tương tự (Affinity Laws), P tỷ lệ với n³: 0,8³ = 0,512 ≈ 51%.",
            qaRef = "PDF v0.3 · Câu 11"
        ),
        QuizQuestion(
            id = "cp_q12",
            equipmentId = CentrifugalPumpCatalog.EQUIPMENT_ID,
            category = QuizCategory.PRINCIPLE_SOP,
            question = "Khi tăng gấp đôi số vòng quay, cột áp tăng khoảng:",
            options = listOf(
                "2 lần",
                "4 lần",
                "8 lần",
                "Không đổi"
            ),
            correctIndex = 1,
            explanation = "Theo luật tương tự, H tỷ lệ với n²: 2² = 4 lần.",
            qaRef = "PDF v0.3 · Câu 12"
        ),
        QuizQuestion(
            id = "cp_q13",
            equipmentId = CentrifugalPumpCatalog.EQUIPMENT_ID,
            category = QuizCategory.IDENTIFICATION,
            question = "Đồng hồ nào thường lắp ở cửa hút bơm ly tâm?",
            options = listOf(
                "Đồng hồ áp suất – chân không (compound gauge)",
                "Nhiệt kế khí xả",
                "Ampe kế",
                "Đồng hồ đo vòng quay"
            ),
            correctIndex = 0,
            explanation = "Áp suất tại cửa hút có thể thấp hơn áp suất khí quyển (chân không) nên dùng đồng hồ chân không hoặc compound gauge.",
            qaRef = "PDF v0.3 · Câu 13"
        ),
        QuizQuestion(
            id = "cp_q14",
            equipmentId = CentrifugalPumpCatalog.EQUIPMENT_ID,
            category = QuizCategory.STRUCTURE,
            question = "Trên đường đẩy của bơm, thứ tự van thường gặp tính từ bơm đi ra là:",
            options = listOf(
                "Van chặn rồi van một chiều",
                "Van một chiều rồi van chặn",
                "Phin lọc rồi van chặn",
                "Không cần van"
            ),
            correctIndex = 1,
            explanation = "Van một chiều đặt gần bơm nhất để ngăn dòng chảy ngược khi bơm dừng, phía ngoài là van chặn cách ly.",
            qaRef = "PDF v0.3 · Câu 14"
        ),
        QuizQuestion(
            id = "cp_q15",
            equipmentId = CentrifugalPumpCatalog.EQUIPMENT_ID,
            category = QuizCategory.DIAGNOSTICS,
            question = "Lệch trục giữa động cơ và bơm thường gây rung mạnh nhất ở tần số:",
            options = listOf(
                "Bằng tần số quay (1×RPM)",
                "Gấp hai lần tần số quay (2×RPM)",
                "Bằng tần số lưới điện",
                "Không gây rung"
            ),
            correctIndex = 1,
            explanation = "Rung ở tần số 2×RPM (đặc biệt theo phương dọc trục) là dấu hiệu kinh điển của lệch trục song song và lệch góc.",
            qaRef = "PDF v0.3 · Câu 15"
        ),
        QuizQuestion(
            id = "cp_q16",
            equipmentId = CentrifugalPumpCatalog.EQUIPMENT_ID,
            category = QuizCategory.PRINCIPLE_SOP,
            question = "Trước khi căn chỉnh đồng tâm cần kiểm tra và khắc phục lỗi nào đầu tiên?",
            options = listOf(
                "Chân mềm (soft foot)",
                "Áp suất đẩy",
                "Mức két hút",
                "Độ nhớt chất lỏng"
            ),
            correctIndex = 0,
            explanation = "Chân mềm làm thân động cơ bị vặn và thay đổi độ đồng tâm mỗi lần siết bu lông chân, phải bù căn đệm trước khi đo đồng hồ so.",
            qaRef = "PDF v0.3 · Câu 16"
        ),
        QuizQuestion(
            id = "cp_q17",
            equipmentId = CentrifugalPumpCatalog.EQUIPMENT_ID,
            category = QuizCategory.PRINCIPLE_SOP,
            question = "Khi căn chỉnh đồng tâm khớp nối, thường dịch chuyển máy nào?",
            options = listOf(
                "Bơm",
                "Động cơ",
                "Cả hai cùng lúc",
                "Ống hút"
            ),
            correctIndex = 1,
            explanation = "Bơm đã nối cố định với đường ống nên ta giữ cố định bơm và thêm/bớt căn đệm hoặc dịch ngang động cơ.",
            qaRef = "PDF v0.3 · Câu 17"
        ),
        QuizQuestion(
            id = "cp_q18",
            equipmentId = CentrifugalPumpCatalog.EQUIPMENT_ID,
            category = QuizCategory.STRUCTURE,
            question = "Kiểu khớp nối trên bơm EBARA 5040FSJ thuộc loại nào?",
            options = listOf(
                "Khớp nối cứng",
                "Khớp nối mặt bích đàn hồi",
                "Khớp ly hợp",
                "Khớp nối thủy lực"
            ),
            correctIndex = 1,
            explanation = "Hai nửa khớp mặt bích bằng gang liên kết qua các chốt có bọc vòng cao su đàn hồi màu đỏ (Ảnh 03).",
            qaRef = "PDF v0.3 · Câu 18"
        ),
        QuizQuestion(
            id = "cp_q19",
            equipmentId = CentrifugalPumpCatalog.EQUIPMENT_ID,
            category = QuizCategory.IDENTIFICATION,
            question = "Bơm ly tâm dùng cho hệ thống hút khô (bilge) bắt buộc phải có thêm:",
            options = listOf(
                "Thiết bị tự mồi",
                "Biến tần",
                "Bộ trao đổi nhiệt",
                "Phớt cơ khí kép"
            ),
            correctIndex = 0,
            explanation = "Theo SOLAS Chương II-1 Quy định 35-1, bơm ly tâm dùng hút khô phải có thiết bị tự mồi.",
            qaRef = "PDF v0.3 · Câu 19"
        ),
        QuizQuestion(
            id = "cp_q20",
            equipmentId = CentrifugalPumpCatalog.EQUIPMENT_ID,
            category = QuizCategory.IDENTIFICATION,
            question = "Biển tên \"CENTRIFUGEL PUMP\" đang treo trên mô hình cần sửa thành:",
            options = listOf(
                "CENTRIFUGE PUMP",
                "CENTRIFUGAL PUMP",
                "CENTRIFUGIAL PUMP",
                "Giữ nguyên"
            ),
            correctIndex = 1,
            explanation = "Thuật ngữ tiếng Anh đúng chính tả là CENTRIFUGAL PUMP.",
            qaRef = "PDF v0.3 · Câu 20"
        ),
        QuizQuestion(
            id = "cp_q21",
            equipmentId = CentrifugalPumpCatalog.EQUIPMENT_ID,
            category = QuizCategory.STRUCTURE,
            question = "Nhìn mặt cắt của mô hình cắt bổ EBARA F102, bánh công tác thuộc kiểu nào?",
            options = listOf(
                "Hở (open)",
                "Nửa hở (semi-open)",
                "Kín (closed)",
                "Hướng trục"
            ),
            correctIndex = 2,
            explanation = "Mặt cắt sơn đỏ cho thấy rõ cả đĩa trước và đĩa sau song song, rãnh cánh nằm giữa hai đĩa — kiểu bánh công tác kín.",
            qaRef = "PDF v0.3 · Câu 21"
        ),
        QuizQuestion(
            id = "cp_q22",
            equipmentId = CentrifugalPumpCatalog.EQUIPMENT_ID,
            category = QuizCategory.STRUCTURE,
            question = "Van đồng có núm vặn khía ở đỉnh vỏ bơm của mô hình cắt bổ dùng để:",
            options = listOf(
                "Xả cạn nước",
                "Xả khí khi mồi bơm",
                "Điều chỉnh lưu lượng",
                "Tra dầu ổ trục"
            ),
            correctIndex = 1,
            explanation = "Không khí luôn dồn lên điểm cao nhất của vỏ bơm xoắn ốc nên van xả khí (air cock) được đặt trên đỉnh vỏ.",
            qaRef = "PDF v0.3 · Câu 22"
        ),
        QuizQuestion(
            id = "cp_q23",
            equipmentId = CentrifugalPumpCatalog.EQUIPMENT_ID,
            category = QuizCategory.MOTOR_NAMEPLATE,
            question = "Nhãn bơm mô hình cắt bổ ghi SPEED 1450. Với lưới 50 Hz, động cơ có bao nhiêu cực?",
            options = listOf(
                "2 cực",
                "4 cực",
                "6 cực",
                "8 cực"
            ),
            correctIndex = 1,
            explanation = "Tốc độ đồng bộ của động cơ 4 cực ở 50 Hz là 1500 vg/ph; 1450 vg/ph là tốc độ thực khi có độ trượt.",
            qaRef = "PDF v0.3 · Câu 23"
        ),
        QuizQuestion(
            id = "cp_q24",
            equipmentId = CentrifugalPumpCatalog.EQUIPMENT_ID,
            category = QuizCategory.MOTOR_NAMEPLATE,
            question = "Rôto của động cơ trong mô hình cắt bổ EBARA F102 là kiểu:",
            options = listOf(
                "Rôto dây quấn có vành trượt",
                "Rôto lồng sóc (squirrel-cage rotor)",
                "Nam châm vĩnh cửu",
                "Rôto cực lồi"
            ),
            correctIndex = 1,
            explanation = "Lõi thép sơn đỏ với vòng ngắn mạch đúc liền các cánh nhỏ hai đầu là đặc điểm điển hình của rôto lồng sóc.",
            qaRef = "PDF v0.3 · Câu 24"
        ),
        QuizQuestion(
            id = "cp_q25",
            equipmentId = CentrifugalPumpCatalog.EQUIPMENT_ID,
            category = QuizCategory.DIAGNOSTICS,
            question = "Trên mô hình cắt bổ, vùng dễ bị xâm thực nhất là:",
            options = listOf(
                "Mép ra của cánh, sát buồng xoắn ốc",
                "Mép vào của cánh, ngay sau mắt bánh công tác",
                "Mặt bích cửa đẩy",
                "Hộp làm kín"
            ),
            correctIndex = 1,
            explanation = "Áp suất tĩnh của chất lỏng đạt thấp nhất ngay khi vừa đi vào mép vào cánh sau mắt bánh công tác.",
            qaRef = "PDF v0.3 · Câu 25"
        ),

        // === 10 CÂU NÂNG CAO (TÍNH TOÁN, CHẨN ĐOÁN & CĂN CHỈNH) ===
        QuizQuestion(
            id = "cp_q26",
            equipmentId = CentrifugalPumpCatalog.EQUIPMENT_ID,
            category = QuizCategory.PRINCIPLE_SOP,
            question = "Khi đo căn chỉnh bằng đồng hồ so vành & mặt (rim & face), bộ số chỉ nào sau đây đạt kiểm tra hợp lệ (12+6) ≈ (3+9) và cho độ lệch song song đứng bằng −0,10 mm?",
            options = listOf(
                "12h = 0,00; 3h = −0,10; 6h = −0,20; 9h = −0,10 mm",
                "12h = 0,00; 3h = +0,20; 6h = −0,20; 9h = +0,20 mm",
                "12h = 0,00; 3h = −0,05; 6h = −0,40; 9h = −0,05 mm",
                "12h = 0,00; 3h = +0,10; 6h = +0,20; 9h = −0,10 mm"
            ),
            correctIndex = 0,
            explanation = "Kiểm tra hợp lệ: 12+6 = 0 + (−0,20) = −0,20 mm; 3+9 = (−0,10)+(−0,10) = −0,20 mm (khớp!). Lệch song song đứng = (6h − 12h)/2 = −0,20/2 = −0,10 mm.",
            qaRef = "Mục 11.3 · Đồng hồ so"
        ),
        QuizQuestion(
            id = "cp_q27",
            equipmentId = CentrifugalPumpCatalog.EQUIPMENT_ID,
            category = QuizCategory.PRINCIPLE_SOP,
            question = "Trong công thức tính cột áp bơm từ hai đồng hồ hút/đẩy H ≈ (p_đ − p_h)/(ρ·g) + (c_đ² − c_h²)/(2g) + Δz, vì sao KHÔNG được bỏ qua (c_đ² − c_h²)/(2g) trên bơm EBARA 5040FSJ?",
            options = listOf(
                "Vì nước biển có khối lượng riêng lớn hơn 1000 kg/m³",
                "Vì đường kính cửa hút (50 mm) lớn hơn cửa đẩy (40 mm) nên vận tốc dòng đẩy c_đ > c_h đáng kể",
                "Vì đồng hồ chân không đo theo đơn vị bar còn đẩy đo theo mmHg",
                "Vì vỏ xoắn ốc có gân tăng cứng làm giảm gia tốc trọng trường"
            ),
            correctIndex = 1,
            explanation = "Với cùng lưu lượng Q, ống đẩy Ø40 mm có tiết diện nhỏ hơn ống hút Ø50 mm nên c_đ lớn hơn c_h; do đó thành phần cột áp động năng (c_đ² − c_h²)/(2g) ≠ 0.",
            qaRef = "Công thức (4) · Mục 6.3"
        ),
        QuizQuestion(
            id = "cp_q28",
            equipmentId = CentrifugalPumpCatalog.EQUIPMENT_ID,
            category = QuizCategory.PRINCIPLE_SOP,
            question = "Một bơm ly tâm giảm tốc độ 10% (n₂/n₁ = 0,90) bằng biến tần VFD khi giữ nguyên cánh công tác. Cột áp H và công suất trục P thay đổi xấp xỉ thế nào?",
            options = listOf(
                "H giảm 10%, P giảm 19%",
                "H giảm 19%, P giảm 27%",
                "H giảm 27%, P giảm 34%",
                "H giảm 5%, P giảm 10%"
            ),
            correctIndex = 1,
            explanation = "Luật tương tự: H₂/H₁ = 0,9² = 0,81 (−19%); P₂/P₁ = 0,9³ = 0,729 (−27,1%, xấp xỉ −27%).",
            qaRef = "Mục 6.5 · Luật tương tự"
        ),
        QuizQuestion(
            id = "cp_q29",
            equipmentId = CentrifugalPumpCatalog.EQUIPMENT_ID,
            category = QuizCategory.PRINCIPLE_SOP,
            question = "Hai bơm ly tâm giống hệt nhau được ghép SONG SONG vào một ống đẩy chung để cấp ballast. Tại sao lưu lượng thực tế Q_thực luôn NHỎ HƠN tổng Q₁ + Q₂ khi từng bơm chạy riêng?",
            options = listOf(
                "Vì khi ghép song song cột áp hai bơm tự triệt tiêu nhau",
                "Vì tổn thất thủy lực trong đường ống chung tăng theo Q², đẩy điểm làm việc lên cột áp cao hơn",
                "Vì bánh công tác bơm thứ hai phải quay ngược chiều bơm thứ nhất",
                "Vì định luật tương tự giảm tốc độ động cơ xuống 80%"
            ),
            correctIndex = 1,
            explanation = "Khi hai bơm cùng đẩy vào ống chung, tổn thất ma sát hệ thống tăng theo bình phương lưu lượng (h_f ∝ Q²), làm cột áp yêu cầu cao hơn nên mỗi bơm giao ít lưu lượng hơn khi chạy đơn.",
            qaRef = "Mục 6.6 · Ghép song song"
        ),
        QuizQuestion(
            id = "cp_q30",
            equipmentId = CentrifugalPumpCatalog.EQUIPMENT_ID,
            category = QuizCategory.MOTOR_NAMEPLATE,
            question = "Tính công suất trên trục bơm P (kW) khi bơm nước ngọt (ρ = 1000 kg/m³), Q = 0,02 m³/s (72 m³/h), H = 25 m, hiệu suất bơm η = 0,75 (g = 9,81 m/s²):",
            options = listOf(
                "≈ 4,91 kW",
                "≈ 6,54 kW",
                "≈ 8,72 kW",
                "≈ 12,1 kW"
            ),
            correctIndex = 1,
            explanation = "P = ρ·g·Q·H / (1000·η) = (1000 × 9,81 × 0,02 × 25) / (1000 × 0,75) = 4,905 / 0,75 = 6,54 kW.",
            qaRef = "Công thức (3) · Mục 6.3"
        ),
        QuizQuestion(
            id = "cp_q31",
            equipmentId = CentrifugalPumpCatalog.EQUIPMENT_ID,
            category = QuizCategory.DIAGNOSTICS,
            question = "Trong công thức NPSHa = p_a/(ρ·g) ± h_s − h_f − p_v/(ρ·g), tình huống nào làm GIẢM mạnh nhất NPSHa dù ống hút sạch?",
            options = listOf(
                "Bơm đặt thấp hơn mặt thoáng két hút (h_s mang dấu +) và nước lạnh",
                "Bơm đặt cao hơn mặt thoáng két hút (h_s mang dấu −) kết hợp nhiệt độ chất lỏng tăng cao làm p_v tăng vọt",
                "Tăng áp suất mặt thoáng két hút p_a",
                "Rút ngắn chiều dài ống hút và giảm số cút cong"
            ),
            correctIndex = 1,
            explanation = "Khi bơm đặt cao hơn két, h_s bị trừ khỏi NPSHa; đồng thời nhiệt độ chất lỏng cao làm áp suất hơi bão hòa p_v tăng nhanh theo hàm mũ, kéo NPSHa tụt sát NPSHr.",
            qaRef = "Công thức (8) · Mục 8.3–8.4"
        ),
        QuizQuestion(
            id = "cp_q32",
            equipmentId = CentrifugalPumpCatalog.EQUIPMENT_ID,
            category = QuizCategory.MOTOR_NAMEPLATE,
            question = "Động cơ mô hình cắt bổ F102 có SPEED = 1450 vg/ph ở lưới điện 50 Hz (n_đb = 1500 vg/ph). Độ trượt (slip) của rôto lồng sóc xấp xỉ bao nhiêu?",
            options = listOf(
                "1,67%",
                "3,33%",
                "5,00%",
                "10,0%"
            ),
            correctIndex = 1,
            explanation = "Độ trượt s = (n_s − n) / n_s × 100% = (1500 − 1450) / 1500 × 100% = 50 / 1500 = 3,33%.",
            qaRef = "Mục 5.9 · Mô hình cắt bổ"
        ),
        QuizQuestion(
            id = "cp_q33",
            equipmentId = CentrifugalPumpCatalog.EQUIPMENT_ID,
            category = QuizCategory.DIAGNOSTICS,
            question = "Bơm ly tâm chạy ồn, rung và áp suất đẩy dao động, nhưng khi mở rộng van đẩy (tăng Q) tiếng ồn lại GIẢM xuống rồi biến mất gần điểm BEP. Hiện tượng này gợi ý điều gì?",
            options = listOf(
                "Xâm thực cổ điển do NPSHa quá thấp ở lưu lượng lớn",
                "Tuần hoàn ngược (recirculation) khi bơm chạy ở lưu lượng quá nhỏ xa BEP",
                "Gãy hoàn toàn trục bơm trong giá đỡ ổ bi",
                "Lỏng bulông bệ chung ở 4 góc"
            ),
            correctIndex = 1,
            explanation = "Tài liệu lưu ý phải phân biệt xâm thực với (1) lọt khí đường hút và (2) tuần hoàn ngược ở Q quá nhỏ. Xâm thực nặng hơn khi tăng Q (vì NPSHr tăng), còn tuần hoàn ngược giảm khi đưa Q về gần BEP.",
            qaRef = "Mục 8.4 · Phân biệt xâm thực"
        ),
        QuizQuestion(
            id = "cp_q34",
            equipmentId = CentrifugalPumpCatalog.EQUIPMENT_ID,
            category = QuizCategory.PRINCIPLE_SOP,
            question = "Sau khi đấu lại cáp điện động cơ 3 pha, bơm ly tâm vẫn đẩy được một ít nước nhưng cột áp H và lưu lượng Q giảm mạnh so với bình thường, kèm nguy cơ gì bên trong vỏ?",
            options = listOf(
                "Bơm chạy quá tốc độ; dễ nổ mặt bích cửa đẩy",
                "Bơm quay ngược chiều; đai ốc đầu trục giữ bánh công tác có thể bị nới lỏng",
                "Bơm tự động chuyển sang chế độ ghép nối tiếp",
                "Nước lạnh đóng băng ngay trong buồng xoắn ốc"
            ),
            correctIndex = 1,
            explanation = "Bơm quay ngược vẫn đẩy được một ít chất lỏng nhờ lực ly tâm nhưng Q và H tụt mạnh, đồng thời đai ốc đầu trục (impeller nut) có nguy cơ bị nới lỏng gây hỏng bơm.",
            qaRef = "Mục 7 · Chiều quay"
        ),
        QuizQuestion(
            id = "cp_q35",
            equipmentId = CentrifugalPumpCatalog.EQUIPMENT_ID,
            category = QuizCategory.IDENTIFICATION,
            question = "Một sinh viên đọc nhãn mô hình cắt bổ thấy \"HEAD 16 m, SPEED 1450\" rồi điền các thông số đó vào phiếu kiểm tra của bơm EBARA 5040FSJ nguyên chiếc đặt cạnh. Nhận xét nào đúng?",
            options = listOf(
                "Đúng, vì cả hai đều do hãng EBARA sản xuất nên giống hệt nhau",
                "Sai nghiêm trọng: hai thiết bị khác đời máy và khác kích thước, KHÔNG được dùng thông số nhãn mô hình cắt bổ cho bơm 5040FSJ",
                "Đúng một nửa: chỉ được dùng HEAD 16 m chứ không được dùng SPEED 1450",
                "Đúng nếu nối thêm biến tần để hạ dòng khởi động"
            ),
            correctIndex = 1,
            explanation = "Quy tắc bắt buộc của hồ sơ v0.3: bơm 5040FSJ nguyên chiếc có nhãn mờ (Q, H, n, P đều [chưa có]), tuyệt đối không lấy thông số nhãn mô hình cắt bổ F102 (NO 25337, HEAD 16 m, SPEED 1450) áp sang.",
            qaRef = "Mục 1 & 3 · Phân tách 2 thiết bị"
        )
    )
}

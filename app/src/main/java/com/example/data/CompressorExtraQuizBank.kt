package com.example.data

import kotlin.random.Random

object CompressorExtraQuizBank {

    val additionalQuestions: List<QuizQuestion> = listOf(
        QuizQuestion(
            id = "q16",
            equipmentId = CompressorCatalog.EQUIPMENT_ID,
            category = QuizCategory.IDENTIFICATION,
            question = "Dòng chữ in đen trên nền nhãn trắng dán trên hộp bảo vệ khớp nối ở giữa máy là gì?",
            options = listOf(
                "MAIN AIR COMPRESSOR",
                "EMERGENCY AIR COMPRESSOR",
                "YANMAR SUPER LINE 2T",
                "HIGH PRESSURE RECEIVER"
            ),
            correctIndex = 0,
            explanation = "Trên hộp bảo vệ khớp nối bằng thép màu xanh ở giữa động cơ và đầu nén có dán nhãn trắng in chữ đen MAIN AIR COMPRESSOR.",
            qaRef = "QA-006"
        ),
        QuizQuestion(
            id = "q17",
            equipmentId = CompressorCatalog.EQUIPMENT_ID,
            category = QuizCategory.IDENTIFICATION,
            question = "Đường ống góp dẫn khí nén cao áp từ đỉnh hai máy nén về hai chai gió chính được sơn màu gì?",
            options = listOf(
                "Màu xanh lá cây công nghiệp",
                "Màu trắng / xám sáng",
                "Màu đỏ cảnh báo",
                "Màu vàng chanh"
            ),
            correctIndex = 1,
            explanation = "Đường ống góp khí nén áp suất cao phía trên đỉnh van chặn đẩy dẫn về hai bình chứa khí nén được sơn màu trắng/xám sáng, còn đường ống nước làm mát sơn xanh lá.",
            qaRef = "QA-016, QA-017"
        ),
        QuizQuestion(
            id = "q18",
            equipmentId = CompressorCatalog.EQUIPMENT_ID,
            category = QuizCategory.IDENTIFICATION,
            question = "Ký hiệu đúc nổi \"2T\" trên thân xi lanh máy nén khí Yanmar biểu thị điều gì?",
            options = listOf(
                "Khối lượng đầu nén nặng 2 tấn",
                "Dòng máy nén khí piston 2 cấp nén (2-Stage)",
                "Áp suất làm việc tối đa 20 bar",
                "Sử dụng 2 động cơ điện kéo chung"
            ),
            correctIndex = 1,
            explanation = "Ký hiệu \"2T\" đúc nổi bên hông thân xi lanh biểu thị dòng máy nén khí piston 2 cấp nén (Two-stage) của hãng Yanmar.",
            qaRef = "QA-013"
        ),
        QuizQuestion(
            id = "q19",
            equipmentId = CompressorCatalog.EQUIPMENT_ID,
            category = QuizCategory.MOTOR_NAMEPLATE,
            question = "Công suất định mức 11 kW của động cơ Mitsubishi tương đương khoảng bao nhiêu mã lực (HP)?",
            options = listOf(
                "Khoảng 11.5 HP",
                "Khoảng 14.75 HP (xấp xỉ 15 HP)",
                "Khoảng 22.0 HP",
                "Khoảng 8.2 HP"
            ),
            correctIndex = 1,
            explanation = "Theo quy đổi chuẩn 1 HP = 0.746 kW, công suất 11 kW tương đương 11 / 0.746 ≈ 14.75 HP (xấp xỉ 15 mã lực).",
            qaRef = "QA-024"
        ),
        QuizQuestion(
            id = "q20",
            equipmentId = CompressorCatalog.EQUIPMENT_ID,
            category = QuizCategory.MOTOR_NAMEPLATE,
            question = "Chế độ làm việc \"CONT\" và cấp cách điện \"INS CLASS E\" trên biển tên động cơ Mitsubishi có ý nghĩa gì?",
            options = listOf(
                "Chạy ngắt quãng 15 phút, nhiệt độ cuộn dây tối đa 80°C",
                "Làm việc dài hạn liên tục (S1) ở tải 11 kW, cuộn dây stato chịu tối đa 120°C",
                "Chỉ dùng cho chế độ dự phòng, nhiệt độ phòng tối đa 25°C",
                "Chạy đảo chiều liên tục, cách điện 155°C"
            ),
            correctIndex = 1,
            explanation = "CONT (Continuous - S1) cho phép động cơ chạy liên tục ở tải định mức 11 kW không quá nhiệt; INS CLASS E cho phép nhiệt độ cuộn dây stato tối đa 120°C (AMB TEMP 40°C).",
            qaRef = "QA-036, QA-037, QA-038"
        ),
        QuizQuestion(
            id = "q21",
            equipmentId = CompressorCatalog.EQUIPMENT_ID,
            category = QuizCategory.MOTOR_NAMEPLATE,
            question = "Mã khung vỏ \"FRAME 180M\" và hậu tố vòng bi \"ZZ\" trên biển tên động cơ Mitsubishi cho biết điều gì?",
            options = listOf(
                "Tâm trục cao 180 mm (thân trung bình M); vòng bi có nắp chắn bụi bằng thép ở cả 2 mặt",
                "Động cơ nặng 180 kg; vòng bi không có phớt che",
                "Đường kính ngoài vỏ 180 mm; vòng bi bôi trơn bằng nước",
                "Chiều dài trục 180 cm; vòng bi tự lựa 2 dãy"
            ),
            correctIndex = 0,
            explanation = "FRAME 180M nghĩa là chiều cao tâm trục 180 mm và chiều dài thân trung bình (M). Hậu tố ZZ chỉ vòng bi cầu có nắp chắn bụi và giữ mỡ bằng lá thép ở cả hai mặt.",
            qaRef = "QA-035, QA-041"
        ),
        QuizQuestion(
            id = "q22",
            equipmentId = CompressorCatalog.EQUIPMENT_ID,
            category = QuizCategory.MOTOR_NAMEPLATE,
            question = "Vì sao công suất động cơ giữ nguyên 11 kW nhưng dòng định mức ở 440V/60Hz (19A) lại nhỏ hơn ở 380V/50Hz (22A)?",
            options = listOf(
                "Do ở 60 Hz động cơ chỉ chạy 1 nửa số cực từ",
                "Theo công thức P = √3·U·I·cosφ·η, khi P không đổi mà điện áp U tăng từ 380V lên 440V thì dòng I giảm tương ứng",
                "Do ở 60 Hz quạt làm mát thổi mạnh hơn làm giảm điện trở",
                "Do máy nén khí tự động ngắt cấp 2 ở lưới 60 Hz"
            ),
            correctIndex = 1,
            explanation = "Với cùng công suất P = 11 kW, theo công thức công suất 3 pha P = √3·U·I·cosφ·η, khi điện áp lưới U tăng từ 380V lên 440V thì dòng điện định mức I giảm từ 22A xuống 19A.",
            qaRef = "QA-098"
        ),
        QuizQuestion(
            id = "q23",
            equipmentId = CompressorCatalog.EQUIPMENT_ID,
            category = QuizCategory.STRUCTURE,
            question = "Cụm hình trụ đứng bên phải thân xi lanh có mặt bích vuông đúc chữ YANMAR đảm nhiệm chức năng gì?",
            options = listOf(
                "Bình tích áp dầu thủy lực khởi động",
                "Cụm sinh hàn làm mát khí và bầu phân ly dầu - nước tách hơi ẩm, dầu thừa",
                "Bộ giảm thanh đường khí hút cấp 1",
                "Hộp chứa rơ-le nhiệt động cơ điện"
            ),
            correctIndex = 1,
            explanation = "Đó là cụm sinh hàn làm mát khí và bầu phân ly dầu - nước (Cooler & Oil-Water Separator) giúp hạ nhiệt khí nén và tách nước ngưng tụ, dầu thừa trước khi vào chai gió.",
            qaRef = "QA-050"
        ),
        QuizQuestion(
            id = "q24",
            equipmentId = CompressorCatalog.EQUIPMENT_ID,
            category = QuizCategory.STRUCTURE,
            question = "Hệ thống bôi trơn các chi tiết chuyển động bên trong đầu máy nén khí Yanmar sử dụng phương pháp nào?",
            options = listOf(
                "Chỉ dùng mỡ bò bôi trơn vĩnh cửu",
                "Kết hợp bơm dầu bôi trơn dẫn qua ống đồng tới ổ đỡ chính và vung té dầu (Splash) bôi trơn xi lanh",
                "Pha trực tiếp dầu bôi trơn vào khí hút cấp 1",
                "Bôi trơn bằng nước làm mát tuần hoàn"
            ),
            correctIndex = 1,
            explanation = "Máy nén Yanmar kết hợp bơm dầu bôi trơn cưỡng bức qua các ống đồng nhỏ đến ổ đỡ chính và phương pháp vung té dầu (Splash lubrication) trong các-te để bôi trơn thành xi lanh và chốt piston.",
            qaRef = "QA-064"
        ),
        QuizQuestion(
            id = "q25",
            equipmentId = CompressorCatalog.EQUIPMENT_ID,
            category = QuizCategory.STRUCTURE,
            question = "Van một chiều (Non-return valve) trên đường ống từ máy nén về chai gió chính có tác dụng gì?",
            options = listOf(
                "Cho khí đi 1 chiều vào chai gió, ngăn khí áp suất 30 bar dội ngược làm quay ngược máy nén khi dừng",
                "Tự động xả nước ngưng tụ mỗi 15 phút",
                "Điều chỉnh tốc độ quay động cơ từ 50Hz sang 60Hz",
                "Giảm áp suất từ 30 bar xuống 4 bar"
            ),
            correctIndex = 0,
            explanation = "Van một chiều chỉ cho phép khí nén đi từ máy nén vào chai gió và chặn không cho dòng khí 30 bar dội ngược lại gây quay ngược hoặc quá tải lên van đẩy khi máy dừng.",
            qaRef = "QA-085"
        ),
        QuizQuestion(
            id = "q26",
            equipmentId = CompressorCatalog.EQUIPMENT_ID,
            category = QuizCategory.PRINCIPLE_SOP,
            question = "Tỷ số nén tối ưu trên mỗi cấp của máy nén khí 2 cấp khi nén từ 1 bar lên 30 bar là khoảng bao nhiêu?",
            options = listOf(
                "Khoảng 15 lần mỗi cấp",
                "Xấp xỉ √30 ≈ 5.48 (khoảng 4 đến 5.5 lần mỗi cấp)",
                "Cấp 1 nén 2 lần, cấp 2 nén 28 lần",
                "Khoảng 1.5 lần mỗi cấp"
            ),
            correctIndex = 1,
            explanation = "Để công nén nhỏ nhất và nhiệt độ hai cấp cân bằng, tỷ số nén mỗi cấp bằng √(tổng tỷ số nén) = √30 ≈ 5.48 (mỗi cấp tăng áp khoảng 4 đến 5.5 lần).",
            qaRef = "QA-096"
        ),
        QuizQuestion(
            id = "q27",
            equipmentId = CompressorCatalog.EQUIPMENT_ID,
            category = QuizCategory.PRINCIPLE_SOP,
            question = "Sau khi bấm nút START cho máy nén chạy, thời điểm nào người vận hành đóng kín các van xả đọng?",
            options = listOf(
                "Đóng ngay trước khi bấm nút START",
                "Sau khi động cơ đạt tốc độ định mức ổn định (khoảng 5–10 giây) và nước đọng đã thổi sạch ra ngoài",
                "Chờ đến khi chai gió đạt đủ 30 bar mới đóng",
                "Luôn mở suốt quá trình chạy máy"
            ),
            correctIndex = 1,
            explanation = "Sau khi bấm START khoảng 5–10 giây để động cơ ổn định tốc độ và thổi hết nước/dầu đọng ra qua ống đồng, mới đóng kín van xả đọng để bắt đầu nạp khí.",
            qaRef = "QA-076"
        ),
        QuizQuestion(
            id = "q28",
            equipmentId = CompressorCatalog.EQUIPMENT_ID,
            category = QuizCategory.PRINCIPLE_SOP,
            question = "Trong khi máy nén đang chạy liên tục ở chế độ xả bằng tay, định kỳ bao lâu phải hé mở nhẹ van xả đọng một lần?",
            options = listOf(
                "Mỗi 15 đến 30 phút hé mở vài giây để xả nước và dầu ngưng tụ",
                "Mỗi 8 tiếng cuối ca trực mới xả một lần",
                "Mỗi 10 giây xả một lần",
                "Chỉ xả khi máy đã dừng hẳn"
            ),
            correctIndex = 0,
            explanation = "Định kỳ mỗi 15 đến 30 phút vận hành liên tục, cần hé mở nhẹ van xả đọng trong vài giây để loại bỏ nước ngưng tụ và dầu tích tụ trong bầu phân ly.",
            qaRef = "QA-079"
        ),
        QuizQuestion(
            id = "q29",
            equipmentId = CompressorCatalog.EQUIPMENT_ID,
            category = QuizCategory.PRINCIPLE_SOP,
            question = "Ở chế độ Tự động (AUTO) với 2 máy No.1 và No.2, người ta thường cài đặt rơ-le áp suất khởi động như thế nào?",
            options = listOf(
                "Cả hai máy cùng khởi động và dừng ở đúng 15 bar",
                "Máy chính (Lead/Duty) chạy trước ở mức cao hơn (vd 24 bar), máy phụ (Lag/Standby) chạy bổ sung ở mức thấp hơn (vd 20 bar), cùng ngắt ở 30 bar",
                "Máy phụ luôn chạy trước máy chính",
                "Chế độ AUTO chỉ chạy được ở lưới 60 Hz"
            ),
            correctIndex = 1,
            explanation = "Máy chính (Lead) tự khởi động trước khi áp tụt xuống ~24 bar; nếu tàu điều động nhiều khiến áp tụt sâu tới ~20 bar thì máy phụ (Lag) tự động chạy song song cho đến khi đầy 30 bar.",
            qaRef = "QA-083, QA-084"
        ),
        QuizQuestion(
            id = "q30",
            equipmentId = CompressorCatalog.EQUIPMENT_ID,
            category = QuizCategory.DIAGNOSTICS,
            question = "Nếu bấm khởi động mà động cơ Mitsubishi bị ù, dòng điện tăng vọt và nhảy rơ-le nhiệt ngay lập tức, nguyên nhân có thể là gì?",
            options = listOf(
                "Áp suất nước làm mát hơi cao",
                "Quên mở van xả tải, quên mở van chặn đầu đẩy, mất 1 pha nguồn 3 pha, hoặc bó kẹt piston do cạn dầu",
                "Quên đóng van xả đọng sau 10 giây",
                "Chai gió chính đang rỗng ở 0 bar"
            ),
            correctIndex = 1,
            explanation = "Động cơ ù và nhảy rơ-le nhiệt ngay khi khởi động thường do máy phải đề chống áp cao (quên mở van xả tải hoặc van đẩy), mất 1 pha nguồn, hoặc bó kẹt piston/trục khuỷu do thiếu dầu bôi trơn.",
            qaRef = "QA-086"
        ),
        QuizQuestion(
            id = "q31",
            equipmentId = CompressorCatalog.EQUIPMENT_ID,
            category = QuizCategory.DIAGNOSTICS,
            question = "Khi áp suất cấp 1 thấp hơn bình thường và máy chạy rất lâu không nạp đầy được chai gió, cần kiểm tra bộ phận nào?",
            options = listOf(
                "Lọc gió hút bị bẩn tắc, van hút/đẩy cấp 1 hở do muội than, xéc-măng cấp 1 mòn, hoặc van xả đọng đóng chưa kín",
                "Hộp đấu dây điện động cơ bị hở nắp",
                "Đồng hồ ampe kế bị hỏng kim chỉ",
                "Quạt làm mát đuôi động cơ quay quá nhanh"
            ),
            correctIndex = 0,
            explanation = "Áp cấp 1 yếu và nạp lâu do lưu lượng hút/nén cấp 1 giảm: tắc bầu lọc gió hút, kênh/bám muội than van hút đẩy cấp 1, mòn xéc-măng cấp 1 lọt khí xuống các-te, hoặc rò van xả đọng.",
            qaRef = "QA-089"
        ),
        QuizQuestion(
            id = "q32",
            equipmentId = CompressorCatalog.EQUIPMENT_ID,
            category = QuizCategory.DIAGNOSTICS,
            question = "Nếu máy nén khí đang chạy phát ra tiếng gõ cơ khí lớn ở nắp xi lanh hoặc tiếng kêu rào rào ở 2 đầu trục động cơ thì nguyên nhân là gì?",
            options = listOf(
                "Nắp xi lanh gõ do gãy lò xo/lá van hoặc thủy kích; hai đầu trục động cơ kêu rào rào do hỏng vòng bi 6309ZZ/6308ZZ",
                "Do dây đai (curoa) bị trùng trượt",
                "Do nguồn điện chuyển từ 50Hz sang 60Hz",
                "Do nhiệt độ môi trường phòng máy dưới 30°C"
            ),
            correctIndex = 0,
            explanation = "Tiếng gõ đanh ở nắp xi lanh thường do gãy lò xo/lá van rơi vào buồng nén hoặc nước lọt gây thủy kích; tiếng rào rào ở hai đầu trục động cơ là dấu hiệu khô mỡ/rỗ mặt lăn vòng bi 6309ZZ hoặc 6308ZZ.",
            qaRef = "QA-091, QA-099"
        ),
        // === 10 CÂU NÂNG CAO (TÍNH TOÁN, CHẨN ĐOÁN & VẬN HÀNH SÂU) ===
        QuizQuestion(
            id = "q33",
            equipmentId = CompressorCatalog.EQUIPMENT_ID,
            category = QuizCategory.PRINCIPLE_SOP,
            question = "Áp suất hút tuyệt đối p₁ = 1 bar, áp suất đẩy tuyệt đối p₃ = 36 bar (nén 2 cấp làm mát trung gian hoàn toàn). Để công nén tối thiểu, áp suất trung gian tối ưu p₂ xấp xỉ:",
            options = listOf(
                "18,5 bar (trung bình cộng)",
                "6,0 bar (p₂ = √(p₁ · p₃))",
                "12,0 bar (chia ba)",
                "3,6 bar (1/10 áp đẩy)"
            ),
            correctIndex = 1,
            explanation = "Với nén 2 cấp có làm mát trung gian về nhiệt độ ban đầu, điều kiện công nén nhỏ nhất là tỷ số nén 2 cấp bằng nhau: p₂ = √(p₁·p₃) = √(1×36) = 6,0 bar.",
            qaRef = "Nâng cao · Nhiệt động nén"
        ),
        QuizQuestion(
            id = "q34",
            equipmentId = CompressorCatalog.EQUIPMENT_ID,
            category = QuizCategory.MOTOR_NAMEPLATE,
            question = "Động cơ Mitsubishi 11 kW 4 cực ghi tốc độ thực ~1450 vg/ph ở 50 Hz (n_đb = 1500) và ~1740 vg/ph ở 60 Hz (n_đb = 1800). Nhận xét nào đúng về độ trượt (slip)?",
            options = listOf(
                "Độ trượt ở 50 Hz là 10%, ở 60 Hz là 2%",
                "Cả hai tần số đều cho độ trượt s ≈ 3,33% giống nhau",
                "Động cơ 60 Hz có số cực ít hơn 50 Hz",
                "Tốc độ 1740 vg/ph do máy nén chạy ngược"
            ),
            correctIndex = 1,
            explanation = "s₅₀ = (1500−1450)/1500 = 3,33%; s₆₀ = (1800−1740)/1800 = 60/1800 = 3,33% — độ trượt tương đối ổn định quanh 3,3%.",
            qaRef = "Nâng cao · Nhãn động cơ"
        ),
        QuizQuestion(
            id = "q35",
            equipmentId = CompressorCatalog.EQUIPMENT_ID,
            category = QuizCategory.MOTOR_NAMEPLATE,
            question = "Từ công thức công suất 3 pha P = √3·U·I·cosφ·η, nếu giữ nguyên công suất trục 11 kW và cosφ·η gần không đổi, tỷ số lý thuyết I₄₄₀ / I₃₈₀ xấp xỉ:",
            options = listOf(
                "440 / 380 ≈ 1,16 (dòng tăng 16%)",
                "380 / 440 ≈ 0,86 (khớp thực tế 19A / 22A ≈ 0,864)",
                "(380 / 440)² ≈ 0,74",
                "Không đổi vì vẫn là động cơ 11 kW"
            ),
            correctIndex = 1,
            explanation = "Khi P không đổi thì I tỷ lệ nghịch với U: I₄₄₀/I₃₈₀ = 380/440 ≈ 0,864. Thực tế biển tên ghi 19 A / 22 A = 0,864.",
            qaRef = "Nâng cao · Biển tên 380V/440V"
        ),
        QuizQuestion(
            id = "q36",
            equipmentId = CompressorCatalog.EQUIPMENT_ID,
            category = QuizCategory.DIAGNOSTICS,
            question = "Áp suất trung gian cấp 1 (LP) TĂNG CAO bất thường (>7–8 bar) và van an toàn sinh hàn trung gian có dấu hiệu xì hơi. Khoanh vùng lỗi đầu tiên là:",
            options = listOf(
                "Tắc bầu lọc gió hút cấp 1",
                "Hỏng/kênh lá van hút hoặc van đẩy CẤP 2 (HP) hoặc lọt khí xéc-măng cấp 2 khiến khí không đẩy đi được",
                "Đóng nhầm van chặn nước làm mát máy phụ",
                "Thiếu dầu bôi trơn trong hộp đấu dây điện"
            ),
            correctIndex = 1,
            explanation = "Khi áp cấp 1 tăng cao bất thường, nguyên nhân không nằm ở cấp 1 yếu mà do CẤP 2 không nuốt hết khí: kênh/gãy lá van hút hoặc đẩy cấp 2, mòn xéc-măng cấp 2 hoặc tắc đường ống sau sinh hàn.",
            qaRef = "Nâng cao · Chẩn đoán LP cao"
        ),
        QuizQuestion(
            id = "q37",
            equipmentId = CompressorCatalog.EQUIPMENT_ID,
            category = QuizCategory.DIAGNOSTICS,
            question = "Kiểm tra mắt thăm dầu các-te máy nén thấy dầu chuyển màu TRẮNG ĐỤC như sữa (nhũ tương hóa). Nguy cơ chính và nguyên nhân là gì?",
            options = listOf(
                "Dầu quá mới nên có bọt sáng — tiếp tục chạy bình thường",
                "Nước lọt vào các-te (thủng gioăng/vỏ áo nước làm mát, nước ngưng lọt qua xéc-măng) làm giảm mạnh khả năng bôi trơn",
                "Nhiệt độ phòng máy dưới 20°C làm đông dầu",
                "Chai gió chính nạp vượt 30 bar"
            ),
            correctIndex = 1,
            explanation = "Dầu hóa trắng đục (emulsified) chứng tỏ có nước lẫn vào dầu bôi trơn (rò áo nước/nắp xi lanh hoặc ngưng tụ hơi ẩm kéo dài), phải dừng máy kiểm tra nguồn rò và thay dầu ngay.",
            qaRef = "Nâng cao · Bảo dưỡng dầu"
        ),
        QuizQuestion(
            id = "q38",
            equipmentId = CompressorCatalog.EQUIPMENT_ID,
            category = QuizCategory.PRINCIPLE_SOP,
            question = "Vì sao sau khi dừng máy nén khí có làm mát bằng nước, không nên tắt bơm nước làm mát đột ngột khi đầu xi lanh còn rất nóng (và phải kiểm tra van nước khi dừng lâu)?",
            options = listOf(
                "Vì nước đứng yên sôi cục bộ gây đóng cặn/sốc nhiệt nắp xi lanh; khi dừng sửa chữa phải cô lập kín tránh rò nước vào khoang nén",
                "Vì bơm nước làm mát truyền mô-men giữ trục khuỷu không quay ngược",
                "Vì áp suất chai gió 30 bar sẽ xì qua đường nước",
                "Vì động cơ điện cần nước làm mát để giữ từ dư"
            ),
            correctIndex = 0,
            explanation = "Giữ lưu thông làm mát một thời gian ngắn giúp giải nhiệt dư tránh sôi cục bộ/đóng cặn áo nước và sốc nhiệt kim loại; khi bảo dưỡng lâu dài cần cô lập van nước & xả đọng sạch.",
            qaRef = "Nâng cao · Làm mát áo nước"
        ),
        QuizQuestion(
            id = "q39",
            equipmentId = CompressorCatalog.EQUIPMENT_ID,
            category = QuizCategory.MOTOR_NAMEPLATE,
            question = "Một thợ máy tra mã vòng bi trên biển tên động cơ Mitsubishi thấy \"6309ZZ\" và \"6308ZZ\", bèn đặt mua \"6306ZZ\" lắp tạm cho đầu trục tải (DE). Hậu quả gì xảy ra?",
            options = listOf(
                "Chạy êm hơn nhờ kích thước gọn nhẹ hơn",
                "Sai hoàn toàn đường kính trong/tải trọng ổ (06=30 mm, 08=40 mm, 09=45 mm), không lắp vừa hoặc phá hủy ngay gối đỡ",
                "Chỉ làm giảm điện áp định mức xuống 380V",
                "Không ảnh hưởng vì cùng hậu tố ZZ chắn bụi"
            ),
            correctIndex = 1,
            explanation = "2 chữ số cuối (từ 04 trở lên) nhân 5 là đường kính lỗ trong (mm): 6309 = Ø45 mm (DE), 6308 = Ø40 mm (NDE), còn 6306 chỉ Ø30 mm — hoàn toàn sai quy cách.",
            qaRef = "Nâng cao · Mã vòng bi ZZ"
        ),
        QuizQuestion(
            id = "q40",
            equipmentId = CompressorCatalog.EQUIPMENT_ID,
            category = QuizCategory.PRINCIPLE_SOP,
            question = "Trong hệ thống 2 máy nén ở chế độ AUTO (Lead 24 bar, Lag 20 bar, Stop 30 bar), nếu áp suất chai gió tụt nhanh xuống 18 bar khi tàu điều động rồi chỉ tăng chậm lên 25 bar, hiện tượng nào đang diễn ra?",
            options = listOf(
                "Cả hai máy đều dừng vì đã qua ngưỡng 24 bar",
                "Cả máy Lead và máy Lag đều đang chạy song song và chỉ dừng khi đạt 30 bar",
                "Chỉ máy Lag chạy, máy Lead tự ngắt ở 20 bar",
                "Van an toàn chai gió tự mở ở 25 bar"
            ),
            correctIndex = 1,
            explanation = "Do có độ trễ đóng–ngắt (differential), máy Lead chạy từ 24 bar và máy Lag chạy bổ sung từ 20 bar; cả hai đều tiếp tục nạp cho đến khi đạt ngưỡng ngắt chung 30 bar.",
            qaRef = "Nâng cao · Điều khiển AUTO"
        ),
        QuizQuestion(
            id = "q41",
            equipmentId = CompressorCatalog.EQUIPMENT_ID,
            category = QuizCategory.PRINCIPLE_SOP,
            question = "Vì sao quy trình khởi động chuẩn yêu cầu mở van xả tải / xả đọng 5–10 giây rồi mới đóng lại, đặc biệt sau khi máy dừng qua đêm?",
            options = listOf(
                "Để vừa giảm mô-men khởi động (unloaded start), vừa thổi sạch nước/dầu ngưng tụ tránh thủy kích (liquid hammer) làm gãy lá van",
                "Để làm nóng cuộn dây động cơ trước khi nén",
                "Để giảm áp suất nước làm mát xuống 0 bar",
                "Để tăng tốc độ gió quạt đuôi gấp đôi"
            ),
            correctIndex = 0,
            explanation = "Khởi động không tải giúp giảm dòng điện đề ba và bảo vệ động cơ Mitsubishi 11 kW, đồng thời xả sạch nước/dầu đọng qua đường ống tránh chất lỏng không nén được gây thủy kích nắp xi lanh.",
            qaRef = "Nâng cao · Unloaded Start"
        ),
        QuizQuestion(
            id = "q42",
            equipmentId = CompressorCatalog.EQUIPMENT_ID,
            category = QuizCategory.DIAGNOSTICS,
            question = "Phân biệt nhanh bằng tai nghe cơ khí: tiếng \"cạch cạch\" đanh sắc theo nhịp piston ở nắp xi lanh khác gì với tiếng \"rào rào / rít ù\" liên tục ở hai đầu trục động cơ?",
            options = listOf(
                "Cả hai đều chỉ do lỏng bulông chân đế cao su",
                "Cạch sắc ở nắp xi lanh gợi ý gãy lò xo/lá van hoặc thủy kích (dừng khẩn!); rào rào đều ở đầu trục động cơ gợi ý mòn/rỗ hoặc khô mỡ vòng bi 6309ZZ/6308ZZ",
                "Rào rào ở động cơ là bình thường ở lưới 60 Hz",
                "Cạch ở nắp xi lanh là dấu hiệu bình gió đã đầy 30 bar"
            ),
            correctIndex = 1,
            explanation = "Chẩn đoán âm thanh giúp khoanh vùng nhanh: gõ kim loại đanh theo chu kỳ nén ở nắp xi lanh là lỗi van/thủy kích nguy hiểm; ồn rào rào liên tục theo tốc độ quay tại gối ổ động cơ là hư hỏng vòng bi.",
            qaRef = "Nâng cao · Chẩn đoán âm thanh"
        )
    )
}

object QuizSetGenerator {

    /**
     * Generates a fresh shuffled quiz set that differs from [previousQuestionIds]:
     * - Prioritizes unseen questions from the pool not in [previousQuestionIds]
     * - Optionally retains a few review questions (max ~30%) from [previousQuestionIds]
     * - Shuffles both the selected question order and each question's answer options
     */
    fun generateFreshQuizSet(
        pool: List<QuizQuestion>,
        previousQuestionIds: Set<String>,
        targetCount: Int = 10,
        random: Random = Random.Default
    ): List<QuizQuestion> {
        if (pool.isEmpty()) return emptyList()
        val desiredCount = minOf(targetCount, pool.size)

        val unseen = pool.filter { it.id !in previousQuestionIds }.shuffled(random)
        val previous = pool.filter { it.id in previousQuestionIds }.shuffled(random)

        val selected = mutableListOf<QuizQuestion>()
        if (previousQuestionIds.isEmpty()) {
            selected.addAll(pool.shuffled(random).take(desiredCount))
        } else {
            // Retain up to 3 review questions when enough unseen questions exist so every set feels new
            val maxReview = if (unseen.size >= desiredCount) minOf(3, previous.size) else (desiredCount - unseen.size).coerceAtLeast(0)
            val newNeeded = (desiredCount - maxReview).coerceAtMost(unseen.size)
            selected.addAll(unseen.take(newNeeded))
            val remaining = desiredCount - selected.size
            if (remaining > 0) {
                selected.addAll(previous.take(remaining))
            }
            if (selected.size < desiredCount) {
                val chosenIds = selected.map { it.id }.toSet()
                selected.addAll(pool.filter { it.id !in chosenIds }.shuffled(random).take(desiredCount - selected.size))
            }
        }

        return selected
            .shuffled(random)
            .map { shuffleOptions(it, random) }
    }

    fun shuffleOptions(question: QuizQuestion, random: Random = Random.Default): QuizQuestion {
        val indexed = question.options.mapIndexed { index, text -> index to text }.shuffled(random)
        val newCorrectIndex = indexed.indexOfFirst { it.first == question.correctIndex }.coerceAtLeast(0)
        return question.copy(
            options = indexed.map { it.second },
            correctIndex = newCorrectIndex
        )
    }
}

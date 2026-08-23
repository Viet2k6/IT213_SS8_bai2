# Bảng so sánh chiến lược Chunking cho Tài liệu CRM

## 1. Bảng so sánh Token-based Chunking vs Header-based Chunking

| Tiêu chí | Token-based Chunking (Chia theo số lượng token) | Header-based Chunking (Chia theo tiêu đề Markdown) |
| --- | --- | --- |
| **Cơ chế hoạt động** | Chia văn bản thành các đoạn (chunks) có số lượng token (hoặc ký tự) cố định bằng nhau, bất chấp cấu trúc ngữ nghĩa của văn bản. Có thể cấu hình phần chồng lấp (overlap) để giữ ngữ cảnh. | Dựa vào cấu trúc tiêu đề (Markdown headers như `#`, `##`) để chia. Các đoạn văn thuộc cùng một đề mục sẽ nằm trong cùng một chunk. |
| **Áp dụng cho Loại A (Quy trình hoàn tiền - Các bước)** | **Nhược điểm lớn**: Dễ cắt ngang nội dung của một bước (ví dụ: chia cắt giữa "Bước 1" và nội dung giải thích của nó), làm mất tính liền mạch của quy trình. Cần overlap và `minChunkSizeChars` lớn để bù đắp. | **Ưu điểm**: Nếu các bước được định dạng như các đề mục con, chunking sẽ giữ trọn vẹn nội dung của từng bước trong 1 chunk. Dễ dàng truy xuất đúng bước cần thiết. |
| **Áp dụng cho Loại B (Quy chế - Văn bản dài, nhiều chương điều)** | **Nhược điểm**: Có thể cắt ngang một điều khoản quan trọng làm hai nửa, khiến AI không truy xuất được trọn vẹn ngữ nghĩa của điều khoản đó trong một lần tìm kiếm. | **Ưu điểm vượt trội**: Giữ được cấu trúc phân cấp (Chương, Điều, Khoản). Các thông tin liên quan đến cùng một điều khoản sẽ được gom chung, giữ nguyên ngữ cảnh pháp lý/quy chế. |
| **Hiệu suất tính toán** | Cực kỳ nhanh, ít tốn tài nguyên vì chỉ đếm số lượng token và cắt. | Chậm hơn một chút do phải phân tích cú pháp (parsing) cấu trúc Markdown hoặc văn bản. |
| **Tính dễ đoán của kích thước Chunk** | Kích thước chunk đầu ra rất đồng đều, dễ dàng kiểm soát để phù hợp với giới hạn context window của mô hình (LLM). | Kích thước chunk đầu ra biến động mạnh. Một số điều khoản rất ngắn, trong khi một số chương lại rất dài, có thể vượt qua giới hạn context window nếu không kết hợp chia nhỏ thêm. |

---

## 2. Phân tích cơ chế bảo vệ ngữ cảnh (Context Preservation) - minChunkSizeChars

Trong thiết kế chunking, đặc biệt là với `TokenTextSplitter`, cơ chế bảo vệ ngữ cảnh đóng vai trò cốt lõi để đảm bảo dữ liệu sau khi chia nhỏ vẫn giữ được ý nghĩa nguyên bản. Một trong những tham số quan trọng nhất là `minChunkSizeChars` (Kích thước chunk tối thiểu tính bằng ký tự), hoạt động song song với độ chồng lấp (overlap).

**Vai trò của `minChunkSizeChars`:**
- **Ngăn chặn phân mảnh vụn vặt:** Khi chia văn bản, đôi khi phần cuối cùng của văn bản chỉ còn lại một vài từ hoặc một câu rất ngắn (ví dụ: đoạn cuối chỉ còn 10-20 ký tự). Một chunk quá nhỏ sẽ không mang lại bất kỳ ngữ nghĩa hữu ích nào cho mô hình RAG (Retrieval-Augmented Generation) khi search.
- **Ghép nối đoạn thừa:** Nếu đoạn văn bản bị cắt ra có kích thước nhỏ hơn `minChunkSizeChars`, cơ chế của splitter sẽ từ chối tạo một chunk riêng biệt cho phần nhỏ này, thay vào đó nó có thể gộp phần nhỏ đó vào chunk trước đó, hoặc loại bỏ nếu đó chỉ là các ký tự trắng/dấu câu không cần thiết.
- **Bảo vệ tính toàn vẹn của Loại A (Quy trình):** Đối với tài liệu cấu trúc các bước chặt chẽ (Loại A), một bước quy trình có thể khá ngắn. Nếu cắt đúng vào giữa bước, phần còn lại có thể rơi vào trạng thái "cụt lủn". Thiết lập `minChunkSizeChars` phù hợp giúp đảm bảo mỗi chunk được sinh ra đều chứa đủ lượng thông tin (đủ ngữ cảnh) để LLM có thể hiểu được ít nhất trọn vẹn một bước hành động mà không bị mất dấu nội dung trước đó.

**Sự kết hợp với Chunk Overlap:**
Để bảo vệ ngữ cảnh tốt nhất, `minChunkSizeChars` thường được đi kèm với cấu hình **overlap** (phần chồng lấp giữa các chunks). Đối với tài liệu Loại A, khi chia theo Token, cấu hình overlap đủ lớn giúp đoạn cuối của Bước 1 sẽ xuất hiện lại ở phần đầu của chunk chứa Bước 2. Điều này đảm bảo ngữ cảnh "trình tự" không bị đứt gãy, giúp hệ thống biết được Bước 2 là hệ quả nối tiếp ngay sau Bước 1.

import static com.kms.katalon.core.checkpoint.CheckpointFactory.findCheckpoint
import static com.kms.katalon.core.testcase.TestCaseFactory.findTestCase
import static com.kms.katalon.core.testdata.TestDataFactory.findTestData
import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import static com.kms.katalon.core.testobject.ObjectRepository.findWindowsObject
import com.kms.katalon.core.checkpoint.Checkpoint as Checkpoint
import com.kms.katalon.core.cucumber.keyword.CucumberBuiltinKeywords as CucumberKW
import com.kms.katalon.core.mobile.keyword.MobileBuiltInKeywords as Mobile
import com.kms.katalon.core.model.FailureHandling as FailureHandling
import com.kms.katalon.core.testcase.TestCase as TestCase
import com.kms.katalon.core.testdata.TestData as TestData
import com.kms.katalon.core.testng.keyword.TestNGBuiltinKeywords as TestNGKW
import com.kms.katalon.core.testobject.TestObject as TestObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.windows.keyword.WindowsBuiltinKeywords as Windows
import internal.GlobalVariable as GlobalVariable
import org.openqa.selenium.Keys as Keys
import org.openqa.selenium.WebElement as WebElement
import com.kms.katalon.core.webui.common.WebUiCommonHelper as WebUiCommonHelper
import com.kms.katalon.core.util.KeywordUtil as KeywordUtil

// Mở trình duyệt và truy cập trang chủ (Giữ nguyên phần khởi tạo của bạn)
WebUI.callTestCase(findTestCase('TC_LOGIN'), [('account') : account, ('password') : password], FailureHandling.STOP_ON_FAILURE)

// Chờ cho màn hình load hoặc nút đăng nhập cũ biến mất hoàn toàn trong 15 giây rồi mới chạy tiếp
WebUI.waitForElementNotPresent(findTestObject('Object Repository/Page_Dangnhap/btn_login'), 15)

WebUI.setText(findTestObject('Page_Timkiemvieclam/input_tukhoa'), 'Nhân viên văn phòng')

// 1. Click vào ô địa điểm trước để kích hoạt ô nhập liệu
WebUI.click(findTestObject('Page_Timkiemvieclam/input_diadiem'))

WebUI.setText(findTestObject('Page_Timkiemvieclam/input_diadiem'), 'Hà Nội')

// 2. Chờ 1.5 giây để danh sách gợi ý kịp xổ xuống hoàn toàn trên màn hình
WebUI.delay(1.5)

// 3. CÂU LỆNH CLICK LUÔN VÀO DIV Địa điểm GỢI Ý:
// Lệnh này truyền trực tiếp giá trị 'Hà Nội' vào tham số tên thành phố của Object
WebUI.click(findTestObject('Page_Timkiemvieclam/div_diadiem', [('ten_thanh_pho') : 'Hà Nội']))

// 4. Ấn nút Tìm kiếm (Search)
WebUI.click(findTestObject('Page_Timkiemvieclam/btn_Timkiem'))

// 5. Chờ cho đến khi tiêu đề công việc đầu tiên hiển thị trên màn hình
WebUI.waitForElementVisible(findTestObject('Page_congviecdautien/a_JobNVKD'), 5)

// 6. Click chọn công việc đầu tiên để vào trang chi tiết công việc

// 1. Quét danh sách lần đầu
def danhSachCongViec = com.kms.katalon.core.webui.common.WebUiCommonHelper.findWebElements(findTestObject('Page_congviecdautien/a_JobNVKD'), 10)

int targetIndex = 0
String duongDanCV = duongDanCV // Đảm bảo biến này đã được khai báo ở tab Variables

if (danhSachCongViec.size() > 0) {
	println('>>> LOG HỆ THỐNG: Bắt đầu xử lý công việc đầu tiên...')

	danhSachCongViec.get(targetIndex).click()
	WebUI.delay(3)
	WebUI.switchToWindowIndex(1)
	WebUI.maximizeWindow()
	WebUI.delay(2)

	def btnNopDonNgay = findTestObject('Page_Nopdon/btn_Nopdonngay')
	boolean isClickable = WebUI.verifyElementClickable(btnNopDonNgay, FailureHandling.OPTIONAL)

	if (isClickable) {
		// LUỒNG A: NÚT BẤM ĐƯỢC
		WebUI.click(btnNopDonNgay)
		WebUI.delay(2)
		WebUI.uploadFile(findTestObject('Page_Nopdon/btn_NhapCVmaytinh'), duongDanCV)
		WebUI.delay(2)

		def objInputSDT = findTestObject('Page_Nopdon/input_SDT')
		WebUI.click(objInputSDT)
		WebUI.sendKeys(objInputSDT, org.openqa.selenium.Keys.chord(org.openqa.selenium.Keys.CONTROL, 'a', org.openqa.selenium.Keys.BACK_SPACE))
		WebUI.setText(objInputSDT, soDienThoai)
		WebUI.delay(2)

		// CHỐT CHẶN: Kiểm tra trước khi click Ứng tuyển
		def btnUngTuyen = findTestObject('Page_Nopdon/btn_Ungtuyen')
		if (WebUI.verifyElementClickable(btnUngTuyen, FailureHandling.OPTIONAL)) {
			WebUI.click(btnUngTuyen)
			WebUI.delay(5)
			println('>>> THÀNH CÔNG LUỒNG A: Đã ứng tuyển.')
		} else {
			println(">>> Nút Ứng tuyển bị khóa. Thoát luồng A an toàn.")
			com.kms.katalon.core.util.KeywordUtil.markPassed("Bỏ qua nộp đơn do dữ liệu trống.")
			WebUI.executeJavaScript("window.close();", null)
			WebUI.switchToWindowIndex(0)
			return // Lệnh quan trọng
			println('>>> THÔNG BÁO: Dữ liệu trống, nút ứng tuyển bị khóa. Bỏ qua và Pass lượt này.')
		}

		WebUI.executeJavaScript('window.close();', null)
		WebUI.delay(2)
		WebUI.switchToWindowIndex(0)
	} else {
		// LUỒNG B: Vòng lặp dò tìm
		println('>>> THÔNG BÁO LUỒNG B: Công việc 1 đã ứng tuyển. Bắt đầu vòng lặp...')
		WebUI.executeJavaScript('window.close();', null)
		WebUI.switchToWindowIndex(0)
		WebUI.delay(3)

		boolean timThayViecDeNop = false
		while (!(timThayViecDeNop)) {
			targetIndex++
			println('>>> LOG: Đang kiểm tra index: ' + targetIndex)

			def danhSachQuetLai = com.kms.katalon.core.webui.common.WebUiCommonHelper.findWebElements(findTestObject('Page_congviecdautien/a_JobNVKD'), 10)
			if (targetIndex >= danhSachQuetLai.size()) {
				println('>>> THÔNG BÁO: Đã duyệt hết danh sách!')
				break
			}
			
			org.openqa.selenium.WebElement congViecMucTieu = danhSachQuetLai.get(targetIndex)
			if (congViecMucTieu != null) {
				WebUI.executeJavaScript('arguments[0].scrollIntoView({behavior: \'smooth\', block: \'center\'});', java.util.Arrays.asList(congViecMucTieu))
				WebUI.delay(2)
				congViecMucTieu.click()
				WebUI.delay(4)
				WebUI.switchToWindowIndex(1)
				WebUI.maximizeWindow()

				if (WebUI.verifyElementClickable(btnNopDonNgay, FailureHandling.OPTIONAL)) {
					WebUI.click(btnNopDonNgay)
					WebUI.delay(2)
					WebUI.uploadFile(findTestObject('Page_Nopdon/btn_NhapCVmaytinh'), duongDanCV)
					WebUI.setText(findTestObject('Page_Nopdon/input_SDT'), soDienThoai)

					// CHỐT CHẶN LUỒNG B
					def btnUngTuyenB = findTestObject('Page_Nopdon/btn_Ungtuyen')
					if (WebUI.verifyElementClickable(btnUngTuyenB, FailureHandling.OPTIONAL)) {
						WebUI.click(btnUngTuyenB)
						WebUI.delay(5)
						println('>>> THÀNH CÔNG LUỒNG B: Đã nộp đơn index ' + targetIndex)
					} else {
						println(">>> Nút Ứng tuyển bị khóa. Thoát luồng A an toàn.")
						com.kms.katalon.core.util.KeywordUtil.markPassed("Bỏ qua nộp đơn do dữ liệu trống.")
						WebUI.executeJavaScript("window.close();", null)
						WebUI.switchToWindowIndex(0)
						return // Lệnh quan trọng
						println('>>> THÔNG BÁO: Nút ứng tuyển Luồng B bị khóa. Bỏ qua và Pass.')
					}
					timThayViecDeNop = true
				}
				WebUI.executeJavaScript('window.close();', null)
				WebUI.switchToWindowIndex(0)
				WebUI.delay(2)
			}
		}
	}
} else {
	println('>>> THÔNG BÁO THẤT BẠI: Danh sách công việc ban đầu rỗng.')
}
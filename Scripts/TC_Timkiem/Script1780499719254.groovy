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
import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

// Mở trình duyệt và truy cập trang chủ theo yêu cầu của bạn
WebUI.openBrowser('')
WebUI.navigateToUrl('https://www.careerlink.vn/')
// TÌM KIẾM
// ==========================================================
// 1. XỬ LÝ TRƯỜNG TỪ KHÓA (tukhoa)
// Kiểm tra nếu biến 'tukhoa' từ Excel bị trống, điền chữ 'blank'
if (!tukhoa || tukhoa.trim() == '' || tukhoa == 'blank') {
	WebUI.clearText(findTestObject('Object Repository/Page_Timkiemvieclam/input_tukhoa'))
} else {
	WebUI.setText(findTestObject('Object Repository/Page_Timkiemvieclam/input_tukhoa'), tukhoa)
}

// 2. XỬ LÝ TRƯỜNG ĐỊA ĐIỂM & CHỌN DROPLIST (diadiem)
// Kiểm tra nếu biến 'diadiem' từ Excel bị trống, điền chữ 'blank'
if (!diadiem || diadiem.trim() == '' || diadiem == 'blank') {
	WebUI.clearText(findTestObject('Object Repository/Page_Timkiemvieclam/input_diadiem'))
} else {
	// Click trực tiếp vào ô địa điểm để ép con trỏ chuột focus về đúng chỗ
	WebUI.click(findTestObject('Object Repository/Page_Timkiemvieclam/input_diadiem'))
	
	// Sau khi click định vị xong mới thực hiện nhập chữ vào ô địa điểm để droplist xuất hiện
	WebUI.setText(findTestObject('Object Repository/Page_Timkiemvieclam/input_diadiem'), diadiem)
	
	// Chờ 1 giây để danh sách gợi ý kịp xổ xuống
	WebUI.delay(1)
	
	// Click chọn đúng địa điểm hiển thị trong danh sách thả xuống dựa vào biến 'diadiem'
	WebUI.click(findTestObject('Object Repository/Page_Timkiemvieclam/div_diadiem', [('ten_thanh_pho') : diadiem]))
}

// 3. THỰC HIỆN TÌM KIẾM VÀ QUAY LẠI TRANG CHỦ
// Ấn nút Tìm kiếm (Search)
WebUI.click(findTestObject('Object Repository/Page_Timkiemvieclam/btn_Timkiem'))

// Chờ 3 giây để trang kết quả tìm kiếm tải xong hoàn toàn
WebUI.delay(3)

// Điều hướng quay trở lại trang chủ để chuẩn bị dữ liệu cho dòng Excel tiếp theo
WebUI.navigateToUrl('https://www.careerlink.vn/')
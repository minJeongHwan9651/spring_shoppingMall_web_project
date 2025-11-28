from aiogram import Router
from aiogram.types import Message
from aiogram.filters import Command
from services.api_client import get_daily_metrics

# 라우터 생성 (메인 파일에 연결할 플러그인 같은 개념)
router = Router()

# 1. /report 명령어 처리
@router.message(Command("report"))
async def cmd_daily_report(message: Message):
    # 안내 메시지 먼저 보내기
    await message.answer("🔄 최신 데이터를 가져오는 중입니다...")
    
    # API 호출 (동기 함수라 약간 멈칫할 수 있지만, 지금은 간단히 구현)
    data = get_daily_metrics()
    
    if data:
        # Spring Boot에서 보낸 더미 데이터가 여기로 들어옵니다
        # 숫자 3자리마다 콤마(,) 찍기: {숫자:,}
        report_text = (
            f"📅 <b>[{data['date']}] 경영 리포트</b>\n\n"
            f"💰 <b>총 매출액:</b> {data['totalSales']:,}원\n"
            f"👥 <b>총 가입자:</b> {data['totalUsers']:,}명\n"
            f"📩 <b>문의 접수:</b> {data['inquiryCount']}건\n"
            f"📦 <b>입고 완료:</b> {data['stockArrival']}건\n"
            f"🚨 <b>재고 소진:</b> {data['stockDepleted']}건\n"
            f"⚠️ <b>시스템 에러:</b> {data['errorCount']}건"
        )
        await message.answer(report_text, parse_mode="HTML")
    else:
        await message.answer("❌ 서버에서 데이터를 가져오지 못했습니다. 서버 상태를 확인해주세요.")